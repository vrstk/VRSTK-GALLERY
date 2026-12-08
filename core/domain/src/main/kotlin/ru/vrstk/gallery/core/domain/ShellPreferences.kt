package ru.vrstk.gallery.core.domain

import ru.vrstk.gallery.core.model.*

// Only explicitly whitelisted, non-sensitive presentation preferences are durable.
data class ShellPreferences(val theme: ThemeMode = ThemeMode.SYSTEM, val layout: GalleryLayout = GalleryLayout.GRID, val onboardingSkipped: Boolean = false)

object ShellPreferencesCodec {
    fun encode(value: ShellPreferences): Map<String, String> = mapOf(
        "schema" to "1", "theme" to value.theme.name, "layout" to value.layout.name,
        "onboardingSkipped" to value.onboardingSkipped.toString()
    )
    fun decode(values: Map<String, String>): ShellPreferences {
        if (values["schema"] != "1") return ShellPreferences()
        return ShellPreferences(
            ThemeMode.values().firstOrNull { it.name == values["theme"] } ?: ThemeMode.SYSTEM,
            GalleryLayout.values().firstOrNull { it.name == values["layout"] } ?: GalleryLayout.GRID,
            values["onboardingSkipped"] == "true"
        )
    }
    fun fromShell(state: ShellState) = ShellPreferences(state.theme, state.layout, !state.onboarding)
    fun restore(value: ShellPreferences) = ShellState(theme = value.theme, layout = value.layout, onboarding = !value.onboardingSkipped)
}

interface ShellPreferencesStore {
    suspend fun load(): ShellPreferences
    suspend fun save(value: ShellPreferences)
}
