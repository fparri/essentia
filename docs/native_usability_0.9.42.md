# essentia 0.9.42 — native usability refinement
VersionName 0.9.42, VersionCode 52. Base esclusiva: essentia-0.9.41-build-hotfix-github.zip (SHA-256 8a69848667b31967e8e1534d70d56aaf6fa4a1011732c1c3c0da2cfa5653eab7). L'utente riferisce che la build precedente funziona; report CI non acquisito.

- Messaggi: sostituita composizione vuota con avvio della app SMS predefinita; fallback Intent.makeMainSelectorActivity + categoria APP_MESSAGING, feedback esistente se indisponibile. Aggiunta query SMS_DELIVER, non un permesso. Composizione rubrica, badge e notifiche invariati. Il sistema/app esterna controlla la schermata iniziale e può riprendere uno stato precedente.
- Tastierino: contabilizza tre gap verticali da 8 dp, ricalcola a cambio altezza del body (anche se il viewport non cambia; suggerimenti OFF), senza modificare dimensioni minime, TTS, ordine tasti o Home. Test visivi ancora necessari.
- API ufficiali: https://developer.android.com/reference/android/provider/Telephony.Sms#getDefaultSmsPackage(android.content.Context) ; https://developer.android.com/reference/android/content/Intent#makeMainSelectorActivity(java.lang.String,%20java.lang.String)
- Policy sorgente, integrità wrapper, traduzioni strict (383 chiavi/24 tag), 23 gruppi Java e parser 54 Java PASS (JDK21 -source/-target 17, non --release 17).
- Tentata build Gradle, rete non disponibile per distribuzione 9.6.1; niente APK/Lint/R8/firma/device verificati. Non pubblicata.

## Incremento
Base: `essentia-0.9.41-build-hotfix-github.zip`, SHA-256 `8a69848667b31967e8e1534d70d56aaf6fa4a1011732c1c3c0da2cfa5653eab7`. Nessun file eliminato. Sovrascrivere preservando anche .github. File inclusi:
- `LICENSE`
- `NOTICE`
- `app/build.gradle`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/it/essentia/launcher/MainActivity.java`
- `docs/development_history.md`
- `docs/native_usability_0.9.42.md`
- `docs/release_checklist.md`
- `docs/release_notes.md`
- `docs/test_plan.md`
- `master_prompt.md`
- `readme.it.md`
- `readme.md`
- `scripts/verify_project.py`
