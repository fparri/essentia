# Gate per la 1.0

Questa è una beta: non spuntare i controlli non eseguiti.

## Verifiche locali
- [x] Sintassi Java 17, XML, manifest e risorse
- [x] 222 asserzioni Java senza librerie
- [x] Nessuna dipendenza applicativa dichiarata e nessun permesso Internet

## Gate su GitHub
- [ ] APK debug compilato e firmato
- [ ] APK release R8 compilato, firmato con chiave permanente e verificato
- [ ] Report dimensione, dipendenze e SHA-256
- [ ] Smoke test emulatore API 26, 30, 36
- [ ] Prova aggiornamento firmato senza perdita impostazioni

## Gate su dispositivi
- [ ] Matrice completa TEST_PLAN.md, incluse autorizzazioni negate/revocate
- [ ] Verifica UI chiaro, scuro, contrasto, font grandi, schermi stretti, tablet
- [ ] Verifica rubrica, foto e più numeri, chiamate perse, notifiche, torcia, galleria e tastiera
- [ ] SOS: nascosto di default, toggle persistente, nessuno spazio residuo nella Home quando nascosto
- [ ] SOS: solo apertura compositore e annullamento, nessuna chiamata al 112
- [ ] Misurazione RAM, avvio, fluidità e consumo; uso prolungato
- [ ] Test con utenti reali; nessun bug critico noto
- [ ] Release Candidate verificata prima del tag 1.0

I test automatizzati di avvio non coprono le operazioni con provider e permessi speciali.

- [ ] Verificare scorciatoia previsioni, assistente configurato/non configurato, ricerca alternativa, aggiornamento da 0.9.2 e assenza di accesso diretto alla rete.

- [ ] Verificare griglia Pareto con preferiti e molte app, modalità audio, avvisi sovrapposti, filtro chiamate perse e accesso a Tutte le app.

- [ ] Verificare pagine secondarie fisse, ripristino liste/ricerche, chiamate rapide senza chiamare numeri reali, accesso a tutte le funzioni, rete sconosciuta e protezione bordi.
