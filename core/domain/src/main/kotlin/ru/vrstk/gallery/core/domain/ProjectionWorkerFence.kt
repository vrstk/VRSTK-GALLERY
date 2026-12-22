package ru.vrstk.gallery.core.domain

import java.util.concurrent.locks.ReentrantReadWriteLock

/** Process-wide publication epoch and drain barrier for synchronous image IO.
 * Invalidation never waits on the main thread. The exclusive scan worker drains
 * old readers before retiring index metadata or releasing the previous SAF grant.
 */
class ProjectionWorkerFence {
    class Lease internal constructor(private val owner: ProjectionWorkerFence) {
        fun isCurrent(): Boolean = owner.current === this
        fun <T> read(denied: T, work: () -> T): T = owner.read(this, denied, work)
    }
    private val lock = ReentrantReadWriteLock(true)
    @Volatile private var current: Lease? = null

    @Synchronized fun begin(): Lease = Lease(this).also { current = it }

    @Synchronized fun invalidate(lease: Lease) {
        if (current === lease) current = null
    }

    private fun <T> read(lease: Lease, denied: T, work: () -> T): T {
        val reader = lock.readLock()
        reader.lock()
        return try { if (lease.isCurrent()) work() else denied }
        finally { reader.unlock() }
    }

    // IO worker only, not inside a read lease. Never hold a JVM lock across suspension.
    fun drain() {
        val writer = lock.writeLock()
        writer.lock()
        writer.unlock()
    }
}
