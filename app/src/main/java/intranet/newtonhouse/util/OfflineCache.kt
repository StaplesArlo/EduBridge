package intranet.newtonhouse.util

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import intranet.newtonhouse.data.remote.dto.EventDto
import intranet.newtonhouse.data.remote.dto.MarkRecordDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineCache @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sharedPreferences = context.getSharedPreferences("offline_cache", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun clear() {
        sharedPreferences.edit().clear().apply()
    }

    fun saveEvents(events: List<EventDto>) {
        val json = gson.toJson(events)
        sharedPreferences.edit().putString("events", json).apply()
    }

    fun loadEvents(): List<EventDto> {
        val json = sharedPreferences.getString("events", null)
        if (json == null) {
            return emptyList()
        }

        return try {
            val listType = object : TypeToken<List<EventDto>>() {}.type
            val events: List<EventDto> = gson.fromJson(json, listType)
            events
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveMarks(studentId: Int, marks: List<MarkRecordDto>) {
        val json = gson.toJson(marks)
        sharedPreferences.edit().putString("marks_$studentId", json).apply()
    }

    fun loadMarks(studentId: Int): List<MarkRecordDto> {
        val json = sharedPreferences.getString("marks_$studentId", null)
        if (json == null) {
            return emptyList()
        }

        return try {
            val listType = object : TypeToken<List<MarkRecordDto>>() {}.type
            val marks: List<MarkRecordDto> = gson.fromJson(json, listType)
            marks
        } catch (e: Exception) {
            emptyList()
        }
    }
}
