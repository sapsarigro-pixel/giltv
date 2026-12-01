package com.tvlivepro.app.config

import com.tvlivepro.app.model.LoginType
import com.tvlivepro.app.model.UserProfile

object AppConfig {
    const val APP_NAME = "TVLive Pro"
    const val VERSION_NAME = "1.0.0"
    const val DEFAULT_LANGUAGE = "es"
    const val DEFAULT_STREAM_FORMAT = "hls"
    const val DEFAULT_EPG_OFFSET_HOURS = 0
    const val DEFAULT_PARENTAL_PIN = "0000"

    fun preloadedProfile(): UserProfile? {
        val server = ""
        val m3u = ""
        if (server.isBlank() && m3u.isBlank()) return null
        return UserProfile(
            id = "default_profile",
            name = "Mi Lista TVLive",
            loginType = if ("xtream" == "m3u") LoginType.M3U else LoginType.XTREAM,
            serverUrl = server,
            username = "",
            password = "",
            m3uUrl = m3u,
            epgUrl = ""
        )
    }
}
