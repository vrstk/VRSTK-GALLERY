package ru.vrstk.gallery.smoke

import java.io.IOException
import java.util.concurrent.CancellationException
import kotlin.coroutines.*
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

private fun <T> immediate(block: suspend () -> T): T {
    var completed: Result<T>? = null
    block.startCoroutine(object : Continuation<T> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<T>) { completed = result }
    })
    return checkNotNull(completed).getOrThrow()
}

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks + 1} failed" }; checks++ }
    val grant = ReadGrant(RootId("fixture"), 1)
    val root = DocumentId("root")
    val file = StorageEntry(DocumentId("file"), root, "Фото.jpg", "image/jpeg", false)
    class Tree : ReadOnlyTree {
        var error: Exception? = null
        override fun isCurrent(grant: ReadGrant) = true
        override fun children(grant: ReadGrant, parent: DocumentId, limit: Int): DirectoryListing {
            error?.let { throw it }
            return DirectoryListing(listOf(file), ListingStatus.COMPLETE)
        }
    }
    class Store : PublicIndexStore {
        var data = RootIndex(grant)
        var loadError: Exception? = null
        var commitError: Exception? = null
        var duringLoad: () -> Unit = {}
        override suspend fun load(grant: ReadGrant): RootIndex {
            duringLoad(); loadError?.let { throw it }; return data
        }
        override suspend fun commit(expected: RootIndex, update: IndexUpdate.Accepted): Boolean {
            if (data != expected) return false
            data = update.next
            commitError?.let { throw it }
            return true
        }
    }
    val tree = Tree(); val store = Store(); var number = 0
    fun session() = LibrarySession(tree, grant, root, store, { true }, {
        number++; AssetId("a$number") to LocationId("l$number")
    })
    val s = session()
    fun refresh() = immediate { s.refresh(100) }
    val initial = refresh()
    verify(initial.status == LibraryStatus.READY)
    val id = initial.library!!.gallery().single().id
    verify(s.viewer(id, initial.revision!!) != null)
    var clearedDuringLoad = false
    store.duringLoad = { clearedDuringLoad = s.view().library == null }
    store.loadError = IOException("fixture")
    verify(refresh().status == LibraryStatus.UNAVAILABLE)
    verify(clearedDuringLoad)
    verify(s.view().library == null && s.viewer(id, initial.revision) == null)
    store.loadError = null; store.duringLoad = {}
    verify(refresh().library!!.gallery().single().id == id)
    tree.error = IllegalStateException("fixture")
    verify(refresh().status == LibraryStatus.UNAVAILABLE && s.view().library == null)
    tree.error = null
    verify(refresh().status == LibraryStatus.READY)
    val before = store.data.sequence
    store.commitError = IOException("commit acknowledgement lost")
    verify(refresh().status == LibraryStatus.CONFLICT)
    verify(s.view().library == null && store.data.sequence == before + 1)
    store.commitError = null
    verify(refresh().library!!.gallery().single().id == id)
    store.loadError = CancellationException("fixture")
    verify(runCatching { refresh() }.exceptionOrNull() is CancellationException)
    verify(s.view().status == LibraryStatus.CANCELED && s.view().library == null)
    store.loadError = null
    verify(refresh().status == LibraryStatus.READY)
    store.loadError = SecurityException("fixture")
    verify(refresh().status == LibraryStatus.DENIED)
    store.loadError = null
    verify(refresh().status == LibraryStatus.DENIED && s.view().library == null)
    val other = session()
    verify(immediate { other.refresh(200) }.library!!.gallery().single().id == id)
    println("REFRESH_FAILURE_SMOKE_PASS: $checks checks")
}
