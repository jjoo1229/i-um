package com.ium.app.data

import com.ium.app.BuildConfig
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONArray
import org.json.JSONObject

class IumApiClient(
    private val baseUrls: List<String> = listOf(
        BuildConfig.IUM_API_BASE_URL,
        "http://192.168.33.118:8080",
        "http://10.11.179.98:8080",
        "http://10.0.2.2:8080",
        "http://10.0.3.2:8080",
        "http://127.0.0.1:8080",
    ).map { it.trim().trimEnd('/') }
        .filter { it.isNotBlank() }
        .distinct(),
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

    fun fetchCurrentExhibitions(): List<ExhibitionUi> {
        var lastError: Throwable? = null
        baseUrls.forEach { baseUrl ->
            runCatching {
                return fetchCurrentExhibitions(baseUrl)
            }.onFailure { error ->
                lastError = error
            }
        }
        throw IllegalStateException(lastError?.message ?: "현재 전시 목록을 가져오지 못했습니다.")
    }

    fun fetchCurrentExhibition(): ExhibitionUi {
        var lastError: Throwable? = null
        baseUrls.forEach { baseUrl ->
            runCatching {
                return fetchCurrentExhibition(baseUrl)
            }.onFailure { error ->
                lastError = error
            }
        }
        throw IllegalStateException(lastError?.message ?: "현재 전시 정보를 가져오지 못했습니다.")
    }

    fun fetchAudioGuide(artworkId: String, mode: ExplanationMode = ExplanationMode.EASY): AudioGuideUi {
        var lastError: Throwable? = null
        baseUrls.forEach { baseUrl ->
            runCatching {
                return fetchAudioGuide(baseUrl, artworkId, mode)
            }.onFailure { error ->
                lastError = error
            }
        }
        throw IllegalStateException(lastError?.message ?: "사전 생성 음성 도슨트를 찾지 못했습니다.")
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
                    imageUrl = item.optNullableString("localImageUrl") ?: item.optNullableString("imageUrl").orEmpty(),
                    localImageUrl = item.optNullableString("localImageUrl"),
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
