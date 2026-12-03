package com.qmmc.ptcare.pose

import android.util.Log
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.Recorder
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors

@Composable
fun CameraPosePreview(
    modifier: Modifier = Modifier,
    useFrontCamera: Boolean = true,
    sessionRecorder: SessionVideoRecorder? = null,
    onVideoCaptureReady: (VideoCapture<Recorder>) -> Unit = {},
    onLandmarks: (Map<Int, LandmarkPoint>?) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val analysisExecutor = remember { Executors.newSingleThreadExecutor() }

    val poseHelper = remember {
        runCatching {
            PoseLandmarkerHelper(
                context = context,
                onResult = onLandmarks
            ).also { it.setup() }
        }.onFailure {
            Log.e("CameraPosePreview", "PoseLandmarker setup failed; continuing with camera only", it)
        }.getOrNull()
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { poseHelper?.close() }
            analysisExecutor.shutdown()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
            cameraProviderFuture.addListener({
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    @Suppress("DEPRECATION")
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setTargetResolution(Size(640, 480))
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                        .build()

                    if (poseHelper != null) {
                        imageAnalysis.setAnalyzer(analysisExecutor) { imageProxy ->
                            try {
                                val bitmap = imageProxy.toBitmap()
                                poseHelper.detectLiveFrame(bitmap)
                            } catch (t: Throwable) {
                                Log.w("CameraPosePreview", "Frame analysis skipped", t)
                            } finally {
                                imageProxy.close()
                            }
                        }
                    }

                    val primarySelector = if (useFrontCamera) {
                        CameraSelector.DEFAULT_FRONT_CAMERA
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }
                    val selector = if (cameraProvider.hasCamera(primarySelector)) {
                        primarySelector
                    } else {
                        CameraSelector.DEFAULT_BACK_CAMERA
                    }

                    cameraProvider.unbindAll()
                    if (sessionRecorder != null) {
                        val videoCapture = sessionRecorder.buildVideoCapture()
                        try {
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                selector,
                                preview,
                                imageAnalysis,
                                videoCapture
                            )
                        } catch (e: Exception) {
                            Log.w("CameraPosePreview", "3-use-case bind unsupported; falling back to Preview+VideoCapture", e)
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                selector,
                                preview,
                                videoCapture
                            )
                        }
                        onVideoCaptureReady(videoCapture)
                    } else {
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            selector,
                            preview,
                            imageAnalysis
                        )
                    }
                } catch (e: Exception) {
                    Log.e("CameraPosePreview", "Camera bind failed", e)
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        }
    )
}
