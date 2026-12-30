package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ObsidianDeep
import com.example.ui.theme.ShellPalette
import com.example.ui.theme.TextPrimary
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Flat, shadowless, hollow DualSense analog thumbstick on pure black.
 * Zero shadows, zero gradients, zero glow halos — crisp outline rings and instant tracking.
 */
@Composable
fun DualSenseAnalogStick(
    label: String,
    isClicked: Boolean,
    palette: ShellPalette,
    lightbarColor: Color,
    contentDescriptionText: String,
    tag: String,
    onMove: (x: Float, y: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var knobX by remember { mutableStateOf(0f) }
    var knobY by remember { mutableStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .testTag(tag)
            .semantics { contentDescription = contentDescriptionText }
            .pointerInput(Unit) {
                var activePointerId: Long? = null
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressedChanges = event.changes.filter { it.pressed }
                        if (pressedChanges.isEmpty()) {
                            if (activePointerId != null || isDragging) {
                                activePointerId = null
                                isDragging = false
                                knobX = 0f
                                knobY = 0f
                                onMove(0f, 0f)
                            }
                            continue
                        }
                        val tracked = pressedChanges.firstOrNull { it.id.value == activePointerId }
                            ?: pressedChanges.first().also { activePointerId = it.id.value }
                        tracked.consume()
                        isDragging = true

                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val maxTravel = minOf(size.width, size.height) * 0.31f
                        val dx = tracked.position.x - cx
                        val dy = tracked.position.y - cy
                        val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                        val clampedDist = dist.coerceAtMost(maxTravel)
                        val nx = if (dist > 0.001f) (dx / dist) * (clampedDist / maxTravel) else 0f
                        val ny = if (dist > 0.001f) (dy / dist) * (clampedDist / maxTravel) else 0f

                        knobX = nx
                        knobY = ny
                        onMove(nx, ny)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val s = minOf(size.width, size.height)
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val wellR = s * 0.47f
            val maxTravel = s * 0.25f
            val knobR = s * (if (isClicked) 0.26f else 0.285f)

            val active = isDragging || isClicked
            val outerStrokeColor = if (active) Color.White else palette.stickRim

            // Hollow outer boundary ring (no shadow, no gradient)
            drawCircle(
                color = outerStrokeColor,
                radius = wellR,
                center = Offset(cx, cy),
                style = Stroke(width = 1.4.dp.toPx())
            )

            // Minimal cardinal tick marks
            val tickColor = Color.White.copy(alpha = 0.22f)
            for (angleDeg in listOf(0, 90, 180, 270)) {
                val rad = Math.toRadians(angleDeg.toDouble())
                val x1 = cx + cos(rad).toFloat() * (wellR * 0.85f)
                val y1 = cy + sin(rad).toFloat() * (wellR * 0.85f)
                val x2 = cx + cos(rad).toFloat() * (wellR * 0.96f)
                val y2 = cy + sin(rad).toFloat() * (wellR * 0.96f)
                drawLine(tickColor, Offset(x1, y1), Offset(x2, y2), strokeWidth = 1.2.dp.toPx())
            }

            val kx = cx + knobX * maxTravel
            val ky = cy + knobY * maxTravel

            // Flat hollow thumbstick cap (pure black interior, clean crisp border)
            drawCircle(
                color = ObsidianDeep,
                radius = knobR,
                center = Offset(kx, ky)
            )
            drawCircle(
                color = if (active) Color.White else palette.monoSymbolColor.copy(alpha = 0.72f),
                radius = knobR,
                center = Offset(kx, ky),
                style = Stroke(width = if (active) 2.2.dp.toPx() else 1.5.dp.toPx())
            )
            // Subtle inner guide ring
            drawCircle(
                color = Color.White.copy(alpha = if (active) 0.45f else 0.16f),
                radius = knobR * 0.62f,
                center = Offset(kx, ky),
                style = Stroke(width = 1.dp.toPx())
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (isDragging || isClicked) Color.White else TextPrimary.copy(alpha = 0.52f)
        )
    }
}

/**
 * Flat hollow L3 / R3 click pill button with guaranteed 48dp touch target and zero shadows.
 */
@Composable
fun StickClickPill(
    label: String,
    isPressed: Boolean,
    lightbarColor: Color,
    contentDescriptionText: String,
    tag: String,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(48.dp)
            .testTag(tag)
            .semantics { contentDescription = contentDescriptionText }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var down = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val anyPressed = event.changes.any { it.pressed }
                        if (anyPressed && !down) {
                            down = true
                            event.changes.forEach { if (it.pressed) it.consume() }
                            onPressChange(true)
                        } else if (!anyPressed && down) {
                            down = false
                            onPressChange(false)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .scale(if (isPressed) 0.90f else 1f)
                .clip(CircleShape)
                .border(
                    width = if (isPressed) 1.8.dp else 1.dp,
                    color = if (isPressed) Color.White else Color.White.copy(alpha = 0.30f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isPressed) Color.White else TextPrimary.copy(alpha = 0.72f)
            )
        }
    }
}
