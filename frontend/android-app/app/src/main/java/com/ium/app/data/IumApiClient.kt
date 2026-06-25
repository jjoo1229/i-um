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

    fun fetchAiExplanation(artworkId: String, mode: ExplanationMode): AiExplanationUi =
        fetchAiExplanation(baseUrl, artworkId, mode)

    fun fetchSuggestedQuestions(artworkId: String, mode: ExplanationMode): SuggestedQuestionsUi =
        fetchSuggestedQuestions(baseUrl, artworkId, mode)

    fun askAiDocent(artworkId: String, question: String, mode: ExplanationMode): AiChatAnswerUi =
        askAiDocent(baseUrl, artworkId, question, mode)

    fun fetchGoods(): List<GoodsUi> = fetchGoods(baseUrl)

    fun fetchGoodsForArtwork(artworkId: String): List<GoodsUi> = fetchGoodsForArtwork(baseUrl, artworkId)

    fun fetchCart(userId: String, method: CartDeliveryMethod): List<CartItemUi> {
        val connection = URL("$baseUrl/api/cart?method=${method.name}").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            val body = readResponse(connection, "$baseUrl cart")
            parseCartItems(body)
        } finally {
            connection.disconnect()
        }
    }

    fun addCartItem(userId: String, goodsId: String, method: CartDeliveryMethod, quantity: Int): CartItemUi {
        val body = JSONObject()
            .put("goodsId", goodsId)
            .put("quantity", quantity)
            .put("method", method.name)
        val item = postJsonWithUser("$baseUrl/api/cart/items", body, userId, "cart add")
        return parseCartItem(item)
    }

    fun updateCartItem(itemId: Long, quantity: Int): CartItemUi {
        val connection = URL("$baseUrl/api/cart/items/$itemId").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "PATCH"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(JSONObject().put("quantity", quantity).toString().toByteArray(Charsets.UTF_8)) }
            parseCartItem(JSONObject(readResponse(connection, "$baseUrl cart update")))
        } finally {
            connection.disconnect()
        }
    }

    fun deleteCartItem(itemId: Long) {
        val connection = URL("$baseUrl/api/cart/items/$itemId").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "DELETE"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            readUnitResponse(connection, "$baseUrl cart delete")
        } finally {
            connection.disconnect()
        }
    }

    fun fetchLikedGoods(userId: String): List<GoodsUi> {
        val connection = URL("$baseUrl/api/users/me/goods-likes").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            parseGoods(readResponse(connection, "$baseUrl goods likes"), baseUrl)
        } finally {
            connection.disconnect()
        }
    }

    fun setGoodsLiked(userId: String, goodsId: String, liked: Boolean) {
        val connection = URL("$baseUrl/api/users/me/goods-likes/$goodsId").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = if (liked) "POST" else "DELETE"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            if (liked) {
                connection.doOutput = true
                connection.outputStream.use { it.write(ByteArray(0)) }
            }
            readUnitResponse(connection, "$baseUrl goods like")
        } finally {
            connection.disconnect()
        }
    }

    fun recordArtworkView(userId: String, artworkId: String) {
        val connection = URL("$baseUrl/api/artworks/$artworkId/view").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            connection.doOutput = true
            connection.outputStream.use { it.write(ByteArray(0)) }
            readUnitResponse(connection, "$baseUrl artwork view")
        } finally {
            connection.disconnect()
        }
    }

    fun deleteArtworkView(userId: String, artworkId: String) {
        val connection = URL("$baseUrl/api/users/me/viewing-history/$artworkId").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "DELETE"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            readUnitResponse(connection, "$baseUrl artwork view delete")
        } finally {
            connection.disconnect()
        }
    }

    fun fetchViewingHistory(userId: String): List<ViewingRecordUi> {
        val connection = URL("$baseUrl/api/users/me/viewing-history").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            val array = JSONArray(readResponse(connection, "$baseUrl viewing history"))
            List(array.length()) { index -> array.getJSONObject(index) }.map { item ->
                ViewingRecordUi(
                    artworkId = item.getJSONObject("artwork").optNullableString("id").orEmpty(),
                    taggedAt = item.optNullableString("viewedAt") ?: "저장됨",
                    hasNote = item.optBoolean("hasNote", false),
                )
            }
        } finally {
            connection.disconnect()
        }
    }

    fun fetchArtworkNotes(userId: String): Map<String, String> {
        val connection = URL("$baseUrl/api/users/me/artwork-notes").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            val array = JSONArray(readResponse(connection, "$baseUrl artwork notes"))
            List(array.length()) { index -> array.getJSONObject(index) }.mapNotNull { item ->
                val artworkId = item.optJSONObject("artwork")?.optNullableString("id")
                val note = item.optNullableString("note")
                if (artworkId.isNullOrBlank() || note.isNullOrBlank()) null else artworkId to note
            }.toMap()
        } finally {
            connection.disconnect()
        }
    }

    fun saveArtworkNote(userId: String, artworkId: String, note: String) {
        val trimmed = note.trim()
        if (trimmed.isBlank()) {
            deleteArtworkNote(userId, artworkId)
            return
        }
        val connection = URL("$baseUrl/api/users/me/artwork-notes/$artworkId").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "PUT"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            connection.outputStream.use { it.write(JSONObject().put("note", trimmed).toString().toByteArray(Charsets.UTF_8)) }
            readUnitResponse(connection, "$baseUrl artwork note")
        } finally {
            connection.disconnect()
        }
    }

    fun deleteArtworkNote(userId: String, artworkId: String) {
        val connection = URL("$baseUrl/api/users/me/artwork-notes/$artworkId").openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "DELETE"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            readUnitResponse(connection, "$baseUrl artwork note delete")
        } finally {
            connection.disconnect()
        }
    }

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
                audioUrl = normalizeBackendAssetUrl(item.optNullableString("audioUrl"), baseUrl) ?: "",
                durationMs = if (item.has("durationMs") && !item.isNull("durationMs")) item.optInt("durationMs") else null,
                timelineSegments = parseAudioTimelineSegments(item.optJSONObject("timeline")),
            )
        } finally {
            connection.disconnect()
        }
    }

    private fun parseAudioTimelineSegments(timeline: JSONObject?): List<AudioTimelineSegmentUi> {
        val segments = timeline?.optJSONArray("segments") ?: return emptyList()
        return List(segments.length()) { index -> segments.optJSONObject(index) }
            .filterNotNull()
            .mapNotNull { segment ->
                val text = segment.optNullableString("text")?.trim().orEmpty()
                val startMs = if (segment.has("startMs") && !segment.isNull("startMs")) segment.optInt("startMs") else null
                val endMs = if (segment.has("endMs") && !segment.isNull("endMs")) segment.optInt("endMs") else null
                if (text.isBlank() || startMs == null || endMs == null || endMs <= startMs) {
                    null
                } else {
                    AudioTimelineSegmentUi(text = text, startMs = startMs, endMs = endMs)
                }
            }
    }
    private fun fetchAiExplanation(baseUrl: String, artworkId: String, mode: ExplanationMode): AiExplanationUi {
        val item = postJson(
            url = "$baseUrl/api/ai/artworks/$artworkId/explanations",
            body = JSONObject().put("mode", mode.name),
            label = "AI explanation",
        )
        return AiExplanationUi(content = item.optNullableString("content") ?: "")
    }

    private fun fetchSuggestedQuestions(baseUrl: String, artworkId: String, mode: ExplanationMode): SuggestedQuestionsUi {
        val item = postJson(
            url = "$baseUrl/api/ai/artworks/$artworkId/suggested-questions",
            body = JSONObject().put("mode", mode.name),
            label = "AI suggested questions",
        )
        val array = item.optJSONArray("questions") ?: JSONArray()
        return SuggestedQuestionsUi(
            questions = List(array.length()) { index -> array.optString(index).trim() }
                .filter { it.isNotBlank() },
        )
    }

    private fun askAiDocent(baseUrl: String, artworkId: String, question: String, mode: ExplanationMode): AiChatAnswerUi {
        val item = postJson(
            url = "$baseUrl/api/ai/artworks/$artworkId/chat",
            body = JSONObject()
                .put("question", question)
                .put("mode", mode.name),
            label = "AI chat",
        )
        return AiChatAnswerUi(answer = item.optNullableString("answer") ?: "")
    }

    private fun postJson(url: String, body: JSONObject, label: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5_000
            connection.readTimeout = 30_000
            connection.doOutput = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.outputStream.use { output ->
                output.write(body.toString().toByteArray(Charsets.UTF_8))
            }

            val status = connection.responseCode
            val responseBody = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$url $label $status $error")
            }
            JSONObject(responseBody)
        } finally {
            connection.disconnect()
        }
    }

    private fun postJsonWithUser(url: String, body: JSONObject, userId: String, label: String): JSONObject {
        val connection = URL(url).openConnection() as HttpURLConnection
        return try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("X-Demo-User-Id", userId)
            connection.outputStream.use { output ->
                output.write(body.toString().toByteArray(Charsets.UTF_8))
            }
            JSONObject(readResponse(connection, "$url $label"))
        } finally {
            connection.disconnect()
        }
    }

    private fun readResponse(connection: HttpURLConnection, label: String): String {
        val status = connection.responseCode
        return if (status in 200..299) {
            connection.inputStream.bufferedReader().use { it.readText() }
        } else {
            val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            throw IllegalStateException("$label $status $error")
        }
    }

    private fun readUnitResponse(connection: HttpURLConnection, label: String) {
        val status = connection.responseCode
        if (status !in 200..299) {
            val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
            throw IllegalStateException("$label $status $error")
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
            parseArtworks(body, baseUrl)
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
            parseGoods(body, baseUrl)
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
            parseGoods(body, baseUrl)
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

    private fun parseArtworks(body: String, baseUrl: String): List<ArtworkUi> {
        val array = JSONArray(body)
        val jsonItems = List(array.length()) { index -> array.getJSONObject(index) }
        val importedItems = jsonItems.filter { it.optNullableString("source") != null }
        val items = importedItems.ifEmpty { jsonItems }

        return items.map { item ->
            val artist = item.optJSONObject("artist")
            val localImageUrl = normalizeBackendAssetUrl(
                item.optNullableString("localImageUrl") ?: item.optNullableString("thumbnailUrl"),
                baseUrl,
            )
            val imageUrl = localImageUrl ?: item.optNullableString("imageUrl").orEmpty()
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
                imageUrl = imageUrl,
                localImageUrl = localImageUrl,
                audioGuideUrl = normalizeBackendAssetUrl(item.optNullableString("audioGuideUrl"), baseUrl),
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

    private fun parseGoods(body: String, baseUrl: String): List<GoodsUi> {
        val array = JSONArray(body)
        return List(array.length()) { index -> array.getJSONObject(index) }
            .map { item -> parseGoodsItem(item, baseUrl) }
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
                    val goods = parseGoodsItem(orderItem.getJSONObject("goods"), baseUrl)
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

    private fun parseCartItems(body: String): List<CartItemUi> {
        val array = JSONArray(body)
        return List(array.length()) { index -> parseCartItem(array.getJSONObject(index)) }
    }

    private fun parseCartItem(item: JSONObject): CartItemUi {
        val goods = parseGoodsItem(item.getJSONObject("goods"), baseUrl)
        return CartItemUi(
            goods = goods,
            quantity = item.optInt("quantity", 1),
            id = if (item.has("id") && !item.isNull("id")) item.optLong("id") else null,
        )
    }

    private fun parseGoodsItem(item: JSONObject, baseUrl: String): GoodsUi {
        val artwork = item.optJSONObject("artwork")
        val localImageUrl = normalizeBackendAssetUrl(item.optNullableString("localImageUrl"), baseUrl)
        val imageUrl = localImageUrl ?: item.optNullableString("imageUrl").orEmpty()
        return GoodsUi(
            id = item.optNullableString("id").orEmpty(),
            name = item.optNullableString("name") ?: "Museum goods",
            price = item.optInt("price", 0),
            artworkId = artwork?.optNullableString("id") ?: item.optNullableString("artworkId").orEmpty(),
            reason = item.optNullableString("recommendationReason")
                ?: item.optNullableString("description")
                ?: item.optNullableString("category")
                ?: "National Museum of Korea goods",
            imageUrl = imageUrl,
            localImageUrl = localImageUrl,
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

    private fun normalizeBackendAssetUrl(rawUrl: String?, baseUrl: String): String? {
        val value = rawUrl?.trim()?.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
            ?: return null
        val cleanBaseUrl = baseUrl.trim().trimEnd('/')
        if (value.startsWith("/uploads/")) {
            return cleanBaseUrl + value
        }
        return runCatching {
            val parsed = URL(value)
            if (parsed.path.startsWith("/uploads/")) {
                buildString {
                    append(cleanBaseUrl)
                    append(parsed.path)
                    if (!parsed.query.isNullOrBlank()) {
                        append('?')
                        append(parsed.query)
                    }
                }
            } else {
                value
            }
        }.getOrDefault(value)
    }

    private fun JSONObject.optNullableString(name: String): String? {
        if (!has(name) || isNull(name)) {
            return null
        }
        val value = optString(name).trim()
        return value.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    }
}


