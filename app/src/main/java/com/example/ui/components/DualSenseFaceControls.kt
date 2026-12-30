package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.model.DpadDirection
import com.example.model.GamepadButton
import com.example.ui.theme.ShellPalette
import com.example.ui.theme.SymbolCircleRed
import com.example.ui.theme.SymbolCrossBlue
import com.example.ui.theme.SymbolSquarePink
import com.example.ui.theme.SymbolTriangleGreen
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot

/**
 * Flat, hollow, shadowless DualSense 4-petal D-Pad supporting seamless 8-direction thumb glide.
 */
@Composable
fun DualSenseDpad(
    direction: DpadDirection,
    palette: ShellPalette,
    lightbarColor: Color,
    contentDescriptionText: String,
    onDirectionChange: (DpadDirection) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .testTag("dpad_cluster")
            .semantics { contentDescription = contentDescriptionText }
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    var activeId: Long? = null
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressedChanges = event.changes.filter { it.pressed }
                        if (pressedChanges.isEmpty()) {
                            if (activeId != null) {
                                activeId = null
                                onDirectionChange(DpadDirection.NEUTRAL)
                            }
                            continue
                        }
                        val tracked = pressedChanges.firstOrNull { it.id.value == activeId }
                            ?: pressedChanges.first().also { activeId = it.id.value }
                        tracked.consume()

                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val dx = tracked.position.x - cx
                        val dy = tracked.position.y - cy
                        val radius = hypot(dx.toDouble(), dy.toDouble()).toFloat()
                        val dead = minOf(size.width, size.height) * 0.08f
                        val nextDir = if (radius < dead) {
                            DpadDirection.NEUTRAL
                        } else {
                            val deg = (atan2(dy.toDouble(), dx.toDouble()) * 180.0 / PI + 450.0) % 360.0
                            when {
                                deg < 22.5 || deg >= 337.5 -> DpadDirection.UP
                                deg < 67.5 -> DpadDirection.UP_RIGHT
                                deg < 112.5 -> DpadDirection.RIGHT
                                deg < 157.5 -> DpadDirection.DOWN_RIGHT
                                deg < 202.5 -> DpadDirection.DOWN
                                deg < 247.5 -> DpadDirection.DOWN_LEFT
                                deg < 292.5 -> DpadDirection.LEFT
                                else -> DpadDirection.UP_LEFT
                            }
                        }
                        onDirectionChange(nextDir)
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.5f
            val s = minOf(w, h)

            val isUp = direction == DpadDirection.UP || direction == DpadDirection.UP_LEFT || direction == DpadDirection.UP_RIGHT
            val isDown = direction == DpadDirection.DOWN || direction == DpadDirection.DOWN_LEFT || direction == DpadDirection.DOWN_RIGHT
            val isLeft = direction == DpadDirection.LEFT || direction == DpadDirection.UP_LEFT || direction == DpadDirection.DOWN_LEFT
            val isRight = direction == DpadDirection.RIGHT || direction == DpadDirection.UP_RIGHT || direction == DpadDirection.DOWN_RIGHT

            val armHalfW = s * 0.145f
            val tipGap = s * 0.09f
            val outer = s * 0.46f
            val shoulder = s * 0.24f

            fun drawPetal(path: Path, active: Boolean, arrowPoints: List<Offset>) {
                if (active) {
                    drawPath(
                        path = path,
                        color = Color.White.copy(alpha = 0.14f)
                    )
                }
                drawPath(
                    path = path,
                    color = if (active) Color.White else palette.buttonCapBorder,
                    style = Stroke(width = if (active) 2.dp.toPx() else 1.25.dp.toPx(), join = StrokeJoin.Round)
                )
                val arrow = Path().apply {
                    moveTo(arrowPoints[0].x, arrowPoints[0].y)
                    lineTo(arrowPoints[1].x, arrowPoints[1].y)
                    lineTo(arrowPoints[2].x, arrowPoints[2].y)
                }
                drawPath(
                    path = arrow,
                    color = if (active) Color.White else palette.subtleLabelColor.copy(alpha = 0.65f),
                    style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }

            // UP petal
            drawPetal(
                path = Path().apply {
                    moveTo(cx, cy - tipGap)
                    lineTo(cx - armHalfW, cy - shoulder)
                    lineTo(cx - armHalfW, cy - outer + 6.dp.toPx())
                    quadraticTo(cx - armHalfW, cy - outer, cx - armHalfW + 6.dp.toPx(), cy - outer)
                    lineTo(cx + armHalfW - 6.dp.toPx(), cy - outer)
                    quadraticTo(cx + armHalfW, cy - outer, cx + armHalfW, cy - outer + 6.dp.toPx())
                    lineTo(cx + armHalfW, cy - shoulder)
                    close()
                },
                active = isUp,
                arrowPoints = listOf(
                    Offset(cx - s * 0.05f, cy - s * 0.305f),
                    Offset(cx, cy - s * 0.36f),
                    Offset(cx + s * 0.05f, cy - s * 0.305f)
                )
            )

            // DOWN petal
            drawPetal(
                path = Path().apply {
                    moveTo(cx, cy + tipGap)
                    lineTo(cx - armHalfW, cy + shoulder)
                    lineTo(cx - armHalfW, cy + outer - 6.dp.toPx())
                    quadraticTo(cx - armHalfW, cy + outer, cx - armHalfW + 6.dp.toPx(), cy + outer)
                    lineTo(cx + armHalfW - 6.dp.toPx(), cy + outer)
                    quadraticTo(cx + armHalfW, cy + outer, cx + armHalfW, cy + outer - 6.dp.toPx())
                    lineTo(cx + armHalfW, cy + shoulder)
                    close()
                },
                active = isDown,
                arrowPoints = listOf(
                    Offset(cx - s * 0.05f, cy + s * 0.305f),
                    Offset(cx, cy + s * 0.36f),
                    Offset(cx + s * 0.05f, cy + s * 0.305f)
                )
            )

            // LEFT petal
            drawPetal(
                path = Path().apply {
                    moveTo(cx - tipGap, cy)
                    lineTo(cx - shoulder, cy - armHalfW)
                    lineTo(cx - outer + 6.dp.toPx(), cy - armHalfW)
                    quadraticTo(cx - outer, cy - armHalfW, cx - outer, cy - armHalfW + 6.dp.toPx())
                    lineTo(cx - outer, cy + armHalfW - 6.dp.toPx())
                    quadraticTo(cx - outer, cy + armHalfW, cx - outer + 6.dp.toPx(), cy + armHalfW)
                    lineTo(cx - shoulder, cy + armHalfW)
                    close()
                },
                active = isLeft,
                arrowPoints = listOf(
                    Offset(cx - s * 0.305f, cy - s * 0.05f),
                    Offset(cx - s * 0.36f, cy),
                    Offset(cx - s * 0.305f, cy + s * 0.05f)
                )
            )

            // RIGHT petal
            drawPetal(
                path = Path().apply {
                    moveTo(cx + tipGap, cy)
                    lineTo(cx + shoulder, cy - armHalfW)
                    lineTo(cx + outer - 6.dp.toPx(), cy - armHalfW)
                    quadraticTo(cx + outer, cy - armHalfW, cx + outer, cy - armHalfW + 6.dp.toPx())
                    lineTo(cx + outer, cy + armHalfW - 6.dp.toPx())
                    quadraticTo(cx + outer, cy + armHalfW, cx + outer - 6.dp.toPx(), cy + armHalfW)
                    lineTo(cx + shoulder, cy + armHalfW)
                    close()
                },
                active = isRight,
                arrowPoints = listOf(
                    Offset(cx + s * 0.305f, cy - s * 0.05f),
                    Offset(cx + s * 0.36f, cy),
                    Offset(cx + s * 0.305f, cy + s * 0.05f)
                )
            )
        }
    }
}

/**
 * Flat, hollow, shadowless Triangle / Circle / Cross / Square action cluster.
 * Only the four geometric action buttons carry color — zero shadows, zero glows, zero base disc.
 */
@Composable
fun DualSenseActionCluster(
    trianglePressed: Boolean,
    circlePressed: Boolean,
    crossPressed: Boolean,
    squarePressed: Boolean,
    palette: ShellPalette,
    lightbarColor: Color,
    classicColors: Boolean,
    contentDescriptionText: String,
    onButtonChange: (GamepadButton, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeSetSnapshot = buildSet {
        if (trianglePressed) add(GamepadButton.TRIANGLE)
        if (circlePressed) add(GamepadButton.CIRCLE)
        if (crossPressed) add(GamepadButton.CROSS)
        if (squarePressed) add(GamepadButton.SQUARE)
    }

    Box(
        modifier = modifier
            .testTag("action_buttons_cluster")
            .semantics { contentDescription = contentDescriptionText }
            .pointerInput(Unit) {
                var currentlyPressed = emptySet<GamepadButton>()
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val s = minOf(w, h)
                        val cx = w * 0.5f
                        val cy = h * 0.5f
                        val offsetDist = s * 0.315f
                        val hitRadius = s * 0.255f

                        val centers = listOf(
                            GamepadButton.TRIANGLE to Offset(cx, cy - offsetDist),
                            GamepadButton.CIRCLE to Offset(cx + offsetDist, cy),
                            GamepadButton.CROSS to Offset(cx, cy + offsetDist),
                            GamepadButton.SQUARE to Offset(cx - offsetDist, cy)
                        )

                        val nextPressed = mutableSetOf<GamepadButton>()
                        for (change in event.changes) {
                            if (!change.pressed) continue
                            val pos = change.position
                            var hitAny = false
                            for ((btn, btnCenter) in centers) {
                                val dist = hypot(
                                    (pos.x - btnCenter.x).toDouble(),
                                    (pos.y - btnCenter.y).toDouble()
                                ).toFloat()
                                if (dist <= hitRadius) {
                                    nextPressed.add(btn)
                                    hitAny = true
                                }
                            }
                            if (hitAny) {
                                change.consume()
                            }
                        }

                        for (btn in listOf(
                            GamepadButton.TRIANGLE,
                            GamepadButton.CIRCLE,
                            GamepadButton.CROSS,
                            GamepadButton.SQUARE
                        )) {
                            val was = btn in currentlyPressed
                            val now = btn in nextPressed
                            if (was != now) {
                                onButtonChange(btn, now)
                            }
                        }
                        currentlyPressed = nextPressed
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val s = minOf(w, h)
            val cx = w * 0.5f
            val cy = h * 0.5f
            val offsetDist = s * 0.315f
            val btnRadius = s * 0.175f

            fun drawButton(
                center: Offset,
                button: GamepadButton,
                symbolColor: Color,
                drawSymbol: (Offset, Float, Color) -> Unit
            ) {
                val active = button in activeSetSnapshot
                val r = if (active) btnRadius * 0.93f else btnRadius
                val accentColor = if (classicColors) symbolColor else Color.White

                // Hollow flat button — only subtle flat fill on press, zero shadow, zero glow
                if (active) {
                    drawCircle(
                        color = accentColor.copy(alpha = 0.20f),
                        radius = r,
                        center = center
                    )
                }

                // Crisp flat ring border
                drawCircle(
                    color = if (active) accentColor else accentColor.copy(alpha = 0.72f),
                    radius = r,
                    center = center,
                    style = Stroke(width = if (active) 2.2.dp.toPx() else 1.35.dp.toPx())
                )

                drawSymbol(center, r * 0.48f, accentColor)
            }

            val strokeW = (s * 0.024f).coerceAtLeast(2.dp.toPx())

            // TRIANGLE (Top)
            drawButton(
                center = Offset(cx, cy - offsetDist),
                button = GamepadButton.TRIANGLE,
                symbolColor = if (classicColors) SymbolTriangleGreen else palette.monoSymbolColor
            ) { c, sr, col ->
                val p = Path().apply {
                    moveTo(c.x, c.y - sr * 0.98f)
                    lineTo(c.x + sr * 0.95f, c.y + sr * 0.78f)
                    lineTo(c.x - sr * 0.95f, c.y + sr * 0.78f)
                    close()
                }
                drawPath(p, col, style = Stroke(width = strokeW, join = StrokeJoin.Round))
            }

            // CIRCLE (Right)
            drawButton(
                center = Offset(cx + offsetDist, cy),
                button = GamepadButton.CIRCLE,
                symbolColor = if (classicColors) SymbolCircleRed else palette.monoSymbolColor
            ) { c, sr, col ->
                drawCircle(
                    color = col,
                    radius = sr * 0.86f,
                    center = c,
                    style = Stroke(width = strokeW)
                )
            }

            // CROSS (Bottom)
            drawButton(
                center = Offset(cx, cy + offsetDist),
                button = GamepadButton.CROSS,
                symbolColor = if (classicColors) SymbolCrossBlue else palette.monoSymbolColor
            ) { c, sr, col ->
                val d = sr * 0.78f
                drawLine(col, Offset(c.x - d, c.y - d), Offset(c.x + d, c.y + d), strokeWidth = strokeW, cap = StrokeCap.Round)
                drawLine(col, Offset(c.x + d, c.y - d), Offset(c.x - d, c.y + d), strokeWidth = strokeW, cap = StrokeCap.Round)
            }

            // SQUARE (Left)
            drawButton(
                center = Offset(cx - offsetDist, cy),
                button = GamepadButton.SQUARE,
                symbolColor = if (classicColors) SymbolSquarePink else palette.monoSymbolColor
            ) { c, sr, col ->
                val side = sr * 1.56f
                drawRoundRect(
                    color = col,
                    topLeft = Offset(c.x - side / 2f, c.y - side / 2f),
                    size = Size(side, side),
                    cornerRadius = CornerRadius(2.dp.toPx()),
                    style = Stroke(width = strokeW)
                )
            }
        }
    }
}
