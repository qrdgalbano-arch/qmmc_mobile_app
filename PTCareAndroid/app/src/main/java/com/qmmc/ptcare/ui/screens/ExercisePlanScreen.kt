package com.qmmc.ptcare.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.qmmc.ptcare.ui.components.FullScreenVideoDemoDialogStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.qmmc.ptcare.ui.components.FullScreenVideoDemoDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.model.DayPlan
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

@Composable
fun ExercisePlanScreen(
    dayPlans: List<DayPlan>,
    onHomeClick: () -> Unit,
    onBackClick: () -> Unit,
    onSelectDay: (String) -> Unit
) {
    val colors = PtCareTheme.colors
    var demoExerciseName by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "Exercise Plan",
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
            items(dayPlans, key = { it.id }) { plan ->
                DayPlanCard(
                    plan = plan,
                    onViewClick = { onSelectDay(plan.id) },
                    onDemoClick = { demoExerciseName = plan.exercises.first().name }
                )
            }
        }        }
    }

    if (demoExerciseName != null) {
        FullScreenVideoDemoDialog(
            exerciseName = demoExerciseName!!,
            onDismiss = { demoExerciseName = null }
        )
    }
}

@Composable
private fun DayPlanCard(
    plan: DayPlan,
    onViewClick: () -> Unit,
    onDemoClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val cardBg = if (plan.isUnlocked) colors.surfaceCard else colors.surfaceCardLocked
    val textColor = if (plan.isUnlocked) colors.textPrimary else colors.textLocked
    val frameColor = if (plan.isUnlocked) colors.frameBlueActive else colors.frameBlueLocked
    val borderWidth = if (colors.isHighContrast) PtCareDimens.HighContrastBorderWidth else 1.dp

    Surface(
        shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
        color = cardBg,
        border = BorderStroke(borderWidth, colors.border.copy(alpha = if (colors.isHighContrast) 1f else 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                stateDescription = when {
                    plan.isCompleted -> "Completed"
                    plan.isUnlocked -> "Available"
                    else -> "Locked. Finish previous exercise first."
                }
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .then(
                        if (isLandscape) {
                            Modifier
                                .width(240.dp)
                                .height(180.dp)
                        } else {
                            Modifier.size(120.dp)
                        }
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .background(frameColor)
                    .clickable { onDemoClick() }
                    .padding(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    val thumbRes = plan.exercises.first().thumbnailRes
                    Image(
                        painter = painterResource(id = thumbRes),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        alpha = if (plan.isUnlocked) 1f else 0.65f,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                    )
                    Icon(
                        imageVector = Icons.Outlined.OndemandVideo,
                        contentDescription = null,
                        tint = colors.textSecondary.copy(alpha = 0.7f),
                        modifier = Modifier.size(if (isLandscape) 40.dp else 28.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = plan.dayLabel,
                        style = MaterialTheme.typography.titleLarge,
                        color = textColor
                    )
                    if (plan.isCompleted) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = "Day completed",
                            tint = colors.primaryGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Text(
                    text = plan.dateLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary
                )

                Spacer(modifier = Modifier.height(2.dp))

                plan.exercises.forEach { ex ->
                    Text(
                        text = ex.name,
                        style = MaterialTheme.typography.bodyMedium,
                        color = textColor
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                if (plan.isUnlocked) {
                    PtCareActionButton(
                        text = if (plan.isCompleted) "Review" else "View",
                        onClick = onViewClick,
                        containerColor = colors.primaryGreen,
                        contentColor = colors.onPrimaryGreen,
                        cornerRadiusDp = 24,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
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
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lock,
                            contentDescription = null,
                            tint = colors.onLockedBadge,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Finish previous exercise first",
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

