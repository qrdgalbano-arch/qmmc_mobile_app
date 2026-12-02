package com.qmmc.ptcare.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.net.Uri
import android.widget.VideoView
import androidx.annotation.RawRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.qmmc.ptcare.R

class ExerciseSfxPlayer(context: Context) {
    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val repScoreSoundId: Int = soundPool.load(context, R.raw.exercise_rep_score, 1)
    private val setDoneSoundId: Int = soundPool.load(context, R.raw.exercise_set_done, 1)

    fun playRepScore() {
        soundPool.play(repScoreSoundId, 1f, 1f, 1, 0, 1f)
    }

    fun playSetDone() {
        soundPool.play(setDoneSoundId, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}

@RawRes
fun resolveExerciseDemoVideoRes(exerciseName: String): Int {
    val normalized = exerciseName.lowercase()
    return when {
        "ankle" in normalized -> R.raw.demo_ankle_pump_training
        "prone" in normalized || "flexion" in normalized -> R.raw.demo_prone_leg_flexion
        "straight" in normalized || "raise" in normalized || "raising" in normalized -> R.raw.demo_straight_leg_raising
        else -> R.raw.demo_straight_leg_raising
    }
}

@Composable
fun FullScreenVideoDemoDialog(
    exerciseName: String,
    onDismiss: () -> Unit
) {
    val videoRes = resolveExerciseDemoVideoRes(exerciseName)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx ->
                    VideoView(ctx).apply {
                        val uri = Uri.parse("android.resource://${ctx.packageName}/$videoRes")
                        setVideoURI(uri)
                        setOnPreparedListener { mp ->
                            mp.isLooping = true
                            start()
                        }
                    }
                }
            )

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
            ) {
                PtCareTopBarPill(
                    text = "Close",
                    onClick = onDismiss
                )
            }
        }
    }
}
