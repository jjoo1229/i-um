package com.ium.app.ui.screens

import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.ai.docent.LocalDocentAi
import com.ium.app.data.ChatMessageUi
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.ExplanationMode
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
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.util.Locale
import java.util.UUID

@Composable
fun AudioDocentScreen(repository: DemoIumRepository, artworkId: String, onBack: () -> Unit) {
    val artwork = remember(artworkId) { repository.artwork(artworkId) }
    val docentText = remember(artworkId) { repository.explanation(artworkId, ExplanationMode.EASY) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsReady by remember { mutableStateOf(false) }
    var playing by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var startedAtMs by remember { mutableStateOf(0L) }
    val estimatedDurationMs = remember(docentText) {
        (docentText.length * 115L).coerceIn(20_000L, 180_000L)
    }
    val utteranceId = remember(artworkId) { "docent-$artworkId-${UUID.randomUUID()}" }

    fun speakFromStart() {
        val engine = tts ?: return
        progress = 0f
        startedAtMs = System.currentTimeMillis()
        engine.stop()
        engine.speak(docentText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    val context = LocalContext.current
    DisposableEffect(context, artworkId) {
        val engine = TextToSpeech(context) { status ->
            mainHandler.post {
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.KOREAN)
                    ttsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
                    if (ttsReady) {
                        speakFromStart()
                    }
                } else {
                    ttsReady = false
                }
            }
        }
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { playing = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post {
                    playing = false
                    progress = 1f
                }
            }

            @Suppress("OVERRIDE_DEPRECATION")
            override fun onError(utteranceId: String?) {
                mainHandler.post { playing = false }
            }
        })
        tts = engine
        onDispose {
            engine.stop()
            engine.shutdown()
            tts = null
            ttsReady = false
            playing = false
        }
    }

    LaunchedEffect(playing, startedAtMs, estimatedDurationMs) {
        while (playing) {
            val elapsed = System.currentTimeMillis() - startedAtMs
            progress = (elapsed.toFloat() / estimatedDurationMs).coerceIn(0f, 0.98f)
            delay(250)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(IumBrandDark),
    ) {
        IumDetailTopBar(title = "음성 도슨트", onBack = onBack)
        Column(
            Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(contentAlignment = Alignment.Center) {
                repeat(3) { i ->
                    Box(
                        Modifier
                            .size((244 - i * 48).dp)
                            .border(1.dp, IumOak.copy(alpha = 0.3f), CircleShape),
                    )
                }
                AsyncImage(
                    model = artwork.imageUrl,
                    contentDescription = artwork.title,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
            }
            Text(
                when {
                    !ttsReady -> "음성 준비 중"
                    playing -> "재생 중"
                    progress >= 1f -> "재생 완료"
                    else -> "정지됨"
                },
                style = MaterialTheme.typography.labelSmall,
                color = IumOak,
                modifier = Modifier.padding(top = 32.dp),
            )
            Text(artwork.title, style = MaterialTheme.typography.displayLarge, color = Color.White)
            Text("${artwork.artist} · 쉬운 해설", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 32.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = IumBrandSoft,
                trackColor = Color.White.copy(alpha = 0.15f),
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(formatDuration((estimatedDurationMs * progress).toLong()), color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.labelSmall)
                Text(formatDuration(estimatedDurationMs), color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.labelSmall)
            }
            Row(
                Modifier.padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = { if (ttsReady) speakFromStart() }) {
                    Icon(Icons.Default.Replay10, null, tint = Color.White.copy(alpha = 0.75f))
                }
                IconButton(
                    onClick = {
                        if (!ttsReady) return@IconButton
                        if (playing) {
                            tts?.stop()
                            playing = false
                        } else {
                            speakFromStart()
                        }
                    },
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(IumBrandSoft),
                ) {
                    Icon(
                        if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                        null,
                        tint = IumBrandDark,
                        modifier = Modifier.size(32.dp),
                    )
                }
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Forward10, null, tint = Color.White.copy(alpha = 0.75f))
                }
            }
        }
    }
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
    val context = LocalContext.current
    val localDocentAi = remember { LocalDocentAi(context) }
    val coroutineScope = rememberCoroutineScope()
    val chatItems = remember {
        mutableStateListOf(
            ChatItem.Message(ChatMessageUi("assistant", "안녕하세요. '${artwork.title}'에 대해 ${mode.label} 스타일로 답변해 드릴게요.")),
            ChatItem.Suggestions(
                questions = conversationSuggestions(
                    baseQuestions = repository.suggestedQuestions(artworkId),
                    askedQuestions = emptySet(),
                    lastUserQuestion = null,
                ),
            ),
        )
    }
    var input by remember { mutableStateOf("") }
    var isGenerating by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    fun messageHistory(): List<ChatMessageUi> =
        chatItems.filterIsInstance<ChatItem.Message>().map { it.message }

    fun askedQuestions(): Set<String> =
        messageHistory().filter { it.role == "user" }.map { it.text }.toSet()

    fun ask(question: String) {
        val trimmed = question.trim()
        if (trimmed.isBlank() || isGenerating) return

        val history = messageHistory()
        chatItems.add(ChatItem.Message(ChatMessageUi("user", trimmed)))
        isGenerating = true

        coroutineScope.launch {
            runCatching {
                localDocentAi.answer(
                    artwork = artwork,
                    question = trimmed,
                    history = history,
                    mode = mode,
                )
            }.onSuccess { answer ->
                chatItems.add(ChatItem.Message(ChatMessageUi("assistant", answer)))
                val nextSuggestions = conversationSuggestions(
                    baseQuestions = repository.suggestedQuestions(artworkId),
                    askedQuestions = askedQuestions(),
                    lastUserQuestion = trimmed,
                )
                if (nextSuggestions.isNotEmpty()) {
                    chatItems.add(ChatItem.Suggestions(questions = nextSuggestions))
                }
            }.onFailure { throwable ->
                val diagnostic = localDocentAi.modelStatus()
                chatItems.add(
                    ChatItem.Message(
                        ChatMessageUi(
                            "assistant",
                            """
                        로컬 AI 엔진을 초기화하지 못했습니다.
                        ${throwable.message ?: "모델 파일과 기기 상태를 확인해 주세요."}

                        모델 상태:
                        $diagnostic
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
                }
            }
        }
        if (isGenerating) {
            Text(
                "기기에서 AI 답변을 생성하는 중입니다.",
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelSmall,
                color = IumTextSecondary,
            )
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
            )
            IumPrimaryButton(
                text = "전송",
                onClick = {
                    ask(input)
                    input = ""
                },
                modifier = Modifier.fillMaxWidth(0.28f),
                enabled = !isGenerating,
            )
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
