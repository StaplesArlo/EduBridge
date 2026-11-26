package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.LocationDto
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class LocationsViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _locations = MutableStateFlow<List<LocationDto>>(emptyList())
    val locations: StateFlow<List<LocationDto>> = _locations

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadLocations() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val token = prefs.getAccessToken() ?: run {
                _error.value = "Not logged in"
                _isLoading.value = false
                return@launch
            }
            try {
                val response = api.getLocations("Bearer $token")
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    _locations.value = body.data ?: emptyList()
                } else {
                    _error.value = body?.message ?: "Failed to load locations"
                }
            } catch (e: IOException) {
                _error.value = "Offline — no cached locations available"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            }
            _isLoading.value = false
        }
    }
}