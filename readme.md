# Essentia


The Colorful UI uses original illustrated vector icons, stable function colors, a navy default theme, large controls and shorter labels. Light, system and high-contrast themes remain available. The microphone requests the Android system voice assistant, subject to device support.

**Your smartphone, simply.**

[Italiano](readme.it.md) · [Privacy](privacy.md) · [License](LICENSE) · [Latest stable release](https://github.com/fparri/essentia/releases/latest) · [All releases and betas](https://github.com/fparri/essentia/releases)

Essentia is a free, open-source home screen for Android. It is designed for anyone who wants a clearer, calmer phone, especially older adults and people who find conventional smartphone interfaces difficult. You remain in control of your phone and your data.

## Everything you need, within reach

- **A simple home screen:** large buttons with clear labels, no vertical scrolling, and easy access to additional functions. Choose the buttons you want to see first.
- **Stay connected:** make calls, find contacts by tapping a letter in the contact list, keep favorites close, and open WhatsApp and text messages.
- **Never miss the important things:** find missed calls and notifications; see battery level, ringtone mode and available network information.
- **Enjoy your photos:** take pictures with your phone camera, browse photos and videos, share them, and manage albums and trash where Android allows it.
- **Everyday tools:** system voice assistant, flashlight, clock, maps and quick controls for brightness and sound.
- **Make it yours:** choose light, dark or high-contrast colors, larger text, shortcuts and optional protection against accidental taps.

The phone, messaging, camera, maps and other external apps remain available through Android. Essentia does not replace the system phone or emergency services.

Choose illustrated or classic icons independently of the theme. Home settings let you prioritize favorite contacts (with photos when available) and preview the tile order. Settings let you export or import a JSON configuration file, including names, phone numbers and shortcut settings, but not photos or call history. It is not encrypted: keep it private. In Home settings, turn off Show app names to enlarge icons on Home and More functions; favorite contact names remain visible.

The dial pad fills available space and suggests matching contacts after three digits; it never completes or calls automatically. Turn suggestions off in Settings → Phone. The gallery opens directly to thumbnails and requests access on first use. On Android 11 and later, you can turn off moving new items to trash in Settings → Photos and videos. Disabling trash never deletes existing items; previously tracked items remain available for restoration while Android retains them.

## Get Essentia

The gallery uses continuous scrolling, recycled rows and display-sized thumbnails. Compact icon controls and a single navigation row leave more room for photos. The microphone requests the Android system voice assistant, without a provider selector in Essentia. Set Essentia as default Home to search and add native shortcuts in Settings → Home buttons → Custom home apps → Shortcuts. Availability depends on installed apps. Test and customize the shortcut name, icon, color and position.

Essentia is intended for Android 8.0 and later. This is **version 1.0.0-rc.1, a private pre-release candidate**, not a certified or final release. An installable APK will be available from the repository's **Releases** section after it has been compiled, signed and tested. This source archive alone is not an APK.

1. Download the signed APK from a release you trust, if available.
2. Open it on your phone and follow Android's installation instructions. Android may ask you to allow installation from that source.
3. Open Essentia and choose **Set as home screen** in Settings if you want to use it as your default home.
4. Allow only the optional access you need, for example contacts or photos. You can change permissions later in Android settings.

You can return to your previous home screen at any time through Android’s default apps settings. From 0.9.24 Essentia has an independent Android ID and installs separately from older betas. Export settings from the old installation and import them in the new one before uninstalling the old app. Keep the same ID and signing key for future updates.

To prevent accidental taps, enable hold-to-activate in Settings → Protection and accessibility. Buttons activate at the selected duration, with optional haptic feedback. This applies to Essentia, not the keyboard or other apps. App shortcuts can be added to Home or More functions.

## Languages

Essentia follows your Android language automatically. On Android 13 and later, you can also choose its language independently in Android’s app-language settings. Its text catalog is available in 20 languages: English, Italian, Spanish, Portuguese, French, German, Chinese (simplified and traditional), Hindi, Arabic, Russian, Indonesian, Japanese, Bengali, Urdu, Turkish, Korean, Vietnamese, Polish, Thai and Ukrainian.

All 383 translatable resource entries are covered per locale, including inherited regional translations. The translations are still in beta and have not been reviewed by native speakers or tested across all Android devices. English is the fallback for unsupported languages. Arabic and Urdu use right-to-left layout support; visual verification is pending. Essentia uses your preferred Android keyboard. Selected regional variants are also included. [Help improve a translation](docs/translations.md).

## Privacy first

No advertising, analytics, tracking or account registration. Essentia has no direct Internet permission. Apps it opens, such as WhatsApp, the browser, maps or the Android voice service, have their own privacy settings and may use the Internet. Optional access is used for the features you choose. See [Privacy](privacy.md).

## Free and open source

Essentia is distributed under the permissive [Apache License 2.0](LICENSE): anyone may use, study, modify and redistribute it, including commercially, subject to the license terms. See [NOTICE](NOTICE) for attribution. Essentia is an independent project inspired by BaldPhone and BaldPhone Neo; it is not their official distribution.

If you find a problem, please report the phone model, Android version, language and the steps to reproduce it in the repository's Issues section. Do not include contact names, phone numbers or other personal information.

[Help translate Essentia](docs/translations.md) · [Project and build information](docs/developer.md)

The Home respects the selected 1–3 columns, including narrow screens where minimum touch targets fit. Label visibility also applies to shortcuts; favorites retain their names. Battery status is green (50–100%), yellow (21–49%) or red (0–20%) in normal themes. The microphone tries VOICE_ASSIST (experimental), VOICE_COMMAND and ASSIST for the Android system assistant. Support depends on the device. It never changes the default assistant. Tap the sound control to cycle through ring, vibrate and silent (vibrate is skipped if unsupported). If Android blocks the change, choose Allow Do Not Disturb access, enable Essentia in system settings, return and tap the control again. An alternative mode may be offered, or you can open sound settings. Essentia does not directly edit Do Not Disturb rules. The app list has a locale-aware A–Z index. Settings → Advanced settings → Notification diagnostics shows a temporary, read-only technical report; copying is optional.

Settings → Backup and restore groups export and import. Permissions are requested when you open or use the relevant function; Android handles approvals. Added apps and native shortcuts receive a coordinated background automatically. Change it in Settings → Home buttons → Custom home apps; Automatic restores the calculated color. The classic and high-contrast styles take precedence.

Call history groups consecutive calls by day and loads older calls on demand. Duplicate numbers are collapsed only in the contact display. Quick controls show actual charging state and estimated time to full when available.

**0.9.32 — Native Consolidation:** shared temporary contact snapshot and lazy rows, cancellable search, explicit video resume, improved thumbnail orientation and in-place audio synchronization. No new permissions or libraries. Android build and device validation pending.

**0.9.30 — Native UX Refinement:** cleaner secondary surfaces, visible settings values, Home preview with direct controls, confirmation of Home presets and one-step layout-order undo. The app picker uses recycled rows and returns to shortcut management. Quick controls show percentages and refresh values in place. Gallery highlights photos/videos and the current album. Contact photos use the system picker when available.

**0.9.34 — Native User Experience:** non-interactive status rows, cached app search keys, list position retention, input focus and explicit contact permission retry. Android build and device validation pending.

**0.9.33 — Native Streamlining:** asynchronous charging estimate, deterministic shortcut order, reused page measurements and consistent backup snapshot. Android build and device validation pending.

**0.9.35 — Native Accessibility:** optional scroll buttons, contextual navigation arrows and improved Home date spacing.

**0.9.37 — Native Refinement:** Improved contact number selection, alternate number labels, torch request handling and gallery gestures. Android validation pending.

**0.9.36 — Native Reliability:** quiet contact data reads are separated from discardable icon previews; list labels keep their position as icons load, optional scroll controls release space when not needed, and dial suggestions respect contacts access on resume. Android build and device validation are pending.

**0.9.40 — Native Interaction:** refinements to the dialpad, contextual suggestions below dialing controls, native contact editor, shared spacing in secondary screens, list hierarchy and contextual control labels. VersionCode 50. Android validation pending.

**0.9.38 — Native Usability / TTS hotfix:** EU emergency-number verification, SOS order, optional offline dialpad speech and portrait lock. First digits wait for asynchronous speech initialization instead of playing tones prematurely. Android validation pending.
