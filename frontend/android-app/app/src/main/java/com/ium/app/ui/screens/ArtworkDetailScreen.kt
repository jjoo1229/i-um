package com.ium.app.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.data.ArtworkUi
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.ExplanationMode
import com.ium.app.data.GoodsUi
import com.ium.app.data.IumApiClient
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumChipTabs
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun ArtworkDetailScreen(
    repository: DemoIumRepository,
    artworkId: String,
    fromNfc: Boolean,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val apiClient = remember { IumApiClient() }
    val scope = rememberCoroutineScope()
    var loadedArtwork by remember(artworkId) { mutableStateOf(repository.remoteArtwork(artworkId)) }
    var isArtworkLoading by remember(artworkId) { mutableStateOf(loadedArtwork == null) }

    LaunchedEffect(artworkId) {
        if (loadedArtwork == null) {
            isArtworkLoading = true
            runCatching {
                withContext(Dispatchers.IO) { apiClient.fetchArtworks() }
            }.onSuccess { remoteArtworks ->
                repository.replaceRemoteArtworks(remoteArtworks)
                loadedArtwork = repository.remoteArtwork(artworkId)
            }
            isArtworkLoading = false
        }
    }

    val artwork = loadedArtwork
    if (artwork == null) {
        ArtworkUnavailableScreen(
            artworkId = artworkId,
            isLoading = isArtworkLoading,
            onBack = onBack,
        )
        return
    }

    var relatedGoods by remember(artwork.id) { mutableStateOf(repository.goodsForArtwork(artwork.id)) }
    var isBookmarked by remember(artwork.id) { mutableStateOf(repository.isNfcTagged(artwork.id)) }
    var showImageViewer by remember(artwork.id) { mutableStateOf(false) }

    LaunchedEffect(artwork.id) {
        repository.tagArtwork(artwork.id)
        isBookmarked = true
        relatedGoods = repository.goodsForArtwork(artwork.id)
        runCatching {
            withContext(Dispatchers.IO) { apiClient.recordArtworkView(repository.currentUserId, artwork.id) }
        }
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchGoodsForArtwork(artwork.id) }
        }.onSuccess { goods ->
            val displayGoods = goods.map { it.copy(artworkId = artwork.id) }
            repository.cacheGoodsForArtwork(artwork.id, displayGoods)
            relatedGoods = displayGoods
        }
    }

    var tabIndex by remember { mutableIntStateOf(0) }
    val modes = ExplanationMode.entries.filter { it != ExplanationMode.FOREIGN }
    val selectedMode = modes[tabIndex]
    var aiExplanation by remember(artwork.id, selectedMode) {
        mutableStateOf(repository.cachedAiExplanation(artwork.id, selectedMode).orEmpty())
    }
    var isAiExplanationLoading by remember(artwork.id, selectedMode) {
        mutableStateOf(aiExplanation.isBlank())
    }
    var aiExplanationError by remember(artwork.id, selectedMode) { mutableStateOf<String?>(null) }
    var suggestedQuestions by remember(artwork.id, selectedMode) {
        mutableStateOf(repository.cachedSuggestedQuestions(artwork.id, selectedMode) ?: emptyList())
    }
    var isSuggestedQuestionsLoading by remember(artwork.id, selectedMode) { mutableStateOf(false) }
    val metadataRows = remember(artwork) { artwork.metadataRows() }

    LaunchedEffect(artwork.id, selectedMode) {
        val cachedExplanation = repository.cachedAiExplanation(artwork.id, selectedMode)
        if (cachedExplanation != null) {
            aiExplanation = cachedExplanation
            isAiExplanationLoading = false
            aiExplanationError = null
            return@LaunchedEffect
        }

        aiExplanation = ""
        aiExplanationError = null
        isAiExplanationLoading = true
        runCatching {
            withContext(Dispatchers.IO) {
                apiClient.fetchAiExplanation(artwork.id, selectedMode).content
            }
        }.onSuccess { content ->
            val trimmed = content.trim()
            aiExplanation = trimmed
            if (trimmed.isNotBlank()) {
                repository.cacheAiExplanation(artwork.id, selectedMode, trimmed)
            } else {
                aiExplanationError = "AI 해설을 아직 생성하지 못했습니다."
            }
        }.onFailure { error ->
            aiExplanationError = error.message ?: "AI 해설을 불러오지 못했습니다."
        }
        isAiExplanationLoading = false
    }

    LaunchedEffect(artwork.id, selectedMode) {
        val cachedQuestions = repository.cachedSuggestedQuestions(artwork.id, selectedMode)
        if (cachedQuestions != null) {
            suggestedQuestions = cachedQuestions
            isSuggestedQuestionsLoading = false
            return@LaunchedEffect
        }

        suggestedQuestions = emptyList()
        isSuggestedQuestionsLoading = true
        runCatching {
            withContext(Dispatchers.IO) {
                apiClient.fetchSuggestedQuestions(artwork.id, selectedMode).questions
            }
        }.onSuccess { questions ->
            if (questions.isNotEmpty()) {
                suggestedQuestions = questions
                repository.cacheSuggestedQuestions(artwork.id, selectedMode, questions)
            }
        }
        isSuggestedQuestionsLoading = false
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 100.dp),
    ) {
        item {
            IumDetailTopBar(
                title = "작품 상세",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onNavigate(Screen.ArtworkNote.route(artwork.id)) }) {
                        Icon(Icons.Default.EditNote, contentDescription = "감상 메모", tint = IumBrand)
                    }
                    IconButton(
                        onClick = {
                            isBookmarked = repository.toggleArtworkBookmark(artwork.id)
                            val saved = isBookmarked
                            scope.launch {
                                runCatching {
                                    withContext(Dispatchers.IO) {
                                        if (saved) {
                                            apiClient.recordArtworkView(repository.currentUserId, artwork.id)
                                        } else {
                                            apiClient.deleteArtworkView(repository.currentUserId, artwork.id)
                                        }
                                    }
                                }
                            }
                        },
                    ) {
                        Icon(
                            if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isBookmarked) "저장 해제" else "저장",
                            tint = IumBrand,
                        )
                    }
                },
            )
        }
        item {
            Box(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                IumOutlinedCard {
                    Box {
                        AsyncImage(
                            model = artwork.imageUrl,
                            contentDescription = artwork.title,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(380.dp)
                                .clickable { showImageViewer = true },
                            contentScale = ContentScale.Crop,
                        )
                        IconButton(
                            onClick = { onNavigate(Screen.Audio.route(artwork.id)) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(IumBrand),
                        ) {
                            Icon(Icons.Default.Headphones, contentDescription = "음성 해설", tint = Color.White)
                        }
                    }
                }
            }
        }
        item {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(artwork.artist.uppercase(), style = MaterialTheme.typography.labelSmall)
                Text(artwork.title, style = MaterialTheme.typography.displayLarge)
                Text(artwork.subtitleTitle(), style = MaterialTheme.typography.bodyLarge, color = IumTextSecondary)
                Column(Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = IumBorderSubtle)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        metadataRows.forEach { row ->
                            MetaCell(row.label, row.value)
                        }
                        CollapsibleOriginalDescription(artwork.summary)
                    }
                    HorizontalDivider(color = IumBorderSubtle)
                }
                IumChipTabs(modes.map { it.label }, tabIndex) { tabIndex = it }
                AiExplanationContent(
                    text = aiExplanation,
                    isLoading = isAiExplanationLoading,
                    errorMessage = aiExplanationError,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
        }
        item {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 32.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("AI Guide", style = MaterialTheme.typography.labelSmall)
                        Text("추천 질문", style = MaterialTheme.typography.displayMedium)
                    }
                }
                IumOutlinedCard(modifier = Modifier.padding(top = 12.dp)) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (isSuggestedQuestionsLoading) {
                            SuggestedQuestionSkeleton()
                        } else {
                            suggestedQuestions.take(3).forEach { q ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(1.dp, IumBorderSubtle, RoundedCornerShape(6.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                ) {
                                    Text(q, style = MaterialTheme.typography.labelSmall, color = IumTextSecondary)
                                }
                            }
                        }
                        IumPrimaryButton(
                            text = "질문하기",
                            onClick = { onNavigate(Screen.Chat.route(artwork.id, modes[tabIndex].name)) },
                        )
                    }
                }
            }
        }
        if (relatedGoods.isNotEmpty()) {
            item {
                Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    Text("Museum Goods", style = MaterialTheme.typography.labelSmall)
                    Text("관련 굿즈", style = MaterialTheme.typography.displayMedium)
                    Text(
                        "작품과 연결된 뮤지엄샵 굿즈를 추천해요.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp, bottom = 8.dp),
                    )
                }
            }
            item {
                RelatedGoodsRail(relatedGoods, repository, onNavigate)
            }
        }
    }

    if (showImageViewer) {
        ArtworkImageViewer(
            imageUrl = artwork.imageUrl,
            title = artwork.title,
            onDismiss = { showImageViewer = false },
        )
    }
}


@Composable
private fun ArtworkImageViewer(
    imageUrl: String,
    title: String,
    onDismiss: () -> Unit,
) {
    var scale by remember(imageUrl) { mutableStateOf(1f) }
    var offset by remember(imageUrl) { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f)),
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = title,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        translationX = offset.x
                        translationY = offset.y
                    }
                    .pointerInput(imageUrl) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                }
                            },
                        )
                    }
                    .pointerInput(imageUrl) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val nextScale = (scale * zoom).coerceIn(1f, 5f)
                            scale = nextScale
                            offset = if (nextScale == 1f) {
                                Offset.Zero
                            } else {
                                offset + pan
                            }
                        }
                    },
                contentScale = ContentScale.Fit,
            )
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(18.dp)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f)),
            ) {
                Icon(Icons.Default.Close, contentDescription = "닫기", tint = Color.White)
            }
        }
    }
}

@Composable
private fun AiExplanationContent(
    text: String,
    isLoading: Boolean,
    errorMessage: String?,
    modifier: Modifier = Modifier,
) {
    when {
        isLoading -> AiExplanationSkeleton(modifier)
        errorMessage != null -> Text(
            errorMessage,
            style = MaterialTheme.typography.bodyLarge,
            color = IumTextSecondary,
            modifier = modifier,
        )
        text.isNotBlank() -> Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = IumTextPrimary,
            modifier = modifier,
        )
    }
}

@Composable
private fun SuggestedQuestionSkeleton() {
    val brush = rememberArtworkSkeletonBrush()
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(brush),
            )
        }
    }
}

@Composable
private fun AiExplanationSkeleton(modifier: Modifier = Modifier) {
    val brush = rememberArtworkSkeletonBrush()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        repeat(4) { index ->
            Box(
                modifier = Modifier
                    .fillMaxWidth(if (index == 3) 0.64f else 1f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(brush),
            )
        }
    }
}

@Composable
private fun rememberArtworkSkeletonBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "artworkAiSkeleton")
    val translate by transition.animateFloat(
        initialValue = -350f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart,
        ),
        label = "artworkAiSkeletonTranslate",
    )
    return Brush.linearGradient(
        colors = listOf(
            IumSurfaceMuted,
            IumSurfaceMuted.copy(alpha = 0.45f),
            IumSurfaceMuted,
        ),
        start = Offset(translate, 0f),
        end = Offset(translate + 350f, 350f),
    )
}

@Composable
private fun CollapsibleOriginalDescription(description: String) {
    if (description.isBlank()) return

    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "설명",
                style = MaterialTheme.typography.labelSmall,
                color = IumTextTertiary,
            )
            Icon(
                if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "설명 접기" else "설명 펼치기",
                tint = IumTextTertiary,
                modifier = Modifier.size(20.dp),
            )
        }
        if (expanded) {
            Text(
                description,
                style = MaterialTheme.typography.bodyMedium,
                color = IumTextSecondary,
            )
        }
    }
}

@Composable
private fun ArtworkUnavailableScreen(
    artworkId: String,
    isLoading: Boolean,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(
            title = "\uC791\uD488 \uC0C1\uC138",
            onBack = onBack,
        )
        IumOutlinedCard(
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 24.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    if (isLoading) "\uC791\uD488 \uC815\uBCF4\uB97C \uBD88\uB7EC\uC624\uB294 \uC911\uC785\uB2C8\uB2E4" else "\uC791\uD488 \uC815\uBCF4\uB97C \uCC3E\uC744 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4",
                    style = MaterialTheme.typography.titleLarge,
                    color = IumTextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    "\uC791\uD488 ID: $artworkId",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IumTextSecondary,
                )
            }
        }
    }
}

@Composable
private fun MetaCell(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            label,
            modifier = Modifier.width(72.dp),
            style = MaterialTheme.typography.labelSmall,
            color = IumTextTertiary,
        )
        Text(
            value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge,
            color = IumTextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun ArtworkUi.metadataRows(): List<MetadataRow> {
    if (source.isNullOrBlank()) {
        return listOf(
            MetadataRow("제작 연도", year),
            MetadataRow("재료", material),
            MetadataRow("전시 위치", location),
        )
    }

    return buildList {
        englishTitle?.let { add(MetadataRow("영문명", it)) }
        period?.let { add(MetadataRow("국적/시대", it)) }
        materialDetail?.let { add(MetadataRow("재질", it)) }
        category?.let { add(MetadataRow("분류", it)) }
        excavationPlace?.let { add(MetadataRow("출토지", it)) }
        sizing?.let { add(MetadataRow("크기", it)) }
    }.ifEmpty {
        listOf(
            MetadataRow("소장 기관", location),
            MetadataRow("크기", sizing ?: material),
        )
    }
}

private fun ArtworkUi.subtitleTitle(): String = hanjaTitle ?: titleEn

private data class MetadataRow(val label: String, val value: String)

@Composable
private fun RelatedGoodsRail(goodsItems: List<GoodsUi>, repository: DemoIumRepository, onNavigate: (String) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 8.dp),
    ) {
        items(goodsItems) { goods ->
            RelatedGoodsCard(goods, repository, onNavigate)
        }
    }
}

@Composable
private fun RelatedGoodsCard(goods: GoodsUi, repository: DemoIumRepository, onNavigate: (String) -> Unit) {
    val apiClient = remember { IumApiClient() }
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier
            .width(132.dp)
            .clickable { onNavigate(Screen.GoodsDetail.route(goods.id)) },
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            AsyncImage(
                model = goods.imageUrl,
                contentDescription = goods.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop,
            )
            IconButton(
                onClick = {
                    repository.toggleLike(goods.id)
                    val liked = repository.isLiked(goods.id)
                    scope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) {
                                apiClient.setGoodsLiked(repository.currentUserId, goods.id, liked)
                            }
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(28.dp)
                    .clip(CircleShape)
//                    .background(Color.White.copy(alpha = 0.9f)),
            ) {
                Icon(
                    if (repository.isLiked(goods.id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "찜",
                    tint = IumBrand,
                    modifier = Modifier.size(15.dp),
                )
            }
        }
        Text(goods.name, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary, maxLines = 2)
        Text("%,d원".format(goods.price), style = MaterialTheme.typography.labelSmall, color = IumBrand)
    }
}
