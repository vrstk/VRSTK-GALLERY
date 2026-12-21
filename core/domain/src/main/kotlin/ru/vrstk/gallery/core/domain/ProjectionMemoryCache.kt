package ru.vrstk.gallery.core.domain

// One instance per authorized projection. Never reuse across refresh or roots.
// This bounds retained references, not total process memory. Callers must check
// actual authorization/freshness before lookup and publication. Eviction must
// not recycle a value that may still be in use by a renderer.
class ProjectionMemoryCache<K : Any, V : Any>(
    private val maxEntries: Int,
    private val maxWeight: Long,
    private val weightOf: (V) -> Long
) {
    init { require(maxEntries > 0 && maxWeight > 0) }
    private data class Entry<V>(val value: V, val weight: Long)
    private val entries = LinkedHashMap<K, Entry<V>>(16, 0.75f, true)
    private var weight = 0L
    private var closed = false

    @Synchronized fun get(key: K): V? = if (closed) null else entries[key]?.value

    @Synchronized fun put(key: K, value: V): Boolean {
        if (closed) return false
        val cost = weightOf(value)
        if (cost !in 1..maxWeight) return false
        entries.remove(key)?.let { weight -= it.weight }
        // Subtraction avoids overflow even for Long.MAX_VALUE budgets.
        while (entries.size >= maxEntries || weight > maxWeight - cost) {
            val iterator = entries.entries.iterator()
            val oldest = iterator.next()
            weight -= oldest.value.weight
            iterator.remove()
        }
        entries[key] = Entry(value, cost)
        weight += cost
        return true
    }

    @Synchronized fun remove(key: K): Boolean {
        val removed = entries.remove(key) ?: return false
        weight -= removed.weight
        return true
    }

    @Synchronized fun clear() { entries.clear(); weight = 0L }

    @Synchronized fun close() { closed = true; clear() }

    @Synchronized fun size(): Int = entries.size
    @Synchronized fun retainedWeight(): Long = weight
}
