package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.AssetId

/** Bounded preview work. Already-attempted IDs belong to one authorized projection. */
object PreviewWorkPolicy {
    fun thumbnailEdge(viewport: Int, limit: Int): Int {
        require(limit in 32..768)
        val requested = viewport.coerceIn(32, limit)
        return (((requested + 31) / 32) * 32).coerceAtMost(limit)
    }

    /** Early small batch, then bounded batches. Preserve supplied gallery ordering. */
    fun aspectBatches(ordered: List<AssetId>, attempted: Set<AssetId>): Sequence<List<AssetId>> = sequence {
        val pending = ordered.filterNot { it in attempted }
        var offset = 0
        while (offset < pending.size) {
            val end = minOf(pending.size, offset + if (offset == 0) 24 else 128)
            yield(pending.subList(offset, end))
            offset = end
        }
    }
}
