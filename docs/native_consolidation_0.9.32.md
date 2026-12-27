# Essentia 0.9.32 — Native Consolidation

**Report tecnico — 21 dicembre 2026. Beta candidata al collaudo, non stabile.**
VersionName 0.9.32, VersionCode 42. Base esclusiva: Essentia-0.9.31-RingerModeFix-GitHub.zip, SHA-256 `c8e93b659a00a3235fda17cc24bc2c4998c8c4a6da4d085a01776064fb03ed95`. Nessun file proveniente da una release Essentia precedente o candidata toolchain è stato usato come baseline.

## 1. Audit e interventi
| Intervento | Riscontro nella 0.9.31 | Modifica 0.9.32 / limite |
|---|---|---|
| 1. Cache condivisa | Rubrica, preferiti, foto Home e suggerimenti aprivano letture separate; normalizzazioni duplicate. | PeopleModule + ContactSnapshot: snapshot Activity-scoped solo RAM, struttura non modificabile, fino a 4096 righe telefoniche trattenute. Le righe originali e gli ID restano distinti; editor e query mirate numeri/ID rimangono live. Le letture simultanee possono ancora interrogare il provider indipendentemente: non viene bloccata la UI su un lock durante l'I/O. |
| 2. Invalidazione | ContentObserver ritardava anche invalidazione; ticket sostituito dopo debounce. | Invalida appena notificato, annulla job per nome e rimuove obsoleti dalla coda. Debounce 250 ms esistente per render; Home 500 ms esistente. Refresh esplicito, scritture riuscite, regione, permessi, trim e destroy invalidano. Nessuno storico. Provider/OEM che non notifica: fallback a invalidazione su resume se registrazione non riuscita, refresh manuale; nessuna garanzia universale. |
| 3. Ricerca | Normalizzazione di query e nomi per ogni scansione. | ContactQuery per input, nome/digits/chiave numero preparati per snapshot, regex nome precompilate, dedup per ID+chiave come prima. Annullo immediato lettura quando cambia query; aggiornamento in-place e salto alfabetico preservati. Varianti dialer memo per lettura 256 chiavi, senza T9 nuovo o cambio ranking. |
| 4. Grandi rubriche | Creazione di tutte le NativeList.Row sulla UI. | Ordinamento, sezioni e indici preparati in background; ListView crea righe/icone solo su richiesta. Nessun limite ai risultati: >4096 righe non trattenute nella cache condivisa. La lettura fredda dei preferiti nei grandi archivi materializza solo i numeri corrispondenti. L'intero indice della rubrica richiede ancora lettura, dedup e sort completi; non è streaming della prima pagina dal provider, non è memoria totale limitata a 4096. È una scelta Pareto per non alterare ordine, ricerca per sottostringa e salto alfabetico globale. |
| 5. Video | VideoView in pausa solo se isPlaying; stop al cambio schermata, nessun cleanup esplicito in destroy. | VideoPlaybackState con epoca; play esplicito anche durante preparazione; callback validi solo per view/sessione corrente. Su pausa/uscita/destroy/errore, stop, listener staccati e rimozione view. Ripresa esplicita con posizione in RAM best effort, fine video azzera posizione, icona pausa quando richiesto. Nuovo VideoView a ogni ripresa dopo sospensione; non avvia automaticamente audio al ritorno. |
| 6. Miniature | loadThumbnail API29+, BitmapFactory+EXIF sulle precedenti; doppia implementazione EXIF contatto. | API28 ImageDecoder con target proporzionale e EXIF gestito dal framework, fallback a BitmapFactory/MediaOrientation; API26/27 percorso campionato con matrice 1–8. EXIF condivisa anche nell'editor foto contatto. Video legacy delegato a thumbnail nativa, senza ruotare due volte. Nessuna modifica degli originali; collaudo reale delle immagini/rotazione OEM aperto. |
| 7. Audio | Suoneria/icona lette separatamente; aggiornamenti a rientro e alcuni eventi. | Modo reale letto una volta per render, valori effettivi dopo scrittura/drag, tasti, focus e resume. ContentObserver Settings.System registrato soltanto in Controlli rapidi mentre resumed; debounce 150 ms, unregister in pausa/uscita/destroy. Best effort, non un'API di notifica volume universale; fallback focus/tasti/rientro. Nessun accesso nuovo, regole DND e scelta esplicita 0.9.31 intatte. |
| 8. Streamlining | Doppia EXIF, vecchio ContactPage sempre richiesto con MAX_VALUE, ripetizioni normalize/lookup. | Rimosso contenitore/metodo ContactPage inutilizzati come paging reale, consolidata lettura contatti, riutilizzata MediaOrientation; nessuna funzione rimossa. Due piccole classi pure per rendere verificabili cache e playback. |
| 9. Regressione | 17 gruppi di test Java. | 18 gruppi; NativeConsolidationTest 573 asserzioni: generazioni, struttura cache, soglia e 50.000 righe sintetiche, parità con matching precedente, annullamento isolato, stato video, geometria orientamenti e target. RingerCycle test preesistente 12 asserzioni preservato; verifiche statiche collegamento observer, video e EXIF. Matrice reale estesa in test_plan.md. |

## 2. Ricerca online e upstream
Confrontato lo snapshot fornito BaldPhoneNeo-master.zip (versionName 15.2.0, versionCode 110; SHA-256 `ca7d3e49320d6553e66a0e10685a23fc3f9e185bfeda8b6f6e27bec493cf5600`). LICENSE Apache 2.0, sorgenti con copyright Damian Kuźmiak. ContactCache, PagedContactStream, ContactSearcher, VideoPlaybackManager, MediaStoreThumbnailFetcher e VolumeControl offrono idee di cache, invalidazione, lazy/paging, lifecycle e feedback audio; implementazione Essentia originale in Java nativo, nessun blocco sorgente Kotlin importato, nessuna libreria aggiunta. NOTICE e LICENSE conservati byte per byte. Non adottati Flow/coroutine, T9, cache persistente, broadcast volume interno o cambio stack.

Fonti consultate il 21/12/2026:
- Android ContentResolver — https://developer.android.com/reference/android/content/ContentResolver.html — query e CancellationSignal, loadThumbnail e ContentObserver. API pubbliche già compatibili.
- Android ContactsContract.Phone — https://developer.android.com/reference/android/provider/ContactsContract.CommonDataKinds.Phone.html — CONTENT_URI con dati aggregati, CONTENT_FILTER_URI e indice provider. Alternativa delegare il matching al filtro del provider: non dimostra equivalenza all'attuale sottostringa accent-insensitive e dedup locale. Scartata per ora.
- AOSP ContactsProvider FastScrollingIndexCache — https://android.googlesource.com/platform/packages/providers/contacts/+/refs/heads/jb-dev/src/com/android/providers/contacts/FastScrollingIndexCache.java — esempio storico di invalidazione indice. Non riusata la persistenza: obiettivi privacy e compatibilità diversi.
- Android VideoView — https://developer.android.com/reference/android/widget/VideoView.html — listener prepared/error/completion, stopPlayback, seekTo. MediaPlayer — https://developer.android.com/reference/android/media/MediaPlayer.html — stati e rilascio, transizioni asincrone. Preferito VideoView esistente a un player nuovo.
- Android Generate media thumbnails — https://developer.android.com/social-and-messaging/guides/media-thumbnails — ImageDecoder 28+, loadThumbnail 29+, ridimensionamento. Android shared media — https://developer.android.com/training/data-storage/shared/media — URI e miniature native. Evitare EXIF aggiuntivo dopo API che già orientano; fallback conservativo API26/27.
- Android AudioManager — https://developer.android.com/reference/android/media/AudioManager — getStreamVolume, isVolumeFixed, setRingerMode, DND. AOSP AudioManager — https://android.googlesource.com/platform/frameworks/base/+/f076db4/media/java/android/media/AudioManager.java — VOLUME_CHANGED_ACTION marcato @hide, per uso interno e non universale per volumi remoti; non adottato. Osservatore Settings.System è un trigger best effort, con lettura del valore effettivo, non prova dei cambiamenti volume su ogni OEM.
- La ricerca è proporzionata ai nove interventi. Non è stato eseguito un benchmark Android, né test con altri utenti. Nessun nuovo claim prestazionale misurato.

## 3. Verifiche svolte
Ambiente Linux: java 21.0.13.1 (modulo jdk.compiler disponibile, eseguibile javac e ct.sym assenti). Il comando originale bash scripts/test_logic.sh inizialmente fallisce perché javac manca; invocazione tramite java -m jdk.compiler/com.sun.tools.javac.Main --release 17 fallisce perché manca ct.sym. Per eseguire i test è stato usato **solo localmente** un wrapper temporaneo per -source 17 -target 17; la CI e lo script ufficiale rimangono su --release 17. Classi prodotte con formato Java17, API di compilazione/esecuzione JDK21: non prova esatta del JDK17. Baseline 17 gruppi PASS e release 18 gruppi PASS con lo stesso metodo, salvo i due iniziali fallimenti ambientali citati.

| Controllo | Esito |
|---|---|
| scripts/verify_project.py | PASS: XML, riferimenti, Manifest, policy, no runtime dependency dichiarate, no nuovo permesso, feature protette e nuovo wiring. |
| scripts/verify_build_integrity.py | PASS: wrapper e SHA immutabili. |
| scripts/check_translations.py --strict | PASS: 377 risorse traducibili, 24 tag (ereditarietà regionale), nessuna nuova stringa. |
| scripts/test_logic.sh | PASS 18 gruppi col workaround locale descritto. |
| JavacTask.parse (source 17) | PASS: 50 sorgenti Java applicativi, solo sintassi. |
| Diff di perimetro | 27 percorsi protetti identici byte per byte (Manifest, build root, toolchain/wrapper, CI, LICENSE/NOTICE, proguard, NoticeModule/NoticeService/NotificationRules/TileBadge, ShortcutModule, RingerCycle/PermissionGate/SettingsTransfer/HoldPress/TouchGuard/PortraitDrawable/CallGrouping/TrashIdentity/PhoneIdentity). app/build.gradle differisce solo nei due campi versione; codice registro e missed in PeopleModule immutato. |
| Android build, Lint, R8, risoluzione runtime effettiva, APK/firma | NON ESEGUITI: SDK e android.jar assenti, ADB/emulatore non disponibili. Verifiche statiche non sono compilazione Android. |
| Dispositivi, benchmark ADB, UI, codec, provider e audio effettivo | NON ESEGUITI: verificare su A32 GSI / POCO F6 e API26/28/29/30/36 come da TEST_PLAN. |

Configurazione preservata: applicationId/namespace it.essentia.launcher, min/compile/target 26/36/36, build-tools 36.0.0, AGP 9.5.1, Gradle 9.6.1, Java17, R8 e shrinkResources; 16 uses-permission invariati inclusi accessi speciali già presenti; nessuna dipendenza runtime dichiarata, nessun nuovo permesso. Non rigenerata o toccata alcuna chiave; la verifica della firma dell'APK resta a CI. Nessuna modifica a contatori, filtri, cancellazione e stato visto delle notifiche. CI ordinaria e smoke invariati. Nessun intervento di pulizia warning generale.

### Risultato test Java
    warning: [options] system modules path not set in conjunction with -source 17
    1 warning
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

## 4. Consegna e istruzioni
ZIP completo GitHub: estrarre in una nuova directory, oppure sostituire i file del repository preservando la directory .git e includendo .github. ZIP incrementale: applicare solamente alla 0.9.31 Ringer Mode Fix identificata sopra, estrarre nella root sovrascrivendo i file elencati; non rimuovere file. Alternative, non successive: scegliere un solo ZIP. Commit + push, Android CI; controllare verifyNoRuntimeLibraries, lintRelease, assembleRelease/firma e report dell'APK. Non disinstallare la release precedente né cambiare chiave. Non installare unsigned o usare chiavi effimere smoke sul telefono personale. Test di dispositivo secondo TEST_PLAN prima di promozione.

Elenco file incrementali (relativi alla root):

Nuovi (5):
- `app/src/main/java/it/essentia/launcher/ContactSnapshot.java`
- `app/src/main/java/it/essentia/launcher/VideoPlaybackState.java`
- `app/src/main/res/drawable/ic_pause.xml`
- `docs/native_consolidation_0.9.32.md`
- `tests/NativeConsolidationTest.java`

Modificati (23):
- `master_prompt.md`
- `privacy.md`
- `readme.it.md`
- `readme.md`
- `app/build.gradle`
- `app/src/main/java/it/essentia/launcher/ContactMatch.java`
- `app/src/main/java/it/essentia/launcher/ControlsModule.java`
- `app/src/main/java/it/essentia/launcher/DataEvents.java`
- `app/src/main/java/it/essentia/launcher/DialSuggestions.java`
- `app/src/main/java/it/essentia/launcher/GalleryModule.java`
- `app/src/main/java/it/essentia/launcher/MainActivity.java`
- `app/src/main/java/it/essentia/launcher/MediaOrientation.java`
- `app/src/main/java/it/essentia/launcher/MediaRows.java`
- `app/src/main/java/it/essentia/launcher/NativeList.java`
- `app/src/main/java/it/essentia/launcher/NativeLogic.java`
- `app/src/main/java/it/essentia/launcher/PeopleModule.java`
- `app/src/main/java/it/essentia/launcher/ScreenReads.java`
- `docs/development_history.md`
- `docs/release_checklist.md`
- `docs/release_notes.md`
- `docs/test_plan.md`
- `scripts/test_logic.sh`
- `scripts/verify_project.py`

Da eliminare: nessuno.

Gate pacchetti: 229 file nel sorgente, 28 file nel delta, nessuna eliminazione. Verifica CRC dei due ZIP e ricostruzione byte per byte dalla base: PASS (incluso controllo bit eseguibile gradlew).
