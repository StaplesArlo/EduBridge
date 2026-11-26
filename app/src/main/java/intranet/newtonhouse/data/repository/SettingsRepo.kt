package intranet.newtonhouse.data.repository

import android.util.Log
import intranet.newtonhouse.data.local.dao.SettingsDao
import intranet.newtonhouse.data.mapper.toDomain
import intranet.newtonhouse.data.mapper.toEntity
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.remote.model.Settings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

class SettingsRepo(
    private val api: EduBridgeApi,
    private val dao: SettingsDao,
    private val prefs: UserPreferences
) {
    private companion object { const val TAG = "EduBridge-Repo-Settings" }

    fun observe(userId: Int): Flow<Settings> =
        dao.observe(userId).map { it?.toDomain() ?: Settings.default(userId) }

    suspend fun get(userId: Int): Settings =
        dao.get(userId)?.toDomain() ?: Settings.default(userId)

    suspend fun update(settings: Settings) {
        dao.upsert(settings.toEntity())
        prefs.setLanguage(settings.language)
        prefs.setBiometricEnabled(settings.biometricEnabled)
    }
}