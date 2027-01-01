# Piano collaudo 0.9.8 Beta

## CI obbligatoria
- `python3 scripts/verify_project.py` (manifest, risorse, no runtime libs dichiarate, no INTERNET, ACTION_CALL only in MainActivity).
- Java 17 / AGP 8.13.0 / SDK 36: assembleDebug, assembleRelease (R8 + shrinkResources), firma debug. Conservare report in artifacts.
- Controllare JSON dimensione/SHA-256 e assenza di librerie native; verificare runtime-dependencies.txt. Nessuna soglia dimensionale imposta.
- Test anche dell'APK release dopo firma stabile; R8 può introdurre differenze rispetto al debug.

## Dispositivi
Android 8/9, 10, 12, 13, 14/15, 16; almeno un telefono con Dual SIM e un dispositivo con restrizioni del produttore. Verificare grandezza font, schermo stretto, navigazione gestuale e pulsanti, tema chiaro/scuro/contrasto, rotazione, ritorno da app esterne.

## Matrice manuale
1. Prima installazione: avvio senza richieste di permesso intrusive; selezione Home, fallback altro launcher, avvio da icona. Aggiornamento con stessa firma: preferiti conservati, vecchi appunti/promemoria rimossi, impostazioni Home migrate. Con firma differente: non forzare installazione.
2. Home: aggiunta/rimozione e ordine tile, 1/2/3 colonne, modalità essenziale, contrasto, font, impostazioni. Pressione breve/lunga, scorrimento, cancellazione gesture, feedback, azioni da tastiera e controlli standard. Verificare ritardo/assenza attivazioni accidentali. Batteria/avviso aggiornato, carica.
3. Rubrica: negare e concedere permesso, 0 e molti contatti, numeri duplicati, foto mancanti, ricerca, aggiungere e rimuovere preferiti, contatti modificati, SMS/chat. Registro: permesso negato/ristretto, chiamate private e perse, più SIM. Nessuna chiamata automatica. Verificare che non sia presente il pulsante dedicato alle videochiamate e che chiamate vocali, SMS e chat WhatsApp restino disponibili.
4. SOS: verificare che sia assente nella Home al primo avvio, attivarlo da Impostazioni → Aspetto → Mostra pulsante SOS nella Home, tornare alla Home, riavviare il processo e verificare la persistenza; disattivarlo e verificare che scompaia senza spazio residuo. Quando abilitato, verificare solo apertura del compositore 112 e annullamento, **non effettuare chiamate di prova al numero di emergenza**. Provare contatti personali concordati. Verificare comportamento da Home e al ritorno dal dialer.
5. Notifiche: negare/concedere accesso speciale, riavvio servizio, app con più notifiche, aperture/rimozioni, notifiche persistenti e contenuti sensibili; aggiornamento contatore, privacy, comportamento dopo revoca.
6. Assistente: disponibilità servizio locale API31+, lingua italiana installata/non installata, permesso negato, assenza rete, comando non riconosciuto, chiama contatto/numero con conferma, fallback esterno solo dopo consenso; interrompere ascolto all'uscita.
7. Galleria: Android 8–9 accesso storage, API29 conferma cancellazione, API30+ dialogo sistema, API33/34+ accesso immagini/video parziale e revoca. Album vuoti, moltissimi file, foto grandi, video non compatibili, zoom e trascinamento. Condivisione grant. Eliminare esclusivamente contenuti di prova; test annullamento e conferma, foto picker non cancellabile con URI selezionato, refresh lista.
8. Controlli: torcia non presente/occupata, permesso negato, torcia attivata da altra app; luminosità globale/finestra, ripristino automatico, volume con DND, Wi-Fi/Bluetooth/pannelli, assenza di orologio di sistema.
9. Immissione testuale: verificare ricerca contatti/app e campi di testo con la tastiera Android installata. Nessun servizio IME Essentia deve comparire tra le tastiere disponibili.
10. Stabilità: sessioni prolungate, memoria con molte immagini, ritorni ripetuti da app esterne, permessi revocati in corsa, batteria e consumo. Verifica regressioni.

## Verifiche locali già effettuate
Parser JDK per sintassi Java 17, XML, riferimenti drawable, componenti del manifest, policy permessi e dipendenze, sintassi YAML. Non equivalgono a compilazione o test funzionali; nessun emulatore/SDK disponibile nell'ambiente di generazione.

## Regressioni 0.4.0

- `bash scripts/test_logic.sh`: 28 asserzioni eseguite con Java puro, nessun framework di test.
- Verificare che pressione troppo breve, trascinamento, multitouch e annullamento non attivino i pulsanti; verificare dialer, SOS, ritorno e controlli nativi.
- Creare un contatto di prova con nome, cognome, numero ed email; modificare uno alla volta i campi, verificare che gli altri numeri, email e dati non cambino. Collegare due contatti di prova con lo stesso numero e controllare che entrambe le schede sorgente rimangano. Provare account di sola lettura. Negare/revocare WRITE_CONTACTS e READ_CONTACTS.
- Impostare 0–6 preferiti, riordinarli, riavviare e controllare foto e indicatore chiamate perse.
- Testare omonimi, accenti, prefissi e numero pronunciato; verificare sempre conferma prima del dialer.
- Notifiche: process kill, nuovo post con la stessa chiave, aggiornamento della lista, rimozione permanente/non permanente.
- Galleria: API 26/28/29/30/34/36, foto parziali, album grandi, ricerca/ordinamento, swipe a zoom normale e pinch, selezione multipla, annullamento eliminazione e cestino. Ripristinare solo immagini di prova, confermare/annullare il dialogo, verificare elementi scaduti e permessi parziali.
- Torcia: attivazione e cambiamento in un'altra app, camera occupata, revoca permessi.
- Temi chiaro/scuro/contrasto/dinamico, caratteri grandi, rotazione, tablet e foldable; verificare dialoghi e navigazione.
- Firma: due build release con la stessa chiave e aggiornamento senza perdita dati.

- Su schermi ampi verificare contenuto centrato, margini, font grandi, rotazione e transizioni disattivabili.
- Verificare che una release non riuscita non impedisca il download del debug precedentemente generato.

## Regressioni 0.9.1

- Editor: aggiungere un secondo numero e verificare entrambi nella scheda; modificare singolarmente; provare duplicati, account di sola lettura e contatti aggregati. Scegliere una foto locale, annullare, cambiare, rimuovere e salvare. Controllare orientamento, foto grandi e revoca dei permessi. Verificare che modificare una scheda non alteri le altre.
- Verificare gli alias vocali nuovi e il fallback su input testuale.
- Verificare aggiornamenti notifiche mentre si sta nella Home e nella lista, e chiamate perse senza riavvio.
- Controllare la schermata di avvio, icona adattiva, input, indietro, caricamenti, dialoghi e contrasto su schermi piccoli e font grandi.
- Azione manuale `Android emulator smoke test`: API 26, 30, 36. Lo script `scripts/smoke_device.py` richiede un emulatore dedicato. Controlla avvio, impostazioni, schermata telefono, indietro, riavvio del processo, crash AndroidRuntime; non sostituisce i test delle funzioni. Conservare screenshot e log.
- `bash scripts/test_logic.sh`: 222 asserzioni. Verificare anche APK release firmato su dispositivo.

## Regressioni 0.9.3 — scorciatoia previsioni

- Verificare pulsante Meteo accanto all’orologio, assenza di temperatura e riquadro corrente, SOS nascosto di default. Testare temi, font grandi e display stretti, pressione prolungata, visibilità salvata.
- Premere Meteo con assistente Android impostato: verificare apertura, eventuale inoltro della domanda e risposta vocale; se la domanda non viene inoltrata, pronunciarla. Testare anche l’assenza di assistente e ricerca esterna, offline e assenza di browser.
- Aggiornamento da 0.9.2: mantenere la preferenza di visibilità, rimuovere città e cache al primo avvio. Verificare assenza di permessi rete e posizione nel manifest finale.
- Comando interno «previsioni meteo» deve aprire la stessa scorciatoia. Nessuna attivazione automatica in background.

## Regressioni 0.9.4 — Home fissa e semplicità

1. Su installazione pulita, Home non scorre; provare swipe verticale e verificare che la posizione non cambi. Controllare i pulsanti prioritari; quelli non visibili sono in Altre funzioni.
2. Ripetere con schermi 320/360/400/600 dp, altezza corta, landscape, font Android 1.0/1.3/2.0 e testo app standard/extra grande. Nessun pulsante dovrebbe essere tagliato; il menu deve restare raggiungibile. Verificare anche 1–3 colonne, sei preferiti, tutte le funzioni, SOS e Meteo attivati/disattivati.
3. Personalizzare l’ordine dei pulsanti e aggiornare con la stessa chiave; verificare che l’ordine esplicito resti invariato. Controllare il ritorno a Home da app esterne.
4. Generare una notifica su emulatore e una chiamata persa simulata senza chiamare il 112; verificare colori, conteggi, azzeramento coerente e segnalazione nel menu se i pulsanti non sono visibili.
5. Verificare tutti i temi, pressione breve/lunga, annullamento con scorrimento e feedback in modalità ridotta. Controllare la barra Indietro/Home con tastiera aperta.
6. Verificare accessibilità delle impostazioni, permessi negati e revocati, assenza di blocchi con elenchi lunghi di app.
7. Sessione con utenti target: chiamata a preferito, WhatsApp, foto, meteo, chiamate perse, ritorno a Home. Misurare passi, errori, richieste d’aiuto e comprensione; nessun risultato di test utente è presunto.

Lo smoke test su emulatore verifica tre configurazioni di viewport e assenza di contenitori scorrevoli nella Home. Le prove sopra rimangono obbligatorie per la 1.0.

## Regressioni 0.9.5 — Neo Inspired

- Impostazioni Home: aggiungere un’app installata, riordinarla, nasconderla, ripristinarla; riavviare e verificare l’ordine. Disinstallare l’app e controllare che il collegamento sia rimuovibile senza crash.
- Schermi piccoli e font grandi: verificare Home fissa, footer raggiungibile, suoneria attiva/spenta e SOS nascosto; ripetere con molte app personalizzate.
- Notifiche: gruppi riepilogativi con/senza figli, notifiche permanenti, priorità, badge SMS/WhatsApp/app aggiunta, accesso negato/revocato; verificare le chiamate perse su più dialer.
- Rubrica/cronologia: più di 120 righe, cambio ricerca durante caricamento, pagine successive, storico con numeri multipli, revoca permessi, ritorno alla scheda; non modificare contatti reali durante il test.
- Galleria: aggiungere foto mentre si visualizzano album, durante ricerca e selezione; aggiornamento manuale disponibile; provare rientro da app esterna.
- Sensore: senza sensore e con sensore libero, nessun blocco; ostacolo + 4 tocchi in 3 s, blocco breve e ripristino; non blocca la schermata SOS.
- Audio: scelta suoneria/vibrazione/silenzioso, eventuale restrizione Non disturbare, aggiornamento al ritorno da impostazioni.
- Verificare che gli observer e il sensore siano disattivati alla sospensione/chiusura.

## Regressioni 0.9.6 — Pareto Edition

- Home pulita: un solo footer Altre funzioni; Tutte le app nel menu; aggiungerla come tile e verificarne l’ordine. Provare swipe verticale.
- Griglia: quattro righe se lo spazio lo consente, font grandi e corti, un pulsante personalizzato con etichetta lunga, 6 preferiti e 8 funzioni. I preferiti non devono spostare le funzioni; ridurre il numero di funzioni per mostrarli direttamente. Verificare SOS attivo e Meteo nascosto o spostato nel menu.
- Suoneria: modalità normale, vibrazione, silenzioso; etichetta e colore aggiornati, nessuna ricostruzione della Home al cambio interno, nessun cambio di ordine.
- Registro: chiamata persa simulata, filtro e ritorno a tutte le chiamate, apertura compositore senza telefonare; provare permesso negato o revocato e fallback alle notifiche.
- Notifiche: avvisi sovrapposti, conteggio per app, aggiornamenti del centro; menu segnala gli avvisi se i pulsanti interessati non entrano nella griglia. Non confondere conteggio delle notifiche con messaggi non letti.
- Tastierino: numeri, +, cancella, input non valido, schermi stretti; non effettuare chiamate reali nel test.
- Contatti preferiti: chiamata rapida separata dalla scheda e conservazione dell’ordine.
- Autorizzazioni: rifiutare, riprovare, revocare, verificare funzionamento delle altre funzioni.
- Collaudo con utenti target: telefonare a un preferito, chiamata persa, WhatsApp, notifiche, foto, previsioni, suoneria, ritorno Home, recupero da errore. Registrare esito, passaggi, tempo e richieste d’aiuto senza guidare l’utente.

## 0.9.7 BIG Inspired — regressioni aggiuntive

- Aprire ogni pagina secondaria, verificare ordine, raggiungibilità di tutti i collegamenti e Home; provare font grandi e schermi corti, controllare che non esista scorrimento verticale nella Home né nelle pagine secondarie.
- Rubrica con >120 numeri, ricerca, apertura dettaglio e ritorno, pagine successive e precedenti, modifica e aggiunta di preferiti. Verificare assenza di foto attribuite alla riga errata durante scroll rapido e riciclo.
- Registro con >120 chiamate, filtro perse, storico del contatto, ritorno da telefono, modifica dei dati dall'esterno; revoca dei permessi.
- App: ricerca, cambio app, aggiornamento lista, iconografia corretta, posizione e filtro conservati. Album: ritorno al medesimo album e scroll, ricerca e selezione multipla; notifiche: eventi mentre si scorre.
- Tastierino: formattazione internazionale, cancellazione singola e inserimento in mezzo al numero. Verificare che le chiamate rapide e Cancella tutto non siano presenti. Non chiamare numeri reali.
- Rete Wi-Fi/mobile, modalità aereo, senza SIM, segnale sconosciuto; nessun permesso aggiuntivo a runtime. Verificare che la rete non sottragga eccessivo spazio alla Home.
- Inserire e rimuovere una scorciatoia web HTTP/HTTPS, rifiutare URI con schemi diversi o credenziali; nessun accesso alla rete da Essentia.
- Protezione bordi on/off, verifica nav e tocchi intenzionali; controllare avviso batteria in primo piano e ritorno alle operazioni.
- Verificare su dispositivo il dimensionamento adattivo del tastierino e dei dialoghi; controllare che non avvengano cicli di layout, ANR o crash.

## 0.9.8 — Final Pareto: verifiche manuali su emulatore/dispositivo di test

- Creare contatti di prova con A, À, È, Z, numero, simbolo e almeno 65 schede prima di Z. Verificare A–Z, lettere disattivate, salto a Z, ritorno dalla scheda e prosecuzione verso #. Ripetere con ricerca attiva, ricerca senza risultati e permesso negato. Non creare dati su un telefono personale.
- Ruotare mentre la rubrica è posizionata su una lettera con ricerca attiva; verificare il ripristino. Ripetere su preferiti, chiamate perse, applicazioni e notifiche.
- Verificare caratteri grandi, schermo piccolo, orizzontale e rientro da app esterna. Nessuna tessera tagliata; accesso a tutte le funzioni anche con il selettore di emergenza.
- Verificare conteggi con notifiche di prova, apertura e rimozione, notifica non eliminabile e aggiornamenti simultanei; ancoraggio alla riga se ancora presente.
- Verificare segnale sconosciuto, Wi-Fi, mobile, offline, batteria scarica/in carica e modalità audio. Verificare accesso ai dettagli in Controlli rapidi.
- Impostare protezione a pressione prolungata e verificare che il comando parta allo scadere, una sola volta. Non effettuare chiamate.
- Verificare le spiegazioni dei permessi negati e la navigazione di recupero.

## 0.9.9 — International beta
- Switch between Italian, English, Spanish, Arabic, Urdu, Japanese and Chinese. Confirm automatic language changes, fallback, screen-reader labels, no clipped buttons at large font sizes and stable Home.
- Exercise contact index with local names, Latin names, accented names and #. Verify direct section jumps and search restoration.
- Check voice examples, local recognition and written commands; no calls in test. Confirm that the emergency button opens the dialer only, and that no unverified emergency number is prefilled.
- Confirm license and NOTICE are readable from About.
- Review all missing translations before claiming full language support.

## 0.9.10 — Complete text catalogs
- Run `python3 scripts/check_translations.py --strict --report` and confirm all 20 languages plus Traditional Chinese are complete.
- Verify each supported language on Android at normal and large font sizes, including all dialogs, errors, permissions, deletion and restore confirmations.
- Confirm regional resource inheritance (es-419, es-US, pt-PT), unsupported-language English fallback and RTL in Arabic/Urdu.
- Verify localized voice commands and native keyboards; validate missed-call plural forms and number fragments. Native-speaker review is recommended.


## 0.9.13 Senior First — additional device acceptance checks

- With 500/1000/1500 ms hold, test tap, slight movement, leaving the button, two fingers on separate controls, release after activation and a screen change while finger remains down. Check no duplicate command or vibration; repeat in native lists and dialogs. Test ordinary drag scrolling and gallery pinch zoom.
- Test favorites-first on/off with zero and six favorites, photos missing or permission revoked, narrow displays, enlarged text, landscape, and overflow. Confirm no duplicated or missing shortcuts; check numeric badge and spoken label with counts 0, 1, 99 and 100.
- Plug/unplug charger and check low-battery indicator; test ringer state, permission denial and return from Android settings. Confirm dial text survives Activity recreation.
- Test all theme/icon combinations, contrast and localized/RTL text. Preview represents configured order; check actual Home layout separately.
- Export using a local document provider, import on an expendable test profile, verify protection setting/contacts/requests/shortcuts, check malformed/oversized/wrong-version files are rejected without preference changes. Check user cancellation and permission re-grant on another device. Do not use real SOS numbers for call testing.

## 0.9.14 — Etichette app
- Verificare che su aggiornamento l’opzione sia attiva; disattivarla e riattivarla da Pulsanti Home, anche con pressione prolungata.
- Controllare Home, Altre funzioni e anteprima, schermi piccoli, 1–3 colonne, font grandi, tema classico e ad alto contrasto.
- Ricevere chiamate perse e notifiche: i badge e i nomi accessibili si aggiornano senza far ricomparire le etichette.
- Controllare che nomi di contatti, siti e richieste personalizzate restino leggibili; verificare il selettore testuale di emergenza delle pagine compatte.
- Esportare e importare la preferenza; provare anche un file di versione precedente (etichette visibili).

## 0.9.15 — Dial & Gallery

- Compare tile alignment with and without labels and badges, including custom apps, two-line labels, large fonts and RTL.
- Test number prefixes, exact matches, multiple results, +39 / 0039 / national formats, different numbers per contact, permissions denied or revoked, and no matches. Verify number remains unchanged until explicit selection, no call until Chiama, and DTMF/hold/haptics fire once. Check compact fallback and overflow back navigation.
- First gallery access: grant, deny, selected photos only (Android 14+), revoke and retry. Ensure thumbnails, video markers, album filtering, scrolling, zoom and navigation work.
- On Android 11+: use disposable test images/videos only. Trash and restore, disable empty trash, disable populated trash, cancel the Android confirmation, revoke permissions, and ensure unrelated system trash and restored files remain untouched. Verify selected deletion and direct deletion when trash is off. Test Android 8–10 without trash. Test activity recreation during confirmation.
- Confirm no new permissions, unchanged signing and application ID.

## 0.9.16 — Fluid Navigation

- Set hold to 1 second; use photos with many different dates, select/deselect rapidly and slowly, scroll while holding, cancel selection with Back; verify no flicker or unexpected scroll reset, no accidental share or delete.
- Scroll several thousand items, switch photo/video and albums; verify no incorrect thumbnails during view recycling, sharpness and memory use. Test 320dp and large fonts; check empty albums and restricted media access.
- Test viewer swipe and previous/next in the single bottom row; verify Back and Home. Test page boundaries in More, list scrolling, RTL, IME and navigation insets, optional labels and high contrast.
- Test with Essentia as default Home, select Google in Assistant settings, try classic Assistant and Gemini separately, record whether question executes and speech is audible. Test Dicio and other installed ASSIST handlers if available. Do not count opening alone as success.
- Create a Google Assistant weather routine and add its Home shortcut when offered, associate to Weather, test from Home. Repeat for an existing saved request. Test stale shortcut, removed provider, lost launcher role, unconfigured settings, no network; no system chooser from daily button.
- Check tray/trash with disposable media only; cancel Android approval and verify tracked ownership and settings remain unchanged. Test app upgrade and old backup import.

## 0.9.17 — Refinement

- Verify optical centering on Home settings, microphone, sound, gallery controls and navigation; labels on/off, RTL, large fonts, small screens, contrast mode. Check Home footer gap and badge position stability.
- Select a system assistant (classic Google Assistant or Gemini where offered). Tap microphone with hold protection on/off. Verify system handler or clear unavailable message; no Essentia provider selector or weather tile.
- Set Essentia as default Home. Search shortcuts by app name and action, including multiple words, check duplicate marker, test, add, rename, choose icon and color, move Home/More, remove, and import settings. Test pin request from publisher and a disabled/removed shortcut. Validate migration of previously mapped requests.
- Gallery: select 20 test images without flicker, rotate display, return from viewer, test EXIF rotations, swipe, pinch and double tap with protection off. Check thumbnail cancellation after leaving gallery and re-entry after external edits. Test trash only with disposable files.
- Test all protected controls: short press ignored, action at threshold, single haptic, no repeat while holding; incoming call, app switching and screen off cancel pending commands.
- Verify call-log and notification badges update from changes, ringer and signal on Home, and no repeated timers when other screens or standby. Test time zone, SIM changes and permission revocation.

### Energy comparison (Windows CMD with Android platform-tools)

Use the same phone, brightness, charge range, network state, installed apps and workload. Compare 0.9.16 vs 0.9.17; do not treat Android battery estimates as precise power measurements. Use an isolated test phone; resetting batterystats clears system battery-stat history, not personal files. Unplug USB during each timed interval (wireless debugging or reconnect at end). Do not use USB charging during the measurement.

```cmd
adb devices
adb shell dumpsys batterystats --reset
adb shell dumpsys batterystats > before.txt
```

Run separately: 8 hours standby, 30 minutes Home visible, 15 minutes gallery, 15 minutes contacts/dialer, 60 minutes with another app foreground. After each interval reconnect and capture:

```cmd
adb shell dumpsys batterystats > after.txt
adb shell dumpsys batterystats it.essentia.launcher > essentia.txt
adb shell dumpsys meminfo it.essentia.launcher > memory.txt
adb shell dumpsys gfxinfo it.essentia.launcher > frames.txt
adb shell dumpsys alarm > alarms.txt
adb shell dumpsys power > power.txt
```

Compare app UID CPU time, estimated power if reported, wake locks, background activity, alarms, memory and frame times. Repeat each scenario at least twice. Do not compare battery percentages alone or infer savings before measurements. Battery reports may contain sensitive device metadata: redact before sharing.

## 0.9.18 — previous release gate

- `scripts/smoke_device.py` now checks three distinct tile columns on a sub-400dp viewport, labels on/off, row alignment and persistence after process restart. Run the existing manual emulator workflow on API 26, 30 and 36. These tests were prepared, not executed locally.
- On a real device: configure the Android assistant; test ordinary taps and the protected hold, inspect `adb logcat -s EssentiaAssistant` if nothing opens. The ACTION_ASSIST fallback is attempted only when a voice activity cannot be resolved or launched; Android provides no confirmation that a launched assistant actually starts listening. No chooser or vendor selector should be shown by Essentia.
- Verify color boundaries 20/21/49/50, charging, high contrast and the three ringer states. On the dedicated emulator only, use `adb shell dumpsys battery set level 20` etc. Restore with `adb shell dumpsys battery reset`.
- Verify SOS opens the help screen and retains confirmation; never place an emergency test call.
- Check all combinations of labels, columns, app font size, system font size, theme, notification badges, external icons, favorite contacts and RTL. Verify the user's settings stay independent after update, rotation and process restart.
- Repeat the energy protocol from 0.9.17 on the same hardware and conditions. No measured improvement is claimed before this run.
- Test autonomous use: call family, dial number, return missed call, read messages, take and find a photo, identify ringer status, open notifications, use the assistant, return Home. No prompting during the task.


## 0.9.19 — Compatibility & Pareto gate (pending device tests)

### Historical assistant test (0.9.19 only)

The temporary diagnostic screen was removed in 0.9.20. For current releases test the actual Home microphone with the configured Android assistant, including unavailable-provider fallback. Do not use the old diagnostic routes.

### Regression matrix and performance

- Run `scripts/test_logic.sh`, `scripts/verify_project.py`, `scripts/check_translations.py --strict`; run the existing CI build (debug and signed release). These checks are not Android UI tests.
- On dedicated API 26, 30 and 36 emulators with an empty test profile, run `python scripts/smoke_device.py path/to/app-debug.apk`. This clears the app's test-profile data; never use it on a physical device with personal data.
- Verify 1/2/3 columns, label visibility, system/light/dark/contrast, normal and large fonts, long translated labels and RTL, stable icon positions and consistent navigation. Test all protected controls, including list updates during a hold: no call or new row action may fire after a row is rebound. Validate the dialer suggestions with synthetic contacts and only canceled or test calls. Verify missed-call and notification counters, ringer modes, signal and dual SIM, battery colors and charge.
- Gallery: empty photo/video/trash, permission grant/deny/revoke/partial access, orientation, scroll, select and deselect without flicker, swipe and zoom, return to the same grid position, optional trash and deletion with test media only. Re-enter repeatedly and inspect memory; detached views should not keep decoded thumbnails alive. Verify state and no stale thumbnails after low-memory callbacks.
- Settings: confirm-tile preference is hidden when hold protection is active, restored when disabled; verify independent preferences, old JSON backups with obsolete `list_page_buttons`, no automatic Home reorder. Verify stale/uninstalled shortcuts, copyable error messages, and migration after update without uninstalling.
- Repeat the prior ADB battery protocol on the same hardware, now comparing 0.9.18 vs 0.9.19. Use `adb shell dumpsys meminfo it.essentia.launcher`, `adb shell dumpsys batterystats`, and `adb shell am start -W -n it.essentia.launcher/.MainActivity` on a controlled device. Do not infer actual energy savings from these source changes alone.
- Final user-autonomy trial: contact/call, missed call, WhatsApp, photo capture/view, ringer, notification, voice assistant, return Home. No assistance or real emergency dialing. Freeze features until blocking defects are corrected.
- Capture real anonymized emulator/device screenshots for public README, after the UI checks pass. Publish a pre-release using tag `v0.9.19` only after testing. No release or upload is performed by this source archive.


## 0.9.20 — ongoing real-device testing

- Upgrade from signed 0.9.19 without uninstalling. Confirm settings and Home remain unchanged. The assistant diagnostic page and trace must be absent; verify real listening from the existing Home microphone, not merely intent acceptance.
- Advanced settings → Notification diagnostics: verify access denied, access granted but disconnected, connected with empty list, grouped notifications and unread/seen/missed counts. Refresh and copy; verify no change to notification state, no message content, no report persistence. Test API 26 access fallback and Android 13+ clipboard.
- Tap the Home sound control and quick controls three times: ring → vibrate → silent → ring. Test external mode changes, DND restrictions and hardware without vibration. Verify actual system state, icon and spoken description. Do not grant new permissions automatically.
- More functions: check distinct three-tile plus icon, label, overflow alert color, high contrast and classic style. Verify touch size on compact screens.
- App list: confirm A–Z opens the shared grid, available letters jump to matching headings, empty letters are disabled, searching updates the index, # covers non-letter names, return from app preserves position, and contact index still behaves identically. Test multiple scripts, accent marks, RTL and large text.
- Run existing CI, strict catalog validation, source policy and framework-independent tests. Real device tests remain in progress; decide freeze only after user feedback.


## 0.9.21 — Pareto and resilience regression

- Run `bash scripts/test_logic.sh`, `python3 scripts/verify_project.py` and `python3 scripts/check_translations.py --strict` before Android build.
- On a dedicated emulator, run the updated smoke test, including notification diagnostics. Check the assistant using the actual Home microphone only.
- With synthetic contacts, rapidly type several queries and navigate Home/Contacts/Apps/Recent/Gallery. Final results must match the last query; no outdated dialog or image should appear on another screen.
- With synthetic data, confirm a contact edit, contact link or clear-call-log action and navigate away. A queued confirmed write must not be dropped merely because the screen was replaced. Rotation/process death remain separate tests; use test data only.
- Hide the cellular status setting and return Home; verify no cellular listener is registered for the hidden indicator. Re-enable and verify current signal, voice SIM, and permission denial. Test torch in Home and Quick controls, leaving Quick controls with torch on and reentering; check actual state and fallback on hardware without flash.
- Change a synthetic contact photograph while a previous decode is running; confirm stale cache data does not repopulate after invalidation. Test thumbnail rendering at initial start, returning to Home, and permission revocation.
- Install signed 0.9.21 over 0.9.20 without uninstalling; verify all saved tiles, shortcuts, requests, contacts/favorites, preferences, gallery settings and local notification state remain present.
- Compare 0.9.20 and 0.9.21 on the same device for launch time, memory, battery and APK size. No improvement is assumed from static analysis. Continue the existing personal daily-use test; no additional user panel or separate accessibility audit is required by this release.


## 0.9.22 — KISS & native modernization regression

- Rapid contact search, call history and gallery filtering while navigating away: no stale rows, no cancellation error dialog, no lost confirmed mutation. Change language or rotate immediately after confirming a contact edit; verify contact and any corresponding local favorite. Force-stopping a process is not a guaranteed write-completion path.
- Return from an external app to a basic Home: time, battery, network, ringer, notices and missed calls refresh. With quick favorites, custom apps or dynamic colors, verify normal reconstruction and current photos/icons. Uninstall a custom app while Essentia is paused; verify fallback. No new notification behavior expected.
- Open/close gallery repeatedly and rotate/recreate Activity while filtered and scrolled; verify filter, sort and position; selected deletion actions must not be replayed. Background memory trim and return should not show obsolete images.
- In Android 13+ system App languages select an Essentia language, then default; verify all screens and number formatting, without changing phone language or region. On API 26/30 verify legacy language selection and system bars; on API 30+ check light/dark bars, IME and cutouts.
- Import a valid version-1 JSON, a truncated document, unsupported version, invalid UTF-8 and extra content; invalid files must not replace preferences. A valid import still requires explicit confirmation. No new backup fields or format version.
- Grant/revoke contacts, calls and media access; re-enter affected views and confirm observer updates. No new permissions.
- Run CI including vital lint, runtime file check and merged permission check. Run smoke API 26, 30 and 36. API 37 smoke is suspended until the SDK and emulator image are verified on CI. Test Android 17 contact access, foreground audio controls, launch intents, notification restrictions and memory behavior before raising target SDK.
- Install signed 0.9.22 over 0.9.21 with the original key, never uninstall the daily-use app to work around a signature mismatch. Verify preserved settings, call and gallery data, and shortcuts. No live emergency call in testing.
- Compare the two signed builds on the same phone, configuration and media/contact dataset. Use Android SDK platform-tools: `adb shell am start -W -n it.essentia.launcher/.MainActivity`, `adb shell dumpsys meminfo it.essentia.launcher`, `adb shell dumpsys gfxinfo it.essentia.launcher`, `adb shell dumpsys batterystats it.essentia.launcher`; record comparable warm/cold states without force-stopping the daily default launcher. Use APK report for actual size; keep reports local and redact personal details. Do not infer energy savings from static changes.

## 0.9.23 — Less is More

- Fresh install: opening Home and settings must not prompt for optional access. Contacts, recent calls, gallery and notifications request access only when deliberately entered. Deny, retry via deliberate action, grant, revoke, and return from Android settings; no automatic prompt loop. Test notification access granted but listener disconnected. Test direct call fallback, torch, contact edit/link, and clear call history on a disposable emulator.
- Adjust brightness by drag and by +/- with hold protection; request special Android access only on a deliberate change, not per slider tick. If denied, verify app-only brightness and no repeat on resume; grant and verify intended adjustment. Tap the signal indicator or enable it explicitly to request phone-state access; verify the rest of Home remains usable if denied. Native shortcuts: accept/decline default Home role, test return to picker on grant, no automatic re-prompt on decline.
- Settings must have eight main items. Open Backup and restore; verify import/export entries, cancel without selecting a file, export and re-import a disposable configuration. Old 0.9.22 JSON keyboard flags must be ignored, other settings retained. Validate signed color integers and reject invalid/transparent/low-contrast colors.
- Add apps with transparent, white-backed, black, colored and adaptive icons; add native shortcuts with and without their own icon, and web links offline. No color chooser at addition. Verify automatic foreground, stable background after process restart and app update, manual palette, Automatic reset, removal/re-add, backup restore, classic/high-contrast precedence, badges, narrow screens and hidden labels. Real icon visibility is not certified by the pixel-based heuristic.

## 0.9.24 startup and identity regression
- On API 26 and 30+, clean-install the new ID, cold-launch, force-stop and relaunch. Check Home, light/dark theme and keyboard/system-bar insets.
- Verify the signed release on the device that reported the startup crash; preserve the old installation until configuration is recovered.
- Import the previous settings JSON; permissions, launcher role and OS-pinned shortcuts may need to be set again. Old and new application IDs cannot be updated in place.
- Compare GitHub job timings only with similar cache conditions; check lint, runtime file report and final signed APK.
- Commands in older test sections use the current ID; use the matching installed ID for historical builds.


## 0.9.25 resource and Lint regression

- Install signed 0.9.25 over 0.9.24; preserve settings, shortcut colors, permissions and launcher role. Verify cold start.
- Hold-protected tiles and dialog lists: confirm a sustained touch activates once, short/moved/multi-touch gestures do not activate, and leaving a screen during a hold never triggers the old action. Test disabled controls and contact detail.
- On API 26–29, gallery opens and trash stays unavailable. On API 30+, test move, cancel, restore and permanent deletion of disposable media, including Activity recreation.
- Check battery label, protected slider ratios, pagination and one/multiple additional contacts; check Arabic/RTL and Indonesian per-app language selection on API 33+.
- Confirm original full-color launcher icon and themed variant in a launcher that supports themed icons on API 33+.
- Compare new full Lint report with the successful 0.9.24 report, retaining intentional native API and compatibility warnings.

## 0.9.26 — Deep Streamlining

- Export a backup from 0.9.25 first. Install 0.9.26 as a signed update; verify settings and all native shortcuts. Legacy saved text requests are intentionally excluded, not converted.
- On a disposable image, move it to trash, disable trash, verify no deletion prompt and restore it from the gallery trash. Re-enable trash. Check cancelled operations and pending journal during Activity recreation. On API 26/29 ensure no native trash option.
- Reorder Home tiles using arrows; verify scrolling, boundary buttons and persistence; app and shortcut pickers remain separate. Test missing/reinstalled app, native shortcut revoked, no flash and no SIM.
- Export/import the trash setting and manual/automatic colors; old version-1 backup with obsolete keys imports only supported fields. Reject malformed or incomplete shortcut metadata. Never import pending/trash media IDs.
- Run Android emulator smoke test on API 26, 30, 36 and 37. The script resets the test emulator profile and never uses the production signing key.

## 0.9.31 — Ringer mode regression (device tests pending)

- On Home and Quick controls, cycle ring → vibrate → silent → ring with DND access granted. Check the actual system mode, label/icon and notification counts. Test without a vibrator (ring/silent) and fixed-volume devices where available.
- With access denied or revoked, ordinary allowed changes must still work without prompting. When a change is blocked, the protected dialog offers system DND access, an explicit alternative when available, sound settings and Close. Declining or closing must not activate another mode. Select an alternative, verify actual state and ensure a second refusal offers settings without recursively cycling.
- Grant access using system settings, return, check state without an automatic change, then retry explicitly. Revoke and repeat. If the access settings Activity is unavailable, test sound-settings fallback.
- Repeat with DND manually enabled and a scheduled mode active; confirm no direct rule/exception/schedule edits by Essentia. Android may change DND through the ringer transition itself. Test on POCO HyperOS and A32 GSI. Preserve HoldPress (including recovery dialog), TouchGuard and notification functionality.


## 0.9.32 Native Consolidation — verifiche dispositivo aperte

Con contatti/media sintetici, senza effettuare chiamate:
- Rubriche da 0, 100, 4096 e oltre 4096 righe telefoniche, più numeri e omonimi; accenti, RTL, caratteri non latini, ricerca per nome/sottostringa numerica. Verificare primo/ultimo risultato, indice #/A–Z e scroll; nessuna perdita rispetto alla 0.9.31. Ripetere ricerca/apertura e tornare da dettaglio mentre provider aggiorna i dati, con input rapido e debounce. Modifica/aggiunta/unione da Android, revoca e nuova concessione dei permessi, modifica regione e manual refresh: niente foto/risultati obsoleti. Preferiti Home ed elenco, suggerimenti numerici: criteri invariati; nessun T9.
- Video locale breve, lungo, verticale e orizzontale, sorgente lenta o senza supporto: play/pause, fine e replay, uscita immediata mentre prepara, Home/app esterna/schermo spento, ritorno senza audio automatico, replay esplicito da posizione salvata, errore e riprova, navigazione foto/video e condivisione. Controllare risorse con ADB dumpsys media.player se disponibile; non usare file personali.
- Foto di test asimmetriche con marker sui quattro angoli e EXIF 1–8, incluse mirror, verticale/orizzontale, senza EXIF e file malformati. Confrontare griglia, preview e foto contatto su API26/27, 28, 29/36. Per video con metadata rotazione verificare thumbnail provider senza doppia rotazione.
- Audio: cambiare con slider, +/- con pressione prolungata, tasti volume, pannello HDMI/Bluetooth se disponibile e impostazioni Android; confrontare label, icone, letture effettive e comportamento DND concesso/negato/revocato. Drag non deve saltare; dopo rilascio riallineamento. Nessun osservatore audio fuori da Controlli rapidi.
- Eseguire CI ordinaria e smoke manuale già esistente separatamente (API26/30/36), più prove API28/29 reali o emulatori se disponibili. Misurare latenza apertura e ricerca, RAM e tempo di ritorno per la stessa rubrica sulle due release; non dedurre guadagni dai soli test JVM. I test sintetici locali non validano Android provider, audio HAL, rendering o codec.

## 0.9.33 — prove aperte

- Batteria: collegare/scollegare durante stima, uscire e rientrare nei controlli, Android 8/9+.
- Altre funzioni: cambiare pagina, orientamento, dimensione font e fallback.
- Preferiti: duplicati stesso package, ordine, app non disponibile, backup e ripristino.
- Revoca camera mentre in background; dialoghi colonne/scala, TouchGuard e HoldPress.

## 0.9.36 — Native Reliability (collaudo Android aperto)

- Con pulsanti scroll disattivi (default) verificare che l'intero viewport sia disponibile; attivarli, aprire impostazioni, Tutte le app, rubrica e notifiche. Liste vuote/brevi non devono riservare slot; lista lunga deve scorrere di una pagina e mantenere stabile il viewport ai singoli limiti.
- Filtrare una lista lunga fino a farla rientrare nel viewport, poi cancellare la ricerca; ripetere su schermo stretto e font grandi. Controllare ancora iniziale, frecce, navigazione e protezione pressione prolungata; verificare anche la soglia al limite esatto.
- Scorrere rapidamente rubriche e app, con icone lente, quindi cambiare filtro e tornare indietro: nessuna foto associata alla riga sbagliata, nessuno spostamento delle etichette causato dall'icona; anteprime scartate possono restare segnaposto fino al successivo binding.
- Aprire preferiti o tastierino mentre molte miniature sono in coda, mettere in pausa/riprendere senza cambiare schermo, verificare che i dati con chiave arrivino o siano ricaricati; cambiare pagina e controllare che i risultati obsoleti siano scartati.
- Tastierino con suggerimenti attivi: accesso rubrica non concesso (nessuna area vuota), poi concedere da sistema e tornare, verificare suggerimenti, revocare e ritornare, nessun accesso o contenuto residuo. Non attivare suggerimenti se disattivati nelle impostazioni. Nessuna chiamata reale necessaria.
- Regressione su Home, contatori e filtri notifiche, chiamate perse, separazione selettori e JSON backup; nessuna modifica al formato o ai permessi.
- Eseguire CI JDK17/SDK36, R8, Lint, firma, test aggiornamento con la chiave permanente, A32 GSI e POCO F6. Non dichiarare prestazioni migliorate prima di misure comparabili.

## 0.9.37 — Native Refinement

Eseguire i casi di collaudo aperti in `native_refinement_0.9.37.md` oltre ai gate precedenti.


## 0.9.38 — TTS hotfix (test Android da eseguire su dispositivo isolato)

- Voce selezionata, profilo normale, voce italiana offline installata, modalità aereo: aprire Telefono a freddo e premere subito 7; deve sentirsi 7 una volta, senza tono iniziale. Ripetere dopo ritorno a Home, pausa/ripresa e ricreazione Activity.
- Toccare 7, 7, 0 rapidamente durante OnInit; ordine e ripetizioni mantenuti, nessun tono prematuro. Ripetere a motore pronto. Testare con motore rallentato, assente, lingua non presente, voce non installata o di rete: a errore/timeout fallback tono, nessun tentativo di sintesi online. Non chiamare numeri reali.
- Durante inizializzazione con cifre in attesa, uscire subito, spegnere schermo o ruotare: nessun audio tardivo, nessuna riemissione automatica del numero ripristinato. Rientrare e verificare una nuova sessione.
- Verificare suono disattivato, modalità toni, * e #, silenzioso, vibrazione, TalkBack/esplorazione tattile (nessun TTS aggiuntivo), cambio profilo durante inizializzazione; nessun cambiamento a chiamata, formattazione e suggerimenti.
- Ripetere con italiano e almeno un'altra lingua installata; verifica su A32 GSI e POCO F6. Controllare logcat senza dati personali, errori di binding e lifecycle; nessuna chiamata reale e niente pubblicazione.


## 0.9.40 — Native Interaction (device gate open)

- Aprire Telefono con suggerimenti disattivi, con permesso negato/revocato, con zero/una/due/più corrispondenze. Nessuna riga vuota prima dei tasti; 1–9, *, 0, # e Chiama rimangono nella stessa posizione mentre arrivano risultati, nessuna chiamata automatica. Se viewport piccolo, scorrere fino ai suggerimenti.
- Controllare spaziatura effettiva 8 dp tra tasti e 12 dp tra gruppi, assenza di sovrapposizioni e tasti di almeno 48 dp su telefoni usuali. Misurare viewport reale a tema chiaro, scuro, contrasto, dinamico, orientamento, font app massimo e font sistema fino al 200% ove supportato; verificare RTL (ordine numeri convenzionale, testo numero LTR), navigazione gestuale/a tre pulsanti, tastierino leggibile e scroll quando necessario. Il numero lungo deve restare accessibile, selezionabile e scorrevole orizzontalmente.
- Premere + a numero vuoto e già inserito, ripetere +, selezione anche inversa, cancella carattere o intervallo, incolla, formattazione nazionale/internazionale e codici * / #. Non chiamare numeri reali. Con numero valido usare Salva contatto; verificare scelta nuovo/esistente e annullamento nell'editor di sistema, senza richiesta di permessi aggiuntiva né chiamata.
- Ripetere tutti i casi del TTS hotfix e pressione protetta HoldPress; suoni/voce/silenzioso/TalkBack, prima cifra e ordine in modalità aereo. Verificare pressione ripetuta e drag/scroll senza azioni accidentali.
- Home/Altre funzioni: identità visiva, tile, badge, ordine, ritorno da app esterne, ruoli e preferenze invariati. Secondarie: misurare spazi tra righe, pulsanti e frecce opzionali; focus/contrasto, font e stato vuoto non cliccabile.
- Rubrica: foto, nome/numero lunghi, ricerca senza risultati distinta da permesso negato; scheda profilo informativa, azioni chiamata/SMS/WhatsApp/modifica e storico presenti. Notifiche: stessa logica e contatori, riga vuota non azionabile; cancellazione solo con conferma.
- Controlli rapidi: SeekBar con nome accessibile, più/meno in modalità pressione lunga, stato suoneria/DND e luminosità con permesso negato/consentito; valori effettivi e nessun cambio non richiesto.
- Galleria: griglia 8 dp a 2/3 colonne, portrait/landscape/inset, toolbar compatta, foto e video, selezione, cestino e conferme invariati, posizione dopo ritorno. Test su media sacrificabili. Nessuna pubblicazione.

## 0.9.42 — Messaggi e tastierino
- Test su dispositivo: con SMS predefinito disponibile, aprire Messaggi dalla Home; verificare lista conversazioni quando l’app parte da stato iniziale; ripetere da conversazione già aperta e registrare il comportamento OEM. Nessun SMS inviato. Provare app SMS alternativa e assenza/indisponibilità su emulatore separato; nessun compositore vuoto forzato da Essentia. Da rubrica il destinatario deve essere presente; annullare. Ritornare alla Home; contatori esistenti invariati.
- Tastierino: vuoto, cifra, numero valido, suggerimenti attivi/disattivi; 8 dp tra tasti, quattro righe uniformi, pulsanti leggibili anche con font grandi/rotazione, nessun controllo sovrapposto; scorrimento se necessario. Verifica visiva reale da acquisire.

## 0.9.43 — Lifecycle e prestazioni
- Galleria: scorrere rapidamente, uscire durante caricamento, ruotare e rientrare; verificare miniature coerenti, assenza crash e nessuna nuova attività dopo distruzione. Ripetere con revoca del permesso e accesso parziale. Nessuna cancellazione di foto reali.
- ADB: raccogliere meminfo/gfxinfo/batterystats, confermare version_name/version_code in run.json, capture-status.json vuoto quanto a errori; confrontare stessa ROM, font, dataset, stato batteria e modalità. Dati locali da rivedere prima di condividerli. Tre scenari simulati verificano il report, non le prestazioni.

## 1.0.0-rc.1 — Gate pre-release
- Smoke API 26/30/36: eseguire il workflow manuale su emulatore dedicato, che cancella dati Essentia e logcat; mai sul telefono personale. Al viewport 1080x2160/440dpi verificare 12 controlli 4×3, spazi minimi 8 dp e altezza minima 56 dp tramite bounds UI Automator. Casi sintetici separati con test helper non dimostrano rendering Android.
- Per promozione stable: report Android CI della versione esatta, APK firmato con chiave permanente, impronta indipendentemente fidata, checksum, lint report, permessi e runtime; aggiornare sul dispositivo da 0.9.41 senza disinstallare, backup prima, verificare matrice e uso quotidiano. Misure ADB in condizioni comparabili. Nessun bug critico aperto e approvazione esplicita del committente.
