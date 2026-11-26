package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.R
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.EventDto
import intranet.newtonhouse.util.OfflineCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EventsUiState(
    val isLoading: Boolean = false,
    val errorMessageId: Int? = null,
    val isOffline: Boolean = false,
    val events: List<EventDto> = emptyList()
)

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences,
    private val offlineCache: OfflineCache
) : ViewModel() {

    private val _state = MutableStateFlow(EventsUiState())
    val state: StateFlow<EventsUiState> = _state

    fun loadEvents(isOnline: Boolean) {
        if (isOnline == false) {
            showCachedEventsOrError(R.string.state_no_connection)
            return
        }

        _state.value = EventsUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _state.value = EventsUiState(errorMessageId = R.string.error_not_logged_in)
                    return@launch
                }

                val response = api.getEvents("Bearer $token")
                val body = response.body()

                if (response.isSuccessful && body != null && body.success) {
                    var events = body.data
                    if (events == null) {
                        events = emptyList()
                    }

                    offlineCache.saveEvents(events)
                    _state.value = EventsUiState(events = sortByDate(events))
                } else {
                    showCachedEventsOrError(R.string.error_loading_events)
                }
            } catch (e: Exception) {
                showCachedEventsOrError(R.string.error_network_unavailable)
            }
        }
    }

    private fun showCachedEventsOrError(errorMessageId: Int) {
        val cachedEvents = offlineCache.loadEvents()

        if (cachedEvents.isNotEmpty()) {
            _state.value = EventsUiState(isOffline = true, events = sortByDate(cachedEvents))
        } else {
            _state.value = EventsUiState(errorMessageId = errorMessageId)
        }
    }

    private fun sortByDate(events: List<EventDto>): List<EventDto> {
        return events.sortedBy { event -> event.eventDate }
    }
}
