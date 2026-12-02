package com.qmmc.ptcare.pose

import android.content.Context
import android.graphics.Bitmap
import android.os.SystemClock
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.core.Delegate
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarker
import com.google.mediapipe.tasks.vision.poselandmarker.PoseLandmarkerResult

data class LandmarkPoint(
    val x: Float,
    val y: Float,
    val visibility: Float
)

/**
 * MediaPipe BlazePose Lite wrapper matching pd1_software/station/station/pose.py
 * (same 33-landmark indices, 0.5 confidence thresholds, 15 FPS budget-phone throttle).
 */
class PoseLandmarkerHelper(
    private val context: Context,
    private val onResult: (Map<Int, LandmarkPoint>?) -> Unit,
    private val onError: (Exception) -> Unit = {}
) {
    companion object {
        const val MODEL_ASSET = "pose_landmarker_lite.task"
        const val MIN_INTERVAL_MS = 66L // ~15 FPS cap for 720p / 3 GB RAM phones

        // Identical lower-extremity BlazePose indices from pd1_software/station/station/pose.py
        val LEFT_LANDMARKS = mapOf(
            "shoulder" to 11, "hip" to 23, "knee" to 25,
            "ankle" to 27, "heel" to 29, "foot" to 31
        )
        val RIGHT_LANDMARKS = mapOf(
            "shoulder" to 12, "hip" to 24, "knee" to 26,
            "ankle" to 28, "heel" to 30, "foot" to 32
        )
    }

    private var poseLandmarker: PoseLandmarker? = null
    private var lastFrameTimeMs: Long = 0L
    private var lastFrameWidth: Int = 1
    private var lastFrameHeight: Int = 1

    fun setup() {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath(MODEL_ASSET)
                .setDelegate(Delegate.CPU)
                .build()

            val options = PoseLandmarker.PoseLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setRunningMode(RunningMode.LIVE_STREAM)
                .setNumPoses(1)
                .setMinPoseDetectionConfidence(0.5f)
                .setMinPosePresenceConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .setOutputSegmentationMasks(false)
                .setResultListener { result, _ -> handleResult(result) }
                .setErrorListener { error -> onError(error) }
                .build()

            poseLandmarker = PoseLandmarker.createFromOptions(context, options)
        } catch (e: Exception) {
            onError(e)
        }
    }

    fun detectLiveFrame(bitmap: Bitmap) {
        val now = SystemClock.uptimeMillis()
        if (now - lastFrameTimeMs < MIN_INTERVAL_MS) return
        lastFrameTimeMs = now
        lastFrameWidth = bitmap.width
        lastFrameHeight = bitmap.height

        val mpImage = BitmapImageBuilder(bitmap).build()
        poseLandmarker?.detectAsync(mpImage, now)
    }

    private fun handleResult(result: PoseLandmarkerResult) {
        val pose = result.landmarks().firstOrNull()
        if (pose == null) {
            onResult(null)
            return
        }
        val mapped = pose.mapIndexed { index, lm ->
            index to LandmarkPoint(
                x = lm.x() * lastFrameWidth,
                y = lm.y() * lastFrameHeight,
                visibility = lm.visibility().orElse(0f)
            )
        }.toMap()
        onResult(mapped)
    }

    fun close() {
        poseLandmarker?.close()
        poseLandmarker = null
    }
}
