package ru.vrstk.gallery

import android.content.ContentResolver
import android.graphics.Bitmap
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
    fun hasGrant(resolver: ContentResolver): Boolean =
        uri != null && resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }

    fun decode(resolver: ContentResolver, id: AssetId, edge: Int): Bitmap? {
        val root = uri ?: return null
        val row = photos[id] ?: return null
        val revision = view.revision ?: return null
        val request = ThumbnailRequest(row.locationId, 1, revision, edge)
        val result = BoundedThumbnailDecoder().decode(request, { it == request && hasGrant(resolver) }) {
            val document = DocumentsContract.buildDocumentUriUsingTree(root, row.entry.id.value)
            ImageDecoder.createSource(resolver, document)
        }
        return (result as? ThumbnailResult.Ready)?.bitmap
    }
}
