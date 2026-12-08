package ru.vrstk.gallery.smoke

import ru.vrstk.gallery.core.model.*
import ru.vrstk.gallery.core.domain.*

fun main() {
    var count = 0
    fun verify(value: Boolean) { check(value) { "check ${count + 1} failed" }; count++ }
    val a = MediaAsset(AssetId("a"), "Кафе\u0301", MediaKind.PHOTO, PrivacyScope.PUBLIC, 10, setOf("Город"))
    val b = MediaAsset(AssetId("b"), "Город ночью", MediaKind.VIDEO, PrivacyScope.PUBLIC, 20)
    val c = MediaAsset(AssetId("c"), "GIF", MediaKind.GIF, PrivacyScope.PUBLIC, null)
    val secret = MediaAsset(AssetId("private"), "Секрет", MediaKind.PHOTO, PrivacyScope.PRIVATE, 100)
    val denied = MediaAsset(AssetId("denied"), "Секрет", MediaKind.PHOTO, PrivacyScope.PUBLIC, 200)
    val album = MediaAlbum(AlbumId("album"), "Город", PrivacyScope.PUBLIC, listOf(a.id, secret.id, denied.id))
    val hiddenAlbum = MediaAlbum(AlbumId("hidden"), "Секрет", PrivacyScope.PRIVATE, listOf(a.id))
    val library = PublicLibrary(listOf(a,b,c,secret,denied), listOf(album,hiddenAlbum), setOf(a.id,b.id,c.id,secret.id), setOf(album.id,hiddenAlbum.id))
    verify(library.gallery().map { it.id } == listOf(b.id,a.id,c.id))
    verify(library.gallery(sort = MediaSort.IMPORT_OLDEST).map { it.id } == listOf(a.id,b.id,c.id))
    verify(library.gallery(MediaFilter.PHOTO).single().id == a.id)
    verify(library.gallery(MediaFilter.VIDEO).single().id == b.id)
    verify(library.gallery(MediaFilter.GIF).single().id == c.id)
    verify(library.search("секрет").isEmpty())
    verify(library.searchAlbums("секрет").isEmpty())
    verify(library.search("КАФÉ").isEmpty())
    verify(library.search("Кафе́").single().title == a.title)
    verify(library.search("город").map { it.id } == listOf(a.id,b.id))
    verify(library.search(" ").isEmpty())
    verify(library.albums().single().members == listOf(a.id))
    verify(library.searchAlbums("гор").single().id == album.id)
    verify(library.addMember(album.id,secret.id) == null)
    verify(library.addMember(hiddenAlbum.id,a.id) == null)
    verify(library.addMember(album.id,a.id)?.members == listOf(a.id))
    verify(library.addMember(album.id,b.id)?.members == listOf(a.id,b.id))
    verify(library.removeMember(album.id,a.id)?.members == emptyList<AssetId>())
    verify(library.gallery().size == 3 && library.albums().single().members == listOf(a.id))
    verify(PublicLibrary(listOf(a),listOf(album),emptySet(),setOf(album.id)).albums().single().members.isEmpty())
    verify(runCatching { PublicLibrary(listOf(a,a),emptyList(),setOf(a.id),emptySet()) }.isFailure)
    val shell = ShellState(root = Root.SEARCH, onboarding = false, theme = ThemeMode.DARK, layout = GalleryLayout.LIST, searchQuery = "private", filter = MediaFilter.VIDEO)
    val encoded = ShellPreferencesCodec.encode(ShellPreferencesCodec.fromShell(shell))
    verify(encoded.keys == setOf("schema","theme","layout","onboardingSkipped"))
    val restored = ShellPreferencesCodec.restore(ShellPreferencesCodec.decode(encoded))
    verify(restored.theme == ThemeMode.DARK && restored.layout == GalleryLayout.LIST && !restored.onboarding)
    verify(restored.searchQuery.isEmpty() && restored.root == Root.GALLERY && restored.filter == MediaFilter.ALL)
    verify(ShellPreferencesCodec.decode(mapOf("schema" to "2", "theme" to "DARK")) == ShellPreferences())
    verify(ShellPreferencesCodec.decode(mapOf("schema" to "1", "theme" to "bad", "layout" to "bad")) == ShellPreferences())
    println("LIBRARY_SMOKE_PASS: $count checks")
}
