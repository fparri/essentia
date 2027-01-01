# Essentia 0.9.41 — Native Visual Polish

Data: 1 gennaio 2027. Beta sorgente, VersionName **0.9.41**, VersionCode **51**.

## Diagnosi da schermate su dispositivo (0.9.40)

Le schermate reali su smartphone (tema scuro, testo Grande, navigazione a 3 pulsanti) hanno evidenziato quattro punti concreti:
1. **Dialogo Non disturbare / Suoneria:** il testo lungo passato a `AlertDialog.setTitle(...)` veniva troncato (`"Puoi modificare la m..."`) e le scelte erano solo testuali.
2. **Telefono (tastierino):** all'avvio senza suggerimenti rimaneva uno spazio vuoto eccessivo in basso; inoltre, con un numero già presente in rubrica, il pulsante mostrava comunque *Salva contatto* invece di aprire il contatto esistente.
3. **Galleria (Foto e video):** il dialogo intermedio *Opzioni* nascondeva *Seleziona* e *Ordina* dietro icone senza etichetta, mentre i pulsanti *Foto* e *Video* occupavano spazio verticale con testo ridondante.
4. **Sveglie e Impostazioni:** schermate troppo testuali e prive di icone nelle sotto-pagine; intestazione `"Telefono"` ambigua in *Impostazioni avanzate*; credits da aggiornare con **Fabio Parri**.

## Interventi effettivi

- **ControlsModule:** dialogo suoneria/DND con titolo breve (`ringerLabel(requested)`) e pulsanti visuali con icone dedicate (`ic_shield`, `ic_sound`/`ic_vibrate`/`ic_silent`, `ic_sliders`).
- **DialSuggestions & MainActivity (Telefono):** aggiunto `exactMatch()` su `DialSuggestions`; quando il numero corrisponde a un contatto esistente, il pulsante mostra *Modifica contatto* e apre `Intent.ACTION_EDIT` sul contatto corrispondente (`ContactsContract.Contacts.CONTENT_URI`). Il budget verticale dei suggerimenti è riservato solo quando il pannello è visibile e il massimo dei tasti sale a `128 dp` per evitare vuoti in basso all'avvio.
- **GalleryModule:** pulsanti *Foto* e *Video* compatti solo-icona; eliminato il dialogo *Opzioni* e portati *Seleziona* (`ic_select`) e *Ordina* (`ic_sort`) direttamente nella barra degli strumenti.
- **MainActivity (Sveglie e Impostazioni):** schermata *Sveglie* convertita in griglia visuale 2×2 con icone (`36 dp`) senza nota tecnica; icone aggiunte nelle intestazioni e in tutte le voci/toggle/azioni delle Impostazioni; dialogo *Backup e ripristino* (`SettingsTransfer`) e scelta suono tastierino (`chooseVisual`) resi visuali con icone; intestazione *Sistema* (`ui_system_c00416`) in *Impostazioni avanzate*; aggiunti **Fabio Parri** e **BaldPhone Neo (Damian Kuzmiak)** nei credits (*Informazioni e licenza*, `NOTICE` e `app/src/main/assets/NOTICE`).

## Verifiche eseguite

- `python3 scripts/verify_project.py` → **PASS**
- `python3 scripts/verify_build_integrity.py` → **PASS**
- `python3 scripts/check_translations.py --strict` → **PASS** (383/383 chiavi effettive su 24 tag lingua)
- `bash scripts/test_logic.sh` → **PASS** (23 gruppi Java)
- Build Android (`:app:verifyNoRuntimeLibraries :app:lintRelease :app:assembleRelease`), firma e verifica su dispositivo: **NON ESEGUITI** in questo ambiente (SDK Android/ADB assenti).
