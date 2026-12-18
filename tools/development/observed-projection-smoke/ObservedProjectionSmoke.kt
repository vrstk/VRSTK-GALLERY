package ru.vrstk.gallery.smoke

import kotlin.coroutines.*
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

// No Room or Android runtime: a synchronous fake store models a reopened persistent index.
private fun <T> runSync(block: suspend () -> T): T {
    var result: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(value: Result<T>) { result = value }
    })
    return checkNotNull(result).getOrThrow()
}

fun main() = runSync {
    val grant = ReadGrant(RootId("synthetic-root"), 1)
    val root = DocumentId("root")
    fun entry(id: String, name: String = "$id.jpg") =
        StorageEntry(DocumentId(id), root, name, "image/jpeg", false)
    var listing = DirectoryListing(listOf(entry("one"), entry("two")), ListingStatus.COMPLETE)
    var allowed = true
    var commitAllowed = true
    var revokeOnCommit = false
    var stored = RootIndex(grant)
    val tree = object : ReadOnlyTree {
        override fun isCurrent(grant: ReadGrant) = allowed
        override fun children(grant: ReadGrant, parent: DocumentId, limit: Int) = listing
    }
    val store = object : PublicIndexStore {
        override suspend fun load(grant: ReadGrant) = stored.takeIf { it.grant == grant }
        override suspend fun commit(expected: RootIndex, update: IndexUpdate.Accepted): Boolean {
            if (!commitAllowed || expected != stored) return false
            stored = update.next
            if (revokeOnCommit) allowed = false
            return true
        }
    }
    var allocated = 0
    fun session() = LibrarySession(tree, grant, root, store, { true }, {
        allocated++
        AssetId("asset-$allocated") to LocationId("location-$allocated")
    })
    var n = 0
    fun verify(value: Boolean) { check(value) { "check ${n + 1}" }; n++ }
    val first = session().refresh(100)
    val two = first.library!!.search("two.jpg").single().id
    verify(first.status == LibraryStatus.READY && first.library!!.gallery().size == 2)
    verify(allocated == 2)
    listing = DirectoryListing(listOf(entry("one")), ListingStatus.PARTIAL)
    val second = session()
    val partial = second.refresh(200)
    verify(partial.status == LibraryStatus.PARTIAL && partial.library!!.gallery().size == 1)
    verify(partial.library!!.search("two").isEmpty())
    verify(second.viewer(two, partial.revision!!) == null)
    verify(stored.rows.size == 2 && stored.rows.single { it.assetId == two }.availability == Availability.AVAILABLE)
    verify(partial.diagnostics?.photos == 1 && partial.diagnostics?.partialListings == 1)
    listing = DirectoryListing(listOf(entry("one"), entry("two", ".trashed-two.jpg")), ListingStatus.COMPLETE)
    val hidden = session().refresh(300)
    verify(hidden.library!!.search("two").isEmpty())
    verify(stored.rows.single { it.assetId == two }.availability == Availability.STALE)
    verify(hidden.diagnostics?.trashedFiles == 1)
    listing = DirectoryListing(listOf(entry("one"), entry("two")), ListingStatus.COMPLETE)
    val restored = session().refresh(400)
    verify(restored.library!!.search("two").single().id == two && allocated == 2)
    verify(restored.revision == 4L)
    val canceled = second.refresh(500) { true }
    verify(canceled.status == LibraryStatus.CANCELED && canceled.library == null && canceled.diagnostics == null)
    verify(second.view().library == null && stored.sequence == 4L)
    commitAllowed = false
    val conflict = session().refresh(600)
    verify(conflict.status == LibraryStatus.CONFLICT && conflict.library == null)
    verify(stored.sequence == 4L)
    commitAllowed = true
    revokeOnCommit = true
    val revoked = session().refresh(700)
    verify(revoked.status == LibraryStatus.DENIED && revoked.library == null && revoked.diagnostics == null)
    verify(stored.sequence == 5L)
    verify(session().refresh(800).status == LibraryStatus.DENIED)
    println("OBSERVED_PROJECTION_SMOKE_PASS: $n checks (JVM, fake store)")
}
