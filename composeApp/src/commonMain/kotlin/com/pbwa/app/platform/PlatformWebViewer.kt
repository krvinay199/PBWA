package com.pbwa.app.platform

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Native in-app document/flipbook viewer for Android (WebView) and iOS (WKWebView).
 * On iOS, WKWebView natively renders both HTML5 flipbooks and multi-page PDFs.
 * On Android, WebView renders HTML5 flipbooks directly and embeds PDFs via Google Docs Viewer.
 */
@Composable
expect fun PlatformDocumentViewer(
    url: String,
    isPdf: Boolean,
    modifier: Modifier = Modifier
)
