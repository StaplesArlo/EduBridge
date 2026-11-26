package intranet.newtonhouse.data.mapper

import intranet.newtonhouse.data.local.entity.ClassPeriodEntity
import intranet.newtonhouse.data.remote.model.ClassPeriod
import intranet.newtonhouse.data.remote.dto.TimetableDto
import java.time.LocalTime

fun ClassPeriodEntity.toClassPeriodDomain() = ClassPeriod(
    id = periodId.toString(),
    subjectName = subjectName,
    teacherName = teacherName,
    location = location ?: "",
    dayOfWeek = dayOfWeek,
    startTime = runCatching { LocalTime.parse(startTime) }.getOrDefault(LocalTime.MIN),
    endTime = runCatching { LocalTime.parse(endTime) }.getOrDefault(LocalTime.MAX)
)

fun TimetableDto.toClassPeriodEntity() = ClassPeriodEntity(
    periodId = timetableID,
    timetableId = timetableID,
    subjectId = subjectID,
    subjectName = subjectName,
    teacherName = staffName ?: "",
    location = locationName ?: "",
    dayOfWeek = dayOfWeek,
    startTime = "08:00",
    endTime = "09:00"
)

fun TimetableDto.toClassPeriodDomain() = ClassPeriod(
    id = timetableID.toString(),
    subjectName = subjectName,
    teacherName = staffName ?: "",
    location = locationName ?: "",
    dayOfWeek = dayOfWeek,
    startTime = LocalTime.of(8, 0),
    endTime = LocalTime.of(9, 0)
)
