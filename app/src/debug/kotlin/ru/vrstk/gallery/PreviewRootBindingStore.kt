package ru.vrstk.gallery

import android.content.Context
import org.json.JSONObject
import ru.vrstk.gallery.core.domain.LocalRootBinding
import ru.vrstk.gallery.core.domain.RootJournal
import ru.vrstk.gallery.core.domain.RootJournalStore
import ru.vrstk.gallery.core.model.ReadGrant
import ru.vrstk.gallery.core.model.RootId
import java.util.UUID

// Candidate single-process journal adapter. Call only on an exclusive IO worker.
// No activation from malformed data or an ambiguous SharedPreferences commit.
// Never log source tokens; application backup must remain disabled.
internal class PreviewRootBindingStore(context: Context) : RootJournalStore {
    private val preferences = context.applicationContext.getSharedPreferences(
        "local-index-journal-v1", Context.MODE_PRIVATE)

    private fun grantJson(grant: ReadGrant): JSONObject {
        val root = grant.root.value
        require(grant.generation == 1L && UUID.fromString(root).toString() == root)
        return JSONObject().put("root", root).put("generation", "1")
    }

    private fun grant(json: JSONObject): ReadGrant {
        require(json.length() == 2 && json.get("generation") == "1")
        val root = json.get("root") as String
        require(UUID.fromString(root).toString() == root)
        return ReadGrant(RootId(root), 1)
    }

    private fun bindingJson(binding: LocalRootBinding): JSONObject =
        JSONObject().put("source", binding.sourceToken).put("grant", grantJson(binding.grant))

    private fun binding(json: JSONObject): LocalRootBinding {
        require(json.length() == 2)
        return LocalRootBinding(json.get("source") as String, grant(json.getJSONObject("grant")))
    }

    private fun encode(record: RootJournal): String = when (record) {
        RootJournal.Empty -> JSONObject().put("state", "empty")
        is RootJournal.Active -> JSONObject().put("state", "active")
            .put("binding", bindingJson(record.binding))
        is RootJournal.Retiring -> JSONObject().put("state", "retiring")
            .put("previous", grantJson(record.previous))
            .put("next", record.next?.let(::bindingJson) ?: JSONObject.NULL)
        RootJournal.Invalid -> error("Invalid journal cannot be written")
    }.toString()

    private fun decode(raw: String): RootJournal {
        val json = JSONObject(raw)
        return when (json.get("state")) {
            "empty" -> {
                require(json.length() == 1)
                RootJournal.Empty
            }
            "active" -> {
                require(json.length() == 2)
                RootJournal.Active(binding(json.getJSONObject("binding")))
            }
            "retiring" -> {
                require(json.length() == 3 && json.has("next"))
                RootJournal.Retiring(grant(json.getJSONObject("previous")),
                    if (json.isNull("next")) null else binding(json.getJSONObject("next")))
            }
            else -> RootJournal.Invalid
        }
    }

    private fun readLocked(): RootJournal {
        if (writeFailed) return RootJournal.Invalid
        return try {
            val raw = preferences.getString(KEY, null)
            if (raw == null && !preferences.contains(KEY)) RootJournal.Empty
            else if (raw == null) RootJournal.Invalid
            else decode(raw)
        } catch (_: Exception) {
            RootJournal.Invalid
        }
    }

    // A persisted Empty record is distinct from a never-initialized journal.
    fun isUninitialized(): Boolean = synchronized(lock) {
        !writeFailed && !preferences.contains(KEY)
    }

    override fun read(): RootJournal = synchronized(lock) { readLocked() }

    // Structural CAS under a process-wide lock. A commit returning false can
    // still mutate the in-memory preference map; block every adapter instance
    // in this process and recover only from durable state after restart.
    override fun replace(expected: RootJournal, next: RootJournal): Boolean = synchronized(lock) {
        val current = readLocked()
        if (current === RootJournal.Invalid || expected === RootJournal.Invalid ||
            next === RootJournal.Invalid) return@synchronized false
        val encoded = try {
            if (encode(current) != encode(expected)) return@synchronized false
            encode(next)
        } catch (_: Exception) {
            return@synchronized false
        }
        val committed = try {
            preferences.edit().putString(KEY, encoded).commit()
        } catch (_: Exception) {
            false
        }
        if (!committed) writeFailed = true
        committed
    }

    private companion object {
        const val KEY = "journal"
        val lock = Any()
        var writeFailed = false
    }
}
