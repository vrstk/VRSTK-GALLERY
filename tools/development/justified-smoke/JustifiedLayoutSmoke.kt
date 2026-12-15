package ru.vrstk.gallery.core.domain

import kotlin.random.Random

fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value) { "check ${checks + 1}" }; checks++ }
    fun inspect(ratios: List<Double?>, width: Int, target: Int, gap: Int) {
        val rows = JustifiedLayout.rows(ratios, width, target, gap)
        var cursor = 0
        for (row in rows) {
            verify(row.first == cursor)
            verify(row.widths.isNotEmpty() && row.widths.all { it > 0 })
            verify(row.height in 1..(target * 1.5).toInt().coerceAtLeast(1) + 1)
            val occupied = row.widths.sum() + gap * (row.widths.size - 1)
            verify(occupied <= width)
            verify(row.filled == (occupied == width))
            cursor += row.widths.size
        }
        verify(cursor == ratios.size)
        verify(rows == JustifiedLayout.rows(ratios, width, target, gap))
    }
    verify(JustifiedLayout.rows(emptyList(), 360, 120, 3).isEmpty())
    val last = JustifiedLayout.rows(listOf(1.0), 360, 120, 3).single()
    verify(last.height == 120 && last.widths == listOf(120) && !last.filled)
    val mixed = JustifiedLayout.rows(listOf(2.0, 1.0), 303, 100, 3).single()
    verify(mixed.widths == listOf(200, 100) && mixed.height == 100 && mixed.filled)
    inspect(listOf(null, 0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY, 0.0001, 10000.0), 360, 100, 3)
    inspect(List(1442) { listOf(0.5, 1.0, 1.5, 2.0, null)[it % 5] }, 1080, 280, 6)
    inspect(List(2000) { 0.5 }, 1, 1, 1)
    val random = Random(20261215)
    repeat(200) {
        val width = random.nextInt(1, 1800)
        inspect(List(random.nextInt(0, 100)) { random.nextDouble(0.01, 10.0) }, width,
            random.nextInt(1, 600), random.nextInt(0, minOf(width, 10) + 1))
    }
    verify(runCatching { JustifiedLayout.rows(listOf(1.0), 0, 100, 3) }.isFailure)
    println("JUSTIFIED_LAYOUT_SMOKE_PASS: $checks checks")
}
