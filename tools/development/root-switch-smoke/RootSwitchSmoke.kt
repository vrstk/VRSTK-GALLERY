package ru.vrstk.gallery.smoke

import kotlin.coroutines.*
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

private fun <T> runSync(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(value: Result<T>) { result = value }
    })
    return checkNotNull(result).getOrThrow()
}

fun main() = runSync {
    val a = LocalRootBinding("synthetic-A", ReadGrant(RootId("root-a"), 1))
    val b = LocalRootBinding("synthetic-B", ReadGrant(RootId("root-b"), 1))
    val a2 = LocalRootBinding(a.sourceToken, ReadGrant(RootId("root-a2"), 1))
    val b2 = LocalRootBinding(b.sourceToken, ReadGrant(RootId("root-b2"), 1))
    val a3 = LocalRootBinding(a.sourceToken, ReadGrant(RootId("root-a3"), 1))
    var state: RootJournal = RootJournal.Empty
    var writes = 0
    var failWrite = -1
    var cleanupOK = true
    var revokeDuringCleanup = false
    val permitted = mutableSetOf(a.sourceToken, b.sourceToken)
    val removed = mutableListOf<ReadGrant>()
    val store = object : RootJournalStore {
        override fun read() = state
        override fun replace(expected: RootJournal, next: RootJournal): Boolean {
            if (++writes == failWrite || state !== expected) return false
            state = next
            return true
        }
    }
    fun coordinator() = RootSwitchCoordinator(store, { it.sourceToken in permitted }) {
        if (cleanupOK) removed.add(it)
        if (revokeDuringCleanup) permitted.remove(b.sourceToken)
        cleanupOK
    }
    var n = 0
    fun verify(ok: Boolean) { check(ok) { "check ${n+1}" }; n++ }
    fun ready(result: RootActivation, expected: LocalRootBinding?) =
        verify(result is RootActivation.Ready && result.binding === expected)
    ready(coordinator().recover(), null)
    ready(coordinator().switchTo(a), a)
    val firstWrites = writes
    ready(coordinator().switchTo(a), a)
    verify(writes == firstWrites && removed.isEmpty())
    val wrong = LocalRootBinding(b.sourceToken, a.grant)
    verify(coordinator().switchTo(wrong) == RootActivation.Blocked)
    verify((state as RootJournal.Active).binding === a)
    cleanupOK = false
    verify(coordinator().switchTo(b) == RootActivation.Blocked)
    verify((state as RootJournal.Retiring).previous == a.grant)
    verify(removed.isEmpty())
    verify(coordinator().switchTo(a) == RootActivation.Blocked)
    cleanupOK = true
    ready(coordinator().recover(), b)
    verify(removed == listOf(a.grant))
    // Simulate interruption after cleanup, before final journal write.
    val instance = coordinator()
    failWrite = writes + 2
    verify(instance.switchTo(a2) == RootActivation.Blocked)
    verify(state is RootJournal.Retiring && removed.last() == b.grant)
    verify(instance.recover() == RootActivation.Blocked)
    failWrite = -1
    ready(coordinator().recover(), a2)
    verify(removed.count { it == b.grant } == 2)
    // Revocation during cleanup must also retire the next binding.
    revokeDuringCleanup = true
    ready(coordinator().switchTo(b2), null)
    verify(state === RootJournal.Empty && removed.last() == b2.grant)
    verify(coordinator().switchTo(b2) == RootActivation.Blocked)
    revokeDuringCleanup = false
    ready(coordinator().switchTo(a3), a3)
    permitted.remove(a.sourceToken)
    ready(coordinator().recover(), null)
    verify(removed.last() == a3.grant)
    state = RootJournal.Invalid
    verify(coordinator().recover() == RootActivation.Blocked)
    verify(coordinator().switchTo(b) == RootActivation.Blocked)
    verify(state === RootJournal.Invalid)
    println("ROOT_SWITCH_SMOKE_PASS: $n checks (JVM, fake journal and cleanup)")
}
