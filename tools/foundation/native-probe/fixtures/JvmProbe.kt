package ru.vrstk.foundation.probe

// Synthetic fixture only; not part of any application source set.
data class ProbeItem(val id: Long, val title: String)

fun normalize(items: List<ProbeItem>): List<ProbeItem> =
    items.distinctBy { it.id }.sortedBy { it.id }

fun main() {
    val result = normalize(listOf(ProbeItem(2, "B"), ProbeItem(1, "A"), ProbeItem(2, "duplicate")))
    check(result == listOf(ProbeItem(1, "A"), ProbeItem(2, "B")))
    println("JVM_PROBE_PASS")
}
