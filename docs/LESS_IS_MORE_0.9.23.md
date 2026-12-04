# Essentia 0.9.23 — Less is More

## Scope

Based on the full 0.9.22 source archive. No new runtime dependency, permission or service. Java 17, minSdk 26, target/compileSdk 36, application ID, signing workflow, license and attribution preserved. No toolchain migration in this release. Existing assistant, notification rules and listener implementation are unchanged; notification screen access handling alone changed.

## Simplification

- Remove `ItalianKeyboardService.java`, `res/xml/input_method.xml`, `res/drawable/ic_keyboard.xml` and IME declaration. Normal Android text input and the internal phone keypad remain. Two obsolete keyboard preference flags are dropped from live settings and skipped on import of older version-1 JSON. No changes to the backup document version or file picker.
- Eight main settings entries instead of eleven. Backup and restore is a native dialog reusing the two existing operations and confirmations.
- No separate permissions screen. Contacts/call history/duplicate contact queries request access on deliberate entry; passive restoration/resume does not initiate a request. Notifications use the Android special access screen on deliberate entry if not granted. Brightness requests special access only on a deliberate change (slider release or +/- or automatic setting), at most once per controls visit; local brightness remains available on denial. Signal access is requested on tapping the indicator or explicitly enabling it, not at launch. Native shortcut role uses Android's role/settings flow on entry. Denied/revoked access remains subject to Android rules and contextual recovery. Manifest permissions unchanged; existing gallery, torch, contact editing and calling flows retained.

## Automatic icon color

A 32×32 ARGB bitmap of the original local icon is sampled when adding a custom app/shortcut (or when an older custom tile lacks a stored color). Ignore low-alpha pixels and select a significant saturated RGB bucket; use a neutral base if the icon is monochromatic. Compare darker/lighter variants of the selected hue and neutral candidates, prioritizing readable text and scoring the fraction of significant pixels with contrast ≥3:1. Select the black/white text color with higher contrast; candidates and the manual palette require at least 7:1 text contrast (sRGB relative luminance). Icon contrast is a heuristic, not a guarantee of readability for every multi-color or translucent icon. Web links and missing icons use a fixed fallback, with source-app icon fallback for native shortcuts. No downloads. Eight manual swatches, Automatic reset, persisted auto and manual choices, compatible with version-1 JSON backup. Legacy manual native-shortcut palettes keep their hue with adjusted brightness; classic/high-contrast styles take precedence. Existing app icons and text labels are not recolored. Legacy named assistant requests retain their existing style, not part of the app/native shortcut/website picker.

## Verification

- All 15 pure Java test groups pass, including deterministic color selection, opaque black/white and colored icons, transparency fallback, palette contrast, invalid color rejection, and 100 pseudorandom sampled icons.
- Java compiler parser accepts all 47 application source files. This is syntax validation, not Android type checking or APK compilation.
- Static XML/manifest/resource checks and NO LIBS checks pass. The 15 uses-permission declarations are unchanged. Service IME absent. 457 translatable entries, complete effective coverage across all 24 declared locale tags; translations not independently reviewed by native speakers.
- Android build, Lint, emulator tests, real permission flows, icon rendering/contrast, signed upgrade, and backup round-trip still require Android SDK/device testing. Android SDK unavailable in the current environment. No quantified performance or APK-size claim.
