package com.ium.app.navigation

sealed class Screen(val route: String, val tabLabel: String? = null) {
    data object Splash : Screen("splash")
    data object Home : Screen("home", "전시")
    data object NfcGuide : Screen("nfc-guide", "NFC 태그")
    data object Goods : Screen("goods", "굿즈")
    data object My : Screen("my", "마이")
    data object Cart : Screen("cart")
    data object Login : Screen("login")
    data object Search : Screen("search")
    data object History : Screen("history?filter={filter}") {
        const val FilterAll = "all"
        const val FilterNoted = "noted"

        fun route(filter: String = FilterAll) = "history?filter=$filter"
    }
    data object LikedGoods : Screen("liked-goods")
    data object Settings : Screen("settings")
    data object Checkout : Screen("checkout/{method}") {
        fun route(method: String = "pickup") = "checkout/$method"
    }
    data object Payment : Screen("payment/{method}") {
        fun route(method: String = "pickup") = "payment/$method"
    }
    data object OrderComplete : Screen("order-complete/{method}") {
        fun route(method: String = "pickup") = "order-complete/$method"
    }
    data object OrderHistory : Screen("order-history")
    data object OrderDetail : Screen("order-detail/{orderNumber}") {
        fun route(orderNumber: String) = "order-detail/$orderNumber"
    }
    data object Artworks : Screen("artworks")
    data object GoodsDetail : Screen("goods/{goodsId}") {
        fun route(goodsId: String) = "goods/$goodsId"
    }
    data object Artwork : Screen("artwork/{artworkId}") {
        fun route(artworkId: String) = "artwork/$artworkId"
    }
    data object Experience : Screen("experience/{experienceId}") {
        fun route(experienceId: String) = "experience/$experienceId"
    }
    data object ArtworkNote : Screen("artwork-note/{artworkId}") {
        fun route(artworkId: String) = "artwork-note/$artworkId"
    }
    data object Audio : Screen("audio/{artworkId}") {
        fun route(artworkId: String) = "audio/$artworkId"
    }
    data object Chat : Screen("chat/{artworkId}/{mode}") {
        fun route(artworkId: String) = "chat/$artworkId"
        fun route(artworkId: String, mode: String) = "chat/$artworkId/$mode"
    }

    companion object {
        val bottomTabs = listOf(Home, NfcGuide, Goods, My)
    }
}
