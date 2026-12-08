package ru.vrstk.gallery.core.domain

import java.io.InputStream
import java.security.MessageDigest

enum class TransferStage { PLAN, RESERVE, COPY, VERIFY, FINALIZE, INDEX, DONE, RETAINED, NEEDS_REVIEW, CANCELED, FAILED }
enum class TransferMode { COPY, MOVE }
data class TransferItem(val mode: TransferMode, val total: Long?, val stage: TransferStage = TransferStage.PLAN,
    val bytes: Long = 0, val digest: String? = null) {
    init { require(total == null || total >= 0); require(bytes >= 0 && (total == null || bytes <= total)) }
}

// Pure policy; does not execute mutations. The coordinator must supply durable evidence,
// fresh grants and a verified lease for each event. No delete operation is exposed yet.
object TransferPolicy {
    fun reserve(item: TransferItem, confirmed: Boolean, distinct: Boolean, noClobber: Boolean): TransferItem =
        if (item.stage == TransferStage.PLAN && confirmed && distinct && noClobber)
            item.copy(stage = TransferStage.RESERVE) else item
    fun beginCopy(item: TransferItem, ownedReservation: Boolean): TransferItem =
        if (item.stage == TransferStage.RESERVE && ownedReservation) item.copy(stage = TransferStage.COPY) else item
    fun progress(item: TransferItem, durableBytes: Long): TransferItem =
        if (item.stage == TransferStage.COPY && durableBytes >= item.bytes &&
            (item.total == null || durableBytes <= item.total)) item.copy(bytes = durableBytes) else item
    fun copied(item: TransferItem, sourceDigest: String, eof: Boolean): TransferItem =
        if (item.stage == TransferStage.COPY && eof && validDigest(sourceDigest) &&
            (item.total == null || item.bytes == item.total)) item.copy(stage = TransferStage.VERIFY, digest = sourceDigest) else item
    fun verified(item: TransferItem, readback: String?, bytes: Long): TransferItem {
        if (item.stage != TransferStage.VERIFY) return item
        return item.copy(stage = if (validDigest(item.digest) && readback == item.digest && bytes == item.bytes)
            TransferStage.FINALIZE else TransferStage.NEEDS_REVIEW)
    }
    fun finalized(item: TransferItem, finalReadback: String?, bytes: Long, owned: Boolean): TransferItem {
        if (item.stage != TransferStage.FINALIZE) return item
        return item.copy(stage = if (owned && validDigest(item.digest) && finalReadback == item.digest && bytes == item.bytes)
            TransferStage.INDEX else TransferStage.NEEDS_REVIEW)
    }
    fun indexed(item: TransferItem, committed: Boolean, sourceProvenRetained: Boolean): TransferItem {
        if (item.stage != TransferStage.INDEX || !committed) return item
        return item.copy(stage = when {
            item.mode == TransferMode.COPY -> TransferStage.DONE
            sourceProvenRetained -> TransferStage.RETAINED
            else -> TransferStage.NEEDS_REVIEW
        })
    }
    fun stop(item: TransferItem, unknownMutation: Boolean): TransferItem = when (item.stage) {
        TransferStage.DONE, TransferStage.RETAINED, TransferStage.FAILED, TransferStage.CANCELED, TransferStage.NEEDS_REVIEW -> item
        else -> item.copy(stage = if (unknownMutation) TransferStage.NEEDS_REVIEW else TransferStage.CANCELED)
    }
    private fun validDigest(value: String?) = value != null && value.length == 64 && value.all { it in '0'..'9' || it in 'a'..'f' }
}

data class StreamProof(val bytes: Long, val sha256: String)
object ReadbackVerifier {
    // Caller owns the stream. A limit, cancellation or I/O error never yields a partial proof.
    fun hash(stream: InputStream, limit: Long, canceled: () -> Boolean = { false }): StreamProof? {
        require(limit >= 0)
        val md = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(64 * 1024)
        var total = 0L
        while (!canceled()) {
            val n = stream.read(buffer)
            if (n == -1) return if (canceled()) null else StreamProof(total, md.digest().joinToString("") { "%02x".format(it.toInt() and 255) })
            if (n <= 0 || n.toLong() > limit - total) return null
            md.update(buffer, 0, n)
            total += n
        }
        return null
    }
}
