# Gate per la 1.0

Questa è una beta: non spuntare i controlli non eseguiti.

## Verifiche locali
- [x] Parsing sintattico Java 17, XML, manifest e risorse (non compilazione Android)
- [x] 15 gruppi di test Java senza librerie (0.9.23)
- [x] Nessuna dipendenza applicativa dichiarata e nessun permesso Internet

## Gate su GitHub
- [ ] APK debug compilato e firmato
- [ ] APK release R8 compilato, firmato con chiave permanente e verificato
- [ ] Report dimensione, dipendenze, permessi APK e SHA-256; esito Lint e lintVital
- [ ] Smoke test emulatore API 26, 30, 36, 37
- [ ] Prova aggiornamento firmato senza perdita impostazioni

## Gate su dispositivi
- [ ] Matrice completa TEST_PLAN.md, incluse autorizzazioni negate/revocate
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
- [ ] Verificare diagnostica notifiche in sola lettura; rimuoverla prima della release stabile se non più necessaria.
- [ ] Aggiungere screenshot reali ottenuti da un dispositivo di prova senza dati personali.

- [ ] Verificare ciclo suoneria/vibrazione/silenzioso, nuovo simbolo Altre funzioni e indice alfabetico app (ricerca, caratteri accentati, RTL, font grandi).
