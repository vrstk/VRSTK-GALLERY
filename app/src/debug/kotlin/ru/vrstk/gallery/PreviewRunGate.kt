package ru.vrstk.gallery

// Main-thread only. A ticket is unique by identity; stopping the host invalidates late results.
internal class PreviewRunGate {
    class Ticket internal constructor()
    private var foreground = false
    private var pending: Ticket? = null

    fun start() { foreground = true }
    fun begin(): Ticket? {
        if (!foreground || pending != null) return null
        return Ticket().also { pending = it }
    }
    fun accept(ticket: Ticket): Boolean {
        if (!foreground || pending !== ticket) return false
        pending = null
        return true
    }
    // Cancellation must release only the matching run, never a newer request.
    fun cancel(ticket: Ticket): Boolean = accept(ticket)
    fun stop() { foreground = false; pending = null }
}
