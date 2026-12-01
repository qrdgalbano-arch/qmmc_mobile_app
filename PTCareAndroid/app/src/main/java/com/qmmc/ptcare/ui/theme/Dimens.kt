package com.qmmc.ptcare.ui.theme

import androidx.compose.ui.unit.dp

/**
 * Standardized dimensions across all screens.
 * Resolves inconsistent padding, card radii, and button heights from the raw PDF mockups
 * and enforces WCAG 2.2 SC 2.5.8 (Target Size Minimum) + Android 48dp touch targets.
 */
object PtCareDimens {
    val ScreenHorizontalPadding = 16.dp
    val ScreenVerticalPadding = 16.dp
    val SectionSpacing = 16.dp
    val ItemSpacing = 12.dp
    val CompactSpacing = 8.dp

    // WCAG 2.2 AA & Android minimum interactive target
    val MinTouchTarget = 48.dp
    val PrimaryButtonHeight = 52.dp
    val TopBarHeight = 64.dp
    val TopBarPillHeight = 48.dp

    // Consistent corner radii
    val CardCornerRadius = 14.dp
    val ButtonCornerRadius = 12.dp
    val PillCornerRadius = 24.dp
    val InputCornerRadius = 10.dp
    val TileCornerRadius = 8.dp

    // Borders (flat, lightweight for budget GPUs — zero expensive blur/shadow layers)
    val StandardBorderWidth = 1.dp
    val HighContrastBorderWidth = 2.dp
}
