package com.tvlivepro.app.model

enum class LoginType { XTREAM, M3U }

data class UserProfile(
    val id: String,
    val name: String,
    val loginType: LoginType,
    val serverUrl: String = "",
    val username: String = "",
    val password: String = "",
    val m3uUrl: String = "",
    val epgUrl: String = ""
)

data class AccountStatus(
    val username: String = "Usuario",
    val status: String = "Active",
    val expiresAt: String = "Ilimitado",
    val activeConnections: String = "1",
    val maxConnections: String = "1"
)

data class CategoryItem(
    val id: String,
    val name: String
)

data class LiveChannel(
    val id: String,
    val num: Int,
    val name: String,
    val categoryId: String,
    val logoUrl: String = "",
    val hasCatchUp: Boolean = false,
    val directStreamUrl: String = ""
)

data class VodMovie(
    val id: String,
    val name: String,
    val categoryId: String,
    val posterUrl: String = "",
    val rating: String = "",
    val year: String = "",
    val duration: String = "",
    val plot: String = "",
    val director: String = "",
    val cast: String = "",
    val extension: String = "mp4"
)

data class SeriesItem(
    val id: String,
    val name: String,
    val categoryId: String,
    val coverUrl: String = "",
    val rating: String = "",
    val plot: String = ""
)

data class EpisodeItem(
    val id: String,
    val season: Int,
    val episodeNum: Int,
    val title: String,
    val duration: String = "",
    val synopsis: String = "",
    val extension: String = "mp4"
)

data class EpgListing(
    val title: String,
    val start: String,
    val end: String,
    val description: String = ""
)

data class PlayerSettings(
    val streamFormat: String = "hls",
    val epgOffsetHours: Int = 0,
    val language: String = "es",
    val autoRefreshEpg: Boolean = true
)

data class ParentalConfig(
    val enabled: Boolean = false,
    val pin: String = "0000",
    val lockedCategoryIds: Set<String> = emptySet()
)
