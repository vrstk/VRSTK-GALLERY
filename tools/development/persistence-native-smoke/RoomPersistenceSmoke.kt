package ru.vrstk.gallery

import android.content.Context
import ru.vrstk.gallery.core.database.PersistentPublicIndex
import ru.vrstk.gallery.core.database.RoomPublicIndexStore
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*
import java.util.UUID

// Native acceptance helper, deliberately outside application source sets.
// Compile in a temporary instrumentation harness with existing debug dependencies.
// Invoke on an IO worker in a fresh, isolated TEST application sandbox only.
// Synthetic grants below model the authorization policy; they are not SAF grants.
internal suspend fun runRoomPersistenceSmoke(context: Context): Int {
    val isolated = context.applicationContext
    require(isolated.packageName.endsWith(".test"))
    require(!isolated.getDatabasePath("local-public-index-v1.db").exists())
    val journal = PreviewRootBindingStore(isolated)
    check(journal.read() === RootJournal.Empty)
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "native check ${checks + 1}" }; checks++ }
    fun binding(token: String) = LocalRootBinding(token, ReadGrant(RootId(UUID.randomUUID().toString()), 1))
    val first = binding("synthetic-A")
    val second = binding("synthetic-B")
    val doc = DocumentId("synthetic-document")
    val entry = StorageEntry(doc, DocumentId("synthetic-parent"), "fixture.jpg", "image/jpeg", false)
    val grant = first.grant
    val batch = ScanBatch(grant, 0,
        ScanResult(ScanStatus.COMPLETE, listOf(IndexedCandidate(entry, MediaKind.PHOTO)), 1), 100)
    var db = PersistentPublicIndex.open(isolated)
    try {
        fun coordinator() = RootSwitchCoordinator(journal, { true }) { db.index().forgetRoot(it) }
        val activation = coordinator().switchTo(first) as RootActivation.Ready
        verify(activation.binding?.grant == grant)
        verify(db.index().ensureRoot(grant))
        val before = checkNotNull(RoomPublicIndexStore(db.index()).load(grant))
        val asset = AssetId(UUID.randomUUID().toString())
        val location = LocationId(UUID.randomUUID().toString())
        val update = IndexReconciler.apply(before, batch, grant) { asset to location } as IndexUpdate.Accepted
        verify(db.index().commitIndex(before, update))
        db.close()
        db = PersistentPublicIndex.open(isolated)
        val restored = RootSwitchCoordinator(PreviewRootBindingStore(isolated), { true }) {
            db.index().forgetRoot(it)
        }.recover() as RootActivation.Ready
        verify(restored.binding?.grant == grant && restored.binding?.sourceToken == first.sourceToken)
        verify(db.index().ensureRoot(grant))
        val saved = checkNotNull(db.index().loadIndex(grant))
        verify(saved.sequence == 1L && saved.rows.single().assetId == asset)
        verify(saved.rows.single().locationId == location)
        verify(!db.index().ensureRoot(grant.copy(generation = 2)))
        verify(!db.index().commitIndex(before, update))
        verify(db.index().loadIndex(grant) == saved)
        verify(db.index().ensureRoot(second.grant))
        // Persist an interrupted switch, then reopen the real database and adapter.
        verify(journal.replace(journal.read(), RootJournal.Retiring(grant, second)))
        db.close()
        db = PersistentPublicIndex.open(isolated)
        val resumed = RootSwitchCoordinator(PreviewRootBindingStore(isolated), { true }) {
            db.index().forgetRoot(it)
        }.recover() as RootActivation.Ready
        verify(resumed.binding?.grant == second.grant)
        verify(db.index().loadIndex(grant) == null)
        verify(db.index().loadIndex(second.grant)?.sequence == 0L)
        verify(db.index().forgetRoot(grant))
        verify(db.index().loadIndex(second.grant) != null)
        return checks
    } finally {
        db.close()
    }
}
