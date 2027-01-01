# Essentia 1.0.0-rc.1 — private pre-release candidate

VersionCode 54. Cumulative 0.9.42/0.9.43 with feature freeze and stronger dialpad smoke geometry checks. All local gates PASS; actual Android build, Lint, signing, emulator and device validation open. Not stable; no public distribution. [Report](release_candidate_1.0.0-rc.1.md).

# Essentia 0.9.43 — Native Stability & Efficiency (beta)

VersionCode 53; cancels gallery thumbnail requests and invalidates cache at destruction. Local ADB measurement provenance and failure reporting; three mocked Python test scenarios. Local gates PASS; Android/device validation pending. [Report](native_stability_0.9.43.md).

# Essentia 0.9.42 — Native Usability Refinement (beta)

VersionCode 52. Opens the default SMS application instead of a blank compose screen. Preserves contact SMS; keypad recalculates on body height changes and accounts for actual row gaps. Local gates PASS; Android/device validation pending. [Report](native_usability_0.9.42.md).

# Essentia 0.9.41 — Native Visual Polish (beta)

VersionCode 51. Based on real-device feedback on 0.9.40: visual DND/ringer dialog with dedicated icons, balanced dialpad vertical sizing and existing-contact editing, direct Select/Sort gallery toolbar with compact icon-only Photo/Video toggles, 2x2 visual Alarms grid, icons across all Settings screens and Backup/Restore, and Fabio Parri + BaldPhone Neo credits. 23 Java test groups and static/translation gates pass; Android build and device validation pending. See [report](native_visual_polish_0.9.41.md).

Hotfix della stessa versione (51): ripristinati gli import Android mancanti per Drawable e Gravity, uniformati in minuscolo APK, artefatti CI e checksum. Verifiche locali PASS; build Android ancora da confermare. [Report hotfix](build_hotfix_0.9.41.md).

# Essentia 0.9.40 — Native Interaction (beta)

VersionCode 50. Combines UX polish and interaction refinement directly from the 0.9.38 private TTS hotfix; no intermediate 0.9.39 release. Adaptive flat keypad, stable dialing controls, contextual contact editor, shared touch spacing, list hierarchy and accessible slider labels. 23 Java test groups pass; Android build and device validation pending. See [report](native_interaction_0.9.40.md).

# Essentia 0.9.38 — Private TTS hotfix (beta)

Retains VersionCode 48 and the prior torch compile hotfix. Corrects first-digit feedback during asynchronous TTS initialization; 22 Java test groups, source checks and strict translations pass. Android build/device gates pending. See [report](tts_hotfix_0.9.38.md).

# Essentia 0.9.37 — Native Refinement (beta)

Display-only phone ranking, consistent alternate-number labels, shared TouchGuard haptic gate, callback-confirmed torch requests and gallery tap reset. VersionCode 47; 20 Java groups pass; Android build and device validation pending. See [report](native_refinement_0.9.37.md).

# Essentia 0.9.36 — Native Reliability (beta)

- Separate keyed, silent screen data reads from the bounded discardable preview queue; preserve screen cancellation and silent error handling.
- Reserve a stable footprint for asynchronous list icons; invalidate recycled row bindings on data replacement.
- Optional scroll buttons release the viewport when neither direction can scroll and reassess new top-anchored lists; boundary slots remain stable for scrolling.
- Dial suggestions stay hidden without contacts access and recover on refresh after a grant, without additional permission prompts.
- VersionCode 46; same identity, toolchain, 16 permissions, backup format, translations and notification logic. No new runtime libraries. Local checks and 19 Java groups pass; Android build and device testing pending. See [native_reliability_0.9.36.md](native_reliability_0.9.36.md).

# Essentia 0.9.35 — Native Accessibility (beta)

Optional list/settings scroll buttons (default off), contextual page and media arrows, adaptive Home date spacing, and backup flag. Source baseline; build and device validation not documented.

# Essentia 0.9.34 — Native User Experience / Compile Hotfix (beta)

Noninteractive status rows, native search keys and list context, explicit permission retry. Compile hotfix removed duplicate isResumed and restored keyed quiet reads and cancellation. See [compile_hotfix_0.9.34.md](compile_hotfix_0.9.34.md). Post-hotfix Android CI not documented.

# Essentia 0.9.33 — Native Streamlining (beta)

Consolidamento Home, paginazione, batteria, preferiti, dialoghi, backup e connessione torcia al resume. 19 gruppi Java; build Android aperta. Vedi `native_streamlining_0.9.33.md`.

# 0.9.32 Native Consolidation — 21 dicembre 2026

Per la configurazione e la consegna correnti prevalgono master_prompt.md, release_notes.md e native_consolidation_0.9.32.md. Le istruzioni e le denominazioni nella cronologia seguente sono storiche, non comandi per la release corrente. 0.9.32 conserva SDK36, toolchain e firma della 0.9.31 e consolida rubrica, ricerca, miniature, lifecycle video e audio. Nessuna funzione rimossa.

# BaldPhone Native 0.9.8 Beta — Final Pareto Edition — candidato al collaudo

Launcher Android italiano, indipendente, ispirato a BaldPhone di Uriah Shaul Mandel (vedi LICENSE e NOTICE). Java 17, SDK Android nativo, nessuna dipendenza applicativa esterna, nessuna telemetria, nessuna pubblicità, nessun permesso Internet. Compatibilità dichiarata Android 8.0+ (API 26), target/compile SDK 36. Interfaccia verde petrolio con tema chiaro, scuro, automatico e contrasto elevato, font di sistema e icone vettoriali. La dimensione dell'APK è monitorata, non limitata.

**Stato:** beta, non una release stabile. Sintassi Java, XML, risorse, manifest e workflow verificati staticamente. Non è stata effettuata una compilazione Android in questo ambiente (SDK non installato, accesso al repository Google non disponibile). GitHub Actions deve confermare compilazione e R8; il test su dispositivo è indispensabile, specialmente per SOS e funzioni con permessi speciali.

## Installazione e compilazione GitHub

1. Estrarre il progetto. Aggiornare il repository **sostituendo il suo contenuto**, non limitandosi a sovrascrivere i file: devono scomparire anche i file obsoleti (vedi sotto). Tenere la cartella `.github`.
2. Commit e push. In Actions avviare Android CI, anche tramite Run workflow. Il workflow usa Ubuntu 24.04, Java 17, Gradle 8.13, AGP 8.13.0, SDK 36 e Build Tools 36.0.0.
3. `BaldPhone-Native-debug` contiene un APK debug firmato, installabile per il collaudo. `BaldPhone-Native-build-reports` contiene l'APK release ottimizzato **non firmato**, il report delle dipendenze e il JSON dimensione/SHA-256. Il report non impone un limite di dimensione.
4. Controllare l'esito di **tutti** i passaggi. In caso di errore, allegare il report disponibile e le prime righe dell'errore.
5. Impostare il launcher come Home da Impostazioni BaldPhone. Mantenere un launcher alternativo disponibile durante il collaudo.

Per aggiornare un'installazione esistente è necessaria la stessa firma. GitHub runner effimeri possono creare chiavi debug diverse tra le esecuzioni; un nuovo APK debug potrebbe richiedere la disinstallazione del precedente (perdita dati). La firma release stabile è predisposta. Vedi `docs/signing.md`; non è inclusa una chiave privata.

Build locale (con SDK e JDK già installati): `./gradlew :app:assembleDebug :app:assembleRelease -x :app:lintVitalRelease` (Windows CMD: `gradlew.bat ...`).


## Cosa include

- Home con scelta e ordinamento dei collegamenti, 1–3 colonne adattive, 8 funzioni essenziali (quante entrano nello spazio reale), Home fissa senza scorrimento verticale, collegamenti rimanenti in Altre funzioni, preferiti rapidi, data/ora, avviso visivo batteria bassa nella Home e dialogo nelle schermate attive (in background rimane l’avviso di sistema), contatore notifiche non ancora viste nel centro BaldPhone.
- Rubrica nativa con ricerca, foto quando accessibili, preferiti, scheda, SMS e chat; creazione e modifica di nome, cognome, numero selezionato, aggiunta di un altro numero, prima email e foto della scheda; collegamento guidato di possibili duplicati; editor Android per campi avanzati. Registro chiamate integrato con accesso facoltativo. Chiamate sempre tramite compositore di sistema (Dual SIM e conferma nel telefono di sistema).
- SOS nascosto di default nella Home. Attivabile da Impostazioni → Aspetto → Mostra pulsante SOS nella Home; la scelta viene salvata. SOS con 112 predisposto nel telefono di sistema, ulteriore conferma preventiva e due contatti personali. Non è un servizio di emergenza certificato. Il collegamento Mappe permette all'utente di condividere la posizione manualmente nell'app esterna.
- Assistente vocale con comandi italiani limitati, inclusi apri contatti, apri WhatsApp, apri foto, torcia, notifiche, chiama un contatto della rubrica, con scelta in caso di omonimi. Riconoscimento locale API 31+ se disponibile; servizio di sistema alternativo solo su scelta esplicita (può usare Internet indipendentemente da BaldPhone); comandi testuali di riserva. Nessuna AI o registrazione audio incorporata.
- Galleria MediaStore, album per cartella, paginazione, miniature anche su API 26–28 tramite API legacy, zoom con pulsanti/pinch/trascinamento, video, condivisione Android e cancellazione con conferma. Android 14+ supporta accesso parziale alle foto; gli elementi del photo picker non sono necessariamente eliminabili tramite lo stesso URI: usare gli album. Android 8–9 richiede scrittura per eliminare, Android 10 conferma RecoverableSecurityException, Android 11+ conferma MediaStore. Ricerca album, ordinamento, navigazione precedente/successivo e swipe, selezione multipla, condivisione e cestino, recupero dei file accessibili e richieste di eliminazione da API 30. Non crea album né sposta contenuti tra cartelle.
- Centro notifiche raggruppato per app, apertura e rimozione quando consentita. Non salva i contenuti; conserva localmente gli identificativi hash delle notifiche attive già viste e aggiorna il centro su evento con controllo periodico di riserva. Android può nascondere contenuti sensibili o impedire la concessione del permesso, specialmente in installazioni sideload.
- Controlli rapidi torcia, volume, luminosità della finestra o del sistema con permesso speciale, Wi-Fi/Bluetooth e impostazioni tramite pannelli Android.
- Accessibilità: testo grande, contrasto, protezione tocchi dei pulsanti principali nelle schermate interne (pressione configurabile, attivazione al rilascio); conferma Home opzionale, feedback sonoro e aptico, preset standard/grande/protetto, riduzione del ripple. Non c'è un'integrazione TalkBack dedicata; rimangono i controlli nativi e le descrizioni standard.
- Tastiera italiana opzionale, feedback, tema e selettore tastiere Android (anche vocale se installata). Nessun dizionario predittivo.
- Sveglie, timer, cronometro e relativi dettagli affidati all'orologio Android.

## Permessi

`READ_CONTACTS`, `WRITE_CONTACTS` (editor e collegamento duplicati) e `READ_CALL_LOG` richiesti aprendo le sezioni, non all'avvio. Il registro è un permesso soggetto a restrizioni; può non essere concedibile, nel qual caso si apre il telefono di sistema. `READ_MEDIA_*` / storage per galleria, `WRITE_EXTERNAL_STORAGE` solo fino ad API 28 per eliminazione, `CAMERA` per torcia, `RECORD_AUDIO` per riconoscimento locale, `MODIFY_AUDIO_SETTINGS` per volume, `WRITE_SETTINGS` opzionale per luminosità globale, `SET_ALARM` per delega. Accesso notifiche e tastiera richiedono attivazione esplicita nelle impostazioni. Nessun accesso Internet diretto, nessuna chiamata diretta, overlay o installazione pacchetti. Le app esterne hanno politiche e permessi propri.

## Rimozioni da applicare al repository precedente

Eliminare i seguenti file, altrimenti i sorgenti obsoleti o le risorse inutilizzate rimarranno nel progetto:

- `[historical Java package]/ReminderStore.java`
- `[historical Java package]/ReminderReceiver.java`
- `[historical Java package]/RescheduleReceiver.java`
- `app/src/main/res/drawable/ic_pill.xml`
- `app/src/main/res/drawable/ic_notes.xml`

Rimosse le relative voci della Home, receiver, permessi di sveglie esatte/boot/notifiche promemoria e funzionalità appunti. La migrazione locale rimuove i dati di appunti e promemoria della versione precedente al primo avvio; **non è reversibile**. Le altre preferenze e i preferiti vengono conservati se l'aggiornamento Android riesce con la stessa firma. Le nuove voci possono essere aggiunte da Impostazioni > Pulsanti della Home; i nuovi utenti le trovano nella Home essenziale o in Altre funzioni.

La versione 0.2.1 ha rimosso il collegamento dedicato alle videochiamate dalla scheda contatto, mantenendo chiamate vocali, SMS, chat WhatsApp e riproduzione video. Le altre esclusioni concordate non vengono introdotte: raggruppamento/nascondimento app, lettura pulsanti/notifiche, calcolatrice, calendario, appuntamenti, gestione familiare, tutorial, aggiornamento interno, scheda medica, modalità mancini/destrimani, predizione tastiera, filtri notifiche.

## Documentazione

- `docs/functional_status.md`: stato dettagliato per numero originale.
- `docs/test_plan.md`: test manuali obbligatori e limiti della verifica statica.
- `scripts/verify_project.py`: policy sorgente e manifest.
- `scripts/apk_report.py`: report dimensione, SHA-256 e assenza di librerie native negli APK.

Licenza Apache-2.0. Il progetto non è la distribuzione ufficiale BaldPhone.

## Novità 0.4.0

- Editor interno: nome, cognome, numero selezionato e prima email della scheda sorgente. Operazioni in batch sul provider, validazione e conferma esplicita tramite Salva. Foto, più email e altri campi avanzati restano nell'editor Android.
- Collegamento guidato di due schede con numero coincidente, tramite aggregazione Android e conferma esplicita. Nessuna eliminazione delle schede sorgente. Account di sola lettura o restrizioni del provider possono impedire l'operazione.
- Cestino: elenco dei contenuti autorizzati, selezione paginata e richiesta di ripristino da Android 11. Funziona solo per elementi accessibili e non ancora scaduti; il sistema conferma l'operazione.
- Foto contatti, cronologia chiamate e miniature multimediali: lavoro in background con cache in memoria limitata e code limitate per miniature. Le foto contatto non sono più decodificate direttamente nel thread grafico.
- Layout centrato a larghezza massima su tablet e schermi ampi, visualizzatori adattivi, transizione leggera disattivabile. Nessun layout dual-pane specifico per le cerniere dei pieghevoli.
- Gestione dei permessi negati con accesso facoltativo alle impostazioni, torcia con attesa dell'inizializzazione, ricerca contatti più tollerante ad accenti e separatori.
- GitHub carica l'APK debug prima della build release; 28 asserzioni Java autonome nella 0.4.0, controllo statico, verifica firma, dimensione e SHA-256. Firma release con chiave dell'utente sempre facoltativa.

## Limiti residui

- Rubrica limitata ai contatti con numero; l'editor Android resta disponibile per tutti i campi non gestiti internamente. Nessuna fusione distruttiva automatica. Il collegamento dipende dal provider.
- Il cestino non può mostrare o recuperare file a cui Android non concede accesso. Non si aggirano permessi o restrizioni.
- L'avviso di batteria in background rimane quello del sistema. Nessun servizio permanente aggiunto.
- La modalità a pressione prolungata si applica ai pulsanti condivisi, non a ogni controllo nativo di Android. Le animazioni del sistema non sono gestite da BaldPhone.
- I test Java eseguiti qui non sostituiscono la compilazione con SDK Android, R8, la verifica di firma con chiave reale, i test strumentali o i test su telefono. Il progetto è una versione di sviluppo, non una release certificata.

## Novità 0.9.1 Beta

- Editor interno: modifica del numero selezionato, aggiunta di un altro numero, scelta o rimozione della foto della scheda selezionata, ridimensionamento locale e salvataggio in batch. La scheda mostra gli altri numeri dello stesso contatto. Gli altri campi restano nell'editor di sistema.
- Comandi vocali aggiuntivi in italiano: mostra rubrica, vai alla galleria, chiamate perse, luminosità, timer, tutte le app. Non si eseguono chiamate dirette.
- Feedback di caricamento nella foto e nell'editor, input uniformati, pulsante indietro compatto, icona adattiva e schermata di avvio Android 12+.
- Aggiornamento notifiche su evento, controllo chiamate perse durante la permanenza in Home, intervallo di aggiornamento periodico più lungo e controllo delle autorizzazioni al ritorno in foreground.
- Firma stabile facoltativa per build ordinarie; pubblicazione GitHub Release automatica solo al push del tag corrispondente alla versione e se presente l'APK firmato. La 0.9.1 è marcata prerelease.
- 222 asserzioni Java indipendenti da Android. Workflow manuale `Android emulator smoke test` su API 26, 30 o 36; genera screenshot e log e non attiva SOS o chiamate, non concede permessi né modifica contatti o media. È predisposto, non eseguito in questo ambiente.

## Come arrivare alla 1.0

Prima di un tag stabile seguire `docs/release_checklist.md`: build reali, verifica di firma e aggiornamenti, smoke test e collaudo manuale. Le modifiche fotografiche dipendono dai provider contatti; la foto aggregata può appartenere a un'altra scheda e non essere rimossa dalla modifica di una singola scheda. L’orientamento EXIF viene gestito quando leggibile; immagini con metadati non supportati possono richiedere una correzione nel visualizzatore di sistema. I campi avanzati restano delegati all'editor Android. Dopo terminazione del processo si torna in Home; preferenze e preferiti persistono, le modifiche non ancora salvate no.

## Novità 0.9.3 — scorciatoia previsioni

- Pulsante Meteo compatto accanto all’orologio (accanto a OGGI su schermi stretti o con caratteri molto grandi), visibile di default, disattivabile in Impostazioni → Aspetto. SOS resta nascosto di default.
- Apre l’assistente Android con la richiesta di previsioni per oggi e domani nell’extra QUERY, a titolo di tentativo: ACTION_ASSIST non garantisce che l’assistente accetti il testo né che risponda a voce. Se necessario, pronunciare la domanda. In assenza dell’assistente è possibile aprire una ricerca esterna; disponibile anche da Impostazioni → Telefono.
- Nessuna richiesta diretta di rete, geolocalizzazione, cache meteo, configurazione città o dipendenza applicativa. I dati della città/cache della 0.9.2 vengono rimossi al primo avvio; la preferenza di visibilità è conservata. L’assistente o browser può utilizzare rete, posizione e account in base alle proprie impostazioni.
- Il comando «meteo» o «previsioni meteo» nell’assistente interno apre la stessa scorciatoia.
- Il comportamento effettivo dipende dal dispositivo e dall’assistente installato, da verificare su telefono.

## Novità 0.9.4 — Usability Edition

- Home fissa: non usa ScrollView. La griglia considera la larghezza e l’altezza realmente disponibili dopo barre di sistema, orologio/data/batteria e comandi inferiori. Le dimensioni del testo non vengono ridotte per forzare il contenuto. Su schermi molto piccoli, font grandi, con preferiti o SOS attivo, possono essere visibili meno pulsanti.
- Default: Telefono, Contatti, WhatsApp, Messaggi, Chiamate, Notifiche, Fotocamera, Foto. Le preferenze esplicite di ordine/colonne/visibilità esistenti restano invariate. I preferiti configurati vengono prima della griglia delle funzioni e possono essere consultati anche in Altre funzioni.
- Altre funzioni sempre accessibile; contiene tutti i collegamenti, con quelli non visibili prima. Tutte le app è un pulsante fisso dove c’è spazio, altrimenti si trova in cima ad Altre funzioni. Il pulsante SOS resta nascosto di default. Meteo continua a delegare le previsioni all’assistente di sistema.
- Notifiche e chiamate perse: indicatori testuali e cromatici, anche in Altre funzioni quando i rispettivi pulsanti non sono visibili. I conteggi richiedono le autorizzazioni Android.
- Navigazione: Indietro e Home nelle schermate interne; queste possono scorrere verticalmente. Impostazioni divise in Aspetto, Pulsanti della Home, Suoni e vibrazione, Tastiera e Avanzate. Le autorizzazioni hanno una schermata dedicata.
- Pulsanti più leggibili, feedback visivo anche senza animazione, icona distinta per chiamate recenti, messaggi più chiari e contrasto verificato per i colori di base. Accenti dinamici utilizzati solo se sufficientemente contrastati.
- Elenco app: caricamento asincrono delle app e icone, ricerca normalizzata, gruppi progressivi di 40 risultati e indicazione di elenco vuoto.

Limiti: la resa reale su schermi estremamente piccoli, font di sistema molto grandi, modalità landscape e interazioni con tastiere/app esterne deve essere collaudata. La beta non è una certificazione di accessibilità; dialoghi e app esterne sono in parte gestiti da Android.

## Novità 0.9.5 — Neo Inspired

- Protezione facoltativa dei tocchi nella Home: sensore di prossimità, finestra di 3 secondi, blocco temporaneo di 2 secondi dopo 4 tocchi. Disattivata inizialmente; funziona solo se il sensore è disponibile, non usa overlay né servizi di accessibilità. Non blocca le altre app.
- Notifiche: priorità per chiamate, sveglie e messaggi; riconoscimento delle chiamate perse tramite pacchetto del dialer, categoria, canale e metadati; rimozione dei riepiloghi duplicati se sono presenti notifiche figlie. Indicatori sui pulsanti WhatsApp, SMS e app personalizzate. Si tratta di notifiche attive non ancora viste nel centro BaldPhone, non del numero certo di messaggi non letti. Il registro chiamate autorizzato resta la fonte primaria delle chiamate perse; altrimenti si usa il numero delle notifiche di chiamata persa riconosciute.
- Impostazioni → Pulsanti della Home → App personalizzate nella Home: aggiungere o rimuovere collegamenti alle app installate; poi selezionare e riordinare come gli altri pulsanti. Le app rimosse dal telefono conservano un collegamento sostituibile. I preferiti restano configurabili separatamente.
- Batteria grafica e stato della suoneria; quest’ultimo è disattivabile in Impostazioni → Pulsanti della Home. La scelta di suoneria/vibrazione/silenzioso può essere limitata da Android (in tal caso aprire le impostazioni audio). Nessun accesso automatico a Non disturbare. La Home resta fissa; su schermi corti i pulsanti eccedenti vanno in Altre funzioni.
- Storico chiamate dalla scheda contatto, ricerca per numeri normalizzati esatti associati alla scheda, senza euristiche che possano attribuire chiamate ad altri contatti. Caricamento di 60 risultati alla volta per rubrica e chiamate. La query usa un cursore del provider: non accumula l'intera rubrica nella lista principale, ma può dover scorrere le righe precedenti per filtrare e paginare; ricerca vocale e duplicati possono ancora leggere l’intera rubrica.
- Observer delle sorgenti dati e rilevamento modifiche alle app, attivi durante l’uso di BaldPhone. Aggiornamento automatico quando compatibile con lo stato della schermata; pulsanti Aggiorna per le ricerche e gli album aperti, senza interrompere una selezione. Gestione comune delle richieste di autorizzazione semplici; la selezione parziale foto Android 14+ conserva il flusso speciale.
- Nessuna nuova dipendenza applicativa né nuovo permesso runtime. Consultato il sorgente BaldPhone Neo, Apache 2.0; attribuzione in NOTICE. Nessun blocco rapido dello schermo perché richiederebbe autorizzazioni aggiuntive e non è tra le dieci integrazioni selezionate.

97 asserzioni Java autonome (72 precedenti + 25 nuove). Controlli statici e sintassi effettuati; compilazione Android, prova su emulatore e collaudo su telefono non eseguiti qui.


## Novità 0.9.6 — Pareto Edition

- Home fissa: batteria e modalità audio sulla stessa riga, avviso testuale se silenziosa o in vibrazione; menu inferiore unico Altre funzioni. Tutte le app rimane in Altre funzioni e può essere aggiunta esplicitamente alla griglia. Su schermi corti con testo grande, Meteo può essere spostato nel menu.
- Griglia: si misura ogni pulsante, si calcola il prefisso che entra realmente, si utilizzano altezze per riga e si distribuisce lo spazio residuo. L’ordine personalizzato non cambia. I contatti rapidi vengono dopo i collegamenti scelti, quindi non li spostano: per averli direttamente in Home su uno schermo piccolo si possono ridurre i pulsanti scelti; restano accessibili in Contatti e Altre funzioni.
- Telefono: comandi + e Cancella cifra affiancati; pulsante Chiama dopo il tastierino; chiamata rapida dai preferiti senza aprire la scheda. Le telefonate restano affidate al compositore Android.
- Chiamate perse: se rilevate, il pulsante Chiamate apre l’elenco filtrato; Tutte le chiamate permette di tornare al registro completo. Se il registro non è accessibile si usa il dato delle notifiche, senza sommarlo.
- Notifiche: un'unica lettura dei contatori per aggiornamento, avviso nel menu senza sommare contatori sovrapposti; notifiche prioritarie prima dei comandi di configurazione.
- Autorizzazioni: spiegazioni relative alla funzione e possibilità di riprovare quando Android lo consente, altrimenti collegamento alle impostazioni.
- Test: 172 asserzioni Java indipendenti (97 precedenti + 75 nuove), verifica statica delle risorse; smoke test esteso al tastierino e allo swipe della Home. Compilazione Android, emulatore e usabilità su smartphone ancora da confermare.

## Novità 0.9.8 — Final Pareto Edition

- Rubrica A–Z: sezioni alfabetiche cliccabili, selettore accessibile da ogni intestazione o dal pulsante A–Z. Le lettere assenti dalla ricerca corrente sono disabilitate. Accenti normalizzati; numeri/simboli e alfabeti diversi da A–Z in `#`. I dati dei contatti telefonici vengono letti asincronamente in un'unica lista di metadati; fotografie caricate solo su richiesta delle righe riciclate. Il salto non filtra la lista.
- Home fissa: segnale grafico e connessione nella riga di stato quando lo spazio lo consente, niente riga aggiuntiva; avvisi batteria persistenti. Su schermi molto corti modalità compatta; stato completo in Controlli rapidi. Pagine secondarie senza duplicati dei pulsanti visibili nella Home. Se nessuna tessera entra con dimensioni leggibili, selettore di funzioni di emergenza (dialogo scorrevole, non la Home).
- Ripristino dello stato di rubrica, preferiti, registro generale, app e notifiche tramite stato Android dell'Activity. La posizione è un indice di riga; modifiche alla sorgente possono spostare gli elementi. Non si salvano contenuti delle notifiche in tale stato. La galleria conserva la navigazione in sessione.
- Registro chiamate con ListView e navigazione uniforme; notifiche con righe riciclabili e ancoraggio al loro identificativo durante gli aggiornamenti, quando ancora presenti. Contatori aggiornati su revisione. Chiamate rapide accessibili anche tramite pulsante esplicito.
- 268 asserzioni Java autonome superate, controlli statici e parsing Java. Compilazione Android, layout e prove reali ancora da effettuare. Nessuna nuova autorizzazione o dipendenza applicativa.

## Novità 0.9.7 — BIG Inspired (storico)

Implementazione indipendente in Java nativo, ispirata a soluzioni di usabilità osservate nella suite BIG. Non include codice, immagini o librerie dei relativi APK.

- Altre funzioni in pagine fisse con Indietro, Home, Avanti e indicatore di pagina. La capienza dipende dalla misura effettiva; su viewport estremamente corti occorre collaudare la leggibilità.
- NativeDesign centralizza sfondi, colori dei controlli, tipografia e binding dei pulsanti; il tema e alcuni layout specifici restano in MainActivity.
- NativeList riutilizza le righe in rubrica, preferiti, chiamate e applicazioni. Pagine dati da 60 elementi per contatti e chiamate; pulsanti espliciti di scorrimento facoltativi (attivi di default), anche in notifiche e galleria. Ricerche, offset e posizione mantenuti in memoria durante la sessione; non sono uno stato persistente dopo terminazione del processo. Su cambiamenti alla sorgente dati le posizioni sono approssimate per indice.
- Preferiti separati dalla rubrica, gestione contatti da Gestisci; accesso rapido dal tastierino e chiamate rapide 1–9 configurabili su preferiti. Richiedono conferma e aprono il telefono di sistema; pressione rapida disabilitata quando è attiva la protezione a pressione prolungata.
- Tastierino con cancellazione completa, formattazione nativa condizionata alla disponibilità del formato locale e numeri ridimensionati dopo misurazione. Foto contatti configurabili in tre dimensioni.
- Indicatore di connessione e livello segnale disponibile, senza GPS né permesso Internet. Nuovo permesso normale ACCESS_NETWORK_STATE; nessun nuovo permesso runtime. Segnale sconosciuto indicato da ?, non da 0. Dati dipendenti dal dispositivo e dalla SIM predefinita, non monitoraggio multi-SIM. Su schermi corti il dato resta nei Controlli rapidi.
- Avviso batteria scarica con dialogo persistente fino alla conferma in primo piano; altri messaggi già presenti non sono tutti convertiti in avvisi persistenti. Protezione opzionale dei bordi solo in Home e Altre funzioni, disattivata di default.
- Scorciatoie web HTTP/HTTPS con nome e URL, aperte nel browser esterno; icone delle app caricate asincronamente alla creazione/riutilizzo delle righe, con verifica del binding. Galleria e notifiche mantengono le loro liste esistenti e ripristinano approssimativamente lo scroll; non convertite a ListView in questa beta.
- 222 asserzioni Java autonome (172 precedenti + 50 nuove). Verifiche statiche superate. Build SDK Android, verifica delle API effettive, R8 e collaudo grafico/utente restano da eseguire.
