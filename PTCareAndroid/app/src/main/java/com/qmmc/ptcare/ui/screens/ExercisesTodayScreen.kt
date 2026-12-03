package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.model.DayPlan
import com.qmmc.ptcare.model.ExerciseItem
import com.qmmc.ptcare.ui.components.LoopingExerciseVideoThumbnail
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

@Composable
fun ExercisesTodayScreen(
    dayPlan: DayPlan,
    onHomeClick: () -> Unit,
    onBackClick: () -> Unit,
    onStartExercise: (String) -> Unit
) {
    val colors = PtCareTheme.colors

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "Exercises Today",
            leadingIcon = Icons.Outlined.MenuBook,
            showHomeButton = true,
            onHomeClick = onHomeClick,
            trailingActionLabel = "Back",
            onTrailingActionClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(PtCareDimens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(PtCareDimens.SectionSpacing)
        ) {
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${dayPlan.dayLabel} Â· ${dayPlan.dateLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Knee Osteoarthritis Routine",
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.semantics { heading() }
                    )
                }
            }

            itemsIndexed(dayPlan.exercises, key = { _, ex -> ex.id }) { index, exercise ->
                val isUnlocked = index == 0 || dayPlan.exercises[index - 1].isCompleted
                ExerciseTodayCard(
                    exercise = exercise,
                    isUnlocked = isUnlocked,
                    previousExerciseNumber = index,
                    onStartClick = { onStartExercise(exercise.id) }
                )
            }
        }
    }
}

@Composable
private fun ExerciseTodayCard(
    exercise: ExerciseItem,
    isUnlocked: Boolean,
    previousExerciseNumber: Int,
    onStartClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    val cardBg = if (isUnlocked) colors.surfaceCard else colors.surfaceCardLocked
    val textColor = if (isUnlocked) colors.textPrimary else colors.textLocked
    val borderWidth = if (colors.isHighContrast) PtCareDimens.HighContrastBorderWidth else 1.dp

    Surface(
        shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
        color = cardBg,
        border = BorderStroke(borderWidth, colors.border.copy(alpha = if (colors.isHighContrast) 1f else 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                stateDescription = when {
                    exercise.isCompleted -> "Completed"
                    isUnlocked -> "Unlocked and ready to start"
                    else -> "Locked. Complete Exercise $previousExerciseNumber first."
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Exercise #${exercise.orderNumber}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = textColor
                )
                if (exercise.isCompleted) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            tint = colors.primaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Completed",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.primaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(
                text = exercise.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = textColor
            )

            LabeledDetailRow("Repetitions:", "${exercise.repsPerSet} (${exercise.sets} sets)", textColor)
            LabeledDetailRow("Time Limit:", "${exercise.timeLimitMinutes} minutes", textColor)
            LabeledDetailRow("Schedule:", exercise.scheduleText, textColor)

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                if (isUnlocked) {
                    PtCareActionButton(
                        text = if (exercise.isCompleted) "Restart" else "Start",
                        onClick = onStartClick,
                        containerColor = colors.primaryGreen,
                        contentColor = colors.onPrimaryGreen,
                        cornerRadiusDp = 24,
                        modifier = Modifier.fillMaxWidth(0.55f)
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .heightIn(min = PtCareDimens.MinTouchTarget)
                            .clip(RoundedCornerShape(PtCareDimens.PillCornerRadius))
                            .background(colors.lockedBadgeBg)
                            .then(
                                if (colors.isHighContrast) {
                                    Modifier.border(
                                        2.dp,
                                        colors.borderStrong,
                                        RoundedCornerShape(PtCareDimens.PillCornerRadius)
                                    )
                                } else Modifier
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = colors.onLockedBadge,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Complete Exercise $previousExerciseNumber first",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.onLockedBadge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LabeledDetailRow(
    label: String,
    value: String,
    textColor: androidx.compose.ui.graphics.Color
) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append("$label ")
            }
            append(value)
        },
        style = MaterialTheme.typography.bodyLarge,
        color = textColor
    )
}

