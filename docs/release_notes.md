# Essentia 1.0.0-rc.1 — private pre-release candidate

VersionCode 54. Cumulative 0.9.42/0.9.43 with feature freeze and stronger dialpad smoke geometry checks. All local gates PASS; actual Android build, Lint, signing, emulator and device validation open. Not stable; no public distribution. [Report](release_candidate_1.0.0-rc.1.md).

# Essentia 0.9.43 — Native Stability & Efficiency (beta)

VersionCode 53; cancels gallery thumbnail requests and invalidates cache at destruction. Local ADB measurement provenance and failure reporting; three mocked Python test scenarios. Local gates PASS; Android/device validation pending. [Report](native_stability_0.9.43.md).

# Essentia 0.9.42 — Native Usability Refinement (beta)

VersionCode 52. Opens the default SMS application instead of a blank compose screen. Preserves contact SMS; keypad recalculates on body height changes and accounts for actual row gaps. Local gates PASS; Android/device validation pending. [Report](native_usability_0.9.42.md).

# Essentia 0.9.41 — Native Visual Polish (beta)

VersionCode 51. Visual DND/ringer dialog with dedicated icons, balanced dialpad vertical sizing with direct existing-contact editing (`ACTION_EDIT`), icon-only Photo/Video filter buttons and direct Select/Sort gallery toolbar controls, 2x2 visual Alarms tile grid, icons across Settings screens and Backup/Restore dialog, `System` section heading in Advanced settings, and Fabio Parri + BaldPhone Neo credits. 23 Java test groups, strict translations, and policy checks pass; Android build and device validation pending. See [report](native_visual_polish_0.9.41.md).

Hotfix della stessa versione (51): ripristinati gli import Android mancanti per Drawable e Gravity, uniformati in minuscolo APK, artefatti CI e checksum. Verifiche locali PASS; build Android ancora da confermare. [Report hotfix](build_hotfix_0.9.41.md).

# Essentia 0.9.40 — Native Interaction (beta)

VersionCode 50. Combines UX polish and interaction refinement directly from the 0.9.38 private TTS hotfix; no intermediate 0.9.39 release. Adaptive flat keypad, stable dialing controls, contextual contact editor, shared touch spacing, list hierarchy and accessible slider labels. 23 Java test groups pass; Android build and device validation pending. See [report](native_interaction_0.9.40.md).

# Essentia 0.9.38 — Native Usability (beta)

VersionCode 48. Private TTS hotfix: initialize on opening/resume, queue early digits, reject stale callbacks and release resources. See [TTS hotfix report](tts_hotfix_0.9.38.md) and [original report](native_usability_0.9.38.md). Android validation pending.

# Essentia 0.9.37 — Native Refinement (beta)

Display-only phone ranking, consistent alternate-number labels, shared TouchGuard haptic gate, callback-confirmed torch requests and gallery tap reset. VersionCode 47; 20 Java groups pass; Android build and device validation pending. See [report](native_refinement_0.9.37.md).

# Essentia 0.9.36 — Native Reliability (beta)

- Separate keyed, silent screen data reads from the bounded discardable preview queue; preserve screen cancellation and silent error handling.
- Reserve a stable footprint for asynchronous list icons; invalidate recycled row bindings on data replacement.
- Optional scroll buttons release the viewport when neither direction can scroll and reassess new top-anchored lists; boundary slots remain stable for scrolling.
- Dial suggestions stay hidden without contacts access and recover on refresh after a grant, without additional permission prompts.
- VersionCode 46; same identity, toolchain, 16 permissions, backup format, translations and notification logic. No new runtime libraries. Local checks and 19 Java groups pass; Android build and device testing pending. See [native_reliability_0.9.36.md](native_reliability_0.9.36.md).

# Essentia 0.9.35 — Native Accessibility (beta)

Optional list/settings scroll buttons (default off), contextual page and media arrows, adaptive Home date spacing, and backup flag. Source baseline; build and device validation not documented.

# Essentia 0.9.34 — Native User Experience / Compile Hotfix (beta)

Noninteractive status rows, native search keys and list context, explicit permission retry. Compile hotfix removed duplicate isResumed and restored keyed quiet reads and cancellation. See [compile_hotfix_0.9.34.md](compile_hotfix_0.9.34.md). Post-hotfix Android CI not documented.

# Essentia 0.9.33 — Native Streamlining (beta)

Consolidamento Home, paginazione, batteria, preferiti, dialoghi, backup e connessione torcia al resume. 19 gruppi Java; build Android aperta. Vedi `native_streamlining_0.9.33.md`.

# Essentia 0.9.32 — Native Consolidation (beta)

- Shared Activity-scoped contact snapshot (4096 phone rows retained maximum), normalized search and lazy list binding; no contact truncation or modification.
- Immediate invalidation and cancellation, existing debounce, conservative full local search/index, bounded favorites path for large books.
- Video lifecycle: explicit play after pause, stop/release on navigation, error and destruction; native thumbnails with API28 ImageDecoder, EXIF fallback API26/27.
- Audio: read actual ringer mode once, re-query volumes after controls, focus and hardware keys; Settings observer only while quick controls are visible.
- Same SDK/toolchain, 16 permissions, identity, signing configuration, notifications, license and separate selectors.
- 18 local Java groups (JDK21 target17 fallback), policy, wrapper, translations and syntax passed. Android compile/Lint/firma and device checks pending. See `native_consolidation_0.9.32.md`.

# Essentia 0.9.31 — Ringer Mode Fix (beta)

- Contextual Android Do Not Disturb policy access after a blocked ringer transition; explicit alternate mode and sound-settings fallback. No automatic retry or direct DND rule edits.
- Skip vibration when no vibrator is reported; read actual mode and refresh existing UI. One explicitly authorized new manifest permission.
- Includes 0.9.30 Native UX, Photo Picker Lint and Circular Avatar fixes. SDK36, identity, signing, protected notification logic and toolchain unchanged.
- Local static, translation and 17 Java test groups passed; Android build and device checks pending. See `ringer_mode_fix_0.9.31.md`.

# Essentia 0.9.29 — Native Efficiency (beta)

- Event-driven Home invalidation, bounded temporary app icon cache, selective updates and conservative fallbacks.
- Call-log refresh keeps the loaded depth and visible group where possible; bounded headroom for incoming calls.
- Reconcile interrupted trash requests by observing MediaStore only; ambiguous access remains conservative.
- Per-read phone normalization cache; localized time and durations; no new dependencies or permissions.
- Verified Gradle wrapper bootstrap, pinned CI action commits, optional independent signing certificate fingerprint, full-draw timing and extended tests.
- SDK availability hotfix: compile and target SDK 36, ordinary and smoke workflows aligned. AGP 9.5.1 and Gradle 9.6.1 retained. API 37 and separate toolchain candidate deferred until the ordinary build succeeds.
- Local checks passed; Android compile, Lint, emulator and real-device validation still required.

# Essentia 0.9.28 — Native Refinement (beta)

- Real battery charge status and native estimate on API 28+, shown in Quick controls; rear flash preferred with hardware fallback.
- Visual number deduplication within an aggregated contact; native E.164 matching with conservative SIM/network country policy and WhatsApp integration.
- Call log keyset pagination (50 entries + lookahead), daily headers, consecutive groups, original callback numbers and individual details.
- Notification title/text fallbacks only. Native launcher events with exclusive broadcast fallback; TouchGuard feedback without new system overlays.
- 373 translatable entries; 24 locale tags; no new permissions, runtime libraries or toolchain changes.
- Local JVM and static checks passed; Android build, Lint, emulator and device testing remain required.

# Essentia 0.9.27 — Modern Android (candidate)

- Separate migration to AGP 9.5.1, Gradle 9.6.1 and compile SDK 37; Java 17 and min SDK 26 remain.
- Default target remains 36 until compatibility tests pass. The manual smoke workflow can test target 37.
- Java-only, no new app dependencies. Keep existing wrapper bootstrap until it can be regenerated against the verified distribution.
- External ADB performance snapshot script; no device telemetry or system-stat resets.
- New Lint and Android compatibility results not yet available.

# Essentia 0.9.26 — Deep Streamlining (beta)

- Remove legacy saved voice requests and obsolete startup migrations. System assistant and native shortcuts remain independent.
- Trash disable is non-destructive; existing tracked media remain restorable while Android retains them. Confirmed journal changes use one checked commit.
- Direct Home reorder buttons; common shortcut removal; unavailable application labels and hardware guards.
- Backup includes trash preference, excludes journal, validates cross-references and ignores retired voice request fields.
- On-demand optimized release smoke test uses a disposable key. Normal CI unchanged.
- 369 translatable entries; 24 locales retained.
- Toolchain unchanged; Android build and device validation pending.

# Essentia 0.9.25 — Lint & Resource Streamlining (beta)

- Based on the successful 0.9.24 Lint Final build (0 errors, 112 warnings). Remove 78 unused string keys across all locales and one unused drawable after reference checks. Consolidate the page description into one formatted string. 378 translatable entries, down from 457; 24 locale tags retained.
- Replace static strong HoldPress ownership with weak ownership; preserve hold timing, cancellation and native click/item-click dispatch. Protect Android 11 trash queries at the method boundary. Preserve synchronous trash journal persistence.
- Complete missed-call plural quantities and use native quantity resources for additional contact suggestions. Localize numeric display and page formatting. Use an explicit BCP 47 Indonesian resource qualifier; keep the existing `id` locale tag.
- Add Android 13+ monochrome adaptive icon using the existing mark; retain the full-color icon on all supported versions. Move the API 26 base icon to unqualified anydpi. Use a standard Context constructor for programmatic tiles.
- No new features, permissions or runtime dependencies. Version code 35; application ID, SDK, signing and optimized CI unchanged.
- Static and pure Java checks performed locally; Android build, Lint, rendering, real-device testing and new APK measurements pending. See [lint_audit_0.9.25.md](lint_audit_0.9.25.md).

---

# Essentia 0.9.24 — Startup & CI Streamlining (beta)

- Fix cold-start crash: initialize decor before edge-to-edge configuration and use the View's nullable insets controller after setting content; retry on window focus. Keep API 26–29 fallback.
- Adopt independent namespace and application ID `it.essentia.launcher`; separate installation from prior betas. Preserve signing process and Apache attribution. Existing JSON backups can be imported, but system permissions and shortcut grants need reconfiguration.
- One release Gradle invocation with daemon, runtime dependency verification/report, full release Lint and optimized assembly. Keep vital Lint, static checks, permission checks, signature verification, R8 and resource shrinking. Debug APK remains in manual emulator workflow. Signed APK uploaded once; unsigned artifact available when no signing keys are configured.
- Version code 34; Java 17, min SDK 26, target/compile SDK 36 unchanged. No new runtime libraries or permissions.

Local validation only; Android build, Lint, emulator and signed device test still required. CI speedup has not been measured. Full Lint is now a blocking check; resolve any newly exposed findings rather than disabling it.

---

# Essentia 0.9.23 — Less is More (beta)

- Remove the optional Latin IME, service declaration, keyboard settings, dedicated icon and strings. Use the Android input method; dialer and text searches remain.
- Combine import/export into Backup and restore. Keep the existing SAF flow, JSON format/version and confirmations; ignore retired keyboard flags in older backups.
- Remove the preventive Permissions screen and access buttons; request contacts/call history, notifications, brightness and native shortcut host role in the relevant user action. Keep contextual recovery and Android special-access UI. No permission grants are automatic; all 15 manifest permissions remain.
- Automatic background for custom apps, native shortcuts and web links, using offline 32×32 icon sampling with a deterministic sRGB heuristic and text contrast ≥7:1 for the custom-color path. Store the result; offer eight manual colors and Automatic reset. Native shortcut without icon uses the source app icon; websites use a local fallback. Classic/high-contrast themes prevail. Include colors in settings backup.
- Version code 33. Java 17, min SDK 26, compile/target 36 and existing toolchain retained. No new runtime libraries, services or permissions.

15 pure Java test groups, source syntax, resource/translation checks and package integrity verified locally. Android compilation, Lint execution, emulator smoke and actual device behavior remain unverified.

---

# Essentia 0.9.22 — KISS & Native Modernization (beta)

- Native cancellation signals for screen-scoped reads and selected contacts, call-log and media queries; discard stale results, preserve queued confirmed writes on Activity destruction. Contact edits also update linked local favorites independently of the view callback.
- Release disposable photo and thumbnail caches on UI-hidden/background trim events; retain old Android low-memory handling. Prevent stale thumbnail insertion after invalidation.
- Reuse the basic Home on resume when configuration and preferences are unchanged and there are no custom apps, quick favorites or dynamic colors. Rebuild where freshness is more important. Register content observers only when the necessary read access exists.
- Native WindowInsetsController on API 30+, legacy fallback retained. Android system app-language selection on API 33+, all 24 resource locale tags declared (including regional variants); phone-number region fallback follows system locale, not app language.
- Restore additional safe settings/controls, More page and gallery grid/filter/sort state on Activity recreation. No automatic replay of edits or destructive operations.
- Repair invalid known scalar preferences individually on startup; keep existing JSON settings format and improve import validation (UTF-8, document boundary and exact schema version). Existing migration flags retained.
- Gradle Wrapper in CI, full lint report and release vital lint enabled, resolved runtime classpath and merged APK permission checks; optional API 37 smoke run. Debug-only StrictMode log diagnostics.
- Version code 32. Java 17, min SDK 26, compile/target 36, AGP 8.13.0 / Gradle 8.13 retained for an isolated later toolchain migration. No new runtime libraries, permission or service. Application ID and signing block unchanged; existing notification logic and assistant unchanged.

Local logic/static checks passed. No Android APK compilation, Lint execution, emulator run, signed-upgrade validation or performance measurement has been completed here. See `modernization_audit_0.9.22.md`.

---

# Essentia 0.9.21 — Pareto Deep Refinement (beta)

- Scope read-only background work to the active screen; skip queued obsolete reads and ignore stale results/errors. Contact search, recent calls and missed-call queries use latest-only tickets. Confirmed write jobs are not removed when navigating between screens.
- Share app enumeration between All apps and the custom app picker. Reuse configured shortcuts within each picker refresh; handle missing labels and invalid activity records.
- Do not subscribe to cellular status or check voice SIM changes when the Home signal indicator is disabled. Release torch monitoring when leaving Quick controls; ignore disconnected callbacks. Guard absent audio service and failed external activity launches.
- Keep invalidated contact photo cache entries from being inserted by an older decode. Remove an unused private favorite-row renderer.
- Repair obsolete assistant diagnostic references in the emulator smoke test and current test plan. Smoke now exercises read-only notification diagnostics without granting permission or copying to the clipboard. Correct README catalog counts to 473.
- No feature, setting, preference key, translation, manifest permission, application ID, signing workflow or runtime dependency changed. Version code 31.

Local pure-Java tests and source checks passed; Android compilation, real-device verification and actual performance measurements are pending. See `pareto_audit_0.9.21.md`. The user’s real-use testing continues; this is not a feature freeze.

---

# Essentia 0.9.20 — Real-use refinement (beta)

- Removed the entire temporary assistant diagnostic interface, experiment code, report and launch tracing. Normal system-assistant intent resolution and fallback order are retained; the user reports the Home assistant now works.
- Added temporary, read-only notification diagnostics in Advanced settings: permission and connection, raw/filtered/seen/unread/missed/clearable totals and per-package counts; explicit refresh and copy. No message content, persistence or new permissions. Existing notification filtering, counters and dismissal logic are unchanged.
- Tap sound mode to cycle ring → vibrate → silent → ring, using the actual Android mode and respecting DND restrictions.
- Distinct More functions icon (three tiles and plus), with native tint and existing text/badge semantics.
- Locale-aware app alphabet index, sharing the native contact picker; search, app icons and scroll restoration retained. Unavailable sections are disabled.
- Streamlining: shared alphabet UI, removal of obsolete assistant diagnostics and translations. No runtime libraries; application ID, manifest, signing workflow, attribution and license retained. Version code 30.
- Updated bilingual README, privacy notice, translations, tests and release checklist.

Real-device testing is ongoing. No feature freeze or stable release is implied. Local static and pure Java tests are not Android compilation or device tests. Signed APK name when built by CI: `Essentia-0.9.20.apk`.
