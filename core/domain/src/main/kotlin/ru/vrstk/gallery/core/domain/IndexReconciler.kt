package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.*

// Public-only index for one verified root binding. No grants, credentials or bytes.
data class IndexRow(val assetId: AssetId, val locationId: LocationId,
    val entry: StorageEntry, val kind: MediaKind, val importedAtMillis: Long,
    val availability: Availability)
data class RootIndex(val grant: ReadGrant, val sequence: Long = 0,
    val rows: List<IndexRow> = emptyList())
data class ScanBatch(val grant: ReadGrant, val expectedSequence: Long,
    val scan: ScanResult, val observedAtMillis: Long)
sealed interface IndexUpdate {
    data class Accepted(val next: RootIndex, val invalidatePreviews: Set<LocationId>) : IndexUpdate
    object Rejected : IndexUpdate
}

object IndexReconciler {
    // Caller must verify provider/account/root identity before using any document ID.
    // A grant generation change requires separate reconciliation; no automatic rebinding.
    fun apply(before: RootIndex, batch: ScanBatch, current: ReadGrant?,
              newIds: () -> Pair<AssetId, LocationId>): IndexUpdate {
        if (current != before.grant || batch.grant != before.grant ||
            batch.expectedSequence != before.sequence || before.sequence !in 0 until Long.MAX_VALUE ||
            batch.observedAtMillis < 0 || batch.scan.status !in setOf(ScanStatus.COMPLETE, ScanStatus.PARTIAL))
            return IndexUpdate.Rejected
        val candidates = batch.scan.candidates
        if (candidates.size > batch.scan.inspected || candidates.any { it.entry.directory || it.entry.name.isBlank() } ||
            candidates.map { it.entry.id }.distinct().size != candidates.size ||
            before.rows.map { it.entry.id }.distinct().size != before.rows.size ||
            before.rows.map { it.locationId }.distinct().size != before.rows.size)
            return IndexUpdate.Rejected
        val rows = before.rows.associateBy { it.entry.id }.toMutableMap()
        val oldIds = rows.values.map { it.assetId }.toMutableSet()
        val locationIds = rows.values.map { it.locationId }.toMutableSet()
        val invalidated = mutableSetOf<LocationId>()
        val observed = candidates.map { it.entry.id }.toSet()
        for (candidate in candidates) {
            val entry = candidate.entry
            val previous = rows[entry.id]
            if (previous == null) {
                val (asset, location) = newIds()
                if (!oldIds.add(asset) || !locationIds.add(location)) return IndexUpdate.Rejected
                rows[entry.id] = IndexRow(asset, location, entry, candidate.kind,
                    batch.observedAtMillis, Availability.AVAILABLE)
            } else {
                // Metadata equality does not prove byte identity. Do not retain verified preview evidence.
                invalidated.add(previous.locationId)
                rows[entry.id] = previous.copy(entry = entry, kind = candidate.kind,
                    availability = Availability.AVAILABLE)
            }
        }
        if (batch.scan.status == ScanStatus.COMPLETE) {
            for ((id, previous) in rows.toMap()) if (id !in observed) {
                // Absence from a listing is not proof of deletion; preserve all IDs and links.
                invalidated.add(previous.locationId)
                if (previous.availability == Availability.AVAILABLE)
                    rows[id] = previous.copy(availability = Availability.STALE)
            }
        }
        return IndexUpdate.Accepted(before.copy(sequence = before.sequence + 1, rows = rows.values.toList()), invalidated)
    }
}

// Persistence must compare grant/sequence atomically with the write. No replace-on-conflict or purge.
interface PublicIndexStore {
    suspend fun load(grant: ReadGrant): RootIndex?
    suspend fun commit(expected: RootIndex, update: IndexUpdate.Accepted): Boolean
}
