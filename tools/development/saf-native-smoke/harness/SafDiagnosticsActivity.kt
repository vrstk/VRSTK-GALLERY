package ru.vrstk.gallery

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Process
import android.provider.DocumentsContract
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.*
import ru.vrstk.gallery.core.database.PersistentPublicIndex
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.media.ThumbnailResult
import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.storage.SafFolderPicker
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/** Isolated acceptance harness. Never compiled or exported in the normal gallery. */
class SafDiagnosticsActivity : ComponentActivity() {
    private val checkpoint by lazy { getSharedPreferences("saf-diagnostics-v1", MODE_PRIVATE) }
    private val legacy by lazy { getSharedPreferences("developer-preview", MODE_PRIVATE) }
    private val journal by lazy { PreviewRootBindingStore(applicationContext) }
    private val loader by lazy { PreviewFolderLoader(applicationContext) }
    private lateinit var result: TextView
    private lateinit var action: Button
    private var message: String? = null

    private val picker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { picked ->
        val stage = stage()
        val expected = when (stage) {
            "start" -> "A"
            "switch", "reconnect" -> "B"
            else -> null
        }
        if (expected == null || picked.resultCode != RESULT_OK || running) return@registerForActivityResult
        val uri = picked.data?.data
        // Restrict the harness to the provided fixture folder, not a private photo collection.
        val expectedFolder = "VRSTK-SAF-" + expected
        val safeFolder = uri != null && isLocalFolder(uri) && try {
            DocumentsContract.getTreeDocumentId(uri).substringAfterLast('/').substringAfterLast(':') == expectedFolder
        } catch (_: IllegalArgumentException) { false }
        if (!safeFolder) {
            message = "Выберите папку " + expectedFolder + " из тестового архива."
            render()
            return@registerForActivityResult
        }
        val granted = SafFolderPicker.persistReadGrant(contentResolver, picked.resultCode, picked.data)
        if (granted == null) {
            message = "Android не сохранил разрешение на чтение. Попробуйте снова."
            render()
            return@registerForActivityResult
        }
        message = null
        execute(stage) {
            when (stage) {
                "start" -> first(granted)
                "switch" -> switchAndRevoke(granted)
                "reconnect" -> reconnect(granted)
                else -> error("invalid stage")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        check(packageName == "ru.vrstk.gallery.dev.saf")
        val scale = resources.displayMetrics.density
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (24 * scale).toInt()
            setPadding(pad, pad, pad, pad)
        }
        content.addView(TextView(this).apply {
            text = "VRSTK Gallery Diagnostics\nSAF • LG02 / LG03"
            textSize = 24f
        })
        result = TextView(this).apply { textSize = 17f }
        action = Button(this)
        content.addView(result)
        content.addView(action)
        setContentView(ScrollView(this).apply { addView(content) })
        render()
    }

    private fun stage() = checkpoint.getString("stage", "start") ?: "failed"
    private fun done() = checkpoint.getInt("checks", 0)

    private fun render() {
        action.isEnabled = !running
        if (running) {
            result.text = "Выполняется проверка…"
            action.text = "Подождите"
            return
        }
        fun show(text: String, button: String, work: () -> Unit) {
            result.text = text + (message?.let { "\n\n" + it } ?: "")
            action.text = button
            action.setOnClickListener { work() }
        }
        when (stage()) {
            "start" -> show("Этап 1 из 4. Распакуйте предоставленный архив. Выберите VRSTK-SAF-A. " +
                "Проверка использует только искусственные фото; доступ на запись не запрашивается.",
                "Выбрать папку A") { picker.launch(SafFolderPicker.intent()) }
            "restart" -> {
                val sameProcess = checkpoint.getString("process", null) == processId
                show("Этап 1: PASS (" + done() + " проверок).\n" + if (sameProcess)
                    "Завершите тестовый процесс, затем снова откройте SAF Diagnostics."
                else "Этап 2 из 4. Проверить сохранённую папку, индекс и идентификаторы после перезапуска.",
                    if (sameProcess) "Завершить тестовый процесс" else "Проверить перезапуск") {
                    if (sameProcess) {
                        finishAndRemoveTask()
                        Process.killProcess(Process.myPid())
                    } else execute("restart") { restart() }
                }
            }
            "switch" -> show("Этап 2: PASS (" + done() + " проверок).\n" +
                "Этап 3 из 4. Выберите VRSTK-SAF-B. Проверим переключение, остановку старого чтения и реальный отзыв доступа в этом тестовом приложении.",
                "Выбрать папку B") { picker.launch(SafFolderPicker.intent()) }
            "reconnect" -> show("Этап 3: PASS (" + done() + " проверок).\n" +
                "Этап 4 из 4. Выберите VRSTK-SAF-B ещё раз. Проверим новый доступ и новые идентификаторы.",
                "Снова выбрать папку B") { picker.launch(SafFolderPicker.intent()) }
            "pass" -> show("SAF NATIVE PASS\n" + done() + " проверок.\n" +
                "Сделайте скриншот. Затем откройте тестовую галерею: должно быть 3 фото из B. " +
                "Не выбирайте личные папки в тестовой галерее.",
                "Открыть тестовую галерею") {
                    startActivity(Intent(this, PreviewActivity::class.java))
                }
            else -> show("SAF TEST НЕ ЗАВЕРШЁН\n" +
                checkpoint.getString("error", "Проверка прервана") +
                "\nПройдено: " + done() + ". Сделайте скриншот. Для повтора очистите данные только SAF Diagnostics.",
                "Готово") { finish() }
        }
    }

    private fun observeWorker() {
        lifecycleScope.launch {
            while (running) delay(100)
            render()
        }
    }

    override fun onResume() {
        super.onResume()
        if (running) observeWorker() else render()
    }

    private fun execute(expected: String, work: suspend () -> Unit) {
        if (running || stage() != expected) return
        running = true
        action.isEnabled = false
        result.text = "Выполняется проверка…"
        worker.launch {
            try {
                check(checkpoint.edit().putString("stage", "busy").commit())
                work()
            } catch (e: Exception) {
                // Stable test code only; no document name, URI or provider exception text.
                val code = (e as? AssertionFailure)?.code ?: e.javaClass.simpleName
                checkpoint.edit().putString("stage", "failed").putString("error", expected + " / " + code).commit()
            } finally { running = false }
        }
        observeWorker()
    }

    private class AssertionFailure(val code: String) : IllegalStateException()
    private inner class Checks {
        var count = done()
            private set
        fun verify(code: String, value: Boolean) {
            if (!value) throw AssertionFailure(code)
            count++
        }
        fun save(next: String, extra: android.content.SharedPreferences.Editor.() -> Unit = {}) {
            val edit = checkpoint.edit().putInt("checks", count).putString("stage", next)
            edit.extra()
            check(edit.commit())
        }
    }

    private fun fixtureNames(letter: String) =
        setOf("fixture-" + letter.lowercase() + "-01.jpg",
            "fixture-" + letter.lowercase() + "-02.png",
            "fixture-" + letter.lowercase() + "-03.webp")

    private fun ids(folder: PreviewFolder): Set<String> =
        folder.photos.values.mapTo(hashSetOf()) { it.assetId.value + "/" + it.locationId.value }

    private fun assetIds(folder: PreviewFolder) = folder.photos.keys.mapTo(hashSetOf()) { it.value }

    private fun storedIds(key: String) = checkpoint.getStringSet(key, emptySet()).orEmpty().toSet()

    private fun binding(): LocalRootBinding =
        (journal.read() as? RootJournal.Active)?.binding ?: throw AssertionFailure("JOURNAL_ACTIVE")

    private suspend fun index(grant: ReadGrant): RootIndex? {
        val db = PersistentPublicIndex.open(applicationContext)
        return try { db.index().loadIndex(grant) } finally { db.close() }
    }

    private fun sequence(folder: PreviewFolder) =
        folder.view.revision ?: throw AssertionFailure("REVISION")

    private suspend fun read(explicit: Uri? = null, revoked: String? = null,
                             lease: ProjectionWorkerFence.Lease = PreviewProjectionFence.begin()) =
        loader.load(explicit, revoked, CancellationSignal(), lease)

    private fun Checks.assertFixture(folder: PreviewFolder, letter: String) {
        verify("READY_" + letter, folder.view.status == LibraryStatus.READY)
        verify("GRANT_" + letter, folder.hasGrant(contentResolver))
        verify("FIXTURE_" + letter, folder.photos.values.map { it.entry.name }.toSet() == fixtureNames(letter) &&
            folder.photos.size == 3)
        verify("PUBLIC_" + letter, folder.view.library?.gallery(MediaFilter.PHOTO)?.map { it.id }?.toSet() == folder.photos.keys)
    }

    private fun Checks.decode(folder: PreviewFolder) {
        for (row in folder.photos.values.sortedBy { it.entry.name }) {
            val decoded = folder.decode(contentResolver, row.assetId, 128, active = { true })
            if (decoded is ThumbnailResult.Ready) {
                val valid = decoded.bitmap.width in 1..128 && decoded.bitmap.height in 1..128 &&
                    decoded.sourceAspect.isFinite() && decoded.sourceAspect > 0
                decoded.bitmap.recycle()
                verify("DECODE_BOUNDS", valid)
            } else throw AssertionFailure("DECODE_" + ((decoded as? ThumbnailResult.Failed)?.reason?.code ?: "DENIED"))
        }
    }

    private suspend fun first(uri: Uri) {
        val c = Checks()
        c.verify("UNINITIALIZED", journal.isUninitialized())
        c.verify("OS_GRANT_A", hasPreviewReadGrant(contentResolver, uri))
        // Exactly the previous preference format; no journal entry is pre-seeded.
        c.verify("LEGACY_WRITE", legacy.edit().putString("local-folder", uri.toString()).commit())
        val folder = read()
        try {
            c.assertFixture(folder, "A")
            val active = binding()
            c.verify("MIGRATED", active.sourceToken == uri.toString() && !journal.isUninitialized())
            val stored = index(active.grant)
            c.verify("DURABLE_A", stored != null && stored.sequence == sequence(folder) && stored.sequence == 1L)
            c.verify("INDEX_A", stored?.rows?.map { it.assetId }?.toSet() == folder.photos.keys)
            c.decode(folder)
            c.save("restart") {
                putString("rootA", active.grant.root.value)
                putStringSet("idsA", ids(folder))
                putStringSet("assetsA", assetIds(folder))
                putLong("seqA", sequence(folder))
                putString("process", processId)
            }
        } finally { folder.close() }
    }

    private suspend fun restart() {
        val c = Checks()
        c.verify("REAL_RESTART", checkpoint.getString("process", null) != processId)
        val active = binding()
        c.verify("ROOT_A_RESTORED", active.grant.root.value == checkpoint.getString("rootA", null))
        c.verify("OS_GRANT_RESTORED", hasPreviewReadGrant(contentResolver, Uri.parse(active.sourceToken)))
        val before = index(active.grant)
        c.verify("DB_RESTORED", before?.sequence == checkpoint.getLong("seqA", -1))
        val folder = read()
        try {
            c.assertFixture(folder, "A")
            c.verify("ROOT_A_STABLE", binding().grant == active.grant)
            c.verify("SEQUENCE_ADVANCED", sequence(folder) == checkpoint.getLong("seqA", -1) + 1)
            c.verify("IDS_STABLE", ids(folder) == storedIds("idsA"))
            c.decode(folder)
            c.save("switch")
        } finally { folder.close() }
    }

    private suspend fun switchAndRevoke(uri: Uri) = coroutineScope {
        val c = Checks()
        val activeA = binding()
        c.verify("A_BEFORE_SWITCH", activeA.grant.root.value == checkpoint.getString("rootA", null))
        c.verify("DISTINCT_B", uri.toString() != activeA.sourceToken && hasPreviewReadGrant(contentResolver, uri))
        // Refresh A with the same loader so the test is independent of activity recreation.
        val leaseA = PreviewProjectionFence.begin()
        val old = read(lease = leaseA)
        try {
            c.assertFixture(old, "A")
            c.verify("A_IDS_BEFORE_SWITCH", ids(old) == storedIds("idsA"))
            // Exercise the real decode entry under a read lease, paused at its authorization
            // callback before opening image bytes. The switch worker must drain this lease.
            val entered = CountDownLatch(1)
            val release = CountDownLatch(1)
            val oldId = old.photos.keys.first()
            val oldDecode = async(Dispatchers.IO) {
                old.decode(contentResolver, oldId, 128, active = {
                    entered.countDown()
                    release.await(10, TimeUnit.SECONDS)
                })
            }
            val fresh: PreviewFolder
            try {
                c.verify("READER_ENTERED", entered.await(10, TimeUnit.SECONDS))
                val leaseB = PreviewProjectionFence.begin()
                val switch = async(Dispatchers.IO) { read(explicit = uri, lease = leaseB) }
                delay(150)
                c.verify("DRAIN_WAIT", !switch.isCompleted && hasPreviewReadGrant(contentResolver, Uri.parse(activeA.sourceToken)))
                release.countDown()
                val stale = oldDecode.await()
                if (stale is ThumbnailResult.Ready) stale.bitmap.recycle()
                c.verify("STALE_DECODE", stale === ThumbnailResult.Denied)
                fresh = switch.await()
            } finally { release.countDown() }
            try {
                c.assertFixture(fresh, "B")
                val activeB = binding()
                c.verify("FRESH_B", activeB.grant != activeA.grant && activeB.sourceToken == uri.toString())
                c.verify("OLD_INDEX_RETIRED", index(activeA.grant) == null)
                c.verify("OLD_OS_GRANT_RELEASED", !hasPreviewReadGrant(contentResolver, Uri.parse(activeA.sourceToken)))
                c.verify("OLD_IDS_NOT_VISIBLE", assetIds(fresh).intersect(storedIds("assetsA")).isEmpty())
                c.verify("OLD_PROJECTION_FENCED", !old.hasGrant(contentResolver) &&
                    old.decode(contentResolver, oldId, 128, active = { true }) === ThumbnailResult.Denied)
                c.decode(fresh)
                val oldBIds = assetIds(fresh)
                // Release only this test package's B permission; never delete provider documents.
                contentResolver.releasePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                c.verify("ACTUAL_OS_REVOKE", !hasPreviewReadGrant(contentResolver, uri))
                c.verify("DENIED_OLD_B", !fresh.hasGrant(contentResolver) &&
                    fresh.decode(contentResolver, fresh.photos.keys.first(), 128, active = { true }) === ThumbnailResult.Denied)
                val denied = read(revoked = uri.toString())
                try {
                    c.verify("DENIED_PROJECTION", denied.view.status == LibraryStatus.DENIED &&
                        denied.view.library == null && denied.photos.isEmpty())
                    c.verify("REVOKED_INDEX_RETIRED", index(activeB.grant) == null)
                    c.verify("EMPTY_TOMBSTONE", journal.read() === RootJournal.Empty && !journal.isUninitialized())
                    c.verify("LEGACY_STILL_PRESENT", legacy.getString("local-folder", null) == activeA.sourceToken)
                } finally { denied.close() }
                val noRoot = read()
                try {
                    c.verify("NO_LEGACY_RESURRECTION", noRoot.view.status == LibraryStatus.NOT_LOADED &&
                        noRoot.photos.isEmpty() && journal.read() === RootJournal.Empty)
                } finally { noRoot.close() }
                c.save("reconnect") {
                    putString("rootB", activeB.grant.root.value)
                    putStringSet("assetsB", oldBIds)
                }
            } finally { fresh.close() }
        } finally { old.close() }
    }

    private suspend fun reconnect(uri: Uri) {
        val c = Checks()
        c.verify("OS_REGRANT", hasPreviewReadGrant(contentResolver, uri))
        val fresh = read(explicit = uri)
        try {
            c.assertFixture(fresh, "B")
            val activeB = binding()
            c.verify("NEW_ROOT", activeB.grant.root.value != checkpoint.getString("rootB", null) &&
                activeB.grant.root.value != checkpoint.getString("rootA", null))
            c.verify("NEW_IDS", assetIds(fresh).intersect(storedIds("assetsB") + storedIds("assetsA")).isEmpty())
            c.verify("NEW_INDEX", index(activeB.grant)?.sequence == 1L)
            c.decode(fresh)
            c.save("pass")
        } finally { fresh.close() }
    }

    private companion object {
        val processId = UUID.randomUUID().toString()
        val worker = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        @Volatile var running = false
    }
}
