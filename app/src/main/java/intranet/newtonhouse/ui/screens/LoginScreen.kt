package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.R
import intranet.newtonhouse.data.remote.model.User
import intranet.newtonhouse.util.BiometricHelper
import intranet.newtonhouse.util.InputValidator
import intranet.newtonhouse.ui.theme.*
import intranet.newtonhouse.ui.viewmodel.AuthUiState
import intranet.newtonhouse.ui.viewmodel.AuthViewModel

@JvmOverloads
@Composable
fun LoginScreen(
    onLoginSuccess: (User) -> Unit,
    viewModel: AuthViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsState()

    val context = LocalContext.current
    val canUseBiometricLogin by viewModel.canUseBiometricLogin.collectAsState()
    var biometricError by remember { mutableStateOf<String?>(null) }

    val biometricTitle = stringResource(R.string.biometric_title)
    val biometricSubtitle = stringResource(R.string.biometric_prompt)
    val biometricCancelText = stringResource(R.string.biometric_use_password)

    fun startBiometricLogin() {
        val activity = BiometricHelper.getActivity(context)
        if (activity == null) {
            return
        }

        biometricError = null

        BiometricHelper.showBiometricPrompt(
            activity = activity,
            title = biometricTitle,
            subtitle = biometricSubtitle,
            cancelText = biometricCancelText,
            onSuccess = {
                viewModel.loginWithBiometrics()
            },
            onError = { message ->
                biometricError = message
            }
        )
    }

    var serverErrorText: String? = null
    if (state is AuthUiState.Error) {
        val serverMessage = (state as AuthUiState.Error).message
        val friendlyMessageId = loginErrorToStringId(serverMessage)
        if (friendlyMessageId != null) {
            serverErrorText = stringResource(friendlyMessageId)
        } else {
            serverErrorText = serverMessage
        }
    }

    // Navigate away when login succeeds
    LaunchedEffect(state) {
        val s = state
        if (s is AuthUiState.Success) {
            onLoginSuccess(s.user)
            viewModel.clearState()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.checkBiometricLogin()
    }

    LaunchedEffect(canUseBiometricLogin) {
        if (canUseBiometricLogin && BiometricHelper.isBiometricAvailable(context)) {
            startBiometricLogin()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WebPageBg)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {

                // Header
                Text(
                    text = "Newton House",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = WebTealBrand
                )
                Text(
                    text = stringResource(R.string.login_portal_name),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = WebSlateIcon
                )

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = WebDivider)
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = stringResource(R.string.login_sign_in_heading),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = WebCharcoalText
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.login_sign_in_subtitle),
                    fontSize = 12.sp,
                    color = WebSlateIcon
                )

                Spacer(modifier = Modifier.height(20.dp))







                LoginForm(
                    isLoading = state is AuthUiState.Loading,
                    serverErrorText = serverErrorText,
                    onUserTyping = { viewModel.resetError() },
                    onSubmit = { cleanUsername, typedPassword ->
                        viewModel.login(cleanUsername, typedPassword)
                    }
                )

                if (canUseBiometricLogin && BiometricHelper.isBiometricAvailable(context)) {
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { startBiometricLogin() },
                        enabled = state !is AuthUiState.Loading,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = WebTealBrand
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.biometric_sign_in),
                            color = WebTealBrand,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (biometricError != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = biometricError!!,
                        color = NewtonRed,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = stringResource(R.string.login_secure_note),
                    fontSize = 10.sp,
                    color = WebSlateIcon
                )
            }
        }
    }
}

fun loginErrorToStringId(serverMessage: String): Int? {
    val lowerCaseMessage = serverMessage.lowercase()

    if (lowerCaseMessage.contains("cannot reach server")) {
        return R.string.error_network_unavailable
    }
    if (lowerCaseMessage.contains("401")) {
        return R.string.error_invalid_credentials
    }
    if (lowerCaseMessage.contains("invalid")) {
        return R.string.error_invalid_credentials
    }
    if (lowerCaseMessage.contains("incorrect")) {
        return R.string.error_invalid_credentials
    }

    return null
}

@Composable
fun LoginForm(
    isLoading: Boolean,
    serverErrorText: String?,
    onUserTyping: () -> Unit,
    onSubmit: (String, String) -> Unit
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var usernameTouched by remember { mutableStateOf(false) }
    var passwordTouched by remember { mutableStateOf(false) }

    val usernameErrorId = InputValidator.getUsernameError(username)
    val passwordErrorId = InputValidator.getPasswordError(password)
    val formIsValid = InputValidator.isLoginFormValid(username, password)

    val showUsernameError = usernameTouched && usernameErrorId != null
    val showPasswordError = passwordTouched && passwordErrorId != null

    OutlinedTextField(
        value = username,
        onValueChange = { newText ->
            username = InputValidator.truncate(newText, InputValidator.MAX_USERNAME_LENGTH)
            usernameTouched = true
            onUserTyping()
        },
        label = { Text(stringResource(R.string.login_email)) },
        singleLine = true,
        enabled = !isLoading,
        isError = showUsernameError,
        supportingText = {
            if (showUsernameError) {
                Text(
                    text = stringResource(usernameErrorId!!),
                    color = NewtonRed,
                    modifier = Modifier.testTag("login_username_error")
                )
            }
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("login_username")
    )

    Spacer(modifier = Modifier.height(4.dp))

    OutlinedTextField(
        value = password,
        onValueChange = { newText ->
            password = InputValidator.truncate(newText, InputValidator.MAX_PASSWORD_LENGTH)
            passwordTouched = true
            onUserTyping()
        },
        label = { Text(stringResource(R.string.login_password)) },
        singleLine = true,
        enabled = !isLoading,
        isError = showPasswordError,
        supportingText = {
            if (showPasswordError) {
                Text(
                    text = stringResource(passwordErrorId!!),
                    color = NewtonRed,
                    modifier = Modifier.testTag("login_password_error")
                )
            }
        },
        visualTransformation = if (passwordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            val showHideText = if (passwordVisible) {
                stringResource(R.string.login_hide)
            } else {
                stringResource(R.string.login_show)
            }
            Text(
                text = showHideText,
                color = WebTealBrand,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                modifier = Modifier
                    .clickable { passwordVisible = !passwordVisible }
                    .padding(12.dp)
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("login_password")
    )

    if (serverErrorText != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = serverErrorText,
            color = NewtonRed,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }

    Spacer(modifier = Modifier.height(24.dp))

    Button(
        onClick = {
            val cleanUsername = InputValidator.sanitize(username)
            onSubmit(cleanUsername, password)
        },
        enabled = !isLoading && formIsValid,
        colors = ButtonDefaults.buttonColors(containerColor = WebTealBrand),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("login_button")
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = Color.White,
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(stringResource(R.string.login_sign_in_button), fontWeight = FontWeight.Bold)
        }
    }
}
