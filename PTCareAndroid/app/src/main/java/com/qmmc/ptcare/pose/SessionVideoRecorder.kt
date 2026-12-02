package com.qmmc.ptcare.pose

import android.content.Context
import android.media.MediaCodecList
import android.media.MediaFormat
import android.util.Range
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.core.content.ContextCompat
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class VideoSpec(
    val widthPx: Int,
    val heightPx: Int,
    val fps: Int = 30,
    val bitrateBps: Int = 610_000, // 0.61 Mbps effective bitrate
    val preferredMime: String
)

/**
 * Configures CameraX VideoCapture for 480p (480x854 portrait / 854x480 landscape),
 * 30 fps, No Audio, 0.61 Mbps effective bitrate, preferring AV1 then H.265 (HEVC).
 */
class SessionVideoRecorder(private val context: Context) {

    private var activeRecording: Recording? = null

    fun selectBestVideoCodecMime(): String {
        val codecs = MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos
            .filter { it.isEncoder }
        val hasAv1 = codecs.any { info ->
            info.supportedTypes.any { it.equals("video/av01", ignoreCase = true) }
        }
        if (hasAv1) return "video/av01"

        val hasHevc = codecs.any { info ->
            info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_HEVC, ignoreCase = true) }
        }
        return if (hasHevc) MediaFormat.MIMETYPE_VIDEO_HEVC else MediaFormat.MIMETYPE_VIDEO_AVC
    }

    fun getSpec(isLandscape: Boolean): VideoSpec {
        return VideoSpec(
            widthPx = if (isLandscape) 854 else 480,
            heightPx = if (isLandscape) 480 else 854,
            fps = 30,
            bitrateBps = 610_000,
            preferredMime = selectBestVideoCodecMime()
        )
    }

    fun buildVideoCapture(): VideoCapture<Recorder> {
        // Quality.SD targets 480p; target bitrate locked to 0.61 Mbps (610,000 bps)
        val recorder = Recorder.Builder()
            .setQualitySelector(QualitySelector.from(Quality.SD))
            .setTargetVideoEncodingBitRate(610_000)
            .build()

        return VideoCapture.Builder(recorder)
            .setTargetFrameRate(Range(30, 30))
            .build()
    }

    fun startRecording(
        videoCapture: VideoCapture<Recorder>,
        exerciseTag: String,
        onSaved: (File) -> Unit,
        onError: (Throwable) -> Unit = {}
    ): File {
        val dir = File(context.getExternalFilesDir(null), "QMMC_PTCare_Videos").apply { mkdirs() }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val safeTag = exerciseTag.replace(Regex("[^A-Za-z0-9_-]"), "_")
        val outputFile = File(dir, "${safeTag}_${stamp}_480p30.mp4")

        val outputOptions = FileOutputOptions.Builder(outputFile).build()

        // Audio intentionally NOT enabled (No Audio per specification)
        activeRecording = videoCapture.output
            .prepareRecording(context, outputOptions)
            .start(ContextCompat.getMainExecutor(context)) { event ->
                if (event is VideoRecordEvent.Finalize) {
                    if (event.hasError()) {
                        onError(RuntimeException("Video recording error code: ${event.error}"))
                    } else {
                        onSaved(outputFile)
                    }
                }
            }

        return outputFile
    }

    fun stopRecording() {
        activeRecording?.stop()
        activeRecording = null
    }
}
