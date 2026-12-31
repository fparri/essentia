# Essentia 0.9.38 — Native Usability

Beta sorgente, VersionCode 48. Base: archivio completo 0.9.37. Confronto con changelog Neo e sorgenti SOS/PhoneNumberUtils. Non importato codice Neo: il suo fallback universale 112 e primo numero della lista non sono adottati.

**Nota storica:** il comportamento TTS iniziale descritto sotto è stato sostituito dal [TTS hotfix privato](tts_hotfix_0.9.38.md); consultare il nuovo report per lo stato attuale.

## Interventi
- 112 precompilato solo con rete UE e conferma TelephonyManager API29+; altrove o in errore, tastierino di sistema senza numero. Nessuna chiamata automatica.
- Due slot SOS conservati, compattazione alla rimozione del primo, inserimento dopo il contatto già presente se esiste un buco legacy.
- Audio tastierino spostato in Telefono: off, toni, cifre vocali. TTS inizializzato al bisogno, fallback toni durante inizializzazione o voce non locale, stop/shutdown al cambio schermata o pausa. Non parla con esplorazione tattile attiva; * e # usano toni. Nessun nuovo permesso; query di visibilità TTS_SERVICE. Motore di sistema esterno non controllato dall'app; nessuna richiesta di rete esplicita.
- Blocco verticale opzionale in Aspetto; Android può ignorarlo su schermi grandi. Due booleani aggiunti alla whitelist backup JSON v1; vecchi backup importabili, backup nuovi con nuove chiavi non importabili da 0.9.37 senza rimuoverle. Nessuna modifica Home, notifiche, toolchain.
- Tre nuove stringhe per catalogo base; traduzioni non revisionate da madrelingua.

## Verifiche effettive
JDK 21, javac --release 17: 21 gruppi Java PASS, nuovo test 13 casi paese. verify_project, verify_build_integrity e check_translations --strict PASS (383 chiavi, 24 tag). Non sono test Android. SDK/android.jar assente: compilazione, Lint, R8, firma, installazione e UI non verificati. Test manuali necessari: TTS offline/assente/lingua diversa, TalkBack, silenzioso, tocchi rapidi, cambio schermata, rotazione e ripristino, SOS con roaming e dual SIM (senza chiamate reali), backup vecchio e nuovo.

## Rinviati
Nessun refactoring generale Home, TouchGuard, snackbar, logging, stati di errore o eliminazione Note/codice senza difetto verificato. Nessuna migrazione AndroidX/Java21. Nessuna pubblicazione.
