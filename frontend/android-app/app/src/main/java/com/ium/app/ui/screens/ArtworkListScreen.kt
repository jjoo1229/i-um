package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import coil.compose.AsyncImagePainter
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import coil.request.ImageRequest
import com.ium.app.data.ArtworkUi
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.IumApiClient
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumBrandHeader
import com.ium.app.ui.components.IumOutlinedCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ArtworkListScreen(
    repository: DemoIumRepository,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val apiClient = remember { IumApiClient() }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val artworks = repository.artworks()
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchArtworks() }
        }.onSuccess { remoteArtworks ->
            repository.replaceRemoteArtworks(remoteArtworks)
        }.onFailure { exception ->
            errorMessage = exception.message ?: "작품 목록을 불러오지 못했습니다."
        }
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchGoods() }
        }.onSuccess { remoteGoods ->
            repository.replaceRemoteGoods(remoteGoods)
        }
        isLoading = false
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            IumBrandHeader(
                onMenuClick = onBack,
                onActionClick = { onNavigate(Screen.Search.route) },
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                navigationLabel = "뒤로",
                actionIcon = Icons.Default.Search,
                actionLabel = "검색",
            )
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 112.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text("Current Exhibition", style = MaterialTheme.typography.labelSmall)
                        Text("오늘 만날 작품", style = MaterialTheme.typography.displayLarge)
                        Text(
                            if (isLoading) "백엔드에서 작품 목록을 불러오는 중입니다."
                            else "${repository.currentExhibition.title}에서 감상할 주요 작품을 모았습니다.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = IumTextSecondary,
                        )
                    }
                }
                errorMessage?.let { message ->
                    item {
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 24.dp)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(IumSurfaceMuted)
                                .padding(16.dp),
                        ) {
                            Text(
                                "API 연결 실패로 데모 작품을 표시합니다. $message",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IumTextSecondary,
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(IumSurfaceMuted)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Default.Nfc, contentDescription = null, tint = IumBrand, modifier = Modifier.size(22.dp))
                        Text(
                            "작품 앞 NFC를 태그하면 관람 기록과 AI 도슨트가 이어집니다.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IumTextSecondary,
                        )
                    }
                }
                items(artworks) { artwork ->
                    ArtworkListCard(
                        artwork = artwork,
                        isTagged = repository.isNfcTagged(artwork.id),
                        onDetail = { onNavigate(Screen.Artwork.route(artwork.id)) },
                        onAudio = { onNavigate(Screen.Audio.route(artwork.id)) },
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = { coroutineScope.launch { listState.animateScrollToItem(0) } },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .size(48.dp),
            containerColor = Color.White,
            contentColor = Color(0xFF757575),
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
        ) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "맨 위로")
        }
    }
}

@Composable
private fun ArtworkListCard(
    artwork: ArtworkUi,
    isTagged: Boolean,
    onDetail: () -> Unit,
    onAudio: () -> Unit,
) {
    IumOutlinedCard(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .fillMaxWidth(),
        onClick = onDetail,
    ) {
        Column {
            Box {
                if (artwork.imageUrl.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(214.dp)
                            .background(IumSurfaceMuted),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("이미지 준비 중", style = MaterialTheme.typography.labelLarge, color = IumTextTertiary)
                    }
                } else {
                    MuseumArtworkImage(artwork = artwork)
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (isTagged) IumBrand else IumSurface.copy(alpha = 0.9f))
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    Text(
                        if (isTagged) "관람 기록 있음" else artwork.location,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isTagged) Color.White else IumBrand,
                    )
                }
            }
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(artwork.artist.uppercase(), style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
                    Text(artwork.title, style = MaterialTheme.typography.displayMedium, color = IumTextPrimary)
                    Text(artwork.titleEn, style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
                }
                Text(
                    artwork.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IumTextSecondary,
                    maxLines = 3,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(IumBrandSoft)
                            .clickable(onClick = onAudio),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Headphones, contentDescription = null, tint = IumBrand, modifier = Modifier.size(18.dp))
                            Text("해설 듣기", style = MaterialTheme.typography.labelLarge, color = IumBrand)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(IumBrand)
                            .clickable(onClick = onDetail),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("상세 보기", style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MuseumArtworkImage(artwork: ArtworkUi) {
    val context = LocalContext.current
    val imageUrl = remember(artwork.imageUrl) { museumThumbnailUrl(artwork.imageUrl) }
    val imageRequest = remember(imageUrl) {
        ImageRequest.Builder(context)
            .data(imageUrl)
            .crossfade(true)
            .setHeader("User-Agent", "Mozilla/5.0")
            .setHeader("Referer", "https://www.museum.go.kr/")
            .build()
    }

    SubcomposeAsyncImage(
        model = imageRequest,
        contentDescription = artwork.title,
        modifier = Modifier
            .fillMaxWidth()
            .height(214.dp),
        contentScale = ContentScale.Crop,
    ) {
        when (painter.state) {
            is AsyncImagePainter.State.Success -> SubcomposeAsyncImageContent()
            is AsyncImagePainter.State.Error -> ImageStateLabel("이미지를 불러오지 못했습니다")
            else -> ImageStateLabel("이미지 불러오는 중")
        }
    }
}

@Composable
private fun ImageStateLabel(text: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(IumSurfaceMuted),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = IumTextTertiary)
    }
}

private fun museumThumbnailUrl(imageUrl: String): String {
    if (!imageUrl.startsWith("https://www.museum.go.kr/relic_image/")) {
        return imageUrl
    }
    val fileNameStart = imageUrl.lastIndexOf('/')
    if (fileNameStart < 0) {
        return imageUrl
    }
    val directory = imageUrl.substring(0, fileNameStart)
    val fileName = imageUrl.substring(fileNameStart + 1)
    if (directory.endsWith("/700")) {
        return imageUrl
    }
    return "$directory/700/$fileName"
}
