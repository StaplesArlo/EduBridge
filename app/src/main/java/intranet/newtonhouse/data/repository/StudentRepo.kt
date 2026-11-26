package intranet.newtonhouse.data.repository

import android.util.Log
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.local.dao.StudentDao
import intranet.newtonhouse.data.mapper.toDomain
import intranet.newtonhouse.data.mapper.toEntity
import intranet.newtonhouse.data.remote.model.Student
import intranet.newtonhouse.data.remote.dto.CreateStudentWithParentRequest
import intranet.newtonhouse.util.Resource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class StudentRepo(
    private val api: EduBridgeApi,
    private val dao: StudentDao,
    private val tokenProvider: () -> String?
) {
    private companion object { const val TAG = "EduBridge-Repo-Student" }

    fun observeStudents(): Flow<List<Student>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeStudent(studentId: Int): Flow<Student?> =
        dao.observeById(studentId).map { it?.toDomain() }

    suspend fun refreshStudents(): Resource<List<Student>> {
        Log.d(TAG, "Refreshing students from API")
        return try {
            val token = tokenProvider() ?: return Resource.Error("Not logged in")

            // API Fixed: GET /api/People/students
            val response = api.getStudents(token = "Bearer $token")

            if (!response.isSuccessful) {
                return Resource.Error("Failed to fetch students (HTTP ${response.code()})")
            }

            val body = response.body()
            if (body?.success != true) {
                return Resource.Error(body?.message ?: "API returned failure")
            }

            val dtos = body.data.orEmpty()
            if (dtos.isEmpty()) {
                return Resource.Empty("No students found")
            }

            val domains = dtos.map { it.toDomain() }
            dao.upsertAll(domains.map { it.toEntity() })
            Resource.Success(domains)

        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network failure refreshing students", e)
            Resource.Error("Offline — showing cached students", e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error refreshing students", e)
            Resource.Error("Failed to load students", e)
        }
    }

    suspend fun createStudentWithParent(
        request: CreateStudentWithParentRequest
    ): Resource<Boolean> {
        Log.d(TAG, "Creating student + parent")
        return try {
            val token = tokenProvider() ?: return Resource.Error("Not logged in")

            // API Fixed: POST /api/Admin/students/with-parent
            val response = api.createStudentWithParent(
                token = "Bearer $token",
                request = request
            )

            if (!response.isSuccessful) {
                return Resource.Error("Failed to create student (HTTP ${response.code()})")
            }

            val body = response.body()
            if (body?.success == true) {
                // Note: The API returns a boolean, not the StudentDto.
                // You may want to call refreshStudents() here if you need the new student in the list immediately.
                Resource.Success(true)
            } else {
                Resource.Error(body?.message ?: "API returned failure")
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Log.e(TAG, "Network failure creating student", e)
            Resource.Error("No internet connection", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error creating student", e)
            Resource.Error("Failed to create student", e)
        }
    }
}