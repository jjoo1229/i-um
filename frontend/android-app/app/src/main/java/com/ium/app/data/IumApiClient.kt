package com.ium.app.data

import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray

class IumApiClient(
    private val baseUrls: List<String> = listOf(
        "http://10.11.179.98:8080",
        "http://10.0.2.2:8080",
        "http://10.0.3.2:8080",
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

    private fun parseArtworks(body: String): List<ArtworkUi> {
        val array = JSONArray(body)
        val jsonItems = List(array.length()) { index -> array.getJSONObject(index) }
        val importedItems = jsonItems.filter { it.optString("source").isNotBlank() }
        val items = importedItems.ifEmpty { jsonItems }

        return items.map { item ->
            val artist = item.optJSONObject("artist")
            ArtworkUi(
                id = item.optString("id"),
                title = item.optString("title", "제목 없음"),
                titleEn = item.optString("externalId").takeIf { it.isNotBlank() } ?: item.optString("title", ""),
                artist = artist?.optString("name").takeUnless { it.isNullOrBlank() } ?: "작가 미상",
                year = item.optString("yearLabel").ifBlank { "연도 미상" },
                material = item.optString("material").ifBlank {
                    item.optString("sizing").ifBlank { "재료 미상" }
                },
                location = item.optJSONObject("exhibition")?.optString("venue").takeUnless { it.isNullOrBlank() } ?: "전시 위치 미정",
                summary = item.optString("summary").ifBlank { "작품 설명이 준비 중입니다." },
                imageUrl = item.optString("imageUrl"),
            )
        }
    }
}
