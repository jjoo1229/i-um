package com.ium.app.ui.screens

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import com.ium.app.BuildConfig
import com.ium.app.data.CartDeliveryMethod
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.GoodsUi
import com.ium.app.data.IumApiClient
import com.ium.app.data.PendingOrderUi
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBackground
import com.ium.app.theme.IumBrand
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumBorder
import com.ium.app.theme.IumBorderSubtle
import com.ium.app.theme.IumError
import com.ium.app.theme.IumBrandSoft
import com.ium.app.theme.IumSurfaceMuted
import com.ium.app.theme.IumSurface
import com.ium.app.theme.IumTextPrimary
import com.ium.app.theme.IumTextSecondary
import com.ium.app.theme.IumTextTertiary
import com.ium.app.ui.components.IumBrandHeader
import com.ium.app.ui.components.IumConfirmDialog
import com.ium.app.ui.components.IumDetailTopBar
import com.ium.app.ui.components.IumInfoBanner
import com.ium.app.ui.components.IumOutlinedCard
import com.ium.app.ui.components.IumPrimaryButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoodsScreen(repository: DemoIumRepository, onNavigate: (String) -> Unit) {
    var selectedGoods by remember { mutableStateOf<GoodsUi?>(null) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var isGoodsLoading by remember { mutableStateOf(!repository.hasRemoteGoods()) }
    var showCartAddedPopup by remember { mutableStateOf(false) }
    val apiClient = remember { IumApiClient() }
    val gridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        isGoodsLoading = !repository.hasRemoteGoods()
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchGoods() }
        }.onSuccess { remoteGoods ->
            repository.replaceRemoteGoods(remoteGoods)
        }
        runCatching {
            withContext(Dispatchers.IO) {
                val userId = repository.currentUserId
                val likedGoods = apiClient.fetchLikedGoods(userId)
                val pickupCart = apiClient.fetchCart(userId, CartDeliveryMethod.Pickup)
                val deliveryCart = apiClient.fetchCart(userId, CartDeliveryMethod.Delivery)
                Triple(likedGoods, pickupCart, deliveryCart)
            }
        }.onSuccess { (likedGoods, pickupCart, deliveryCart) ->
            repository.replaceLikedGoods(likedGoods)
            repository.replaceCartItems(CartDeliveryMethod.Pickup, pickupCart)
            repository.replaceCartItems(CartDeliveryMethod.Delivery, deliveryCart)
        }
        isGoodsLoading = false
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            val goodsItems = if (isGoodsLoading) emptyList() else repository.goods
            val categories = goodsItems
                .mapNotNull { it.category?.trim()?.takeIf(String::isNotBlank) }
                .distinct()
            val visibleGoods = selectedCategory?.let { category ->
                goodsItems.filter { it.category?.trim() == category }
            } ?: goodsItems

            GoodsTopBar(
                cartCount = repository.cartItems().sumOf { it.quantity },
                onLiked = { onNavigate(Screen.LikedGoods.route) },
                onCart = { onNavigate(Screen.Cart.route) },
            )
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 14.dp, top = 12.dp, end = 14.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(span = { GridItemSpan(2) }) {
                    if (isGoodsLoading) {
                        GoodsCategorySkeleton()
                    } else if (categories.isNotEmpty()) {
                        GoodsCategoryChips(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelect = { category ->
                                selectedCategory = if (selectedCategory == category) null else category
                            },
                        )
                    }
                }
                if (isGoodsLoading) {
                    items(6) {
                        GoodsGridSkeletonCard()
                    }
                } else {
                    items(visibleGoods) { goods ->
                        GoodsGridCard(
                            goods = goods,
                            repository = repository,
                            onCardClick = { onNavigate(Screen.GoodsDetail.route(goods.id)) },
                            onAddClick = { selectedGoods = goods },
                        )
                    }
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

        selectedGoods?.let { goods ->
            GoodsOptionSheet(
                goods = goods,
                onDismiss = { selectedGoods = null },
                onConfirm = { quantity, method ->
                    repository.addCart(goods.id, method, quantity)
                    coroutineScope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) {
                                apiClient.addCartItem(repository.currentUserId, goods.id, method, quantity)
                            }
                        }.onSuccess { item ->
                            repository.upsertCartItem(method, item)
                        }
                    }
                    selectedGoods = null
                    showCartAddedPopup = true
                },
            )
        }
        if (showCartAddedPopup) {
            CartAddedPopup(
                onGoCart = {
                    showCartAddedPopup = false
                    onNavigate(Screen.Cart.route)
                },
                onDismiss = { showCartAddedPopup = false },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun GoodsTopBar(
    cartCount: Int,
    onLiked: () -> Unit,
    onCart: () -> Unit,
) {
    Surface(color = IumBackground.copy(alpha = 0.95f)) {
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
                        color = IumTextPrimary,
                    )
                    Text("I-um", style = MaterialTheme.typography.labelSmall, color = IumTextPrimary)
                }
                Row(
                    modifier = Modifier.align(Alignment.CenterEnd),
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onLiked, modifier = Modifier.size(44.dp)) {
                        Icon(Icons.Default.FavoriteBorder, contentDescription = "찜 목록", tint = IumBrand)
                    }
                    BadgeIconButton(
                        count = cartCount,
                        onClick = onCart,
                        icon = {
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = "장바구니", tint = IumBrand)
                        },
                    )
                }
            }
            HorizontalDivider(color = IumBorderSubtle.copy(alpha = 0.8f))
        }
    }
}

@Composable
private fun BadgeIconButton(count: Int, onClick: () -> Unit, icon: @Composable () -> Unit) {
    Box(contentAlignment = Alignment.Center) {
        IconButton(onClick = onClick) {
            icon()
        }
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
}

@Composable
private fun GoodsCategoryChips(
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
private fun GoodsCategorySkeleton() {
    val shimmerBrush = rememberSkeletonBrush()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .height(48.dp)
                    .width(96.dp)
                    .clip(RoundedCornerShape(50))
                    .background(shimmerBrush),
            )
        }
    }
}

@Composable
private fun rememberSkeletonBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "goodsSkeleton")
    val translate by transition.animateFloat(
        initialValue = -350f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200),
            repeatMode = RepeatMode.Restart,
        ),
        label = "goodsSkeletonTranslate",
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
private fun GoodsGridCard(
    goods: GoodsUi,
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
            Text(formatWon(goods.price), style = MaterialTheme.typography.titleMedium, color = IumBrand)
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

@Composable
private fun GoodsGridSkeletonCard() {
    val shimmerBrush = rememberSkeletonBrush()
    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(shimmerBrush),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.82f)),
            )
        }
        Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.58f)
                    .height(20.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(shimmerBrush),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoodsOptionSheet(
    goods: GoodsUi,
    onDismiss: () -> Unit,
    onConfirm: (Int, CartDeliveryMethod) -> Unit,
) {
    var quantity by remember(goods.id) { mutableIntStateOf(1) }
    var pickupSelected by remember(goods.id) { mutableStateOf(true) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = IumBackground,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column {
                    Text("Option", style = MaterialTheme.typography.labelSmall)
                    Text("담기 옵션", style = MaterialTheme.typography.displayLarge)
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(IumSurfaceMuted),
                ) {
                    Icon(Icons.Default.Close, contentDescription = "닫기", tint = IumTextSecondary)
                }
            }

            IumOutlinedCard {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(22.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(goods.name, style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                        Text(formatWon(goods.price), style = MaterialTheme.typography.titleMedium, color = IumBrand)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OptionButton(
                            text = "뮤지엄 픽업",
                            selected = pickupSelected,
                            modifier = Modifier.weight(1f),
                            onClick = { pickupSelected = true },
                        )
                        OptionButton(
                            text = "배송",
                            selected = !pickupSelected,
                            modifier = Modifier.weight(1f),
                            onClick = { pickupSelected = false },
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("수량", style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(IumSurfaceMuted)
                                .border(1.dp, IumBorderSubtle, RoundedCornerShape(50)),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(
                                onClick = { if (quantity > 1) quantity -= 1 },
                                modifier = Modifier.size(52.dp),
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "수량 감소", tint = IumTextSecondary)
                            }
                            Text(
                                quantity.toString(),
                                style = MaterialTheme.typography.titleMedium,
                                color = IumTextPrimary,
                                modifier = Modifier.padding(horizontal = 18.dp),
                            )
                            IconButton(
                                onClick = { quantity += 1 },
                                modifier = Modifier.size(52.dp),
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "수량 증가", tint = IumTextSecondary)
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = IumBorderSubtle)

            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("총 상품 금액", style = MaterialTheme.typography.bodyMedium, color = IumTextTertiary)
                Text(formatWon(goods.price * quantity), style = MaterialTheme.typography.displayLarge)
                IumPrimaryButton(
                    text = "장바구니에 담기",
                    onClick = {
                        onConfirm(
                            quantity,
                            if (pickupSelected) CartDeliveryMethod.Pickup else CartDeliveryMethod.Delivery,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun OptionButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(8.dp)
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(shape)
            .background(if (selected) IumBrandSoft.copy(alpha = 0.55f) else IumSurface)
            .border(1.dp, if (selected) IumBrand else IumBorderSubtle, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = IumTextSecondary)
    }
}

private fun formatWon(value: Int): String = "%,d원".format(value)

@Composable
fun GoodsDetailScreen(
    repository: DemoIumRepository,
    goodsId: String,
    onBack: () -> Unit,
    onNavigate: (String) -> Unit,
) {
    val goods = repository.goods(goodsId)
    val cartCount = repository.cartItems().sumOf { it.quantity }
    var showCartAddedPopup by remember { mutableStateOf(false) }
    val apiClient = remember { IumApiClient() }
    val scope = rememberCoroutineScope()

    fun addPickupCartToServer() {
        repository.addCart(goods.id)
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    apiClient.addCartItem(repository.currentUserId, goods.id, CartDeliveryMethod.Pickup, 1)
                }
            }.onSuccess { item ->
                repository.upsertCartItem(CartDeliveryMethod.Pickup, item)
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            IumDetailTopBar(
                title = "굿즈 상세",
                onBack = onBack,
                actions = {
                    BadgeIconButton(
                        count = cartCount,
                        onClick = { onNavigate(Screen.Cart.route) },
                        icon = {
                            Icon(Icons.Outlined.ShoppingBag, contentDescription = "장바구니", tint = IumBrand)
                        },
                    )
                },
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 28.dp),
            ) {
            item {
                Box {
                    AsyncImage(
                        model = goods.imageUrl,
                        contentDescription = goods.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(430.dp),
                        contentScale = ContentScale.Crop,
                    )
                    IconButton(
                        onClick = { repository.toggleLike(goods.id) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(20.dp)
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.18f)),
                    ) {
                        Icon(
                            if (repository.isLiked(goods.id)) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "찜",
                            tint = IumBrand,
                        )
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    goods.category?.let { category ->
                        Text(category, style = MaterialTheme.typography.bodyLarge, color = IumTextTertiary)
                    }
                    Text(goods.name, style = MaterialTheme.typography.displayLarge)
                    Text(formatWon(goods.price), style = MaterialTheme.typography.displayLarge)
                }
            }
            if (false) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("상품 정보", style = MaterialTheme.typography.displayMedium)
                    IumOutlinedCard {
                        Column {
                            GoodsInfoRow("소재", "실크 100%")
                            GoodsInfoRow("크기", "70 x 70 cm")
                            GoodsInfoRow("수령", "뮤지엄 숍 픽업 / 배송")
                            GoodsInfoRow("재고", "12개 남음", showDivider = false)
                        }
                    }
                }
            }
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Text("추천 이유", style = MaterialTheme.typography.displayMedium)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(IumSurfaceMuted)
                            .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp))
                            .padding(18.dp),
                    ) {
                        Text(
                            "AI 도슨트가 작품의 푸른 반사광, 연못의 곡선, 부드러운 붓질을 기준으로 착용 가능한 패턴 굿즈를 추천했습니다.",
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                }
            }
            }
            }
            Surface(color = IumBackground, shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IumPrimaryButton(
                        text = "장바구니 담기",
                        onClick = {
                            addPickupCartToServer()
                            showCartAddedPopup = true
                        },
                        modifier = Modifier.weight(1f),
                        filled = false,
                    )
                    IumPrimaryButton(
                        text = "구매 예약",
                        onClick = {
                            addPickupCartToServer()
                            onNavigate(Screen.Checkout.route(CartDeliveryMethod.Pickup.name.lowercase()))
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
        if (showCartAddedPopup) {
            CartAddedPopup(
                onGoCart = {
                    showCartAddedPopup = false
                    onNavigate(Screen.Cart.route)
                },
                onDismiss = { showCartAddedPopup = false },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun DetailPill(text: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (selected) IumBrandSoft.copy(alpha = 0.85f) else IumSurfaceMuted)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelSmall, color = IumBrand)
    }
}

@Composable
private fun GoodsInfoRow(label: String, value: String, showDivider: Boolean = true) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = IumTextTertiary)
            Text(value, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
        }
        if (showDivider) {
            HorizontalDivider(color = IumBorderSubtle)
        }
    }
}

@Composable
fun CartAddedPopup(
    onGoCart: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(3_000)
        visible = false
        delay(300)
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(150)),
        exit = fadeOut(animationSpec = tween(300)),
        modifier = modifier,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            color = IumTextPrimary,
            shape = RoundedCornerShape(8.dp),
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "장바구니에 상품을 담았어요.",
                    style = MaterialTheme.typography.labelLarge,
                    color = IumBackground,
                )
                Text(
                    "바로가기 >",
                    modifier = Modifier.clickable(onClick = onGoCart),
                    style = MaterialTheme.typography.labelLarge,
                    color = IumBackground,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
fun CartScreen(
    repository: DemoIumRepository,
    onBack: () -> Unit,
    onCheckout: (CartDeliveryMethod) -> Unit,
    onLogin: (CartDeliveryMethod) -> Unit,
    onNavigate: (String) -> Unit,
) {
    var selectedMethod by remember { mutableStateOf(CartDeliveryMethod.Pickup) }
    var selectedItemIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var showMethodDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var pendingDeleteItemId by remember { mutableStateOf<String?>(null) }
    val apiClient = remember { IumApiClient() }
    val cartScope = rememberCoroutineScope()
    val visibleItems = repository.cartItems(selectedMethod)
    val visibleIds = visibleItems.map { it.goods.id }.toSet()
    val selectedVisibleIds = selectedItemIds.intersect(visibleIds)
    val allVisibleSelected = visibleItems.isNotEmpty() && selectedVisibleIds.size == visibleItems.size
    val selectedTotal = visibleItems
        .filter { it.goods.id in selectedItemIds }
        .sumOf { it.goods.price * it.quantity }
    val pickupCount = repository.cartItems(CartDeliveryMethod.Pickup).size
    val deliveryCount = repository.cartItems(CartDeliveryMethod.Delivery).size

    LaunchedEffect(visibleIds) {
        selectedItemIds = selectedItemIds.intersect(visibleIds)
    }

    LaunchedEffect(repository.currentUserId) {
        runCatching {
            withContext(Dispatchers.IO) {
                apiClient.fetchCart(repository.currentUserId, CartDeliveryMethod.Pickup) to
                    apiClient.fetchCart(repository.currentUserId, CartDeliveryMethod.Delivery)
            }
        }.onSuccess { (pickup, delivery) ->
            repository.replaceCartItems(CartDeliveryMethod.Pickup, pickup)
            repository.replaceCartItems(CartDeliveryMethod.Delivery, delivery)
        }
    }

    BackHandler {
        onBack()
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            IumDetailTopBar(
                title = "장바구니",
                onBack = onBack,
            )
            LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, top = 16.dp, end = 20.dp, bottom = 172.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
            item {
                IumOutlinedCard {
                    Column(Modifier.padding(20.dp)) {
                        Text("Cart", style = MaterialTheme.typography.labelSmall)
                        Text("장바구니", style = MaterialTheme.typography.displayMedium)
                        Text(
                            "구매할 굿즈를 픽업과 배송으로 나누어 확인하고 필요한 항목만 선택할 수 있어요.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            }
            if (!repository.isLoggedIn) {
                item {
                    IumInfoBanner(
                        title = "장바구니 저장은 로그인이 필요해요",
                        body = "지금 담은 굿즈는 이 기기에서만 임시로 보관됩니다. 구매하거나 계정에 저장하려면 로그인해 주세요.",
                    )
                }
            }
            item {
                CartMethodTabs(
                    selectedMethod = selectedMethod,
                    pickupCount = pickupCount,
                    deliveryCount = deliveryCount,
                    onSelected = { selectedMethod = it },
                )
            }
            item {
                CartSelectionToolbar(
                    checked = allVisibleSelected,
                    enabled = visibleItems.isNotEmpty(),
                    selectedCount = selectedVisibleIds.size,
                    onCheckedChange = { checked ->
                        selectedItemIds = if (checked) {
                            selectedItemIds + visibleIds
                        } else {
                            selectedItemIds - visibleIds
                        }
                    },
                    onChangeMethod = { showMethodDialog = true },
                    onDeleteSelected = { showDeleteDialog = true },
                )
            }
            if (visibleItems.isEmpty()) {
                item {
                    IumOutlinedCard {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                if (selectedMethod == CartDeliveryMethod.Pickup) "픽업 장바구니가 비어 있어요" else "배송 장바구니가 비어 있어요",
                                style = MaterialTheme.typography.titleMedium,
                                color = IumTextPrimary,
                            )
                            Text(
                                "배송방법 변경으로 장바구니 항목을 이 탭으로 옮길 수 있어요.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IumTextSecondary,
                            )
                        }
                    }
                }
            }
            items(visibleItems) { item ->
                CartItemCard(
                    item = item,
                    selected = item.goods.id in selectedItemIds,
                    onSelectedChange = { checked ->
                        selectedItemIds = if (checked) selectedItemIds + item.goods.id else selectedItemIds - item.goods.id
                    },
                    onRemove = { pendingDeleteItemId = item.goods.id },
                    onQuantityChange = { delta ->
                        repository.updateCartQuantity(item.goods.id, delta, selectedMethod)
                        val nextQuantity = item.quantity + delta
                        cartScope.launch {
                            if (nextQuantity <= 0) {
                                item.id?.let { id ->
                                    runCatching { withContext(Dispatchers.IO) { apiClient.deleteCartItem(id) } }
                                }
                            } else {
                                item.id?.let { id ->
                                    runCatching {
                                        withContext(Dispatchers.IO) { apiClient.updateCartItem(id, nextQuantity) }
                                    }.onSuccess { updated ->
                                        repository.upsertCartItem(selectedMethod, updated)
                                    }
                                }
                            }
                        }
                    },
                    onClick = { onNavigate(Screen.GoodsDetail.route(item.goods.id)) },
                )
            }
            item {
                IumOutlinedCard {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("선택 상품 금액", style = MaterialTheme.typography.bodyMedium)
                            Text(formatWon(selectedTotal), style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (selectedMethod == CartDeliveryMethod.Pickup) "픽업 준비" else "배송 준비", style = MaterialTheme.typography.bodyMedium)
                            Text(if (selectedMethod == CartDeliveryMethod.Pickup) "관람 종료 후 20분" else "주소 입력 후 출고", style = MaterialTheme.typography.bodyMedium)
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(IumBorderSubtle),
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            Text("총 결제 금액", style = MaterialTheme.typography.titleMedium)
                            Text(formatWon(selectedTotal), style = MaterialTheme.typography.displayMedium, color = IumBrand)
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(IumSurfaceMuted)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(Icons.Default.Info, null, tint = IumBrand, modifier = Modifier.size(20.dp))
                    Text(
                        "선택한 항목만 다음 구매 단계로 이동합니다. 배송방법 변경 시 기존 탭에도 항목을 남길 수 있어요.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = IumTextSecondary,
                    )
                }
            }
            }
        }
        CartCheckoutBottomBar(
            count = selectedVisibleIds.size,
            total = selectedTotal,
            buttonText = if (selectedMethod == CartDeliveryMethod.Pickup) "픽업 구매하기" else "구매하기",
            enabled = selectedVisibleIds.isNotEmpty(),
            onClick = {
                repository.prepareCheckout(selectedMethod, selectedVisibleIds)
                if (repository.isLoggedIn) onCheckout(selectedMethod) else onLogin(selectedMethod)
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }

    if (showMethodDialog) {
        CartDeliveryMethodDialog(
            currentMethod = selectedMethod,
            selectedCount = selectedVisibleIds.size,
            onDismiss = { showMethodDialog = false },
            onConfirm = { targetMethod, keepInCurrentCart ->
                val idsToMove = selectedVisibleIds
                if (targetMethod != selectedMethod) {
                    visibleItems.filter { it.goods.id in idsToMove }.forEach { item ->
                        repository.addCart(item.goods.id, targetMethod, item.quantity)
                        cartScope.launch {
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    apiClient.addCartItem(repository.currentUserId, item.goods.id, targetMethod, item.quantity)
                                }
                            }.onSuccess { movedItem ->
                                repository.upsertCartItem(targetMethod, movedItem)
                            }
                        }
                        if (!keepInCurrentCart) {
                            item.id?.let { itemId ->
                                cartScope.launch {
                                    runCatching { withContext(Dispatchers.IO) { apiClient.deleteCartItem(itemId) } }
                                }
                            }
                            repository.removeFromCart(item.goods.id, selectedMethod)
                        }
                    }
                    selectedMethod = targetMethod
                }
                selectedItemIds = idsToMove
                showMethodDialog = false
            },
        )
    }

    if (showDeleteDialog) {
        IumConfirmDialog(
            title = "선택 상품 삭제",
            message = "선택된 상품을 삭제하시겠어요?",
            dismissLabel = "취소",
            confirmLabel = "삭제",
            confirmColor = IumError,
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                val idsToDelete = selectedVisibleIds
                visibleItems.filter { it.goods.id in idsToDelete }.forEach { item ->
                    item.id?.let { itemId ->
                        cartScope.launch {
                            runCatching { withContext(Dispatchers.IO) { apiClient.deleteCartItem(itemId) } }
                        }
                    }
                    repository.removeFromCart(item.goods.id, selectedMethod)
                }
                selectedItemIds = selectedItemIds - idsToDelete
                showDeleteDialog = false
            },
        )
    }

    pendingDeleteItemId?.let { goodsId ->
        IumConfirmDialog(
            title = "상품 삭제",
            message = "해당 상품을 삭제하시겠어요?",
            dismissLabel = "취소",
            confirmLabel = "삭제",
            confirmColor = IumError,
            onDismiss = { pendingDeleteItemId = null },
            onConfirm = {
                visibleItems.firstOrNull { it.goods.id == goodsId }?.id?.let { itemId ->
                    cartScope.launch {
                        runCatching { withContext(Dispatchers.IO) { apiClient.deleteCartItem(itemId) } }
                    }
                }
                repository.removeFromCart(goodsId, selectedMethod)
                selectedItemIds = selectedItemIds - goodsId
                pendingDeleteItemId = null
            },
        )
    }
}

@Composable
private fun CartMethodTabs(
    selectedMethod: CartDeliveryMethod,
    pickupCount: Int,
    deliveryCount: Int,
    onSelected: (CartDeliveryMethod) -> Unit,
) {
    Surface(color = IumBackground) {
        Column {
            Row(Modifier.fillMaxWidth()) {
                CartMethodTab(
                    text = "픽업($pickupCount)",
                    selected = selectedMethod == CartDeliveryMethod.Pickup,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelected(CartDeliveryMethod.Pickup) },
                )
                CartMethodTab(
                    text = "배송($deliveryCount)",
                    selected = selectedMethod == CartDeliveryMethod.Delivery,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelected(CartDeliveryMethod.Delivery) },
                )
            }
            HorizontalDivider(color = IumBorderSubtle)
        }
    }
}

@Composable
private fun CartMethodTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .height(44.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) IumTextPrimary else IumTextTertiary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(if (selected) IumTextPrimary else Color.Transparent),
        )
    }

}

@Composable
private fun CartSelectionToolbar(
    checked: Boolean,
    enabled: Boolean,
    selectedCount: Int,
    onCheckedChange: (Boolean) -> Unit,
    onChangeMethod: () -> Unit,
    onDeleteSelected: () -> Unit,
) {
    Surface(color = IumSurface) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .padding(horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = if (enabled) onCheckedChange else null,
                modifier = Modifier.size(32.dp),
            )
            Text("전체", style = MaterialTheme.typography.labelSmall, color = IumTextSecondary)
            Spacer(Modifier.width(12.dp))
            TextButton(
                onClick = onChangeMethod,
                enabled = selectedCount > 0,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) {
                Text(
                    "배송방법 변경 >",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selectedCount > 0) IumTextSecondary else IumTextTertiary,
                )
            }
            Spacer(Modifier.weight(1f))
            TextButton(
                onClick = onDeleteSelected,
                enabled = selectedCount > 0,
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
            ) {
                Text(
                    "선택삭제",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (selectedCount > 0) IumTextSecondary else IumTextTertiary,
                )
            }
        }
    }
}

@Composable
private fun CartItemCard(
    item: com.ium.app.data.CartItemUi,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    onRemove: () -> Unit,
    onQuantityChange: (Int) -> Unit,
    onClick: () -> Unit,
) {
    IumOutlinedCard(onClick = onClick) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(Modifier.size(104.dp)) {
                AsyncImage(
                    model = item.goods.imageUrl,
                    contentDescription = item.goods.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(6.dp)),
                    contentScale = ContentScale.Crop,
                )
                Checkbox(
                    checked = selected,
                    onCheckedChange = onSelectedChange,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .size(28.dp),
                )
            }
            Column(Modifier.weight(1f)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(item.goods.name, fontWeight = FontWeight.SemiBold, color = IumTextPrimary)
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(Icons.Default.Close, null, tint = IumTextTertiary, modifier = Modifier.size(18.dp))
                    }
                }
                Text(formatWon(item.goods.price), color = IumBrand, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 8.dp))
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(IumSurfaceMuted),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IconButton(onClick = { onQuantityChange(-1) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Remove, null, tint = IumTextSecondary, modifier = Modifier.size(18.dp))
                        }
                        Text("${item.quantity}", style = MaterialTheme.typography.labelLarge)
                        IconButton(onClick = { onQuantityChange(1) }, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.Add, null, tint = IumTextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                    Text(
                        formatWon(item.goods.price * item.quantity),
                        color = IumBrand,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun CartCheckoutBottomBar(
    count: Int,
    total: Int,
    buttonText: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = IumSurface,
        shadowElevation = 10.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, top = 8.dp, end = 20.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("총 ${count}건", style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                Text("결제 금액 ${formatWon(total)}", style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
            }
            IumPrimaryButton(
                text = buttonText,
                enabled = enabled,
                onClick = onClick,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CartDeliveryMethodDialog(
    currentMethod: CartDeliveryMethod,
    selectedCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (CartDeliveryMethod, Boolean) -> Unit,
) {
    var targetMethod by remember(currentMethod) {
        mutableStateOf(if (currentMethod == CartDeliveryMethod.Pickup) CartDeliveryMethod.Delivery else CartDeliveryMethod.Pickup)
    }
    var keepInCurrentCart by remember { mutableStateOf(false) }
    val keepCartLabel = if (currentMethod == CartDeliveryMethod.Pickup) {
        "픽업 장바구니에도 담아두기"
    } else {
        "배송 장바구니에도 담아두기"
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.fillMaxWidth(),
        containerColor = IumSurface,
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = null,
        contentWindowInsets = { WindowInsets(0.dp) },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, top = 28.dp, end = 24.dp, bottom = 18.dp),
        ) {
            Text(
                "배송방법 변경",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = IumTextPrimary,
            )
            Spacer(Modifier.height(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "선택한 ${selectedCount}개 상품의 배송방법을 선택해 주세요.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = IumTextSecondary,
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    DeliveryMethodRadioOption(
                        text = "픽업",
                        selected = targetMethod == CartDeliveryMethod.Pickup,
                        onClick = {
                        targetMethod = CartDeliveryMethod.Pickup
                        },
                    )
                    DeliveryMethodRadioOption(
                        text = "배송",
                        selected = targetMethod == CartDeliveryMethod.Delivery,
                        onClick = {
                        targetMethod = CartDeliveryMethod.Delivery
                        },
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Checkbox(
                        checked = keepInCurrentCart,
                        onCheckedChange = { keepInCurrentCart = it },
                        modifier = Modifier.size(32.dp),
                    )
                    Text(keepCartLabel, style = MaterialTheme.typography.bodyMedium, color = IumTextPrimary)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CartSheetActionButton(
                    text = "취소",
                    background = IumSurfaceMuted,
                    contentColor = IumTextSecondary,
                    modifier = Modifier.weight(1f),
                    onClick = onDismiss,
                )
                CartSheetActionButton(
                    text = "변경",
                    background = IumBrand,
                    contentColor = Color.White,
                    modifier = Modifier.weight(1f),
                    onClick = { onConfirm(targetMethod, keepInCurrentCart) },
                )
            }
        }
    }
}

@Composable
private fun CartSheetActionButton(
    text: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 12.dp),
            style = MaterialTheme.typography.labelLarge,
            color = contentColor,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun DeliveryMethodRadioOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = if (selected) IumTextPrimary else IumTextSecondary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}
@Composable
fun CheckoutScreen(
    repository: DemoIumRepository,
    method: CartDeliveryMethod,
    onBack: () -> Unit,
    onPayment: (CartDeliveryMethod) -> Unit,
) {
    val orderItems = repository.cartItems(method)
    val total = orderItems.sumOf { it.goods.price * it.quantity }
    val userName = repository.authSession?.user?.displayName.orEmpty()
    var pickupName by remember(userName) { mutableStateOf(userName) }
    var pickupPhone by remember { mutableStateOf("") }
    var receiverName by remember(userName) { mutableStateOf(userName) }
    var receiverPhone by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var deliveryRequest by remember { mutableStateOf("문 앞에 놓아주세요") }
    var selectedPickupShop by remember { mutableStateOf<String?>(null) }
    var pickupNameTouched by remember { mutableStateOf(false) }
    var pickupPhoneTouched by remember { mutableStateOf(false) }
    var receiverNameTouched by remember { mutableStateOf(false) }
    var receiverPhoneTouched by remember { mutableStateOf(false) }
    var addressTouched by remember { mutableStateOf(false) }
    var pickupShopTouched by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    val checkoutListState = rememberLazyListState()
    val checkoutScope = rememberCoroutineScope()
    val isDelivery = method == CartDeliveryMethod.Delivery
    val isPickupNameValid = pickupName.trim().length >= 2
    val isPickupPhoneValid = isValidKoreanMobileNumber(pickupPhone)
    val isReceiverNameValid = receiverName.trim().length >= 2
    val isReceiverPhoneValid = isValidKoreanMobileNumber(receiverPhone)
    val canSubmitPickup = orderItems.isNotEmpty() && isPickupNameValid && isPickupPhoneValid
    val canSubmitDelivery = orderItems.isNotEmpty() && isReceiverNameValid && isReceiverPhoneValid && address.isNotBlank()
    val canSubmit = if (isDelivery) canSubmitDelivery else canSubmitPickup

    fun requestLeave() {
        showLeaveDialog = true
    }

    fun savePendingOrder() {
        repository.savePendingOrder(
            PendingOrderUi(
                orderNumber = System.currentTimeMillis().toString().takeLast(9),
                method = method,
                items = orderItems,
                itemIds = orderItems.map { it.goods.id }.toSet(),
                customerName = if (isDelivery) receiverName.trim() else pickupName.trim(),
                phone = if (isDelivery) receiverPhone.trim() else pickupPhone.trim(),
                pickupShopName = if (isDelivery) null else pickupShopLabel(selectedPickupShop),
                address = if (isDelivery) address.trim() else null,
                deliveryRequest = if (isDelivery) deliveryRequest else null,
            ),
        )
    }

    BackHandler {
        requestLeave()
    }

    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(
            title = if (isDelivery) "배송 결제" else "픽업 예약",
            onBack = ::requestLeave,
            actions = {
                IconButton(onClick = ::requestLeave) {
                    Icon(Icons.Default.Close, contentDescription = "닫기", tint = IumTextTertiary)
                }
            },
        )
        LazyColumn(
            state = checkoutListState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                CheckoutIntroCard(
                    eyebrow = if (isDelivery) "Delivery Payment" else "Pickup Reservation",
                    title = if (isDelivery) "배송 결제" else "픽업 예약",
                    body = if (isDelivery) {
                        "배송 받을 정보를 입력하면 주문 상품을 원하는 주소로 받아볼 수 있어요."
                    } else {
                        "국립중앙박물관 상품관에서 받을 상품을 미리 예약하고, 현장에서 빠르게 확인할 수 있어요."
                    },
                )
            }
            if (isDelivery) {
                item {
                    SectionTitle("배송 정보", trailing = "2-3일")
                    IumOutlinedCard(modifier = Modifier.padding(top = 10.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            EditableCheckoutField(
                                "받는 분",
                                receiverName,
                                onValueChange = { receiverName = it },
                                onTouched = { receiverNameTouched = true },
                                isError = receiverNameTouched && !isReceiverNameValid,
                            )
                            EditableCheckoutField(
                                label = "연락처",
                                value = receiverPhone,
                                onValueChange = { receiverPhone = it.filter(Char::isDigit) },
                                onTouched = { receiverPhoneTouched = true },
                                keyboardType = KeyboardType.Number,
                                isError = receiverPhoneTouched && !isReceiverPhoneValid,
                            )
                            EditableCheckoutField(
                                "배송지 (도로명주소)",
                                address,
                                onValueChange = { address = it },
                                onTouched = { addressTouched = true },
                                placeholder = "도로명주소를 입력해 주세요",
                                isError = addressTouched && address.isBlank(),
                            )
                            DeliveryRequestDropdown(
                                selected = deliveryRequest,
                                onSelected = { deliveryRequest = it },
                            )
                        }
                    }
                }
            } else {
                item {
                    SectionTitle("픽업 정보", trailing = "상품관 선택")
                    PickupShopSection(
                        selectedShop = selectedPickupShop,
                        onSelectShop = {
                            selectedPickupShop = it
                            pickupShopTouched = true
                        },
                        showSelectionError = pickupShopTouched && selectedPickupShop == null,
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }
                item {
                    PickupReservationNotice()
                }
            }
            item {
                CheckoutOrderItemsSection(repository = repository, items = orderItems)
            }
            if (!isDelivery) {
                item {
                    SectionTitle("예약자 정보")
                    IumOutlinedCard(modifier = Modifier.padding(top = 10.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            EditableCheckoutField(
                                "이름",
                                pickupName,
                                onValueChange = { pickupName = it },
                                onTouched = { pickupNameTouched = true },
                                isError = pickupNameTouched && !isPickupNameValid,
                            )
                            EditableCheckoutField(
                                label = "연락처",
                                value = pickupPhone,
                                onValueChange = { pickupPhone = it.filter(Char::isDigit) },
                                onTouched = { pickupPhoneTouched = true },
                                keyboardType = KeyboardType.Number,
                                isError = pickupPhoneTouched && !isPickupPhoneValid,
                            )
                        }
                    }
                }
            }
            item {
                CheckoutAmountSection(total = total)
            }
        }
        Surface(color = IumBackground, shadowElevation = 8.dp) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 14.dp)) {
                IumPrimaryButton(
                    text = if (isDelivery) "배송 주문하기" else "픽업 주문하기",
                    enabled = canSubmit,
                    onClick = {
                        if (!isDelivery && selectedPickupShop == null) {
                            pickupShopTouched = true
                            checkoutScope.launch {
                                checkoutListState.animateScrollToItem(1)
                            }
                        } else {
                            savePendingOrder()
                            onPayment(method)
                        }
                    },
                )
            }
        }
    }

    if (showLeaveDialog) {
        UnsavedOrderConfirmDialog(
            onDismiss = { showLeaveDialog = false },
            onConfirm = {
                showLeaveDialog = false
                onBack()
            },
        )
    }
}

@Composable
private fun CheckoutIntroCard(eyebrow: String, title: String, body: String) {
    IumOutlinedCard {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(eyebrow, style = MaterialTheme.typography.labelSmall)
            Text(title, style = MaterialTheme.typography.displayMedium)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
        }
    }
}

@Composable
private fun PickupShopSection(
    selectedShop: String?,
    onSelectShop: (String) -> Unit,
    showSelectionError: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PickupShopCard(
            id = "shop-1",
            title = "국립중앙박물관 상품관 1",
            location = "메인숍 / 서관 1층 으뜸홀 옆",
            body = "안내 데스크 근처에 위치하며, 가장 규모가 크고 다양한 문화상품을 갖추고 있습니다. 서관 1층 어린이박물관 근처에는 어린이 전용 상품관도 마련되어 있습니다.",
            selected = selectedShop == "shop-1",
            onSelect = onSelectShop,
        )
        PickupShopCard(
            id = "shop-2",
            title = "국립중앙박물관 상품관 2",
            location = "상설전시관 1층 중앙",
            body = "전시 관람 도중이나 관람을 마친 후 기념품을 구매하기 좋습니다.",
            selected = selectedShop == "shop-2",
            onSelect = onSelectShop,
        )
        if (showSelectionError) {
            Text("상품관을 선택해주세요.", style = MaterialTheme.typography.labelSmall, color = IumError)
        }
    }
}

@Composable
private fun PickupShopCard(
    id: String,
    title: String,
    location: String,
    body: String,
    selected: Boolean,
    onSelect: (String) -> Unit,
) {
    val shape = RoundedCornerShape(8.dp)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .border(1.dp, if (selected) IumBrand else IumBorder.copy(alpha = 0.7f), shape)
            .clickable { onSelect(id) },
        shape = shape,
        color = if (selected) IumBrandSoft.copy(alpha = 0.45f) else IumSurface,
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(IumBrand),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = Color.White)
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(title, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                Text(location, style = MaterialTheme.typography.labelSmall, color = IumTextPrimary, fontWeight = FontWeight.SemiBold)
                Text(body, style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
            }
        }
    }
}

@Composable
private fun PickupReservationNotice() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(IumBrandSoft.copy(alpha = 0.65f))
            .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Info, contentDescription = null, tint = IumBrand, modifier = Modifier.size(24.dp))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("픽업 안내", style = MaterialTheme.typography.labelLarge, color = IumBrand, fontWeight = FontWeight.SemiBold)
            Text(
                "픽업 예약이 완료되면 예약 완료 화면에서 예약 내역과 상품관 위치를 확인할 수 있어요.",
                style = MaterialTheme.typography.labelSmall,
                color = IumTextSecondary,
            )
        }
    }
}

@Composable
private fun CheckoutOrderItemsSection(repository: DemoIumRepository, items: List<com.ium.app.data.CartItemUi>) {
    SectionTitle("주문 상품")
    Column(
        modifier = Modifier.padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items.forEach { item ->
            IumOutlinedCard {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = item.goods.imageUrl,
                        contentDescription = item.goods.name,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.goods.name, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                        Text("${item.quantity}개", style = MaterialTheme.typography.labelSmall, color = IumTextSecondary)
                    }
                    Text(formatWon(item.goods.price * item.quantity), style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                }
            }
        }
    }
}

@Composable
private fun EditableCheckoutField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onTouched: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text,
    placeholder: String = "",
    isError: Boolean = false,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = IumTextPrimary)
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.labelLarge.copy(color = IumTextPrimary),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(6.dp))
                .border(1.dp, if (isError) IumError else IumBorderSubtle, RoundedCornerShape(6.dp))
                .onFocusChanged { focusState ->
                    if (focusState.isFocused) {
                        onTouched()
                    }
                }
                .padding(horizontal = 16.dp),
            decorationBox = { innerTextField ->
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.CenterStart) {
                    if (value.isBlank() && placeholder.isNotBlank()) {
                        Text(placeholder, style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
                    }
                    innerTextField()
                }
            },
        )
        if (isError) {
            Text("올바른 형식으로 입력해주세요.", style = MaterialTheme.typography.labelSmall, color = IumError)
        }
    }
}

private fun isValidKoreanMobileNumber(value: String): Boolean = Regex("^010\\d{8}$").matches(value)

private fun pickupShopLabel(shopId: String?): String = when (shopId) {
    "shop-1" -> "국립중앙박물관 상품관 1"
    "shop-2" -> "국립중앙박물관 상품관 2"
    else -> "국립중앙박물관 상품관"
}

@Composable
private fun DeliveryRequestDropdown(
    selected: String,
    onSelected: (String) -> Unit,
) {
    val options = listOf("문 앞에 놓아주세요", "경비실에 맡겨주세요", "배송 전 연락주세요", "직접 받을게요")
    var expanded by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    var menuWidth by remember { mutableStateOf<Dp?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("배송 요청사항", style = MaterialTheme.typography.labelSmall, color = IumTextPrimary)
        Box(Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .border(1.dp, IumBorderSubtle, RoundedCornerShape(6.dp))
                    .clickable { expanded = true }
                    .onSizeChanged { size -> menuWidth = with(density) { size.width.toDp() } }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(selected, style = MaterialTheme.typography.labelSmall, color = IumTextPrimary)
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = IumTextTertiary, modifier = Modifier.size(18.dp))
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .then(menuWidth?.let { Modifier.width(it) } ?: Modifier.fillMaxWidth())
                    .background(IumSurface),
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CheckoutAmountSection(total: Int) {
    SectionTitle("최종 결제 금액")
    IumOutlinedCard(modifier = Modifier.padding(top = 10.dp)) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("상품 금액", style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
                Text(formatWon(total), style = MaterialTheme.typography.bodyMedium, color = IumTextPrimary)
            }
            HorizontalDivider(color = IumBorderSubtle)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("최종 결제 금액", style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                Text(formatWon(total), style = MaterialTheme.typography.displayMedium, color = IumBrand, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun OrderHistoryScreen(
    repository: DemoIumRepository,
    onBack: () -> Unit,
    onOrderDetail: (String) -> Unit,
) {
    var selectedFilter by remember { mutableStateOf<CartDeliveryMethod?>(null) }
    val apiClient = remember { IumApiClient() }
    val userId = repository.authSession?.user?.id ?: "demo-user"
    BackHandler {
        onBack()
    }
    LaunchedEffect(userId) {
        runCatching {
            withContext(Dispatchers.IO) { apiClient.fetchOrders(userId) }
        }.onSuccess { remoteOrders ->
            repository.replaceOrderHistory(remoteOrders)
        }
    }
    val orders = repository.orderHistory()
        .filter { order -> selectedFilter == null || order.method == selectedFilter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IumBackground),
    ) {
        IumDetailTopBar(title = "결제내역", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OrderHistoryFilterChip(
                        text = "전체",
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                    )
                    OrderHistoryFilterChip(
                        text = "픽업",
                        selected = selectedFilter == CartDeliveryMethod.Pickup,
                        onClick = { selectedFilter = CartDeliveryMethod.Pickup },
                    )
                    OrderHistoryFilterChip(
                        text = "배송",
                        selected = selectedFilter == CartDeliveryMethod.Delivery,
                        onClick = { selectedFilter = CartDeliveryMethod.Delivery },
                    )
                }
            }

            if (orders.isEmpty()) {
                item {
                    IumOutlinedCard {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text("결제내역이 없어요", style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                            Text(
                                "굿즈를 주문하면 이곳에서 주문 상태와 상세 내역을 확인할 수 있어요.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IumTextSecondary,
                            )
                        }
                    }
                }
            } else {
                items(orders, key = { it.orderNumber }) { order ->
                    OrderHistoryCard(order = order, onOrderDetail = { onOrderDetail(order.orderNumber) })
                }
            }
        }
    }
}

@Composable
private fun OrderHistoryFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(50)
    Text(
        text,
        modifier = Modifier
            .clip(shape)
            .background(if (selected) IumBrand else IumSurface)
            .border(1.dp, if (selected) IumBrand else IumBorderSubtle, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        style = MaterialTheme.typography.labelLarge,
        color = if (selected) Color.White else IumTextSecondary,
        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
    )
}

@Composable
private fun OrderHistoryCard(
    order: PendingOrderUi,
    onOrderDetail: () -> Unit,
) {
    val firstItem = order.items.firstOrNull()
    val orderName = when {
        firstItem == null -> "주문 상품"
        order.items.size == 1 -> firstItem.goods.name
        else -> "${firstItem.goods.name} 외 ${order.items.size - 1}건"
    }
    val total = order.items.sumOf { it.goods.price * it.quantity }

    IumOutlinedCard {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(order.status, style = MaterialTheme.typography.titleMedium, color = IumTextPrimary, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AsyncImage(
                    model = firstItem?.goods?.imageUrl,
                    contentDescription = firstItem?.goods?.name,
                    modifier = Modifier
                        .size(82.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(IumSurfaceMuted),
                    contentScale = ContentScale.Crop,
                )
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(formatOrderHistoryDate(order.orderedAtMillis), style = MaterialTheme.typography.labelLarge, color = IumTextTertiary)
                    Text(orderName, style = MaterialTheme.typography.titleMedium, color = IumTextPrimary, maxLines = 2)
                    Text(formatWon(total), style = MaterialTheme.typography.titleMedium, color = IumTextPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        "주문상세 >",
                        modifier = Modifier.clickable(onClick = onOrderDetail),
                        style = MaterialTheme.typography.labelLarge,
                        color = IumBrandDark,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

private fun formatOrderHistoryDate(value: Long): String =
    "${SimpleDateFormat("MM. dd.", Locale.KOREA).format(Date(value))} 결제"

private fun orderStatusStep(status: String, isDelivery: Boolean): Int = when {
    status.contains("픽업완료") || status.contains("픽업 완료") -> 2
    status.contains("배송완료") || status.contains("배송 완료") -> 3
    isDelivery && status.contains("배송중") -> 2
    status.contains("상품") -> 1
    else -> 0
}

@Composable
fun OrderCompleteScreen(
    repository: DemoIumRepository,
    method: CartDeliveryMethod,
    orderNumber: String? = null,
    onClose: () -> Unit,
    onContinueShopping: () -> Unit,
    onOrderHistory: () -> Unit,
) {
    val order = orderNumber?.let { repository.orderByNumber(it) } ?: repository.pendingOrder
    val orderItems = order?.items ?: repository.checkoutItems(method)
    val total = orderItems.sumOf { it.goods.price * it.quantity }
    val displayOrderNumber = order?.orderNumber ?: remember(method, orderItems.size, total) {
        System.currentTimeMillis().toString().takeLast(9)
    }
    val displayMethod = order?.method ?: method
    val isDelivery = displayMethod == CartDeliveryMethod.Delivery
    val orderStatus = order?.status ?: "상품 준비중"
    val userName = order?.customerName?.takeIf { it.isNotBlank() }
        ?: repository.authSession?.user?.displayName?.takeIf { it.isNotBlank() }
        ?: "고객"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(IumBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.align(Alignment.CenterEnd),
            ) {
                Icon(Icons.Default.Close, contentDescription = "닫기", tint = IumTextPrimary)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 24.dp, top = 8.dp, end = 24.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item {
                OrderCompleteHero(isDelivery = isDelivery)
            }
            item {
                OrderProgressSteps(
                    steps = if (isDelivery) {
                        listOf("결제완료", "상품 준비중", "배송중", "배송완료")
                    } else {
                        listOf("주문 접수", "상품 준비중", "픽업 완료")
                    },
                    currentStep = orderStatusStep(orderStatus, isDelivery),
                    notice = if (isDelivery) {
                        "상품이 발송되면 알림으로 알려드릴게요."
                    } else {
                        "픽업 준비가 완료되면 알림으로 알려드릴게요."
                    },
                )
            }
            item {
                OrderCompleteItemsSection(
                    orderItems = orderItems,
                    orderNumber = displayOrderNumber,
                    total = total,
                )
            }
            item {
                OrderCompletePaymentSection(total = total)
            }
            item {
                OrderCompleteReceiveSection(
                    isDelivery = isDelivery,
                    userName = userName,
                    phone = order?.phone.orEmpty(),
                    pickupShopName = order?.pickupShopName ?: pickupShopLabel(null),
                    address = order?.address.orEmpty(),
                    deliveryRequest = order?.deliveryRequest.orEmpty(),
                )
            }
        }

        Surface(color = IumSurface, shadowElevation = 10.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, top = 6.dp, end = 24.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                IumPrimaryButton(
                    text = "쇼핑 계속하기",
                    onClick = onContinueShopping,
                    modifier = Modifier.weight(1f),
                )
                IumPrimaryButton(
                    text = "전체 주문내역",
                    onClick = onOrderHistory,
                    modifier = Modifier.weight(1f),
                    filled = false,
                )
            }
        }
    }
}

@Composable
private fun OrderCompleteHero(isDelivery: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(IumBrand),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
        }
        Text(
            if (isDelivery) "주문이 정상적으로 완료되었습니다." else "픽업이 정상적으로 예약되었습니다.",
            style = MaterialTheme.typography.titleMedium,
            color = IumTextPrimary,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun OrderProgressSteps(
    steps: List<String>,
    currentStep: Int,
    notice: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            steps.forEachIndexed { index, _ ->
                PickupStepDot(active = index <= currentStep, current = index == currentStep, modifier = Modifier.weight(1f))
                if (index < steps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(2.dp)
                            .background(if (index < currentStep) IumBrand else IumBorderSubtle),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            steps.forEachIndexed { index, step ->
                Text(
                    step,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (index == currentStep) IumBrand else IumTextTertiary,
                    fontWeight = if (index == currentStep) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                )
                if (index < steps.lastIndex) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(IumBrandSoft.copy(alpha = 0.45f))
                .padding(horizontal = 14.dp, vertical = 11.dp),
        ) {
            Text(
                notice,
                style = MaterialTheme.typography.labelSmall,
                color = IumBrand,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
private fun PickupStepDot(
    active: Boolean,
    current: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(if (current) 18.dp else 14.dp)
                .clip(CircleShape)
                .background(if (active) IumBrand else IumBorderSubtle),
            contentAlignment = Alignment.Center,
        ) {
            if (current) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                )
            }
        }
    }
}

@Composable
private fun OrderCompleteItemsSection(
    orderItems: List<com.ium.app.data.CartItemUi>,
    orderNumber: String,
    total: Int,
) {
    OrderCompleteSectionCard(title = "주문상품 정보") {
        if (orderItems.isEmpty()) {
            Text("주문 상품 정보가 없습니다.", style = MaterialTheme.typography.bodyMedium, color = IumTextSecondary)
        } else {
            val totalQuantity = orderItems.sumOf { it.quantity }
            orderItems.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = item.goods.imageUrl,
                        contentDescription = item.goods.name,
                        modifier = Modifier
                            .size(82.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(item.goods.name, style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                        Text(formatWon(item.goods.price), style = MaterialTheme.typography.bodyMedium, color = IumTextPrimary)
                        Text("수량: ${item.quantity}개", style = MaterialTheme.typography.bodyMedium, color = IumTextPrimary)
                    }
                }
                if (index < orderItems.lastIndex) {
                    HorizontalDivider(color = IumBorderSubtle, modifier = Modifier.padding(vertical = 14.dp))
                } else {
                    Spacer(Modifier.height(18.dp))
                }
            }
            OrderCompleteInfoRow("주문번호", orderNumber)
            OrderCompleteInfoRow("주문 수량", "${totalQuantity}개")
            OrderCompleteInfoRow("총 금액", formatWon(total))
        }
    }
}

@Composable
private fun OrderCompletePaymentSection(total: Int) {
    OrderCompleteSectionCard(title = "결제 정보") {
        OrderCompleteInfoRow("결제수단", "토스페이먼츠")
        OrderCompleteInfoRow("상품금액", formatWon(total))
        OrderCompleteInfoRow("할인금액", "0원")
        HorizontalDivider(color = IumBorderSubtle, modifier = Modifier.padding(vertical = 12.dp))
        OrderCompleteInfoRow("최종 결제 금액", formatWon(total), strongValue = true)
    }
}

@Composable
private fun OrderCompleteReceiveSection(
    isDelivery: Boolean,
    userName: String,
    phone: String,
    pickupShopName: String,
    address: String,
    deliveryRequest: String,
) {
    val formattedPhone = formatPhoneNumber(phone).ifBlank { "주문서에 입력한 연락처" }

    OrderCompleteSectionCard(title = if (isDelivery) "배송 정보" else "픽업 정보") {
        if (isDelivery) {
            OrderCompleteInfoRow("받으시는 분", userName)
            OrderCompleteInfoRow("연락처", formattedPhone)
            OrderCompleteInfoRow("배송지", address.ifBlank { "주문서에 입력한 배송지" })
            OrderCompleteInfoRow("배송 요청사항", deliveryRequest.ifBlank { "요청사항 없음" })
        } else {
            OrderCompleteInfoRow("예약자명", userName)
            OrderCompleteInfoRow("연락처", formattedPhone)
            OrderCompleteInfoRow("픽업 장소", pickupShopName)
        }
    }
}

private fun formatPhoneNumber(value: String): String {
    val digits = value.filter(Char::isDigit)
    return if (digits.length == 11) {
        "${digits.substring(0, 3)}-${digits.substring(3, 7)}-${digits.substring(7)}"
    } else {
        value
    }
}

@Composable
private fun OrderCompleteSectionCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    var expanded by remember { mutableStateOf(true) }
    val arrowRotation by animateFloatAsState(targetValue = if (expanded) 180f else 0f, label = "order-section-arrow")

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, IumBorderSubtle, RoundedCornerShape(2.dp)),
        color = IumSurface,
        shape = RoundedCornerShape(2.dp),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge, color = IumTextPrimary)
                IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Default.KeyboardArrowDown,
                        contentDescription = if (expanded) "접기" else "펼치기",
                        tint = IumTextTertiary,
                        modifier = Modifier.rotate(arrowRotation),
                    )
                }
            }
            AnimatedVisibility(visible = expanded) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Spacer(Modifier.height(6.dp))
                    content()
                }
            }
        }
    }
}

@Composable
private fun OrderCompleteInfoRow(
    label: String,
    value: String,
    strongValue: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            label,
            modifier = Modifier.width(92.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = IumTextTertiary,
        )
        Text(
            value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = IumTextPrimary,
            fontWeight = if (strongValue) FontWeight.Bold else FontWeight.Normal,
        )
    }
}

@Composable
private fun UnsavedOrderConfirmDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
) {
    IumConfirmDialog(
        title = "주문을 중단할까요?",
        message = "주문 정보가 저장되지 않을 수 있습니다.",
        dismissLabel = "계속 작성",
        confirmLabel = "나가기",
        onDismiss = onDismiss,
        onConfirm = onConfirm,
    )
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TossPaymentScreen(
    repository: DemoIumRepository,
    method: CartDeliveryMethod,
    onBack: () -> Unit,
    onPaymentFinished: () -> Unit,
) {
    val orderItems = repository.cartItems(method)
    val amount = orderItems.sumOf { it.goods.price * it.quantity }
    val apiClient = remember { IumApiClient() }
    val paymentScope = rememberCoroutineScope()
    val orderName = when {
        orderItems.isEmpty() -> "이음 뮤지엄 굿즈"
        orderItems.size == 1 -> orderItems.first().goods.name
        else -> "${orderItems.first().goods.name} 외 ${orderItems.size - 1}건"
    }
    var message by remember { mutableStateOf<String?>(null) }
    var showLeaveDialog by remember { mutableStateOf(false) }

    fun requestLeave() {
        showLeaveDialog = true
    }

    BackHandler {
        requestLeave()
    }

    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(
            title = if (method == CartDeliveryMethod.Delivery) "배송 결제" else "픽업 결제",
            onBack = ::requestLeave,
            actions = {
                IconButton(onClick = ::requestLeave) {
                    Icon(Icons.Default.Close, contentDescription = "닫기", tint = IumTextTertiary)
                }
            },
        )
        message?.let { text ->
            IumInfoBanner(
                title = "결제 안내",
                body = text,
            )
        }
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.javaScriptCanOpenWindowsAutomatically = true
                    webChromeClient = WebChromeClient()
                    addJavascriptInterface(
                        object {
                            @JavascriptInterface
                            fun reportError(errorMessage: String) {
                                post { message = errorMessage }
                            }
                        },
                        "IumPayment",
                    )
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                            val url = request.url.toString()
                            return handleTossPaymentUrl(
                                context = context,
                                url = url,
                                onSuccess = {
                                    message = "결제가 완료되었어요."
                                    paymentScope.launch {
                                        runCatching {
                                            withContext(Dispatchers.IO) {
                                                repository.pendingOrder?.let { pendingOrder ->
                                                    apiClient.createOrder(
                                                        userId = repository.authSession?.user?.id ?: "demo-user",
                                                        order = pendingOrder,
                                                        items = orderItems,
                                                        totalAmount = amount,
                                                    )
                                                }
                                            }
                                        }.onFailure { error ->
                                            message = "주문 저장에 실패했어요. ${error.message.orEmpty()}"
                                        }.onSuccess {
                                            repository.completePendingOrder()
                                            repository.removePendingCheckoutItems()
                                            onPaymentFinished()
                                        }
                                    }
                                },
                                onFail = { failMessage ->
                                    message = failMessage
                                },
                            )
                        }
                    }
                    loadDataWithBaseURL(
                        "https://ium.app",
                        tossPaymentWindowHtml(
                            clientKey = BuildConfig.TOSS_PAYMENTS_CLIENT_KEY,
                            amount = amount,
                            orderId = "ium-${method.name.lowercase()}-${System.currentTimeMillis()}",
                            orderName = orderName,
                            customerName = repository.authSession?.user?.displayName ?: "이음 고객",
                        ),
                        "text/html",
                        "UTF-8",
                        null,
                    )
                }
            },
        )
    }

    if (showLeaveDialog) {
        UnsavedOrderConfirmDialog(
            onDismiss = { showLeaveDialog = false },
            onConfirm = {
                showLeaveDialog = false
                onBack()
            },
        )
    }
}

private fun handleTossPaymentUrl(
    context: Context,
    url: String,
    onSuccess: () -> Unit,
    onFail: (String) -> Unit,
): Boolean {
    return when {
        url.startsWith("ium://payment/success") -> {
            onSuccess()
            true
        }
        url.startsWith("ium://payment/fail") -> {
            onFail("결제가 완료되지 않았어요. 다시 시도해 주세요.")
            true
        }
        url.startsWith("intent://") -> {
            openExternalPaymentIntent(context, url, onFail)
            true
        }
        !url.startsWith("http://") && !url.startsWith("https://") -> {
            openExternalPaymentScheme(context, url, onFail)
            true
        }
        else -> false
    }
}

private fun openExternalPaymentIntent(
    context: Context,
    url: String,
    onFail: (String) -> Unit,
) {
    runCatching {
        val intent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            component = null
            selector = null
        }
        val fallbackUrl = intent.getStringExtra("browser_fallback_url")
        try {
            context.startActivity(intent)
        } catch (error: ActivityNotFoundException) {
            if (fallbackUrl != null) {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)))
            } else {
                val packageName = intent.`package`
                if (packageName != null) {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
                } else {
                    throw error
                }
            }
        }
    }.onFailure {
        onFail("결제 앱을 열 수 없어요. 토스 또는 결제 앱 설치 상태를 확인해 주세요.")
    }
}

private fun openExternalPaymentScheme(
    context: Context,
    url: String,
    onFail: (String) -> Unit,
) {
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        onFail("결제 앱을 열 수 없어요. 토스 또는 결제 앱 설치 상태를 확인해 주세요.")
    }
}

private fun tossPaymentWindowHtml(
    clientKey: String,
    amount: Int,
    orderId: String,
    orderName: String,
    customerName: String,
): String {
    fun String.escapeJs(): String = replace("\\", "\\\\").replace("'", "\\'")
    return """
        <!doctype html>
        <html lang="ko">
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0" />
          <script src="https://js.tosspayments.com/v2/standard"></script>
          <style>
            body { margin: 0; padding: 20px; font-family: sans-serif; background: #fff; color: #191f28; }
            .title { font-size: 20px; font-weight: 700; margin-bottom: 6px; }
            .subtitle { font-size: 13px; color: #6b7280; margin-bottom: 24px; }
            .notice { padding: 14px; border-radius: 8px; background: #f3f4f6; color: #4b5563; font-size: 13px; line-height: 1.5; }
          </style>
        </head>
        <body>
          <div class="title">${orderName.escapeJs()}</div>
          <div class="subtitle">결제 금액 ${"%,d".format(amount)}원</div>
          <div class="notice">토스페이먼츠 결제창으로 이동하고 있어요.</div>
          <script>
            async function main() {
              try {
                const tossPayments = TossPayments('${clientKey.escapeJs()}');
                const payment = tossPayments.payment({ customerKey: TossPayments.ANONYMOUS });
                await payment.requestPayment({
                  method: 'CARD',
                  amount: { currency: 'KRW', value: $amount },
                  orderId: '${orderId.escapeJs()}',
                  orderName: '${orderName.escapeJs()}',
                  successUrl: 'ium://payment/success',
                  failUrl: 'ium://payment/fail',
                  customerName: '${customerName.escapeJs()}'
                });
              } catch (error) {
                window.IumPayment.reportError(error.message || '결제를 시작할 수 없어요.');
              }
            }
            main();
          </script>
        </body>
        </html>
    """.trimIndent()
}

@Composable
private fun LegacyCheckoutScreen(repository: DemoIumRepository, onBack: () -> Unit) {
    val cartItems = repository.cartItems()
    val total = repository.cartTotal()
    var deliverySelected by remember { mutableStateOf(false) }
    val deliveryFee = if (deliverySelected) 3000 else 0
    val paymentTotal = total + deliveryFee

    Column(Modifier.fillMaxSize()) {
        IumDetailTopBar(
            title = "구매 예약",
            onBack = onBack,
            actions = {
                IconButton(onClick = onBack) {
                    Icon(Icons.Default.Close, contentDescription = "닫기", tint = IumTextTertiary)
                }
            },
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item {
                IumOutlinedCard {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Order Method", style = MaterialTheme.typography.labelSmall)
                        Text("픽업 예약 또는 배송 결제", style = MaterialTheme.typography.displayMedium)
                        Text(
                            "전시장에서는 빠르게 픽업 예약을, 관람 후에는 주소와 결제수단을 입력해 배송까지 이어갈 수 있어요.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CheckoutModeButton("픽업", selected = !deliverySelected, modifier = Modifier.weight(1f)) {
                        deliverySelected = false
                    }
                    CheckoutModeButton("배송", selected = deliverySelected, modifier = Modifier.weight(1f)) {
                        deliverySelected = true
                    }
                }
            }
            if (!repository.isLoggedIn) {
                item {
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
                        Icon(Icons.Default.Info, contentDescription = null, tint = IumBrand, modifier = Modifier.size(20.dp))
                        Column {
                            Text("예약 저장과 결제는 로그인이 필요해요", style = MaterialTheme.typography.labelLarge, color = IumBrand)
                            Text(
                                "로그인 후 원래 장바구니와 구매 화면으로 돌아옵니다.",
                                style = MaterialTheme.typography.labelSmall,
                                color = IumTextSecondary,
                            )
                        }
                    }
                }
            }
            if (deliverySelected) {
                item {
                    SectionTitle("배송 정보", trailing = "2-3일")
                    IumOutlinedCard(modifier = Modifier.padding(top = 10.dp)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            CheckoutField(label = "받는 분", placeholder = "로그인 후 자동 입력")
                            CheckoutField(label = "연락처", placeholder = "배송 안내를 받을 연락처")
                            CheckoutField(label = "배송지", placeholder = "주소를 입력해 주세요")
                            CheckoutField(label = "배송 요청사항", placeholder = "문 앞에 놓아주세요", trailingIcon = true)
                        }
                    }
                }
            } else {
                item {
                    SectionTitle("픽업 정보", trailing = "예상 20분")
                    IumOutlinedCard(modifier = Modifier.padding(top = 10.dp)) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(IumBrand),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.ShoppingBag, contentDescription = null, tint = Color.White)
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("국립현대미술관 뮤지엄 숍", style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                                Text("1층 아트숍 카운터 · 관람 종료 후 수령", style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
                                Text(
                                    "예약 완료 화면을 직원에게 보여주면 준비된 굿즈를 확인할 수 있어요.",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                }
            }
            item {
                SectionTitle("예약 상품")
            }
            items(cartItems) { item ->
                IumOutlinedCard {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AsyncImage(
                            model = item.goods.imageUrl,
                            contentDescription = item.goods.name,
                            modifier = Modifier
                                .size(76.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop,
                        )
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.goods.name, style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                            Text("${item.quantity}개", style = MaterialTheme.typography.labelSmall, color = IumTextSecondary)
                        }
                        Text(formatWon(item.goods.price * item.quantity), style = MaterialTheme.typography.labelLarge, color = IumTextPrimary)
                    }
                }
            }
            item {
                SectionTitle("예약자 정보")
                IumOutlinedCard(modifier = Modifier.padding(top = 10.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        CheckoutField(label = "이름", placeholder = "로그인 후 자동 입력")
                        CheckoutField(label = "연락처", placeholder = "픽업 알림을 받을 연락처")
                    }
                }
            }
            if (deliverySelected) {
                item {
                    SectionTitle("결제 수단")
                    Column(
                        modifier = Modifier.padding(top = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PaymentMethodRow("간편 카드 결제", selected = true)
                        PaymentMethodRow("카카오페이 / 네이버페이", selected = false)
                        PaymentMethodRow("계좌이체", selected = false)
                    }
                }
            }
            item {
                SectionTitle(if (deliverySelected) "결제 금액" else "예약 금액")
                IumOutlinedCard(modifier = Modifier.padding(top = 10.dp)) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("상품 금액", style = MaterialTheme.typography.bodyMedium)
                            Text(formatWon(total), style = MaterialTheme.typography.bodyMedium)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(if (deliverySelected) "배송비" else "예약 수수료", style = MaterialTheme.typography.bodyMedium)
                            Text(formatWon(deliveryFee), style = MaterialTheme.typography.bodyMedium)
                        }
                        HorizontalDivider(color = IumBorderSubtle)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            Text(if (deliverySelected) "총 결제 금액" else "총 예약 금액", style = MaterialTheme.typography.titleMedium, color = IumTextPrimary)
                            Text(formatWon(paymentTotal), style = MaterialTheme.typography.displayMedium, color = IumBrand)
                        }
                    }
                }
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(IumSurfaceMuted)
                        .border(1.dp, IumBorderSubtle, RoundedCornerShape(8.dp))
                        .padding(16.dp),
                ) {
                    Text(
                        if (deliverySelected) {
                            "배송 결제는 로그인 후 진행되며, 결제 완료 내역은 마이페이지에서 확인할 수 있습니다."
                        } else {
                            "픽업 예약은 재고 확보 요청이며, 실제 결제와 수령 확인은 뮤지엄 숍 카운터에서 진행됩니다."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = IumTextTertiary,
                    )
                }
            }
        }
        Surface(color = IumBackground, shadowElevation = 8.dp) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 14.dp)) {
                IumPrimaryButton(
                    text = when {
                        deliverySelected && repository.isLoggedIn -> "${formatWon(paymentTotal)} 결제하기"
                        deliverySelected -> "로그인하고 ${formatWon(paymentTotal)} 결제하기"
                        repository.isLoggedIn -> "예약 저장하기"
                        else -> "로그인하고 예약 저장하기"
                    },
                    onClick = onBack,
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, trailing: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = IumBrand)
        if (trailing != null) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(IumSurfaceMuted)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(trailing, style = MaterialTheme.typography.labelSmall, color = IumBrand)
            }
        }
    }
}

@Composable
private fun CheckoutModeButton(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (selected) IumBrand else IumSurfaceMuted)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else IumTextSecondary)
    }
}

@Composable
private fun CheckoutField(label: String, placeholder: String, trailingIcon: Boolean = false) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = IumTextPrimary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(IumSurfaceMuted)
                .border(1.dp, IumBorderSubtle, RoundedCornerShape(6.dp))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(placeholder, style = MaterialTheme.typography.labelSmall, color = IumTextTertiary)
            if (trailingIcon) {
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = IumTextTertiary, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun PaymentMethodRow(text: String, selected: Boolean) {
    val shape = RoundedCornerShape(6.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .background(if (selected) IumBrandSoft.copy(alpha = 0.55f) else IumSurface)
            .border(1.dp, if (selected) IumBrand else IumBorderSubtle, shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .border(1.dp, if (selected) IumBrand else IumBorderSubtle, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(IumBrand),
                )
            }
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = IumTextSecondary)
    }
}
