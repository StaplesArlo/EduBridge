package intranet.newtonhouse

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.local.EduBridgeDatabase
import intranet.newtonhouse.data.local.entity.UserEntity
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.model.Role
import intranet.newtonhouse.data.repository.AuthRepo
import intranet.newtonhouse.util.OfflineCache
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import retrofit2.Retrofit
import java.time.Instant

@RunWith(AndroidJUnit4::class)
class BiometricSessionTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private lateinit var database: EduBridgeDatabase

    // These tests never call the API, so this address is never contacted.
    private val api = Retrofit.Builder()
        .baseUrl("http://localhost/")
        .build()
        .create(EduBridgeApi::class.java)

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(context, EduBridgeDatabase::class.java).build()
    }

    @After
    fun tearDown() {
        runBlocking { UserPreferences(context).clearSession() }
        database.close()
    }

    private fun repoWith(prefs: UserPreferences) = AuthRepo(api, database.userDao(), prefs, database, OfflineCache(context))

    private suspend fun signIn(prefs: UserPreferences) {
        prefs.saveAccessToken("test-token")
        database.userDao().upsert(
            UserEntity(
                userId = 7,
                name = "Test Parent",
                email = "test@example.com",
                username = "testparent",
                role = Role.PARENT,
                language = "en",
                createdAt = Instant.now(),
                updatedAt = Instant.now()
            )
        )
    }

    @Test
    fun savedUserIsFound_afterAppRestart() = runBlocking {
        signIn(UserPreferences(context))

        // A new UserPreferences has nothing in memory, the same as after a restart.
        val prefsAfterRestart = UserPreferences(context)
        assertNull(prefsAfterRestart.getAccessToken())

        val savedUser = repoWith(prefsAfterRestart).getSavedUser()

        assertEquals(7, savedUser?.id)
        assertEquals("test-token", prefsAfterRestart.getAccessToken())
    }

    @Test
    fun savedUserIsGone_afterSignOut() = runBlocking {
        val prefs = UserPreferences(context)
        signIn(prefs)

        repoWith(prefs).logout()

        assertNull(repoWith(UserPreferences(context)).getSavedUser())
    }
}
