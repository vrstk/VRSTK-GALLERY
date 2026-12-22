package ru.vrstk.gallery

import android.os.Bundle
import android.os.Process
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*
import ru.vrstk.gallery.core.database.PersistentPublicIndex
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*
import java.util.UUID

/** Standalone synthetic diagnostic. Never placed in the normal gallery manifest. */
class RoomDiagnosticsActivity : ComponentActivity() {
    private val checkpoint by lazy { getSharedPreferences("room-diagnostics-v1", MODE_PRIVATE) }
    private lateinit var result: TextView
    private lateinit var action: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        check(packageName == "ru.vrstk.gallery.dev.test")
        val scale = resources.displayMetrics.density
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (24 * scale).toInt()
            setPadding(pad, pad, pad, pad)
        }
        content.addView(TextView(this).apply {
            text = "VRSTK Gallery Diagnostics\nRoom • LG02"
            textSize = 24f
        })
        result = TextView(this).apply { textSize = 17f }
        action = Button(this)
        content.addView(result)
        content.addView(action)
        setContentView(content)
        render()
    }

    private fun render() {
        action.isEnabled = !running
        when (checkpoint.getString("stage", null)) {
            null -> {
                result.text = "Этап 1 из 2. Проверка Room на синтетических данных. Доступ к фотографиям не требуется."
                action.text = "Запустить проверку"
                action.setOnClickListener { execute { prepareRestart() } }
            }
            "ready" -> {
                val sameProcess = checkpoint.getString("process", null) == processId
                result.text = "Этап 1: PASS (" + checkpoint.getInt("checks", 0) +
                    " проверок).\n" + if (sameProcess)
                    "Завершите тестовый процесс, затем заново откройте Diagnostics."
                else "Этап 2 из 2. Проверить данные после настоящего перезапуска."
                action.text = if (sameProcess) "Завершить тестовый процесс" else "Проверить перезапуск"
                action.setOnClickListener {
                    if (sameProcess) {
                        finishAndRemoveTask()
                        Process.killProcess(Process.myPid())
                    } else execute { verifyRestart() }
                }
            }
            "pass" -> {
                result.text = "ROOM NATIVE PASS\n" + checkpoint.getInt("checks", 0) +
                    " проверок • данные сохранены после перезапуска.\nСделайте скриншот этого экрана."
                action.text = "Готово"
                action.setOnClickListener { finish() }
            }
            else -> {
                result.text = "Тест не завершён: " + checkpoint.getString("error", "прерван") +
                    ".\nСделайте скриншот. Для повтора очистите данные только Diagnostics."
                action.text = "Готово"
                action.setOnClickListener { finish() }
            }
        }
    }

    private fun execute(work: suspend () -> Unit) {
        if (running) return
        running = true
        action.isEnabled = false
        result.text = "Выполняется проверка…"
        // Process-wide scope survives rotation, no concurrent test runs.
        worker.launch {
            try { work() }
            catch (e: Exception) {
                checkpoint.edit().putString("stage", "failed")
                    .putString("error", e.javaClass.simpleName + (e.message?.takeIf {
                        it.startsWith("native check ") || it.startsWith("restart check ")
                    }?.let { ": " + it } ?: "")).commit()
            } finally { running = false }
        }
        lifecycleScope.launch {
            while (running) delay(100)
            render()
        }
    }

    override fun onResume() {
        super.onResume()
        if (running) lifecycleScope.launch {
            while (running) delay(100)
            render()
        } else render()
    }

    private suspend fun prepareRestart() {
        check(checkpoint.edit().putString("stage", "preparing").commit())
        var checks = runRoomPersistenceSmoke(this)
        fun verify(value: Boolean) { check(value) { "restart check ${checks + 1}" }; checks++ }
        val journal = PreviewRootBindingStore(this)
        val active = journal.read() as RootJournal.Active
        val grant = active.binding.grant
        val asset = AssetId(UUID.randomUUID().toString())
        val location = LocationId(UUID.randomUUID().toString())
        val entry = StorageEntry(DocumentId("restart-fixture"), DocumentId("synthetic-parent"),
            "restart.jpg", "image/jpeg", false)
        val db = PersistentPublicIndex.open(this)
        try {
            val dao = db.index()
            val before = checkNotNull(dao.loadIndex(grant))
            val batch = ScanBatch(grant, before.sequence,
                ScanResult(ScanStatus.COMPLETE, listOf(IndexedCandidate(entry, MediaKind.PHOTO)), 1), 200)
            val update = IndexReconciler.apply(before, batch, grant) { asset to location } as IndexUpdate.Accepted
            verify(dao.commitIndex(before, update))
            val saved = checkNotNull(dao.loadIndex(grant))
            verify(saved.sequence == 1L && saved.rows.single().assetId == asset)
            // Force a real DB uniqueness violation after CAS advancement; the transaction must roll back.
            val collision = saved.rows.single().copy(locationId = LocationId(UUID.randomUUID().toString()),
                entry = entry.copy(id = DocumentId("duplicate-asset")))
            val invalid = IndexUpdate.Accepted(saved.copy(sequence = 2L, rows = saved.rows + collision), emptySet())
            var rejected = false
            try { dao.commitIndex(saved, invalid) }
            catch (_: android.database.sqlite.SQLiteConstraintException) { rejected = true }
            verify(rejected)
            verify(dao.loadIndex(grant) == saved)
        } finally { db.close() }
        check(checkpoint.edit().putString("stage", "ready").putInt("checks", checks)
            .putString("root", grant.root.value).putString("asset", asset.value)
            .putString("location", location.value).putString("process", processId).commit())
    }

    private suspend fun verifyRestart() {
        check(checkpoint.getString("process", null) != processId)
        var checks = checkpoint.getInt("checks", 0)
        fun verify(value: Boolean) { check(value) { "restart check ${checks + 1}" }; checks++ }
        val grant = ReadGrant(RootId(checkNotNull(checkpoint.getString("root", null))), 1)
        val journal = PreviewRootBindingStore(this)
        val db = PersistentPublicIndex.open(this)
        try {
            val dao = db.index()
            val restored = RootSwitchCoordinator(journal, { true }, dao::forgetRoot).recover() as RootActivation.Ready
            verify(restored.binding?.grant == grant)
            val saved = checkNotNull(dao.loadIndex(grant))
            verify(saved.sequence == 1L)
            verify(saved.rows.single().assetId.value == checkpoint.getString("asset", null))
            verify(saved.rows.single().locationId.value == checkpoint.getString("location", null))
            verify(saved.rows.single().entry.id.value == "restart-fixture")
            // Synthetic authorization denial, not an actual Android SAF revoke.
            val denied = RootSwitchCoordinator(journal, { false }, dao::forgetRoot).recover() as RootActivation.Ready
            verify(denied.binding == null)
            verify(dao.loadIndex(grant) == null)
            verify(journal.read() === RootJournal.Empty)
        } finally { db.close() }
        check(checkpoint.edit().putString("stage", "pass").putInt("checks", checks).commit())
    }

    private companion object {
        val processId = UUID.randomUUID().toString()
        val worker = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        @Volatile var running = false
    }
}
