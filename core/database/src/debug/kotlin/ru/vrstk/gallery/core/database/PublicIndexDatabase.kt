package ru.vrstk.gallery.core.database

import androidx.room.*
import ru.vrstk.gallery.core.domain.*
import ru.vrstk.gallery.core.model.*

// Candidate schema only. Public database must never receive VAULT metadata.
@Entity(tableName = "index_roots")
data class IndexRootEntity(@PrimaryKey val rootId: String, val generation: Long, val sequence: Long)

@Entity(tableName = "index_assets")
data class IndexAssetEntity(@PrimaryKey val assetId: String, val importedAtMillis: Long)

@Entity(tableName = "index_locations",
    foreignKeys = [
        ForeignKey(entity = IndexRootEntity::class, parentColumns = ["rootId"], childColumns = ["rootId"], onDelete = ForeignKey.RESTRICT),
        ForeignKey(entity = IndexAssetEntity::class, parentColumns = ["assetId"], childColumns = ["assetId"], onDelete = ForeignKey.RESTRICT)
    ],
    indices = [Index(value = ["rootId", "documentId"], unique = true), Index("assetId")])
data class IndexLocationEntity(
    @PrimaryKey val locationId: String,
    val rootId: String, val assetId: String, val documentId: String, val parentId: String,
    val name: String, val mime: String?, val kind: String, val sizeBytes: Long?,
    val modifiedAtMillis: Long?, val availability: String,
    val previewEpoch: Long
)

data class IndexJoined(
    @Embedded val location: IndexLocationEntity,
    val importedAtMillis: Long
)

@Dao
abstract class PublicIndexDao {
    @Query("SELECT * FROM index_roots WHERE rootId = :root")
    protected abstract suspend fun root(root: String): IndexRootEntity?

    @Query("SELECT l.*, a.importedAtMillis FROM index_locations l JOIN index_assets a ON a.assetId = l.assetId WHERE l.rootId = :root ORDER BY l.locationId")
    protected abstract suspend fun rows(root: String): List<IndexJoined>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    abstract suspend fun registerRoot(root: IndexRootEntity)

    // Idempotent only for the same externally verified binding; never reset sequence.
    @Transaction
    open suspend fun ensureRoot(grant: ReadGrant): Boolean {
        val existing = root(grant.root.value)
        if (existing != null) return existing.generation == grant.generation
        registerRoot(IndexRootEntity(grant.root.value, grant.generation, 0))
        return true
    }

    @Query("DELETE FROM index_locations WHERE rootId = :root")
    protected abstract suspend fun deleteRootLocations(root: String): Int

    @Query("DELETE FROM index_assets WHERE NOT EXISTS (SELECT 1 FROM index_locations l WHERE l.assetId = index_assets.assetId)")
    protected abstract suspend fun deleteOrphanAssets(): Int

    @Query("DELETE FROM index_roots WHERE rootId = :root AND generation = :generation")
    protected abstract suspend fun deleteRoot(root: String, generation: Long): Int

    // Explicit metadata removal only, never touches the selected storage provider or files.
    // Caller must fence/cancel old workers before invocation; never reuse forgotten root IDs.
    @Transaction
    open suspend fun forgetRoot(grant: ReadGrant): Boolean {
        val existing = root(grant.root.value) ?: return true
        if (existing.generation != grant.generation) return false
        deleteRootLocations(existing.rootId)
        deleteOrphanAssets()
        check(deleteRoot(existing.rootId, existing.generation) == 1)
        return true
    }

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertAsset(asset: IndexAssetEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertLocation(location: IndexLocationEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun updateLocation(location: IndexLocationEntity): Int

    @Query("UPDATE index_roots SET sequence = :next WHERE rootId = :root AND generation = :generation AND sequence = :expected")
    protected abstract suspend fun advance(root: String, generation: Long, expected: Long, next: Long): Int

    @Transaction
    open suspend fun loadIndex(grant: ReadGrant): RootIndex? {
        val root = root(grant.root.value) ?: return null
        if (root.generation != grant.generation) return null
        return RootIndex(grant, root.sequence, rows(root.rootId).map { joined ->
            val l = joined.location
            IndexRow(AssetId(l.assetId), LocationId(l.locationId),
                StorageEntry(DocumentId(l.documentId), DocumentId(l.parentId), l.name, l.mime, false,
                    l.sizeBytes, l.modifiedAtMillis), MediaKind.valueOf(l.kind),
                joined.importedAtMillis, Availability.valueOf(l.availability))
        })
    }

    // Only the trusted coordinator may submit a reconciliation result. This is a database CAS,
    // not proof of an OS grant; recheck current authorization before commit and publication.
    @Transaction
    open suspend fun commitIndex(expected: RootIndex, update: IndexUpdate.Accepted): Boolean {
        val next = update.next
        if (expected.grant != next.grant || expected.sequence !in 0 until Long.MAX_VALUE ||
            next.sequence != expected.sequence + 1) return false
        val root = root(expected.grant.root.value) ?: return false
        if (root.generation != expected.grant.generation || root.sequence != expected.sequence) return false
        val existing = rows(root.rootId).associateBy { it.location.locationId }
        val proposed = next.rows.associateBy { it.locationId.value }
        if (proposed.size != next.rows.size || !proposed.keys.containsAll(existing.keys)) return false
        if (update.invalidatePreviews.any { it.value !in existing }) return false
        for ((id, previous) in existing) {
            val row = proposed.getValue(id)
            if (previous.location.assetId != row.assetId.value ||
                previous.location.documentId != row.entry.id.value ||
                previous.importedAtMillis != row.importedAtMillis) return false
            // Even a forged or incomplete invalidation set must not keep changed metadata's preview epoch.
            val metadataChanged = previous.location.name != row.entry.name ||
                previous.location.mime != row.entry.mime || previous.location.kind != row.kind.name ||
                previous.location.parentId != row.entry.parent.value ||
                previous.location.sizeBytes != row.entry.sizeBytes ||
                previous.location.modifiedAtMillis != row.entry.modifiedAtMillis ||
                previous.location.availability != row.availability.name
            if (metadataChanged && row.locationId !in update.invalidatePreviews) return false
        }
        check(advance(root.rootId, root.generation, root.sequence, next.sequence) == 1)
        for ((id, row) in proposed) {
            val previous = existing[id]?.location
            val epoch = if (previous == null || row.locationId in update.invalidatePreviews)
                next.sequence else previous.previewEpoch
            val location = IndexLocationEntity(id, root.rootId, row.assetId.value, row.entry.id.value,
                row.entry.parent.value, row.entry.name, row.entry.mime, row.kind.name, row.entry.sizeBytes,
                row.entry.modifiedAtMillis, row.availability.name, epoch)
            if (previous == null) {
                // Initial index intentionally allocates one asset per location; linking is a later explicit operation.
                insertAsset(IndexAssetEntity(row.assetId.value, row.importedAtMillis))
                insertLocation(location)
            } else if (previous != location) check(updateLocation(location) == 1)
        }
        return true
    }
}

@Database(entities = [IndexRootEntity::class, IndexAssetEntity::class, IndexLocationEntity::class],
    version = 1, exportSchema = true)
abstract class PublicIndexDatabase : RoomDatabase() {
    abstract fun index(): PublicIndexDao
}

class RoomPublicIndexStore(private val dao: PublicIndexDao) : PublicIndexStore {
    override suspend fun load(grant: ReadGrant): RootIndex? = dao.loadIndex(grant)
    override suspend fun commit(expected: RootIndex, update: IndexUpdate.Accepted): Boolean =
        dao.commitIndex(expected, update)
}
