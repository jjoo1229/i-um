package com.ium.app.data

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

class IumApiClient(
    private val baseUrls: List<String> = listOf(
        "http://10.11.179.98:8080",
        "http://10.0.2.2:8080",
        "http://10.0.3.2:8080",
        "http://192.168.33.117:8080",
        "http://127.0.0.1:8080",
    ),
) {
    fun fetchArtworks(): List<ArtworkUi> {
        var lastError: Throwable? = null
        baseUrls.forEach { baseUrl ->
            runCatching {
                return fetchArtworks(baseUrl)
            }.onFailure { error ->
                lastError = error
            }
        }
        throw IllegalStateException(lastError?.message ?: "API 서버에 연결하지 못했습니다.")
    }

    fun fetchGoods(): List<GoodsUi> {
        var lastError: Throwable? = null
        baseUrls.forEach { baseUrl ->
            runCatching {
                return fetchGoods(baseUrl)
            }.onFailure { error ->
                lastError = error
            }
        }
        throw IllegalStateException(lastError?.message ?: "API goods server is not reachable")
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
                imageUrl = item.optNullableString("imageUrl").orEmpty(),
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
            .map { item ->
                val artwork = item.optJSONObject("artwork")
                GoodsUi(
                    id = item.optNullableString("id").orEmpty(),
                    name = item.optNullableString("name") ?: "Museum goods",
                    price = item.optInt("price", 0),
                    artworkId = artwork?.optNullableString("id") ?: item.optNullableString("artworkId").orEmpty(),
                    reason = item.optNullableString("recommendationReason")
                        ?: item.optNullableString("description")
                        ?: item.optNullableString("category")
                        ?: "National Museum of Korea goods",
                    imageUrl = item.optNullableString("imageUrl").orEmpty(),
                    sourceUrl = item.optNullableString("sourceUrl"),
                    category = item.optNullableString("category"),
                    soldOut = item.optBoolean("soldOut", false),
                )
            }
    }

    private fun JSONObject.optNullableString(name: String): String? {
        if (!has(name) || isNull(name)) {
            return null
        }
        val value = optString(name).trim()
        return value.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    }
}
