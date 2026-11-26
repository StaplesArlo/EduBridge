package intranet.newtonhouse

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.ui.screens.SettingsSwitchRow
import intranet.newtonhouse.ui.viewmodel.AppPreferencesViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsToggleTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun notificationsToggle_isSaved() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = UserPreferences(context)
        runBlocking { prefs.setNotificationsEnabled(true) }

        val viewModel = AppPreferencesViewModel(prefs)

        composeTestRule.setContent {
            val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()

            SettingsSwitchRow(
                title = "Push Notifications",
                subtitle = "Alerts for results, notices and messages",
                icon = Icons.Outlined.Notifications,
                checked = notificationsEnabled,
                onCheckedChange = { newValue -> viewModel.setNotificationsEnabled(newValue) }
            )
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            viewModel.notificationsEnabled.value == true
        }
        composeTestRule.onNode(isToggleable()).assertIsOn()

        composeTestRule.onNode(isToggleable()).performClick()
        composeTestRule.onNode(isToggleable()).assertIsOff()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            runBlocking { prefs.isNotificationsEnabled() } == false
        }
        assertFalse(runBlocking { prefs.isNotificationsEnabled() })

        composeTestRule.onNode(isToggleable()).performClick()
        composeTestRule.onNode(isToggleable()).assertIsOn()

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            runBlocking { prefs.isNotificationsEnabled() } == true
        }
        assertTrue(runBlocking { prefs.isNotificationsEnabled() })
    }
}
