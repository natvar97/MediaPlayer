package com.indialone.mediaplayer.mediaplayer

import android.content.ComponentName
import android.content.res.Configuration
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.annotation.OptIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.VideoSize
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.media3.ui.compose.PlayerSurface
import coil.compose.AsyncImage
import com.google.common.util.concurrent.MoreExecutors
import com.indialone.mediaplayer.common.utils.applyTrackOverride
import com.indialone.mediaplayer.common.utils.clearAllOverrides
import com.indialone.mediaplayer.common.utils.disableSubtitles
import com.indialone.mediaplayer.common.utils.getTracks
import com.indialone.mediaplayer.medialist.utils.TrackSelectionDialog
import com.indialone.mediaplayer.medialist.viewmodels.MediaLibraryViewModel
import com.indialone.mediaplayer.mediaplayer.playback.PlaybackService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

const val TAG_VIDEO_PLAYER = "VideoPlayer"
@OptIn(UnstableApi::class)
@Composable
fun VideoPlayerScreen(viewModel: MediaLibraryViewModel, modifier: Modifier = Modifier) {
    val currentMediaItem = viewModel.currentMediaItem
    val currentUri = currentMediaItem?.contentUri ?: Uri.EMPTY
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val activity = context as? ComponentActivity

    var videoAspectRatio by remember { mutableFloatStateOf(16f / 9f) }
    var isControlsVisible by remember { mutableStateOf(true) }
    var isLandscape by remember { mutableStateOf(configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) }

    val trackSelector = remember {
        DefaultTrackSelector(context).apply {
            setParameters(buildUponParameters().setPreferredAudioLanguage(null))
        }
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .build()
    }

    val playerViewModel: VideoPlayerViewModel = viewModel {
        VideoPlayerViewModel(SavedStateHandle(), exoPlayer)
    }
    val playerState by playerViewModel.playerState.collectAsState()

    var showAudioDialog by remember { mutableStateOf(false) }
    var showSubtitleDialog by remember { mutableStateOf(false) }

    if (showAudioDialog) {
        val audioTracks = remember { exoPlayer.getTracks(C.TRACK_TYPE_AUDIO) }
        Log.d(TAG_VIDEO_PLAYER, "Audio Tracks" + audioTracks.toTypedArray().contentToString())
        TrackSelectionDialog(
            title = "Audio Tracks",
            tracks = audioTracks,
            onDismiss = { showAudioDialog = false },
            onSelect = { trackItem ->
                if (trackItem != null) {
                    // find the TrackGroup object for the selected item
                    exoPlayer.applyTrackOverride(trackSelector, trackItem)
                } else {
                    // no audio "off" case usually not applicable for audio; optionally re-enable default behavior
                    trackSelector.clearAllOverrides()
                }
            }
        )
    }

    if (showSubtitleDialog) {
        val textTracks = remember { exoPlayer.getTracks(C.TRACK_TYPE_TEXT) }
        Log.d(TAG_VIDEO_PLAYER,  "Subtitle Tracks" + textTracks.toTypedArray().contentToString())
        TrackSelectionDialog(
            title = "Subtitles",
            tracks = textTracks,
            onDismiss = { showSubtitleDialog = false },
            onSelect = { trackItem ->
                if (trackItem != null) {
                    exoPlayer.applyTrackOverride(trackSelector, trackItem)
                } else {
                    // User selected "Off" -> disable the text renderer
                    exoPlayer.disableSubtitles(trackSelector)
                }
            }
        )
    }

    // Handle configuration changes
    LaunchedEffect(configuration.orientation) {
        isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

        // Handle immersive mode for landscape
        activity?.let {
            val window = activity.window
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)

            if (isLandscape) {
                // Enter immersive mode in landscape
                windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
                windowInsetsController.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                // Exit immersive mode in portrait
                windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }

        // Auto-hide controls in landscape after delay
        if (isLandscape) {
            delay(3000) // Hide controls after 3 seconds in landscape
            isControlsVisible = false
        } else {
            isControlsVisible = true
        }
    }

    // Handle video size changes
    DisposableEffect(currentUri) {
        val listener = object : Player.Listener {
            override fun onVideoSizeChanged(videoSize: VideoSize) {
                super.onVideoSizeChanged(videoSize)
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspectRatio = videoSize.width.toFloat() / videoSize.height.toFloat()
                }
            }
        }
        exoPlayer.addListener(listener)

        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Prepare media items
    LaunchedEffect(viewModel.videoList) {
        val mediaItems = viewModel.videoList.value.map {
            MediaItem.fromUri(it.contentUri ?: Uri.EMPTY)
        }
        if (mediaItems.isNotEmpty()) {
            playerViewModel.prepareAndPlay(mediaItems, viewModel.currentPositionOfMedia)
        }
    }

    // Cleanup on dispose
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.pause()
            // Restore system bars when leaving
            activity?.let { act ->
                val window = act.window
                val windowInsetsController =
                    WindowCompat.getInsetsController(window, window.decorView)
                windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    LaunchedEffect(Unit) {
        exoPlayer.playWhenReady = true
    }

    // Auto-hide controls in landscape
    LaunchedEffect(isControlsVisible, isLandscape) {
        if (isControlsVisible && isLandscape) {
            delay(3000)
            isControlsVisible = false
        }
    }

    DisposableEffect(exoPlayer, activity) {
        val window = activity?.window
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED)
                    window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }

            override fun onCues(cueGroup: CueGroup) {
                for (cue in cueGroup.cues) {
                    if (cue.bitmap != null) {

                    } else {

                    }
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                // Toggle controls visibility on tap
                isControlsVisible = !isControlsVisible

                // Auto-hide controls after 3 seconds if in landscape
                if (isLandscape && isControlsVisible) {
                    // This will be handled by LaunchedEffect below
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Video Surface - different layouts for portrait and landscape
        if (isLandscape) {
            // Full screen in landscape with proper scaling
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                PlayerSurface(
                    player = exoPlayer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(videoAspectRatio, matchHeightConstraintsFirst = true)
                )
            }
        } else {
            // Maintain aspect ratio in portrait
            PlayerSurface(
                player = exoPlayer,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(videoAspectRatio)
            )
        }

        SubtitleOverlay(
            exoPlayer = exoPlayer,
            modifier = Modifier.fillMaxSize()
        )

        // Player Controls with visibility animation
        if (isControlsVisible) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom
            ) {
                VideoPlayerControls(
                    playerState = playerState,
                    onPlayPauseClick = playerViewModel::onPlayPauseClick,
                    onNextClick = playerViewModel::onNextClick,
                    onPreviousClick = playerViewModel::onPreviousClick,
                    onRepeatClick = playerViewModel::onRepeatClick,
                    onShuffleClick = playerViewModel::onShuffleClick,
                    onOpenAudio = {
                        showAudioDialog = true
                    },
                    onOpenSubtitles = {
                        showSubtitleDialog = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    player = exoPlayer
                )
            }
        }
    }
}

@Composable
fun SubtitleOverlay(exoPlayer: Player, modifier: Modifier = Modifier) {
    // 1. State to hold the current list of subtitles
    var cues by remember { mutableStateOf(emptyList<Cue>()) }

    // 2. Listen to ExoPlayer Cue events
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onCues(cueGroup: CueGroup) {
                cues = cueGroup.cues
            }
        }
        exoPlayer.addListener(listener)
        onDispose { exoPlayer.removeListener(listener) }
    }

    // 3. Render the Cues
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(bottom = 24.dp), // Lift up slightly from bottom
        contentAlignment = Alignment.BottomCenter
    ) {
        cues.forEach { cue ->
            if (cue.bitmap != null) {
                // --- CASE A: VobSub / PGS (Images) ---
                Image(
                    bitmap = cue.bitmap!!.asImageBitmap(),
                    contentDescription = "Subtitle",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        // VobSub images can be large, you might want to constrain width
                        .fillMaxWidth(0.8f)
                )
            } else if (cue.text != null) {
                // --- CASE B: SRT / WebVTT (Text) ---
                Text(
                    text = cue.text.toString(),
                    color = Color.White,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
fun MediaPlayerScreen(viewModel: MediaLibraryViewModel, modifier: Modifier = Modifier) {
    var mediaController by remember { mutableStateOf<MediaController?>(null) }
    var player by remember { mutableStateOf<Player?>(null) }

    val currentMediaItem = viewModel.currentMediaItem
    val currentUri = currentMediaItem?.contentUri ?: Uri.EMPTY
    val context = LocalContext.current

    DisposableEffect(currentUri) {
        val sessionToken =
            SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val controllerFuture = MediaController.Builder(context, sessionToken).buildAsync()

        controllerFuture.addListener({
            mediaController = controllerFuture.get()
            player = mediaController

            val mediaItems = if (viewModel.isFromPlaylist) {
                viewModel.playlistMediaItems
            } else {
                viewModel.audioList.value
            }

            mediaController?.setMediaItems(mediaItems.map {
                MediaItem.fromUri(
                    it.contentUri ?: Uri.EMPTY
                )
            })
            mediaController?.seekToDefaultPosition(viewModel.currentPositionOfMedia)
            mediaController?.prepare()
            mediaController?.play()
        }, MoreExecutors.directExecutor())
        onDispose {
            mediaController?.release()
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // UI for Audio Player
        Spacer(modifier = Modifier.weight(1f)) // Push controls to the bottom or center
        AudioPlayerControls(
            player = player,
            viewModel,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun AudioPlayerControls(
    player: Player?,
    viewModel: MediaLibraryViewModel,
    modifier: Modifier = Modifier
) {
    if (player == null) return

    val context = LocalContext.current
    val currentPositionOfMedia by rememberPlayerMediaItemChanged(player)
    var mediaItem by remember { mutableStateOf(viewModel.getCurrentOfflineMediaItem(true, currentPositionOfMedia)) }
    val mediaUri = mediaItem?.contentUri

    val isPlaying by rememberPlayerIsPlaying(player)
    val shuffleModeEnabled by rememberPlayerShuffleModeEnabled(player)
    val currentPosition by rememberPlayerCurrentPosition(player, isPlaying)
    val duration by rememberPlayerDuration(player)

    var sliderPosition by remember { mutableFloatStateOf(0f) }
    var isUserSeeking by remember { mutableStateOf(false) }
    var audioThumbnail by remember { mutableStateOf<ByteArray?>(null) }

    LaunchedEffect(currentPosition) {
        if (!isUserSeeking) {
            sliderPosition = currentPosition.toFloat()
        }
    }

    LaunchedEffect(mediaUri) {
        audioThumbnail = withContext(Dispatchers.IO) {
            val contentUri = mediaUri
            var retriever: MediaMetadataRetriever? = null
            try {
                retriever = MediaMetadataRetriever()
                retriever.setDataSource(context, contentUri)
                retriever.embeddedPicture
            } catch (e: Exception) {
                e.printStackTrace()
                null
            } finally {
                retriever?.release()
            }
        }
    }

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .aspectRatio(1F)
                .padding(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                if (audioThumbnail == null) {
                    Icon(
                        Icons.Default.AudioFile,
                        contentDescription = "No thumbnail",
                        modifier = Modifier
                            .size(100.dp)
                    )
                } else {
                    AsyncImage(
                        model = audioThumbnail,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = mediaItem?.displayName ?: "Unknown",
            style = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Slider(
            value = sliderPosition,
            onValueChange = {
                isUserSeeking = true
                sliderPosition = it
            },
            onValueChangeFinished = {
                player.seekTo(sliderPosition.toLong())
                isUserSeeking = false
            },
            valueRange = 0f..(duration.toFloat().coerceAtLeast(0F)),
            modifier = Modifier
                .fillMaxWidth(0.95F)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(currentPosition),
                style = TextStyle(
                    fontSize = 14.sp, fontWeight = FontWeight.Normal
                )
            )
            Text(
                text = formatDuration(duration),
                style = TextStyle(
                    fontSize = 14.sp, fontWeight = FontWeight.Normal
                )
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Button
            IconButton(onClick = { player.shuffleModeEnabled = !player.shuffleModeEnabled }) {
                Icon(
                    imageVector = Icons.Default.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (shuffleModeEnabled) MaterialTheme.colorScheme.primary else Color.Gray,
                    modifier = Modifier.size(32.dp)
                )
            }

            // Previous Button
            IconButton(
                onClick = {
                    player.seekToPreviousMediaItem()
                    mediaItem = viewModel.onPreviousItemClicked(true)
                }) {
                Icon(
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = "Previous",
                    modifier = Modifier.size(48.dp),
                    tint = if (!viewModel.isFirstItem()) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            // Play/Pause Button
            IconButton(onClick = { if (isPlaying) player.pause() else player.play() }) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    modifier = Modifier.size(64.dp)
                )
            }

            // Next Button
            IconButton(
                onClick = {
                    player.seekToNextMediaItem()
                    mediaItem = viewModel.onNextItemClicked(true)
                }) {
                Icon(
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = "Next",
                    modifier = Modifier.size(48.dp),
                    tint = if (!viewModel.isLastItem()) MaterialTheme.colorScheme.primary else Color.Gray
                )
            }

            // Repeat Button (Example)
            IconButton(onClick = { }) {
                // Implement repeat icon toggle similarly to shuffle
            }
        }

    }
}

private fun formatDuration(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

@Composable
fun rememberPlayerMediaItemChanged(player: Player): State<Int> {
    val currentMediaItemPosition = remember { mutableIntStateOf(player.currentMediaItemIndex) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                currentMediaItemPosition.intValue = player.currentMediaItemIndex
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
        }
    }
    return currentMediaItemPosition
}

@Composable
fun rememberPlayerDuration(player: Player): State<Long> {
    val duration = remember { mutableLongStateOf(player.duration.coerceAtLeast(0)) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                duration.longValue = player.duration.coerceAtLeast(0)
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
        }
    }
    return duration
}

@Composable
fun rememberPlayerCurrentPosition(player: Player, isPlaying: Boolean): State<Long> {
    val currentPosition = remember { mutableLongStateOf(player.currentPosition) }
    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            currentPosition.longValue = player.currentPosition
            delay(1000) // Update every second
        }
    }
    return currentPosition
}

@Composable
fun rememberPlayerShuffleModeEnabled(player: Player): State<Boolean> {
    val shuffleMode = remember { mutableStateOf(player.shuffleModeEnabled) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {
                shuffleMode.value = shuffleModeEnabled
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
        }
    }
    return shuffleMode
}

@Composable
fun rememberPlayerIsPlaying(player: Player): State<Boolean> {
    val isPlaying = remember { mutableStateOf(player.isPlaying) }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying.value = playing
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
        }
    }
    return isPlaying
}