package intranet.newtonhouse.data.repository

import android.util.Log
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.TeacherContactDto
import intranet.newtonhouse.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContactRepo @Inject constructor(
    private val api: EduBridgeApi,
    private val prefs: UserPreferences
) {
    private companion object { const val TAG = "ContactRepo" }

    suspend fun getContacts(): Resource<List<TeacherContactDto>> {
        val token = prefs.getAccessToken() ?: return Resource.Error("Not logged in")

        return try {
            val response = api.getContacts("Bearer $token")
            val body = response.body()

            if (!response.isSuccessful || body?.success != true) {
                return Resource.Error(body?.message ?: "Failed to fetch contacts")
            }

            Resource.Success(body.data ?: emptyList())
        } catch (e: IOException) {
            Log.e(TAG, "Network failure fetching contacts", e)
            Resource.Error("No internet connection")
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected error fetching contacts", e)
            Resource.Error("Failed to load contacts")
        }
    }
}