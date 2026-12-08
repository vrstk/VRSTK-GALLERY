package ru.vrstk.gallery.smoke

import java.io.ByteArrayInputStream
import ru.vrstk.gallery.core.domain.*

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks+1} failed" }; checks++ }
    val data = "abc".toByteArray()
    fun hash(bytes: ByteArray, limit: Long = bytes.size.toLong()) = ReadbackVerifier.hash(ByteArrayInputStream(bytes), limit)
    val proof = hash(data)!!
    verify(proof.sha256 == "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad")
    verify(proof.bytes == 3L)
    verify(hash(data,2) == null)
    verify(hash(byteArrayOf())!!.bytes == 0L)
    verify(ReadbackVerifier.hash(ByteArrayInputStream(data),3) { true } == null)
    val initial = TransferItem(TransferMode.COPY,3)
    verify(TransferPolicy.reserve(initial,false,true,true) == initial)
    verify(TransferPolicy.reserve(initial,true,false,true) == initial)
    verify(TransferPolicy.reserve(initial,true,true,false) == initial)
    val reserved = TransferPolicy.reserve(initial,true,true,true)
    verify(reserved.stage == TransferStage.RESERVE)
    verify(TransferPolicy.beginCopy(reserved,false) == reserved)
    val copying = TransferPolicy.beginCopy(reserved,true)
    verify(TransferPolicy.progress(copying,4) == copying)
    verify(TransferPolicy.copied(copying,proof.sha256,true) == copying)
    val full = TransferPolicy.progress(copying,3)
    verify(full.stage == TransferStage.COPY)
    verify(TransferPolicy.progress(full,2) == full)
    verify(TransferPolicy.copied(full,proof.sha256,false) == full)
    verify(TransferPolicy.copied(full,"invalid",true) == full)
    val verifying = TransferPolicy.copied(full,proof.sha256,true)
    verify(verifying.stage == TransferStage.VERIFY)
    verify(TransferPolicy.verified(verifying,hash("abd".toByteArray())!!.sha256,3).stage == TransferStage.NEEDS_REVIEW)
    verify(TransferPolicy.verified(verifying,proof.sha256,2).stage == TransferStage.NEEDS_REVIEW)
    val finalizing = TransferPolicy.verified(verifying,proof.sha256,3)
    verify(finalizing.stage == TransferStage.FINALIZE)
    verify(TransferPolicy.finalized(finalizing,proof.sha256,3,false).stage == TransferStage.NEEDS_REVIEW)
    verify(TransferPolicy.finalized(finalizing,null,3,true).stage == TransferStage.NEEDS_REVIEW)
    val indexing = TransferPolicy.finalized(finalizing,proof.sha256,3,true)
    verify(indexing.stage == TransferStage.INDEX)
    verify(TransferPolicy.indexed(indexing,false,true) == indexing)
    val done = TransferPolicy.indexed(indexing,true,true)
    verify(done.stage == TransferStage.DONE)
    verify(TransferPolicy.stop(done,true) == done)
    val moving = indexing.copy(mode = TransferMode.MOVE)
    verify(TransferPolicy.indexed(moving,true,true).stage == TransferStage.RETAINED)
    verify(TransferPolicy.indexed(moving,true,false).stage == TransferStage.NEEDS_REVIEW)
    verify(TransferPolicy.stop(copying,true).stage == TransferStage.NEEDS_REVIEW)
    verify(TransferPolicy.stop(copying,false).stage == TransferStage.CANCELED)
    val unknown = TransferItem(TransferMode.COPY,null,TransferStage.COPY)
    verify(TransferPolicy.copied(TransferPolicy.progress(unknown,3),proof.sha256,true).stage == TransferStage.VERIFY)
    println("TRANSFER_SMOKE_PASS: $checks checks")
}
