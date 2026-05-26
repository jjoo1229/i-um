package com.ium.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.data.DemoImages
import com.ium.app.data.DemoIumRepository
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumBorder
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumKakao
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumBrandHeader
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton
import com.ium.app.ui.components.LoginCloseButton

@Composable
fun MyPageScreen(repository: DemoIumRepository, onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        IumBrandHeader(
            onActionClick = {},
            actionIcon = Icons.Default.Settings,
            actionLabel = "설정",
        )
        LazyColumn(contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                IumOutlinedCard {
                    Column(Modifier.padding(20.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(IumBrandSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Default.Person, null, tint = IumBrand, modifier = Modifier.size(32.dp))
                            }
                            Column {
                                Text("관람객", style = MaterialTheme.typography.labelSmall)
                                Text(
                                    if (repository.isLoggedIn) "이음 회원" else "로그인이 필요해요",
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                                )
                                Text(
                                    if (repository.isLoggedIn) "관람 기록과 장바구니가 동기화됩니다."
                                    else "관람 기록과 장바구니를 저장하려면 로그인해 주세요.",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                        if (!repository.isLoggedIn) {
                            IumPrimaryButton(
                                text = "로그인하고 이어보기",
                                onClick = { onNavigate(Screen.Login.route) },
                                modifier = Modifier.padding(top = 16.dp),
                            )
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 20.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            StatCell("${repository.viewingRecords.size}", "관람 작품")
                            StatCell("0", "감상 메모")
                            StatCell("${repository.cartItems().size}", "예약 굿즈")
                            StatCell("${repository.likedGoods().size}", "찜한 굿즈")
                        }
                        Text(
                            "비회원 기록은 이 기기에서만 임시로 보관됩니다.",
                            style = MaterialTheme.typography.labelSmall,
                            color = IumBrand,
                            modifier = Modifier
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(IumBrandSoft.copy(alpha = 0.6f))
                                .padding(12.dp),
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MyQuickCard(
                        modifier = Modifier.weight(1f),
                        title = "장바구니",
                        subtitle = "저장하려면 로그인",
                        icon = Icons.Default.ShoppingBag,
                        onClick = { onNavigate(Screen.Cart.route) },
                    )
                    MyQuickCard(
                        modifier = Modifier.weight(1f),
                        title = "찜한 굿즈",
                        subtitle = "계정 저장은 로그인",
                        icon = Icons.Default.Favorite,
                        onClick = { onNavigate(Screen.LikedGoods.route) },
                    )
                }
            }
            item {
                Text("최근 관람", style = MaterialTheme.typography.displayMedium)
            }
            item {
                val artwork = repository.artwork("water-lilies")
                IumOutlinedCard(onClick = { onNavigate(Screen.History.route) }) {
                    Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        AsyncImage(
                            model = artwork.imageUrl,
                            contentDescription = artwork.title,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(Modifier.weight(1f)) {
                            Text(artwork.title, fontWeight = FontWeight.SemiBold)
                            Text("오늘 14:32 · AI 해설 완료", style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
                            Text("로그인하면 이 기록을 계정에 저장하고 다른 기기에서도 이어볼 수 있어요.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item {
                Text("설정", style = MaterialTheme.typography.displayMedium)
            }
            item {
                IumOutlinedCard {
                    Column {
                        SettingsRow("알림 설정")
                        SettingsRow("해설 언어", trailing = "한국어")
                        SettingsRow("서비스 이용약관", showDivider = false)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsRow(title: String, trailing: String? = null, showDivider: Boolean = true) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            if (trailing != null) {
                Text(trailing, style = MaterialTheme.typography.bodyMedium, color = IumTextTertiary)
            } else {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = IumTextTertiary)
            }
        }
        if (showDivider) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(IumBorderSubtle),
            )
        }
    }
}

@Composable
private fun StatCell(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.displayMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize))
        Text(label, style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
    }
}

@Composable
private fun MyQuickCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
) {
    IumOutlinedCard(modifier = modifier, onClick = onClick) {
        Column(Modifier.padding(16.dp)) {
            Icon(icon, null, tint = IumBrand)
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 12.dp))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
        }
    }
}

@Composable
fun LoginScreen(onClose: () -> Unit, onLogin: () -> Unit, onBrowse: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 48.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("이음", style = MaterialTheme.typography.displayMedium)
                Text("I-um", style = MaterialTheme.typography.labelSmall)
            }
            LoginCloseButton(onClose)
        }
        IumOutlinedCard(modifier = Modifier.padding(top = 24.dp)) {
            Box {
                AsyncImage(
                    model = DemoImages.LOGIN_HERO,
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    contentScale = ContentScale.Crop,
                )
                Column(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, IumBrandDark.copy(alpha = 0.86f))))
                        .padding(20.dp),
                ) {
                    Text("Save Your Visit", style = MaterialTheme.typography.labelSmall, color = IumBrandSoft)
                    Text(
                        "관람 기록을 이어서 보려면\n로그인해 주세요",
                        style = MaterialTheme.typography.displayMedium,
                        color = Color.White,
                    )
                }
            }
        }
        Text(
            "전시 둘러보기와 NFC 태깅은 바로 사용할 수 있어요. 마이페이지, 관람 기록 동기화, 장바구니 저장이 필요할 때만 로그인하면 됩니다.",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 20.dp),
        )
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(IumKakao)
                .clickable(onClick = onLogin),
            contentAlignment = Alignment.Center,
        ) {
            Text("카카오로 시작하기", style = MaterialTheme.typography.labelLarge, color = Color(0xFF191600))
        }
        IumPrimaryButton(text = "이메일로 시작하기", onClick = onLogin, modifier = Modifier.padding(top = 12.dp), filled = false)
        IumPrimaryButton(text = "Google로 시작하기", onClick = onLogin, modifier = Modifier.padding(top = 12.dp), filled = false)
        IumPrimaryButton(text = "둘러보기 계속하기", onClick = onBrowse, modifier = Modifier.padding(top = 20.dp), filled = false)
    }
}

@Composable
fun ViewingHistoryScreen(
    repository: DemoIumRepository,
    onBack: () -> Unit,
    onArtwork: (String) -> Unit,
    onNote: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(
            title = "관람 기록",
            onBack = onBack,
            actions = {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Search, contentDescription = "검색", tint = IumBrand)
                }
            },
        )
        LazyColumn(
            contentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                IumOutlinedCard {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("My Archive", style = MaterialTheme.typography.labelSmall)
                        Text("오늘의 전시 기록", style = MaterialTheme.typography.displayMedium)
                        Text(
                            "NFC 태그로 열어본 작품과 북마크한 작품이 함께 저장됩니다. 다시 해설을 듣거나 감상 메모를 남길 수 있어요.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(IumBorderSubtle),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ArchiveStat("3", "태깅 작품")
                            ArchiveStat("2", "해설 완료")
                            ArchiveStat("1", "메모")
                            ArchiveStat("2", "북마크")
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArchiveFilterChip("전체", selected = false)
                    ArchiveFilterChip("오늘", selected = true)
                    ArchiveFilterChip("북마크", selected = false)
                    ArchiveFilterChip("메모", selected = false)
                }
            }
            items(repository.viewingRecords) { record ->
                val artwork = repository.artwork(record.artworkId)
                IumOutlinedCard {
                    Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        AsyncImage(
                            model = artwork.imageUrl,
                            contentDescription = artwork.title,
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text(artwork.title, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                                    Text(
                                        "${artwork.artist} · ${if (record.taggedAt.startsWith("방금")) "오늘" else record.taggedAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IumTextTertiary,
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    StatusPill("북마크", filled = true)
                                    if (record.hasNote) StatusPill("메모", filled = false)
                                }
                            }
                            Text(
                                if (record.hasNote) {
                                    "물 위의 빛을 따라 시선이 천천히 움직인다. 가까이서 본 붓질이 멀리서 연못으로 바뀌..."
                                } else {
                                    "작품 상세에서 저장한 항목입니다. 나중에 다시 보거나 현장에서 이어서 해설을 들을 수..."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = IumTextSecondary,
                                maxLines = 2,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                ArchiveActionButton("상세 보기", filled = false, modifier = Modifier.weight(1f)) {
                                    onArtwork(record.artworkId)
                                }
                                ArchiveActionButton(if (record.hasNote) "메모 보기" else "메모 작성", filled = true, modifier = Modifier.weight(1f)) {
                                    onNote(record.artworkId)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchiveStat(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge, color = IumBrand)
        Text(label, style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
    }
}

@Composable
private fun ArchiveFilterChip(label: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) IumBrand else IumSurface)
            .border(1.dp, if (selected) IumBrand else IumBorder, RoundedCornerShape(50))
            .padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White else IumBrand)
    }
}

@Composable
private fun StatusPill(label: String, filled: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (filled) IumBrandSoft.copy(alpha = 0.75f) else IumSurfaceMuted)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (filled) {
            Icon(Icons.Default.Bookmark, contentDescription = null, tint = IumBrand, modifier = Modifier.size(12.dp))
        }
        Text(label, style = MaterialTheme.typography.labelSmall, color = IumBrand)
    }
}

@Composable
private fun ArchiveActionButton(text: String, filled: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(50))
            .background(if (filled) IumBrand else IumSurface)
            .border(1.dp, IumBrand, RoundedCornerShape(50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = if (filled) Color.White else IumBrand)
    }
}

@Composable
fun LikedGoodsScreen(repository: DemoIumRepository, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(
            title = "찜한 굿즈",
            onBack = onBack,
            actions = {
                Box(contentAlignment = Alignment.Center) {
                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.ShoppingBag, contentDescription = "장바구니", tint = IumBrand)
                    }
                    val count = repository.cartItems().sumOf { it.quantity }
                    if (count > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 6.dp, end = 4.dp)
                                .clip(CircleShape)
                                .background(IumBrand)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(count.toString(), style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            },
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 112.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            item(span = { GridItemSpan(2) }) {
                IumOutlinedCard {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Saved Goods", style = MaterialTheme.typography.labelSmall)
                        Text("마음에 담아둔 뮤지엄 굿즈", style = MaterialTheme.typography.displayMedium)
                        Text(
                            "작품을 보며 하트로 표시한 굿즈를 한곳에 모았습니다. 전시장 픽업 예약이나 배송 결제로 바로 이어갈 수 있어요.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(IumBrandSoft.copy(alpha = 0.55f))
                        .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, tint = IumBrand, modifier = Modifier.size(20.dp))
                    Text(
                        "현재 이 기기에 저장된 찜 목록입니다. 로그인하면 계정에 동기화되어 다른 기기에서도 이어볼 수 있어요.",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item(span = { GridItemSpan(2) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ArchiveFilterChip("전체 ${repository.likedGoods().size}", selected = true)
                    ArchiveFilterChip("최근 찜한순", selected = false)
                    ArchiveFilterChip("픽업 가능", selected = false)
                    ArchiveFilterChip("배송 가능", selected = false)
                }
            }
            items(repository.likedGoods()) { goods ->
                val artwork = repository.artwork(goods.artworkId)
                Column {
                    Box {
                        AsyncImage(
                            model = goods.imageUrl,
                            contentDescription = goods.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(178.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onNavigate(Screen.GoodsDetail.route(goods.id)) },
                            contentScale = ContentScale.Crop,
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.88f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Text(artwork.title, style = MaterialTheme.typography.labelSmall, color = IumBrand)
                        }
                        IconButton(
                            onClick = { repository.toggleLike(goods.id) },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f)),
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = "찜 해제", tint = IumBrand)
                        }
                    }
                    Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            goods.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = IumTextPrimary,
                            maxLines = 2,
                            modifier = Modifier.clickable { onNavigate(Screen.GoodsDetail.route(goods.id)) },
                        )
                        Text("추천 출처: ${goods.reason}", style = MaterialTheme.typography.labelSmall, color = IumTextTertiary, maxLines = 1)
                        Text("%,d원".format(goods.price), style = MaterialTheme.typography.labelLarge, color = IumBrand)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(IumBrand)
                                .clickable { repository.addCart(goods.id) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("장바구니 담기", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}
