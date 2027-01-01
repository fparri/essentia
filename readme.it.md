# Essentia


La Colorful UI usa icone vettoriali illustrate originali, colori stabili per funzione, tema blu scuro predefinito e controlli grandi. Restano disponibili i temi chiaro, di sistema e ad alto contrasto. Il microfono richiama l’assistente vocale configurato in Android, se il dispositivo lo consente.

**Il tuo smartphone, in semplicità.**

[English](readme.md) · [Privacy](privacy.md) · [Licenza](LICENSE) · [Ultima release stabile](https://github.com/fparri/essentia/releases/latest) · [Tutte le versioni e beta](https://github.com/fparri/essentia/releases)

Essentia è una schermata Home gratuita e open source per Android, pensata per chi desidera un telefono più chiaro, tranquillo e semplice da usare. È particolarmente adatta alle persone anziane e a chi trova complicate le interfacce tradizionali. Rimani sempre tu a decidere come usare il telefono.

## Tutto quello che serve, a portata di mano

- **Home semplice:** pulsanti grandi con icone e testi brevi, nessuno scorrimento verticale e accesso alle altre funzioni. Scegli quali pulsanti vedere per primi.
- **Resta in contatto:** telefonate, contatti preferiti, WhatsApp, SMS e rubrica con indice alfabetico. Tocca una lettera per raggiungere direttamente i nomi corrispondenti.
- **Le informazioni importanti:** chiamate perse, notifiche, batteria, modalità suoneria e tacche del segnale telefonico.
- **Foto e ricordi:** scatta fotografie con la fotocamera del telefono, guarda foto e video, condividili e gestisci album e cestino quando Android lo consente.
- **Strumenti quotidiani:** assistente vocale di sistema, torcia, orologio, mappe e regolazioni rapide di luminosità e audio.
- **Il tuo stile:** temi chiaro, scuro e ad alto contrasto, caratteri più grandi, collegamenti personalizzati e protezione facoltativa dai tocchi accidentali.

Per evitare tocchi accidentali, attiva la pressione prolungata in Impostazioni → Protezione e accessibilità. Il pulsante si attiva automaticamente dopo il tempo scelto e vibra se il feedback è attivo. La protezione riguarda Essentia, non la tastiera o le altre app. Puoi aggiungere scorciatoie di altre app alla Home e ad Altre funzioni.

Essentia utilizza le applicazioni del telefono per le chiamate, la messaggistica e altre funzioni esterne; non sostituisce il telefono di sistema né i servizi di emergenza.

In Aspetto puoi scegliere icone illustrate o classiche indipendentemente dal tema. Nelle impostazioni Home puoi scegliere se mostrare per primi i contatti preferiti, con foto quando disponibili, e vedere un’anteprima della disposizione. In Impostazioni puoi esportare o importare una configurazione JSON: contiene anche nomi, numeri e impostazioni delle scorciatoie, non foto o cronologia. Il file non è cifrato: conservalo al sicuro. In Impostazioni → Pulsanti Home puoi disattivare Mostra nomi delle app per ingrandire le icone nella Home e in Altre funzioni; i nomi dei contatti preferiti rimangono visibili.

Il tastierino occupa lo spazio disponibile; dopo tre cifre propone i contatti compatibili, senza completare o chiamare automaticamente. Puoi disattivare i suggerimenti in Impostazioni → Telefono. La galleria apre direttamente le miniature e chiede l’accesso al primo utilizzo. Su Android 11 e successivi puoi disattivare lo spostamento dei nuovi elementi nel cestino in Impostazioni → Foto e video. La disattivazione non elimina i file già presenti, che restano recuperabili finché Android li conserva.

Dalla 0.9.28 il registro chiamate mostra gruppi giornalieri e carica le chiamate precedenti su richiesta. I numeri duplicati dello stesso contatto vengono accorpati solo nella visualizzazione; le schede originali restano intatte. I controlli rapidi indicano lo stato effettivo della ricarica e, se disponibile, il tempo stimato alla carica completa.

## Come installarlo

La galleria scorre in modo continuo, riutilizza le righe e carica miniature adatte alla risoluzione del display. I comandi sono rappresentati da icone; la navigazione occupa una sola riga. Il microfono richiama l’assistente vocale di sistema, se compatibile, senza scegliere un fornitore dentro Essentia. Imposta Essentia come Home predefinita per cercare e aggiungere scorciatoie native in Impostazioni → Pulsanti Home → App personalizzate → Scorciatoie. Le azioni disponibili dipendono dalle app installate. È possibile provare e personalizzare nome, simbolo, colore e posizione. Non viene inviato automaticamente un testo al servizio vocale.

Essentia è progettato per Android 8.0 e versioni successive. La **1.0.0-rc.1 è una candidata privata alla release**, non una versione definitiva. L’APK installabile sarà disponibile nella sezione **Releases** del repository quando sarà compilato, firmato e collaudato. Questo archivio contiene il sorgente, non l’APK.

1. Scarica l’APK firmato da una release attendibile, quando disponibile.
2. Aprilo sul telefono e segui le indicazioni Android. Potrebbe essere necessario autorizzare l’installazione da quella fonte.
3. Apri Essentia. Se desideri usarlo come Home predefinita, seleziona **Imposta come schermata Home** nelle impostazioni.
4. Concedi soltanto gli accessi che ti servono, per esempio alla rubrica o alle fotografie. Puoi modificarli in ogni momento dalle impostazioni Android.

Puoi tornare alla Home precedente dalle impostazioni delle app predefinite di Android. Dalla 0.9.24 Essentia ha un identificativo indipendente: installazione separata rispetto alle beta precedenti. Esporta la configurazione dalla vecchia app e importala nella nuova, prima di disinstallare la precedente. Per gli aggiornamenti successivi usa lo stesso identificativo e la stessa firma.

## Lingue

La lingua viene selezionata automaticamente in base alle impostazioni Android. Da Android 13 puoi anche scegliere una lingua specifica per Essentia nelle impostazioni di sistema. Il catalogo dei testi è disponibile in 20 lingue: italiano, inglese, spagnolo, portoghese, francese, tedesco, cinese semplificato e tradizionale, hindi, arabo, russo, indonesiano, giapponese, bengalese, urdu, turco, coreano, vietnamita, polacco, thailandese e ucraino.

Tutte le 383 risorse traducibili sono coperte per ogni lingua, anche tramite ereditarietà delle varianti regionali. Le traduzioni sono ancora in beta e non sono state revisionate da madrelingua o collaudate su tutti i dispositivi Android. Per le lingue non supportate viene utilizzato l’inglese. Arabo e urdu prevedono l’orientamento da destra a sinistra, ancora da verificare graficamente. Essentia utilizza la tastiera Android che preferisci. Sono incluse anche alcune varianti regionali. [Aiutaci a migliorare una traduzione](docs/translations.md).

## Rispetto della tua privacy

Nessuna pubblicità, tracciamento, telemetria o registrazione di account. Essentia non ha accesso diretto a Internet. Le app esterne che scegli di aprire, compreso l’assistente vocale, possono invece usare Internet secondo le proprie impostazioni. [Informativa sulla privacy](privacy.md).

## Libero e open source

Essentia è distribuito con licenza permissiva [Apache 2.0](LICENSE), che permette anche di studiarlo, modificarlo, ridistribuirlo e usarlo per fini commerciali nel rispetto dei termini. Le attribuzioni sono nel file [NOTICE](NOTICE). È un progetto indipendente ispirato a BaldPhone e BaldPhone Neo, non una loro distribuzione ufficiale.

Per segnalare un problema usa la sezione Issues del repository, indicando modello del telefono, versione Android, lingua e operazioni che causano il problema. Non inserire dati personali.

[Contribuisci alle traduzioni](docs/translations.md) · [Informazioni tecniche](docs/developer.md)

La Home rispetta la scelta di 1–3 colonne, anche sui display stretti se le aree di tocco rimangono sufficienti. La visibilità dei nomi si applica anche alle scorciatoie; i preferiti conservano il nome. La batteria mostra verde (50–100%), giallo (21–49%) o rosso (0–20%) nel tema normale. Il microfono tenta VOICE_ASSIST (sperimentale), VOICE_COMMAND e ASSIST per l’assistente configurato in Android. La compatibilità dipende dal dispositivo. Non viene cambiato l’assistente predefinito. Tocca il controllo audio per alternare suoneria, vibrazione e silenzioso (la vibrazione viene saltata se assente). Se Android blocca il cambio, puoi scegliere «Consenti accesso a Non disturbare», abilitare Essentia nelle impostazioni di sistema e tornare al launcher. Tocca nuovamente il controllo per cambiare modalità. Puoi anche scegliere una modalità alternativa, se proposta, oppure aprire le impostazioni audio. Non vengono cambiate direttamente le regole di Non disturbare. L’elenco delle app ha un indice alfabetico adatto alla lingua. In Impostazioni → Impostazioni avanzate → Diagnostica notifiche trovi un report tecnico temporaneo di sola lettura; copiarlo è facoltativo.

Impostazioni → Backup e ripristino riunisce esportazione e importazione. Le autorizzazioni vengono richieste quando apri o utilizzi la funzione interessata; la concessione è gestita da Android. Le app e le scorciatoie native aggiunte ricevono uno sfondo coordinato automaticamente. Modificalo in Impostazioni → Pulsanti Home → App personalizzate; Automatico ripristina il colore calcolato. Gli stili classico e ad alto contrasto hanno la precedenza.

**0.9.32 — Native Consolidation:** cache temporanea condivisa della rubrica, righe create su richiesta, ricerca cancellabile, ripresa video esplicita, miniature orientate e sincronizzazione audio senza ricostruire la pagina. Nessun nuovo permesso o libreria. Build Android e collaudo ancora aperti.

**0.9.30 — Native UX Refinement:** superfici secondarie più pulite, valori correnti delle impostazioni, anteprima Home con controlli diretti, conferma delle disposizioni predefinite e annullamento dell’ultima modifica dell’ordine. Il selettore delle app usa righe riciclate e permette di tornare alla gestione dei collegamenti. I controlli rapidi mostrano percentuali e aggiornano i valori senza ricostruire la pagina. La galleria evidenzia foto/video e album. La scelta delle foto del contatto usa il selettore di sistema quando disponibile.

**0.9.34 — Native User Experience:** righe informative non interattive, chiavi ricerca app riutilizzate, posizione liste, focus input e riprova esplicita permesso rubrica. Build Android e collaudo aperti.

**0.9.33 — Native Streamlining:** stima ricarica asincrona, ordine scorciatoie deterministico, riuso misure pagine e snapshot backup coerente. Build Android e collaudo aperti.

**0.9.35 — Native Accessibility:** pulsanti di scorrimento opzionali, frecce contestuali e spaziatura della data in Home.

**0.9.37 — Native Refinement:** Selezione dei numeri in rubrica, etichette degli altri numeri, gestione torcia e gesti galleria. Collaudo Android aperto.

**0.9.36 — Native Reliability:** letture dati rubrica separate dalle anteprime sacrificabili; etichette delle liste stabili mentre si caricano le icone, pulsanti di scorrimento che liberano spazio quando non servono e suggerimenti del tastierino coerenti con il permesso rubrica. Build Android e collaudo su dispositivo ancora da effettuare.

**0.9.40 — Native Interaction:** tastierino riprogettato, suggerimenti dopo i comandi di chiamata, editor contatti Android, spaziature uniformate nelle schermate secondarie, gerarchia liste e controlli contestuali. VersionCode 50. Collaudo Android aperto.

**0.9.38 — Native Usability / TTS hotfix:** Verifica del 112 in UE, ordine SOS, pronuncia locale opzionale delle cifre e blocco verticale. Le prime cifre attendono il TTS asincrono senza ripiegare prematuramente sui toni. Collaudo Android aperto.
