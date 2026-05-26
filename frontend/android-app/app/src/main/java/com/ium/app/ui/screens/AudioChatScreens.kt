package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.data.ChatMessageUi
import com.ium.app.data.DemoIumRepository
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumOak
import com.ium.app.theme.IumTextSecondary
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton

@Composable
fun AudioDocentScreen(repository: DemoIumRepository, artworkId: String, onBack: () -> Unit) {
    val artwork = remember(artworkId) { repository.artwork(artworkId) }
    var playing by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.38f) }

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
            Text("재생 중", style = MaterialTheme.typography.labelSmall, color = IumOak, modifier = Modifier.padding(top = 32.dp))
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
                Text("00:58", color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.labelSmall)
                Text("02:30", color = Color.White.copy(alpha = 0.55f), style = MaterialTheme.typography.labelSmall)
            }
            Row(
                Modifier.padding(top = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Replay10, null, tint = Color.White.copy(alpha = 0.75f))
                }
                IconButton(
                    onClick = { playing = !playing },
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

@Composable
fun AiChatScreen(repository: DemoIumRepository, artworkId: String, onBack: () -> Unit) {
    val artwork = remember(artworkId) { repository.artwork(artworkId) }
    val messages = remember {
        mutableStateListOf(
            ChatMessageUi("assistant", "안녕하세요. '${artwork.title}'에 대해 궁금한 점을 물어보세요."),
        )
    }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(title = "AI Q&A", onBack = onBack)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 24.dp),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(messages) { msg ->
                val align = if (msg.role == "user") Alignment.CenterEnd else Alignment.CenterStart
                Box(Modifier.fillMaxWidth(), contentAlignment = align) {
                    IumOutlinedCard {
                        Text(msg.text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        repository.suggestedQuestions(artworkId).take(2).forEach { q ->
            IumPrimaryButton(
                text = q,
                onClick = {
                    messages.add(ChatMessageUi("user", q))
                    messages.add(ChatMessageUi("assistant", repository.answer(artworkId, q)))
                },
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp),
                filled = false,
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
                    if (input.isNotBlank()) {
                        messages.add(ChatMessageUi("user", input))
                        messages.add(ChatMessageUi("assistant", repository.answer(artworkId, input)))
                        input = ""
                    }
                },
                modifier = Modifier.fillMaxWidth(0.28f),
            )
        }
    }
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
}
