package intranet.newtonhouse.data.mapper

import intranet.newtonhouse.data.local.entity.StudentEntity
import intranet.newtonhouse.data.remote.model.Student
import intranet.newtonhouse.data.remote.dto.StudentDto

// ============================================================
// Entity → Domain
// ============================================================
fun StudentEntity.toDomain(): Student = Student(
    id     = studentId,
    name   = "$firstName $lastName".trim().ifBlank { "Student #$studentId" },
    grade  = gradeId.toString(),
    school = schoolId.toString()
)

// ============================================================
// Domain → Entity
// ============================================================
fun Student.toEntity(): StudentEntity = StudentEntity(
    studentId     = id,
    userId        = null,
    schoolId      = school.toIntOrNull() ?: 0,
    gradeId       = grade.toIntOrNull() ?: 0,
    firstName     = name.substringBefore(" ", name).ifBlank { "" },
    lastName      = name.substringAfter(" ", ""),
    studentNumber = "",
    active        = true
)

// ============================================================
// DTO → Entity  (used by repo.refreshStudents)
// ============================================================
fun StudentDto.toEntity(): StudentEntity = StudentEntity(
    studentId     = studentID,
    userId        = userID,
    schoolId      = classID,                              // closest available int
    gradeId       = gradeID,
    firstName     = firstname ?: "",
    lastName      = lastname ?: "",
    studentNumber = studentNumber ?: "",
    active        = isActive
)

// ============================================================
// DTO → Domain  (used by repo.createStudentWithParent return)
// ============================================================
fun StudentDto.toDomain(): Student = Student(
    id     = studentID,
    name   = fullname
        ?: listOfNotNull(firstname, lastname)
            .joinToString(" ")
            .trim()
            .ifBlank { "Student #$studentID" },
    grade  = gradeLevel ?: gradeID.toString(),
    school = classSymbol ?: ""
)