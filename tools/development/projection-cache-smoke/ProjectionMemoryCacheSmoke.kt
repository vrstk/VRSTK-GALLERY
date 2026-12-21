package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.domain.ProjectionMemoryCache
import kotlin.concurrent.thread
import kotlin.random.Random

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks + 1}" }; checks++ }
    val cache = ProjectionMemoryCache<String, Long>(3, 10) { it }
    verify(cache.get("a") == null)
    verify(cache.put("a", 3) && cache.put("b", 3) && cache.put("c", 3))
    verify(cache.retainedWeight() == 9L && cache.size() == 3)
    verify(cache.get("a") == 3L)
    verify(cache.put("d", 4))
    verify(cache.get("b") == null && cache.get("a") == 3L && cache.get("c") == 3L)
    verify(cache.retainedWeight() == 10L)
    verify(cache.put("a", 1) && cache.retainedWeight() == 8L)
    verify(!cache.put("a", 11) && cache.get("a") == 1L)
    verify(!cache.put("bad", 0) && !cache.put("bad", -1))
    verify(cache.remove("c") && !cache.remove("c") && cache.retainedWeight() == 5L)
    val other = ProjectionMemoryCache<String, Long>(3, 10) { it }
    verify(other.get("a") == null)
    cache.clear()
    verify(cache.size() == 0 && cache.retainedWeight() == 0L && cache.get("d") == null)
    verify(cache.put("a", 1))
    cache.close()
    verify(!cache.put("a", 1) && cache.get("a") == null && cache.size() == 0)
    cache.clear()
    verify(!cache.put("a", 1))
    val huge = ProjectionMemoryCache<Int, Long>(2, Long.MAX_VALUE) { it }
    verify(huge.put(1, Long.MAX_VALUE) && huge.put(2, 1))
    verify(huge.get(1) == null && huge.retainedWeight() == 1L)
    val bounded = ProjectionMemoryCache<Int, Long>(64, 256) { it }
    val random = Random(20261221)
    repeat(10000) {
        val key = random.nextInt(128)
        when (random.nextInt(3)) {
            0 -> bounded.put(key, random.nextLong(1, 100))
            1 -> bounded.get(key)
            else -> bounded.remove(key)
        }
        verify(bounded.size() in 0..64 && bounded.retainedWeight() in 0..256)
    }
    val workers = List(4) { worker -> thread {
        repeat(2000) { i ->
            val key = worker * 2000 + i
            check(bounded.put(key, 1))
            bounded.get(key)
        }
    } }
    workers.forEach { it.join() }
    verify(bounded.size() == 64 && bounded.retainedWeight() == 64L)
    bounded.close()
    verify(bounded.size() == 0 && bounded.retainedWeight() == 0L)
    println("PROJECTION_CACHE_SMOKE_PASS: $checks checks (JVM, synthetic values)")
}
