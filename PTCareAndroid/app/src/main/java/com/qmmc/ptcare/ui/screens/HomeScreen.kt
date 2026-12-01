package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

@Composable
fun HomeScreen(
    patientGreetingName: String,
    isOnline: Boolean,
    onToggleOnline: () -> Unit,
    onLogout: () -> Unit,
    onExercisePlanClick: () -> Unit,
    onMyInfoClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onSyncClick: () -> Unit,
    onInjuryReportClick: () -> Unit,
    onAboutAppClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    var showLogoutConfirm by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "Home",
            leadingIcon = Icons.Outlined.Home,
            connectivityOnline = isOnline,
            onConnectivityClick = onToggleOnline,
            trailingActionLabel = "Log out",
            onTrailingActionClick = { showLogoutConfirm = true }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(PtCareDimens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
        ) {
            // Greeting line matching Page 24 ("Good day, Demo Patient!")
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("Good day, ")
                    }
                    append("$patientGreetingName!")
                },
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            // 2x3 Uniform Dashboard Grid (consistent geometry & WCAG 2.2 AA contrast)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
            ) {
                HomeMenuTile(
                    label = "EXERCISE PLAN",
                    icon = Icons.Outlined.MenuBook,
                    containerColor = colors.surfaceTile,
                    contentColor = colors.textPrimary,
                    onClick = onExercisePlanClick,
                    modifier = Modifier.weight(1f)
                )
                HomeMenuTile(
                    label = "MY INFO",
                    icon = Icons.Outlined.PersonOutline,
                    containerColor = colors.surfaceTile,
                    contentColor = colors.textPrimary,
                    onClick = onMyInfoClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
            ) {
                HomeMenuTile(
                    label = "SETTINGS",
                    icon = Icons.Outlined.Settings,
                    containerColor = colors.surfaceTile,
                    contentColor = colors.textPrimary,
                    onClick = onSettingsClick,
                    modifier = Modifier.weight(1f)
                )
                HomeMenuTile(
                    label = "SYNC",
                    icon = Icons.Outlined.CheckCircle,
                    containerColor = colors.surfaceTile,
                    contentColor = colors.textPrimary,
                    onClick = onSyncClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
            ) {
                HomeMenuTile(
                    label = "INJURY REPORT",
                    icon = Icons.Outlined.WarningAmber,
                    containerColor = colors.painOrange,
                    contentColor = colors.onPainOrange,
                    onClick = onInjuryReportClick,
                    modifier = Modifier.weight(1f)
                )
                HomeMenuTile(
                    label = "ABOUT APP",
                    icon = Icons.Outlined.Info,
                    containerColor = colors.surfaceTile,
                    contentColor = colors.textPrimary,
                    onClick = onAboutAppClick,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Log out") },
            text = { Text("Are you sure you want to log out of PT-CARE?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Log out", color = colors.dangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirm = false },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun HomeMenuTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PtCareTheme.colors
    val border = if (colors.isHighContrast) {
        BorderStroke(PtCareDimens.HighContrastBorderWidth, colors.borderStrong)
    } else {
        BorderStroke(1.dp, colors.border.copy(alpha = 0.25f))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(PtCareDimens.TileCornerRadius),
        color = containerColor,
        border = border,
        modifier = modifier
            .aspectRatio(0.95f)
            .semantics {
                role = Role.Button
                contentDescription = label
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                textAlign = TextAlign.Center
            )

            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(64.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
