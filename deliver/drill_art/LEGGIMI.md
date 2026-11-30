# Immagini realistiche dei disegni degli esercizi

Le persone e i campi dei disegni in prospettiva della raccolta di esercizi
(`TennisScoreManager/app/src/main/assets/drills/art/`) sono stati **generati con un'intelligenza artificiale**
(Google Gemini, "Nano Banana") nel novembre 2026, a partire da testi e guide scritti per questo progetto. Non ritraggono
persone reali né campi reali, e non contengono marchi. Traiettorie, bersagli, coni, lettere e la vista dall'alto li
disegna l'app.

## Come si rifanno

1. In una cartella (es. `~/Immagini/esercizi-tsm`) mettere:
   - `figure/<chiave>.png`: le dieci persone su sfondo trasparente, 1024 × 1400, piedi in basso (le chiavi sono in
     `make_drill_art.py`, `FIGURES`). Se l'immagine ha uno sfondo verde uniforme o nero, `togli_verde.py` e
     `togli_nero.py` lo tolgono;
   - `campo-intero.*`: il campo intero con linee e rete, in qualsiasi prospettiva purché le linee siano giuste;
   - `campo-mezzo.*` e `campo-mezzo.json`: una foto dove la metà vicina e la rete si vedono bene, con le righe del
     fondo e del servizio e i quattro punti dei pali della rete (cima e base, a sinistra e a destra).
2. `python3 deliver/drill_art/make_drill_art.py ~/Immagini/esercizi-tsm`: misura le linee (si ferma se non tornano),
   raddrizza i campi nella prospettiva dei disegni, rimette la rete al suo posto nel mezzo campo, ritaglia le figure e
   scrive `figure.json` con dove poggiano i piedi e dove sta la racchetta.
3. `TSM_DRILLS=1 ./gradlew :app:testDebugUnitTest --tests '*DrillImagesTest*'` (in `TennisScoreManager/`) rifà i 73
   disegni in `app/build/drill-images` (con le immagini e, in `disegnati/`, come prima) per guardarli.

`crea_guide.py` fa le guide da dare a Gemini per il campo, con la prospettiva esatta dei disegni.
