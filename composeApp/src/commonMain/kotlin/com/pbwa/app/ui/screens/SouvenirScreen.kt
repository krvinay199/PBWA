package com.pbwa.app.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pbwa.app.domain.model.NewsletterItem
import com.pbwa.app.domain.model.SouvenirEdition
import com.pbwa.app.localization.pbwaStrings
import com.pbwa.app.platform.PlatformBridge
import com.pbwa.app.platform.PlatformDocumentViewer
import com.pbwa.app.platform.fetchRemoteImageBitmap
import com.pbwa.app.presentation.mvi.PbwaIntent
import com.pbwa.app.presentation.mvi.PbwaState
import com.pbwa.app.presentation.mvi.ReaderDoc
import com.pbwa.app.resources.Res
import com.pbwa.app.resources.parichay_2021
import com.pbwa.app.resources.parichay_2022
import com.pbwa.app.resources.parichay_2023
import com.pbwa.app.resources.parichay_2024
import com.pbwa.app.resources.parichay_2025
import com.pbwa.app.resources.parichay_2026
import com.pbwa.app.theme.AlpanaDivider
import com.pbwa.app.theme.AlpanaMandalaWatermark
import com.pbwa.app.theme.KoraParTrim
import com.pbwa.app.theme.LotusGlyph
import com.pbwa.app.theme.PbwaColors
import com.pbwa.app.ui.components.BengaliText
import com.pbwa.app.ui.components.EyebrowLabel
import com.pbwa.app.ui.components.PbwaCard
import com.pbwa.app.ui.components.PbwaOutlinedPillButton
import com.pbwa.app.ui.components.PbwaPillButton
import com.pbwa.app.ui.components.SectionHeader
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

private fun souvenirCoverFor(year: Int): DrawableResource? = when (year) {
    2026 -> Res.drawable.parichay_2026
    2025 -> Res.drawable.parichay_2025
    2024 -> Res.drawable.parichay_2024
    2023 -> Res.drawable.parichay_2023
    2022 -> Res.drawable.parichay_2022
    2021 -> Res.drawable.parichay_2021
    else -> null
}

@Composable
private fun SouvenirCoverImage(
    edition: SouvenirEdition,
    modifier: Modifier = Modifier
) {
    val remoteUrl = edition.coverUrl?.trim().orEmpty()
    var remoteBitmap by remember(remoteUrl) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(remoteUrl) {
        remoteBitmap = if (remoteUrl.isNotBlank()) fetchRemoteImageBitmap(remoteUrl) else null
    }

    val bmp = remoteBitmap
    val fallback = souvenirCoverFor(edition.year)
    when {
        bmp != null -> Image(
            bitmap = bmp,
            contentDescription = edition.title,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
        fallback != null -> Image(
            painter = painterResource(fallback),
            contentDescription = edition.title,
            modifier = modifier,
            contentScale = ContentScale.Fit
        )
        else -> Box(
            modifier = modifier.background(
                Brush.verticalGradient(listOf(PbwaColors.VelvetMaroon, PbwaColors.RoyalMaroon))
            ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LotusGlyph()
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Parichay ${edition.year}",
                    style = MaterialTheme.typography.titleLarge.copy(color = PbwaColors.SoftGold)
                )
            }
        }
    }
}

/**
 * PBWA Parichay Souvenir & Potri Newsletter archive mirroring https://pbwa.in/souvenir/
 * and https://pbwa.in/newsletter/, with a native in-app Flipbook & PDF Reader.
 */
@Composable
fun SouvenirScreen(
    state: PbwaState,
    onIntent: (PbwaIntent) -> Unit
) {
    val sv = pbwaStrings.souvenir
    val souvenirs = state.snapshot.souvenirs
    val newsletters = state.snapshot.newsletters
    val latest = remember(souvenirs) { souvenirs.firstOrNull { it.isLatest } ?: souvenirs.firstOrNull() }
    val archive = remember(souvenirs, latest) { souvenirs.filter { it.id != latest?.id } }
    val openDoc: (ReaderDoc) -> Unit = { doc -> onIntent(PbwaIntent.OpenDocument(doc)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PbwaColors.IvoryCanvas),
            contentPadding = PaddingValues(bottom = 112.dp)
        ) {
            // Editorial Velvet Maroon Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds()
                        .background(
                            Brush.verticalGradient(listOf(PbwaColors.VelvetMaroon, PbwaColors.RoyalMaroon))
                        )
                ) {
                    AlpanaMandalaWatermark(
                        modifier = Modifier.size(190.dp).align(Alignment.TopEnd).offset(x = 58.dp, y = (-32).dp),
                        color = PbwaColors.SoftGold,
                        alpha = 0.16f
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LotusGlyph(modifier = Modifier.size(18.dp), petalColor = PbwaColors.SoftGold, bindiColor = PbwaColors.BlushRose)
                            Spacer(Modifier.width(8.dp))
                            EyebrowLabel(sv.eyebrow, color = PbwaColors.SoftGold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = sv.title,
                            style = MaterialTheme.typography.displayMedium.copy(color = PbwaColors.PureWhite)
                        )
                        BengaliText(sv.bengaliSubtitle, color = PbwaColors.BlushRose, fontSize = 13.sp)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = sv.headerDescription,
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.PureWhite.copy(alpha = 0.84f))
                        )
                    }
                }
                KoraParTrim()
            }

            // 1. Featured Latest Edition (Parichay 2026 — Give Peace a Chance)
            if (latest != null) {
                item {
                    Spacer(Modifier.height(18.dp))
                    FeaturedSouvenirCard(
                        edition = latest,
                        onOpenDoc = openDoc,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }

            // 2. The Parichay Archive (2025 -> 2021)
            item {
                Spacer(Modifier.height(24.dp))
                SectionHeader(
                    eyebrow = sv.archiveEyebrow,
                    title = sv.archiveTitle,
                    actionLabel = sv.webBadge,
                    onAction = {
                        openDoc(
                            ReaderDoc(
                                title = "PBWA Souvenir",
                                subtitle = "pbwa.in/souvenir",
                                url = "https://pbwa.in/souvenir/",
                                isPdf = false
                            )
                        )
                    },
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(Modifier.height(12.dp))
            }

            archive.chunked(2).forEach { pair ->
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { edition ->
                            ArchiveSouvenirCard(
                                edition = edition,
                                onOpenDoc = openDoc,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 3. PBWA Potri Newsletters (from pbwa.in/newsletter/)
            if (newsletters.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    AlpanaDivider(modifier = Modifier.padding(horizontal = 20.dp))
                    Spacer(Modifier.height(16.dp))
                    SectionHeader(
                        eyebrow = sv.newsletterEyebrow,
                        title = sv.newsletterTitle,
                        actionLabel = sv.allIssues,
                        onAction = {
                            openDoc(
                                ReaderDoc(
                                    title = "PBWA Newsletter",
                                    subtitle = "pbwa.in/newsletter",
                                    url = "https://pbwa.in/newsletter/",
                                    isPdf = false
                                )
                            )
                        },
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                }

                newsletters.forEach { newsletter ->
                    item(key = newsletter.id) {
                        NewsletterCard(
                            item = newsletter,
                            onOpen = {
                                openDoc(
                                    ReaderDoc(
                                        title = "${newsletter.title} (${newsletter.issueDate})",
                                        subtitle = "Official PDF Bulletin",
                                        url = newsletter.pdfUrl,
                                        isPdf = true
                                    )
                                )
                            },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            // 4. Web Archive Link Footer Card
            item {
                Spacer(Modifier.height(20.dp))
                PbwaCard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    backgroundColor = PbwaColors.GoldTint,
                    borderColor = PbwaColors.TempleGold.copy(alpha = 0.45f),
                    cornerRadius = 20.dp,
                    onClick = {
                        openDoc(
                            ReaderDoc(
                                title = "PBWA Souvenir Archive",
                                subtitle = "pbwa.in/souvenir",
                                url = "https://pbwa.in/souvenir/",
                                isPdf = false
                            )
                        )
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            EyebrowLabel(sv.webArchiveEyebrow)
                            Text(
                                sv.webArchiveTitle,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                sv.webArchiveSubtitle,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Icon(
                            Icons.Outlined.OpenInBrowser,
                            contentDescription = "Open pbwa.in",
                            tint = PbwaColors.SindoorCrimson,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        // Crisp status-bar backdrop
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .background(PbwaColors.VelvetMaroon.copy(alpha = 0.94f))
                .align(Alignment.TopCenter)
        )
    }
}

@Composable
fun InAppDocumentReaderView(
    doc: ReaderDoc,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PbwaColors.IvoryCanvas)
    ) {
            // Royal Maroon Reader Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PbwaColors.VelvetMaroon)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PbwaColors.PureWhite.copy(alpha = 0.14f))
                            .clickable { onDismiss() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close", tint = PbwaColors.PureWhite, modifier = Modifier.size(18.dp))
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = doc.title,
                            style = MaterialTheme.typography.titleMedium.copy(color = PbwaColors.PureWhite),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = doc.subtitle,
                            style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.SoftGold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PbwaColors.PureWhite.copy(alpha = 0.14f))
                            .clickable { PlatformBridge.shareText(doc.title, "${doc.title}\n${doc.url}") },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share", tint = PbwaColors.SoftGold, modifier = Modifier.size(17.dp))
                    }
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(PbwaColors.PureWhite.copy(alpha = 0.14f))
                            .clickable { PlatformBridge.openUrl(doc.url) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.OpenInBrowser, contentDescription = "Open in Browser", tint = PbwaColors.PureWhite, modifier = Modifier.size(17.dp))
                    }
                }
                KoraParTrim(primaryColor = PbwaColors.RoyalMaroon, accentColor = PbwaColors.TempleGold, height = 5.dp)
            }

            // Embedded native PDFKit / WKWebView (iOS) or PdfRenderer / WebView (Android)
            PlatformDocumentViewer(
                url = doc.url,
                isPdf = doc.isPdf,
                modifier = Modifier.fillMaxSize().weight(1f)
            )
    }
}

@Composable
private fun FeaturedSouvenirCard(
    edition: SouvenirEdition,
    onOpenDoc: (ReaderDoc) -> Unit,
    modifier: Modifier = Modifier
) {
    PbwaCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 24.dp,
        borderColor = PbwaColors.TempleGold.copy(alpha = 0.55f),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(560f / 396f)
                .background(PbwaColors.VelvetMaroon)
                .clickable {
                    onOpenDoc(
                        ReaderDoc(
                            title = edition.title,
                            subtitle = if (edition.flipbookUrl != null) "Interactive Flipbook" else "PDF Edition",
                            url = edition.flipbookUrl ?: edition.pdfUrl,
                            isPdf = edition.flipbookUrl == null
                        )
                    )
                }
        ) {
            SouvenirCoverImage(edition = edition, modifier = Modifier.fillMaxSize())
        }

        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(PbwaColors.SindoorCrimson)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "${pbwaStrings.souvenir.latestBadgePrefix} ${edition.year}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = PbwaColors.PureWhite,
                        letterSpacing = 1.sp
                    )
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = edition.title,
                style = MaterialTheme.typography.headlineLarge.copy(color = PbwaColors.InkPlum)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = edition.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(color = PbwaColors.MutedPlum)
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                edition.flipbookUrl?.let { url ->
                    PbwaPillButton(
                        text = pbwaStrings.souvenir.flipbook,
                        icon = Icons.Outlined.AutoStories,
                        onClick = {
                            onOpenDoc(ReaderDoc(edition.title, "Interactive Flipbook", url, isPdf = false))
                        },
                        modifier = Modifier.weight(1.25f)
                    )
                }
                PbwaOutlinedPillButton(
                    text = pbwaStrings.common.pdf,
                    icon = Icons.Outlined.Download,
                    onClick = {
                        onOpenDoc(ReaderDoc("${edition.title} (PDF)", "Full Souvenir PDF", edition.pdfUrl, isPdf = true))
                    },
                    modifier = Modifier.weight(0.9f)
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .border(1.dp, PbwaColors.TempleGold, CircleShape)
                        .background(PbwaColors.GoldTint)
                        .clickable {
                            PlatformBridge.shareText(
                                edition.title,
                                "নমস্কার! Read ${edition.title} — ${edition.subtitle}\nFlipbook: ${edition.flipbookUrl ?: edition.pdfUrl}\nPDF: ${edition.pdfUrl}"
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = "Share",
                        tint = PbwaColors.RoyalMaroon,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ArchiveSouvenirCard(
    edition: SouvenirEdition,
    onOpenDoc: (ReaderDoc) -> Unit,
    modifier: Modifier = Modifier
) {
    PbwaCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(0.dp),
        onClick = {
            onOpenDoc(
                ReaderDoc(
                    title = edition.title,
                    subtitle = if (edition.flipbookUrl != null) "Interactive Flipbook" else "PDF Edition",
                    url = edition.flipbookUrl ?: edition.pdfUrl,
                    isPdf = edition.flipbookUrl == null
                )
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(560f / 396f)
                .background(PbwaColors.RoyalMaroon)
        ) {
            SouvenirCoverImage(edition = edition, modifier = Modifier.fillMaxSize())
        }

        Column(modifier = Modifier.padding(11.dp)) {
            Text(
                text = edition.title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 14.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = edition.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                edition.flipbookUrl?.let { url ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(PbwaColors.SindoorCrimson)
                            .clickable {
                                onOpenDoc(ReaderDoc(edition.title, "Interactive Flipbook", url, isPdf = false))
                            }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            pbwaStrings.souvenir.flipbook,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PbwaColors.PureWhite,
                                letterSpacing = 0.5.sp,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(if (edition.flipbookUrl == null) 1f else 0.7f)
                        .clip(RoundedCornerShape(18.dp))
                        .background(PbwaColors.BlushTint)
                        .clickable {
                            onOpenDoc(ReaderDoc("${edition.title} (PDF)", "Full Souvenir PDF", edition.pdfUrl, isPdf = true))
                        }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        pbwaStrings.common.pdf,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PbwaColors.SindoorCrimson,
                            letterSpacing = 0.5.sp,
                            fontSize = 9.5.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun NewsletterCard(
    item: NewsletterItem,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier
) {
    PbwaCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(14.dp),
        onClick = onOpen
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                EyebrowLabel(item.issueDate, color = PbwaColors.TempleGold)
                Text(item.title, style = MaterialTheme.typography.titleMedium)
                Text(pbwaStrings.souvenir.bulletinSubtitle, style = MaterialTheme.typography.bodySmall)
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PbwaColors.BlushTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Download, contentDescription = "Read PDF", tint = PbwaColors.SindoorCrimson, modifier = Modifier.size(18.dp))
            }
        }
    }
}
