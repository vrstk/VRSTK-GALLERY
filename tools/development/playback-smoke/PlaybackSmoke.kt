package ru.vrstk.gallery.smoke
import ru.vrstk.gallery.core.domain.*
fun main() {
    var checks = 0
    fun verify(ok: Boolean) { check(ok) { "check ${checks+1} failed" }; checks++ }
    val ticket = PlaybackTicket("asset","location",1)
    val revoked = ticket.copy(generation=2)
    val other = ticket.copy(locationId="other")
    val opened = PlaybackPolicy.open(ticket,ticket,5000,false)
    verify(opened.ticket == ticket && !opened.playing && opened.positionMs == 0L)
    verify(PlaybackPolicy.open(ticket,revoked,5000,true) == PlaybackState())
    verify(PlaybackPolicy.open(ticket,other,5000,true) == PlaybackState())
    val remembered = PlaybackPolicy.open(ticket,ticket,5000,true)
    verify(remembered.positionMs == 5000L)
    verify(PlaybackPolicy.open(ticket,ticket,-1,true).positionMs == 0L)
    val ready = PlaybackPolicy.metadata(remembered,ticket,3000,true)
    verify(ready.positionMs == 3000L)
    val unseekable = PlaybackPolicy.metadata(remembered,ticket,null,false)
    verify(unseekable.positionMs == 0L && unseekable.durationMs == null)
    verify(PlaybackPolicy.seek(unseekable,ticket,1000) == unseekable)
    verify(PlaybackPolicy.seek(ready,ticket,-4).positionMs == 0L)
    verify(PlaybackPolicy.seek(ready,ticket,9000).positionMs == 3000L)
    verify(PlaybackPolicy.play(ready,ticket,true).playing)
    verify(!PlaybackPolicy.play(ready,ticket,false).playing)
    verify(PlaybackPolicy.play(ready,revoked,true) == PlaybackState())
    verify(PlaybackPolicy.revalidate(ready,null) == PlaybackState())
    verify(PlaybackPolicy.seek(ready,other,1000) == PlaybackState())
    verify(PlaybackPolicy.savedPosition(ready,ticket,false) == null)
    verify(PlaybackPolicy.savedPosition(ready,ticket,true) == 3000L)
    verify(PlaybackPolicy.savedPosition(ready,revoked,true) == null)
    verify(PlaybackPolicy.savedPosition(unseekable,ticket,true) == null)
    println("PLAYBACK_SMOKE_PASS: $checks checks")
}
