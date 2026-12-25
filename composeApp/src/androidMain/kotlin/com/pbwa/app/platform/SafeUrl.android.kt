package com.pbwa.app.platform

import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL
import java.security.MessageDigest

/**
 * Shared Android network policy for PBWA content.
 *
 * Only HTTPS URLs on pbwa.in (or its subdomains) are allowed for documents,
 * remote images, and in-app WebViews. Redirects are validated hop-by-hop so an
 * approved URL cannot bounce to a blocked host or downgrade to cleartext.
 */
internal const val PBWA_ROOT_DOMAIN = "pbwa.in"

internal fun isAllowedPbwaUrl(url: String): Boolean {
    if (url.isBlank() || url.length > 2048) return false
    val uri = runCatching { URI(url) }.getOrNull() ?: return false
    if (!uri.scheme.equals("https", ignoreCase = true)) return false
    if (!uri.isAbsolute || uri.userInfo != null) return false
    val host = uri.host?.lowercase() ?: return false
    val isAllowedHost = host == PBWA_ROOT_DOMAIN || host.endsWith(".$PBWA_ROOT_DOMAIN")
    if (!isAllowedHost) return false
    if (uri.port != -1 && uri.port != 443) return false
    return true
}

/**
 * Opens an allowed PBWA HTTPS connection, following up to [maxRedirects]
 * redirects only if every hop stays on an allowed HTTPS pbwa.in URL.
 */
internal fun openAllowedConnection(
    url: String,
    connectTimeoutMs: Int = 10_000,
    readTimeoutMs: Int = 15_000,
    maxRedirects: Int = 3
): HttpURLConnection {
    var currentUrl = url
    var redirects = 0
    while (true) {
        if (!isAllowedPbwaUrl(currentUrl)) {
            throw IOException("Blocked URL: only secure https://pbwa.in links are allowed")
        }
        val connection = (URL(currentUrl).openConnection() as? HttpURLConnection)
            ?: throw IOException("Unsupported URL protocol")
        connection.connectTimeout = connectTimeoutMs
        connection.readTimeout = readTimeoutMs
        // Redirects are handled manually so each hop can be validated.
        connection.instanceFollowRedirects = false
        connection.connect()

        val code = connection.responseCode
        if (code in 300..399) {
            val location = connection.getHeaderField("Location")
            connection.disconnect()
            if (redirects >= maxRedirects) throw IOException("Too many redirects")
            if (location.isNullOrBlank()) throw IOException("Invalid redirect")
            currentUrl = URL(URL(currentUrl), location).toString()
            redirects++
            continue
        }
        if (code !in 200..299) {
            connection.disconnect()
            throw IOException("Server returned HTTP $code")
        }
        return connection
    }
}

/** Stable, collision-resistant cache file name derived from the document URL. */
internal fun cacheKeyForUrl(url: String): String {
    val digest = MessageDigest.getInstance("SHA-256").digest(url.toByteArray(Charsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}
