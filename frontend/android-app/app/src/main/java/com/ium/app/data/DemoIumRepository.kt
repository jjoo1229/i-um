package com.ium.app.data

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
}

class DemoIumRepository {
    var isLoggedIn by mutableStateOf(false)

    val currentExhibition = ExhibitionUi(
        id = "impressionism-2024",
        title = "빛의 거장: 모네에서 세잔까지",
        period = "2024.05.01 - 08.31",
        venue = "국립현대미술관",
        subtitle = "인상주의 화가들의 찬란한 빛과 색채의 향연을 작품 앞 AI 도슨트와 함께 만나보세요.",
    )

    val featuredArtworks = listOf(
        ArtworkUi(
            id = "water-lilies",
            title = "수련",
            titleEn = "Water Lilies",
            artist = "Claude Monet",
            year = "1916",
            material = "캔버스에 유채",
            location = "2관 3실",
            summary = "모네는 지베르니 정원의 연못을 반복해서 그리며 물 위에 비친 빛과 색의 변화를 탐구했습니다.",
            imageUrl = DemoImages.WATER_LILIES,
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

    val goods = listOf(
        GoodsUi("monet-scarf", "모네 수련 실크 스카프", 128000, "water-lilies", "수련의 물빛 색감", DemoImages.SCARF),
        GoodsUi("water-lilies-poster", "수련 아트 포스터", 32000, "water-lilies", "작품의 수평 구도를 실내 포스터로 재해석", DemoImages.SCARF),
        GoodsUi("cezanne-mug", "세잔 산 머그컵", 28000, "mont-sainte-victoire", "구조적인 색면을 일상 굿즈로 확장", DemoImages.SCARF),
    )

    private val cart = mutableStateMapOf("monet-scarf" to 1)
    private val liked = mutableStateListOf("monet-scarf")
    private val nfcTagged = mutableStateListOf("water-lilies")
    private val remoteArtworks = mutableStateListOf<ArtworkUi>()
    val viewingRecords = mutableStateListOf(
        ViewingRecordUi("water-lilies", "2024.05.12 14:32", false),
        ViewingRecordUi("mont-sainte-victoire", "2024.05.12 15:10", true),
    )

    fun artworks(): List<ArtworkUi> = if (remoteArtworks.isNotEmpty()) remoteArtworks else featuredArtworks

    fun featuredArtwork(): ArtworkUi = artworks().first()

    fun hasRemoteArtworks(): Boolean = remoteArtworks.isNotEmpty()

    fun replaceRemoteArtworks(artworks: List<ArtworkUi>) {
        remoteArtworks.clear()
        remoteArtworks.addAll(artworks)
    }

    fun artwork(id: String): ArtworkUi =
        if (remoteArtworks.isNotEmpty()) {
            remoteArtworks.firstOrNull { it.id == id } ?: remoteArtworks.first()
        } else {
            featuredArtworks.firstOrNull { it.id == id } ?: featuredArtworks.first()
        }

    fun goodsForArtwork(artworkId: String): List<GoodsUi> = goods.filter { it.artworkId == artworkId }

    fun goods(id: String): GoodsUi =
        goods.firstOrNull { it.id == id } ?: goods.first()

    fun isNfcTagged(artworkId: String): Boolean = artworkId in nfcTagged

    fun tagArtwork(artworkId: String) {
        if (artworkId !in nfcTagged) nfcTagged.add(artworkId)
        if (viewingRecords.none { it.artworkId == artworkId }) {
            viewingRecords.add(0, ViewingRecordUi(artworkId, "방금 전", false))
        }
    }

    fun explanation(artworkId: String, mode: ExplanationMode): String = when (mode) {
        ExplanationMode.EASY ->
            "모네는 수련 연작에서 하늘과 지평선을 거의 지우고, 물 위에 비친 빛과 색의 움직임에 집중했습니다. 이 작품은 풍경을 그대로 묘사하기보다, 관람자가 연못 앞에 서 있는 듯한 감각을 느끼게 합니다."
        ExplanationMode.EXPERT ->
            "후기 인상주의 맥락에서 보면, 모네는 공간의 깊이보다 색채의 동시 대비와 수면 반사의 시간성을 탐구합니다. 수평적 구도는 시선을 화면 안쪽으로 유도합니다."
        ExplanationMode.KIDS ->
            "연못 위에 연꽃과 물이 반짝이는 그림이에요. 하늘은 거의 안 보이고, 물에 비친 빛과 색이 더 크게 보여요."
        ExplanationMode.FOREIGN ->
            "Monet minimized sky and horizon, focusing on reflections and chromatic vibration on the water surface."
    }

    fun suggestedQuestions(artworkId: String): List<String> = listOf(
        "왜 하늘이 보이지 않나요?",
        "인상주의와 어떤 관련이 있나요?",
        "이 작품의 색감이 특별한 이유는 무엇인가요?",
    )

    fun answer(artworkId: String, question: String): String =
        "작품의 맥락을 기준으로 답변하면, 모네는 풍경을 설명하기보다 빛이 눈에 닿는 순간을 붙잡으려 했습니다. '$question'에 대한 해설은 전시 도슨트 데이터를 기반으로 제공됩니다."

    fun addCart(goodsId: String) {
        cart[goodsId] = (cart[goodsId] ?: 0) + 1
    }

    fun updateCartQuantity(goodsId: String, delta: Int) {
        val next = (cart[goodsId] ?: 0) + delta
        if (next <= 0) cart.remove(goodsId) else cart[goodsId] = next
    }

    fun removeFromCart(goodsId: String) {
        cart.remove(goodsId)
    }

    fun cartItems(): List<CartItemUi> = cart.mapNotNull { (id, qty) ->
        goods.firstOrNull { it.id == id }?.let { CartItemUi(it, qty) }
    }

    fun cartTotal(): Int = cartItems().sumOf { it.goods.price * it.quantity }

    fun toggleLike(goodsId: String) {
        if (goodsId in liked) liked.remove(goodsId) else liked.add(goodsId)
    }

    fun isLiked(goodsId: String): Boolean = goodsId in liked

    fun likedGoods(): List<GoodsUi> = goods.filter { it.id in liked }

    fun login() {
        isLoggedIn = true
    }
}
