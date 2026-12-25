package com.pbwa.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.pbwa.app.localization.AppLanguage
import com.pbwa.app.localization.LocalPbwaStrings
import com.pbwa.app.localization.stringsFor
import com.pbwa.app.resources.Res
import com.pbwa.app.resources.cormorant_bold
import com.pbwa.app.resources.cormorant_medium
import com.pbwa.app.resources.cormorant_semibold
import com.pbwa.app.resources.montserrat_bold
import com.pbwa.app.resources.montserrat_medium
import com.pbwa.app.resources.montserrat_regular
import com.pbwa.app.resources.montserrat_semibold
import com.pbwa.app.resources.noto_serif_bengali_bold
import com.pbwa.app.resources.noto_serif_bengali_medium
import org.jetbrains.compose.resources.Font

/**
 * Exact brand tokens extracted from https://pbwa.in/ (Elementor post-6.css)
 * refined for a warm, editorial Bengali cultural mobile experience.
 */
object PbwaColors {
    val SindoorCrimson = Color(0xFF7A2433)
    val RoyalMaroon = Color(0xFF4A1420)
    val VelvetMaroon = Color(0xFF1A0509)
    val TempleGold = Color(0xFFB8893D)
    val SoftGold = Color(0xFFD8B778)
    val GoldTint = Color(0xFFF7F0E2)
    val BlushRose = Color(0xFFE4A196)
    val BlushTint = Color(0xFFF9EEEC)
    val IvoryCanvas = Color(0xFFFBF7F7)
    val WarmSurface = Color(0xFFF6EFEF)
    val PureWhite = Color(0xFFFFFFFF)
    val HairlineBorder = Color(0xFFEFE2E2)
    val InkPlum = Color(0xFF2B1B1F)
    val MutedPlum = Color(0xFF5E4E52)
    val SubtlePlum = Color(0xFF8B7A7E)

    // Refined semantic status tokens harmonizing with the warm maroon/gold palette
    val StatusActive = Color(0xFF1F6E4A)
    val StatusActiveBg = Color(0xFFE7F4ED)
    val StatusExpiring = Color(0xFFAD6A12)
    val StatusExpiringBg = Color(0xFFFDF2E1)
    val StatusInactive = Color(0xFFA22938)
    val StatusInactiveBg = Color(0xFFFBEAEC)
}

val LocalBengaliFontFamily = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

private val PbwaColorScheme = lightColorScheme(
    primary = PbwaColors.SindoorCrimson,
    onPrimary = PbwaColors.PureWhite,
    primaryContainer = PbwaColors.BlushTint,
    onPrimaryContainer = PbwaColors.RoyalMaroon,
    secondary = PbwaColors.TempleGold,
    onSecondary = PbwaColors.PureWhite,
    secondaryContainer = PbwaColors.GoldTint,
    onSecondaryContainer = PbwaColors.InkPlum,
    tertiary = PbwaColors.BlushRose,
    onTertiary = PbwaColors.InkPlum,
    background = PbwaColors.IvoryCanvas,
    onBackground = PbwaColors.InkPlum,
    surface = PbwaColors.PureWhite,
    onSurface = PbwaColors.InkPlum,
    surfaceVariant = PbwaColors.WarmSurface,
    onSurfaceVariant = PbwaColors.MutedPlum,
    outline = PbwaColors.HairlineBorder,
    error = PbwaColors.StatusInactive,
    onError = PbwaColors.PureWhite
)

@Composable
fun PbwaTheme(
    language: AppLanguage = AppLanguage.EN,
    content: @Composable () -> Unit
) {
    val cormorant = FontFamily(
        Font(Res.font.cormorant_medium, FontWeight.Medium),
        Font(Res.font.cormorant_semibold, FontWeight.SemiBold),
        Font(Res.font.cormorant_bold, FontWeight.Bold)
    )
    val montserrat = FontFamily(
        Font(Res.font.montserrat_regular, FontWeight.Normal),
        Font(Res.font.montserrat_medium, FontWeight.Medium),
        Font(Res.font.montserrat_semibold, FontWeight.SemiBold),
        Font(Res.font.montserrat_bold, FontWeight.Bold)
    )
    val bengaliSerif = FontFamily(
        Font(Res.font.noto_serif_bengali_medium, FontWeight.Medium),
        Font(Res.font.noto_serif_bengali_bold, FontWeight.Bold)
    )

    val typography = Typography(
        displayLarge = TextStyle(
            fontFamily = cormorant,
            fontWeight = FontWeight.Bold,
            fontSize = 36.sp,
            lineHeight = 40.sp,
            letterSpacing = (-0.2).sp,
            color = PbwaColors.InkPlum
        ),
        displayMedium = TextStyle(
            fontFamily = cormorant,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            lineHeight = 34.sp,
            color = PbwaColors.InkPlum
        ),
        headlineLarge = TextStyle(
            fontFamily = cormorant,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 30.sp,
            color = PbwaColors.InkPlum
        ),
        headlineMedium = TextStyle(
            fontFamily = cormorant,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            lineHeight = 26.sp,
            color = PbwaColors.InkPlum
        ),
        titleLarge = TextStyle(
            fontFamily = cormorant,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            color = PbwaColors.InkPlum
        ),
        titleMedium = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = PbwaColors.InkPlum
        ),
        titleSmall = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = PbwaColors.InkPlum
        ),
        bodyLarge = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = PbwaColors.MutedPlum
        ),
        bodySmall = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.Normal,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            color = PbwaColors.SubtlePlum
        ),
        labelLarge = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            letterSpacing = 0.8.sp
        ),
        labelMedium = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 1.6.sp
        ),
        labelSmall = TextStyle(
            fontFamily = montserrat,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 1.8.sp
        )
    )

    CompositionLocalProvider(
        LocalBengaliFontFamily provides bengaliSerif,
        LocalPbwaStrings provides stringsFor(language)
    ) {
        MaterialTheme(
            colorScheme = PbwaColorScheme,
            typography = typography,
            content = content
        )
    }
}
