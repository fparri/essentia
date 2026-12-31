# Essentia 0.9.36 — Native Reliability

**Data:** 31 dicembre 2026  
**VersionName / VersionCode:** 0.9.36 / 46  
**Stato:** candidato beta; sorgente pronto per sottoporre la CI GitHub, non una release Android compilata, firmata o collaudata.

## Baseline, perimetro e decisioni

La base esclusiva è l'archivio allegato `essentia-0.9.35-native-accessibility-github(1).zip`, SHA-256 `9c620d19b0407ccc6ad5e2a2c5f7f928d25cef6d5306c08d7d11736bea118551`. Sono stati verificati i sorgenti reali, il manifest, la configurazione e i gate, senza ricostruire modifiche non documentate. La 0.9.36 non è un semplice aumento di versione.

Il committente ha confermato il passaggio 0.9.35 → 0.9.36 e i principi no-libs, KISS, Pareto, native-first, focus sull'utente finale e consolidamento. Le scelte puntuali sotto sono state effettuate a partire dalle evidenze del sorgente e dal master, non da una nuova segnalazione di bug su telefono. Lo ZIP più recente `BaldPhoneNeo-master(2).zip` della precedente conversazione non è stato recuperabile dalla Library; non è stato possibile verificare l'esatto confronto con quel nuovo snapshot né il precedente elenco di interventi concordati. Nessun codice upstream nuovo importato, nessuna attribuzione di novità non verificata. Il confronto specifico resta aperto.

## Interventi

| Area | Evidenza dalla 0.9.35 | Modifica 0.9.36 | Impatto previsto e limite |
|---|---|---|---|
| Lifecycle e priorità dati | MainActivity.submit instradava ogni operazione quiet nella coda photoWorker, limitata a 160 task e con DiscardOldestPolicy. Anche le letture dati con chiave favorite_contacts e dial_contacts potevano essere eliminate da saturazione o dalla pulizia in onPause. | ScreenReads.optionalPreview identifica solo letture non riportate e prive di chiave. Le letture dati quiet con chiave usano il worker ordinario, senza dialoghi nuovi; restano cancellabili per chiave/sostituzione schermata. | I dati essenziali non sono più soggetti allo scarto della coda anteprime. La latenza del worker dati va misurata: nessun incremento di prestazioni quantificato. |
| Scroll accessibile | ScrollButtons manteneva due slot INVISIBLE anche quando dopo un filtro non era più possibile scorrere. Gli aggiornamenti avvenivano anche durante il layout delle liste. | Entrambi GONE se non c'è scorrimento. Quando una sola direzione è al limite, lo slot rimane INVISIBLE per preservare il viewport. Rivalutazione del viewport pieno quando una lista viene sostituita con ancora iniziale; notifiche di layout/scroll accorpate e aggiornamento posticipato. | Più spazio disponibile quando i controlli non servono; verifica necessaria per limiti esatti, font grandi, filtri e contenuto dinamico su Android. Default off e backup invariati. |
| Liste e icone | NativeList azzerava la drawable prima di caricare l'icona e poteva riassegnarla con dimensione/padding diversi, causando variazioni dell'area testuale. Risultati tardivi dopo sostituzione del dataset potevano ancora trovare il vecchio tag nelle righe visibili. | ColorDrawable trasparente della stessa dimensione dell'icona finale; pad costante per tutta la durata del binding; reset per righe senza icona e invalidazione tag delle righe esistenti prima del cambio dati. | Label e impronta icona stabili; il risultato si applica al binding corrente. Un'anteprima scartata può rimanere segnaposto fino a nuovo binding. Non cambia la semantica dei pulsanti o il criterio di filtraggio. |
| Tastierino e permesso rubrica | Se la rubrica non era autorizzata alla costruzione, il panel suggerimenti non esisteva e reload non poteva recuperarlo nella stessa schermata; con revoca poteva rimanere spazio vuoto. | Creazione del contenitore quando la funzione è attiva nelle impostazioni, GONE quando manca permesso; reload ripristina contenitore e dati solo se consentiti. Cancellazione delle voci in memoria su revoca. | Nessun nuovo prompt o accesso. Da verificare concessione/revoca attraverso Android e ripresa schermata. |

Non è stato modificato il controllo di pressione protetta, la Home, il paging della galleria, il backup JSON, la personalizzazione o la logica di chiamate/notifiche. NativeList è condiviso, quindi la presentazione delle liste notifiche può beneficiare di allineamento e scroll; contatori, badge, filtri, stato visto e cancellazione sono invariati a livello sorgente. Nessun nuovo permesso, stringa, palette, biblioteca, servizio, cache o impostazione. L'opzione scroll_buttons rimane facoltativa e disattiva di default.

## Ricerca e alternative

- Android Developers: [ThreadPoolExecutor.DiscardOldestPolicy](https://developer.android.com/reference/java/util/concurrent/ThreadPoolExecutor.DiscardOldestPolicy) documenta la rimozione del task in attesa più vecchio in caso di rifiuto. Sono state valutate code illimitate per tutte le anteprime, caller-runs e un terzo pool: rispettivamente rischio di accumulo, blocco thread UI o complessità inutile. Si mantengono le due code esistenti e si limita lo scarto ai lavori visivi non essenziali.
- Android Developers: [View](https://developer.android.com/reference/android/view/View#canScrollVertically(int)) distingue la possibilità di scorrimento nelle due direzioni; INVISIBLE occupa spazio di layout e GONE no. Preferito il comportamento nativo con spazi stabili ai singoli limiti, anziché overlay, composizione grafica personalizzata o pulsanti persistenti su liste brevi.
- Android Developers: [ListView](https://developer.android.com/reference/android/widget/ListView) richiede view all'adapter quando servono e ne ricicla le istanze. RecyclerView è un'alternativa più flessibile, ma introduce AndroidX; non è necessario qui. Si preserva il riciclo nativo e si corregge il binding senza nuova dipendenza.
- [Repository pubblico BaldPhone Neo](https://github.com/DamianKuzmiak/BaldPhoneNeo) e [releases](https://github.com/DamianKuzmiak/BaldPhoneNeo/releases): il riferimento pubblico descrive il fork e il passaggio a Kotlin/View Binding; non equivale al file ZIP fornito nella chat precedente. Nessuna migrazione di stack, nessun confronto puntuale con commit non identificato e nessuna importazione.

## Verifiche eseguite

| Controllo | Baseline 0.9.35 | Candidato 0.9.36 |
|---|---|---|
| verify_project.py | PASS | PASS (aggiunta verifica collegamenti scheduling/scroll/binding/permesso; controlli statici non prova UI) |
| verify_build_integrity.py | PASS | PASS |
| check_translations.py --strict | PASS, 380/380 risorse effettive per locale | PASS, invariato; report coverage rigenerato |
| test_logic.sh | 19 gruppi PASS | 19 gruppi PASS, 10 verifiche nuove in ScreenReadsTest |
| Parsing Java tramite JavacTask.parse | non eseguito | 51 file PASS, non risoluzione simboli Android |
| Android compile, R8, Lint, verifica classpath/permessi APK, firma | non eseguiti | non eseguiti |
| Android emulator, device A32/GSI e POCO F6/HyperOS | non eseguiti | non eseguiti |
| RAM, CPU, frame, batteria, latenza reale | non misurate | non misurate |

Ambiente locale: OpenJDK 21.0.13.1 (runtime con modulo jdk.compiler), nessun launcher javac né archivio ct.sym, SDK Android e ADB non disponibili. I test repository sono stati eseguiti con shim locale (non incluso nel progetto) che invoca il compilatore JDK 21 con `-source 17 -target 17` al posto di `--release 17` (warning atteso sul system modules path). Non equivale alla CI Temurin JDK 17 o alla compilazione contro android.jar. Tutti i 19 gruppi sono terminati con esito positivo (inclusi 573 asserzioni di NativeConsolidation, 108 NativeStreamlining, 10 nuovi controlli di routing/cancellazione in ScreenReadsTest). Traduzioni: 380 chiavi in 24 tag lingua, complete per ereditarietà ove prevista; nessuna revisione madrelingua.

Il Manifest (16 uses-permission, maxSdk legacy invariati), workflow CI/smoke, AGP 9.5.1, Gradle 9.6.1, Java 17, min/compile/target 26/36/36, LICENSE/NOTICE, SettingsTransfer, HoldPress, TouchGuard, NoticeModule, NoticeService, NotificationRules, TileBadge, PeopleModule e NativePager sono identici byte per byte alla baseline. Il solo gradlew ha ricevuto il bit eseguibile nell'archivio, senza modifiche ai byte del wrapper. Runtime libraries dichiarate: zero; la verifica della classpath risolta è un gate CI, non un risultato locale.

## Collaudo ancora richiesto

Vedi anche test_plan.md e release_checklist.md. Priorità: CI completa, verifica firma con certificato attendibile e aggiornamento senza perdita dati; liste brevi/lunghe e ricerca con scroll attivo, font grandi, RTL e temi; foto/icon binding tardivo, pausa/ripresa con dati in coda, tastierino senza/con permesso rubrica e revoca; regressione Home, chiamate perse, notifiche, foto circolari, gallery/trash, backup/restauro, ringer/DND. Nessuna prova di emergenza reale. Usare il collaudo quotidiano del committente; non distribuire pubblicamente prima della verifica.

## Applicazione incremento e file

Sovrascrivere nella root della **sola baseline 0.9.35** identificata sopra. Conservare file nascosti e directory. In caso di repository Git, verificare `git update-index --chmod=+x gradlew` se Windows o lo ZIP ha perso il bit eseguibile. Nessun file da eliminare. I file seguenti sono nuovi o modificati (gradlew solo mode):

- `app/build.gradle` — modificato
- `app/src/main/java/it/essentia/launcher/DialSuggestions.java` — modificato
- `app/src/main/java/it/essentia/launcher/MainActivity.java` — modificato
- `app/src/main/java/it/essentia/launcher/NativeList.java` — modificato
- `app/src/main/java/it/essentia/launcher/ScreenReads.java` — modificato
- `app/src/main/java/it/essentia/launcher/ScrollButtons.java` — modificato
- `docs/developer.md` — modificato
- `docs/development_history.md` — modificato
- `docs/native_reliability_0.9.36.md` — nuovo
- `docs/release_checklist.md` — modificato
- `docs/release_notes.md` — modificato
- `docs/test_plan.md` — modificato
- `docs/translation_coverage.md` — modificato
- `gradlew` — mode +x; byte invariati
- `master_prompt.md` — modificato
- `readme.it.md` — modificato
- `readme.md` — modificato
- `scripts/verify_project.py` — modificato
- `tests/ScreenReadsTest.java` — modificato

Le copie identiche di LICENSE e NOTICE di root sono incluse anche nell’incremento. Pacchetto completo: tutti i file (inclusi .github e asset legali). Nessun APK/chiave/cache/log privato.

Nomi in minuscolo per gli archivi consegnati, documenti, script e altre risorse normali; eccezioni obbligatorie/consolidate: classi e test Java (corrispondenza nome classe), AndroidManifest.xml, qualificatori di risorse values-pt-rPT, values-es-rUS, values-b+zh+Hant, LICENSE e NOTICE di root e asset per continuità legale.
