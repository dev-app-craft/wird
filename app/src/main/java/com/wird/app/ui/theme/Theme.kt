package com.wird.app.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontLoadingStrategy
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.wird.app.R

object WirdColors {
    val Brown = Color(0xFF4A2511)
    val BrownDeep = Color(0xFF34180A)
    val BrownSoft = Color(0xFF6B3F24)
    val Beige = Color(0xFFF5E3CE)
    val BeigeBright = Color(0xFFFBF1E4)
    val Surface = Color(0xFFF7E6D4)
    val SurfaceLow = Color(0xFFF0DCC6)
    val SurfaceMid = Color(0xFFE8CFB2)
    val Muted = Color(0xFF7A523B)
    val BgTop = Color(0xFFFDF8F3)
    val BgBottom = Color(0xFFF5ECE2)
    val Nav = Color(0xFFFAF5EF)
    val Track = Color(0xFFEAD7C2)
    val Gold = Color(0xFF8A5A22)
    val Danger = Color(0xFF9B3B2E)
    val Highlight = Color(0xFFFFFFFF)
}

val Amiri: FontFamily = FontFamily(
    Font(R.font.amiri_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.amiri_bold, FontWeight.Bold, FontStyle.Normal),
)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun readexWeight(weight: FontWeight): Font {
    val settings = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        FontVariation.Settings(FontVariation.weight(weight.weight))
    } else {
        FontVariation.Settings()
    }
    return Font(
        resId = R.font.readex_pro,
        weight = weight,
        style = FontStyle.Normal,
        loadingStrategy = FontLoadingStrategy.Blocking,
        variationSettings = settings,
    )
}

val Readex: FontFamily = FontFamily(
    readexWeight(FontWeight.Normal),
    readexWeight(FontWeight.Medium),
    readexWeight(FontWeight.SemiBold),
    readexWeight(FontWeight.Bold),
)

/** Religious text sizes, stepped by the user's font preference (0..3). */
val ReligiousSizes = listOf(17.sp, 21.sp, 25.sp, 29.sp)
val FontScaleLabels = listOf("صغير", "متوسط", "كبير", "كبير جداً")

object WirdType {
    val Display = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 44.sp)
    val DisplaySmall = TextStyle(fontFamily = Amiri, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 36.sp)
    val Title = TextStyle(fontFamily = Readex, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp)
    val TitleMedium = TextStyle(fontFamily = Readex, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 24.sp)
    val TitleSmall = TextStyle(fontFamily = Readex, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 22.sp)
    val Body = TextStyle(fontFamily = Readex, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 22.sp)
    val BodySmall = TextStyle(fontFamily = Readex, fontWeight = FontWeight.Normal, fontSize = 12.5.sp, lineHeight = 19.sp)
    val Label = TextStyle(fontFamily = Readex, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp)
    val Caption = TextStyle(fontFamily = Readex, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp)
    val Counter = TextStyle(fontFamily = Readex, fontWeight = FontWeight.Bold, fontSize = 56.sp, lineHeight = 60.sp, fontFeatureSettings = "tnum")
    val Numeral = TextStyle(fontFamily = Readex, fontWeight = FontWeight.Bold, fontSize = 22.sp, lineHeight = 26.sp, fontFeatureSettings = "tnum")
}

/** Amiri style for Quran / dhikr / hadith text, RTL-forced. */
fun religiousStyle(sizeStep: Int, weight: FontWeight = FontWeight.Normal, lineHeightRatio: Float = 1.95f): TextStyle {
    val size = ReligiousSizes[sizeStep.coerceIn(0, ReligiousSizes.lastIndex)]
    return TextStyle(
        fontFamily = Amiri,
        fontWeight = weight,
        fontSize = size,
        lineHeight = size * lineHeightRatio,
        textDirection = TextDirection.Rtl,
    )
}

private val WirdScheme = lightColorScheme(
    primary = WirdColors.Brown,
    onPrimary = WirdColors.Beige,
    primaryContainer = WirdColors.Surface,
    onPrimaryContainer = WirdColors.Brown,
    secondary = WirdColors.Muted,
    onSecondary = WirdColors.BeigeBright,
    secondaryContainer = WirdColors.Surface,
    onSecondaryContainer = WirdColors.Brown,
    background = WirdColors.BgTop,
    onBackground = WirdColors.Brown,
    surface = WirdColors.BgTop,
    onSurface = WirdColors.Brown,
    surfaceVariant = WirdColors.Surface,
    onSurfaceVariant = WirdColors.Muted,
    outline = WirdColors.Muted,
    outlineVariant = WirdColors.Track,
    error = WirdColors.Danger,
    onError = Color.White,
    scrim = Color(0xFF1A0D05),
)

private val WirdTypography = Typography(
    displayLarge = WirdType.Display,
    displayMedium = WirdType.DisplaySmall,
    headlineMedium = WirdType.Title,
    titleLarge = WirdType.Title,
    titleMedium = WirdType.TitleMedium,
    titleSmall = WirdType.TitleSmall,
    bodyLarge = WirdType.Body.copy(fontSize = 15.sp),
    bodyMedium = WirdType.Body,
    bodySmall = WirdType.BodySmall,
    labelLarge = WirdType.Label,
    labelMedium = WirdType.Label.copy(fontSize = 12.sp),
    labelSmall = WirdType.Caption,
)

@Composable
fun WirdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WirdScheme,
        typography = WirdTypography,
        content = content,
    )
}
