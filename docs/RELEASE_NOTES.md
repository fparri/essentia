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
