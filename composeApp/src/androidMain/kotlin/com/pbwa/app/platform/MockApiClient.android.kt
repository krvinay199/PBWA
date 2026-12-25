package com.pbwa.app.platform

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

actual val defaultMockServerBaseUrl: String = "http://10.0.2.2:8080"

actual suspend fun httpRequest(
    method: String,
    url: String,
    jsonBody: String?,
    timeoutMs: Int
): HttpResult = withContext(Dispatchers.IO) {
    var conn: HttpURLConnection? = null
    try {
        conn = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = timeoutMs
            readTimeout = timeoutMs
            setRequestProperty("Accept", "application/json")
            if (jsonBody != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                outputStream.use { out ->
                    out.write(jsonBody.toByteArray(Charsets.UTF_8))
                }
            }
        }
        val code = conn.responseCode
        val stream = if (code in 200..399) conn.inputStream else conn.errorStream
        val text = stream?.use { s ->
            BufferedReader(InputStreamReader(s, Charsets.UTF_8)).readText()
        }.orEmpty()
        HttpResult(statusCode = code, body = text)
    } catch (e: Throwable) {
        HttpResult(statusCode = 0, body = "", error = e.message ?: e::class.simpleName ?: "Network error")
    } finally {
        conn?.disconnect()
    }
}
