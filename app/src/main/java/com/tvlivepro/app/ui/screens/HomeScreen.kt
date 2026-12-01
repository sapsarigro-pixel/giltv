package com.tvlivepro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tvlivepro.app.ScreenRoute
import com.tvlivepro.app.model.PlayerSettings
import com.tvlivepro.app.model.UserProfile
import com.tvlivepro.app.network.LoginBundle
import com.tvlivepro.app.ui.theme.SkyAccent
import com.tvlivepro.app.ui.theme.SurfaceCard
import com.tvlivepro.app.ui.theme.TextMuted
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    profile: UserProfile?,
    bundle: LoginBundle?,
    settings: PlayerSettings,
    favCount: Int,
    onNavigate: (ScreenRoute) -> Unit,
    onRefresh: () -> Unit
) {
    val timeStr = remember { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.SpaceBetween) {
        // Barra Superior
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("TVLive Pro", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { onNavigate(ScreenRoute.Search) }) { Text("Buscar") }
                TextButton(onClick = onRefresh) { Text("Actualizar") }
                TextButton(onClick = { onNavigate(ScreenRoute.Login) }) { Text(profile?.name ?: "Perfil") }
                TextButton(onClick = { onNavigate(ScreenRoute.Settings) }) { Text("Ajustes") }
                Text(timeStr, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }

        // 3 Tarjetas Primarias
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            HeroTile(
                title = "TV EN VIVO",
                subtitle = "${bundle?.liveChannels?.size ?: 0} canales HD/4K",
                accent = SkyAccent,
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(ScreenRoute.LiveTv) }
            )
            HeroTile(
                title = "PELÍCULAS",
                subtitle = "${bundle?.vodMovies?.size ?: 0} películas VOD",
                accent = Color(0xFF6366F1),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(ScreenRoute.Vod) }
            )
            HeroTile(
                title = "SERIES",
                subtitle = "${bundle?.seriesList?.size ?: 0} series disponibles",
                accent = Color(0xFF14B8A6),
                modifier = Modifier.weight(1f).fillMaxHeight(),
                onClick = { onNavigate(ScreenRoute.Series) }
            )
        }

        // Barra Secundaria Inferior
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            QuickTile("GUÍA EPG", "Programación", Modifier.weight(1f)) { onNavigate(ScreenRoute.Epg) }
            QuickTile("MULTI-PANTALLA", "4 canales 2x2", Modifier.weight(1f)) { onNavigate(ScreenRoute.MultiScreen) }
            QuickTile("CATCH UP", "TV grabada", Modifier.weight(1f)) { onNavigate(ScreenRoute.CatchUp) }
            QuickTile("FAVORITOS", "$favCount guardados", Modifier.weight(1f)) { onNavigate(ScreenRoute.LiveTv) }
            QuickTile("PARENTAL", "PIN seguro", Modifier.weight(1f)) { onNavigate(ScreenRoute.Parental) }
            QuickTile("AJUSTES", settings.streamFormat.uppercase(), Modifier.weight(1f)) { onNavigate(ScreenRoute.Settings) }
        }
    }
}

@Composable
private fun HeroTile(title: String, subtitle: String, accent: Color, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .background(SurfaceCard, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.width(48.dp).height(4.dp).background(accent, RoundedCornerShape(2.dp)))
        Column {
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, fontSize = 13.sp, color = TextMuted)
        }
    }
}

@Composable
private fun QuickTile(title: String, sub: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .background(SurfaceCard, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Text(sub, fontSize = 11.sp, color = TextMuted)
    }
}
