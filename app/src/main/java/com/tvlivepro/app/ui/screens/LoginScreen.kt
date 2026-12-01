package com.tvlivepro.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tvlivepro.app.model.LoginType
import com.tvlivepro.app.model.UserProfile
import com.tvlivepro.app.ui.theme.SkyAccent
import com.tvlivepro.app.ui.theme.SurfaceCard
import com.tvlivepro.app.ui.theme.TextMuted

@Composable
fun LoginScreen(
    profiles: List<UserProfile>,
    error: String?,
    onSelectProfile: (UserProfile) -> Unit,
    onSaveAndConnect: (UserProfile) -> Unit
) {
    var mode by remember { mutableStateOf(LoginType.XTREAM) }
    var name by remember { mutableStateOf("") }
    var server by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var m3uUrl by remember { mutableStateOf("") }

    Row(modifier = Modifier.fillMaxSize().padding(28.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        Column(
            modifier = Modifier.weight(0.42f).fillMaxHeight()
                .background(SurfaceCard, RoundedCornerShape(12.dp)).padding(20.dp)
        ) {
            Text("TVLive Pro", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Perfiles Guardados", fontSize = 13.sp, color = TextMuted)
            Spacer(Modifier.height(16.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(profiles) { prof ->
                    Column(
                        modifier = Modifier.fillMaxWidth()
                            .background(Color(0xFF1A2234), RoundedCornerShape(8.dp))
                            .clickable { onSelectProfile(prof) }
                            .padding(14.dp)
                    ) {
                        Text(prof.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(
                            "${prof.loginType.name} · ${prof.serverUrl.ifBlank { prof.m3uUrl }}",
                            color = SkyAccent,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.weight(0.58f).fillMaxHeight()
                .background(SurfaceCard, RoundedCornerShape(12.dp)).padding(24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { mode = LoginType.XTREAM },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (mode == LoginType.XTREAM) SkyAccent else Color(0xFF1A2234)
                        )
                    ) { Text("Xtream Codes API") }
                    Button(
                        onClick = { mode = LoginType.M3U },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (mode == LoginType.M3U) SkyAccent else Color(0xFF1A2234)
                        )
                    ) { Text("Playlist M3U URL") }
                }

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Nombre del Perfil") }, modifier = Modifier.fillMaxWidth())

                if (mode == LoginType.XTREAM) {
                    OutlinedTextField(value = server, onValueChange = { server = it }, label = { Text("URL del Servidor (http://...)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Usuario") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Contraseña") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.weight(1f))
                    }
                } else {
                    OutlinedTextField(value = m3uUrl, onValueChange = { m3uUrl = it }, label = { Text("URL Lista M3U / M3U8") }, modifier = Modifier.fillMaxWidth())
                }

                if (!error.isNullOrBlank()) {
                    Text(error, color = Color(0xFFEF4444), fontSize = 13.sp)
                }
            }

            Button(
                onClick = {
                    onSaveAndConnect(
                        UserProfile(
                            id = "prof_${System.currentTimeMillis()}",
                            name = name.ifBlank { "Mi Lista IPTV" },
                            loginType = mode,
                            serverUrl = server.trim(),
                            username = username.trim(),
                            password = password,
                            m3uUrl = m3uUrl.trim()
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text("Conectar y Guardar Perfil", fontWeight = FontWeight.Bold)
            }
        }
    }
}
