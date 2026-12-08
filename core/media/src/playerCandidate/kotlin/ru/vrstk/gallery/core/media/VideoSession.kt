package ru.vrstk.gallery.core.media

import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MediaSource
import ru.vrstk.gallery.core.domain.PlaybackTicket

/**
 * Candidate. A dedicated player and source are injected by the trusted composition root.
 * The source must check scoped access on every open/read, not just at preparation.
 * Call on player.applicationLooper. Host must close on background, revocation and disposal.
 * No URI construction, automatic download, background playback or history writes here.
 */
class VideoSession(
    private val player: ExoPlayer,
    private val ticket: PlaybackTicket,
    private val authorized: (PlaybackTicket) -> Boolean
) : AutoCloseable {
    private var closed = false
    private var prepared = false

    private fun allowed(): Boolean {
        if (closed) return false
        val valid = try { authorized(ticket) } catch (_: SecurityException) { false }
        if (!valid) close()
        return valid
    }

    fun prepare(source: () -> MediaSource?): Boolean {
        if (!allowed() || prepared) return false
        val media = source() ?: return false
        if (!allowed()) return false
        try {
            player.playWhenReady = false
            player.repeatMode = Player.REPEAT_MODE_OFF
            player.setMediaSource(media)
            player.prepare()
            prepared = true
            return true
        } catch (e: RuntimeException) {
            close()
            throw e
        }
    }

    fun setPlaying(play: Boolean): Boolean {
        if (!allowed() || !prepared || !player.isCommandAvailable(Player.COMMAND_PLAY_PAUSE)) return false
        if (play) player.play() else player.pause()
        return true
    }

    fun seek(positionMs: Long): Boolean {
        if (!allowed() || !prepared || !player.isCurrentMediaItemSeekable ||
            !player.isCommandAvailable(Player.COMMAND_SEEK_IN_CURRENT_MEDIA_ITEM)) return false
        val duration = player.duration.takeIf { it >= 0 } ?: return false
        player.seekTo(positionMs.coerceIn(0,duration))
        return true
    }

    fun revalidate(): Boolean = allowed()

    override fun close() {
        if (closed) return
        closed = true
        prepared = false
        player.release()
    }
}
