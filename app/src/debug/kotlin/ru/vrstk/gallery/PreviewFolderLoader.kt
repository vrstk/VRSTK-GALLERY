package ru.vrstk.gallery

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.os.CancellationSignal
import android.provider.DocumentsContract
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.vrstk.gallery.core.database.PersistentPublicIndex
import ru.vrstk.gallery.core.database.RoomPublicIndexStore
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.storage.SafReadOnlyTree
import java.util.UUID

// Shared by the gallery and isolated on-device diagnostic. Execute on IO dispatcher.
// A single process-wide worker owns all scan/journal/index transitions.
private val PreviewIndexWorker = Mutex()
internal val PreviewProjectionFence = ProjectionWorkerFence()

internal class PreviewFolderLoader(context: Context) {
    private val applicationContext = context.applicationContext
    private val contentResolver = applicationContext.contentResolver
    private val preferences = applicationContext.getSharedPreferences("developer-preview", Context.MODE_PRIVATE)

    suspend fun load(explicit: Uri?, revokedToken: String?, signal: CancellationSignal,
                     lease: ProjectionWorkerFence.Lease): PreviewFolder = PreviewIndexWorker.withLock {
        currentCoroutineContext().ensureActive()
        PreviewProjectionFence.drain()
        currentCoroutineContext().ensureActive()
        if (!lease.isCurrent() || signal.isCanceled) PreviewFolder()
        else readFolder(explicit, revokedToken, signal, lease)
    }

    private suspend fun readFolder(explicit: Uri?, revokedToken: String?, signal: CancellationSignal,
                                   lease: ProjectionWorkerFence.Lease): PreviewFolder {
        fun active() = lease.isCurrent() && !signal.isCanceled
        fun failure(status: LibraryStatus) = PreviewFolder(LibraryView(status, null, null))
        fun authorized(token: String): Boolean {
            val uri = Uri.parse(token)
            return isLocalFolder(uri) && hasPreviewReadGrant(contentResolver, uri)
        }
        if (!active()) return failure(LibraryStatus.CANCELED)
        val journal = PreviewRootBindingStore(applicationContext)
        val previous = journal.read()
        val uninitialized = journal.isUninitialized()
        val legacy = if (uninitialized) preferences.getString("local-folder", null) else null
        // A private Room database contains only index metadata, never image bytes.
        val database = PersistentPublicIndex.open(applicationContext)
        try {
            val dao = database.index()
            val resolver = RootSelectionCoordinator(journal, ::authorized, dao::forgetRoot) {
                check(active())
                RootId(UUID.randomUUID().toString())
            }
            val activation = resolver.resolve(uninitialized, legacy, explicit?.toString(), revokedToken)
            if (activation !is RootActivation.Ready) return failure(LibraryStatus.CONFLICT)
            if (!active()) return failure(LibraryStatus.CANCELED)
            val binding = activation.binding ?: return failure(
                if (previous is RootJournal.Active || legacy != null) LibraryStatus.DENIED else LibraryStatus.NOT_LOADED)
            val uri = Uri.parse(binding.sourceToken)
            val grant = binding.grant
            if (!authorized(binding.sourceToken)) return PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null), uri, lease = lease)
            // Release only the known retired selection, never enumerate or release unrelated grants.
            if (active() && explicit != null && previous is RootJournal.Active &&
                previous.binding.sourceToken != binding.sourceToken && explicit == uri) {
                try {
                    contentResolver.releasePersistableUriPermission(Uri.parse(previous.binding.sourceToken),
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) { }
                  catch (_: IllegalArgumentException) { }
            }
            if (!dao.ensureRoot(grant)) return failure(LibraryStatus.CONFLICT)
            val tree = SafReadOnlyTree(contentResolver, uri, grant, { grant.takeIf { active() } }, signal)
            val store = RoomPublicIndexStore(dao)
            val session = LibrarySession(tree, grant, tree.rootDocument, store,
                { it.kind == MediaKind.PHOTO }, { AssetId(UUID.randomUUID().toString()) to LocationId(UUID.randomUUID().toString()) })
            return try {
                val view = session.refresh(System.currentTimeMillis()) { !active() }
                val visibleIds = view.library?.gallery(MediaFilter.PHOTO).orEmpty().mapTo(hashSetOf()) { it.id }
                val photos = if (view.revision != null && tree.isCurrent(grant)) {
                    store.load(grant)?.takeIf { it.sequence == view.revision }?.rows.orEmpty().filter {
                        it.assetId in visibleIds && it.kind == MediaKind.PHOTO && it.availability == Availability.AVAILABLE
                    }.associateBy { it.assetId }
                } else emptyMap()
                if (active() && !authorized(binding.sourceToken))
                    return PreviewFolder(LibraryView(LibraryStatus.DENIED, null, null), uri, lease = lease)
                if (photos.keys != visibleIds) return failure(LibraryStatus.CONFLICT)
                val name = if (tree.isCurrent(grant)) readFolderName(uri, signal) else null
                PreviewFolder(view, uri, photos, name, lease)
            } finally { session.close() }
        } finally { database.close() }
    }

    private fun readFolderName(treeUri: Uri, signal: CancellationSignal): String? {
        val document = DocumentsContract.buildDocumentUriUsingTree(treeUri, DocumentsContract.getTreeDocumentId(treeUri))
        return try {
            contentResolver.query(document, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null, signal)?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0)?.takeIf(String::isNotBlank) else null
                }
        } catch (_: SecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

}

internal fun isLocalFolder(uri: Uri): Boolean =
    uri.scheme == ContentResolver.SCHEME_CONTENT && uri.authority in setOf(
        "com.android.externalstorage.documents",
        "com.android.providers.downloads.documents",
        "com.android.providers.media.documents"
    ) && DocumentsContract.isTreeUri(uri) && uri.pathSegments.size == 2 &&
    uri.pathSegments.first() == "tree" && uri.query == null && uri.fragment == null

