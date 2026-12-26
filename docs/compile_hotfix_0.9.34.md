# Essentia 0.9.34 — Compile Hotfix

VersionName 0.9.34, VersionCode 44 invariati. Base esclusiva: essentia-0.9.34-native-user-experience-github.zip.

CI utente: compileReleaseJavaWithJavac FAILED, 8 errori. Rimosso duplicato isResumed; ripristinati overload loadQuiet con chiave e cancelRead, usando ScreenReads e la cancellazione delle code worker/photoWorker. Le letture quiet rimangono quiet e le scritture non vengono cancellate. Aggiunto controllo statico mirato delle firme e del collegamento di cancellazione.

Verifiche locali PASS: verify_project.py, verify_build_integrity.py, check_translations.py --strict, test_logic.sh (19 gruppi). JDK 21 con target 17. SDK Android non disponibile: compilazione Android, Lint, R8, firma e collaudo non verificati. Nessun cambiamento a toolchain, manifest, firma, notifiche, UI o preferenze. I warning Gradle non sono stati modificati.

Applicare update sopra 0.9.34; nessun file da eliminare. Ripetere la CI originale.
