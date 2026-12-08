package ru.vrstk.gallery.core.model

@JvmInline value class AssetId(val value: String) { init { require(value.isNotBlank()) } }
@JvmInline value class AlbumId(val value: String) { init { require(value.isNotBlank()) } }
@JvmInline value class LocationId(val value: String) { init { require(value.isNotBlank()) } }
enum class PrivacyScope { PUBLIC, PRIVATE }
enum class MediaKind { PHOTO, VIDEO, GIF }
enum class Availability { AVAILABLE, OFFLINE, STALE, AUTH_REQUIRED, PERMISSION_DENIED, MISSING_CONFIRMED, UNKNOWN }
enum class MediaSort { IMPORT_NEWEST, IMPORT_OLDEST, NAME_ASC }

// Identity never derives from filename, location or content hash.
data class MediaAsset(
    val id: AssetId,
    val title: String,
    val kind: MediaKind,
    val scope: PrivacyScope,
    val importedAtMillis: Long?,
    val tags: Set<String> = emptySet()
)

data class FileLocation(
    val id: LocationId,
    val assetId: AssetId,
    val rootId: String,
    val filename: String,
    val availability: Availability,
    val sizeBytes: Long? = null
) { init { require(sizeBytes == null || sizeBytes >= 0) } }

// Album membership is virtual and never grants file access.
data class MediaAlbum(val id: AlbumId, val title: String, val scope: PrivacyScope, val members: List<AssetId> = emptyList()) {
    init { require(title.isNotBlank()); require(members.distinct().size == members.size) }
}

data class PublicMedia(val id: AssetId, val title: String, val kind: MediaKind, val importedAtMillis: Long?, val tags: Set<String>)
data class PublicAlbum(val id: AlbumId, val title: String, val members: List<AssetId>)
