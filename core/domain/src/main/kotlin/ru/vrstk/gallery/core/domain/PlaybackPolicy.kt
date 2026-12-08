package ru.vrstk.gallery.core.domain

data class PlaybackTicket(val assetId: String, val locationId: String, val generation: Long) {
    init { require(assetId.isNotBlank() && locationId.isNotBlank() && generation >= 0) }
}
data class PlaybackState(val ticket: PlaybackTicket? = null, val playing: Boolean = false,
    val positionMs: Long = 0, val durationMs: Long? = null, val seekable: Boolean = false)

object PlaybackPolicy {
    fun open(ticket: PlaybackTicket, current: PlaybackTicket?, rememberedMs: Long?, rememberEnabled: Boolean): PlaybackState =
        if (ticket != current) PlaybackState() else PlaybackState(ticket,
            positionMs = if (rememberEnabled) (rememberedMs ?: 0).coerceAtLeast(0) else 0)
    fun revalidate(state: PlaybackState, current: PlaybackTicket?): PlaybackState =
        if (state.ticket != null && state.ticket == current) state else PlaybackState()
    fun metadata(state: PlaybackState, current: PlaybackTicket?, durationMs: Long?, seekable: Boolean): PlaybackState {
        val safe = revalidate(state,current)
        if (safe.ticket == null) return safe
        val duration = durationMs?.takeIf { it >= 0 }
        return safe.copy(durationMs = duration, seekable = seekable,
            positionMs = if (!seekable) 0 else duration?.let { minOf(it,safe.positionMs) } ?: safe.positionMs)
    }
    fun play(state: PlaybackState, current: PlaybackTicket?, requested: Boolean): PlaybackState {
        val safe = revalidate(state,current)
        return safe.copy(playing = requested && safe.ticket != null)
    }
    fun seek(state: PlaybackState, current: PlaybackTicket?, targetMs: Long): PlaybackState {
        val safe = revalidate(state,current)
        return if (!safe.seekable || safe.ticket == null) safe else safe.copy(positionMs =
            targetMs.coerceIn(0,safe.durationMs ?: Long.MAX_VALUE))
    }
    fun savedPosition(state: PlaybackState, current: PlaybackTicket?, enabled: Boolean): Long? =
        state.positionMs.takeIf { enabled && state.ticket != null && state.ticket == current && state.seekable }
}
