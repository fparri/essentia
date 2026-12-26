# Essentia 0.9.31 — Ringer Mode Fix

Stato: beta; sorgente candidato alla build. Baseline esatta: `Essentia-0.9.30-CircularAvatar-Hotfix-GitHub.zip`, SHA-256 `0fe1cad5aab548c9da1c5f13bb5494cf63684a001cc7f016e65883a224dd1daf`. VersionName 0.9.31, VersionCode 41. Ultima build riuscita documentata: 0.9.29 SDK36 Hotfix, non questa release.

## Problema e soluzione

Screenshot del committente: la transizione audio a volte mostra «Modifica non consentita» e il ciclo non avanza. Il precedente ControlsModule ripeteva il prossimo stato e apriva soltanto le impostazioni audio in caso di SecurityException. Android vieta transizioni che modificano Non disturbare (DND) senza accesso alla policy. La specifica transizione o restrizione OEM non è dimostrata da un log del telefono.

- Manifest: aggiunta esclusivamente di ACCESS_NOTIFICATION_POLICY, autorizzata esplicitamente dal committente; 16 uses-permission. È un accesso speciale gestito da Android, non una richiesta runtime ordinaria né accesso al contenuto delle notifiche.
- ControlsModule: tenta la modalità richiesta dal ciclo soltanto su azione utente, con costanti AudioManager. Legge il modo effettivo dopo la richiesta (anche se SecurityException), aggiorna Home/controlli rapidi e conferma con toast soltanto il modo effettivamente ottenuto. Se volume fisso, fallback esistente. RingerCycle salta vibrazione quando il dispositivo non ha vibratore.
- Se la modifica non riesce e manca accesso DND, dialogo nativo ProtectedDialog con azioni esplicite: concedere accesso, modalità alternativa quando disponibile, impostazioni audio, chiusura. L'alternativa non è garantita da Android e non viene attivata automaticamente. Se fallisce, non propone un'ulteriore alternativa in cascata. Se la policy è già concessa ma la modifica resta bloccata, propone le impostazioni audio. Se la schermata di accesso non si apre, usa il fallback audio. Non tenta un secondo modo senza consenso, non memorizza lo stato della richiesta, non mostra richieste al resume, non riprova al ritorno: l'utente tocca di nuovo il controllo. MainActivity già rilegge la modalità su onResume e broadcast audio; nessuna modifica necessaria.
- Nessuna chiamata a setInterruptionFilter/setNotificationPolicy o modifica diretta a regole, eccezioni, pianificazioni; Android può comunque modificare DND come effetto di setRingerMode. Nessuna garanzia che tutte le transizioni siano consentite da ogni OEM. I cursori dei volumi restano invariati: il fix riguarda il ciclo della suoneria.
- Nuova etichetta in tutti i cataloghi base (varianti regionali ereditano), 377 risorse traducibili e 24 tag effettivi. Dialogo con HoldPress esistente. Nessun servizio, classe, cache, nuova impostazione interna o libreria.
- Master Prompt aggiornato in radice, README e Privacy allineati; corretta anche l'incoerenza documentale già segnalata nel master sugli identificativi delle scorciatoie esportabili, senza modifiche al backup. Checklist e piano test aggiornati; storico conservato.

## Ricerca verificata

- https://developer.android.com/reference/android/media/AudioManager — setRingerMode, restrizione DND da API 24.
- https://developer.android.com/reference/android/app/NotificationManager — isNotificationPolicyAccessGranted e gestione accesso speciale.
- https://developer.android.com/reference/android/provider/Settings — ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS.
- https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android16-release/services/core/java/com/android/server/audio/AudioService.java — controllo di transizioni Zen e SecurityException (riferimento AOSP, non prova del comportamento HyperOS). Nessun codice upstream copiato.

## Verifiche eseguite

- PASS `python3 scripts/verify_project.py`, compreso nuovo controllo circoscritto alle API DND e scelta alternativa.
- PASS `python3 scripts/verify_build_integrity.py` (wrapper/distribuzione e pin Actions invariati).
- PASS `python3 scripts/check_translations.py --strict --report` (377/377 effettive, 24 tag; non revisione madrelingua).
- PASS `bash scripts/test_logic.sh`: 17 gruppi; RingerCycle 12 asserzioni (sequenza completa, assenza vibratore, alternative, assenza alternativa). Test JVM della logica, non simulazione dei servizi Android.
- Confronto binario con baseline: solo ControlsModule e RingerCycle modificati tra i sorgenti Java applicativi; MainActivity, HoldPress, TouchGuard, NoticeService, NotificationRules, TileBadge, PortraitDrawable, SettingsTransfer, workflow e licenze invariati. Manifest: un solo nuovo uses-permission; build.gradle app: solo versione. ZIP verificati CRC e delta equivalente al completo.
- Non eseguiti: build Android, Lint, R8, verifica permessi APK effettivi, firma APK, test emulatore, collaudo telefono. SDK/ADB non disponibili. Non sono stati prodotti APK. Nessun intervento sui warning o sulla toolchain.

## Collaudo richiesto

Build CI normale, poi aggiornamento firmato senza disinstallare. Test sul POCO F6 e A32 GSI con accesso DND concesso, negato e revocato, DND manuale/pianificato, entrambe le UI e modalità effettive, chiusura del dialogo senza cambio, alternativa esplicita, rientro senza azione automatica, eventuale fallback OEM. Verificare che contatori/notifiche e protezioni dei tocchi restino invariati. Vedi docs/TEST_PLAN.md e docs/RELEASE_CHECKLIST.md. Se ancora bloccato dopo concessione, registrare modo effettivo, DND e log pertinente senza dati personali. Non disabilitare Play Protect.

## Aggiornamento

Lo ZIP incrementale si applica esclusivamente alla baseline Circular Avatar Hotfix. Sovrascrivere file esistenti, aggiungere nuovi, nessun file da eliminare. Se la base è incerta usare il sorgente completo. Identificativo e firma invariati; master e report inclusi.

File modificati (34):
- `PRIVACY.md`
- `README.it.md`
- `README.md`
- `app/build.gradle`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/it/essentia/launcher/ControlsModule.java`
- `app/src/main/java/it/essentia/launcher/RingerCycle.java`
- `app/src/main/res/values-ar/strings.xml`
- `app/src/main/res/values-b+id/strings.xml`
- `app/src/main/res/values-b+zh+Hant/strings.xml`
- `app/src/main/res/values-bn/strings.xml`
- `app/src/main/res/values-de/strings.xml`
- `app/src/main/res/values-es/strings.xml`
- `app/src/main/res/values-fr/strings.xml`
- `app/src/main/res/values-hi/strings.xml`
- `app/src/main/res/values-it/strings.xml`
- `app/src/main/res/values-ja/strings.xml`
- `app/src/main/res/values-ko/strings.xml`
- `app/src/main/res/values-pl/strings.xml`
- `app/src/main/res/values-pt/strings.xml`
- `app/src/main/res/values-ru/strings.xml`
- `app/src/main/res/values-th/strings.xml`
- `app/src/main/res/values-tr/strings.xml`
- `app/src/main/res/values-uk/strings.xml`
- `app/src/main/res/values-ur/strings.xml`
- `app/src/main/res/values-vi/strings.xml`
- `app/src/main/res/values-zh/strings.xml`
- `app/src/main/res/values/strings.xml`
- `docs/RELEASE_CHECKLIST.md`
- `docs/RELEASE_NOTES.md`
- `docs/TEST_PLAN.md`
- `docs/TRANSLATION_COVERAGE.md`
- `scripts/verify_project.py`
- `tests/RingerCycleTest.java`

File nuovi (2):
- `MASTER_PROMPT.md`
- `docs/RINGER_MODE_FIX_0.9.31.md`

File eliminati: nessuno.
