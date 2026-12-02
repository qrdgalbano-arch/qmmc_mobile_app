package com.qmmc.ptcare.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FiberManualRecord
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.qmmc.ptcare.model.ExerciseItem
import com.qmmc.ptcare.pose.CameraAngleBubbleLevel
import com.qmmc.ptcare.pose.CameraPosePreview
import com.qmmc.ptcare.pose.SessionVideoRecorder
import com.qmmc.ptcare.ui.components.ExerciseSfxPlayer
import com.qmmc.ptcare.ui.components.PtCareActionButton
import com.qmmc.ptcare.ui.theme.PtCareDimens
import com.qmmc.ptcare.ui.theme.PtCareTheme
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun ActiveSessionScreen(
    exercise: ExerciseItem,
    activeSetNumber: Int,
    onCompleteSet: (repsCompleted: Int, durationSeconds: Int) -> Unit,
    onReportPainAndExit: (painScore: Int) -> Unit,
    onEndSessionEarly: () -> Unit
) {
    val context = LocalContext.current
    val colors = PtCareTheme.colors
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val overlayAlpha = 0.60f

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted -> hasCameraPermission = granted }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val sessionRecorder = remember { SessionVideoRecorder(context) }
    val sfxPlayer = remember { ExerciseSfxPlayer(context) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var isRecording by rememberSaveable { mutableStateOf(false) }
    var isAngleCentered by remember { mutableStateOf(false) }
    var showBubbleLevel by rememberSaveable { mutableStateOf(true) }

    var elapsedSeconds by rememberSaveable { mutableIntStateOf(1) }
    var currentReps by rememberSaveable { mutableIntStateOf(0) }
    var isPaused by rememberSaveable { mutableStateOf(false) }
    var showPostureCue by rememberSaveable { mutableStateOf(true) }
    var showPainDialog by rememberSaveable { mutableStateOf(false) }
    var painScaleValue by rememberSaveable { mutableFloatStateOf(5f) }
    var showEndConfirm by rememberSaveable { mutableStateOf(false) }

    val targetReps = exercise.repsPerSet
    val formattedTime = "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60)

    DisposableEffect(Unit) {
        onDispose {
            sessionRecorder.stopRecording()
            sfxPlayer.release()
        }
    }

    LaunchedEffect(isPaused) {
        while (!isPaused) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    fun toggleRecording() {
        val vc = videoCapture ?: return
        if (isRecording) {
            sessionRecorder.stopRecording()
            isRecording = false
        } else {
            showBubbleLevel = false
            isRecording = true
            sessionRecorder.startRecording(
                videoCapture = vc,
                exerciseTag = exercise.name,
                onSaved = { isRecording = false },
                onError = { isRecording = false }
            )
        }
    }

    fun incrementSimulatedRep() {
        val next = currentReps + 1
        if (next >= targetReps) {
            sfxPlayer.playSetDone()
            sessionRecorder.stopRecording()
            onCompleteSet(targetReps, elapsedSeconds)
        } else {
            sfxPlayer.playRepScore()
            currentReps = next
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        // Maximized 4:3 (landscape) or 3:4 (portrait) live camera stage
        Box(
            modifier = Modifier
                .then(
                    if (isLandscape) {
                        Modifier
                            .fillMaxHeight()
                            .aspectRatio(4f / 3f)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .aspectRatio(3f / 4f)
                    }
                )
                .background(colors.background),
            contentAlignment = Alignment.Center
        ) {
            if (hasCameraPermission) {
                CameraPosePreview(
                    modifier = Modifier.fillMaxSize(),
                    useFrontCamera = true,
                    sessionRecorder = sessionRecorder,
                    onVideoCaptureReady = { videoCapture = it }
                )
            } else {
                Image(
                    painter = painterResource(id = exercise.thumbnailRes),
                    contentDescription = "${exercise.name} live guidance preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            if (showBubbleLevel) {
                CameraAngleBubbleLevel(
                    onLevelChanged = { centered -> isAngleCentered = centered },
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }

        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier
                        .width(172.dp)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(88.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceTile.copy(alpha = overlayAlpha))
                            .border(
                                width = if (colors.isHighContrast) 2.dp else 1.dp,
                                color = colors.border,
                                shape = CircleShape
                            )
                            .semantics { contentDescription = "Elapsed time $formattedTime" },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary
                        )
                    }

                    Surface(
                        onClick = { isPaused = !isPaused },
                        shape = RoundedCornerShape(PtCareDimens.ButtonCornerRadius),
                        color = colors.surface.copy(alpha = overlayAlpha),
                        border = BorderStroke(
                            width = if (colors.isHighContrast) 2.dp else 1.5.dp,
                            color = colors.borderStrong
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = PtCareDimens.MinTouchTarget)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(8.dp)) {
                            Icon(
                                imageVector = if (isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                                contentDescription = if (isPaused) "Resume exercise" else "Pause exercise",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    PtCareActionButton(
                        text = "I feel pain",
                        onClick = {
                            isPaused = true
                            showPainDialog = true
                        },
                        containerColor = colors.painOrange.copy(alpha = overlayAlpha),
                        contentColor = colors.onPainOrange,
                        leadingIcon = Icons.Outlined.WarningAmber,
                        modifier = Modifier.fillMaxWidth()
                    )

                    PtCareActionButton(
                        text = "End Session",
                        onClick = {
                            isPaused = true
                            showEndConfirm = true
                        },
                        containerColor = colors.dangerRed.copy(alpha = overlayAlpha),
                        contentColor = colors.onDangerRed,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SegmentedRepBar(
                            current = currentReps,
                            total = targetReps,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$currentReps/$targetReps",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = colors.repGreen,
                            modifier = Modifier.semantics {
                                liveRegion = LiveRegionMode.Polite
                                contentDescription = "$currentReps of $targetReps repetitions completed, Set $activeSetNumber of ${exercise.sets}"
                            }
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        if (showPostureCue && !showBubbleLevel) {
                            Surface(
                                color = colors.feedbackYellowBg.copy(alpha = overlayAlpha),
                                border = BorderStroke(2.dp, colors.borderStrong),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .semantics { liveRegion = LiveRegionMode.Polite }
                            ) {
                                Text(
                                    text = exercise.postureCue,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = colors.feedbackYellowText,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PtCareActionButton(
                            text = if (isRecording) "Stop Rec" else if (isAngleCentered) "Record (Ready)" else "Record",
                            onClick = { toggleRecording() },
                            containerColor = (if (isRecording) colors.dangerRed else colors.primaryGreen).copy(alpha = overlayAlpha),
                            contentColor = Color.White,
                            leadingIcon = Icons.Outlined.FiberManualRecord,
                            modifier = Modifier.weight(1f)
                        )
                        PtCareActionButton(
                            text = "+1 Rep",
                            onClick = { incrementSimulatedRep() },
                            containerColor = colors.primaryGreen.copy(alpha = overlayAlpha),
                            contentColor = colors.onPrimaryGreen,
                            modifier = Modifier.weight(1f)
                        )
                        PtCareActionButton(
                            text = if (showBubbleLevel) "Hide Level" else "Angle Level",
                            onClick = { showBubbleLevel = !showBubbleLevel },
                            containerColor = colors.darkAction.copy(alpha = overlayAlpha),
                            contentColor = colors.onDarkAction,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(PtCareDimens.ScreenHorizontalPadding),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = colors.surface.copy(alpha = overlayAlpha),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${exercise.name} · Set $activeSetNumber/${exercise.sets}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        onClick = { isPaused = !isPaused },
                        shape = RoundedCornerShape(PtCareDimens.ButtonCornerRadius),
                        color = colors.surfacePill.copy(alpha = overlayAlpha),
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.size(PtCareDimens.MinTouchTarget)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isPaused) Icons.Outlined.PlayArrow else Icons.Outlined.Pause,
                                contentDescription = if (isPaused) "Resume" else "Pause",
                                tint = colors.textPrimary
                            )
                        }
                    }
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
                ) {
                    if (showPostureCue && !showBubbleLevel) {
                        Surface(
                            color = colors.feedbackYellowBg.copy(alpha = overlayAlpha),
                            border = BorderStroke(2.dp, colors.borderStrong),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .semantics { liveRegion = LiveRegionMode.Polite }
                        ) {
                            Text(
                                text = exercise.postureCue,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.feedbackYellowText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    SegmentedRepBar(current = currentReps, total = targetReps, modifier = Modifier.fillMaxWidth())

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
                    ) {
                        SessionStatCard(
                            label = "REPETITION",
                            value = "$currentReps/$targetReps",
                            alpha = overlayAlpha,
                            modifier = Modifier.weight(1f)
                        )
                        SessionStatCard(
                            label = "DURATION",
                            value = formattedTime,
                            alpha = overlayAlpha,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
                    ) {
                        PtCareActionButton(
                            text = if (isRecording) "Stop Rec" else if (isAngleCentered) "Record (Ready)" else "Record",
                            onClick = { toggleRecording() },
                            containerColor = (if (isRecording) colors.dangerRed else colors.primaryGreen).copy(alpha = overlayAlpha),
                            contentColor = Color.White,
                            leadingIcon = Icons.Outlined.FiberManualRecord,
                            modifier = Modifier.weight(1f)
                        )
                        PtCareActionButton(
                            text = if (showBubbleLevel) "Hide Level" else "Angle Level",
                            onClick = { showBubbleLevel = !showBubbleLevel },
                            containerColor = colors.darkAction.copy(alpha = overlayAlpha),
                            contentColor = colors.onDarkAction,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    PtCareActionButton(
                        text = "+1 Rep (Simulate Pose Count)",
                        onClick = { incrementSimulatedRep() },
                        containerColor = colors.primaryGreen.copy(alpha = overlayAlpha),
                        contentColor = colors.onPrimaryGreen,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(PtCareDimens.ItemSpacing)
                    ) {
                        PtCareActionButton(
                            text = "I feel pain",
                            onClick = {
                                isPaused = true
                                showPainDialog = true
                            },
                            containerColor = colors.painOrange.copy(alpha = overlayAlpha),
                            contentColor = colors.onPainOrange,
                            leadingIcon = Icons.Outlined.WarningAmber,
                            modifier = Modifier.weight(1f)
                        )
                        PtCareActionButton(
                            text = "End Session",
                            onClick = {
                                isPaused = true
                                showEndConfirm = true
                            },
                            containerColor = colors.dangerRed.copy(alpha = overlayAlpha),
                            contentColor = colors.onDangerRed,
                            leadingIcon = Icons.Outlined.StopCircle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }

    if (showPainDialog) {
        val score = painScaleValue.roundToInt()
        AlertDialog(
            onDismissRequest = {
                showPainDialog = false
                isPaused = false
            },
            title = { Text("Stop & Rate Your Pain") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Stop exercising immediately if you feel sharp or worsening pain. Rate your current pain level from 0 (no pain) to 10 (worst pain)."
                    )
                    Text(
                        text = "Pain Level: $score / 10",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.painOrange
                    )
                    Slider(
                        value = painScaleValue,
                        onValueChange = { painScaleValue = it },
                        valueRange = 0f..10f,
                        steps = 9
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPainDialog = false
                        sessionRecorder.stopRecording()
                        onReportPainAndExit(score)
                    },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Report Injury", color = colors.painOrange, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPainDialog = false
                        isPaused = false
                    },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Resume")
                }
            }
        )
    }

    if (showEndConfirm) {
        AlertDialog(
            onDismissRequest = {
                showEndConfirm = false
                isPaused = false
            },
            title = { Text("End Session?") },
            text = { Text("You have completed $currentReps of $targetReps reps in this set. Do you want to end now?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showEndConfirm = false
                        sessionRecorder.stopRecording()
                        onEndSessionEarly()
                    },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("End Session", color = colors.dangerRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEndConfirm = false
                        isPaused = false
                    },
                    modifier = Modifier.heightIn(min = PtCareDimens.MinTouchTarget)
                ) {
                    Text("Continue")
                }
            }
        )
    }
}

@Composable
private fun SegmentedRepBar(
    current: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val colors = PtCareTheme.colors
    Row(
        modifier = modifier
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(colors.surface.copy(alpha = 0.60f))
            .border(2.dp, colors.borderStrong, RoundedCornerShape(6.dp))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (i in 1..total) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        if (i <= current) colors.repGreen.copy(alpha = 0.85f)
                        else colors.surfaceCardLocked.copy(alpha = 0.60f)
                    )
            )
        }
    }
}

@Composable
private fun SessionStatCard(
    label: String,
    value: String,
    alpha: Float,
    modifier: Modifier = Modifier
) {
    val colors = PtCareTheme.colors
    Surface(
        shape = RoundedCornerShape(PtCareDimens.CardCornerRadius),
        color = colors.surfaceCardLocked.copy(alpha = alpha),
        border = BorderStroke(
            width = if (colors.isHighContrast) 2.dp else 1.dp,
            color = colors.border.copy(alpha = if (colors.isHighContrast) 1f else 0.45f)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }
    }
}

