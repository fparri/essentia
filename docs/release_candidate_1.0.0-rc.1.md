# essentia 1.0.0-rc.1 — candidato privato, non stable
Data: 1 gennaio 2027. VersionName 1.0.0-rc.1, VersionCode 54. Baseline originale 0.9.41 build hotfix SHA-256 8a69848667b31967e8e1534d70d56aaf6fa4a1011732c1c3c0da2cfa5653eab7, funzionamento riferito dall'utente, log CI non acquisito.

## Consolidamento
0.9.42 (52): Home Messaggi apre app SMS, fallback Android, nessun nuovo permesso; rubrica continua a comporre con destinatario; correzione budget tastierino e ricalcolo su variazione del body.
0.9.43 (53): annullamento richieste Galleria alla distruzione e invalidazione cache, report prestazioni con versione installata e acquisizioni incomplete segnalate.
1.0.0-rc.1 (54): incorpora la fase pre-release 0.9.44 proposta, senza duplicare una release artificiale. Feature freeze: nessuna nuova funzionalità applicativa; smoke viewport standard con verifica geometria dei 12 tasti e distanze; test sintetici del verificatore. Nessun cambio a firma, toolchain, min/target/compile SDK, identità, permessi, localizzazioni, TTS, dati backup o logica notifiche. Nessun APK prodotto né pubblicazione.

## Verifiche
| Gate | Esito |
|---|---|
| verify_project, verify_build_integrity, check_translations --strict | PASS, 383 chiavi/24 tag |
| 23 gruppi Java | PASS, JDK21 modulo compilatore -source/-target 17 (non JDK17 --release) |
| Parser Javac -source 17 | PASS 54 file, solo sintassi |
| Test Python report ADB | PASS 3 casi con mock, senza ADB |
| Test Python geometria smoke | PASS 3 fixture sintetiche, non rendering |
| Compilazione Android | TENTATA, download Gradle 9.6.1 bloccato da rete |
| Android Lint/R8/permessi APK/runtime/firma | NON VERIFICATI sulla candidata |
| Emulatore API26/30/36, dispositivi, misure RAM/avvio/batteria | NON ESEGUITI |
| Aggiornamento reale preservando impostazioni | NON VERIFICATO |
| ZIP/overlay/checksum | verificati in confezionamento |

## Gate per 1.0 stable: da completare
1. Caricare il sorgente RC sul branch privato senza tag. Eseguire Android CI; acquisire file essentia-build-reports.zip, esito Lint e build, report runtime 0, certificato, APK effettivamente firmato.
2. Eseguire il workflow smoke manuale per API 26, 30, 36; verificare report e geometria reale. Questo script è solo per emulatori dedicati: cancella dati Essentia e logcat.
3. Sul dispositivo con la 0.9.41, esportare backup, aggiornare con APK firmato dalla stessa chiave, verificare Home, conversazioni SMS, SMS rubrica senza invio, TTS prima cifra e rapida sequenza, tastierino a font grande, permessi revocati, foto, chiamate e badge, controlli rapidi, galleria e backup, secondo docs/test_plan.md e docs/release_checklist.md. Nessuna chiamata di emergenza di prova.
4. Acquisire dati ADB locali a parità di condizioni; nessun benchmark inventato. Valutare i risultati, correggere eventuali regressioni.
5. Solo a gate chiusi e con approvazione: promuovere a VersionName 1.0.0 / VersionCode 55 (o superiore se ulteriori RC), rigenerare sorgente e build; confermare esatta build finale firmata, smoke e aggiornamento. Non pubblicare né taggare senza richiesta.

## Incremento
Base: `essentia-0.9.41-build-hotfix-github.zip`, SHA-256 `8a69848667b31967e8e1534d70d56aaf6fa4a1011732c1c3c0da2cfa5653eab7`. Nessun file eliminato. Sovrascrivere preservando anche .github. File inclusi:
- `.github/workflows/android.yml`
- `LICENSE`
- `NOTICE`
- `app/build.gradle`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/it/essentia/launcher/GalleryModule.java`
- `app/src/main/java/it/essentia/launcher/MainActivity.java`
- `docs/development_history.md`
- `docs/native_stability_0.9.43.md`
- `docs/native_usability_0.9.42.md`
- `docs/release_candidate_1.0.0-rc.1.md`
- `docs/release_checklist.md`
- `docs/release_notes.md`
- `docs/test_plan.md`
- `master_prompt.md`
- `readme.it.md`
- `readme.md`
- `scripts/measure_performance.py`
- `scripts/smoke_device.py`
- `scripts/verify_project.py`
- `tests/test_measure_performance.py`
- `tests/test_smoke_geometry.py`
