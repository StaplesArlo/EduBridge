package intranet.newtonhouse.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import intranet.newtonhouse.data.remote.model.Notice
import intranet.newtonhouse.data.remote.model.Student
import intranet.newtonhouse.data.repository.*
import intranet.newtonhouse.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.emptyList
import kotlin.collections.isNotEmpty
import kotlin.collections.map
import kotlin.collections.take

data class DashboardStats(
    val attendanceRate: Double = 0.0,
    val overallAverage: Double = 0.0,
    val students: Int = 0,
    val unreadNotices: Int = 0
)

data class DashboardUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val stats: DashboardStats = DashboardStats(),
    val recentNotices: List<Notice> = emptyList(),
    val subjectBreakdown: Map<String, Double> = emptyMap(),
    val children: List<Student> = emptyList(),
    val selectedChildId: Int? = null
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val academicRepository: AcademicRepo,
    private val communicationRepository: CommunicationRepo,
    private val studentRepository: StudentRepo
) : ViewModel() {

    private val _state = MutableStateFlow(DashboardUiState())
    val state: StateFlow<DashboardUiState> = _state

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        _state.value = _state.value.copy(isLoading = true, error = null)

        viewModelScope.launch {
            try {
                // 1. Load children (for parents)
                val studentsResult = studentRepository.refreshStudents()
                val children = if (studentsResult is Resource.Success) studentsResult.data else emptyList()

                val selectedChild = children.firstOrNull()
                val selectedChildId = selectedChild?.id

                // 2. Load marks for the selected child (if any)
                val marks = if (selectedChildId != null) {
                    val marksResult = academicRepository.refreshMarks(selectedChildId)
                    if (marksResult is Resource.Success) marksResult.data else emptyList()
                } else emptyList()

                // 3. Load notices
                val noticesResult = communicationRepository.refreshNotices()
                val notices: List<Notice> =
                    if (noticesResult is Resource.Success) noticesResult.data else emptyList()

                // 4. Compute stats
                val overallAverage = if (marks.isNotEmpty()) marks.map { it.score }.average() else 0.0
                val subjectBreakdown = marks
                    .groupBy { it.subject }
                    .mapValues { (_, marksList) -> marksList.map { it.score }.average() }

                _state.value = DashboardUiState(
                    isLoading = false,
                    stats = DashboardStats(
                        attendanceRate = 0.0,   // TODO: wire to AttendanceRepository when you add it
                        overallAverage = overallAverage,
                        students = children.size,
                        unreadNotices = notices.count { !it.isRead }
                    ),
                    recentNotices = notices.take(5),
                    subjectBreakdown = subjectBreakdown,
                    children = children,
                    selectedChildId = selectedChildId
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load dashboard"
                )
            }
        }
    }

    fun selectChild(studentId: Int) {
        _state.value = _state.value.copy(selectedChildId = studentId)
        // Optionally reload marks for the new child:
        viewModelScope.launch {
            val marksResult = academicRepository.refreshMarks(studentId)
            if (marksResult is Resource.Success) {
                val marks = marksResult.data
                val overallAverage = if (marks.isNotEmpty()) marks.map { it.score }.average() else 0.0
                val subjectBreakdown = marks
                    .groupBy { it.subject }
                    .mapValues { (_, marksList) -> marksList.map { it.score }.average() }
                _state.value = _state.value.copy(
                    stats = _state.value.stats.copy(overallAverage = overallAverage),
                    subjectBreakdown = subjectBreakdown
                )
            }
        }
    }
}