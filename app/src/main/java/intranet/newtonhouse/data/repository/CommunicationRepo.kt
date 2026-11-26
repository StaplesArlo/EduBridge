package intranet.newtonhouse.data.repository

import android.util.Log
import intranet.newtonhouse.data.local.dao.NoticeDao
import intranet.newtonhouse.data.local.entity.NoticeEntity
import intranet.newtonhouse.data.remote.EduBridgeApi
import intranet.newtonhouse.data.remote.dto.CreateNoticeDto
import intranet.newtonhouse.data.UserPreferences
import intranet.newtonhouse.data.remote.model.Notice
import intranet.newtonhouse.data.remote.model.NoticePriority
import intranet.newtonhouse.data.remote.dto.NoticeDto
import intranet.newtonhouse.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunicationRepo @Inject constructor(
    private val api: EduBridgeApi,
    private val noticeDao: NoticeDao,
    private val prefs: UserPreferences
) {
    private companion object { const val TAG = "CommRepo" }

    fun observeNotices(): Flow<List<Notice>> =
        noticeDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeUnreadNoticeCount(): Flow<Int> = noticeDao.observeUnreadCount()

    suspend fun refreshNotices(): Resource<List<Notice>> {
        val token = prefs.getAccessToken() ?: return Resource.Error("Not logged in")
        return try {
            // API fixed: removed EmptyRequest()
            val response = api.getNotices(token)
            val body = response.body()

            if (!response.isSuccessful || body?.success != true) {
                return Resource.Error(body?.message ?: "Failed to fetch notices")
            }

            val dtos = body.data ?: emptyList()
            noticeDao.upsertAll(dtos.map { it.toEntity() })
            Resource.Success(dtos.map { it.toDomain() })
        } catch (e: IOException) {
            Log.e(TAG, "Offline — using cache", e)
            Resource.Error("Offline — showing cached notices", e)
        }
    }

    suspend fun createNotice(title: String, body: String): Resource<Unit> {
        val token = prefs.getAccessToken() ?: return Resource.Error("Not logged in")
        return try {
            // API fixed: using CreateNoticeDto matching C# CreateNoticeDto
            val response = api.createNotice(
                token,
                CreateNoticeDto(noticeName = title, description = body)
            )
            if (response.isSuccessful && response.body()?.success == true) {
                refreshNotices() // refresh cache after posting
                Resource.Success(Unit)
            } else {
                Resource.Error(response.body()?.message ?: "Failed to post notice")
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Network error", e)
        }
    }

    suspend fun markNoticeRead(noticeId: Int) {
        noticeDao.markRead(noticeId)
    }

    private fun NoticeEntity.toDomain() = Notice(
        id = noticeId,
        title = title,
        body = body,
        audienceRole = audienceRole,
        gradeId = gradeId,
        publishedAt = publishedAt,
        expiresAt = expiresAt,
        isRead = isRead
    )

    private fun NoticeDto.toEntity() = NoticeEntity(
        noticeId = noticeID,
        title = noticeName,
        body = description ?: "",
        audienceRole = noticeType,
        gradeId = gradeID?.toString() ?: "",
        priority = NoticePriority.fromString(noticeType),
        publishedAt = runCatching { Instant.parse(datePosted) }.getOrDefault(Instant.now()),
        expiresAt = null,
        isRead = false
    )

    private fun NoticeDto.toDomain() = Notice(
        id = noticeID,
        title = noticeName,
        body = description ?: "",
        audienceRole = noticeType,
        gradeId = gradeID?.toString(),
        publishedAt = runCatching { Instant.parse(datePosted) }.getOrDefault(Instant.now()),
        expiresAt = null,
        isRead = false
    )
}