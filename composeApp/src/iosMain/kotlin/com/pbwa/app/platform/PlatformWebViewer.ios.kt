package com.pbwa.app.platform

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.UIKitView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.UIKitInteropInteractionMode
import androidx.compose.ui.viewinterop.UIKitInteropProperties
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.PbwaPillButton
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import platform.CoreGraphics.CGRectMake
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSData
import platform.Foundation.NSFileManager
import platform.Foundation.NSURL
import platform.Foundation.NSURLRequest
import platform.Foundation.NSURLSession
import platform.Foundation.NSUserDomainMask
import platform.Foundation.dataTaskWithURL
import platform.Foundation.writeToURL
import platform.PDFKit.PDFDocument
import platform.PDFKit.PDFView
import platform.PDFKit.kPDFDisplayDirectionVertical
import platform.PDFKit.kPDFDisplaySinglePageContinuous
import platform.UIKit.UIColor
import platform.WebKit.WKWebView
import platform.WebKit.WKWebViewConfiguration
import kotlin.coroutines.resume

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
actual fun PlatformDocumentViewer(
    url: String,
    isPdf: Boolean,
    modifier: Modifier
) {
    if (isPdf) {
        NativeIosPdfViewer(url = url, modifier = modifier)
    } else {
        FlipbookIosWebViewer(url = url, modifier = modifier)
    }
}

@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun FlipbookIosWebViewer(
    url: String,
    modifier: Modifier = Modifier
) {
    var webViewRef by remember(url) { mutableStateOf<WKWebView?>(null) }
    var progress by remember(url) { mutableFloatStateOf(0f) }
    var isLoading by remember(url) { mutableStateOf(true) }

    LaunchedEffect(webViewRef, url) {
        val wv = webViewRef ?: return@LaunchedEffect
        var ticks = 0
        while (ticks < 150) { // up to 30s polling
            progress = wv.estimatedProgress.toFloat()
            isLoading = wv.loading && progress < 0.99f
            if (!isLoading) break
            delay(200)
            ticks++
        }
        isLoading = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
    ) {
        UIKitView(
            modifier = Modifier.fillMaxSize(),
            properties = UIKitInteropProperties(
                interactionMode = UIKitInteropInteractionMode.NonCooperative,
                isNativeAccessibilityEnabled = true
            ),
            factory = {
                val config = WKWebViewConfiguration().apply {
                    allowsInlineMediaPlayback = true
                    defaultWebpagePreferences.allowsContentJavaScript = true
                }
                WKWebView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0), configuration = config).apply {
                    allowsBackForwardNavigationGestures = true
                    scrollView.scrollEnabled = true
                    scrollView.bounces = true
                    NSURL.URLWithString(url)?.let { nsUrl ->
                        loadRequest(NSURLRequest.requestWithURL(nsUrl))
                    }
                    webViewRef = this
                }
            },
            update = { webView ->
                val current = webView.URL?.absoluteString
                if (current != url) {
                    NSURL.URLWithString(url)?.let { nsUrl ->
                        webView.loadRequest(NSURLRequest.requestWithURL(nsUrl))
                    }
                }
            }
        )

        if (isLoading) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0.05f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.TopCenter),
                color = PbwaColors.SoftGold,
                trackColor = PbwaColors.VelvetMaroon
            )
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(PbwaColors.VelvetMaroon.copy(alpha = 0.85f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CircularProgressIndicator(color = PbwaColors.SoftGold)
                Text(
                    text = "Loading flipbook… ${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.PureWhite)
                )
                Text(
                    text = "Large souvenir editions may take a moment.",
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.BlushRose)
                )
                PbwaPillButton(
                    text = pbwaStrings.common.openInBrowser,
                    containerColor = PbwaColors.SindoorCrimson,
                    onClick = { PlatformBridge.openUrl(url) }
                )
            }
        }
    }
}

/**
 * Native iOS PDF viewer powered by Apple PDFKit with disk caching in NSCachesDirectory.
 * Uses NonCooperative interop mode so pan, scroll, and pinch-to-zoom go directly to PDFView.
 */
@OptIn(ExperimentalForeignApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun NativeIosPdfViewer(
    url: String,
    modifier: Modifier = Modifier
) {
    var localFileUrl by remember(url) { mutableStateOf<NSURL?>(null) }
    var errorMsg by remember(url) { mutableStateOf<String?>(null) }
    var retryToken by remember(url) { mutableIntStateOf(0) }

    LaunchedEffect(url, retryToken) {
        errorMsg = null
        localFileUrl = null
        val result = withContext(Dispatchers.Default) {
            downloadOrGetCachedPdf(url)
        }
        if (result != null) {
            localFileUrl = result
        } else {
            errorMsg = "Could not download PDF. Check internet connection."
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF2B2325)),
        contentAlignment = Alignment.Center
    ) {
        when {
            errorMsg != null -> {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        pbwaStrings.reader.unableToLoadPdf,
                        style = MaterialTheme.typography.titleMedium.copy(color = PbwaColors.PureWhite)
                    )
                    Text(
                        errorMsg ?: "",
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.BlushRose)
                    )
                    PbwaPillButton(text = pbwaStrings.common.retry, onClick = { retryToken++ })
                }
            }

            localFileUrl == null -> {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = PbwaColors.SoftGold)
                    Text(
                        pbwaStrings.reader.loadingPdf,
                        style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.PureWhite)
                    )
                    Text(
                        "Large souvenir editions may take a few seconds the first time (cached after).",
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.BlushRose)
                    )
                }
            }

            else -> {
                val fileUrl = localFileUrl!!
                UIKitView(
                    modifier = Modifier.fillMaxSize(),
                    properties = UIKitInteropProperties(
                        interactionMode = UIKitInteropInteractionMode.NonCooperative,
                        isNativeAccessibilityEnabled = true
                    ),
                    factory = {
                        PDFView(frame = CGRectMake(0.0, 0.0, 0.0, 0.0)).apply {
                            autoScales = true
                            displayMode = kPDFDisplaySinglePageContinuous
                            displayDirection = kPDFDisplayDirectionVertical
                            displaysPageBreaks = true
                            backgroundColor = UIColor.colorWithRed(0.17, 0.14, 0.15, 1.0)
                            document = PDFDocument(uRL = fileUrl)
                        }
                    },
                    update = { pdfView ->
                        if (pdfView.document?.documentURL?.path != fileUrl.path) {
                            pdfView.document = PDFDocument(uRL = fileUrl)
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalForeignApi::class)
private suspend fun downloadOrGetCachedPdf(urlString: String): NSURL? {
    val fm = NSFileManager.defaultManager
    val caches = fm.URLsForDirectory(NSCachesDirectory, NSUserDomainMask).firstOrNull() as? NSURL
        ?: return null
    val pdfDir = caches.URLByAppendingPathComponent("pbwa_pdfs", isDirectory = true) ?: return null
    fm.createDirectoryAtURL(pdfDir, withIntermediateDirectories = true, attributes = null, error = null)

    val fileName = "doc_${urlString.hashCode().toUInt()}.pdf"
    val destUrl = pdfDir.URLByAppendingPathComponent(fileName) ?: return null
    val destPath = destUrl.path ?: return null
    if (fm.fileExistsAtPath(destPath)) {
        return destUrl
    }

    val remoteUrl = NSURL.URLWithString(urlString) ?: return null
    return suspendCancellableCoroutine { cont ->
        val task = NSURLSession.sharedSession.dataTaskWithURL(remoteUrl) { data: NSData?, _, error ->
            if (error != null || data == null || data.length.toLong() < 1024L) {
                cont.resume(null)
            } else {
                val ok = data.writeToURL(destUrl, atomically = true)
                cont.resume(if (ok) destUrl else null)
            }
        }
        cont.invokeOnCancellation { task.cancel() }
        task.resume()
    }
}
