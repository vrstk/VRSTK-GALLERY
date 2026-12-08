package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.domain.*

fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value) { "check ${checks + 1} failed" }; checks++ }
    val root = DocumentId("r")
    val sub = DocumentId("sub")
    val file = StorageEntry(DocumentId("f"), root, "Я.jpg", "image/jpeg", false)
    val first = StorageEntry(DocumentId("a"), root, "А.jpg", "image/jpeg", false)
    val folder = StorageEntry(sub, root, "Папка 🌿", null, true)
    val nested = StorageEntry(DocumentId("v"), sub, "Видео.mp4", "video/mp4", false)
    val grant = ReadGrant(RootId("root"), 1)
    class Fake : ReadOnlyTree {
        var allowed = true
        var partial = false
        var unavailable = false
        var reads = 0
        override fun isCurrent(grant: ReadGrant) = allowed
        override fun children(grant: ReadGrant, parent: DocumentId, limit: Int): DirectoryListing {
            reads++
            if (unavailable) return DirectoryListing(emptyList(), ListingStatus.UNAVAILABLE)
            val rows = if (parent == root) listOf(file,folder,first) else listOf(nested)
            return DirectoryListing(rows.take(limit), if (partial || rows.size > limit) ListingStatus.PARTIAL else ListingStatus.COMPLETE)
        }
    }
    val fake = Fake()
    val browser = FolderBrowser(fake,grant,root)
    verify(browser.open(sub) == null && fake.reads == 0)
    val start = browser.refresh()
    verify(start.status == ListingStatus.COMPLETE)
    verify(start.entries.map { it.id } == listOf(sub,first.id,file.id))
    verify(browser.open(file.id) == null && fake.reads == 1)
    verify(browser.open(DocumentId("outside")) == null && fake.reads == 1)
    val inside = browser.open(sub)!!
    verify(inside.breadcrumbs.last() == folder.name && inside.entries == listOf(nested))
    verify(browser.open(sub) == null)
    verify(browser.back()!!.entries.size == 3)
    verify(browser.back() == null)
    fake.partial = true
    verify(browser.refresh().status == ListingStatus.PARTIAL)
    fake.unavailable = true
    verify(browser.refresh().entries.isEmpty())
    verify(browser.open(sub) == null)
    fake.unavailable = false
    browser.refresh()
    fake.allowed = false
    val denied = browser.open(sub)!!
    verify(denied.status == ListingStatus.DENIED && denied.breadcrumbs.isEmpty() && denied.entries.isEmpty())
    fake.allowed = true
    verify(browser.refresh().status == ListingStatus.DENIED)
    val limit = FolderBrowser(Fake(),grant,root,1).refresh()
    verify(limit.status == ListingStatus.PARTIAL && limit.entries.size == 1)
    println("BROWSER_SMOKE_PASS: $checks checks")
}
