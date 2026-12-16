package ru.vrstk.gallery.core.domain

import kotlin.math.min

/** Viewport-pixel transform of an aspect-fit image, independent of Android. */
data class ViewerTransform(val scale: Float = 1f, val x: Float = 0f, val y: Float = 0f) {
    fun bounded(width: Int, height: Int, aspect: Double?): ViewerTransform {
        val z = scale.takeIf { it.isFinite() }?.coerceIn(1f, 4f) ?: 1f
        if (width <= 0 || height <= 0 || aspect == null || !aspect.isFinite() || aspect <= 0 || z == 1f)
            return ViewerTransform(z)
        val fittedWidth = min(width.toDouble(), height * aspect)
        val fittedHeight = min(height.toDouble(), width / aspect)
        val maxX = ((fittedWidth * z - width) / 2).coerceAtLeast(0.0).toFloat()
        val maxY = ((fittedHeight * z - height) / 2).coerceAtLeast(0.0).toFloat()
        fun axis(value: Float, limit: Float): Float {
            if (limit == 0f || !value.isFinite()) return 0f
            val clamped = value.coerceIn(-limit, limit)
            return if (clamped == 0f) 0f else clamped
        }
        return ViewerTransform(z, axis(x, maxX), axis(y, maxY))
    }

    fun change(factor: Float, panX: Float, panY: Float, anchorX: Float, anchorY: Float,
               width: Int, height: Int, aspect: Double?): ViewerTransform {
        val base = bounded(width, height, aspect)
        if (!factor.isFinite() || factor <= 0f || !panX.isFinite() || !panY.isFinite() ||
            !anchorX.isFinite() || !anchorY.isFinite()) return base
        val next = (base.scale * factor).coerceIn(1f, 4f)
        val relative = next / base.scale
        return ViewerTransform(next,
            anchorX + (base.x - anchorX) * relative + panX,
            anchorY + (base.y - anchorY) * relative + panY).bounded(width, height, aspect)
    }
}
