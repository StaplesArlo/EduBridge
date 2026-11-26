package intranet.newtonhouse.data.remote.model

import java.time.Instant
import java.time.LocalTime

// ============================================================
// ENUMS
// ============================================================

enum class Role {
    ADMIN, TEACHER, HEAD_OF_DEPARTMENT, PARENT, STUDENT, UNKNOWN;

    companion object {
        fun fromString(value: String?): Role = when (value?.trim()?.replace(" ", "")) {
            "Admin"            -> ADMIN
            "Teacher"          -> TEACHER
            "HeadOfDepartment" -> HEAD_OF_DEPARTMENT
            "Parent"           -> PARENT
            "Student"          -> STUDENT
            else               -> UNKNOWN
        }
    }
}

enum class AttendanceStatus {
    PRESENT, ABSENT, LATE, EXCUSED;

    companion object {
        fun fromString(value: String?): AttendanceStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: ABSENT
    }
}

enum class NoticePriority {
    HIGH, MEDIUM, LOW;

    companion object {
        fun fromString(value: String?): NoticePriority =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: MEDIUM
    }
}

enum class SyncStatus {
    PENDING, SUCCESS, FAILED;

    companion object {
        fun fromString(value: String?): SyncStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: PENDING
    }
}

// ============================================================
// USER & AUTH
// ============================================================

data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val role: Role,
    val language: String = "en"
)

// ============================================================
// STUDENT
// ============================================================

data class Student(
    val id: Int,
    val name: String,
    val grade: String,
    val school: String = ""
)

// ============================================================
// ACADEMIC
// ============================================================

data class Mark(
    val id: Int,
    val studentId: Int,
    val subject: String,
    val score: Int,
    val term: String
)

data class Attendance(
    val id: Int,
    val studentId: Int,
    val date: String,
    val status: AttendanceStatus,
    val notes: String? = null
)

data class ClassPeriod(
    val id: String,
    val subjectName: String,
    val teacherName: String,
    val location: String? = null,
    val dayOfWeek: Int,
    val startTime: LocalTime,
    val endTime: LocalTime
) {
    val timeRange: String
        get() = "${startTime} – ${endTime}"

    val durationMinutes: Long
        get() = java.time.Duration.between(startTime, endTime).toMinutes()
}

data class Timetable(
    val id: Int,
    val studentId: Int,
    val academicYear: Int,
    val term: Int,
    val periods: List<ClassPeriod> = emptyList()
) {
    fun periodsForDay(dayOfWeek: Int): List<ClassPeriod> =
        periods.filter { it.dayOfWeek == dayOfWeek }.sortedBy { it.startTime }

    fun byDay(): Map<Int, List<ClassPeriod>> =
        periods.groupBy { it.dayOfWeek }
            .toSortedMap()
            .mapValues { (_, list) -> list.sortedBy { it.startTime } }
}

// ============================================================
// NOTICES
// ============================================================

data class Notice(
    val id: Int,
    val title: String,
    val body: String,
    val audienceRole: String? = null,
    val gradeId: String? = null,
    val publishedAt: Instant,
    val expiresAt: Instant? = null,
    val isRead: Boolean = false
) {
    val isExpired: Boolean
        get() = expiresAt?.let { it.isBefore(Instant.now()) } == true

    val isBroadcast: Boolean
        get() = audienceRole == null && gradeId == null
}

// ============================================================
// MESSAGES
// ============================================================

data class Message(
    val id: Int,
    val senderName: String,
    val subject: String,
    val body: String,
    val sentAt: Instant,
    val readAt: Instant? = null
) {
    val isUnread: Boolean
        get() = readAt == null

    val preview: String
        get() = body.take(80).let { if (body.length > 80) "$it…" else it }
}
// ← THIS was the missing brace. Message is now closed.

// ============================================================
// SETTINGS
// ============================================================

data class Settings(
    val userId: Int,
    val language: String = "en",
    val notificationEnabled: Boolean = true,
    val biometricEnabled: Boolean = false,
    val darkModeEnabled: Boolean = false,
    val weatherCity: String = "Johannesburg",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isCustomised: Boolean
        get() = language != "en" ||
                !notificationEnabled ||
                biometricEnabled ||
                darkModeEnabled ||
                weatherCity != "Johannesburg"

    companion object {
        fun default(userId: Int): Settings = Settings(userId = userId)

        val SUPPORTED_LANGUAGES: List<LanguageOption> = listOf(
            LanguageOption("en", "English"),
            LanguageOption("af", "Afrikaans"),
            LanguageOption("zu", "isiZulu")
        )
    }
}

data class IncidentItem(
    val id: Int,
    val studentName: String,
    val severity: String,
    val description: String,
    val category: String,
    val occurredAt: String
)

data class LanguageOption(
    val code: String,
    val displayName: String
)