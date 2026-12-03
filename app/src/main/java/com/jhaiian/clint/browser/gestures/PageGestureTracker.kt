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

    fun onTouchEvent(activity: MainActivity, ev: MotionEvent) {
        val ui = activity.uiState
        if (ui.isFullscreen || ui.searchOverlayOpen || ui.tabMenuFocusGroupId != null) {
            reset()
            return
        }
        when (ev.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                reset()
                if (!BrowserGestureSettings.isEnabled(activity)) return
                val density = activity.resources.displayMetrics.density
                triggerPx = BrowserGestureSettings.sensitivity(activity).triggerDp * density
                edgeZonePx = 28f * density
                edgeLeftAction = BrowserGestureSettings.actionFor(activity, GestureSlot.EDGE_LEFT)
                edgeRightAction = BrowserGestureSettings.actionFor(activity, GestureSlot.EDGE_RIGHT)
                val screenWidth = activity.resources.displayMetrics.widthPixels.toFloat()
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
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                edgeActive = false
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
            MotionEvent.ACTION_POINTER_UP, MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                reset()
            }
        }
    }

    private fun reset() {
        twoFingerActive = false
        twoFingerFired = false
        edgeActive = false
        edgeFired = false
        edgeSide = 0
    }
}
