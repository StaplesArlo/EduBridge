package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.TeacherContactDto
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

data class StaffUi(
    val staffId: Int,
    val fullName: String,
    val role: String,
    val email: String,
    val phone: String,
    val subjectsTaught: List<String> = emptyList(),
    val classTeacherOf: List<String> = emptyList()
)

data class StaffDirectoryUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val staff: List<StaffUi> = emptyList()
)

@HiltViewModel
class StaffDirectoryViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(StaffDirectoryUiState())
    val state: StateFlow<StaffDirectoryUiState> = _state

    fun loadStaff() {
        if (_state.value.staff.isNotEmpty()) return
        _state.value = _state.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _state.value = _state.value.copy(isLoading = false, error = "Not logged in")
                    return@launch
                }

                // CHANGED: Now calling getContacts instead of getStaff
                val response = api.getContacts("Bearer $token")
                val body = response.body()

                if (!response.isSuccessful || body?.success != true) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        error = body?.message ?: "Failed to load contacts (HTTP ${response.code()})"
                    )
                    return@launch
                }

                val dtos = body.data.orEmpty()
                val staffList = dtos.map { it.toUi() }
                _state.value = StaffDirectoryUiState(isLoading = false, staff = staffList)
            } catch (e: IOException) {
                _state.value = _state.value.copy(isLoading = false, error = "Cannot reach server. Check your connection.")
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message ?: "Failed to load staff")
            }
        }
    }

    // CHANGED: Maps TeacherContactDto instead of StaffDto
    private fun TeacherContactDto.toUi() = StaffUi(
        staffId = staffID,
        fullName = fullname ?: "Staff Member",
        role = userRole ?: "Teacher",
        email = email ?: "N/A",
        phone = contactNumber ?: "N/A",
        subjectsTaught = subjectsTaught,
        classTeacherOf = classTeacherOf
    )
}