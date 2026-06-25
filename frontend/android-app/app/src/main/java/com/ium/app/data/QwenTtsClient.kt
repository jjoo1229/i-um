package com.ium.app.data

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

class QwenTtsClient(
    private val baseUrls: List<String> = listOf(
        "http://192.168.33.118:8766",
        "http://10.0.2.2:8766",
        "http://10.0.3.2:8766",
        "http://127.0.0.1:8766",
    ),
) {
    fun synthesizeToCache(context: Context, text: String): File {
        val outputFile = File(context.cacheDir, "qwen-tts/${text.sha256()}.wav")
        if (outputFile.isFile && outputFile.length() > 0L) {
            return outputFile
        }
        outputFile.parentFile?.mkdirs()

        var lastError: Throwable? = null
        baseUrls.forEach { baseUrl ->
            runCatching {
                requestAudio(baseUrl, text, outputFile)
                return outputFile
            }.onFailure { error ->
                lastError = error
            }
        }
        throw IllegalStateException(lastError?.message ?: "Qwen TTS 서버에 연결하지 못했습니다.")
    }

    private fun requestAudio(baseUrl: String, text: String, outputFile: File) {
        val connection = URL("$baseUrl/tts").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 5_000
            connection.readTimeout = 180_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
            connection.setRequestProperty("Accept", "audio/wav")

            val body = JSONObject().put("text", text).toString().toByteArray(Charsets.UTF_8)
            connection.outputStream.use { it.write(body) }

            val status = connection.responseCode
            if (status !in 200..299) {
                val error = connection.errorStream?.bufferedReader()?.use { it.readText() }.orEmpty()
                throw IllegalStateException("$baseUrl TTS $status $error")
            }

            connection.inputStream.use { input ->
                outputFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun String.sha256(): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
