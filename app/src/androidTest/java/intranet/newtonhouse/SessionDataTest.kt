package intranet.newtonhouse

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.local.EduBridgeDatabase
import intranet.newtonhouse.data.local.entity.MarkEntity
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.ApiResponse
import intranet.newtonhouse.data.remote.dto.AppUserDto
import intranet.newtonhouse.data.remote.dto.LoginRequest
import intranet.newtonhouse.data.remote.dto.LoginResponse
import intranet.newtonhouse.data.remote.dto.MarkRecordDto
import intranet.newtonhouse.data.repository.AuthRepo
import intranet.newtonhouse.util.OfflineCache
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Response
import retrofit2.Retrofit
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class SessionDataTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val prefs = UserPreferences(context)
    private val offlineCache = OfflineCache(context)
    private lateinit var database: EduBridgeDatabase
    private lateinit var repo: AuthRepo

    // Only login is used, and it returns the user id given in the username.
    private val api = object : EduBridgeApi by Retrofit.Builder()
        .baseUrl("http://localhost/")
        .build()
        .create(EduBridgeApi::class.java) {

        override suspend fun login(request: LoginRequest): Response<ApiResponse<LoginResponse>> {
            val user = AppUserDto(
                userID = request.username.toInt(),
                username = request.username,
                firstname = "Test",
                lastname = "User",
                fullName = "Test User",
                email = "test@example.com",
                userRole = "Parent",
                isActive = true,
                dateCreated = "2026-01-01"
            )
            return Response.success(
                ApiResponse(true, null, LoginResponse(user, "token-${request.username}", "2030-01-01"))
            )
        }
    }

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(context, EduBridgeDatabase::class.java).build()
        repo = AuthRepo(api, database.userDao(), prefs, database, offlineCache)
        offlineCache.clear()
    }

    @After
    fun tearDown() {
        runBlocking { prefs.clearSession() }
        offlineCache.clear()
        database.close()
    }

    private suspend fun saveDataForStudent(studentId: Int) {
        database.markDao().upsertAll(
            listOf(MarkEntity("m1", studentId, 1, "Maths", "Test 1", 80.0, "Term 1", Instant.now()))
        )
        offlineCache.saveMarks(
            studentId,
            listOf(
                MarkRecordDto(
                    resultID = 1,
                    subject = "Maths",
                    assessmentName = "Test 1",
                    assessmentType = null,
                    markObtained = 80.0,
                    totalMarks = 100.0,
                    dateRecorded = "2026-01-01",
                    percentage = 80.0
                )
            )
        )
    }

    private suspend fun savedMarkCount(studentId: Int) =
        database.markDao().observeByStudent(studentId).first().size

    @Test
    fun signOut_removesSavedData() = runBlocking {
        repo.login("1", "password")
        saveDataForStudent(5)

        repo.logout()

        assertEquals(0, savedMarkCount(5))
        assertTrue(offlineCache.loadMarks(5).isEmpty())
    }

    @Test
    fun differentUserLogsIn_removesPreviousUsersData() = runBlocking {
        repo.login("1", "password")
        saveDataForStudent(5)

        repo.login("2", "password")

        assertEquals(0, savedMarkCount(5))
        assertTrue(offlineCache.loadMarks(5).isEmpty())
        assertEquals(2, repo.getSavedUser()?.id)
    }

    @Test
    fun sameUserLogsInAgain_keepsSavedData() = runBlocking {
        repo.login("1", "password")
        saveDataForStudent(5)

        repo.login("1", "password")

        assertEquals(1, savedMarkCount(5))
        assertEquals(1, offlineCache.loadMarks(5).size)
    }
}
