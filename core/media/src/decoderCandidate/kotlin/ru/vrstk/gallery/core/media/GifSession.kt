package ru.vrstk.gallery.core.media

import android.graphics.ImageDecoder
import android.graphics.drawable.AnimatedImageDrawable
import ru.vrstk.gallery.core.domain.PlaybackTicket

// Candidate for API28+. Source acquisition/decode runs on the media worker.
// Return only an authorized drawable; the UI owner must detach and stop it on exit/revocation.
// Dimensions are bounded, but animation frame count, decode memory and timing still need native tests.
object GifDecoder {
    fun decode(ticket: PlaybackTicket, authorized: (PlaybackTicket) -> Boolean,
               source: () -> ImageDecoder.Source?): AnimatedImageDrawable? {
        fun allowed() = try { authorized(ticket) } catch (_: SecurityException) { false }
        if (!allowed()) return null
        return try {
            val input = source() ?: return null
            if (!allowed()) return null
            val drawable = ImageDecoder.decodeDrawable(input) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                require(w > 0 && h > 0 && w.toLong() * h <= 16_000_000L)
                val ratio = minOf(1.0, 1024.0 / maxOf(w,h))
                decoder.setTargetSize(maxOf(1,(w * ratio).toInt()), maxOf(1,(h * ratio).toInt()))
                decoder.setOnPartialImageListener { false }
            } as? AnimatedImageDrawable ?: return null
            if (!allowed()) { drawable.stop(); null } else drawable
        } catch (_: SecurityException) { null }
          catch (_: IllegalArgumentException) { null }
          catch (_: java.io.IOException) { null }
    }

    // Invoke on the UI thread after rechecking authorization and attaching to a visible host.
    fun start(drawable: AnimatedImageDrawable, ticket: PlaybackTicket,
              authorized: (PlaybackTicket) -> Boolean): Boolean {
        val valid = try { authorized(ticket) } catch (_: SecurityException) { false }
        if (!valid) { drawable.stop(); return false }
        drawable.start()
        return true
    }

    fun stop(drawable: AnimatedImageDrawable) { drawable.stop() }
}
