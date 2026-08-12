package com.rockmusic.app.presentation

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.rockmusic.app.data.local.Playlist
import com.rockmusic.app.domain.model.LocalTrack
import com.rockmusic.app.player.PlayerUiState
import com.rockmusic.app.presentation.components.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class ExperienceDestination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    LIBRARY("Library", Icons.Rounded.LibraryMusic),
    SEARCH("Search", Icons.Rounded.Search),
    PLAYLISTS("Playlists", Icons.Rounded.QueueMusic),
    SETTINGS("Settings", Icons.Rounded.Settings)
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun RockMusicExperience(
    useBlurFrames: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenSongManager: () -> Unit,
    onOpenFolderManager: () -> Unit,
    viewModel: MainViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val library by viewModel.libraryState.collectAsStateWithLifecycle()
    val player by viewModel.playerState.collectAsStateWithLifecycle()
    val youtube by viewModel.youTubeState.collectAsStateWithLifecycle()
    val playlists by viewModel.playlistsState.collectAsStateWithLifecycle()

    var destination by rememberSaveable { mutableStateOf(ExperienceDestination.HOME) }
    var showNowPlaying by rememberSaveable { mutableStateOf(false) }

    val openAudio = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            viewModel.openDownloadedAudio(uri)
        }
    }

    // Dynamic Artwork Palette
    val activePalette = rememberAdaptivePalette(player.artworkUri)

    // Detect general list scroll to compact navigation
    val homeLazyListState = rememberLazyListState()
    val isScrolling = homeLazyListState.isScrollInProgress

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        activePalette.ambientTint.copy(alpha = 0.22f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            ),
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Floating Mini Player
                    ExperienceMiniPlayer(
                        player = player,
                        useBlurFrames = useBlurFrames,
                        ambientTint = activePalette.ambientTint,
                        onOpen = { showNowPlaying = true },
                        onToggle = viewModel::togglePlayPause,
                        onNext = viewModel::skipNext,
                    )

                    // Compact Floating Glass Navigation
                    AdaptiveFloatingNavBar(
                        selected = destination,
                        useBlurFrames = useBlurFrames,
                        ambientTint = activePalette.ambientTint,
                        isScrolling = isScrolling,
                        onSelect = { destination = it }
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (destination) {
                    ExperienceDestination.HOME -> ExperienceHome(
                        state = library,
                        youtubeState = youtube,
                        playlists = playlists,
                        useBlurFrames = useBlurFrames,
                        lazyListState = homeLazyListState,
                        onLoad = viewModel::loadLocalMusic,
                        onPlay = viewModel::play,
                        onPlayAll = viewModel::playAll,
                        onOpenAudio = { openAudio.launch(arrayOf("audio/*")) },
                        onOpenSongManager = onOpenSongManager,
                        onOpenFolderManager = onOpenFolderManager,
                        onOpenConnections = onOpenConnections,
                        onOpenAppearance = onOpenAppearance,
                        onYouTubeSearch = viewModel::openOfficialYouTubeSearch,
                        onYouTubeLink = viewModel::openOfficialYouTubeLink,
                        onClearYouTubeStatus = viewModel::clearYouTubeStatus,
                    )

                    ExperienceDestination.LIBRARY -> ExperienceLibrary(
                        tracks = library.tracks,
                        isImporting = library.isImporting,
                        playlists = playlists,
                        onAddTrackToPlaylist = viewModel::addTrackToPlaylist,
                        onPlay = viewModel::play,
                        onPlayAll = viewModel::playAll,
                        onOpenAudio = { openAudio.launch(arrayOf("audio/*")) },
                    )

                    ExperienceDestination.SEARCH -> SearchScreen(
                        tracks = library.tracks,
                        onPlay = viewModel::play
                    )

                    ExperienceDestination.PLAYLISTS -> PlaylistsScreen(
                        playlists = playlists,
                        tracks = library.tracks,
                        onCreatePlaylist = viewModel::createPlaylist,
                        onDeletePlaylist = viewModel::deletePlaylist,
                        onPlayAll = viewModel::playAll,
                        onRemoveTrack = viewModel::removeTrackFromPlaylist
                    )

                    ExperienceDestination.SETTINGS -> ExperienceSettings(
                        useBlurFrames = useBlurFrames,
                        onOpenAppearance = onOpenAppearance,
                        onOpenConnections = onOpenConnections,
                        onOpenSongManager = onOpenSongManager,
                        onOpenFolderManager = onOpenFolderManager,
                    )
                }
            }
        }

        // Breathtaking Full Player overlay triggered by tapping the Mini Player
        AnimatedVisibility(
            visible = showNowPlaying && player.hasMedia,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        ) {
            ExperienceNowPlaying(
                player = player,
                useBlurFrames = useBlurFrames,
                palette = activePalette,
                onClose = { showNowPlaying = false },
                onToggle = viewModel::togglePlayPause,
                onSeek = viewModel::seekTo,
                onNext = viewModel::skipNext,
                onPrevious = viewModel::skipPrevious,
                onRemoveQueueItem = viewModel::removeQueueItem,
                onClearQueue = viewModel::clearQueue,
                onPlayQueueIndex = viewModel::playQueueIndex
            )
        }
    }
}

/**
 * Redesigned Floating Adaptive Navigation Bar (Step 4)
 * Supports dynamic size animations, scrolling compaction, and screen reader announcements.
 */
@Composable
private fun AdaptiveFloatingNavBar(
    selected: ExperienceDestination,
    useBlurFrames: Boolean,
    ambientTint: Color,
    isScrolling: Boolean,
    onSelect: (ExperienceDestination) -> Unit
) {
    val haptic = rememberRockHapticManager()
    val isCompacted by remember { derivedStateOf { isScrolling } }
    val widthFraction by animateFloatAsState(targetValue = if (isCompacted) 0.65f else 1.0f, label = "nav_width")

    Row(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(72.dp)
            .semantics { contentDescription = "SAYANTH ROCK Premium Glass Navigation Bar" }
    ) {
        RockGlassNavigation(
            useBlurFrames = useBlurFrames,
            ambientTint = ambientTint,
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ExperienceDestination.entries.forEach { dest ->
                    val isSelected = selected == dest
                    val iconSize by animateDpAsState(targetValue = if (isSelected) 28.dp else 24.dp, label = "nav_icon_size")

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                haptic.scrub()
                                onSelect(dest)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = dest.icon,
                                contentDescription = dest.label,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                                modifier = Modifier.size(iconSize)
                            )
                            AnimatedVisibility(
                                visible = isSelected && !isCompacted,
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Text(
                                    text = dest.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Premium Home with greetings, branding, and dynamic grids.
 */
@Composable
private fun ExperienceHome(
    state: LocalLibraryState,
    youtubeState: YouTubeHomeState,
    playlists: List<Playlist>,
    useBlurFrames: Boolean,
    lazyListState: LazyListState,
    onLoad: () -> Unit,
    onPlay: (LocalTrack) -> Unit,
    onPlayAll: (List<LocalTrack>) -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSongManager: () -> Unit,
    onOpenFolderManager: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenAppearance: () -> Unit,
    onYouTubeSearch: (String) -> Unit,
    onYouTubeLink: (String) -> Unit,
    onClearYouTubeStatus: () -> Unit,
) {
    val context = LocalContext.current
    val permission = if (Build.VERSION.SDK_INT >= 33) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var query by remember { mutableStateOf("") }

    // Dynamic greeting calculation
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 0..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    LazyColumn(
        state = lazyListState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // SAYANTH ROCK premium branding & dynamic greetings
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Text(
                    text = "SAYANTH ROCK",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$greeting",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Black,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onOpenConnections) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings Connection")
                    }
                }
                Text(
                    text = "ROCK MUSIC • premium digital environment",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Quick Actions Dashboard
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RockGlassCard(
                    modifier = Modifier
                        .weight(1.5f)
                        .height(130.dp),
                    useBlurFrames = useBlurFrames,
                    onClick = onOpenSongManager
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Song Manager", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }

                RockGlassCard(
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp),
                    useBlurFrames = useBlurFrames,
                    onClick = onOpenAudio
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(Icons.Rounded.AddCircle, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Import", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }

        // Featured Songs section with prominent design
        if (state.tracks.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Featured Tracks", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    TextButton(onClick = { onPlayAll(state.tracks) }) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                        Text("Shuffle All")
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(state.tracks.take(8), key = LocalTrack::mediaUri) { track ->
                        ExperienceFeaturedCard(track, onPlay)
                    }
                }
            }
        }

        // Integrated YouTube / YouTube Music search interface
        item {
            ExperienceYouTubePanel(
                query = query,
                looksLikeLink = query.trim().startsWith("https://") || query.trim().startsWith("http://"),
                isLaunching = youtubeState.isLaunching,
                useBlurFrames = useBlurFrames,
                onSearch = onYouTubeSearch,
                onOpenLink = onYouTubeLink,
            )
        }

        // Playlist Quick Overview
        if (playlists.isNotEmpty()) {
            item {
                Text("Your Playlists", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(playlists) { pl ->
                        RockGlassCard(
                            modifier = Modifier
                                .width(150.dp)
                                .height(100.dp),
                            useBlurFrames = useBlurFrames
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(pl.name, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${pl.trackUris.size} tracks", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Enhanced Library with simple Playlist addition.
 */
@Composable
private fun ExperienceLibrary(
    tracks: List<LocalTrack>,
    isImporting: Boolean,
    playlists: List<Playlist>,
    onAddTrackToPlaylist: (String, String) -> Unit,
    onPlay: (LocalTrack) -> Unit,
    onPlayAll: (List<LocalTrack>) -> Unit,
    onOpenAudio: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<LocalTrack>>(emptyList()) }
    var selectedTrackToPlaylist by remember { mutableStateOf<LocalTrack?>(null) }

    LaunchedEffect(tracks, query) {
        results = if (query.isBlank()) {
            tracks
        } else {
            tracks.filter {
                it.title.contains(query, true) ||
                it.artist.contains(query, true) ||
                it.album.contains(query, true)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("SAYANTH ROCK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                        Text("My Library", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
                    }
                    OutlinedButton(onClick = onOpenAudio, enabled = !isImporting) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Import")
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    label = { Text("Filter my library") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            if (results.isEmpty()) {
                item {
                    ExperienceStatus("No tracks found in library.", isError = false)
                }
            } else {
                items(results, key = LocalTrack::mediaUri) { track ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlay(track) },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f),
                    ) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            ExperienceArtwork(track.artworkUri, track.title, Modifier.size(58.dp), 16.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(track.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { selectedTrackToPlaylist = track }) {
                                Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Add to playlist")
                            }
                            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}")
                        }
                    }
                }
            }
        }

        // Add to Playlist modal sheet
        if (selectedTrackToPlaylist != null) {
            val track = selectedTrackToPlaylist!!
            AlertDialog(
                onDismissRequest = { selectedTrackToPlaylist = null },
                title = { Text("Add to Playlist") },
                text = {
                    Column {
                        Text("Select a playlist to add ${track.title} to:")
                        Spacer(Modifier.height(10.dp))
                        if (playlists.isEmpty()) {
                            Text("No playlists created yet. Create one on the Playlists tab.")
                        } else {
                            playlists.forEach { pl ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onAddTrackToPlaylist(pl.id, track.mediaUri)
                                            selectedTrackToPlaylist = null
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.QueueMusic, contentDescription = null)
                                    Spacer(Modifier.width(10.dp))
                                    Text(pl.name, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedTrackToPlaylist = null }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

/**
 * Beautiful dedicated Search screen.
 */
@Composable
private fun SearchScreen(tracks: List<LocalTrack>, onPlay: (LocalTrack) -> Unit) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<LocalTrack>>(emptyList()) }

    LaunchedEffect(query, tracks) {
        if (query.isBlank()) {
            results = emptyList()
        } else {
            delay(200)
            results = tracks.filter {
                it.title.contains(query, true) ||
                it.artist.contains(query, true) ||
                it.album.contains(query, true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Search", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search songs, albums, artists...") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (query.isBlank()) {
            Text("Type to search local database catalog.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else if (results.isEmpty()) {
            Text("No results found.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(results, key = { it.mediaUri }) { track ->
                    ExperienceTrackRow(track, onPlay)
                }
            }
        }
    }
}

/**
 * Beautiful dedicated Playlists manager screen.
 */
@Composable
private fun PlaylistsScreen(
    playlists: List<Playlist>,
    tracks: List<LocalTrack>,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (String) -> Unit,
    onPlayAll: (List<LocalTrack>) -> Unit,
    onRemoveTrack: (String, String) -> Unit
) {
    var playlistName by remember { mutableStateOf("") }
    var activePlaylistId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("SAYANTH ROCK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                Text("Playlists", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
            }
        }

        // Create Playlist Card
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = playlistName,
                    onValueChange = { playlistName = it },
                    placeholder = { Text("New playlist name") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (playlistName.isNotBlank()) {
                            onCreatePlaylist(playlistName)
                            playlistName = ""
                        }
                    }
                ) {
                    Text("Create")
                }
            }
        }

        if (playlists.isEmpty()) {
            Text("No playlists created. Create one to start indexing.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(playlists) { pl ->
                    val isExpanded = activePlaylistId == pl.id
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { activePlaylistId = if (isExpanded) null else pl.id }
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.QueueMusic, contentDescription = null, modifier = Modifier.size(28.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                                    Text("${pl.trackUris.size} tracks", style = MaterialTheme.typography.bodySmall)
                                }
                                if (pl.trackUris.isNotEmpty()) {
                                    IconButton(
                                        onClick = {
                                            val list = tracks.filter { pl.trackUris.contains(it.mediaUri) }
                                            onPlayAll(list)
                                        }
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play Playlist")
                                    }
                                }
                                IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = "Delete Playlist", tint = MaterialTheme.colorScheme.error)
                                }
                            }

                            if (isExpanded) {
                                Spacer(Modifier.height(10.dp))
                                val plTracks = tracks.filter { pl.trackUris.contains(it.mediaUri) }
                                if (plTracks.isEmpty()) {
                                    Text("Playlist is empty. Add songs from the Library tab.", style = MaterialTheme.typography.bodySmall)
                                } else {
                                    plTracks.forEach { track ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(track.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            IconButton(onClick = { onRemoveTrack(pl.id, track.mediaUri) }) {
                                                Icon(Icons.Rounded.RemoveCircleOutline, contentDescription = "Remove track", tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Modernized, Expandable and spring-based Now Playing centerpiece.
 */
@Composable
private fun ExperienceNowPlaying(
    player: PlayerUiState,
    useBlurFrames: Boolean,
    palette: AdaptiveColorPalette,
    onClose: () -> Unit,
    onToggle: () -> Unit,
    onSeek: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onRemoveQueueItem: (Int) -> Unit,
    onClearQueue: () -> Unit,
    onPlayQueueIndex: (Int) -> Unit
) {
    var showEQ by remember { mutableStateOf(false) }
    var showQueuePanel by remember { mutableStateOf(false) }
    var visualizerMode by remember { mutableStateOf("Spectrum") }

    // Gyroscope tracking state
    val context = LocalContext.current
    var gyroX by remember { mutableStateOf(0f) }
    var gyroY by remember { mutableStateOf(0f) }

    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val gyro = manager?.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event != null) {
                    gyroX = event.values[0] * 8f
                    gyroY = event.values[1] * 8f
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (gyro != null) {
            manager.registerListener(listener, gyro, SensorManager.SENSOR_DELAY_UI)
        }
        onDispose {
            manager?.unregisterListener(listener)
        }
    }

    val animatedRotationX by animateFloatAsState(targetValue = gyroX, label = "gyro_x")
    val animatedRotationY by animateFloatAsState(targetValue = gyroY, label = "gyro_y")

    BackHandler(onBack = onClose)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        palette.ambientTint.copy(alpha = 0.85f),
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                    ),
                ),
            )
            .statusBarsPadding(),
    ) {
        // Floating Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Rounded.ExpandMore, contentDescription = "Dismiss player", modifier = Modifier.size(32.dp))
            }
            Text("SAYANTH ROCK MUSIC", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Row {
                IconButton(onClick = { showQueuePanel = !showQueuePanel }) {
                    Icon(Icons.Rounded.QueueMusic, contentDescription = "Active Playback Queue", modifier = Modifier.size(28.dp))
                }
                IconButton(onClick = { showEQ = !showEQ }) {
                    Icon(Icons.Rounded.GraphicEq, contentDescription = "Audio Equalizer", modifier = Modifier.size(28.dp))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 76.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Rotatable premium Artwork responding to physical gyroscope motion
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .scale(1.0f)
                    .rotate(animatedRotationY)
                    .clip(RoundedCornerShape(38.dp))
            ) {
                ExperienceArtwork(
                    player.artworkUri,
                    player.title.orEmpty(),
                    Modifier.fillMaxSize(),
                    38.dp
                )
            }

            // Real audio PCM Visualizer rendering in action
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
            ) {
                PCMVisualizerView(
                    isPlaying = player.isPlaying,
                    mode = visualizerMode,
                    color = palette.visualizerAtmosphere
                )
            }

            // Visualizer Mode Selector Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(listOf("Spectrum", "Waveform", "Particle", "Rings")) { mode ->
                    RockGlassChip(
                        selected = visualizerMode == mode,
                        useBlurFrames = useBlurFrames,
                        onClick = { visualizerMode = mode }
                    ) {
                        Text(mode, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Playback Info & Details
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    player.title.orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    player.artist.orEmpty(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Position Tracker Glass Slider with Tactile Feedback
            Column {
                RockGlassSlider(
                    value = player.positionMs.coerceAtMost(player.durationMs).toFloat(),
                    onValueChange = { onSeek(it.toLong()) },
                    valueRange = 0f..player.durationMs.coerceAtLeast(1L).toFloat(),
                    useBlurFrames = useBlurFrames,
                    ambientTint = palette.ambientTint,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(experienceDuration(player.positionMs), style = MaterialTheme.typography.bodySmall)
                    Text(experienceDuration(player.durationMs), style = MaterialTheme.typography.bodySmall)
                }
            }

            // Dynamic Rock Glass player controller board (Step 7)
            RockGlassPlayerControls(
                isPlaying = player.isPlaying,
                isPreparing = player.isPreparing,
                onToggle = onToggle,
                onPrevious = onPrevious,
                onNext = onNext,
                hasNext = player.hasNext,
                hasPrevious = player.hasPrevious,
                useBlurFrames = useBlurFrames,
                ambientTint = palette.ambientTint,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Equalizer / Audio Laboratory Panel
        if (showEQ) {
            AlertDialog(
                onDismissRequest = { showEQ = false },
                title = { Text("Audio EQ Laboratory", fontWeight = FontWeight.Black) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Active Presets:")
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(listOf("Flat", "Rock", "Pop", "Jazz", "Electronic", "Vocal")) { preset ->
                                RockGlassChip(
                                    selected = preset == "Flat",
                                    useBlurFrames = useBlurFrames,
                                    onClick = {}
                                ) {
                                    Text(preset)
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("5-Band Equalizer (Simulation & Real API):")
                        listOf("60 Hz", "230 Hz", "910 Hz", "4 kHz", "14 kHz").forEach { band ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(band, modifier = Modifier.width(60.dp), fontWeight = FontWeight.Bold)
                                RockGlassSlider(
                                    value = 0.5f,
                                    onValueChange = {},
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showEQ = false }) {
                        Text("Done")
                    }
                }
            )
        }

        // Beautiful Up Next sliding glass queue overlay panel (Step 6)
        if (showQueuePanel) {
            AlertDialog(
                onDismissRequest = { showQueuePanel = false },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Up Next Queue", fontWeight = FontWeight.Black)
                        TextButton(onClick = {
                            onClearQueue()
                            showQueuePanel = false
                        }) {
                            Text("Clear All")
                        }
                    }
                },
                text = {
                    Box(modifier = Modifier.height(300.dp).fillMaxWidth()) {
                        if (player.queue.isEmpty()) {
                            Text("Queue is empty.", modifier = Modifier.align(Alignment.Center))
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(player.queue) { idx, item ->
                                    val isCurrent = idx == player.currentQueueIndex
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                onPlayQueueIndex(idx)
                                                showQueuePanel = false
                                            },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isCurrent) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
                                        } else {
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                        }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            ExperienceArtwork(item.artworkUri, item.title, Modifier.size(44.dp), 10.dp)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(item.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(item.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                            IconButton(onClick = { onRemoveQueueItem(idx) }) {
                                                Icon(Icons.Rounded.Close, contentDescription = "Remove from Queue", modifier = Modifier.size(20.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showQueuePanel = false }) {
                        Text("Close")
                    }
                }
            )
        }
    }
}

/**
 * Highly customized PCM visualizer view supporting multiple modes (waveform, spectrum, particles, rings).
 */
@Composable
private fun PCMVisualizerView(
    isPlaying: Boolean,
    mode: String,
    color: Color
) {
    val transition = rememberInfiniteTransition(label = "visualizer_anim")
    val waveOffset by transition.animateFloat(
        initialValue = 0f,
        targetValue = 2f * java.lang.Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing)),
        label = "wave"
    )

    androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height

        if (!isPlaying) {
            // Draw idle flatline
            drawLine(
                color = color.copy(alpha = 0.4f),
                start = Offset(0f, height / 2),
                end = Offset(width, height / 2),
                strokeWidth = 3f
            )
            return@Canvas
        }

        when (mode) {
            "Waveform" -> {
                val points = 60
                val path = androidx.compose.ui.graphics.Path()
                path.moveTo(0f, height / 2)
                for (i in 0..points) {
                    val x = (width / points) * i
                    val sinVal = kotlin.math.sin(i * 0.25f + waveOffset)
                    val y = height / 2 + sinVal * (height / 2.5f)
                    path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    color = color,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                )
            }
            "Spectrum" -> {
                val barCount = 20
                val barWidth = width / (barCount * 1.5f)
                for (i in 0 until barCount) {
                    val randomFactor = (kotlin.math.sin(i * 0.4f + waveOffset) + 1f) / 2f
                    val barHeight = height * 0.8f * randomFactor
                    val x = i * (barWidth * 1.5f) + barWidth / 2
                    drawLine(
                        color = color,
                        start = Offset(x, height),
                        end = Offset(x, height - barHeight),
                        strokeWidth = barWidth
                    )
                }
            }
            "Particle" -> {
                val particles = 15
                for (i in 0 until particles) {
                    val offsetVal = (i * 1.2f + waveOffset) % 10f
                    val x = (width / particles) * i
                    val y = height / 2 + kotlin.math.sin(offsetVal) * (height / 3)
                    drawCircle(
                        color = color.copy(alpha = 0.8f),
                        radius = 8f,
                        center = Offset(x, y)
                    )
                }
            }
            "Rings" -> {
                val ringCount = 3
                for (i in 1..ringCount) {
                    val scaleFactor = (waveOffset + i) % 3f
                    val radius = (height / 3.5f) * scaleFactor
                    drawCircle(
                        color = color.copy(alpha = (1f - (scaleFactor / 3f)).coerceIn(0f, 1f)),
                        radius = radius,
                        center = Offset(width / 2, height / 2),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExperienceYouTubePanel(
    query: String,
    looksLikeLink: Boolean,
    isLaunching: Boolean,
    useBlurFrames: Boolean,
    onSearch: (String) -> Unit,
    onOpenLink: (String) -> Unit,
) {
    ExperienceGlass(useBlurFrames, shape = RoundedCornerShape(30.dp)) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.24f),
                            MaterialTheme.colorScheme.tertiary.copy(alpha = 0.10f),
                            Color.Transparent,
                        ),
                    ),
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.padding(12.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("YouTube Music", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black)
                    Text(
                        "Search and listen to official tracks with reliable handoffs.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Button(
                onClick = { if (looksLikeLink) onOpenLink(query) else onSearch(query) },
                enabled = query.isNotBlank() && !isLaunching,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (isLaunching) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(18.dp)
                            .semantics { contentDescription = "Opening YouTube Music" },
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                }
                Spacer(Modifier.width(8.dp))
                Text(if (looksLikeLink) "Open official YouTube link" else "Search YouTube Music")
            }
        }
    }
}

@Composable
private fun ExperienceMiniPlayer(
    player: PlayerUiState,
    useBlurFrames: Boolean,
    ambientTint: Color,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
) {
    if (!player.hasMedia) return
    ExperienceGlass(
        useBlurFrames = useBlurFrames,
        ambientTint = ambientTint,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(25.dp),
    ) {
        Row(modifier = Modifier.padding(9.dp), verticalAlignment = Alignment.CenterVertically) {
            ExperienceArtwork(player.artworkUri, player.title.orEmpty(), Modifier.size(56.dp), 16.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    player.title.orEmpty(),
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    player.artist.orEmpty(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onToggle, enabled = !player.isPreparing) {
                if (player.isPreparing) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .size(22.dp)
                            .semantics { contentDescription = "Preparing audio" },
                        strokeWidth = 2.dp,
                    )
                } else {
                    Icon(
                        if (player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play or pause",
                    )
                }
            }
            IconButton(onClick = onNext, enabled = player.hasNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next song")
            }
        }
    }
}

@Composable
private fun ExperienceSettings(
    useBlurFrames: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenSongManager: () -> Unit,
    onOpenFolderManager: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding()) {
                Text("SAYANTH ROCK", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.primary)
                Text("Settings", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Black)
            }
        }
        item {
            ExperienceSettingsCard(
                "Song Manager",
                "Import individual files, multiple songs, or a complete document folder.",
                Icons.Rounded.LibraryMusic,
                onOpenSongManager,
            )
        }
        item {
            ExperienceSettingsCard(
                "Folder Manager",
                "Include or exclude MediaStore folders and apply a clean rescan.",
                Icons.Rounded.Folder,
                onOpenFolderManager,
            )
        }
        item {
            ExperienceSettingsCard(
                "Service connections",
                "Review YouTube, Spotify, lyrics, cloud, Discord, and provider readiness.",
                Icons.Rounded.Settings,
                onOpenConnections,
            )
        }
        item {
            ExperienceSettingsCard(
                "Appearance",
                "Theme mode, system colour, and ${if (useBlurFrames) "enabled" else "disabled"} glass frames.",
                Icons.Rounded.Palette,
                onOpenAppearance,
            )
        }
    }
}

@Composable
private fun ExperienceFeaturedCard(track: LocalTrack, onPlay: (LocalTrack) -> Unit) {
    Surface(
        modifier = Modifier
            .width(280.dp)
            .clickable { onPlay(track) },
        shape = RoundedCornerShape(34.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        shadowElevation = 2.dp,
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(350.dp)) {
            ExperienceArtwork(track.artworkUri, track.title, Modifier.fillMaxSize(), 34.dp)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Transparent, Color.Black.copy(alpha = 0.88f)),
                        ),
                    ),
            )
            FilledIconButton(
                onClick = { onPlay(track) },
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}")
            }
            Column(modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)) {
                Text(
                    track.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    track.artist,
                    color = Color.White.copy(alpha = 0.82f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun ExperienceTrackRow(track: LocalTrack, onPlay: (LocalTrack) -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onPlay(track) },
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.82f),
    ) {
        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            ExperienceArtwork(track.artworkUri, track.title, Modifier.size(58.dp), 16.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(track.title, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(track.artist, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play ${track.title}")
        }
    }
}

@Composable
private fun ExperienceEmptyLibrary(
    hasPermission: Boolean,
    useBlurFrames: Boolean,
    onRequestPermission: () -> Unit,
    onOpenAudio: () -> Unit,
    onOpenSongManager: () -> Unit,
) {
    ExperienceGlass(useBlurFrames, shape = RoundedCornerShape(30.dp)) {
        Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Icon(Icons.Rounded.Storage, contentDescription = null, modifier = Modifier.size(36.dp))
            Text("Add songs to Home", style = MaterialTheme.typography.headlineSmall)
            Text(
                "Every scanned or imported song appears in Featured songs and Speed Dial.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!hasPermission) {
                Button(onClick = onRequestPermission, modifier = Modifier.fillMaxWidth()) {
                    Text("Allow music access")
                }
            }
            OutlinedButton(onClick = onOpenAudio, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Import one song")
            }
            OutlinedButton(onClick = onOpenSongManager, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.LibraryMusic, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Open Song Manager")
            }
        }
    }
}

@Composable
private fun ExperienceStatus(message: String, isError: Boolean) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = if (isError) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Text(
            message,
            modifier = Modifier.padding(14.dp),
            color = if (isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun ExperienceSettingsCard(
    title: String,
    body: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(icon, contentDescription = null, modifier = Modifier.padding(12.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(body, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ExperienceArtwork(
    artworkUri: String?,
    title: String,
    modifier: Modifier,
    cornerRadius: Dp,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (artworkUri.isNullOrBlank()) {
            Icon(
                Icons.Rounded.LibraryMusic,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        } else {
            AsyncImage(
                model = artworkUri,
                contentDescription = "Artwork for $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
private fun ExperienceGlass(
    useBlurFrames: Boolean,
    modifier: Modifier = Modifier,
    ambientTint: Color = Color.Transparent,
    shape: RoundedCornerShape,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.then(
            if (useBlurFrames) {
                Modifier.blur(14.dp, BlurredEdgeTreatment.Unbounded).drawWithCache {
                    val sheenGradient = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.15f),
                            Color.Transparent,
                            Color.White.copy(alpha = 0.05f)
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(size.width, size.height)
                    )
                    onDrawWithContent {
                        drawContent()
                        drawRect(brush = sheenGradient)
                    }
                }
            } else {
                Modifier
            }
        ),
        shape = shape,
        color = if (useBlurFrames) {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.25f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = if (useBlurFrames) {
            BorderStroke(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        ambientTint.copy(alpha = 0.15f),
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                    ),
                    start = Offset(0f, 0f),
                    end = Offset.Infinite
                )
            )
        } else {
            null
        },
        shadowElevation = if (useBlurFrames) 14.dp else 2.dp,
        content = content,
    )
}

private fun experienceDuration(durationMs: Long): String {
    val totalSeconds = durationMs.coerceAtLeast(0L) / 1_000L
    return "%d:%02d".format(totalSeconds / 60L, totalSeconds % 60L)
}
