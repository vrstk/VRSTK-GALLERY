# VRSTK GALLERY — TRANSFER SAFETY & RECOVERY v0.3.0
PHASE 06.2 | 2026-12-06 | Proposed operational specification, no executable code.
## 1. Immutable plan and journal
Inherit IM01–10, CF01–09, TR01–21. A plan captures ordered authorized file and directory intents, original relative name segments, source identity/revision, destination parent identity and proposed names, conflict policy, operation COPY/MOVE, scope and explicit authorization epoch. Unknown size may remain null, unknown enumeration must be completed or explicitly confirmed as a fixed subset. Never include new objects discovered later. Same-object/descendant/ambiguous path blocked before reservation. Directory order parent-first on creation, child-first on eligible empty-folder removal; no recursive source deletion.
For each external mutation persist intent before sending: job/item, stage, attempt, lease/fence, operation ID, expected bindings, authorized action and ownership proof when available. External response and local checkpoint are separate; after any interruption between them, reconcile provider state. A local transaction cannot guarantee atomic remote IO. Job lease expiration alone does not permit a second remote writer. Keep immutable user plan separate from operational attempts and receipts. Changed destination/renamed auto-target not within agreed plan → new review/confirmation.
## 2. Transfer stages and evidence
| Stage | Required evidence before advancing | Failure treatment |
|---|---|---|
| PLAN | fixed authorized set, capabilities, identities, names, conflict choices, space policy | refusal, replan, or explicit known subset |
| RESERVE | unique target claim, safe no-clobber semantics, owned staging or target | ASK/KEEP_BOTH/SKIP; UNKNOWN if ambiguous creation |
| COPY | readable stable source, bounded stream, acknowledged destination bytes, cancellation checks | checkpoint; never assume received bytes durable |
| VERIFY | full source snapshot hash and candidate destination evidence | V0/V1 limited or unknown; no unsafe delete |
| FINALIZE | proven owner, no overwrite, actual resulting locator and revision; persisted final bytes re-opened | reconcile unknown result; don't blindly create again |
| INDEX | final target readback/verification record and local location transaction | reconcile if crash; partial/unknown target not indexed as ready |
| DELETE_SOURCE (MOVE only) | V3, valid final target and unchanged source, current auth, safe conditional mutation and destination retention | retain source if proven; unknown deletion → NEEDS_REVIEW |
| DONE | durable per-item outcome, claims released only safely, redacted result | aggregate per approved TR16–21 |
V3 for MOVE means SHA-256 over stable original bytes and re-read persisted final destination bytes, not hash of outgoing stream alone. Both hashes must match and evidence bind to actual revisions/snapshot; repeat stat/validation after finalization. If source can change during read without trustworthy snapshot/version, matching bytes alone cannot prove latest source; block deletion. Strong ETag is a revision validator, not cross-object content digest. V2 only comparable trustworthy digest with supported semantics and revision, considered copy evidence after review; no automatic deletion under proposed v1 policy. V1 size/limited evidence is explicitly limited; V0 no successful copy.
**Important race boundary:** checking both sides then deleting source is not atomic across independent providers. A conditional DELETE protects only source revision, not destination against concurrent modification. Require provable destination retention/exclusive ownership/version-preserved durable copy covering delete window and safe source conditional deletion; otherwise do not auto-delete. Do not promise universal cross-cloud MOVE. This conservative proposal requires owner acceptance if it restricts a MUST scenario; document actual limitations instead of claiming full MOVE support. A later explicit standalone delete is a separate authorized operation, never an automatic workaround. Directory emptiness check followed by recursive delete is unsafe; require truly nonrecursive atomic empty-only deletion or retain directory.
## 3. Resume policy
Download byte resume only if same representation bound by trusted validator; request Range/If-Range or stronger verified condition, validate 206, Content-Range start/end/total, representation encoding and exact saved offset. 200 on resume means full response, never append; 416 requires authoritative check, not automatic success. Missing/weak validator or changed source → safe restart after reconciliation or new plan. Upload resume not inferred from Range support; HTTP PUT generally replaces complete representation; require documented provider-specific resumable protocol and test offset/ownership. On unsupported resume safely restart owned item from zero only after reconciliation; if unknown state keep NEEDS_REVIEW. No entire video/file in memory. Persist offset only after durable receipt (local sync where meaningful, remote proof as available); rehash persisted data after restart if incremental hash state not safely reconstructible. Avoid saving secrets or private metadata to public work inputs.
## 4. Decision table
| Situation | Outcome |
|---|---|
| 401/expired credential | WAITING_AUTH, reconnect and identity proof |
| 403/revoked grant | WAITING_PERMISSION when permission loss established; don't infer absence |
| Network loss before known mutation | WAITING_NETWORK, resume after check |
| Insufficient local/staging or provider quota | WAITING_SPACE, no automatic pin/original eviction |
| 429/5xx/transient IO | RETRYABLE_ERROR only with known safe outcome; otherwise NEEDS_REVIEW |
| 412/name collision | conflict review or approved KEEP_BOTH/SKIP, no clobber |
| Unknown create/finalize/delete | NEEDS_REVIEW; no blind retry, even after timeout |
| Pause/cancel/lock | stop authorizing new mutations atomically at local dispatch boundary; reconcile in-flight work |
| Proven copy + proven retained source | COPIED_SOURCE_RETAINED; limited result, not MOVE success |
| Unknown whether source was deleted | NEEDS_REVIEW, no retained-source claim |
| All skipped | COMPLETED_WITH_ISSUES, 0 copied |
| All verified and all required operations confirmed | COMPLETED |
Do not invent extra job transitions; TR table authoritative. Retry ST14 ≤3 automatic retries after initial per item, server Retry-After honored, bounded exponential delay+jitter, retryAt persisted; distinguish explicit new plan and safe retry. Cancel accepted before new request → no new request; after request began reconcile. Progress by confirmed bytes and per-item outcomes, not scheduler state; unknown total indeterminate. 
## 5. Proof and review
G05/G07/G11 pending; no state machine implemented/tested. RFC9110 (https://www.rfc-editor.org/rfc/rfc9110.html) and RFC4918 (https://www.rfc-editor.org/rfc/rfc4918.html) establish conditional/range semantics, not provider proof. No app, real media, credentials, CI or provider mutations.