# Essentia 0.9.34 — Native User Experience

VersionCode 44. Candidato beta, non certificato stabile.

## Baseline e audit

Archivio esclusivo: essentia-0.9.33-native-streamlining-github.zip. SHA-256: a897386e515a747da442bd3fea1366fdf65380a1d75beec6ad9b661913dbcd6c. Prima delle modifiche tutti i file dell'archivio coincidevano con la directory di lavoro. Nessun codice upstream importato.

## Perimetro e risultati

| Area autorizzata | Esito effettivo |
|---|---|
| Professional UI | NativeList: righe informative TextView separate dai pulsanti; tipografia condivisa per titoli, messaggi e caricamento; focus input con bordo accent. |
| Cognitive Simplicity | Rimosse azioni vuote da stati caricamento e assenza risultati di app, rubrica e selettori. |
| Native Navigation | Salvataggio posizione app prima dell'uscita e rilascio riferimento adapter; ripristino scroll impostazioni. |
| Feedback & Error Recovery | Riprova esplicita permesso rubrica; messaggi di stato non cliccabili. Nessuna riscrittura del sistema errori. |
| Adaptive UI | Tipografia condivisa e focus input; audit degli inset esistenti, nessuna modifica alle API WindowInsets o alla Home. Font grandi e tastiera richiedono test fisico. |
| People & Phone | Stati rubrica, retry e descrizione scheda contatto; tastierino e registro non modificati direttamente. |
| Gallery & Apps | Conteggio selezione localizzato; ricerca app con chiave normalizzata lazy riutilizzata. Nessuna modifica alle operazioni media. |
| Settings | Ripristino posizione menu principale; categorie e preferenze invariate. |
| Code Streamlining | Unificato aggiornamento liste eager/lazy. Nessuna rimozione arbitraria di risorse. |
| Native Efficiency | Riuso chiavi ricerca, rilascio riferimento lista; nessun benchmark o guadagno quantitativo dichiarato. |
| Release Quality | 19 gruppi Java, controlli statici UX, documentazione e pacchetti verificati. |

## Ricerca online

- https://developer.android.com/guide/topics/ui/accessibility/views/apps-views — target interattivi almeno 48dp, descrizioni significative e testo nativo. I pulsanti esistenti conservano altezza minima; stati informativi non sono controlli.
- https://developer.android.com/reference/android/view/View — semantica nativa, focus, descrizioni e gestione inset. Nessuna nuova libreria.

## Verifiche

- `python3 scripts/verify_project.py`: PASS, inclusi nuovi controlli statici UX (non test runtime).
- `python3 scripts/verify_build_integrity.py`: PASS.
- `python3 scripts/check_translations.py --strict`: PASS, 377 chiavi, 24 tag.
- `bash scripts/test_logic.sh`: PASS, 19 gruppi con JDK 21 e --release 17. Nessun nuovo gruppo Java; le nuove verifiche UX sono statiche.
- Manifest, workflow, toolchain, LICENSE, NOTICE, TouchGuard, HoldPress, NoticeModule, NoticeService e NotificationRules invariati byte per byte. La presentazione condivisa NativeList può influire sulle righe informative delle notifiche, non su contatori, filtri o cancellazione.
- SDK Android non disponibile: compilazione, Lint, R8, firma APK, rendering e prove su dispositivo non eseguiti. Nessun benchmark reale.

## Collaudo richiesto

CI completa; A32 e POCO F6: stati vuoti e caricamento, pressione protetta sulle righe attive, focus ricerca, ritorno lista app, impostazioni, rubrica con permesso negato/concesso, foto/video e selezione, font grandi, tastiera, temi, notifiche e aggiornamento firmato. Non dichiarare stabilità prima delle prove.

## Applicazione incremento

Sovrascrivere nella root della 0.9.33 esatta. Nessun file da eliminare. File modificati o aggiunti:

- `MASTER_PROMPT.md`
- `README.it.md`
- `README.md`
- `app/build.gradle`
- `app/src/main/java/it/essentia/launcher/GalleryModule.java`
- `app/src/main/java/it/essentia/launcher/MainActivity.java`
- `app/src/main/java/it/essentia/launcher/NativeDesign.java`
- `app/src/main/java/it/essentia/launcher/NativeList.java`
- `app/src/main/java/it/essentia/launcher/PeopleModule.java`
- `app/src/main/java/it/essentia/launcher/ShortcutModule.java`
- `app/src/main/java/it/essentia/launcher/Typography.java`
- `scripts/verify_project.py`
- `docs/native_user_experience_0.9.34.md`
