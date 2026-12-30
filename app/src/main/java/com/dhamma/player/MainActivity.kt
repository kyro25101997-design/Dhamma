package com.dhamma.player

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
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
import com.dhamma.player.data.DhammaRepository
import com.dhamma.player.data.DhammaTrack
import com.dhamma.player.data.Sayadaw
import kotlinx.coroutines.launch

private val DeepMaroon = Color(0xFF35131F)
private val Maroon = Color(0xFF552333)
private val Gold = Color(0xFFD8B66A)
private val WarmWhite = Color(0xFFFFF8EC)

class MainActivity : ComponentActivity() {
    private lateinit var repository: DhammaRepository
    private var player: ExoPlayer? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = DhammaRepository(this)
        player = ExoPlayer.Builder(this).build()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Gold, secondary = Gold, background = DeepMaroon,
                surface = Maroon, onPrimary = DeepMaroon, onBackground = WarmWhite, onSurface = WarmWhite)) {
                DhammaScreen(repository,
                    onPlay = { track -> player?.setMediaItem(MediaItem.fromUri(track.audioUrl)); player?.prepare(); player?.play() },
                    onPause = { player?.pause() })
            }
        }
    }
    override fun onDestroy() { player?.release(); player = null; super.onDestroy() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DhammaScreen(repository: DhammaRepository, onPlay: (DhammaTrack) -> Unit, onPause: () -> Unit) {
    var sayadaws by remember { mutableStateOf<List<Sayadaw>>(emptyList()) }
    var tracks by remember { mutableStateOf<List<DhammaTrack>>(emptyList()) }
    var selected by remember { mutableStateOf<Sayadaw?>(null) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("ဆရာတော်စာရင်းကို ရယူနေပါတယ်…") }
    var query by remember { mutableStateOf("") }
    var playingUrl by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        sayadaws = repository.getSayadaws()
        loading = false
        message = if (sayadaws.isEmpty()) "အင်တာနက်ချိတ်ဆက်ပြီး ပြန်လည်ကြိုးစားပါ။" else ""
        launch { runCatching { repository.refreshSayadaws() }.onSuccess { if (it.isNotEmpty()) { sayadaws = it; message = "" } } }
    }

    Scaffold(containerColor = DeepMaroon, topBar = {
        TopAppBar(title = { Column {
            Text("ဓမ္မ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            Text("တရားတော်များ နာယူရန်", color = WarmWhite.copy(alpha = .75f), fontSize = 12.sp)
        } }, navigationIcon = {
            if (selected != null) IconButton(onClick = { selected = null; tracks = emptyList(); message = "" }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "နောက်သို့", tint = Gold)
            }
        }, actions = {
            IconButton(onClick = {
                loading = true
                scope.launch { runCatching { repository.refreshSayadaws() }
                    .onSuccess { sayadaws = it; message = if (it.isEmpty()) "စာရင်းမတွေ့ပါ။" else "" }
                    .onFailure { message = "အင်တာနက်ချိတ်ဆက်မှုကို စစ်ဆေးပါ။" }
                    loading = false }
            }) { Icon(Icons.Default.Refresh, "ပြန်လည်ရယူရန်", tint = Gold) }
        }, colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepMaroon))
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            if (selected == null) {
                OutlinedTextField(value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    placeholder = { Text("ဆရာတော်အမည် ရှာရန်") }, leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true, colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = Gold.copy(alpha = .35f),
                        focusedTextColor = WarmWhite, unfocusedTextColor = WarmWhite,
                        focusedLeadingIconColor = Gold, unfocusedLeadingIconColor = Gold))
                Spacer(Modifier.height(12.dp))
                Text("ဆရာတော်များ", color = Gold, fontWeight = FontWeight.SemiBold)
                LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
                    items(sayadaws.filter { it.title.contains(query, true) }, key = { it.pageUrl }) { item ->
                        Surface(Modifier.fillMaxWidth().clickable {
                            selected = item; tracks = emptyList(); loading = true; message = ""
                        }, color = Maroon, shape = RoundedCornerShape(14.dp)) {
                            Text(item.title, Modifier.padding(17.dp), color = WarmWhite, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            } else {
                Text(selected!!.title, color = Gold, fontWeight = FontWeight.Bold, fontSize = 18.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp))
                LaunchedEffect(selected) {
                    loading = true
                    runCatching { repository.getTracks(selected!!) }
                        .onSuccess { tracks = it; message = if (it.isEmpty()) "MP3 အသံဖိုင် မတွေ့ပါ။" else "" }
                        .onFailure { message = "အသံစာရင်း ရယူ၍မရပါ။ အင်တာနက်ကို စစ်ဆေးပါ။" }
                    loading = false
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tracks, key = { it.audioUrl }) { track ->
                        Surface(color = Maroon, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(track.title, Modifier.weight(1f), color = WarmWhite)
                                TextButton(onClick = { playingUrl = track.audioUrl; onPlay(track) }) {
                                    Text(if (playingUrl == track.audioUrl) "ဖွင့်နေသည်" else "နာယူရန်", color = Gold)
                                }
                            }
                        }
                    }
                }
            }
            if (loading || message.isNotBlank()) Text(if (loading) "ခဏစောင့်ပါ…" else message,
                color = WarmWhite.copy(alpha = .7f), modifier = Modifier.padding(12.dp))
            if (playingUrl != null) Surface(color = Color(0xFF241019), shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("တရားတော် နာယူနေသည်", color = Gold, modifier = Modifier.weight(1f))
                    TextButton(onClick = onPause) { Text("ခဏရပ်", color = WarmWhite) }
                }
            }
        }
    }
}
