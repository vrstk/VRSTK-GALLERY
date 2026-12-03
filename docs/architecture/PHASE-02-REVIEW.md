# PHASE 02 — review checklist v0.2.0
Status: architecture draft, not approved. 00–01 remain approved. v0.2.0 supplements v0.1.0; where more precise, supplements govern proposed design, not prior approved scope.
| Requirement | Coverage | Pending |
|---|---|---|
| R01 existing structure/Unicode | DATA-MODEL, RELIABILITY | device tests |
| R02 virtual collections | DATA-MODEL | UX and deletion test |
| R03 index | RELIABILITY | performance |
| R04 playback | FEASIBILITY | codec/range tests |
| R05 permitted import | ARCHITECTURE, FEASIBILITY | supported source contract |
| R06 transfers | RELIABILITY, ADR-0002 | provider tests |
| R07 organization | DATA-MODEL, RELIABILITY | functional specs |
| R08 recovery | PRIVACY-RECOVERY | restore test |
| R09 privacy | PRIVACY-RECOVERY | security review |
| R10 UX and themes | ARCHITECTURE | PHASE 04–05 |
| R11 updates | PRIVACY-RECOVERY | signing and upgrade test |
## Open design decisions
Owner approval: SAF-first with official OAuth fallback only after agreement; candidate applicationId; distinction between protected local data and external originals; scope of automatic sync (no deletion mirroring); portable encrypted backup recovery model. PHASE 02.2: resolve decisions, consolidate architecture v1.0, define acceptance and unresolved technical gates. No PHASE 03 before architecture approval. Live device tests and technical stack versions deferred to authorized technical phase. No code, workflows, APK, releases or main changes.
