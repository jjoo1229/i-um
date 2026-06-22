package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Nfc
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.GoodsUi
import com.ium.app.data.IumApiClient
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumOak
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.GalleryHeroBackground
import com.ium.app.ui.components.IumBrandHeader
import com.ium.app.ui.components.IumOutlinedCard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun HomeScreen(
    repository: DemoIumRepository,
    onNavigate: (String) -> Unit,
) {
    val exhibition = repository.currentExhibition
    val apiClient = remember { IumApiClient() }
    val featuredArtwork = repository.featuredArtwork()

    LaunchedEffect(Unit) {
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchArtworks() }
        }.onSuccess { remoteArtworks ->
            repository.replaceRemoteArtworks(remoteArtworks)
        }
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchGoods() }
        }.onSuccess { remoteGoods ->
            repository.replaceRemoteGoods(remoteGoods)
        }
    }

    Column(Modifier.fillMaxSize()) {
        IumBrandHeader(
            onMenuClick = {},
            onActionClick = {},
            actionIcon = Icons.Default.Search,
            actionLabel = "검색",
        )
        LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
            item {
                Box(Modifier.fillMaxWidth().height(492.dp)) {
                    GalleryHeroBackground(Modifier.fillMaxSize())
                    Column(
                        Modifier
                            .align(Alignment.BottomStart)
                            .padding(24.dp),
                    ) {
                        Text(
                            "${exhibition.venue} · ${exhibition.period}",
                            style = MaterialTheme.typography.labelSmall,
                            color = IumBrandSoft,
                        )
                        Text(
                            exhibition.title,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White,
                            modifier = Modifier.padding(top = 12.dp),
                        )
                        Text(
                            exhibition.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.84f),
                            modifier = Modifier.padding(top = 12.dp),
                        )
                        Row(
                            Modifier.padding(top = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(IumSurface)
                                    .clickable { onNavigate(Screen.Artwork.route(featuredArtwork.id)) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Text("전시 보기", color = IumBrand, style = MaterialTheme.typography.labelLarge)
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.1f))
                                    .clickable { onNavigate(Screen.NfcGuide.route) }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Nfc, null, tint = Color.White, modifier = Modifier.size(20.dp))
                                    Text(" NFC 태그", color = Color.White, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }
            item {
                IumOutlinedCard(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                ) {
                    Row(Modifier.padding(20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(50))
                                .background(IumBrandSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Nfc, null, tint = IumBrand)
                        }
                        Column {
                            Text("NFC START", style = MaterialTheme.typography.labelSmall)
                            Text(
                                "작품 옆 NFC로 바로 시작",
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                            )
                            Text(
                                "작품 앞에서 태그하면 해설, 음성 도슨트, 질문하기, 관련 굿즈까지 한 번에 이어집니다.",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 8.dp),
                            )
                        }
                    }
                }
            }
            item {
                SectionHeader(
                    title = "오늘의 대표 작품",
                    action = "더 보기",
                    onAction = { onNavigate(Screen.Artworks.route) },
                )
            }
            item {
                FeaturedArtworkCard(repository, onNavigate)
            }
            if (!repository.hasRemoteArtworks()) {
                item {
                    SectionHeader(
                        title = "작품과 연결된 굿즈",
                        action = "전체 보기",
                        onAction = { onNavigate(Screen.Goods.route) },
                        modifier = Modifier.padding(top = 24.dp),
                    )
                }
                item {
                    GoodsRail(repository.goodsForArtwork("water-lilies"), onNavigate)
                }
            }
            item {
                Row(
                    Modifier
                        .padding(horizontal = 24.dp, vertical = 24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(IumSurfaceMuted)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Person, null, tint = IumBrand, modifier = Modifier.size(22.dp))
                    Text(
                        "로그인 없이 전시와 작품을 둘러볼 수 있어요. 관람 기록 저장, 마이페이지, 구매 예약 시점에만 로그인을 안내합니다.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IumTextSecondary,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    action: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .padding(horizontal = 24.dp)
            .then(modifier)
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.displayMedium)
        Text(
            action,
            style = MaterialTheme.typography.labelLarge,
            color = IumBrand,
            modifier = Modifier.clickable(onClick = onAction),
        )
    }
}

@Composable
private fun FeaturedArtworkCard(repository: DemoIumRepository, onNavigate: (String) -> Unit) {
    val artwork = repository.featuredArtwork()
    IumOutlinedCard(
        modifier = Modifier
            .padding(horizontal = 24.dp, vertical = 12.dp)
            .fillMaxWidth(),
    ) {
        Column {
            AsyncImage(
                model = artwork.imageUrl,
                contentDescription = artwork.title,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(208.dp)
                    .clickable { onNavigate(Screen.Artwork.route(artwork.id)) },
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.padding(18.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(artwork.title, style = MaterialTheme.typography.displayMedium)
                        Text(
                            "${artwork.artist}, ${artwork.year} · ${artwork.material}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = IumTextSecondary,
                            modifier = Modifier.padding(top = 2.dp),
                        )
                    }
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(50))
                            .background(IumOak.copy(alpha = 0.45f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("추천 작품", style = MaterialTheme.typography.labelSmall, color = IumBrand)
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp)
                        .background(Color.Transparent),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(IumBrand)
                            .clickable { onNavigate(Screen.Audio.route(artwork.id)) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Default.Headphones, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Text("해설 듣기", color = Color.White, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(IumSurface)
                            .clickable { onNavigate(Screen.Artwork.route(artwork.id)) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = IumBrand, modifier = Modifier.size(18.dp))
                            Text("상세 보기", color = IumBrand, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GoodsRail(goods: List<GoodsUi>, onNavigate: (String) -> Unit) {
    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        goods.forEach { item ->
            Column(
                modifier = Modifier
                    .width(190.dp)
                    .clickable { onNavigate(Screen.Goods.route) },
            ) {
                AsyncImage(
                    model = item.imageUrl,
                    contentDescription = item.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
                Text(
                    item.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 12.dp),
                    maxLines = 2,
                )
                Text("${item.price}원", style = MaterialTheme.typography.labelLarge, color = IumBrand)
                Text("추천 출처: 수련", style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
            }
        }
    }
}
