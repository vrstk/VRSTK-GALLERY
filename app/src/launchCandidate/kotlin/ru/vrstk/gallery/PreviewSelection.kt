package ru.vrstk.gallery

import ru.vrstk.gallery.core.domain.ViewerReducer
import ru.vrstk.gallery.core.domain.ViewerState
import ru.vrstk.gallery.core.domain.ViewerWindow
import ru.vrstk.gallery.core.model.AssetId

// Synthetic preview only. Identity belongs to one projection, not a database revision
// that may repeat after a refresh. This is not a real-file authorization mechanism.
internal class PreviewSelection(private val projection: Any, private val revision: Long, ids: List<AssetId>) {
    private val ordered = ids.toList()
    init { require(revision >= 0); require(ordered.distinct().size == ordered.size) }

    fun open(currentProjection: Any, currentRevision: Long?, id: AssetId): ViewerState {
        if (projection !== currentProjection || revision != currentRevision) return ViewerState()
        val index = ordered.indexOf(id)
        if (index < 0) return ViewerState()
        return ViewerReducer.open(ViewerWindow(revision, id, ordered.getOrNull(index - 1),
            ordered.getOrNull(index + 1)), revision)
    }

    fun move(state: ViewerState, currentProjection: Any, currentRevision: Long?, id: AssetId): ViewerState {
        if (state.window?.generation != revision) return ViewerState()
        if (id != state.window.previous && id != state.window.next) return ViewerState()
        val opened = open(currentProjection, currentRevision, id)
        return ViewerReducer.slideshow(opened, state.slideshow, revision)
    }
}
