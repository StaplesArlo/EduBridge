package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.R
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.MarkRecordDto
import intranet.newtonhouse.util.OfflineCache
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SubjectProgress(
    val subjectName: String,
    val averagePercentage: Float,
    val assessmentNames: List<String>,
    val assessmentPercentages: List<Float>
)

data class ProgressUiState(
    val isLoading: Boolean = false,
    val errorMessageId: Int? = null,
    val isOffline: Boolean = false,
    val subjects: List<SubjectProgress> = emptyList(),
    val overallAverage: Float = 0f
)

@HiltViewModel
class ProgressViewModel @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences,
    private val offlineCache: OfflineCache
) : ViewModel() {

    private val _state = MutableStateFlow(ProgressUiState())
    val state: StateFlow<ProgressUiState> = _state

    fun loadProgress(studentId: Int, isOnline: Boolean) {
        if (studentId <= 0) {
            _state.value = ProgressUiState(errorMessageId = R.string.progress_no_student)
            return
        }

        if (isOnline == false) {
            showCachedMarksOrError(studentId, R.string.state_no_connection)
            return
        }

        _state.value = ProgressUiState(isLoading = true)

        viewModelScope.launch {
            try {
                val token = prefs.getAccessToken()
                if (token.isNullOrBlank()) {
                    _state.value = ProgressUiState(errorMessageId = R.string.error_not_logged_in)
                    return@launch
                }

                val response = api.getStudentMarks("Bearer $token", studentId)
                val body = response.body()

                if (response.isSuccessful && body != null && body.success) {
                    var marks = body.data
                    if (marks == null) {
                        marks = emptyList()
                    }

                    offlineCache.saveMarks(studentId, marks)
                    _state.value = buildState(marks, false)
                } else {
                    showCachedMarksOrError(studentId, R.string.error_loading_marks)
                }
            } catch (e: Exception) {
                showCachedMarksOrError(studentId, R.string.error_network_unavailable)
            }
        }
    }

    private fun showCachedMarksOrError(studentId: Int, errorMessageId: Int) {
        val cachedMarks = offlineCache.loadMarks(studentId)

        if (cachedMarks.isNotEmpty()) {
            _state.value = buildState(cachedMarks, true)
        } else {
            _state.value = ProgressUiState(errorMessageId = errorMessageId)
        }
    }

    fun getPercentage(mark: MarkRecordDto): Float {
        if (mark.percentage > 0.0) {
            return mark.percentage.toFloat()
        }

        if (mark.totalMarks <= 0.0) {
            return 0f
        }

        val percentage = (mark.markObtained / mark.totalMarks) * 100.0
        return percentage.toFloat()
    }

    private fun buildState(marks: List<MarkRecordDto>, isOffline: Boolean): ProgressUiState {
        val subjectNames = mutableListOf<String>()
        for (mark in marks) {
            if (subjectNames.contains(mark.subject) == false) {
                subjectNames.add(mark.subject)
            }
        }

        val subjects = mutableListOf<SubjectProgress>()
        var totalOfAllPercentages = 0f
        var numberOfMarks = 0

        for (subjectName in subjectNames) {
            val marksForSubject = mutableListOf<MarkRecordDto>()
            for (mark in marks) {
                if (mark.subject == subjectName) {
                    marksForSubject.add(mark)
                }
            }

            val sortedMarks = marksForSubject.sortedBy { mark -> mark.dateRecorded }

            val assessmentNames = mutableListOf<String>()
            val assessmentPercentages = mutableListOf<Float>()
            var subjectTotal = 0f

            for (mark in sortedMarks) {
                val percentage = getPercentage(mark)
                assessmentNames.add(mark.assessmentName)
                assessmentPercentages.add(percentage)
                subjectTotal = subjectTotal + percentage
                totalOfAllPercentages = totalOfAllPercentages + percentage
                numberOfMarks = numberOfMarks + 1
            }

            var subjectAverage = 0f
            if (sortedMarks.isNotEmpty()) {
                subjectAverage = subjectTotal / sortedMarks.size
            }

            subjects.add(
                SubjectProgress(
                    subjectName = subjectName,
                    averagePercentage = subjectAverage,
                    assessmentNames = assessmentNames,
                    assessmentPercentages = assessmentPercentages
                )
            )
        }

        var overallAverage = 0f
        if (numberOfMarks > 0) {
            overallAverage = totalOfAllPercentages / numberOfMarks
        }

        return ProgressUiState(
            isOffline = isOffline,
            subjects = subjects,
            overallAverage = overallAverage
        )
    }
}
