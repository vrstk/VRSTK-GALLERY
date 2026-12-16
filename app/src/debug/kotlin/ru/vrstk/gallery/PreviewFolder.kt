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
    fun hasGrant(resolver: ContentResolver): Boolean = uri?.let { hasPreviewReadGrant(resolver, it) } ?: false

    // Read one authorized image at a time. ImageDecoder provides header dimensions;
    // a tiny sampled decode confirms that it is readable, without retaining pixels.
    fun aspectRatio(resolver: ContentResolver, id: AssetId, active: () -> Boolean): Double? {
        val root = uri ?: return null
        val row = photos[id] ?: return null
        if (view.revision == null || !active() || !hasGrant(resolver)) return null
        return try {
            val document = DocumentsContract.buildDocumentUriUsingTree(root, row.entry.id.value)
            val source = ImageDecoder.createSource(resolver, document)
            var headerRatio: Double? = null
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                if (!active() || !hasGrant(resolver)) throw SecurityException("Inactive photo projection")
                val w = info.size.width
                val h = info.size.height
                require(w > 0 && h > 0 && w.toLong() * h <= 100_000_000L)
                headerRatio = w.toDouble() / h
                val scale = minOf(1.0, 64.0 / maxOf(w, h))
                decoder.setTargetSize(maxOf(1, (w * scale).toInt()), maxOf(1, (h * scale).toInt()))
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setOnPartialImageListener { false }
            }
            try {
                if (!active() || !hasGrant(resolver) || bitmap.width !in 1..64 || bitmap.height !in 1..64) null
                else headerRatio
            } finally { bitmap.recycle() }
        } catch (_: SecurityException) { null }
          catch (_: IllegalArgumentException) { null }
          catch (_: java.io.IOException) { null }
    }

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

// A missing grant or failed permission query is never treated as permission.
internal fun hasPreviewReadGrant(resolver: ContentResolver, uri: Uri): Boolean = try {
    resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }
} catch (_: SecurityException) { false }
  catch (_: IllegalStateException) { false }
