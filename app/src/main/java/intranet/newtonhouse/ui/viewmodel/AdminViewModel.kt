package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.ClassTeacherAssignmentDto
import intranet.newtonhouse.data.remote.dto.CreateStudentWithParentRequest
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

data class AdminUiState(
    val isEnrolling: Boolean = false,
    val isAssigning: Boolean = false,
    val enrolFeedback: String? = null,
    val assignFeedback: String? = null,
    val error: String? = null
)

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(AdminUiState())
    val state: StateFlow<AdminUiState> = _state

    fun enrolStudent(request: CreateStudentWithParentRequest) {
        _state.value = _state.value.copy(isEnrolling = true, enrolFeedback = null, error = null)

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _state.value = _state.value.copy(isEnrolling = false, error = "Not logged in")
                    return@launch
                }

                val response = api.createStudentWithParent("Bearer $token", request)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    _state.value = _state.value.copy(
                        isEnrolling = false,
                        enrolFeedback = body.message ?: "Student enrolled successfully."
                    )
                } else {
                    _state.value = _state.value.copy(
                        isEnrolling = false,
                        error = body?.message ?: "Failed to enrol student (HTTP ${response.code()})"
                    )
                }
            } catch (e: IOException) {
                _state.value = _state.value.copy(
                    isEnrolling = false,
                    error = "Cannot reach server. Check connection."
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isEnrolling = false,
                    error = e.message ?: "Enrol failed"
                )
            }
        }
    }

    fun assignClassTeacher(staffId: Int, classId: Int) {
        _state.value = _state.value.copy(isAssigning = true, assignFeedback = null, error = null)

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _state.value = _state.value.copy(isAssigning = false, error = "Not logged in")
                    return@launch
                }

                val request = ClassTeacherAssignmentDto(staffID = staffId, classID = classId)
                val response = api.assignClassTeacher("Bearer $token", request)
                val body = response.body()

                if (response.isSuccessful && body?.success == true) {
                    _state.value = _state.value.copy(
                        isAssigning = false,
                        assignFeedback = body.message ?: "Teacher assigned successfully."
                    )
                } else {
                    _state.value = _state.value.copy(
                        isAssigning = false,
                        error = body?.message ?: "Failed to assign teacher (HTTP ${response.code()})"
                    )
                }
            } catch (e: IOException) {
                _state.value = _state.value.copy(
                    isAssigning = false,
                    error = "Cannot reach server. Check connection."
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isAssigning = false,
                    error = e.message ?: "Assignment failed"
                )
            }
        }
    }
    fun resetFeedback() {
        _state.value = _state.value.copy(
            enrolFeedback = null,
            assignFeedback = null,
            error = null
        )
    }
}