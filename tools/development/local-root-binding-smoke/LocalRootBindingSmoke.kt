package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

fun main() {
    var checks = 0
    fun verify(value: Boolean) { check(value) { "check ${checks + 1} failed" }; checks++ }
    val source = "synthetic-tree-A"
    var created = 0
    fun newRoot() = RootId("root-${++created}")
    verify(LocalRootBinding.create(source, false, ::newRoot) == null)
    verify(LocalRootBinding.create(null, true, ::newRoot) == null)
    verify(LocalRootBinding.create(" ", true, ::newRoot) == null && created == 0)
    val binding = checkNotNull(LocalRootBinding.create(source, true, ::newRoot))
    val grant = binding.grant
    verify(binding.restore(source, true) == grant)
    verify(binding.restore(source, false) == null)
    verify(binding.restore("synthetic-tree-B", true) == null)
    verify(binding.restore(null, true) == null)
    val reopened = LocalRootBinding(source, grant)
    verify(reopened.restore(source, true) == grant && created == 1)
    val reconnect = checkNotNull(LocalRootBinding.create(source, true, ::newRoot))
    verify(reconnect.grant.root != grant.root && created == 2)

    val root = DocumentId("root")
    fun candidate(id: String, name: String = "$id.jpg") =
        IndexedCandidate(StorageEntry(DocumentId(id), root, name, "image/jpeg", false), MediaKind.PHOTO)
    var allocated = 0
    fun ids(): Pair<AssetId, LocationId> {
        allocated++
        return AssetId("asset-$allocated") to LocationId("location-$allocated")
    }
    fun scan(vararg entries: IndexedCandidate, status: ScanStatus = ScanStatus.COMPLETE) =
        ScanResult(status, entries.toList(), entries.size)
    fun update(before: RootIndex, result: ScanResult): IndexUpdate.Accepted =
        IndexReconciler.apply(before, ScanBatch(grant, before.sequence, result, 100), grant, ::ids) as IndexUpdate.Accepted
    val original = update(RootIndex(grant), scan(candidate("one"), candidate("two"))).next
    verify(original.sequence == 1L && allocated == 2)
    val saved = original.copy(rows = original.rows.toList())
    val refresh = update(saved, scan(candidate("one", "renamed.jpg"), candidate("two")))
    verify(refresh.next.sequence == 2L && allocated == 2)
    verify(refresh.next.rows.map { it.assetId } == saved.rows.map { it.assetId })
    verify(refresh.next.rows.map { it.locationId } == saved.rows.map { it.locationId })
    verify(refresh.invalidatePreviews.size == 2)
    val partial = update(refresh.next, scan(candidate("one"), status = ScanStatus.PARTIAL))
    verify(partial.next.rows.all { it.availability == Availability.AVAILABLE })
    val complete = update(partial.next, scan(candidate("one")))
    verify(complete.next.rows.single { it.entry.id.value == "two" }.availability == Availability.STALE)
    val returned = update(complete.next, scan(candidate("one"), candidate("two")))
    verify(returned.next.rows.single { it.entry.id.value == "two" }.assetId ==
        original.rows.single { it.entry.id.value == "two" }.assetId)
    verify(allocated == 2)
    verify(IndexReconciler.apply(saved, ScanBatch(grant, 0, scan(candidate("one")), 100), grant, ::ids) == IndexUpdate.Rejected)
    verify(IndexReconciler.apply(saved, ScanBatch(grant, saved.sequence, scan(candidate("one")), 100), reconnect.grant, ::ids) == IndexUpdate.Rejected)
    verify(IndexReconciler.apply(saved, ScanBatch(grant, saved.sequence, scan(status = ScanStatus.DENIED), 100), grant, ::ids) == IndexUpdate.Rejected)
    println("LOCAL_ROOT_BINDING_SMOKE_PASS: $checks checks (JVM, no Room runtime)")
}
