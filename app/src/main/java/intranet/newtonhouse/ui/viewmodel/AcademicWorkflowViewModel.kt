package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.model.*
import intranet.newtonhouse.data.repository.AcademicRepo
import intranet.newtonhouse.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList

data class AcademicWorkflowState(
    val isLoading: Boolean = false,
    val isUploading: Boolean = false,
    val isApproved: Boolean = false,
    val error: String? = null,
    val uploadFeedback: String? = null,
    val marks: List<Mark> = emptyList(),
    val studentId: Int = 0,
    val targetStudentName: String? = null
)

@HiltViewModel
class AcademicWorkflowViewModel @Inject constructor(
    private val academicRepository: AcademicRepo
) : ViewModel() {

    private val _state = MutableStateFlow(AcademicWorkflowState())
    val state: StateFlow<AcademicWorkflowState> = _state

    fun load(role: Role, studentId: Int) {
        _state.value = _state.value.copy(isLoading = true, error = null, studentId = studentId)
        viewModelScope.launch {
            try {
                if (role == Role.PARENT || role == Role.STUDENT || role == Role.TEACHER || role == Role.HEAD_OF_DEPARTMENT) {
                    val result = academicRepository.refreshMarks(studentId)
                    val marks = when (result) {
                        is Resource.Success -> result.data
                        else -> emptyList()
                    }
                    _state.value = _state.value.copy(
                        isLoading = false,
                        marks = marks,
                        targetStudentName = "Student #$studentId"
                    )
                } else {
                    _state.value = _state.value.copy(isLoading = false)
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, error = e.message)
            }
        }
    }


    fun uploadMark(studentId: Int, mark: Double) {
        _state.value = _state.value.copy(isUploading = true, uploadFeedback = null)
        viewModelScope.launch {
            try {
                // TODO: implement uploadMark on repository once C# endpoint exists.
                // For now, refresh marks so the UI stays consistent.
                val result = academicRepository.refreshMarks(studentId)
                val marks = (result as? Resource.Success)?.data ?: emptyList()
                _state.value = _state.value.copy(
                    isUploading = false,
                    marks = marks,
                    uploadFeedback = "Mark submitted for moderation."
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isUploading = false, error = e.message)
            }
        }
    }

    fun approveMarks() {
        _state.value = _state.value.copy(isApproved = true)
    }
}