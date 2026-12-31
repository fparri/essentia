# Essentia 0.9.38 — TTS hotfix privato

Data: 31 dicembre 2026. VersionName 0.9.38, VersionCode 48. Beta sorgente; nessuna distribuzione pubblica.

## Baseline verificata e diagnosi

Archivio completo: `essentia-0.9.38-build-hotfix-github.zip`, SHA-256 `00924dd730b38c2b902c109897f9f6ab225c28806b03a0c5db89093aa086c14f`, 243 file, CRC valido. Recuperato dalla versione corrente del file Library associato all'ultimo hotfix. Preservata la correzione di compilazione della torcia (`torchTimeout=this::onTorchTimeout`).

In `ControlsModule.dialFeedback`, la prima pressione creava TextToSpeech e controllava subito speechReady, ancora false prima di OnInit. Seguiva il tono DTMF; il callback non aveva alcuna cifra da pronunciare. Inoltre runOnUiThread può eseguire inline su main thread: in caso di callback immediata durante il costruttore il campo speech poteva risultare ancora null. QUEUE_FLUSH sulle cifre successive poteva rimpiazzare una cifra in riproduzione. Difetto confermato dall'analisi del codice; riproduzione audio reale fornita dal committente, non eseguita localmente.

## Correzione

- Preinizializzazione solo sulla schermata Telefono attiva, in modalità voce, suono abilitato, profilo normale, senza esplorazione tattile. Chiamata sia su apertura sia su onResume, compreso ripristino iniziale. Nessun TTS all'avvio Home, e nessuna pronuncia del numero già inserito/ripristinato.
- Stato Java puro IDLE, INITIALIZING, READY, FAILED; tutte le transizioni su main thread. Callback tramite Handler.post (mai inline), token di generazione e verifica dello stato corrente, così una callback vecchia o duplicata non può toccare la sessione nuova.
- FIFO RAM, fino a 16 cifre in attesa, nessuna emissione durante l'inizializzazione. In condizioni normali, appena pronto, pronuncia di tutte le cifre nell'ordine di pressione, comprese ripetizioni. QUEUE_ADD anche a motore pronto evita di cancellare la prima cifra quando arriva la successiva. Utterance ID distinto, senza digit nel valore.
- Scelta offline: mantiene la voce corrente se compatibile con lingua e offline/installata secondo metadati Android; altrimenti sceglie una voce locale installata della lingua, prioritariamente corrispondente al locale esatto (a parità ordine per nome). Controlla isNetworkConnectionRequired, KEY_FEATURE_NOT_INSTALLED e il risultato di setVoice. Non chiama setLanguage per evitare la richiesta implicita di download di dati. Nessun permesso INTERNET o rete aggiunto; il motore esterno resta responsabilità del suo fornitore e può avere un comportamento non verificabile dall'app.
- Su errore inizializzazione, voce incompatibile, rifiuto sincrono di speak o timeout di 5 secondi, rilascia il motore; se consentito un solo DTMF per la cifra più recente in attesa, poi tono per ogni nuova cifra della sessione. Non inizializza il motore a ogni pressione dopo un errore; nuova possibilità alla riapertura/ripresa. Nessun ritardo artificiale inserito nella sintesi normale.
- Su pausa, cambio schermata e destroy: reset, cancellazione timeout e coda, invalidazione callback, stop e shutdown separati anche in caso di eccezione. Verifica di nuovo preferenze, stato Activity, modalità suoneria ed esplorazione tattile prima di svuotare la coda. Restano invariati toni per * e # (in voce, secondo il controllo accessibilità precedente), modalità solo toni, formattazione, chiamate e suggerimenti.
- Limiti e scelte: se oltre 16 cifre durante il caricamento, si conservano le 16 più recenti, input telefonico integrale invariato. Il motore può accumulare la propria coda dopo READY; stop su uscita. Android speak segnala accettazione della richiesta, non prova dell'effettivo audio; non si aggiunge una seconda macchina a stati per errori asincroni di sintesi, che restano da verificare su device. Un cambiamento esterno di ringer/accessibilità dopo l'accodamento nativo non è monitorato continuamente; vincoli ricontrollati all'inizializzazione e all'input successivo e stop al lifecycle. La soglia 5 s è una scelta prudenziale, non una latenza misurata.

### Alternative e fonti

Un ritardo fisso prima di speak non risolve inizializzazioni più lente; il solo prewarm non risolve la gara con la prima pressione. Il solo ultimo carattere perde cifre in caso di tocchi rapidi. Un servizio TTS globale o worker dedicato prolungherebbe il ciclo delle risorse e aumenterebbe complessità senza beneficio dimostrato. Si mantiene il framework Android, senza librerie, polling o servizi.

- Android TextToSpeech: https://developer.android.com/reference/android/speech/tts/TextToSpeech — OnInit, callback anticipata in caso di errore, QUEUE_ADD/FLUSH, stop/shutdown, visibilità servizio TTS.
- Android Voice: https://developer.android.com/reference/android/speech/tts/Voice — lingua, metadato di rete, features.
- Android TextToSpeech.Engine: https://developer.android.com/reference/android/speech/tts/TextToSpeech.Engine#KEY_FEATURE_NOT_INSTALLED — possibile download implicito a setLanguage/setVoice per dati mancanti.
- AOSP TextToSpeech.java: https://android.googlesource.com/platform/frameworks/base/+/master/core/java/android/speech/tts/TextToSpeech.java — conferma documentazione callback anticipata; nessun codice importato.

## Verifiche effettive

| Verifica | Esito |
|---|---|
| scripts/verify_project.py (anche nuove verifiche wiring TTS) | PASS |
| scripts/verify_build_integrity.py (wrapper/checksum/Actions) | PASS |
| scripts/check_translations.py --strict | PASS, 383 chiavi, 24 tag effettivi |
| scripts/test_logic.sh | PASS 22 gruppi, nuovo DialSpeechStateTest: init, prima cifra, ripetizioni, FIFO, prewarm senza audio, timeout, fallimento, overflow, reset, callback duplicate/obsolete, nuova sessione |
| Parser sintattico JavacTask | PASS 54 sorgenti Java applicativi; non type checking Android |
| Gradle :app:verifyNoRuntimeLibraries :app:lintRelease :app:assembleRelease | BLOCCATO prima di Gradle, wrapper 9.6.1 non in cache, download fallito: Network is unreachable |
| SDK Android, adb/emulatore, APK/firma/R8, ascolto e TalkBack reali | NON DISPONIBILI / NON VERIFICATI |

Ambiente locale OpenJDK 21.0.13.1: disponibile modulo jdk.compiler, non launcher javac né ct.sym. Il runner Java è stato eseguito tramite shim temporaneo esterno agli archivi (java -m jdk.compiler/com.sun.tools.javac.Main -source 17 -target 17 al posto di --release 17); una warning di system modules path, nessun errore. Non equivale a compilare con SDK36/Java di CI. La sorgente conserva minSdk 26, compile/targetSdk 36, Build Tools 36.0.0, AGP 9.5.1, Gradle 9.6.1 e nessuna dipendenza runtime dichiarata. Manifest, preferenze, backup, Home, notifiche, traduzioni e workflow restano identici alla baseline. Nessuna firma o APK generato. Test su dispositivo descritti in docs/test_plan.md: voce offline con modalità aereo, primo tasto immediato, pressione rapida, pausa/uscita, cambio profilo, fallback, TalkBack e rotazione, senza chiamate reali.

## Applicazione dell'incrementale

Usare **esclusivamente** la baseline sopra, non la 0.9.37 o il precedente native-usability prima del build hotfix. Estrarre l'incrementale nella radice del repository e sovrascrivere i file omonimi; nessuna eliminazione. LICENSE e NOTICE sono inclusi, invariati. In alternativa estrarre il completo in una directory pulita. Non cambiare chiave di firma. Il pacchetto non è un APK; prima dell'uso su telefono eseguire build e smoke su CI privata, poi verifica manuale. Nessuna pubblicazione effettuata.

### File modificati
- app/src/main/java/it/essentia/launcher/ControlsModule.java
- app/src/main/java/it/essentia/launcher/MainActivity.java
- scripts/test_logic.sh
- scripts/verify_project.py
- master_prompt.md
- readme.md
- readme.it.md
- docs/release_notes.md
- docs/development_history.md
- docs/native_usability_0.9.38.md
- docs/test_plan.md

### File nuovi
- app/src/main/java/it/essentia/launcher/DialSpeechState.java
- tests/DialSpeechStateTest.java
- docs/tts_hotfix_0.9.38.md

Nessun file eliminato. Il report è anche consegnato separatamente, insieme al master prompt consolidato e checksum SHA-256. Gli ZIP sono verificati CRC e per equivalenza byte per byte dell'overlay incrementale sulla baseline rispetto allo ZIP completo.
