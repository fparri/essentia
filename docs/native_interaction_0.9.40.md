# Essentia 0.9.40 — Native Interaction

Data: 31 dicembre 2026. Beta sorgente privata, VersionName **0.9.40**, VersionCode **50**. Unisce la proposta Native UX Polish (0.9.39) e Native Interaction (0.9.40) su richiesta del committente: nessuna release intermedia 0.9.39 distribuita.

## Baseline e diagnosi

Sorgente completo verificato: `essentia-0.9.38-tts-hotfix-github.zip`, SHA-256 `f3ea986c1c79544c4f51149dacdeb3eceb4c3560bc74125192d0155943474c5b`. Il checksum della precedente consegna corrisponde. Conservati hotfix torcia e TTS. La segnalazione sul layout di Telefono è documentata dallo screenshot del committente: area inutilizzata sopra la griglia, tasti verticalmente quasi a contatto, gradienti differenti dal resto dell'app, icona cancella non centrata e gerarchia di Chiama debole.

Analisi sorgente: DialSuggestions costruiva sempre due righe anche senza risultati (quando accesso concesso); altezza calcolata linearmente con fontScale. MainActivity sceglieva layout fisso tramite soglia di screenHeightDp e dimensionava testo in pixel con scaledDensity. NativeDesign applicava esplicitamente un gradiente al tastierino, pur avendo superfici secondarie piatte. Il margine verticale tasti era 4 dp contro 10 dp orizzontali. Altrove i margini di vari controlli e liste erano 4–6 dp. Non si presume che ogni schermata abbia un difetto riprodotto sul device.

## Interventi effettivi

| Ambito | Modifica |
|---|---|
| Telefono | Griglia 3 × 4 piatta, contrasto numeri elevato, quattro righe uniformi, 8 dp orizzontali e verticali, 12 dp tra gruppi. Campo numero con stile input condiviso, padding allineato e dimensioni sp nativi; testo numero e griglia LTR anche in locale RTL, hint/testo accessibili attraverso EditText nativo. Minimo tasti 56 dp e massimo del minimo 100 dp in funzione del viewport misurato (il contenuto può aumentare l'altezza). ScrollView come fallback anche con font molto grandi; nessuna soglia arbitraria di screenHeightDp per decidere se il telefono deve essere fisso. |
| Stabilità del tastierino | Suggerimenti realmente presenti soltanto dopo Chiama, pannello GONE senza match o accesso. Due risultati visibili nell'elenco e pulsante altri risultati conservati, nessun segnaposto invisibile. Budget di dimensione fissato per sessione/viewport, non in funzione del risultato asincrono. |
| Comandi telefonici | Chiama verde scuro/testo bianco e icona centrata sopra il testo, anche nella scheda contatto; accent della palette in alto contrasto/colori dinamici. Cancella centrato; + grande e inserito una sola volta all'inizio per il prefisso. Inserzione/cancellazione rispettano selezioni invertite, fallback a fine numero se nessun cursore. Formattazione, validazione chiamate, codici servizio e conferma permessi preservati. |
| Nuova azione contestuale | Salva contatto solo se NativeLogic.validPhone (numero, non codici servizio), usa editor Android ACTION_INSERT_OR_EDIT con MIME Contacts.CONTENT_ITEM_TYPE ed extra PHONE. L'utente decide se aggiungere a contatto esistente o crearne uno; non è scritto nulla automaticamente da Essentia. Nessun permesso nuovo. Se il provider non esiste, messaggio nativo di funzione indisponibile già presente. |
| UI condivisa | 8 dp minimo per i margini positivi del helper navParams/addNav, 8 dp divider NativeList, 8 dp frecce scroll quando visibili/invisibili, 16 dp margini secondari (media 8 dp; Home 12 dp). Look secondario coerente, angolo 14 dp dei pulsanti condivisi e bordo/focus espliciti. Home/Altre funzioni conservano colori, arte, gradienti e navigazione. |
| Rubrica, preferiti, registro, applicazioni | Gerarchia del testo: prima riga in grassetto per righe con più linee, senza eliminare dati o alterare ranking. Messaggi diversi per rubrica senza contatti e ricerca senza corrispondenze. Scheda profilo informativa senza ripple interattivo, azione Chiama primaria riconoscibile. Foto, editor, unione, preferiti, storico, SMS e WhatsApp preservati. |
| Notifiche | Interventi solo di presentazione: gerarchia lista condivisa, comando esplicito con icona e stato vuoto informativo non cliccabile. Nessun cambiamento a NoticeService, NotificationRules, TileBadge, badge/contatori, ordine, markSeen, apertura o cancellazione con conferma. |
| Controlli rapidi | Nomi accessibili a SeekBar e più/meno, separazione 8 dp; ripristinata leggibilità/ergonomia del gruppo. Nessuna modifica alla logica di lettura/scrittura di volume, suoneria/DND, luminosità, batteria o gestione torcia. |
| Galleria | 8 dp tra celle e toolbar; calcolo da larghezza body misurata quando disponibile, fallback configurazione; conservate 2/3 colonne adattive, selezione, griglia e operazioni esistenti. Nessuna modifica a cestino, URI, MediaStore, journal o video. |
| Impostazioni | Beneficiano di bordi, focus, margini secondari, gap dei controlli, raggio coerente (righe impostazioni compatte 12 dp), spazio delle frecce scroll. Categorie e preferenze esistenti preservate. |

### Scelte e limiti espliciti

- Mostrare i suggerimenti sopra la griglia richiederebbe una zona riservata oppure lo spostamento dei tasti. Scelto dopo Chiama, senza righe vuote; una piccola finestra o caratteri grandi possono richiedere scorrimento. Il budget per una/due righe in funzione dello spazio può lasciare margine **dopo** Chiama quando non ci sono risultati; non riserva viste vuote. Il tasto Chiama resta nello stesso gruppo e non cambia posizione all'arrivo dei suggerimenti. Il fit misura viewport e contenuto, non è un benchmark o prova UI.
- Il numero lungo rimane leggibile tramite scorrimento orizzontale, selezione nativa e accessibilità; non è garantita la visualizzazione integrale contemporanea su schermi arbitrariamente piccoli. Non introdotto un campo multilinea che sposterebbe la griglia durante la digitazione.
- Salva contatto appare con ogni numero sintatticamente valido (anche noto o senza accesso rubrica), dopo i risultati. Non esiste un nuovo criterio di riconoscimento del numero sconosciuto o deduplication automatica; l'editor di sistema può aggiungere a un contatto esistente. Conservato editor preesistente.
- La nuova palette Chiama usa colore funzionale verde in chiaro/scuro normali; rispettate le preferenze dinamiche e alto contrasto. Icona sopra al testo, scelta di implementazione nativa per centrare i due elementi senza rendering custom aggiuntivo. Contrasto dei due nuovi colori verificato numericamente (>=4,5:1); non equivale a verifica totale di contrasto o certificazione.
- Mantenuta la regola di almeno 48 dp dove lo spazio fisico lo consente; su schermi estremamente stretti/toolbar compatte e font grandi serve una prova Android. La spaziatura 8/12/16 è un criterio progettuale, non un risultato misurato in ogni schermata. Non si è rifatta alcuna funzione protetta. Non sono state introdotte librerie, servizi, gestori grafici o preferenze; niente T9, cloud, meteo, IME o assistente nuovo.
- Nessun profiling delle prestazioni: la minore duplicazione di righe vuote e l'assenza del listener geometry-to-pixel per ogni tasto non autorizzano claim su RAM, CPU o batteria. Ottimizzazioni prestazionali e collaudo sistematico demandati alla prossima fase, non realizzati a priori.

## Ricerca tecnica e alternative

Consolidamento con standard Android/Views nativi e dati del committente; non importato codice esterno. Le raccomandazioni di progettazione per utenti anziani supportano controlli grandi, separati e interfaccia semplice. L'uso di una griglia fissa pesata, layout percentuali in pixel o librerie di adaptive layout è stato scartato: preferiti LinearLayout/ScrollView, misure reali, sp, gap e fallback. La delega all'editor di Android evita duplicazione del flusso di salvataggio, permessi ed errori di scrittura. Fonti consultate:

- Android Developers — accessibilità Views: https://developer.android.com/guide/topics/ui/accessibility/views/apps-views
- Android Developers — responsive/adaptive design Views: https://developer.android.com/develop/ui/views/layout/responsive-adaptive-design-with-views
- Android Developers — font scaling non lineare: https://developer.android.com/about/versions/14/features#non-linear-font-scaling
- Android Developers — modificare contatti con intent: https://developer.android.com/identity/providers/contacts-provider/modify-data
- Android Developers — TextView: https://developer.android.com/reference/android/widget/TextView
- Design Guidelines of Mobile Apps for Older Adults: Systematic Review and Thematic Analysis (2023): https://pmc.ncbi.nlm.nih.gov/articles/PMC10557006/ . Raccomandazioni su semplicità, dimensione e distanza dei controlli, non un test su Essentia.

## Verifiche eseguite

| Prova | Esito |
|---|---|
| SHA-256 baseline e CRC archivi | PASS |
| scripts/verify_project.py | PASS (aggiunte verifiche wiring 0.9.40; precedenti politiche preservate, sostituito controllo vecchio placeholder con GONE e solo risultati) |
| scripts/verify_build_integrity.py | PASS |
| scripts/check_translations.py --strict | PASS, 383 chiavi e 24 tag lingua effettivi; XML dei cataloghi identico alla baseline |
| scripts/test_logic.sh | PASS 23 gruppi Java, nuovo NativeInteractionTest 458 asserzioni; aggiornati quattro test soglia layout in DialGalleryTest con calcolo nuovo, conservati gli altri casi; DialSpeechStateTest ancora PASS |
| JavacTask parse sorgenti | PASS 54 Java, solo sintassi |
| Confronto byte per byte delle aree protette | PASS Manifest, risorse, workflow, DialSpeechState, NotificationRules, NoticeService, TileBadge, SettingsTransfer, HoldPress, TouchGuard, ScreenReads |
| :app:verifyNoRuntimeLibraries :app:lintRelease :app:assembleRelease | BLOCCATO prima di Gradle: distribuzione 9.6.1 non in cache, download fallito Network is unreachable |
| SDK Android/ADB/emulatore, R8/Lint, APK firmato, rendering, accessibilità reale, firma e installazione | NON DISPONIBILI / NON VERIFICATI |

OpenJDK 21.0.13.1 (modulo compiler, senza launcher javac/ct.sym). Runner Java tramite shim esterno temporaneo con -source 17 -target 17 al posto di --release 17; nessuna modifica al comando di CI. Warning system modules path, nessun errore. I test sintetici non provano compilazione Android né layout osservato su smartphone. Test manuali in docs/test_plan.md, in particolare primo tasto vocale, tasti non attaccati, suggerimenti dopo Chiama, font grandi, editor contatti, TalkBack, A32 GSI e POCO F6. Non usare dati reali o chiamate reali in test.

## Configurazione e consegna

Java 17, minSdk 26, compile/targetSdk 36, Build Tools 36.0.0, AGP 9.5.1, Gradle 9.6.1; stessa identità, Manifest (16 permessi), nessuna nuova dipendenza runtime dichiarata, stesse traduzioni, chiavi preferenze e backup. VersionCode 50. Non pubblicato alcun APK o tag. Nessuna firma generata. Tutti i file di consegna minuscoli, nomi classi Java e LICENSE/NOTICE tecnici conservati.

ZIP incrementale solo per la baseline 0.9.38 TTS hotfix indicata sopra (non per build hotfix precedente e non per 0.9.37). Estrarre nella radice del repository sovrascrivendo file corrispondenti; nessuna eliminazione. ZIP completo in cartella pulita come alternativa, preservare .github e chiave firma. Verifiche CRC, overlay incremento+baseline byte per byte rispetto al completo e checksum dei file di consegna eseguite prima della consegna. Per la build privata eseguire il workflow normale, verificare report/firma e collaudare su dispositivo.

### File modificati (20)

- app/build.gradle
- app/src/main/java/it/essentia/launcher/ControlsModule.java
- app/src/main/java/it/essentia/launcher/DialSuggestions.java
- app/src/main/java/it/essentia/launcher/GalleryModule.java
- app/src/main/java/it/essentia/launcher/MainActivity.java
- app/src/main/java/it/essentia/launcher/NativeDesign.java
- app/src/main/java/it/essentia/launcher/NativeList.java
- app/src/main/java/it/essentia/launcher/NativeLogic.java
- app/src/main/java/it/essentia/launcher/NoticeModule.java
- app/src/main/java/it/essentia/launcher/PeopleModule.java
- app/src/main/java/it/essentia/launcher/ScrollButtons.java
- docs/development_history.md
- docs/release_notes.md
- docs/test_plan.md
- master_prompt.md
- readme.it.md
- readme.md
- scripts/test_logic.sh
- scripts/verify_project.py
- tests/DialGalleryTest.java

### File nuovi (2)

- docs/native_interaction_0.9.40.md
- tests/NativeInteractionTest.java

Nessun file eliminato. LICENSE e NOTICE inclusi in entrambi gli archivi, invariati.
