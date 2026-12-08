package ru.vrstk.gallery

fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks + 1} failed" }; checks++ }
    val gate = PreviewRunGate()
    verify(gate.begin() == null)
    gate.start()
    val first = checkNotNull(gate.begin())
    verify(gate.begin() == null)
    verify(!gate.accept(PreviewRunGate.Ticket()))
    verify(gate.accept(first))
    verify(!gate.accept(first))
    val second = checkNotNull(gate.begin())
    gate.stop()
    verify(!gate.accept(second))
    verify(gate.begin() == null)
    gate.start()
    val third = checkNotNull(gate.begin())
    verify(third !== second)
    verify(!gate.accept(second))
    verify(gate.begin() == null)
    verify(gate.accept(third))
    gate.stop()
    gate.stop()
    verify(!gate.accept(third))
    println("PREVIEW_RUN_GATE_PASS: $checks checks")
}
