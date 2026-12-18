package ru.vrstk.gallery.core.domain

import java.util.concurrent.CancellationException
import ru.vrstk.gallery.core.model.*

enum class LibraryStatus { NOT_LOADED, READY, PARTIAL, DENIED, CANCELED, UNAVAILABLE, CONFLICT }
data class LibraryView(val status: LibraryStatus, val revision: Long?, val library: PublicLibrary?,
                       val diagnostics: ScanDiagnostics? = null)

// Single-worker, public-only coordinator for a verified root binding. The composition root
// owns root registration, grant epochs, cancellation, and invalidation of already rendered UI.
// A session must not be reused across a reconnect or account change.
class LibrarySession(
    private val tree: ReadOnlyTree,
    private val grant: ReadGrant,
    private val rootDocument: DocumentId,
    private val store: PublicIndexStore,
    private val allowedLocation: (IndexRow) -> Boolean,
    private val newIds: () -> Pair<AssetId, LocationId>,
    maxEntries: Int = 10_000
) {
    private val scanner = ReadOnlyScanner(tree, maxEntries)
    private var index: RootIndex? = null
    private var status = LibraryStatus.NOT_LOADED
    private var closed = false
    private var diagnostics: ScanDiagnostics? = null

    private fun authorized(): Boolean {
        if (closed) return false
        val current = try { tree.isCurrent(grant) } catch (_: SecurityException) { false }
        if (!current) close()
        return current
    }

    fun close() { closed = true; index = null; diagnostics = null; status = LibraryStatus.DENIED }
    private fun fail(reason: LibraryStatus): LibraryView {
        if (reason == LibraryStatus.DENIED) close()
        else { index = null; diagnostics = null; status = reason }
        return LibraryView(status, null, null)
    }

    suspend fun refresh(nowMillis: Long, canceled: () -> Boolean = { false }): LibraryView {
        require(nowMillis >= 0)
        // A refresh must not expose the previous projection, even if an adapter throws.
        index = null
        diagnostics = null
        status = LibraryStatus.NOT_LOADED
        try {
            if (!authorized()) return fail(LibraryStatus.DENIED)
            if (canceled()) return fail(LibraryStatus.CANCELED)
            val before = store.load(grant)
            if (!authorized()) return fail(LibraryStatus.DENIED)
            if (before == null || before.grant != grant) return fail(LibraryStatus.CONFLICT)
            val scan = scanner.scan(grant, rootDocument, canceled)
            if (!authorized() || scan.status == ScanStatus.DENIED) return fail(LibraryStatus.DENIED)
            if (canceled() || scan.status == ScanStatus.CANCELED) return fail(LibraryStatus.CANCELED)
            if (scan.status == ScanStatus.UNAVAILABLE) return fail(LibraryStatus.UNAVAILABLE)
            val update = IndexReconciler.apply(before, ScanBatch(grant, before.sequence, scan, nowMillis), grant, newIds)
            if (update !is IndexUpdate.Accepted) return fail(LibraryStatus.CONFLICT)
            if (!authorized()) return fail(LibraryStatus.DENIED)
            if (canceled()) return fail(LibraryStatus.CANCELED)
            val committed = try {
                store.commit(before, update)
            } catch (e: SecurityException) {
                throw e
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Lost commit acknowledgement is ambiguous: reload and reconcile on a new refresh.
                return fail(if (closed) LibraryStatus.DENIED else LibraryStatus.CONFLICT)
            }
            // A commit can finish during revocation/cancellation; never publish its stale projection.
            if (!authorized()) return fail(LibraryStatus.DENIED)
            if (canceled()) return fail(LibraryStatus.CANCELED)
            if (!committed) return fail(LibraryStatus.CONFLICT)
            // Keep historical rows in the store, never in the current projection.
            // PARTIAL is not evidence that an unvisited document is still visible.
            val observed = scan.candidates.mapTo(hashSetOf()) { it.entry.id }
            index = update.next.copy(rows = update.next.rows.filter { it.entry.id in observed })
            diagnostics = scan.diagnostics
            status = if (scan.status == ScanStatus.PARTIAL) LibraryStatus.PARTIAL else LibraryStatus.READY
            return view()
        } catch (_: SecurityException) {
            return fail(LibraryStatus.DENIED)
        } catch (e: CancellationException) {
            fail(if (closed) LibraryStatus.DENIED else LibraryStatus.CANCELED)
            throw e
        } catch (_: Exception) {
            return fail(if (closed) LibraryStatus.DENIED else LibraryStatus.UNAVAILABLE)
        }
    }

    fun view(): LibraryView {
        if (!authorized()) return fail(LibraryStatus.DENIED)
        val snapshot = index ?: return LibraryView(status, null, null)
        // One asset per location in this first increment. Duplicate identity fails closed.
        if (snapshot.rows.map { it.assetId }.distinct().size != snapshot.rows.size) return fail(LibraryStatus.CONFLICT)
        val rows = try { snapshot.rows.filter { it.availability == Availability.AVAILABLE && allowedLocation(it) } }
            catch (_: SecurityException) { return fail(LibraryStatus.DENIED) }
        if (!authorized()) return fail(LibraryStatus.DENIED)
        val assets = rows.map { MediaAsset(it.assetId, it.entry.name, it.kind, PrivacyScope.PUBLIC, it.importedAtMillis) }
        val library = PublicLibrary(assets, emptyList(), assets.map { it.id }.toSet(), emptySet())
        return LibraryView(status, snapshot.sequence, library, diagnostics)
    }

    // Window belongs to the current index revision and authorized selection, not a file URI.
    fun viewer(target: AssetId, expectedRevision: Long, filter: MediaFilter = MediaFilter.ALL): ViewerWindow? {
        val view = view()
        if (view.revision != expectedRevision) return null
        val items = view.library?.gallery(filter) ?: return null
        val i = items.indexOfFirst { it.id == target }
        if (i < 0 || !authorized()) return null
        return ViewerWindow(expectedRevision, target, items.getOrNull(i - 1)?.id, items.getOrNull(i + 1)?.id)
    }
}
