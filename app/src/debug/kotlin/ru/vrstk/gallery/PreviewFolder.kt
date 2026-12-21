package ru.vrstk.gallery

import android.content.ContentResolver
import android.graphics.ImageDecoder
import android.net.Uri
import android.provider.DocumentsContract
import ru.vrstk.gallery.core.domain.IndexRow
import ru.vrstk.gallery.core.domain.LibraryStatus
import ru.vrstk.gallery.core.domain.LibraryView
import ru.vrstk.gallery.core.domain.ProjectionMemoryCache
import ru.vrstk.gallery.core.media.BoundedThumbnailDecoder
import ru.vrstk.gallery.core.media.ThumbnailRequest
import ru.vrstk.gallery.core.media.ThumbnailResult
import ru.vrstk.gallery.core.model.AssetId

internal class PreviewFolder(
    val view: LibraryView = LibraryView(LibraryStatus.NOT_LOADED, null, null),
    val uri: Uri? = null,
    val photos: Map<AssetId, IndexRow> = emptyMap(),
    val name: String? = null
) {
    // Metadata only: no bitmap references. This cache belongs to this snapshot object.
    // The full scan cap remains 10,000 inspected entries.
    private val ratios = ProjectionMemoryCache<AssetId, Double>(10_000, 10_000L) { 1L }

    fun hasGrant(resolver: ContentResolver): Boolean = uri?.let { hasPreviewReadGrant(resolver, it) } ?: false

    fun aspectRatio(resolver: ContentResolver, id: AssetId, active: () -> Boolean): Double? {
        if (view.revision == null || id !in photos || !active() || !hasGrant(resolver)) return null
        ratios.get(id)?.let { cached ->
            return cached.takeIf { active() && hasGrant(resolver) }
        }
        val result = decode(resolver, id, 64, active) as? ThumbnailResult.Ready ?: return null
        result.bitmap.recycle()
        return result.sourceAspect.takeIf { active() && hasGrant(resolver) }
    }

    fun decode(resolver: ContentResolver, id: AssetId, edge: Int, active: () -> Boolean): ThumbnailResult {
        val root = uri ?: return ThumbnailResult.Denied
        val row = photos[id] ?: return ThumbnailResult.Unavailable
        val revision = view.revision ?: return ThumbnailResult.Denied
        val request = ThumbnailRequest(row.locationId, 1, revision, edge)
        val decoded = BoundedThumbnailDecoder().decode(request, { it == request && active() && hasGrant(resolver) }) {
            val document = DocumentsContract.buildDocumentUriUsingTree(root, row.entry.id.value)
            ImageDecoder.createSource(resolver, document)
        }
        if (decoded is ThumbnailResult.Ready && active() && hasGrant(resolver) &&
            decoded.sourceAspect.isFinite() && decoded.sourceAspect > 0) {
            ratios.put(id, decoded.sourceAspect)
        }
        return decoded
    }
}

// A missing grant or failed permission query is never treated as permission.
internal fun hasPreviewReadGrant(resolver: ContentResolver, uri: Uri): Boolean = try {
    resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }
} catch (_: SecurityException) { false }
  catch (_: IllegalStateException) { false }
