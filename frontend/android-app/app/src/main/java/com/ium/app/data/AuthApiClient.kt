package com.ium.app.data

import com.ium.app.BuildConfig
import java.net.HttpURLConnection
import java.net.URL
import org.json.JSONObject

class AuthApiClient(
    private val baseUrls: List<String> = listOf(
        BuildConfig.IUM_API_BASE_URL,
    ),
) {
    fun exchangeGoogleIdToken(idToken: String): AuthSession {
        var lastError: Throwable? = null
        baseUrls.forEach { baseUrl ->
            runCatching {
                return exchangeGoogleIdToken(baseUrl, idToken)
            }.onFailure { error ->
                lastError = error
            }
        }
        throw IllegalStateException(lastError?.message ?: "API 서버에 연결하지 못했습니다.")
    }

    private fun exchangeGoogleIdToken(baseUrl: String, idToken: String): AuthSession {
        val connection = URL("$baseUrl/api/auth/google").openConnection() as HttpURLConnection
        return try {
            val requestBody = JSONObject()
                .put("idToken", idToken)
                .toString()
                .toByteArray()

            connection.requestMethod = "POST"
            connection.connectTimeout = 5_000
            connection.readTimeout = 10_000
            connection.doOutput = true
            connection.setRequestProperty("Accept", "application/json")
            connection.setRequestProperty("Content-Type", "application/json")
            connection.outputStream.use { it.write(requestBody) }

            val status = connection.responseCode
            val body = if (status in 200..299) {
                connection.inputStream.bufferedReader().use { it.readText() }
            } else {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl API $status $error")
            }
            parseAuthSession(body)
        } finally {
            connection.disconnect()
        }
    }

    private fun parseAuthSession(body: String): AuthSession {
        val json = JSONObject(body)
        val user = json.getJSONObject("user")
        return AuthSession(
            accessToken = json.getString("accessToken"),
            expiresAt = json.getLong("expiresAt"),
            user = AuthUser(
                id = user.getString("id"),
                displayName = user.optNullableString("displayName") ?: "I-um user",
                email = user.optNullableString("email"),
            ),
        )
    }

    private fun JSONObject.optNullableString(name: String): String? {
        if (!has(name) || isNull(name)) return null
        val value = optString(name).trim()
        return value.takeIf { it.isNotBlank() && !it.equals("null", ignoreCase = true) }
    }
}

data class AuthSession(
    val accessToken: String,
    val expiresAt: Long,
    val user: AuthUser,
)

data class AuthUser(
    val id: String,
    val displayName: String,
    val email: String?,
)
