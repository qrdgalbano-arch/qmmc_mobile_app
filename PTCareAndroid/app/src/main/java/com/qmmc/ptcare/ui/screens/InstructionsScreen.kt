package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.OndemandVideo
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.model.ExerciseItem
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.components.PtCareTopBarPill
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

@Composable
fun InstructionsScreen(
    exercise: ExerciseItem,
    onHomeClick: () -> Unit,
    onBackClick: () -> Unit,
    onStartSession: () -> Unit
) {
    val colors = PtCareTheme.colors
    var showStepInstructions by rememberSaveable { mutableStateOf(false) }
    var showDemoModal by rememberSaveable { mutableStateOf(false) }
    var demoStepIndex by rememberSaveable { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "Instructions",
            showHomeButton = true,
            onHomeClick = onHomeClick,
            trailingActionLabel = "Back",
            onTrailingActionClick = {
                when {
                    showDemoModal -> showDemoModal = false
                    showStepInstructions -> showStepInstructions = false
                    else -> onBackClick()
                }
            }
        )

        if (showDemoModal) {
            // Full-screen Exercise Demo view (Pages 5 & 15)
            val currentStep = exercise.steps.getOrElse(demoStepIndex) { exercise.steps.first() }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.surfaceHero)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(modifier = Modifier.height(24.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = currentStep.imageRes),
                            contentDescription = "${exercise.name} demo: Step ${currentStep.stepNumber}, ${currentStep.title}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                        Text(
                            text = "Step ${currentStep.stepNumber} of ${exercise.steps.size}: ${currentStep.title}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = currentStep.instruction,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary
                        )
                    }
                }

                // Step switcher + Close Demo button (Page 5)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(PtCareDimens.ScreenHorizontalPadding, 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (exercise.steps.size > 1) {
                        PtCareTopBarPill(
                            text = "Next Step (${(demoStepIndex + 1) % exercise.steps.size + 1}/${exercise.steps.size})",
                            onClick = { demoStepIndex = (demoStepIndex + 1) % exercise.steps.size }
                        )
                    } else {
                        Spacer(modifier = Modifier.size(1.dp))
                    }

                    PtCareTopBarPill(
                        text = "Close Demo",
                        onClick = { showDemoModal = false }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                // Charcoal Hero Banner (Pages 3 & 4)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(colors.surfaceHero)
                        .padding(vertical = 20.dp, horizontal = PtCareDimens.ScreenHorizontalPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 190.dp, height = 140.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = exercise.thumbnailRes),
                            contentDescription = "${exercise.name} illustration",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        Icon(
                            imageVector = Icons.Outlined.OndemandVideo,
                            contentDescription = null,
                            tint = colors.textSecondary.copy(alpha = 0.65f),
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textOnDark,
                        modifier = Modifier.semantics { heading() }
                    )
                }

                // Middle Content: Overview (Page 3) or Step-by-Step Instructions (Page 4)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(PtCareDimens.ScreenHorizontalPadding),
                    verticalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
                ) {
                    if (!showStepInstructions) {
                        // Prescription Card (Page 3)
                        InfoSummaryCard(
                            label = "PRESCRIPTION",
                            value = "${exercise.sets} Sets × ${exercise.repsPerSet} Reps"
                        )
                        // Frequency Card (consistent with Mon/Wed/Fri schedule)
                        InfoSummaryCard(
                            label = "FREQUENCY",
                            value = exercise.scheduleText
                        )
                    } else {
                        // Scrollable Step-by-Step Instructions Card (Page 4)
                        Surface(
                            shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
                            color = colors.surfaceCardLocked,
                            border = BorderStroke(
                                width = if (colors.isHighContrast) 2.dp else 1.dp,
                                color = colors.border
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "INSTRUCTIONS",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textSecondary,
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .semantics { heading() }
                                )

                                exercise.steps.forEachIndexed { idx, step ->
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color.White)
                                                .padding(8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Image(
                                                painter = painterResource(id = step.imageRes),
                                                contentDescription = "Step ${step.stepNumber}: ${step.title}",
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(120.dp)
                                            )
                                        }
                                        Text(
                                            text = "${step.stepNumber}. ${step.instruction}",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary
                                        )
                                    }
                                    if (idx < exercise.steps.lastIndex) {
                                        HorizontalDivider(color = colors.border.copy(alpha = 0.4f))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Bottom Action Buttons (consistent 52dp height)
                    if (!showStepInstructions) {
                        PtCareActionButton(
                            text = "View Exercise Demo",
                            onClick = {
                                demoStepIndex = 0
                                showDemoModal = true
                            },
                            containerColor = colors.darkAction,
                            contentColor = colors.onDarkAction,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    PtCareActionButton(
                        text = if (showStepInstructions) "Back to Prescription" else "Instructions",
                        onClick = { showStepInstructions = !showStepInstructions },
                        containerColor = if (showStepInstructions) colors.lockedBadgeBg else colors.darkAction,
                        contentColor = colors.onDarkAction,
                        modifier = Modifier.fillMaxWidth()
                    )

                    PtCareActionButton(
                        text = "Start Session",
                        onClick = onStartSession,
                        containerColor = colors.primaryGreen,
                        contentColor = colors.onPrimaryGreen,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun InfoSummaryCard(
    label: String,
    value: String
) {
    val colors = PtCareTheme.colors
    Surface(
        shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
        color = colors.surfaceCardLocked,
        border = BorderStroke(
            width = if (colors.isHighContrast) 2.dp else 1.dp,
            color = colors.border.copy(alpha = if (colors.isHighContrast) 1f else 0.45f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary
            )
        }
    }
}
