package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.AssessmentItemDto
import intranet.newtonhouse.data.remote.dto.MarkRecordDto
import intranet.newtonhouse.data.remote.dto.SubjectSummaryDto
import intranet.newtonhouse.data.UserPreferences
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

data class AcademicUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val marks: List<MarkRecordDto> = emptyList(),
    val assessments: List<AssessmentItemDto> = emptyList(),
    val subjects: List<SubjectSummaryDto> = emptyList(), // <-- NEW
    val studentId: Int = 0
)

@HiltViewModel
class AcademicViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(AcademicUiState())
    val state: StateFlow<AcademicUiState> = _state

    fun load(studentId: Int) {
        if (_state.value.studentId == studentId && _state.value.marks.isNotEmpty()) return
        _state.value = _state.value.copy(isLoading = true, error = null, studentId = studentId)

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _state.value = _state.value.copy(isLoading = false, error = "Not logged in")
                    return@launch
                }

                // We use async here to fetch Marks, Assessments, and Subjects at the exact same time (faster loading)
                val marksDeferred = async { api.getStudentMarks("Bearer $token", studentId) }
                val assessmentsDeferred = async { api.getStudentAssessments("Bearer $token", studentId) }
                val subjectsDeferred = async { api.getStudentSubjects("Bearer $token", studentId) }

                val marks = marksDeferred.await().body()?.data.orEmpty()
                val assessments = assessmentsDeferred.await().body()?.data.orEmpty()
                val subjects = subjectsDeferred.await().body()?.data.orEmpty() // <-- NEW

                _state.value = AcademicUiState(
                    isLoading = false,
                    marks = marks,
                    assessments = assessments,
                    subjects = subjects, // <-- NEW
                    studentId = studentId
                )
            } catch (e: IOException) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = "Cannot reach server. Check connection."
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load academic data"
                )
            }
        }
    }
}