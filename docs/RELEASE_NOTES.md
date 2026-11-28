# Essentia 0.9.16 — Fluid Navigation (beta)

- Continuous recycled gallery rows with adaptive cached thumbnails; selection updates locally without rebuilding the screen.
- Compact single gallery toolbar, contextual selection controls and one-row navigation throughout lists, paged functions and media viewers. Optional navigation labels.
- Explicit external assistant choice and native shortcut linking for weather and saved requests. Direct ASSIST query handling and spoken response remain provider-dependent. No integrated weather service or assistant added.
- Android build and device testing pending.

---

# Essentia 0.9.15 — Dial & Gallery (beta)

- Independently centered tile icons, normalized native vector margins and a reserved two-line label band.
- Full available-height dial pad with scroll fallback for small displays or large fonts. Local prefix suggestions after three digits; two visible matches, overflow list, exact/favorite/frequency/name ranking, explicit completion, optional toggle.
- Direct photo/video thumbnails, date sections, album filter, optional selection and sorting, larger viewer, first-access permissions.
- Optional Android 11+ gallery trash; disable only after authorized deletion of identified, tracked trashed items. Existing system trash without provenance is not purged. No new app permissions or dependencies.
- 25 new JVM assertions; Android build and device testing pending.

---

# Essentia 0.9.14 — Icon Labels (beta)

- Optional app names on Home and More functions; larger, cell-bounded icons when hidden. Contact names and custom request and website labels remain visible.
- Accessible names, badge updates, compact fallback picker, Home preview and settings transfer retain the preference.
- No new permissions or dependencies; Android compilation and device validation pending.

---

# Essentia 0.9.13 — Senior First (beta)

- Single protected gesture, full-button progress, bounded movement tolerance, lifecycle cancellation and deduplicated haptic feedback.
- Refined native vector gradients, independently selectable classic icon style, consistent internal navigation, numeric badges and cropped favorite portraits.
- Optional favorites-first Home, order preview, charging symbol and low-battery warning, compact layout adjustments and preserved dial number on recreation.
- Permission status indicators and illustrated errors; manual JSON settings export/import with explicit privacy and replacement confirmations.
- No new permissions or application dependencies. Android 8+ and same application ID and signing procedure.
- 470 translated entries per full catalog. Java logic and source/resource checks are not a substitute for Android build and real-device testing.

---

# Essentia 0.9.10 — International Beta (complete text catalogs)

- Completed 450 translatable resource keys in all 20 base languages, plus Traditional Chinese (21 full catalogs including English).
- Kept selected Latin American and US Spanish, and European Portuguese regional overrides; they inherit the corresponding base catalog.
- Added count-aware missed-call plural forms and strict catalog checks in CI.
- Updated the English and Italian end-user README and translation contribution instructions.
- No new app dependencies or permissions; same application ID, Apache-2.0 and upstream attribution.

Translation completeness refers to the extracted text resources. Native-speaker review, Android compilation and device checks (including RTL, font scaling and voice commands) remain required. The Latin keyboard is optional and not a full IME for all scripts.

---

# Essentia 0.9.9 — International beta

- New name and simple original launcher mark; application ID unchanged for upgrade continuity.
- Native localization resources with English fallback; complete extracted Italian/English catalog and partial translations for 18 additional languages. Traditional Chinese and selected regional overrides included.
- Android ICU contact sections, local date formats, local voice recognition tags, localized feature command labels and RTL-aware margins.
- Safer emergency dialer delegation; 112 prefilled only for a verified Italian network and positive Android emergency-number check.
- End-user README in English and Italian, privacy page and bundled Apache-2.0 license and NOTICE.
- Translation coverage checking and existing Java logic tests. No new external app libraries or permissions.

Not a stable release: Android compilation, visual RTL/locale checks, complete translation and real-device collation/voice checks remain outstanding.
