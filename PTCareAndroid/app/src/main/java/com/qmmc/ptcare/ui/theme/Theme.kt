package com.qmmc.ptcare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.qmmc.ptcare.model.TextSizeScale

val LocalPtCareColors = staticCompositionLocalOf { StandardPtCareColors }

object PtCareTheme {
    val colors: PtCareColors
        @Composable get() = LocalPtCareColors.current
}

private fun buildScaledTypography(scale: Float): Typography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = (28 * scale).sp,
        lineHeight = (34 * scale).sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = (24 * scale).sp,
        lineHeight = (30 * scale).sp
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = (20 * scale).sp,
        lineHeight = (26 * scale).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = (19 * scale).sp,
        lineHeight = (25 * scale).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = (16 * scale).sp,
        lineHeight = (22 * scale).sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = (16 * scale).sp,
        lineHeight = (23 * scale).sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = (14 * scale).sp,
        lineHeight = (20 * scale).sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = (16 * scale).sp,
        lineHeight = (20 * scale).sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = (13 * scale).sp,
        lineHeight = (18 * scale).sp
    )
)

@Composable
fun PtCareTheme(
    highContrast: Boolean = false,
    textSizeScale: TextSizeScale = TextSizeScale.STANDARD,
    content: @Composable () -> Unit
) {
    val ptColors = if (highContrast) HighContrastPtCareColors else StandardPtCareColors
    val materialColorScheme = lightColorScheme(
        primary = ptColors.primaryGreen,
        onPrimary = ptColors.onPrimaryGreen,
        secondary = ptColors.syncBlue,
        onSecondary = ptColors.onSyncBlue,
        error = ptColors.dangerRed,
        onError = ptColors.onDangerRed,
        background = ptColors.background,
        onBackground = ptColors.textPrimary,
        surface = ptColors.surface,
        onSurface = ptColors.textPrimary,
        surfaceVariant = ptColors.surfaceCard,
        onSurfaceVariant = ptColors.textSecondary,
        outline = ptColors.border
    )

    CompositionLocalProvider(LocalPtCareColors provides ptColors) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = buildScaledTypography(textSizeScale.multiplier),
            content = content
        )
    }
}
