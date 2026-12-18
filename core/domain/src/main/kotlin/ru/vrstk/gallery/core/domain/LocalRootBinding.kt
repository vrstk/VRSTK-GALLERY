package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.ReadGrant
import ru.vrstk.gallery.core.model.RootId

// Selected source identity is an opaque exact local SAF tree token. Keep it in private
// binding storage only; never log it or expose it in the gallery or diagnostic counters.
class LocalRootBinding(val sourceToken: String, val grant: ReadGrant) {
    init { require(sourceToken.isNotBlank()) }

    fun restore(selectedSource: String?, hasReadPermission: Boolean): ReadGrant? =
        grant.takeIf { hasReadPermission && selectedSource == sourceToken }

    companion object {
        // Only a trusted explicit selection or authorized legacy-selection migration may
        // allocate a new binding. Reconnect after observed revocation needs a fresh ID.
        fun create(selectedSource: String?, hasReadPermission: Boolean,
                   newRootId: () -> RootId): LocalRootBinding? {
            if (!hasReadPermission || selectedSource.isNullOrBlank()) return null
            return LocalRootBinding(selectedSource, ReadGrant(newRootId(), 1))
        }
    }
}
