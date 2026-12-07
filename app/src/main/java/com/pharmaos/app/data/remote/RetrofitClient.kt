package com.pharmaos.app.data.remote

import com.pharmaos.app.data.local.LiveAuthStore
import com.pharmaos.app.data.remote.dto.RefreshTokenRequestDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

data class ConnectionDiagnosticsResult(
    val reachable: Boolean,
    val httpCode: Int? = null,
    val latencyMs: Long = 0L,
    val summary: String,
    val guidance: String? = null
)

object RetrofitClient {

    private val refreshLock = Any()

    fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim()
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    private fun createLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor().apply {
            redactHeader("Authorization")
            redactHeader("Cookie")
            level = HttpLoggingInterceptor.Level.BASIC
        }
    }

    private fun createUnauthenticatedApi(baseUrl: String): PharmaOsApi {
        val client = OkHttpClient.Builder()
            .addInterceptor(createLoggingInterceptor())
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder()
            .baseUrl(normalizeBaseUrl(baseUrl))
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PharmaOsApi::class.java)
    }

    fun create(
        baseUrl: String,
        authStore: LiveAuthStore? = null,
        onSessionExpired: (() -> Unit)? = null
    ): PharmaOsApi {
        val normalized = normalizeBaseUrl(baseUrl)

        val authHeaderInterceptor = Interceptor { chain ->
            val original = chain.request()
            val path = original.url.encodedPath
            val isPublicAuth = path.endsWith("/auth/login") ||
                path.endsWith("/auth/register") ||
                path.endsWith("/auth/refresh")

            val token = authStore?.currentAccessToken()
            val request = if (!isPublicAuth && !token.isNullOrBlank()) {
                original.newBuilder()
                    .header("Authorization", "Bearer $token")
                    .build()
            } else {
                original
            }
            chain.proceed(request)
        }

        val tokenAuthenticator = if (authStore != null) {
            object : Authenticator {
                override fun authenticate(route: Route?, response: Response): Request? {
                    val path = response.request.url.encodedPath
                    if (path.endsWith("/auth/login") ||
                        path.endsWith("/auth/register") ||
                        path.endsWith("/auth/refresh")
                    ) {
                        return null
                    }
                    if (responseCount(response) >= 2) {
                        return null
                    }

                    synchronized(refreshLock) {
                        val requestAuthHeader = response.request.header("Authorization")
                        val latestAccess = authStore.currentAccessToken()

                        // Another concurrent request already rotated the access token
                        if (!latestAccess.isNullOrBlank() && requestAuthHeader != "Bearer $latestAccess") {
                            return response.request.newBuilder()
                                .header("Authorization", "Bearer $latestAccess")
                                .build()
                        }

                        val currentRefresh = authStore.currentRefreshToken()
                        if (currentRefresh.isNullOrBlank()) {
                            runBlocking { authStore.clear() }
                            onSessionExpired?.invoke()
                            return null
                        }

                        val refreshApi = createUnauthenticatedApi(normalized)
                        val refreshResp = try {
                            runBlocking {
                                refreshApi.refreshToken(RefreshTokenRequestDto(currentRefresh))
                            }
                        } catch (_: Exception) {
                            null
                        }

                        val body = refreshResp?.body()
                        if (refreshResp != null && refreshResp.isSuccessful && body != null && body.accessToken.isNotBlank()) {
                            val claims = JwtClaimsParser.parse(body.accessToken)
                            val expiresAt = claims?.expiresAtEpochSeconds
                                ?: ((System.currentTimeMillis() / 1000L) + (body.expiresInSeconds ?: 3600L))
                            runBlocking {
                                authStore.updateTokens(
                                    accessToken = body.accessToken,
                                    refreshToken = body.refreshToken,
                                    expiresAtEpochSec = expiresAt,
                                    userId = claims?.userId,
                                    role = claims?.role,
                                    accountStatus = claims?.accountStatus
                                )
                            }
                            return response.request.newBuilder()
                                .header("Authorization", "Bearer ${body.accessToken}")
                                .build()
                        } else {
                            runBlocking { authStore.clear() }
                            onSessionExpired?.invoke()
                            return null
                        }
                    }
                }
            }
        } else null

        val clientBuilder = OkHttpClient.Builder()
            .addInterceptor(authHeaderInterceptor)
            .addInterceptor(createLoggingInterceptor())
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
        if (tokenAuthenticator != null) {
            clientBuilder.authenticator(tokenAuthenticator)
        }

        return Retrofit.Builder()
            .baseUrl(normalized)
            .client(clientBuilder.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PharmaOsApi::class.java)
    }

    suspend fun probeServer(baseUrl: String, authStore: LiveAuthStore? = null): ConnectionDiagnosticsResult {
        val start = System.currentTimeMillis()
        val normalized = normalizeBaseUrl(baseUrl)
        return try {
            val resp = create(normalized, authStore).getGenericMaterials()
            val elapsed = System.currentTimeMillis() - start
            when {
                resp.isSuccessful -> ConnectionDiagnosticsResult(
                    reachable = true,
                    httpCode = resp.code(),
                    latencyMs = elapsed,
                    summary = "Connected to Spring Boot ($normalized) — HTTP ${resp.code()} in ${elapsed}ms."
                )
                resp.code() == 401 || resp.code() == 403 -> ConnectionDiagnosticsResult(
                    reachable = true,
                    httpCode = resp.code(),
                    latencyMs = elapsed,
                    summary = "Server reachable ($normalized) — HTTP ${resp.code()} (${elapsed}ms).",
                    guidance = "Endpoint requires JWT authentication. Sign in under LIVE mode to access protected routes."
                )
                else -> ConnectionDiagnosticsResult(
                    reachable = true,
                    httpCode = resp.code(),
                    latencyMs = elapsed,
                    summary = "Server responded HTTP ${resp.code()} (${resp.message()}) in ${elapsed}ms."
                )
            }
        } catch (e: ConnectException) {
            ConnectionDiagnosticsResult(
                reachable = false,
                summary = "Connection refused at $normalized",
                guidance = "Ensure Spring Boot is running on port 8080. Emulator uses http://10.0.2.2:8080/; physical device via USB uses adb reverse tcp:8080 tcp:8080 + http://127.0.0.1:8080/."
            )
        } catch (e: SocketTimeoutException) {
            ConnectionDiagnosticsResult(
                reachable = false,
                summary = "Connection timed out to $normalized",
                guidance = "Check firewall rules or verify device and host machine are on the same Wi-Fi network."
            )
        } catch (e: UnknownHostException) {
            ConnectionDiagnosticsResult(
                reachable = false,
                summary = "Unknown host: $normalized",
                guidance = "Verify the server IP/hostname in Environment & Demo Controls."
            )
        } catch (e: IOException) {
            ConnectionDiagnosticsResult(
                reachable = false,
                summary = "Network I/O error: ${e.localizedMessage ?: "unable to connect"}",
                guidance = "Confirm HTTP cleartext is enabled in debug build and the URL starts with http:// or https://."
            )
        }
    }

    private fun responseCount(response: Response): Int {
        var result = 1
        var prior = response.priorResponse
        while (prior != null) {
            result++
            prior = prior.priorResponse
        }
        return result
    }
}
