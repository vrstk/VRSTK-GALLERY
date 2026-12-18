package ru.vrstk.gallery.core.media

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import ru.vrstk.gallery.core.model.LocationId

// Candidate for API28+. Call on an I/O worker; obtain source only from the scoped read port.
// No disk cache, arbitrary path or fallback to an unverified source.
data class ThumbnailRequest(val location: LocationId, val grantGeneration: Long,
                            val previewEpoch: Long, val maxEdge: Int = 256) {
    init { require(grantGeneration >= 0 && previewEpoch >= 0); require(maxEdge in 32..1600) }
}
sealed interface ThumbnailResult {
    data class Ready(val bitmap: Bitmap, val sourceAspect: Double) : ThumbnailResult
    object Unavailable : ThumbnailResult
    object Denied : ThumbnailResult
    data class Failed(val reason: DecodeFailure) : ThumbnailResult
}

// Stable diagnostic categories: never expose source URI, filename or exception message.
enum class DecodeFailure(val code: String) {
    NO_SOURCE("D01"), SOURCE_READ("D02"), INCOMPLETE("D03"), MALFORMED("D04"),
    SOURCE_DIMENSIONS("D05"), OUTPUT_DIMENSIONS("D06"), DECODER_ARGUMENT("D07"),
    OTHER_DECODE("D08"), PROVIDER_STATE("D09")
}

private class InvalidSourceDimensions : IllegalArgumentException()

class BoundedThumbnailDecoder {
    // Authorization must check the actual location, grant and preview epoch each time.
    fun decode(request: ThumbnailRequest, authorized: (ThumbnailRequest) -> Boolean,
               source: () -> ImageDecoder.Source?): ThumbnailResult {
        fun allowed() = try { authorized(request) } catch (_: SecurityException) { false }
        fun failure(reason: DecodeFailure): ThumbnailResult =
            if (allowed()) ThumbnailResult.Failed(reason) else ThumbnailResult.Denied
        if (!allowed()) return ThumbnailResult.Denied
        return try {
            val input = source() ?: return failure(DecodeFailure.NO_SOURCE)
            if (!allowed()) return ThumbnailResult.Denied
            var sourceAspect = 1.0
            val bitmap = ImageDecoder.decodeBitmap(input) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                if (!allowed()) throw SecurityException("Inactive read grant")
                if (w <= 0 || h <= 0 || w.toLong() * h > 100_000_000L) throw InvalidSourceDimensions()
                sourceAspect = w.toDouble() / h
                val ratio = minOf(1.0, request.maxEdge.toDouble() / maxOf(w,h))
                decoder.setTargetSize(maxOf(1,(w * ratio).toInt()), maxOf(1,(h * ratio).toInt()))
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setOnPartialImageListener { false }
            }
            if (!allowed()) {
                bitmap.recycle()
                ThumbnailResult.Denied
            } else if (bitmap.width !in 1..request.maxEdge || bitmap.height !in 1..request.maxEdge) {
                bitmap.recycle()
                ThumbnailResult.Failed(DecodeFailure.OUTPUT_DIMENSIONS)
            } else ThumbnailResult.Ready(bitmap, sourceAspect)
        } catch (_: SecurityException) { ThumbnailResult.Denied }
          catch (_: InvalidSourceDimensions) { failure(DecodeFailure.SOURCE_DIMENSIONS) }
          catch (e: ImageDecoder.DecodeException) {
              if (e.cause is SecurityException) ThumbnailResult.Denied
              else failure(when (e.error) {
                  ImageDecoder.DecodeException.SOURCE_EXCEPTION -> DecodeFailure.SOURCE_READ
                  ImageDecoder.DecodeException.SOURCE_INCOMPLETE -> DecodeFailure.INCOMPLETE
                  ImageDecoder.DecodeException.SOURCE_MALFORMED_DATA -> DecodeFailure.MALFORMED
                  else -> DecodeFailure.OTHER_DECODE
              })
          }
          catch (_: IllegalArgumentException) { failure(DecodeFailure.DECODER_ARGUMENT) }
          catch (_: java.io.IOException) { failure(DecodeFailure.SOURCE_READ) }
          catch (_: IllegalStateException) { failure(DecodeFailure.PROVIDER_STATE) }
    }
}
