# Essentia 0.9.22 — Audit di modernizzazione nativa

Base: archivio completo `Essentia-0.9.21-ParetoDeepRefinement-GitHub.zip`. Nessun codice o risorsa BIG Launcher utilizzati. Non è un documento di principi progettuali né un audit di accessibilità.

| Ambito | Modifica effettiva / decisione | Verifica residua |
|---|---|---|
| Memoria | onTrimMemory include UI_HIDDEN/BACKGROUND; livelli precedenti mantenuti su API <34; cache foto e miniature invalidabili | Misurare RAM, latenza di ritorno |
| Scritture | shutdown ordinato del worker e rimozione delle sole letture obsolete, aggiornamento dei preferiti spostato nella mutazione di contatto | Riproduzione di rotazione/distruzione Activity durante salvataggio; nessuna garanzia dopo kill del processo |
| Letture | Ticket con callback di cancellazione; CancellationSignal nel task; query selezionate e loop della rubrica/registro/galleria verificano annullamento | Provider reali; la cancellazione è best effort e non copre ogni IO |
| Home | Riutilizzo conservativo su resume senza app personalizzate, preferiti rapidi o colori dinamici, con preferenze/configurazione invariate; eventi essenziali aggiornati | Confrontare fluidità e verificare freschezza; onNewIntent conserva ricostruzione originale |
| Cache | Evitare caricamenti preferiti vuoti, proteggere inserimenti thumbnail da generazioni invalidate | Dataset grande, ritorno dalla sospensione |
| Osservatori | Registrazione condizionata al permesso di lettura; evita rebuild Home per modifica contatti se nessun preferito rapido | Revoca e ri-concessione dei permessi |
| Barre | WindowInsetsController su API 30+ e fallback precedente | Temi, margini, tastiera, API 26/30/36/37 |
| Lingua | LocaleConfig esplicito, 24 tag effettivi inclusi varianti e fallback inglese; selezione dalle impostazioni Android 13+ | Visualizzazione e formattazione reale, nessun selettore proprietario |
| Ripristino stato | Pagine impostazioni, controlli, Altre funzioni e griglia galleria; nessuna azione distruttiva riprodotta | Ricreazione Activity e processo; editor/transienti non ripristinati |
| Preferenze/backup | Riparazione valori scalari noti, validazione UTF-8 e schema/documento JSON v1 | Import/export reali; non è recupero universale di file corrotti né parser JSON rigorosamente RFC |
| NO LIBS | Nessun nuovo permesso, dependency block vuoto, verifica classpath release e permessi effettivi APK in CI | Eseguire i gate con SDK |
| Lint | Rapporto completo non bloccante, rimosso bypass lintVitalRelease; StrictMode log-only nelle build debug | CI potrebbe evidenziare errori preesistenti, da correggere senza disabilitare controlli |
| Toolchain | Gradle Wrapper unico, AGP 8.13.0, Gradle 8.13, SDK 36 invariati; API 37 scelta per smoke manuale | Migrazione SDK/AGP separata dopo build e collaudo; nessuna versione preview |
| Pareto/migrazioni | Nessuna funzionalità rimossa, nessuna migrazione storica eliminata; non introdotte astrazioni generalizzate | Valutare rimozioni solo con feedback e prove |

## Fonti Android ufficiali consultate

- https://developer.android.com/topic/performance/memory/manage-app-memory
- https://developer.android.com/reference/android/content/ContentResolver
- https://developer.android.com/guide/topics/resources/app-languages
- https://developer.android.com/reference/org/json/JSONTokener
- https://developer.android.com/about/versions/17/setup-sdk
- https://developer.android.com/about/versions/17/behavior-changes-all
- https://developer.android.com/about/versions/17/behavior-changes-17
- https://developer.android.com/build/releases/agp-9-5-0-release-notes

Android 17 richiede verifiche in particolare su contatti, volume e audio, memoria, notifiche e avvio di intent. Le modifiche di piattaforma per tutte le app vanno testate anche mantenendo target 36. AGP 9.x supporta SDK 37 ma non è stato installato o validato: non introdurre contemporaneamente due migrazioni non testate.

## Esito locale

- 14 gruppi di test Java passati (incluso ScreenReads con cancellazione e callback staccate), parsing sintattico dei 47 sorgenti applicativi Java 17.
- Risorse XML, riferimenti, manifest, 473 risorse traducibili e copertura effettiva dei cataloghi, 24 tag LocaleConfig, policy NO LIBS e privacy verificati staticamente.
- Manifest: i 15 permessi sono identici alla base; cambia soltanto la dichiarazione della lingua. Firma, application ID, SDK minimo, workflow di firma, licenza e attribuzioni conservati.
- Tentativo `bash ./gradlew --version` non riuscito: UnknownHostException services.gradle.org; SDK Android non disponibile. Nessun APK, Lint reale, prova su emulatore o benchmark eseguito. I nuovi gate CI sono configurati, non eseguiti.
- Non si afferma l'assenza di regressioni né una riduzione misurata di RAM, batteria o dimensione APK. Restano esclusi audit specifico di accessibilità, altri utenti e documento dei principi; continua il collaudo personale.
