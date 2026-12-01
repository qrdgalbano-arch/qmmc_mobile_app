package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qmmc.ptcare.model.AccessibilitySettings
import com.qmmc.ptcare.model.TextSizeScale
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

/**
 * Settings Screen (Page 25).
 * Live-updates app-wide Text Size and High Contrast WCAG AAA mode.
 */
@Composable
fun SettingsScreen(
    settings: AccessibilitySettings,
    onSelectTextSize: (TextSizeScale) -> Unit,
    onToggleHighContrast: (Boolean) -> Unit,
    onToggleReminders: (Boolean) -> Unit,
    onBackClick: () -> Unit
) {
    val colors = PtCareTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "Settings",
            trailingActionLabel = "Back",
            onTrailingActionClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(PtCareDimens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Text Size Section (Page 25: 3 pill buttons A / A / A)
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Text Size",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "Current: ${settings.textSizeScale.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val sampleSizes = listOf(16.sp, 22.sp, 28.sp)
                    TextSizeScale.entries.forEachIndexed { idx, scale ->
                        val isSelected = settings.textSizeScale == scale
                        Surface(
                            onClick = { onSelectTextSize(scale) },
                            shape = RoundedCornerShape(PtCareDimens.PillCornerRadius),
                            color = if (isSelected) colors.darkAction else colors.surfacePill,
                            border = BorderStroke(
                                width = if (isSelected || colors.isHighContrast) 2.dp else 1.dp,
                                color = if (isSelected) colors.borderStrong else colors.border
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 56.dp)
                                .semantics {
                                    role = Role.RadioButton
                                    selected = isSelected
                                    contentDescription = "Text size ${scale.label}"
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "A",
                                    fontSize = sampleSizes[idx],
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) colors.onDarkAction else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = colors.border.copy(alpha = 0.4f))

            // High Contrast Toggle (Page 25)
            SettingsToggleRow(
                title = "High Contrast",
                subtitle = "Increases contrast to WCAG AAA (7:1+) with strong outlines.",
                checked = settings.highContrast,
                onCheckedChange = onToggleHighContrast
            )

            HorizontalDivider(color = colors.border.copy(alpha = 0.4f))

            // Reminders Toggle (Page 25)
            SettingsToggleRow(
                title = "Reminders",
                subtitle = "Receive exercise schedule reminders on Mon, Wed, and Fri.",
                checked = settings.remindersEnabled,
                onCheckedChange = onToggleReminders
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = PtCareTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = PtCareDimens.MinTouchTarget),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = colors.toggleActiveGreen,
                uncheckedThumbColor = colors.textPrimary,
                uncheckedTrackColor = colors.surfacePill,
                uncheckedBorderColor = colors.borderStrong
            ),
            modifier = Modifier.semantics {
                contentDescription = title
            }
        )
    }
}
