package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.domain.*

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks+1} failed" }; checks++ }
    val grant = ReadGrant(RootId("r"),1)
    val start = RootIndex(grant)
    fun candidate(id: String, name: String = "$id.jpg") = IndexedCandidate(StorageEntry(DocumentId(id),DocumentId("root"),name,"image/jpeg",false),MediaKind.PHOTO)
    var allocated = 0
    fun ids(): Pair<AssetId,LocationId> { allocated++; return AssetId("a$allocated") to LocationId("l$allocated") }
    fun batch(index: RootIndex, status: ScanStatus, vararg entries: IndexedCandidate) = ScanBatch(grant,index.sequence,ScanResult(status,entries.toList(),entries.size),100L+index.sequence)
    fun apply(index: RootIndex, batch: ScanBatch, current: ReadGrant? = grant) = IndexReconciler.apply(index,batch,current,::ids)
    val a = candidate("a")
    val b = candidate("b")
    val first = apply(start,batch(start,ScanStatus.COMPLETE,a,b)) as IndexUpdate.Accepted
    verify(first.next.rows.size == 2 && first.next.sequence == 1L)
    verify(first.next.rows.map { it.assetId }.distinct().size == 2)
    verify(first.invalidatePreviews.isEmpty())
    val old = first.next.rows.first()
    val partial = apply(first.next,batch(first.next,ScanStatus.PARTIAL,a.copy(entry=a.entry.copy(name="Новое.jpg")))) as IndexUpdate.Accepted
    verify(partial.next.rows.first().assetId == old.assetId)
    verify(partial.next.rows.first().locationId == old.locationId)
    verify(partial.next.rows.first().importedAtMillis == old.importedAtMillis)
    verify(partial.next.rows.first().entry.name == "Новое.jpg")
    verify(partial.next.rows.last().availability == Availability.AVAILABLE)
    verify(partial.invalidatePreviews == setOf(old.locationId))
    val complete = apply(partial.next,batch(partial.next,ScanStatus.COMPLETE,a)) as IndexUpdate.Accepted
    verify(complete.next.rows.last().availability == Availability.STALE)
    verify(complete.next.rows.size == 2)
    verify(complete.invalidatePreviews.size == 2)
    verify(apply(complete.next,batch(first.next,ScanStatus.COMPLETE,a)) == IndexUpdate.Rejected)
    verify(apply(complete.next,batch(complete.next,ScanStatus.DENIED)) == IndexUpdate.Rejected)
    verify(apply(complete.next,batch(complete.next,ScanStatus.CANCELED)) == IndexUpdate.Rejected)
    verify(apply(complete.next,batch(complete.next,ScanStatus.UNAVAILABLE)) == IndexUpdate.Rejected)
    verify(apply(complete.next,batch(complete.next,ScanStatus.COMPLETE,a),null) == IndexUpdate.Rejected)
    verify(apply(complete.next,batch(complete.next,ScanStatus.COMPLETE,a),grant.copy(generation=2)) == IndexUpdate.Rejected)
    verify(apply(complete.next,batch(complete.next,ScanStatus.COMPLETE,a,a)) == IndexUpdate.Rejected)
    verify(apply(complete.next,batch(complete.next,ScanStatus.COMPLETE,a.copy(entry=a.entry.copy(directory=true)))) == IndexUpdate.Rejected)
    verify(IndexReconciler.apply(complete.next,batch(complete.next,ScanStatus.COMPLETE,candidate("c")),grant) { old.assetId to old.locationId } == IndexUpdate.Rejected)
    val recovered = apply(complete.next,batch(complete.next,ScanStatus.COMPLETE,b)) as IndexUpdate.Accepted
    verify(recovered.next.rows.last().availability == Availability.AVAILABLE)
    verify(recovered.next.rows.last().assetId == first.next.rows.last().assetId)
    val window = ViewerWindow(1,AssetId("a"),null,AssetId("b"))
    val viewer = ViewerReducer.open(window,1)
    verify(viewer.zoom == 1 && viewer.window == window)
    verify(ViewerReducer.target(viewer,false,1) == null)
    verify(ViewerReducer.target(viewer,true,1) == AssetId("b"))
    verify(ViewerReducer.zoom(viewer,Int.MAX_VALUE,1).zoom == 4)
    verify(ViewerReducer.zoom(viewer,-20,1).zoom == 1)
    verify(ViewerReducer.open(window,2).window == null)
    verify(ViewerReducer.revalidate(viewer,2) == ViewerState())
    verify(ViewerReducer.target(viewer,true,2) == null)
    verify(ViewerReducer.tick(viewer,1) == null)
    val playing = ViewerReducer.slideshow(viewer,true,1)
    verify(ViewerReducer.tick(playing,1) == AssetId("b"))
    verify(ViewerReducer.tick(playing,2) == null)
    verify(!ViewerReducer.slideshow(ViewerReducer.open(ViewerWindow(1,AssetId("b"),AssetId("a"),null),1),true,1).slideshow)
    println("INDEX_VIEWER_SMOKE_PASS: $checks checks")
}
