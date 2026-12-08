package ru.vrstk.gallery.smoke
import ru.vrstk.gallery.core.domain.*
fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks+1} failed" }; checks++ }
    fun item(stage: TransferStage) = TransferItem(TransferMode.COPY,0,stage)
    fun outcome(vararg stages: TransferStage) = QueuePolicy.outcome(stages.map(::item))
    verify(outcome(TransferStage.DONE,TransferStage.COPY) == QueueOutcome.ACTIVE)
    verify(outcome(TransferStage.COPY,TransferStage.NEEDS_REVIEW) == QueueOutcome.NEEDS_REVIEW)
    verify(outcome(TransferStage.DONE,TransferStage.DONE) == QueueOutcome.COMPLETED)
    verify(outcome(TransferStage.RETAINED,TransferStage.DONE) == QueueOutcome.COMPLETED_WITH_ISSUES)
    verify(outcome(TransferStage.FAILED,TransferStage.DONE) == QueueOutcome.COMPLETED_WITH_ISSUES)
    verify(outcome(TransferStage.FAILED,TransferStage.FAILED) == QueueOutcome.FAILED)
    verify(outcome(TransferStage.CANCELED,TransferStage.CANCELED) == QueueOutcome.CANCELED)
    verify(runCatching { outcome() }.isFailure)
    val assets = setOf("a")
    val albums = setOf("b")
    fun edit(action: VirtualAction, asset: String = "a", album: String? = null) = VirtualEditPolicy.plan(action,asset,album,assets,albums)
    verify(edit(VirtualAction.FAVORITE) == VirtualEdit(VirtualAction.FAVORITE,"a"))
    verify(edit(VirtualAction.UNFAVORITE) != null)
    verify(edit(VirtualAction.ADD_MEMBER,album="b") != null)
    verify(edit(VirtualAction.REMOVE_MEMBER,album="b") != null)
    verify(edit(VirtualAction.ADD_MEMBER) == null)
    verify(edit(VirtualAction.REMOVE_MEMBER,album="private") == null)
    verify(edit(VirtualAction.FAVORITE,asset="private") == null)
    verify(edit(VirtualAction.FAVORITE,album="b") == null)
    println("QUEUE_LIBRARY_SMOKE_PASS: $checks checks")
}
