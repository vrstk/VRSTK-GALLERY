package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.domain.*

fun main() {
    var count = 0
    fun verify(value: Boolean) { check(value) { "check ${count + 1} failed" }; count++ }
    val initial = ShellState()
    fun step(s: ShellState, a: ShellAction) = ShellReducer.reduce(s, a)
    verify(initial.onboarding && initial.theme == ThemeMode.SYSTEM)
    verify(Root.values().map { it.uxId } == listOf("UX02", "UX05", "UX13", "UX15"))
    verify(step(initial, ShellAction.SelectRoot(Root.FILES)) == initial)
    val ready = step(initial, ShellAction.SkipOnboarding)
    verify(!ready.onboarding && ready.root == Root.GALLERY)
    verify(ready.filter == MediaFilter.ALL && ready.layout == GalleryLayout.GRID)
    val filtered = step(ready, ShellAction.SetFilter(MediaFilter.VIDEO))
    verify(filtered.filter == MediaFilter.VIDEO)
    val add = step(filtered, ShellAction.OpenOverlay(ShellOverlay.ADD))
    verify(add.root == Root.GALLERY && add.overlay == ShellOverlay.ADD)
    verify(step(add, ShellAction.SelectRoot(Root.FILES)) == add)
    verify(step(add, ShellAction.Back) == filtered)
    val sort = step(filtered, ShellAction.OpenOverlay(ShellOverlay.SORT))
    val list = step(sort, ShellAction.SetLayout(GalleryLayout.LIST))
    verify(list.layout == GalleryLayout.LIST)
    val closed = step(list, ShellAction.Back)
    val search = step(closed, ShellAction.SelectRoot(Root.SEARCH))
    verify(step(search, ShellAction.OpenOverlay(ShellOverlay.SORT)) == search)
    val typed = step(search, ShellAction.SetSearch("архитектура"))
    verify(typed.searchQuery == "архитектура")
    val files = step(typed, ShellAction.SelectRoot(Root.FILES))
    verify(step(files, ShellAction.SetSearch("hidden")) == files)
    verify(step(files, ShellAction.SetFilter(MediaFilter.GIF)) == files)
    val menu = step(files, ShellAction.OpenOverlay(ShellOverlay.MENU))
    val settings = step(menu, ShellAction.OpenShared(SharedScreen.SETTINGS))
    verify(settings.shared == SharedScreen.SETTINGS && settings.overlay == null)
    verify(step(settings, ShellAction.SelectRoot(Root.ALBUMS)) == settings)
    val dark = step(settings, ShellAction.SetTheme(ThemeMode.DARK))
    verify(dark.theme == ThemeMode.DARK && dark.root == Root.FILES)
    val returned = step(dark, ShellAction.Back)
    verify(returned.shared == null && returned.root == Root.FILES)
    val gallery = step(returned, ShellAction.SelectRoot(Root.GALLERY))
    verify(gallery.filter == MediaFilter.VIDEO && gallery.layout == GalleryLayout.LIST)
    verify(gallery.searchQuery == "архитектура")
    verify(step(gallery, ShellAction.Back) == gallery)
    println("SHELL_SMOKE_PASS: $count checks")
}
