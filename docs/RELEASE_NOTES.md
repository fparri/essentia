# Essentia 0.9.19 — Compatibility & Pareto (beta)

- System assistant: try package-scoped VOICE_ASSIST (experimental), VOICE_COMMAND and ASSIST without requiring package-visibility queries to find a handler. Optional standalone Google Assistant launch only when the detected assistant is in the classic Google family. No internal provider selection or query injection.
- Temporary diagnostic page inside Advanced settings, using the same application privileges as the Home microphone; individual raw and package-scoped tests, explicit Google/OpaActivity experiments, manual listening/chooser observations and copyable local report. OpaActivity is not used by the normal Home route.
- Safety: cancel pending holds on reused or refreshed list rows; preserve destructive-action confirmations and existing preferences.
- Pareto: hide the redundant tile-confirmation option while hold protection is active; use an illustrated gallery empty state; disable selection when there are no media items.
- Streamlining: release detached gallery views, trim caches when Android reports memory pressure, allow idle worker threads to expire, cache icon lookup, remove obsolete network-state permission and eight legacy translation keys; retain compatibility with legacy backups.
- Actual version shown in About; updated bilingual documentation and release links.
- Signed APK (when built by CI): `Essentia-0.9.19.apk`. Existing application ID, signing and release workflow retained.

Local checks are source policy, XML/catalog validation, Java parsing and framework-independent tests. Actual Android compilation, emulator checks, assistant listening, UI, upgrade and battery measurements remain pending. This is a pre-release, not a stable release.
