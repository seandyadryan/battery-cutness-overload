package com.deploydulupulangnanti.batterycutness

import kotlin.math.roundToInt

internal const val DefaultRightGapDp = 104
internal const val MaxRightGapDp = 144
internal data class BadgePlacement(val width: Int, val height: Int, val rightGap: Int, val offsetY: Int)

// Offsets are measured from the physical right edge, including on RTL devices.
// Camera and privacy bounds take priority over the user's preferred spacing.
internal fun placeBadge(
    screenWidth: Int, barHeight: Int, density: Float, obstacles: List<IntRange>,
    rightGapDp: Int = DefaultRightGapDp, safeRight: Int = 0
): BadgePlacement? {
    fun dp(value: Int) = (value * density).roundToInt()
    val width = dp(52)
    val height = minOf(barHeight, dp(24))
    val clearance = dp(4)
    val rightEdge = screenWidth - safeRight - clearance
    if (rightEdge < width) return null
    val target = rightEdge - dp(rightGapDp.coerceIn(0, MaxRightGapDp))
    val minLeft = screenWidth / 2 + clearance
    if (barHeight >= dp(18)) {
        val candidates = listOf(target) + obstacles.map { it.first - clearance }
        val right = candidates.filter { end ->
            end <= target && end - width >= minLeft &&
                obstacles.none { end + clearance > it.first && end - width - clearance <= it.last }
        }.maxOrNull()
        if (right != null) return BadgePlacement(width, height, screenWidth - right, (barHeight - height) / 2)
    }
    // A wide notch or very small display leaves no safe slot in the top row.
    // Keep the same compact badge just under the right corner, never in the middle.
    return BadgePlacement(width, dp(24), screenWidth - rightEdge, barHeight)
}
