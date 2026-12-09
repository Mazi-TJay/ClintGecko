package com.jhaiian.clint.browser.gestures

import android.view.MotionEvent
import com.jhaiian.clint.browser.MainActivity
import kotlin.math.abs
import kotlin.math.hypot

internal class PageGestureTracker {
    private var triggerPx = 180f
    private var edgeZonePx = 72f
    private var twoFingerActive = false
    private var twoFingerFired = false
    private var id0 = -1
    private var id1 = -1
    private var startX0 = 0f
    private var startY0 = 0f
    private var startX1 = 0f
    private var startY1 = 0f
    private var startSpan = 0f

    private var edgeActive = false
    private var edgeFired = false
    private var edgeSide = 0
    private var edgeStartX = 0f
    private var edgeStartY = 0f
    private var edgeLeftAction = GestureAction.NONE
    private var edgeRightAction = GestureAction.NONE

    private var directRecording = false
    private var directStartTime = 0L
    private var directDensity = 1f
    private var directMoveCount = 0
    private val directPoints = ArrayList<StrokePoint>(64)

    fun onTouchEvent(activity: MainActivity, ev: MotionEvent) {
        val ui = activity.uiState
        if (ui.isFullscreen || ui.searchOverlayOpen || ui.tabMenuFocusGroupId != null) {
            reset(activity)
            return
        }
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                reset(activity)
                if (!BrowserGestureSettings.isEnabled(activity)) return
                val dm = activity.resources.displayMetrics
                val density = dm.density
                directDensity = density
                triggerPx = BrowserGestureSettings.sensitivity(activity).triggerDp * density
                edgeZonePx = 28f * density
                edgeLeftAction = BrowserGestureSettings.actionFor(activity, GestureSlot.EDGE_LEFT)
                edgeRightAction = BrowserGestureSettings.actionFor(activity, GestureSlot.EDGE_RIGHT)
                val screenWidth = dm.widthPixels.toFloat()
                val screenHeight = dm.heightPixels.toFloat()

                if (ev.x <= edgeZonePx && edgeLeftAction != GestureAction.NONE) {
                    edgeActive = true
                    edgeSide = -1
                    edgeStartX = ev.x
                    edgeStartY = ev.y
                } else if (ev.x >= screenWidth - edgeZonePx && edgeRightAction != GestureAction.NONE) {
                    edgeActive = true
                    edgeSide = 1
                    edgeStartX = ev.x
                    edgeStartY = ev.y
                }

                val drawMode = BrowserGestureSettings.drawTriggerMode(activity)
                val allowDirect = drawMode == DrawTriggerMode.DIRECT_PAGE || drawMode == DrawTriggerMode.BOTH
                val inSafePageZone = !ui.isHomePage &&
                    ev.y >= 88f * density && ev.y <= screenHeight - 96f * density &&
                    ev.x >= 24f * density && ev.x <= screenWidth - 24f * density
                if (allowDirect && inSafePageZone) {
                    directRecording = true
                    directStartTime = System.currentTimeMillis()
                    directMoveCount = 0
                    directPoints.clear()
                    directPoints.add(StrokePoint(ev.x, ev.y))
                }
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                edgeActive = false
                if (directRecording) {
                    directRecording = false
                    clearDirectDraw(activity)
                }
                if (!BrowserGestureSettings.isEnabled(activity)) return
                if (ev.pointerCount == 2) {
                    val density = activity.resources.displayMetrics.density
                    triggerPx = BrowserGestureSettings.sensitivity(activity).triggerDp * density
                    id0 = ev.getPointerId(0)
                    id1 = ev.getPointerId(1)
                    startX0 = ev.getX(0)
                    startY0 = ev.getY(0)
                    startX1 = ev.getX(1)
                    startY1 = ev.getY(1)
                    startSpan = hypot((startX1 - startX0).toDouble(), (startY1 - startY0).toDouble()).toFloat()
                    twoFingerActive = true
                    twoFingerFired = false
                } else {
                    twoFingerActive = false
                }
            }
            MotionEvent.ACTION_MOVE -> {
                if (directRecording && ev.pointerCount == 1) {
                    if (System.currentTimeMillis() - directStartTime > 1600L) {
                        directRecording = false
                        clearDirectDraw(activity)
                    } else {
                        val last = directPoints.lastOrNull()
                        val minStep = 4f * directDensity
                        if (last == null || hypot((ev.x - last.x).toDouble(), (ev.y - last.y).toDouble()) >= minStep) {
                            directPoints.add(StrokePoint(ev.x, ev.y))
                            directMoveCount++
                            if (directPoints.size >= 6 && directMoveCount % 3 == 0) {
                                val shape = DrawGestureRecognizer.recognize(directPoints, directDensity, directPageMode = true)
                                val action = if (shape != null) BrowserGestureSettings.drawActionFor(activity, shape) else GestureAction.NONE
                                if (shape != null && action != GestureAction.NONE) {
                                    ui.drawActive = true
                                    ui.drawStrokePoints = directPoints.toList()
                                    ui.drawPreviewText = "${shape.symbol}  ${action.label}"
                                } else if (ui.drawActive) {
                                    ui.drawStrokePoints = directPoints.toList()
                                    ui.drawPreviewText = null
                                }
                            } else if (ui.drawActive) {
                                ui.drawStrokePoints = directPoints.toList()
                            }
                        }
                    }
                }
                if (twoFingerActive && !twoFingerFired && ev.pointerCount == 2) {
                    val idx0 = ev.findPointerIndex(id0)
                    val idx1 = ev.findPointerIndex(id1)
                    if (idx0 < 0 || idx1 < 0) {
                        twoFingerActive = false
                        return
                    }
                    val x0 = ev.getX(idx0)
                    val y0 = ev.getY(idx0)
                    val x1 = ev.getX(idx1)
                    val y1 = ev.getY(idx1)
                    val curSpan = hypot((x1 - x0).toDouble(), (y1 - y0).toDouble()).toFloat()
                    if (abs(curSpan - startSpan) > triggerPx * 0.65f) {
                        twoFingerActive = false
                        return
                    }
                    val dx0 = x0 - startX0
                    val dy0 = y0 - startY0
                    val dx1 = x1 - startX1
                    val dy1 = y1 - startY1
                    val avgDx = (dx0 + dx1) * 0.5f
                    val avgDy = (dy0 + dy1) * 0.5f
                    val absDx = abs(avgDx)
                    val absDy = abs(avgDy)
                    val slot = when {
                        absDx > triggerPx && absDx > absDy * 1.35f && dx0 * dx1 > 0f ->
                            if (avgDx < 0f) GestureSlot.TWO_FINGER_LEFT else GestureSlot.TWO_FINGER_RIGHT
                        absDy > triggerPx && absDy > absDx * 1.35f && dy0 * dy1 > 0f ->
                            if (avgDy < 0f) GestureSlot.TWO_FINGER_UP else GestureSlot.TWO_FINGER_DOWN
                        else -> null
                    }
                    if (slot != null) {
                        val action = BrowserGestureSettings.actionFor(activity, slot)
                        if (action != GestureAction.NONE) {
                            twoFingerFired = true
                            activity.executeBrowserGesture(action)
                        }
                    }
                } else if (edgeActive && !edgeFired && ev.pointerCount == 1) {
                    val dx = ev.x - edgeStartX
                    val dy = ev.y - edgeStartY
                    if (abs(dy) > triggerPx * 0.8f && abs(dy) > abs(dx)) {
                        edgeActive = false
                        return
                    }
                    if (edgeSide == -1 && dx > triggerPx && dx > abs(dy) * 1.4f) {
                        edgeFired = true
                        activity.executeBrowserGesture(edgeLeftAction)
                    } else if (edgeSide == 1 && dx < -triggerPx && -dx > abs(dy) * 1.4f) {
                        edgeFired = true
                        activity.executeBrowserGesture(edgeRightAction)
                    }
                }
            }
            MotionEvent.ACTION_UP -> {
                if (directRecording && System.currentTimeMillis() - directStartTime <= 1800L) {
                    val shape = DrawGestureRecognizer.recognize(directPoints, directDensity, directPageMode = true)
                    if (shape != null) {
                        val action = BrowserGestureSettings.drawActionFor(activity, shape)
                        if (action != GestureAction.NONE) {
                            activity.executeBrowserGesture(action)
                        }
                    }
                }
                reset(activity)
            }
            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_CANCEL -> {
                reset(activity)
            }
        }
    }

    private fun clearDirectDraw(activity: MainActivity) {
        directPoints.clear()
        val ui = activity.uiState
        if (ui.drawActive || ui.drawStrokePoints.isNotEmpty() || ui.drawPreviewText != null) {
            ui.drawActive = false
            ui.drawStrokePoints = emptyList()
            ui.drawPreviewText = null
        }
    }

    private fun reset(activity: MainActivity) {
        twoFingerActive = false
        twoFingerFired = false
        edgeActive = false
        edgeFired = false
        edgeSide = 0
        directRecording = false
        clearDirectDraw(activity)
    }
}
