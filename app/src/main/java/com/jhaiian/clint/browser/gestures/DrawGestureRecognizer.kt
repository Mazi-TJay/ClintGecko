package com.jhaiian.clint.browser.gestures

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class StrokePoint(val x: Float, val y: Float)

internal object DrawGestureRecognizer {

    fun recognize(points: List<StrokePoint>, density: Float, directPageMode: Boolean = false): DrawGestureShape? {
        if (points.size < 5) return null

        var minX = Float.MAX_VALUE
        var minY = Float.MAX_VALUE
        var maxX = -Float.MAX_VALUE
        var maxY = -Float.MAX_VALUE
        var pathLen = 0f

        for (i in points.indices) {
            val p = points[i]
            if (p.x < minX) minX = p.x
            if (p.y < minY) minY = p.y
            if (p.x > maxX) maxX = p.x
            if (p.y > maxY) maxY = p.y
            if (i > 0) {
                pathLen += hypot((p.x - points[i - 1].x).toDouble(), (p.y - points[i - 1].y).toDouble()).toFloat()
            }
        }

        val bboxW = maxX - minX
        val bboxH = maxY - minY
        val bboxDiag = hypot(bboxW.toDouble(), bboxH.toDouble()).toFloat()
        if (pathLen < 44f * density || bboxDiag < 36f * density) return null
        if (directPageMode && bboxW < 40f * density) return null

        // 1. Circle (O) check: closed or nearly-closed loop with >= 210 deg cumulative turn
        val start = points.first()
        val end = points.last()
        val startEndDist = hypot((end.x - start.x).toDouble(), (end.y - start.y).toDouble()).toFloat()
        val aspect = if (max(bboxW, bboxH) > 1f) min(bboxW, bboxH) / max(bboxW, bboxH) else 0f
        if (startEndDist < bboxDiag * 0.48f && pathLen > bboxDiag * 2.2f && aspect >= 0.42f) {
            val totalTurnDeg = cumulativeSignedTurnDegrees(points, max(6f * density, bboxDiag * 0.05f))
            if (abs(totalTurnDeg) >= 210f) {
                return DrawGestureShape.CIRCLE
            }
        }

        // 2. Simplify polyline via Ramer-Douglas-Peucker
        val simplified = rdp(points, bboxDiag * 0.13f)
        val merged = mergeCollinear(simplified, 34f)
        val segs = buildDominantSegments(merged, pathLen * 0.14f)

        if (segs.size == 2) {
            val (ux1, uy1) = segs[0]
            val (ux2, uy2) = segs[1]

            // Chevrons (<, >, ^, v)
            if (ux1 < -0.25f && ux2 > 0.25f && uy1 * uy2 < 0f && abs(uy1) > 0.20f && abs(uy2) > 0.20f) {
                return DrawGestureShape.CHEVRON_LEFT
            }
            if (ux1 > 0.25f && ux2 < -0.25f && uy1 * uy2 < 0f && abs(uy1) > 0.20f && abs(uy2) > 0.20f) {
                return DrawGestureShape.CHEVRON_RIGHT
            }
            val minVertHoriz = if (directPageMode) 0.30f else 0.20f
            if (uy1 < -0.25f && uy2 > 0.25f && ux1 * ux2 > 0f && abs(ux1) > minVertHoriz && abs(ux2) > minVertHoriz) {
                return DrawGestureShape.CHEVRON_UP
            }
            if (uy1 > 0.25f && uy2 < -0.25f && ux1 * ux2 > 0f && abs(ux1) > minVertHoriz && abs(ux2) > minVertHoriz) {
                return DrawGestureShape.CHEVRON_DOWN
            }

            // Right-angle L-family shapes
            if (uy1 > 0.65f && ux2 > 0.65f) return DrawGestureShape.SHAPE_L
            if (uy1 > 0.65f && ux2 < -0.65f) return DrawGestureShape.SHAPE_REV_L
            if (uy1 < -0.65f && ux2 > 0.65f) return DrawGestureShape.SHAPE_UP_RIGHT
            if (uy1 < -0.65f && ux2 < -0.65f) return DrawGestureShape.SHAPE_UP_LEFT
        } else if (segs.size == 3) {
            val (ux1, _) = segs[0]
            val (ux2, uy2) = segs[1]
            val (ux3, _) = segs[2]
            if (ux1 > 0.55f && ux2 < -0.25f && uy2 > 0.25f && ux3 > 0.55f) {
                return DrawGestureShape.ZIGZAG_Z
            }
        }

        return null
    }

    private fun cumulativeSignedTurnDegrees(points: List<StrokePoint>, minStep: Float): Float {
        val sampled = ArrayList<StrokePoint>(points.size)
        sampled.add(points[0])
        var last = points[0]
        for (i in 1 until points.size) {
            val p = points[i]
            if (hypot((p.x - last.x).toDouble(), (p.y - last.y).toDouble()) >= minStep) {
                sampled.add(p)
                last = p
            }
        }
        if (sampled.size < 4) return 0f
        var total = 0.0
        var prevAngle = atan2((sampled[1].y - sampled[0].y).toDouble(), (sampled[1].x - sampled[0].x).toDouble())
        for (i in 2 until sampled.size) {
            val angle = atan2((sampled[i].y - sampled[i - 1].y).toDouble(), (sampled[i].x - sampled[i - 1].x).toDouble())
            var diff = angle - prevAngle
            while (diff > PI) diff -= 2.0 * PI
            while (diff < -PI) diff += 2.0 * PI
            total += diff
            prevAngle = angle
        }
        return Math.toDegrees(total).toFloat()
    }

    private fun rdp(points: List<StrokePoint>, epsilon: Float): List<StrokePoint> {
        if (points.size <= 2) return points
        var maxDist = 0f
        var index = 0
        val start = points.first()
        val end = points.last()
        for (i in 1 until points.lastIndex) {
            val d = pointToSegmentDist(points[i], start, end)
            if (d > maxDist) {
                maxDist = d
                index = i
            }
        }
        return if (maxDist > epsilon) {
            val left = rdp(points.subList(0, index + 1), epsilon)
            val right = rdp(points.subList(index, points.size), epsilon)
            left.dropLast(1) + right
        } else {
            listOf(start, end)
        }
    }

    private fun pointToSegmentDist(p: StrokePoint, a: StrokePoint, b: StrokePoint): Float {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val lenSq = dx * dx + dy * dy
        if (lenSq < 1e-4f) return hypot((p.x - a.x).toDouble(), (p.y - a.y).toDouble()).toFloat()
        val t = (((p.x - a.x) * dx + (p.y - a.y) * dy) / lenSq).coerceIn(0f, 1f)
        val projX = a.x + t * dx
        val projY = a.y + t * dy
        return hypot((p.x - projX).toDouble(), (p.y - projY).toDouble()).toFloat()
    }

    private fun mergeCollinear(points: List<StrokePoint>, maxAngleDeg: Float): List<StrokePoint> {
        if (points.size <= 2) return points
        val out = ArrayList<StrokePoint>(points.size)
        out.add(points[0])
        for (i in 1 until points.lastIndex) {
            val a = out.last()
            val b = points[i]
            val c = points[i + 1]
            val vx1 = b.x - a.x
            val vy1 = b.y - a.y
            val vx2 = c.x - b.x
            val vy2 = c.y - b.y
            val l1 = hypot(vx1.toDouble(), vy1.toDouble())
            val l2 = hypot(vx2.toDouble(), vy2.toDouble())
            if (l1 < 1e-3 || l2 < 1e-3) continue
            val cosAngle = ((vx1 * vx2 + vy1 * vy2) / (l1 * l2)).coerceIn(-1.0, 1.0)
            val angleDeg = Math.toDegrees(acos(cosAngle)).toFloat()
            if (angleDeg >= maxAngleDeg) {
                out.add(b)
            }
        }
        out.add(points.last())
        return out
    }

    private fun buildDominantSegments(points: List<StrokePoint>, minLen: Float): List<Pair<Float, Float>> {
        val segs = ArrayList<Pair<Float, Float>>()
        for (i in 1 until points.size) {
            val dx = points[i].x - points[i - 1].x
            val dy = points[i].y - points[i - 1].y
            val len = hypot(dx.toDouble(), dy.toDouble()).toFloat()
            if (len >= minLen) {
                segs.add((dx / len) to (dy / len))
            }
        }
        return segs
    }
}
