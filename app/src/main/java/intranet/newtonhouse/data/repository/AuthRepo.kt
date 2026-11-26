package intranet.newtonhouse.data.repository

import android.util.Log
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.local.EduBridgeDatabase
import intranet.newtonhouse.data.local.dao.UserDao
import intranet.newtonhouse.data.local.entity.UserEntity
import intranet.newtonhouse.data.remote.model.Role
import intranet.newtonhouse.data.remote.model.User
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.LoginRequest
import intranet.newtonhouse.util.OfflineCache
import intranet.newtonhouse.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.IOException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepo @Inject constructor(
    private val api: EduBridgeApi,
    private val userDao: UserDao,
    private val prefs: UserPreferences,
    private val database: EduBridgeDatabase,
    private val offlineCache: OfflineCache
) {
    private companion object { const val TAG = "AuthRepo" }

    fun observeCurrentUser(): Flow<User?> =
        userDao.observeCurrent().map { it?.toDomain() }

    suspend fun login(username: String, password: String): Resource<User> {
        Log.d(TAG, "Login attempt for $username")
        return try {
            val response = api.login(LoginRequest(username = username, password = password))
            val body = response.body()

            if (!response.isSuccessful || body?.success != true || body.data == null) {
                return Resource.Error(body?.message ?: "Login failed (HTTP ${response.code()})")
            }

            val loginData = body.data!!

            // Without a sign-out, the last user's data is still here when someone else logs in.
            val previousUser = userDao.observeCurrent().first()
            if (previousUser != null && previousUser.userId != loginData.user.userID) {
                clearSavedData()
            }

            prefs.saveAccessToken(loginData.token)

            val entity = UserEntity(
                userId = loginData.user.userID,
                name = loginData.user.fullName,
                email = loginData.user.email,
                username = loginData.user.username,
                role = Role.fromString(loginData.user.userRole),
                language = "en",
                createdAt = Instant.now(),
                updatedAt = Instant.now()
            )
            userDao.upsert(entity)
            Log.i(TAG, "Login success: userID=${loginData.user.userID} role=${loginData.user.userRole}")
            Resource.Success(entity.toDomain())
        } catch (e: IOException) {
            Log.e(TAG, "Network failure", e)
            Resource.Error("Cannot reach server. Check connection.", e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected login error", e)
            Resource.Error("Login failed: ${e.message}", e)
        }
    }

    suspend fun getSavedUser(): User? {
        // After a restart the token is only on disk, so read it back into memory first.
        prefs.loadToken()
        val token = prefs.getAccessToken()
        if (token.isNullOrBlank()) return null

        val savedUser = userDao.observeCurrent().first() ?: return null
        return savedUser.toDomain()
    }

    suspend fun isBiometricEnabled(): Boolean {
        return prefs.isBiometricEnabled()
    }

    suspend fun logout() {
        Log.i(TAG, "Logging out")
        prefs.clearSession()
        clearSavedData()
    }

    private suspend fun clearSavedData() {
        withContext(Dispatchers.IO) { database.clearAllTables() }
        offlineCache.clear()
    }

    private fun UserEntity.toDomain() = User(
        id = userId,
        name = name,
        username = username,
        email = email,
        role = role,
        language = language
    )
}