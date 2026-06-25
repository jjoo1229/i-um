package com.ium.app

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ium.app.auth.GoogleAuthClient
import com.ium.app.data.AuthApiClient
import com.ium.app.data.CartDeliveryMethod
import com.ium.app.data.DemoIumRepository
import com.ium.app.data.IumApiClient
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumBrandDark
import com.ium.app.theme.IumTheme
import com.ium.app.ui.components.IumBottomBar
import com.ium.app.ui.screens.AiChatScreen
import com.ium.app.ui.screens.ArtifactExperienceScreen
import com.ium.app.ui.screens.ArtworkDetailScreen
import com.ium.app.ui.screens.ArtworkListScreen
import com.ium.app.ui.screens.ArtworkNoteScreen
import com.ium.app.ui.screens.AudioDocentScreen
import com.ium.app.ui.screens.CartScreen
import com.ium.app.ui.screens.CheckoutScreen
import com.ium.app.ui.screens.GoodsScreen
import com.ium.app.ui.screens.GoodsDetailScreen
import com.ium.app.ui.screens.HomeScreen
import com.ium.app.ui.screens.LikedGoodsScreen
import com.ium.app.ui.screens.LoginScreen
import com.ium.app.ui.screens.MyPageScreen
import com.ium.app.ui.screens.NfcGuideScreen
import com.ium.app.ui.screens.OrderCompleteScreen
import com.ium.app.ui.screens.OrderHistoryScreen
import com.ium.app.ui.screens.SearchScreen
import com.ium.app.ui.screens.TossPaymentScreen
import com.ium.app.ui.screens.SettingsScreen
import com.ium.app.ui.screens.SplashScreen
import com.ium.app.ui.screens.ViewingHistoryScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun Intent.extractArtworkId(): String? {
    val uri = data ?: return null
    return uri.extractArtworkId()
}

fun Intent.extractExperienceId(): String? {
    val uri = data ?: return null
    return uri.extractExperienceId()
}

fun Uri.extractArtworkId(): String? {
    if (scheme == "ium" && host == "artworks") return pathSegments.lastOrNull()
    if (host == "ium.app" && pathSegments.firstOrNull() == "artworks") return pathSegments.getOrNull(1)
    if (scheme == "https" && pathSegments.firstOrNull() == "artworks") return pathSegments.getOrNull(1)
    return null
}

fun Uri.extractExperienceId(): String? {
    if (scheme == "ium" && host == "experiences") return pathSegments.lastOrNull()
    if (host == "ium.app" && pathSegments.firstOrNull() == "experiences") return pathSegments.getOrNull(1)
    if (scheme == "https" && pathSegments.firstOrNull() == "experiences") return pathSegments.getOrNull(1)
    return null
}

@Composable
fun IumApp(nfcArtworkId: String?, nfcExperienceId: String?) {
    val navController = rememberNavController()
    val repository = remember { DemoIumRepository() }
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val mainActivity = activity as? MainActivity
    val googleAuthClient = remember(activity) { GoogleAuthClient(activity) }
    val authApiClient = remember { AuthApiClient() }
    val iumApiClient = remember { IumApiClient() }
    val coroutineScope = rememberCoroutineScope()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    var pendingProtectedRoute by remember { mutableStateOf<String?>(null) }
    var loginError by remember { mutableStateOf<String?>(null) }

    fun completeLoginNavigation() {
        val targetRoute = pendingProtectedRoute
        pendingProtectedRoute = null
        navController.popBackStack()
        if (targetRoute != null) {
            navController.navigate(targetRoute) {
                launchSingleTop = true
            }
        }
    }

    suspend fun syncUserDataToServer(userId: String) {
        withContext(Dispatchers.IO) {
            repository.likedGoods().forEach { goods ->
                runCatching { iumApiClient.setGoodsLiked(userId, goods.id, true) }
            }
            repository.noteEntries().forEach { (artworkId, note) ->
                runCatching { iumApiClient.saveArtworkNote(userId, artworkId, note) }
            }
            repository.viewingRecords.forEach { record ->
                runCatching { iumApiClient.recordArtworkView(userId, record.artworkId) }
            }
            CartDeliveryMethod.entries.forEach { method ->
                repository.cartItems(method).forEach { item ->
                    runCatching { iumApiClient.addCartItem(userId, item.goods.id, method, item.quantity) }
                }
            }
            repository.orderHistory().forEach { order ->
                runCatching {
                    iumApiClient.createOrder(
                        userId = userId,
                        order = order,
                        items = order.items,
                        totalAmount = order.items.sumOf { it.goods.price * it.quantity },
                    )
                }
            }
        }
    }

    fun startGoogleLogin() {
        if (repository.isAuthLoading) return
        loginError = null
        repository.beginLogin()
        coroutineScope.launch {
            runCatching {
                val credential = googleAuthClient.signIn()
                withContext(Dispatchers.IO) {
                    authApiClient.exchangeGoogleIdToken(credential.idToken)
                }
            }.onSuccess { session ->
                repository.login(session)
                syncUserDataToServer(session.user.id)
                completeLoginNavigation()
            }.onFailure { error ->
                repository.failLogin()
                loginError = error.message ?: "Google 로그인에 실패했습니다."
            }
        }
    }

    fun requestLogin(targetRoute: String? = null) {
        pendingProtectedRoute = targetRoute
        navController.navigate(Screen.Login.route) {
            launchSingleTop = true
        }
    }

    fun navigateProtected(route: String) {
        if (repository.isLoggedIn) {
            navController.navigate(route)
        } else {
            requestLogin(route)
        }
    }

    val showBottomBar = Screen.bottomTabForRoute(currentRoute) != null

    val isNfcScreen = currentRoute == Screen.NfcGuide.route
    val isSplashScreen = currentRoute == null || currentRoute == Screen.Splash.route

    LaunchedEffect(currentRoute) {
        if (isNfcScreen) {
            mainActivity?.disableNfcIntentAbsorber()
        } else {
            mainActivity?.enableNfcIntentAbsorber()
        }
    }

    fun openNfcArtwork(artworkId: String) {
        navController.navigate(Screen.Artwork.route(artworkId)) {
            launchSingleTop = true
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    fun openNfcExperience(experienceId: String) {
        navController.navigate(Screen.Experience.route(experienceId)) {
            launchSingleTop = true
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    LaunchedEffect(nfcArtworkId) {
        if (nfcArtworkId != null && isNfcScreen) {
            openNfcArtwork(nfcArtworkId)
        }
    }

    LaunchedEffect(nfcExperienceId) {
        if (nfcExperienceId != null && isNfcScreen) {
            openNfcExperience(nfcExperienceId)
        }
    }

    val onNfcArtworkTag: (String) -> Unit = { artworkId ->
        navController.navigate(Screen.Artwork.route(artworkId)) {
            launchSingleTop = true
            popUpTo(Screen.Home.route) { saveState = true }
        }
    }
    val onNfcExperienceTag: (String) -> Unit = { experienceId ->
        navController.navigate(Screen.Experience.route(experienceId)) {
            launchSingleTop = true
            popUpTo(Screen.Home.route) { saveState = true }
        }
    }
    IumTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            // 🌟 NFC 화면일 때 하단 시스템 바 영역의 배경이 비치도록 surface 색상을 유지합니다.
            color = when {
                isSplashScreen -> IumBrandDark
                else -> MaterialTheme.colorScheme.surface
            }
        ) {
            Scaffold(
                containerColor = when {
                    isSplashScreen -> IumBrandDark
                    // 콘텐츠가 노출되는 스크린 영역 내부만 검은색으로 밀어줍니다.
                    isNfcScreen -> Color.Black
                    else -> MaterialTheme.colorScheme.background
                },
                contentWindowInsets = when {
                    isSplashScreen -> WindowInsets(0, 0, 0, 0)
                    // NFC 화면일 때는 상단 상태바만 끝까지 확장하고, 하단은 Scaffold padding으로 보존합니다.
                    isNfcScreen -> WindowInsets.statusBars
                    else -> ScaffoldDefaults.contentWindowInsets
                },
                bottomBar = {
                    if (showBottomBar) {
                        IumBottomBar(currentRoute) { screen ->
                            navController.navigate(screen.route) {
                                launchSingleTop = true
                                popUpTo(Screen.Home.route)
                            }
                        }
                    }
                },
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    modifier = if (isSplashScreen) Modifier.fillMaxSize() else Modifier.padding(padding),
                ) {
                    composable(Screen.Splash.route) {
                        SplashScreen {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        }
                    }
                    composable(Screen.Home.route) {
                        HomeScreen(repository) { navController.navigate(it) }
                    }
                    composable(Screen.Search.route) {
                        SearchScreen(
                            repository = repository,
                            onBack = { navController.popBackStack() },
                            onNavigate = { navController.navigate(it) },
                        )
                    }
                    composable(Screen.NfcGuide.route) {
                        NfcGuideScreen(
                            onMyClick = { navController.navigate(Screen.My.route) },
                            onArtworkTag = onNfcArtworkTag,
                            onExperienceTag = onNfcExperienceTag,
                        )
                    }
                    composable(Screen.Goods.route) {
                        GoodsScreen(
                            repository,
                            onNavigate = { navController.navigate(it) },
                        )
                    }
                    composable(
                        Screen.GoodsDetail.route,
                        arguments = listOf(navArgument("goodsId") { type = NavType.StringType }),
                    ) { entry ->
                        GoodsDetailScreen(
                            repository = repository,
                            goodsId = entry.arguments?.getString("goodsId").orEmpty(),
                            onBack = { navController.popBackStack() },
                            onNavigate = { navController.navigate(it) },
                        )
                    }
                    composable(Screen.My.route) {
                        MyPageScreen(repository) { navController.navigate(it) }
                    }
                    composable(Screen.Artworks.route) {
                        ArtworkListScreen(
                            repository = repository,
                            onBack = { navController.popBackStack() },
                            onNavigate = { navController.navigate(it) },
                        )
                    }
                    composable(
                        Screen.Artwork.route,
                        arguments = listOf(navArgument("artworkId") { type = NavType.StringType }),
                    ) { entry ->
                        val id = entry.arguments?.getString("artworkId").orEmpty()
                        val fromNfc = nfcArtworkId == id
                        ArtworkDetailScreen(
                            repository,
                            id,
                            fromNfc = fromNfc,
                            onBack = { navController.popBackStack() },
                            onNavigate = { navController.navigate(it) },
                        )
                    }
                    composable(
                        Screen.Experience.route,
                        arguments = listOf(navArgument("experienceId") { type = NavType.StringType }),
                    ) { entry ->
                        ArtifactExperienceScreen(
                            repository = repository,
                            experienceId = entry.arguments?.getString("experienceId").orEmpty(),
                            onBack = { navController.popBackStack() },
                            onArtwork = { artworkId ->
                                navController.navigate(Screen.NfcGuide.route) {
                                    launchSingleTop = true
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    restoreState = true
                                }
                                navController.navigate(Screen.Artwork.route(artworkId)) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable(
                        Screen.ArtworkNote.route,
                        arguments = listOf(navArgument("artworkId") { type = NavType.StringType }),
                    ) { entry ->
                        ArtworkNoteScreen(
                            repository,
                            entry.arguments?.getString("artworkId").orEmpty(),
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(
                        Screen.Audio.route,
                        arguments = listOf(navArgument("artworkId") { type = NavType.StringType }),
                    ) { entry ->
                        AudioDocentScreen(
                            repository,
                            entry.arguments?.getString("artworkId").orEmpty(),
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(
                        Screen.Chat.route,
                        arguments = listOf(
                            navArgument("artworkId") { type = NavType.StringType },
                            navArgument("mode") { type = NavType.StringType },
                        ),
                    ) { entry ->
                        AiChatScreen(
                            repository,
                            entry.arguments?.getString("artworkId").orEmpty(),
                            entry.arguments?.getString("mode").orEmpty(),
                            onBack = { navController.popBackStack() },
                        )
                    }
                    composable(Screen.Cart.route) {
                        CartScreen(
                            repository,
                            onBack = {
                                navController.navigate(Screen.Goods.route) {
                                    popUpTo(Screen.Cart.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            onCheckout = { method -> navigateProtected(Screen.Checkout.route(method.name.lowercase())) },
                            onLogin = { method -> requestLogin(Screen.Checkout.route(method.name.lowercase())) },
                            onNavigate = { route -> navController.navigate(route) },
                        )
                    }
                    composable(
                        Screen.Checkout.route,
                        arguments = listOf(navArgument("method") { type = NavType.StringType }),
                    ) { entry ->
                        val checkoutMethod = when (entry.arguments?.getString("method")) {
                            "delivery" -> CartDeliveryMethod.Delivery
                            else -> CartDeliveryMethod.Pickup
                        }
                        if (repository.isLoggedIn) {
                            CheckoutScreen(
                                repository = repository,
                                method = checkoutMethod,
                                onBack = { navController.popBackStack() },
                                onPayment = { method ->
                                    navController.navigate(Screen.Payment.route(method.name.lowercase())) {
                                        popUpTo(Screen.Cart.route) {
                                            inclusive = false
                                        }
                                        launchSingleTop = true
                                    }
                                },
                            )
                        } else {
                            LaunchedEffect(Unit) {
                                requestLogin(Screen.Checkout.route(checkoutMethod.name.lowercase()))
                            }
                        }
                    }
                    composable(
                        Screen.Payment.route,
                        arguments = listOf(navArgument("method") { type = NavType.StringType }),
                    ) { entry ->
                        val paymentMethod = when (entry.arguments?.getString("method")) {
                            "delivery" -> CartDeliveryMethod.Delivery
                            else -> CartDeliveryMethod.Pickup
                        }
                        TossPaymentScreen(
                            repository = repository,
                            method = paymentMethod,
                            onBack = {
                                val returnedToCart = navController.popBackStack(Screen.Cart.route, inclusive = false)
                                if (!returnedToCart) {
                                    navController.navigate(Screen.Cart.route) {
                                        popUpTo(Screen.Payment.route(paymentMethod.name.lowercase())) {
                                            inclusive = true
                                        }
                                        launchSingleTop = true
                                    }
                                }
                            },
                            onPaymentFinished = {
                                navController.navigate(Screen.OrderComplete.route(paymentMethod.name.lowercase())) {
                                    popUpTo(Screen.Cart.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable(
                        Screen.OrderComplete.route,
                        arguments = listOf(navArgument("method") { type = NavType.StringType }),
                    ) { entry ->
                        val orderMethod = when (entry.arguments?.getString("method")) {
                            "delivery" -> CartDeliveryMethod.Delivery
                            else -> CartDeliveryMethod.Pickup
                        }
                        OrderCompleteScreen(
                            repository = repository,
                            method = orderMethod,
                            orderNumber = null,
                            onClose = {
                                navController.navigate(Screen.Goods.route) {
                                    popUpTo(Screen.Cart.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            onContinueShopping = {
                                navController.navigate(Screen.Goods.route) {
                                    popUpTo(Screen.Cart.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            onOrderHistory = {
                                navController.navigate(Screen.OrderHistory.route) {
                                    popUpTo(Screen.Cart.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable(Screen.OrderHistory.route) {
                        OrderHistoryScreen(
                            repository = repository,
                            onBack = {
                                navController.navigate(Screen.My.route) {
                                    popUpTo(Screen.OrderHistory.route) {
                                        inclusive = true
                                    }
                                    launchSingleTop = true
                                }
                            },
                            onOrderDetail = { orderNumber -> navController.navigate(Screen.OrderDetail.route(orderNumber)) },
                        )
                    }
                    composable(
                        Screen.OrderDetail.route,
                        arguments = listOf(navArgument("orderNumber") { type = NavType.StringType }),
                    ) { entry ->
                        val orderNumber = entry.arguments?.getString("orderNumber").orEmpty()
                        val order = repository.orderByNumber(orderNumber)
                        OrderCompleteScreen(
                            repository = repository,
                            method = order?.method ?: CartDeliveryMethod.Pickup,
                            orderNumber = orderNumber,
                            onClose = { navController.popBackStack() },
                            onContinueShopping = {
                                navController.navigate(Screen.Goods.route) {
                                    launchSingleTop = true
                                }
                            },
                            onOrderHistory = { navController.popBackStack() },
                        )
                    }
                    composable(Screen.Login.route) {
                        LoginScreen(
                            onClose = {
                                pendingProtectedRoute = null
                                loginError = null
                                navController.popBackStack()
                            },
                            onLogin = { startGoogleLogin() },
                            onBrowse = {
                                pendingProtectedRoute = null
                                loginError = null
                                navController.popBackStack()
                            },
                            isLoading = repository.isAuthLoading,
                            errorMessage = loginError,
                        )
                    }
                    composable(
                        Screen.History.route,
                        arguments = listOf(
                            navArgument("filter") {
                                type = NavType.StringType
                                defaultValue = Screen.History.FilterAll
                            },
                        ),
                    ) { entry ->
                        ViewingHistoryScreen(
                            repository,
                            initialFilter = entry.arguments?.getString("filter").orEmpty(),
                            onBack = { navController.popBackStack() },
                            onArtwork = { navController.navigate(Screen.Artwork.route(it)) },
                            onNote = { navController.navigate(Screen.ArtworkNote.route(it)) },
                        )
                    }
                    composable(Screen.LikedGoods.route) {
                        LikedGoodsScreen(
                            repository,
                            onBack = { navController.popBackStack() },
                            onNavigate = { navController.navigate(it) },
                        )
                    }
                    composable(Screen.Settings.route) {
                        SettingsScreen(
                            repository = repository,
                            onBack = { navController.popBackStack() },
                        )
                    }
                }
            }
        }
    }
}
