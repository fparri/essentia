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
