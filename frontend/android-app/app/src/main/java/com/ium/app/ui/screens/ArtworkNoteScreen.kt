package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.IumApiClient
import com.ium.app.theme.IumBackground
import com.ium.app.theme.IumBorder
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ArtworkNoteScreen(
    repository: DemoIumRepository,
    artworkId: String,
    onBack: () -> Unit,
) {
    val artwork = remember(artworkId) { repository.artwork(artworkId) }
    val apiClient = remember { IumApiClient() }
    val scope = rememberCoroutineScope()
    var note by remember(artworkId) {
        mutableStateOf(repository.noteForArtwork(artworkId))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IumBackground),
    ) {
        Surface(color = IumBackground) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로", tint = IumBrand)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text("감상 메모", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("${artwork.title} · ${artwork.artist}", style = MaterialTheme.typography.bodyMedium, color = IumTextTertiary)
                    }
                    Box(Modifier.size(48.dp))
                }
                HorizontalDivider(color = IumBorderSubtle.copy(alpha = 0.8f))
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(PaddingValues(horizontal = 24.dp, vertical = 36.dp)),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            IumOutlinedCard {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AsyncImage(
                        model = artwork.imageUrl,
                        contentDescription = artwork.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 0.dp, bottomEnd = 0.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Column(
                        modifier = Modifier.padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(artwork.title, style = MaterialTheme.typography.titleLarge, color = IumTextPrimary)
                        Text(artwork.artist, style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("내 감상", style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                androidx.compose.foundation.text.BasicTextField(
                    value = note,
                    onValueChange = { note = it },
                    textStyle = MaterialTheme.typography.titleLarge.copy(
                        color = IumTextPrimary,
                        fontWeight = FontWeight.Normal,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(IumSurface)
                        .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(24.dp),
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE8F4EA))
                    .border(1.dp, Color(0xFFD2E8D7), RoundedCornerShape(10.dp))
                    .padding(24.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = IumBrand, modifier = Modifier.size(26.dp))
                Text(
                    "비회원 메모는 이 기기에 임시 저장됩니다. 로그인하면 관람 기록과 함께 계정에 동기화할 수 있어요.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = IumTextSecondary,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Surface(color = IumBackground, shadowElevation = 8.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
            ) {
                IumPrimaryButton(
                    text = "메모 저장",
                    onClick = {
                        repository.saveArtworkNote(artwork.id, note)
                        scope.launch {
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    apiClient.saveArtworkNote(repository.currentUserId, artwork.id, note)
                                }
                            }
                            onBack()
                        }
                    },
                )
            }
        }
    }
}
