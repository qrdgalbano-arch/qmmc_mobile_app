package com.qmmc.ptcare.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.qmmc.ptcare.model.SyncRecord
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.components.PtCareTopBar
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme

/**
 * Sync Status Screen (Pages 27 Pending & 28 Synced).
 */
@Composable
fun SyncStatusScreen(
    lastSyncedLabel: String,
    syncRecords: List<SyncRecord>,
    onSyncRecord: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Pending, 1 = Synced

    val pendingList = syncRecords.filter { !it.isSynced }
    val syncedList = syncRecords.filter { it.isSynced }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .navigationBarsPadding()
    ) {
        PtCareTopBar(
            title = "Sync Status",
            leadingIcon = Icons.Outlined.CheckCircle,
            trailingActionLabel = "Back",
            onTrailingActionClick = onBackClick
        )

        // Last synced timestamp (Pages 27 & 28)
        Text(
            text = "Last synced: $lastSyncedLabel",
            style = MaterialTheme.typography.bodyLarge,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp)
        )

        // Warm segmented tab strip (Pages 27 & 28)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surfaceWarmBar)
                .padding(horizontal = PtCareDimens.ScreenHorizontalPadding, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SyncTabButton(
                label = "Pending (${pendingList.size})",
                isSelected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                modifier = Modifier.weight(1f)
            )
            SyncTabButton(
                label = "Synced (${syncedList.size})",
                isSelected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                modifier = Modifier.weight(1f)
            )
        }

        if (selectedTab == 0) {
            // Pending Tab (Page 27)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(PtCareDimens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
            ) {
                if (pendingList.isEmpty()) {
                    item {
                        Text(
                            text = "All exercise sessions are synced.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp)
                        )
                    }
                } else {
                    items(pendingList, key = { it.id }) { record ->
                        PendingSyncCard(
                            record = record,
                            onSyncClick = { onSyncRecord(record.id) }
                        )
                    }
                }
            }
        } else {
            // Synced Tab (Page 28: unified bordered table-style list)
            Surface(
                shape = RoundedCornerShape(PtCareDimens.ButtonCornerRadius),
                color = colors.surface,
                border = BorderStroke(
                    width = if (colors.isHighContrast) 2.dp else 1.5.dp,
                    color = colors.borderStrong
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(PtCareDimens.ScreenHorizontalPadding)
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(syncedList, key = { it.id }) { record ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.exerciseName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = "${record.sets} sets · ${record.reps} reps · ${record.durationFormatted} mins",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textSecondary
                                )
                            }
                            Text(
                                text = record.syncedTimestamp.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary
                            )
                        }
                        HorizontalDivider(color = colors.border.copy(alpha = 0.6f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SyncTabButton(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PtCareTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(PtCareDimens.InputCornerRadius),
        color = if (isSelected) colors.surfacePill else Color.Transparent,
        border = BorderStroke(
            width = if (isSelected || colors.isHighContrast) 2.dp else 1.dp,
            color = if (isSelected) colors.borderStrong else colors.border.copy(alpha = 0.5f)
        ),
        modifier = modifier
            .heightIn(min = PtCareDimens.MinTouchTarget)
            .semantics {
                role = Role.Tab
                selected = isSelected
            }
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = colors.textPrimary
            )
        }
    }
}

@Composable
private fun PendingSyncCard(
    record: SyncRecord,
    onSyncClick: () -> Unit
) {
    val colors = PtCareTheme.colors
    Surface(
        shape = RoundedCornerShape(PtCareDimens.InputCornerRadius),
        color = colors.surface,
        border = BorderStroke(
            width = if (colors.isHighContrast) 2.dp else 1.5.dp,
            color = colors.borderStrong
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = record.exerciseName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
                Text(
                    text = "${record.sets} sets · ${record.reps} reps · ${record.durationFormatted} mins",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }

            if (record.progressPercent != null) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { record.progressPercent / 100f },
                        color = colors.primaryGreen,
                        trackColor = colors.surfaceCard,
                        strokeWidth = 5.dp,
                        modifier = Modifier.size(52.dp)
                    )
                    Text(
                        text = "${record.progressPercent}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary
                    )
                }
            } else {
                PtCareActionButton(
                    text = "Sync",
                    onClick = onSyncClick,
                    containerColor = colors.syncBlue,
                    contentColor = colors.onSyncBlue
                )
            }
        }
    }
}
