package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

/**
 * Camera Alignment Screen (Pages 6 Landscape & 16 Portrait).
 * Adapts automatically to both orientations (WCAG 2.2 SC 1.3.4).
 * Fixes low-contrast Cancel button and instruction pill from raw mockup.
 */
@Composable
fun AlignmentScreen(
    exerciseName: String,
    onAlignedStart: () -> Unit,
    onCancel: () -> Unit
) {
    val colors = PtCareTheme.colors
    val viewfinderBg = Color(0xFF3A3B3E)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(viewfinderBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Crosshair guidelines (lightweight Canvas draw — minimal GPU cost)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 3.dp.toPx()
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = strokePx
            )
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(size.width / 2f, 0f),
                end = Offset(size.width / 2f, size.height),
                strokeWidth = strokePx
            )
        }

        // Top-right accessible Cancel button (WCAG 2.2 AA: 6.78:1 contrast)
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        ) {
            PtCareActionButton(
                text = "Cancel",
                onClick = onCancel,
                containerColor = colors.dangerRed,
                contentColor = colors.onDangerRed
            )
        }

        // Center camera indicator + interactive alignment dot
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = null,
                tint = Color(0xFFE2E8F0),
                modifier = Modifier.size(44.dp)
            )

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .clickable(onClick = onAlignedStart)
                    .semantics {
                        role = Role.Button
                        contentDescription = "Center alignment dot for $exerciseName. Double tap to confirm alignment and start exercise."
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(colors.primaryGreen)
                )
            }
        }

        // Bottom WCAG AA high-contrast instruction pill (replaces unreadable white-on-light-gray)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
                color = Color(0xFF111827),
                border = BorderStroke(2.dp, Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "ALIGN THE DOT AT THE CENTER OF THE SCREEN TO START EXERCISE",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }

            // Explicit accessible trigger for frontend testing & switch-access users (WCAG 2.1.1)
            PtCareActionButton(
                text = "Confirm Alignment & Start",
                onClick = onAlignedStart,
                containerColor = colors.primaryGreen,
                contentColor = colors.onPrimaryGreen,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
