# DATA MODEL v0.1.0
Статус: проект. Логическая модель, не SQL-миграция.
| Сущность | Ключевые поля и смысл |
|---|---|
| StorageConnection | ID, provider, label, capability snapshot, credential reference, state |
| StorageRoot | ID, connection ID, opaque root locator, scan cursor/generation, status |
| Folder | ID, root ID, parent ID, provider locator, name, revision |
| MediaAsset | UUID, MIME, kind, created/added timestamps, dimensions, duration, privacy scope |
| FileLocation | ID, asset ID, root ID, folder ID, opaque locator, filename, size, revision, availability, verified hash |
| Album / Collection | UUID, title, cover asset, type, scope, sort |
| CollectionEntry | collection ID, asset or album ID (exactly one), position |
| Tag / AssetTag | tag ID, asset ID, provenance, confidence, user override |
| MetadataAssertion | target ID, field, value, source, timestamp, confidence, selected flag |
| Favorite / History | asset or collection ID, scope, timestamp, playback position |
| DuplicateCandidate | pair of asset IDs, evidence, status, user decision |
| TransferJob / TransferItem | ID, source/destination refs, planned revision, state, bytes, attempts, checkpoint, verification result |
| ScanRun | root ID, generation, state, cursor, error summary |
| BackupManifest / UpdateRecord | schema/version, digest, state, timestamps |
## Invariants
A MediaAsset has zero or more locations (zero means unavailable or pending reconciliation). A FileLocation belongs to exactly one asset and one root. Unique provider locator per root where stable; path-only providers need reconciliation after rename. Asset UUID does not encode path or hash. Equal bytes do not prove equal user intent; duplicate linking requires explicit decision. CollectionEntry unique per target and collection; prevent cycles if nesting later enabled. Deleting a collection entry does not delete a location. Physical deletion targets a specific location and requires authorization. No automatic orphan purge on failed scans. User overrides have priority over automatic metadata; conflicting source values are retained. Dates distinguish capture, modification, import and publication where known. Preserve original Unicode names; normalized search keys separate. Search index respects privacy scope before returning results. Private metadata and caches must not leak into public views. Foreign keys, transaction boundaries, schema version and migration tests mandatory.
