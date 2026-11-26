package intranet.newtonhouse

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.ui.components.LanguageProvider
import intranet.newtonhouse.ui.screens.LanguageOptionsList
import intranet.newtonhouse.ui.viewmodel.AppPreferencesViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LanguageSwitchTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun tappingIsiZulu_changesTheText() {
        composeTestRule.setContent {
            var languageCode by remember { mutableStateOf("en") }

            LanguageProvider(languageCode = languageCode) {
                Column {
                    Text(
                        text = stringResource(R.string.nav_home),
                        modifier = Modifier.testTag("home_label")
                    )
                    LanguageOptionsList(
                        selectedLanguageCode = languageCode,
                        onLanguageSelected = { newCode -> languageCode = newCode }
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("home_label").assertTextEquals("Home")

        composeTestRule.onNodeWithText("isiZulu").performClick()
        composeTestRule.onNodeWithTag("home_label").assertTextEquals("Ikhaya")

        composeTestRule.onNodeWithText("Afrikaans").performClick()
        composeTestRule.onNodeWithTag("home_label").assertTextEquals("Tuis")

        composeTestRule.onNodeWithText("English").performClick()
        composeTestRule.onNodeWithTag("home_label").assertTextEquals("Home")
    }

    @Test
    fun chosenLanguage_isStillThereAfterRestart() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = UserPreferences(context)

        val firstViewModel = AppPreferencesViewModel(prefs)
        firstViewModel.changeLanguage("zu")

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            runBlocking { prefs.getLanguage() } == "zu"
        }

        val viewModelAfterRestart = AppPreferencesViewModel(prefs)
        assertEquals("zu", viewModelAfterRestart.languageCode.value)

        runBlocking { prefs.setLanguage("en") }
    }
}
