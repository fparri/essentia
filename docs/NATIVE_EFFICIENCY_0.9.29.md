# Essentia 0.9.29 — Native Efficiency

> SDK36 hotfix: the original configuration described below is historical. The corrected build uses compileSdk 36 and targetSdk 36, including the manual smoke workflow (API 26/30/36). API 37 testing and the 0.9.30 candidate are deferred. No application source changes.

## Base e perimetro

Base: Essentia-0.9.28-NativeRefinement-GitHub.zip. VersionCode 39; Java 17; minSdk 26; compileSdk 37; targetSdk ordinario 36, test manuale 37. AGP 9.5.1 e Gradle 9.6.1 invariati. Nessun nuovo permesso, servizio, menu, dipendenza runtime dichiarata o accesso a API interne. Application ID, Manifest, procedura di firma, licenza Apache 2.0 e NOTICE preservati. Interfacce di selezione app/scorciatoie distinte; regole, badge, servizio, contatori e cancellazione notifiche non modificati.

## Interventi applicativi

| Intervento | Implementazione | Limiti e verifiche residue |
|---|---|---|
| Home | Snapshot di configurazione, preferenze e chiavi; invalidazione su eventi rilevanti. Riuso anche con app/preferiti, mantenimento delle letture limitate dei ritratti già richiesti. | Colori dinamici, perdita ruolo, fallback incompleto o modifiche della configurazione impongono ricostruzione prudenziale. Verificare aggiornamenti app/contatti mentre in pausa. |
| Aggiornamenti selettivi | DataEvents resta registrato per la vita dell'Activity; durante la pausa invalida senza ricostruire. Callback LauncherApps esclusivo con broadcast di fallback. | I provider contatti possono non indicare il singolo contatto cambiato: invalidazione dei preferiti conservativa. Le cache delle icone vengono azzerate al cambio package. |
| Registro chiamate | Pagine da 50, refresh con profondità già caricata e margine massimo di 50 chiamate aggiuntive per mantenere la coda precedente; ancora per ID della chiamata/gruppo e offset. Lettura fallita mantiene le righe. | Quando l'ancora viene eliminata, è un'intestazione o oltre 50 nuove chiamate interrompono la finestra, si usa la posizione disponibile. Il filtro del contatto può richiedere scansioni più ampie. Nessun dato del registro persistito. |
| Cestino | Riconciliazione asincrona delle operazioni pendenti dopo ritorno in primo piano e focus, leggendo MediaStore; verifica identità date_added/generation_added e scrittura unica del journal, senza cancellazioni. | Permessi parziali, volume assente, URI non verificabile o operazione live senza un ciclo pausa/ripresa possono lasciare il journal pendente: privilegiare integrità dei dati. Non forzare lo sblocco con cancellazioni. Verificare callback e provider OEM. |
| Normalizzazione | PhoneIdentity.Normalizer: regione stabile per lettura, cache LRU di 256 chiavi. | Nessun nuovo prefisso inventato, nessuna modifica dei numeri originali. Test JVM con formatter sintetico, non PhoneNumberUtils reale. |
| Icone | LruCache rasterizzata nativa, 2 MiB; chiave componente/densità/dimensione, invalidazione su eventi, ruolo e pressione memoria; guardia di generazione. | Resta da misurare il beneficio; non sostituisce la cache delle foto. |
| Ruolo launcher | Rafforzamento gestione eccezioni/fallback e invalidazione al cambio di ruolo. | Nessuna richiesta ripetuta o nuovo permesso; verificare Android 8/9 e 10+. |
| Preferenze | Colori automatici mancanti calcolati in memoria (64 voci) anziché scritti durante il rendering. Salvataggi espliciti e colori preesistenti preservati. | Nessuna modifica al formato del backup; misurare beneficio. |
| Formattazione | Date, orari di sistema 12/24h, quantità e durata video native. | 373 risorse traducibili e 24 tag lingua invariati. |
| Leggibilità | DataEvents riformattato; commenti mirati e metodi nuovi/critici resi più leggibili. | Non eseguita una riformattazione integrale automatica dei 48 file: nessun formatter standard disponibile; evitare diff generalizzati e modifiche non verificabili. |

## Integrità della build

- Tutti i riferimenti Actions nei due workflow sono SHA completi, con commenti dei tag; checkout v4.3.0, setup-java v4.7.1, setup-gradle v4.4.4, upload-artifact v4.6.2, download-artifact v4.3.0. Credenziali checkout non persistite. Nessuna nuova Action.
- JAR wrapper originale corrispondente a Gradle 4.1 sostituito con il JAR Gradle 9.6.1 già disponibile nello snapshot BaldPhoneNeo fornito; verificato byte per byte rispetto al checksum ufficiale. Script gradlew/gradlew.bat generati nello stesso snapshot, con intestazioni di licenza preservate. Non importato codice applicativo di terzi.
- Wrapper SHA-256: `497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7`.
- Distribuzione Gradle 9.6.1-bin SHA-256: `9c0f7faeeb306cb14e4279a3e084ca6b596894089a0638e68a07c945a32c9e14`.
- Verifica bloccante del JAR, URL e checksum distribuzione e pin SHA delle Actions prima di Gradle. Questo non è un audit completo delle dipendenze transitive della toolchain.
- Firma invariata; apksigner verifica l'APK e registra il certificato. Se configurato `EXPECTED_APK_CERT_SHA256`, un certificato differente blocca la build. Se non configurato, avviso e build compatibile con le configurazioni esistenti. Vedere docs/SIGNING.md. L'impronta attesa deve provenire da una precedente build fidata, non dalla build che si intende controllare.
- Una sola invocazione Gradle nella CI ordinaria; Lint bloccante, R8, resource shrinking e controlli permessi/dipendenze preservati. Smoke release separato.

## Misurazioni

`reportFullyDrawn()` una volta per Activity dopo il primo draw della Home con le tile costruite; non attende tutti i ritratti opzionali. `python scripts/measure_performance.py --cold-starts 3` (ADB) salva localmente avvio, memoria, frame, batteria e righe Fully drawn relative al package, quando disponibili. L'assenza del log non è interpretata come zero. Le misurazioni a freddo arrestano temporaneamente l'app; nessuna cancellazione dati o azzeramento log/statistiche. Nessun benchmark realmente eseguito.

## Verifiche svolte

- `scripts/verify_project.py`: OK, inclusi controlli di regressione Home, trash, cache, timing, notifiche e Manifest.
- `scripts/verify_build_integrity.py`: OK. Verificatore certificato provato con impronta sintetica uguale, diversa, mancante e non valida: esiti previsti.
- `scripts/test_logic.sh`: 17 gruppi di test Java passati; 17 nuove asserzioni (normalizzazione/cache, ordinamento/ancore, riconciliazione trash).
- `scripts/check_translations.py --strict`: 373 voci effettive per 24 locale tag, OK.
- Parsing sintattico dei 48 sorgenti Java (JavacTask.parse, non compilazione contro Android SDK); parsing AST Python e YAML; sintassi shell e help script ADB.
- Controlli di packaging e confronto con la base; verifica di equivalenza aggiornamento e sorgente completo.

## Da eseguire prima della promozione

Ambiente locale privo di Android SDK/emulatore/ADB e accesso ai server Gradle non funzionante: nessun APK compilato, Lint, R8, test reali o benchmark eseguiti. I test sintetici non sostituiscono il comportamento dei provider reali. Il report Lint più recente disponibile in precedenza non prova la qualità della 0.9.29.

1. CI ordinaria: compilazione, zero errori Lint, runtime effettivo, permessi, firma e report.
2. Smoke manuale con APK release su API 26, 30, 36; API 37 con target36 e target37. Smoke esteso con tre ritorni da Impostazioni esterne; test sintetici dei nuovi algoritmi non equivalgono a test end-to-end delle relative funzioni.
3. POCO F6 e A32 5G: Home con collegamenti/foto preferiti, installazione/aggiornamento/rimozione app, revoca ruolo/permessi, registro oltre 50 chiamate con nuove chiamate durante la lettura, raggruppamento e dettaglio, cestino con conferma/annullamento e processo interrotto (usare esclusivamente file di prova), backup, notifiche e badge. Nessuna modifica volta ad aggirare Play Protect.
4. Comparare ADB nelle stesse condizioni su 0.9.28/0.9.29; non presumere un incremento prestazionale misurato.
5. Toolchain: patch candidata separata AGP 9.5.3 (ramo stabile 9.5), Gradle 9.6.1 e Build Tools 36.0.0, mantenendo target36. Non promuovere target37 prima di verificare le modifiche di comportamento Android 17 (in particolare audio, notifiche, memoria e finestre).

## Fonti tecniche ufficiali

- https://developer.android.com/build/releases/agp-9-5-0-release-notes
- https://developer.android.com/about/versions/17/behavior-changes-17
- https://developer.android.com/reference/android/app/Activity#reportFullyDrawn()
- https://developer.android.com/reference/android/provider/MediaStore
- https://developer.android.com/reference/android/content/pm/LauncherApps.Callback
- https://gradle.org/release-checksums/
- https://docs.github.com/en/actions/security-for-github-actions/security-guides/security-hardening-for-github-actions

Le versioni autonome più recenti di Gradle non sono state adottate senza una combinazione AGP/Gradle verificabile; la candidata è una revisione conservativa e ancora da compilare. Nessun audit specifico di accessibilità, test con altri utenti o documento dei principi progettuali aggiunto.
