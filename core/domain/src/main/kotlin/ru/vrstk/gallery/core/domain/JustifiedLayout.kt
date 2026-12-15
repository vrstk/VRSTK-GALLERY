package ru.vrstk.gallery.core.domain

import kotlin.math.abs
import kotlin.math.roundToInt

/** Pure pixel layout. Missing or extreme ratios get bounded fit cells, never cropped by this engine. */
object JustifiedLayout {
    data class Row(val first: Int, val widths: List<Int>, val height: Int, val filled: Boolean)

    fun rows(ratios: List<Double?>, width: Int, targetHeight: Int, gap: Int): List<Row> {
        require(width in 1..100_000 && targetHeight in 1..100_000 && gap in 0..width)
        val result = ArrayList<Row>()
        var first = 0
        while (first < ratios.size) {
            var end = first
            var sum = 0.0
            while (end < ratios.size) {
                val ratio = ratios[end]?.takeIf { it.isFinite() && it > 0 }?.coerceIn(0.25, 4.0) ?: 1.0
                val count = end - first + 1
                val available = width.toLong() - gap.toLong() * (count - 1)
                if (available < count || count > 32) break
                val nextSum = sum + ratio
                val nextHeight = available / nextSum
                if (count > 1 && nextHeight < targetHeight) {
                    val previousHeight = (available + gap) / sum
                    if (abs(previousHeight - targetHeight) <= abs(nextHeight - targetHeight)) break
                }
                sum = nextSum
                end++
                if (nextHeight <= targetHeight) break
            }
            check(end > first)
            val count = end - first
            val available = width - gap * (count - 1)
            val cellRatios = (first until end).map { i ->
                ratios[i]?.takeIf { it.isFinite() && it > 0 }?.coerceIn(0.25, 4.0) ?: 1.0
            }
            val idealHeight = available / sum
            val fill = end < ratios.size || idealHeight <= targetHeight
            val height = minOf(idealHeight, if (fill) targetHeight * 1.5 else targetHeight.toDouble())
                .roundToInt().coerceAtLeast(1)
            val used = if (fill && idealHeight <= targetHeight * 1.5) available
                else (sum * height).roundToInt().coerceIn(count, available)
            var cumulative = 0.0
            var assigned = 0
            val widths = cellRatios.mapIndexed { i, r ->
                cumulative += r
                val remaining = count - i - 1
                val boundary = if (remaining == 0) used else
                    (used * cumulative / sum).roundToInt().coerceIn(assigned + 1, used - remaining)
                (boundary - assigned).also { assigned = boundary }
            }
            result.add(Row(first, widths, height, used == available))
            first = end
        }
        return result
    }
}
