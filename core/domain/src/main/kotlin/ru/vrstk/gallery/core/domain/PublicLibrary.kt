package ru.vrstk.gallery.core.domain

import java.text.Collator
import java.text.Normalizer
import java.util.Locale
import ru.vrstk.gallery.core.model.*

// The caller must supply a fresh authorization snapshot. Never infer access from location status.
class PublicLibrary(assets: List<MediaAsset>, albums: List<MediaAlbum>, allowedAssets: Set<AssetId>, allowedAlbums: Set<AlbumId>) {
    init { require(assets.map { it.id }.distinct().size == assets.size); require(albums.map { it.id }.distinct().size == albums.size) }
    private val media = assets.filter { it.scope == PrivacyScope.PUBLIC && it.id in allowedAssets }
        .map { PublicMedia(it.id, it.title, it.kind, it.importedAtMillis, it.tags.toSet()) }
    private val visibleIds = media.map { it.id }.toSet()
    private val containers = albums.filter { it.scope == PrivacyScope.PUBLIC && it.id in allowedAlbums }
        .map { PublicAlbum(it.id, it.title, it.members.filter { id -> id in visibleIds }) }

    fun gallery(filter: MediaFilter = MediaFilter.ALL, sort: MediaSort = MediaSort.IMPORT_NEWEST): List<PublicMedia> {
        val name = Collator.getInstance(Locale.forLanguageTag("ru"))
        val byName = Comparator<PublicMedia> { a, b -> name.compare(a.title, b.title) }.thenBy { it.id.value }
        val byDate = compareBy<PublicMedia> { it.importedAtMillis == null }
        val order = when (sort) {
            MediaSort.IMPORT_NEWEST -> byDate.thenByDescending { it.importedAtMillis }.thenBy { it.id.value }
            MediaSort.IMPORT_OLDEST -> byDate.thenBy { it.importedAtMillis }.thenBy { it.id.value }
            MediaSort.NAME_ASC -> byName
        }
        return media.filter { filter == MediaFilter.ALL || filter.name == it.kind.name }.sortedWith(order)
    }

    private val searchableMedia by lazy {
        gallery().map { item -> item to (listOf(key(item.title)) + item.tags.map(::key)) }
    }

    fun albums(): List<PublicAlbum> = containers.map { it.copy(members = it.members.toList()) }
    fun search(query: String): List<PublicMedia> {
        val q = key(query.trim())
        if (q.isEmpty()) return emptyList()
        val exact = mutableListOf<PublicMedia>()
        val partial = mutableListOf<PublicMedia>()
        for ((item, keys) in searchableMedia) {
            when {
                q in keys -> exact.add(item)
                keys.any { q in it } -> partial.add(item)
            }
        }
        exact.addAll(partial)
        return exact
    }
    fun searchAlbums(query: String): List<PublicAlbum> {
        val q = key(query.trim())
        if (q.isEmpty()) return emptyList()
        return albums().filter { q in key(it.title) }.sortedByDescending { key(it.title) == q }
    }
    // These are pure virtual edits; persistence and fresh permission revalidation are separate.
    fun addMember(albumId: AlbumId, assetId: AssetId): PublicAlbum? =
        containers.firstOrNull { it.id == albumId && assetId in visibleIds }
            ?.let { it.copy(members = (it.members + assetId).distinct()) }
    fun removeMember(albumId: AlbumId, assetId: AssetId): PublicAlbum? =
        containers.firstOrNull { it.id == albumId && assetId in it.members }
            ?.let { it.copy(members = it.members.filterNot { id -> id == assetId }) }

    private fun key(value: String) = Normalizer.normalize(value, Normalizer.Form.NFC).lowercase(Locale.ROOT)
}
