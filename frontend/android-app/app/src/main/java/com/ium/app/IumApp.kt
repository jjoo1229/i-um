package com.ium.app

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.ium.app.navigation.Screen
import com.ium.app.theme.IumTheme
import com.ium.app.ui.components.IumBottomBar
import com.ium.app.ui.screens.AiChatScreen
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

fun Uri.extractArtworkId(): String? {
    if (scheme == "ium" && host == "artworks") return pathSegments.lastOrNull()
    if (host == "ium.app" && pathSegments.firstOrNull() == "artworks") return pathSegments.getOrNull(1)
    if (scheme == "https" && pathSegments.firstOrNull() == "artworks") return pathSegments.getOrNull(1)
    return null
}

@Composable
fun IumApp(nfcArtworkId: String?) {
    val navController = rememberNavController()
    val repository = remember { DemoIumRepository() }
    val context = LocalContext.current
    val activity = context as ComponentActivity
    val googleAuthClient = remember(activity) { GoogleAuthClient(activity) }
    val authApiClient = remember { AuthApiClient() }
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

    val showBottomBar = currentRoute in Screen.bottomTabs.map { it.route } ||
        currentRoute == Screen.Artworks.route ||
        currentRoute?.startsWith("artwork/") == true

    fun openNfcArtwork(artworkId: String) {
        navController.navigate(Screen.Artwork.route(artworkId)) {
            launchSingleTop = true
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    LaunchedEffect(nfcArtworkId) {
        if (nfcArtworkId != null) {
            openNfcArtwork(nfcArtworkId)
        }
    }

    val onNfcArtworkTag: (String) -> Unit = { artworkId ->
        navController.navigate(Screen.Artwork.route(artworkId)) {
            launchSingleTop = true
            popUpTo(Screen.Home.route) { saveState = true }
        }
    }
    IumTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        IumBottomBar(currentRoute) { screen ->
                            if (screen == Screen.Home) {
                                navController.navigate(Screen.Home.route) {
                                    launchSingleTop = true
                                    popUpTo(Screen.Home.route) { inclusive = true }
                                }
                            } else {
                                navController.navigate(screen.route) {
                                    launchSingleTop = true
                                    popUpTo(Screen.Home.route) { saveState = true }
                                    restoreState = true
                                }
                            }
                        }
                    }
                },
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = Screen.Splash.route,
                    modifier = Modifier.padding(padding),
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
                    composable(Screen.NfcGuide.route) {
                        NfcGuideScreen(
                            onMyClick = { navController.navigate(Screen.My.route) },
                            onArtworkTag = onNfcArtworkTag,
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
                    composable(Screen.History.route) {
                        ViewingHistoryScreen(
                            repository,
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

