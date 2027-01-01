# essentia 0.9.41 — build hotfix

**Data:** 1 gennaio 2027. Beta privata; VersionName 0.9.41, VersionCode 51, invariati. 
**Baseline unica:** `essentia-0.9.41-native-visual-polish-github.zip`, SHA-256 `4e3c3e5cac8715de203a94981500bbdb2e7aeea181bde79b7ecaf46654adcdac`.

## Diagnosi
Il log CI fornito fallisce nella task `:app:compileReleaseJavaWithJavac`. Tre errori:
- GalleryModule.java:194, classe Drawable non risolta. Aggiunto `import android.graphics.drawable.Drawable;`.
- ControlsModule.java:270, Gravity.START e Gravity.CENTER_VERTICAL non risolti. Aggiunto `import android.view.Gravity;`.

I messaggi di deprecazione relativi a builtInKotlin/useAndroidX non sono gli errori bloccanti. Non vengono soppressi né aggiornate le versioni della toolchain. Il controllo runtime del log originario è passato; non equivale a verifica del nuovo APK.

## Interventi
Solo i due import nel codice Java dell'app: nessuna modifica funzionale, UI/TTS, permessi, risorse, firma, manifest, dipendenze o Gradle/SDK. Conservati LICENSE e NOTICE. Il workflow produce ora `essentia-signed.zip` contenente `essentia-0.9.41.apk` quando scaricato come archivio da GitHub; anche artefatti unsigned/report/smoke e checksum pubblicazione sono minuscoli. Upload/download e percorso release coerenti; nessuna modifica a trigger o segreti. La validazione CI respinge nomi letterali di artefatti con maiuscole e il report APK rifiuta nomi APK con maiuscole. Ripristinato bit eseguibile di gradlew (assente nello ZIP di ingresso) in entrambi gli ZIP di consegna.

## Test locali
| Verifica | Esito |
|---|---|
| verify_project.py | PASS |
| verify_build_integrity.py | PASS |
| check_translations.py --strict | PASS, 383 chiavi, 24 tag |
| test_logic.sh | PASS, 23 gruppi Java; JDK 21 locale con compilatore invocato via modulo, -source 17 -target 17 anziché --release 17 (ct.sym assente) |
| Parser Javac -source 17 | PASS, 54 sorgenti Java; solo sintassi, non risoluzione simboli Android |
| Test negativo nome artefatto e nome APK | PASS, maiuscole rifiutate (file APK sintetico temporaneo, non distribuibile) |
| Gradle wrapper, task verifyNoRuntimeLibraries/lintRelease/assembleRelease | Tentata, bloccata prima della compilazione: rete non disponibile per scaricare Gradle 9.6.1 |
| Compilazione Android, Lint, R8, APK, firma, prova dispositivo | NON VALIDATI |
| Integrità ZIP e equivalenza incremento + baseline | Verificate durante impacchettamento |

## Applicazione hotfix
Usare lo ZIP completo al posto dei sorgenti precedenti, oppure sovrascrivere sulla copia esatta della baseline i file dello ZIP incrementale, compresa la cartella nascosta .github. Nessun file da eliminare. Elenco:

- `.github/workflows/android.yml`
- `.github/workflows/smoke.yml`
- `LICENSE`
- `NOTICE`
- `app/src/main/java/it/essentia/launcher/ControlsModule.java`
- `app/src/main/java/it/essentia/launcher/GalleryModule.java`
- `docs/build_hotfix_0.9.41.md`
- `docs/development_history.md`
- `docs/release_notes.md`
- `docs/signing.md`
- `gradlew`
- `master_prompt.md`
- `scripts/apk_report.py`
- `scripts/verify_build_integrity.py`

LICENSE e NOTICE sono inclusi per continuità, senza cambi. Eseguire Actions → Android CI → Run workflow su branch privato senza tag di release. Verificare esito verde, report, firma e installazione sul dispositivo. Nessuna pubblicazione o APK creati in questo intervento.
