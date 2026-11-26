package intranet.newtonhouse.data.mapper

import intranet.newtonhouse.data.local.entity.AttendanceEntity
import intranet.newtonhouse.data.remote.model.Attendance
import intranet.newtonhouse.data.remote.model.AttendanceStatus
import intranet.newtonhouse.data.remote.dto.*
import java.time.Instant

fun AttendanceEntity.toAttendanceDomain() = Attendance(
    id = attendanceId,
    studentId = studentId,
    date = date,
    status = status,
    notes = notes
)

fun Attendance.toAttendanceEntity() = AttendanceEntity(
    attendanceId = id,
    studentId = studentId,
    date = date,
    status = status,
    notes = notes,
    updatedAt = Instant.now()
)

fun AttendanceDto.toAttendanceDomain() = Attendance(
    id = attendanceID,
    studentId = studentID,
    date = attendanceDate,
    status = AttendanceStatus.fromString(statusCode),
    notes = notes
)

fun AttendanceDto.toAttendanceEntity() = AttendanceEntity(
    attendanceId = attendanceID,
    studentId = studentID,
    date = attendanceDate,
    status = AttendanceStatus.fromString(statusCode),
    notes = notes,
    updatedAt = Instant.now()
)