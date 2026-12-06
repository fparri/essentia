# Essentia 0.9.30 — Native UX Refinement

## Baseline e perimetro

Unica sorgente di partenza: `Essentia-0.9.29-SDK36-Hotfix-GitHub.zip`, corrispondente alla baseline che ha compilato con successo nel run GitHub Android CI #21. La precedente 0.9.30 Modern Toolchain Candidate non è stata utilizzata. Questa release la sostituisce come ramo di sviluppo. VersionName 0.9.30, VersionCode 40. Min SDK 26, Compile/Target SDK 36, Java 17, AGP 9.5.1, Gradle 9.6.1, Build Tools 36.0.0. R8, resource shrinking, firma, workflow e regole Lint restano invariati. Nessun APK prodotto in locale.

## Interventi e decisioni

| Intervento richiesto | Implementazione effettiva | Limite / verifica su dispositivo |
|---|---|---|
| Modernizzazione Colorful UI | NativeDesign: superfici secondarie piatte, ripple nativo, meno bordi/elevazione, comandi neutri, accento per azioni primarie. Home e Altre funzioni conservano gradienti e palette espliciti; alto contrasto preservato. | La resa visiva effettiva non è stata verificata su schermo Android. |
| NativeDesign | Icone dei comandi associate all'ID R.string anziché al testo tradotto; icone secondarie monocromatiche, righe con freccia e spaziatura uniforme. Dialoghi nativi con testo senza inferenza di icone dal testo. | I pulsanti con etichette dinamiche non ricevono automaticamente un'icona; quelle esplicite restano. |
| Impostazioni | Eliminato il doppio controllo della scala; dimensione foto contatti e colori dinamici spostati in Aspetto. | Le chiavi delle preferenze e il formato backup non cambiano. Le risorse testuali legacy non sono state eliminate per inseguire Lint. |
| Valori correnti | Tema, stile delle icone, dimensione del testo, foto dei contatti, colonne e durata pressione mostrati sulle righe delle categorie; switch nativi mantengono lo stato visibile. | Verificare lunghe traduzioni a font 200%. |
| Layout adattivi | La Home e la sua anteprima rispettano il numero di colonne preferito quando la larghezza misurata e il font lo consentono; altrimenti riducono le colonne. La griglia media usa una larghezza minima e un toolbar compatto sui display bassi. | Stima prudenziale tramite misura del carattere M, non un test su ogni lingua. Nessun cambiamento persistente della preferenza. |
| Anteprima Home | Controlli per colonne, scala testo e nomi direttamente nella schermata esistente; aggiornamento immediato usando le tile originali; ritorno ad Aspetto o Home settings secondo origine. | Anteprima a scorrimento della disposizione, non duplicato pixel-perfect della Home fissa. |
| Annullamento Home | Conferma per preset essenziale/completo, annullamento di un singolo cambio di disposizione da preset, scelta funzioni o riordino. Verifica stato atteso e chiavi ancora valide; memoria dell'Activity e Bundle, nessuna cronologia persistente. | Non ripristina collegamenti cancellati, contatti, impostazioni di aspetto o modifiche arbitrariamente precedenti; se l'ordine è cambiato altrove non propone undo obsoleto. |
| Selettore app | NativeList con righe riciclate e cache activityIcon già presente; filtro dei candidati e ricerca, senza introdurre dipendenze; sito web ha schermata separata. | Nessun nuovo elenco misto. I risultati restano una fotografia della sessione di selezione. |
| Informazioni applicazione | Intent ACTION_APPLICATION_DETAILS_SETTINGS per i collegamenti app disponibili e per le scorciatoie native con package associato; siti web esclusi. | Disponibilità gestita dal sistema e fallback di errore esistente. |
| Navigazione | Picker app, sito e scorciatoie tornano alla gestione collegamenti; salvataggio dei collegamenti torna allo stesso menu. Anteprima rispetta origine. Indietro da editor esistente torna alla scheda contatto; contatti rapidi rispettano origine e rientro dalla selezione. | Non è stato introdotto uno stack/framework generale; restano i fallback esistenti in caso di ricreazione delle schermate di dettaglio. |
| Controlli rapidi | Superfici separate, percentuali localizzate, suoneria aggiornata in posto, lettura valori al rientro, cambio modalità e tasti volume ricevuti dall'Activity. Luminosità locale durante trascinamento e scrittura globale alla fine, con controllo del permesso e dell'esito. Più/meno mantenuti con HoldPress. | Nessun polling permanente dei volumi; variazioni esterne non osservate possono richiedere rientro. Il sistema può limitare le modifiche a suoneria e luminosità. |
| Scheda contatto | Nome evidenziato, numero distinto, chiamata primaria, SMS e WhatsApp secondarie, azioni di gestione separate. Disponibilità delle app verificata. | Nessun cambiamento agli algoritmi di identità telefonica, fusione contatti o registro chiamate. |
| Galleria | Foto/video chiaramente selezionati con etichette sui display normali, nome album sempre visibile, conteggio selezione localizzato, posizioni distinte per griglia e cestino, ritorno dalla visualizzazione singola preservato. | Le letture di aggiornamento continuano a ricostruire la griglia quando previsto dalla baseline; posizione per riga, non ancoraggio permanente a URI dopo variazioni del catalogo. Non sono state alterate le operazioni sui file. |
| Photo Picker condiviso | Una funzione con request code, ACTION_PICK_IMAGES su API 33+ e su API 30+ con estensione R >=2, ACTION_OPEN_DOCUMENT come fallback. L'editor contatto usa lo stesso percorso con request code distinto. | La disponibilità del picker dipende dal dispositivo; da verificare anche la consegna del risultato al modulo contatti. |
| Funzioni disponibili | Wi-Fi/Bluetooth solo con feature presenti; regolazioni volume escluse su dispositivi a volume fisso; SMS/WhatsApp solo con app compatibili; TouchGuard configurabile se presente il sensore di prossimità. | Nessuna rimozione permanente delle preferenze. La torcia mantiene la precedente gestione di indisponibilità. |

## Verifiche svolte nel container

- `scripts/test_logic.sh`: tutti i 17 gruppi di test Java passati; 6 nuove asserzioni di layout in NativeLogicTest, che passa con 183 asserzioni. Test esistenti di paging, grouping, touch, backup/identità e trash conservati.
- `python scripts/verify_project.py`: tutti i controlli statici passati, compresi quelli aggiunti per risorse, UI e percorsi separati.
- `python scripts/check_translations.py --strict --report`: 376 risorse traducibili con copertura effettiva completa nelle 24 localizzazioni; 3 nuove stringhe localizzate. Traduzioni nuove non revisionate da madrelingua.
- Parsing sintattico dei 48 file Java applicativi tramite JavacTask e Java 17: nessun errore di sintassi. Non equivale alla risoluzione dei tipi e delle API Android.
- `py_compile` dei due script Python modificati superato.
- Smoke test ADB aggiornato per la nuova anteprima, selezione app e valori correnti; non eseguito per assenza di emulatore/SDK.
- Confronto binario con l'archivio baseline: Manifest, workflow `.github`, Gradle Wrapper, toolchain, LICENSE, NOTICE, PRIVACY, ColorfulArt, TouchGuard, HoldPress, NoticeModule, NoticeService, NotificationRules, TileBadge e DataEvents invariati. Anche i metodi di MainActivity dedicati a contatori e badge sono identici. In app/build.gradle soltanto bump VersionName/VersionCode.
- Nessun nuovo permesso, nessuna nuova dipendenza runtime dichiarata, nessuna nuova classe o servizio, nessuna reflection. Nessuna modifica alle configurazioni Lint.

## Limiti

Non sono disponibili un SDK Android, un emulatore o una compilazione Android in questo ambiente. Non sono stati eseguiti Android Lint, aapt2, R8, firma APK, test su dispositivi o benchmark. Il fatto che la 0.9.29 SDK36 Hotfix abbia compilato non certifica la 0.9.30. Le 6 nuove asserzioni coprono la logica di scelta colonne, non il rendering o l'interazione. Il collaudo va svolto su GitHub e su POCO F6/Samsung A32 GSI. Non è stato svolto audit di accessibilità, né test con altri utenti.

## Riferimenti ufficiali per le scelte native

- Android Photo Picker: https://developer.android.com/training/data-storage/shared/photo-picker
- Layout responsive con Views: https://developer.android.com/develop/ui/views/layout/responsive-adaptive-design-with-views
- Griglie e unità: https://developer.android.com/design/ui/mobile/guides/layout-and-content/grids-and-units

## Aggiornamento

Lo ZIP incrementale è destinato esclusivamente alla 0.9.29 SDK36 Hotfix. Sovrascrivere i file omonimi; nessuna eliminazione. Non applicarlo alla vecchia 0.9.30 Modern Toolchain Candidate. Se quest'ultima è stata usata, sostituire il repository con lo ZIP completo, preservando la configurazione dei secret GitHub. Se una build precedente con lo stesso VersionCode 40 è già installata, l'aggiornamento dipende dalla firma coincidente e dal comportamento dell'installer; non disinstallare senza esportare la configurazione.
