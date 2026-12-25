package com.pbwa.app.platform

import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.net.HttpURLConnection

private const val MAX_REMOTE_IMAGE_BYTES = 20 * 1024 * 1024

actual suspend fun fetchRemoteImageBitmap(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    // Only secure pbwa.in URLs are fetched; redirects are validated hop-by-hop.
    if (!isAllowedPbwaUrl(url)) return@withContext null
    var connection: HttpURLConnection? = null
    runCatching {
        connection = openAllowedConnection(
            url = url,
            connectTimeoutMs = 8_000,
            readTimeoutMs = 8_000
        )
        val bytes = connection!!.inputStream.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val read = input.read(buffer)
                if (read == -1) break
                total += read
                if (total > MAX_REMOTE_IMAGE_BYTES) throw IOException("Image too large")
                out.write(buffer, 0, read)
            }
            out.toByteArray()
        }
        if (bytes.isEmpty()) null else BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
    }.getOrNull().also {
        connection?.disconnect()
    }
}
