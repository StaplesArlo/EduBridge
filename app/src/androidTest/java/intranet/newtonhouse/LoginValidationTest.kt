package intranet.newtonhouse

import androidx.compose.foundation.layout.Column
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import intranet.newtonhouse.ui.screens.LoginForm
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginValidationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private var submittedUsername = ""
    private var submittedPassword = ""

    private fun showLoginForm() {
        composeTestRule.setContent {
            Column {
                LoginForm(
                    isLoading = false,
                    serverErrorText = null,
                    onUserTyping = {},
                    onSubmit = { username, password ->
                        submittedUsername = username
                        submittedPassword = password
                    }
                )
            }
        }
    }

    @Test
    fun emptyForm_signInButtonIsDisabled() {
        showLoginForm()

        composeTestRule.onNodeWithTag("login_button").assertIsNotEnabled()
    }

    @Test
    fun invalidEmail_showsErrorMessage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val errorText = context.getString(R.string.error_invalid_email)

        showLoginForm()

        composeTestRule.onNodeWithTag("login_username").performTextInput("student@school")

        composeTestRule.onNodeWithTag("login_username_error", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText(errorText, useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_button").assertIsNotEnabled()
    }

    @Test
    fun shortPassword_showsErrorMessage() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val errorText = context.getString(R.string.error_password_too_short)

        showLoginForm()

        composeTestRule.onNodeWithTag("login_username").performTextInput("student@newtonhouse.co.za")
        composeTestRule.onNodeWithTag("login_password").performTextInput("123")

        composeTestRule.onNodeWithText(errorText, useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_button").assertIsNotEnabled()
    }

    @Test
    fun validDetails_enableButtonAndSubmitCleanText() {
        showLoginForm()

        composeTestRule.onNodeWithTag("login_username").performTextInput("  student@newtonhouse.co.za  ")
        composeTestRule.onNodeWithTag("login_password").performTextInput("secret1")

        composeTestRule.onNodeWithTag("login_button").assertIsEnabled()
        composeTestRule.onNodeWithTag("login_button").performClick()

        assertEquals("student@newtonhouse.co.za", submittedUsername)
        assertEquals("secret1", submittedPassword)
    }
}
