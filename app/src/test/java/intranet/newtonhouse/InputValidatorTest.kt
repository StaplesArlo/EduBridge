package intranet.newtonhouse

import intranet.newtonhouse.util.InputValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorTest {

    @Test
    fun validEmail_isAccepted() {
        assertTrue(InputValidator.isValidEmail("student@newtonhouse.co.za"))
        assertNull(InputValidator.getUsernameError("student@newtonhouse.co.za"))
    }

    @Test
    fun invalidEmail_showsEmailError() {
        assertFalse(InputValidator.isValidEmail("student@school"))
        assertEquals(R.string.error_invalid_email, InputValidator.getUsernameError("student@school"))
        assertEquals(R.string.error_invalid_email, InputValidator.getUsernameError("@newtonhouse.co.za"))
    }

    @Test
    fun emptyUsername_isRequired() {
        assertEquals(R.string.error_field_required, InputValidator.getUsernameError(""))
        assertEquals(R.string.error_field_required, InputValidator.getUsernameError("   "))
    }

    @Test
    fun shortUsername_showsError() {
        assertEquals(R.string.error_username_too_short, InputValidator.getUsernameError("ab"))
        assertNull(InputValidator.getUsernameError("abc"))
    }

    @Test
    fun shortPassword_showsError() {
        assertEquals(R.string.error_field_required, InputValidator.getPasswordError(""))
        assertEquals(R.string.error_password_too_short, InputValidator.getPasswordError("12345"))
        assertNull(InputValidator.getPasswordError("123456"))
    }

    @Test
    fun newPassword_needsEightCharacters() {
        assertEquals(R.string.error_new_password_too_short, InputValidator.getNewPasswordError("1234567"))
        assertNull(InputValidator.getNewPasswordError("12345678"))
    }

    @Test
    fun loginForm_isOnlyValidWhenBothFieldsAreValid() {
        assertFalse(InputValidator.isLoginFormValid("", ""))
        assertFalse(InputValidator.isLoginFormValid("student@school", "secret1"))
        assertFalse(InputValidator.isLoginFormValid("student@newtonhouse.co.za", "123"))
        assertTrue(InputValidator.isLoginFormValid("student@newtonhouse.co.za", "secret1"))
    }

    @Test
    fun longInput_isTruncated() {
        val longText = "a".repeat(150)
        val result = InputValidator.truncate(longText, InputValidator.MAX_USERNAME_LENGTH)
        assertEquals(InputValidator.MAX_USERNAME_LENGTH, result.length)
        assertEquals("short", InputValidator.truncate("short", 10))
    }

    @Test
    fun specialCharacters_areAllowedButSanitized() {
        assertEquals("o'brien-smith", InputValidator.sanitize("  o'brien-smith  "))
        assertEquals("scriptalert", InputValidator.sanitize("<script>alert"))
        assertEquals("name", InputValidator.sanitize("na\u0000me"))
    }
}
