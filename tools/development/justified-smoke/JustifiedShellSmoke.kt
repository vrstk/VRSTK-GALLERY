package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok); checks++ }
    val initial = ShellState(onboarding = false)
    verify(initial.layout == GalleryLayout.GRID)
    verify(GalleryLayout.entries.map { it.name } == listOf("GRID", "LIST", "JUSTIFIED"))
    fun step(s: ShellState, a: ShellAction) = ShellReducer.reduce(s, a)
    val justified = ShellAction.SetLayout(GalleryLayout.JUSTIFIED)
    verify(step(initial, justified) == initial)
    val sort = step(initial, ShellAction.OpenOverlay(ShellOverlay.SORT))
    val selected = step(sort, justified)
    verify(selected.layout == GalleryLayout.JUSTIFIED && selected.overlay == ShellOverlay.SORT)
    val closed = step(selected, ShellAction.Back)
    verify(closed.layout == GalleryLayout.JUSTIFIED && closed.overlay == null)
    val search = step(closed, ShellAction.SelectRoot(Root.SEARCH))
    verify(search.layout == GalleryLayout.JUSTIFIED)
    verify(step(search, ShellAction.SetLayout(GalleryLayout.LIST)) == search)
    val settings = step(search, ShellAction.OpenShared(SharedScreen.SETTINGS))
    verify(step(settings, ShellAction.SetLayout(GalleryLayout.LIST)).layout == GalleryLayout.LIST)
    verify(step(settings, ShellAction.SetLayout(GalleryLayout.GRID)).layout == GalleryLayout.GRID)
    val prefs = ShellPreferencesCodec.fromShell(closed)
    verify(ShellPreferencesCodec.decode(ShellPreferencesCodec.encode(prefs)) == prefs)
    verify(ShellPreferencesCodec.restore(prefs).layout == GalleryLayout.JUSTIFIED)
    for (layout in GalleryLayout.entries) {
        verify(ShellPreferencesCodec.decode(mapOf("schema" to "1", "layout" to layout.name)).layout == layout)
    }
    verify(ShellPreferencesCodec.decode(mapOf("schema" to "1", "layout" to "UNKNOWN")).layout == GalleryLayout.GRID)
    println("JUSTIFIED_SHELL_SMOKE_PASS: $checks checks")
}
