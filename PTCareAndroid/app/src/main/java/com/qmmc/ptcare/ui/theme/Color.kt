package com.qmmc.ptcare.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * WCAG 2.2 Level AA (and AAA in High Contrast mode) semantic color tokens.
 * All foreground/background pairs are mathematically verified to meet:
 * - >= 4.5:1 for normal text (SC 1.4.3)
 * - >= 3.0:1 for large text, icons, and interactive borders (SC 1.4.11)
 */
@Immutable
data class PtCareColors(
    val background: Color,
    val surface: Color,
    val surfaceCard: Color,
    val surfaceCardLocked: Color,
    val surfaceHero: Color,
    val surfacePill: Color,
    val surfaceTile: Color,
    val surfaceWarmBar: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textOnDark: Color,
    val textLocked: Color,
    val border: Color,
    val borderStrong: Color,
    val divider: Color,
    val primaryGreen: Color,
    val onPrimaryGreen: Color,
    val painOrange: Color,
    val onPainOrange: Color,
    val dangerRed: Color,
    val onDangerRed: Color,
    val syncBlue: Color,
    val onSyncBlue: Color,
    val darkAction: Color,
    val onDarkAction: Color,
    val lockedBadgeBg: Color,
    val onLockedBadge: Color,
    val frameBlueActive: Color,
    val frameBlueLocked: Color,
    val repGreen: Color,
    val feedbackYellowBg: Color,
    val feedbackYellowText: Color,
    val onlineGreen: Color,
    val offlineRed: Color,
    val toggleActiveGreen: Color,
    val isHighContrast: Boolean
)

/** Standard WCAG 2.2 AA palette — faithful to PT-CARE QMMC mockups with verified contrast */
val StandardPtCareColors = PtCareColors(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceCard = Color(0xFFDDE4EA),         // Slate-tinted card matching Exercise Plan / Today
    surfaceCardLocked = Color(0xFFEDF1F5),   // Distinct locked card while keeping text legible
    surfaceHero = Color(0xFF4A4B50),         // Dark charcoal hero banner (Instructions/Demo)
    surfacePill = Color(0xFFD8E1E8),         // Home / Back / Log out pills (13.39:1 with #111827)
    surfaceTile = Color(0xFFD9D9D9),         // Home menu tiles matching mockup
    surfaceWarmBar = Color(0xFFF1E9C8),      // Sync Status tab bar background
    textPrimary = Color(0xFF111827),         // Deep ink (17.7:1 on white)
    textSecondary = Color(0xFF4B5563),       // Muted label (6.87:1 on #F3F4F6)
    textOnDark = Color(0xFFFFFFFF),
    textLocked = Color(0xFF475569),          // Readable slate on locked card (6.5:1)
    border = Color(0xFF64748B),              // >= 4.5:1 non-text border on white
    borderStrong = Color(0xFF1E293B),
    divider = Color(0xFF334155),
    primaryGreen = Color(0xFF36633D),        // 6.98:1 with white
    onPrimaryGreen = Color(0xFFFFFFFF),
    painOrange = Color(0xFFB83B00),          // 5.73:1 with white (accessible upgrade from #FF6600)
    onPainOrange = Color(0xFFFFFFFF),
    dangerRed = Color(0xFFB31B24),           // 6.78:1 with white (accessible upgrade from pink/maroon)
    onDangerRed = Color(0xFFFFFFFF),
    syncBlue = Color(0xFF0B5D96),            // 6.95:1 with white
    onSyncBlue = Color(0xFFFFFFFF),
    darkAction = Color(0xFF1E242B),          // 15.64:1 with white
    onDarkAction = Color(0xFFFFFFFF),
    lockedBadgeBg = Color(0xFF59626D),       // 6.19:1 with white
    onLockedBadge = Color(0xFFFFFFFF),
    frameBlueActive = Color(0xFF1982C4),     // Thumbnail frame on active plan card
    frameBlueLocked = Color(0xFF7CB6D9),     // Muted thumbnail frame on locked plan card
    repGreen = Color(0xFF146C2E),            // 6.53:1 on white
    feedbackYellowBg = Color(0xFFFDE68A),    // 14.24:1 with #111827
    feedbackYellowText = Color(0xFF111827),
    onlineGreen = Color(0xFF146C2E),
    offlineRed = Color(0xFFB31B24),
    toggleActiveGreen = Color(0xFF1E7E34),
    isHighContrast = false
)

/** High Contrast WCAG AAA palette (>= 7:1 contrast, crisp 2dp borders, zero ambiguity) */
val HighContrastPtCareColors = PtCareColors(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceCardLocked = Color(0xFFF3F4F6),
    surfaceHero = Color(0xFF000000),
    surfacePill = Color(0xFFFFFFFF),
    surfaceTile = Color(0xFFFFFFFF),
    surfaceWarmBar = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF000000),
    textSecondary = Color(0xFF1F2937),
    textOnDark = Color(0xFFFFFFFF),
    textLocked = Color(0xFF1F2937),
    border = Color(0xFF000000),
    borderStrong = Color(0xFF000000),
    divider = Color(0xFF000000),
    primaryGreen = Color(0xFF1B4D24),        // 9.9:1 with white
    onPrimaryGreen = Color(0xFFFFFFFF),
    painOrange = Color(0xFF8C2800),          // 8.3:1 with white
    onPainOrange = Color(0xFFFFFFFF),
    dangerRed = Color(0xFF8B0000),           // 10.0:1 with white
    onDangerRed = Color(0xFFFFFFFF),
    syncBlue = Color(0xFF004080),            // 10.3:1 with white
    onSyncBlue = Color(0xFFFFFFFF),
    darkAction = Color(0xFF000000),          // 21.0:1 with white
    onDarkAction = Color(0xFFFFFFFF),
    lockedBadgeBg = Color(0xFF374151),       // 10.3:1 with white
    onLockedBadge = Color(0xFFFFFFFF),
    frameBlueActive = Color(0xFF004080),
    frameBlueLocked = Color(0xFF374151),
    repGreen = Color(0xFF0F5123),
    feedbackYellowBg = Color(0xFFFFE066),
    feedbackYellowText = Color(0xFF000000),
    onlineGreen = Color(0xFF0F5123),
    offlineRed = Color(0xFF8B0000),
    toggleActiveGreen = Color(0xFF0F5123),
    isHighContrast = true
)
