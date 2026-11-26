package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.util.LanguageHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class AppPreferencesViewModel @Inject constructor(
    private val prefs: UserPreferences
) : ViewModel() {

    private val _languageCode = MutableStateFlow(LanguageHelper.ENGLISH)
    val languageCode: StateFlow<String> = _languageCode

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled

    init {
        val savedLanguage = runBlocking { prefs.getLanguage() }
        if (LanguageHelper.isSupported(savedLanguage)) {
            _languageCode.value = savedLanguage
        } else {
            _languageCode.value = LanguageHelper.ENGLISH
        }

        viewModelScope.launch {
            _notificationsEnabled.value = prefs.isNotificationsEnabled()
        }
    }

    fun changeLanguage(newLanguageCode: String) {
        if (LanguageHelper.isSupported(newLanguageCode) == false) {
            return
        }

        _languageCode.value = newLanguageCode

        viewModelScope.launch {
            prefs.setLanguage(newLanguageCode)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        _notificationsEnabled.value = enabled

        viewModelScope.launch {
            prefs.setNotificationsEnabled(enabled)
        }
    }
}
