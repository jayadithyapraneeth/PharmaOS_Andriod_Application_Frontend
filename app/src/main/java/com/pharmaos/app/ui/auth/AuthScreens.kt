package com.pharmaos.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Factory
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.pharmaos.app.core.theme.BorderOutline
import com.pharmaos.app.core.theme.NavyPrimary
import com.pharmaos.app.core.theme.SurfaceBackground
import com.pharmaos.app.core.theme.TealAccent
import com.pharmaos.app.core.theme.TextMuted
import com.pharmaos.app.core.theme.TextSecondary
import com.pharmaos.app.data.model.UserAccount
import com.pharmaos.app.data.model.UserRole
import com.pharmaos.app.ui.common.DocVerificationChip
import com.pharmaos.app.ui.common.NoticeBanner
import com.pharmaos.app.ui.common.PharmaCard
import com.pharmaos.app.ui.common.StatusBadge

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    onDemoAccessClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SurfaceBackground)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(Modifier.height(24.dp))

        Column {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = NavyPrimary,
                modifier = Modifier.size(58.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = "PharmaOS Logo",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = "PharmaOS",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = NavyPrimary
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Connecting pharmaceutical manufacturing, brands and distribution.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary
            )
            Spacer(Modifier.height(24.dp))

            PharmaCard {
                Text(
                    text = "B2B Supply-Chain Operating Platform",
                    style = MaterialTheme.typography.titleSmall,
                    color = NavyPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Manage bulk generic manufacturing, brand formulation sourcing, wholesale stockist procurement, batch traceability, and regulatory compliance in one system.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Column(modifier = Modifier.padding(top = 32.dp)) {
            Button(
                onClick = onLoginClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Login")
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onRegisterClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Register Organization")
            }
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDemoAccessClick) {
                    Text(
                        text = "Explore Demo Access",
                        color = TealAccent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                TextButton(onClick = onSettingsClick) {
                    Text(
                        text = "Environment",
                        color = TextMuted,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onLoginSubmit: (identifier: String, password: String) -> Unit,
    onOpenDemoAccess: () -> Unit
) {
    var identifier by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var identifierError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var showForgotDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Account Login") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            NoticeBanner(
                text = "Live Spring Boot JWT login is not yet implemented on the server. In DEMO mode, sign in with any seeded demo email/username (e.g., ops@vanguardgenerics.demo) or use Demo Access.",
                isWarning = false
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = identifier,
                onValueChange = {
                    identifier = it
                    identifierError = null
                },
                label = { Text("Registered Email or Username") },
                placeholder = { Text("e.g., ops@vanguardgenerics.demo") },
                isError = identifierError != null,
                supportingText = identifierError?.let { msg -> { Text(msg) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    passwordError = null
                },
                label = { Text("Password") },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            imageVector = if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (showPassword) "Hide password" else "Show password"
                        )
                    }
                },
                isError = passwordError != null,
                supportingText = passwordError?.let { msg -> { Text(msg) } },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { showForgotDialog = true }) {
                    Text("Forgot Password?")
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = {
                    var valid = true
                    if (identifier.isBlank()) {
                        identifierError = "Enter your registered email or username."
                        valid = false
                    }
                    if (password.length < 4) {
                        passwordError = "Password must be at least 4 characters."
                        valid = false
                    }
                    if (valid) {
                        onLoginSubmit(identifier.trim(), password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Sign In")
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenDemoAccess,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Use Demo Role Selector Instead")
            }
        }
    }

    if (showForgotDialog) {
        AlertDialog(
            onDismissRequest = { showForgotDialog = false },
            title = { Text("Password Recovery Unavailable") },
            text = {
                Text(
                    "Password reset and email verification tokens are NOT IMPLEMENTED IN CURRENT BACKEND. " +
                        "Please contact your PharmaOS Compliance Administrator or use Demo Role Access for team demonstrations."
                )
            },
            confirmButton = {
                Button(onClick = { showForgotDialog = false }) {
                    Text("Understood")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterRoleSelectScreen(
    onBack: () -> Unit,
    onSelectRole: (UserRole) -> Unit,
    onAdminDemoAccess: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Account Role") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Choose your supply-chain role to open the corresponding regulatory registration form.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            RoleOptionCard(
                icon = Icons.Default.Factory,
                title = "Pharmaceutical Manufacturer",
                subtitle = "Manufacture APIs & bulk generic dosage forms, manage production batches, and fulfill Brand indents.",
                onClick = { onSelectRole(UserRole.MANUFACTURER) }
            )
            RoleOptionCard(
                icon = Icons.Default.Science,
                title = "Pharmaceutical Brand",
                subtitle = "Source bulk generics from manufacturers, manage branded SKUs, and supply wholesale stockists.",
                onClick = { onSelectRole(UserRole.BRAND) }
            )
            RoleOptionCard(
                icon = Icons.Default.Storefront,
                title = "Stockist / Distributor",
                subtitle = "Search formulations by salt composition, compare competing brands, and procure inventory.",
                onClick = { onSelectRole(UserRole.STOCKIST) }
            )

            Spacer(Modifier.height(12.dp))
            PharmaCard(borderColor = BorderOutline) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = TextMuted
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Administrator Access",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Administrator accounts cannot be self-registered publicly. Authorized staff are provisioned internally or via Demo Mode.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onAdminDemoAccess) {
                    Text("Open Restricted Demo Admin Access")
                }
            }
        }
    }
}

@Composable
private fun RoleOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    PharmaCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.Top) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFE3ECF5),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = NavyPrimary)
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationFormScreen(
    role: UserRole,
    onBack: () -> Unit,
    onSubmitRegistration: (
        fullName: String,
        organizationName: String,
        email: String,
        phone: String,
        address: String,
        licenseNumber: String,
        role: UserRole
    ) -> Unit
) {
    var fullName by remember { mutableStateOf("") }
    var orgName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var licenseNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }

    val orgLabel = when (role) {
        UserRole.MANUFACTURER -> "Manufacturing Unit Name"
        UserRole.BRAND -> "Pharmaceutical Brand / Company Name"
        UserRole.STOCKIST -> "Medical Shop / Godown Name"
        UserRole.ADMINISTRATOR -> "Compliance Department"
    }
    val licenseLabel = when (role) {
        UserRole.MANUFACTURER -> "Form 25 / WHO-GMP License Number"
        UserRole.BRAND -> "Brand Marketing & Form 20B/21B Number"
        UserRole.STOCKIST -> "Wholesale Drug License (Form 20B)"
        UserRole.ADMINISTRATOR -> "Internal Authorization Code"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Register: ${role.displayName}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoticeBanner(
                text = "Registration runs in DEMO mode and creates an unverified (PENDING) regulatory document entry for Administrator review.",
                isWarning = false
            )

            OutlinedTextField(
                value = orgName,
                onValueChange = { orgName = it; validationError = null },
                label = { Text(orgLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; validationError = null },
                label = { Text(if (role == UserRole.STOCKIST) "Owner / Authorized Person Name" else "Primary Contact Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = email,
                onValueChange = { email = it; validationError = null },
                label = { Text("Business Email") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it.filter { ch -> ch.isDigit() }.take(10); validationError = null },
                label = { Text("10-Digit Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it; validationError = null },
                label = { Text("Registered Business / Godown Address") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = licenseNumber,
                onValueChange = { licenseNumber = it; validationError = null },
                label = { Text(licenseLabel) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it; validationError = null },
                label = { Text("Create Password (min 6 chars)") },
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val err = when {
                        orgName.isBlank() -> "$orgLabel is required."
                        fullName.isBlank() -> "Contact / owner name is required."
                        !email.contains("@") || !email.contains(".") -> "Enter a valid business email."
                        phone.length != 10 -> "Phone number must be exactly 10 digits (matching PostgreSQL varchar(10))."
                        address.isBlank() -> "Registered address is required."
                        licenseNumber.isBlank() -> "$licenseLabel is required."
                        password.length < 6 -> "Password must be at least 6 characters."
                        else -> null
                    }
                    if (err != null) {
                        validationError = err
                    } else {
                        onSubmitRegistration(fullName, orgName, email, phone, address, licenseNumber, role)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Submit Demo Registration")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoRoleSelectorScreen(
    accounts: List<UserAccount>,
    onBack: () -> Unit,
    onSelectDemoAccount: (UserAccount) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Demo Role Access") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(SurfaceBackground)
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NoticeBanner(
                text = "DEMONSTRATION ACCESS ONLY: Selecting an account below loads seeded demo records into a shared local store so you can demonstrate cross-role workflows without live server authentication.",
                isWarning = true
            )

            UserRole.entries.forEach { role ->
                val roleAccounts = accounts.filter { it.role == role }
                Text(
                    text = role.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = NavyPrimary,
                    modifier = Modifier.padding(top = 6.dp)
                )
                roleAccounts.forEach { account ->
                    PharmaCard(
                        borderColor = if (account.isEmptyDemoProfile) TealAccent else BorderOutline,
                        onClick = { onSelectDemoAccount(account) }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = account.organizationName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavyPrimary
                                )
                                Text(
                                    text = "${account.fullName} • ${account.email}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            DocVerificationChip(account.verificationStatus)
                        }
                        if (account.isEmptyDemoProfile) {
                            Spacer(Modifier.height(6.dp))
                            StatusBadge(
                                text = "Empty State Demo Account",
                                bgColor = Color(0xFFD6F0EE),
                                fgColor = TealAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
