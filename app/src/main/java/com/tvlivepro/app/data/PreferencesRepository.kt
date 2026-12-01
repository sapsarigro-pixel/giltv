package com.tvlivepro.app.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.tvlivepro.app.config.AppConfig
import com.tvlivepro.app.model.ParentalConfig
import com.tvlivepro.app.model.PlayerSettings
import com.tvlivepro.app.model.UserProfile

class PreferencesRepository(context: Context) {
    private val prefs = context.getSharedPreferences("tvlive_pro_store", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun loadProfiles(): List<UserProfile> {
        val raw = prefs.getString("profiles", null)
        if (!raw.isNullOrBlank()) {
            val type = object : TypeToken<List<UserProfile>>() {}.type
            return gson.fromJson(raw, type) ?: emptyList()
        }
        val pre = AppConfig.preloadedProfile()
        return if (pre != null) listOf(pre) else emptyList()
    }

    fun saveProfiles(list: List<UserProfile>) {
        prefs.edit().putString("profiles", gson.toJson(list)).apply()
    }

    fun loadActiveProfileId(): String? = prefs.getString("active_profile_id", null)

    fun saveActiveProfileId(id: String) {
        prefs.edit().putString("active_profile_id", id).apply()
    }

    fun loadFavorites(mediaType: String): Set<String> {
        return prefs.getStringSet("fav_$mediaType", emptySet())?.toSet() ?: emptySet()
    }

    fun toggleFavorite(mediaType: String, itemId: String): Set<String> {
        val next = loadFavorites(mediaType).toMutableSet()
        if (next.contains(itemId)) next.remove(itemId) else next.add(itemId)
        prefs.edit().putStringSet("fav_$mediaType", next).apply()
        return next
    }

    fun saveWatchPosition(itemId: String, positionMs: Long) {
        prefs.edit().putLong("resume_$itemId", positionMs).apply()
    }

    fun loadWatchPosition(itemId: String): Long = prefs.getLong("resume_$itemId", 0L)

    fun loadSettings(): PlayerSettings {
        val raw = prefs.getString("settings", null)
        return if (!raw.isNullOrBlank()) {
            gson.fromJson(raw, PlayerSettings::class.java)
        } else {
            PlayerSettings(
                streamFormat = AppConfig.DEFAULT_STREAM_FORMAT,
                epgOffsetHours = AppConfig.DEFAULT_EPG_OFFSET_HOURS,
                language = AppConfig.DEFAULT_LANGUAGE
            )
        }
    }

    fun saveSettings(settings: PlayerSettings) {
        prefs.edit().putString("settings", gson.toJson(settings)).apply()
    }

    fun loadParental(): ParentalConfig {
        val raw = prefs.getString("parental", null)
        return if (!raw.isNullOrBlank()) {
            gson.fromJson(raw, ParentalConfig::class.java)
        } else {
            ParentalConfig(pin = AppConfig.DEFAULT_PARENTAL_PIN)
        }
    }

    fun saveParental(config: ParentalConfig) {
        prefs.edit().putString("parental", gson.toJson(config)).apply()
    }
}
