package ru.vrstk.gallery.core.domain

import java.util.concurrent.CancellationException
import ru.vrstk.gallery.core.model.ReadGrant

sealed interface RootJournal {
    object Empty : RootJournal
    object Invalid : RootJournal
    class Active(val binding: LocalRootBinding) : RootJournal
    class Retiring(val previous: ReadGrant, val next: LocalRootBinding?) : RootJournal {
        init { require(next == null || previous.root != next.grant.root) }
    }
}

// A CAS must compare record contents, not object identity, and durably replace the
// entire record. Invalid records must never be treated as Empty.
interface RootJournalStore {
    fun read(): RootJournal
    fun replace(expected: RootJournal, next: RootJournal): Boolean
}

sealed interface RootActivation {
    class Ready(val binding: LocalRootBinding?) : RootActivation
    object Blocked : RootActivation
}

// Single exclusive worker, no concurrent calls. Caller MUST clear rendered data,
// fence and join old scans/decodes before calling either method. forgetIndex is
// idempotent and only removes app index metadata, never provider documents.
// A failed/ambiguous journal write poisons this instance. Recover durable state in
// a new process after failure; do not activate from an ambiguous in-memory record.
class RootSwitchCoordinator(
    private val journal: RootJournalStore,
    private val authorized: (LocalRootBinding) -> Boolean,
    private val forgetIndex: suspend (ReadGrant) -> Boolean
) {
    private var poisoned = false

    private fun save(expected: RootJournal, next: RootJournal): Boolean {
        val ok = try { journal.replace(expected, next) }
        catch (e: CancellationException) { poisoned = true; throw e }
        catch (_: Exception) { false }
        if (!ok) poisoned = true
        return ok
    }

    private fun allowed(binding: LocalRootBinding): Boolean =
        try { authorized(binding) } catch (_: SecurityException) { false }

    suspend fun recover(): RootActivation = guarded {
        recoverInternal()
    }

    // next must come from an explicit verified selection (or authorized legacy
    // migration) and carry a freshly allocated ID, never a retired root ID.
    suspend fun switchTo(next: LocalRootBinding?): RootActivation = guarded {
        val before = journal.read()
        if (before is RootJournal.Invalid || before is RootJournal.Retiring)
            return@guarded RootActivation.Blocked
        if (next != null && !allowed(next)) return@guarded RootActivation.Blocked
        if (before is RootJournal.Active && next?.grant?.root == before.binding.grant.root) {
            // Same root is reusable only for the exact existing binding.
            if (next.grant != before.binding.grant || next.sourceToken != before.binding.sourceToken)
                return@guarded RootActivation.Blocked
            return@guarded recoverInternal()
        }
        val transition = when (before) {
            is RootJournal.Active -> RootJournal.Retiring(before.binding.grant, next)
            RootJournal.Empty -> next?.let { RootJournal.Active(it) } ?: RootJournal.Empty
            else -> return@guarded RootActivation.Blocked
        }
        if (before !== transition && !save(before, transition)) return@guarded RootActivation.Blocked
        recoverInternal()
    }

    private suspend fun recoverInternal(): RootActivation {
        while (true) {
            when (val state = journal.read()) {
                RootJournal.Empty -> return RootActivation.Ready(null)
                RootJournal.Invalid -> return RootActivation.Blocked
                is RootJournal.Active -> {
                    if (allowed(state.binding)) return RootActivation.Ready(state.binding)
                    if (!save(state, RootJournal.Retiring(state.binding.grant, null)))
                        return RootActivation.Blocked
                }
                is RootJournal.Retiring -> {
                    if (!forgetIndex(state.previous)) return RootActivation.Blocked
                    // If the process dies after cleanup, repeat it from Retiring.
                    val next = state.next?.let { RootJournal.Active(it) } ?: RootJournal.Empty
                    if (!save(state, next)) return RootActivation.Blocked
                    // Recheck the new grant even if it was valid before cleanup.
                }
            }
        }
    }

    private suspend fun guarded(block: suspend () -> RootActivation): RootActivation {
        if (poisoned) return RootActivation.Blocked
        return try { block() }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { RootActivation.Blocked }
    }
}
