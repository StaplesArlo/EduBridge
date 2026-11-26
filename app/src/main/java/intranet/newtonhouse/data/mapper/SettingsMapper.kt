package intranet.newtonhouse.data.mapper

import intranet.newtonhouse.data.local.entity.SettingsEntity
import intranet.newtonhouse.data.remote.model.Settings

fun SettingsEntity.toDomain() = Settings(
    userId = userId,
    language = language,
    notificationEnabled = notificationEnabled,
    biometricEnabled = biometricEnabled,
    darkModeEnabled = darkModeEnabled,
    weatherCity = weatherCity,
    updatedAt = updatedAt
)

fun Settings.toEntity() = SettingsEntity(
    userId = userId,
    language = language,
    notificationEnabled = notificationEnabled,
    biometricEnabled = biometricEnabled,
    darkModeEnabled = darkModeEnabled,
    weatherCity = weatherCity,
    updatedAt = updatedAt
)