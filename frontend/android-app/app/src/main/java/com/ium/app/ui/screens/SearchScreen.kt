package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.data.ArtworkUi
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.IumApiClient
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBackground
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumOutlinedCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SearchScreen(
    repository: DemoIumRepository,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val apiClient = remember { IumApiClient() }
    var query by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoading = true
        errorMessage = null
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchArtworks() }
        }.onSuccess(repository::replaceRemoteArtworks)
            .onFailure { errorMessage = it.message ?: "검색 데이터를 불러오지 못했습니다." }
        isLoading = false
    }

    val normalizedQuery = query.searchKey()
    val artworks = repository.artworks()
        .mapIndexed { index, artwork -> SearchRankedArtwork(artwork, artwork.searchScore(normalizedQuery), index) }
        .filter { normalizedQuery.isBlank() || it.score > 0 }
        .sortedWith(
            compareByDescending<SearchRankedArtwork> { it.score }
                .thenBy { it.originalIndex },
        )
        .map { it.artwork }
        .take(if (normalizedQuery.isBlank()) 6 else 30)
    val hasResults = artworks.isNotEmpty()

    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(title = "검색", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                SearchField(
                    value = query,
                    onValueChange = { query = it },
                    onClear = { query = "" },
                    modifier = Modifier.padding(top = 20.dp),
                )
            }
            if (isLoading) {
                item {
                    Text("검색 데이터를 불러오는 중입니다.", style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
                }
            }
            errorMessage?.let { message ->
                item {
                    Text(message, style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
                }
            }
            if (!isLoading && !hasResults) {
                item {
                    EmptySearchResult()
                }
            }
            if (artworks.isNotEmpty()) {
                item { SearchSectionTitle("작품", artworks.size) }
                items(artworks, key = { "artwork-${it.id}" }) { artwork ->
                    ArtworkSearchRow(
                        artwork = artwork,
                        onClick = { onNavigate(Screen.Artwork.route(artwork.id)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = IumTextPrimary),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(IumSurfaceMuted),
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.Search, contentDescription = null, tint = IumBrand, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(10.dp))
                Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (value.isBlank()) {
                        Text("작품명, 작가, 재질 검색", style = MaterialTheme.typography.bodyLarge, color = IumTextTertiary)
                    }
                    innerTextField()
                }
                if (value.isNotBlank()) {
                    IconButton(onClick = onClear) {
                        Icon(Icons.Default.Close, contentDescription = "검색어 지우기", tint = IumTextTertiary)
                    }
                }
            }
        },
    )
}

@Composable
private fun SearchSectionTitle(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.displayMedium, color = IumTextPrimary)
        Text("${count}개", style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
    }
}

@Composable
private fun ArtworkSearchRow(artwork: ArtworkUi, onClick: () -> Unit) {
    SearchResultRow(
        imageUrl = artwork.imageUrl,
        title = artwork.title,
        subtitle = listOf(artwork.artist, artwork.period ?: artwork.year).filter { it.isNotBlank() }.joinToString(" · "),
        body = artwork.summary,
        badge = "작품",
        onClick = onClick,
    )
}

@Composable
private fun SearchResultRow(
    imageUrl: String,
    title: String,
    subtitle: String,
    body: String,
    badge: String,
    onClick: () -> Unit,
) {
    IumOutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(width = 86.dp, height = 86.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(IumSurfaceMuted),
                contentAlignment = Alignment.Center,
            ) {
                if (imageUrl.isBlank()) {
                    Text("이미지", style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
                } else {
                    AsyncImage(
                        model = imageUrl,
                        contentDescription = title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(IumBrandSoft)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        Text(badge, style = MaterialTheme.typography.labelSmall, color = IumBrand)
                    }
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = IumTextTertiary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(title, style = MaterialTheme.typography.titleMedium, color = IumTextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun EmptySearchResult() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(IumBackground)
            .padding(vertical = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("검색 결과가 없습니다.", style = MaterialTheme.typography.bodyLarge, color = IumTextSecondary)
    }
}

private data class SearchRankedArtwork(
    val artwork: ArtworkUi,
    val score: Int,
    val originalIndex: Int,
)

private fun ArtworkUi.searchScore(query: String): Int {
    if (query.isBlank()) return 0
    return when {
        listOf(title, titleEn, hanjaTitle).any { it.matchesSearchKey(query) } -> 50
        artist.matchesSearchKey(query) -> 40
        listOf(material, materialDetail).any { it.matchesSearchKey(query) } -> 30
        period.matchesSearchKey(query) || year.matchesSearchKey(query) -> 20
        listOf(summary, category, excavationPlace, location, originalMetadata).any { it.matchesSearchKey(query) } -> 10
        else -> 0
    }
}

private fun String?.matchesSearchKey(query: String): Boolean =
    this?.searchKey()?.contains(query) == true

private fun String.searchKey(): String =
    trim().lowercase().replace("\\s+".toRegex(), "")
