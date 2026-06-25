package com.ium.app.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

object DemoImages {
    const val WATER_LILIES =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuB1TClnDkYT9TdAijGxQ37GccJmro0cjRs4XO18mK-pBLQYrtiEe8WfeZ_Ajs3RGXH8iAPDX6IbLQSIaCYDHuqMmRjAR5kLbKTMlNkfuYw46ZQxsuVaywk_hcQ_eYCLrezKPQfSmEdeFCBvW1uoFx6eHyxyHRrTBKjj1_ZNE-mGzFIZZXOOrKMaJqWmrcLHJJHHlyoKvb4LCX-xLP362-ABAeW7_wZ_rld_jgNf0dJNpVgiE08KTXlTTbM48XczXtODajLJ_kX_kdaE"
    const val SCARF =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuClnmuzrB1PWDTEUNqtzSmFcCjhyfZKQN0j7ggI78lh2Nq5CmsU804DTLWKhm7ZeNq8pGuX2OGKCN7It9aNQGweyyQG4NUiHiYWkIMyog9f7y1DffzV6vXPkAFciLmTL9X_VKDBKlBd8VaaG3B4ep1w0bYK3Ucb5LnHP3CEAwIaVSLxIX2UkaLDer7k_FhOta_XNS94l4PCx1VAc7NEoeRu0wtjWfqm7z6Yxe5doJ1rpwGN0dqG6L2Gvb0k81yTIeiiwB80BH2nQ76a"
    const val LOGIN_HERO =
        "https://lh3.googleusercontent.com/aida-public/AB6AXuBGmxotLwLNn3dYht4XXtOvfSRTELiyvpvyy-Ds7T2msDxQi4pwEjvMFUZACBfCbNpccvJbu-zq0dh4nrRMCO59rvxcie-PAlHPc6QEo_mnqBwESCaNfl9hSiLAkZQzaVkgB-hixFOC9s3gUbEuhBWwwk35_DlM7SMwbll3-_9UDvY4zMjvlTRrxEXZlCnDedWB2Pk5_Q9pHMxHInrx2fFtGYWjYQqCkwlMXgQr3dvwnybwchtA4ozs88TsIALxB-dfaUg7ZwNsRsVG"
    const val PENSIVE_BODHISATTVA =
        "https://www.museum.go.kr/upload/content/content_2021111616381156707.jpg"
}

class DemoIumRepository {
    var authStatus by mutableStateOf(AuthStatus.Guest)
        private set

    var authSession by mutableStateOf<AuthSession?>(null)
        private set

    var pendingOrder by mutableStateOf<PendingOrderUi?>(null)
        private set

    private var pendingCheckoutMethod by mutableStateOf<CartDeliveryMethod?>(null)
    private var pendingCheckoutItemIds by mutableStateOf<Set<String>>(emptySet())

    val isLoggedIn: Boolean
        get() = authStatus == AuthStatus.Authenticated

    val isAuthLoading: Boolean
        get() = authStatus == AuthStatus.Loading

    val isGuest: Boolean
        get() = authStatus == AuthStatus.Guest

    val currentUserId: String
        get() = authSession?.user?.id ?: "demo-user"

    var currentExhibition by mutableStateOf(ExhibitionUi(
        id = "impressionism-2024",
        title = "빛의 거장: 모네에서 세잔까지",
        period = "2024.05.01 - 08.31",
        venue = "국립현대미술관",
        subtitle = "인상주의 화가들의 찬란한 빛과 색채의 향연을 작품 앞 AI 도슨트와 함께 만나보세요.",
    ))

    val featuredArtworks = listOf(
        ArtworkUi(
            id = "pensive-bodhisattva",
            title = "금동 반가사유상",
            titleEn = "Pensive Bodhisattva",
            artist = "작자 미상",
            year = "삼국시대",
            material = "금동",
            location = "사유의 방",
            summary = "한쪽 다리를 올리고 깊은 생각에 잠긴 자세로, 삼국시대 불교 조각의 정수를 보여주는 대표 작품입니다.",
            imageUrl = DemoImages.PENSIVE_BODHISATTVA,
        ),
        ArtworkUi(
            id = "mont-sainte-victoire",
            title = "생트빅투아르 산",
            titleEn = "Mont Sainte-Victoire",
            artist = "Paul Cézanne",
            year = "1904",
            material = "캔버스에 유채",
            location = "1관 2실",
            summary = "세잔은 자연을 단단한 구조와 색면으로 다시 바라보게 하는 작품을 남겼습니다.",
            imageUrl = DemoImages.WATER_LILIES,
        ),
    )

    private val guestPickupCart = mutableStateMapOf<String, Int>()
    private val guestDeliveryCart = mutableStateMapOf<String, Int>()
    private val accountPickupCart = mutableStateMapOf<String, Int>()
    private val accountDeliveryCart = mutableStateMapOf<String, Int>()
    private val guestPickupCartIds = mutableStateMapOf<String, Long>()
    private val guestDeliveryCartIds = mutableStateMapOf<String, Long>()
    private val accountPickupCartIds = mutableStateMapOf<String, Long>()
    private val accountDeliveryCartIds = mutableStateMapOf<String, Long>()
    private val guestLiked = mutableStateListOf<String>()
    private val accountLiked = mutableStateListOf<String>()
    private val guestNotes = mutableStateMapOf<String, String>()
    private val accountNotes = mutableStateMapOf<String, String>()
    private val guestOrders = mutableStateListOf<PendingOrderUi>()
    private val accountOrders = mutableStateListOf<PendingOrderUi>()
    private val nfcTagged = mutableStateListOf<String>()
    private val remoteArtworks = mutableStateListOf<ArtworkUi>()
    private val remoteExhibitions = mutableStateListOf<ExhibitionUi>()
    private val remoteGoods = mutableStateListOf<GoodsUi>()
    private val relatedGoodsByArtwork = mutableStateMapOf<String, List<GoodsUi>>()
    private val aiExplanations = mutableStateMapOf<String, String>()
    private val aiSuggestedQuestions = mutableStateMapOf<String, List<String>>()
    private val experiences = mutableStateListOf<ArtifactExperienceUi>()

    val goods: List<GoodsUi>
        get() = remoteGoods

    private val guestViewingRecords = mutableStateListOf<ViewingRecordUi>()
    private val accountViewingRecords = mutableStateListOf<ViewingRecordUi>()

    val viewingRecords: List<ViewingRecordUi>
        get() = activeViewingRecords()


    fun replaceCurrentExhibition(exhibition: ExhibitionUi) {
        currentExhibition = exhibition
        if (remoteExhibitions.isEmpty()) {
            remoteExhibitions.add(exhibition)
        }
    }

    fun replaceCurrentExhibitions(exhibitions: List<ExhibitionUi>) {
        val sorted = exhibitions.sortedWith(
            compareBy<ExhibitionUi> { if (it.type == "PERMANENT") 0 else 1 }
                .thenBy { it.period }
                .thenBy { it.title },
        )
        remoteExhibitions.clear()
        remoteExhibitions.addAll(sorted)
        sorted.firstOrNull()?.let { currentExhibition = it }
    }

    fun homeExhibitions(): List<ExhibitionUi> = remoteExhibitions.ifEmpty { listOf(currentExhibition) }
    fun artworks(): List<ArtworkUi> = if (remoteArtworks.isNotEmpty()) remoteArtworks else featuredArtworks

    fun featuredArtwork(): ArtworkUi =
        artworks().firstOrNull { artwork ->
            artwork.title.contains("금동") && artwork.title.contains("반가사유상")
        } ?: artworks().firstOrNull { artwork ->
            artwork.title.contains("반가사유상") || artwork.titleEn.contains("Pensive", ignoreCase = true)
        } ?: featuredArtworks.first()

    fun hasRemoteArtworks(): Boolean = remoteArtworks.isNotEmpty()

    fun replaceRemoteArtworks(artworks: List<ArtworkUi>) {
        remoteArtworks.clear()
        remoteArtworks.addAll(artworks)
    }

    fun replaceRemoteGoods(goods: List<GoodsUi>) {
        remoteGoods.clear()
        remoteGoods.addAll(goods)
    }

    fun upsertRemoteGoods(goods: List<GoodsUi>) {
        goods.forEach { item ->
            val index = remoteGoods.indexOfFirst { it.id == item.id }
            if (index >= 0) {
                remoteGoods[index] = item
            } else {
                remoteGoods.add(item)
            }
        }
    }

    fun hasRemoteGoods(): Boolean = remoteGoods.isNotEmpty()

    fun artwork(id: String): ArtworkUi =
        remoteArtworks.firstOrNull { it.id == id }
            ?: featuredArtworks.firstOrNull { it.id == id }
            ?: remoteArtworks.firstOrNull()
            ?: featuredArtworks.first()

    fun remoteArtwork(id: String): ArtworkUi? =
        remoteArtworks.firstOrNull { it.id == id }

    fun loadExperiences(context: Context) {
        if (experiences.isNotEmpty()) return
        experiences.addAll(ExperienceAssetDataSource.load(context))
    }

    fun experience(experienceId: String): ArtifactExperienceUi? =
        experiences.firstOrNull { it.experienceId == experienceId }

    fun cacheGoodsForArtwork(artworkId: String, goods: List<GoodsUi>) {
        relatedGoodsByArtwork[artworkId] = goods.map { it.copy(artworkId = artworkId) }
    }

    fun goodsForArtwork(artworkId: String): List<GoodsUi> =
        relatedGoodsByArtwork[artworkId] ?: goods.filter { it.artworkId == artworkId }

    fun goods(id: String): GoodsUi =
        goods.firstOrNull { it.id == id }
            ?: relatedGoodsByArtwork.values.flatten().firstOrNull { it.id == id }
            ?: GoodsUi(
            id = id,
            name = "상품 정보를 불러오는 중",
            price = 0,
            artworkId = "",
            reason = "서버에서 상품 정보를 다시 불러와 주세요.",
            imageUrl = "",
        )

    fun isNfcTagged(artworkId: String): Boolean = artworkId in nfcTagged

    fun noteForArtwork(artworkId: String): String = activeNotes()[artworkId].orEmpty()

    fun noteEntries(): Map<String, String> = activeNotes().toMap()

    fun saveArtworkNote(artworkId: String, note: String) {
        val trimmed = note.trim()
        val notes = activeNotes()
        if (trimmed.isBlank()) {
            notes.remove(artworkId)
        } else {
            notes[artworkId] = trimmed
        }
        upsertViewingRecordNote(artworkId, trimmed.isNotBlank())
    }

    fun tagArtwork(artworkId: String) {
        if (artworkId !in nfcTagged) nfcTagged.add(artworkId)
        if (viewingRecords.none { it.artworkId == artworkId }) {
            activeViewingRecords().add(0, ViewingRecordUi(artworkId, "방금 전", false))
        }
    }

    fun untagArtwork(artworkId: String) {
        nfcTagged.remove(artworkId)
        if (noteForArtwork(artworkId).isBlank()) {
            activeViewingRecords().removeAll { it.artworkId == artworkId }
        }
    }

    fun toggleArtworkBookmark(artworkId: String): Boolean {
        return if (isNfcTagged(artworkId)) {
            untagArtwork(artworkId)
            false
        } else {
            tagArtwork(artworkId)
            true
        }
    }

    fun explanation(artworkId: String, mode: ExplanationMode): String {
        val artwork = artwork(artworkId)
        return when (mode) {
            ExplanationMode.EASY ->
                "${artwork.title}은 ${artwork.location} 소장 작품입니다. ${artwork.summary}"
            ExplanationMode.EXPERT ->
                "${artwork.title}의 규격과 재료는 ${artwork.material}입니다. 제작자/작가는 ${artwork.artist}로 기록되어 있으며, 원문 메타데이터를 바탕으로 재질과 용도, 시대적 맥락을 함께 살펴볼 수 있습니다."
            ExplanationMode.KIDS ->
                "${artwork.title}을 볼 때는 모양, 크기, 무엇에 쓰였을지부터 천천히 살펴보면 좋아요. ${artwork.summary}"
            ExplanationMode.FOREIGN ->
                "${artwork.title} is held by ${artwork.location}. ${artwork.summary}"
        }
    }

    fun cachedAiExplanation(artworkId: String, mode: ExplanationMode): String? =
        aiExplanations[aiCacheKey(artworkId, mode)]

    fun cacheAiExplanation(artworkId: String, mode: ExplanationMode, content: String) {
        val trimmed = content.trim()
        if (trimmed.isNotBlank()) {
            aiExplanations[aiCacheKey(artworkId, mode)] = trimmed
        }
    }

    fun cachedSuggestedQuestions(artworkId: String, mode: ExplanationMode): List<String>? =
        aiSuggestedQuestions[aiCacheKey(artworkId, mode)]

    fun cacheSuggestedQuestions(artworkId: String, mode: ExplanationMode, questions: List<String>) {
        val cleanQuestions = questions.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(3)
        if (cleanQuestions.isNotEmpty()) {
            aiSuggestedQuestions[aiCacheKey(artworkId, mode)] = cleanQuestions
        }
    }

    private fun aiCacheKey(artworkId: String, mode: ExplanationMode): String = "$artworkId:${mode.name}"

    fun suggestedQuestions(artworkId: String): List<String> {
        val artwork = artwork(artworkId)
        val metadata = artwork.originalMetadata.orEmpty()
        val questions = buildList {
            add("${artwork.title}은 어떤 용도로 쓰였나요?")
            if (artwork.material != "재료 미상") {
                add("규격이나 재질에서 눈여겨볼 점은 무엇인가요?")
            }
            if (artwork.artist != "작가 미상") {
                add("${artwork.artist}의 다른 작품과 비교하면 어떤 특징이 있나요?")
            }
            if (metadata.contains("국적/시대") || metadata.contains("시대")) {
                add("이 유물의 시대적 배경은 무엇인가요?")
            }
            if (metadata.contains("재질")) {
                add("이 유물의 재질은 감상할 때 어떤 의미가 있나요?")
            }
            if (metadata.contains("용도")) {
                add("이 유물은 실제로 어떻게 사용되었나요?")
            }
            if (metadata.contains("전시여부:Y") || metadata.contains("전시명칭:")) {
                add("현재 전시 맥락에서 이 작품을 어떻게 보면 좋을까요?")
            }
            add("${artwork.title}에서 가장 먼저 봐야 할 감상 포인트는 무엇인가요?")
        }
        return questions.distinct().take(3)
    }

    fun answer(artworkId: String, question: String): String =
        "작품의 맥락을 기준으로 답변하면, 모네는 풍경을 설명하기보다 빛이 눈에 닿는 순간을 붙잡으려 했습니다. '$question'에 대한 해설은 전시 도슨트 데이터를 기반으로 제공됩니다."

    fun addCart(goodsId: String, method: CartDeliveryMethod = CartDeliveryMethod.Pickup, quantity: Int = 1) {
        val cart = activeCart(method)
        cart[goodsId] = (cart[goodsId] ?: 0) + quantity
    }

    fun upsertCartItem(method: CartDeliveryMethod, item: CartItemUi) {
        activeCart(method)[item.goods.id] = item.quantity
        item.id?.let { activeCartIds(method)[item.goods.id] = it }
    }

    fun replaceCartItems(method: CartDeliveryMethod, items: List<CartItemUi>) {
        val cart = activeCart(method)
        val ids = activeCartIds(method)
        cart.clear()
        ids.clear()
        items.forEach { item ->
            cart[item.goods.id] = item.quantity
            item.id?.let { ids[item.goods.id] = it }
        }
    }

    fun updateCartQuantity(goodsId: String, delta: Int, method: CartDeliveryMethod = CartDeliveryMethod.Pickup) {
        val cart = activeCart(method)
        val next = (cart[goodsId] ?: 0) + delta
        if (next <= 0) {
            cart.remove(goodsId)
            activeCartIds(method).remove(goodsId)
        } else {
            cart[goodsId] = next
        }
    }

    fun removeFromCart(goodsId: String, method: CartDeliveryMethod? = null) {
        if (method == null) {
            activeCart(CartDeliveryMethod.Pickup).remove(goodsId)
            activeCart(CartDeliveryMethod.Delivery).remove(goodsId)
            activeCartIds(CartDeliveryMethod.Pickup).remove(goodsId)
            activeCartIds(CartDeliveryMethod.Delivery).remove(goodsId)
        } else {
            activeCart(method).remove(goodsId)
            activeCartIds(method).remove(goodsId)
        }
    }

    fun cartItems(method: CartDeliveryMethod): List<CartItemUi> = activeCart(method).mapNotNull { (id, qty) ->
        goods.firstOrNull { it.id == id }?.let { CartItemUi(it, qty, activeCartIds(method)[id]) }
    }

    fun prepareCheckout(method: CartDeliveryMethod, itemIds: Set<String>) {
        pendingCheckoutMethod = method
        pendingCheckoutItemIds = itemIds
    }

    fun checkoutItems(method: CartDeliveryMethod): List<CartItemUi> {
        val items = cartItems(method)
        val selectedIds = pendingCheckoutItemIds.takeIf { pendingCheckoutMethod == method && it.isNotEmpty() }
            ?: return items
        return items.filter { it.goods.id in selectedIds }
    }

    fun cartItems(): List<CartItemUi> = (activeCart(CartDeliveryMethod.Pickup).toList() + activeCart(CartDeliveryMethod.Delivery).toList())
        .groupBy({ it.first }, { it.second })
        .mapNotNull { (id, quantities) ->
            goods.firstOrNull { it.id == id }?.let { CartItemUi(it, quantities.sum()) }
        }

    fun cartTotal(): Int = cartItems().sumOf { it.goods.price * it.quantity }

    fun savePendingOrder(order: PendingOrderUi) {
        pendingOrder = order
    }

    fun completePendingOrder() {
        val order = pendingOrder ?: return
        val orders = activeOrders()
        if (orders.none { it.orderNumber == order.orderNumber }) {
            orders.add(0, order)
        }
    }

    fun orderHistory(): List<PendingOrderUi> = activeOrders()

    fun replaceOrderHistory(orders: List<PendingOrderUi>) {
        val target = activeOrders()
        target.clear()
        target.addAll(orders)
    }

    fun orderByNumber(orderNumber: String): PendingOrderUi? =
        activeOrders().firstOrNull { it.orderNumber == orderNumber }
            ?: pendingOrder?.takeIf { it.orderNumber == orderNumber }

    fun removePendingCheckoutItems() {
        val method = pendingCheckoutMethod ?: pendingOrder?.method ?: return
        val ids = pendingCheckoutItemIds.ifEmpty { pendingOrder?.itemIds.orEmpty() }
        ids.forEach { removeFromCart(it, method) }
        pendingCheckoutMethod = null
        pendingCheckoutItemIds = emptySet()
    }

    fun toggleLike(goodsId: String) {
        val liked = activeLiked()
        if (goodsId in liked) liked.remove(goodsId) else liked.add(goodsId)
    }

    fun replaceLikedGoods(goods: List<GoodsUi>) {
        upsertRemoteGoods(goods)
        val liked = activeLiked()
        liked.clear()
        liked.addAll(goods.map { it.id })
    }

    fun isLiked(goodsId: String): Boolean = goodsId in activeLiked()

    fun likedGoods(): List<GoodsUi> = goods.filter { it.id in activeLiked() }

    fun replaceViewingRecords(records: List<ViewingRecordUi>) {
        val target = activeViewingRecords()
        target.clear()
        target.addAll(records)
    }

    fun replaceArtworkNotes(notes: Map<String, String>) {
        val target = activeNotes()
        target.clear()
        target.putAll(notes)
        activeViewingRecords().replaceAll { record ->
            record.copy(hasNote = notes[record.artworkId]?.isNotBlank() == true)
        }
    }

    fun beginLogin() {
        authStatus = AuthStatus.Loading
    }

    fun login(session: AuthSession? = null) {
        authSession = session
        mergeGuestDataIntoAccount()
        authStatus = AuthStatus.Authenticated
    }

    fun failLogin() {
        if (authStatus == AuthStatus.Loading) {
            authStatus = AuthStatus.Guest
        }
    }

    fun logout() {
        authSession = null
        authStatus = AuthStatus.Guest
    }

    private fun activeCart(method: CartDeliveryMethod) = when (method) {
        CartDeliveryMethod.Pickup -> if (isLoggedIn) accountPickupCart else guestPickupCart
        CartDeliveryMethod.Delivery -> if (isLoggedIn) accountDeliveryCart else guestDeliveryCart
    }

    private fun activeCartIds(method: CartDeliveryMethod) = when (method) {
        CartDeliveryMethod.Pickup -> if (isLoggedIn) accountPickupCartIds else guestPickupCartIds
        CartDeliveryMethod.Delivery -> if (isLoggedIn) accountDeliveryCartIds else guestDeliveryCartIds
    }

    private fun activeLiked() = if (isLoggedIn) accountLiked else guestLiked

    private fun activeNotes() = if (isLoggedIn) accountNotes else guestNotes

    private fun activeOrders() = if (isLoggedIn) accountOrders else guestOrders

    private fun activeViewingRecords() = if (isLoggedIn) accountViewingRecords else guestViewingRecords

    private fun upsertViewingRecordNote(artworkId: String, hasNote: Boolean) {
        val records = activeViewingRecords()
        val index = records.indexOfFirst { it.artworkId == artworkId }
        if (index == -1) {
            records.add(0, ViewingRecordUi(artworkId, "방금 전", hasNote))
        } else {
            val existing = records[index]
            records[index] = existing.copy(hasNote = hasNote)
        }
    }

    private fun mergeGuestDataIntoAccount() {
        guestPickupCart.forEach { (goodsId, quantity) ->
            accountPickupCart[goodsId] = (accountPickupCart[goodsId] ?: 0) + quantity
            guestPickupCartIds[goodsId]?.let { accountPickupCartIds[goodsId] = it }
        }
        guestPickupCart.clear()
        guestPickupCartIds.clear()

        guestDeliveryCart.forEach { (goodsId, quantity) ->
            accountDeliveryCart[goodsId] = (accountDeliveryCart[goodsId] ?: 0) + quantity
            guestDeliveryCartIds[goodsId]?.let { accountDeliveryCartIds[goodsId] = it }
        }
        guestDeliveryCart.clear()
        guestDeliveryCartIds.clear()

        guestLiked.forEach { goodsId ->
            if (goodsId !in accountLiked) accountLiked.add(goodsId)
        }
        guestLiked.clear()

        guestNotes.forEach { (artworkId, note) ->
            accountNotes[artworkId] = note
        }
        guestNotes.clear()

        accountOrders.addAll(0, guestOrders.filter { guestOrder ->
            accountOrders.none { it.orderNumber == guestOrder.orderNumber }
        })
        guestOrders.clear()

        guestViewingRecords.forEach { guestRecord ->
            val index = accountViewingRecords.indexOfFirst { it.artworkId == guestRecord.artworkId }
            if (index == -1) {
                accountViewingRecords.add(guestRecord)
            } else {
                val existing = accountViewingRecords[index]
                accountViewingRecords[index] = existing.copy(hasNote = existing.hasNote || guestRecord.hasNote)
            }
        }
        guestViewingRecords.clear()
    }
}
