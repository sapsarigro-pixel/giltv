package com.tvlivepro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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
fun LiveTvScreen(
    profile: UserProfile?,
    bundle: LoginBundle?,
    api: XtreamApiClient,
    settings: PlayerSettings,
    parental: ParentalConfig,
    favorites: Set<String>,
    onToggleFavorite: (String) -> Unit,
    onPlayFullscreen: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val allChannels = bundle?.liveChannels ?: emptyList()
    val categories = remember(bundle) {
        listOf(CategoryItem("all", "Todos"), CategoryItem("fav", "Favoritos")) + (bundle?.liveCategories ?: emptyList())
    }
    var selectedCatId by remember { mutableStateOf("all") }
    var selectedChannel by remember { mutableStateOf(allChannels.firstOrNull()) }
    var epgList by remember { mutableStateOf<List<EpgListing>>(emptyList()) }
    var unlocked by remember { mutableStateOf(false) }
    var pinDialogForCat by remember { mutableStateOf<String?>(null) }
    var pinEntry by remember { mutableStateOf("") }

    val filtered = remember(selectedCatId, allChannels, favorites, unlocked, parental) {
        allChannels.filter { ch ->
            when (selectedCatId) {
                "all" -> !parental.enabled || unlocked || !parental.lockedCategoryIds.contains(ch.categoryId)
                "fav" -> favorites.contains(ch.id)
                else -> ch.categoryId == selectedCatId
            }
        }
    }

    LaunchedEffect(selectedChannel) {
        val ch = selectedChannel
        if (ch != null && profile != null) {
            epgList = runCatching { api.fetchShortEpg(profile, ch.id) }.getOrDefault(emptyList())
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TextButton(onClick = onBack) { Text("← Volver") }
            Text("TV en Vivo", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }
        Spacer(Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LazyColumn(modifier = Modifier.weight(0.24f).fillMaxHeight().background(SurfaceCard, RoundedCornerShape(10.dp)).padding(8.dp)) {
                items(categories) { cat ->
                    val active = cat.id == selectedCatId
                    Text(
                        text = cat.name,
                        color = if (active) Color.Black else Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.fillMaxWidth()
                            .background(if (active) SkyAccent else Color.Transparent, RoundedCornerShape(6.dp))
                            .clickable {
                                if (parental.enabled && parental.lockedCategoryIds.contains(cat.id) && !unlocked) {
                                    pinEntry = ""
                                    pinDialogForCat = cat.id
                                } else {
                                    selectedCatId = cat.id
                                }
                            }
                            .padding(10.dp)
                    )
                }
            }

            LazyColumn(modifier = Modifier.weight(0.36f).fillMaxHeight().background(SurfaceCard, RoundedCornerShape(10.dp)).padding(8.dp)) {
                items(filtered) { ch ->
                    val isFav = favorites.contains(ch.id)
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .background(if (selectedChannel?.id == ch.id) Color(0xFF1E293B) else Color.Transparent, RoundedCornerShape(6.dp))
                            .clickable { selectedChannel = ch }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${ch.num}. ${ch.name}", color = Color.White, fontSize = 13.sp, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onToggleFavorite(ch.id) }) {
                            Text(if (isFav) "★" else "☆", color = if (isFav) Color(0xFFFBBF24) else TextMuted)
                        }
                    }
                }
            }

            Column(
                modifier = Modifier.weight(0.40f).fillMaxHeight().background(SurfaceCard, RoundedCornerShape(10.dp)).padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val ch = selectedChannel
                if (ch != null && profile != null) {
                    val streamUrl = api.buildLiveUrl(profile, ch, settings.streamFormat)
                    Column {
                        Text(ch.name, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick = { onPlayFullscreen(ch.name, streamUrl) }, modifier = Modifier.fillMaxWidth()) {
                            Text("Reproducir en Pantalla Completa")
                        }
                        Spacer(Modifier.height(14.dp))
                        Text("Guía EPG", color = SkyAccent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        epgList.forEach { e ->
                            Text("${e.start} - ${e.end} · ${e.title}", color = Color.White, fontSize = 12.sp)
                        }
                    }
                } else {
                    Text("Selecciona un canal para ver detalles", color = TextMuted)
                }
            }
        }
    }

    if (pinDialogForCat != null) {
        AlertDialog(
            onDismissRequest = { pinDialogForCat = null },
            title = { Text("Categoría Bloqueada") },
            text = {
                OutlinedTextField(value = pinEntry, onValueChange = { pinEntry = it.take(4) }, label = { Text("Ingresa PIN de 4 dígitos") })
            },
            confirmButton = {
                Button(onClick = {
                    if (pinEntry == parental.pin) {
                        unlocked = true
                        selectedCatId = pinDialogForCat!!
                    }
                    pinDialogForCat = null
                }) { Text("Desbloquear") }
            }
        )
    }
}
