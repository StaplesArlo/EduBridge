package intranet.newtonhouse.data.remote.dto
 import com.google.gson.annotations.SerializedName

// ═══════════════════════════════════════════════════════════════
// ApiResponse.cs — generic wrapper for all C# responses
// ═══════════════════════════════════════════════════════════════
    data class ApiResponse<T>(
        @SerializedName("success") val success: Boolean,
        @SerializedName("message") val message: String?,
        @SerializedName("data")    val data: T?,
        @SerializedName("errors")  val errors: List<String> = emptyList()
    )

// ═══════════════════════════════════════════════════════════════
// Auth.cs — AppUserDto, LoginDto, AuthResultDto
// ═══════════════════════════════════════════════════════════════

    // C#: LoginDto
    data class LoginRequest(
        @SerializedName("username")        val username: String,
        @SerializedName("password")        val password: String
    )

    // C#: AuthResultDto
    data class LoginResponse(
        @SerializedName("user")      val user: AppUserDto,
        @SerializedName("token")     val token: String,
        @SerializedName("expiresAt") val expiresAt: String
    )

    // C#: AppUserDto
    data class AppUserDto(
        @SerializedName("userID")      val userID: Int,
        @SerializedName("username")    val username: String,
        @SerializedName("firstname")   val firstname: String,
        @SerializedName("lastname")    val lastname: String,
        @SerializedName("fullName")    val fullName: String,
        @SerializedName("email")       val email: String,
        @SerializedName("userRole")    val userRole: String,
        @SerializedName("isActive")    val isActive: Boolean,
        @SerializedName("dateCreated") val dateCreated: String,
        @SerializedName("modifiedAt")  val modifiedAt: String? = null
    )

// ═══════════════════════════════════════════════════════════════
// StudentDtos.cs
// ═══════════════════════════════════════════════════════════════

    // C#: StudentAddressDto
    data class StudentAddressDto(
        @SerializedName("addressID")   val addressID: Int,
        @SerializedName("parentID")    val parentID: Int,
        @SerializedName("addressType") val addressType: String?,
        @SerializedName("line1")       val line1: String?,
        @SerializedName("line2")       val line2: String?,
        @SerializedName("suburb")      val suburb: String?,
        @SerializedName("city")        val city: String?,
        @SerializedName("province")    val province: String?,
        @SerializedName("postalCode")  val postalCode: String?,
        @SerializedName("country")     val country: String?,
        @SerializedName("isPrimary")   val isPrimary: Boolean
    )

    // C#: StudentDto
    data class StudentDto(
        @SerializedName("studentID")      val studentID: Int,
        @SerializedName("userID")         val userID: Int,
        @SerializedName("studentNumber")  val studentNumber: String?,
        @SerializedName("firstname")      val firstname: String?,
        @SerializedName("lastname")       val lastname: String?,
        @SerializedName("fullname")       val fullname: String?,
        @SerializedName("email")          val email: String?,
        @SerializedName("classID")        val classID: Int,
        @SerializedName("classSymbol")    val classSymbol: String?,
        @SerializedName("gradeID")        val gradeID: Int,
        @SerializedName("gradeLevel")     val gradeLevel: String?,
        @SerializedName("classTeacher")   val classTeacher: String?,
        @SerializedName("dob")            val dob: String?,
        @SerializedName("enrolmentDate")  val enrolmentDate: String?,
        @SerializedName("idNumber")       val idNumber: String?,
        @SerializedName("gender")         val gender: String?,
        @SerializedName("ethnicity")      val ethnicity: String?,
        @SerializedName("homeLanguage")   val homeLanguage: String?,
        @SerializedName("medicalAlert")   val medicalAlert: String?,
        @SerializedName("emergencyName")  val emergencyName: String?,
        @SerializedName("emergencyPhone") val emergencyPhone: String?,
        @SerializedName("wellnessFlag")   val wellnessFlag: Boolean = false,
        @SerializedName("isActive")       val isActive: Boolean = true,
        @SerializedName("attendanceRate") val attendanceRate: Double? = null,
        @SerializedName("addresses")      val addresses: List<StudentAddressDto> = emptyList(),
        @SerializedName("age")            val age: Int = 0
    )

// ═══════════════════════════════════════════════════════════════
// TeacherDtos.cs
// ═══════════════════════════════════════════════════════════════

    // C#: StaffDto
    data class StaffDto(
        @SerializedName("staffID")       val staffID: Int,
        @SerializedName("userID")        val userID: Int,
        @SerializedName("firstname")     val firstname: String?,
        @SerializedName("lastname")      val lastname: String?,
        @SerializedName("fullname")      val fullname: String?,
        @SerializedName("email")         val email: String?,
        @SerializedName("userRole")      val userRole: String?,
        @SerializedName("contactNumber") val contactNumber: String?,
        @SerializedName("createdAt")     val createdAt: String?,
        @SerializedName("modifiedAt")    val modifiedAt: String?,
        @SerializedName("isActive")      val isActive: Boolean = true
    )

    // C#: TeacherContactDto
    data class TeacherContactDto(
        @SerializedName("staffID")        val staffID: Int,
        @SerializedName("fullname")       val fullname: String,
        @SerializedName("userRole")       val userRole: String?,
        @SerializedName("email")          val email: String?,
        @SerializedName("contactNumber")  val contactNumber: String?,
        @SerializedName("classTeacherOf") val classTeacherOf: List<String> = emptyList(),
        @SerializedName("subjectsTaught") val subjectsTaught: List<String> = emptyList()
    )

// ═══════════════════════════════════════════════════════════════
// ParentDto.cs
// ═══════════════════════════════════════════════════════════════

    // C#: ParentAddressDto
    data class ParentAddressDto(
        @SerializedName("addressID")   val addressID: Int,
        @SerializedName("parentID")    val parentID: Int,
        @SerializedName("addressType") val addressType: String?,
        @SerializedName("line1")       val line1: String?,
        @SerializedName("line2")       val line2: String?,
        @SerializedName("suburb")      val suburb: String?,
        @SerializedName("city")        val city: String?,
        @SerializedName("province")    val province: String?,
        @SerializedName("postalCode")  val postalCode: String?,
        @SerializedName("country")     val country: String?,
        @SerializedName("isPrimary")   val isPrimary: Boolean
    )

    // C#: ParentDto
    data class ParentDto(
        @SerializedName("parentID")      val parentID: Int,
        @SerializedName("userID")        val userID: Int,
        @SerializedName("firstname")     val firstname: String?,
        @SerializedName("lastname")      val lastname: String?,
        @SerializedName("fullname")      val fullname: String?,
        @SerializedName("email")         val email: String?,
        @SerializedName("relationship")  val relationship: String?,
        @SerializedName("contactNumber") val contactNumber: String?,
        @SerializedName("idNumber")      val idNumber: String?,
        @SerializedName("gender")        val gender: String?,
        @SerializedName("ethnicity")     val ethnicity: String?,
        @SerializedName("homeLanguage")  val homeLanguage: String?,
        @SerializedName("childCount")    val childCount: Int = 0,
        @SerializedName("isActive")      val isActive: Boolean = true,
        @SerializedName("addresses")     val addresses: List<ParentAddressDto> = emptyList(),
        @SerializedName("studentIDs")    val studentIDs: List<Int> = emptyList()
    )

// ═══════════════════════════════════════════════════════════════
// AcademicDto.cs
// ═══════════════════════════════════════════════════════════════

    // C#: MarkRecordDto
    data class MarkRecordDto(
        @SerializedName("resultID")       val resultID: Int,
        @SerializedName("subject")        val subject: String,
        @SerializedName("assessmentName") val assessmentName: String,
        @SerializedName("assessmentType") val assessmentType: String?,
        @SerializedName("markObtained")   val markObtained: Double,
        @SerializedName("totalMarks")     val totalMarks: Double,
        @SerializedName("dateRecorded")   val dateRecorded: String,
        @SerializedName("percentage")     val percentage: Double = 0.0
    )

    // C#: AssessmentItemDto
    data class AssessmentItemDto(
        @SerializedName("assessmentID") val assessmentID: Int,
        @SerializedName("title")        val title: String,
        @SerializedName("subject")      val subject: String?,
        @SerializedName("type")         val type: String?,
        @SerializedName("totalMark")    val totalMark: Double?,
        @SerializedName("dueDate")      val dueDate: String?,
        @SerializedName("isCompleted")  val isCompleted: Boolean = false
    )

    // C#: TimetableDto
    data class TimetableDto(
        @SerializedName("timetableID")  val timetableID: Int,
        @SerializedName("gradeID")      val gradeID: Int,
        @SerializedName("gradeLevel")   val gradeLevel: String?,
        @SerializedName("subjectID")    val subjectID: Int,
        @SerializedName("subjectName")  val subjectName: String,
        @SerializedName("staffID")      val staffID: Int?,
        @SerializedName("staffName")    val staffName: String?,
        @SerializedName("locationID")   val locationID: Int?,
        @SerializedName("locationName") val locationName: String?,
        @SerializedName("dayOfWeek")    val dayOfWeek: Int,
        @SerializedName("period")       val period: Int,
        @SerializedName("startTime")    val startTime: String?,
        @SerializedName("endTime")      val endTime: String?
    )

    // C#: ReportCardSummaryDto
    data class ReportCardSummaryDto(
        @SerializedName("reportCardID")     val reportCardID: Int,
        @SerializedName("studentID")        val studentID: Int,
        @SerializedName("studentName")      val studentName: String?,
        @SerializedName("academicYear")     val academicYear: Int,
        @SerializedName("term")             val term: String,
        @SerializedName("gradeLevel")       val gradeLevel: String?,
        @SerializedName("classTeacherName") val classTeacherName: String?,
        @SerializedName("overallAverage")   val overallAverage: Double?,
        @SerializedName("statusCode")       val statusCode: String?,
        @SerializedName("publishedAt")      val publishedAt: String?,
        @SerializedName("createdAt")        val createdAt: String?
    )

    // C#: SubjectSummaryDto
    data class SubjectSummaryDto(
        @SerializedName("subjectID")   val subjectID: Int,
        @SerializedName("subjectName") val subjectName: String,
        @SerializedName("description") val description: String?,
        @SerializedName("teacherName") val teacherName: String?,
        @SerializedName("currentMark") val currentMark: Double
    )

    // C#: TeacherSummaryDto
    data class TeacherSummaryDto(
        @SerializedName("staffID")           val staffID: Int,
        @SerializedName("fullName")          val fullName: String,
        @SerializedName("subject")           val subject: String?,
        @SerializedName("email")             val email: String?,
        @SerializedName("phone")             val phone: String?,
        @SerializedName("office")            val office: String?,
        @SerializedName("consultationHours") val consultationHours: String?
    )

    // C#: TeacherCommentSummaryDto
    data class TeacherCommentSummaryDto(
        @SerializedName("commentID")   val commentID: Int,
        @SerializedName("comment")     val comment: String,
        @SerializedName("commentDate") val commentDate: String,
        @SerializedName("staffName")   val staffName: String?
    )

    // C#: LearningSupportUpdateDto
    data class LearningSupportUpdateDto(
        @SerializedName("updateID")     val updateID: Int,
        @SerializedName("studentID")    val studentID: Int,
        @SerializedName("title")        val title: String?,
        @SerializedName("categoryID")   val categoryID: Int,
        @SerializedName("categoryName") val categoryName: String?,
        @SerializedName("update")       val update: String?,
        @SerializedName("nextSteps")    val nextSteps: String?,
        @SerializedName("supportStaff") val supportStaff: String?,
        @SerializedName("datePosted")   val datePosted: String
    )

    // C#: SubjectDto
    data class SubjectDto(
        @SerializedName("subjectID")   val subjectID: Int,
        @SerializedName("description") val description: String,
        @SerializedName("subjectType") val subjectType: String?
    )

    // C#: AssessmentTypeDto
    data class AssessmentTypeDto(
        @SerializedName("typeID")      val typeID: Int,
        @SerializedName("code")        val code: String,
        @SerializedName("displayName") val displayName: String
    )

    // C#: CreateAssessmentDto
    data class CreateAssessmentDto(
        @SerializedName("title")              val title: String,
        @SerializedName("assessmentTypeID")   val assessmentTypeID: Int,
        @SerializedName("assessmentStatusID") val assessmentStatusID: Int = 1,
        @SerializedName("dueDate")            val dueDate: String? = null,
        @SerializedName("totalMark")          val totalMark: Double? = null,
        @SerializedName("weight")             val weight: Double? = null,
        @SerializedName("gradeID")            val gradeID: Int,
        @SerializedName("subjectID")          val subjectID: Int,
        @SerializedName("createdByStaffID")   val createdByStaffID: Int? = null
    )

    // C#: MarkEntryItemDto
    data class MarkEntryItemDto(
        @SerializedName("studentID") val studentID: Int,
        @SerializedName("mark")      val mark: Double?
    )

    // C#: MarkEntryRequestDto
    data class MarkEntryRequestDto(
        @SerializedName("marks") val marks: List<MarkEntryItemDto>
    )

    // C#: CreateTimetableDto
    data class CreateTimetableDto(
        @SerializedName("gradeID")    val gradeID: Int,
        @SerializedName("subjectID")  val subjectID: Int,
        @SerializedName("staffID")    val staffID: Int? = null,
        @SerializedName("locationID") val locationID: Int? = null,
        @SerializedName("dayOfWeek")  val dayOfWeek: Int,
        @SerializedName("period")     val period: Int,
        @SerializedName("startTime")  val startTime: String? = null,
        @SerializedName("endTime")    val endTime: String? = null
    )

// ═══════════════════════════════════════════════════════════════
// NoticeDtos.cs
// ═══════════════════════════════════════════════════════════════

    // C#: NoticeDto
    data class NoticeDto(
        @SerializedName("noticeID")    val noticeID: Int,
        @SerializedName("noticeName")  val noticeName: String,
        @SerializedName("noticeType")  val noticeType: String,
        @SerializedName("description") val description: String?,
        @SerializedName("staffID")     val staffID: Int?,
        @SerializedName("staffName")   val staffName: String?,
        @SerializedName("gradeID")     val gradeID: Int?,
        @SerializedName("gradeLevel")  val gradeLevel: String?,
        @SerializedName("datePosted")  val datePosted: String,
        @SerializedName("isPinned")    val isPinned: Boolean
    )

    // C#: CreateNoticeDto
    data class CreateNoticeDto(
        @SerializedName("noticeName")  val noticeName: String,
        @SerializedName("noticeType")  val noticeType: String = "General",
        @SerializedName("description") val description: String? = null,
        @SerializedName("staffID")     val staffID: Int? = null,
        @SerializedName("gradeID")     val gradeID: Int? = null,
        @SerializedName("isPinned")    val isPinned: Boolean = false
    )

    // C#: UpdateNoticeDto
    data class UpdateNoticeDto(
        @SerializedName("noticeID")    val noticeID: Int,
        @SerializedName("noticeName")  val noticeName: String,
        @SerializedName("noticeType")  val noticeType: String,
        @SerializedName("description") val description: String? = null,
        @SerializedName("gradeID")     val gradeID: Int? = null,
        @SerializedName("isPinned")    val isPinned: Boolean = false
    )

// ═══════════════════════════════════════════════════════════════
// EventDto.cs
// ═══════════════════════════════════════════════════════════════

    // C#: EventDto
    data class EventDto(
        @SerializedName("eventID")            val eventID: Int,
        @SerializedName("title")              val title: String,
        @SerializedName("subtitle")           val subtitle: String?,
        @SerializedName("eventType")          val eventType: String?,
        @SerializedName("color")              val color: String?,
        @SerializedName("eventDate")          val eventDate: String,
        @SerializedName("location")           val location: String?,
        @SerializedName("isPublic")           val isPublic: Boolean,
        @SerializedName("createdByStaffID")   val createdByStaffID: Int?,
        @SerializedName("createdByStaffName") val createdByStaffName: String?,
        @SerializedName("createdAt")          val createdAt: String
    )

    // C#: CreateEventDto
    data class CreateEventDto(
        @SerializedName("title")            val title: String,
        @SerializedName("subtitle")         val subtitle: String? = null,
        @SerializedName("eventType")        val eventType: String? = null,
        @SerializedName("color")            val color: String? = null,
        @SerializedName("eventDate")        val eventDate: String,
        @SerializedName("location")         val location: String? = null,
        @SerializedName("isPublic")         val isPublic: Boolean = false,
        @SerializedName("createdByStaffID") val createdByStaffID: Int? = null
    )

// ═══════════════════════════════════════════════════════════════
// MediaDto.cs
// ═══════════════════════════════════════════════════════════════

    // C#: MediaDto
    data class MediaDto(
        @SerializedName("mediaID")            val mediaID: Int,
        @SerializedName("fileURL")            val fileURL: String,
        @SerializedName("mediaType")          val mediaType: String?,
        @SerializedName("description")        val description: String?,
        @SerializedName("gradeID")            val gradeID: Int?,
        @SerializedName("gradeLevel")         val gradeLevel: String?,
        @SerializedName("uploadedByStaffID")  val uploadedByStaffID: Int?,
        @SerializedName("uploadedByStaffName") val uploadedByStaffName: String?,
        @SerializedName("eventDate")          val eventDate: String?,
        @SerializedName("uploadedAt")         val uploadedAt: String
    )

// ═══════════════════════════════════════════════════════════════
// LocationDto.cs
// ═══════════════════════════════════════════════════════════════

    // C#: LocationDto
    data class LocationDto(
        @SerializedName("locationID")  val locationID: Int,
        @SerializedName("name")        val name: String,
        @SerializedName("description") val description: String?,
        @SerializedName("mapURL")      val mapURL: String?
    )

// ═══════════════════════════════════════════════════════════════
// PaymentsDto.cs
// ═══════════════════════════════════════════════════════════════

    // C#: InvoiceSummaryDto
    data class InvoiceDto(
        @SerializedName("invoiceID")     val invoiceID: Int,
        @SerializedName("invoiceNumber") val invoiceNumber: String?,
        @SerializedName("studentID")     val studentID: Int,
        @SerializedName("studentName")   val studentName: String?,
        @SerializedName("gradeName")     val gradeName: String?,
        @SerializedName("feeTypeName")   val feeTypeName: String?,
        @SerializedName("amount")        val amount: Double,
        @SerializedName("amountPaid")    val amountPaid: Double,
        @SerializedName("balance")       val balance: Double?,
        @SerializedName("issueDate")     val issueDate: String,
        @SerializedName("dueDate")       val dueDate: String,
        @SerializedName("academicYear")  val academicYear: Int,
        @SerializedName("term")          val term: String?,
        @SerializedName("statusCode")    val statusCode: String?,
        @SerializedName("statusName")    val statusName: String?,
        @SerializedName("isOverdue")     val isOverdue: Boolean? = null
    )

    // C#: CreateInvoiceDto
    data class CreateInvoiceDto(
        @SerializedName("studentID")   val studentID: Int,
        @SerializedName("issueDate")   val issueDate: String,
        @SerializedName("dueDate")     val dueDate: String? = null,
        @SerializedName("amount")      val amount: Double,
        @SerializedName("statusID")    val statusID: Int,
        @SerializedName("description") val description: String? = null
    )

    // C#: PaymentHistoryDto
    data class PaymentHistoryDto(
        @SerializedName("paymentID")        val paymentID: Int,
        @SerializedName("invoiceID")        val invoiceID: Int,
        @SerializedName("paymentReference") val paymentReference: String?,
        @SerializedName("paidOn")           val paidOn: String,
        @SerializedName("amount")           val amount: Double,
        @SerializedName("methodID")         val methodID: Int,
        @SerializedName("methodName")       val methodName: String?,
        @SerializedName("statusID")         val statusID: Int,
        @SerializedName("statusCode")       val statusCode: String?,
        @SerializedName("statusName")       val statusName: String?,
        @SerializedName("notes")            val notes: String?,
        @SerializedName("proofFilePath")    val proofFilePath: String?
    )

// ═══════════════════════════════════════════════════════════════
// ConsentDto.cs
// ═══════════════════════════════════════════════════════════════

    // C#: ConsentDto
    data class ConsentDto(
        @SerializedName("consentID")          val consentID: Int,
        @SerializedName("studentID")          val studentID: Int,
        @SerializedName("consentTypeID")      val consentTypeID: Int,
        @SerializedName("consentCode")        val consentCode: String?,
        @SerializedName("consentName")        val consentName: String?,
        @SerializedName("consentVersion")     val consentVersion: Int?,
        @SerializedName("signedAt")           val signedAt: String?,
        @SerializedName("signedYear")         val signedYear: Int?,
        @SerializedName("signedByParentID")   val signedByParentID: Int?,
        @SerializedName("signedByParentName") val signedByParentName: String?,
        @SerializedName("ipAddress")          val ipAddress: String?,
        @SerializedName("notes")              val notes: String?,
        @SerializedName("revokedAt")          val revokedAt: String?
    )

    // C#: ConsentCurrentDto
    data class ConsentCurrentDto(
        @SerializedName("studentID")          val studentID: Int,
        @SerializedName("consentTypeID")      val consentTypeID: Int,
        @SerializedName("consentCode")        val consentCode: String,
        @SerializedName("consentName")        val consentName: String,
        @SerializedName("isRequired")         val isRequired: Boolean,
        @SerializedName("currentFormVersion") val currentFormVersion: Int = 0,
        @SerializedName("signedAt")           val signedAt: String? = null,
        @SerializedName("signedVersion")      val signedVersion: Int? = null,
        @SerializedName("isSigned")           val isSigned: Boolean? = null,
        @SerializedName("isSignedThisYear")   val isSignedThisYear: Boolean? = null
    )

    // C#: SignConsentRequest
    data class SignConsentRequest(
        @SerializedName("studentID")     val studentID: Int,
        @SerializedName("consentTypeID") val consentTypeID: Int,
        @SerializedName("notes")         val notes: String? = null
    )

    // C#: ConsentReceiptDto
    data class ConsentReceiptDto(
        @SerializedName("consentID")       val consentID: Int,
        @SerializedName("consentTypeName") val consentTypeName: String?,
        @SerializedName("signedAt")        val signedAt: String,
        @SerializedName("ipAddress")       val ipAddress: String?,
        @SerializedName("studentName")     val studentName: String?,
        @SerializedName("parentName")      val parentName: String?
    )

// ═══════════════════════════════════════════════════════════════
// TransportDtos.cs
// ═══════════════════════════════════════════════════════════════

    // C#: TransportRouteDto — C# uses "ETA" (capital), JSON emits "eta" (camelCase)
    data class TransportRouteDto(
        @SerializedName("routeName")   val routeName: String,
        @SerializedName("driverName")  val driverName: String,
        @SerializedName("driverPhone") val driverPhone: String,
        @SerializedName("eta")         val eta: String,
        @SerializedName("status")      val status: String
    )

// ═══════════════════════════════════════════════════════════════
// ChatbotDtos.cs — C# already uses [JsonPropertyName] for lowercase
// ═══════════════════════════════════════════════════════════════

    // C#: ChatbotRequestDto
    data class ChatbotRequestDto(
        @SerializedName("message") val message: String
    )

    // C#: ChatbotResponseDto
    data class ChatbotResponseDto(
        @SerializedName("reply")          val reply: String,
        @SerializedName("suggestedRoute") val suggestedRoute: String? = null,
        @SerializedName("actionLabel")    val actionLabel: String? = null
    )

// ═══════════════════════════════════════════════════════════════
// Admin.cs — request DTOs
// ═══════════════════════════════════════════════════════════════

    // C#: CreateStudentWithParentDto
    data class CreateStudentWithParentRequest(
        // Student
        @SerializedName("firstname")               val firstname: String,
        @SerializedName("lastname")                val lastname: String,
        @SerializedName("email")                   val email: String,
        @SerializedName("password")                val password: String,
        @SerializedName("gradeID")                 val gradeID: Int? = null,
        @SerializedName("dob")                     val dob: String,
        @SerializedName("enrolmentDate")           val enrolmentDate: String,
        @SerializedName("classID")                 val classID: Int,
        @SerializedName("subjectIDs")              val subjectIDs: List<Int> = emptyList(),
        @SerializedName("idNumber")                val idNumber: String? = null,
        @SerializedName("gender")                  val gender: String? = null,
        @SerializedName("ethnicity")               val ethnicity: String? = null,
        @SerializedName("homeLanguage")            val homeLanguage: String? = null,
        // Sibling & Parent
        @SerializedName("existingSiblingId")       val existingSiblingId: String? = null,
        @SerializedName("existingParentID")        val existingParentID: Int? = null,
        @SerializedName("parentFirstname")         val parentFirstname: String? = null,
        @SerializedName("parentLastname")          val parentLastname: String? = null,
        @SerializedName("parentEmail")             val parentEmail: String,
        @SerializedName("parentUsername")          val parentUsername: String? = null,
        @SerializedName("parentPassword")          val parentPassword: String? = null,
        @SerializedName("parentPhone")             val parentPhone: String? = null,
        @SerializedName("parentIDNumber")          val parentIDNumber: String? = null,
        @SerializedName("parentRelationship")      val parentRelationship: String = "Guardian",
        // Address
        @SerializedName("parentAddressLine1")      val parentAddressLine1: String,
        @SerializedName("parentAddressLine2")      val parentAddressLine2: String? = null,
        @SerializedName("parentAddressSuburb")     val parentAddressSuburb: String,
        @SerializedName("parentAddressCity")       val parentAddressCity: String,
        @SerializedName("parentAddressProvince")   val parentAddressProvince: String,
        @SerializedName("parentAddressPostalCode") val parentAddressPostalCode: String
    )

    // C#: CreateStudentDto
    data class CreateStudentDto(
        @SerializedName("firstname")     val firstname: String,
        @SerializedName("lastname")      val lastname: String,
        @SerializedName("email")         val email: String,
        @SerializedName("password")      val password: String,
        @SerializedName("dob")           val dob: String,
        @SerializedName("enrolmentDate") val enrolmentDate: String,
        @SerializedName("classID")       val classID: Int,
        @SerializedName("idNumber")      val idNumber: String? = null,
        @SerializedName("gender")        val gender: String? = null,
        @SerializedName("ethnicity")     val ethnicity: String? = null,
        @SerializedName("homeLanguage")  val homeLanguage: String? = null,
        @SerializedName("subjectIDs")    val subjectIDs: List<Int> = emptyList()
    )

    // C#: ClassTeacherAssignmentDto
    data class ClassTeacherAssignmentDto(
        @SerializedName("staffID") val staffID: Int,
        @SerializedName("classID") val classID: Int
    )

    // C#: TeacherAllocationDto
    data class TeacherAllocationDto(
        @SerializedName("staffID")   val staffID: Int,
        @SerializedName("subjectID") val subjectID: Int,
        @SerializedName("gradeID")   val gradeID: Int,
        @SerializedName("isHOD")     val isHOD: Boolean = false,
        @SerializedName("groupName") val groupName: String? = null
    )

    // C#: StudentSubjectSelectionDto
    data class StudentSubjectSelectionDto(
        @SerializedName("studentID")  val studentID: Int,
        @SerializedName("subjectIDs") val subjectIDs: List<Int>,
        @SerializedName("groupNames") val groupNames: Map<Int, String> = emptyMap()
    )
// Message Mapper
    data class MessageDto(
        @SerializedName("messageId")   val messageId: Int,
        @SerializedName("senderId")    val senderId: Int,
        @SerializedName("senderName")  val senderName: String,
        @SerializedName("recipientId") val recipientId: Int,
        @SerializedName("subject")     val subject: String,
        @SerializedName("body")        val body: String,
        @SerializedName("sentAt")      val sentAt: String,
        @SerializedName("readAt")      val readAt: String? = null
    )

// C#: AttendanceRecordDto
data class AttendanceDto(
    @SerializedName("attendanceID")       val attendanceID: Int,
    @SerializedName("studentID")          val studentID: Int,
    @SerializedName("studentName")        val studentName: String? = null,
    @SerializedName("attendanceDate")     val attendanceDate: String,
    @SerializedName("statusID")           val statusID: Int,
    @SerializedName("statusCode")         val statusCode: String?,
    @SerializedName("statusName")         val statusName: String?,
    @SerializedName("notes")              val notes: String? = null,
    @SerializedName("recordedByStaffID")  val recordedByStaffID: Int? = null,
    @SerializedName("recordedByStaffName") val recordedByStaffName: String? = null
)

// ═══════════════════════════════════════════════════════════════
// WeatherDto.cs — OpenWeatherMap API
// ═══════════════════════════════════════════════════════════════

data class WeatherResponseDto(
    @SerializedName("name")     val cityName: String,
    @SerializedName("main")     val main: WeatherMainDto,
    @SerializedName("weather")  val weather: List<WeatherConditionDto>,
    @SerializedName("dt")       val timestamp: Long,
    @SerializedName("timezone") val timezoneOffsetSeconds: Int = 0
)

data class WeatherMainDto(
    @SerializedName("temp")       val temperature: Double,
    @SerializedName("feels_like") val feelsLike: Double,
    @SerializedName("humidity")   val humidity: Int,
    @SerializedName("pressure")   val pressure: Int
)

data class WeatherConditionDto(
    @SerializedName("id")          val id: Int,
    @SerializedName("main")        val main: String,
    @SerializedName("description") val description: String,
    @SerializedName("icon")        val icon: String
)