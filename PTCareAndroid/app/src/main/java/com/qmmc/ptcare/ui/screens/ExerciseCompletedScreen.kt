package com.qmmc.ptcare.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.model.SessionSummary
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

/**
 * Exercise Completed Summary Screen.
 * Supports BOTH Landscape (Page 9) and Portrait (Page 18) layouts.
 */
@Composable
fun ExerciseCompletedScreen(
    summary: SessionSummary,
    onProceedNextSet: () -> Unit,
    onReturnToPlan: () -> Unit,
    onFeelPain: () -> Unit
) {
    val colors = PtCareTheme.colors
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val hasMoreSets = summary.setsCompleted < summary.totalSets

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(PtCareDimens.ScreenHorizontalPadding),
        verticalArrangement = Arrangement.spacedBy(PtCareDimens.SectionSpacing)
    ) {
        Text(
            text = "Exercise Completed!",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )

        // Summary Card (Pages 9 & 18)
        Surface(
            shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
            color = colors.surfaceTile,
            border = BorderStroke(
                width = if (colors.isHighContrast) 2.dp else 1.dp,
                color = colors.border
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SummaryRow("Sets Completed", "${summary.setsCompleted}/${summary.totalSets}")
                HorizontalDivider(color = colors.divider)
                SummaryRow("Total Reps", "${summary.repsCompleted}/${summary.totalReps}")
                HorizontalDivider(color = colors.divider)
                SummaryRow("Duration", summary.formattedDuration)
                HorizontalDivider(color = colors.divider)
            }
        }

        if (isLandscape) {
            // Landscape button arrangement (Page 9)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (hasMoreSets) {
                    PtCareActionButton(
                        text = "Proceed to Next Set",
                        onClick = onProceedNextSet,
                        containerColor = colors.primaryGreen,
                        contentColor = colors.onPrimaryGreen,
                        modifier = Modifier
                            .weight(0.4f)
                            .heightIn(min = 116.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(0.6f),
                    verticalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
                ) {
                    PtCareActionButton(
                        text = "Return to Exercise Plan",
                        onClick = onReturnToPlan,
                        containerColor = colors.darkAction,
                        contentColor = colors.onDarkAction,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PtCareActionButton(
                        text = "I feel pain",
                        onClick = onFeelPain,
                        containerColor = colors.painOrange,
                        contentColor = colors.onPainOrange,
                        leadingIcon = Icons.Outlined.WarningAmber,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        } else {
            // Portrait button arrangement (Page 18)
            PtCareActionButton(
                text = "I feel pain",
                onClick = onFeelPain,
                containerColor = colors.painOrange,
                contentColor = colors.onPainOrange,
                leadingIcon = Icons.Outlined.WarningAmber,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
            ) {
                if (hasMoreSets) {
                    PtCareActionButton(
                        text = "Proceed to\nNext Set",
                        onClick = onProceedNextSet,
                        containerColor = colors.primaryGreen,
                        contentColor = colors.onPrimaryGreen,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 84.dp)
                    )
                }
                PtCareActionButton(
                    text = "Return to\nExercise Plan",
                    onClick = onReturnToPlan,
                    containerColor = colors.darkAction,
                    contentColor = colors.onDarkAction,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 84.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String
) {
    val colors = PtCareTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Normal,
            color = colors.textPrimary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )
    }
}
