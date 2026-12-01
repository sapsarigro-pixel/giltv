package com.tvlivepro.app.network

import android.util.Base64
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.tvlivepro.app.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

data class LoginBundle(
    val accountStatus: AccountStatus,
    val liveCategories: List<CategoryItem> = emptyList(),
    val liveChannels: List<LiveChannel> = emptyList(),
    val vodCategories: List<CategoryItem> = emptyList(),
    val vodMovies: List<VodMovie> = emptyList(),
    val seriesCategories: List<CategoryItem> = emptyList(),
    val seriesList: List<SeriesItem> = emptyList()
)

class XtreamApiClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()
    private val gson = Gson()

    private suspend fun getString(url: String): String = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "TVLivePro-Android/1.0")
            .build()
        client.newCall(req).execute().use { res ->
            if (!res.isSuccessful) throw IllegalStateException("HTTP ${res.code}")
            res.body?.string() ?: ""
        }
    }

    private fun normalizeBase(raw: String): String {
        val trimmed = raw.trim().trimEnd('/')
        return if (trimmed.startsWith("http", ignoreCase = true)) trimmed else "http://$trimmed"
    }

    private fun apiUrl(p: UserProfile, action: String? = null, extra: String? = null): String {
        val base = normalizeBase(p.serverUrl)
        val sb = StringBuilder("$base/player_api.php?username=${p.username}&password=${p.password}")
        if (!action.isNullOrBlank()) sb.append("&action=").append(action)
        if (!extra.isNullOrBlank()) sb.append("&").append(extra)
        return sb.toString()
    }

    fun buildLiveUrl(p: UserProfile, ch: LiveChannel, format: String): String {
        if (p.loginType == LoginType.M3U || ch.directStreamUrl.isNotBlank()) return ch.directStreamUrl
        val ext = if (format == "ts") "ts" else "m3u8"
        return "${normalizeBase(p.serverUrl)}/live/${p.username}/${p.password}/${ch.id}.$ext"
    }

    fun buildVodUrl(p: UserProfile, m: VodMovie): String {
        val ext = m.extension.ifBlank { "mp4" }
        return "${normalizeBase(p.serverUrl)}/movie/${p.username}/${p.password}/${m.id}.$ext"
    }

    fun buildSeriesUrl(p: UserProfile, ep: EpisodeItem): String {
        val ext = ep.extension.ifBlank { "mp4" }
        return "${normalizeBase(p.serverUrl)}/series/${p.username}/${p.password}/${ep.id}.$ext"
    }

    fun buildCatchUpUrl(p: UserProfile, streamId: String, startFormatted: String, durationMin: Int = 60): String {
        return "${normalizeBase(p.serverUrl)}/timeshift/${p.username}/${p.password}/$durationMin/$startFormatted/$streamId.ts"
    }

    suspend fun loginAndLoad(p: UserProfile): LoginBundle {
        if (p.loginType == LoginType.M3U) {
            val raw = getString(p.m3uUrl)
            val parsed = parseM3U(raw)
            return LoginBundle(
                accountStatus = AccountStatus(username = p.name, status = "Active", expiresAt = "Ilimitado"),
                liveCategories = parsed.first,
                liveChannels = parsed.second
            )
        }

        val authBody = getString(apiUrl(p))
        val root = JsonParser.parseString(authBody).asJsonObject
        val userInfo = root.getAsJsonObject("user_info")
            ?: throw IllegalStateException("Respuesta Xtream invalida")
        if ((userInfo.get("auth")?.asInt ?: 0) == 0) {
            throw IllegalStateException("Usuario o contrasena incorrectos")
        }

        val status = AccountStatus(
            username = userInfo.get("username")?.asString ?: p.username,
            status = userInfo.get("status")?.asString ?: "Active",
            expiresAt = userInfo.get("exp_date")?.asString ?: "Activo",
            activeConnections = userInfo.get("active_cons")?.asString ?: "1",
            maxConnections = userInfo.get("max_connections")?.asString ?: "1"
        )

        val liveCats = parseCategories(getString(apiUrl(p, "get_live_categories")))
        val liveStreams = parseLiveStreams(getString(apiUrl(p, "get_live_streams")))
        val vodCats = parseCategories(getString(apiUrl(p, "get_vod_categories")))
        val vodItems = parseVodStreams(getString(apiUrl(p, "get_vod_streams")))
        val serCats = parseCategories(getString(apiUrl(p, "get_series_categories")))
        val serItems = parseSeries(getString(apiUrl(p, "get_series")))

        return LoginBundle(status, liveCats, liveStreams, vodCats, vodItems, serCats, serItems)
    }

    suspend fun fetchShortEpg(p: UserProfile, streamId: String): List<EpgListing> {
        if (p.loginType == LoginType.M3U) return emptyList()
        val body = getString(apiUrl(p, "get_short_epg", "stream_id=$streamId&limit=8"))
        val obj = JsonParser.parseString(body).asJsonObject
        val arr = obj.getAsJsonArray("epg_listings") ?: return emptyList()
        return arr.map { el ->
            val o = el.asJsonObject
            val rawTitle = o.get("title")?.asString ?: ""
            val decodedTitle = runCatching {
                String(Base64.decode(rawTitle, Base64.DEFAULT))
            }.getOrDefault(rawTitle)
            EpgListing(
                title = decodedTitle.ifBlank { rawTitle },
                start = o.get("start")?.asString ?: "",
                end = o.get("end")?.asString ?: "",
                description = o.get("description")?.asString ?: ""
            )
        }
    }

    suspend fun fetchSeriesEpisodes(p: UserProfile, seriesId: String): List<EpisodeItem> {
        val body = getString(apiUrl(p, "get_series_info", "series_id=$seriesId"))
        val root = JsonParser.parseString(body).asJsonObject
        val episodesObj = root.getAsJsonObject("episodes") ?: return emptyList()
        val out = mutableListOf<EpisodeItem>()
        for (seasonKey in episodesObj.keySet()) {
            val arr = episodesObj.getAsJsonArray(seasonKey) ?: continue
            val sNum = seasonKey.toIntOrNull() ?: 1
            arr.forEach { el ->
                val o = el.asJsonObject
                out.add(
                    EpisodeItem(
                        id = o.get("id")?.asString ?: "",
                        season = sNum,
                        episodeNum = o.get("episode_num")?.asInt ?: 1,
                        title = o.get("title")?.asString ?: "Episodio",
                        extension = o.get("container_extension")?.asString ?: "mp4"
                    )
                )
            }
        }
        return out
    }

    private fun parseCategories(json: String): List<CategoryItem> {
        val arr = runCatching { JsonParser.parseString(json).asJsonArray }.getOrNull() ?: return emptyList()
        return arr.mapNotNull { el ->
            val o = el.asJsonObject
            val id = o.get("category_id")?.asString ?: return@mapNotNull null
            val name = o.get("category_name")?.asString ?: "Categoria"
            CategoryItem(id, name)
        }
    }

    private fun parseLiveStreams(json: String): List<LiveChannel> {
        val arr = runCatching { JsonParser.parseString(json).asJsonArray }.getOrNull() ?: return emptyList()
        return arr.mapIndexedNotNull { idx, el ->
            val o = el.asJsonObject
            val id = o.get("stream_id")?.asString ?: return@mapIndexedNotNull null
            LiveChannel(
                id = id,
                num = o.get("num")?.asInt ?: (idx + 1),
                name = o.get("name")?.asString ?: "Canal ${idx + 1}",
                categoryId = o.get("category_id")?.asString ?: "all",
                logoUrl = o.get("stream_icon")?.asString ?: "",
                hasCatchUp = (o.get("tv_archive")?.asInt ?: 0) == 1
            )
        }
    }

    private fun parseVodStreams(json: String): List<VodMovie> {
        val arr = runCatching { JsonParser.parseString(json).asJsonArray }.getOrNull() ?: return emptyList()
        return arr.mapNotNull { el ->
            val o = el.asJsonObject
            val id = o.get("stream_id")?.asString ?: return@mapNotNull null
            VodMovie(
                id = id,
                name = o.get("name")?.asString ?: "Pelicula",
                categoryId = o.get("category_id")?.asString ?: "all",
                posterUrl = o.get("stream_icon")?.asString ?: "",
                rating = o.get("rating")?.asString ?: "",
                extension = o.get("container_extension")?.asString ?: "mp4"
            )
        }
    }

    private fun parseSeries(json: String): List<SeriesItem> {
        val arr = runCatching { JsonParser.parseString(json).asJsonArray }.getOrNull() ?: return emptyList()
        return arr.mapNotNull { el ->
            val o = el.asJsonObject
            val id = o.get("series_id")?.asString ?: return@mapNotNull null
            SeriesItem(
                id = id,
                name = o.get("name")?.asString ?: "Serie",
                categoryId = o.get("category_id")?.asString ?: "all",
                coverUrl = o.get("cover")?.asString ?: "",
                rating = o.get("rating")?.asString ?: "",
                plot = o.get("plot")?.asString ?: ""
            )
        }
    }

    fun parseM3U(raw: String): Pair<List<CategoryItem>, List<LiveChannel>> {
        val catMap = linkedMapOf<String, String>()
        val channels = mutableListOf<LiveChannel>()
        var pendingName: String? = null
        var pendingGroup = "General"
        var pendingLogo = ""
        var num = 1

        raw.lineSequence().forEach { lineRaw ->
            val line = lineRaw.trim()
            if (line.startsWith("#EXTINF")) {
                pendingGroup = Regex("group-title=\"([^\"]*)\"").find(line)?.groupValues?.getOrNull(1)?.ifBlank { "General" } ?: "General"
                pendingLogo = Regex("tvg-logo=\"([^\"]*)\"").find(line)?.groupValues?.getOrNull(1) ?: ""
                pendingName = line.substringAfterLast(',', "Canal $num").trim()
            } else if (line.isNotBlank() && !line.startsWith("#") && pendingName != null) {
                val catId = catMap.getOrPut(pendingGroup) { "m3u_${catMap.size + 1}" }
                channels.add(
                    LiveChannel(
                        id = "m3u_$num",
                        num = num,
                        name = pendingName!!,
                        categoryId = catId,
                        logoUrl = pendingLogo,
                        directStreamUrl = line
                    )
                )
                num++
                pendingName = null
            }
        }
        val categories = catMap.entries.map { CategoryItem(it.value, it.key) }
        return categories to channels
    }
}
