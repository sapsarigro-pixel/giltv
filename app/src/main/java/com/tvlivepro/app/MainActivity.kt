package com.tvlivepro.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.tvlivepro.app.data.PreferencesRepository
import com.tvlivepro.app.model.*
import com.tvlivepro.app.network.LoginBundle
import com.tvlivepro.app.network.XtreamApiClient
import com.tvlivepro.app.ui.screens.*
import com.tvlivepro.app.ui.theme.BgCanvas
import com.tvlivepro.app.ui.theme.TVLiveProTheme
import kotlinx.coroutines.launch

sealed class ScreenRoute {
    data object Login : ScreenRoute()
    data object Home : ScreenRoute()
    data object LiveTv : ScreenRoute()
    data object Vod : ScreenRoute()
    data object Series : ScreenRoute()
    data object Epg : ScreenRoute()
    data object MultiScreen : ScreenRoute()
    data object CatchUp : ScreenRoute()
    data object Search : ScreenRoute()
    data object Parental : ScreenRoute()
    data object Settings : ScreenRoute()
    data class Player(val title: String, val url: String, val isLive: Boolean, val resumeKey: String? = null) : ScreenRoute()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val repo = PreferencesRepository(applicationContext)
        val api = XtreamApiClient()

        setContent {
            TVLiveProTheme {
                TVLiveAppRoot(repo = repo, api = api)
            }
        }
    }
}

@Composable
fun TVLiveAppRoot(repo: PreferencesRepository, api: XtreamApiClient) {
    val scope = rememberCoroutineScope()
    var profiles by remember { mutableStateOf(repo.loadProfiles()) }
    var activeProfile by remember { mutableStateOf<UserProfile?>(null) }
    var bundle by remember { mutableStateOf<LoginBundle?>(null) }
    var settings by remember { mutableStateOf(repo.loadSettings()) }
    var parental by remember { mutableStateOf(repo.loadParental()) }
    var favLive by remember { mutableStateOf(repo.loadFavorites("live")) }
    var favVod by remember { mutableStateOf(repo.loadFavorites("vod")) }

    var route by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Login) }
    var previousRoute by remember { mutableStateOf<ScreenRoute>(ScreenRoute.Home) }
    var isLoading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    fun navigate(next: ScreenRoute) {
        previousRoute = route
        route = next
    }

    fun connectProfile(profile: UserProfile) {
        scope.launch {
            isLoading = true
            loginError = null
            runCatching { api.loginAndLoad(profile) }
                .onSuccess { loaded ->
                    activeProfile = profile
                    bundle = loaded
                    repo.saveActiveProfileId(profile.id)
                    route = ScreenRoute.Home
                }
                .onFailure { err ->
                    loginError = err.message ?: "Error al conectar con el servidor"
                    route = ScreenRoute.Login
                }
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        val savedId = repo.loadActiveProfileId()
        val initial = profiles.firstOrNull { it.id == savedId } ?: profiles.firstOrNull()
        if (initial != null) connectProfile(initial)
    }

    BackHandler(enabled = route !is ScreenRoute.Home && route !is ScreenRoute.Login) {
        route = when (route) {
            is ScreenRoute.Player -> previousRoute
            else -> ScreenRoute.Home
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(BgCanvas)) {
        when (val r = route) {
            is ScreenRoute.Login -> LoginScreen(
                profiles = profiles,
                error = loginError,
                onSelectProfile = { connectProfile(it) },
                onSaveAndConnect = { newProf ->
                    val updated = listOf(newProf) + profiles.filterNot { it.id == newProf.id }
                    profiles = updated
                    repo.saveProfiles(updated)
                    connectProfile(newProf)
                }
            )
            is ScreenRoute.Home -> HomeScreen(
                profile = activeProfile,
                bundle = bundle,
                settings = settings,
                favCount = favLive.size,
                onNavigate = { navigate(it) },
                onRefresh = { activeProfile?.let { connectProfile(it) } }
            )
            is ScreenRoute.LiveTv -> LiveTvScreen(
                profile = activeProfile,
                bundle = bundle,
                api = api,
                settings = settings,
                parental = parental,
                favorites = favLive,
                onToggleFavorite = { favLive = repo.toggleFavorite("live", it) },
                onPlayFullscreen = { title, url ->
                    navigate(ScreenRoute.Player(title, url, isLive = true))
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.Vod -> VodScreen(
                profile = activeProfile,
                bundle = bundle,
                api = api,
                favorites = favVod,
                onToggleFavorite = { favVod = repo.toggleFavorite("vod", it) },
                onPlay = { title, url, id ->
                    navigate(ScreenRoute.Player(title, url, isLive = false, resumeKey = id))
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.Series -> SeriesScreen(
                profile = activeProfile,
                bundle = bundle,
                api = api,
                onPlayEpisode = { title, url, id ->
                    navigate(ScreenRoute.Player(title, url, isLive = false, resumeKey = id))
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.Epg -> EpgScreen(
                profile = activeProfile,
                bundle = bundle,
                api = api,
                settings = settings,
                onPlayChannel = { title, url ->
                    navigate(ScreenRoute.Player(title, url, isLive = true))
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.MultiScreen -> MultiScreenView(
                profile = activeProfile,
                bundle = bundle,
                api = api,
                settings = settings,
                onExpandChannel = { title, url ->
                    navigate(ScreenRoute.Player(title, url, isLive = true))
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.CatchUp -> CatchUpScreen(
                profile = activeProfile,
                bundle = bundle,
                api = api,
                onPlayArchive = { title, url ->
                    navigate(ScreenRoute.Player(title, url, isLive = false))
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.Search -> SearchScreen(
                profile = activeProfile,
                bundle = bundle,
                api = api,
                settings = settings,
                onPlay = { title, url, isLive ->
                    navigate(ScreenRoute.Player(title, url, isLive = isLive))
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.Parental -> ParentalScreen(
                parental = parental,
                categories = bundle?.liveCategories ?: emptyList(),
                onUpdate = { next ->
                    parental = next
                    repo.saveParental(next)
                },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.Settings -> SettingsScreen(
                account = bundle?.accountStatus,
                settings = settings,
                onUpdateSettings = { next ->
                    settings = next
                    repo.saveSettings(next)
                },
                onSwitchUser = { route = ScreenRoute.Login },
                onBack = { route = ScreenRoute.Home }
            )
            is ScreenRoute.Player -> PlayerScreen(
                title = r.title,
                streamUrl = r.url,
                isLive = r.isLive,
                initialPositionMs = r.resumeKey?.let { repo.loadWatchPosition(it) } ?: 0L,
                onSavePosition = { pos -> r.resumeKey?.let { repo.saveWatchPosition(it, pos) } },
                onBack = { route = previousRoute }
            )
        }

        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xBB0B0F17)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = Color(0xFF0EA5E9))
                    Spacer(Modifier.height(12.dp))
                    Text("Cargando canales, VOD y guía EPG...", color = Color.White)
                }
            }
        }
    }
}
