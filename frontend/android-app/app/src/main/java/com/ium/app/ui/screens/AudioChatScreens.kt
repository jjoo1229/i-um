package com.ium.app.ui.screens

import android.media.MediaPlayer
import android.media.PlaybackParams
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Subject
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ium.app.data.AudioTimelineSegmentUi
import com.ium.app.data.ChatMessageUi
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.ExplanationMode
import com.ium.app.data.IumApiClient
import com.ium.app.data.QwenTtsClient
import com.ium.app.theme.IumBackground
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumOak
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Composable
fun AudioDocentScreen(repository: DemoIumRepository, artworkId: String, onBack: () -> Unit) {
    val artwork = remember(artworkId) { repository.artwork(artworkId) }
    val docentText = remember(artworkId) { repository.explanation(artworkId, ExplanationMode.EASY) }
    val context = LocalContext.current
    val apiClient = remember { IumApiClient() }
    val ttsClient = remember { QwenTtsClient() }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var audioReady by remember { mutableStateOf(false) }
    var audioError by remember { mutableStateOf<String?>(null) }
    var audioSourceLabel by remember { mutableStateOf("Qwen TTS 해설") }
    var playing by remember { mutableStateOf(false) }
    var showTranscript by remember { mutableStateOf(false) }
    var showSpeedDialog by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1f) }
    var transcriptText by remember(artworkId) { mutableStateOf(docentText) }
    var timelineSegments by remember(artworkId) { mutableStateOf<List<TranscriptSegment>?>(null) }
    var progress by remember { mutableFloatStateOf(0f) }
    var isScrubbing by remember { mutableStateOf(false) }
    var durationMs by remember(docentText) {
        mutableStateOf((docentText.length * 115L).coerceIn(20_000L, 180_000L).toInt())
    }
    val playerTranscriptSegments = remember(transcriptText, timelineSegments) { timelineSegments ?: transcriptSegments(transcriptText) }
    val playerTranscriptIndex = activeTranscriptIndex(playerTranscriptSegments, progress)
    val playerTranscriptListState = rememberLazyListState()

    fun playFromStart() {
        val audio = player ?: return
        progress = 0f
        audio.seekTo(0)
        audio.applyPlaybackSpeed(playbackSpeed)
        audio.start()
        playing = true
    }

    fun changePlaybackSpeed(speed: Float) {
        playbackSpeed = speed
        player?.applyPlaybackSpeed(speed)
        showSpeedDialog = false
    }

    fun seekToProgress(targetProgress: Float) {
        val audio = player ?: return
        if (!audioReady) return
        val safeProgress = targetProgress.coerceIn(0f, 1f)
        val position = (durationMs * safeProgress).toInt().coerceIn(0, durationMs)
        audio.seekTo(position)
        progress = safeProgress
        if (playing) {
            audio.applyPlaybackSpeed(playbackSpeed)
            audio.start()
        }
    }

    DisposableEffect(context, artworkId) {
        onDispose {
            player?.release()
            player = null
            audioReady = false
            playing = false
        }
    }

    LaunchedEffect(context, artworkId, docentText) {
        audioReady = false
        audioError = null
        playing = false
        progress = 0f
        isScrubbing = false
        transcriptText = docentText
        timelineSegments = null
        player?.release()
        player = null

        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchAudioGuide(artworkId, ExplanationMode.EASY) }
        }.recoverCatching {
            val audioFile = withContext(Dispatchers.IO) {
                ttsClient.synthesizeToCache(context.applicationContext, docentText)
            }
            com.ium.app.data.AudioGuideUi(
                script = docentText,
                audioUrl = audioFile.absolutePath,
                durationMs = null,
                timelineSegments = emptyList(),
            )
        }.onSuccess { audioGuide ->
            transcriptText = audioGuide.script.ifBlank { docentText }
            audioSourceLabel = if (audioGuide.audioUrl.startsWith("http")) "사전 생성 Qwen TTS 해설" else "실시간 Qwen TTS 해설"
            val nextPlayer = createPreparedPlayer(audioGuide.audioUrl).apply {
                applyPlaybackSpeed(playbackSpeed)
                setOnCompletionListener {
                    playing = false
                    progress = 1f
                }
            }
            durationMs = audioGuide.durationMs ?: nextPlayer.duration.coerceAtLeast(durationMs)
            timelineSegments = timelineSegments(audioGuide.timelineSegments, durationMs).takeIf { it.isNotEmpty() }
            player = nextPlayer
            audioReady = true
            playFromStart()
        }.onFailure { throwable ->
            audioError = throwable.message ?: "Qwen TTS 음성을 만들지 못했습니다."
            audioReady = false
        }
    }

    LaunchedEffect(playing, durationMs, isScrubbing) {
        while (playing) {
            if (!isScrubbing) {
                val current = player?.currentPosition ?: 0
                progress = (current.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 0.98f)
            }
            delay(250)
        }
    }

    LaunchedEffect(playerTranscriptIndex, playerTranscriptSegments.size, showTranscript) {
        if (!showTranscript && playerTranscriptSegments.isNotEmpty()) {
            val targetIndex = playerTranscriptIndex.coerceIn(0, playerTranscriptSegments.lastIndex)
            delay(80)
            playerTranscriptListState.animateScrollToItem(targetIndex)
        }
    }

    if (showTranscript) {
        DocentTranscriptScreen(
            artwork = artwork,
            segments = playerTranscriptSegments,
            progress = progress,
            onSeekToSegment = { segment ->
                val audio = player ?: return@DocentTranscriptScreen
                if (!audioReady) return@DocentTranscriptScreen
                val position = segmentSeekPosition(durationMs, segment)
                audio.seekTo(position)
                progress = (position.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 1f)
                audio.applyPlaybackSpeed(playbackSpeed)
                audio.start()
                playing = true
            },
            onClose = { showTranscript = false },
        )
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(IumBrandDark),
    ) {
        AudioDocentTopBar(title = "음성 도슨트", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model = artwork.localImageUrl ?: artwork.imageUrl,
                contentDescription = artwork.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1.08f)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.White.copy(alpha = 0.18f)),
                contentScale = ContentScale.Crop,
            )
            Spacer(Modifier.height(18.dp))
            Text(
                artwork.title,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 28.sp, lineHeight = 34.sp),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth(),
            )
            artworkEnglishTitle(artwork)?.let { englishTitle ->
                Text(
                    "($englishTitle)",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 15.sp, lineHeight = 20.sp),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                )
            }
            Text(
                artworkMetaLine(artwork, audioSourceLabel),
                style = MaterialTheme.typography.labelMedium,
                color = IumOak,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 12.dp),
            )
            audioError?.let { message ->
                Text(
                    message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IumBrandSoft,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(
                state = playerTranscriptListState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(playerTranscriptSegments.size) { index ->
                    val segment = playerTranscriptSegments[index]
                    val isActive = index == playerTranscriptIndex
                    Text(
                        segment.text,
                        color = if (isActive) IumBrandSoft.copy(alpha = 0.9f) else IumBrandSoft.copy(alpha = 0.42f),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 15.sp,
                            lineHeight = 22.sp,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                val audio = player ?: return@clickable
                                if (!audioReady) return@clickable
                                val position = segmentSeekPosition(durationMs, segment)
                                audio.seekTo(position)
                                progress = (position.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 1f)
                                audio.applyPlaybackSpeed(playbackSpeed)
                                audio.start()
                                playing = true
                            }
                            .padding(vertical = 2.dp),
                    )
                }
            }
            AudioSeekBar(
                progress = progress,
                enabled = audioReady,
                onScrubStart = { isScrubbing = true },
                onProgressChange = { value -> progress = value },
                onScrubEnd = {
                    seekToProgress(progress)
                    isScrubbing = false
                },
                modifier = Modifier
                    .fillMaxWidth(),
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(formatDuration((durationMs * progress).toLong()), color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
                Text(formatDuration(durationMs.toLong()), color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.labelSmall)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier,
                ) {
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(3.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(3.dp))
                                .clickable { showSpeedDialog = true }
                                .padding(horizontal = 5.dp, vertical = 2.dp),
                        ) {
                            Text(
                                formatSpeed(playbackSpeed),
                                color = Color.White.copy(alpha = 0.82f),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            )
                        }
                    }
                }
                IconButton(
                    onClick = {
                        val audio = player ?: return@IconButton
                        if (!audioReady) return@IconButton
                        val nextPosition = (audio.currentPosition - 10_000).coerceAtLeast(0)
                        audio.seekTo(nextPosition)
                        progress = (nextPosition.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                ) {
                    Icon(Icons.Default.Replay10, null, tint = IumOak)
                }
                IconButton(
                    onClick = {
                        val audio = player ?: return@IconButton
                        if (!audioReady) return@IconButton
                        if (playing) {
                            audio.pause()
                            playing = false
                        } else {
                            audio.applyPlaybackSpeed(playbackSpeed)
                            audio.start()
                            playing = true
                        }
                    },
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(IumOak),
                ) {
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        null,
                        tint = IumBrandDark,
                        modifier = Modifier.size(38.dp),
                    )
                }
                IconButton(
                    onClick = {
                        val audio = player ?: return@IconButton
                        val nextPosition = (audio.currentPosition + 10_000).coerceAtMost(durationMs)
                        audio.seekTo(nextPosition)
                        progress = (nextPosition.toFloat() / durationMs.coerceAtLeast(1)).coerceIn(0f, 1f)
                    },
                ) {
                    Icon(Icons.Default.Forward10, null, tint = IumOak)
                }
                IconButton(onClick = { showTranscript = true }) {
                    Icon(Icons.AutoMirrored.Filled.Subject, null, tint = IumOak)
                }
            }

        }
    }

    if (showSpeedDialog) {
        PlaybackSpeedDialog(
            selectedSpeed = playbackSpeed,
            onSelect = ::changePlaybackSpeed,
            onDismiss = { showSpeedDialog = false },
        )
    }
}

@Composable
private fun AudioSeekBar(
    progress: Float,
    enabled: Boolean,
    onScrubStart: () -> Unit,
    onProgressChange: (Float) -> Unit,
    onScrubEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var barSize by remember { mutableStateOf(IntSize.Zero) }
    val safeProgress = progress.coerceIn(0f, 1f)

    fun updateProgress(offsetX: Float) {
        val width = barSize.width.coerceAtLeast(1)
        onProgressChange((offsetX / width).coerceIn(0f, 1f))
    }

    BoxWithConstraints(
        modifier = modifier
            .height(24.dp)
            .onSizeChanged { barSize = it }
            .pointerInput(enabled, barSize) {
                detectTapGestures { offset ->
                    if (!enabled) return@detectTapGestures
                    onScrubStart()
                    updateProgress(offset.x)
                    onScrubEnd()
                }
            }
            .pointerInput(enabled, barSize) {
                detectDragGestures(
                    onDragStart = { offset ->
                        if (enabled) {
                            onScrubStart()
                            updateProgress(offset.x)
                        }
                    },
                    onDragEnd = {
                        if (enabled) onScrubEnd()
                    },
                    onDragCancel = {
                        if (enabled) onScrubEnd()
                    },
                ) { change, _ ->
                    if (!enabled) return@detectDragGestures
                    change.consume()
                    updateProgress(change.position.x)
                }
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        val thumbSize = 12.dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = if (enabled) 0.22f else 0.14f)),
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(safeProgress)
                .height(3.dp)
                .clip(RoundedCornerShape(50))
                .background(IumOak.copy(alpha = if (enabled) 1f else 0.32f)),
        )
        Box(
            modifier = Modifier
                .offset(x = (maxWidth - thumbSize) * safeProgress)
                .size(thumbSize)
                .clip(CircleShape)
                .background(IumOak.copy(alpha = if (enabled) 1f else 0.38f)),
        )
    }
}

@Composable
private fun PlaybackSpeedDialog(
    selectedSpeed: Float,
    onSelect: (Float) -> Unit,
    onDismiss: () -> Unit,
) {
    val speeds = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("재생 속도") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                speeds.forEach { speed ->
                    TextButton(
                        onClick = { onSelect(speed) },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            formatSpeed(speed),
                            color = if (speed == selectedSpeed) IumBrand else IumTextSecondary,
                            fontWeight = if (speed == selectedSpeed) FontWeight.Bold else FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("닫기")
            }
        },
    )
}

private fun MediaPlayer.applyPlaybackSpeed(speed: Float) {
    runCatching {
        playbackParams = (playbackParams ?: PlaybackParams()).setSpeed(speed)
    }
}

private fun formatSpeed(speed: Float): String =
    if (speed == 1f) "1.0x" else "${speed}x"

private suspend fun createPreparedPlayer(audioUrl: String): MediaPlayer =
    suspendCancellableCoroutine { continuation ->
        val mediaPlayer = MediaPlayer()
        continuation.invokeOnCancellation {
            runCatching { mediaPlayer.release() }
        }
        try {
            mediaPlayer.setDataSource(audioUrl)
            mediaPlayer.setOnPreparedListener { preparedPlayer ->
                if (continuation.isActive) {
                    continuation.resume(preparedPlayer)
                }
            }
            mediaPlayer.setOnErrorListener { failedPlayer, what, extra ->
                if (continuation.isActive) {
                    continuation.resumeWithException(IllegalStateException("MediaPlayer error what=$what extra=$extra"))
                }
                failedPlayer.release()
                true
            }
            mediaPlayer.prepareAsync()
        } catch (error: Throwable) {
            mediaPlayer.release()
            if (continuation.isActive) {
                continuation.resumeWithException(error)
            }
        }
    }

@Composable
private fun AudioDocentTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White, modifier = Modifier.size(30.dp))
        }
        Text(
            title,
            modifier = Modifier.weight(1f),
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun DocentTranscriptScreen(
    artwork: com.ium.app.data.ArtworkUi,
    segments: List<TranscriptSegment>,
    progress: Float,
    onSeekToSegment: (TranscriptSegment) -> Unit,
    onClose: () -> Unit,
) {
    val activeIndex = activeTranscriptIndex(segments, progress)
    val listState = rememberLazyListState()

    LaunchedEffect(activeIndex, segments.size) {
        if (segments.isNotEmpty()) {
            val targetIndex = (activeIndex + 1).coerceIn(1, segments.size)
            delay(80)
            listState.animateScrollToItem(targetIndex)
        }
    }

    BackHandler(onBack = onClose)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IumBrandDark),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, null, tint = IumOak.copy(alpha = 0.72f), modifier = Modifier.size(20.dp))
            }
            Text(
                artwork.titleEn.ifBlank { artwork.title },
                modifier = Modifier.weight(1f),
                color = IumOak.copy(alpha = 0.78f),
                style = MaterialTheme.typography.titleMedium,
                fontFamily = FontFamily.Serif,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.size(48.dp))
        }
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.padding(top = 2.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AsyncImage(
                        model = artwork.localImageUrl ?: artwork.imageUrl,
                        contentDescription = artwork.title,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.White.copy(alpha = 0.18f)),
                        contentScale = ContentScale.Crop,
                    )
                    Column {
                        Text(
                            artworkDisplayTitle(artwork),
                            color = IumOak.copy(alpha = 0.75f),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            artwork.artist.uppercase(),
                            color = IumOak.copy(alpha = 0.45f),
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
            }
            items(segments.size) { index ->
                val segment = segments[index]
                val isActive = index == activeIndex
                Text(
                    segment.text,
                    color = if (isActive) IumBrandSoft.copy(alpha = 0.88f) else IumBrandSoft.copy(alpha = 0.28f),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 19.sp,
                        lineHeight = 27.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.SemiBold,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onSeekToSegment(segment) }
                        .padding(vertical = 2.dp),
                )
            }
            item { Spacer(Modifier.height(14.dp)) }
        }

    }
}

private fun artworkEnglishTitle(artwork: com.ium.app.data.ArtworkUi): String? {
    val english = artwork.titleEn.ifBlank { artwork.englishTitle.orEmpty() }.trim()
    return english.takeIf { it.isNotBlank() && !it.equals(artwork.title, ignoreCase = true) }
}

private fun artworkDisplayTitle(artwork: com.ium.app.data.ArtworkUi): String {
    val english = artworkEnglishTitle(artwork)
    return if (english != null) "${artwork.title} ($english)" else artwork.title
}

private fun artworkMetaLine(artwork: com.ium.app.data.ArtworkUi, fallback: String): String {
    return artwork.artist.takeIf { it.isNotBlank() }?.uppercase() ?: fallback
}

private data class TranscriptSegment(
    val text: String,
    val startProgress: Float,
    val endProgress: Float,
    val startMs: Int? = null,
    val endMs: Int? = null,
)

private fun timelineSegments(segments: List<AudioTimelineSegmentUi>, durationMs: Int): List<TranscriptSegment> {
    val duration = durationMs.coerceAtLeast(1)
    return segments.map { segment ->
        TranscriptSegment(
            text = segment.text,
            startProgress = (segment.startMs.toFloat() / duration).coerceIn(0f, 1f),
            endProgress = (segment.endMs.toFloat() / duration).coerceIn(0f, 1f),
            startMs = segment.startMs,
            endMs = segment.endMs,
        )
    }
}
private fun transcriptSegments(text: String): List<TranscriptSegment> {
    val normalized = text.replace(Regex("\\s+"), " ").trim()
    if (normalized.isBlank()) {
        return listOf(TranscriptSegment("아직 표시할 해설 텍스트가 없습니다.", 0f, 1f))
    }

    val sentences = Regex("(?<=[.!?。！？])\\s+")
        .split(normalized)
        .map { it.trim() }
        .filter { it.isNotBlank() }
    val blocks = if (sentences.size <= 1) listOf(normalized) else sentences

    val weights = blocks.map { block ->
        val spokenLength = block.count { it.isLetterOrDigit() || it.code > 127 }.coerceAtLeast(1)
        spokenLength + 10
    }
    val totalWeight = weights.sum().coerceAtLeast(1)
    var accumulated = 0

    return blocks.mapIndexed { index, block ->
        val start = accumulated.toFloat() / totalWeight
        accumulated += weights[index]
        val end = accumulated.toFloat() / totalWeight
        TranscriptSegment(block, start, end)
    }
}

private fun segmentSeekPosition(durationMs: Int, segment: TranscriptSegment): Int {
    val duration = durationMs.coerceAtLeast(1)
    val start = segment.startMs ?: (duration * segment.startProgress).toInt()
    val end = segment.endMs ?: (duration * segment.endProgress).toInt()
    val insideSegment = (start + 120).coerceAtMost((end - 80).coerceAtLeast(start))
    return insideSegment.coerceIn(0, duration)
}
private fun activeTranscriptIndex(segments: List<TranscriptSegment>, progress: Float): Int {
    if (segments.isEmpty()) return 0
    val current = progress.coerceIn(0f, 1f)
    val activeIndex = segments.indexOfFirst { current >= it.startProgress && current < it.endProgress }
    if (activeIndex >= 0) return activeIndex

    val previousIndex = segments.indexOfLast { current >= it.startProgress }
    return previousIndex.coerceAtLeast(0)
}
private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Composable
fun AiChatScreen(repository: DemoIumRepository, artworkId: String, modeName: String, onBack: () -> Unit) {
    val artwork = remember(artworkId) { repository.artwork(artworkId) }
    val mode = remember(modeName) {
        ExplanationMode.entries.firstOrNull { it.name == modeName } ?: ExplanationMode.EASY
    }
    val apiClient = remember { IumApiClient() }
    val coroutineScope = rememberCoroutineScope()
    val keyboardController = LocalSoftwareKeyboardController.current
    val chatItems = remember {
        val cachedQuestions = repository.cachedSuggestedQuestions(artworkId, mode)
        mutableStateListOf(
            ChatItem.Message(ChatMessageUi("assistant", "안녕하세요. '${artwork.title}'에 대해 ${mode.label} 스타일로 답변해 드릴게요.")),
            if (cachedQuestions.isNullOrEmpty()) {
                ChatItem.SuggestionLoading()
            } else {
                ChatItem.Suggestions(questions = cachedQuestions)
            },
        )
    }
    var input by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    var hasAskedQuestion by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(artwork.id, mode) {
        val cachedQuestions = repository.cachedSuggestedQuestions(artwork.id, mode)
        if (!cachedQuestions.isNullOrEmpty()) {
            chatItems.removeAll { it is ChatItem.SuggestionLoading }
            if (chatItems.none { it is ChatItem.Suggestions }) {
                chatItems.add(ChatItem.Suggestions(questions = cachedQuestions))
            }
            return@LaunchedEffect
        }

        val questions = runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchSuggestedQuestions(artwork.id, mode).questions }
        }.getOrElse {
            conversationSuggestions(
                baseQuestions = repository.suggestedQuestions(artworkId),
                askedQuestions = emptySet(),
                lastUserQuestion = null,
            )
        }
        if (!hasAskedQuestion) {
            chatItems.removeAll { it is ChatItem.SuggestionLoading }
            if (questions.isNotEmpty()) {
                repository.cacheSuggestedQuestions(artwork.id, mode, questions)
                chatItems.add(ChatItem.Suggestions(questions = questions))
            }
        }
    }

    fun messageHistory(): List<ChatMessageUi> =
        chatItems.filterIsInstance<ChatItem.Message>().map { it.message }

    fun ask(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || isGenerating) return
        keyboardController?.hide()

        hasAskedQuestion = true
        chatItems.removeAll { it is ChatItem.SuggestionLoading }
        chatItems.add(ChatItem.Message(ChatMessageUi("user", trimmed)))
        val answerLoading = ChatItem.AnswerLoading()
        chatItems.add(answerLoading)
        isGenerating = true

        coroutineScope.launch {
            runCatching {
                withContext(Dispatchers.IO) { apiClient.askAiDocent(artwork.id, trimmed, mode).answer }
            }.onSuccess { answer ->
                chatItems.removeAll { it.id == answerLoading.id }
                chatItems.add(ChatItem.Message(ChatMessageUi("assistant", answer)))
            }.onFailure { throwable ->
                chatItems.removeAll { it.id == answerLoading.id }
                chatItems.add(
                    ChatItem.Message(
                        ChatMessageUi(
                            "assistant",
                            """
                        Gemini AI 응답을 생성하지 못했습니다.
                        ${throwable.message ?: "네트워크와 API 키 설정을 확인해 주세요."}
                        """.trimIndent(),
                        ),
                    ),
                )
            }
            isGenerating = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(title = "AI Q&A", onBack = onBack)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(chatItems, key = { it.id }) { item ->
                when (item) {
                    is ChatItem.Message -> {
                        val msg = item.message
                        val align = if (msg.role == "user") Alignment.CenterEnd else Alignment.CenterStart
                        Box(Modifier.fillMaxWidth(), contentAlignment = align) {
                            IumOutlinedCard {
                                Text(msg.text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    is ChatItem.Suggestions -> {
                        SuggestionQuestionGroup(
                            item = item,
                            onSelected = { selectedQuestion ->
                                val index = chatItems.indexOfFirst { it.id == item.id }
                                if (index >= 0 && item.selectedQuestion == null) {
                                    chatItems[index] = item.copy(selectedQuestion = selectedQuestion)
                                    ask(selectedQuestion)
                                }
                            },
                        )
                    }
                    is ChatItem.AnswerLoading -> {
                        LoadingBubble(
                            alignment = Alignment.CenterStart,
                        )
                    }
                    is ChatItem.SuggestionLoading -> {
                        LoadingBubble(
                            alignment = Alignment.CenterEnd,
                        )
                    }
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("작품에 대해 질문해 보세요") },
                singleLine = true,
            )
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .height(56.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isGenerating) IumBorderSubtle else IumBrand)
                    .then(
                        if (!isGenerating) {
                            Modifier.clickable {
                                if (input.isNotBlank()) {
                                    ask(input)
                                    input = ""
                                }
                            }
                        } else {
                            Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "전송",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isGenerating) IumTextTertiary else IumBackground,
                )
            }
        }
    }
    LaunchedEffect(chatItems.size) {
        if (chatItems.isNotEmpty()) listState.animateScrollToItem(chatItems.lastIndex)
    }
}

@Composable
private fun SuggestionQuestionGroup(
    item: ChatItem.Suggestions,
    onSelected: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item.questions.forEach { question ->
            val selected = item.selectedQuestion == question
            val inactive = item.selectedQuestion != null && !selected
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        when {
                            selected -> IumBrand
                            inactive -> IumSurfaceMuted
                            else -> IumBackground
                        },
                    )
                    .border(
                        1.dp,
                        if (inactive) IumBorderSubtle.copy(alpha = 0.55f) else IumBorderSubtle,
                        RoundedCornerShape(8.dp),
                    )
                    .then(if (item.selectedQuestion == null) Modifier.clickable { onSelected(question) } else Modifier)
                    .padding(16.dp),
            ) {
                Text(
                    question,
                    style = MaterialTheme.typography.bodyMedium,
                    color = when {
                        selected -> Color.White
                        inactive -> IumTextTertiary
                        else -> IumBrand
                    },
                )
            }
        }
    }
}

@Composable
private fun LoadingBubble(alignment: Alignment) {
    val brush = rememberChatSkeletonBrush()
    Box(Modifier.fillMaxWidth(), contentAlignment = alignment) {
        IumOutlinedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.72f)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp),
            ) {
                repeat(3) { index ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(if (index == 2) 0.62f else 1f)
                            .height(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(brush),
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberChatSkeletonBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "chatSkeleton")
    val translate by transition.animateFloat(
        initialValue = -320f,
        targetValue = 760f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart,
        ),
        label = "chatSkeletonTranslate",
    )
    return Brush.linearGradient(
        colors = listOf(
            IumSurfaceMuted,
            IumSurfaceMuted.copy(alpha = 0.45f),
            IumSurfaceMuted,
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 320f, 320f),
    )
}

private sealed class ChatItem(open val id: String) {
    data class Message(
        val message: ChatMessageUi,
        override val id: String = UUID.randomUUID().toString(),
    ) : ChatItem(id)

    data class Suggestions(
        val questions: List<String>,
        val selectedQuestion: String? = null,
        override val id: String = UUID.randomUUID().toString(),
    ) : ChatItem(id)

    data class AnswerLoading(
        override val id: String = UUID.randomUUID().toString(),
    ) : ChatItem(id)

    data class SuggestionLoading(
        override val id: String = UUID.randomUUID().toString(),
    ) : ChatItem(id)
}

private fun conversationSuggestions(
    baseQuestions: List<String>,
    askedQuestions: Set<String>,
    lastUserQuestion: String?,
): List<String> {
    val followUps = when {
        lastUserQuestion == null -> emptyList()
        lastUserQuestion.contains("용도") || lastUserQuestion.contains("사용") -> listOf(
            "그 용도를 보여주는 형태적 특징은 무엇인가요?",
            "비슷한 용도의 다른 유물과는 어떤 차이가 있나요?",
        )
        lastUserQuestion.contains("재질") || lastUserQuestion.contains("규격") -> listOf(
            "이 재질을 사용한 이유는 무엇인가요?",
            "크기나 형태가 감상에 어떤 영향을 주나요?",
        )
        lastUserQuestion.contains("시대") || lastUserQuestion.contains("배경") -> listOf(
            "그 시대 사람들은 이 유물을 어떻게 바라봤을까요?",
            "이 유물이 당시 문화에서 갖는 의미는 무엇인가요?",
        )
        lastUserQuestion.contains("감상") || lastUserQuestion.contains("포인트") -> listOf(
            "처음 보는 사람에게 가장 쉽게 설명할 포인트는 무엇인가요?",
            "사진에서 놓치기 쉬운 부분은 무엇인가요?",
        )
        else -> listOf(
            "조금 더 쉽게 설명하면 어떻게 말할 수 있나요?",
            "전문가라면 이 작품에서 무엇을 먼저 볼까요?",
        )
    }

    return (followUps + baseQuestions)
        .distinct()
        .filterNot { it in askedQuestions }
        .take(3)
}
