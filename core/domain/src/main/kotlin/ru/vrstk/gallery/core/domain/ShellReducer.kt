package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.*

sealed interface ShellAction {
    object SkipOnboarding : ShellAction
    data class SelectRoot(val root: Root) : ShellAction
    data class SetTheme(val theme: ThemeMode) : ShellAction
    data class SetFilter(val filter: MediaFilter) : ShellAction
    data class SetLayout(val layout: GalleryLayout) : ShellAction
    data class SetSearch(val query: String) : ShellAction
    data class OpenOverlay(val overlay: ShellOverlay) : ShellAction
    data class OpenShared(val screen: SharedScreen) : ShellAction
    object Back : ShellAction
}

// Pure state transitions; never access storage, network or perform mutations on media.
object ShellReducer {
    fun reduce(state: ShellState, action: ShellAction): ShellState {
        if (state.onboarding) return when (action) {
            ShellAction.SkipOnboarding -> state.copy(onboarding = false)
            is ShellAction.SetTheme -> state.copy(theme = action.theme)
            else -> state
        }
        return when (action) {
            ShellAction.SkipOnboarding -> state
            is ShellAction.SelectRoot ->
                if (state.overlay != null || state.shared != null) state
                else state.copy(root = action.root)
            is ShellAction.SetTheme -> state.copy(theme = action.theme)
            is ShellAction.SetFilter ->
                if (state.root == Root.GALLERY && state.shared == null && state.overlay == null)
                    state.copy(filter = action.filter) else state
            is ShellAction.SetLayout ->
                if ((state.root == Root.GALLERY && state.shared == null && state.overlay == ShellOverlay.SORT) ||
                    (state.shared == SharedScreen.SETTINGS && state.overlay == null))
                    state.copy(layout = action.layout) else state
            is ShellAction.SetSearch ->
                if (state.root == Root.SEARCH && state.shared == null && state.overlay == null)
                    state.copy(searchQuery = action.query) else state
            is ShellAction.OpenOverlay ->
                if (state.shared != null || state.overlay != null ||
                    (action.overlay == ShellOverlay.SORT && state.root != Root.GALLERY)) state
                else state.copy(overlay = action.overlay)
            is ShellAction.OpenShared ->
                if (state.shared != null || (state.overlay != null && state.overlay != ShellOverlay.MENU))
                    state else state.copy(shared = action.screen, overlay = null)
            ShellAction.Back -> when {
                state.overlay != null -> state.copy(overlay = null)
                state.shared != null -> state.copy(shared = null)
                else -> state
            }
        }
    }
}
