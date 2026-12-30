package com.fdedits.alpmotion

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

private val EditorBackground = Color(0xFF090B10)
private val PanelBackground = Color(0xFF141923)
private val AccentBlue = Color(0xFF69A7FF)
private val MutedText = Color(0xFF8D98AA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(9, 11, 16)
        window.navigationBarColor = android.graphics.Color.rgb(9, 11, 16)

        setContent {
            AlpMotionApp()
        }
    }
}

@Composable
private fun AlpMotionApp() {
    val context = LocalContext.current
    var selectedVideo by remember { mutableStateOf<Uri?>(null) }
    var isPlaying by remember { mutableStateOf(false) }

    val player = remember { ExoPlayer.Builder(context).build() }

    DisposableEffect(player) {
        val playbackListener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlayingNow: Boolean) {
                isPlaying = isPlayingNow
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED || playbackState == Player.STATE_IDLE) {
                    isPlaying = false
                }
            }
        }
        player.addListener(playbackListener)

        onDispose {
            player.removeListener(playbackListener)
            player.release()
        }
    }

    LaunchedEffect(selectedVideo) {
        selectedVideo?.let { uri ->
            player.setMediaItem(MediaItem.fromUri(uri))
            player.prepare()
            player.playWhenReady = false
            isPlaying = false
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        selectedVideo = uri
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = AccentBlue,
            background = EditorBackground,
            surface = PanelBackground,
            onBackground = Color.White,
            onSurface = Color.White
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = EditorBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Header()
                Spacer(modifier = Modifier.height(18.dp))
                SectionHeading(title = "PREVIEW", detail = "16:9 workspace")

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF05070B))
                ) {
                    if (selectedVideo == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF05070B)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("ALP", color = AccentBlue, fontSize = 30.sp, fontWeight = FontWeight.Black)
                                Text("Your video preview appears here", color = MutedText, fontSize = 13.sp)
                                Spacer(modifier = Modifier.height(5.dp))
                                Text("Import a clip to begin", color = Color(0xFF687386), fontSize = 11.sp)
                            }
                        }
                    } else {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { viewContext ->
                                PlayerView(viewContext).apply {
                                    this.player = player
                                    useController = true
                                }
                            },
                            update = { it.player = player }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        modifier = Modifier.weight(1f),
                        onClick = { videoPicker.launch("video/*") },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("＋  Import video", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (selectedVideo != null) {
                                if (player.isPlaying) {
                                    player.pause()
                                } else {
                                    player.play()
                                }
                            }
                        },
                        enabled = selectedVideo != null,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AccentBlue)
                    ) {
                        Text(if (isPlaying) "Ⅱ  Pause" else "▶  Play", color = Color(0xFF07111F), fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))
                SectionHeading(title = "TOOLS", detail = "More tools arrive in later builds")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    ToolTile(title = "Trim", subtitle = "Coming soon", modifier = Modifier.weight(1f))
                    ToolTile(title = "Split", subtitle = "Coming soon", modifier = Modifier.weight(1f))
                    ToolTile(title = "Effects", subtitle = "Coming soon", modifier = Modifier.weight(1f))
                }

                Spacer(modifier = Modifier.height(22.dp))
                SectionHeading(title = "TIMELINE", detail = "Track 01")
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PanelBackground)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("00:00", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            Text("00:00", color = MutedText, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .background(Color(0xFF202A3A), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (selectedVideo == null) "Import a video to add it to the timeline" else "Clip loaded • timeline editing is next",
                                color = if (selectedVideo == null) MutedText else Color(0xFFC5D9F5),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {},
                    enabled = false,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Export  •  Coming soon")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "ALP MOTION  •  BUILD 0.1.0",
                    modifier = Modifier.fillMaxWidth(),
                    color = Color(0xFF596476),
                    fontSize = 10.sp
                )
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text("ALP MOTION", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
            Text("MOBILE VIDEO WORKSPACE", color = MutedText, fontSize = 9.sp, letterSpacing = 1.5.sp)
        }
        Surface(
            color = Color(0xFF17263B),
            shape = RoundedCornerShape(9.dp)
        ) {
            Text(
                "V0.1",
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                color = AccentBlue,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SectionHeading(title: String, detail: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(detail, color = MutedText, fontSize = 10.sp)
    }
}

@Composable
private fun ToolTile(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = PanelBackground,
        shape = RoundedCornerShape(13.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(subtitle, color = MutedText, fontSize = 9.sp)
        }
    }
}
