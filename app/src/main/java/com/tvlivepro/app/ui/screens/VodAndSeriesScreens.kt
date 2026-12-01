package com.tvlivepro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tvlivepro.app.model.*
import com.tvlivepro.app.network.LoginBundle
import com.tvlivepro.app.network.XtreamApiClient
import com.tvlivepro.app.ui.theme.SkyAccent
import com.tvlivepro.app.ui.theme.SurfaceCard
import com.tvlivepro.app.ui.theme.TextMuted

@Composable
fun VodScreen(
    profile: UserProfile?,
    bundle: LoginBundle?,
    api: XtreamApiClient,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onPlay: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    val movies = bundle?.vodMovies ?: emptyList()
    var selectedCat by remember { mutableStateOf("all") }
    var detailMovie by remember { mutableStateOf<VodMovie?>(null) }
    val cats = remember(bundle) {
        listOf(CategoryItem("all", "Todas"), CategoryItem("fav", "Favoritas")) + (bundle?.vodCategories ?: emptyList())
    }

    val filtered = remember(selectedCat, movies, favorites) {
        movies.filter { m ->
            when (selectedCat) {
                "all" -> true
                "fav" -> favorites.contains(m.id)
                else -> m.categoryId == selectedCat
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { if (detailMovie != null) detailMovie = null else onBack() }) { Text("← Volver") }
            Text("Películas VOD", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(10.dp))

        if (detailMovie != null && profile != null) {
            val m = detailMovie!!
            Column(modifier = Modifier.fillMaxSize().background(SurfaceCard, RoundedCornerShape(12.dp)).padding(24.dp)) {
                Text(m.name, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(m.plot.ifBlank { "Película bajo demanda lista para reproducción." }, color = TextMuted)
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { onPlay(m.name, api.buildVodUrl(profile, m), m.id) }) { Text("Reproducir") }
                    OutlinedButton(onClick = { onToggleFavorite(m.id) }) {
                        Text(if (favorites.contains(m.id)) "Quitar Favorito" else "Agregar a Favoritos")
                    }
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LazyColumn(modifier = Modifier.weight(0.25f).fillMaxHeight().background(SurfaceCard, RoundedCornerShape(10.dp)).padding(8.dp)) {
                    items(cats) { cat ->
                        Text(
                            cat.name,
                            color = if (selectedCat == cat.id) SkyAccent else Color.White,
                            modifier = Modifier.fillMaxWidth().clickable { selectedCat = cat.id }.padding(10.dp)
                        )
                    }
                }
                LazyVerticalGrid(columns = GridCells.Adaptive(160.dp), modifier = Modifier.weight(0.75f), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(filtered) { movie ->
                        Column(
                            modifier = Modifier.background(SurfaceCard, RoundedCornerShape(10.dp))
                                .clickable { detailMovie = movie }
                                .padding(14.dp)
                        ) {
                            Text(movie.name, color = Color.White, fontWeight = FontWeight.SemiBold, maxLines = 2)
                            if (movie.rating.isNotBlank()) Text("★ ${movie.rating}", color = Color(0xFFFBBF24), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SeriesScreen(
    profile: UserProfile?,
    bundle: LoginBundle?,
    api: XtreamApiClient,
    onPlayEpisode: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    val series = bundle?.seriesList ?: emptyList()
    var selectedSeries by remember { mutableStateOf<SeriesItem?>(null) }
    var episodes by remember { mutableStateOf<List<EpisodeItem>>(emptyList()) }

    LaunchedEffect(selectedSeries) {
        val ser = selectedSeries
        if (ser != null && profile != null) {
            episodes = runCatching { api.fetchSeriesEpisodes(profile, ser.id) }.getOrDefault(emptyList())
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = { if (selectedSeries != null) selectedSeries = null else onBack() }) { Text("← Volver") }
            Text(selectedSeries?.name ?: "Series", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(10.dp))

        if (selectedSeries != null && profile != null) {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(episodes) { ep ->
                    Row(
                        modifier = Modifier.fillMaxWidth().background(SurfaceCard, RoundedCornerShape(8.dp))
                            .clickable { onPlayEpisode("${selectedSeries!!.name} T${ep.season}E${ep.episodeNum}", api.buildSeriesUrl(profile, ep), ep.id) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("T${ep.season} E${ep.episodeNum} · ${ep.title}", color = Color.White)
                        Text("Reproducir", color = SkyAccent)
                    }
                }
            }
        } else {
            LazyVerticalGrid(columns = GridCells.Adaptive(180.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(series) { ser ->
                    Column(
                        modifier = Modifier.background(SurfaceCard, RoundedCornerShape(10.dp))
                            .clickable { selectedSeries = ser }
                            .padding(14.dp)
                    ) {
                        Text(ser.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
