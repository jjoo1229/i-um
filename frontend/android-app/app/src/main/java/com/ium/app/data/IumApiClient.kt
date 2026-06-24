package com.ium.app.data

import com.ium.app.BuildConfig
import java.text.SimpleDateFormat
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import org.json.JSONArray
import org.json.JSONObject

class IumApiClient(
    private val baseUrl: String = BuildConfig.IUM_API_BASE_URL.trim().trimEnd('/'),
) {
    fun fetchArtworks(): List<ArtworkUi> = fetchArtworks(baseUrl)

    fun fetchCurrentExhibitions(): List<ExhibitionUi> = fetchCurrentExhibitions(baseUrl)

    fun fetchCurrentExhibition(): ExhibitionUi = fetchCurrentExhibition(baseUrl)

    fun fetchAudioGuide(artworkId: String, mode: ExplanationMode = ExplanationMode.EASY): AudioGuideUi =
        fetchAudioGuide(baseUrl, artworkId, mode)

    fun fetchGoods(): List<GoodsUi> = fetchGoods(baseUrl)

    fun fetchGoodsForArtwork(artworkId: String): List<GoodsUi> = fetchGoodsForArtwork(baseUrl, artworkId)

    fun fetchOrders(userId: String): List<PendingOrderUi> {
        val connection = URL("$baseUrl/api/orders").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl orders $status $error")
            }
            parseOrders(body)
        } finally {
            connection.disconnect()
        }
    }

    fun createOrder(
        userId: String,
        order: PendingOrderUi,
        items: List<CartItemUi>,
        totalAmount: Int,
        paymentMethod: String = "토스페이먼츠",
    ) {
        val body = JSONObject()
            .put("orderNumber", order.orderNumber)
            .put("method", order.method.name)
            .put("customerName", order.customerName)
            .put("phone", order.phone)
            .put("pickupShopName", order.pickupShopName)
            .put("address", order.address)
            .put("deliveryRequest", order.deliveryRequest)
            .put("paymentMethod", paymentMethod)
            .put("totalAmount", totalAmount)
            .put(
                "items",
                JSONArray().apply {
                    items.forEach { item ->
                        put(
                            JSONObject()
                                .put("goodsId", item.goods.id)
                                .put("quantity", item.quantity)
                                .put("unitPrice", item.goods.price),
                        )
                    }
                },
            )
        val connection = URL("$baseUrl/api/orders").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            connection.outputStream.use { output ->
                output.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode
            if (status !in 200..299) {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl orders $status $error")
            }
            Unit
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchCurrentExhibitions(baseUrl: String): List<ExhibitionUi> {
        val connection = URL("$baseUrl/api/exhibitions?status=CURRENT").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl exhibitions $status $error")
            }
            val array = JSONArray(body)
            List(array.length()) { index -> parseExhibition(array.getJSONObject(index)) }
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchCurrentExhibition(baseUrl: String): ExhibitionUi {
        val connection = URL("$baseUrl/api/exhibitions/current").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl exhibition $status $error")
            }
            parseExhibition(JSONObject(body))
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchAudioGuide(baseUrl: String, artworkId: String, mode: ExplanationMode): AudioGuideUi {
        val connection = URL("$baseUrl/api/artworks/$artworkId/audio-guides/${mode.name}").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl audio guide $status $error")
            }
            val item = JSONObject(body)
            AudioGuideUi(
                script = item.optNullableString("script") ?: "",
                audioUrl = item.optNullableString("audioUrl") ?: "",
                durationMs = if (item.has("durationMs") && !item.isNull("durationMs")) item.optInt("durationMs") else null,
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchArtworks(baseUrl: String): List<ArtworkUi> {
        val connection = URL("$baseUrl/api/artworks").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl API $status $error")
            }
            parseArtworks(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchGoods(baseUrl: String): List<GoodsUi> {
        val connection = URL("$baseUrl/api/goods").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl API $status $error")
            }
            parseGoods(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun fetchGoodsForArtwork(baseUrl: String, artworkId: String): List<GoodsUi> {
        val connection = URL("$baseUrl/api/artworks/$artworkId/goods").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl artwork goods $status $error")
            }
            parseGoods(body)
        } finally {
            connection.disconnect()
        }
    }
    private fun parseExhibition(item: JSONObject): ExhibitionUi {
        val startsOn = item.optNullableString("startsOn")?.replace("-", ".")
        val endsOn = item.optNullableString("endsOn")?.replace("-", ".")
        val period = when {
            startsOn != null && endsOn != null -> "$startsOn - $endsOn"
            startsOn != null -> startsOn
            else -> "상설"
        }
        return ExhibitionUi(
            id = item.optNullableString("id").orEmpty(),
            title = item.optNullableString("title") ?: "전시 정보 준비 중",
            period = period,
            venue = item.optNullableString("venue") ?: "국립중앙박물관",
            subtitle = item.optNullableString("subtitle")
                ?: item.optNullableString("description")
                ?: "국립중앙박물관 전시 정보를 불러왔습니다.",
            heroImageUrl = item.optNullableString("heroImageUrl"),
            type = item.optNullableString("type"),
            status = item.optNullableString("status"),
            description = item.optNullableString("description"),
            sourceUrl = item.optNullableString("sourceUrl"),
        )
    }

    private fun parseArtworks(body: String): List<ArtworkUi> {
        val array = JSONArray(body)
        val jsonItems = List(array.length()) { index -> array.getJSONObject(index) }
        val importedItems = jsonItems.filter { it.optNullableString("source") != null }
        val items = importedItems.ifEmpty { jsonItems }

        return items.map { item ->
            val artist = item.optJSONObject("artist")
            ArtworkUi(
                id = item.optNullableString("id").orEmpty(),
                title = item.optNullableString("title") ?: "제목 없음",
                titleEn = item.optNullableString("englishTitle")
                    ?: item.optNullableString("title")
                    ?: "",
                artist = artist?.optNullableString("name") ?: "작가 미상",
                year = item.optNullableString("yearLabel") ?: "연도 미상",
                material = item.optNullableString("material")
                    ?: item.optNullableString("sizing")
                    ?: "재료 미상",
                location = item.optJSONObject("exhibition")?.optNullableString("venue") ?: "전시 위치 미정",
                summary = item.optNullableString("summary") ?: "작품 설명이 준비 중입니다.",
                imageUrl = item.optNullableString("localImageUrl") ?: item.optNullableString("imageUrl").orEmpty(),
                localImageUrl = item.optNullableString("localImageUrl"),
                audioGuideUrl = item.optNullableString("audioGuideUrl"),
                audioGuideScript = item.optNullableString("audioGuideScript"),
                audioGuideDurationMs = if (item.has("audioGuideDurationMs") && !item.isNull("audioGuideDurationMs")) item.optInt("audioGuideDurationMs") else null,
                source = item.optNullableString("source"),
                externalId = item.optNullableString("externalId"),
                sourceUrl = item.optNullableString("sourceUrl"),
                sizing = item.optNullableString("sizing"),
                englishTitle = item.optNullableString("englishTitle"),
                hanjaTitle = item.optNullableString("hanjaTitle"),
                period = item.optNullableString("period"),
                materialDetail = item.optNullableString("materialDetail"),
                category = item.optNullableString("category"),
                excavationPlace = item.optNullableString("excavationPlace"),
                originalMetadata = item.optNullableString("originalMetadata"),
            )
        }
    }

    private fun parseGoods(body: String): List<GoodsUi> {
        val array = JSONArray(body)
        return List(array.length()) { index -> array.getJSONObject(index) }
            .map { item -> parseGoodsItem(item) }
    }

    private fun parseOrders(body: String): List<PendingOrderUi> {
        val array = JSONArray(body)
        return List(array.length()) { index -> array.getJSONObject(index) }
            .map { item ->
                val method = when (item.optNullableString("method")) {
                    CartDeliveryMethod.Delivery.name -> CartDeliveryMethod.Delivery
                    else -> CartDeliveryMethod.Pickup
                }
                val orderItems = item.optJSONArray("items") ?: JSONArray()
                val cartItems = List(orderItems.length()) { index ->
                    val orderItem = orderItems.getJSONObject(index)
                    val goods = parseGoodsItem(orderItem.getJSONObject("goods"))
                    CartItemUi(
                        goods = goods.copy(price = orderItem.optInt("unitPrice", goods.price)),
                        quantity = orderItem.optInt("quantity", 1),
                    )
                }
                PendingOrderUi(
                    orderNumber = item.optNullableString("orderNumber").orEmpty(),
                    method = method,
                    items = cartItems,
                    itemIds = cartItems.map { it.goods.id }.toSet(),
                    customerName = item.optNullableString("customerName").orEmpty(),
                    phone = item.optNullableString("phone").orEmpty(),
                    pickupShopName = item.optNullableString("pickupShopName"),
                    address = item.optNullableString("address"),
                    deliveryRequest = item.optNullableString("deliveryRequest"),
                    status = parseOrderStatus(item.optNullableString("status"), method),
                    orderedAtMillis = parseOrderedAt(item.optNullableString("orderedAt")),
                )
            }
    }

    private fun parseGoodsItem(item: JSONObject): GoodsUi {
        val artwork = item.optJSONObject("artwork")
        return GoodsUi(
            id = item.optNullableString("id").orEmpty(),
            name = item.optNullableString("name") ?: "Museum goods",
            price = item.optInt("price", 0),
            artworkId = artwork?.optNullableString("id") ?: item.optNullableString("artworkId").orEmpty(),
            reason = item.optNullableString("recommendationReason")
                ?: item.optNullableString("description")
                ?: item.optNullableString("category")
                ?: "National Museum of Korea goods",
            imageUrl = item.optNullableString("localImageUrl") ?: item.optNullableString("imageUrl").orEmpty(),
            localImageUrl = item.optNullableString("localImageUrl"),
            sourceUrl = item.optNullableString("sourceUrl"),
            category = item.optNullableString("category"),
            soldOut = item.optBoolean("soldOut", false),
        )
    }

    private fun parseOrderStatus(status: String?, method: CartDeliveryMethod): String = when (status) {
        "PAYMENT_COMPLETED" -> if (method == CartDeliveryMethod.Delivery) "결제완료" else "주문 접수"
        "PRODUCT_PREPARING" -> "상품 준비중"
        "DELIVERY_SHIPPING" -> "배송중"
        "DELIVERY_COMPLETED" -> "배송 완료"
        "PICKUP_COMPLETED" -> "픽업 완료"
        else -> status?.takeIf { it.isNotBlank() } ?: "상품 준비중"
    }

    private fun parseOrderedAt(value: String?): Long {
        if (value.isNullOrBlank()) return System.currentTimeMillis()
        val normalized = value.replace(Regex("\\.(\\d{3})\\d+"), ".$1")
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
        )
        return patterns.firstNotNullOfOrNull { pattern ->
            runCatching {
                SimpleDateFormat(pattern, Locale.US).parse(normalized)?.time
            }.getOrNull()
        } ?: System.currentTimeMillis()
    }

    private fun JSONObject.optNullableString(name: String): String? {
        if (!has(name) || isNull(name)) {
            return null
        }
        val value = optString(name).trim()
        return value.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    }
}





