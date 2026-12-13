# SOPHIE — Master development handover (master reference)
**Snapshot: 12 December 2026, NZ time.** Read this entire file before changing anything. This is the single onboarding reference; historical implementation reports are not proof of current runtime behavior.


## Mandatory preservation rule — every PRIME stage, every version
Never lose or overwrite earlier work. GitHub PHONE-APP is the source of truth. At P record the baseline commit and approved checklist; at R commit incremental changes on the version branch; at I record the reviewed commit and inspection results; at M retain the exact source commit, signed APK, SHA-256, build logs and immutable asset/dependency references; at E tag the exact released commit and retain the release APK and notes. Create a distinct protected checkpoint tag for each completed stage (for example `v1.0.23-P`, `v1.0.23-R`, `v1.0.23-I`, `v1.0.23-M`, `v1.0.23-E`); use numbered suffixes for retries rather than moving tags. Preserve unpublished and failed candidates and their logs where available. Maintain a version register with links, commit IDs, stage outcomes and rollback instructions. Archive source snapshots and APKs in durable storage independent of expiring Actions artifacts; retain a separate backup of repository history and versioned assets. Never include secrets, signing private keys or personal conversation data in source archives. Verify archives and periodically test restoration. Before new development, audit older versions and recover missing work from available commits, branches, tags, releases and backups; explicitly record unrecoverable gaps. Do not claim this preservation system is operational until verified. Rollback of code must not imply Android permits downgrading; use a new higher versionCode for a corrective release when necessary.


## Mandatory handover checkpoint and Google Drive archive
Update this master handover at every PRIME stage transition and completion, including failed attempts and interruptions. At M, save a checkpoint before triggering the build and another after every build result, successful or failed. Record version, stage, date, branch, exact commit, checklist, changes, outstanding issues, build run and APK links/checksums when available, testing and publication status, and next action. Save the current master to Google Drive and retain separate immutable stage snapshots (e.g. `Sophie-v1.0.23-M-attempt01-result.md`); never overwrite historical snapshots. Maintain a stable link to the latest master and record archive links in the version register. Verify the Drive upload/readback before marking the documentation checkpoint complete; if access fails, retain a local and GitHub checkpoint and report the blocker. Do not advance to E until the M handover is current and archived. Use the same procedure at P, R, I and E. No credentials or private conversation data in handover archives. Drive setup and automated synchronization remain pending until verified.

## 1. Mission and original direction
Build Sophie as a responsive, personal, hands-free AI co-pilot for a blue 1993 Toyota Hilux Surf 3.0L turbo diesel. The native Android phone app is the current project; the earlier web prototype is historical only. Target device: Samsung Galaxy A05, with eventual in-car Bluetooth audio integration. The core goal is natural spoken conversation with local intelligence, persistent memory and a pleasant female voice, without paid API tokens or mandatory internet for basic conversation. Prioritize fast responses, reliability and simple operation over feature count. The exact wording of the original first goal was not recovered; this is a synthesis of the documented requirements.

Longer-term direction: GPS/navigation commands, optional online information when connected, vehicle readings and warnings via suitable hardware, and a customizable visual personality. These are goals, not claims of working hardware or integrations. Do not control safety-critical vehicle systems. Voice-first is the default; the later requested text chat and brain-test controls are optional supporting interfaces, not replacements for voice.

## 2. Authoritative locations — never confuse repositories
- ONLY current Android repository: https://github.com/mathieupoissonemail-gif/PHONE-APP
- Current development branch: https://github.com/mathieupoissonemail-gif/PHONE-APP/tree/draft-v1.0.22
- Build runs: https://github.com/mathieupoissonemail-gif/PHONE-APP/actions
- Releases: https://github.com/mathieupoissonemail-gif/PHONE-APP/releases
- Historical web prototype: https://hiluxsurfapp.vercel.app/ — do not modify for Android work. Do not use hilux-surf-sophie or another similarly named repo.
- Google Drive artwork folder (located and listed in this handover session): https://drive.google.com/drive/folders/190ROLclyQ2aahwqj3A1DnjDbIhjKXhTj

### Artwork inventory (Drive metadata verified)
| File | Bytes | Link |
|---|---:|---|
| sophie-artwork-v1.zip | 2860724 | https://drive.google.com/file/d/1L99ck23b2uER2U-AZQi3k_cecyU03xb4/view?usp=drivesdk |
| sophie-artwork-v2.zip | 3294085 | https://drive.google.com/file/d/1RVO06Lnf-qawDqUZJkTboOBFq88473yY/view?usp=drivesdk |
| sophie-option-b.webp | 58236 | https://drive.google.com/file/d/1swqu2S1KYXRDAK5bagVAIWUxKneAp__d/view?usp=drivesdk |

The active Neon ZIP is verified below. Do not assume either listed ZIP is that active package. Read the actual ThemeStore/MainActivity/build configuration on the correct branch to recover the active URL and expected checksum, then compare with Drive metadata and archive contents. Preserve stable file IDs and existing download URLs when updating artwork. Links are references, not grants of permission; the new conversation may need GitHub/Drive connection authorization. Do not make private files public to bypass access. This file consolidates instructions and links, not the binary ZIP contents.

## 3. PRIME — mandatory development workflow
- **P — Plan:** Agree scope, version and acceptance checklist; identify regressions and files affected. Keep a numbered checklist for the version (P22, etc.).
- **R — Realise:** Implement and commit changes on the correct draft branch. Track each requirement; do not claim implementation without evidence.
- **I — Inspect:** Review source, configuration, manifests, dependency compatibility, data migration, artwork paths/checksums and signing setup. Fix issues and re-inspect. This is source inspection, NOT device testing.
- **M — Make:** Compile and sign the APK, inspect CI results, verify the artifact and signing identity. Resolve failed builds and retry. Once an APK exists, perform device acceptance testing before publication; never claim a phone test that did not happen.
- **E — Export:** Publish only the verified release when explicitly authorized. Confirm release artifact and update path. Never publish a failed or unverified build.

Communication: user prefers concise, factual progress, no repeated promises or unnecessary narration. Respect requests to work quietly. Say which PRIME stage is active, what actually passed, what failed, and what is next. Distinguish code committed, CI passed, APK signed, installed, device tested, and published. When asked to continue, resume the existing branch and checklist, not a new project. Verify repo and branch before every write. Do not silently skip requirements, reset history, or alter the stable release. No fabricated links, build status, or claims of background work.

## 4. Architecture and features
### AI brain
Local Qwen 2.5 was selected for the Galaxy A05 (approximately 400 MB, exact model variant and runtime must be read from source). Aim for fast local inference, reusable conversation context, concise replies and persistent memory. Keep downloaded model across upgrades; support model validation and clear failure status. A brain-test control was requested. Earlier web Gemini integration had invalid-key, model availability and quota issues; do not reintroduce a mandatory paid/cloud brain. Exact native model download URL, runtime and successful device inference remain to be verified.

### Alba and speech output
Alba is the preferred offline female voice, using Piper model data with Sherpa-ONNX integration. Known files: `en_GB-alba-medium.onnx` (about 63.22 MB), matching `en_GB-alba-medium.onnx.json`; previously kept in phone Downloads. Prior implementation reports include model/token mapping, phonemisation, runtime integration, local validation, offline playback, streaming speech and Android TTS fallback. Preserve existing voice choices, model files and settings. V22 addresses Alba `NoClassDefFoundError` through runtime/dependency changes, including pinned runtime extraction. Verify actual dependencies and ABI packaging, then listen to Alba on device; a successful compile alone does not prove speech works. Do not invent model links.

### Microphone and interaction
Offline recognition is a core goal. Known Vosk archive: `vosk-model-small-en-us-0.15.zip` (phone Downloads). Earlier recognition error 13 motivated offline recognition. Verify installed engine, permissions, import/download and actual offline recognition. Hands-free listening, wake phrase “Hey Sophie”, interruption/barge-in and avoiding self-recognition during TTS are desired; not all are confirmed. Keep microphone state, waveform, session callbacks and listening indicators synchronized; prevent stale callbacks, duplicate sessions and stuck recording. Talk to Sophie is the main interface. Chat overlay supports subtitles/typed interaction, Send and Close; both labels must be visually centered. Preserve conversation history and reopening behavior. Test AI Brain and text mode were requested previously; confirm current implementation before changing.

### Themes and branding
Theme tab should allow one-button loading/switching of whole themes. Artwork lives online for updates but is downloaded to the phone for offline use; changing/downloading artwork requires connectivity, already installed themes must work offline. Bundle up to 20 main/background images, up to 20 avatar expressions, title/banner, voice waveform styling and relevant palette/UI styling in a manifest-driven theme package. Classic and Neon are the two active themes. Preview artwork should be aligned and uncropped. Approved Option B banner uses the neural-brain O concept; title belongs at top, not an extra avatar or repeated Sophie label. Show only the acronym definition beneath the name. Historical branding artwork reads “Smart Orchestrated Personal Helper Intelligence Engine”; the user later expressed dissatisfaction with acronym wording, so treat exact approved wording as unresolved and use the approved banner rather than inventing a replacement. Verify banner dimensions against source layout. Theme cache must invalidate on changed assets; validate ZIP contents, SHA-256, manifest and paths before activating; retain working theme on failure. Do not overwrite downloaded user assets unnecessarily.

### Data, signing and updates
Maintain application ID, permanent signing certificate, increasing versionCode, downloaded brain/voices/artwork, preferences, theme selection and conversation memory. Avoid uninstall/reinstall as the normal update method. Preserve in-app updates and existing stable download/release links. Never expose signing keys or credentials. Verify backup/restore if implemented; do not claim it exists without source evidence. Avoid unnecessary dependencies and APK size growth. Test an upgrade from the stable installed version, not only a clean install.

## 5. V22 snapshot and P22 acceptance matrix
Reported stable version: V20, untouched by V22 work. Draft: 1.0.22, versionCode 33, application ID reportedly unchanged. These are prior inspection findings, not freshly verified GitHub state in this handover session.

| P22 requirement | Last reported status | Remaining proof |
|---|---|---|
| Fix Alba NoClassDefFoundError | Code correction committed | Signed build and offline playback |
| Align Classic/Neon uncropped previews | Committed | Visual check on device |
| Restore approved Option B branding | Neon upload reported; Classic configured to bundle at build | Verify actual active archive, APK asset and both themes |
| Fix microphone/session synchronization | Committed | Repeated listen/speak/interrupt test |
| Center Send and Close labels | Explicit centering committed | Both themes on device |
| Fix stale artwork cache and checksum | Committed; Drive checksum match reported | Verify current source and updated theme refresh |
| Preserve existing brain, voices, memory, downloads and settings | Required; not device verified | Upgrade from stable version |
| Permanent signing and in-app updates | Signing credentials passed in prior CI report | APK signature identity and update test |
| Version number/code and app ID | Source inspection reported pass | Verify built APK metadata |
| Avoid unnecessary dependencies | Required | Inspect dependency changes and artifact |

P22/R22/I22 were reported complete and user authorized M22. M22 workflow trigger was corrected for draft-v1.0.22. First M22 build failed compilation; a Gradle correction was reportedly committed to trigger a retry. Artwork download and signing credentials reportedly passed. Retry run 48950220931 completed successfully at commit ea84ca9ed301ac24c5f7fd93f563409ba86c0f6b. Signed artifact exists. E22 publication is not established; device acceptance and independent comparison of signing fingerprint remain outstanding.

## 6. Immediate next actions for the new conversation
1. Connect to GitHub if needed; verify owner/repo PHONE-APP and branch draft-v1.0.22. Read latest commit and Actions run; match run SHA to branch head.
2. If M22 failed, inspect actual failure log, correct only the relevant issue, commit and verify the next run. If pending, report pending; do not fabricate a result.
3. If passed, obtain signed APK, verify version 1.0.22/code 33, application ID and permanent signing certificate against stable release. Verify packaged Classic banner and expected runtime libraries. Record artifact link and run ID.
4. Device acceptance after M22: install as update over stable version, confirm data preserved, offline brain, Alba and fallback, microphone synchronization, chat button alignment, both themes and cached offline artwork, theme refresh and update behavior. Record actual user/device results; no simulated test claims.
5. Proceed to E22 only when required checks pass and publication authorization applies. Verify release and in-app update availability; leave stable version untouched until then.

## 7. Handover maintenance and known gaps
Recommended: maintain this single file as a living project reference, with a per-version checklist, latest commit/run IDs, exact active asset URLs and SHA-256 hashes, signing certificate fingerprint (not secrets), tested device/Android version and acceptance results. Add it to the Sophie development Project files so new chats can read it. This handover does not change GitHub, Drive, app code or release state. Active Neon metadata and latest CI/artifact status were verified. Exact first-goal wording, exact brain/runtime links and future connector access remain unverified. Recover those from the authoritative source rather than guessing.

## 8. Verified continuation snapshot and resource inventory
- Active Neon ZIP (438316 bytes): https://drive.google.com/file/d/16Xu5_JtUSHz_GF593US9q0xcPTHSfmer/view — SHA-256 `42b4511f9586770ca6529ea8e1994ece0e31a15615bed3b00895248a2f8dced9`. Direct download: https://drive.google.com/uc?export=download&id=16Xu5_JtUSHz_GF593US9q0xcPTHSfmer
- Neon preview: https://drive.google.com/file/d/1xF4C1HJcLNXu6QzObVgVcho5gh4ifyBv/view
- Classic preview: https://drive.google.com/file/d/1_DzGInnB56QwbzxQ3G1ATnXnBkTL6LBY/view
- Legacy v2 artwork expected SHA-256: `8da9944c6c786332b1d70e4a430844d751ac80d5ec1e44ccb480eb4ddf684bf2`; first M22 CI download verification passed. Shared artwork was changed in place, so V20 source was not modified but its remote downloads may be affected.
- Stable V20 reported commit `81cf55f4b8b055edf768914fe07c367282eb89e3`, versionCode 32.
- M22 successful run: https://github.com/mathieupoissonemail-gif/PHONE-APP/actions/runs/48950220931
- Signed APK artifact: https://github.com/mathieupoissonemail-gif/PHONE-APP/actions/runs/48950220931/artifacts/16606288240 (ZIP size 23853245 bytes; expires 2027-03-12). CI success and artifact existence verified; APK bytes not independently inspected.
- Classic branding is generated at build time from checksum-pinned Neon archive; if that archive changes, future builds need an intentional checksum update or immutable asset.
- Update this master file after each PRIME stage; keep a single authoritative copy in project files. Do not treat historical automations for hilux-surf-sophie or older drafts as authority for current work.

### Local ZIP inventory
These are local copies from this conversation, not necessarily identical to Drive versions. Re-fetch authoritative Drive versions when necessary.
- `Sophie_Neon_R22.zip`: 438316 bytes, 50 entries, ZIP integrity passed, SHA-256 `42b4511f9586770ca6529ea8e1994ece0e31a15615bed3b00895248a2f8dced9`.
- `Sophie_Neon_Test.zip`: 352008 bytes, 50 entries, ZIP integrity passed, SHA-256 `b33123b5057428117039b144d79ef0c9e4b2d0ed5718f4df0ebeab565c001e78`.
- `sophie-artwork-v1.zip`: 2713447 bytes, 21 entries, ZIP integrity passed, SHA-256 `4afc2088cdd78a60523547c943016ea5da7c1b25c7f09785a6c4e05d5ee504bc`.
- `sophie-artwork-v2.zip`: 3146809 bytes, 23 entries, ZIP integrity passed, SHA-256 `1fe37e588fec60a6dedce090adf7819f7d677e3816bb9dfe07cff4161778c16d`.


## 9. Mandatory PRIME additions (12 December 2026)
- P: Create the version-specific branch immediately from the verified intended baseline, before implementation. Record ancestry, versionName, versionCode and inherited requirements. R implements only on that branch; I inspects it; M builds that exact commit; E publishes the approved artifact.
- Track installed, published and development versions separately. V20 (1.0.20/code 32) was installed; V21 was not published; V22 (1.0.22/code 33) was subsequently reported published in conversation, but verify live release and phone update before relying on that report. V22 reportedly incorporates the recovered P21 requirements. Earlier sections are historical snapshots.
- Record exact Gradle, Android SDK, Kotlin, Vosk, Sherpa and native runtime versions from source and lockfiles; do not guess. V22 publication retry reportedly used 4 GB Gradle heap and limited workers; verify configuration.
- Archive every successful signed APK permanently, including unpublished builds, with commit, run ID, version, checksum, signing fingerprint and dependency configuration. Retain failed build logs. GitHub Actions artifacts expire; use durable private storage such as Google Drive alongside release records. Archive automation remains planned. For rollback, Android may reject lower version codes; prefer rebuilding the last known good source with a higher code and the same signing identity, after checking data compatibility.
- Memory backup: implement opt-in encrypted online backup to Google Drive, local-first operation, versioned snapshots, last-success status, manual backup/restore and tested recovery. Never upload personal memory to preview services. Not implemented or verified here.

## 10. M stage — automatic one-click browser preview
**Required outcome:** After each successful M build, automatically provide the user with a direct, clickable link to the actual candidate APK running in a browser, before E publication. No manual APK upload by the user each cycle. Keep preview and production release channels separate.

### Proposed provider and setup links
- Appetize: https://appetize.io/
- Initial upload/setup: https://appetize.io/upload
- GitHub Actions integration: https://github.com/appetizeio/github-action-appetize
- Upload documentation: https://docs.appetize.io/platform/app-management/uploading-apps
- Audio limitations: https://support.appetize.io/does-appetize.io-support-audio-including-sound-or-microphone

Appetize supports automated APK uploads and browser playback. Its Android audio output is alpha (enable audio=true); microphone input is explicitly unsupported. Therefore it is a partial preview option, not a complete voice acceptance solution. Evaluate a microphone-capable remote Android service before selecting the final provider; verify native ABI compatibility, model storage, audio, pricing and access. Do not purchase a plan without authorization.

### Automation and acceptance
1. After M succeeds, verify and archive the exact candidate APK, then upload it via the provider API from GitHub Actions using protected credentials.
2. Capture the provider-issued preview URL; put it in the workflow summary and handover/version register, and return it directly to the user. Maintain a stable latest-candidate link if supported and immutable build-specific links where possible. Never fabricate a URL or silently point to an older build.
3. Verify the preview launches the expected version and commit. Use isolated test data and restrict access; do not include personal memories or secrets.
4. User tests themes, layout, chat, navigation, and where supported Alba playback, Vosk microphone, local Qwen inference and memory. Record unsupported or failed tests explicitly. Use the actual phone for microphone, offline behavior, Bluetooth, performance and upgrade/data preservation where browser testing cannot prove them.
5. Keep E on hold until required acceptance and explicit publication authorization. Preview failure must not publish or replace production.

**Status:** documented requirement only. No provider account, credentials, upload, automation or Sophie-specific live preview URL has been configured or verified in this update. The provider links above are setup links, not a working Sophie preview. Once configured, record the real direct URL here and supply it after every successful M build.

### Next conversation: manual pilot before automation
The user explicitly deferred emulator implementation to the next conversation. First try the actual signed APK from PHONE-APP, not the historical web prototype.
- Preferred pilot: Genymotion SaaS, https://cloud.geny.io/ — create a compatible virtual Android device, upload/install the extracted APK and open the device in the browser. Verify microphone forwarding, audio output, ARM/native library compatibility, model downloads and storage before relying on it. Confirm current pricing and obtain approval before any paid session. Stop the device after testing.
- Alternative: https://appetize.io/upload — upload the APK for a browser preview; microphone input is a known limitation to recheck.
- Obtain the candidate APK from https://github.com/mathieupoissonemail-gif/PHONE-APP/actions (extract the APK if the artifact is a ZIP). Verify version and checksum. Test Alba, Vosk, Qwen, memory and themes with synthetic data.
- Only after a successful manual pilot, automate the upload and direct preview link in M. Record the actual working URL and any limitations in this handover. Do not publish automatically.
No emulator account, paid session, APK upload or live Sophie preview has been established. This is a deferred task, not an implementation claim.

## 11. V23 checkpoint — 12 December 2026
Current draft: 1.0.23 / code 34, branch draft-v1.0.23; verified V22 baseline f7f05f312562a87fc31b675d71eae8c56282ff6d, published build-33. Installed version last reported V20, current phone version unverified. P branch created before changes. R: extracted artwork, avatar expression, diagnostics, theme presentation/styling/preview/download, Alba import and UI drawing classes; formatted Java with token-equivalence checks; quarantined unused SophieMemory source without touching user data. Source map docs/source-map-v23.md. I: 54 static findings in docs/audit-v23.md; functional repairs not yet implemented, device tests pending. Reviewed source commit 19ed1c6e72a56e78befddf8221a01ff660f5ca7f. M: enable signed draft CI on V23 branch, preserve main-only publication guard; build requested, outcome pending. E requires explicit approval.
Artwork: separate artwork-library branch, current head cbb47a928ac3a0a1dd3e44cc8511e4deb06860b9. Binary uploads verified by base64 readback. Standard-Theme.zip (3294931 bytes, SHA256 070d60e39e91102ee797bc030177178552617b9ddc66a80125d731b27f6d4214) uploaded as eight ordered raw parts; Neon-Theme.zip (441810 bytes, SHA256 8305317337f5728df1523b63b5306cd355d1311dfa180ca9bc4d1bcf6e18681e) uploaded whole. Both renamed manifests and descriptive asset paths; originals retained in Git history be4357f5bd974b4f3dd3838fedb2a5c3e02d1952. Drive backups: https://drive.google.com/file/d/1hVSpN-MXJt_fNaG2sxD3UZhhA69PB209/view and https://drive.google.com/file/d/1b1XPrhC_HvPoXYjHqX7Xaxnu6aCQ_6Jw/view. Assembly workflow committed, execution not confirmed; future reusable assembly pending. App still uses original Drive URLs; no migration or device theme test yet. Future packages use descriptive names, manifest stable keys, split if necessary, reassemble, verify checksum and ZIP, retire parts only after verified. Preserve original image quality.
Next: verify signed V23 build, archive exact APK and logs, device regression tests, then address audit findings with individual evidence. Permanent build archive, encrypted memory backup, browser preview and stage tags remain incomplete. Do not mark them done. This section supersedes older version pointers above.


## 12. P24 requirement — single-app development update channel
User approved this requirement for the next version, 1.0.24 (anticipated versionCode 35, verify against all existing builds before P24). Do not start implementation on V23 or create a second application. At P24 create a dedicated branch from the verified approved V23 baseline and reconcile outstanding audit findings.
- Retain original application ID, permanent signing identity, memory, downloaded models/voices/themes and preferences. Add Stable (default) and opt-in Development update channels in existing app. Automatically detect new successful signed test APKs when online; notify/show version, commit, channel and build status. User confirms installation through Android; no silent installation or automatic production promotion.
- CI exposes verified test APKs via a separate durable candidate channel, without changing latest stable release. Use immutable build-specific references and a small validated channel manifest; no embedded GitHub credentials. Verify availability, SHA-256, size, package ID, signing certificate and strictly increasing versionCode before install. Failed/unverified builds never offered. Keep all signed candidates and logs permanently, not only expiring Actions artifacts.
- Development replaces the installed app; warn explicitly on opt-in. Preserve local data and provide a stable recovery route: Android generally rejects lower versionCode, so rebuild approved stable source with a higher code and same certificate if necessary. Allocate unique monotonically increasing codes across both channels; promotion of an identical candidate need not reinstall it. Do not promise downgrade or data recovery without tests.
- Acceptance: stable channel ignores candidates; development detects a new signed candidate automatically, rejects tampered/wrong-signature/older APKs, handles offline/network failure, installs over original Sophie with data preserved, and returns to stable via a verified compatible higher-code release when necessary. Test on actual phone. No separate app or paid emulator required. Browser preview remains optional/deferred, superseded as primary testing route by this requirement. Status: planned, not implemented.


## 13. Mandatory dual checklists from V24
Maintain docs/Checklist-Code.md (assistant source audit, inherited 54 V23 findings) and docs/Checklist-App.md (user-observed device issues). Keep stable IDs, observed/target version, reproduction, status, fix commit and verification evidence. Cross-reference overlapping findings. Carry unresolved items forward; do not close merely because code was changed. Review both at every PRIME stage. Initial copies prepared on V23 draft documentation branch; inherit them into V24 at P without changing V23 publication candidate. Preserve original audit as historical evidence.


## 14. Permanent documentation hub
Canonical living documentation is on project-docs: START-HERE.md, docs/Sophie-master-handover.md, docs/Checklist-Code.md, docs/Checklist-App.md, docs/Version-Register.md. Update applicable documents and register at every PRIME checkpoint, including failures; retain historical snapshots on version branches and Drive. Record source commit links rather than embedding all code. Verify readback; synchronization is a mandatory workflow rule, not yet automated. Never merge stale source from project-docs into an app branch.


## 15. Automatic documentation checkpoint archive
On project-docs changes, archive-project-docs.yml validates the five living documents and creates an immutable-by-convention Git tag docs-checkpoint-<commit SHA> plus a checksummed downloadable archive. Never move these tags. Canonical updates must be committed to project-docs first at each PRIME stage; record version/stage in register. Version branches should reference the exact checkpoint tag and retain their own stage snapshots. Automation does not infer user feedback or synchronize conflicting edits, does not modify app branches, and does not replace Drive backup. Workflow execution must be verified before claiming operational status.


## 16. Permanent build recovery (mandatory from V24)
Before each build, tag exact source with run ID and attempt. Archive every verified signed APK, checksum and build provenance as a non-latest GitHub prerelease; never overwrite archives or change stable channel. Failed attempts retain source tag and sanitized failure metadata; raw Actions logs expire unless separately exported after completion. Preserve artwork hashes and dependency inputs; full external dependency mirroring and historical APK reconciliation remain open. Recovery uses approved source and a higher unique versionCode with original signing identity; verify data preservation. Do not store secrets. Archive verification is required before promotion.


## Starting a New Conversation — PRIME restart instruction
Whenever the user asks for the Sophie restart link or new-conversation instructions, provide this reusable prompt:

> Read all documents linked from https://github.com/mathieupoissonemail-gif/PHONE-APP/blob/project-docs/START-HERE.md. Follow PRIME, verify current GitHub branches, releases and build checkpoints, review both checklists and the version register, and resume from the latest verified development checkpoint. Do not assume a version or publish without authorization.

This link is version-independent. Read START-HERE for current priorities rather than hardcoding a version. Include this instruction in future handover snapshots.


## 17. Permanent PRIME progress dashboard
User approved 13 December 2026 NZ: include a consistent visual five-stage PRIME progress chart in routine Sophie development progress reports, across versions and conversations. Show version, goal, P/R/I/M/E progress bars and status, installed/published/development versions separately and Android versionCode. Percentages are indicative checklist progress, not time estimates; use 100% only after mandatory verification. Clearly label blockers, failed attempts, pending device tests and next action. Keep chart synchronized with both checklists and Version Register; do not imply unverified progress. Preserve this convention in future handovers.


### R24 checkpoint — Development channel
Draft commits 36474e54 (signed manifest), 987df3f8 (UI attachment), 2d257da4 (opt-in discovery/install), 255c557f and 818931e6 (shared operation lock). Stable remains default. Candidate checks: bounded metadata, archive tag/ref, package, version, certificate, size and SHA-256; explicit Android installation. P24 archive workflow and docs workflow passed, independent download and Drive readback pending. R24 open: stable updater hardening, automatic discovery lifecycle, candidate eligibility/unique versionCode allocation, compilation and device security tests. No device verification claimed. Existing APP-001–007 and other audit findings retained. User preference: only discuss publication when approaching explicit approval.

### R24 verification checkpoint
Build runs 48972132090 and 48972220393 completed successfully (implementation and shared lock). Device tests remain pending. Both channels must preserve existing API keys, conversation memory, downloaded voices/models, themes and preferences by updating nz.phoneapp with existing signing identity; updater uses public GitHub endpoints, never AI API keys. Added panel-attach discovery refresh; latest commit not yet compiled. Remaining: robust lifecycle/network refresh, unique candidate codes and stable updater hardening.

### R24 implementation checkpoint
Connectivity refresh: 37ab5d8a/ad72c0e5. CI build numbering: 245c5981, formula 100000 + workflow run number * 100 + attempt, same workflow for stable and draft; Gradle source baseline remains 35, actual CI code differs. Older workflows/branches must not be used to allocate new installable codes; reruns of older runs may be lower and must be rejected by installed-code gate. Stable updater hardening e824338e: bounded release JSON, strict stable tag, unique temporary APK and cleanup. Development already checks SHA-256, size, package, signing certificate and version. Remaining R implementation: stable digest/size checks and candidate eligibility gate; inspect lifecycle and numbering edge cases in I. P backup readback remains open. Device/build testing belongs to M. All prior checklist items retained.

### R24 implementation completion checkpoint
Stable size/SHA-256 enforcement f83a53f1; development eligibility requires exact successful completed CI attempt, matching commit/ref/workflow, allocated code and GitHub asset digest. R implementation scope complete; I source review next (including compatibility with existing stable release digest, API response schema, numbering and lifecycle). P: documentation workflow 48972933817 succeeded; Drive search only found Sophie Artwork, no verified documentation backup; independent APK download/checksum still pending. P remains open; no claim of external backup. M owns compilation and phone retention tests.

### Storage policy correction — user instruction
GitHub is the authoritative storage for source, documentation, build archives and all theme/artwork assets. Google Drive is no longer used; remove Drive backup/readback as a PRIME gate. Existing Drive references in source/workflows are migration defects, not approved dependencies. P24 independent GitHub APK archive readback remains outstanding. Inspect and migrate legacy artwork URLs to verified GitHub assets, preserving artwork and checksums; do not claim migration complete until verified.

**Artwork upload:** `artwork-library/themes/` contains Standard-Theme.zip (3,294,931 bytes) and Neon-Theme.zip (441,810 bytes), verified by Git tree. For large ZIPs upload ordered 450,000-byte parts, reassemble via `.github/workflows/assemble-artwork.yml`, validate ZIP/checksum and retain final ZIP. Binary contents not independently read back in this check.

### P24 complete / I24 started
Independent archive readback run 48973516353 succeeded, including download, SHA-256 and size checks. P24 100%; R24 implementation complete; I24 initial review underway. Audit findings: legacy Drive artwork URLs must migrate to verified artwork-library ZIPs; candidate discovery pagination/API rate limits and exact workflow path; installer lock released before Android confirmation; stable asset URL exactness; build numbering rerun ordering. Resolve and re-review before M. No phone tests in I.

### I24 checkpoint — source inspection
Inspected workflow, Gradle, manifest, DevelopmentUpdates, stable updater, ArtworkController, ThemeDownloadController and ThemeStore. Draft corrections 9824e62 (exact workflow path and allocated code validation; detached UI guard) and 20c675e (exact stable asset URL). Found four legacy artwork references (workflow, Gradle branding, Neon and legacy artwork downloader). New pinned ZIPs have different checksums/layout; do not blindly substitute. Independent theme inspection workflow 0e01bd9 on project-docs checks SHA-256, ZIP entries and manifests. Pending results and compatible migration; installer session lock and discovery pagination/rate limit review remain. No device testing yet. I24 estimated 35%.

### I24 — authoritative artwork decision
User confirms renamed GitHub artwork packages are authoritative and take precedence over conflicting legacy names, layouts and versions. Adapt app and build references to pinned GitHub Standard-Theme.zip and Neon-Theme.zip; preserve historical archives and existing installed user data. Validate manifests, asset mapping and checksums before integration. Do not revert artwork to satisfy old code.

### I24 artwork migration checkpoint
Run 48974303216 logs confirm Standard 8 backgrounds, 12 expressions, portrait and title; Neon 20 backgrounds, 20 expressions, title/startup/preview, 5 icons and sound. Both archive digests verified. Draft commits 97c1cb95, 2a6171b0, 0b4ecbb8, 6eb82c20 migrate Gradle branding, Neon downloader, Standard downloader and workflow to pinned GitHub ZIPs. Standard uses ThemeStore transactional installation; explicit artwork download selects Standard theme. Portrait mapping updated with calm fallback. Neon is test artwork as indicated by filenames. Remaining: readback, source-wide URL scan, installer concurrency, discovery limits and compatibility review. I24 estimated 50%; no device verification.

### I24 scope correction — update system only
User directs single objective development updates. Full artwork migration preserved on deferred-v24-artwork-migration at ab49d7ee; runtime artwork changes restored on V24 (344cc91, 3c9bcab). Keep build-only GitHub artwork dependency migration to avoid legacy external build dependency; revisit runtime migration in future cycle. Update audit corrections 44116ea and b5964f1 guard outstanding Android installer sessions; bounded release pagination (3 pages) and skip superseded candidates added. Remaining readback, rate-limit handling, version ordering and retention audit. I24 estimated 65%, M not started.

### I24 discovery audit
Readback confirmed exact workflow path, attempt/code formula, digest, package identity, signer, higher version and outstanding session guard in development path. Added automatic check cooldown (60 seconds), maximum 15 workflow checks per discovery and incomplete-result message; manual check remains available. Need verify stable guard/readback and new code; bounded search is recent 90 releases, not exhaustive. I24 estimated 75%. User prefers active-stage progress only.

### I24 installation audit checkpoint
Readback confirms both paths share BUSY and pending Android session guard, verify APK digest, package, signer and version, and use in-place PackageInstaller sessions. No data clearing in update paths inspected. Found reconnect callback bypassed cooldown; corrected and added final channel/version check immediately before development session commit. Device retention test remains M24. Version allocation ordering and stale branch eligibility still require inspection. I24 estimated 85%.

### I24 outdated build eligibility
Development updater now rejects semantic version downgrades even if CI versionCode is higher, requires draft branch version to match manifest versionName, and repeats semantic check at download start. Same-version newer test builds remain eligible. Remaining stable ordering, stale same-version commit ancestry and readback; estimated I24 90%. No device testing yet.

### I24 final source inspection
Version ordering reviewed: shared workflow code 100000+run_number*100+attempt, attempt <100, monotonic for new runs; reruns of older runs cannot supersede a higher installed code. Both stable and development paths reject semantic downgrades. Development candidates must match current draft head at discovery, download start and immediately before installer commit (d7dfb493); stable semantic guard 77298b5b. Readback confirmed guards. Strict head policy means wait for newest commit to build rather than install stale candidate. Source inspection complete; I24 100%, M24 compilation and device retention tests pending. Artwork runtime migration remains deferred. No additional scope.

### M24 — update-only build
Exact draft commit 77298b5b run 48975534148 completed compile, signing v2/v3, archive successfully. V24 versionCode 118001, APK 47404881 bytes, SHA256 9de9efea0f722c6531da8aff8db5e4e16853dfe0a9fac255e33613d230b59b25. Independent V23/V24 certificate and package comparison workflow verify-v24-apk.yml queued; device installation and retention tests pending. M24 estimated 40%. Do not uninstall existing app.

### M24 compatibility verified
Independent run 48975835926 completed successfully: downloaded exact V23 and V24 APKs, verified V24 SHA256, matching signing certificate and package nz.phoneapp, versionCode 118001/versionName 1.0.24, manifest commit. User offered direct archived APK for in-place installation. M24 70%; phone update and memory retention tests pending.

### V24 phone test — user report
Development channel visible after in-place V24 installation. APP-002 remains critical: when Sophie starts responding to speech, activity leaves foreground; user must reopen it. APP-001 remains critical: Sophie mute; text interaction also appears nonfunctional. Alba suspected by user, not confirmed. Record separately from update-only scope; no voice/text fixes authorized in V24. Memory retention not yet confirmed because conversation interaction is blocked. Actual development-to-development installation still unverified. M24 remains 70%.

### M24 second development build
Triggered update-only test build at e354f3b28fe516a8e5568f6c90ad589de1597d15 on draft-v1.0.24; source versionCode 36 (CI allocates actual higher code). No functional changes. Await signed archive and user in-app discovery/install test. M24 remains 70%.

### V24 phone acceptance / V25 scope
User confirms checking and installing the second development build through the in-app channel succeeded. Update-only goal accepted on phone; M24 complete for updater functionality. Memory retention remains unconfirmed, and existing conversation/voice issues remain deferred. V25 user-defined scope strictly aesthetics: avatar visibility/appearance, title artwork, aligned theme previews, button styling, visual layout. Preserve functionality, settings and memory; no AI, speech or conversation changes. Before implementation create dedicated V25 draft from explicitly approved baseline; reconcile V24 test commit e354f3b28fe516a8e5568f6c90ad589de1597d15 and deferred artwork branch without merging unrelated changes. No V25 implementation yet.

### V25 avatar visual requirement
User specifies animated avatar positioned immediately above the conversation text input box. Include in aesthetics-only scope: visible avatar, existing expression/animation assets and consistent placement across themes; no changes to speech/AI logic. Verify on phone during M25. Animation implementation details to be decided during P25.


### P25 — planning started (13 December 2026 NZ)
Verified V24 draft head e354f3b28fe516a8e5568f6c90ad589de1597d15, successful CI run 48976587667 (run 181 attempt 1; calculated code 118101, APK manifest readback pending), user accepted in-app install. Stable main remains V23 build-34. Created draft-v1.0.25 from exact V24 head before source changes. V25 aesthetics only: P25-01 animated avatar immediately above text input, both themes and fallback (APP-005); P25-02 title branding; P25-03 equal full-interface theme previews (APP-003); P25-04 aligned chat buttons and consistent layout (APP-004); P25-05 reconcile pinned Standard/Neon assets and deferred artwork migration selectively, preserve installed data; P25-06 visual device acceptance and regression checks of existing updater, voice/chat and memory without changing their logic. Review A03/A04/A10/A11/A12/A13/A35/A38/A52 for visual relevance only; all unrelated findings remain open. No source changes or publication. P25 remains open pending full document review, source/asset mapping, exact archive readback and checkpoint tag. GitHub only storage per latest policy.


### P25 — visual specification confirmed
User confirms obsolete artwork download code must be corrected; reuse existing pinned GitHub Standard and Neon ZIPs, no new artwork. Avatar belongs to the composer/text input area, immediately above one corner (upper-left proposed default), not the conversation header. Keep existing expression-driven crossfades, preserve aspect ratio and calm fallback; avoid obscuring text, keyboard or send control. MainActivity: relocate portrait from header to composer container, preserve existing speech-state reader and listeners; use consistent accessible close/send sizing and theme styling. ThemePreviewController: equal uncropped full-interface previews, cache/offline fallback, remove obsolete preview sources only when verified replacements exist. ArtworkController and ThemeDownloadController: selectively recover deferred pinned GitHub ZIP migration, preserve transactional ThemeStore installation and installed data; no wholesale branch merge. Title: use existing approved branding at top. Acceptance: both themes, visible animated avatar above input, keyboard and small-screen layout, aligned previews and controls, offline cached artwork, existing updater and voice/text behavior unchanged. No new tasks or unrelated audit repairs without user approval. Planning source mapping reviewed; full document read and permanent checkpoint verification still pending. No app code changes yet.


### P25 planning closure / R25 entry
Approved aesthetics-only scope locked. Prior documentation checkpoint 0a4e02e77246b1164fd52f29d9de46e81cafeab0 retrieved all five files; archive run 48978017692 succeeded, artifact 16617249870 has SHA256 metadata. Archive bytes not independently unpacked. Stage marker automation added without deleting or moving existing tags. R25 begins only after stage marker verification. Existing artwork reused; upper-left composer avatar default, smooth existing expression transitions; no unrelated changes.


### R25 — implementation checkpoint (13 December 2026 NZ)
P25 immutable tag verified at bb6bc656eb5111aa2e604e5ac1dbbb9bc3e9141e. R25 draft source head bac04f0c27a45759f8ea2b832fcaf840180199b6. Implemented pinned Standard/Neon ZIP downloads, composer upper-left avatar relocation, existing animation preservation, aspect and fallback refinements, branding and control sizing, equal 1:2 portrait preview frames with center crop and missing-image fallback, manifest-based preview extraction and checksum-keyed offline cache. Removed superseded Neon build crop. Gallery entries remain explicit Standard/Neon; reusable reader supports package preview convention. Standard preview may be unavailable if archive lacks preview; fallback intentional. VersionName 1.0.25, base versionCode 37; CI effective code pending. Final scan of 32 Java/C++/XML/Gradle/workflow files found no Google Drive domain or name references. Original artwork and earlier checkpoints preserved. R25 implementation complete; I25 must inspect actual diff, resource references, package manifests, preview availability, control sizing and build configuration before Make. No publication.


### I25 — inspection checkpoint
R25 tag verified at 4b7ad5eb0fdb9b323406507027e95ee81d54676a. Compared V24 baseline with V25: five application files changed; voice, memory and updater source unchanged. Corrected animation fallback and Standard gallery installation (source head cdc63ddd755b0811f8429b5e0875abcdab5e0f39). Verified pinned ZIP central directories directly: Standard 3294931 bytes, eight backgrounds, 12 expression images plus portrait and title, no preview; Neon 441810 bytes, 20 backgrounds, 20 avatars, title/startup/branding/theme-preview.png, icons and sound. Standard missing-preview frame is accepted fallback; original ZIPs unchanged. Prior CI verified checksums; runtime readers enforce pinned hashes. Manifest contents not independently decompressed in this inspection; installation validation remains in ThemeStore and must be exercised in M25. Build config reviewed: versionName 1.0.25, base code 37, CI monotonic code, SDK35, Java17, Gradle8.9, existing permanent signing and archive workflow. No stable publication. I25 source inspection complete with noted limitations; M25 to verify exact signed candidate and device behavior.


### R25 reopened — approved visual corrections
P25 remains complete; R25 is incomplete and I25 requires repeat inspection. Preserve all existing immutable checkpoints and draft work. R25-07: expand title artwork to available width, preserve aspect ratio, remove duplicate subtitle where artwork contains it. R25-08: enumerate active theme manifest backgrounds, rotate every 10 seconds with one-second crossfade, pause while not visible/foreground, retain safe fallback and support future compatible themes. No unrelated changes. Next: implement on draft-v1.0.25, re-inspect, then M25 build and device verification. No publication authorized. Previous I25 checkpoint remains historical, not current approval.


### R25 visual corrections implemented
Commit 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77 on draft-v1.0.25 implements R25-07 proportional full-width logo and existing subtitle visibility guard, and R25-08 active manifest background enumeration, sequential 10-second rotation, one-second crossfade, visibility/focus gating and bundled fallback. R25 implementation committed; readback, lifecycle/decoder review, checkpoint archival and repeat I25 inspection pending. No compilation, device test or publication claimed.


### R25 final source readback — current status
P25 complete. R25 source implementation and readback complete at exact draft head 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77 (MainActivity blob 3d1161f9c698e5127e1ca1cd3c389ae4a38fd2ba). R25-07: MATCH_PARENT width, WRAP_CONTENT height, adjustViewBounds and FIT_CENTER; subtitle hidden when logo loads, fallback text retained. R25-08: active manifest background keys resolve through ArtworkController, sorted sequential cycle, 10-second target interval, 1000 ms crossfade, reset on theme reload and focus loss, bundled fallback. Timer still polls once per second; decoding occurs on UI thread; actual dimensions, smoothness, memory and battery untested. Prior P/R/I tags remain immutable; revised R checkpoint archive/tag verification pending, I25 repeat inspection pending. M25 and E25 not started. No unrelated changes or publication. Next: verify revised checkpoint archive/tag, inspect layout and lifecycle, then build only after inspection passes.


### Revised I25 source inspection checkpoint
R25 closed for source scope: archive run 48981318919 succeeded; permanent tag docs-checkpoint-62823f9d80a539e45ef5e31d17c2591eaf0a3160 verified; artifact 16618689581 present (38970 bytes, not expired), archive bytes not independently extracted. I25 supplemental source inspection at 000a5d3a01b989b6d09e8283bc4d0e45d00b0b77: only MainActivity.java changed since prior I25; proportional title, theme reload, manifest resolver, sequential rotation and fallback paths reviewed. Actual title fit, subtitle artwork content, theme switching, image decoding, memory and battery remain device tests; performance follow-ups remain open. No compilation or publication yet. Revised I25 documentation archive verification pending; M25 build only after checkpoint. Earlier stage tags preserved.


### R25/I25 startup background amendment
User approved varied starting background. R25 reopened for this narrow aesthetic amendment; source committed at 3b4b0c48a97c66971795829143ef11f8db2b79e0. Select random active background on reload/start, excluding persisted previous starting key when multiple backgrounds exist; one-image theme remains valid. Sequential rotation continues from selected index. Repeat I25 readback and checkpoint required; test successive launches on device. No build or publication yet.


### Final I25 startup amendment inspection
Source diff and readback verified at 3b4b0c48a97c66971795829143ef11f8db2b79e0, MainActivity blob 532e4bccbdba5ff6a9daf8c38daab6673ecdfdd7. Only MainActivity startup selection changed; nonempty list guarded, previous key excluded when alternatives exist, selection persisted, rotation index aligned. Persistence is shared across themes and updates on artwork reload as well as launch; failed decode can retain prior artwork. Device tests remain mandatory. R25 implementation and I25 source review complete; final documentation archive/tag pending before M25. Performance concerns remain open. No build/publication yet.


V25 Standard theme replacement checkpoint: user supplied revised ZIP with close/send artwork and preview; corrected root-level archive locally verified by unzip -t, 4,007,152 bytes, SHA256 516b7f8cadae1f645c0e3778d4f35f9db12736a5b12f530fd1bf21ace626cc41. Existing artwork-library package remains active. Established 450000-byte part assembly procedure recovered from handover; GitHub create_blob accepts base64 but current tool bridge cannot pass local file bytes directly. Upload/reassembly not completed. Do not change pinned URL/checksum or promote V25 until remote archive verified. Preserve Neon and old Standard commit. Then build signed candidate and test gallery, both buttons, fallback, and offline reload.


### R25 / I25 dynamic gallery amendment
User approved discovery of all current and future compatible theme ZIPs. Three remote ZIP entries verified, New standard 4008378 bytes; internal validation pending. Draft commits 9708154f and f4269ffd implement dynamic catalog/cards, cached packages, Git blob identity and existing ThemeStore install. I25 lifecycle corrections 8a89826c and 075e2dad stop preview executor on activity destruction. Remaining inspection: cache growth, API directory limits, offline behavior, package contents and exact checkpoint archival. No build or publication yet. Preserve prior checkpoints.


### V25 testing / V26 handover preparation
Theme package verification run 49032836558 passed, including wrapped New Standard ZIP. Draft gallery normalization commit eae3f27f. User reports V25 installed; exact installed build/commit and device acceptance not yet confirmed. V26 objective: simplify busy interface, quarantine user-approved unnecessary features, remove dead/duplicate code and unused assets/dependencies, measure performance and APK size. Reuse existing quarantine/v23 structure. Mandatory Code Index and Quarantine Index: purpose, path, dependencies, entry points, status, original commit, restoration instructions and tests. Update indexes at every modification and PRIME checkpoint. Preserve data, essential functionality and prior builds. Create V26 draft only from verified accepted V25 baseline. No V26 implementation yet.


### P26 planning checkpoint — 2026-12-13
Owner accepted latest V25 test build; exact device code unverified. Baseline eae3f27fe562b6993e8403a6119c08e2b317943e; signed permanent archive source-run-49032783784-1, APK 47216385 bytes. Stable V23 unchanged. V26 draft created from baseline. Ten agreed items and dependency findings recorded at draft commit f5659080ae83405b5d53f1cf2a581c870707b843 in docs/P26-Change-Register.md, docs/Code-Index.md and docs/Quarantine-Index.md. Scope: redundant Settings theme download, compact brain/voice/language icons and confirmed clear-memory action, theme icon assets/fallback, title gap, indexes, performance, History UI quarantine, Theme button consolidation preserving unique actions, approved Sophie launcher icon. Preserve conversation memory, updater, signing, installed models, themes and prior builds. Full per-class audit and artwork binary upload remain open; no source changes, build or publication. Do not mark P26 fully passed until outstanding audit and immutable checkpoint verified.


### V26 P/R/I reconciliation
P26 planning archive run 49037330685 passed at 36bb60b5371e22bb14531623bec9fb74dfd3bf63. R26 draft includes compact settings, History quarantine (source and asset verified before removal), collapsed theme tools, launcher branding, title alignment and reduced polling/off-thread slideshow. I26 corrected theme icon manifest mapping, navigation icon mapping and 220 MiB target gallery cache. Draft indexes reconciled at e800bc8aa7fee5096363006be5fe3ff93ee5ef78. Custom theme PNG artwork not supplied; built-in fallback remains. Exact final R/I checkpoint and compilation/device tests outstanding. Preserve V25 and all prior builds; no stable publication.


### M26 build checkpoint
P26 archive run 49037330685 and R/I source archive run 49039295937 passed. Owner clarified compact settings icons are permanent Android resources independent of themes; missing ZIP icons no longer block V26. Launcher Gradle AWT import fix committed 164b7e7d. Latest draft c14c176ea03ae99dadaff4c76b0ed6265875d957, build run 49039513114. Device approval and development update availability not yet verified. Preserve V25 and stable channel.


### Future enhancement (candidate V27)
Owner requests separate permanent compact settings icons for offline local AI brain and online Groq brain, independent of themes. Proposed: respective settings actions and distinct installed/configured/connectivity status; verify existing provider wiring before implementation. Do not change current V26 build.

## V27 transition — owner decision
V26 accepted for development continuation only; E26 explicitly skipped, do not publish. Preserve stable build-34 and all prior artifacts. V26 corrected source bf95cd51405155be260a9ef944438164e550423f, successful run 49042218638, artifact 16645309123; exact installed versionCode unconfirmed. P27: reconcile V26 source and outstanding checklist, create draft-v1.0.27 from accepted development baseline before implementation (not stale stable release). R27: diagnose speech-triggered background/exit via lifecycle/native logs, compare last working voice path, repair Alba and fallback, synchronize avatar. I27: inspect changes, signing, regressions and update-channel failure. M27: build exact inspected commit, archive and test repeated offline/Groq conversation, voice and avatar; preserve memory/models/themes. E27 only on explicit approval. Development release-list failure remains open; do not claim fixed. No unrelated redesign.


### P27 — owner scope restriction (13 December 2026 NZ)
V27 sole objective: repair Groq online conversation spoken-response failure, suspected at Alba TTS startup; speech recognition reportedly works. Verify Groq response receipt, Alba initialization/model integrity/native synthesis, threading and memory, audio focus/routing, activity lifecycle versus process crash, and safe existing voice fallback. Compare last working online voice path; gather privacy-safe diagnostics before selecting fix. Acceptance: repeated Groq speech conversations with audible Alba response, foreground retained, safe failure/fallback and no data loss. Offline brain, independent avatar work, development updater repair and unrelated redesign deferred, not closed. V27 draft created and verified identical to accepted V26 bf95cd51405155be260a9ef944438164e550423f; run 49042218638 build successful, artifact 16645309123 present; permanent archive and installed code not independently verified. P27 open; no app implementation, build or publication. E26 skipped; stable unchanged.


### P27 — approved repair plan
Historical reference: V16 draft uses AndroidSophieVoice directly; V17 merge 3f591f530236c48c880c431f673ca4c233439765 introduced Alba. V16 working device behavior is owner recollection, not independently verified. Current path Brain.online -> queueSpeech -> AlbaSophieVoice -> AlbaEngine (sherpa ONNX native) -> AudioTrack; Java Exception/LinkageError fallback cannot contain fatal native signals. Text visibility depends on speech progress. Plan: (1) preserve V26 and compare V16/V26 voice, recognition, Groq and lifecycle; (2) inspect model integrity, native dependencies, queue/cancellation, audio routing and lifecycle; (3) R27 add privacy-safe phase markers and Android TTS control path, obtain device exit evidence; (4) repair evidence-supported cause, consider separate synthesis process if native fatal failure confirmed; (5) ensure text remains available on speech failure, safe fallback and repeated conversations; (6) I27 inspect exact diff, signing and retention; (7) M27 archive exact signed test candidate, test Groq speech, Alba, fallback and foreground stability. No offline brain redesign, updater repair or independent avatar work. P27 remains open pending full document reconciliation, permanent archive verification and checkpoint. No app changes or publication.


### P27 diagnostic planning checkpoint
V26 CI job 150851095415 confirms signed v2/v3 APK and permanent archive source-run-49042218638-1; independent APK bytes and installed device code remain unverified. Source Gradle versionCode 38. Alba model validation structural only; sherpa-onnx 1.12.20; no explicit background instruction found in inspected MainActivity. V16 pre-Alba reference confirmed. Draft audit commit 3a569eacae612dfd980e059ba9e223c96caca43c. Diagnostic plan: phase markers without conversation content or keys, lifecycle/exit reason where supported, Android TTS control, text recovery; native process isolation only if warranted. No app changes yet. Archive/checkpoint verification pending.


### R27 — diagnostic implementation
Draft source checkpoint 203d29a317a89611379b15809f80fb997431a4c6: Groq response/text markers, Alba initialization/synthesis/playback and cancellation/fallback log markers, activity lifecycle and Android 11+ historical exit reason, reversible Android TTS settings switch (default Alba), Groq text displayed independently of speech progress. Version 1.0.27, base versionCode 39. No offline brain redesign or publication. Native fatal failure remains uncontained; compilation, device A/B test, accessible diagnostic collection, and root cause confirmation pending. R27 source implementation checkpoint; I27 must inspect exact diff and build readiness.


### Revised R27 / I27 diagnostic correction
Source 4ad3a1e10990d9af27c6713d66087342efeddc36 adds VoiceTrace.java, bounded persistent phase report and Settings copy dialog, Android fallback availability marker. Readback and diff inspected: only VoiceTrace, MainActivity, Brain and AlbaSophieVoice changed since prior R27. Synchronous preference writes intentionally retain pre-native-call evidence; UI latency and persistence need device testing. No conversation text or keys in report. Earlier R27 tag correctly points to documentation commit 836dd70f9b64744a0463e95a93b01b1a5ed56812; preserve it. Revised documentation archive and build readiness pending. Native root cause remains unknown. No publication.


### M27 authorized
Owner authorized signed diagnostic test build of inspected draft f47b4f785d84864f9be333af6f07bc455441622d. I27 source inspection complete; no stable publication. Existing draft push workflow archives signed APK; verify exact run and device A/B test. Root cause not yet confirmed.


### PRIME build ownership
Once owner authorizes M, assistant must initiate and verify CI using the existing draft push trigger or available dispatch, without asking owner to press Run workflow unless a genuine access/CI blocker remains. If needed commit a documentation-only build request on the inspected draft; preserve source and main-only publication guard. Record exact build commit and run; owner performs device testing and explicitly authorizes E.


### V27 updater repair — M27
Owner approved narrow repair after V26 development check/download failure. Source updater 78e34b8c80e63f3c5a969ed745c49b4504b37267 replaces 90-release scan with single channel manifest and run verification, progress and bounded retry/range resume; retains APK hash/package/cert/version checks. Workflow 3af3c24aa4fabb0b01f583d438f9a82b26d457a1 publishes pointer after signed archive; 38421b8cc1a4aa34f30ea73fb56ee4bf5e9c6600 serializes builds (GitHub may cancel superseded pending runs). M27 build triggered by push; compilation, public pointer and device update test pending. Stable publication prohibited. Manual bootstrap may be required. Voice diagnostics retained.


### V27 device diagnostic results
Owner confirms repaired V27 manually installed; in-app updater end-to-end still unverified. Groq recognition, written response and Android diagnostic voice work, app stays foreground with Android voice. Alba fails after alba_init_begin; screenshots show repeated previous_exit reason=5 status=6 (native crash/SIGABRT), subsequent activity_create, and another exit reason=1 status=255. Conversation survives restart. Investigate Alba initialization (native model/runtime/espeak), exact cause unconfirmed; keep Android fallback usable. Separate deferred UI issue: conversation opens at oldest message instead of scrolling to latest at bottom. Do not expand current Alba repair scope or publish stable. M27 repaired updater run 49048055722 passed compile/sign/archive/pointer, pointer digest matched archive; anonymous download not independently verified.


### V27 Alba corrective build
Device evidence isolated native initialization crash; Android control voice works. Compatible Sherpa-converted Alba download implemented in b5dfe9ae373b671ea0e848ee8505b56a7c3907df and 30e989494ea58c9e73b3a56e25db5c2005dc46e3. Legacy picker/import/token generation removed through 6a7247baf0dd9610b26f2a274eaf376759f7d070. Native initialization persistent crash-loop guard and reset on compatible reinstall through 2ee027969b8aaaaf70d1785d36963864e7c12c4d. First native crash still possible; no separate process isolation. Download uses upstream HTTPS main revision and size/config validation, not pinned hash; actual download and synthesis unverified. M27 run 49051068227 triggered; intermediate pending builds superseded. Test via repaired development updater, download compatible voice with Android control enabled, then disable control and test. No stable publication. Chat scrolling deferred.


## P28 handover — 13 December 2026 (supersedes earlier V27 pending status)
V27 owner confirms development updater installed corrective builds (slow download reported), compatible Alba downloaded and saved locally, and actual Alba speech works for the first time, but extremely quiet at maximum phone volume. CI success run 49053602997 matches source 966da6a613c8bf1e74e11b3273046ccbc51c4f9b. Owner authorizes V28 planning from this working baseline; draft-v1.0.28 created at that exact SHA before implementation. Stable publication not authorized; installed V27 reported, stable version and next unique Android versionCode require verification. Preserve all successful APK archives and local voice, Vosk, memory, brains, themes, signing and settings. V28 scope: reconcile every unresolved item in both canonical checklists by ID, prioritize Alba media audio routing, safe gain/normalization with clipping protection and adjustable volume; verify speaker/Bluetooth and offline playback without re-download. Fix conversation opening at oldest message (scroll to latest), investigate slow development update, verify progress/retries and integrity; carry forward first-native-crash isolation and pinned model hashes. Remove redundant code only after reference checks. Do not close findings without evidence; test regressions and preserve backups. No V28 implementation/build yet; review checklist statuses, version allocation and stable release before R28. PRIME-CHECKPOINT: v1.0.28-P


### P28 reconciliation — 13 December 2026 NZ (GitHub source inspection)
- Canonical project-docs document reconciliation inspected START-HERE, handbook, both checklists, Version Register; the five current canonical records retain the P28 handover. App branch documentation snapshots are stale: draft-v1.0.28 has old handbook, APP-001..007 table, A01..A54 audit, and Version Register ending at V24 proposed; do not replace canonical records with these stale copies or merge app code from project-docs.
- V28 draft verified identical to V27: draft-v1.0.27 = draft-v1.0.28 = 966da6a613c8bf1e74e11b3273046ccbc51c4f9b, compare identical/0 ahead/0 behind. This is the V27 accepted development baseline; no V28 app changes yet.
- Stable verified public release build-34 at main 1b20db50ba7a709e494fb3b53e5b663d196d33e2. Owner reports V27 installed, but exact installed build/code cannot be read remotely. V27 run 49053602997 (workflow run #309) successful and signed APK archived, source 966da6a. A subsequent draft-v1.0.28 run 49055213030 (#310) also succeeded at identical source, 47,470,706-byte archived APK; development-channel manifest points to that latter archive. These are historical build archives, NOT stable publication or V28 implementation. Source Gradle currently 1.0.27/versionCode 39; CI overrides with 100000+run_number*100+attempt, yielding 130901 for run #309 attempt 1 and 131001 for run #310 attempt 1. Future V28 code must exceed installed and latest channel code; do not assume device code.
- APP-001: partial owner acceptance—Alba actually speaks on phone with downloaded compatible model, but extremely quiet; open for volume and full regression. APP-002: native fatal crash previously observed, later Alba speech successful; no repeat stability proof, remain open. APP-003/004/005: V25/V26 visual implementation and owner feedback exist, but full two-theme phone acceptance incomplete; remain verification. APP-006 diagnostics implemented incrementally, device/security coverage incomplete; open. APP-007: owner reports opens at oldest conversation; source MainActivity adds TextWatcher-driven fullScroll on updates, but no initial-open scroll action; open and prioritize V28.
- A01..A54 retained; source-based findings are not automatically completed. Key V28 mappings: A07/A08/A15 Alba availability and queue/native cancellation; A14 Android fallback long speech; A06/A36 lifecycle; A38/A39/A46/A48/A53 legacy cleanup with reference tests; A43 missing pinned eSpeak/Sherpa runtime build hashes; A44/A45/A49/A50 build/archive/updater; A47/A54 secure memory/backup. Other IDs remain pending until explicitly inspected and tested. New P28 blockers: audio usage is USAGE_VOICE_COMMUNICATION in AlbaSophieVoice AudioTrack; samples simply clamp to ±1 and convert to PCM16 with no adjustable gain. Proposed R28: use media playback usage where compatible, bounded normalized gain/limiter with clipping protection and persisted user voice slider; verify speaker, Bluetooth and Android fallback on phone. Keep offline model files intact. Download uses GitHub releases and Range resume, bounded retries, and 64 KiB buffer; actual slow transfer root cause unknown—measure rather than assume. Development manifest/package/cert/hash checks must survive change.
- Preservation gates: all historical signed releases/tags and artwork; downloaded Alba/Vosk/GGUF, conversation memory, themes, signing, online Groq/offline brain, development updater and backups. App docs and Code/Quarantine indexes must be reconciled by reference before cleanup. Native first-crash isolation and model pinning still outstanding. No source build, device tests, stable publication or feature pass claimed. PRIME P28 source reconciliation documented; R28 gated by record synchronization and version allocation.


### P28 scope proposal checkpoint — 13 December 2026
See [P28 complete planning matrix](P28-Plan.md) for all 7 APP and all 54 Code audit IDs, classifications, core workstreams, acceptance tests and PRIME stage gates. Proposed focus: safe audible Alba media playback/volume, conversation latest-message scroll, development download performance, foreground/native stability, signed archive/security and only reference-verified cleanup. This is a planning proposal, not device acceptance or authorization for R28/M28/E28. Canonical project-docs authoritative; app-branch snapshots are older. No V28 implementation/source change or stable publication completed here.


### Permanent separate checklist retention rule (owner confirmed P28)
Maintain two independent living checklists: App (owner-observed device/UI behavior) and Code (source inspection, technical findings). For every version preserve separate version-specific snapshots of both, including open, completed, deferred items and evidence; retain immutable checkpoint references and never overwrite prior version snapshots. Cross-reference IDs without combining the checklists. At version close archive both separately and verify readback; historical gaps must be recorded rather than reconstructed as verified. P28 scope matrix is supplemental only, not a replacement.

## R28 implementation checkpoint
Source head `d68e023ee424ac54881e1ff8ebff31a3e8f4963b`, V27 base `966da6a613c8bf1e74e11b3273046ccbc51c4f9b`; 17 commits, 12 modified files, no deletions. R28.01–09 source changes and preservation review recorded; R28.10 source comparison and separate checklist snapshots. Automatic CI run 49056833034 pending at checkpoint; earlier runs cancelled or in progress. No stable authorization. I28 must inspect full diff, compile outcome, signing, manifest, archive, scroll, voice gain, fallback and preservation; device acceptance remains pending. Outstanding: trusted dependency/model digests, first native crash isolation, private cloud memory backup, uncertain legacy cleanup, historical archive completeness, slide update (source not located). No claim of full checklist closure. Separate snapshots: `docs/checkpoints/V28/R28-Checklist-App.md` and `docs/checkpoints/V28/R28-Checklist-Code.md`.

### V28 acceptance / V29 handover (13 December 2026)
Owner reports Alba louder and all five requested device tests working well; exact installed version string still needs confirmation (owner initially said 29). V29 priorities: incremental signed APK updates with full fallback, approved chat layout (remove heading, thin transcript frame, compact upper-right controls, larger avatar left of input), idle avatar eyes open with subtle continuous idle animation including natural intermittent blinking; preserve speaking/listening animations and avoid excess CPU/battery use. Approved mockup reference file_0000000094fc81fa9b06f4f01196183f (image not archived in repository). Automatic draft delivery restored on V28 commit 4431c1689531fa2ed4ff0b9e8195ea6576ef9d07; verify run 49057948997 and public manifest before closing V28. No stable authorization. Begin P29 by reconciling all five canonical documents and verified V28 baseline, then create dedicated draft-v1.0.29 before implementation. No extra PRIME stages.

CI run 49057948997 status: completed; conclusion: success.


## P29 commencement — 13 December 2026 (NZ)
Read START-HERE, master handover, separate canonical App and Code checklists, Version Register and P28 Plan; checked I28 inspection. V28 owner reports Alba louder and five tests working, but installed Android versionCode and exact phone APK are not remotely confirmed. Latest V28 source baseline **4431c1689531fa2ed4ff0b9e8195ea6576ef9d07**. M28 Actions run **49057948997** (#328) passed compile, sign, durable archive and development-pointer refresh. Signed archive **source-run-49057948997-1**, APK 47,487,090 bytes, SHA256 **28c2f388b3f02d2c2d3ccc0e1f904b4d4cebb2d2cf6b5bf4e785aa4698574892**; archived and public pointer manifest metadata digest both **76ec3ba921b61ff096b0206c3ba7018328fafd3a3836dd999b1e4ab0cee11513**. CI confirms public manifest/APK verification; direct outside-CI byte readback and device identity remain unverified. Stable remains build-34 on main 1b20db50ba7a709e494fb3b53e5b663d196d33e2.
Created **draft-v1.0.29** from accepted V28 source commit, verified identical before any app implementation. P29 plan/checkpoint is **docs/P29-Plan.md** on draft branch. Approved priorities: verified exact-base signed APK delta plus automatic full fallback; three-zone chat layout with thin transcript frame, compact upper-right controls and ~50% larger avatar at composer left; eyes-open calm idle with subtle low-CPU ongoing animation/natural blinks; preserve all prior speech/animation states, memory, models, themes, backup, signed archives and stable updater. P29 active, R29 not started, E29 prohibited without separate approval. Track App and Code checklists independently with version-specific snapshots; leave prior audit findings open unless independently proved. Missing approved mockup repository binary and exact installed build are recorded limitations.

V29 visual references saved in ChatGPT Library /Sophie/V29/ (Approved-chat-layout.png only). Folder: https://chatgpt.com/library/d/libdir_fde3_d-6b1e0e5592ac81918610389f957a58db_eb721dd8db488191967e422098c3296b . Use approved PNG for P29; binary images not in GitHub. V28 run 49057948997 completed successfully.

Owner final decision: mockup 3 (Approved-chat-layout.png) is the sole approved V29 visual reference. Earlier concepts moved to Library trash; no earlier mockup binaries were uploaded to GitHub. Idle eyes must be open despite the reference image.


### R29 progress — 13 December 2026 NZ
R29 source checkpoint draft-v1.0.29 at f2f28cde2c8f2e2b21fe24a30c054cd11d44c860; implementation underway, not final inspection. V28 remains accepted baseline; exact installed code unknown; source version still 1.0.28/code 40. Stable build-34 unchanged. CI 49062107755 passed synthetic delta tests and signed build; 49066498409 passed avatar source build. Later changes not yet verified. Actual V29 delivery, device tests and stable publication pending. No additional PRIME stages.
Standard artwork pinned at artwork-library commit 17d3cdfeec1926d92dc373a4089a910f020776c4, SHA256 6bd9423018a4d6f8274d34f68e478993772118028bc70e0c9ef2eede4e1499d6. Prior ZIPs quarantined, not deleted. Delta bootstrap requires full V28→V29 APK; subsequent candidate can use exact-base patch. Preserve all user data.


## V29 recovery — 13 December 2026 NZ
Owner reports immediate startup crash after V29 in-place update (APP-010); Android cache suggestion is not root-cause evidence. V29 rejected pending recovery; V30 suspended, APP-008/009 retained. Verified draft-v1.0.29 is 22 commits ahead of accepted V28 4431c1689531fa2ed4ff0b9e8195ea6576ef9d07, 12 changed files, no file deletions. Preserve all source, archives and local data. Reopen R29/I29/M29 for startup diagnosis, narrowly scoped correction, signed higher-versionCode recovery APK, public delivery verification and owner launch test. No uninstall, clear storage or stable promotion. Crash trace and exact installed code unavailable; fix and recovery build not yet verified.


## Revised V29 — owner approved incremental updates only
Recovery 2 also crashed on owner device. Preserve rejected source at archive/v29-rejected-recovery2 (689606c6bc76aae6bd0dace63818eb5efd8352e6). Restore accepted V28 baseline 4431c1689531fa2ed4ff0b9e8195ea6576ef9d07; revised draft head a8024a365e963730f369a5ce509884b7cd25aaa5 differs only in five updater/test/workflow files. Original artwork pin restored; public manifest verification retries added. All visual/cache changes deferred. APP-010 remains open until device launch succeeds. V30 suspended; no stable promotion. CI 49071730560 pending; source version bump, signed delivery and device tests pending. Full APK bootstrap required for crashed app; subsequent exact-base delta with full fallback.


## V29 incremental aesthetic checkpoints — 13 December 2026
Revised V29 signed bootstrap 5ee71d6073937433e65bdb33d762037a66ca5666, run 49071967880 passed; owner confirms launch works (APP-010 startup symptom resolved on tested build; cause unknown). V29.2 heading removed, owner confirms; V29.3 840316ee699be7d23b77be8a4e5efb7ffce75572 run 49073764185 passed; V29.4 5f48335a3e91fcdfcff6790d67046b827fbc950a run 49073927054 passed, owner reports expanded chat and working app, exact installed code unconfirmed. V29.5 ebbfed302c11778e524d5548e3533a1bfb426c22 run 49074437148 failed; transcript variable collision corrected in 90bd8ba934014426ac3e0e55a207ccf87c43c38a run 49075249283 passed. V29.6 final candidate 60dec86ae1df92f01f3f57545ba1874395fe7d16 run 49075623911 in progress. Owner-approved scope: keyboard-focused layout, multiline IME send, hide redundant send button, independent floating avatar drag/pinch 48–220dp, persist position/size, reset, hide while typing. Existing artwork and animation retained. Source version 1.0.29/code41; CI assigns actual code. Incremental download versus full fallback not yet confirmed on device. PRIME planning verbally approved, implementation committed before documented P/I; record retrospectively, do not backdate or claim inspection complete. Automatic draft build triggered; no stable approval. V30 memory/voice and deferred audit work retained. Build-speed optimization deferred to final phase only if measured benefit substantial. Slides and immutable checkpoint tags outstanding.


### V29 incremental delivery correction
Owner reports previous two incremental downloads worked; offered build 136401 requests full APK. Installed code unknown. Existing single-base patch limitation confirmed in source, exact device fallback cause not verified. Approved correction: 94ad985fd7c6c1c0b9d29a9dc01807dbb1ace5d3 updater selects matching base and shows installed code; 8f651d3cc1e7dc6a75e84393c290c8f15ff47664 CI generates up to six extra verified patches. Legacy updater still reads only primary delta, so bootstrap may require full APK. CI and device acceptance pending; no stable promotion. No aesthetic changes in this correction.


### V29 owner acceptance — 2026-12-13
Corrected multi-base development build run 49076685441, commit 5dfda2ee768f109897141136ee88e6071f2bd5dd, CI success; archived APK 47,487,090 bytes, SHA-256 3898e578db8715089507202aa467af043ace937a0d947148cea1328793f64a52. Seven patches archived; development manifest digest matches archive. Owner confirms incremental installation, memory and voice working, keyboard send and expanded typing space working, floating avatar drag/resize and restart persistence working. V29 device acceptance complete. Exact installed code and patch byte count not independently read from device. Stable promotion not authorized; V30 implementation not started. Remaining unrelated checklist items and formal checkpoint/index reconciliation carry forward.


### V30 handover — current authoritative baseline
V29 accepted by owner including restart persistence and incremental update. Use exact source 5dfda2ee768f109897141136ee88e6071f2bd5dd, run 49076685441, offered build 136801; installed code not independently read. This supersedes earlier pending/rejected candidate references. Begin P30 with dedicated draft branch from this verified accepted baseline, reconcile all outstanding App and Code findings separately, and obtain plan approval before implementation. Scope: APP-008/009 first-audio latency and playback-synchronized subtitles, phrase streaming during generation, interruption, natural blinking/open eyes and avatar transitions, approved encrypted private memory backup, remaining checklist fixes. Preserve V29 layout, updater, memory, models, voices, themes and signing. GitHub-only storage; no stable promotion without explicit authorization. Outstanding formal V29 checkpoint tags, indexes and slides must be reconciled transparently; no backdating. See docs/P30-Handover-Preparation.md.


### P30 — owner scope approval
Owner explicitly approved all ten P30 scope items: first-audio latency, playback-synchronized subtitles, natural blinking, subtle breathing, avatar state transitions, interruption, encrypted private memory backup, remaining App checklist, all 54 Code findings review, and V29 preservation including incremental updates. Accepted baseline 5dfda2ee768f109897141136ee88e6071f2bd5dd; draft-v1.0.30. Planning documents and separate snapshots committed at 95f6a00e2a4840c762b1aa26666b50addc6cda7f. No application changes authorized before immutable P checkpoint verification. Historical gaps retained; no stable promotion. Private backup authentication and recovery design require verification before real data upload.


### R30 owner scope freeze — 13 December 2026 NZ
Speech interruption source commits 74a0505221fb7afc59bfab57de662c0b5cf119c7 and 4068e3efd264cdfc790062e20da2daf1bad85073 invalidate cancelled Alba queue counts, guard playback/fallback against stale epochs, and cancel prior response before microphone permission/model setup. Native synthesis already running may finish before later queued work; hands-free automatic barge-in during active speech remains unverified and is not claimed fixed. Owner explicitly requests no further feature implementation in V30 to isolate regressions. Defer encrypted private memory backup/sync and remaining unimplemented improvements to V31 (proposed 1.0.31), retaining all App and Code IDs and evidence; do not close deferred findings. Proceed with R30 reconciliation/checkpoint and I30 inspection of existing changes, only corrective fixes necessary for safe V30 testing, then M30 signed incremental development candidate after inspection. Preserve V29 data, updater, signing, themes, models and archives. No device acceptance or stable promotion. All 54 code findings remain subject to review; do not misrepresent incomplete audit as passed.
