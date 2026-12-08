package ru.vrstk.gallery.core.domain

import java.text.Collator
import java.util.Locale
import ru.vrstk.gallery.core.model.*

data class FolderView(val status: ListingStatus, val breadcrumbs: List<String>, val entries: List<StorageEntry>)

// One session per selected root and generation. No arbitrary path navigation or writes.
class FolderBrowser(private val tree: ReadOnlyTree, private val grant: ReadGrant,
                    private val rootDocument: DocumentId, private val limit: Int = 2_000) {
    init { require(limit in 1..100_000) }
    private val stack = mutableListOf<Pair<DocumentId, String>>(rootDocument to "Выбранная папка")
    private var navigable = emptyMap<DocumentId, StorageEntry>()
    private var closed = false

    private fun authorized() = !closed && try { tree.isCurrent(grant) } catch (_: SecurityException) { false }
    private fun deny(): FolderView {
        closed = true
        stack.clear()
        navigable = emptyMap()
        return FolderView(ListingStatus.DENIED, emptyList(), emptyList())
    }

    fun refresh(): FolderView {
        navigable = emptyMap()
        if (!authorized()) return deny()
        val current = stack.last().first
        val listing = try { tree.children(grant, current, limit) } catch (_: SecurityException) { return deny() }
        if (!authorized() || listing.status == ListingStatus.DENIED) return deny()
        if (listing.status == ListingStatus.UNAVAILABLE)
            return FolderView(ListingStatus.UNAVAILABLE, stack.map { it.second }, emptyList())
        val ancestors = stack.map { it.first }.toSet()
        val valid = listing.entries.take(limit).filter { it.parent == current && it.id !in ancestors && it.name.isNotBlank() }
            .distinctBy { it.id }
        val collator = Collator.getInstance(Locale.forLanguageTag("ru"))
        val sorted = valid.sortedWith(compareByDescending<StorageEntry> { it.directory }
            .thenComparator { a, b -> collator.compare(a.name, b.name) }.thenBy { it.id.value })
        navigable = sorted.filter { it.directory }.associateBy { it.id }
        val status = if (valid.size != listing.entries.size || listing.status == ListingStatus.PARTIAL)
            ListingStatus.PARTIAL else ListingStatus.COMPLETE
        return FolderView(status, stack.map { it.second }, sorted)
    }

    // Unknown IDs, files and stale selections are never interpreted as folders.
    fun open(id: DocumentId): FolderView? {
        if (!authorized()) return deny()
        val entry = navigable[id] ?: return null
        stack.add(entry.id to entry.name)
        return refresh()
    }

    fun back(): FolderView? {
        if (!authorized()) return deny()
        if (stack.size == 1) return null
        stack.removeAt(stack.lastIndex)
        return refresh()
    }
}
