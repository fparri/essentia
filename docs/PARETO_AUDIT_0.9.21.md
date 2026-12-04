# Essentia 0.9.21 — audit Pareto e consolidamento

Base: sorgente completo Essentia 0.9.20 Real-use, senza APK o SDK Android nel runtime di verifica. Audit statico mirato ai percorsi principali, non certificazione di tutte le combinazioni Android. Nessun confronto con sorgenti BIG Launcher: archivi assenti e non necessari per queste correzioni. Non inclusi audit specifico di accessibilità, panel di utenti o documento dei principi progettuali, come richiesto.

## Interventi applicati

| Area | Evidenza nella 0.9.20 | Modifica 0.9.21 |
|---|---|---|
| Lavoro asincrono | `MainActivity.submit` scartava il risultato di un'altra schermata, ma eseguiva comunque il lavoro accodato | `ScreenReads` invalida ticket al cambio di schermata; rimuove solo letture obsolete in coda, sopprime risultati/errori superati. Le letture già iniziate possono terminare. Le scritture confermate non sono rimosse durante la navigazione. |
| Ricerca e aggiornamenti | Ricerca contatti e refresh chiamate potevano accodarsi più volte | Ultima richiesta per chiave `contacts`, `recent`, `missed`; gli altri gruppi restano indipendenti. |
| App | Query launcher duplicata fra `MainActivity.apps` e `ShortcutModule.choose`; `keys()` invocato per ogni risultato | Query condivisa, filtro record null/self, fallback etichetta, snapshot delle scorciatoie a ogni refresh. Nessuna cache persistente nuova. |
| RAM | Una decodifica di foto contatto poteva ripopolare la cache dopo invalidazione | Contatore generazione, sincronizzazione limitata alla cache; non pulire inutilmente una cache appena creata al primo resume. |
| Risorse | Listener cellulare attivo anche con indicatore disabilitato | Registrazione e controllo periodico soltanto se l'indicatore Home è attivo. |
| Torcia | Callback Quick controls poteva restare registrata dopo cambio schermata | Disconnessione all'uscita, guardia callback dopo disconnessione. Non spegne la torcia. |
| Robustezza | Servizio audio assente non gestito nello schermo volumi; avvio esterno gestiva due sole eccezioni | Null guard e fallback per eccezioni runtime da avvio Intent. Non cambia la risoluzione dell'assistente. |
| Codice morto | `PeopleModule.addFavoriteRow` privata e senza riferimenti | Rimossa; la lista riciclata corrente rimane. |
| CI e documentazione | Smoke richiedeva schermata assistente già eliminata; README dichiarava 476 risorse | Smoke verifica diagnostica notifiche in sola lettura; README 473; documenti aggiornati. |

## Permessi: verifica sul codice, non rimozione indiscriminata

| Permesso | Uso effettivo o motivazione per mantenerlo |
|---|---|
| SET_ALARM | Intent Android per sveglia e timer |
| READ_CONTACTS | Rubrica, ricerca, preferiti, suggerimenti |
| WRITE_CONTACTS | Editor e unione schede contatto |
| READ_CALL_LOG | Recenti, chiamate perse, suggerimenti |
| WRITE_CALL_LOG | Cancellazione esplicita registro, con conferma |
| CALL_PHONE | Chiamata diretta (fallback al dialer) |
| READ_PHONE_STATE | Stato telefonico/SIM, con accesso facoltativo |
| READ_EXTERNAL_STORAGE (max 32) | Lettura media legacy |
| WRITE_EXTERNAL_STORAGE (max 28) | Eliminazione media legacy |
| READ_MEDIA_IMAGES / READ_MEDIA_VIDEO | Galleria da API 33 |
| READ_MEDIA_VISUAL_USER_SELECTED | Accesso parziale media da API 34 |
| CAMERA | Controllo torcia tramite CameraManager |
| MODIFY_AUDIO_SETTINGS | Suoneria e volumi |
| WRITE_SETTINGS | Luminosità globale, se autorizzata |

Manifest identico alla base: nessun nuovo permesso. Assenti INTERNET, microfono, posizione, overlay, avvio al boot. Il servizio notifiche e l'IME restano protetti dai rispettivi permessi di binding Android. Le query dei pacchetti sono mirate. Queste sono verifiche di configurazione e percorsi di codice, non un penetration test o attestazione di sicurezza.

## Decisioni conservative

- **Funzioni e navigazione:** Home, rubrica, dialer, galleria, notifiche, tastiera, controlli, impostazioni, indice alfabetico, scorciatoie e assistente mantengono il perimetro della 0.9.20. Nessun nuovo tap o menu. Android già gestisce chiamate esterne, camera, sveglie, applicazioni e assistente. Non delegare arbitrariamente editor o galleria: cambierebbe l'esperienza. La diagnostica notifiche resta durante il collaudo; nessun intervento su contatori/filtro/dismissal.
- **Architettura:** non suddividere MainActivity o GalleryModule solo per ridurre la lunghezza del file. NativeList, AlphabetPicker e PermissionGate sono già condivisi; la nuova logica riusa i due executor e non aggiunge thread. Il pool generale rimane senza limite fisso per non rifiutare operazioni confermate; sono invece eliminate letture obsolete in coda. Il comportamento precedente di shutdown dei job alla distruzione dell'Activity resta invariato e necessita di verifica dedicata.
- **Impostazioni e aggiornamento:** nessuna chiave, default, formato import/export o migrazione modificata. Il backup JSON esplicito resta invariato; stato media/cestino e notifiche non vengono trasformati in backup generici. Aggiornamento in-place da verificare con APK firmato, non reinstallazione. Non eliminare opzioni funzionali senza consenso specifico.
- **Prestazioni:** executor con timeout già presenti, eventi di sistema e cache limitate già presenti. Nessuna prova di miglioramento RAM, batteria, tempo di avvio o dimensione APK senza benchmark. R8 e resource shrinking già attivi; nessuna rimozione di risorsa non dimostrata. Monitoraggio galleria/contatti, impostazioni, tastiera e diagnostica restano da profilare se emergono anomalie reali.
- **Compatibilità:** minSdk 26, target/compileSdk 36, Java 17 invariati; nuove API applicative non introdotte. Le API di framework restano da compilare e verificare su Android. La sintassi Java non certifica il linking Android.
- **Localizzazioni:** catalogo invariato e copertura effettiva verificata; nessuna nuova stringa da tradurre, nessuna revisione linguistica.

## Test locali eseguiti

- 14 gruppi di test Java framework-independent, incluso `ScreenReadsTest` per invalidazione selettiva, reset schermata, mancata esecuzione di un task obsoleto e conservazione di un task non classificato come lettura.
- Parsing Java 17 su 61 file sorgente e test; controllo XML, riferimenti risorse, componenti manifest, import e dipendenze applicative; catalogo strict 473/473 per ogni locale effettivo.
- Sintassi Python dello smoke test. Non equivale all'esecuzione su emulatore.
- Manifest, LICENSE, NOTICE, workflow firma e risorse XML identici alla 0.9.20.

## Prima della 1.0

1. Compilare debug/release con GitHub Actions esistenti; smoke API 26, 30, 36 su profilo dedicato.
2. Aggiornare senza disinstallare con identica firma; eseguire le regressioni 0.9.21 in TEST_PLAN.md e continuare il collaudo personale. Evitare chiamate d'emergenza reali e dati personali nei test automatici.
3. Misurare avvio/RAM/batteria/APK su build e dispositivo comparabili. Intervenire solo sui colli di bottiglia documentati.
4. Eventuali modifiche funzionali o nuove rimozioni dopo riscontro di utilizzo. Nessun feature freeze anticipato.
