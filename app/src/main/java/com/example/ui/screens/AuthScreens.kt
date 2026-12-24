package com.example.ui.screens

import android.util.Patterns
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.auth.registerWithEmailPassword
import com.example.auth.signInWithEmailPassword
import com.example.data.LocalSessionStore
import com.example.data.PendingRegistration
import com.example.data.UserProfile
import com.example.i18n.LocalAppStrings
import com.example.ui.components.GoldWordmark
import com.example.ui.components.LanguageChipButton
import com.example.ui.components.MktBackdrop
import com.example.ui.components.MktCoinAvatar
import com.example.ui.components.MktGlassCard
import com.example.ui.components.MktGoldButton
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralError
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.PlumBorder
import com.example.ui.theme.PlumElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onPrepareRegistration: (PendingRegistration) -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onAuthSuccess: () -> Unit,
    firebaseAvailable: Boolean = true,
    localStore: LocalSessionStore? = null,
    onLocalAuthSuccess: ((UserProfile) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Throwable) {
            null
        }
    }
    val strings = LocalAppStrings.current

    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var showConfirmPassword by remember { mutableStateOf(false) }
    var isEmailLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val anyLoading = isEmailLoading || isGoogleLoading

    MktBackdrop(showConstellation = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                LanguageChipButton(onClick = onOpenLanguagePicker)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 2.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MktCoinAvatar(size = 68.dp, ringWidth = 2.dp)
                Spacer(modifier = Modifier.height(8.dp))
                GoldWordmark(text = stringResource(id = R.string.app_name), fontSizeSp = 22f)

                Spacer(modifier = Modifier.height(12.dp))

                MktGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                            Text(
                                text = strings.registerTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = strings.registerSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { if (it.length <= 80) fullName = it },
                                label = { Text(strings.labelFullName) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Person, contentDescription = null, tint = GoldPrimary)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                                shape = RoundedCornerShape(14.dp),
                                colors = mktTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_name_input")
                            )

                            Spacer(modifier = Modifier.height(11.dp))

                            OutlinedTextField(
                                value = email,
                                onValueChange = { if (it.length <= 160) email = it },
                                label = { Text(strings.labelEmail) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Email, contentDescription = null, tint = GoldPrimary)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(14.dp),
                                colors = mktTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_email_input")
                            )

                            Spacer(modifier = Modifier.height(11.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { if (it.length <= 128) password = it },
                                label = { Text(strings.labelPassword) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = GoldPrimary)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showPassword) "Hide password" else "Show password",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                shape = RoundedCornerShape(14.dp),
                                colors = mktTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_password_input")
                            )

                            Spacer(modifier = Modifier.height(11.dp))

                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { if (it.length <= 128) confirmPassword = it },
                                label = { Text(strings.labelConfirmPassword) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = GoldPrimary)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showConfirmPassword = !showConfirmPassword }) {
                                        Icon(
                                            imageVector = if (showConfirmPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showConfirmPassword) "Hide password" else "Show password",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (showConfirmPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                shape = RoundedCornerShape(14.dp),
                                colors = mktTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_confirm_password_input")
                            )

                            Spacer(modifier = Modifier.height(11.dp))

                            OutlinedTextField(
                                value = referralCode,
                                onValueChange = { input ->
                                    referralCode = input.uppercase().filter { it.isLetterOrDigit() }.take(16)
                                },
                                label = { Text(strings.labelReferralOptional) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.CardGiftcard, contentDescription = null, tint = GoldPrimary)
                                },
                                placeholder = { Text("e.g. MKT8A24F", color = TextMuted) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                                shape = RoundedCornerShape(14.dp),
                                colors = mktTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_referral_input")
                            )

                            if (errorMessage != null) {
                                Spacer(modifier = Modifier.height(12.dp))
                                AuthErrorBanner(errorMessage.orEmpty())
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            MktGoldButton(
                                text = strings.buttonRegister,
                                isLoading = isEmailLoading,
                                enabled = !anyLoading,
                                onClick = {
                                    val cleanName = fullName.trim()
                                    val cleanEmail = email.trim()
                                    when {
                                        cleanName.isEmpty() -> errorMessage = "Please enter your full name."
                                        cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                                            errorMessage = "Please enter a valid email address."
                                        password.length < 6 ->
                                            errorMessage = "Password must be at least 6 characters."
                                        password != confirmPassword ->
                                            errorMessage = "Passwords do not match."
                                        else -> {
                                            errorMessage = null
                                            onPrepareRegistration(
                                                PendingRegistration(
                                                    fullName = cleanName,
                                                    referralCode = referralCode.trim()
                                                )
                                            )
                                            if (!firebaseAvailable && localStore != null) {
                                                localStore.register(
                                                    fullName = cleanName,
                                                    email = cleanEmail,
                                                    password = password,
                                                    referralCode = referralCode.trim()
                                                ).onSuccess { profile ->
                                                    onLocalAuthSuccess?.invoke(profile)
                                                }.onFailure { err ->
                                                    errorMessage = err.localizedMessage ?: "Registration failed."
                                                }
                                            } else {
                                                isEmailLoading = true
                                                registerWithEmailPassword(
                                                    fullName = cleanName,
                                                    email = cleanEmail,
                                                    password = password,
                                                    scope = scope,
                                                    onAuthSuccess = {
                                                        isEmailLoading = false
                                                        onAuthSuccess()
                                                    },
                                                    onAuthError = { msg ->
                                                        isEmailLoading = false
                                                        errorMessage = msg
                                                    }
                                                )
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("register_button")
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            OrDividerRow(strings.orDivider)
                            Spacer(modifier = Modifier.height(14.dp))

                            GoogleContinueButton(
                                text = strings.continueWithGoogle,
                                isLoading = isGoogleLoading,
                                enabled = !anyLoading,
                                onClick = {
                                    if (!firebaseAvailable || credentialManager == null) {
                                        errorMessage = "Google Sign-In needs Firebase setup. Please register with Email & Password above."
                                        return@GoogleContinueButton
                                    }
                                    errorMessage = null
                                    onPrepareRegistration(
                                        PendingRegistration(
                                            fullName = fullName.trim(),
                                            referralCode = referralCode.trim()
                                        )
                                    )
                                    isGoogleLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            isGoogleLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isGoogleLoading = false
                                            errorMessage = msg
                                        },
                                        onAuthCancelled = { isGoogleLoading = false }
                                    )
                                },
                                modifier = Modifier.testTag("register_google_button")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onNavigateToLogin)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("go_to_login_link")
                    ) {
                        Text(
                            text = strings.registerSwitchPrompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.actionLogin,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
}

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onOpenLanguagePicker: () -> Unit,
    onAuthSuccess: () -> Unit,
    firebaseAvailable: Boolean = true,
    localStore: LocalSessionStore? = null,
    onLocalAuthSuccess: ((UserProfile) -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) {
        try {
            CredentialManager.create(context)
        } catch (_: Throwable) {
            null
        }
    }
    val strings = LocalAppStrings.current

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isEmailLoading by remember { mutableStateOf(false) }
    var isGoogleLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val anyLoading = isEmailLoading || isGoogleLoading

    MktBackdrop(showConstellation = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                LanguageChipButton(onClick = onOpenLanguagePicker)
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(horizontal = 2.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MktCoinAvatar(size = 82.dp, ringWidth = 2.dp)
                Spacer(modifier = Modifier.height(10.dp))
                GoldWordmark(text = stringResource(id = R.string.app_name), fontSizeSp = 24f)

                Spacer(modifier = Modifier.height(16.dp))

                MktGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                            Text(
                                text = strings.loginTitle,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.loginSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(18.dp))

                            OutlinedTextField(
                                value = email,
                                onValueChange = { if (it.length <= 160) email = it },
                                label = { Text(strings.labelEmail) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Email, contentDescription = null, tint = GoldPrimary)
                                },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(14.dp),
                                colors = mktTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input")
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = password,
                                onValueChange = { if (it.length <= 128) password = it },
                                label = { Text(strings.labelPassword) },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Lock, contentDescription = null, tint = GoldPrimary)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { showPassword = !showPassword }) {
                                        Icon(
                                            imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = if (showPassword) "Hide password" else "Show password",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                singleLine = true,
                                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                shape = RoundedCornerShape(14.dp),
                                colors = mktTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input")
                            )

                            if (errorMessage != null) {
                                Spacer(modifier = Modifier.height(14.dp))
                                AuthErrorBanner(errorMessage.orEmpty())
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            MktGoldButton(
                                text = strings.buttonLogin,
                                isLoading = isEmailLoading,
                                enabled = !anyLoading,
                                onClick = {
                                    val cleanEmail = email.trim()
                                    when {
                                        cleanEmail.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(cleanEmail).matches() ->
                                            errorMessage = "Please enter a valid email address."
                                        password.isEmpty() ->
                                            errorMessage = "Please enter your password."
                                        else -> {
                                            errorMessage = null
                                            if (!firebaseAvailable && localStore != null) {
                                                localStore.login(
                                                    email = cleanEmail,
                                                    password = password
                                                ).onSuccess { profile ->
                                                    onLocalAuthSuccess?.invoke(profile)
                                                }.onFailure { err ->
                                                    errorMessage = err.localizedMessage ?: "Login failed."
                                                }
                                            } else {
                                                isEmailLoading = true
                                                signInWithEmailPassword(
                                                    email = cleanEmail,
                                                    password = password,
                                                    scope = scope,
                                                    onAuthSuccess = {
                                                        isEmailLoading = false
                                                        onAuthSuccess()
                                                    },
                                                    onAuthError = { msg ->
                                                        isEmailLoading = false
                                                        errorMessage = msg
                                                    }
                                                )
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.testTag("login_button")
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            OrDividerRow(strings.orDivider)
                            Spacer(modifier = Modifier.height(14.dp))

                            GoogleContinueButton(
                                text = strings.continueWithGoogle,
                                isLoading = isGoogleLoading,
                                enabled = !anyLoading,
                                onClick = {
                                    if (!firebaseAvailable || credentialManager == null) {
                                        errorMessage = "Google Sign-In needs Firebase setup. Please login with Email & Password above."
                                        return@GoogleContinueButton
                                    }
                                    errorMessage = null
                                    isGoogleLoading = true
                                    onGoogleSignInClicked(
                                        context = context,
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        onAuthSuccess = {
                                            isGoogleLoading = false
                                            onAuthSuccess()
                                        },
                                        onAuthError = { msg ->
                                            isGoogleLoading = false
                                            errorMessage = msg
                                        },
                                        onAuthCancelled = { isGoogleLoading = false }
                                    )
                                },
                                modifier = Modifier.testTag("login_google_button")
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onNavigateToRegister)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("go_to_register_link")
                    ) {
                        Text(
                            text = strings.loginSwitchPrompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = strings.actionRegister,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldPrimary
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
}

@Composable
private fun AuthErrorBanner(message: String) {
    Surface(
        color = CoralContainer,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            color = CoralError,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

@Composable
private fun OrDividerRow(label: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = PlumBorder.copy(alpha = 0.8f)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = PlumBorder.copy(alpha = 0.8f)
        )
    }
}

@Composable
private fun GoogleContinueButton(
    text: String,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        border = BorderStroke(1.2.dp, GoldPrimary.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(16.dp),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            containerColor = PlumElevated.copy(alpha = 0.65f),
            contentColor = GoldBright
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = GoldBright,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.AccountCircle,
                contentDescription = null,
                tint = GoldPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = GoldBright
            )
        }
    }
}

@Composable
fun mktTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = GoldPrimary,
    unfocusedBorderColor = PlumBorder,
    focusedLabelColor = GoldPrimary,
    unfocusedLabelColor = TextSecondary,
    cursorColor = GoldPrimary,
    focusedTextColor = MaterialTheme.colorScheme.onBackground,
    unfocusedTextColor = MaterialTheme.colorScheme.onBackground,
    focusedContainerColor = PlumElevated.copy(alpha = 0.55f),
    unfocusedContainerColor = PlumElevated.copy(alpha = 0.35f)
)
