package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.AssetId

fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value) { "check ${checks + 1}" }; checks++ }
    val policy = PreviewWorkPolicy
    for (limit in listOf(256, 384, 512, 768)) {
        for (size in 1..1600) {
            val edge = policy.thumbnailEdge(size, limit)
            verify(edge in 32..limit)
            verify(edge >= size.coerceIn(32, limit))
            verify(edge - size.coerceIn(32, limit) < 32)
        }
    }
    verify(policy.thumbnailEdge(Int.MAX_VALUE, 768) == 768)
    verify(policy.thumbnailEdge(0, 256) == 32)
    verify(policy.aspectBatches(emptyList(), emptySet()).none())
    val ordered = List(10_000) { AssetId("fixture-$it") }.reversed()
    val batches = policy.aspectBatches(ordered, emptySet()).toList()
    verify(batches.first().size == 24)
    verify(batches.drop(1).all { it.size in 1..128 })
    verify(batches.flatten() == ordered)
    val attempted = batches.take(3).flatten().toSet()
    val resumed = policy.aspectBatches(ordered.asReversed(), attempted).flatten().toList()
    verify(resumed == ordered.asReversed().filterNot { it in attempted })
    verify(resumed.toSet().intersect(attempted).isEmpty())
    verify(policy.aspectBatches(ordered, ordered.toSet()).none())

    // Unknown ratios still lay out every item; later partial batches retain exact
    // gallery ordering and positive, bounded cells even for failed metadata probes.
    val ratios = mutableMapOf<AssetId, Double>()
    fun checkLayout() {
        val rows = JustifiedLayout.rows(ordered.map { ratios[it] }, 1080, 280, 6)
        var next = 0
        for (row in rows) {
            verify(row.first == next && row.widths.all { it > 0 })
            verify(row.widths.sum() + 6 * (row.widths.size - 1) <= 1080)
            next += row.widths.size
        }
        verify(next == ordered.size)
    }
    checkLayout()
    for (batch in batches.take(3)) {
        batch.forEachIndexed { index, id ->
            if (index % 7 != 0) ratios[id] = if (index % 2 == 0) 0.6 else 1.8
        }
        checkLayout()
    }
    println("PREVIEW_WORK_POLICY_SMOKE_PASS: $checks checks")
}
