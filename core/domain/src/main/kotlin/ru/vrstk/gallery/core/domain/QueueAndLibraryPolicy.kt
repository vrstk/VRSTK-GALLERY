package ru.vrstk.gallery.core.domain

enum class QueueOutcome { ACTIVE, COMPLETED, COMPLETED_WITH_ISSUES, FAILED, CANCELED, NEEDS_REVIEW }
object QueuePolicy {
    // Input must be a fixed, authorized plan; private jobs never enter public aggregates.
    fun outcome(items: List<TransferItem>): QueueOutcome {
        require(items.isNotEmpty())
        val stages = items.map { it.stage }
        if (TransferStage.NEEDS_REVIEW in stages) return QueueOutcome.NEEDS_REVIEW
        val terminal = setOf(TransferStage.DONE, TransferStage.RETAINED, TransferStage.FAILED, TransferStage.CANCELED)
        if (stages.any { it !in terminal }) return QueueOutcome.ACTIVE
        return when {
            stages.all { it == TransferStage.DONE } -> QueueOutcome.COMPLETED
            stages.all { it == TransferStage.CANCELED } -> QueueOutcome.CANCELED
            stages.all { it == TransferStage.FAILED } -> QueueOutcome.FAILED
            else -> QueueOutcome.COMPLETED_WITH_ISSUES
        }
    }
}

enum class VirtualAction { ADD_MEMBER, REMOVE_MEMBER, FAVORITE, UNFAVORITE }
data class VirtualEdit(val action: VirtualAction, val assetId: String, val albumId: String? = null)
object VirtualEditPolicy {
    // Trusted repository must recheck authorization transactionally before applying the delta.
    // Never replace a complete album with a filtered public projection.
    fun plan(action: VirtualAction, assetId: String, albumId: String?,
             allowedPublicAssets: Set<String>, allowedPublicAlbums: Set<String>): VirtualEdit? {
        if (assetId.isBlank() || assetId !in allowedPublicAssets) return null
        val membership = action == VirtualAction.ADD_MEMBER || action == VirtualAction.REMOVE_MEMBER
        if (membership && (albumId.isNullOrBlank() || albumId !in allowedPublicAlbums)) return null
        if (!membership && albumId != null) return null
        return VirtualEdit(action,assetId,albumId)
    }
}
