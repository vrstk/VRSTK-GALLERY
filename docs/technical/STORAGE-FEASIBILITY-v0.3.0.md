# VRSTK GALLERY — STORAGE FEASIBILITY v0.3.0
PHASE 06.2 | 2026-12-06 | Documentary review and proposed capability policy; no live tests.
## Baseline
F03–F06, F08-05, F04-07, IM01–10, CF01–09, TR01–21, ST12–20 and approved UX/UI remain authoritative. No OAuth, no broad filesystem permission, no live provider calls, no credentials. Technical proposals do not waive mandatory behavior or permit unsafe fallback. Any unsupported COND scope must be disclosed and accepted before release; F03-03 MUST remains subject to real safe operation and technical review, not silently downgraded.
## 1. Adapter inventory
| Capability | App-owned local files | User-selected local SAF | Google Drive via SAF | Mail WebDAV |
|---|---|---|---|---|
| List/stat/read | OS API candidate | SAF documented | only if actual provider exposes root | PROPFIND/GET candidates |
| Persist access | own app lifetime | persist only offered URI flags | same, account/root proof required | credential ref and reconnect |
| Create new without clobber | exclusive-create candidate | provider semantics need proof | provider semantics need proof | conditional PUT If-None-Match: * candidate |
| Rename/finalize | atomic same filesystem candidate | flag + actual returned URI; no atomicity assumption | same | MOVE Overwrite: F candidate |
| Seek/read range | seekable regular file candidate | descriptor may be pipe | descriptor may be pipe/virtual | GET Range with strong validator and 206 proof |
| Resume upload | owned staging + verified checkpoint candidate | not assumed | not assumed | not specified by basic WebDAV; blocked until explicit extension proof |
| Source snapshot/revision | controlled immutable bytes candidate | ID/mtime/size alone insufficient | same | strong ETag may be validator, not content hash |
| Conditional delete | only under proven exclusive ownership/current binding | no generic revision-precondition API | same | If-Match candidate; provider semantics unproven |
| Trash/restore | no OS promise | only actual supported APIs, flags and grant | same | not implied by WebDAV |
| Delta/quota | inspect scoped storage | provider-specific, not assumed | provider-specific | optional protocol/provider support |
Every matrix entry is documented interface or candidate, NOT PASS. For all adapters effective capability starts UNKNOWN until proven within root/account/provider version and applicable object type. Store evidence state UNKNOWN, SUPPORTED, UNSUPPORTED, TEMPORARILY_UNAVAILABLE plus observation time and scope; authorization and network states separate. A success with one object does not establish atomic behavior for all objects or accounts. Recheck at operation; invalidate on reconnect, provider version/account/grant change, conflicting outcome. No UI promise beyond actual evidence.
## 2. SAF and Google Drive
ACTION_OPEN_DOCUMENT_TREE gives a selected tree, not unrestricted device access. Android11+ restrictions include internal root, reliable SD roots, Downloads root, Android/data and Android/obb restrictions; use allowed subfolder or explicit OPEN_DOCUMENT/Photo Picker for import. Persist only offered grant flags, verify persisted grants and provider response on use; moved/deleted document may invalidate URI. Never turn content URI into filesystem path or assume provider ID is path. DocumentsContract flags indicate exposed operations, not atomic compare-and-delete; list only allowed descendants with actual provider proof, reject same object/descendant/ambiguous identity. Virtual files can require conversion; converted representations are not byte-identical originals; don't use converted bytes for V3 MOVE proof. Descriptor may be pipe/socket; seek or append only when actual supported behavior proven. Rename can change returned URI, rebind identity and restat. Create may generate a different name; show actual name, reconcile and check plan before index; do not silently overwrite.
Google Drive has no guarantee of tree grant via system picker; app can only use provider actually installed/available. If selection supports only individual files, explicit import remains possible for authorized readable files, not a fully connected root. If no tree or insufficient rights: show reason and disable unavailable cloud operation; no hidden OAuth, scraping or blanket access workaround. Reconnect verify account/root identity; if account cannot be reliably distinguished, block automatic association/reuse of old location metadata until user selects verified root and reconciliation. G02 owner decision if needed: retain SAF-only limitation vs separately authorize OAuth design; no fallback silently chosen. Opaque SAF network path may perform remote IO inside provider; Wi-Fi-only cannot be guaranteed by checking app network alone, so block unattended bulk if provider route/constraints cannot be established, explain to owner; no assumption of local bytes from content scheme.
## 3. Mail WebDAV
Official host webdav.cloud.mail.ru, HTTPS port 443, login full mailbox address, app-specific password since 2022. Store password via scoped CredentialStore only, never repository, URL userinfo, logs, exported backup or redirect. TLS trust verification, exact approved origin, no automatic forwarding auth across redirects; disable unsafe redirect on writes; refuse http downgrade. No OAuth or primary mailbox password. No account login attempted.
Use bounded PROPFIND Depth 0 for stat, Depth 1 for directory, parse 207 per-response/propstat including failures; do not treat outer status as success or partial enumeration as complete. XML DTD/entity expansion disabled, max bytes/depth/entry count; canonicalize URI segments once with correct UTF-8 percent encoding, reject traversal/dot segments/encoded separators/ambiguous root/other origin; original Unicode retained. No recursive Depth infinity mutation, even DELETE collection can be recursive per RFC4918: empty-folder deletion remains blocked unless atomic nonrecursive safety is demonstrated. Avoid server MOVE/COPY shortcuts for original files in v1; staging finalization MOVE only if no overwrite and identity/revision/ownership proven, then stat/readback. Proposed conditional create If-None-Match:* and MOVE Overwrite:F; reject 412 as conflict, never retry without new safe decision. Strong If-Match revision validator for conditional DELETE if supported, verified against deliberately changed harmless test fixture and race behavior; ETag not digest. Weak ETag or size/mtime not enough. HTTP semantics/RFC are not Mail-specific guarantees; no assumption of conditional headers, locking, quota, ranges, byte resume, server-side copy, trash, maximum file size, rate limit or sync tokens.
## 4. Transfer pair decisions
| Source → target | Candidate | Gate |
|---|---|---|
| Local → local | stream via SAF/owned staging | G01/G05 |
| Local → Drive | controlled stream to selected Drive tree | G01/G02/G05/G07 |
| Drive → Local | controlled stream from allowed Drive item | G01/G02/G05/G07 |
| Local → Mail | stream to verified new target or staging | G01/G03/G05/G07 |
| Mail → Local | download to owned target or staging | G01/G03/G05/G07 |
| Drive → Mail | device-mediated transfer, bounded buffers or staged file | G02/G03/G05/G07 |
| Mail → Drive | same reverse | G02/G03/G05/G07 |
| Drive → Drive / Mail → Mail | same generic contract if distinct authorized locations | G02/G03/G05 |
COPY never deletes source. MOVE runs COPY+verify+authorized conditional delete only when both sides support safe current-revision guarantees. Otherwise preserve source and report proven limited outcome, or refuse to start MOVE if safe proof known impossible; use explicit COPY alternative without silently converting requested action. Folder tree is fixed manifest of files and empty directory intents, preserve relative structure, name transformations previewed, no directory-wide DELETE shortcut. Cross-provider transfer through device, no promise of provider-server direct transfer. Preflight available space; unknown size doesn't alone prohibit a fixed manifest, but staging must have bounded space checks and safe interruption. If staging unavailable and target incomplete cannot be kept safe/no overwrite proven, block. 
## Sources (checked 2026-12-06)
https://developer.android.com/training/data-storage/shared/documents-files
https://developer.android.com/reference/android/provider/DocumentsContract.Document
https://developer.android.com/reference/android/provider/DocumentsContract
https://developer.android.com/reference/android/content/ContentResolver
https://help.mail.ru/cloud/desktop/webdav/
https://www.rfc-editor.org/rfc/rfc4918.html
https://www.rfc-editor.org/rfc/rfc9110.html
All G01–03/G05/G07 remain PENDING. No actual Drive or Mail capability verified.