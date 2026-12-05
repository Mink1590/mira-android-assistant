package com.mink1590.mira

import android.os.Handler
import android.os.Looper
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.io.InputStream
import java.io.ByteArrayOutputStream
import java.net.URL
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
import javax.net.ssl.HttpsURLConnection

object MiraBackendClient {
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    fun sendMessage(
        baseUrl: String,
        token: String,
        message: String,
        history: List<Pair<String, String>> = emptyList(),
        callback: (Result<String>) -> Unit
    ) {
        executor.execute {
            val result = runCatching {
                val normalizedBase = baseUrl.trim().trimEnd('/')
                val url = URL("$normalizedBase/v1/chat")
                require(url.protocol.equals("https", ignoreCase = true)) {
                    "The Mira backend must use HTTPS."
                }
                val connection = url.openConnection() as HttpsURLConnection
                try {
                    // Never forward the bearer token to a redirect target.
                    connection.instanceFollowRedirects = false
                    connection.requestMethod = "POST"
                    connection.connectTimeout = 15_000
                    connection.readTimeout = 30_000
                    connection.doOutput = true
                    connection.setRequestProperty("Content-Type", "application/json")
                    connection.setRequestProperty("Authorization", "Bearer $token")

                    val historyJson = JSONArray().apply {
                        history.takeLast(12).forEach { (role, content) ->
                            put(JSONObject().put("role", role).put("content", content))
                        }
                    }
                    val body = JSONObject()
                        .put("message", message)
                        .put("history", historyJson)
                        .toString().toByteArray(StandardCharsets.UTF_8)
                    connection.outputStream.use { it.write(body) }

                    val statusCode = connection.responseCode
                    val responseStream = if (statusCode in 200..299) {
                        connection.inputStream
                    } else {
                        connection.errorStream
                    }
                    val responseBody = responseStream?.use { readBoundedResponse(it) }.orEmpty()
                    val json = JSONObject(responseBody.ifBlank { "{}" })
                    if (statusCode !in 200..299) {
                        throw IOException(json.optString("detail", "Backend request failed ($statusCode)."))
                    }
                    json.optString("reply").takeIf { it.isNotBlank() }
                        ?: throw IOException("The backend returned an empty reply.")
                } finally {
                    connection.disconnect()
                }
            }
            mainHandler.post { callback(result) }
        }
    }
}


internal fun readBoundedResponse(input: InputStream, maxBytes: Int = 64 * 1024): String {
    require(maxBytes > 0) { "Response size limit must be positive." }
    val output = ByteArrayOutputStream()
    val buffer = ByteArray(4096)
    var total = 0
    while (true) {
        val count = input.read(buffer)
        if (count < 0) break
        total += count
        if (total > maxBytes) {
            throw IOException("The Mira backend response exceeded the size limit.")
        }
        output.write(buffer, 0, count)
    }
    return output.toString(StandardCharsets.UTF_8.name())
}
