package com.qmmc.ptcare.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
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

class ExerciseSfxPlayer(private val context: Context) {
    private var activePlayer: MediaPlayer? = null

    private fun playRaw(@RawRes resId: Int) {
        runCatching {
            activePlayer?.release()
            val player = MediaPlayer.create(context, resId) ?: return
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            player.setVolume(1f, 1f)
            player.setOnCompletionListener { mp ->
                mp.release()
                if (activePlayer === mp) activePlayer = null
            }
            activePlayer = player
            player.start()
        }
    }

    fun playRepScore() = playRaw(R.raw.exercise_rep_score)

    fun playSetDone() = playRaw(R.raw.exercise_set_done)

    fun release() {
        runCatching { activePlayer?.release() }
        activePlayer = null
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
fun LoopingExerciseVideoThumbnail(
    exerciseName: String,
    modifier: Modifier = Modifier
) {
    val videoRes = resolveExerciseDemoVideoRes(exerciseName)
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            VideoView(ctx).apply {
                val uri = Uri.parse("android.resource://${ctx.packageName}/$videoRes")
                setVideoURI(uri)
                setOnPreparedListener { mp ->
                    mp.isLooping = true
                    mp.setVolume(0f, 0f)
                    start()
                }
            }
        },
        update = { view ->
            if (!view.isPlaying) {
                runCatching { view.start() }
            }
        }
    )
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
                PtCareTopBarPill(text = "Close", onClick = onDismiss)
            }
        }
    }
}
