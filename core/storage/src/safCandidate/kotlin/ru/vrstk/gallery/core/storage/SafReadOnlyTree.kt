package ru.vrstk.gallery.core.storage

import android.app.Activity
import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.os.CancellationSignal
import android.os.OperationCanceledException
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import ru.vrstk.gallery.core.domain.ReadOnlyTree
import ru.vrstk.gallery.core.model.*

// Candidate only. Use on a single I/O worker with a fresh instance per scan.
// Provider identity and generation come from the trusted composition root, not user text.
object SafFolderPicker {
    fun intent(): Intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(
        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
    )

    // Called only for a result delivered by the system picker.
    fun persistReadGrant(resolver: ContentResolver, resultCode: Int, result: Intent?): Uri? {
        if (resultCode != Activity.RESULT_OK || result == null) return null
        val uri = result.data ?: return null
        if (!isRootTree(uri)) return null
        if ((result.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) == 0 ||
            (result.flags and Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION) == 0) return null
        return try {
            resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            uri.takeIf { hasReadGrant(resolver, it) }
        } catch (_: SecurityException) { null } catch (_: IllegalArgumentException) { null }
    }

    internal fun isRootTree(uri: Uri): Boolean =
        uri.scheme == ContentResolver.SCHEME_CONTENT && !uri.authority.isNullOrBlank() &&
            DocumentsContract.isTreeUri(uri) && uri.pathSegments.size == 2 &&
            uri.pathSegments.first() == "tree" && uri.query == null && uri.fragment == null

    internal fun hasReadGrant(resolver: ContentResolver, uri: Uri): Boolean =
        resolver.persistedUriPermissions.any { it.uri == uri && it.isReadPermission }
}

class SafReadOnlyTree(
    private val resolver: ContentResolver,
    private val treeUri: Uri,
    private val boundGrant: ReadGrant,
    private val currentGrant: () -> ReadGrant?,
    private val cancellation: CancellationSignal? = null
) : ReadOnlyTree {
    init { require(SafFolderPicker.isRootTree(treeUri)) }
    val rootDocument = DocumentId(DocumentsContract.getTreeDocumentId(treeUri))
    private val knownDirectories = hashSetOf(rootDocument)

    override fun isCurrent(grant: ReadGrant): Boolean =
        grant == boundGrant && currentGrant() == boundGrant &&
            SafFolderPicker.hasReadGrant(resolver, treeUri)

    override fun children(grant: ReadGrant, parent: DocumentId, limit: Int): DirectoryListing {
        require(limit in 1..100_000)
        fun denied() = DirectoryListing(emptyList(), ListingStatus.DENIED)
        fun unavailable() = DirectoryListing(emptyList(), ListingStatus.UNAVAILABLE)
        if (!isCurrent(grant) || parent !in knownDirectories) return denied()
        val uri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parent.value)
        val columns = arrayOf(
            Document.COLUMN_DOCUMENT_ID, Document.COLUMN_DISPLAY_NAME, Document.COLUMN_MIME_TYPE,
            Document.COLUMN_SIZE, Document.COLUMN_LAST_MODIFIED, Document.COLUMN_FLAGS
        )
        return try {
            val cursor = resolver.query(uri, columns, null, null, null, cancellation) ?: return unavailable()
            cursor.use { c ->
                val rows = mutableListOf<StorageEntry>()
                var partial = false
                var visited = 0
                val idColumn = c.getColumnIndexOrThrow(Document.COLUMN_DOCUMENT_ID)
                val nameColumn = c.getColumnIndexOrThrow(Document.COLUMN_DISPLAY_NAME)
                val mimeColumn = c.getColumnIndexOrThrow(Document.COLUMN_MIME_TYPE)
                val sizeColumn = c.getColumnIndexOrThrow(Document.COLUMN_SIZE)
                val modifiedColumn = c.getColumnIndexOrThrow(Document.COLUMN_LAST_MODIFIED)
                val flagsColumn = c.getColumnIndexOrThrow(Document.COLUMN_FLAGS)
                while (c.moveToNext()) {
                    if (visited++ >= limit) { partial = true; break }
                    cancellation?.throwIfCanceled()
                    if (!isCurrent(grant)) return denied()
                    val id = c.getString(idColumn)
                    val name = c.getString(nameColumn)
                    val mime = c.getString(mimeColumn)
                    if (id.isNullOrBlank() || name.isNullOrBlank() || mime.isNullOrBlank()) {
                        partial = true
                        continue
                    }
                    val directory = mime == Document.MIME_TYPE_DIR
                    val flags = if (c.isNull(flagsColumn)) 0 else c.getInt(flagsColumn)
                    // Do not assume virtual files can be opened as original bytes.
                    if ((flags and Document.FLAG_VIRTUAL_DOCUMENT) != 0) { partial = true; continue }
                    val entry = StorageEntry(
                        DocumentId(id), parent, name, mime, directory,
                        if (c.isNull(sizeColumn)) null else c.getLong(sizeColumn).takeIf { it >= 0 },
                        if (c.isNull(modifiedColumn)) null else c.getLong(modifiedColumn).takeIf { it > 0 }
                    )
                    rows.add(entry)
                }
                if (!isCurrent(grant)) return denied()
                val extras = c.extras
                if (extras.getBoolean(DocumentsContract.EXTRA_LOADING) ||
                    extras.containsKey(DocumentsContract.EXTRA_ERROR)) partial = true
                // Only register directories obtained through this authorized listing.
                rows.filter { it.directory }.forEach { knownDirectories.add(it.id) }
                DirectoryListing(rows, if (partial) ListingStatus.PARTIAL else ListingStatus.COMPLETE)
            }
        } catch (_: SecurityException) { denied() }
          catch (_: OperationCanceledException) { unavailable() }
          catch (_: IllegalArgumentException) { unavailable() }
          catch (_: IllegalStateException) { unavailable() }
    }
}
