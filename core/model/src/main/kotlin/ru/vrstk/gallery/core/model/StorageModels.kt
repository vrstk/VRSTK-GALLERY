package ru.vrstk.gallery.core.model

// A document identifier is opaque and scoped to one selected root, never a path.
@JvmInline value class RootId(val value: String) { init { require(value.isNotBlank()) } }
@JvmInline value class DocumentId(val value: String) { init { require(value.isNotBlank()) } }
data class ReadGrant(val root: RootId, val generation: Long) { init { require(generation >= 0) } }
data class StorageEntry(
    val id: DocumentId, val parent: DocumentId, val name: String,
    val mime: String?, val directory: Boolean, val sizeBytes: Long? = null,
    val modifiedAtMillis: Long? = null
) { init { require(sizeBytes == null || sizeBytes >= 0) } }
enum class ListingStatus { COMPLETE, PARTIAL, DENIED, UNAVAILABLE }
data class DirectoryListing(val entries: List<StorageEntry>, val status: ListingStatus)
enum class ScanStatus { COMPLETE, PARTIAL, DENIED, CANCELED, UNAVAILABLE }
data class IndexedCandidate(val entry: StorageEntry, val kind: MediaKind)
// Mutually exclusive counters for inspected entries only; hidden descendants are not enumerated.
data class ScanDiagnostics(
    val photos: Int, val gifs: Int, val videos: Int, val directories: Int,
    val trashedFiles: Int, val hiddenFiles: Int, val hiddenDirectories: Int,
    val unknownMime: Int, val unsupportedMime: Int, val invalidEntries: Int,
    val partialListings: Int, val budgetReached: Boolean, val entryLimit: Int
) {
    val accounted: Int get() = photos + gifs + videos + directories + trashedFiles +
        hiddenFiles + hiddenDirectories + unknownMime + unsupportedMime + invalidEntries
}
data class ScanResult(val status: ScanStatus, val candidates: List<IndexedCandidate>, val inspected: Int,
                      val diagnostics: ScanDiagnostics? = null)
