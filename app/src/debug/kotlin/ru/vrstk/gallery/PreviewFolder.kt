package ru.vrstk.gallery

import android.content.ContentResolver
import android.graphics.ImageDecoder
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import java.io.IOException
import ru.vrstk.gallery.core.domain.IndexRow
import ru.vrstk.gallery.core.domain.LibraryStatus
import ru.vrstk.gallery.core.domain.LibraryView
import ru.vrstk.gallery.core.domain.ProjectionMemoryCache
import ru.vrstk.gallery.core.domain.ProjectionWorkerFence
import ru.vrstk.gallery.core.media.BoundedThumbnailDecoder
import ru.vrstk.gallery.core.media.ThumbnailRequest
import ru.vrstk.gallery.core.media.ThumbnailResult
import ru.vrstk.gallery.core.model.AssetId

internal class PreviewFolder(
    val view: LibraryView = LibraryView(LibraryStatus.NOT_LOADED, null, null),
    val uri: Uri? = null,
    val photos: Map<AssetId, IndexRow> = emptyMap(),
    val name: String? = null,
    private val lease: ProjectionWorkerFence.Lease = ProjectionWorkerFence().begin()
) {
    // Metadata only: no bitmap references. This cache belongs to this snapshot object.
    // The full scan cap remains 10,000 inspected entries.
    private val ratios = ProjectionMemoryCache<AssetId, Double>(10_000, 10_000L) { 1L }

    private data class ThumbnailKey(val id: AssetId, val edge: Int)
    // Only grid/list/Justified thumbnails, never viewer images or metadata probes.
    private val thumbnails = ProjectionMemoryCache<ThumbnailKey, ThumbnailResult.Ready>(128, 16L * 1024 * 1024) {
        it.bitmap.allocationByteCount.toLong()
    }
    @Volatile private var closed = false

    fun close() {
        closed = true
        ratios.close()
        thumbnails.close()
    }

    fun hasGrant(resolver: ContentResolver): Boolean =
        !closed && lease.isCurrent() && (uri?.let { hasPreviewReadGrant(resolver, it) } ?: false)

    fun isCurrentProjection(): Boolean = !closed && lease.isCurrent()

    fun aspectRatio(resolver: ContentResolver, id: AssetId, active: () -> Boolean): Double? {
        if (view.revision == null || id !in photos || !active() || !hasGrant(resolver)) return null
        ratios.get(id)?.let { cached ->
            return cached.takeIf { active() && hasGrant(resolver) }
        }
        val result = decode(resolver, id, 64, active = active) as? ThumbnailResult.Ready ?: return null
        result.bitmap.recycle()
        return result.sourceAspect.takeIf { active() && hasGrant(resolver) }
    }

    // Metadata equality is a conservative reuse hint, not proof of byte identity.
    // Unknown metadata does not qualify for caching. Opening the scoped source
    // verifies current read access even when no new pixel decode is performed.
    private fun canReuse(resolver: ContentResolver, document: Uri, row: IndexRow): Boolean {
        val expected = row.entry
        val size = expected.sizeBytes?.takeIf { it > 0 } ?: return false
        val modified = expected.modifiedAtMillis?.takeIf { it > 0 } ?: return false
        return try {
            val matches = resolver.query(document, arrayOf(Document.COLUMN_DOCUMENT_ID,
                Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE, Document.COLUMN_SIZE,
                Document.COLUMN_LAST_MODIFIED), null, null, null)?.use { cursor ->
                cursor.moveToFirst() && cursor.getString(0) == expected.id.value &&
                    cursor.getString(1) == expected.name && cursor.getString(2) == expected.mime &&
                    !cursor.isNull(3) && cursor.getLong(3) == size &&
                    !cursor.isNull(4) && cursor.getLong(4) == modified && !cursor.moveToNext()
            } == true
            matches && resolver.openAssetFileDescriptor(document, "r")?.use { true } == true
        } catch (_: SecurityException) { false }
          catch (_: IOException) { false }
          catch (_: IllegalArgumentException) { false }
          catch (_: IllegalStateException) { false }
    }

    fun decode(resolver: ContentResolver, id: AssetId, edge: Int, cacheThumbnail: Boolean = false,
               active: () -> Boolean): ThumbnailResult =
        lease.read<ThumbnailResult>(ThumbnailResult.Denied) { decodeWithinLease(resolver, id, edge, cacheThumbnail, active) }

    private fun decodeWithinLease(resolver: ContentResolver, id: AssetId, edge: Int, cacheThumbnail: Boolean,
                                  active: () -> Boolean): ThumbnailResult {
        val root = uri ?: return ThumbnailResult.Denied
        val row = photos[id] ?: return ThumbnailResult.Unavailable
        val revision = view.revision ?: return ThumbnailResult.Denied
        fun allowed() = active() && hasGrant(resolver)
        if (!allowed()) return ThumbnailResult.Denied
        val document = DocumentsContract.buildDocumentUriUsingTree(root, row.entry.id.value)
        val key = ThumbnailKey(id, edge)
        val useCache = cacheThumbnail && edge <= 768
        val reusable = useCache && canReuse(resolver, document, row)
        if (!allowed()) return ThumbnailResult.Denied
        if (reusable) {
            thumbnails.get(key)?.let { cached ->
                if (!cached.bitmap.isRecycled && allowed()) return cached
            }
        } else if (useCache) {
            thumbnails.remove(key)
            ratios.remove(id)
        }

        val request = ThumbnailRequest(row.locationId, 1, revision, edge)
        val decoded = BoundedThumbnailDecoder().decode(request, { it == request && active() && hasGrant(resolver) }) {
            ImageDecoder.createSource(resolver, document)
        }
        if (decoded is ThumbnailResult.Ready && active() && hasGrant(resolver) &&
            decoded.sourceAspect.isFinite() && decoded.sourceAspect > 0) {
            ratios.put(id, decoded.sourceAspect)
            if (reusable && canReuse(resolver, document, row) && allowed()) {
                thumbnails.put(key, decoded)
            }
        }
        return decoded
    }
}

// A missing grant or failed permission query is never treated as permission.
internal fun hasPreviewReadGrant(resolver: ContentResolver, uri: Uri): Boolean = try {
    resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }
} catch (_: SecurityException) { false }
  catch (_: IllegalStateException) { false }
