# Essentia 0.9.25 — Lint & Resource Streamlining

## Evidence and scope

Baseline: Essentia-0.9.24-Lint-Final-GitHub.zip and the supplied Essentia-build-reports.zip (`reports/lint-results-release.xml`, APK and dependency reports). 0 errors, 112 warnings; signed APK 689,672 bytes, one DEX, no native libraries, zero runtime dependencies. The user confirmed the app starts. These figures describe 0.9.24, not 0.9.25.

## Disposition of every warning category

| Lint ID | Count in 0.9.24 | Disposition in 0.9.25 |
|---|---:|---|
| UnusedResources | 79 | Remove all 78 string keys and one drawable after searching source, XML, scripts and docs. No getIdentifier calls found. Retired voice command translation guidance removed. |
| StaticFieldLeak | 1 | WeakReference for gesture owner; retain lifecycle cancellation and View listener ownership. |
| InlinedApi | 4 | API 30 checks at trash query method boundaries, with native TargetApi annotations. |
| MissingQuantity | 4 | Add many to missed-call plurals in es/fr/it/pt. |
| PluralsCandidate | 1 | Convert dial_more to native plurals in all catalogs, including relevant regional overrides. |
| UnusedTranslation | 1 | Use explicit BCP 47 values-b+id qualifier rather than legacy values-in. Keep the existing id locale tag. Check Android resource resolution and Lint in next build. |
| SetTextI18n | 5 | Use native format arguments, localized percent formatting and page description. |
| MonochromeLauncherIcon | 1 | Add API 33+ icon variant using same logo silhouette. Older Android retains full-color adaptive icon. Actual Lint handling of versioned icon and rendered result require CI/device testing. |
| ObsoleteSdkInt | 1 | Move base adaptive icon from mipmap-anydpi-v26 to mipmap-anydpi. |
| ViewConstructor | 1 | Standard Context constructor for programmatic TileButton. No XML layout added. |
| ClickableViewAccessibility | 5 | Keep touch logic: timed control dispatches performClick; native dialog list dispatches performItemClick after hold; two other references explicitly remove listeners from non-interactive buttons. No broad suppression or accessibility audit. |
| ApplySharedPref | 2 | Keep commit for the confirmed trash journal and pending-operation removal; asynchronous persistence could alter recovery behavior. Existing commit return handling not redesigned. |
| ExifInterface | 3 | Keep native implementation (NO LIBS). |
| UnusedAttribute | 2 | Keep Android 13+ locale and Back callback attributes; intentional forward compatibility. |
| UseRequiresApi | 1 | Keep framework TargetApi and guarded usage instead of AndroidX. |
| AndroidGradlePluginVersion | 1 | Defer toolchain migration to separate release. |
| Total | 112 | All categories reviewed; post-change warning count unknown until actual Lint run. |

## Invariants and local verification

- Application ID it.essentia.launcher, min SDK 26, target/compile SDK 36, Java 17, AGP 8.13.0, Gradle 8.13, manifest and signing workflows unchanged. No new runtime libraries, permissions or services. Version 0.9.25 / 35.
- 378 translatable entries (previously 457); 24 locale tags; effective catalog coverage 100% including regional inheritance. Translation grammar and rendering require native review and real-device validation.
- 15 pure Java test groups, source syntax parsing (47 Java application files), XML/resource checks and static project guards passed locally. No SDK or Android Lint execution available locally. No APK size, memory, or CI speed improvement claimed.
- Focus next device test on long-press lifecycle, gallery trash on API 30+, battery/ratio labels and Indonesian locale. The app ID and backup schema have not changed.

## References

- https://developer.android.com/guide/topics/resources/app-languages
- https://developer.android.com/topic/architecture/views/resources/providing-resources-views
- https://developer.android.com/develop/ui/compose/system/icon_design_adaptive
