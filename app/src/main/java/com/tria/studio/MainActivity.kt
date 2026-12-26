package com.tria.studio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Black = Color(0xFF08090D)
private val SurfaceDark = Color(0xFF11131A)
private val SurfaceRaised = Color(0xFF191C25)
private val Line = Color(0xFF292D39)
private val White = Color(0xFFF4F5F8)
private val Grey = Color(0xFF858B9A)
private val Red = Color(0xFFFF294D)
private val Blue = Color(0xFF3478FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { TriaApp() }
    }
}

@Composable
private fun TriaApp() {
    var tracks by remember { mutableStateOf(listOf<String>()) }
    var showAdd by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf("Playlist") }
    var playing by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }

    MaterialTheme(colorScheme = darkColorScheme(primary = Red, background = Black, surface = SurfaceDark)) {
        Column(
            Modifier.fillMaxSize().background(Black).statusBarsPadding().navigationBarsPadding()
        ) {
            // Brand and transport: one TRIA mark only.
            Row(
                Modifier.fillMaxWidth().height(54.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(Modifier.size(width = 27.dp, height = 29.dp)) {
                    val h = size.height
                    val w = size.width
                    drawLine(Color(0xFFF5F6FA), Offset(w * .10f, h * .58f), Offset(w * .62f, h * .08f), strokeWidth = 4.dp.toPx())
                    drawLine(Red, Offset(w * .34f, h * .58f), Offset(w * .86f, h * .08f), strokeWidth = 4.dp.toPx())
                    drawLine(Blue, Offset(w * .58f, h * .58f), Offset(w * 1.10f, h * .08f), strokeWidth = 4.dp.toPx())
                }
                Spacer(Modifier.width(6.dp))
                Text("TRIA", color = White, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                Text(" STUDIO", color = Grey, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Spacer(Modifier.weight(1f))
                Text("120", color = White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(" BPM", color = Grey, fontSize = 9.sp)
            }

            Row(
                Modifier.fillMaxWidth().height(42.dp).padding(horizontal = 9.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Playlist", "Piano Roll", "Mixer", "Efectos", "Sonidos").forEach { tab ->
                    val active = selectedTab == tab
                    Box(
                        Modifier.weight(1f).fillMaxHeight()
                            .background(if (active) Color(0xFF30202A) else SurfaceRaised, RoundedCornerShape(9.dp))
                            .border(if (active) 1.dp else 0.dp, if (active) Red.copy(alpha = .75f) else Color.Transparent, RoundedCornerShape(9.dp))
                            .clickable { selectedTab = tab },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tab, color = if (active) White else Grey, fontSize = 9.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, textAlign = TextAlign.Center)
                    }
                }
            }

            if (selectedTab == "Playlist") {
                Row(
                    Modifier.fillMaxWidth().height(43.dp).padding(start = 9.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("PISTAS", color = Grey, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Text("  " + tracks.size, color = White, fontSize = 10.sp)
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier.background(Color(0xFF35202A), RoundedCornerShape(9.dp))
                            .clickable { showAdd = true }.padding(horizontal = 11.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, null, tint = Red, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Agregar", color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Fixed track-name column + independently scrollable beat timeline.
                Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Column(Modifier.width(112.dp)) {
                        Box(
                            Modifier.fillMaxWidth().height(34.dp).background(SurfaceRaised, RoundedCornerShape(topStart = 9.dp)),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Text("  CANAL", color = Grey, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        }
                        if (tracks.isEmpty()) {
                            Box(
                                Modifier.fillMaxSize().background(SurfaceDark, RoundedCornerShape(bottomStart = 9.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Sin pistas", color = Grey, fontSize = 10.sp, textAlign = TextAlign.Center)
                            }
                        } else {
                            LazyColumn(Modifier.fillMaxSize().background(SurfaceDark, RoundedCornerShape(bottomStart = 9.dp))) {
                                itemsIndexed(tracks) { index, name ->
                                    Row(
                                        Modifier.fillMaxWidth().height(64.dp).border(.5.dp, Line).padding(horizontal = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(Modifier.width(3.dp).height(35.dp).background(if (index % 2 == 0) Red else Blue, RoundedCornerShape(3.dp)))
                                        Spacer(Modifier.width(6.dp))
                                        Column {
                                            Text(name, color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            Text("M   S   FX", color = Grey, fontSize = 8.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Column(Modifier.weight(1f)) {
                        Row(
                            Modifier.fillMaxWidth().height(34.dp).background(SurfaceRaised, RoundedCornerShape(topEnd = 9.dp))
                                .horizontalScroll(rememberScrollState()),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (bar in 1..24) {
                                Box(Modifier.width(76.dp).fillMaxHeight().border(.5.dp, Line), contentAlignment = Alignment.CenterStart) {
                                    Text("  " + bar, color = Grey, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                                }
                            }
                        }
                        if (tracks.isEmpty()) {
                            Box(Modifier.fillMaxSize().background(SurfaceDark, RoundedCornerShape(bottomEnd = 9.dp))) {
                                TimelineGrid(Modifier.fillMaxSize())
                                Column(
                                    Modifier.align(Alignment.Center).padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Default.GraphicEq, null, tint = Grey, modifier = Modifier.size(26.dp))
                                    Spacer(Modifier.height(7.dp))
                                    Text("Playlist vacía", color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    Text("Agregá pistas para empezar tu proyecto", color = Grey, fontSize = 9.sp, textAlign = TextAlign.Center)
                                }
                            }
                        } else {
                            LazyColumn(Modifier.fillMaxSize().background(SurfaceDark, RoundedCornerShape(bottomEnd = 9.dp))) {
                                itemsIndexed(tracks) { index, _ ->
                                    Box(Modifier.fillMaxWidth().height(64.dp).border(.5.dp, Line)) {
                                        TimelineGrid(Modifier.fillMaxSize())
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Column(Modifier.weight(1f).fillMaxWidth().padding(16.dp)) {
                    Text(selectedTab.uppercase(), color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(10.dp))
                    Box(Modifier.fillMaxWidth().weight(1f).background(SurfaceDark, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
                        Text(
                            when (selectedTab) {
                                "Piano Roll" -> "Elegí o agregá un instrumento para abrir el piano roll."
                                "Mixer" -> "Los canales y el master aparecerán en esta consola."
                                "Efectos" -> "Seleccioná una pista para trabajar con sus efectos."
                                else -> "Biblioteca de instrumentos, beats y samples."
                            },
                            color = Grey, fontSize = 11.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }

            // Bottom transport bar, fixed like a mobile DAW.
            Row(
                Modifier.fillMaxWidth().height(72.dp).background(Color(0xFF101219))
                    .border(1.dp, Line).padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                TransportButton("■", false) { playing = false; recording = false }
                Spacer(Modifier.width(28.dp))
                Box(
                    Modifier.size(52.dp).background(if (recording) Color(0xFF4A1D2A) else SurfaceRaised, CircleShape)
                        .border(1.dp, Red.copy(alpha = .8f), CircleShape)
                        .clickable { recording = !recording; playing = false },
                    contentAlignment = Alignment.Center
                ) {
                    Box(Modifier.size(18.dp).background(Red, CircleShape))
                }
                Spacer(Modifier.width(28.dp))
                Box(
                    Modifier.size(46.dp).background(if (playing) Blue else SurfaceRaised, CircleShape)
                        .clickable { playing = !playing; recording = false },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.PlayArrow, null, tint = White, modifier = Modifier.size(27.dp))
                }
            }
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                containerColor = SurfaceRaised,
                title = { Text("Agregar a la playlist", color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("Audio / Voz", "Instrumento", "Drum Machine", "Sample", "Pista vacía").forEachIndexed { index, item ->
                            Row(
                                Modifier.fillMaxWidth().background(SurfaceDark, RoundedCornerShape(9.dp))
                                    .clickable {
                                        tracks = tracks + item
                                        showAdd = false
                                    }.padding(horizontal = 12.dp, vertical = 13.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.size(7.dp).background(if (index % 2 == 0) Red else Blue, CircleShape))
                                Spacer(Modifier.width(10.dp))
                                Text(item, color = White, fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAdd = false }) { Text("Cerrar", color = Red) }
                }
            )
        }
    }
}

@Composable
private fun TransportButton(label: String, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier.size(34.dp).background(if (active) Color(0xFF4A1D2A) else SurfaceRaised, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = if (active) Red else White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TimelineGrid(modifier: Modifier = Modifier) {
    Canvas(modifier.horizontalScroll(rememberScrollState()).width(1824.dp).fillMaxHeight()) {
        val step = 76.dp.toPx()
        for (i in 0..24) {
            val x = i * step
            drawLine(color = Line, start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = if (i % 4 == 0) 1.5f else .7f)
        }
    }
}
