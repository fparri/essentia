# Essentia 0.9.27 — Modern Android (candidate)

Base: 0.9.26 Deep Streamlining. Java application sources, manifest, native UI and resources are unchanged from 0.9.26. Keep this release separate from application changes. Do not promote until 0.9.26 is built and tested.

## Toolchain decision

AGP 9.5.1 (stable patch documented in the AGP 9.5 release notes), Gradle 9.6.1 (patch of the documented compatible 9.6.0 baseline), JDK/Java 17, compile SDK 37, Build Tools 36.0.0 (documented AGP default), min SDK 26. The Gradle 9.6.1 binary distribution is pinned to official SHA-256 `9c0f7faeeb306cb14e4279a3e084ca6b596894089a0638e68a07c945a32c9e14`. Gradle 9.6.1 is intentionally selected for documented branch compatibility, not asserted to be the newest Gradle release globally. No preview tooling. Disable built-in Kotlin for this Java-only application. The original verified 8.13 wrapper JAR/scripts remain as bootstrap because network access is unavailable; after successful networked build regenerate the wrapper using the pinned distribution, preserve its checksum, and validate the new wrapper JAR. AGP build-time dependencies are distinct from APK runtime dependencies. CI still fails if runtime classpath resolves any library.

## Target SDK gating

Normal CI compiles with API 37 but targets API 36. The separate manual emulator workflow has `target37` (default false). When true, `-PessentiaTarget37=true` builds a **test-only** release targeting 37, signs it with a temporary key and runs smoke tests. Ordinary CI never sets this property. Test both target modes on API 37, as well as API 26, 30 and 36, before changing the default in `app/build.gradle` to 37. Do not tag or publish a target-37 build before compatibility checks pass. The candidate itself has versionName 0.9.27/versionCode 37; a subsequent public build should use a fresh versionCode if published.

Android 17 test focus: audio adjustments only from foreground user actions; provider permission denials and changes in ContactsProvider; sensitive notifications; native launcher shortcut launch and role handling; large screen resizing, process recreation and memory/cache pressure; MediaStore and locale handling. Some changes apply even at target 36. No attempt to circumvent platform restrictions. No claim that all Android 17 behaviors have been adapted or tested.

## Performance script

With Android platform-tools on PATH and USB debugging enabled, run from the project directory (Windows CMD or other shell):

```
python scripts/measure_performance.py
python scripts/measure_performance.py --cold-starts 3
```

Optional `--serial SERIAL` selects a device; default output `performance-reports/<UTC timestamp>/`. Read-only package-scoped meminfo, gfxinfo and battery statistics are captured before optional force-stop/start loops. Cold-start measurement is explicitly opt-in and temporarily interrupts the launcher; use a test phone. No reset of battery statistics, logs or app data, no telemetry or network. Review output locally before sharing; battery estimates depend on workload, duration, charging, device and OS. Compare under equal conditions. ADB outputs and start timings are not validated on a real device in this environment.

## Lint and verification

Latest available actual report is 0.9.24 (0 errors, 112 warnings). The 0.9.25 audit addressed unused resources, API guards, weak ownership, localization and other improvements. This migration removes further orphan resources through 0.9.26 and consolidates the intentional journal commits. From the old report, native ExifInterface, native TargetApi, newer-platform Manifest attributes, touch/hold handling (specific accessibility audit excluded), and deliberate persistence commits remain justified; do not suppress them globally or introduce AndroidX. Toolchain warning is addressed by the upgrade configuration, not verified by a new Lint run. A fresh build report is necessary to classify remaining/new warnings and errors. Android Lint remains blocking.

Static policy and translation checks, Java syntax and pure Java tests passed on the unchanged application sources. YAML and Python syntax checked. Android SDK and Gradle distribution unavailable locally (network DNS failure); no successful build, Android Lint, R8, emulator run, runtime dependency resolution, APK size or benchmark claimed. Treat this as a separate candidate for testing, not as the next installed version until validated.

## Official sources

- https://developer.android.com/build/releases/agp-9-5-0-release-notes
- https://gradle.org/release-checksums/
- https://developer.android.com/build/migrate-to-built-in-kotlin
- https://developer.android.com/about/versions/17/behavior-changes-all
- https://developer.android.com/about/versions/17/behavior-changes-17
- https://docs.gradle.org/current/userguide/gradle_wrapper.html
