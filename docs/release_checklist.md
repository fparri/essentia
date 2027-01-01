# Gate per la 1.0

Questa è una candidata privata (1.0.0-rc.1, 54), non una stable: non spuntare i controlli non eseguiti.

## Verifiche locali
- [x] Controlli statici XML, manifest, risorse e policy (1.0.0-rc.1; non compilazione Android)
- [x] 23 gruppi Java senza librerie (1.0.0-rc.1; JDK21 -source/-target 17), incluso RingerCycle, NativeConsolidation e NativeInteraction (458 asserzioni)
- [x] Nessuna dipendenza applicativa dichiarata e nessun permesso Internet
- [x] Integrità wrapper e pinned Actions; traduzioni strict 383 chiavi/24 tag; parsing sintattico dei 54 sorgenti Java (non verifica tipi Android)

- [ ] Raffronto esatto CI JDK17 / Android SDK36: non eseguito localmente.

## Gate su GitHub
- [ ] APK release R8 compilato, firmato con chiave permanente e verificato
- [ ] Report dimensione, dipendenze, permessi APK e SHA-256; esito Lint e lintVital
- [ ] Smoke test emulatore API 26, 30, 36
- [ ] Prova aggiornamento firmato senza perdita impostazioni

## Gate su dispositivi
- [ ] Matrice completa test_plan.md, incluse autorizzazioni negate/revocate
- [ ] Verifica UI chiaro, scuro, contrasto, font grandi, schermi stretti, tablet
- [ ] Verifica rubrica, foto e più numeri, chiamate perse, notifiche, torcia, galleria e immissione testuale tramite IME Android
- [ ] SOS: nascosto di default, toggle persistente, nessuno spazio residuo nella Home quando nascosto
- [ ] SOS: solo apertura compositore e annullamento, nessuna chiamata al 112
- [ ] Misurazione RAM, avvio, fluidità e consumo; uso prolungato
- [ ] Collaudo quotidiano in corso; nessun bug critico noto
- [ ] Release Candidate verificata prima del tag 1.0

I test automatizzati di avvio non coprono le operazioni con provider e permessi speciali.

- [ ] Verificare assistente di sistema configurato/non configurato, scorciatoie native, aggiornamento da 0.9.19 e assenza di accesso diretto alla rete.

- [ ] Verificare griglia Pareto con preferiti e molte app, modalità audio, avvisi sovrapposti, filtro chiamate perse e accesso a Tutte le app.

- [ ] Verificare pagine secondarie fisse, ripristino liste/ricerche, composizione senza chiamare numeri reali, accesso a tutte le funzioni, rete sconosciuta e protezione bordi.

- [ ] Verificare il microfono Home senza la diagnostica assistente; confermare ascolto effettivo sul telefono.
- [ ] Verificare diagnostica notifiche in sola lettura; eventuale rimozione soltanto previa decisione esplicita.
- [ ] Aggiungere screenshot reali ottenuti da un dispositivo di prova senza dati personali.

- [ ] Verificare ciclo suoneria/vibrazione/silenzioso con e senza accesso a Non disturbare, concessione/negazione/revoca, DND manuale o programmato, alternativa esplicita, volume fisso, assenza vibratore e ritorno dalle impostazioni senza cambio automatico; verificare anche nuovo simbolo Altre funzioni e indice alfabetico app (ricerca, caratteri accentati, RTL, font grandi).

- [ ] Rubrica grande (>4096 righe), modifiche da app esterna, revoca/riacquisizione, ricerca veloce e indice, ritorno/rebuild, video pausa durante preparazione/errore/uscita, foto EXIF API26/28/29+, controlli audio da tasti e pannello di sistema (vedi test_plan.md).

- [ ] 0.9.36: verificare scroll opzionale off/on, liste brevi/lunghe e filtri, icone che arrivano in ritardo, sospensione/ripresa con rubrica e tastierino, autorizzazione rubrica negata/concessa/revocata e contatori notifiche invariati.

- [ ] 0.9.37: eseguire il collaudo specifico in `native_refinement_0.9.37.md`.

- [ ] 0.9.42: Home Messaggi apre app predefinita; verifica stato iniziale OEM, fallback, SMS con destinatario da rubrica, ritorno Home e badge invariati. Tastierino con/senza suggerimenti, font grandi e comparsa Salva/Modifica.

- [x] 0.9.43: tre scenari simulati di report prestazionale (non misure ADB reali).
- [ ] 0.9.43: uscita/rotazione della Galleria durante caricamento miniature, ritorno, revoca accesso e segnalazione errori ADB su dispositivo.

- [x] 1.0.0-rc.1: test sintetici geometria (accettazione e due rifiuti); nessun rendering effettivo.
- [ ] 1.0.0-rc.1: acquisire report Android CI della build esatta, smoke API 26/30/36 e validazioni utente prima della promozione.
- [ ] Solo dopo gate completati: VersionName 1.0.0, VersionCode almeno 55, ricompilare, firmare e verificare la build finale. Non taggare o pubblicare senza autorizzazione.
