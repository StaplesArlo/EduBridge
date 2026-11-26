package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BiometricViewModel @Inject constructor(
    private val prefs: UserPreferences
) : ViewModel() {

    private val _isEnabled = MutableStateFlow(false)
    val isEnabled: StateFlow<Boolean> = _isEnabled

    init {
        loadSetting()
    }

    fun loadSetting() {
        viewModelScope.launch {
            _isEnabled.value = prefs.isBiometricEnabled()
        }
    }

    fun setEnabled(enabled: Boolean) {
        _isEnabled.value = enabled
        viewModelScope.launch {
            prefs.setBiometricEnabled(enabled)
        }
    }
}
