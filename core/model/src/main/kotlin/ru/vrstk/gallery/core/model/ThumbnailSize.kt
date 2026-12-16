package ru.vrstk.gallery.core.model

// Presentation only; sizes in dp and bounded decode budgets in pixels.
enum class ThumbnailSize(val gridDp: Int, val rowDp: Int, val gridEdge: Int, val fitEdge: Int) {
    SMALL(72, 90, 256, 384),
    MEDIUM(96, 120, 384, 512),
    LARGE(144, 180, 512, 768);

    companion object {
        fun restore(name: String?): ThumbnailSize = entries.firstOrNull { it.name == name } ?: MEDIUM
    }
}
