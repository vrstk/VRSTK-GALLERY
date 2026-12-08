package ru.vrstk.gallery.core.runtime

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import ru.vrstk.gallery.core.domain.ShellPreferences
import ru.vrstk.gallery.core.domain.ShellPreferencesCodec
import ru.vrstk.gallery.core.domain.ShellPreferencesStore

// Candidate: injected app-private DataStore instance; no sensitive data or file paths.
// I/O failures propagate to the caller, which must display a recoverable error.
class DataStoreShellPreferences(private val store: DataStore<Preferences>) : ShellPreferencesStore {
    private val keys = listOf("schema", "theme", "layout", "onboardingSkipped")
        .associateWith { stringPreferencesKey("shell.$it") }

    override suspend fun load(): ShellPreferences {
        val prefs = store.data.first()
        val values = keys.mapNotNull { (name, key) -> prefs[key]?.let { name to it } }.toMap()
        return ShellPreferencesCodec.decode(values)
    }

    override suspend fun save(value: ShellPreferences) {
        val encoded = ShellPreferencesCodec.encode(value)
        store.edit { prefs ->
            // Reject unknown future schema rather than replacing it with version 1.
            val current = prefs[keys.getValue("schema")]
            check(current == null || current == "1") { "Unsupported shell preference schema" }
            encoded.forEach { (name, value) -> prefs[keys.getValue(name)] = value }
        }
    }
}
