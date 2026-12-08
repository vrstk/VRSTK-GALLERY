package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.AssetId

// Window from a scoped query, not an entire library. All slots are freshly authorized.
data class ViewerWindow(val generation: Long, val current: AssetId,
    val previous: AssetId?, val next: AssetId?) {
    init { require(generation >= 0); require(listOfNotNull(previous,current,next).distinct().size == listOfNotNull(previous,current,next).size) }
}
data class ViewerState(val window: ViewerWindow? = null, val zoom: Int = 1,
    val slideshow: Boolean = false)
object ViewerReducer {
    fun open(window: ViewerWindow, currentGeneration: Long): ViewerState =
        if (window.generation == currentGeneration) ViewerState(window) else ViewerState()
    fun revalidate(state: ViewerState, generation: Long): ViewerState =
        if (state.window?.generation == generation) state else ViewerState()
    fun target(state: ViewerState, forward: Boolean, generation: Long): AssetId? =
        revalidate(state,generation).window?.let { if (forward) it.next else it.previous }
    fun zoom(state: ViewerState, delta: Int, generation: Long): ViewerState {
        val safe = revalidate(state,generation)
        return if (safe.window == null) safe else safe.copy(zoom = (safe.zoom.toLong()+delta).coerceIn(1,4).toInt())
    }
    fun slideshow(state: ViewerState, enabled: Boolean, generation: Long): ViewerState {
        val safe = revalidate(state,generation)
        return safe.copy(slideshow = enabled && safe.window?.next != null)
    }
    // A tick requests a fresh neighbor lookup, never opens stale bytes by itself.
    fun tick(state: ViewerState, generation: Long): AssetId? =
        if (state.slideshow) target(state,true,generation) else null
}
