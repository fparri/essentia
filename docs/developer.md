# Developer notes — Essentia 0.9.37 — Native Refinement

The Java namespace and Android application ID are now `it.essentia.launcher`. This deliberately creates a separate installation from pre-0.9.24 betas. Preserve the signing key and new ID for future updates. Export/import settings for migration; Android permissions, default Home role and shortcut grants do not migrate. Java 17, compile SDK 36, target SDK 36, minimum SDK 26. No application dependencies. The public README is written for end users.

## Building

Run `bash scripts/test_logic.sh`, `python3 scripts/verify_project.py`, `python3 scripts/verify_build_integrity.py`, and `python3 scripts/check_translations.py --strict`. Build with Gradle 9.6.1 and Android SDK 36/Build Tools 36.0.0 (`bash ./gradlew --daemon --stacktrace :app:verifyNoRuntimeLibraries :app:lintRelease :app:assembleRelease`). Existing GitHub workflows build and optionally sign the release. Use [signing.md](signing.md) for the signing procedure and [test_plan.md](test_plan.md) for device testing. The 0.9.37 archive has not been compiled against the Android SDK in the authoring environment. Static policy and 20 pure Java groups were verified; see the release report.

The workflow also runs `:app:verifyNoRuntimeLibraries`, `:app:lintRelease` and release assembly with vital lint enabled, in one Gradle invocation; the manual smoke workflow uses an R8-optimized APK with an ephemeral test key. Full lint failures now block the ordinary build. The merged APK permission list is checked against the manifest. The 0.9.27 migration uses AGP 9.5.1 and Gradle 9.6.1. The 0.9.29 wrapper JAR and distribution checksums are pinned. API 37 build and target testing are suspended until the SDK and emulator image are available and verified on CI.

## Licensing

Apache-2.0 remains the project license, including new contributions. Original copyright notices and NOTICE are retained. The license permits commercial use, changes and redistribution subject to its terms and includes a patent grant. It does not impose a copyleft requirement. Do not remove upstream attribution or claim ownership of third-party trademarks. The LICENSE and NOTICE files are also bundled in APK assets. Gradle tooling retains its own license. No proprietary BIG app assets or code are included.

## Internationalization

Use native Android `R.string` and `R.plurals` resources. English fallback in `values/`, Italian in `values-it/`. All 20 base languages and Traditional Chinese have the complete extracted catalog. Regional overrides inherit base-language resources. Missing future keys fall back to English. Native-speaker review and Android rendering checks remain outstanding. See [translations.md](translations.md). The new Android ICU contact index and right-to-left layout need real-device verification. No Essentia IME is registered; text entry is handled by the installed Android input method. The system dialer remains responsible for calls and emergencies; only a confirmed Italian network and Android emergency-number check allow prefilling 112, otherwise the dialer opens empty.

The previous technical README and changelog are retained as [development_history.md](development_history.md), not current user instructions.

Senior First: HoldPress owns one timed gesture, cancels on lifecycle transitions, and uses a larger visual fill. SettingsTransfer uses Android SAF and a bounded, typed JSON allowlist. TileBadge and PortraitDrawable preserve icon dimensions. The layout preview shows order, not a pixel-exact Home.
