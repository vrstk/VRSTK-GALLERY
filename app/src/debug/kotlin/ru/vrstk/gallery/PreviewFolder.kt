package ru.vrstk.gallery

import android.content.ContentResolver
import android.graphics.ImageDecoder
import android.net.Uri
import android.provider.DocumentsContract
import ru.vrstk.gallery.core.domain.IndexRow
import ru.vrstk.gallery.core.domain.LibraryStatus
import ru.vrstk.gallery.core.domain.LibraryView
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
    fun hasGrant(resolver: ContentResolver): Boolean = uri?.let { hasPreviewReadGrant(resolver, it) } ?: false

    fun aspectRatio(resolver: ContentResolver, id: AssetId, active: () -> Boolean): Double? {
        val result = decode(resolver, id, 64, active) as? ThumbnailResult.Ready ?: return null
        result.bitmap.recycle()
        return result.sourceAspect
    }

    fun decode(resolver: ContentResolver, id: AssetId, edge: Int, active: () -> Boolean): ThumbnailResult {
        val root = uri ?: return ThumbnailResult.Denied
        val row = photos[id] ?: return ThumbnailResult.Unavailable
        val revision = view.revision ?: return ThumbnailResult.Denied
        val request = ThumbnailRequest(row.locationId, 1, revision, edge)
        return BoundedThumbnailDecoder().decode(request, { it == request && active() && hasGrant(resolver) }) {
            val document = DocumentsContract.buildDocumentUriUsingTree(root, row.entry.id.value)
            ImageDecoder.createSource(resolver, document)
        }
    }
}

// A missing grant or failed permission query is never treated as permission.
internal fun hasPreviewReadGrant(resolver: ContentResolver, uri: Uri): Boolean = try {
    resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }
} catch (_: SecurityException) { false }
  catch (_: IllegalStateException) { false }
