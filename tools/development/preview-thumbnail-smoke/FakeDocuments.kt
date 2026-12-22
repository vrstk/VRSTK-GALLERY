package android.provider

import android.net.Uri

object DocumentsContract {
    fun buildDocumentUriUsingTree(root: Uri, id: String) = Uri(root.value + "/" + id)
    object Document {
        const val COLUMN_DOCUMENT_ID = "id"
        const val COLUMN_DISPLAY_NAME = "name"
        const val COLUMN_MIME_TYPE = "mime"
        const val COLUMN_SIZE = "size"
        const val COLUMN_LAST_MODIFIED = "modified"
    }
}
