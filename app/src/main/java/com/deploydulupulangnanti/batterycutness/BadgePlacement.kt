package com.deploydulupulangnanti.batterycutness

import kotlin.math.roundToInt

internal data class BadgePlacement(val width: Int, val height: Int, val offsetX: Int, val offsetY: Int)

// Android exposes the camera bounds but not the positions of individual status icons.
// Reserve both ends of the row and use the regular strip if no central gap fits.
internal fun placeBadge(
    screenWidth: Int, barHeight: Int, density: Float, topCutouts: List<IntRange>
): BadgePlacement? {
    fun dp(value: Int) = (value * density).roundToInt()
    if (barHeight < dp(18)) return null
    val width = dp(56)
    val height = minOf(barHeight, dp(26))
    val margin = maxOf(dp(96), screenWidth / 4)
    val centered = (screenWidth - width) / 2
    val gap = dp(4)
    val candidates = listOf(centered) + topCutouts.flatMap {
        listOf(it.last + 1 + gap, it.first - gap - width)
    }
    val left = candidates.filter { x ->
        x >= margin && x + width <= screenWidth - margin &&
            topCutouts.none { x + width + gap > it.first && x - gap <= it.last }
    }.minByOrNull { kotlin.math.abs(it - centered) } ?: return null
    return BadgePlacement(width, height, left - centered, (barHeight - height) / 2)
}
