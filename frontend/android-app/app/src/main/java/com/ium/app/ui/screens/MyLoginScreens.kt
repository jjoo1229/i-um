package com.ium.app.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.ium.app.data.CartDeliveryMethod
import com.ium.app.data.CartItemUi
import com.ium.app.data.DemoImages
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.GoodsUi
import com.ium.app.data.IumApiClient
import com.ium.app.data.PendingOrderUi
import com.ium.app.data.ViewingRecordUi
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBackground
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumBorder
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumError
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumConfirmDialog
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton
import com.ium.app.ui.components.LoginCloseButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class UserDataSnapshot(
    val viewingRecords: List<ViewingRecordUi>,
    val notes: Map<String, String>,
    val likedGoods: List<GoodsUi>,
    val pickupCart: List<CartItemUi>,
    val deliveryCart: List<CartItemUi>,
    val orders: List<PendingOrderUi>,
)

@Composable
fun MyPageScreen(repository: DemoIumRepository, onNavigate: (String) -> Unit) {
    val userName = repository.authSession?.user?.displayName?.takeIf { it.isNotBlank() }
    val apiClient = remember { IumApiClient() }

    LaunchedEffect(repository.currentUserId) {
        runCatching {
            withContext(Dispatchers.IO) {
                val userId = repository.currentUserId
                UserDataSnapshot(
                    viewingRecords = apiClient.fetchViewingHistory(userId),
                    notes = apiClient.fetchArtworkNotes(userId),
                    likedGoods = apiClient.fetchLikedGoods(userId),
                    pickupCart = apiClient.fetchCart(userId, CartDeliveryMethod.Pickup),
                    deliveryCart = apiClient.fetchCart(userId, CartDeliveryMethod.Delivery),
                    orders = apiClient.fetchOrders(userId),
                )
            }
        }.onSuccess { snapshot ->
            repository.replaceViewingRecords(snapshot.viewingRecords)
            repository.replaceArtworkNotes(snapshot.notes)
            repository.replaceLikedGoods(snapshot.likedGoods)
            repository.replaceCartItems(CartDeliveryMethod.Pickup, snapshot.pickupCart)
            repository.replaceCartItems(CartDeliveryMethod.Delivery, snapshot.deliveryCart)
            repository.replaceOrderHistory(snapshot.orders)
        }
    }

    Column(Modifier.fillMaxSize()) {
        MyPageHeader(
            cartCount = repository.cartItems().sumOf { it.quantity },
            onCart = { onNavigate(Screen.Cart.route) },
            onSettings = { onNavigate(Screen.Settings.route) },
        )
        LazyColumn(contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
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
                                if (repository.isLoggedIn) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            userName ?: "이음 회원",
                                            style = MaterialTheme.typography.displayMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text("님", style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
                                    }
                                } else {
                                    Text(
                                        "로그인이 필요해요",
                                        style = MaterialTheme.typography.displayMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                                    )
                                    Text(
                                        "관람 기록과 장바구니를 저장하려면 로그인해 주세요.",
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        }
                        if (!repository.isLoggedIn) {
                            IumPrimaryButton(
                                text = "로그인하고 이어보기",
                                onClick = { onNavigate(Screen.Login.route) },
                                modifier = Modifier.padding(top = 16.dp),
                            )
                        }
                        StatSummaryRow(
                            viewingCount = repository.viewingRecords.size,
                            noteCount = repository.viewingRecords.count { it.hasNote },
                            likedCount = repository.likedGoods().size,
                            onViewingClick = { onNavigate(Screen.History.route(Screen.History.FilterAll)) },
                            onNoteClick = { onNavigate(Screen.History.route(Screen.History.FilterNoted)) },
                            onLikedClick = { onNavigate(Screen.LikedGoods.route) },
                            modifier = Modifier.padding(top = 20.dp),
                        )
                        if (!repository.isLoggedIn) {
                            Text(
                                "비회원 기록은 이 기기에서만 임시로 보관됩니다.",
                                style = MaterialTheme.typography.labelSmall,
                                color = IumBrand,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(IumBrandSoft.copy(alpha = 0.6f))
                                    .padding(12.dp),
                            )
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("최근 관람", style = MaterialTheme.typography.displayMedium)
                    val record = repository.viewingRecords.firstOrNull()
                    IumOutlinedCard(onClick = { onNavigate(Screen.History.route(Screen.History.FilterAll)) }) {
                        if (record == null) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text("아직 저장된 관람 기록이 없어요", fontWeight = FontWeight.SemiBold)
                                Text(
                                    "작품 상세에서 북마크하거나 감상 메모를 저장하면 이곳에서 바로 이어볼 수 있어요.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IumTextSecondary,
                                )
                            }
                        } else {
                            val artwork = repository.artwork(record.artworkId)
                            Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                AsyncImage(
                                    model = artwork.imageUrl,
                                    contentDescription = artwork.title,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(6.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(artwork.title, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    Text(
                                        "${artwork.artist} · ${if (record.taggedAt.startsWith("방금")) "방금 저장" else record.taggedAt}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IumTextTertiary,
                                        maxLines = 1,
                                    )
                                    Text(
                                        repository.noteForArtwork(record.artworkId).ifBlank {
                                            if (record.hasNote) "감상 메모가 저장된 작품입니다." else "북마크한 작품입니다. 관람 기록에서 다시 이어볼 수 있어요."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IumTextSecondary,
                                        maxLines = 2,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("주문 관리", style = MaterialTheme.typography.displayMedium)
                    val orders = repository.orderHistory()
                    val latestOrder = orders.firstOrNull()
                    IumOutlinedCard(onClick = { onNavigate(Screen.OrderHistory.route) }) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(IumBrandSoft),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Outlined.ShoppingBag,
                                    contentDescription = null,
                                    tint = IumBrand,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("결제내역", style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                                Text(
                                    latestOrder?.let { "최근 주문 ${it.status} · ${it.method.label}" } ?: "픽업/배송 주문 상태를 확인해 보세요.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IumTextSecondary,
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "결제내역 보기",
                                tint = IumBrand,
                            )
                        }
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("찜한 굿즈", style = MaterialTheme.typography.displayMedium)
                        IconButton(onClick = { onNavigate(Screen.LikedGoods.route) }) {
                            Icon(
                                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "찜한 굿즈 더보기",
                                tint = IumBrand,
                            )
                        }
                    }
                    LikedGoodsPreview(repository = repository, onNavigate = onNavigate)
                }
            }
        }
    }
}

@Composable
private fun MyPageHeader(cartCount: Int, onCart: () -> Unit, onSettings: () -> Unit) {
    Surface(color = IumBackground.copy(alpha = 0.95f), shadowElevation = 0.dp) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 12.dp),
            ) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        "이음",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize),
                    )
                    Text("I-um", style = MaterialTheme.typography.labelSmall)
                }
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onSettings, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Outlined.Settings, contentDescription = "설정", tint = IumBrand)
                    }
                    Box(contentAlignment = Alignment.Center) {
                        IconButton(onClick = onCart) {
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = "장바구니", tint = IumBrand)
                        }
                        if (cartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 4.dp)
                                    .clip(CircleShape)
                                    .background(IumBrand)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(cartCount.toString(), style = MaterialTheme.typography.labelSmall, color = Color.White)
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = IumBorderSubtle.copy(alpha = 0.8f))
        }
    }
}

@Composable
fun SettingsScreen(repository: DemoIumRepository, onBack: () -> Unit) {
    var showLogoutDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val showComingSoonToast = {
        Toast.makeText(context, "아직 문은 안 열렸어요. 곧 준비해둘게요.", Toast.LENGTH_SHORT).show()
    }

    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(title = "설정", onBack = onBack)
        LazyColumn(contentPadding = PaddingValues(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                IumOutlinedCard {
                    Column {
                        SettingsRow("알림 설정", onClick = showComingSoonToast)
                        SettingsRow("해설 언어", trailing = "한국어", onClick = showComingSoonToast)
                        SettingsRow("서비스 이용약관", showDivider = false, onClick = showComingSoonToast)
                    }
                }
            }
            if (repository.isLoggedIn) {
                item {
                    IumOutlinedCard {
                        SettingsRow(
                            title = "로그아웃",
                            showDivider = false,
                            color = IumError,
                            onClick = { showLogoutDialog = true },
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        IumConfirmDialog(
            title = "로그아웃",
            message = "로그아웃 하시겠습니까?",
            dismissLabel = "취소",
            confirmLabel = "확인",
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                repository.logout()
                onBack()
            },
        )
    }
}

@Composable
private fun SettingsRow(
    title: String,
    trailing: String? = null,
    showDivider: Boolean = true,
    color: Color = IumTextPrimary,
    onClick: (() -> Unit)? = null,
) {
    Column {
        Row(
            Modifier
                .fillMaxWidth()
                .height(52.dp)
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = color)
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
private fun StatSummaryRow(
    viewingCount: Int,
    noteCount: Int,
    likedCount: Int,
    onViewingClick: () -> Unit,
    onNoteClick: () -> Unit,
    onLikedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(74.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp))
            .background(Color.White),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StatSummaryCell(
            value = "${viewingCount}건",
            label = "관람작품",
            modifier = Modifier.weight(1f),
            onClick = onViewingClick,
        )
        VerticalDivider()
        StatSummaryCell(
            value = "${noteCount}건",
            label = "감상 메모",
            modifier = Modifier.weight(1f),
            onClick = onNoteClick,
        )
        VerticalDivider()
        StatSummaryCell(
            value = "${likedCount}개",
            label = "찜한 굿즈",
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onLikedClick),
        )
    }
}

@Composable
private fun StatSummaryCell(value: String, label: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Column(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        horizontalAlignment = Alignment.Start,
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = IumTextSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun VerticalDivider() {
    Box(
        Modifier
            .width(1.dp)
            .height(42.dp)
            .background(IumBorderSubtle),
    )
}

@Composable
private fun LikedGoodsPreview(repository: DemoIumRepository, onNavigate: (String) -> Unit) {
    val likedGoods = repository.likedGoods().take(10)
    if (likedGoods.isEmpty()) {
        IumOutlinedCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("아직 찜한 굿즈가 없어요", style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                Text(
                    "마음에 드는 뮤지엄 굿즈를 둘러보고 하트로 찜해두면 이곳에서 바로 다시 볼 수 있어요.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IumTextSecondary,
                )
                IumPrimaryButton(
                    text = "굿즈 둘러보러 가기",
                    onClick = { onNavigate(Screen.Goods.route) },
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
        return
    }
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(end = 2.dp),
    ) {
        items(likedGoods) { goods ->
            Column(
                modifier = Modifier
                    .width(112.dp)
                    .clickable { onNavigate(Screen.GoodsDetail.route(goods.id)) },
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AsyncImage(
                    model = goods.imageUrl,
                    contentDescription = goods.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop,
                )
                Text(goods.name, style = MaterialTheme.typography.labelSmall, color = IumTextPrimary, maxLines = 2)
            }
        }
        item {
            val moreColor = Color(0xFF3F4246)
            Column(
                modifier = Modifier
                    .width(64.dp)
                    .height(112.dp)
                    .clickable { onNavigate(Screen.LikedGoods.route) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .border(0.75.dp, moreColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "찜한 굿즈 더보기",
                        tint = moreColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text("더보기", style = MaterialTheme.typography.labelSmall, color = moreColor)
            }
        }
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
fun LoginScreen(
    onClose: () -> Unit,
    onLogin: () -> Unit,
    onBrowse: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
) {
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
        IumPrimaryButton(
            text = if (isLoading) "Google 로그인 중..." else "Google로 시작하기",
            onClick = onLogin,
            modifier = Modifier.padding(top = 12.dp),
            enabled = !isLoading,
        )
        if (errorMessage != null) {
            Text(
                errorMessage,
                style = MaterialTheme.typography.labelSmall,
                color = IumError,
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        IumPrimaryButton(
            text = "둘러보기 계속하기",
            onClick = onBrowse,
            modifier = Modifier.padding(top = 20.dp),
            filled = false,
            enabled = !isLoading,
        )
    }
}

@Composable
fun ViewingHistoryScreen(
    repository: DemoIumRepository,
    initialFilter: String = Screen.History.FilterAll,
    onBack: () -> Unit,
    onArtwork: (String) -> Unit,
    onNote: (String) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(
            title = "관람 기록",
            onBack = onBack,
        )
        val records = repository.viewingRecords
        var selectedFilter by remember(initialFilter) { mutableStateOf(ArchiveFilter.fromRouteValue(initialFilter)) }
        val bookmarkedCount = records.count { repository.isNfcTagged(it.artworkId) }
        val noteCount = records.count { it.hasNote }
        val filteredRecords = when (selectedFilter) {
            ArchiveFilter.All -> records
            ArchiveFilter.Bookmarked -> records.filter { repository.isNfcTagged(it.artworkId) }
            ArchiveFilter.Noted -> records.filter { it.hasNote }
        }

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
                            "북마크한 작품과 감상 메모를 남긴 작품이 저장됩니다. 다시 해설을 듣거나 메모를 이어서 작성할 수 있어요.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(IumBorderSubtle),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            ArchiveStat("${records.size}", "전체 작품")
                            ArchiveStat("$bookmarkedCount", "북마크")
                            ArchiveStat("$noteCount", "메모")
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
                    ArchiveFilterChip(
                        "전체 ${records.size}",
                        selected = selectedFilter == ArchiveFilter.All,
                        onClick = { selectedFilter = ArchiveFilter.All },
                    )
                    ArchiveFilterChip(
                        "북마크 $bookmarkedCount",
                        selected = selectedFilter == ArchiveFilter.Bookmarked,
                        onClick = { selectedFilter = ArchiveFilter.Bookmarked },
                    )
                    ArchiveFilterChip(
                        "메모 $noteCount",
                        selected = selectedFilter == ArchiveFilter.Noted,
                        onClick = { selectedFilter = ArchiveFilter.Noted },
                    )
                }
            }
            if (filteredRecords.isEmpty()) {
                item {
                    EmptyArchiveCard(
                        title = if (records.isEmpty()) "저장된 관람 기록이 없어요" else "조건에 맞는 기록이 없어요",
                        message = if (records.isEmpty()) {
                            "작품 상세에서 북마크하거나 감상 메모를 저장하면 이곳에 표시됩니다."
                        } else {
                            "다른 필터를 선택하거나 작품 상세에서 북마크와 감상 메모를 남겨보세요."
                        },
                    )
                }
            }
            items(filteredRecords) { record ->
                val artwork = repository.artwork(record.artworkId)
                val isBookmarked = repository.isNfcTagged(record.artworkId)
                IumOutlinedCard(onClick = { onNote(record.artworkId) }) {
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
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (isBookmarked) StatusPill("북마크", filled = true)
                                if (record.hasNote) StatusPill("메모", filled = false)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(artwork.title, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary, maxLines = 1)
                                Text(
                                    "${artwork.artist} · ${if (record.taggedAt.startsWith("방금")) "오늘" else record.taggedAt}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IumTextTertiary,
                                    maxLines = 1,
                                )
                            }
                            Text(
                                repository.noteForArtwork(record.artworkId).ifBlank {
                                    "북마크한 작품입니다. 나중에 다시 보거나 현장에서 이어서 해설을 들을 수 있어요."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = IumTextSecondary,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }
        }
    }
}

private enum class ArchiveFilter {
    All,
    Bookmarked,
    Noted;

    companion object {
        fun fromRouteValue(value: String): ArchiveFilter = when (value) {
            Screen.History.FilterNoted -> Noted
            else -> All
        }
    }
}

@Composable
private fun EmptyArchiveCard(
    title: String = "저장된 관람 기록이 없어요",
    message: String = "작품 상세에서 북마크하거나 감상 메모를 저장하면 이곳에 표시됩니다.",
) {
    IumOutlinedCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.displayMedium, color = IumTextPrimary)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = IumTextSecondary,
            )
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
private fun ArchiveFilterChip(label: String, selected: Boolean, onClick: (() -> Unit)? = null) {
    Box(
        modifier = Modifier
            .height(42.dp)
            .clip(RoundedCornerShape(50))
            .background(if (selected) IumBrand else IumSurface)
            .border(1.dp, if (selected) IumBrand else IumBorder, RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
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
fun LikedGoodsScreen(repository: DemoIumRepository, onBack: () -> Unit, onNavigate: (String) -> Unit) {
    val apiClient = remember { IumApiClient() }
    val likedGoods = repository.likedGoods()
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val categories = likedGoods
        .mapNotNull { it.category?.trim()?.takeIf(String::isNotBlank) }
        .distinct()
    val visibleGoods = selectedCategory?.let { category ->
        likedGoods.filter { it.category?.trim() == category }
    } ?: likedGoods
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(repository.currentUserId) {
        runCatching {
            withContext(Dispatchers.IO) {
                apiClient.fetchLikedGoods(repository.currentUserId) to
                    apiClient.fetchCart(repository.currentUserId, CartDeliveryMethod.Pickup)
            }
        }.onSuccess { (liked, pickupCart) ->
            repository.replaceLikedGoods(liked)
            repository.replaceCartItems(CartDeliveryMethod.Pickup, pickupCart)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            IumDetailTopBar(
                title = "찜한 굿즈",
                onBack = onBack,
                actions = {
                    Box(contentAlignment = Alignment.Center) {
                        IconButton(onClick = { onNavigate(Screen.Cart.route) }) {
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
                state = gridState,
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(2) }) {
                    IumOutlinedCard {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Saved Goods", style = MaterialTheme.typography.labelSmall)
                            Text("마음에 담아둔\n뮤지엄 굿즈", style = MaterialTheme.typography.displayMedium)
                            Text(
                                "작품을 보며 마음에 담아둔 굿즈를 한곳에 모았습니다. 전시장 픽업 예약이나 배송 결제로 바로 이어갈 수 있어요.",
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
                    if (categories.isNotEmpty()) {
                        LikedGoodsCategoryChips(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelect = { category ->
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                        )
                    }
                }
                items(visibleGoods) { goods ->
                    LikedGoodsGridCard(
                    goods = goods,
                    repository = repository,
                    onCardClick = { onNavigate(Screen.GoodsDetail.route(goods.id)) },
                    onAddClick = {
                        repository.addCart(goods.id)
                        coroutineScope.launch {
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    apiClient.addCartItem(repository.currentUserId, goods.id, CartDeliveryMethod.Pickup, 1)
                                }
                            }.onSuccess { item ->
                                repository.upsertCartItem(CartDeliveryMethod.Pickup, item)
                            }
                        }
                    },
                )
            }
            }
        }

        FloatingActionButton(
            onClick = { coroutineScope.launch { gridState.animateScrollToItem(0) } },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .size(48.dp),
            containerColor = Color.White,
            contentColor = Color(0xFF757575),
            shape = CircleShape,
            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
        ) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = "맨 위로")
        }
    }
}

@Composable
private fun LikedGoodsCategoryChips(
    categories: List<String>,
    selectedCategory: String?,
    onSelect: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        categories.forEach { category ->
            val selected = selectedCategory == category
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (selected) IumBrand else IumSurface)
                    .then(
                        if (selected) Modifier else Modifier.border(1.dp, IumBorderSubtle, RoundedCornerShape(50)),
                    )
                    .clickable { onSelect(category) }
                    .padding(horizontal = 22.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    category,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else IumTextSecondary,
                )
            }
        }
    }
}

@Composable
private fun LikedGoodsGridCard(
    goods: com.ium.app.data.GoodsUi,
    repository: DemoIumRepository,
    onCardClick: () -> Unit,
    onAddClick: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val apiClient = remember { IumApiClient() }
    Column {
        Box {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(IumSurface)
                    .border(1.dp, IumBorder.copy(alpha = 0.7f), RoundedCornerShape(8.dp)),
            ) {
                AsyncImage(
                    model = goods.imageUrl,
                    contentDescription = goods.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clickable(onClick = onCardClick),
                    contentScale = ContentScale.Crop,
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.94f))
                    .clickable {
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
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    if (repository.isLiked(goods.id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "찜",
                    tint = if (repository.isLiked(goods.id)) IumBrand else IumTextTertiary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                goods.name,
                style = MaterialTheme.typography.titleMedium,
                color = IumTextPrimary,
                maxLines = 2,
                modifier = Modifier.clickable(onClick = onCardClick),
            )
            Text("%,d원".format(goods.price), style = MaterialTheme.typography.titleMedium, color = IumBrand)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(IumBrand)
                    .clickable(onClick = onAddClick),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.AddShoppingCart, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("장바구니 담기", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

