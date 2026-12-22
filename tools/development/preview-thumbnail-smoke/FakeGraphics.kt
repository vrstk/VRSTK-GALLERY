package android.graphics

import android.content.ContentResolver
import android.net.Uri

// Deliberate JVM doubles: never included in an Android build.
class Bitmap(val width: Int, val height: Int) {
    var recycled = false
    val isRecycled get() = recycled
    val allocationByteCount get() = width * height * 4
    fun recycle() { check(!recycled); recycled = true }
}
class ImageDecoder {
    class Source(val w: Int, val h: Int, val error: Int? = null, val cause: Throwable? = null,
                 val overshoot: Boolean = false)
    class Size(val width: Int, val height: Int)
    class Info(val size: Size)
    class DecodeException(val error: Int, cause: Throwable?) : java.io.IOException(cause) {
        companion object { const val SOURCE_EXCEPTION = 1; const val SOURCE_INCOMPLETE = 2; const val SOURCE_MALFORMED_DATA = 3 }
    }
    var allocator = 0
    private var width = 0
    private var height = 0
    fun setTargetSize(w: Int, h: Int) { width = w; height = h }
    fun setOnPartialImageListener(listener: (DecodeException) -> Boolean) { check(!listener(DecodeException(2,null))) }
    companion object {
        const val ALLOCATOR_SOFTWARE = 1
        fun createSource(resolver: ContentResolver, uri: Uri): Source {
            check(uri.value == resolver.root.value + "/doc")
            if (!resolver.grant || !resolver.sourceReadable) throw SecurityException()
            resolver.decodes++
            return resolver.source
        }
        var last: Bitmap? = null
        fun decodeBitmap(s: Source, listener: (ImageDecoder, Info, Source) -> Unit): Bitmap {
            val d = ImageDecoder()
            listener(d, Info(Size(s.w,s.h)),s)
            if (s.error != null) throw DecodeException(s.error,s.cause)
            return Bitmap(d.width + if(s.overshoot) 1 else 0,d.height).also { last = it }
        }
    }
}
