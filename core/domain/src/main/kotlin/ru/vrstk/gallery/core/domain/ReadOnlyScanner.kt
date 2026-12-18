package ru.vrstk.gallery.core.domain

import java.util.ArrayDeque
import java.util.Locale
import ru.vrstk.gallery.core.model.*

// Adapter must enforce the selected root and return at most limit rows.
// A partial page is never considered a complete directory; no implicit missing/delete policy.
interface ReadOnlyTree {
    fun isCurrent(grant: ReadGrant): Boolean
    fun children(grant: ReadGrant, parent: DocumentId, limit: Int): DirectoryListing
}

class ReadOnlyScanner(private val tree: ReadOnlyTree, private val maxEntries: Int = 10_000) {
    init { require(maxEntries in 1..100_000) }

    fun scan(grant: ReadGrant, rootDocument: DocumentId, canceled: () -> Boolean = { false }): ScanResult {
        val pending = ArrayDeque<DocumentId>()
        val seen = hashSetOf(rootDocument)
        val media = mutableListOf<IndexedCandidate>()
        var inspected = 0
        var partial = false
        var photos = 0; var gifs = 0; var videos = 0; var directories = 0
        var trashedFiles = 0; var hiddenFiles = 0; var hiddenDirectories = 0
        var unknownMime = 0; var unsupportedMime = 0; var invalidEntries = 0
        var partialListings = 0; var budgetReached = false
        pending.add(rootDocument)
        fun result(status: ScanStatus) = if (status == ScanStatus.DENIED || status == ScanStatus.CANCELED)
            ScanResult(status, emptyList(), 0) else ScanResult(status, media.toList(), inspected,
                ScanDiagnostics(photos, gifs, videos, directories, trashedFiles, hiddenFiles,
                    hiddenDirectories, unknownMime, unsupportedMime, invalidEntries,
                    partialListings, budgetReached, maxEntries))
        fun authorized() = try { tree.isCurrent(grant) } catch (_: SecurityException) { false }
        while (pending.isNotEmpty()) {
            if (!authorized()) return result(ScanStatus.DENIED)
            if (canceled()) return result(ScanStatus.CANCELED)
            if (inspected == maxEntries) { partial = true; budgetReached = true; break }
            val parent = pending.removeFirst()
            val remaining = maxEntries - inspected
            val listing = try { tree.children(grant, parent, remaining) }
                catch (_: SecurityException) { return result(ScanStatus.DENIED) }
            if (!authorized() || listing.status == ListingStatus.DENIED) return result(ScanStatus.DENIED)
            if (listing.status == ListingStatus.UNAVAILABLE) return result(ScanStatus.UNAVAILABLE)
            if (listing.status == ListingStatus.PARTIAL || listing.entries.size > remaining) {
                partial = true
                partialListings++
                if (listing.entries.size >= remaining) budgetReached = true
            }
            for (entry in listing.entries.take(remaining)) {
                if (canceled()) return result(ScanStatus.CANCELED)
                inspected++
                if (entry.parent != parent || !seen.add(entry.id) || entry.name.isBlank()) {
                    partial = true
                    invalidEntries++
                    continue
                }
                // Hidden files and directories (including Android .trashed-* entries) are not gallery media.
                // Count them against the scan budget; do not traverse hidden subtrees.
                if (entry.name.startsWith('.')) {
                    when {
                        entry.directory -> hiddenDirectories++
                        entry.name.startsWith(".trashed-") -> trashedFiles++
                        else -> hiddenFiles++
                    }
                    continue
                }
                if (entry.directory) {
                    directories++
                    pending.add(entry.id)
                } else {
                    val type = kind(entry.mime)
                    when (type) {
                        MediaKind.PHOTO -> photos++
                        MediaKind.GIF -> gifs++
                        MediaKind.VIDEO -> videos++
                        null -> if (entry.mime.isNullOrBlank()) unknownMime++ else unsupportedMime++
                    }
                    if (type != null) media.add(IndexedCandidate(entry, type))
                }
            }
        }
        if (!authorized()) return result(ScanStatus.DENIED)
        if (canceled()) return result(ScanStatus.CANCELED)
        return result(if (partial) ScanStatus.PARTIAL else ScanStatus.COMPLETE)
    }

    // MIME classification is metadata, not proof that the content can be decoded.
    private fun kind(mime: String?): MediaKind? {
        val value = mime?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT) ?: return null
        return when {
            value == "image/gif" -> MediaKind.GIF
            value.startsWith("image/") && value.length > 6 -> MediaKind.PHOTO
            value.startsWith("video/") && value.length > 6 -> MediaKind.VIDEO
            else -> null
        }
    }
}
