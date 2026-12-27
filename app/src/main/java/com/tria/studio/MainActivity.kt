package com.tria.studio

import android.os.Bundle
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.content.pm.ActivityInfo
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private val Black = Color(0xFF171717)
private val Panel = Color(0xFF252525)
private val Raised = Color(0xFF303030)
private val Stroke = Color(0xFF414141)
private val White = Color(0xFFF2F2F2)
private val Muted = Color(0xFFA0A0A0)
private val Red = Color(0xFFE84A3C)
private val Blue = Color(0xFFF4D35E)
private val Purple = Color(0xFFFF9B32)

private data class ClipPart(val start: Float = 0f, val width: Float = 300f)
private data class TrackData(
    val id: Int,
    val name: String,
    val muted: Boolean = false,
    val solo: Boolean = false,
    val parts: List<ClipPart> = emptyList(),
    val audioUri: String? = null,
    val hasWaveform: Boolean = false
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or
            android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
        )
        setContent { TriaApp() }
    }
}

@Composable
private fun TriaApp() {
    var tracks by remember { mutableStateOf(listOf<TrackData>()) }
    var nextTrackId by remember { mutableStateOf(1) }
    var selectedClip by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var zoom by remember { mutableStateOf(1f) }
    var selectedTrack by remember { mutableStateOf<String?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var menuTrackIndex by remember { mutableStateOf<Int?>(null) }
    var playing by remember { mutableStateOf(false) }
    var recording by remember { mutableStateOf(false) }
    var playheadSeconds by remember { mutableStateOf(0f) }

    LaunchedEffect(playing, recording) {
        while (playing || recording) {
            delay(50)
            playheadSeconds += 0.05f
        }
    }
    var tempo by remember { mutableStateOf("120") }
    var showBpmDialog by remember { mutableStateOf(false) }
    var metronomeEnabled by remember { mutableStateOf(false) }
    var loopEnabled by remember { mutableStateOf(false) }
    var sessionView by remember { mutableStateOf(false) }
    var selectedSessionClip by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var showProjectMenu by remember { mutableStateOf(false) }
    var showExportInfo by remember { mutableStateOf(false) }
    var showClipMenu by remember { mutableStateOf(false) }
    var clipToolMessage by remember { mutableStateOf<String?>(null) }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            tracks = tracks + TrackData(nextTrackId, "Audio importado", parts = listOf(ClipPart()), audioUri = uri.toString())
            nextTrackId += 1
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Black, surface = Panel)) {
        BoxWithConstraints(Modifier.fillMaxSize().background(Black)) {
            val baseDensity = LocalDensity.current
            val adaptiveScale = (maxWidth.value / 914f).coerceIn(0.78f, 1.22f)
            CompositionLocalProvider(
                LocalDensity provides androidx.compose.ui.unit.Density(
                    baseDensity.density * adaptiveScale,
                    baseDensity.fontScale
                )
            ) {
            Column(Modifier.fillMaxSize().background(Black)) {
            if (selectedTrack == null) {
                // Main playlist screen: mobile DAW layout based on the supplied reference.
                Row(
                    Modifier.fillMaxWidth().height(34.dp).background(Color(0xFF353535)).padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("‹", color = White, fontSize = 34.sp)
                    Spacer(Modifier.weight(1f))
                    Text("↶", color = Muted, fontSize = 20.sp)
                    Spacer(Modifier.width(22.dp))
                    Text("↷", color = Muted, fontSize = 20.sp)
                    Spacer(Modifier.width(12.dp))

                    Spacer(Modifier.width(12.dp))
                    Box(Modifier.height(27.dp).background(Color(0xFF353535), RoundedCornerShape(3.dp)).border(1.dp, Stroke, RoundedCornerShape(3.dp)).clickable { showAdd = true }.padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                        Text("+ PISTA", color = White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(7.dp))
                    Box {
                        Box(Modifier.size(32.dp).background(Color(0xFF353535), RoundedCornerShape(3.dp)).border(1.dp, Stroke, RoundedCornerShape(3.dp)).clickable { showProjectMenu = true }, contentAlignment = Alignment.Center) {
                            Text("⌄", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                        }
                        DropdownMenu(expanded = showProjectMenu, onDismissRequest = { showProjectMenu = false }, modifier = Modifier.background(Raised)) {
                            DropdownMenuItem(text = { Text("Importar audio…", color = White) }, onClick = { showProjectMenu = false; audioPicker.launch("audio/*") })
                            DropdownMenuItem(text = { Text("Exportar audio", color = White) }, onClick = { showProjectMenu = false; showExportInfo = true })
                            DropdownMenuItem(text = { Text("Opciones del proyecto", color = White) }, onClick = { showProjectMenu = false })
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(32.dp).background(Color(0xFF353535), RoundedCornerShape(3.dp)).border(1.dp, Stroke, RoundedCornerShape(3.dp)), contentAlignment = Alignment.Center) {
                        Text("♙", color = Muted, fontSize = 21.sp)
                    }
                }

                Row(Modifier.fillMaxWidth().height(30.dp).background(Panel).padding(horizontal = 8.dp, vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("VISTA", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.width(10.dp))
                    Row(Modifier.weight(1f).fillMaxHeight().background(Color(0xFF202020), RoundedCornerShape(2.dp)).padding(2.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Box(Modifier.weight(1f).fillMaxHeight().background(if (sessionView) Purple else Color.Transparent, RoundedCornerShape(2.dp)).clickable { sessionView = true }, contentAlignment = Alignment.Center) {
                            Text("▦  SESIÓN", color = if (sessionView) White else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                        }
                        Box(Modifier.weight(1f).fillMaxHeight().background(if (!sessionView) Purple else Color.Transparent, RoundedCornerShape(2.dp)).clickable { sessionView = false }, contentAlignment = Alignment.Center) {
                            Text("▤  ARREGLO", color = if (!sessionView) White else Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = .5.sp)
                        }
                    }
                }

                Row(Modifier.fillMaxWidth().height(32.dp).background(Panel), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.width(112.dp).fillMaxHeight().padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToolChip("‹")
                        ToolChip("▦", true)
                        ToolChip("−", false, false) { zoom = (zoom - 0.15f).coerceAtLeast(0.4f) }
                        ToolChip("${(zoom * 100).toInt()}%", true, false) { zoom = 1f }
                        ToolChip("+", false, false) { zoom = (zoom + 0.15f).coerceAtMost(2.5f) }
                    }
                    Row(Modifier.weight(1f).fillMaxHeight().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
                        for (bar in 0..12) {
                            Column(Modifier.width(76.dp).fillMaxHeight(), verticalArrangement = Arrangement.Bottom) {
                                Text(if (bar == 0) "0:00" else "0:" + (bar * 15).toString().padStart(2, '0'), color = Muted, fontSize = 10.sp, modifier = Modifier.padding(start = 4.dp, bottom = 5.dp))
                                Canvas(Modifier.fillMaxWidth().height(8.dp)) {
                                    drawLine(Stroke, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx())
                                    drawLine(Stroke, Offset(1f, 0f), Offset(1f, size.height), 1.dp.toPx())
                                }
                            }
                        }
                    }
                }

                if (sessionView) {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        BrowserPanel { category, item ->
                            if (category == "EFECTOS") {
                                tracks.lastOrNull()?.let { selectedTrack = it.name }
                            } else {
                                tracks = tracks + TrackData(nextTrackId, item)
                                nextTrackId += 1
                            }
                        }
                        Box(Modifier.weight(1f).fillMaxHeight()) { SessionGrid(tracks, selectedSessionClip, { ti, ci ->
                            selectedSessionClip = ti to ci
                            selectedClip = ti to ci
                        }, { ti -> tracks.getOrNull(ti)?.let { selectedTrack = it.name } }) }
                    }
                } else {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        BrowserPanel { category, item ->
                            if (category == "EFECTOS") {
                                tracks.lastOrNull()?.let { selectedTrack = it.name }
                            } else {
                                tracks = tracks + TrackData(nextTrackId, item)
                                nextTrackId += 1
                            }
                        }
                        Row(Modifier.weight(1f).fillMaxHeight()) {
                            Column(Modifier.width(112.dp).fillMaxHeight().background(Panel)) {
                                if (tracks.isEmpty()) {
                                    Box(Modifier.fillMaxSize().border(.5.dp, Stroke), contentAlignment = Alignment.Center) {
                                        Text("PISTAS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    LazyColumn(Modifier.fillMaxSize()) {
                                        itemsIndexed(tracks) { index, track ->
                                            Column(Modifier.fillMaxWidth().height(64.dp).border(.5.dp, Stroke).clickable { selectedTrack = track.name }.padding(horizontal = 7.dp, vertical = 6.dp)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(Modifier.width(4.dp).height(22.dp).background(Color(0xFFFF9B32), RoundedCornerShape(1.dp)))
                                                    Spacer(Modifier.width(7.dp))
                                                    Text(track.name, color = White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                Spacer(Modifier.height(5.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    TrackMiniButton(if (track.muted) "M̶" else "M", active = track.muted) { tracks = tracks.toMutableList().also { it[index] = track.copy(muted = !track.muted) } }
                                                    TrackMiniButton(if (track.solo) "S●" else "S", active = track.solo) { tracks = tracks.toMutableList().also { it[index] = track.copy(solo = !track.solo) } }
                                                    TrackMiniButton("•••") { menuTrackIndex = index }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            Box(Modifier.weight(1f).fillMaxHeight().background(Black)) {
                                if (tracks.isEmpty()) {
                                    TimelineGrid(Modifier.fillMaxSize())
                                    Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Playlist vacía", color = White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                        Text("Usá + PISTA para crear una pista", color = Muted, fontSize = 9.sp)
                                    }
                                } else {
                                    LazyColumn(Modifier.fillMaxSize()) {
                                        itemsIndexed(tracks) { index, track ->
                                            TrackTimelineRow(
                                                track, index, zoom,
                                                selectedClip?.takeIf { it.first == index }?.second,
                                                { partIndex -> selectedClip = index to partIndex },
                                                { showClipMenu = true },
                                                { selectedTrack = track.name },
                                                { partIndex, delta ->
                                                    val current = tracks.getOrNull(index) ?: return@TrackTimelineRow
                                                    val parts = current.parts.toMutableList()
                                                    val part = parts.getOrNull(partIndex) ?: return@TrackTimelineRow
                                                    parts[partIndex] = part.copy(start = (part.start + delta).coerceAtLeast(0f))
                                                    tracks = tracks.toMutableList().also { it[index] = current.copy(parts = parts) }
                                                }
                                            )
                                        }
                                    }
                                }
                                Box(Modifier.align(Alignment.TopStart).offset(x = (playheadSeconds * (76f / 15f)).dp).width(2.dp).fillMaxHeight().background(Red))
                            }
                        }
                    }
                }

                    Row(
                    Modifier.fillMaxWidth().height(54.dp).background(Color(0xFF353535)).border(1.dp, Stroke).padding(horizontal = 6.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                        Row(Modifier.fillMaxWidth().height(31.dp).background(Black, RoundedCornerShape(3.dp)).border(1.dp, Stroke, RoundedCornerShape(3.dp)).padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(String.format(java.util.Locale.US, "%d:%04.1f", (playheadSeconds / 60).toInt(), playheadSeconds % 60f), color = White, fontSize = 20.sp, fontWeight = FontWeight.Light)
                            Spacer(Modifier.weight(1f))
                            Box(Modifier.background(Raised, RoundedCornerShape(5.dp)).border(1.dp, Stroke, RoundedCornerShape(5.dp)).clickable { showBpmDialog = true }.padding(horizontal = 9.dp, vertical = 4.dp), contentAlignment = Alignment.Center) {
                                Text("$tempo BPM", color = White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text("NUEVO", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            CompactTransportButton("TAP") { showBpmDialog = true }
                            CompactTransportButton("MET", metronomeEnabled) { metronomeEnabled = !metronomeEnabled }
                            CompactTransportButton("LOOP", loopEnabled) { loopEnabled = !loopEnabled }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(38.dp).background(Color(0xFF353535), RoundedCornerShape(3.dp)).border(1.dp, Stroke, RoundedCornerShape(3.dp)).clickable { playing = false; recording = false; playheadSeconds = 0f }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(15.dp).background(White, RoundedCornerShape(2.dp)))
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(48.dp).border(1.5.dp, Red.copy(alpha = .85f), RoundedCornerShape(3.dp)).padding(4.dp).background(Black, RoundedCornerShape(2.dp)).clickable { recording = !recording; playing = false }, contentAlignment = Alignment.Center) {
                        Box(Modifier.size(23.dp).background(Red, RoundedCornerShape(2.dp)))
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(42.dp).background(White, RoundedCornerShape(3.dp)).clickable { playing = !playing; recording = false }, contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.PlayArrow, null, tint = Black, modifier = Modifier.size(27.dp))
                    }
                }
            } else {
                // Dedicated track editor screen opens when a track row is tapped.
                Row(Modifier.fillMaxWidth().height(44.dp).background(Panel).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ArrowBack, "Volver", tint = White, modifier = Modifier.clickable { selectedTrack = null })
                    Spacer(Modifier.width(15.dp))
                    Column {
                        Text(selectedTrack ?: "", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("EDICIÓN DE PISTA", color = Muted, fontSize = 9.sp, letterSpacing = 1.sp)
                    }
                }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(14.dp)) {
                    Text("PROCESAMIENTO DE VOZ", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(10.dp))
                    EditorOption("TRIA Tune", "Afinación vocal y corrección de tono", Red)
                    EditorOption("Ecualizador", "Control de graves, medios y agudos", Blue)
                    EditorOption("Reverb", "Espacio y profundidad")
                    EditorOption("Delay", "Eco y repetición")
                    EditorOption("Compresor", "Dinámica y nivel")
                    EditorOption("Noise Reduction", "Reducción de ruido de fondo")
                    Spacer(Modifier.height(16.dp))
                    Text("CONTROLES DE PISTA", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TrackMiniButton("M")
                        TrackMiniButton("S")
                        TrackMiniButton("FX")
                    }
                }
                Row(Modifier.fillMaxWidth().height(58.dp).background(Panel), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    TransportControls(playing, recording, { playing = false; recording = false }, { recording = !recording; playing = false }, { playing = !playing; recording = false })
                }
            }

            if (menuTrackIndex != null) {
                val menuIndex = menuTrackIndex!!
                val menuTrack = tracks.getOrNull(menuIndex)
                AlertDialog(
                    onDismissRequest = { menuTrackIndex = null },
                    containerColor = Raised,
                    title = { Text(menuTrack?.name ?: "Opciones de playlist", color = White, fontSize = 16.sp) },
                    text = {
                        Column(Modifier.heightIn(max = 220.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("Abrir edición", "Duplicar pista", "Eliminar pista").forEachIndexed { option, label ->
                                Text(label, color = White, fontSize = 13.sp,
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        when (option) {
                                            0 -> menuTrack?.let { selectedTrack = it.name }
                                            1 -> menuTrack?.let { tracks = tracks + it.copy(id = nextTrackId, name = it.name + " copia"); nextTrackId += 1 }
                                            2 -> if (menuIndex in tracks.indices) tracks = tracks.toMutableList().also { it.removeAt(menuIndex) }
                                        }
                                        menuTrackIndex = null
                                    }.padding(vertical = 10.dp, horizontal = 6.dp))
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { menuTrackIndex = null }) { Text("Cerrar", color = Red) } }
                )
            }

            if (showBpmDialog) {
                AlertDialog(
                    onDismissRequest = { showBpmDialog = false },
                    containerColor = Raised,
                    title = { Text("Tempo del proyecto", color = White) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Velocidad en beats por minuto (BPM)", color = Muted, fontSize = 12.sp)
                            TextField(
                                value = tempo,
                                onValueChange = { value -> if (value.length <= 3 && value.all { it.isDigit() }) tempo = value },
                                singleLine = true,
                                label = { Text("BPM") }
                            )
                            Text("Rango permitido: 20–300 BPM", color = Muted, fontSize = 10.sp)
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val value = tempo.toIntOrNull()
                            if (value != null && value in 20..300) {
                                tempo = value.toString()
                                showBpmDialog = false
                            }
                        }) { Text("Aplicar", color = Red) }
                    },
                    dismissButton = { TextButton(onClick = { showBpmDialog = false }) { Text("Cancelar", color = Muted) } }
                )
            }

            if (showClipMenu) {
                val target = selectedClip
                val targetTrack = target?.first?.let { tracks.getOrNull(it) }
                val targetPart = target?.let { (ti, pi) -> tracks.getOrNull(ti)?.parts?.getOrNull(pi) }
                AlertDialog(
                    onDismissRequest = { showClipMenu = false },
                    containerColor = Raised,
                    title = { Text(targetTrack?.name ?: "Clip de audio", color = White, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(Modifier.heightIn(max = 250.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("✂   Cortar audio", "↕   Ganancia", "♫   Tono", "◌   Quitar ruido", "◧   Fade in / Fade out", "Eliminar clip", "Eliminar pista completa").forEachIndexed { option, label ->
                                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(8.dp)).clickable {
                                    when (option) {
                                        0 -> {
                                            if (target != null && targetTrack != null && targetPart != null && targetPart.width >= 80f) {
                                                val half = targetPart.width / 2f
                                                val parts = targetTrack.parts.toMutableList()
                                                parts.removeAt(target.second)
                                                parts.add(target.second, ClipPart(targetPart.start + half, half))
                                                parts.add(target.second, ClipPart(targetPart.start, half))
                                                tracks = tracks.toMutableList().also { it[target.first] = targetTrack.copy(parts = parts) }
                                                selectedClip = target.first to target.second
                                                showClipMenu = false
                                            } else {
                                                clipToolMessage = "El clip es demasiado corto para dividirlo."
                                                showClipMenu = false
                                            }
                                        }
                                        1 -> { clipToolMessage = "El control de ganancia por clip estará disponible cuando conectemos el motor de audio."; showClipMenu = false }
                                        2 -> { clipToolMessage = "El cambio de tono por clip estará disponible cuando conectemos el motor de audio."; showClipMenu = false }
                                        3 -> { clipToolMessage = "La reducción de ruido requiere el procesador de audio; todavía no modifica el sonido."; showClipMenu = false }
                                        4 -> { clipToolMessage = "Los controles de Fade in y Fade out se agregarán al editor de audio."; showClipMenu = false }
                                        5 -> {
                                            if (target != null && targetTrack != null && target.second in targetTrack.parts.indices) {
                                                val parts = targetTrack.parts.toMutableList()
                                                parts.removeAt(target.second)
                                                tracks = tracks.toMutableList().also { it[target.first] = targetTrack.copy(parts = parts) }
                                                selectedClip = null
                                            }
                                            showClipMenu = false
                                        }
                                        6 -> {
                                            if (target != null && target.first in tracks.indices) {
                                                tracks = tracks.toMutableList().also { it.removeAt(target.first) }
                                                selectedClip = null
                                            }
                                            showClipMenu = false
                                        }
                                    }
                                }.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text(label, color = White, fontSize = 13.sp)
                                }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { showClipMenu = false }) { Text("Cerrar", color = Red) } }
                )
            }

            if (clipToolMessage != null) {
                AlertDialog(
                    onDismissRequest = { clipToolMessage = null },
                    containerColor = Raised,
                    title = { Text("Herramienta de clip", color = White) },
                    text = { Text(clipToolMessage ?: "", color = Muted) },
                    confirmButton = { TextButton(onClick = { clipToolMessage = null }) { Text("Entendido", color = Red) } }
                )
            }

            if (showExportInfo) {
                AlertDialog(
                    onDismissRequest = { showExportInfo = false },
                    containerColor = Raised,
                    title = { Text("Exportar audio", color = White) },
                    text = { Text("La opción ya está ubicada en el menú del proyecto. La exportación de audio todavía necesita conectarse al motor de audio.", color = Muted) },
                    confirmButton = { TextButton(onClick = { showExportInfo = false }) { Text("Entendido", color = Red) } }
                )
            }

            if (showAdd) {
                AlertDialog(
                    onDismissRequest = { showAdd = false },
                    containerColor = Raised,
                    title = { Text("Crear pista", color = White, fontSize = 15.sp, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(Modifier.heightIn(max = 250.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("Voz / Grabación", "Beat / Audio", "Instrumento", "Drum Machine", "Sample", "Pista vacía").forEachIndexed { index, item ->
                                Row(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(9.dp)).clickable {
                                    tracks = tracks + TrackData(nextTrackId, item)
                                    nextTrackId += 1
                                    showAdd = false
                                }.padding(horizontal = 12.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(7.dp).background(if (index % 2 == 0) Red else Blue, CircleShape))
                                    Spacer(Modifier.width(10.dp))
                                    Text(item, color = White, fontSize = 12.sp)
                                }
                            }
                        }
                    },
                    confirmButton = { TextButton(onClick = { showAdd = false }) { Text("Cerrar", color = Red) } }
                )
            }
            }
        }
    }
}

}

@Composable
private fun BrowserPanel(onAdd: (String, String) -> Unit) {
    var category by remember { mutableStateOf("SONIDOS") }
    var selectedItem by remember { mutableStateOf("808 Bass") }
    var expanded by remember { mutableStateOf(true) }
    val categories = listOf("SONIDOS", "DRUMS", "INSTR.", "EFECTOS")
    val items = when (category) {
        "DRUMS" -> listOf("808 Kick", "Deep Snare", "Closed Hat", "Open Hat", "Percussion", "Drum Rack")
        "INSTR." -> listOf("Analog Synth", "Grand Piano", "Electric Keys", "Bass Synth", "Sampler")
        "EFECTOS" -> listOf("TRIA Tune", "EQ Eight", "Reverb", "Delay", "Compressor", "Noise Reduction")
        else -> listOf("808 Bass", "Deep Kick", "Vocal Chop", "Atmosphere", "Piano Loop", "Guitar Loop")
    }
    Column(Modifier.width(if (expanded) 118.dp else 32.dp).fillMaxHeight().background(Panel).border(1.dp, Stroke)) {
        Row(Modifier.fillMaxWidth().height(30.dp).background(Black).clickable { expanded = !expanded }.padding(horizontal = if (expanded) 8.dp else 0.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = if (expanded) Arrangement.SpaceBetween else Arrangement.Center) {
            if (expanded) {
                Text("BIBLIOTECA", color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            }
            Text(if (expanded) "‹" else "›", color = White, fontSize = 20.sp, fontWeight = FontWeight.Medium)
        }
        if (expanded) {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                categories.forEach { item ->
                    Box(Modifier.fillMaxWidth().height(27.dp).background(if (category == item) Color(0xFF303030) else Panel)
                        .clickable { category = item; selectedItem = when (item) { "DRUMS" -> "808 Kick"; "INSTR." -> "Analog Synth"; "EFECTOS" -> "TRIA Tune"; else -> "808 Bass" } }
                        .padding(horizontal = 8.dp), contentAlignment = Alignment.CenterStart) {
                        Text(item, color = if (category == item) White else Muted, fontSize = 9.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Divider(color = Stroke, thickness = .7.dp)
                Text("CONTENIDO", color = Muted, fontSize = 7.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp, top = 7.dp, bottom = 3.dp))
                items.forEach { item ->
                    Row(Modifier.fillMaxWidth().height(26.dp).background(if (selectedItem == item) Color(0xFF353535) else Panel)
                        .clickable { selectedItem = item }.padding(horizontal = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(item, color = if (selectedItem == item) White else Muted, fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().padding(6.dp).height(28.dp).background(Color(0xFF303030), RoundedCornerShape(3.dp))
                .border(1.dp, Stroke, RoundedCornerShape(3.dp)).clickable { onAdd(category, selectedItem) }, contentAlignment = Alignment.Center) {
                Text(if (category == "EFECTOS") "ABRIR FX" else "+ PISTA", color = White, fontSize = 8.sp, fontWeight = FontWeight.Medium)
            }
        } else {
            Spacer(Modifier.height(5.dp))
            categories.forEach { item ->
                Box(Modifier.fillMaxWidth().height(31.dp).background(if (category == item) Color(0xFF303030) else Panel)
                    .clickable { expanded = true; category = item }, contentAlignment = Alignment.Center) {
                    Text(item.take(1), color = if (category == item) White else Muted, fontSize = 9.sp)
                }
            }
        }
    }
}
@Composable
private fun SessionGrid(
    tracks: List<TrackData>,
    selected: Pair<Int, Int>?,
    onSelect: (Int, Int) -> Unit,
    onOpenTrack: (Int) -> Unit
) {
    val scenes = 4
    Row(Modifier.fillMaxSize().background(Black)) {
        Column(Modifier.width(48.dp).fillMaxHeight().background(Panel)) {
            Box(Modifier.fillMaxWidth().height(42.dp).border(.5.dp, Stroke), contentAlignment = Alignment.Center) { Text("SC", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold) }
            for (scene in 0 until scenes) Box(Modifier.fillMaxWidth().weight(1f).border(.5.dp, Stroke), contentAlignment = Alignment.Center) { Text((scene + 1).toString(), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
        }
        if (tracks.isEmpty()) {
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SESIÓN VACÍA", color = White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Agregá pistas para crear clips y escenas", color = Muted, fontSize = 10.sp)
                }
            }
        } else {
            Row(Modifier.weight(1f).fillMaxHeight().horizontalScroll(rememberScrollState())) {
                tracks.forEachIndexed { ti, track ->
                    Column(Modifier.width(116.dp).fillMaxHeight()) {
                        Box(Modifier.fillMaxWidth().height(42.dp).background(Panel).border(.5.dp, Stroke).clickable { onOpenTrack(ti) }.padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                            Text(track.name.uppercase(), color = White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        for (scene in 0 until scenes) {
                            val exists = scene < track.parts.size
                            val chosen = selected == (ti to scene)
                            val accent = if (ti % 2 == 0) Red else Blue
                            Box(Modifier.weight(1f).fillMaxWidth().padding(3.dp)
                                .background(if (exists) accent.copy(alpha = if (chosen) .42f else .23f) else Raised.copy(alpha = .55f), RoundedCornerShape(6.dp))
                                .border(if (chosen) 2.dp else 1.dp, if (chosen) White else if (exists) accent else Stroke, RoundedCornerShape(6.dp))
                                .clickable { if (exists) onSelect(ti, scene) else onOpenTrack(ti) }, contentAlignment = Alignment.Center) {
                                if (exists) {
                                    Canvas(Modifier.fillMaxSize().padding(8.dp)) {
                                        val gap = size.width / 18
                                        for (i in 0 until 18) {
                                            val h = (.18f + kotlin.math.abs(kotlin.math.sin((i * 13 + track.id * 5).toDouble())).toFloat() * .72f) * size.height
                                            val x = i * gap + gap * .5f
                                            drawLine(accent, Offset(x, size.height / 2f - h / 2f), Offset(x, size.height / 2f + h / 2f), (gap * .55f).coerceAtLeast(1f))
                                        }
                                    }
                                } else Text("+", color = Muted, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolChip(label: String, selected: Boolean = false, red: Boolean = false, onClick: () -> Unit = {}) {
    val shape = RoundedCornerShape(2.dp)
    Box(Modifier.size(width = 34.dp, height = 29.dp)
        .background(if (selected) Purple.copy(alpha = .22f) else Raised, shape)
        .border(1.dp, if (selected) Purple else Stroke, shape)
        .clickable { onClick() }, contentAlignment = Alignment.Center) {
        Text(label, color = if (red) Red else if (selected) Purple else White, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun CompactTransportButton(label: String, active: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(2.dp)
    Box(Modifier.height(25.dp)
        .background(if (active) Purple.copy(alpha = .22f) else Color(0xFF303030), shape)
        .border(1.dp, if (active) Purple else Stroke, shape)
        .clickable(onClick = onClick).padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center) {
        Text(label, color = if (active) Purple else White, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = .35.sp)
    }
}

@Composable
private fun TrackMiniButton(label: String, active: Boolean = false, onClick: () -> Unit = {}) {
    val shape = RoundedCornerShape(2.dp)
    Box(Modifier.size(width = 27.dp, height = 23.dp)
        .background(if (active) Purple.copy(alpha = .22f) else Color(0xFF303030), shape)
        .border(1.dp, if (active) Purple else Stroke, shape)
        .clickable { onClick() }, contentAlignment = Alignment.Center) {
        Text(label, color = if (active) Purple else Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun EditorOption(title: String, subtitle: String, accent: Color = Stroke) {
    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp).background(Panel, RoundedCornerShape(10.dp)).border(1.dp, Stroke, RoundedCornerShape(10.dp)).padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(38.dp).background(accent, RoundedCornerShape(3.dp)))
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 10.sp)
        }
        Text("›", color = White, fontSize = 23.sp)
    }
}

@Composable
private fun TransportControls(playing: Boolean, recording: Boolean, stop: () -> Unit, record: () -> Unit, play: () -> Unit) {
    Box(Modifier.size(48.dp).background(Raised, RoundedCornerShape(10.dp)).clickable { stop() }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(15.dp).background(White, RoundedCornerShape(2.dp)))
    }
    Spacer(Modifier.width(10.dp))
    Box(Modifier.size(64.dp).border(2.dp, Red, CircleShape).padding(6.dp).background(Black, CircleShape).clickable { record() }, contentAlignment = Alignment.Center) {
        Box(Modifier.size(38.dp).background(Red, CircleShape))
    }
    Spacer(Modifier.width(10.dp))
    Box(Modifier.size(52.dp).background(White, RoundedCornerShape(10.dp)).clickable { play() }, contentAlignment = Alignment.Center) {
        Icon(Icons.Default.PlayArrow, null, tint = Black, modifier = Modifier.size(33.dp))
    }
}


@Composable
private fun TrackTimelineRow(
    track: TrackData,
    index: Int,
    zoom: Float,
    selectedPart: Int?,
    onSelect: (Int) -> Unit,
    onOpenOptions: () -> Unit,
    onOpen: () -> Unit,
    onMove: (Int, Float) -> Unit
) {
    val density = LocalDensity.current.density
    Box(Modifier.fillMaxWidth().height(64.dp).border(.5.dp, Stroke)) {
        TimelineGrid(Modifier.fillMaxSize())
        track.parts.forEachIndexed { partIndex, part ->
            val accent = Color(0xFFFF9B32)
            Box(
                Modifier.offset(x = (part.start * zoom).dp, y = 6.dp)
                    .width((part.width * zoom).coerceAtLeast(60f).dp)
                    .height(52.dp)
                    .background(Color(0xFF353535).copy(alpha = if (track.muted) .45f else .95f), RoundedCornerShape(2.dp))
                    .border(if (selectedPart == partIndex) 1.5.dp else .7.dp, if (selectedPart == partIndex) White else Color(0xFF555555), RoundedCornerShape(2.dp))
                    .clickable { onSelect(partIndex); onOpenOptions() }
                    .pointerInput(track.id, partIndex, zoom) {
                        detectDragGestures { change, dragAmount ->
                            change.consumeAllChanges()
                            onSelect(partIndex)
                            onMove(partIndex, dragAmount.x / density / zoom)
                        }
                    }
            ) {
                if (track.hasWaveform) {
                    Canvas(Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 6.dp)) {
                    val bars = 52
                    val gap = size.width / bars
                    for (i in 0 until bars) {
                        val envelope = kotlin.math.abs(kotlin.math.sin((i * 17 + track.id * 11).toDouble())).toFloat()
                        val detail = kotlin.math.abs(kotlin.math.cos((i * 7 + track.id * 3).toDouble())).toFloat()
                        val h = (0.12f + envelope * 0.72f * (0.45f + detail * 0.55f)) * size.height
                        val x = i * gap + gap * .5f
                        drawLine(Color(0xFFFFC16B), Offset(x, size.height / 2f - h / 2f), Offset(x, size.height / 2f + h / 2f), (gap * .42f).coerceAtLeast(1f))
                    }
                    }
                } else if (track.audioUri != null) {
                    Text("AUDIO IMPORTADO", color = White.copy(alpha = .72f), fontSize = 7.sp, modifier = Modifier.align(Alignment.CenterStart).padding(start = 7.dp))
                }
                Text(if (track.muted) "SILENCIADA" else track.name.uppercase(), color = White.copy(alpha = .8f), fontSize = 7.sp, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.TopStart).padding(start = 7.dp, top = 4.dp))
            }
        }
    }
}

@Composable
private fun TimelineGrid(modifier: Modifier = Modifier) {
    Canvas(modifier.horizontalScroll(rememberScrollState()).width(1824.dp).fillMaxHeight()) {
        val step = 76.dp.toPx()
        for (i in 0..24) {
            val x = i * step
            drawLine(Stroke, Offset(x, 0f), Offset(x, size.height), if (i % 4 == 0) 1.4f else .65f)
        }
    }
}
