package com.qmmc.ptcare.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

/**
 * Standardized PT-CARE top bar matching the reference mockups:
 * [Optional Icon] [Screen Title]      [Optional Connectivity] [Optional Home] [Optional Back / Log out]
 * Enforces 48dp minimum touch target on every pill button (WCAG 2.2 SC 2.5.8).
 */
@Composable
fun PtCareTopBar(
    title: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    showHomeButton: Boolean = false,
    onHomeClick: (() -> Unit)? = null,
    trailingActionLabel: String? = "Back",
    onTrailingActionClick: (() -> Unit)? = null,
    connectivityOnline: Boolean? = null,
    onConnectivityClick: (() -> Unit)? = null
) {
    val colors = PtCareTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = PtCareDimens.TopBarHeight)
                .padding(horizontal = PtCareDimens.ScreenHorizontalPadding, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null, // Decorative; title provides accessible heading
                    tint = colors.textPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .semantics { heading() }
            )

            if (connectivityOnline != null && onConnectivityClick != null) {
                ConnectivityBadge(
                    isOnline = connectivityOnline,
                    onClick = onConnectivityClick
                )
            }

            if (showHomeButton && onHomeClick != null) {
                PtCareTopBarPill(
                    text = "Home",
                    onClick = onHomeClick
                )
            }

            if (trailingActionLabel != null && onTrailingActionClick != null) {
                PtCareTopBarPill(
                    text = trailingActionLabel,
                    onClick = onTrailingActionClick
                )
            }
        }

        HorizontalDivider(
            thickness = if (colors.isHighContrast) 2.dp else 1.5.dp,
            color = colors.divider
        )
    }
}

@Composable
fun PtCareTopBarPill(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PtCareTheme.colors
    val borderStroke = if (colors.isHighContrast) {
        BorderStroke(PtCareDimens.HighContrastBorderWidth, colors.borderStrong)
    } else {
        BorderStroke(1.dp, colors.border.copy(alpha = 0.45f))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(PtCareDimens.ButtonCornerRadius),
        color = colors.surfacePill,
        border = borderStroke,
        modifier = modifier
            .heightIn(min = PtCareDimens.TopBarPillHeight)
            .semantics { role = Role.Button }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary,
                maxLines = 1
            )
        }
    }
}

@Composable
fun ConnectivityBadge(
    isOnline: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PtCareTheme.colors
    val statusText = if (isOnline) "Online" else "Offline"
    val tint = if (isOnline) colors.onlineGreen else colors.offlineRed

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(PtCareDimens.ButtonCornerRadius),
        color = Color.Transparent,
        border = if (colors.isHighContrast) BorderStroke(2.dp, tint) else null,
        modifier = modifier
            .size(PtCareDimens.MinTouchTarget)
            .semantics {
                role = Role.Button
                contentDescription = "Connection status: $statusText. Double tap to toggle simulated offline mode."
            }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = if (isOnline) Icons.Outlined.Wifi else Icons.Outlined.WifiOff,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

/**
 * Full-width or weighted primary button with guaranteed 52dp minimum height,
 * WCAG 2.2 AA contrast, optional leading icon, and high-contrast border support.
 */
@Composable
fun PtCareActionButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    cornerRadiusDp: Int = 12
) {
    val colors = PtCareTheme.colors
    val border = if (colors.isHighContrast) {
        BorderStroke(PtCareDimens.HighContrastBorderWidth, colors.borderStrong)
    } else null

    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(cornerRadiusDp.dp),
        border = border,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = colors.lockedBadgeBg,
            disabledContentColor = colors.onLockedBadge
        ),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        modifier = modifier.heightIn(min = PtCareDimens.PrimaryButtonHeight)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}
