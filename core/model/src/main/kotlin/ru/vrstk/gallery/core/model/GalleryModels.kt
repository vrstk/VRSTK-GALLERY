package ru.vrstk.gallery.core.model

enum class Root(val uxId: String, val label: String) {
    GALLERY("UX02", "Галерея"),
    ALBUMS("UX05", "Альбомы"),
    SEARCH("UX13", "Поиск"),
    FILES("UX15", "Файлы")
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class MediaFilter { ALL, PHOTO, VIDEO, GIF }
enum class GalleryLayout { GRID, LIST, JUSTIFIED }

enum class ShellOverlay(val uxId: String) {
    ADD("UX19"), MENU("UX35"), SORT("UX03")
}

enum class SharedScreen(val uxId: String) {
    DOWNLOADS("UX24"), SETTINGS("UX36"), ABOUT("UX46")
}

// Public shell only. Private data, grants, file paths and credentials are not route arguments.
data class ShellState(
    val root: Root = Root.GALLERY,
    val onboarding: Boolean = true,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val filter: MediaFilter = MediaFilter.ALL,
    val layout: GalleryLayout = GalleryLayout.GRID,
    val overlay: ShellOverlay? = null,
    val shared: SharedScreen? = null,
    val searchQuery: String = ""
)
