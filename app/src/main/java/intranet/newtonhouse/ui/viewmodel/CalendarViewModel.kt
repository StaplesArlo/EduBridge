package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.CreateEventDto
import intranet.newtonhouse.data.remote.dto.EventDto
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _events = MutableStateFlow<List<EventDto>>(emptyList())
    val events: StateFlow<List<EventDto>> = _events

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    fun loadEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val token = prefs.getAccessToken() ?: run {
                _error.value = "Not logged in"
                _isLoading.value = false
                return@launch
            }
            try {
                val response = api.getEvents("Bearer $token")
                val body = response.body()
                if (response.isSuccessful && body?.success == true) {
                    _events.value = body.data ?: emptyList()
                } else {
                    _error.value = body?.message ?: "Failed to load events"
                }
            } catch (e: IOException) {
                _error.value = "Offline — no cached events available"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun createEvent(title: String, date: String, location: String) {
        viewModelScope.launch {
            val token = prefs.getAccessToken() ?: run {
                _error.value = "Not logged in"
                return@launch
            }
            try {
                val response = api.createEvent(
                    "Bearer $token",
                    CreateEventDto(
                        title = title,
                        eventDate = date,
                        location = location
                    )
                )
                if (response.isSuccessful && response.body()?.success == true) {
                    loadEvents()
                } else {
                    _error.value = response.body()?.message ?: "Failed to create event"
                }
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
            }
        }
    }
}