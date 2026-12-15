package ru.vrstk.gallery

import ru.vrstk.gallery.core.domain.ViewerReducer
import ru.vrstk.gallery.core.domain.ViewerState
import ru.vrstk.gallery.core.model.AssetId

fun main() {
    val a = AssetId("a"); val b = AssetId("b"); val c = AssetId("c"); val absent = AssetId("absent")
    val projection = Any(); val newProjection = Any()
    val selection = PreviewSelection(projection, 1, listOf(a,b,c))
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks + 1} failed" }; checks++ }
    val first = selection.open(projection, 1, a)
    verify(first.window?.current == a)
    verify(first.window?.previous == null)
    verify(first.window?.next == b)
    verify(selection.open(newProjection, 1, a).window == null)
    verify(selection.open(projection, 2, a).window == null)
    verify(selection.open(projection, null, a).window == null)
    verify(selection.open(projection, 1, absent).window == null)
    verify(selection.move(first, projection, 1, c).window == null)
    val middle = selection.move(first, projection, 1, b)
    verify(middle.window?.current == b)
    verify(middle.window?.previous == a)
    verify(middle.window?.next == c)
    verify(selection.move(middle, projection, 1, a).window?.current == a)
    verify(selection.move(middle, newProjection, 1, c).window == null)
    verify(selection.move(ViewerState(), projection, 1, b).window == null)
    val playing = ViewerReducer.slideshow(first, true, 1)
    val next = selection.move(playing, projection, 1, b)
    verify(next.slideshow)
    val last = selection.move(next, projection, 1, c)
    verify(last.window?.current == c)
    verify(!last.slideshow && last.window?.next == null)
    verify(PreviewSelection(projection, 1, emptyList()).open(projection, 1, a).window == null)
    verify(runCatching { PreviewSelection(projection, 1, listOf(a,a)) }.isFailure)
    val source = mutableListOf(a,b)
    val frozen = PreviewSelection(projection, 1, source)
    source.clear()
    verify(frozen.open(projection, 1, a).window?.next == b)
    println("PREVIEW_SELECTION_SMOKE_PASS: $checks checks")
}
