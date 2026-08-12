package com.rockmusic.app.presentation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speaker
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.rockmusic.app.player.MediaSessionCommands
import com.rockmusic.app.player.PlayerQueueItem
import com.rockmusic.app.player.PlayerUiState
import com.rockmusic.app.player.SystemAudioRoute
import com.rockmusic.app.presentation.components.AudioLabPanel
import com.rockmusic.app.presentation.components.RockGlassCard
import com.rockmusic.app.presentation.components.RockGlassSlider
import com.rockmusic.app.presentation.components.RockGlassSurface
import com.rockmusic.app.presentation.components.RockMusicVisualizer
import com.rockmusic.app.presentation.components.SpatialAudioPanel
import java.util.Locale

private enum class PlayerPanel(val label: String) {
    QUEUE("Queue"),
    LYRICS("Lyrics"),
    OUTPUT("Output"),
}

@Composable
fun SystemMediaExperience(
    useBlurFrames: Boolean,
    requestedPlayerSurface: String?,
    onRequestedPlayerSurfaceConsumed: () -> Unit,
    onOpenAppearance: () -> Unit,
    onOpenConnections: () -> Unit,
    onOpenSongManager: () -> Unit,
    onOpenFolderManager: () -> Unit,
    mainViewModel: MainViewModel = hiltViewModel(),
    controlsViewModel: SystemMediaViewModel = hiltViewModel(),
) {
    val playerState = mainViewModel.playerState.collectAsStateWithLifecycle()
    val lyricsState = controlsViewModel.lyricsState.collectAsStateWithLifecycle()
    val routesState = controlsViewModel.routeState.collectAsStateWithLifecycle()
    val expandedState = rememberSaveable { mutableStateOf(false) }
    val panelState = rememberSaveable { mutableStateOf(PlayerPanel.QUEUE) }
    var showAudioLab by remember { mutableStateOf(false) }
    var showSpatialAudio by remember { mutableStateOf(false) }

    LaunchedEffect(requestedPlayerSurface, playerState.value.hasMedia) {
        if (requestedPlayerSurface == MediaSessionCommands.SURFACE_LYRICS && playerState.value.hasMedia) {
            expandedState.value = true
            panelState.value = PlayerPanel.LYRICS
            controlsViewModel.loadLyrics(playerState.value.mediaUri)
            onRequestedPlayerSurfaceConsumed()
        }
    }

    Box(Modifier.fillMaxSize()) {
        RockMusicExperience(
            useBlurFrames = useBlurFrames,
            onOpenAppearance = onOpenAppearance,
            onOpenConnections = onOpenConnections,
            onOpenSongManager = onOpenSongManager,
            onOpenFolderManager = onOpenFolderManager,
            viewModel = mainViewModel,
        )

        if (playerState.value.hasMedia && !expandedState.value) {
            MediaPill(
                player = playerState.value,
                onOpen = { expandedState.value = true },
                onToggle = mainViewModel::togglePlayPause,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 8.dp),
            )
        }

        if (expandedState.value && playerState.value.hasMedia) {
            ExpandedSystemPlayer(
                player = playerState.value,
                useBlurFrames = useBlurFrames,
                selectedPanel = panelState.value,
                lyrics = lyricsState.value,
                routes = routesState.value,
                onClose = { expandedState.value = false },
                onOpenAudioLab = { showAudioLab = true },
                onOpenSpatial = { showSpatialAudio = true },
                onPanel = { selected ->
                    panelState.value = selected
                    when (selected) {
                        PlayerPanel.QUEUE -> Unit
                        PlayerPanel.LYRICS -> controlsViewModel.loadLyrics(playerState.value.mediaUri)
                        PlayerPanel.OUTPUT -> controlsViewModel.refreshAudioRoutes()
                    }
                },
                onFavourite = controlsViewModel::toggleFavourite,
                onPrevious = mainViewModel::skipPrevious,
                onToggle = mainViewModel::togglePlayPause,
                onNext = mainViewModel::skipNext,
                onSeek = mainViewModel::seekTo,
                onVolume = controlsViewModel::setVolume,
                onQueueItem = controlsViewModel::playQueueIndex,
                onRoute = controlsViewModel::selectAudioRoute,
            )
        }

        AnimatedVisibility(
            visible = showAudioLab,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            AudioLabPanel(
                useBlurFrames = useBlurFrames,
                onClose = { showAudioLab = false }
            )
        }

        AnimatedVisibility(
            visible = showSpatialAudio,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            SpatialAudioPanel(
                useBlurFrames = useBlurFrames,
                onClose = { showSpatialAudio = false }
            )
        }
    }
}

@Composable
private fun MediaPill(
    player: PlayerUiState,
    onOpen: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .width(220.dp)
            .height(60.dp)
            .clickable(onClick = onOpen),
        shape = RoundedCornerShape(32.dp),
        color = Color(0xFF12141A).copy(alpha = 0.94f),
        shadowElevation = 10.dp,
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Artwork(player.artworkUri, player.title.orEmpty(), Modifier.size(44.dp), 15)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    player.title.orEmpty(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    player.artist.orEmpty(),
                    color = Color.White.copy(alpha = 0.68f),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onToggle, enabled = !player.isPreparing) {
                if (player.isPreparing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = Color.White,
                    )
                } else {
                    Icon(
                        if (player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (player.isPlaying) "Pause" else "Play",
                        tint = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandedSystemPlayer(
    player: PlayerUiState,
    useBlurFrames: Boolean,
    selectedPanel: PlayerPanel,
    lyrics: LyricsUiState,
    routes: AudioRouteUiState,
    onClose: () -> Unit,
    onOpenAudioLab: () -> Unit,
    onOpenSpatial: () -> Unit,
    onPanel: (PlayerPanel) -> Unit,
    onFavourite: () -> Unit,
    onPrevious: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    onVolume: (Float) -> Unit,
    onQueueItem: (Int) -> Unit,
    onRoute: (Int) -> Unit,
) {
    val draggedPositionState = rememberSaveable(player.mediaUri) { mutableStateOf<Float?>(null) }
    val draggedVolumeState = rememberSaveable { mutableStateOf<Float?>(null) }

    val scaleFactor by animateFloatAsState(
        targetValue = 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "ArtworkScale"
    )

    BackHandler(onBack = onClose)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(0xFFFF3347).copy(alpha = 0.22f),
                        Color(0xFF090A0D),
                        Color(0xFF090A0D),
                    ),
                ),
            )
            .statusBarsPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            PlayerHeader(
                onOutput = { onPanel(PlayerPanel.OUTPUT) },
                onClose = onClose,
                onOpenAudioLab = onOpenAudioLab,
                onOpenSpatial = onOpenSpatial
            )
        }
        item {
            RockGlassSurface(
                useBlurFrames = useBlurFrames,
                shape = RoundedCornerShape(34.dp),
                shadowElevation = 12.dp,
                alpha = 0.12f,
                tintColor = Color(0xFFFF3347)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(modifier = Modifier.fillMaxWidth().height(320.dp)) {
                        Artwork(
                            player.artworkUri,
                            player.title.orEmpty(),
                            Modifier.fillMaxSize(),
                            28,
                        )
                        RockMusicVisualizer(
                            modifier = Modifier.fillMaxSize(),
                            isPlaying = player.isPlaying
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        player.title.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        player.artist.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.6f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(14.dp))
                    val positionValue = draggedPositionState.value
                        ?: player.positionMs.coerceAtMost(player.durationMs).toFloat()
                    RockGlassSlider(
                        value = positionValue,
                        onValueChange = { draggedPositionState.value = it },
                        onValueChangeFinished = {
                            draggedPositionState.value?.let { onSeek(it.toLong()) }
                            draggedPositionState.value = null
                        },
                        valueRange = 0f..player.durationMs.coerceAtLeast(1L).toFloat(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(Modifier.fillMaxWidth()) {
                        Text(duration(positionValue.toLong()), color = Color.White.copy(alpha = 0.6f))
                        Spacer(Modifier.weight(1f))
                        Text(duration(player.durationMs), color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(Modifier.height(10.dp))
                    PlaybackButtons(
                        player = player,
                        onFavourite = onFavourite,
                        onPrevious = onPrevious,
                        onToggle = onToggle,
                        onNext = onNext,
                        onLyrics = { onPanel(PlayerPanel.LYRICS) },
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.VolumeDown, contentDescription = null, tint = Color.White)
                        val volumeValue = draggedVolumeState.value ?: player.volume
                        RockGlassSlider(
                            value = volumeValue,
                            onValueChange = { draggedVolumeState.value = it },
                            onValueChangeFinished = {
                                draggedVolumeState.value?.let(onVolume)
                                draggedVolumeState.value = null
                            },
                            valueRange = 0f..1f,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp)
                                .semantics { contentDescription = "Playback volume" },
                        )
                        Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = Color.White)
                    }
                }
            }
        }
        item {
            PanelSelector(selected = selectedPanel, onPanel = onPanel)
        }
        item {
            when (selectedPanel) {
                PlayerPanel.QUEUE -> QueuePanel(player.queue, player.currentQueueIndex, onQueueItem, useBlurFrames)
                PlayerPanel.LYRICS -> LyricsPanel(lyrics, useBlurFrames)
                PlayerPanel.OUTPUT -> OutputPanel(routes, onRoute, useBlurFrames)
            }
        }
    }
}

@Composable
private fun PlayerHeader(
    onOutput: () -> Unit,
    onClose: () -> Unit,
    onOpenAudioLab: () -> Unit,
    onOpenSpatial: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("SAYANTH ROCK", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFF3347))
            Text("Media Player", style = MaterialTheme.typography.headlineSmall, color = Color.White)
        }
        IconButton(onClick = onOpenSpatial) {
            Icon(Icons.Rounded.Headphones, contentDescription = "Spatial audio & head tracking", tint = Color(0xFFFF3347))
        }
        IconButton(onClick = onOpenAudioLab) {
            Icon(Icons.Rounded.Equalizer, contentDescription = "Audio effects laboratory", tint = Color(0xFFFF3347))
        }
        IconButton(onClick = onOutput) {
            Icon(Icons.Rounded.Speaker, contentDescription = "Choose audio output", tint = Color.White)
        }
        IconButton(onClick = onClose) {
            Icon(Icons.Rounded.Close, contentDescription = "Close media player", tint = Color.White)
        }
    }
}

@Composable
private fun PlaybackButtons(
    player: PlayerUiState,
    onFavourite: () -> Unit,
    onPrevious: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onLyrics: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onFavourite) {
            Icon(
                if (player.isFavourite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = if (player.isFavourite) {
                    "Remove from favourites"
                } else {
                    "Add to favourites"
                },
                tint = Color(0xFFFF3347)
            )
        }
        IconButton(onClick = onPrevious, enabled = player.hasPrevious) {
            Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous song", tint = Color.White)
        }
        FilledIconButton(
            onClick = onToggle,
            enabled = !player.isPreparing,
            modifier = Modifier.size(70.dp),
        ) {
            if (player.isPreparing) {
                CircularProgressIndicator(Modifier.size(30.dp), strokeWidth = 3.dp, color = Color(0xFFFF3347))
            } else {
                Icon(
                    if (player.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (player.isPlaying) { "Pause" } else { "Play" },
                    modifier = Modifier.size(36.dp),
                    tint = Color.White
                )
            }
        }
        IconButton(onClick = onNext, enabled = player.hasNext) {
            Icon(Icons.Rounded.SkipNext, contentDescription = "Next song", tint = Color.White)
        }
        IconButton(onClick = onLyrics) {
            Icon(Icons.Rounded.Subtitles, contentDescription = "Open lyrics", tint = Color.White)
        }
    }
}

@Composable
private fun PanelSelector(selected: PlayerPanel, onPanel: (PlayerPanel) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(PlayerPanel.entries, key = PlayerPanel::name) { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onPanel(option) },
                label = { Text(option.label, color = Color.White) },
                leadingIcon = {
                    Icon(
                        when (option) {
                            PlayerPanel.QUEUE -> Icons.Rounded.QueueMusic
                            PlayerPanel.LYRICS -> Icons.Rounded.Subtitles
                            PlayerPanel.OUTPUT -> Icons.Rounded.Speaker
                        },
                        contentDescription = null,
                        tint = Color(0xFFFF3347)
                    )
                },
            )
        }
    }
}

@Composable
private fun QueuePanel(
    queue: List<PlayerQueueItem>,
    currentIndex: Int,
    onQueueItem: (Int) -> Unit,
    useBlurFrames: Boolean
) {
    PanelSurface("Up next", useBlurFrames) {
        if (queue.isEmpty()) {
            Text("The current queue is empty.", color = Color.White.copy(alpha = 0.6f))
        } else {
            queue.forEachIndexed { index, item ->
                RockGlassCard(
                    useBlurFrames = useBlurFrames,
                    onClick = { onQueueItem(index) },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Artwork(item.artworkUri, item.title, Modifier.size(48.dp), 14)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                item.title,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                item.artist,
                                color = Color.White.copy(alpha = 0.6f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        if (index == currentIndex) {
                            Icon(Icons.Rounded.GraphicEq, contentDescription = "Currently playing", tint = Color(0xFFFF3347))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LyricsPanel(state: LyricsUiState, useBlurFrames: Boolean) {
    PanelSurface("Local lyrics", useBlurFrames) {
        when {
            state.isLoading -> Row(verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Color(0xFFFF3347))
                Spacer(Modifier.width(10.dp))
                Text("Looking for lyrics...", color = Color.White)
            }
            state.error != null -> Text(state.error, color = Color(0xFFFF3347))
            state.lyrics != null -> Text(state.lyrics, color = Color.White)
            else -> Text(
                state.message ?: "Place a .lrc or .txt file beside the song file.",
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
private fun OutputPanel(state: AudioRouteUiState, onRoute: (Int) -> Unit, useBlurFrames: Boolean) {
    PanelSurface("Audio output", useBlurFrames) {
        state.message?.let { Text(it, color = Color(0xFFFF3347)) }
        state.error?.let { Text(it, color = Color(0xFFFF3347)) }
        if (state.routes.isEmpty() && state.error == null) {
            Text("No selectable audio devices found.", color = Color.White.copy(alpha = 0.6f))
        }
        state.routes.forEach { route -> RouteRow(route, onRoute, useBlurFrames) }
    }
}

@Composable
private fun RouteRow(route: SystemAudioRoute, onRoute: (Int) -> Unit, useBlurFrames: Boolean) {
    RockGlassCard(
        useBlurFrames = useBlurFrames,
        onClick = if (route.isEnabled) { { onRoute(route.index) } } else null,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Speaker, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(route.name, fontWeight = FontWeight.Bold, color = Color.White)
                route.description?.takeIf(String::isNotBlank)?.let {
                    Text(it, color = Color.White.copy(alpha = 0.6f))
                }
            }
            if (route.isSelected) Text("Active", color = Color(0xFFFF3347))
        }
    }
}

@Composable
private fun PanelSurface(title: String, useBlurFrames: Boolean, content: @Composable () -> Unit) {
    RockGlassSurface(
        useBlurFrames = useBlurFrames,
        shape = RoundedCornerShape(26.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            content()
        }
    }
}

@Composable
private fun Artwork(uri: String?, title: String, modifier: Modifier, radius: Int) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(radius.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFFF3347).copy(alpha = 0.2f),
                        Color.Transparent,
                    ),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (uri.isNullOrBlank()) {
            Icon(Icons.Rounded.LibraryMusic, contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.White.copy(alpha = 0.3f))
        } else {
            AsyncImage(
                model = uri,
                contentDescription = "Artwork for $title",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

private fun duration(valueMs: Long): String {
    val seconds = valueMs.coerceAtLeast(0L) / 1_000L
    return if (seconds >= 3_600L) {
        String.format(
            Locale.ROOT,
            "%d:%02d:%02d",
            seconds / 3_600L,
            (seconds % 3_600L) / 60L,
            seconds % 60L,
        )
    } else {
        String.format(Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L)
    }
}
