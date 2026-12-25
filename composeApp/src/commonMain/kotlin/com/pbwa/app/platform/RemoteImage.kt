package com.pbwa.app.platform

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Loads an HTTPS image URL into a Compose [ImageBitmap] without external networking libraries.
 * Returns null when offline, invalid, or decoding fails so callers can gracefully show a bundled fallback.
 */
expect suspend fun fetchRemoteImageBitmap(url: String): ImageBitmap?
