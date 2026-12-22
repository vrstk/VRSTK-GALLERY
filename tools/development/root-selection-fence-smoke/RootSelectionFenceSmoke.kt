package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlin.coroutines.*

private fun <T> sync(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(value: Result<T>) { result = value }
    })
    return checkNotNull(result).getOrThrow()
}

private class Journal : RootJournalStore {
    var value: RootJournal = RootJournal.Empty
    var initialized = false
    var fail = false
    override fun read() = value
    override fun replace(expected: RootJournal, next: RootJournal): Boolean {
        if (fail || expected !== value) return false
        value = next
        initialized = true
        return true
    }
}

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks + 1}" }; checks++ }
    val journal = Journal()
    val allowed = mutableSetOf("A", "B")
    val retired = mutableListOf<ReadGrant>()
    var ids = 0
    val policy = RootSelectionCoordinator(journal, { it in allowed }, { retired.add(it); true }) {
        RootId("fixture-${++ids}")
    }
    fun resolve(legacy: String? = null, explicit: String? = null, revoked: String? = null) =
        sync { policy.resolve(!journal.initialized, legacy, explicit, revoked) }
    val first = (resolve("A") as RootActivation.Ready).binding!!
    verify(first.sourceToken == "A" && ids == 1 && journal.initialized)
    verify((resolve("B") as RootActivation.Ready).binding!!.grant == first.grant)
    val second = (resolve("A", "B") as RootActivation.Ready).binding!!
    verify(second.sourceToken == "B" && second.grant != first.grant && retired == listOf(first.grant))
    val third = (resolve(explicit = "B") as RootActivation.Ready).binding!!
    verify(third.grant != second.grant && retired.last() == second.grant)
    verify(resolve(explicit = "unknown") === RootActivation.Blocked)
    verify((resolve() as RootActivation.Ready).binding!!.grant == third.grant)
    // Observed revoke cannot revive the binding even if permission returned.
    verify((resolve(legacy = "B", revoked = "B") as RootActivation.Ready).binding == null)
    verify(journal.value === RootJournal.Empty && retired.last() == third.grant)
    verify((resolve("A") as RootActivation.Ready).binding == null)
    val fourth = (resolve(explicit = "A") as RootActivation.Ready).binding!!
    verify(fourth.grant != first.grant)
    allowed.remove("A")
    verify((resolve("A") as RootActivation.Ready).binding == null)
    verify(retired.last() == fourth.grant)
    val empty = Journal()
    val emptyPolicy = RootSelectionCoordinator(empty, { false }, { true }) { error("must not allocate") }
    verify((sync { emptyPolicy.resolve(true, "denied", null) } as RootActivation.Ready).binding == null)
    verify(empty.initialized && empty.value === RootJournal.Empty)
    empty.value = RootJournal.Invalid
    verify(sync { emptyPolicy.resolve(false, "legacy", "explicit") } === RootActivation.Blocked)
    val revokedLegacy = Journal()
    val revokedLegacyPolicy = RootSelectionCoordinator(revokedLegacy, { true }, { true }) { error("must not allocate") }
    verify((sync { revokedLegacyPolicy.resolve(true, "A", null, "A") } as RootActivation.Ready).binding == null)
    verify(revokedLegacy.initialized && revokedLegacy.value === RootJournal.Empty)
    val failed = Journal().apply { fail = true }
    verify(sync { RootSelectionCoordinator(failed, { false }, { true }) { error("no id") }
        .resolve(true, null, null) } === RootActivation.Blocked)

    val fence = ProjectionWorkerFence()
    val old = fence.begin()
    verify(old.isCurrent())
    val entered = CountDownLatch(1)
    val release = CountDownLatch(1)
    val drained = CountDownLatch(1)
    val reader = thread {
        old.read(false) {
            entered.countDown()
            check(release.await(5, TimeUnit.SECONDS))
            true
        }
    }
    verify(entered.await(5, TimeUnit.SECONDS))
    val current = fence.begin()
    verify(!old.isCurrent() && current.isCurrent())
    fence.invalidate(old)
    verify(current.isCurrent())
    val writer = thread { fence.drain(); drained.countDown() }
    verify(!drained.await(100, TimeUnit.MILLISECONDS))
    release.countDown()
    verify(drained.await(5, TimeUnit.SECONDS))
    reader.join(5000); writer.join(5000)
    verify(!reader.isAlive && !writer.isAlive)
    verify(!old.read(false) { error("old worker must not start") })
    verify(current.read(false) { true })
    fence.invalidate(current)
    verify(!current.isCurrent() && !current.read(false) { error("closed worker") })
    println("ROOT_SELECTION_FENCE_SMOKE_PASS: $checks checks")
}
