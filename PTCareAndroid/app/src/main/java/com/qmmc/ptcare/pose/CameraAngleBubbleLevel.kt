package com.qmmc.ptcare.pose

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

/**
 * Live 2-axis bubble level for consistent camera angling (upright pitch & level roll).
 * Centers within +/- toleranceDegrees (default 5 degrees).
 */
@Composable
fun CameraAngleBubbleLevel(
    modifier: Modifier = Modifier,
    toleranceDegrees: Float = 5f,
    onLevelChanged: (Boolean) -> Unit = {}
) {
    val context = LocalContext.current
    var rollDeg by remember { mutableFloatStateOf(0f) }
    var pitchErrorDeg by remember { mutableFloatStateOf(0f) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val gx = event.values[0]
                val gy = event.values[1]
                val gz = event.values[2]

                // Roll: left/right tilt from upright (0 deg = level)
                val roll = Math.toDegrees(atan2(gx.toDouble(), gy.toDouble())).toFloat()
                // Pitch error: forward/backward tilt away from vertical upright (0 deg = vertical)
                val pitchErr = Math.toDegrees(
                    atan2(gz.toDouble(), sqrt((gx * gx + gy * gy).toDouble()))
                ).toFloat()

                rollDeg = roll.coerceIn(-45f, 45f)
                pitchErrorDeg = pitchErr.coerceIn(-45f, 45f)

                val isCentered = abs(rollDeg) <= toleranceDegrees && abs(pitchErrorDeg) <= toleranceDegrees
                onLevelChanged(isCentered)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        if (sensor != null) {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    val isCentered = abs(rollDeg) <= toleranceDegrees && abs(pitchErrorDeg) <= toleranceDegrees
    val statusColor = if (isCentered) Color(0xFF22C55E) else Color(0xFFF59E0B)

    Column(
        modifier = modifier
            .background(Color.Black.copy(alpha = 0.60f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Canvas(modifier = Modifier.size(132.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val outerRadius = size.minDimension / 2f - 6f
            val targetRadius = outerRadius * (toleranceDegrees / 30f).coerceIn(0.15f, 0.35f)

            // Outer ring & crosshair
            drawCircle(
                color = Color.White.copy(alpha = 0.85f),
                radius = outerRadius,
                center = center,
                style = Stroke(width = 3f)
            )
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(center.x - outerRadius, center.y),
                end = Offset(center.x + outerRadius, center.y),
                strokeWidth = 2f
            )
            drawLine(
                color = Color.White.copy(alpha = 0.45f),
                start = Offset(center.x, center.y - outerRadius),
                end = Offset(center.x, center.y + outerRadius),
                strokeWidth = 2f
            )

            // Center target ring
            drawCircle(
                color = statusColor,
                radius = targetRadius,
                center = center,
                style = Stroke(width = 3.5f)
            )

            // Moving bubble (clamped inside outer ring)
            val normX = (rollDeg / 30f).coerceIn(-1f, 1f)
            val normY = (pitchErrorDeg / 30f).coerceIn(-1f, 1f)
            val bubbleOffset = Offset(
                x = center.x + normX * (outerRadius - 14f),
                y = center.y + normY * (outerRadius - 14f)
            )
            drawCircle(
                color = statusColor.copy(alpha = 0.9f),
                radius = 12f,
                center = bubbleOffset
            )
        }

        Text(
            text = if (isCentered) "Camera Angle Centered" else "Center Bubble to Align Phone",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = statusColor
        )
        Text(
            text = "Tilt: ${"%.1f".format(pitchErrorDeg)}°  |  Roll: ${"%.1f".format(rollDeg)}°",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}
