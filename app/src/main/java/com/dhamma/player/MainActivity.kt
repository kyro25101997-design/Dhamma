package com.dhamma.player

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.dhamma.player.data.LibraryRefreshWorker
import java.util.concurrent.TimeUnit
import android.widget.Toast
import android.content.Intent
import android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.dhamma.player.data.DhammaRepository
import com.dhamma.player.data.DhammaTrack
import com.dhamma.player.data.DhammaCategory
import com.dhamma.player.data.classifyDhammaTitle
import com.dhamma.player.data.Sayadaw
import com.dhamma.player.data.LibraryRepository
import com.dhamma.player.data.LibraryItem
import com.dhamma.player.data.LibrarySection
import com.dhamma.player.data.MediaType
import com.dhamma.player.data.ExternalMediaCatalog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val DeepMaroon = Color(0xFF35131F)
private val Maroon = Color(0xFF552333)
private val PinkCard = Color(0xFF71394A)
private val Gold = Color(0xFFD8B66A)
private val WarmWhite = Color(0xFFFFF8EC)

class MainActivity : ComponentActivity() {
    private lateinit var repository: DhammaRepository
    private lateinit var libraryRepository: LibraryRepository
    private var player: ExoPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = DhammaRepository(this)
        libraryRepository = LibraryRepository(this)
        val refreshConstraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val refreshRequest = PeriodicWorkRequestBuilder<LibraryRefreshWorker>(6, TimeUnit.HOURS)
            .setConstraints(refreshConstraints)
            .build()
        WorkManager.getInstance(applicationContext).enqueueUniquePeriodicWork(
            "direct_media_library_refresh",
            ExistingPeriodicWorkPolicy.KEEP,
            refreshRequest
        )
        player = ExoPlayer.Builder(this).build()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                primary = Gold,
                secondary = Gold,
                background = DeepMaroon,
                surface = Maroon,
                onPrimary = DeepMaroon,
                onBackground = WarmWhite,
                onSurface = WarmWhite
            )) {
                DhammaScreen(
                    repository = repository,
                    libraryRepository = libraryRepository,
                    player = requireNotNull(player),
                    onDownload = ::downloadTrack,
                    onLibraryDownload = ::downloadLibraryItem
                )
            }
        }
    }

    private fun downloadTrack(track: DhammaTrack) {
        runCatching {
            val safeName = track.title
                .replace(Regex("[^\\p{L}\\p{N}._-]+"), "_")
                .trim('_')
                .take(90)
                .ifBlank { "dhamma_audio" }
            val request = DownloadManager.Request(Uri.parse(track.audioUrl))
                .setTitle(track.title)
                .setDescription("ဓမ္မအသံဖိုင်ကို ဒေါင်းလုဒ်လုပ်နေသည်")
                .setMimeType("audio/mpeg")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "Dhamma/$safeName.mp3"
                )
            val manager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            manager.enqueue(request)
        }.onSuccess {
            Toast.makeText(this, "ဒေါင်းလုဒ်စတင်ပါပြီ — Downloads/Dhamma", Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(this, "ဒေါင်းလုဒ်မစနိုင်ပါ။ ထပ်ကြိုးစားပါ။", Toast.LENGTH_LONG).show()
        }
    }

    private fun downloadLibraryItem(item: LibraryItem) {
        runCatching {
            val extension = when (item.mediaType) {
                MediaType.AUDIO -> when {
                    item.mimeType.contains("ogg") -> "ogg"
                    item.mimeType.contains("mp4") -> "m4a"
                    item.mimeType.contains("wav") -> "wav"
                    item.mimeType.contains("flac") -> "flac"
                    else -> "mp3"
                }
                MediaType.VIDEO -> if (item.mimeType.contains("webm")) "webm" else "mp4"
                MediaType.PDF -> "pdf"
            }
            val safeName = item.title.replace(Regex("[^\\p{L}\\p{N}._-]+"), "_")
                .trim('_').take(90).ifBlank { "media_file" }
            val request = DownloadManager.Request(Uri.parse(item.mediaUrl))
                .setTitle(item.title)
                .setDescription("ဖိုင်ကို ဒေါင်းလုဒ်လုပ်နေသည်")
                .setMimeType(item.mimeType.ifBlank { "application/octet-stream" })
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "DhammaLibrary/${item.section.name}/$safeName.$extension"
                )
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        }.onSuccess {
            Toast.makeText(this, "ဒေါင်းလုဒ်စတင်ပါပြီ — Downloads/DhammaLibrary", Toast.LENGTH_LONG).show()
        }.onFailure {
            Toast.makeText(this, "ဒေါင်းလုဒ်မစနိုင်ပါ။ ထပ်ကြိုးစားပါ။", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DhammaScreen(
    repository: DhammaRepository,
    libraryRepository: LibraryRepository,
    player: ExoPlayer,
    onDownload: (DhammaTrack) -> Unit,
    onLibraryDownload: (LibraryItem) -> Unit
) {
    var sayadaws by remember { mutableStateOf<List<Sayadaw>>(emptyList()) }
    var tracks by remember { mutableStateOf<List<DhammaTrack>>(emptyList()) }
    var selectedCategory by remember { mutableStateOf(DhammaCategory.ALL) }
    var selected by remember { mutableStateOf<Sayadaw?>(null) }
    var currentTrack by remember { mutableStateOf<DhammaTrack?>(null) }
    var loading by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("ဆရာတော်စာရင်းကို ရယူနေပါတယ်…") }
    var query by remember { mutableStateOf("") }
    var playbackPosition by remember { mutableLongStateOf(0L) }
    var playbackDuration by remember { mutableLongStateOf(0L) }
    var isPlaying by remember { mutableStateOf(false) }
    var seekFraction by remember { mutableFloatStateOf(0f) }
    var isSeeking by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableStateOf(LibrarySection.AUDIOBOOK) }
    var libraryItems by remember { mutableStateOf<List<LibraryItem>>(emptyList()) }
    var currentLibraryItem by remember { mutableStateOf<LibraryItem?>(null) }
    var isFullscreenVideo by remember { mutableStateOf(false) }
    var selectedAudiobookSource by remember { mutableStateOf<com.dhamma.player.data.ExternalMediaSource?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        libraryItems = libraryRepository.loadCached()
        launch {
            runCatching { libraryRepository.refreshAll() }
                .onSuccess { libraryItems = it }
        }
        sayadaws = repository.getSayadaws()
        loading = false
        message = if (sayadaws.isEmpty()) "အင်တာနက်ချိတ်ဆက်ပြီး ပြန်လည်ကြိုးစားပါ။" else ""
        launch {
            runCatching { repository.refreshSayadaws() }
                .onSuccess { if (it.isNotEmpty()) { sayadaws = it; message = "" } }
        }
    }

    LaunchedEffect(player) {
        while (true) {
            playbackPosition = player.currentPosition.coerceAtLeast(0L)
            playbackDuration = player.duration.takeIf { it != C.TIME_UNSET && it > 0L } ?: 0L
            isPlaying = player.isPlaying
            if (!isSeeking && playbackDuration > 0L) {
                seekFraction = (playbackPosition.toFloat() / playbackDuration).coerceIn(0f, 1f)
            }
            delay(500L)
        }
    }

    fun openSayadaw(item: Sayadaw) {
        selected = item
        tracks = emptyList()
        selectedCategory = DhammaCategory.ALL
        loading = true
        message = ""
    }

    Scaffold(
        containerColor = DeepMaroon,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("ဓမ္မ", color = Gold, fontWeight = FontWeight.Bold, fontSize = 24.sp)
                        Text("တရားတော်များ နာယူရန်", color = WarmWhite.copy(alpha = .75f), fontSize = 12.sp)
                    }
                },
                navigationIcon = {
                    if (selected != null) {
                        IconButton(onClick = { selected = null; tracks = emptyList(); message = "" }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "နောက်သို့", tint = Gold)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = {
                        loading = true
                        scope.launch {
                            runCatching { libraryRepository.refreshAll() }
                                .onSuccess { libraryItems = it }
                            runCatching { repository.refreshSayadaws() }
                                .onSuccess {
                                    sayadaws = it
                                    message = if (it.isEmpty()) "စာရင်းမတွေ့ပါ။" else ""
                                }
                                .onFailure { message = "အင်တာနက်ချိတ်ဆက်မှုကို စစ်ဆေးပါ။" }
                            loading = false
                        }
                    }) {
                        Icon(Icons.Default.Refresh, "ပြန်လည်ရယူရန်", tint = Gold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DeepMaroon)
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    .padding(top = 6.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                LibrarySection.values().forEach { section ->
                    FilterChip(
                        selected = selectedSection == section,
                        onClick = {
                            selectedSection = section
                            selected = null
                            currentTrack = null
                            currentLibraryItem = null
                            isFullscreenVideo = false
                            if (section == LibrarySection.DHAMMA) message = ""
                        },
                        label = { Text(section.label, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Gold,
                            selectedLabelColor = DeepMaroon,
                            labelColor = WarmWhite
                        )
                    )
                }
            }
            if (selectedSection == LibrarySection.MEDIA_HUB) {
                val mediaQuery = query.trim()
                val mediaItems = ExternalMediaCatalog.items.filter {
                    mediaQuery.isBlank() || it.name.contains(mediaQuery, true) ||
                        it.description.contains(mediaQuery, true) || it.category.contains(mediaQuery, true)
                }
                Text("Social • Video • Audio • AI • Recap • Learning • Website",
                    color = WarmWhite.copy(alpha = .72f), fontSize = 11.sp,
                    modifier = Modifier.padding(top = 7.dp, bottom = 8.dp))
                OutlinedTextField(
                    value = query, onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Platform၊ Website၊ AI၊ Recap ရှာရန်") },
                    leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold, unfocusedBorderColor = Gold.copy(alpha = .35f),
                        focusedTextColor = WarmWhite, unfocusedTextColor = WarmWhite,
                        focusedLeadingIconColor = Gold, unfocusedLeadingIconColor = Gold
                    )
                )
                Text("ပြင်ပရင်းမြစ် ${mediaItems.size} ခု • Link ဖွင့်ရန်နှိပ်ပါ",
                    color = Gold, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 9.dp, bottom = 8.dp))
                LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)) {
                    items(mediaItems, key = { it.url }) { source ->
                        Surface(color = Maroon, shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(source.url)))
                                }.onFailure {
                                    Toast.makeText(context, "Link ဖွင့်မရပါ။", Toast.LENGTH_SHORT).show()
                                }
                            }) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(source.name, color = WarmWhite, fontWeight = FontWeight.SemiBold)
                                    Text(source.category + " • " + source.description,
                                        color = Gold.copy(alpha = .78f), fontSize = 10.sp)
                                    Text(source.url.removePrefix("https://").removeSuffix("/"),
                                        color = WarmWhite.copy(alpha = .5f), fontSize = 10.sp)
                                }
                                Text("ဖွင့်ရန်  ↗", color = Gold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            } else if (selectedSection != LibrarySection.DHAMMA) {
                val sectionItems = libraryItems.filter { it.section == selectedSection }
                Text(
                    "${selectedSection.label} — ${sectionItems.size} ခု",
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 8.dp, bottom = 8.dp)
                )
                if (sectionItems.isEmpty()) {
                    Text(
                        if (loading) "အကြောင်းအရာများ ရယူနေပါတယ်…" else "တိုက်ရိုက်ဖွင့်နိုင်သော အသံဖိုင် မတွေ့သေးပါ။ အောက်ပါ Channel များမှ နားဆင်နိုင်ပါတယ်။",
                        color = WarmWhite.copy(alpha = .7f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(sectionItems, key = { it.id }) { item ->
                            Surface(color = Maroon, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.title, color = WarmWhite, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            listOf(item.creator, item.source, item.mediaType.label, item.license).filter { it.isNotBlank() }.joinToString(" • "),
                                            color = Gold.copy(alpha = .75f),
                                            fontSize = 10.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (item.mediaType != MediaType.PDF) {
                                        IconButton(onClick = {
                                            currentTrack = null
                                            isFullscreenVideo = false
                                            currentLibraryItem = item
                                            player.setMediaItem(MediaItem.fromUri(item.mediaUrl))
                                            player.prepare()
                                            player.play()
                                        }) {
                                            Icon(Icons.Default.PlayArrow, "တိုက်ရိုက်ဖွင့်ရန်", tint = Gold)
                                        }
                                    }
                                    IconButton(onClick = { onLibraryDownload(item) }) {
                                        Icon(Icons.Default.Download, "တိုက်ရိုက်ဒေါင်းလုဒ်", tint = Gold)
                                    }
                                }
                            }
                        }
                    }
                }
                if (selectedSection == LibrarySection.AUDIOBOOK) {
                    Text(
                        "မြန်မာ Audiobook Channel များ",
                        color = Gold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp, bottom = 6.dp)
                    )
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        contentPadding = PaddingValues(bottom = 12.dp)
                    ) {
                        items(ExternalMediaCatalog.audiobookItems, key = { it.url }) { source ->
                            Surface(
                                color = Maroon,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().clickable {
                                    runCatching {
                                        selectedAudiobookSource = source
                                    }.onFailure {
                                        Toast.makeText(context, "Link ဖွင့်မရပါ။", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    Text(source.name, color = WarmWhite, fontWeight = FontWeight.SemiBold)
                                    Text(source.category + " • " + source.description, color = Gold.copy(alpha = .78f), fontSize = 10.sp)
                                    Text("ပြင်ပ Platform Link • ဖွင့်ရန်နှိပ်ပါ ↗", color = WarmWhite.copy(alpha = .55f), fontSize = 10.sp)
                                }
                            }
                        }
                    }
                }
            } else if (selected == null) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    placeholder = { Text("ဆရာတော်အမည် ရှာရန်") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Gold,
                        unfocusedBorderColor = Gold.copy(alpha = .35f),
                        focusedTextColor = WarmWhite,
                        unfocusedTextColor = WarmWhite,
                        focusedLeadingIconColor = Gold,
                        unfocusedLeadingIconColor = Gold
                    )
                )

                val filtered = sayadaws.filter { it.title.contains(query, true) }
                val featured = sayadaws.firstOrNull()
                if (query.isBlank() && featured != null) {
                    Text(
                        "အထူးရွေးချယ်ထားသော တရားတော်",
                        color = Gold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        modifier = Modifier.padding(top = 18.dp, bottom = 9.dp)
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth().clickable { openSayadaw(featured) },
                        color = PinkCard,
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Column(Modifier.padding(18.dp)) {
                            Text("FEATURED DHAMMA", color = Gold, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(7.dp))
                            Text(
                                featured.title,
                                color = WarmWhite,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(5.dp))
                            Text("တရားတော်များကို ဖွင့်နာယူရန်  ›", color = Gold, fontSize = 13.sp)
                        }
                    }
                }

                Text(
                    if (query.isBlank()) "ဆရာတော်များ" else "ရှာဖွေမှုရလဒ်",
                    color = Gold,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    gridItems(
                        filtered.filterNot { query.isBlank() && it.pageUrl == featured?.pageUrl },
                        key = { it.pageUrl }
                    ) { item ->
                        Surface(
                            modifier = Modifier.fillMaxWidth().heightIn(min = 92.dp)
                                .clickable { openSayadaw(item) },
                            color = Maroon,
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Column(
                                Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("ဆရာတော်", color = Gold.copy(alpha = .85f), fontSize = 10.sp)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    item.title,
                                    color = WarmWhite,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    selected!!.title,
                    color = Gold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 12.dp, bottom = 8.dp)
                )
                LaunchedEffect(selected) {
                    val item = selected ?: return@LaunchedEffect
                    loading = true
                    runCatching { repository.getTracks(item) }
                        .onSuccess {
                            tracks = it
                            message = if (it.isEmpty()) "MP3 အသံဖိုင် မတွေ့ပါ။" else ""
                        }
                        .onFailure { message = "အသံစာရင်း ရယူ၍မရပါ။ အင်တာနက်ကို စစ်ဆေးပါ။" }
                    loading = false
                }
                val availableCategories = listOf(DhammaCategory.ALL) +
                    tracks.map { classifyDhammaTitle(it.title) }.distinct().sortedBy { it.label }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                        .padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableCategories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Gold,
                                selectedLabelColor = DeepMaroon,
                                labelColor = WarmWhite
                            )
                        )
                    }
                }
                Text(
                    "ခေါင်းစဉ်အလိုက် အလိုအလျောက် အမျိုးအစားခွဲထားသည်",
                    color = WarmWhite.copy(alpha = .55f),
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                val categorizedTracks = tracks.filter {
                    selectedCategory == DhammaCategory.ALL ||
                        classifyDhammaTitle(it.title) == selectedCategory
                }
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 8.dp)
                ) {
                    items(categorizedTracks, key = { it.audioUrl }) { track ->
                        Surface(color = Maroon, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(
                                Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    track.title,
                                    Modifier.weight(1f),
                                    color = WarmWhite,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(onClick = {
                                    currentLibraryItem = null
                                    currentTrack = track
                                    player.setMediaItem(MediaItem.fromUri(track.audioUrl))
                                    player.prepare()
                                    player.play()
                                }) {
                                    Icon(Icons.Default.PlayArrow, "ဖွင့်နာယူရန်", tint = Gold)
                                }
                                IconButton(onClick = { onDownload(track) }) {
                                    Icon(Icons.Default.Download, "MP3 ဒေါင်းလုဒ်", tint = Gold)
                                }
                            }
                        }
                    }
                }
            }

            if (loading || message.isNotBlank()) {
                Text(
                    if (loading) "ခဏစောင့်ပါ…" else message,
                    color = WarmWhite.copy(alpha = .7f),
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            }

            currentLibraryItem?.let { item ->
                Surface(
                    color = Color(0xFF241019),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(item.title, color = Gold, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (item.mediaType == MediaType.VIDEO) {
                            if (!isFullscreenVideo) {
                                AndroidView(
                                    factory = { context -> PlayerView(context).apply { this.player = player; useController = true } },
                                    update = { it.player = player },
                                    modifier = Modifier.fillMaxWidth().height(210.dp)
                                )
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                TextButton(onClick = { player.pause(); player.seekTo(0L) }) { Text("Stop", color = WarmWhite) }
                                TextButton(onClick = { player.play() }) { Text("Resume", color = Gold) }
                                TextButton(onClick = { isFullscreenVideo = true }) { Text("Full Screen", color = Gold) }
                            }
                        } else {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                TextButton(onClick = { player.pause(); player.seekTo(0L) }) { Text("Stop", color = WarmWhite) }
                                TextButton(onClick = { player.play() }) { Text("Play / Resume", color = Gold) }
                            }
                        }
                        TextButton(onClick = { onLibraryDownload(item) }) {
                            Icon(Icons.Default.Download, null, tint = Gold)
                            Spacer(Modifier.width(5.dp))
                            Text("Download", color = Gold)
                        }
                    }
                }
            }

            if (isFullscreenVideo && currentLibraryItem?.mediaType == MediaType.VIDEO) {
                Dialog(
                    onDismissRequest = { isFullscreenVideo = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false)
                ) {
                    Surface(Modifier.fillMaxSize(), color = Color.Black) {
                        Box(Modifier.fillMaxSize()) {
                            AndroidView(
                                factory = { context -> PlayerView(context).apply { this.player = player; useController = true } },
                                update = { it.player = player },
                                modifier = Modifier.fillMaxSize()
                            )
                            TextButton(
                                onClick = { isFullscreenVideo = false },
                                modifier = Modifier.align(Alignment.TopEnd).padding(12.dp)
                            ) {
                                Text("ပိတ်ရန်", color = WarmWhite)
                            }
                        }
                    }
                }
            }

            currentTrack?.let { track ->
                Surface(
                    color = Color(0xFF241019),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                ) {
                    Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text("ယခုနာယူနေသော တရားတော်", color = Gold, fontSize = 11.sp)
                        Text(
                            track.title,
                            color = WarmWhite,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Slider(
                            value = seekFraction,
                            onValueChange = {
                                isSeeking = true
                                seekFraction = it
                            },
                            onValueChangeFinished = {
                                if (playbackDuration > 0L) {
                                    player.seekTo((playbackDuration * seekFraction).toLong())
                                }
                                isSeeking = false
                            },
                            enabled = playbackDuration > 0L,
                            colors = SliderDefaults.colors(
                                thumbColor = Gold,
                                activeTrackColor = Gold,
                                inactiveTrackColor = Gold.copy(alpha = .25f)
                            )
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatTime(playbackPosition), color = WarmWhite.copy(alpha = .7f), fontSize = 11.sp)
                            Text(formatTime(playbackDuration), color = WarmWhite.copy(alpha = .7f), fontSize = 11.sp)
                        }
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = {
                                player.seekTo(0L)
                                player.play()
                            }) {
                                Icon(Icons.Default.Replay, null, tint = Gold)
                                Spacer(Modifier.width(4.dp))
                                Text("Play", color = Gold)
                            }
                            TextButton(onClick = {
                                player.pause()
                                player.seekTo(0L)
                            }) {
                                Icon(Icons.Default.Stop, null, tint = WarmWhite)
                                Spacer(Modifier.width(4.dp))
                                Text("Stop", color = WarmWhite)
                            }
                            TextButton(onClick = { player.play() }) {
                                Icon(Icons.Default.PlayCircle, null, tint = Gold)
                                Spacer(Modifier.width(4.dp))
                                Text("Resume", color = Gold)
                            }
                        }
                        if (isPlaying) {
                            Text("ဖွင့်နေသည်", color = Gold.copy(alpha = .8f), fontSize = 10.sp)
                        }
                    }
                }
            }
            selectedAudiobookSource?.let { source ->
                EmbeddedAudiobookWebDialog(source = source, onDismiss = { selectedAudiobookSource = null })
            }
        }
    }
}

private fun formatTime(milliseconds: Long): String {
    if (milliseconds <= 0L) return "00:00"
    val totalSeconds = milliseconds / 1000L
    return "%02d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
}
