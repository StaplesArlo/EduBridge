package intranet.newtonhouse.data.mapper

import intranet.newtonhouse.data.local.entity.TimetableEntity
import intranet.newtonhouse.data.remote.model.Timetable
import intranet.newtonhouse.data.remote.dto.TimetableDto
import intranet.newtonhouse.data.remote.model.ClassPeriod

fun TimetableEntity.toTimetableDomain(periods: List<ClassPeriod>) = Timetable(
    id = timetableId,
    studentId = studentId,
    academicYear = academicYear,
    term = term,
    periods = periods
)

fun TimetableDto.toTimetableEntity(
    studentId: Int,
    academicYear: Int,
    term: Int
) = TimetableEntity(
    timetableId = timetableID,
    studentId = studentId,
    academicYear = academicYear,
    term = term
)

fun TimetableDto.toTimetableDomain(
    studentId: Int,
    academicYear: Int,
    term: Int,
    periods: List<ClassPeriod>) = Timetable(
    id = timetableID,
    studentId = studentId,
    academicYear = academicYear,
    term = term,
    periods = periods
)
