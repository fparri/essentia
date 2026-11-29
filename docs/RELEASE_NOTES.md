# Essentia 0.9.17 — Refinement (beta)

- System voice assistant (`ACTION_VOICE_COMMAND`), no weather tile, provider selector or internal speech recognizer.
- Searchable native Android shortcuts, pin requests, test and customization; migrate existing mapped requests.
- Centered icon-only controls, distinct settings and gallery options icons, consistent spacing, compact media actions.
- Gallery thumbnail cancellation and generation-aware cache on Android 11+, video duration, legacy EXIF correction and optional double-tap zoom when touch protection is off.
- Event-driven Home indicators and missed calls, less notification-state persistence, no extra background services.
- Grouped settings, existing hold protection and haptic confirmation retained.
- Signed APK is automatically named `Essentia-0.9.17.apk` by GitHub Actions.

Source-level checks only in this environment. Android build and device testing are required. Shortcut support depends on the default launcher role and publisher apps; the voice command handler depends on Android configuration. See TEST_PLAN.md for verification and energy measurement.
