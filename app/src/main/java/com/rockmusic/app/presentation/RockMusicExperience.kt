package com.rockmusic.app.presentation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.rockmusic.app.domain.model.LocalTrack
import com.rockmusic.app.player.PlayerUiState
import com.rockmusic.app.presentation.components.RockGlassCard
import com.rockmusic.app.presentation.components.RockGlassChip
import com.rockmusic.app.presentation.components.RockGlassSurface
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private enum class SayanthDestination(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Rounded.Home),
    LIBRARY("Library", Icons.Rounded.LibraryMusic),
    SEARCH("Search", Icons.Rounded.Search),
    SETTINGS("Settings", Icons.Rounded.Settings),
}

@Composable
fun RockMusicExperience(
    useBlurFrames: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenSongManager: () -> Unit,
    onOpenFolderManager: () -> Unit,
    viewModel: MainViewModel,
) {
    val library by viewModel.libraryState.collectAsStateWithLifecycle()
    val player by viewModel.playerState.collectAsStateWithLifecycle()
    var destination by remember { mutableStateOf(SayanthDestination.HOME) }
    var showNowPlaying by remember { mutableStateOf(false) }

    // Lazy list states to support responsive/collapsing tab design
    val homeListState = rememberLazyListState()
    val libraryListState = rememberLazyListState()
    val searchListState = rememberLazyListState()

    val currentListState = when (destination) {
        SayanthDestination.HOME -> homeListState
        SayanthDestination.LIBRARY -> libraryListState
        SayanthDestination.SEARCH -> searchListState
        SayanthDestination.SETTINGS -> null
    }

    // Dynamic collapsing tab height on scroll
    val isScrolling = currentListState?.isScrollInProgress == true
    val tabHeight by animateDpAsState(
        targetValue = if (isScrolling) 64.dp else 80.dp,
        label = "TabHeight"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFF3347).copy(alpha = 0.08f), // fixed rock crimson glow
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
                    ExperienceMiniPlayer(
                        player = player,
                        useBlurFrames = useBlurFrames,
                        onOpen = { showNowPlaying = true },
                        onToggle = viewModel::togglePlayPause,
                        onNext = viewModel::skipNext,
                    )
                    RockGlassNavigation(
                        selected = destination,
                        useBlurFrames = useBlurFrames,
                        tabHeight = tabHeight,
                        onSelect = { destination = it },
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
                    SayanthDestination.HOME -> RedesignedHome(
                        state = library,
                        listState = homeListState,
                        useBlurFrames = useBlurFrames,
                        onLoad = viewModel::loadLocalMusic,
                        onPlay = viewModel::play,
                        onPlayAll = viewModel::playAll,
                        onOpenSongManager = onOpenSongManager,
                        onOpenFolderManager = onOpenFolderManager,
                        onOpenConnections = onOpenConnections,
                        onOpenAppearance = onOpenAppearance,
                    )

                    SayanthDestination.LIBRARY -> RedesignedLibrary(
                        tracks = library.tracks,
                        listState = libraryListState,
                        isImporting = library.isImporting,
                        onPlay = viewModel::play,
                        onPlayAll = viewModel::playAll,
                        onOpenSongManager = onOpenSongManager,
                    )

                    SayanthDestination.SEARCH -> RedesignedSearch(
                        tracks = library.tracks,
                        listState = searchListState,
                        onPlay = viewModel::play,
                    )

                    SayanthDestination.SETTINGS -> RedesignedSettings(
                        useBlurFrames = useBlurFrames,
                        onOpenAppearance = onOpenAppearance,
                        onOpenConnections = onOpenConnections,
                        onOpenSongManager = onOpenSongManager,
                        onOpenFolderManager = onOpenFolderManager,
                    )
                }
            }
        }
    }
}

@Composable
private fun RockGlassNavigation(
    selected: SayanthDestination,
    useBlurFrames: Boolean,
    tabHeight: androidx.compose.ui.unit.Dp,
    onSelect: (SayanthDestination) -> Unit,
) {
    RockGlassSurface(
        useBlurFrames = useBlurFrames,
        shape = RoundedCornerShape(30.dp),
        shadowElevation = 14.dp,
    ) {
        NavigationBar(
            containerColor = Color.Transparent,
            modifier = Modifier.height(tabHeight)
        ) {
            SayanthDestination.entries.forEach { dest ->
                NavigationBarItem(
                    selected = selected == dest,
                    onClick = { onSelect(dest) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFFFF3347),
                        unselectedIconColor = Color.White.copy(alpha = 0.5f),
                        selectedTextColor = Color(0xFFFF3347),
                        unselectedTextColor = Color.White.copy(alpha = 0.5f),
                        indicatorColor = Color.White.copy(alpha = 0.1f)
                    ),
                    icon = {
                        Icon(
                            dest.icon,
                            contentDescription = dest.label,
                            modifier = Modifier.size(22.dp)
                        )
                    },
                    label = {
                        Text(
                            dest.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (selected == dest) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun RedesignedHome(
    state: LocalLibraryState,
    listState: LazyListState,
    useBlurFrames: Boolean,
    onLoad: () -> Unit,
    onPlay: (LocalTrack) -> Unit,
    onPlayAll: (List<LocalTrack>) -> Unit,
    onOpenSongManager: () -> Unit,
    onOpenFolderManager: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenAppearance: () -> Unit,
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

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        if (granted) onLoad()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && state.tracks.isEmpty() && !state.isLoading) onLoad()
    }

    val featuredTracks = remember(state.tracks) {
        UnifiedHomeLibrary.featuredTracks(state.tracks)
    }
    val speedDialRows = remember(state.tracks) {
        UnifiedHomeLibrary.speedDialRows(state.tracks)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "SAYANTH ROCK",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF3347)
                    )
                    Text(
                        "ROCK MUSIC",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                    )
                }
                IconButton(onClick = onOpenFolderManager) {
                    Icon(Icons.Rounded.Folder, contentDescription = "Folder Manager", tint = Color.White)
                }
                IconButton(onClick = onOpenSongManager) {
                    Icon(Icons.Rounded.LibraryMusic, contentDescription = "Song Manager", tint = Color.White)
                }
                IconButton(onClick = onOpenAppearance) {
                    Icon(Icons.Rounded.Palette, contentDescription = "Appearance", tint = Color.White)
                }
            }
        }

        if (state.isLoading) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFFFF3347))
                }
            }
        } else if (state.tracks.isEmpty()) {
            item {
                RockGlassCard(
                    useBlurFrames = useBlurFrames,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.Storage, contentDescription = null, tint = Color(0xFFFF3347), modifier = Modifier.size(36.dp))
                        Text("Welcome to ROCK MUSIC", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(
                            "Enjoy a fully accelerated 2026 Liquid Glass sound engine. Give file permission or load directories to start playing.",
                            color = Color.White.copy(alpha = 0.7f)
                        )
                        if (!hasPermission) {
                            Button(onClick = { permissionLauncher.launch(permission) }) {
                                Text("Grant Permission")
                            }
                        }
                    }
                }
            }
        } else {
            item {
                Text(
                    "Featured tracks",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    items(featuredTracks, key = LocalTrack::mediaUri) { track ->
                        FeaturedGlassCard(track, onPlay, useBlurFrames)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "All local tracks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { onPlayAll(state.tracks) }) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color(0xFFFF3347))
                        Text("Play All", color = Color(0xFFFF3347))
                    }
                }
            }

            speedDialRows.forEachIndexed { index, rowTracks ->
                item(key = "row-$index") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowTracks.forEach { track ->
                            HomeSpeedCard(
                                track = track,
                                onPlay = onPlay,
                                useBlurFrames = useBlurFrames,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(3 - rowTracks.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedGlassCard(
    track: LocalTrack,
    onPlay: (LocalTrack) -> Unit,
    useBlurFrames: Boolean,
) {
    RockGlassCard(
        useBlurFrames = useBlurFrames,
        onClick = { onPlay(track) },
        modifier = Modifier
            .width(260.dp)
            .height(320.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (track.artworkUri.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFFFF3347).copy(alpha = 0.2f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.LibraryMusic, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.3f))
                }
            } else {
                AsyncImage(
                    model = track.artworkUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Text(
                    track.title,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    track.artist,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun HomeSpeedCard(
    track: LocalTrack,
    onPlay: (LocalTrack) -> Unit,
    useBlurFrames: Boolean,
    modifier: Modifier = Modifier,
) {
    RockGlassCard(
        useBlurFrames = useBlurFrames,
        onClick = { onPlay(track) },
        modifier = modifier
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                if (!track.artworkUri.isNullOrBlank()) {
                    AsyncImage(
                        model = track.artworkUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.2f))
                    }
                }
            }
            Column(Modifier.padding(10.dp)) {
                Text(
                    track.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                Text(
                    track.artist,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun RedesignedLibrary(
    tracks: List<LocalTrack>,
    listState: LazyListState,
    isImporting: Boolean,
    onPlay: (LocalTrack) -> Unit,
    onPlayAll: (List<LocalTrack>) -> Unit,
    onOpenSongManager: () -> Unit,
) {
    LazyColumn(
        state = listState,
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
                    Text(
                        "Your Library",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Black,
                    )
                    Text(
                        "${tracks.size} tracks imported",
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
                OutlinedButton(onClick = onOpenSongManager, enabled = !isImporting) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = Color(0xFFFF3347))
                    Spacer(Modifier.width(6.dp))
                    Text("Import", color = Color.White)
                }
            }
        }

        if (tracks.isEmpty()) {
            item {
                Text(
                    "No tracks imported yet. Import songs using the Song Manager to get started.",
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 40.dp)
                )
            }
        } else {
            items(tracks, key = LocalTrack::mediaUri) { track ->
                LibraryTrackRow(track, onPlay)
            }
        }
    }
}

@Composable
private fun LibraryTrackRow(track: LocalTrack, onPlay: (LocalTrack) -> Unit) {
    RockGlassCard(
        onClick = { onPlay(track) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
            ) {
                if (!track.artworkUri.isNullOrBlank()) {
                    AsyncImage(
                        model = track.artworkUri,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.2f))
                    }
                }
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    track.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    track.artist,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = Color(0xFFFF3347))
        }
    }
}

@Composable
private fun RedesignedSearch(
    tracks: List<LocalTrack>,
    listState: LazyListState,
    onPlay: (LocalTrack) -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<LocalTrack>>(emptyList()) }

    LaunchedEffect(tracks, query) {
        if (query.isBlank()) {
            results = emptyList()
        } else {
            delay(200)
            results = withContext(Dispatchers.Default) {
                tracks.filter {
                    it.title.contains(query, true) ||
                        it.artist.contains(query, true) ||
                        it.album.contains(query, true)
                }
            }
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding()) {
                Text(
                    "Search",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    "Find local files instantly",
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Songs, artists, or albums", color = Color.White.copy(alpha = 0.4f)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = Color.White)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (query.isEmpty()) {
            item {
                Text(
                    "Enter song title or artist name to filter your library instantly.",
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 20.dp)
                )
            }
        } else if (results.isEmpty()) {
            item {
                Text(
                    "No results found for “$query”",
                    color = Color.White.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 20.dp)
                )
            }
        } else {
            items(results, key = { it.mediaUri }) { track ->
                LibraryTrackRow(track, onPlay)
            }
        }
    }
}

@Composable
private fun RedesignedSettings(
    useBlurFrames: Boolean,
    onOpenAppearance: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenSongManager: () -> Unit,
    onOpenFolderManager: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(Modifier.statusBarsPadding()) {
                Text(
                    "Settings",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Black,
                )
                Text(
                    "Control design and files",
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        item {
            SettingsGlassCard(
                title = "Appearance Settings",
                description = "Choose dynamic theme colors, AMOLED dark fallback, and Liquid Glass blurs.",
                icon = Icons.Rounded.Palette,
                onClick = onOpenAppearance,
                useBlurFrames = useBlurFrames
            )
        }

        item {
            SettingsGlassCard(
                title = "Connections Manager",
                description = "Spotify OAuth integration, YouTube deep links, and listening room services.",
                icon = Icons.Rounded.Settings,
                onClick = onOpenConnections,
                useBlurFrames = useBlurFrames
            )
        }

        item {
            SettingsGlassCard(
                title = "Song Manager",
                description = "Directly scan, locate, and import downloaded MP3 or FLAC files.",
                icon = Icons.Rounded.LibraryMusic,
                onClick = onOpenSongManager,
                useBlurFrames = useBlurFrames
            )
        }

        item {
            SettingsGlassCard(
                title = "Folder Manager",
                description = "Configure search directory pathways for deep scans.",
                icon = Icons.Rounded.Folder,
                onClick = onOpenFolderManager,
                useBlurFrames = useBlurFrames
            )
        }
    }
}

@Composable
private fun SettingsGlassCard(
    title: String,
    description: String,
    icon: ImageVector,
    onClick: () -> Unit,
    useBlurFrames: Boolean,
) {
    RockGlassCard(
        useBlurFrames = useBlurFrames,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF3347).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color(0xFFFF3347), modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    description,
                    color = Color.White.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun ExperienceMiniPlayer(
    player: PlayerUiState,
    useBlurFrames: Boolean,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
) {
    if (!player.hasMedia && player.errorMessage == null) return
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        player.errorMessage?.let {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Text(it, modifier = Modifier.padding(14.dp), color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
        if (player.hasMedia) {
            RockGlassCard(
                useBlurFrames = useBlurFrames,
                onClick = onOpen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                    ) {
                        if (!player.artworkUri.isNullOrBlank()) {
                            AsyncImage(
                                model = player.artworkUri,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.LibraryMusic, contentDescription = null, tint = Color.White.copy(alpha = 0.2f))
                            }
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            player.title.orEmpty(),
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            player.artist.orEmpty(),
                            color = Color.White.copy(alpha = 0.6f),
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
                                color = Color(0xFFFF3347)
                            )
                        } else {
                            Icon(
                                if (player.isPlaying) Icons.Rounded.Close else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or pause",
                                tint = Color.White
                            )
                        }
                    }
                    IconButton(onClick = onNext, enabled = player.hasNext) {
                        Icon(Icons.Rounded.SkipNext, contentDescription = "Next song", tint = Color.White)
                    }
                }
            }
        }
    }
}
