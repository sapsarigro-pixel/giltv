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
fun EpgScreen(
    profile: UserProfile?,
    bundle: LoginBundle?,
    api: XtreamApiClient,
    settings: PlayerSettings,
    onPlayChannel: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val channels = bundle?.liveChannels ?: emptyList()
    var activeCh by remember { mutableStateOf(channels.firstOrNull()) }
    var listings by remember { mutableStateOf<List<EpgListing>>(emptyList()) }

    LaunchedEffect(activeCh) {
        if (activeCh != null && profile != null) {
            listings = runCatching { api.fetchShortEpg(profile, activeCh!!.id) }.getOrDefault(emptyList())
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row { TextButton(onClick = onBack) { Text("← Volver") }; Text("Guía EPG", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LazyColumn(modifier = Modifier.weight(0.35f)) {
                items(channels) { ch ->
                    Text(ch.name, color = Color.White, modifier = Modifier.fillMaxWidth().clickable { activeCh = ch }.padding(10.dp))
                }
            }
            LazyColumn(modifier = Modifier.weight(0.65f)) {
                items(listings) { item ->
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).background(SurfaceCard, RoundedCornerShape(8.dp)).padding(12.dp)) {
                        Text("${item.start} - ${item.end}", color = SkyAccent, fontSize = 12.sp)
                        Text(item.title, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
                if (activeCh != null && profile != null) {
                    item {
                        Button(onClick = { onPlayChannel(activeCh!!.name, api.buildLiveUrl(profile, activeCh!!, settings.streamFormat)) }) {
                            Text("Ver ${activeCh!!.name} en Vivo")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MultiScreenView(
    profile: UserProfile?,
    bundle: LoginBundle?,
    api: XtreamApiClient,
    settings: PlayerSettings,
    onExpandChannel: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val channels = bundle?.liveChannels ?: emptyList()
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row { TextButton(onClick = onBack) { Text("← Volver") }; Text("Multi-Pantalla 2x2", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        Spacer(Modifier.height(10.dp))
        Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            for (row in 0..1) {
                Row(modifier = Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (col in 0..1) {
                        val idx = row * 2 + col
                        val ch = channels.getOrNull(idx)
                        Box(
                            modifier = Modifier.weight(1f).fillMaxHeight().background(SurfaceCard, RoundedCornerShape(10.dp))
                                .clickable(enabled = ch != null && profile != null) {
                                    onExpandChannel(ch!!.name, api.buildLiveUrl(profile!!, ch, settings.streamFormat))
                                }
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(ch?.name ?: "Cuadrante ${idx + 1}", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CatchUpScreen(
    profile: UserProfile?,
    bundle: LoginBundle?,
    api: XtreamApiClient,
    onPlayArchive: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val archiveChannels = (bundle?.liveChannels ?: emptyList()).filter { it.hasCatchUp }
    var chosen by remember { mutableStateOf(archiveChannels.firstOrNull()) }
    var listings by remember { mutableStateOf<List<EpgListing>>(emptyList()) }

    LaunchedEffect(chosen) {
        if (chosen != null && profile != null) {
            listings = runCatching { api.fetchShortEpg(profile, chosen!!.id) }.getOrDefault(emptyList())
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row { TextButton(onClick = onBack) { Text("← Volver") }; Text("Catch Up (TV Grabada)", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LazyColumn(modifier = Modifier.weight(0.35f)) {
                items(archiveChannels) { ch ->
                    Text(ch.name, color = Color.White, modifier = Modifier.fillMaxWidth().clickable { chosen = ch }.padding(10.dp))
                }
            }
            LazyColumn(modifier = Modifier.weight(0.65f)) {
                items(listings) { prog ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp).background(SurfaceCard, RoundedCornerShape(8.dp))
                            .clickable(enabled = chosen != null && profile != null) {
                                onPlayArchive(prog.title, api.buildCatchUpUrl(profile!!, chosen!!.id, prog.start))
                            }.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("${prog.start} · ${prog.title}", color = Color.White)
                        Text("Ver Grabación", color = SkyAccent)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    profile: UserProfile?,
    bundle: LoginBundle?,
    api: XtreamApiClient,
    settings: PlayerSettings,
    onPlay: (String, String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row { TextButton(onClick = onBack) { Text("← Volver") }; Text("Buscador Global", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        OutlinedTextField(value = query, onValueChange = { query = it }, label = { Text("Buscar canales o películas") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val chMatches = (bundle?.liveChannels ?: emptyList()).filter { it.name.contains(query, ignoreCase = true) }
            items(chMatches) { ch ->
                Text("[TV] ${ch.name}", color = Color.White, modifier = Modifier.fillMaxWidth().background(SurfaceCard, RoundedCornerShape(6.dp)).clickable {
                    profile?.let { onPlay(ch.name, api.buildLiveUrl(it, ch, settings.streamFormat), true) }
                }.padding(12.dp))
            }
            val vodMatches = (bundle?.vodMovies ?: emptyList()).filter { it.name.contains(query, ignoreCase = true) }
            items(vodMatches) { m ->
                Text("[Cine] ${m.name}", color = Color.White, modifier = Modifier.fillMaxWidth().background(SurfaceCard, RoundedCornerShape(6.dp)).clickable {
                    profile?.let { onPlay(m.name, api.buildVodUrl(it, m), false) }
                }.padding(12.dp))
            }
        }
    }
}

@Composable
fun ParentalScreen(
    parental: ParentalConfig,
    categories: List<CategoryItem>,
    onUpdate: (ParentalConfig) -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row { TextButton(onClick = onBack) { Text("← Volver") }; Text("Control Parental", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Activar bloqueo por PIN", color = Color.White)
            Switch(checked = parental.enabled, onCheckedChange = { onUpdate(parental.copy(enabled = it)) })
        }
        OutlinedTextField(
            value = parental.pin,
            onValueChange = { onUpdate(parental.copy(pin = it.filter(Char::isDigit).take(4))) },
            label = { Text("PIN de 4 dígitos") }
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { cat ->
                val locked = parental.lockedCategoryIds.contains(cat.id)
                Row(
                    modifier = Modifier.fillMaxWidth().background(SurfaceCard, RoundedCornerShape(8.dp)).clickable {
                        val next = parental.lockedCategoryIds.toMutableSet()
                        if (locked) next.remove(cat.id) else next.add(cat.id)
                        onUpdate(parental.copy(lockedCategoryIds = next))
                    }.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(cat.name, color = Color.White)
                    Text(if (locked) "Bloqueada" else "Abierta", color = if (locked) Color(0xFFEF4444) else TextMuted)
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    account: AccountStatus?,
    settings: PlayerSettings,
    onUpdateSettings: (PlayerSettings) -> Unit,
    onSwitchUser: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row { TextButton(onClick = onBack) { Text("← Volver") }; Text("Ajustes y Cuenta", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White) }
        Column(modifier = Modifier.fillMaxWidth().background(SurfaceCard, RoundedCornerShape(10.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Cuenta: ${account?.username ?: "-"} · Estado: ${account?.status ?: "-"} · Conexiones: ${account?.activeConnections}/${account?.maxConnections}", color = SkyAccent)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onUpdateSettings(settings.copy(streamFormat = if (settings.streamFormat == "hls") "ts" else "hls")) }) {
                    Text("Formato Stream: ${settings.streamFormat.uppercase()}")
                }
                Button(onClick = { onUpdateSettings(settings.copy(language = if (settings.language == "es") "en" else "es")) }) {
                    Text("Idioma: ${settings.language.uppercase()}")
                }
                OutlinedButton(onClick = onSwitchUser) { Text("Cambiar Perfil") }
            }
        }
    }
}
