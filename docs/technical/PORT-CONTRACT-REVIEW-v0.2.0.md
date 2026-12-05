# VRSTK GALLERY — PORT CONTRACT REVIEW v0.2.0
PHASE 06.1 | 2026-12-05 | Documentary API contracts, no implementation.
## Cross-cutting contract
Domain owns model, typed outcomes and ports, adapters implement contracts. Every operation takes immutable context: scope, session generation if private, current grant/identity evidence, operation ID for mutation, revision precondition as applicable. Never encode a secret in DTO, UI state, logs or scheduler input. No Android types in core model/domain. Return known success with proof, refusal/unsupported, known retryable failure, partial or UNKNOWN; cancellation is not a proof of mutation outcome. Close streams and release resources even on cancellation. Read operations may be repeated only within scope; mutation retries require reconciliation. No network inside DB transaction.
| Port | Owner / consumers | Contract and failure boundary |
|---|---|---|
| IndexPort | database; runtime/UI | scoped paged queries, scan page commit with cursor, complete authoritative scope, mark access not absence on error; generation-bound results |
| LibraryPort | database; domain/UI | virtual membership/container/tag/override, transaction cycle guard, immutable IDs; no physical mutation |
| SearchPort | database; domain/UI | query snapshot/filter/order, typed exact/partial results, scope before count; invalidate stale cursor |
| StoragePort | storage; runtime | capability/list/stat/read/reserve/write/finalize/rename/delete/trash; evidence, opaque locator; unsafe conditional mutation blocked; see DATA-TRANSFER |
| TransferPort | runtime + database journal; UI | preview/freeze/confirm/observe/pause/resume/cancel/reconcile/new plan; confirmed immutable plan, no blind replay |
| SchedulerPort | runtime; domain | enqueue ID, constraints, eligible restart, cancel signal; DB journal authoritative, no credentials or private details in work data |
| CredentialStore | security; storage | scoped secret access via short-lived internal handle; no secret DTO returned to UI; auth failure typed |
| VaultSession | security; all adapters | authorize, check, revoke generation, lock before public render; no persisted unlock token |
| MediaReadPort | storage; media | read stream/seek capability with revision and access; no unrestricted file path or arbitrary URL |
| CachePort | media + database; domain | key scope/location/revision/variant, bounded cache, separate pin lifecycle; revoke and close private resources |
| PreferencesPort | runtime; UI/domain | ST01–34 default and scope, validated change, safe-point policy for active jobs; no secret in public preferences |
| SnapshotPort | runtime + database; backup/update | barrier, stage, validate, commit generation, verify/recover; exclusions protected and grants invalidated after restore |
| ReleaseProvider | runtime/storage; update | authenticated manifest and artifact metadata; stale/incompatible rejects; no unsigned trust by hash alone |
| InstallPort | app/platform; update | preflight token binds validated artifact/revision/version/signer; explicit system action, return is not success |
| DiagnosticsPort | runtime; settings | redacted local event summaries and explicit preview/export, no private counters in public |
| Clock / Id / Connectivity | platform adapters; domain | injected clocks (UTC persisted, monotonic duration), unique ID and observed network policy; connectivity not proof of provider access |
## Proposed reconciliation details
Every external mutation has durable intent ID, fence and expected source/target binding; provider receipt and result persisted separately. If process dies or permission revoked after operation begins, classify unknown until authoritative evidence; no fallback to success/retained source without proof. DB leases protect local scheduling, not remote requests; no claim of provider fencing. Use one shared cancellation/lock authorization check before sending each new mutation; if accepted concurrently after external request started, reconcile outcome. V3 content verification plus safe deletion semantics required for automatic MOVE (proposal); V2 copy evidence only when comparable trusted digest bound to revision. If destination changes after verification or conditional source deletion unsupported, block automatic deletion; no atomic multi-provider move promise. 
## Test design
Port conformance fixtures: revoked grant, stale generation, unknown revision, invalid cursor, incomplete listing, hostile locator, same-object/descendant, duplicate claim, competing writer, cancel mid-mutation, post-finalize crash, V0–V3 and unsupported deletion; query privacy and stale late callbacks; corrupted archive and interrupted commit; signed manifest/wrong signer/installer return. Test pure domain rules, adapter contract suites, actual authorized provider/device tests separately. No app, source code, fixtures contacting provider, CI or execution in this phase. All G01–13 remain pending.
