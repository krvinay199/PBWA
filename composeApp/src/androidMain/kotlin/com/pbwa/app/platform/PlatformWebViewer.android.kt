package com.pbwa.app.platform

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.PbwaPillButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File

private const val MAX_PDF_BYTES = 250L * 1024L * 1024L

@SuppressLint("SetJavaScriptEnabled")
@Composable
actual fun PlatformDocumentViewer(
    url: String,
    isPdf: Boolean,
    modifier: Modifier
) {
    if (!isAllowedPbwaUrl(url)) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PbwaColors.IvoryCanvas),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "This document link is not allowed.\nOnly secure https://pbwa.in links can be opened.",
                style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.RoyalMaroon),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )
        }
        return
    }
    if (isPdf) {
        NativeAndroidPdfViewer(url = url, modifier = modifier)
    } else {
        FlipbookAndroidWebViewer(url = url, modifier = modifier)
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun FlipbookAndroidWebViewer(
    url: String,
    modifier: Modifier = Modifier
) {
    var loadProgress by remember(url) { mutableIntStateOf(0) }
    var isLoading by remember(url) { mutableStateOf(true) }
    var errorMsg by remember(url) { mutableStateOf<String?>(null) }
    var retryToken by remember(url) { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
    ) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    setBackgroundColor(Color.WHITE)
                    setLayerType(View.LAYER_TYPE_HARDWARE, null)
                    settings.apply {
                        // JavaScript is required by the pbwa.in flipbook viewer, but
                        // file/content access, DOM storage, popups and mixed content are locked down.
                        javaScriptEnabled = true
                        domStorageEnabled = false
                        allowFileAccess = false
                        allowContentAccess = false
                        mediaPlaybackRequiresUserGesture = true
                        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        javaScriptCanOpenWindowsAutomatically = false
                        setSupportMultipleWindows(false)
                        setGeolocationEnabled(false)
                        @Suppress("DEPRECATION")
                        allowFileAccessFromFileURLs = false
                        @Suppress("DEPRECATION")
                        allowUniversalAccessFromFileURLs = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            safeBrowsingEnabled = true
                        }
                        builtInZoomControls = true
                        displayZoomControls = false
                        setSupportZoom(true)
                        loadWithOverviewMode = true
                        useWideViewPort = true
                        cacheMode = WebSettings.LOAD_DEFAULT
                    }
                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val target = request?.url?.toString() ?: return true
                            // Block navigation/redirects away from approved HTTPS pbwa.in hosts.
                            return !isAllowedPbwaUrl(target)
                        }

                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            isLoading = true
                            errorMsg = null
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                            loadProgress = 100
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            if (request?.isForMainFrame == true) {
                                isLoading = false
                                errorMsg = error?.description?.toString() ?: "Could not load flipbook"
                            }
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            loadProgress = newProgress
                            if (newProgress >= 100) isLoading = false
                        }
                    }
                    loadUrl(url)
                }
            },
            update = { webView ->
                if (webView.url != url || retryToken > 0) {
                    if (retryToken > 0) {
                        errorMsg = null
                        isLoading = true
                        loadProgress = 0
                    }
                    if (webView.url != url) {
                        webView.loadUrl(url)
                    } else if (retryToken > 0) {
                        webView.reload()
                    }
                }
            }
        )

        if (isLoading && errorMsg == null) {
            LinearProgressIndicator(
                progress = { (loadProgress / 100f).coerceIn(0.05f, 1f) },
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
                    text = "Loading flipbook… $loadProgress%",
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

        if (errorMsg != null) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Unable to load flipbook",
                    style = MaterialTheme.typography.titleMedium.copy(color = PbwaColors.RoyalMaroon)
                )
                Text(
                    text = errorMsg ?: "",
                    style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum)
                )
                PbwaPillButton(
                    text = pbwaStrings.common.retry,
                    onClick = { retryToken++ }
                )
                PbwaPillButton(
                    text = pbwaStrings.common.openInBrowser,
                    containerColor = PbwaColors.RoyalMaroon,
                    onClick = { PlatformBridge.openUrl(url) }
                )
            }
        }
    }
}

/**
 * Native Android PDF viewer using [PdfRenderer] + disk caching in cacheDir.
 * Handles large souvenir PDFs (30–50+ MB) smoothly without Google Docs Viewer limits.
 */
@Composable
private fun NativeAndroidPdfViewer(
    url: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var localFile by remember(url) { mutableStateOf<File?>(null) }
    var progress by remember(url) { mutableFloatStateOf(0f) }
    var downloadedMb by remember(url) { mutableFloatStateOf(0f) }
    var totalMb by remember(url) { mutableFloatStateOf(0f) }
    var errorMsg by remember(url) { mutableStateOf<String?>(null) }
    var retryToken by remember(url) { mutableIntStateOf(0) }

    LaunchedEffect(url, retryToken) {
        errorMsg = null
        progress = 0f
        withContext(Dispatchers.IO) {
            runCatching {
                val cacheFolder = File(context.cacheDir, "pbwa_pdfs").apply { mkdirs() }
                val fileName = "${cacheKeyForUrl(url)}.pdf"
                val dest = File(cacheFolder, fileName)
                if (dest.exists() && dest.length() > 1024L) {
                    localFile = dest
                    return@runCatching
                }
                val tmp = File(cacheFolder, "$fileName.tmp")
                val conn = openAllowedConnection(
                    url = url,
                    connectTimeoutMs = 15_000,
                    readTimeoutMs = 30_000
                )
                try {
                    val contentLength = conn.contentLengthLong
                    if (contentLength > MAX_PDF_BYTES) error("PDF is too large")
                    totalMb = if (contentLength > 0) contentLength / (1024f * 1024f) else 0f
                    conn.inputStream.use { input ->
                        tmp.outputStream().use { output ->
                            val buffer = ByteArray(16 * 1024)
                            var totalRead = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read == -1) break
                                totalRead += read
                                if (totalRead > MAX_PDF_BYTES) error("PDF is too large")
                                output.write(buffer, 0, read)
                                downloadedMb = totalRead / (1024f * 1024f)
                                if (contentLength > 0) {
                                    progress = (totalRead.toFloat() / contentLength).coerceIn(0f, 1f)
                                }
                            }
                        }
                    }
                } finally {
                    conn.disconnect()
                }
                if (dest.exists()) dest.delete()
                if (!tmp.renameTo(dest)) error("Could not save PDF")
                localFile = dest
            }.onFailure { err ->
                errorMsg = err.message ?: "Could not load PDF"
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.ui.graphics.Color(0xFF2B2325)),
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

            localFile == null -> {
                Column(
                    modifier = Modifier.padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = PbwaColors.SoftGold)
                    Text(
                        text = if (totalMb > 0f) {
                            val pct = (progress * 100).toInt()
                            "Downloading PDF · $pct% (${formatOneDec(downloadedMb)} / ${formatOneDec(totalMb)} MB)"
                        } else {
                            "Downloading PDF · ${formatOneDec(downloadedMb)} MB"
                        },
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.PureWhite)
                    )
                    if (totalMb > 0f) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = PbwaColors.SoftGold,
                            trackColor = PbwaColors.PureWhite.copy(alpha = 0.2f)
                        )
                    }
                    Text(
                        text = pbwaStrings.reader.cachedHint,
                        style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.BlushRose)
                    )
                }
            }

            else -> {
                PdfRendererLazyList(file = localFile!!)
            }
        }
    }
}

@Composable
private fun PdfRendererLazyList(file: File) {
    val rendererMutex = remember(file) { Mutex() }
    val pfdAndRenderer = remember(file) {
        runCatching {
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            pfd to PdfRenderer(pfd)
        }.getOrNull()
    }
    DisposableEffect(pfdAndRenderer) {
        onDispose {
            runCatching { pfdAndRenderer?.second?.close() }
            runCatching { pfdAndRenderer?.first?.close() }
        }
    }

    val renderer = pfdAndRenderer?.second
    if (renderer == null) {
        Text(
            "Could not open PDF file.",
            style = MaterialTheme.typography.bodyMedium.copy(color = PbwaColors.PureWhite)
        )
        return
    }

    val pageCount = renderer.pageCount
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (zoomScale * zoom).coerceIn(1f, 3f)
                        zoomScale = nextScale
                        offsetX = if (nextScale > 1f) (offsetX + pan.x).coerceIn(-600f, 600f) else 0f
                    }
                }
                .graphicsLayer {
                    scaleX = zoomScale
                    scaleY = zoomScale
                    translationX = offsetX
                },
            contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(pageCount, key = { it }) { pageIndex ->
                PdfPageItem(
                    renderer = renderer,
                    mutex = rendererMutex,
                    pageIndex = pageIndex,
                    totalPages = pageCount
                )
            }
        }
    }
}

@Composable
private fun PdfPageItem(
    renderer: PdfRenderer,
    mutex: Mutex,
    pageIndex: Int,
    totalPages: Int
) {
    var bitmap by remember(renderer, pageIndex) { mutableStateOf<ImageBitmap?>(null) }
    var aspectRatio by remember(renderer, pageIndex) { mutableFloatStateOf(0.72f) }

    LaunchedEffect(renderer, pageIndex) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    renderer.openPage(pageIndex).use { page ->
                        val targetWidth = 1080
                        val ratio = page.width.toFloat() / page.height.toFloat().coerceAtLeast(1f)
                        val targetHeight = (targetWidth / ratio).toInt().coerceIn(300, 2600)
                        val bmp = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
                        Canvas(bmp).drawColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        aspectRatio = ratio
                        bitmap = bmp.asImageBitmap()
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(8.dp))
            .background(PbwaColors.PureWhite),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = "Page ${pageIndex + 1} of $totalPages",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillWidth
            )
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PbwaColors.VelvetMaroon.copy(alpha = 0.72f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    "${pageIndex + 1} / $totalPages",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PbwaColors.PureWhite,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        } else {
            CircularProgressIndicator(color = PbwaColors.SindoorCrimson)
        }
    }
}

private fun formatOneDec(value: Float): String {
    val tenths = (value * 10).toInt()
    return "${tenths / 10}.${tenths % 10}"
}
