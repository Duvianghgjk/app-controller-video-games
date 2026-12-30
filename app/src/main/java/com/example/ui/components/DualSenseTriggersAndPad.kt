package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BluetoothConnectionState
import com.example.ui.theme.ShellPalette
import com.example.ui.theme.TextPrimary

/**
 * Flat, hollow, shadowless analog trigger (L2 / R2) on pure black.
 */
@Composable
fun AdaptiveTrigger(
    label: String,
    value: Float,
    isPressed: Boolean,
    isRight: Boolean,
    palette: ShellPalette,
    lightbarColor: Color,
    contentDescriptionText: String,
    tag: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(
        topStart = if (isRight) 8.dp else 20.dp,
        topEnd = if (isRight) 20.dp else 8.dp,
        bottomStart = 8.dp,
        bottomEnd = 8.dp
    )
    val borderColor by animateColorAsState(
        targetValue = if (isPressed || value > 0.05f) Color.White else palette.buttonCapBorder,
        animationSpec = tween(70),
        label = "trigger_border"
    )

    Box(
        modifier = modifier
            .testTag(tag)
            .semantics { contentDescription = contentDescriptionText }
            .scale(if (isPressed) 0.97f else 1f)
            .clip(shape)
            .background(Color.Transparent)
            .border(if (isPressed) 1.8.dp else 1.2.dp, borderColor, shape)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var activePointerId: Long? = null
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Press -> {
                                val change = event.changes.firstOrNull { it.pressed }
                                if (change != null && activePointerId == null) {
                                    activePointerId = change.id.value
                                    change.consume()
                                    onValueChange(1f)
                                }
                            }
                            PointerEventType.Move -> {
                                val tracked = event.changes.firstOrNull { it.id.value == activePointerId }
                                if (tracked != null && tracked.pressed) {
                                    tracked.consume()
                                    val ratio = if (size.height > 0) {
                                        (tracked.position.y / size.height.toFloat()).coerceIn(0.25f, 1f)
                                    } else 1f
                                    val deltaFromCenter = kotlin.math.abs(tracked.position.y - size.height * 0.5f)
                                    val analog = if (deltaFromCenter > size.height * 0.15f) ratio else 1f
                                    onValueChange(analog)
                                }
                            }
                            PointerEventType.Release, PointerEventType.Exit -> {
                                val tracked = event.changes.firstOrNull { it.id.value == activePointerId }
                                if (tracked != null || event.changes.none { it.pressed }) {
                                    activePointerId = null
                                    onValueChange(0f)
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (value > 0.01f) {
                val fillWidth = size.width * value.coerceIn(0f, 1f)
                val startX = if (isRight) 0f else size.width - fillWidth
                drawRect(
                    color = Color.White.copy(alpha = 0.14f),
                    topLeft = Offset(startX, 0f),
                    size = Size(fillWidth, size.height)
                )
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(letterSpacing = 1.4.sp),
            color = if (isPressed || value > 0.05f) Color.White else TextPrimary.copy(alpha = 0.85f)
        )
    }
}

/**
 * Flat, hollow, shadowless shoulder bumper (L1 / R1).
 */
@Composable
fun ShoulderBumper(
    label: String,
    isPressed: Boolean,
    isRight: Boolean,
    palette: ShellPalette,
    lightbarColor: Color,
    contentDescriptionText: String,
    tag: String,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(
        topStart = if (isRight) 6.dp else 10.dp,
        topEnd = if (isRight) 10.dp else 6.dp,
        bottomStart = if (isRight) 10.dp else 16.dp,
        bottomEnd = if (isRight) 16.dp else 10.dp
    )
    Box(
        modifier = modifier
            .testTag(tag)
            .semantics { contentDescription = contentDescriptionText }
            .scale(if (isPressed) 0.96f else 1f)
            .clip(shape)
            .background(if (isPressed) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .border(
                width = if (isPressed) 1.8.dp else 1.1.dp,
                color = if (isPressed) Color.White else palette.buttonCapBorder,
                shape = shape
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var pressedNow = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val anyPressed = event.changes.any { it.pressed }
                        if (anyPressed && !pressedNow) {
                            pressedNow = true
                            event.changes.forEach { if (it.pressed) it.consume() }
                            onPressChange(true)
                        } else if (!anyPressed && pressedNow) {
                            pressedNow = false
                            onPressChange(false)
                        }
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 1.2.sp),
            color = if (isPressed) Color.White else TextPrimary.copy(alpha = 0.78f)
        )
    }
}

/**
 * Flat, hollow, shadowless central DualSense touchpad with clean hairline trapezoid border.
 */
@Composable
fun DualSenseTouchpad(
    palette: ShellPalette,
    lightbarColor: Color,
    connectionState: BluetoothConnectionState,
    touchActive: Boolean,
    touchX: Float,
    touchY: Float,
    isClicked: Boolean,
    showIndicator: Boolean,
    contentDescriptionText: String,
    onTouchUpdate: (active: Boolean, normX: Float, normY: Float, click: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("touchpad_button")
            .semantics { contentDescription = contentDescriptionText }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var activeId: Long? = null
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Press -> {
                                val first = event.changes.firstOrNull { it.pressed }
                                if (first != null && activeId == null) {
                                    activeId = first.id.value
                                    first.consume()
                                    val nx = (first.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    val ny = (first.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    onTouchUpdate(true, nx, ny, true)
                                }
                            }
                            PointerEventType.Move -> {
                                val tracked = event.changes.firstOrNull { it.id.value == activeId }
                                if (tracked != null && tracked.pressed) {
                                    tracked.consume()
                                    val nx = (tracked.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    val ny = (tracked.position.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                                    onTouchUpdate(true, nx, ny, true)
                                }
                            }
                            PointerEventType.Release, PointerEventType.Exit -> {
                                if (event.changes.none { it.pressed }) {
                                    activeId = null
                                    onTouchUpdate(false, 0.5f, 0.5f, false)
                                }
                            }
                            else -> Unit
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val insetSide = w * 0.032f

            val padPath = Path().apply {
                moveTo(insetSide, 0f)
                lineTo(w - insetSide, 0f)
                lineTo(w - insetSide * 2.7f, h)
                lineTo(insetSide * 2.7f, h)
                close()
            }

            if (isClicked) {
                drawPath(path = padPath, color = Color.White.copy(alpha = 0.08f))
            }

            drawPath(
                path = padPath,
                color = if (isClicked) Color.White else palette.bodyBorder,
                style = Stroke(width = if (isClicked) 1.6.dp.toPx() else 1.dp.toPx())
            )

            // Crisp minimal dot indicator on touchpad center when touched
            if (touchActive && showIndicator) {
                val cx = w * touchX
                val cy = h * touchY
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = Offset(cx, cy),
                    style = Stroke(width = 1.4.dp.toPx())
                )
            }
        }
    }
}

/**
 * Flat hollow Create / Options pill button.
 */
@Composable
fun MicroOptionButton(
    isOptions: Boolean,
    isPressed: Boolean,
    palette: ShellPalette,
    lightbarColor: Color,
    contentDescriptionText: String,
    tag: String,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val labelColor = if (isPressed) Color.White else palette.subtleLabelColor
    Box(
        modifier = modifier
            .testTag(tag)
            .semantics { contentDescription = contentDescriptionText }
            .scale(if (isPressed) 0.92f else 1f)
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val pillW = w * 0.42f
            val pillH = h * 0.54f
            val pillX = (w - pillW) / 2f
            val pillY = h * 0.30f

            if (isPressed) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.16f),
                    topLeft = Offset(pillX, pillY),
                    size = Size(pillW, pillH),
                    cornerRadius = CornerRadius(pillW / 2f)
                )
            }
            drawRoundRect(
                color = if (isPressed) Color.White else palette.buttonCapBorder,
                topLeft = Offset(pillX, pillY),
                size = Size(pillW, pillH),
                cornerRadius = CornerRadius(pillW / 2f),
                style = Stroke(width = 1.25.dp.toPx())
            )

            val iconY = h * 0.14f
            if (isOptions) {
                val lineHalf = w * 0.16f
                for (i in -1..1) {
                    val y = iconY + i * 4.dp.toPx()
                    drawLine(labelColor, Offset(w * 0.5f - lineHalf, y), Offset(w * 0.5f + lineHalf, y), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                }
            } else {
                val baseY = iconY + 3.dp.toPx()
                drawLine(labelColor, Offset(w * 0.5f, baseY), Offset(w * 0.5f, baseY - 7.dp.toPx()), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(labelColor, Offset(w * 0.5f - 6.dp.toPx(), baseY + 1.dp.toPx()), Offset(w * 0.5f - 9.dp.toPx(), baseY - 5.dp.toPx()), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
                drawLine(labelColor, Offset(w * 0.5f + 6.dp.toPx(), baseY + 1.dp.toPx()), Offset(w * 0.5f + 9.dp.toPx(), baseY - 5.dp.toPx()), strokeWidth = 1.4.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}

/**
 * Flat hollow center Home button with minimal "5" crest outline.
 */
@Composable
fun CenterHomeButton(
    isPressed: Boolean,
    lightbarColor: Color,
    contentDescriptionText: String,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("ps_home_button")
            .semantics { contentDescription = contentDescriptionText }
            .scale(if (isPressed) 0.90f else 1f)
            .clip(CircleShape)
            .background(if (isPressed) Color.White.copy(alpha = 0.14f) else Color.Transparent)
            .border(
                width = if (isPressed) 1.8.dp else 1.2.dp,
                color = if (isPressed) Color.White else Color.White.copy(alpha = 0.34f),
                shape = CircleShape
            )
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
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val w = size.width
            val h = size.height
            val crest = Path().apply {
                moveTo(w * 0.80f, h * 0.16f)
                lineTo(w * 0.26f, h * 0.16f)
                lineTo(w * 0.20f, h * 0.48f)
                lineTo(w * 0.68f, h * 0.48f)
                lineTo(w * 0.80f, h * 0.66f)
                lineTo(w * 0.66f, h * 0.86f)
                lineTo(w * 0.20f, h * 0.86f)
            }
            drawPath(
                path = crest,
                color = if (isPressed) Color.White else TextPrimary.copy(alpha = 0.82f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }
    }
}

/**
 * Flat hollow Mute bar button with zero glow/shadows.
 */
@Composable
fun MuteMicButton(
    isMuted: Boolean,
    isPressed: Boolean,
    contentDescriptionText: String,
    onPressChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("mute_button")
            .semantics { contentDescription = contentDescriptionText }
            .scale(if (isPressed) 0.92f else 1f)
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
        Canvas(modifier = Modifier.fillMaxSize()) {
            val barW = size.width * 0.62f
            val barH = 4.5.dp.toPx()
            val x = (size.width - barW) / 2f
            val y = size.height * 0.56f
            val barColor = if (isMuted) Color.White else Color(0xFF52525B)

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barW, barH),
                cornerRadius = CornerRadius(barH / 2f),
                style = if (isMuted) androidx.compose.ui.graphics.drawscope.Fill else Stroke(width = 1.dp.toPx())
            )
            val cx = size.width * 0.5f
            val my = size.height * 0.28f
            val iconColor = if (isMuted) Color.White else TextPrimary.copy(alpha = 0.5f)
            drawRoundRect(
                color = iconColor,
                topLeft = Offset(cx - 2.2.dp.toPx(), my - 3.5.dp.toPx()),
                size = Size(4.4.dp.toPx(), 7.dp.toPx()),
                cornerRadius = CornerRadius(2.2.dp.toPx()),
                style = Stroke(width = 1.1.dp.toPx())
            )
            if (isMuted) {
                drawLine(
                    color = Color.White,
                    start = Offset(cx - 5.dp.toPx(), my + 4.dp.toPx()),
                    end = Offset(cx + 5.dp.toPx(), my - 4.dp.toPx()),
                    strokeWidth = 1.3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
