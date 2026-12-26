package com.tria.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF050505)
private val Panel = Color(0xFF111116)
private val PanelRaised = Color(0xFF1B1B23)
private val Glass = Color(0xFF20202A)
private val Teal = Color(0xFFFF1738)
private val Blue = Color(0xFF2868FF)
private val Muted = Color(0xFF899397)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TriaApp() }
    }
}

@Composable
fun TriaApp() {
    var section by remember { mutableStateOf("Estudio") }
    var tracks by remember { mutableStateOf(listOf<String>()) }
    var addDialog by remember { mutableStateOf(false) }
    var menuTrack by remember { mutableStateOf<String?>(null) }
    var playing by remember { mutableStateOf(false) }
    MaterialTheme(colorScheme = darkColorScheme(primary = Teal, background = Bg, surface = Panel)) {
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF101018), Bg, Color(0xFF08080C)))).statusBarsPadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().height(58.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("T", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text("R", color = Teal, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text("I", color = Blue, fontSize = 23.sp, fontWeight = FontWeight.Black)
                    Text("A", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Black)
                }
                Column { Text("TRIA", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp); Text("S T U D I O", color = Muted, fontSize = 7.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp) }
                Spacer(Modifier.weight(1f))
                Text("Exportar", color = Color.White, modifier = Modifier.shadow(8.dp, RoundedCornerShape(18.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFFF2448), Color(0xFFB90F35))), RoundedCornerShape(18.dp)).clickable { }.padding(horizontal = 16.dp, vertical = 9.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("Estudio", "Efectos", "Mixer", "Sonidos").forEach { tab ->
                    val active = section == tab
                    Text(tab, color = if (active) Teal else Muted, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f).background(if (active) Brush.horizontalGradient(listOf(Color(0xFF4A1524), Color(0xFF21131D))) else Brush.horizontalGradient(listOf(PanelRaised, PanelRaised)), RoundedCornerShape(14.dp)).border(if (active) 1.dp else 0.dp, if (active) Teal.copy(.65f) else Color.Transparent, RoundedCornerShape(14.dp))
                            .clickable { section = tab }.padding(vertical = 10.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            }
            if (section == "Estudio") {
                Row(Modifier.fillMaxWidth().height(38.dp).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("00:00", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(16.dp))
                    Text("00:15       00:30       00:45       01:00", color = Muted, fontSize = 9.sp)
                }
                Row(Modifier.fillMaxWidth().background(PanelRaised, RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("PISTAS  •  ${tracks.size}", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("+ Añadir pista", color = Teal, fontSize = 11.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { addDialog = true }.padding(5.dp))
                }
                if (tracks.isEmpty()) {
                    Box(Modifier.weight(1f).fillMaxWidth().padding(12.dp).border(1.dp, Color(0xFF30303B), RoundedCornerShape(22.dp)).background(Brush.verticalGradient(listOf(Color(0xFF171720), Color(0xFF0D0D13))), RoundedCornerShape(22.dp)), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.GraphicEq, null, tint = Muted, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.height(7.dp))
                            Text("Tu playlist está vacía", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Agregá una voz, beat, sample o instrumento", color = Muted, fontSize = 10.sp)
                        }
                    }
                } else {
                    LazyColumn(Modifier.weight(1f)) {
                        items(tracks) { track ->
                            Row(Modifier.fillMaxWidth().height(72.dp).padding(horizontal = 8.dp, vertical = 4.dp).background(PanelRaised, RoundedCornerShape(16.dp)).border(1.dp, Color(0xFF2C2C38), RoundedCornerShape(16.dp)).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(track, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("M       S       FX", color = Muted, fontSize = 9.sp)
                                }
                                Box {
                                    IconButton(onClick = { menuTrack = track }, modifier = Modifier.size(32.dp)) { Icon(Icons.Default.MoreVert, null, tint = Muted) }
                                    DropdownMenu(expanded = menuTrack == track, onDismissRequest = { menuTrack = null }) {
                                        DropdownMenuItem(text = { Text("Renombrar") }, onClick = { menuTrack = null })
                                        DropdownMenuItem(text = { Text("Duplicar") }, onClick = { tracks = tracks + track; menuTrack = null })
                                        DropdownMenuItem(text = { Text("Eliminar") }, onClick = { tracks = tracks - track; menuTrack = null })
                                    }
                                }
                                Box(Modifier.width(5.dp).height(35.dp).background(Teal, RoundedCornerShape(3.dp)))
                            }
                        }
                    }
                }
            } else {
                Column(Modifier.weight(1f).fillMaxWidth().padding(16.dp)) {
                    Text(section, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Text(when(section) {
                        "Efectos" -> "Seleccioná una pista para agregar efectos."
                        "Mixer" -> "Tu consola de mezcla aparecerá aquí."
                        else -> "Biblioteca de beats, samples e instrumentos."
                    }, color = Muted, fontSize = 12.sp)
                }
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFF14141C), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).border(1.dp, Color(0xFF30303B), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Text("120 BPM", color = Muted, fontSize = 10.sp)
                IconButton(onClick = { playing = false }, modifier = Modifier.size(44.dp).background(Glass, CircleShape)) { Icon(Icons.Default.Stop, null, tint = Color.White) }
                Box(Modifier.size(42.dp).background(Color(0xFFE34C55), CircleShape).clickable { }.padding(10.dp), contentAlignment = Alignment.Center) { Icon(Icons.Default.Mic, null, tint = Color.White) }
                Box(Modifier.size(50.dp).shadow(10.dp, CircleShape).background(Brush.verticalGradient(listOf(Color.White, Color(0xFFD6D6E0))), CircleShape).clickable { playing = !playing }, contentAlignment = Alignment.Center) { Icon(Icons.Default.PlayArrow, null, tint = Color.Black, modifier = Modifier.size(30.dp)) }
            }
        }
        if (addDialog) {
            AlertDialog(onDismissRequest = { addDialog = false }, containerColor = Panel,
                title = { Text("Añadir pista", color = Color.White) },
                text = { Column { listOf("Voz", "Beat", "Sample", "Instrumento", "Audio vacío").forEach { option ->
                    Text(option, color = Color.White, modifier = Modifier.fillMaxWidth().clickable { tracks = tracks + option; addDialog = false }.padding(vertical = 11.dp))
                } } },
                confirmButton = { TextButton(onClick = { addDialog = false }) { Text("Cerrar", color = Teal) } })
        }
    }
}
