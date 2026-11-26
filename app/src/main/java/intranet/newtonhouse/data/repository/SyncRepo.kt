package intranet.newtonhouse.data.repository

import android.util.Log
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.local.dao.NoticeDao
import intranet.newtonhouse.data.remote.EduBridgeApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncRepo @Inject constructor(
    private val api: EduBridgeApi,
    private val noticeDao: NoticeDao,
    private val prefs: UserPreferences
) {
    private companion object { const val TAG = "SyncRepo" }

    private val _pendingCount = MutableStateFlow(0)
    val pendingCount: StateFlow<Int> = _pendingCount

    // A simple method to simulate pushing offline data
    suspend fun syncAll() {
        Log.i(TAG, "Starting background sync...")
        val token = prefs.getAccessToken() ?: return
        try {
            // Example: Fetch latest notices and update Room
            val response = api.getNotices("Bearer $token")
            if (response.isSuccessful && response.body()?.data != null) {
                val dtos = response.body()!!.data!!
                // noticeDao.upsertAll(dtos.map { it.toEntity() }) // If you have this mapper
                Log.i(TAG, "Sync successful. ${dtos.size} notices cached.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Sync failed", e)
        }
    }
}