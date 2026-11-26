package intranet.newtonhouse.data.local

import androidx.room.TypeConverter
import java.time.Instant
import java.time.LocalTime
import intranet.newtonhouse.data.remote.model.Role
import intranet.newtonhouse.data.remote.model.AttendanceStatus
import intranet.newtonhouse.data.remote.model.NoticePriority
import intranet.newtonhouse.data.remote.model.SyncStatus

class Converters {

    // ── Instant ↔ Long (epoch millis) ─────────────────
    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.toEpochMilli()

    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilli(it) }

    // ── LocalTime ↔ String ("HH:mm") ──────────────────
    @TypeConverter
    fun fromLocalTime(value: LocalTime?): String? = value?.toString()

    @TypeConverter
    fun toLocalTime(value: String?): LocalTime? =
        value?.let { runCatching { LocalTime.parse(it) }.getOrNull() }

    // ── Role ↔ String ─────────────────────────────────
    @TypeConverter
    fun fromRole(value: Role?): String? = value?.name

    @TypeConverter
    fun toRole(value: String?): Role? =
        value?.let { Role.fromString(it) }

    // ── AttendanceStatus ↔ String ─────────────────────
    @TypeConverter
    fun fromAttendanceStatus(value: AttendanceStatus?): String? = value?.name

    @TypeConverter
    fun toAttendanceStatus(value: String?): AttendanceStatus? =
        value?.let { AttendanceStatus.fromString(it) }

    // ── NoticePriority ↔ String ───────────────────────
    @TypeConverter
    fun fromNoticePriority(value: NoticePriority?): String? = value?.name

    @TypeConverter
    fun toNoticePriority(value: String?): NoticePriority? =
        value?.let { NoticePriority.fromString(it) }

    // ── SyncStatus ↔ String ───────────────────────────
    @TypeConverter
    fun fromSyncStatus(value: SyncStatus?): String? = value?.name

    @TypeConverter
    fun toSyncStatus(value: String?): SyncStatus? =
        value?.let { SyncStatus.valueOf(it) }
}
