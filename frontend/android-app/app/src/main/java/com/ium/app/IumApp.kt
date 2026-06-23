package com.ium.app

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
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
import com.ium.app.ui.screens.SplashScreen
import com.ium.app.ui.screens.ViewingHistoryScreen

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
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    val showBottomBar = currentRoute in Screen.bottomTabs.map { it.route } ||
        currentRoute == Screen.Artworks.route ||
        currentRoute?.startsWith("artwork/") == true

    fun openNfcArtwork(artworkId: String) {
        repository.tagArtwork(artworkId)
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
        repository.tagArtwork(artworkId)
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
                            onLoginRequired = { navController.navigate(Screen.Login.route) },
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
                        val fromNfc = nfcArtworkId == id || repository.isNfcTagged(id)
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
                            onBack = { navController.popBackStack() },
                            onCheckout = { navController.navigate(Screen.Checkout.route) },
                            onLogin = { navController.navigate(Screen.Login.route) },
                        )
                    }
                    composable(Screen.Checkout.route) {
                        CheckoutScreen(repository) { navController.popBackStack() }
                    }
                    composable(Screen.Login.route) {
                        LoginScreen(
                            onClose = { navController.popBackStack() },
                            onLogin = {
                                repository.login()
                                navController.popBackStack()
                            },
                            onBrowse = { navController.popBackStack() },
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
                }
            }
        }
    }
}
