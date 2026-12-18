package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.domain.*

fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value) { "check ${checks + 1} failed" }; checks++ }
    val root = DocumentId("root")
    val folder = DocumentId("folder")
    val grant = ReadGrant(RootId("selected"), 1)
    fun entry(id: String, parent: DocumentId = root, mime: String? = "image/jpeg", dir: Boolean = false) =
        StorageEntry(DocumentId(id), parent, "Фото 🌿 $id", mime, dir)
    val photo = entry("photo")
    val gif = entry("gif", folder, "IMAGE/GIF")
    val video = entry("video", folder, "video/mp4")
    val child = entry("folder", mime = null, dir = true)
    val text = entry("text", mime = "text/plain")
    class Fake(val rows: Map<DocumentId, DirectoryListing>) : ReadOnlyTree {
        var allowed = true
        var revokeOnRead = false
        var reads = 0
        override fun isCurrent(grant: ReadGrant) = allowed && grant.generation == 1L
        override fun children(grant: ReadGrant, parent: DocumentId, limit: Int): DirectoryListing {
            reads++
            if (revokeOnRead) allowed = false
            val listing = rows.getValue(parent)
            return if (listing.entries.size > limit) DirectoryListing(listing.entries.take(limit), ListingStatus.PARTIAL) else listing
        }
    }
    fun complete(vararg entries: StorageEntry) = DirectoryListing(entries.toList(), ListingStatus.COMPLETE)
    fun fake() = Fake(mapOf(root to complete(photo,child,text), folder to complete(gif,video)))
    val normal = ReadOnlyScanner(fake()).scan(grant,root)
    verify(normal.status == ScanStatus.COMPLETE)
    verify(normal.inspected == 5)
    verify(normal.candidates.map { it.kind } == listOf(MediaKind.PHOTO,MediaKind.GIF,MediaKind.VIDEO))
    verify(normal.candidates.first().entry.name == photo.name)
    verify(normal.candidates.first().entry.sizeBytes == null)
    val empty = ReadOnlyScanner(Fake(mapOf(root to complete()))).scan(grant,root)
    verify(empty.status == ScanStatus.COMPLETE && empty.inspected == 0)
    val limited = ReadOnlyScanner(fake(), 2).scan(grant,root)
    verify(limited.status == ScanStatus.PARTIAL && limited.inspected == 2)
    val exact = ReadOnlyScanner(Fake(mapOf(root to complete(photo))), 1).scan(grant,root)
    verify(exact.status == ScanStatus.COMPLETE)
    val pending = ReadOnlyScanner(Fake(mapOf(root to complete(child), folder to complete())), 1).scan(grant,root)
    verify(pending.status == ScanStatus.PARTIAL)
    val denied = fake().apply { allowed = false }
    verify(ReadOnlyScanner(denied).scan(grant,root).status == ScanStatus.DENIED && denied.reads == 0)
    val revoked = fake().apply { revokeOnRead = true }
    verify(ReadOnlyScanner(revoked).scan(grant,root) == ScanResult(ScanStatus.DENIED,emptyList(),0))
    verify(ReadOnlyScanner(fake()).scan(grant.copy(generation=2),root).status == ScanStatus.DENIED)
    verify(ReadOnlyScanner(fake()).scan(grant,root) { true }.status == ScanStatus.CANCELED)
    val canceledTree = fake()
    verify(ReadOnlyScanner(canceledTree).scan(grant,root) { canceledTree.reads > 0 }.candidates.isEmpty())
    val broken = Fake(mapOf(root to complete(photo,child),folder to DirectoryListing(emptyList(),ListingStatus.UNAVAILABLE)))
    val unavailable = ReadOnlyScanner(broken).scan(grant,root)
    verify(unavailable.status == ScanStatus.UNAVAILABLE && unavailable.candidates.size == 1)
    val deniedChild = Fake(mapOf(root to complete(photo,child),folder to DirectoryListing(emptyList(),ListingStatus.DENIED)))
    verify(ReadOnlyScanner(deniedChild).scan(grant,root).candidates.isEmpty())
    val wrongParent = Fake(mapOf(root to complete(gif)))
    verify(ReadOnlyScanner(wrongParent).scan(grant,root).status == ScanStatus.PARTIAL)
    val duplicate = ReadOnlyScanner(Fake(mapOf(root to complete(photo,photo)))).scan(grant,root)
    verify(duplicate.status == ScanStatus.PARTIAL && duplicate.candidates.size == 1)
    val cycle = ReadOnlyScanner(Fake(mapOf(root to complete(child),folder to complete(entry("root",folder,null,true))))).scan(grant,root)
    verify(cycle.status == ScanStatus.PARTIAL && cycle.inspected == 2)
    val partial = ReadOnlyScanner(Fake(mapOf(root to DirectoryListing(listOf(photo),ListingStatus.PARTIAL)))).scan(grant,root)
    verify(partial.status == ScanStatus.PARTIAL)
    val unknown = ReadOnlyScanner(Fake(mapOf(root to complete(entry("unknown",mime=null))))).scan(grant,root)
    verify(unknown.candidates.isEmpty())
    val many = (1..10_000).map { entry("$it") }
    val large = ReadOnlyScanner(Fake(mapOf(root to DirectoryListing(many,ListingStatus.COMPLETE)))).scan(grant,root)
    verify(large.status == ScanStatus.COMPLETE && large.candidates.size == 10_000)
    val hiddenDir = entry("hidden", mime = null, dir = true).copy(name = ".cache")
    val trash = entry("trash").copy(name = ".trashed-123-IMG.jpg")
    val hiddenPhoto = entry("hidden-photo").copy(name = ".private.jpg")
    val visible = entry("visible").copy(name = "holiday.jpg")
    val hiddenTree = Fake(mapOf(root to complete(hiddenDir, trash, hiddenPhoto, visible)))
    val hiddenScan = ReadOnlyScanner(hiddenTree).scan(grant,root)
    verify(hiddenScan.status == ScanStatus.COMPLETE)
    verify(hiddenScan.inspected == 4 && hiddenTree.reads == 1)
    verify(hiddenScan.candidates.map { it.entry } == listOf(visible))
    val hiddenLimited = ReadOnlyScanner(hiddenTree, 2).scan(grant,root)
    verify(hiddenLimited.status == ScanStatus.PARTIAL && hiddenLimited.inspected == 2)
    verify(hiddenLimited.candidates.isEmpty())
    for (count in listOf(1500, 5000, 10000)) {
        val mixed = (1..count).map { i -> entry("mixed-$i").copy(name = if (i % 5 == 0) ".trashed-$i.jpg" else "image-$i.jpg") }
        val scan = ReadOnlyScanner(Fake(mapOf(root to DirectoryListing(mixed, ListingStatus.COMPLETE)))).scan(grant, root)
        verify(scan.status == ScanStatus.COMPLETE && scan.inspected == count)
        verify(scan.candidates.size == count - count / 5)
        verify(scan.candidates.none { it.entry.name.startsWith('.') })
    }
    val nd = checkNotNull(normal.diagnostics)
    verify(nd.accounted == normal.inspected)
    verify(nd.photos == 1 && nd.gifs == 1 && nd.videos == 1 && nd.directories == 1)
    verify(nd.unsupportedMime == 1 && nd.unknownMime == 0)
    val hd = checkNotNull(hiddenScan.diagnostics)
    verify(hd.accounted == 4 && hd.photos == 1)
    verify(hd.trashedFiles == 1 && hd.hiddenFiles == 1 && hd.hiddenDirectories == 1)
    verify(hiddenLimited.diagnostics?.budgetReached == true)
    verify(hiddenLimited.diagnostics?.partialListings == 1)
    verify(exact.diagnostics?.budgetReached == false)
    verify(pending.diagnostics?.budgetReached == true)
    verify(duplicate.diagnostics?.invalidEntries == 1)
    verify(unknown.diagnostics?.unknownMime == 1)
    verify(partial.diagnostics?.partialListings == 1 && partial.diagnostics?.budgetReached == false)
    verify(ReadOnlyScanner(denied).scan(grant,root).diagnostics == null)
    verify(ReadOnlyScanner(fake()).scan(grant,root) { true }.diagnostics == null)
    // An entire hidden subtree is skipped, not counted as inspected descendants.
    val nestedHidden = Fake(mapOf(root to complete(hiddenDir, visible),
        hiddenDir.id to DirectoryListing(List(816) { entry("nested-$it", hiddenDir.id) }, ListingStatus.COMPLETE)))
    val skipped = ReadOnlyScanner(nestedHidden).scan(grant,root)
    verify(nestedHidden.reads == 1 && skipped.inspected == 2 && skipped.candidates.size == 1)
    verify(skipped.diagnostics?.hiddenDirectories == 1 && skipped.diagnostics?.accounted == 2)
    for (count in listOf(1500, 5000, 10000)) {
        val mixed = (1..count).map { i -> entry("diagnostic-$i").copy(name = if (i % 5 == 0) ".trashed-$i.jpg" else "image-$i.jpg") }
        val scan = ReadOnlyScanner(Fake(mapOf(root to DirectoryListing(mixed, ListingStatus.COMPLETE)))).scan(grant, root)
        val d = checkNotNull(scan.diagnostics)
        verify(d.accounted == count && d.trashedFiles == count / 5 && d.photos == count - count / 5)
    }
    println("STORAGE_SMOKE_PASS: $checks checks")
}
