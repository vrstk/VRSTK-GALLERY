package ru.vrstk.gallery

import android.content.Context
import org.json.JSONObject
import ru.vrstk.gallery.core.domain.LocalRootBinding
import ru.vrstk.gallery.core.model.ReadGrant
import ru.vrstk.gallery.core.model.RootId
import java.util.UUID

// Single-process, private selected-source binding. Call on an IO worker.
// No automatic migration or repair on malformed data. Never log the token.
internal class PreviewRootBindingStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "local-index-binding-v1", Context.MODE_PRIVATE)

    sealed interface State {
        object Absent : State
        object Invalid : State
        class Bound(val binding: LocalRootBinding) : State
    }

    private fun readLocked(): State = try {
        val raw = preferences.getString(KEY, null)
        if (raw == null) State.Absent else {
            val json = JSONObject(raw)
            val token = json.get("source") as? String
            val root = json.get("root") as? String
            val epoch = json.get("generation")
            if (json.length() != 3 || token.isNullOrBlank() || root == null ||
                UUID.fromString(root).toString() != root || epoch !is String || epoch != "1") {
                State.Invalid
            } else State.Bound(LocalRootBinding(token, ReadGrant(RootId(root), 1)))
        }
    } catch (_: Exception) {
        State.Invalid
    }

    fun read(): State = synchronized(lock) { readLocked() }

    // CAS across app workers in this process. Caller verifies exact persisted read permission,
    // fences previous scans, and separately journals cleanup before changing a bound source.
    // Failed commit must halt activation, not trigger a retry with a different root ID.
    fun replace(expected: State, next: LocalRootBinding): Boolean = synchronized(lock) {
        if (!same(readLocked(), expected) || expected is State.Invalid ||
            next.grant.generation != 1L ||
            (expected is State.Bound && expected.binding.grant.root == next.grant.root &&
                expected.binding.sourceToken != next.sourceToken)) return@synchronized false
        val root = next.grant.root.value
        if (runCatching { UUID.fromString(root).toString() == root }.getOrDefault(false).not()) {
            return@synchronized false
        }
        val value = JSONObject().put("source", next.sourceToken)
            .put("root", root).put("generation", "1").toString()
        preferences.edit().putString(KEY, value).commit()
    }

    fun clear(expected: State.Bound): Boolean = synchronized(lock) {
        if (!same(readLocked(), expected)) return@synchronized false
        preferences.edit().remove(KEY).commit()
    }

    private fun same(a: State, b: State): Boolean =
        (a === State.Absent && b === State.Absent) ||
            (a is State.Bound && b is State.Bound &&
                a.binding.sourceToken == b.binding.sourceToken && a.binding.grant == b.binding.grant)

    private companion object {
        const val KEY = "binding"
        val lock = Any()
    }
}
