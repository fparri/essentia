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

Local logic/static checks passed. No Android APK compilation, Lint execution, emulator run, signed-upgrade validation or performance measurement has been completed here. See `MODERNIZATION_AUDIT_0.9.22.md`.

---

# Essentia 0.9.21 — Pareto Deep Refinement (beta)

- Scope read-only background work to the active screen; skip queued obsolete reads and ignore stale results/errors. Contact search, recent calls and missed-call queries use latest-only tickets. Confirmed write jobs are not removed when navigating between screens.
- Share app enumeration between All apps and the custom app picker. Reuse configured shortcuts within each picker refresh; handle missing labels and invalid activity records.
- Do not subscribe to cellular status or check voice SIM changes when the Home signal indicator is disabled. Release torch monitoring when leaving Quick controls; ignore disconnected callbacks. Guard absent audio service and failed external activity launches.
- Keep invalidated contact photo cache entries from being inserted by an older decode. Remove an unused private favorite-row renderer.
- Repair obsolete assistant diagnostic references in the emulator smoke test and current test plan. Smoke now exercises read-only notification diagnostics without granting permission or copying to the clipboard. Correct README catalog counts to 473.
- No feature, setting, preference key, translation, manifest permission, application ID, signing workflow or runtime dependency changed. Version code 31.

Local pure-Java tests and source checks passed; Android compilation, real-device verification and actual performance measurements are pending. See `PARETO_AUDIT_0.9.21.md`. The user’s real-use testing continues; this is not a feature freeze.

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
