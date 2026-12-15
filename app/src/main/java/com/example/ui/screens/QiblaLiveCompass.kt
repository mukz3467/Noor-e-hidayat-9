package com.example.ui.screens

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.AppLanguage
import com.example.ui.theme.NoorChampagneGold
import com.example.ui.theme.NoorChampagneGoldBright
import com.example.ui.theme.NoorIslamicGreen
import com.example.ui.theme.NoorPureBlack
import com.example.ui.theme.NoorWarmPearl
import com.example.ui.theme.NoorWarmPearlElevated
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

data class LiveCompassReading(
    val hasHardwareSensor: Boolean,
    val hasLiveReading: Boolean,
    val trueHeadingDegrees: Float
)

/**
 * Lifecycle-aware real-time device compass heading using Android [SensorManager].
 *
 * - Prefers [Sensor.TYPE_ROTATION_VECTOR] (fused gyro + accelerometer + magnetometer).
 * - Automatically falls back to [Sensor.TYPE_ACCELEROMETER] + [Sensor.TYPE_MAGNETIC_FIELD].
 * - Applies true-north magnetic declination via [GeomagneticField] for the user's live GPS coordinates.
 * - Unregisters sensor listeners immediately on ON_PAUSE or disposal (zero background drain).
 * - Never fabricates headings when no magnetometer/rotation hardware is present.
 */
@Composable
fun rememberLiveCompassHeading(
    latitude: Double,
    longitude: Double
): LiveCompassReading {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val sensorManager = remember(context) {
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    }
    val rotationSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    }
    val accelSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    }
    val magnetSensor = remember(sensorManager) {
        sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    }
    val hasSensorHardware = rotationSensor != null || (accelSensor != null && magnetSensor != null)

    var hasLiveReading by remember { mutableStateOf(false) }
    var smoothedHeading by remember { mutableFloatStateOf(0f) }

    val declinationDegrees = remember(latitude, longitude) {
        runCatching {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        }.getOrDefault(0f)
    }

    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> isResumed = true
                Lifecycle.Event.ON_PAUSE -> isResumed = false
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    DisposableEffect(sensorManager, hasSensorHardware, isResumed, declinationDegrees) {
        if (!hasSensorHardware || !isResumed || sensorManager == null) {
            return@DisposableEffect onDispose { }
        }

        val rotationMatrix = FloatArray(9)
        val orientationAngles = FloatArray(3)
        val lastAccel = FloatArray(3)
        val lastMagnet = FloatArray(3)
        var hasAccel = false
        var hasMagnet = false
        var initialized = false
        var sinAvg = 0.0
        var cosAvg = 1.0

        fun acceptMagneticAzimuth(rawAzimuthDeg: Float) {
            val trueAzimuth = ((rawAzimuthDeg + declinationDegrees) % 360f + 360f) % 360f
            val rad = Math.toRadians(trueAzimuth.toDouble())
            if (!initialized) {
                sinAvg = sin(rad)
                cosAvg = cos(rad)
                initialized = true
            } else {
                // Smooth circular low-pass filter so needle glides cleanly without 359°->0° jumps
                val alpha = 0.18
                sinAvg = sinAvg * (1.0 - alpha) + sin(rad) * alpha
                cosAvg = cosAvg * (1.0 - alpha) + cos(rad) * alpha
            }
            val filteredDeg = ((Math.toDegrees(atan2(sinAvg, cosAvg)) % 360.0) + 360.0) % 360.0
            smoothedHeading = filteredDeg.toFloat()
            hasLiveReading = true
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)
                        val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                        acceptMagneticAzimuth(azimuthDeg)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, lastAccel, 0, 3)
                        hasAccel = true
                        if (hasMagnet && SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMagnet)) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            acceptMagneticAzimuth(azimuthDeg)
                        }
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, lastMagnet, 0, 3)
                        hasMagnet = true
                        if (hasAccel && SensorManager.getRotationMatrix(rotationMatrix, null, lastAccel, lastMagnet)) {
                            SensorManager.getOrientation(rotationMatrix, orientationAngles)
                            val azimuthDeg = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                            acceptMagneticAzimuth(azimuthDeg)
                        }
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        runCatching {
            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                magnetSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            }
        }

        onDispose {
            runCatching { sensorManager.unregisterListener(listener) }
        }
    }

    return LiveCompassReading(
        hasHardwareSensor = hasSensorHardware,
        hasLiveReading = hasLiveReading,
        trueHeadingDegrees = smoothedHeading
    )
}

/**
 * Interactive real-time rotating Qibla Compass dial that turns dynamically with the user's phone
 * when compass sensors are available, and gracefully displays a sensor-free Map Mode notice
 * on devices without a magnetometer.
 */
@Composable
fun QiblaLiveCompassPanel(
    userLat: Double,
    userLon: Double,
    qiblaBearingDegrees: Double,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val reading = rememberLiveCompassHeading(userLat, userLon)
    val haptic = LocalHapticFeedback.current

    // Signed angular error in [-180, +180]: positive = turn right, negative = turn left
    val signedDelta = remember(qiblaBearingDegrees, reading.trueHeadingDegrees) {
        var diff = ((qiblaBearingDegrees - reading.trueHeadingDegrees) % 360.0 + 540.0) % 360.0 - 180.0
        if (diff == -180.0) diff = 180.0
        diff
    }
    val isAligned = reading.hasLiveReading && abs(signedDelta) <= 6.0

    var wasAligned by remember { mutableStateOf(false) }
    LaunchedEffect(isAligned) {
        if (isAligned && !wasAligned) {
            runCatching { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }
        }
        wasAligned = isAligned
    }

    val ringBorderColor by animateColorAsState(
        targetValue = if (isAligned) NoorIslamicGreen else NoorChampagneGold,
        label = "qibla_compass_border"
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NoorWarmPearlElevated,
        border = BorderStroke(if (isAligned) 2.dp else 1.2.dp, ringBorderColor),
        modifier = modifier
            .fillMaxWidth()
            .testTag("qibla_live_compass_panel")
    ) {
        if (!reading.hasHardwareSensor) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Explore,
                    contentDescription = null,
                    tint = NoorIslamicGreen,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = QiblaStrings.compassFallbackMapNotice(language),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = NoorPureBlack
                )
            }
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 12.dp)
            ) {
                // Status Pill (Aligned vs Turn Left/Right)
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isAligned) NoorIslamicGreen.copy(alpha = 0.22f) else NoorWarmPearl,
                    border = BorderStroke(1.dp, if (isAligned) NoorIslamicGreen else NoorChampagneGold)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = if (isAligned) Icons.Default.CheckCircle else Icons.Default.RotateRight,
                            contentDescription = null,
                            tint = NoorIslamicGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        val statusText = when {
                            !reading.hasLiveReading -> QiblaStrings.compassCalibratingHint(language)
                            isAligned -> QiblaStrings.compassAlignedLabel(language)
                            signedDelta > 0 -> QiblaStrings.compassTurnRightLabel(language, abs(signedDelta).roundToInt())
                            else -> QiblaStrings.compassTurnLeftLabel(language, abs(signedDelta).roundToInt())
                        }
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = NoorPureBlack,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Rotating Compass Dial (Dial rotates -heading so North stays at real North, Kaaba needle points to Kaaba!)
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(176.dp)
                ) {
                    Canvas(modifier = Modifier.size(176.dp)) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = size.minDimension / 2f - 8.dp.toPx()

                        // Outer metallic gold ring
                        drawCircle(
                            color = NoorWarmPearl,
                            radius = radius,
                            center = Offset(cx, cy)
                        )
                        drawCircle(
                            color = if (isAligned) NoorIslamicGreen else NoorChampagneGold,
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4.dp.toPx())
                        )

                        // Top phone-heading notch indicator (fixed at top of phone)
                        val notchPath = Path().apply {
                            moveTo(cx, cy - radius - 6.dp.toPx())
                            lineTo(cx - 6.dp.toPx(), cy - radius + 5.dp.toPx())
                            lineTo(cx + 6.dp.toPx(), cy - radius + 5.dp.toPx())
                            close()
                        }
                        drawPath(notchPath, color = if (isAligned) NoorIslamicGreen else NoorPureBlack)

                        // Rotate compass rose counter to device heading so true North aligns with real world
                        val dialRotation = if (reading.hasLiveReading) -reading.trueHeadingDegrees else 0f
                        rotate(degrees = dialRotation, pivot = Offset(cx, cy)) {
                            // Tick marks every 15 degrees
                            for (deg in 0 until 360 step 15) {
                                val rad = (deg - 90) * PI / 180.0
                                val isMajor = deg % 90 == 0
                                val innerR = radius - (if (isMajor) 14.dp.toPx() else 7.dp.toPx())
                                val outerR = radius - 3.dp.toPx()
                                drawLine(
                                    color = if (deg == 0) Color(0xFFB71C1C) else NoorPureBlack.copy(alpha = if (isMajor) 0.75f else 0.35f),
                                    start = Offset(cx + (cos(rad) * innerR).toFloat(), cy + (sin(rad) * innerR).toFloat()),
                                    end = Offset(cx + (cos(rad) * outerR).toFloat(), cy + (sin(rad) * outerR).toFloat()),
                                    strokeWidth = if (isMajor) 2.5.dp.toPx() else 1.2.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                            }

                            // Golden Qibla Pointer Arrow pointing straight at qiblaBearingDegrees on the rotating dial
                            rotate(degrees = qiblaBearingDegrees.toFloat(), pivot = Offset(cx, cy)) {
                                val arrowTipY = cy - radius + 18.dp.toPx()
                                val tailY = cy + 28.dp.toPx()

                                // Beam shaft
                                drawLine(
                                    color = if (isAligned) NoorIslamicGreen else NoorChampagneGold,
                                    start = Offset(cx, tailY),
                                    end = Offset(cx, arrowTipY + 14.dp.toPx()),
                                    strokeWidth = 5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )

                                // Arrowhead pointing toward Kaaba
                                val headPath = Path().apply {
                                    moveTo(cx, arrowTipY)
                                    lineTo(cx - 11.dp.toPx(), arrowTipY + 20.dp.toPx())
                                    lineTo(cx, arrowTipY + 14.dp.toPx())
                                    lineTo(cx + 11.dp.toPx(), arrowTipY + 20.dp.toPx())
                                    close()
                                }
                                drawPath(headPath, color = if (isAligned) NoorIslamicGreen else NoorChampagneGoldBright)
                                drawPath(headPath, color = NoorPureBlack, style = Stroke(width = 1.2.dp.toPx()))

                                // Mini Kaaba icon at tip
                                val kaabaSz = 12.dp.toPx()
                                val kaabaTopLeft = Offset(cx - kaabaSz / 2f, arrowTipY - 4.dp.toPx())
                                drawRect(color = Color(0xFF141414), topLeft = kaabaTopLeft, size = Size(kaabaSz, kaabaSz))
                                drawRect(
                                    color = NoorChampagneGoldBright,
                                    topLeft = Offset(kaabaTopLeft.x, kaabaTopLeft.y + 3.dp.toPx()),
                                    size = Size(kaabaSz, 2.dp.toPx())
                                )
                            }
                        }

                        // Center pivot cap
                        drawCircle(color = NoorPureBlack, radius = 6.dp.toPx(), center = Offset(cx, cy))
                        drawCircle(color = NoorChampagneGoldBright, radius = 3.5.dp.toPx(), center = Offset(cx, cy))
                    }
                }

                // Live Phone Heading Readout
                if (reading.hasLiveReading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(NoorIslamicGreen)
                        )
                        Text(
                            text = QiblaStrings.compassHeadingReadout(
                                language,
                                reading.trueHeadingDegrees.roundToInt()
                            ),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = NoorPureBlack
                        )
                    }
                }
            }
        }
    }
}
