# Essentia 0.9.37 — Native Refinement (beta)

VersionCode 47. Base: 0.9.36 Native Reliability, SHA-256 `21150cfe5d28e85ef17cf21a6f23359b494fe1dfd2d84c7e05a4a4e1d2bdd387`.

Upstream consultato: BaldPhone Neo 15.2.3, `BaldPhoneNeo-master.zip`, SHA-256 `a4b890167534fa4001261687f4f52e7e800bbaf665c6b3b10b7a2ab77019e647`. Spunti funzionali da PhoneDeduplicator.kt, HapticManager.kt e FlashLightController.kt; implementazione Java autonoma, nessuna libreria importata.

- Rubrica: ranking non-SIM, mobile, foto, parità mantiene prima riga; chiave e confine del contatto invariati. Account SIM riconosciuto euristicamente da `.sim`, non classificazione universale OEM. Account type letto dalla proiezione Phone/Data, da verificare sui provider reali. Nessuna fusione o scrittura automatica.
- Scheda: riuso deduplicazione, etichetta tipo numero già localizzata dal framework, nessuna intestazione vuota. Nessuna riscrittura dell'editor.
- Feedback: TouchGuard usa il gate HoldPress esistente, senza ignorare impostazioni di sistema.
- Torcia: una richiesta pendente, conferma tramite callback, timeout 1500 ms annullabile, cancellazione su disconnect/errori. Stato non ottimistico; tocchi ripetuti ignorati finché pendente. Rimosso riferimento a pulsante mai assegnato.
- Galleria: invalidazione del doppio tap su multitouch e cancel; swipe già protetto dal flag multi. Nessun nuovo motore gesti.
- Migrazioni: nessun cambio schema o preferenze; rinviato refactoring senza esigenza concreta. T9 e profili multipli non introdotti.

## Verifiche
Baseline 0.9.36: 19 gruppi Java, policy e integrità wrapper PASS. Candidato: 20 gruppi Java con JDK 21 e `javac --release 17`, 5 nuove asserzioni di ranking; policy/XML, integrità wrapper e traduzioni strict (380 chiavi, 24 tag) PASS. Nessun SDK Android/ADB: build, Lint, firma, provider OEM, UI e collaudo fisico non verificati. Nessun benchmark.

## Collaudo aperto
Rubrica SIM/account locale/sincronizzato, stesso numero in persone diverse, tipo mobile, etichette personalizzate, edit e revoca permessi; torcia occupata, tocchi ripetuti, timeout e pause/resume; pinch seguito da tap, cancel, swipe e zoom; TouchGuard con vibrazione di sistema e app attive/disattive. Ripetere gate 0.9.36 e verifica firma. Non distribuire prima di build e collaudo.
