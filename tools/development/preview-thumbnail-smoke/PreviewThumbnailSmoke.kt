package ru.vrstk.gallery

import android.content.ContentResolver
import android.graphics.ImageDecoder
import android.net.Uri
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.media.*
import ru.vrstk.gallery.core.model.*

fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value) { "check ${checks + 1}" }; checks++ }
    val root = Uri("synthetic-root")
    val id = AssetId("fixture")
    fun folder(size: Long? = 100L, modified: Long? = 200L): PreviewFolder {
        val entry = StorageEntry(DocumentId("doc"), DocumentId("parent"), "fixture.jpg",
            "image/jpeg", false, size, modified)
        val row = IndexRow(id, LocationId("location"), entry, MediaKind.PHOTO, 0, Availability.AVAILABLE)
        return PreviewFolder(LibraryView(LibraryStatus.READY, 1L, null), root, mapOf(id to row))
    }
    val resolver = ContentResolver(root)
    val first = folder()
    fun thumb(edge: Int = 256, active: Boolean = true) =
        first.decode(resolver, id, edge, cacheThumbnail = true) { active }
    val bitmap = (thumb() as ThumbnailResult.Ready).bitmap
    verify(resolver.decodes == 1)
    verify((thumb() as ThumbnailResult.Ready).bitmap === bitmap)
    verify(resolver.decodes == 1 && resolver.opens >= 3)
    verify((thumb(384) as ThumbnailResult.Ready).bitmap !== bitmap)
    verify(resolver.decodes == 2)
    verify(first.aspectRatio(resolver, id) { true } == 2.0 && !bitmap.isRecycled)
    verify(thumb(active = false) == ThumbnailResult.Denied)
    verify(first.decode(resolver, AssetId("missing"), 256, true) { true } == ThumbnailResult.Unavailable)
    resolver.modified = 201L
    verify((thumb() as ThumbnailResult.Ready).bitmap !== bitmap)
    val changedCount = resolver.decodes
    verify(thumb() is ThumbnailResult.Ready && resolver.decodes == changedCount + 1)
    resolver.modified = 200L
    resolver.sourceReadable = false
    verify(thumb() == ThumbnailResult.Denied)
    resolver.sourceReadable = true
    resolver.metadataReadable = false
    val beforeUnknown = resolver.decodes
    verify(thumb() is ThumbnailResult.Ready && thumb() is ThumbnailResult.Ready)
    verify(resolver.decodes == beforeUnknown + 2)
    resolver.metadataReadable = true
    resolver.grant = false
    verify(thumb() == ThumbnailResult.Denied)
    first.close()
    resolver.grant = true
    verify(thumb() == ThumbnailResult.Denied && !bitmap.isRecycled)
    val second = folder()
    val secondBitmap = (second.decode(resolver, id, 256, true) { true } as ThumbnailResult.Ready).bitmap
    verify(secondBitmap !== bitmap)
    val unknown = folder(modified = null)
    val unknownCount = resolver.decodes
    repeat(2) { verify(unknown.decode(resolver, id, 256, true) { true } is ThumbnailResult.Ready) }
    verify(resolver.decodes == unknownCount + 2)
    val probe = folder()
    verify(probe.aspectRatio(resolver, id) { true } == 2.0)
    verify(ImageDecoder.last!!.isRecycled)
    resolver.source = ImageDecoder.Source(400, 200, ImageDecoder.DecodeException.SOURCE_MALFORMED_DATA)
    val failure = folder()
    val count = resolver.decodes
    repeat(2) { verify(failure.decode(resolver, id, 256, true) { true } is ThumbnailResult.Failed) }
    verify(resolver.decodes == count + 2)
    println("PREVIEW_THUMBNAIL_SMOKE_PASS: $checks checks (JVM doubles, not Android)")
}
