package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.domain.GalleryFileFacts
import ru.vrstk.gallery.core.domain.GalleryOrder
import ru.vrstk.gallery.core.model.*
import kotlin.random.Random

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks + 1}" }; checks++ }
    fun photo(id: String, title: String) = PublicMedia(AssetId(id), title, MediaKind.PHOTO, 999L, emptySet())
    val a = photo("a", "Alpha")
    val b = photo("b", "Beta")
    val c = photo("c", "Gamma")
    val d = photo("d", "Alpha")
    val e = photo("e", "Delta")
    val items = listOf(c, b, d, a, e)
    val facts = mapOf(a.id to GalleryFileFacts(200, 300), b.id to GalleryFileFacts(100, 0),
        c.id to GalleryFileFacts(null, 500), d.id to GalleryFileFacts(200, 300),
        e.id to GalleryFileFacts(-1, -1), AssetId("outside") to GalleryFileFacts(1000, 1000))
    fun ordered(order: GalleryOrder) = order.arrange(items, facts).map { it.id.value }
    verify(ordered(GalleryOrder.NAME_ASC) == listOf("a","d","b","e","c"))
    verify(ordered(GalleryOrder.NAME_DESC) == listOf("c","e","b","a","d"))
    verify(ordered(GalleryOrder.MODIFIED_NEWEST) == listOf("a","d","b","e","c"))
    verify(ordered(GalleryOrder.MODIFIED_OLDEST) == listOf("b","a","d","e","c"))
    verify(ordered(GalleryOrder.SIZE_LARGEST) == listOf("c","a","d","b","e"))
    verify(ordered(GalleryOrder.SIZE_SMALLEST) == listOf("b","a","d","c","e"))
    verify(GalleryOrder.restore(null) == GalleryOrder.NAME_ASC)
    verify(GalleryOrder.restore("unknown") == GalleryOrder.NAME_ASC)
    val random = Random(20261216)
    val large = List(1442) { photo("id-$it", "Photo ${it % 77}") }
    val largeFacts = large.associate { it.id to GalleryFileFacts(random.nextLong(0,100), random.nextLong(0,100)) }
    for (order in GalleryOrder.entries) {
        verify(GalleryOrder.restore(order.name) == order)
        verify(order.arrange(emptyList(), facts).isEmpty())
        val result = order.arrange(large, largeFacts)
        verify(result.size == large.size && result.toSet() == large.toSet())
        verify(result == order.arrange(large.shuffled(random), largeFacts))
        verify(order.arrange(items, emptyMap()).toSet() == items.toSet())
    }
    println("GALLERY_ORDER_SMOKE_PASS: $checks checks")
}
