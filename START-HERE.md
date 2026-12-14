# Sophie — START HERE
Updated 14 December 2026 NZ. **Single entry point for every new Sophie development conversation.**

## 1. Current checkpoint
Read [Current Handover](docs/Current-Handover.md) first. It contains the installed/source/build identities, chronological latest milestones, pending acceptance, next action and deferred scope. Installed V31 build 140901 remains owner-confirmed; V32 build 141101 is verified and published to development, owner reports app up to date with no new noticed faults; exact installed code and transfer mode unconfirmed. Next task is acceptance reconciliation and speech continuity planning.

## 2. Document index
| Document | Use |
|---|---|
| [Codex Exchange](docs/CODEX-EXCHANGE.md) | Shared assignments and review evidence; read at each agent session |
| [Current Handover](docs/Current-Handover.md) | Latest status, next authorized task; read first |
| [Permanent development handbook](docs/Sophie-master-handover.md) | PRIME gates, preservation, delivery and lean-session rules |
| [App Checklist](docs/Checklist-App.md) | Owner/device reports and acceptance |
| [Code Checklist](docs/Checklist-Code.md) | Original A findings, independent Codex CX findings, status and cross-references |
| [Version Register](docs/Version-Register.md) | Chronological history, source/build/archive identities |
| [Independent Codex audit](docs/audits/Sophie-Independent-Audit-1.0.31-140901.md) | Original report and detailed evidence; read by relevant CX ID |
| [Historical P30.1 handover](docs/P30.1-Handover.md) | Prior corrective planning/source evidence; not current instructions |

## 3. Mandatory operating rules
Follow PRIME and the handbook. Maximize conversation longevity: read this entry and Current Handover first, then only relevant sections of other documents and source. Do not routinely load all history. Filter connector outputs to 4 KiB by default; never emit raw APK/ZIP/image bytes, base64, or unbounded logs. Process large inputs in CI/isolated execution. Preserve all history, IDs, separate App/Code snapshots and signed archives. Keep installed, development and stable identities distinct. “Move to next task” means execute the next authorized task, not just report it; stop at real blockers or required approval. Keep routine updates concise and include PRIME progress. No app changes, new builds, or stable publication merely from reading this handover.

## 4. Historical preservation
[Original entry point](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/106f0ecd76676ce7de0fda16ad1ae572cd112f5c/START-HERE.md) and [original full master](https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/106f0ecd76676ce7de0fda16ad1ae572cd112f5c/docs/Sophie-master-handover.md) remain accessible at the exact pre-reorganization commit. Existing checklists, version history and prior handover retain their historical content. The newer current checkpoint supersedes obsolete status statements; no past requirements or evidence intentionally discarded.

## 5. Restart prompt
Continue Sophie PHONE-APP development. Read this START-HERE page and its Current Handover first. Follow PRIME and lean-session rules; verify the current baseline and resume the next authorized task recorded in Current Handover. Review relevant App and Code items, including Codex findings. Preserve working behavior, incremental updates, memory, artwork and all earlier evidence. Obtain scope approval before implementation.


Owner acceptance — 14 December 2026 NZ: user reports app is up to date, has noticed nothing wrong apart from Sophie stuttering as usual. Treat as owner-reported V32 update success/broad acceptance in context of advertised 141101; exact installed build code and incremental transfer mode/bytes not explicitly confirmed. Individual retention, wake, interruption, subtitle, animation and fallback-consent tests not separately confirmed. Existing speech stutter remains open; no evidence of new regression. Prioritize speech continuity next, with memory/privacy findings retained, scope approval required. Do not advance protected installed policy until exact build identity confirmed.


## P33 — active planning, 14 December 2026 NZ
Owner authorized starting P33 for broad reliability/checklist remediation, speech continuity first. [P33 plan](docs/P33-Plan.md). Draft-v1.0.33 created from V32 eeb93c8541a807292ac58302a610743a405f7521. Mandatory pre-R asset/dependency readiness and I33 independent Codex review of exact code, with corrections/recheck. Next: reconcile baseline/device identity, source paths and risks, asset inventory and separate checklist snapshots; then final P scope checkpoint. No R/build/promotion yet. Vehicle integration and encrypted backup deferred. All prior findings retained.


## P33 paused by owner — 14 December 2026 NZ
Owner requested a clean stop to Sophie development to work on something else. Resume only on explicit owner request, at the existing P33 planning checkpoint, not a new cycle. P remains in progress; R/I/M/E not started. Draft-v1.0.33 baseline eeb93c8541a807292ac58302a610743a405f7521; V32 development build 141101 broadly owner-accepted, exact installed identity and transfer mode still unconfirmed. Source mapping and asset metadata review completed; no new artwork identified. Actual asset/dependency binary verification remains open, including trusted Sherpa/eSpeak digests and Alba model provenance; obsolete ArtworkController URL and missing checksum enforcement remain findings, not fixes. See Current Handover readiness/source mapping checkpoint for exact paths, risks and evidence. Next authorized task on resume: focused source inspection and reconciliation of original A/CX and App checklist items, per-item risks and acceptance tests, separate checklist snapshots, complete asset readiness verification and final P scope approval before R. Speech continuity first; listening, memory/privacy, performance and safe security/dependency/theme/delivery/test cleanup remain candidate scope. Mandatory independent Codex review of exact implementation commit with correction/recheck before compilation/delivery; no implementation before required assets are verified. Vehicle tab/electronics and encrypted backup deferred. Preserve all historical records, installed models/memory, V32 signed archive and incremental delivery controls. No source changes, build, publication or new Codex assignment authorized during pause. On restart read START-HERE and Current Handover first, then only relevant sections; do not repeat completed mapping or load full history.

## Separate vehicle electronics research
[Car Reading Unit](docs/Car-Reading-Unit/README.md) is the dedicated record for connector verification, circuit design, parts and tests for the future Vehicle tab. Research only; P33 remains paused and its scope is unchanged. Resume vehicle research at connector verification gate; no purchase or construction authorized.
