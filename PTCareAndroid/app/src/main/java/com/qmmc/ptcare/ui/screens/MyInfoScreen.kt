package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.model.PatientProfile
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

/**
 * My Info Screen (Page 21 + Contact Information from Page 22).
 */
@Composable
fun MyInfoScreen(
    patient: PatientProfile,
    onBackClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    var showDiagnosisDialog by rememberSaveable { mutableStateOf(false) }
    var showContactDialog by rememberSaveable { mutableStateOf(false) }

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
            // Profile Header Banner (Page 21)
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
                        .border(2.dp, colors.borderStrong, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Person,
                        contentDescription = "Patient profile avatar",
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

            // Clinical Info Card (Page 21)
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
                                .border(1.5.dp, colors.borderStrong, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = null,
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

                    // Contact Information tile (from Page 22)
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
        AlertDialog(
            onDismissRequest = { showDiagnosisDialog = false },
            title = { Text("PT Diagnosis") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = patient.diagnosisTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = patient.diagnosisNotes)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showDiagnosisDialog = false },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Close")
                }
            }
        )
    }

    if (showContactDialog) {
        AlertDialog(
            onDismissRequest = { showContactDialog = false },
            title = { Text("Hospital Contact Information") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = patient.hospitalDepartment,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Phone: ${patient.contactPhone}")
                    Text("Clinic Hours: ${patient.contactHours}")
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showContactDialog = false },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Close")
                }
            }
        )
    }
}
