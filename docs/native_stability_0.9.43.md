# essentia 0.9.43 — native stability & efficiency
VersionName 0.9.43, VersionCode 53. Incremento dalla 0.9.42; origine unica 0.9.41 build hotfix.

- Galleria: in close() annulla binding/cancellation signal delle miniature prima di shutdownNow(), poi incrementa la generazione ed evict cache in modo sincronizzato. I risultati tardivi di generazione precedente non possono ripopolare la cache. Preservati loader, dimensioni cache, MediaStore, selezione, cestino e backup.
- Script prestazioni ADB: registra versionName/versionCode effettivi senza salvare il dump pacchetto completo, usa cartella con nome minuscolo, conserva errori nei report e restituisce esito non-zero quando acquisizioni incomplete. Tre scenari mock (successo, errore meminfo, versione assente) PASS; nessun dato benchmark inventato. CI esegue il test Python senza ADB o dipendenze esterne.
- 23 gruppi Java, sintassi 54 Java, policy sorgente, integrità, traduzioni strict 383 chiavi/24 tag PASS locali (JDK21 -source/-target 17; non --release 17).
- Tentata build Gradle, rete non disponibile per scaricare Gradle 9.6.1; niente APK/Lint/R8/firma/device validati. Nessuna pubblicazione.

## Incremento
Base: `essentia-0.9.42-native-usability-github.zip`, SHA-256 `763939fed36e0201ecac45fa118840eea686445f81f1b341f3e5f757b8ed202c`. Nessun file eliminato. Sovrascrivere preservando anche .github. File inclusi:
- `.github/workflows/android.yml`
- `LICENSE`
- `NOTICE`
- `app/build.gradle`
- `app/src/main/java/it/essentia/launcher/GalleryModule.java`
- `docs/development_history.md`
- `docs/native_stability_0.9.43.md`
- `docs/release_checklist.md`
- `docs/release_notes.md`
- `docs/test_plan.md`
- `master_prompt.md`
- `readme.it.md`
- `readme.md`
- `scripts/measure_performance.py`
- `scripts/verify_project.py`
- `tests/test_measure_performance.py`
