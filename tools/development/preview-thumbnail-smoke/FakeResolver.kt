package android.content

import android.net.Uri
import android.graphics.ImageDecoder

// Deliberate JVM doubles only, not Android or SAF runtime evidence.
data class Permission(val uri: Uri, val isReadPermission: Boolean)
class FakeCursor(private val columns: List<Any?>) : AutoCloseable {
    fun moveToFirst() = true
    fun moveToNext() = false
    fun getString(index: Int) = columns[index] as String?
    fun isNull(index: Int) = columns[index] == null
    fun getLong(index: Int) = columns[index] as Long
    override fun close() {}
}
class FakeDescriptor : AutoCloseable { override fun close() {} }
class ContentResolver(val root: Uri) {
    var grant = true
    var metadataReadable = true
    var sourceReadable = true
    var size: Long? = 100L
    var modified: Long? = 200L
    var name = "fixture.jpg"
    var source = ImageDecoder.Source(400, 200)
    var decodes = 0
    var queries = 0
    var opens = 0
    val persistedUriPermissions: List<Permission>
        get() = listOf(Permission(root, grant))
    @Suppress("UNUSED_PARAMETER")
    fun query(document: Uri, projection: Array<String>, selection: String?,
              args: Array<String>?, order: String?): FakeCursor? {
        check(document.value == root.value + "/doc")
        queries++
        return if (!metadataReadable) null
        else FakeCursor(listOf("doc", name, "image/jpeg", size, modified))
    }
    fun openAssetFileDescriptor(document: Uri, mode: String): FakeDescriptor? {
        check(document.value == root.value + "/doc" && mode == "r")
        opens++
        return if (grant && sourceReadable) FakeDescriptor() else null
    }
}
