# Essentia 0.9.33 — Native Streamlining

Beta, versionCode 43. Base esclusiva: 0.9.32 Native Consolidation, SHA-256 `3a1f432da5cbd056dcf4016487975bf9c502bcfb8606ac3fcf0afe7a06f89ee8`.

## Audit e implementazione

- Home: estratta la sequenza comune di aggiornamento dello stato, nessun redesign.
- Identificativi: preferenza per ordine Home salvato, fallback lessicografico deterministico per duplicati di package; formato invariato. Preferiti con tie-break per identificativo, escluso fav_order dalle righe.
- Pager: riuso misure a dimensioni e colonne invariate, guardia area nulla; fallback e controlli conservati. Misure e rendering reali da verificare.
- Batteria: stima API28+ fuori UI thread con ticket ScreenReads, invalidazione al disconnect, controllo resume e richiesta corrente. Nessuna stima artificiale.
- Dialoghi: helper nativo comune per colonne e scala, ProtectedDialog conservato. Non uniformati tutti i dialoghi indiscriminatamente.
- Permessi: riconnessione torcia al resume con verifica CAMERA già esistente; nessun prompt aggiunto. Altri percorsi già gestiti dalla baseline, non riscritti.
- Backup: set serializzati in ordine stabile, Home normalizzata usando lo stesso snapshot anziché rileggere preferenze; nome export minuscolo. Formato 1 invariato.
- Regressioni: nuovo test Java puro (108 asserzioni su arrotondamento stima e ordine stabile); aggiornato controllo statico per percorso asincrono. Nessun codice upstream copiato.

## Ricerca

- https://developer.android.com/reference/android/os/BatteryManager — API28, stima non disponibile restituisce -1.
- https://developer.android.com/reference/android/content/SharedPreferences — rischio blocchi UI e collezioni da trattare come immutabili. DataStore non adottato per NO LIBS.
- https://developer.android.com/training/data-storage/shared-preferences — scritture sincrone da evitare sul thread UI.

## Verifiche eseguite

JDK21 con javac --release 17. Policy, wrapper, traduzioni strict e 19 gruppi Java PASS. Output test:

```text
13 contact matching assertions passed
183 native logic assertions passed
25 Neo logic assertions passed
75 Pareto logic assertions passed
BIG logic: 50 assertions passed
AlphabetLogic OK: 46 assertions
30 hold timing assertions passed
886 senior layout assertions passed
25 dial and gallery identity assertions passed
MediaRows: 21260 assertions passed
ShortcutSearchTest: 9 assertions OK
AssistantLaunchPolicyTest: 34 assertions passed
OK: RingerCycleTest (12 assertions)
ScreenReadsTest: queue, lifecycle and cancellation checks passed
IconColorTest: fallback, solid icons, deterministic colors, manual palette and 100 randomized samples passed
Native refinement logic OK (phone policy and group boundaries)
Native efficiency logic: 17 assertions passed (cache, call anchors, trash recovery)
NativeConsolidationTest: 573 assertions (snapshot, search parity, large dataset, cancellation, video state, orientation geometry)
NativeStreamliningTest: 108 assertions passed
```

## Limiti

SDK Android non trovato: compilazione, Lint, R8, firma APK, test Android e benchmark non eseguiti. Le prove Java non certificano lifecycle Android, pager o backup SAF. Nessun dato di prestazione dichiarato. Configurazione firma, Manifest, workflow, licenze, TouchGuard, HoldPress e moduli notifiche invariati. Profili multipli esclusi. Le modifiche sono mirate, non una riscrittura completa di MainActivity o dei dialoghi.

## File modificati o aggiunti (oltre a questo report)

- `MASTER_PROMPT.md`
- `README.it.md`
- `README.md`
- `app/build.gradle`
- `app/src/main/java/it/essentia/launcher/ControlsModule.java`
- `app/src/main/java/it/essentia/launcher/MainActivity.java`
- `app/src/main/java/it/essentia/launcher/NativeLogic.java`
- `app/src/main/java/it/essentia/launcher/NativePager.java`
- `app/src/main/java/it/essentia/launcher/PeopleModule.java`
- `app/src/main/java/it/essentia/launcher/SettingsTransfer.java`
- `app/src/main/java/it/essentia/launcher/ShortcutModule.java`
- `docs/DEVELOPMENT_HISTORY.md`
- `docs/RELEASE_CHECKLIST.md`
- `docs/RELEASE_NOTES.md`
- `docs/TEST_PLAN.md`
- `scripts/test_logic.sh`
- `scripts/verify_project.py`
- `tests/NativeStreamliningTest.java`
