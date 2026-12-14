package com.myplayer

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer

private val Night = Color(0xFF10131B)
private val Panel = Color(0xFF202633)
private val Accent = Color(0xFF9BAEFF)

class MainActivity : ComponentActivity() {
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        player = ExoPlayer.Builder(this).build()
        setContent {
            PlayerApp(
                onPickAudio = { uri -> playUri(uri) },
                onPlayPause = { togglePlayback() },
                onStop = { player?.stop() }
            )
        }
    }

    private fun playUri(uri: Uri) {
        player?.apply {
            setMediaItem(MediaItem.fromUri(uri))
            prepare()
            playWhenReady = true
        }
    }

    private fun togglePlayback() {
        player?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}

@Composable
private fun PlayerApp(
    onPickAudio: (Uri) -> Unit,
    onPlayPause: () -> Unit,
    onStop: () -> Unit
) {
    var dark by remember { mutableStateOf(true) }
    var selectedName by remember { mutableStateOf("Музыка не выбрана") }
    var playing by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedName = uri.lastPathSegment?.substringAfterLast('/') ?: "Аудиофайл"
            onPickAudio(uri)
            playing = true
        }
    }

    val bg = if (dark) Night else Color(0xFFF2F3F7)
    val panel = if (dark) Panel else Color.White
    val fg = if (dark) Color.White else Color(0xFF171923)

    MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme()) {
        Column(
            modifier = Modifier.fillMaxSize().background(bg).padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("MY PLAYER", color = fg, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Text("Твоя музыка. Твой стиль.", color = fg.copy(alpha = .65f), fontSize = 13.sp)
                }
                IconButton(onClick = { dark = !dark }) {
                    Icon(Icons.Default.Palette, contentDescription = "Сменить тему", tint = Accent)
                }
            }

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier.weight(1f).fillMaxWidth()
                    .background(panel, RoundedCornerShape(24.dp)).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Default.Album, contentDescription = null,
                    tint = Accent, modifier = Modifier.size(112.dp))
                Spacer(Modifier.height(18.dp))
                Text(selectedName, color = fg, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text("Локальный аудиофайл", color = fg.copy(alpha = .6f), fontSize = 13.sp)
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = { picker.launch(arrayOf("audio/*")) },
                    colors = ButtonDefaults.buttonColors(containerColor = Accent)
                ) {
                    Icon(Icons.Default.FolderOpen, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Выбрать музыку", color = Color.Black)
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { playing = false; onStop() }) {
                    Icon(Icons.Default.Stop, contentDescription = "Стоп", tint = fg)
                }
                FilledIconButton(
                    onClick = { playing = !playing; onPlayPause() },
                    modifier = Modifier.size(66.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Accent)
                ) {
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (playing) "Пауза" else "Воспроизвести",
                        tint = Color.Black,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                "Версия 0.1 • Локальное воспроизведение",
                color = fg.copy(alpha = .5f),
                fontSize = 11.sp
            )
        }
    }
}
