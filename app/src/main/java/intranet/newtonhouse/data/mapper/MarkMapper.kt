package intranet.newtonhouse.data.mapper

import intranet.newtonhouse.data.local.entity.MarkEntity
import intranet.newtonhouse.data.remote.model.Mark
import intranet.newtonhouse.data.remote.dto.MarkRecordDto
import java.time.Instant

fun MarkEntity.toMarkDomain() = Mark(
    id = markId.hashCode(),
    studentId = studentId,
    subject = subjectName,
    score = score.toInt(),
    term = academicPeriod
)

fun MarkRecordDto.toMarkDomain(studentId: Int) = Mark(
    id = resultID,
    studentId = studentId,
    subject = subject,
    score = markObtained.toInt(),
    term = assessmentName
)

fun MarkRecordDto.toMarkEntity(studentId: Int, subjectId: Int) = MarkEntity(
    markId = resultID.toString(),
    studentId = studentId,
    subjectId = subjectId,
    subjectName = subject,
    assessmentName = assessmentName,
    score = markObtained,
    academicPeriod = assessmentType.toString(),
    updatedAt = Instant.now()
)