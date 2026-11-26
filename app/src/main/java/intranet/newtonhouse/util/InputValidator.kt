package intranet.newtonhouse.util

import intranet.newtonhouse.R

object InputValidator {

    const val MAX_USERNAME_LENGTH = 100
    const val MAX_PASSWORD_LENGTH = 64
    const val MIN_USERNAME_LENGTH = 3
    const val MIN_PASSWORD_LENGTH = 6
    const val MIN_NEW_PASSWORD_LENGTH = 8

    private val emailPattern = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(text: String): Boolean {
        val cleanText = text.trim()
        return emailPattern.matches(cleanText)
    }

    fun looksLikeEmail(text: String): Boolean {
        return text.contains("@")
    }

    fun truncate(text: String, maxLength: Int): String {
        if (text.length > maxLength) {
            return text.substring(0, maxLength)
        }
        return text
    }

    fun sanitize(text: String): String {
        val result = StringBuilder()

        for (character in text) {
            if (character.isISOControl()) {
                continue
            }
            if (character == '<' || character == '>') {
                continue
            }
            result.append(character)
        }

        return result.toString().trim()
    }

    fun getUsernameError(usernameOrEmail: String): Int? {
        val cleanText = sanitize(usernameOrEmail)

        if (cleanText.isEmpty()) {
            return R.string.error_field_required
        }

        if (looksLikeEmail(cleanText)) {
            if (isValidEmail(cleanText) == false) {
                return R.string.error_invalid_email
            }
            return null
        }

        if (cleanText.length < MIN_USERNAME_LENGTH) {
            return R.string.error_username_too_short
        }

        return null
    }

    fun getPasswordError(password: String): Int? {
        if (password.isEmpty()) {
            return R.string.error_field_required
        }

        if (password.length < MIN_PASSWORD_LENGTH) {
            return R.string.error_password_too_short
        }

        return null
    }

    fun getNewPasswordError(password: String): Int? {
        if (password.isEmpty()) {
            return R.string.error_field_required
        }

        if (password.length < MIN_NEW_PASSWORD_LENGTH) {
            return R.string.error_new_password_too_short
        }

        return null
    }

    fun isLoginFormValid(usernameOrEmail: String, password: String): Boolean {
        if (getUsernameError(usernameOrEmail) != null) {
            return false
        }
        if (getPasswordError(password) != null) {
            return false
        }
        return true
    }
}
