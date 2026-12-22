package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.ReadGrant
import ru.vrstk.gallery.core.model.RootId

/**
 * One-time legacy import; a durable Empty journal is a tombstone, not permission
 * to revive an old preference. Execute exclusively with the scan/root worker.
 * Explicit re-selection always allocates a fresh root identity.
 */
class RootSelectionCoordinator(
    private val journal: RootJournalStore,
    private val authorizedToken: (String) -> Boolean,
    private val forgetIndex: suspend (ReadGrant) -> Boolean,
    private val newRootId: () -> RootId
) {
    suspend fun resolve(uninitialized: Boolean, legacyToken: String?, explicitToken: String?,
                        observedRevokedToken: String? = null): RootActivation {
        val before = journal.read()
        if (before === RootJournal.Invalid || (uninitialized && before !== RootJournal.Empty))
            return RootActivation.Blocked
        // An observed revoke retires that binding even if the OS grant returned
        // before this worker got the lock. A later explicit selection is fresh.
        val recovery = RootSwitchCoordinator(journal, {
            it.sourceToken != observedRevokedToken && authorizedToken(it.sourceToken)
        }, forgetIndex)
        val recovered = recovery.recover()
        if (recovered !is RootActivation.Ready) return recovered

        val requested = explicitToken ?: legacyToken.takeIf { uninitialized && it != observedRevokedToken }
        if (requested != null) {
            val binding = LocalRootBinding.create(requested, authorizedToken(requested), newRootId)
            if (binding != null) return RootSwitchCoordinator(journal,
                { authorizedToken(it.sourceToken) }, forgetIndex).switchTo(binding)
            if (explicitToken != null) return RootActivation.Blocked
        }
        // Persist even an empty first-run decision. Otherwise a legacy preference
        // left behind after a crash could resurrect a retired selection.
        if (uninitialized && !journal.replace(RootJournal.Empty, RootJournal.Empty))
            return RootActivation.Blocked
        return recovered
    }
}
