package intranet.newtonhouse.data.remote

import intranet.newtonhouse.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface EduBridgeApi {

    // ═══════════════ AUTH ═══════════════
    @POST("api/Auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<ApiResponse<LoginResponse>>

    // ═══════════════ PEOPLE ═══════════════
    @GET("api/People/students")
    suspend fun getStudents(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<StudentDto>>>

    @GET("api/People/students/{id}")
    suspend fun getStudent(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<StudentDto>>

    @GET("api/People/students/by-user/{userId}")
    suspend fun getStudentIdByUserId(
        @Header("Authorization") token: String,
        @Path("userId") userId: Int
    ): Response<ApiResponse<Int?>>

    @GET("api/People/students/by-parent-user/{userId}")
    suspend fun getFirstChildIdByParentUserId(
        @Header("Authorization") token: String,
        @Path("userId") userId: Int
    ): Response<ApiResponse<Int?>>

    @GET("api/People/staff")
    suspend fun getStaff(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<StaffDto>>>

    @GET("api/People/parents")
    suspend fun getParents(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<ParentDto>>>

    @GET("api/People/contacts")
    suspend fun getContacts(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<TeacherContactDto>>>

    // ═══════════════ ACADEMIC ═══════════════
    @GET("api/Academic/student/{studentId}/marks")
    suspend fun getStudentMarks(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<MarkRecordDto>>>

    @GET("api/Academic/student/{studentId}/assessments")
    suspend fun getStudentAssessments(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<AssessmentItemDto>>>

    @GET("api/Academic/student/{studentId}/report-cards")
    suspend fun getStudentReportCards(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<ReportCardSummaryDto>>>

    @GET("api/Academic/student/{studentId}/teachers")
    suspend fun getStudentTeachers(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<TeacherSummaryDto>>>

    @GET("api/Academic/student/{studentId}/subjects")
    suspend fun getStudentSubjects(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<SubjectSummaryDto>>>

    @GET("api/Academic/student/{studentId}/comments")
    suspend fun getStudentComments(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<TeacherCommentSummaryDto>>>

    @GET("api/Academic/student/{studentId}/support")
    suspend fun getStudentSupport(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<LearningSupportUpdateDto>>>

    @GET("api/Academic/timetables/grade/{gradeId}")
    suspend fun getTimetableByGrade(
        @Header("Authorization") token: String,
        @Path("gradeId") gradeId: Int
    ): Response<ApiResponse<List<TimetableDto>>>

    @GET("api/Academic/report-cards/{reportCardId}/download")
    suspend fun downloadReportCard(
        @Header("Authorization") token: String,
        @Path("reportCardId") reportCardId: Int
    ): Response<okhttp3.ResponseBody>

    // ═══════════════ OPERATIONS ═══════════════
    @GET("api/Operations/notices")
    suspend fun getNotices(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<NoticeDto>>>

    @POST("api/Operations/notices")
    suspend fun createNotice(
        @Header("Authorization") token: String,
        @Body request: CreateNoticeDto
    ): Response<ApiResponse<Any>>

    @GET("api/Operations/events")
    suspend fun getEvents(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<EventDto>>>

    @POST("api/Operations/events")
    suspend fun createEvent(
        @Header("Authorization") token: String,
        @Body request: CreateEventDto
    ): Response<ApiResponse<EventDto>>

    @GET("api/Operations")
    suspend fun getMedia(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<MediaDto>>>

    @GET("api/Operations/locations")
    suspend fun getLocations(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<LocationDto>>>

    // ═══════════════ CONSENT / FORMS ═══════════════
    @GET("api/Consent/student/{studentId}")
    suspend fun getStudentConsents(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<ConsentCurrentDto>>>

    @POST("api/Consent/sign")
    suspend fun signConsent(
        @Header("Authorization") token: String,
        @Body request: SignConsentRequest
    ): Response<ApiResponse<ConsentReceiptDto>>

    // ═══════════════ PAYMENTS ═══════════════
    @GET("api/Payments/student/{studentId}/invoices")
    suspend fun getStudentInvoices(
        @Header("Authorization") token: String,
        @Path("studentId") studentId: Int
    ): Response<ApiResponse<List<InvoiceDto>>>

    // ═══════════════ TRANSPORT ═══════════════
    @GET("api/Transport/routes")
    suspend fun getTransportRoutes(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<TransportRouteDto>>>

    // ═══════════════ ADMIN ═══════════════
    @POST("api/Admin/students/with-parent")
    suspend fun createStudentWithParent(
        @Header("Authorization") token: String,
        @Body request: CreateStudentWithParentRequest
    ): Response<ApiResponse<Boolean>>

    @POST("api/Admin/allocations/class-teacher")
    suspend fun assignClassTeacher(
        @Header("Authorization") token: String,
        @Body request: ClassTeacherAssignmentDto
    ): Response<ApiResponse<Boolean>>
}