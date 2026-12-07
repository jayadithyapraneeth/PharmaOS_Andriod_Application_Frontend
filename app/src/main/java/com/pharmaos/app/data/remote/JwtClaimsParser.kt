package com.pharmaos.app.data.remote

import com.google.gson.JsonParser
import com.pharmaos.app.data.model.UserRole
import java.nio.charset.StandardCharsets
import java.util.Base64

data class DecodedJwtClaims(
    val userId: String?,
    val role: UserRole?,
    val accountStatus: String?,
    val expiresAtEpochSeconds: Long?
)

/**
 * Pure JVM helper that decodes the payload of a JWT access token without verifying its signature
 * (signature verification belongs to Spring Boot; client uses claims only for routing/UI display).
 */
object JwtClaimsParser {

    fun parse(jwt: String?): DecodedJwtClaims? {
        if (jwt.isNullOrBlank()) return null
        val parts = jwt.trim().split(".")
        if (parts.size < 2) return null
        return try {
            val decodedBytes = Base64.getUrlDecoder().decode(padBase64Url(parts[1]))
            val json = String(decodedBytes, StandardCharsets.UTF_8)
            val obj = JsonParser.parseString(json).asJsonObject

            val userId = listOf("sub", "userId", "userid", "id")
                .firstNotNullOfOrNull { key ->
                    obj.get(key)?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
                }

            val rawRole = listOf("role", "authorities", "scope")
                .firstNotNullOfOrNull { key ->
                    val el = obj.get(key) ?: return@firstNotNullOfOrNull null
                    when {
                        el.isJsonNull -> null
                        el.isJsonPrimitive -> el.asString
                        el.isJsonArray && el.asJsonArray.size() > 0 -> el.asJsonArray[0].asString
                        else -> null
                    }
                }
            val normalizedRole = rawRole
                ?.removePrefix("ROLE_")
                ?.trim()
                ?.uppercase()
                ?.let { name -> runCatching { UserRole.valueOf(name) }.getOrNull() }

            val accountStatus = listOf("accountStatus", "accountstatus", "status")
                .firstNotNullOfOrNull { key ->
                    obj.get(key)?.takeIf { !it.isJsonNull }?.asString?.takeIf { it.isNotBlank() }
                }

            val exp = obj.get("exp")?.takeIf { !it.isJsonNull && it.isJsonPrimitive }?.asLong

            DecodedJwtClaims(
                userId = userId,
                role = normalizedRole,
                accountStatus = accountStatus,
                expiresAtEpochSeconds = exp
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun padBase64Url(segment: String): String {
        val mod = segment.length % 4
        return if (mod == 0) segment else segment + "=".repeat(4 - mod)
    }
}
