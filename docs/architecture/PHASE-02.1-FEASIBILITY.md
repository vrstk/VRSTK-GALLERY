# PHASE 02.1 — Feasibility and architecture refinement v0.2.0
2026-12-03 | proposed | desk research, no implementation or live account tests.
## Storage choices
- SAF first: user selects a tree through Android; persist URI grant where offered, inspect document flags and actual permissions. Android 11 restricts root, Download tree and Android/data/obb access. A document provider may offer cloud files but not tree access, writes or seek. No broad storage permission by default.
- Google Drive: honor previous preference against app-managed OAuth. First test SAF on the actual device with a benign folder; do not assume installed Drive exposes writable trees. If inadequate, present limitation and ask owner to approve official API adapter with OAuth. drive.file scope is per-file access, not unrestricted existing library; broader access and verification are separate decisions. Official Drive API supports paginated list, blob download including Range, resumable uploads; session expiry and authorization handled explicitly. No private API.
- Mail: official WebDAV endpoint https://webdav.cloud.mail.ru; external application password required. Documentation confirms access, not all operation semantics. Test list/stat, create folder, upload, read, rename, delete test fixture only, unicode, large file, quota, conditional writes, partial read and recovery. No real credentials in repository or logs.
- Direct cloud-to-cloud means one user operation, not guaranteed provider-side transfer. Default relay through bounded buffers or staged local file. If seek/resume unavailable and local staging insufficient, pause with actionable reason. No mandatory external relay server.
- IMPORT uses user-owned or licensed files through supported file selection and permitted endpoints. No bypass of access restrictions.
## Playback
Media3 candidate for MP4/WebM/Matroska; actual codec support depends on device. Expose read/seek capability, show download-to-play fallback where remote seek or codec unsupported. Photos/GIF use bounded decoding, separate preview and original. No promise of every format or remote stream. Test orientation, long videos, network interruptions, expired authorization, AVIF/GIF and corrupt files using benign fixtures.
## Background scheduling
Android 14+ user-initiated network transfers: UIDT jobs when eligible, launched from visible UI with progress notification. WorkManager for short interruptible scans, retries and deferred sync. For older OS use permitted foreground execution or bounded WorkManager; choose exact API in PHASE 06. Android 15 (target 35+) limits dataSync foreground services in background to six hours per 24 hours; Android 16 long-running workers may exhaust job quotas. No permanent background guarantee, especially force-stop. Persist job and item state independently of OS scheduler; resume when permitted. User can pause/cancel and see reason for interruption.
## Validation gates (all pending device/service tests)
G01 SAF local read/write/list/rename; G02 Drive SAF tree/read/write; G03 Mail WebDAV operations; G04 range/seek; G05 interrupted upload recovery; G06 large folder and rate limits; G07 Android background/reboot/force-stop; G08 backup/restore; G09 signed upgrade; G10 privacy isolation. Test data synthetic or owned, isolated roots; no touching existing libraries. Record OS, provider, operation, expected/actual, elapsed, bytes and redacted errors. No claim of live compatibility.
## Official sources consulted
https://developer.android.com/training/data-storage/shared/documents-files
https://developer.android.com/about/versions/11/privacy/storage
https://developers.google.com/workspace/drive/api/guides/api-specific-auth
https://developers.google.com/workspace/drive/api/reference/rest/v3/files/list
https://developers.google.com/workspace/drive/api/guides/manage-downloads
https://developers.google.com/workspace/drive/api/guides/manage-uploads
https://help.mail.ru/cloud/desktop/webdav/
https://developer.android.com/develop/background-work/background-tasks/uidt
https://developer.android.com/develop/background-work/background-tasks/data-transfer-options
https://developer.android.com/develop/background-work/background-tasks/persistent/how-to/long-running
https://developer.android.com/develop/background-work/services/fgs/timeout
https://developer.android.com/media/media3/exoplayer/progressive
https://developer.android.com/google/play/app-updates
