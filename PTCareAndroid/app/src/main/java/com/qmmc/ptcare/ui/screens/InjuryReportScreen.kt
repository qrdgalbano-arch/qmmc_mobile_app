package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.model.BodyArea
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InjuryReportScreen(
    isOnline: Boolean,
    initialPainScore: Int? = null,
    onHomeClick: () -> Unit,
    onBackClick: () -> Unit,
    onSubmitReport: (BodyArea, String, Int?) -> Unit
) {
    val colors = PtCareTheme.colors
    var selectedAreaNames by rememberSaveable { mutableStateOf(listOf(BodyArea.KNEE.name)) }
    var otherBodyArea by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable {
        mutableStateOf(
            if (initialPainScore != null) {
                "Pain level $initialPainScore/10 during exercise. "
            } else ""
        )
    }
    var validationError by rememberSaveable { mutableStateOf<String?>(null) }

    val selectedAreas = selectedAreaNames.mapNotNull { name ->
        BodyArea.entries.find { it.name == name }
    }
    val isOtherSelected = BodyArea.OTHER in selectedAreas

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
            .imePadding()
    ) {
        PtCareTopBar(
            title = "Injury Report",
            leadingIcon = Icons.Outlined.Flag,
            showHomeButton = true,
            onHomeClick = onHomeClick,
            trailingActionLabel = "Back",
            onTrailingActionClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(PtCareDimens.ScreenHorizontalPadding),
            verticalArrangement = Arrangement.spacedBy(PtCareDimens.SectionSpacing)
        ) {
            Text(
                text = "Select body area(s):",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                BodyArea.entries.forEach { area ->
                    val isSelected = area in selectedAreas
                    Surface(
                        onClick = {
                            validationError = null
                            selectedAreaNames = if (isSelected) {
                                selectedAreaNames - area.name
                            } else {
                                selectedAreaNames + area.name
                            }
                        },
                        shape = RoundedCornerShape(PtCareDimens.PillCornerRadius),
                        color = if (isSelected) colors.darkAction else colors.surfacePill,
                        border = BorderStroke(
                            width = if (colors.isHighContrast || isSelected) 2.dp else 1.dp,
                            color = if (isSelected) colors.borderStrong else colors.border
                        ),
                        modifier = Modifier
                            .heightIn(min = PtCareDimens.MinTouchTarget)
                            .semantics {
                                role = Role.Checkbox
                                selected = isSelected
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = colors.onDarkAction,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = area.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colors.onDarkAction else colors.textPrimary
                            )
                        }
                    }
                }
            }

            if (isOtherSelected) {
                Text(
                    text = "Specify other body area (required):",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                OutlinedTextField(
                    value = otherBodyArea,
                    onValueChange = {
                        otherBodyArea = it
                        validationError = null
                    },
                    placeholder = {
                        Text(
                            text = "e.g., Lower back, calf, shoulder",
                            color = colors.textSecondary
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = colors.surfaceCard,
                        unfocusedContainerColor = colors.surfaceCard,
                        focusedBorderColor = colors.borderStrong,
                        unfocusedBorderColor = colors.border,
                        focusedTextColor = colors.textPrimary,
                        unfocusedTextColor = colors.textPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                text = "Describe your issue or report an injury:",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.textPrimary
            )

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    validationError = null
                },
                placeholder = {
                    Text(
                        text = "Sharp pain in my right knee when lifting.",
                        color = colors.textSecondary
                    )
                },
                minLines = 5,
                maxLines = 8,
                shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceCard,
                    unfocusedContainerColor = colors.surfaceCard,
                    focusedBorderColor = colors.borderStrong,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.dangerRed,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            PtCareActionButton(
                text = if (isOnline) "Submit Report" else "Send Later (Offline)",
                onClick = {
                    when {
                        selectedAreas.isEmpty() -> {
                            validationError = "Please select at least one body area."
                        }
                        isOtherSelected && otherBodyArea.isBlank() -> {
                            validationError = "Please specify the other body area."
                        }
                        description.isBlank() -> {
                            validationError = "Please describe your pain or injury before submitting."
                        }
                        else -> {
                            val areaSummary = selectedAreas.joinToString(", ") { area ->
                                if (area == BodyArea.OTHER) "Other (${otherBodyArea.trim()})" else area.label
                            }
                            val finalDescription = if (selectedAreas.size > 1 || isOtherSelected) {
                                "[Body Areas: $areaSummary] ${description.trim()}"
                            } else {
                                description.trim()
                            }
                            onSubmitReport(selectedAreas.first(), finalDescription, initialPainScore)
                            onBackClick()
                        }
                    }
                },
                containerColor = if (isOnline) colors.darkAction else colors.surfaceTile,
                contentColor = if (isOnline) colors.onDarkAction else colors.textPrimary,
                leadingIcon = if (isOnline) Icons.Outlined.Send else Icons.Outlined.CloudOff,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 60.dp)
            )
        }
    }
}
