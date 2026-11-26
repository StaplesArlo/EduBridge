package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.ConsentCurrentDto
import intranet.newtonhouse.data.remote.dto.SignConsentRequest
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class FormsViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _consents = MutableStateFlow<List<ConsentCurrentDto>>(emptyList())
    val consents: StateFlow<List<ConsentCurrentDto>> = _consents

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage

    fun loadConsents(studentId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val token = prefs.getAccessToken()
            if (token.isNullOrBlank()) {
                _error.value = "Not logged in"
                _isLoading.value = false
                return@launch
            }
            try {
                val response = api.getStudentConsents(
                    "Bearer $token",
                    studentId
                )
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    _consents.value = body.data ?: emptyList()
                } else {
                    _error.value = body?.message ?: "Failed to load consents"
                }
            } catch (e: IOException) {
                _error.value = "Offline — no cached consents available"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun signConsent(studentId: Int, consentTypeId: Int) {
        viewModelScope.launch {
            _statusMessage.value = null
            _error.value = null
            val token = prefs.getAccessToken() ?: run {
                _error.value = "Not logged in"
                return@launch
            }
            try {
                val response = api.signConsent(
                    "Bearer $token",
                    SignConsentRequest(studentId, consentTypeId, notes = null)
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    _statusMessage.value = "Consent signed successfully."
                    loadConsents(studentId)
                } else {
                    _error.value = response.body()?.message ?: "Failed to sign consent"
                }
            } catch (e: IOException) {
                _error.value = "Cannot reach server. Check connection."
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            }
        }
    }
}