package intranet.newtonhouse.data.mapper

import intranet.newtonhouse.data.local.entity.NoticeEntity
import intranet.newtonhouse.data.remote.model.Notice
import intranet.newtonhouse.data.remote.dto.NoticeDto
import intranet.newtonhouse.data.remote.model.NoticePriority
import java.time.Instant

fun NoticeEntity.toDomain() = Notice(
    id = noticeId,
    title = title,
    body = body,
    audienceRole = audienceRole,
    gradeId = gradeId,
    publishedAt = publishedAt,
    expiresAt = expiresAt,
    isRead = isRead
)

fun Notice.toEntity() = NoticeEntity(
    noticeId = id,
    title = title,
    body = body,
    audienceRole = audienceRole,
    gradeId = gradeId,
    priority = NoticePriority.MEDIUM,
    publishedAt = publishedAt,
    expiresAt = expiresAt,
    isRead = isRead
)

fun NoticeDto.toDomain() = Notice(
    id = noticeID,
    title = noticeName,
    body = description ?: "",
    audienceRole = noticeType,
    gradeId = gradeID?.toString(),
    publishedAt = runCatching { Instant.parse(datePosted) }.getOrDefault(Instant.now()),
    expiresAt = null,
    isRead = false
)

fun NoticeDto.toEntity() = NoticeEntity(
    noticeId = noticeID,
    title = noticeName,
    body = description ?: "",
    audienceRole = noticeType,
    gradeId = gradeID?.toString(),
    priority = NoticePriority.MEDIUM,
    publishedAt = runCatching { Instant.parse(datePosted) }.getOrDefault(Instant.now()),
    expiresAt = null,
    isRead = false
)
