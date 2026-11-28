# BaldPhone Native — 0.1.0

Reimplementazione indipendente in italiano, ispirata al progetto BaldPhone (snapshot 14.0.0, commit `1e57ae0fba470455b58bc494da9994cf9807ee5b`). È una prima versione funzionale da verificare su dispositivi reali, non un aggiornamento binariamente compatibile con l'app originale. Nome di lavoro: BaldPhone Native.

## Compilazione con GitHub Actions (senza Android Studio)

1. Estrai lo ZIP. Crea un repository GitHub vuoto, anche privato.
2. Copia **tutto il contenuto** della cartella `BaldPhone-Native` nella radice del repository, compresa la cartella nascosta `.github` e `gradle/`.
3. Effettua push su GitHub. In alternativa, su GitHub apri **Actions → Android CI → Run workflow** dopo il primo commit.
4. Apri l'esecuzione. Se il passaggio Compile ha esito positivo, il workflow verifica la firma dell'APK debug e pubblica l'artifact `BaldPhone-Native-debug`. Scaricalo ed estrai `app-debug.apk`.
5. Installa l'APK su un telefono di prova con Android 8 o successivo. Non impostarlo come launcher su un dispositivo utilizzato per emergenze prima dei test.

Da Windows CMD, con Git installato:

```bat
cd C:\percorso\BaldPhone-Native
git init
git add -A
git commit -m "BaldPhone Native initial version"
git branch -M main
git remote add origin https://github.com/TUO-UTENTE/TUO-REPOSITORY.git
git push -u origin main
```

La CI usa JDK 17, Android Gradle Plugin 8.13.0, Gradle 8.13, SDK 36 e build-tools 36.0.0. Produce anche un APK release non firmato e un report Android lint. Il debug è installabile per test, non destinato alla pubblicazione. La chiave debug può cambiare fra runner: per aggiornamenti continuativi occorre una chiave di firma stabile custodita dal proprietario. Nessuna chiave privata è inclusa. Per distribuzione pubblica firmare la release con una chiave propria e verificare marchio, requisiti dello store e accessibilità.

## Compilazione locale opzionale

Installa JDK 17 e Android SDK (API 36 e build tools 36.0.0). Configura `ANDROID_HOME` oppure `local.properties` con `sdk.dir` e licenze SDK accettate.

```
# Linux/macOS
./gradlew :app:assembleDebug :app:lintDebug
```

```bat
REM Windows CMD
gradlew.bat :app:assembleDebug :app:lintDebug
```

Il wrapper di bootstrap proviene dall'archivio originale (JAR Gradle 4.1, checksum ufficiale verificato) e punta alla distribuzione Gradle 8.13 con SHA-256 ufficiale. La CI utilizza direttamente Gradle 8.13 tramite setup-gradle; non dipende dall'esecuzione del vecchio JAR. Si consiglia di rigenerare il wrapper con Gradle 8.13 una volta disponibile: `gradle wrapper --gradle-version 8.13 --gradle-distribution-sha256-sum 20f1b1176237254a6fc204d8434196fa11a4cfb387567519c61556e8710aed78`.

## Caratteristiche

- Launcher HOME selezionabile, orologio, data e indicatore di batteria; griglia personalizzabile a una/due colonne e conferma facoltativa prima dell'apertura dei riquadri.
- Tema chiaro/scuro/sistema, testo ingrandibile, controlli Android nativi e icone vettoriali. Interfaccia ispirata ai principi Material 3, senza dipendenza Material Components. Italiano come lingua dell'interfaccia.
- Tastierino telefonico, preferiti dalla rubrica selezionati dall'utente, due contatti SOS; chiamata tramite `ACTION_DIAL`, con conferma nel telefono di sistema. Non è un sistema di telesoccorso.
- Appunti salvati localmente, promemoria giornalieri con notifiche, cancellazione e modifica, riprogrammazione dopo riavvio e cambio orario. Gli avvisi possono essere ritardati se Android limita le sveglie; non garantiti in arresto forzato, telefono spento o notifiche disabilitate.
- Tastiera italiana opzionale offline (attivabile dalle impostazioni Android), lettere accentate, simboli, numeri e cambio tastiera. Niente predizione o autocorrezione; non memorizza il testo digitato.
- Selettore di immagini e video Android con visualizzatore locale, app installate con ricerca, collegamenti a WhatsApp, SMS, fotocamera, browser e mappe.
- Sveglie, timer, cronologia, notifiche generali e rubrica completa sono delegati alle app/schermate di sistema; disponibilità e grafica variano in base al dispositivo. Non è ancora presente un centro notifiche proprietario, né la cronologia nativa, il backup/migrazione dall'originale, profili caregiver, PIN, tutorial originali, foto dei preferiti, sincronizzazione o aggiornamenti in-app.

## Zero dipendenze applicative

`app/build.gradle` contiene `dependencies { }`. Nessuna AndroidX, Room, Glide, Volley, ACRA, Compose o SDK pubblicitario. Sono utilizzati il framework Android, Java e `org.json` (incluso nel framework). Gradle, AGP e GitHub Actions sono strumenti di build, non librerie incorporate volontariamente nell'app.

Nessun permesso INTERNET, nessuna telemetria, nessuna lettura globale della rubrica o del registro chiamate, nessuna installazione automatica di APK, backup automatico disattivato. I servizi esterni aperti tramite intent hanno politiche proprie. Contatti scelti, note e promemoria sono locali ma non cifrati a livello applicativo. La cancellazione dati elimina la configurazione. I promemoria possono richiedere l'autorizzazione notifiche e sveglie esatte; l'app funziona anche senza concederle, con limitazioni segnalate.

## Struttura

- `MainActivity.java`: launcher, UI nativa, impostazioni e navigazione.
- `ReminderStore.java`, `ReminderReceiver.java`, `RescheduleReceiver.java`: persistenza JSON, pianificazione e consegna promemoria.
- `ItalianKeyboardService.java`: tastiera opzionale (IME).
- `res/drawable`: icone vettoriali; `res/values`: temi e nome; `res/xml`: configurazione IME.
- `.github/workflows/android.yml`: CI di compilazione, firma debug, upload artifact e lint.
- `scripts/verify_project.py`: controlli statici sulla politica dipendenze/permessi e XML.
- `docs/TEST_PLAN.md`: checklist da eseguire su telefono/emulatore.

## Stato di verifica

Verificati nell'ambiente di preparazione: parsing Java 17, XML, riferimenti a icone, manifest, struttura della CI e assenza di dipendenze dichiarate. Il tentativo di avviare Gradle è bloccato dall'assenza di rete/DNS e dell'SDK Android. Non è stata eseguita la compilazione completa, il lint Android né una prova su emulatore o telefono. La prima build GitHub è quindi il test effettivo della compilabilità. Non è una release definitiva, non è certificata WCAG/TalkBack e non è indicata per utilizzo medico o di emergenza senza validazione.

## Licenza

Apache 2.0. Conservati `LICENSE` e `NOTICE` del progetto sorgente. Reimplementazione con modifiche sostanziali; non affiliata ufficialmente al progetto BaldPhone. Prima della pubblicazione verificare i diritti di uso del nome e del marchio.
