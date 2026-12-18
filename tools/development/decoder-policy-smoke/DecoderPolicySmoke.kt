import android.graphics.ImageDecoder
import ru.vrstk.gallery.core.media.*
import ru.vrstk.gallery.core.model.LocationId
fun main() {
    val decoder = BoundedThumbnailDecoder()
    val request = ThumbnailRequest(LocationId("synthetic"), 1, 1, 256)
    var n = 0
    fun verify(b: Boolean) { check(b) { "check ${n+1}" }; n++ }
    fun decode(s: ImageDecoder.Source?) = decoder.decode(request,{true}) { s }
    fun failed(result: ThumbnailResult, reason: DecodeFailure) = verify(result == ThumbnailResult.Failed(reason))
    failed(decode(null),DecodeFailure.NO_SOURCE)
    failed(decode(ImageDecoder.Source(400,200,1)),DecodeFailure.SOURCE_READ)
    failed(decode(ImageDecoder.Source(400,200,2)),DecodeFailure.INCOMPLETE)
    failed(decode(ImageDecoder.Source(400,200,3)),DecodeFailure.MALFORMED)
    failed(decode(ImageDecoder.Source(400,200,99)),DecodeFailure.OTHER_DECODE)
    failed(decode(ImageDecoder.Source(0,200)),DecodeFailure.SOURCE_DIMENSIONS)
    failed(decode(ImageDecoder.Source(10001,10001)),DecodeFailure.SOURCE_DIMENSIONS)
    failed(decode(ImageDecoder.Source(400,200,overshoot=true)),DecodeFailure.OUTPUT_DIMENSIONS)
    verify(ImageDecoder.last!!.recycled)
    failed(decoder.decode(request,{true}) { throw IllegalArgumentException() },DecodeFailure.DECODER_ARGUMENT)
    failed(decoder.decode(request,{true}) { throw java.io.IOException() },DecodeFailure.SOURCE_READ)
    failed(decoder.decode(request,{true}) { throw IllegalStateException() },DecodeFailure.PROVIDER_STATE)
    verify(decode(ImageDecoder.Source(400,200,1,SecurityException())) == ThumbnailResult.Denied)
    verify(decoder.decode(request,{false}) { error("must not open") } == ThumbnailResult.Denied)
    var checks = 0
    verify(decoder.decode(request,{ ++checks < 4 }) { ImageDecoder.Source(400,200) } == ThumbnailResult.Denied)
    verify(ImageDecoder.last!!.recycled)
    val ready = decode(ImageDecoder.Source(400,200)) as ThumbnailResult.Ready
    verify(ready.bitmap.width == 256 && ready.bitmap.height == 128 && !ready.bitmap.recycled && ready.sourceAspect == 2.0)
    val small = decode(ImageDecoder.Source(32,16)) as ThumbnailResult.Ready
    verify(small.bitmap.width == 32 && small.bitmap.height == 16)
    val portrait = decode(ImageDecoder.Source(101, 403)) as ThumbnailResult.Ready
    verify(portrait.sourceAspect == 101.0 / 403 && portrait.bitmap.height == 256)
    var active = true
    verify(decoder.decode(request, { active }) {
        active = false
        throw java.io.IOException()
    } == ThumbnailResult.Denied)
    verify(DecodeFailure.entries.map{it.code}.distinct().size == 9)
    println("DECODER_POLICY_SMOKE_PASS: $n assertions (JVM doubles, not Android)")
}
