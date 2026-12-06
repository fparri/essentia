# Essentia 0.9.28 — Native Refinement

## Base and scope

Base: `Essentia-0.9.27-ModernAndroid-Candidate-GitHub.zip`. Functional refinements inspired by the uploaded BaldPhone Neo 15.1.2 snapshot. This is a separate Java/native implementation; no Kotlin code or dependencies from upstream were copied. Existing Apache 2.0 LICENSE and NOTICE are preserved byte-for-byte, including BaldPhone/BaldPhone Neo attribution. No new permission, hidden-API reflection, system overlay, service, network connection or background telemetry.

Version 0.9.28 (code 38), `it.essentia.launcher`, min SDK 26, Java 17, compile SDK 37, default target 36, opt-in target 37 smoke test. AGP 9.5.1 and Gradle 9.6.1 unchanged. The preceding 0.9.27 toolchain migration is still a candidate until Android CI and device tests succeed. No changes to signing, ordinary CI or manual smoke workflow.

## Nine interventions

| Intervention | Implementation | Compatibility / limits |
|---|---|---|
| Battery | Read BatteryManager.EXTRA_STATUS rather than assuming that a connected charger means charging. Show charge-full / connected-not-charging / low state and native approximate time to full in Quick controls; update while visible. Home retains percentage, low indicator and actual charging bolt. | Estimate only API 28+, only if charging and the system returns a positive value. No timer or estimation algorithm; unknown ETA omitted. |
| Torch | Prefer rear-facing camera with FLASH_INFO_AVAILABLE; fall back to first flash-capable camera. Retain callback and permission handling. | Camera selection and availability still depend on the OEM. |
| Contact display dedup | Deduplicate only within the same aggregate contact ID; retain a representative row, preferring a row with an available photo. Existing raw-contact editing and explicit duplicate-linking paths stay intact. | Different contacts sharing a number are never collapsed. No contact rows deleted or modified by this operation. |
| E.164 | Use native PhoneNumberUtils.formatNumberToE164 behind conservative PhoneIdentity policy. Use default SIM/network country codes; refuse national conversion if they disagree or both unavailable. Use normalized keys in favorites, contact history, photo matching, displayed duplicate numbers, suggestions and WhatsApp. | Original stored numbers and call/SMS actions remain unchanged; nonstandard numbers and extensions are not converted. National conversion is conditional on device metadata and Android numbering-plan support. Formatting-only dial display may still use the existing system-locale fallback. No added location/phone permission. Multiple SIMs and roaming remain device tests. |
| Call-log pagination | 50 rows + one lookahead. Use native LIMIT_PARAM_KEY for the general/missed log; keyset boundary is (DATE, _ID), both descending, with parameterized selection. Explicit “Load older calls” appends older results. | Contact-specific history may scan more raw rows to find 50 canonical matches; it stops after 51 matching rows. Loaded rows remain in memory only. Data changes refresh the first page; older entries remain accessible by loading again. |
| Call grouping | Group adjacent matching callable numbers, same call type, same phone account/SIM component and ID, same local calendar day. Date headers localized, count displayed; grouped row opens the individual dates, times and original phone numbers, with explicit call labels. | Restricted/unknown numbers not merged. Groups may extend as older pages are loaded; counts describe loaded calls. A group never crosses a calendar day. |
| Notifications | Existing title/text first; fallback to expanded/conversation title, expanded text, latest available message (API 30+), inbox lines and subtext. Defensive handling of missing/malformed extras. | No attempt to retrieve data withheld by Android. No changes to NotificationRules, NoticeService, badge counters, missed-call classification, sorting, seen state or cancel behavior. No new content persistence. |
| LauncherApps.Callback | Register native callback while visible when shortcut-host permission is available; preserve the previous package BroadcastReceiver as exclusive fallback when role unavailable or callback registration fails. Handle changes, suspension, availability and shortcuts in the current Android user profile. | No simultaneous permanent monitors. Cleanup on stop. Home and app list use existing refresh paths; in-progress searches are not interrupted. No new work-profile UI. |
| TouchGuard | Preserve existing proximity/tap threshold and Home-only behavior; cancel pending hold when protection activates, show longer native Toast, cancel stale feedback on recovery/stop, optionally use native rejection haptic (API 30+) respecting Essentia and system settings. | No overlay or new sensor permissions. No change to emergency/system surfaces. |

## Verification performed locally

- 16 Java logic test groups passed, including 21 checks in NativeRefinementTest for country policy, conservative normalization with an injected formatter, nonstandard numbers, Unicode digits, day boundaries, DST, account/type/number distinctions and restricted numbers. The injected formatter is a test double, not the Android framework implementation.
- JDK compiler frontend parsed all 48 app Java source files (syntax only; no Android symbol resolution).
- Existing source policy checks passed, with new guards for API 28 battery estimate, API 30 messaging parser, rear flash, page limit, sort order, callback lifecycle, and TouchGuard.
- XML and format-argument checks passed: 373 translatable entries, 24 locale tags (regional inheritance retained). New translations have not been independently reviewed.
- SQLite keyset simulation: 201 synthetic rows and 67 missed rows, repeated timestamps, no duplicate or skipped IDs. This validates the query ordering logic, not the behavior of Android/OEM call-log providers.
- Manifest, NotificationRules, NoticeService, TileBadge, ShortcutModule, LICENSE, NOTICE, both workflows, Gradle wrapper configuration, and root toolchain configuration byte-identical to base.

## Remaining verification / release gate

No Android SDK, adb, emulator or local Gradle installation is available in this environment. No APK, Android Lint/R8 run, native Android API execution, signature check on a built APK, or device performance measurement was performed. The source and test results must not be interpreted as an Android build certification. Actual resolved dependency count, APK size and warnings require fresh CI reports.

Suggested device regression sequence: compile on GitHub (strict lint, existing release signing), install using same certificate, verify charging/full/paused on charger and battery estimate omission, rear flashlight and camera busy handling, contact duplicates with different IDs and SIM/account data, local/international WhatsApp number, roaming or country unavailable, 51+ calls including same timestamp, midnight, missed filter, group detail/callback, reload after new call, notification badges and dismissal, install/uninstall/update/suspend app, role unavailable, TouchGuard release after uncovering. Repeat on POCO F6 and A32 as available; run the existing release smoke workflow separately. Target SDK 37 remains opt-in until validated. Keep Play Protect enabled; no security-control circumvention was introduced.

## Android reference APIs checked

- https://developer.android.com/reference/android/os/BatteryManager
- https://developer.android.com/reference/android/telephony/PhoneNumberUtils
- https://developer.android.com/reference/android/provider/CallLog.Calls
- https://developer.android.com/reference/android/app/Notification.MessagingStyle.Message (bundle-array parser added API 30)
- https://developer.android.com/reference/android/content/pm/LauncherApps.Callback
