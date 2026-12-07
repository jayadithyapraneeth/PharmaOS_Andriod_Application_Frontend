package com.pharmaos.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pharmaos.app.data.AppContainer
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.navigation.Route
import com.pharmaos.app.ui.admin.AdminComplaintDetailScreen
import com.pharmaos.app.ui.admin.AdminDocumentDetailScreen
import com.pharmaos.app.ui.admin.AdminMainScreen
import com.pharmaos.app.ui.admin.AdminViewModel
import com.pharmaos.app.ui.auth.DemoRoleSelectorScreen
import com.pharmaos.app.ui.auth.LoginScreen
import com.pharmaos.app.ui.auth.RegisterRoleSelectScreen
import com.pharmaos.app.ui.auth.RegistrationFormScreen
import com.pharmaos.app.ui.auth.WelcomeScreen
import com.pharmaos.app.ui.brand.AddBrandProductWizardScreen
import com.pharmaos.app.ui.brand.BrandMainScreen
import com.pharmaos.app.ui.brand.BrandOrderDetailScreen
import com.pharmaos.app.ui.brand.BrandProductDetailScreen
import com.pharmaos.app.ui.brand.BrandProfileScreen
import com.pharmaos.app.ui.brand.BrandPurchasingCartScreen
import com.pharmaos.app.ui.brand.BrandSupplierCompareScreen
import com.pharmaos.app.ui.brand.BrandViewModel
import com.pharmaos.app.ui.common.EnvironmentStatusBar
import com.pharmaos.app.ui.common.FeedbackBanner
import com.pharmaos.app.ui.manufacturer.AddGenericMedicineWizardScreen
import com.pharmaos.app.ui.manufacturer.ManufacturerMainScreen
import com.pharmaos.app.ui.manufacturer.ManufacturerOrderDetailScreen
import com.pharmaos.app.ui.manufacturer.ManufacturerProductDetailScreen
import com.pharmaos.app.ui.manufacturer.ManufacturerViewModel
import com.pharmaos.app.ui.settings.SettingsScreen
import com.pharmaos.app.ui.stockist.BrandComparisonScreen
import com.pharmaos.app.ui.stockist.StockistCartCheckoutScreen
import com.pharmaos.app.ui.stockist.StockistMainScreen
import com.pharmaos.app.ui.stockist.StockistOrderDetailScreen
import com.pharmaos.app.ui.stockist.StockistViewModel

@Composable
fun PharmaOsApp(container: AppContainer) {
    val navController = rememberNavController()
    val sessionVm: SessionViewModel = viewModel(factory = SessionViewModel.Factory(container))
    val mfgVm: ManufacturerViewModel = viewModel(factory = ManufacturerViewModel.Factory(container))
    val brandVm: BrandViewModel = viewModel(factory = BrandViewModel.Factory(container))
    val stockistVm: StockistViewModel = viewModel(factory = StockistViewModel.Factory(container))
    val adminVm: AdminViewModel = viewModel(factory = AdminViewModel.Factory(container))

    val environment by sessionVm.environment.collectAsState()
    val baseUrl by sessionVm.baseUrl.collectAsState()
    val thresholdDays by sessionVm.nearExpiryThresholdDays.collectAsState()
    val currentUser by sessionVm.currentUser.collectAsState()
    val demoState by sessionVm.demoState.collectAsState()
    val feedback by sessionVm.feedback.collectAsState()
    val isAuthLoading by sessionVm.isAuthLoading.collectAsState()
    val liveRegistrationReceipt by sessionVm.liveRegistrationReceipt.collectAsState()
    val isTestingConnection by sessionVm.isTestingConnection.collectAsState()
    val connectionDiagnostics by sessionVm.connectionDiagnostics.collectAsState()

    LaunchedEffect(sessionVm) {
        sessionVm.registerSessionResetListener {
            mfgVm.clearLiveSessionData()
            brandVm.clearLiveSessionData()
            stockistVm.clearLiveSessionData()
            adminVm.clearLiveSessionData()
        }
    }

    LaunchedEffect(currentUser, environment) {
        if (currentUser == null) {
            val route = navController.currentBackStackEntry?.destination?.route
            val isPublicRoute = route == null ||
                route == Route.Welcome.path ||
                route == Route.Login.path ||
                route == Route.RegisterRoleSelect.path ||
                route == Route.RegisterForm.PATTERN ||
                route == Route.DemoSelector.path ||
                route == Route.Settings.path
            if (!isPublicRoute) {
                navController.navigate(Route.Welcome.path) {
                    popUpTo(Route.Welcome.path) { inclusive = true }
                }
            }
        }
    }

    fun navigateToRoleRoot(role: UserRole) {
        val target = when (role) {
            UserRole.MANUFACTURER -> Route.ManufacturerRoot.path
            UserRole.BRAND -> Route.BrandRoot.path
            UserRole.STOCKIST -> Route.StockistRoot.path
            UserRole.ADMINISTRATOR -> Route.AdminRoot.path
        }
        navController.navigate(target) {
            popUpTo(Route.Welcome.path) { inclusive = false }
            launchSingleTop = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
    ) {
        EnvironmentStatusBar(
            environment = environment,
            onOpenSettings = { navController.navigate(Route.Settings.path) }
        )
        feedback?.let { msg ->
            FeedbackBanner(
                message = msg.message,
                isError = msg.isError,
                onDismiss = sessionVm::clearMessage
            )
        }

        NavHost(
            navController = navController,
            startDestination = Route.Welcome.path,
            modifier = Modifier.weight(1f)
        ) {
            composable(Route.Welcome.path) {
                WelcomeScreen(
                    onLoginClick = { navController.navigate(Route.Login.path) },
                    onRegisterClick = { navController.navigate(Route.RegisterRoleSelect.path) },
                    onDemoAccessClick = { navController.navigate(Route.DemoSelector.path) },
                    onSettingsClick = { navController.navigate(Route.Settings.path) }
                )
            }

            composable(Route.Login.path) {
                LoginScreen(
                    environment = environment,
                    isLoading = isAuthLoading,
                    onBack = { navController.popBackStack() },
                    onLoginSubmit = { id, pwd ->
                        sessionVm.loginWithCredentials(id, pwd) { user ->
                            if (user != null) navigateToRoleRoot(user.role)
                        }
                    },
                    onOpenDemoAccess = { navController.navigate(Route.DemoSelector.path) },
                    onOpenSettings = { navController.navigate(Route.Settings.path) }
                )
            }

            composable(Route.RegisterRoleSelect.path) {
                RegisterRoleSelectScreen(
                    environment = environment,
                    onBack = { navController.popBackStack() },
                    onSelectRole = { role -> navController.navigate(Route.RegisterForm(role).path) },
                    onAdminDemoAccess = { navController.navigate(Route.DemoSelector.path) }
                )
            }

            composable(
                route = Route.RegisterForm.PATTERN,
                arguments = listOf(navArgument("role") { type = NavType.StringType })
            ) { entry ->
                val roleName = entry.arguments?.getString("role") ?: UserRole.STOCKIST.name
                val role = runCatching { UserRole.valueOf(roleName) }.getOrDefault(UserRole.STOCKIST)
                RegistrationFormScreen(
                    environment = environment,
                    role = role,
                    isLoading = isAuthLoading,
                    registrationReceipt = liveRegistrationReceipt,
                    onDismissReceiptToLogin = {
                        sessionVm.clearRegistrationReceipt()
                        navController.navigate(Route.Login.path) {
                            popUpTo(Route.Welcome.path) { inclusive = false }
                            launchSingleTop = true
                        }
                    },
                    onBack = { navController.popBackStack() },
                    onSubmitRegistration = { full, org, email, phone, addr, lic, pwd, r ->
                        sessionVm.registerAccount(full, org, email, phone, addr, lic, pwd, r) { created ->
                            navigateToRoleRoot(created.role)
                        }
                    }
                )
            }

            composable(Route.DemoSelector.path) {
                DemoRoleSelectorScreen(
                    accounts = demoState.accounts,
                    onBack = { navController.popBackStack() },
                    onSelectDemoAccount = { acc ->
                        val active = sessionVm.enterDemoAccount(acc.userId)
                        if (active != null) navigateToRoleRoot(active.role)
                    }
                )
            }

            composable(Route.Settings.path) {
                SettingsScreen(
                    environment = environment,
                    baseUrl = baseUrl,
                    nearExpiryThresholdDays = thresholdDays,
                    currentUser = currentUser,
                    isTestingConnection = isTestingConnection,
                    connectionDiagnostics = connectionDiagnostics,
                    onBack = { navController.popBackStack() },
                    onChangeEnvironment = sessionVm::setEnvironment,
                    onSaveBaseUrl = sessionVm::setBaseUrl,
                    onTestConnection = sessionVm::testServerConnection,
                    onSaveThresholdDays = sessionVm::setNearExpiryThresholdDays,
                    onResetDemoData = sessionVm::resetDemoData,
                    onSwitchDemoRole = { navController.navigate(Route.DemoSelector.path) },
                    onLogout = {
                        sessionVm.logout()
                        navController.navigate(Route.Welcome.path) {
                            popUpTo(Route.Welcome.path) { inclusive = true }
                        }
                    }
                )
            }

            // --- Role 1: Manufacturer ---
            composable(Route.ManufacturerRoot.path) {
                val user = currentUser ?: return@composable
                ManufacturerMainScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    nearExpiryThresholdDays = thresholdDays,
                    isRefreshingAuth = isAuthLoading,
                    onRefreshAccountStatus = sessionVm::refreshLiveSession,
                    viewModel = mfgVm,
                    onOpenProductDetail = { pid ->
                        navController.navigate(Route.ManufacturerProductDetail(Uri.encode(pid)).path)
                    },
                    onOpenAddProduct = { navController.navigate(Route.ManufacturerAddProduct.path) },
                    onOpenOrderDetail = { orderKey ->
                        navController.navigate(Route.ManufacturerOrderDetail(orderKey).path)
                    },
                    onUpdateProfile = sessionVm::updateProfile,
                    onOpenSettings = { navController.navigate(Route.Settings.path) },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(
                route = Route.ManufacturerProductDetail.PATTERN,
                arguments = listOf(navArgument("productId") { type = NavType.StringType })
            ) { entry ->
                val user = currentUser ?: return@composable
                val pid = Uri.decode(entry.arguments?.getString("productId").orEmpty())
                ManufacturerProductDetailScreen(
                    productId = pid,
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = mfgVm,
                    onBack = { navController.popBackStack() },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(Route.ManufacturerAddProduct.path) {
                val user = currentUser ?: return@composable
                AddGenericMedicineWizardScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = mfgVm,
                    onBack = { navController.popBackStack() },
                    onSuccess = { msg ->
                        sessionVm.showMessage(msg, false)
                        navController.popBackStack()
                    },
                    onError = { msg -> sessionVm.showMessage(msg, true) }
                )
            }

            composable(
                route = Route.ManufacturerOrderDetail.PATTERN,
                arguments = listOf(navArgument("orderKey") { type = NavType.StringType })
            ) { entry ->
                val user = currentUser ?: return@composable
                val orderKey = Uri.decode(entry.arguments?.getString("orderKey").orEmpty())
                ManufacturerOrderDetailScreen(
                    orderKey = orderKey,
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = mfgVm,
                    onBack = { navController.popBackStack() },
                    onFeedback = sessionVm::showMessage
                )
            }

            // --- Role 2: Brand ---
            composable(Route.BrandRoot.path) {
                val user = currentUser ?: return@composable
                BrandMainScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    nearExpiryThresholdDays = thresholdDays,
                    isRefreshingAuth = isAuthLoading,
                    onRefreshAccountStatus = sessionVm::refreshLiveSession,
                    viewModel = brandVm,
                    onOpenProductDetail = { skuId ->
                        navController.navigate(Route.BrandProductDetail(Uri.encode(skuId)).path)
                    },
                    onOpenAddProduct = { navController.navigate(Route.BrandAddProduct.path) },
                    onOpenSupplierCompare = { generic ->
                        navController.navigate(Route.BrandSupplierCompare(Uri.encode(generic)).path)
                    },
                    onOpenCart = { navController.navigate(Route.BrandCart.path) },
                    onOpenOrderDetail = { orderKey ->
                        navController.navigate(Route.BrandOrderDetail(orderKey).path)
                    },
                    onOpenProfile = { navController.navigate(Route.BrandProfile.path) },
                    onOpenSettings = { navController.navigate(Route.Settings.path) },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(
                route = Route.BrandProductDetail.PATTERN,
                arguments = listOf(navArgument("skuId") { type = NavType.StringType })
            ) { entry ->
                val user = currentUser ?: return@composable
                val skuId = Uri.decode(entry.arguments?.getString("skuId").orEmpty())
                BrandProductDetailScreen(
                    skuId = skuId,
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = brandVm,
                    onBack = { navController.popBackStack() },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(Route.BrandAddProduct.path) {
                val user = currentUser ?: return@composable
                AddBrandProductWizardScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = brandVm,
                    onBack = { navController.popBackStack() },
                    onSuccess = { msg ->
                        sessionVm.showMessage(msg, false)
                        navController.popBackStack()
                    },
                    onError = { msg -> sessionVm.showMessage(msg, true) }
                )
            }

            composable(
                route = Route.BrandSupplierCompare.PATTERN,
                arguments = listOf(navArgument("genericName") { type = NavType.StringType })
            ) { entry ->
                val generic = Uri.decode(entry.arguments?.getString("genericName").orEmpty())
                BrandSupplierCompareScreen(
                    genericName = generic,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = brandVm,
                    onBack = { navController.popBackStack() },
                    onOpenCart = { navController.navigate(Route.BrandCart.path) },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(Route.BrandCart.path) {
                val user = currentUser ?: return@composable
                BrandPurchasingCartScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = brandVm,
                    onBack = { navController.popBackStack() },
                    onOrdersPlaced = {
                        navController.popBackStack(Route.BrandRoot.path, inclusive = false)
                    },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(
                route = Route.BrandOrderDetail.PATTERN,
                arguments = listOf(navArgument("orderKey") { type = NavType.StringType })
            ) { entry ->
                val user = currentUser ?: return@composable
                val orderKey = Uri.decode(entry.arguments?.getString("orderKey").orEmpty())
                BrandOrderDetailScreen(
                    orderKey = orderKey,
                    currentUser = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = brandVm,
                    onBack = { navController.popBackStack() },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(Route.BrandProfile.path) {
                val user = currentUser ?: return@composable
                BrandProfileScreen(
                    user = user,
                    environment = environment,
                    onBack = { navController.popBackStack() },
                    onSaveProfile = sessionVm::updateProfile
                )
            }

            // --- Role 3: Stockist ---
            composable(Route.StockistRoot.path) {
                val user = currentUser ?: return@composable
                StockistMainScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    nearExpiryThresholdDays = thresholdDays,
                    isRefreshingAuth = isAuthLoading,
                    onRefreshAccountStatus = sessionVm::refreshLiveSession,
                    viewModel = stockistVm,
                    onOpenBrandCompare = { salt, strength, form ->
                        navController.navigate(
                            Route.StockistBrandCompare(Uri.encode(salt), strength, Uri.encode(form)).path
                        )
                    },
                    onOpenCart = { navController.navigate(Route.StockistCart.path) },
                    onOpenOrderDetail = { orderKey ->
                        navController.navigate(Route.StockistOrderDetail(orderKey).path)
                    },
                    onUpdateProfile = sessionVm::updateProfile,
                    onOpenSettings = { navController.navigate(Route.Settings.path) },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(
                route = Route.StockistBrandCompare.PATTERN,
                arguments = listOf(
                    navArgument("salt") { type = NavType.StringType },
                    navArgument("strength") { type = NavType.IntType },
                    navArgument("form") { type = NavType.StringType }
                )
            ) { entry ->
                val salt = Uri.decode(entry.arguments?.getString("salt").orEmpty())
                val strength = entry.arguments?.getInt("strength") ?: 500
                val form = Uri.decode(entry.arguments?.getString("form").orEmpty())
                BrandComparisonScreen(
                    salt = salt,
                    strength = strength,
                    form = form,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = stockistVm,
                    onBack = { navController.popBackStack() },
                    onOpenCart = { navController.navigate(Route.StockistCart.path) },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(Route.StockistCart.path) {
                val user = currentUser ?: return@composable
                StockistCartCheckoutScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = stockistVm,
                    onBack = { navController.popBackStack() },
                    onOrdersSubmitted = {
                        navController.popBackStack(Route.StockistRoot.path, inclusive = false)
                    },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(
                route = Route.StockistOrderDetail.PATTERN,
                arguments = listOf(navArgument("orderKey") { type = NavType.StringType })
            ) { entry ->
                val user = currentUser ?: return@composable
                val orderKey = Uri.decode(entry.arguments?.getString("orderKey").orEmpty())
                StockistOrderDetailScreen(
                    orderKey = orderKey,
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = stockistVm,
                    onBack = { navController.popBackStack() },
                    onFeedback = sessionVm::showMessage
                )
            }

            // --- Role 4: Administrator ---
            composable(Route.AdminRoot.path) {
                val user = currentUser ?: return@composable
                AdminMainScreen(
                    user = user,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = adminVm,
                    onOpenDocumentDetail = { docId ->
                        navController.navigate(Route.AdminDocumentDetail(Uri.encode(docId)).path)
                    },
                    onOpenComplaintDetail = { cmpId ->
                        navController.navigate(Route.AdminComplaintDetail(Uri.encode(cmpId)).path)
                    },
                    onOpenSettings = { navController.navigate(Route.Settings.path) },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(
                route = Route.AdminDocumentDetail.PATTERN,
                arguments = listOf(navArgument("docId") { type = NavType.StringType })
            ) { entry ->
                val docId = Uri.decode(entry.arguments?.getString("docId").orEmpty())
                AdminDocumentDetailScreen(
                    docId = docId,
                    environment = environment,
                    baseUrl = baseUrl,
                    viewModel = adminVm,
                    onBack = { navController.popBackStack() },
                    onFeedback = sessionVm::showMessage
                )
            }

            composable(
                route = Route.AdminComplaintDetail.PATTERN,
                arguments = listOf(navArgument("complaintId") { type = NavType.StringType })
            ) { entry ->
                val cmpId = Uri.decode(entry.arguments?.getString("complaintId").orEmpty())
                AdminComplaintDetailScreen(
                    complaintId = cmpId,
                    environment = environment,
                    viewModel = adminVm,
                    onBack = { navController.popBackStack() },
                    onFeedback = sessionVm::showMessage
                )
            }
        }
    }
}
