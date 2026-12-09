package com.jhaiian.clint.browser.gestures

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jhaiian.clint.browser.MainActivity
import com.jhaiian.clint.ui.theme.LocalClintColors
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
internal fun DrawGestureOverlay(
    activity: MainActivity,
    visible: Boolean,
    modifier: Modifier = Modifier
) {
    val refreshKey = activity.uiState.homepageRefresh
    val enabled = remember(refreshKey) { BrowserGestureSettings.isEnabled(activity) }
    val mode = remember(refreshKey) { BrowserGestureSettings.drawTriggerMode(activity) }
    if (!visible || !enabled || mode == DrawTriggerMode.OFF) return

    val colors = LocalClintColors.current
    val density = LocalDensity.current.density

    var handleYFrac by remember(refreshKey) { mutableFloatStateOf(BrowserGestureSettings.handleYFrac(activity)) }
    var handleRight by remember(refreshKey) { mutableStateOf(BrowserGestureSettings.isHandleRight(activity)) }

    var isDrawing by remember { mutableStateOf(false) }
    var isRepositioning by remember { mutableStateOf(false) }
    var previewText by remember { mutableStateOf<String?>(null) }
    val strokePoints = remember { mutableStateListOf<StrokePoint>() }
    var strokeTick by remember { mutableIntStateOf(0) }

    fun updatePreview() {
        val shape = DrawGestureRecognizer.recognize(strokePoints, density)
        previewText = if (shape != null) {
            val action = BrowserGestureSettings.drawActionFor(activity, shape)
            if (action == GestureAction.NONE) "${shape.symbol}  Unassigned" else "${shape.symbol}  ${action.label}"
        } else {
            null
        }
    }

    fun finishStroke() {
        val shape = DrawGestureRecognizer.recognize(strokePoints, density)
        strokePoints.clear()
        isDrawing = false
        previewText = null
        if (shape != null) {
            val action = BrowserGestureSettings.drawActionFor(activity, shape)
            if (action != GestureAction.NONE) {
                activity.executeBrowserGesture(action)
            }
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val rootWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val rootHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)

        // Full-screen drawing canvas + live preview pill while drawing
        if (isDrawing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.20f))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    strokeTick // subscribe to point updates
                    if (strokePoints.size >= 2) {
                        val path = Path().apply {
                            moveTo(strokePoints[0].x, strokePoints[0].y)
                            for (i in 1 until strokePoints.size - 1) {
                                val midX = (strokePoints[i].x + strokePoints[i + 1].x) * 0.5f
                                val midY = (strokePoints[i].y + strokePoints[i + 1].y) * 0.5f
                                quadraticTo(strokePoints[i].x, strokePoints[i].y, midX, midY)
                            }
                            val last = strokePoints.last()
                            lineTo(last.x, last.y)
                        }
                        drawPath(
                            path = path,
                            color = colors.primary.copy(alpha = 0.28f),
                            style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                        drawPath(
                            path = path,
                            color = colors.primary,
                            style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }

                val showFeedback = BrowserGestureSettings.isShowFeedback(activity)
                val label = previewText
                if (showFeedback && label != null) {
                    Surface(
                        color = colors.popupBackground.copy(alpha = 0.94f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.7f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 64.dp)
                    ) {
                        Text(
                            text = label,
                            color = colors.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Edge draw strips (when EDGE_DRAW or BOTH)
        if (mode == DrawTriggerMode.EDGE_DRAW || mode == DrawTriggerMode.BOTH) {
            listOf(true, false).forEach { isRightEdge ->
                var stripRootX by remember { mutableFloatStateOf(0f) }
                var stripRootY by remember { mutableFloatStateOf(0f) }
                Box(
                    modifier = Modifier
                        .align(if (isRightEdge) Alignment.CenterEnd else Alignment.CenterStart)
                        .width(18.dp)
                        .fillMaxHeight(0.45f)
                        .onGloballyPositioned { coords ->
                            val pos = coords.positionInRoot()
                            stripRootX = pos.x
                            stripRootY = pos.y
                        }
                        .pointerInput(isRightEdge, density) {
                            val startSlop = 10f * density
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val downX = stripRootX + down.position.x
                                val downY = stripRootY + down.position.y
                                var started = false
                                var moveCount = 0
                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (started) finishStroke()
                                        break
                                    }
                                    val curX = stripRootX + change.position.x
                                    val curY = stripRootY + change.position.y
                                    if (!started) {
                                        if (hypot((curX - downX).toDouble(), (curY - downY).toDouble()) > startSlop) {
                                            started = true
                                            isDrawing = true
                                            strokePoints.clear()
                                            strokePoints.add(StrokePoint(downX, downY))
                                            strokePoints.add(StrokePoint(curX, curY))
                                            strokeTick++
                                            change.consume()
                                        }
                                    } else {
                                        strokePoints.add(StrokePoint(curX, curY))
                                        strokeTick++
                                        moveCount++
                                        if (moveCount % 4 == 0) updatePreview()
                                        change.consume()
                                    }
                                }
                            }
                        }
                )
            }
        }

        // Floating Draw Handle (when FLOATING_HANDLE or BOTH)
        if (mode == DrawTriggerMode.FLOATING_HANDLE || mode == DrawTriggerMode.BOTH) {
            val handleWidthPx = (24f * density).roundToInt()
            val handleHeightPx = (54f * density).roundToInt()
            val xOffset = if (handleRight) (rootWidthPx - handleWidthPx).roundToInt() else 0
            val yOffset = (rootHeightPx * handleYFrac - handleHeightPx / 2f)
                .roundToInt()
                .coerceIn((rootHeightPx * 0.14f).roundToInt(), (rootHeightPx * 0.82f).roundToInt())

            val pillShape = if (handleRight) {
                RoundedCornerShape(topStart = 14.dp, bottomStart = 14.dp)
            } else {
                RoundedCornerShape(topEnd = 14.dp, bottomEnd = 14.dp)
            }

            Surface(
                color = colors.popupBackground.copy(alpha = if (isRepositioning) 0.95f else 0.72f),
                shape = pillShape,
                border = BorderStroke(
                    width = if (isRepositioning) 1.5.dp else 1.dp,
                    color = colors.primary.copy(alpha = if (isRepositioning) 0.95f else 0.55f)
                ),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .offset { IntOffset(xOffset, yOffset) }
                    .width(24.dp)
                    .height(54.dp)
                    .pointerInput(handleRight, handleYFrac, density) {
                        val startSlop = 10f * density
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downTime = System.currentTimeMillis()
                            val baseX = xOffset.toFloat()
                            val baseY = yOffset.toFloat()
                            val downX = baseX + down.position.x
                            val downY = baseY + down.position.y
                            var startedDrawing = false
                            var repositioning = false
                            var moveCount = 0

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!change.pressed) {
                                    if (startedDrawing) {
                                        finishStroke()
                                    } else if (repositioning) {
                                        isRepositioning = false
                                        BrowserGestureSettings.saveHandlePosition(activity, handleYFrac, handleRight)
                                    }
                                    break
                                }
                                val curX = baseX + change.position.x
                                val curY = baseY + change.position.y
                                val dist = hypot((curX - downX).toDouble(), (curY - downY).toDouble()).toFloat()

                                if (!startedDrawing && !repositioning) {
                                    val elapsed = System.currentTimeMillis() - downTime
                                    if (elapsed >= 380L && dist < startSlop * 1.6f) {
                                        repositioning = true
                                        isRepositioning = true
                                        if (BrowserGestureSettings.isHaptic(activity)) {
                                            activity.window.decorView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                        }
                                        change.consume()
                                    } else if (dist > startSlop) {
                                        startedDrawing = true
                                        isDrawing = true
                                        strokePoints.clear()
                                        strokePoints.add(StrokePoint(downX, downY))
                                        strokePoints.add(StrokePoint(curX, curY))
                                        strokeTick++
                                        change.consume()
                                    }
                                } else if (repositioning) {
                                    handleYFrac = (curY / rootHeightPx).coerceIn(0.18f, 0.78f)
                                    handleRight = curX >= rootWidthPx * 0.5f
                                    change.consume()
                                } else {
                                    strokePoints.add(StrokePoint(curX, curY))
                                    strokeTick++
                                    moveCount++
                                    if (moveCount % 4 == 0) updatePreview()
                                    change.consume()
                                }
                            }
                        }
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Gesture,
                        contentDescription = "Draw gesture handle",
                        tint = colors.primary,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
