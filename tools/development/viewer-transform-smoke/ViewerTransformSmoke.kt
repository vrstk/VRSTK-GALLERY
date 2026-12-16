package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.domain.ViewerTransform
import ru.vrstk.gallery.core.model.ThumbnailSize
import kotlin.random.Random

fun main() {
    var count = 0
    fun verify(ok: Boolean) { check(ok) { "check ${count + 1}" }; count++ }
    val fit = ViewerTransform()
    verify(fit.change(1f, 100f, 100f, 0f, 0f, 360, 720, 1.0) == fit)
    val zoom = fit.change(2f, 0f, 0f, 90f, 0f, 360, 720, 1.0)
    verify(zoom == ViewerTransform(2f, -90f, 0f))
    verify(zoom.change(1f, 900f, -900f, 0f, 0f, 360, 720, 1.0) == ViewerTransform(2f, 180f, 0f))
    verify(zoom.change(0.01f, 0f, 0f, 0f, 0f, 360, 720, 1.0) == fit)
    verify(fit.change(100f, 0f, 0f, 0f, 0f, 360, 720, 1.0).scale == 4f)
    verify(ViewerTransform(2f, 100f, 100f).bounded(360, 720, 0.5) == ViewerTransform(2f,100f,100f))
    verify(ViewerTransform(2f, 100f, 100f).bounded(360, 720, null) == ViewerTransform(2f))
    verify(ViewerTransform(Float.NaN, Float.NaN, Float.POSITIVE_INFINITY).bounded(360,720,1.0) == fit)
    verify(zoom.change(Float.NaN, 0f, 0f, 0f, 0f, 360, 720, 1.0) == zoom)
    verify(ThumbnailSize.restore(null) == ThumbnailSize.MEDIUM)
    verify(ThumbnailSize.restore("UNKNOWN") == ThumbnailSize.MEDIUM)
    ThumbnailSize.entries.forEach { verify(ThumbnailSize.restore(it.name) == it) }
    verify(ThumbnailSize.entries.zipWithNext().all { (a,b) -> a.gridDp < b.gridDp && a.rowDp < b.rowDp && a.gridEdge < b.gridEdge && a.fitEdge < b.fitEdge })
    verify(ThumbnailSize.entries.all { it.gridEdge in 32..1600 && it.fitEdge in 32..1600 })
    val random = Random(20261216)
    repeat(2000) {
        val w = random.nextInt(1,2000); val h = random.nextInt(1,2000)
        val aspect = random.nextDouble(0.05,20.0)
        val t = ViewerTransform(random.nextDouble(0.1,10.0).toFloat(), 99999f,-99999f).bounded(w,h,aspect)
        verify(t.scale in 1f..4f && t.x.isFinite() && t.y.isFinite())
        verify(t == t.bounded(w,h,aspect))
        verify(t.change(0.001f,0f,0f,0f,0f,w,h,aspect) == fit)
    }
    println("VIEWER_TRANSFORM_SMOKE_PASS: $count checks")
}
