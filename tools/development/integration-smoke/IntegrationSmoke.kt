package ru.vrstk.gallery.smoke

import kotlin.coroutines.*
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

// The fake store completes synchronously. No Android, external dependency or personal data.
private fun <T> runImmediate(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(value: Result<T>) { result = value }
    })
    return checkNotNull(result).getOrThrow()
}
fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks + 1} failed" }; checks++ }
    val grant = ReadGrant(RootId("fixture"),1)
    val root = DocumentId("root")
    fun entry(id: String, name: String, mime: String) = StorageEntry(DocumentId(id),root,name,mime,false)
    val photo = entry("a","Фото.jpg","image/jpeg")
    val video = entry("b","Видео.mp4","video/mp4")
    val trash = entry("trash", ".trashed-123-Фото.jpg", "image/jpeg")
    val gif = entry("c","Цветы.gif","image/gif")
    class Tree : ReadOnlyTree {
        var current = true
        var listing = DirectoryListing(listOf(photo,video,gif,trash), ListingStatus.COMPLETE)
        override fun isCurrent(grant: ReadGrant) = current
        override fun children(grant: ReadGrant, parent: DocumentId, limit: Int) = listing
    }
    class Store : PublicIndexStore {
        var data = RootIndex(grant)
        var reject = false
        var onCommit: () -> Unit = {}
        var commits = 0
        override suspend fun load(grant: ReadGrant) = data.takeIf { it.grant == grant }
        override suspend fun commit(expected: RootIndex, update: IndexUpdate.Accepted): Boolean {
            if (reject || data != expected) return false
            data = update.next; commits++; onCommit(); return true
        }
    }
    val tree = Tree(); val store = Store(); var number = 0; val blocked = mutableSetOf<DocumentId>()
    fun session() = LibrarySession(tree,grant,root,store,{ it.entry.id !in blocked },{
        number++; AssetId("a$number") to LocationId("l$number")
    })
    var s = session()
    verify(s.view().status == LibraryStatus.NOT_LOADED)
    val first = runImmediate { s.refresh(100) }
    verify(first.status == LibraryStatus.READY && first.revision == 1L)
    verify(first.library!!.gallery().size == 3)
    verify(first.library!!.gallery(MediaFilter.GIF).single().title == gif.name)
    verify(first.library!!.search("фото").single().title == photo.name)
    verify(first.library!!.search(".trashed").isEmpty())
    verify(store.data.rows.none { it.entry.id == trash.id })
    val firstId = first.library!!.gallery(MediaFilter.PHOTO).single().id
    val window = s.viewer(firstId,1)!!
    verify(window.current == firstId && window.previous == null && window.next != null)
    verify(s.viewer(firstId, 1, MediaFilter.PHOTO)?.next == null)
    blocked.add(photo.id)
    verify(s.view().library!!.gallery().size == 2)
    verify(s.viewer(firstId,1) == null)
    blocked.clear()
    tree.listing = DirectoryListing(listOf(photo.copy(name="Новое.jpg")), ListingStatus.PARTIAL)
    val partial = runImmediate { s.refresh(200) }
    verify(partial.status == LibraryStatus.PARTIAL && partial.revision == 2L)
    verify(partial.library!!.gallery().size == 3)
    verify(partial.library!!.search("новое").single().id == firstId)
    verify(s.viewer(firstId,1) == null)
    tree.listing = DirectoryListing(listOf(photo), ListingStatus.COMPLETE)
    val complete = runImmediate { s.refresh(300) }
    verify(complete.library!!.gallery().size == 1 && store.data.rows.size == 3)
    verify(store.data.rows.count { it.availability == Availability.STALE } == 2)
    verify(s.viewer(firstId,3)?.next == null)
    verify(runImmediate { s.refresh(400) { true } }.status == LibraryStatus.CANCELED)
    verify(store.commits == 3 && s.view().library == null)
    store.reject = true
    verify(runImmediate { s.refresh(500) }.status == LibraryStatus.CONFLICT)
    verify(s.view().library == null && store.commits == 3)
    store.reject = false
    tree.listing = DirectoryListing(emptyList(),ListingStatus.UNAVAILABLE)
    verify(runImmediate { s.refresh(600) }.status == LibraryStatus.UNAVAILABLE)
    verify(store.commits == 3)
    tree.listing = DirectoryListing(listOf(photo),ListingStatus.COMPLETE)
    store.onCommit = { tree.current = false }
    verify(runImmediate { s.refresh(700) }.status == LibraryStatus.DENIED)
    verify(store.commits == 4 && s.view().library == null)
    tree.current = true; store.onCommit = {}
    verify(runImmediate { s.refresh(800) }.status == LibraryStatus.DENIED)
    s = session()
    verify(runImmediate { s.refresh(900) }.library!!.gallery().single().id == firstId)
    tree.current = false
    verify(s.view().status == LibraryStatus.DENIED && s.viewer(firstId,5) == null)
    println("INTEGRATION_SMOKE_PASS: $checks checks")
}
