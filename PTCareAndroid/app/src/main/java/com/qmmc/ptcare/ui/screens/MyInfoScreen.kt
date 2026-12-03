package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qmmc.ptcare.model.PatientProfile
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.components.PtCareTopBarPill
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

@Composable
fun MyInfoScreen(
    patient: PatientProfile,
    onBackClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    var showDiagnosisDialog by rememberSaveable { mutableStateOf(false) }
    var showRecommendationDialog by rememberSaveable { mutableStateOf(false) }
    var showContactDialog by rememberSaveable { mutableStateOf(false) }
    var enlargedAvatarLabel by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "My Info",
            trailingActionLabel = "Back",
            onTrailingActionClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(PtCareDimens.SectionSpacing)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.surfaceTile)
                    .padding(vertical = 24.dp, horizontal = PtCareDimens.ScreenHorizontalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(132.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, colors.borderStrong, CircleShape)
                        .clickable { enlargedAvatarLabel = patient.fullName },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Patient profile avatar, tap to enlarge",
                        tint = colors.textPrimary,
                        modifier = Modifier.size(84.dp)
                    )
                }

                Text(
                    text = patient.fullName,
                    style = MaterialTheme.typography.headlineSmall,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = patient.patientId,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textSecondary
                )
            }

            Surface(
                shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
                color = colors.surfaceTile,
                border = BorderStroke(
                    width = if (colors.isHighContrast) 2.dp else 1.dp,
                    color = colors.border
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PtCareDimens.ScreenHorizontalPadding)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Attending Physical Therapist",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.textSecondary
                            )
                            Text(
                                text = patient.attendingTherapist,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(Color.White)
                                .border(1.5.dp, colors.borderStrong, CircleShape)
                                .clickable { enlargedAvatarLabel = patient.attendingTherapist },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "Therapist profile avatar, tap to enlarge",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PT Diagnosis",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        PtCareActionButton(
                            text = "View Diagnosis",
                            onClick = { showDiagnosisDialog = true },
                            containerColor = colors.darkAction,
                            contentColor = colors.onDarkAction
                        )
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PT Recommendation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        PtCareActionButton(
                            text = "View Advice",
                            onClick = { showRecommendationDialog = true },
                            containerColor = colors.darkAction,
                            contentColor = colors.onDarkAction
                        )
                    }

                    HorizontalDivider(color = colors.divider)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Contact Information",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        PtCareActionButton(
                            text = "View Contact",
                            onClick = { showContactDialog = true },
                            containerColor = colors.syncBlue,
                            contentColor = colors.onSyncBlue,
                            leadingIcon = Icons.Outlined.Phone
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDiagnosisDialog) {
        Dialog(
            onDismissRequest = { showDiagnosisDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PtCareDimens.ScreenHorizontalPadding, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PT Diagnosis",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        PtCareTopBarPill(text = "Close", onClick = { showDiagnosisDialog = false })
                    }
                    HorizontalDivider(color = colors.divider)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Official Diagnosis",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        Text(
                            text = patient.diagnosisTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = patient.diagnosisNotes,
                            style = MaterialTheme.typography.titleLarge,
                            lineHeight = 32.sp,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }

    if (showRecommendationDialog) {
        Dialog(
            onDismissRequest = { showRecommendationDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = colors.background) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = PtCareDimens.ScreenHorizontalPadding, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "PT Recommendation",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        PtCareTopBarPill(text = "Close", onClick = { showRecommendationDialog = false })
                    }
                    HorizontalDivider(color = colors.divider)
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Text(
                            text = "Advice from ${patient.attendingTherapist}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                        Text(
                            text = patient.ptRecommendation,
                            style = MaterialTheme.typography.titleLarge,
                            lineHeight = 32.sp,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }

    if (showContactDialog) {
        Dialog(
            onDismissRequest = { showContactDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = colors.surface,
                border = BorderStroke(2.dp, colors.borderStrong),
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Hospital Contact Information",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = patient.hospitalDepartment,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Phone: ${patient.contactPhone}",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "Clinic Hours: ${patient.contactHours}",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    PtCareActionButton(
                        text = "Close",
                        onClick = { showContactDialog = false },
                        containerColor = colors.darkAction,
                        contentColor = colors.onDarkAction,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }

    if (enlargedAvatarLabel != null) {
        Dialog(
            onDismissRequest = { enlargedAvatarLabel = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .clickable { enlargedAvatarLabel = null },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(280.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .border(4.dp, colors.borderStrong, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Enlarged profile picture for $enlargedAvatarLabel",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(180.dp)
                        )
                    }
                    Text(
                        text = enlargedAvatarLabel!!,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                    PtCareTopBarPill(text = "Close", onClick = { enlargedAvatarLabel = null })
                }
            }
        }
    }
}
