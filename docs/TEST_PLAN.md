# Piano di collaudo manuale

Stato: tutti i test su dispositivo sono da eseguire; non segnati come superati.

Testare almeno API 26, 29, 33 e 36, un dispositivo reale e un emulatore. Includere un dispositivo Samsung o altro OEM non AOSP.

| Area | Procedura | Risultato atteso |
|---|---|---|
| Build | Eseguire GitHub Actions | APK debug generato, firma valida, lint senza errori |
| Launcher | Installare, impostare come Home, tornare da un'app | Home visibile e navigazione stabile; possibilità di ripristinare launcher precedente |
| Accessibilità | TalkBack attivo, navigazione lineare, font Android al 200%, tema chiaro e scuro | Etichette comprensibili, nessuna azione essenziale nascosta o troncata; SOS individuabile |
| Layout | 320dp, 360dp, 600dp e orientamento orizzontale | Contenuto scrollabile, nessuna sovrapposizione con barre di sistema |
| Telefono | Digitare, cancellare, chiamare un numero di test | Si apre il dialer con il numero corretto; nessuna chiamata automatica |
| SOS | Premere 112 **senza confermare la chiamata** | Dialer di sistema con 112; nessuna chiamata involontaria |
| Preferiti | Selezionare contatto, chiamare numero di test, rimuovere | Numero corretto, dati persistenti, cancellazione efficace |
| Promemoria | Creare avviso a 2 min, concedere autorizzazioni, bloccare schermo | Notifica all'orario atteso; tap apre promemoria |
| Promemoria | Modificare, eliminare, riavviare, cambiare fuso, revocare permessi | Riprogrammazione corretta; avvisi cancellati non ricompaiono; stato limitazioni chiaro |
| Risparmio energia | Ripetere test promemoria con Doze e restrizioni OEM | Rilevare ritardi; documentare limitazioni, non garantire puntualità |
| Tastiera | Attivare IME, scrivere in appunti e SMS, accenti, simboli, cancella, invio | Input corretto; nessuna memorizzazione; cambio tastiera funzionante |
| Foto/video | Selezionare media locali, foto grandi, file non supportato, ruotare | Visualizzazione o errore comprensibile, nessun crash |
| App esterne | Provare con WhatsApp assente e app predefinite diverse | Messaggio di indisponibilità quando necessario; nessun crash |
| Privacy | Esaminare permessi e traffico attribuito al processo | Nessuna richiesta INTERNET o accesso globale a contatti e registro chiamate |

Non eseguire chiamate reali al numero di emergenza per prova. Non utilizzare promemoria come unico supporto per terapie o emergenze.
