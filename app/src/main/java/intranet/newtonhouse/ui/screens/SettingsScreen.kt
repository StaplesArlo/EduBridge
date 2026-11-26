package intranet.newtonhouse.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import intranet.newtonhouse.R
import intranet.newtonhouse.data.remote.model.User
import intranet.newtonhouse.ui.viewmodel.AppPreferencesViewModel
import intranet.newtonhouse.ui.viewmodel.BiometricViewModel
import intranet.newtonhouse.util.BiometricHelper
import intranet.newtonhouse.util.InputValidator
import intranet.newtonhouse.ui.theme.*

@Composable
fun SettingsScreen(
    user: User,
    ttsEnabled: Boolean,
    onToggleTts: () -> Unit,
    onLogout: () -> Unit,
    biometricViewModel: BiometricViewModel = hiltViewModel(),
    onOpenLanguage: () -> Unit = {},
    appPreferencesViewModel: AppPreferencesViewModel = hiltViewModel()
) {
    val pushNotifications by appPreferencesViewModel.notificationsEnabled.collectAsState()
    var showChangePasswordDialog by remember { mutableStateOf(false) }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }
    val biometricLock by biometricViewModel.isEnabled.collectAsState()

    val context = LocalContext.current
    val biometricTitle = stringResource(R.string.biometric_title)
    val biometricSubtitle = stringResource(R.string.biometric_prompt)
    val biometricCancelText = stringResource(R.string.action_cancel)
    val biometricNotAvailableText = stringResource(R.string.biometric_not_available)
    val biometricOnText = stringResource(R.string.biometric_turned_on)
    val biometricOffText = stringResource(R.string.biometric_turned_off)
    val cacheClearedText = stringResource(R.string.settings_cache_cleared)
    val contactingSupportText = stringResource(R.string.settings_contacting_support)
    val passwordUpdatedText = stringResource(R.string.settings_password_updated)

    fun onBiometricSwitchChanged(turnOn: Boolean) {
        if (turnOn == false) {
            biometricViewModel.setEnabled(false)
            feedbackMsg = biometricOffText
            return
        }

        if (BiometricHelper.isBiometricAvailable(context) == false) {
            feedbackMsg = biometricNotAvailableText
            return
        }

        val activity = BiometricHelper.getActivity(context)
        if (activity == null) {
            feedbackMsg = biometricNotAvailableText
            return
        }

        BiometricHelper.showBiometricPrompt(
            activity = activity,
            title = biometricTitle,
            subtitle = biometricSubtitle,
            cancelText = biometricCancelText,
            onSuccess = {
                biometricViewModel.setEnabled(true)
                feedbackMsg = biometricOnText
            },
            onError = { message ->
                feedbackMsg = message
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(stringResource(R.string.settings_heading), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = NewtonNavy)
        Text(stringResource(R.string.settings_subheading), fontSize = 12.sp, color = NewtonTextMuted)
        Spacer(modifier = Modifier.height(14.dp))

        // -----------------------------------------------------
        // 1. PROFILE SUMMARY CARD
        // -----------------------------------------------------
        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, NewtonBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = NewtonTealPrimary,
                    modifier = Modifier.size(52.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = user.name.take(1).uppercase(),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(user.name.ifEmpty { user.email }, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = NewtonNavy)
                    Text(stringResource(R.string.settings_profile_line, user.email, user.role.name), fontSize = 12.sp, color = NewtonTextMuted)
                }

                Surface(
                    color = Color(0xFFEFF6FF),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = user.role.name,
                        color = NewtonBlue,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // -----------------------------------------------------
        // 2. PREFERENCES & NOTIFICATION SETTINGS
        // -----------------------------------------------------
        Text(stringResource(R.string.settings_app_preferences), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NewtonTextDark)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, NewtonBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_tts),
                    subtitle = stringResource(R.string.settings_tts_subtitle),
                    icon = Icons.AutoMirrored.Filled.VolumeUp,
                    checked = ttsEnabled,
                    onCheckedChange = { onToggleTts() }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_push_notifications),
                    subtitle = stringResource(R.string.settings_push_notifications_subtitle),
                    icon = Icons.Outlined.Notifications,
                    checked = pushNotifications,
                    onCheckedChange = { appPreferencesViewModel.setNotificationsEnabled(it) }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsSwitchRow(
                    title = stringResource(R.string.settings_biometric),
                    subtitle = stringResource(R.string.settings_biometric_subtitle),
                    icon = Icons.Default.Lock,
                    checked = biometricLock,
                    onCheckedChange = { onBiometricSwitchChanged(it) }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsActionRow(
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(R.string.settings_language_subtitle),
                    icon = Icons.Outlined.Language,
                    onClick = { onOpenLanguage() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // -----------------------------------------------------
        // 3. ACCOUNT SECURITY & PRIVACY
        // -----------------------------------------------------
        Text(stringResource(R.string.settings_security_support), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = NewtonTextDark)
        Spacer(modifier = Modifier.height(8.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, NewtonBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                SettingsActionRow(
                    title = stringResource(R.string.settings_change_password),
                    subtitle = stringResource(R.string.settings_change_password_subtitle),
                    icon = Icons.Outlined.Lock,
                    onClick = { showChangePasswordDialog = true }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsActionRow(
                    title = stringResource(R.string.settings_clear_cache),
                    subtitle = stringResource(R.string.settings_clear_cache_subtitle),
                    icon = Icons.Default.Refresh,
                    onClick = { feedbackMsg = cacheClearedText }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9))
                SettingsActionRow(
                    title = stringResource(R.string.settings_helpdesk),
                    subtitle = stringResource(R.string.settings_helpdesk_subtitle),
                    icon = Icons.AutoMirrored.Filled.Help,
                    onClick = { feedbackMsg = contactingSupportText }
                )
            }
        }

        if (feedbackMsg != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                color = Color(0xFFE5F4F7),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = feedbackMsg!!,
                    color = NewtonTealPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // -----------------------------------------------------
        // 4. SIGN OUT BUTTON
        // -----------------------------------------------------
        Button(
            onClick = onLogout,
            colors = ButtonDefaults.buttonColors(containerColor = NewtonRed),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(stringResource(R.string.settings_sign_out), fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(R.string.settings_version),
            fontSize = 11.sp,
            color = NewtonTextMuted,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
    }

    // Change Password Dialog
    if (showChangePasswordDialog) {
        var oldPass by remember { mutableStateOf("") }
        var newPass by remember { mutableStateOf("") }
        var showPasswordErrors by remember { mutableStateOf(false) }
        val oldPassErrorId = InputValidator.getPasswordError(oldPass)
        val newPassErrorId = InputValidator.getNewPasswordError(newPass)
        AlertDialog(
            onDismissRequest = { showChangePasswordDialog = false },
            title = { Text(stringResource(R.string.change_password), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    OutlinedTextField(
                        value = oldPass,
                        onValueChange = { oldPass = InputValidator.truncate(it, InputValidator.MAX_PASSWORD_LENGTH) },
                        label = { Text(stringResource(R.string.settings_current_password)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = showPasswordErrors && oldPassErrorId != null,
                        supportingText = {
                            if (showPasswordErrors && oldPassErrorId != null) {
                                Text(stringResource(oldPassErrorId), color = NewtonRed)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = { newPass = InputValidator.truncate(it, InputValidator.MAX_PASSWORD_LENGTH) },
                        label = { Text(stringResource(R.string.settings_new_password)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        isError = showPasswordErrors && newPassErrorId != null,
                        supportingText = {
                            if (showPasswordErrors && newPassErrorId != null) {
                                Text(stringResource(newPassErrorId), color = NewtonRed)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPasswordErrors = true
                        if (oldPassErrorId == null && newPassErrorId == null) {
                            feedbackMsg = passwordUpdatedText
                            showChangePasswordDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NewtonNavy)
                ) {
                    Text(stringResource(R.string.settings_update))
                }
            },
            dismissButton = {
                TextButton(onClick = { showChangePasswordDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = NewtonNavy, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NewtonTextDark)
                Text(subtitle, fontSize = 11.sp, color = NewtonTextMuted)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
fun SettingsActionRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = NewtonTealPrimary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = NewtonTextDark)
                Text(subtitle, fontSize = 11.sp, color = NewtonTextMuted)
            }
        }
        Text(">", color = NewtonTextMuted, fontWeight = FontWeight.Bold)
    }
}
