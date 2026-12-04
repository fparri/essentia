# Perimetro storico (0.9.8 Beta)

Per il comportamento corrente 0.9.21 consultare README, RELEASE_NOTES e TEST_PLAN. Le righe sottostanti descrivono lo stato storico e non sono una certificazione della versione attuale.

Numerazione originale conservata. Le 37 funzionalità da sviluppare (20 A + 17 B) sono riportate sotto. "Sorgente" significa presente nel codice, non verificato su telefono. Le integrazioni con servizi di sistema sono soggette alla disponibilità e alle policy del dispositivo.

| N. | Funzione | Stato / limite |
|---:|---|---|
| 8 | Ordine Home | Sorgente: sposta su/giù |
| 13 | Contatti rapidi e foto | Sorgente: 0–6 preferiti ordinabili, foto se permesso |
| 17 | Indicatore notifiche | Sorgente: identificativi hash persistenti per notifiche attive già viste |
| 21 | Cronologia | Sorgente: pagine da 60, storico per contatto, permesso ristretto |
| 22 | Rubrica | Sorgente: pagine da 60 contatti con numero, ricerca asincrona, lettura facoltativa |
| 23 | Ricerca | Sorgente: nome/numero |
| 25 | Foto contatti | Sorgente: miniature del provider contatti |
| 27 | Dettaglio contatto | Sorgente: numero, nome, foto, azioni |
| 28 | Chiamata preferiti | Sorgente: apre compositore Android |
| 36 | SOS protetto | Sorgente: nascosto di default nella Home, attivabile nelle impostazioni; conferma e passaggio al dialer; collaudo essenziale |
| 64 | Pressione prolungata | Sorgente: pulsanti dell’app tramite controllo condiviso, non dialoghi nativi o tastiera |
| 65 | Durata | Sorgente: 0/0,5/1/1,5 s e preset |
| 66 | Tocchi accidentali | Sorgente: conferma Home, annullamento gesto spostato o multitouch, attivazione al rilascio |
| 67 | Vibrazione | Sorgente: feedback aptico nativo, dipende dal sistema |
| 71 | Alto contrasto | Sorgente: palette nera/bianca/gialla e temi dialogo; verifica visiva necessaria |
| 75 | Modalità essenziale | Sorgente: 6 collegamenti oltre a contatti rapidi e SOS se abilitato |
| 86 | Centro notifiche | Sorgente: servizio autorizzato, aggiornamento su evento con controllo periodico di riserva |
| 92 | Torcia | Sorgente: CameraManager e TorchCallback, da collaudare |
| 96 | Luminosità | Sorgente: finestra; globale se autorizzata |
| 97 | Volume | Sorgente: multimedia, suoneria, sveglie |
| 9 | 3 colonne | Sorgente: adattive alla larghezza e scala font |
| 12 | Batteria scarica | Sorgente: avviso visivo Home e toast in foreground, sistema in background |
| 19 | Suoni tastierino | Sorgente: DTMF opzionale |
| 26 | Creazione/modifica contatti | Editor interno nome, cognome, numero selezionato, altro numero, prima email e foto; altri campi nell’editor Android; collegamento non distruttivo dei duplicati |
| 57 | Galleria | Sorgente: MediaStore asincrono con pagine e miniature anche API 26–28 |
| 59 | Zoom | Sorgente: pulsanti, pinch, trascinamento |
| 61 | Condivisione | Sorgente: chooser Android con URI grant |
| 68 | Suono pulsanti | Sorgente: effetti di sistema opzionali |
| 74 | Livelli accessibilità | Sorgente: tre preset |
| 76 | Riduzione animazioni | Sorgente: disattiva ripple app, tastiera e nuova transizione interna, non animazioni Android |
| 82 | Suono tastiera | Sorgente: effetto di sistema opzionale |
| 83 | Vibrazione tastiera | Sorgente: feedback aptico opzionale |
| 87 | Gruppi notifiche | Sorgente: intestazione per app |
| 88 | Eliminazione notifiche | Sorgente: solo notifiche dismissibili, azione nascosta per permanenti |
| 32 | Assistente vocale | Sorgente: comandi finiti in italiano, alias ampliati, ricerca rubrica e disambiguazione; disponibilità servizio Android |
| 62 | Elimina foto/video | Sorgente: conferma, MediaStore/SAF e permessi versione Android |
| 63 | Album | Sorgente: cartelle MediaStore, ricerca e ordinamento contenuti, swipe, selezione multipla e richieste cestino e recupero selettivo da API 30 |

## Deleghe confermate (12)

20 Dual SIM nel telefono, 37 condivisione posizione manuale in Mappe, 49–55 orologio/volume Android (volume sveglie anche nei controlli), 85 metodo di input vocale di sistema, 98 pannelli Wi-Fi/Bluetooth, 99 impostazioni Android. Non viene duplicato il sistema operativo. I collegamenti possono variare da dispositivo a dispositivo.

## Esclusioni

15, 16, 31, 39–48, 69, 70 (nessuna implementazione specifica TalkBack), 91, 93, 100, 101, 102–114; inoltre 38, 72, 73, 84, 89, 90 per il perimetro paretiano. Non si sacrifica alcuna funzione concordata per ridurre il peso APK.

## Vincoli noti

Non tutte le azioni possono essere avviate direttamente con intent pubblici. Non sono previste API nascoste, ruoli fittizi di dialer o aggiramento di permessi. Gli stati indicati si riferiscono al codice e non equivalgono a collaudo o certificazione. La versione 0.4.0 resta una versione di sviluppo.

## Miglioramenti 0.4.0

Cache foto limitate, caricamento asincrono delle chiamate, recupero cestino, validazione numeri e ricerca, gestione permessi negati e layout centrato su schermi ampi. Restano necessari test reali delle API, dei provider e dei dispositivi.

## Beta 0.9.1

Icona adattiva, caricamento foto, input uniformati, aggiornamento notifiche su evento, controlli revoca permessi e rilascio su tag firmato. Stato sempre riferito al sorgente. Test reali non eseguiti.

## Beta 0.9.3

Previsioni: scorciatoia compatta all’assistente Android con ricerca esterna alternativa. Nessun modulo meteo interno, nessun accesso diretto a Internet. Invio automatico della domanda e risposta vocale non garantiti; da collaudare sul dispositivo.

## Beta 0.9.4 — usabilità
Home senza scorrimento: griglia misurata e menu Altre funzioni. Otto collegamenti di default, non un numero garantito di tile visibili; ordine esplicito e preferiti conservati. Navigazione inferiore, impostazioni a sezioni, colori ad alto contrasto e indicatori più espliciti. Nessuna funzionalità deliberatamente rimossa. Test su dispositivo e utenti reali ancora necessari.

## Beta 0.9.5 — integrazioni ispirate a Neo

Tutte le dieci aree selezionate hanno interventi nel sorgente; nessuna è certificata senza prova Android.

| Area | Implementazione / limite |
|---|---|
| Protezione intelligente | Sensore + tocchi ripetuti, facoltativa, solo Home |
| Notifiche | Classificazione, filtro riepiloghi, indicatori per app, fallback chiamate perse |
| App Home | Collegamenti configurabili, ordine e visibilità, fallback se disinstallate |
| Batteria | Icona con riempimento dinamico e indicazione testuale |
| Audio | Controllo rapido facoltativo, modifiche nei limiti di Android |
| Storico per contatto | Numeri normalizzati esatti; permessi richiesti |
| Paginazione | 60 risultati per pagina, cursore provider; scansione per filtro/offset |
| Sorgenti | Observer attivi in primo piano, refresh conservativo e manuale dove necessario |
| Architettura | Nuovi moduli dedicati, gestione ciclo di vita; non riscrittura completa |
| Autorizzazioni | Helper comune per richieste semplici, accessi speciali Android invariati |

## Beta 0.9.6 — Pareto Edition

Nessuna nuova funzionalità rispetto al perimetro concordato. Ottimizzazioni: Home fissa, altezze per riga, ordine dei collegamenti prima dei preferiti, menu inferiore unico e audio compatto; chiamata rapida dai preferiti, filtro chiamate perse, contatori coerenti, autorizzazioni contestuali. Permessi, accessi speciali, resa grafica e comportamento dei provider da verificare sul dispositivo.

## 0.9.7 BIG Inspired

Vedi README e RELEASE_NOTES per gli interventi e i limiti. Tutte le funzioni concordate sono mantenute a livello di progetto; non si presume la parità funzionale senza test di regressione.

## 0.9.8 Final Pareto

Rubrica con indice A–Z dell’intera lista filtrata, registro senza blocchi manuali, notifiche riciclate, ripristino stato Activity per le liste principali, Home compatta e fallback pagine secondarie. Le prove Android sono ancora pendenti; non sono state rimosse funzioni né aggiunti permessi.
