# Pubblicare Tennis Score Manager su F-Droid

F-Droid accetta solo app libere che si possono compilare dal sorgente. Tennis Score Manager ha tutto quello che serve: mancano solo tre passi da fare su GitHub e GitLab (capitolo 2).

## 1. Cosa è già pronto nel repository

- **Licenza** GPL-3.0-or-later: file `LICENSE` e intestazione `SPDX-License-Identifier` in ogni sorgente. L'app mostra versione, licenza e link al codice in fondo alla prima pagina.
- **Solo librerie libere**: AndroidX, Jetpack Compose, Kotlin, ZXing (tutte Apache 2.0). Niente Google Play Services, Firebase, pubblicità o statistiche, quindi nessuna *anti-feature* da dichiarare.
- **Si compila dal sorgente** con Gradle (`./gradlew assembleRelease`). L'unico file binario è il jar del Gradle wrapper, che F-Droid controlla da solo.
- **Testi della scheda e icona** in `fastlane/metadata/android/`, nelle sei lingue (`it-IT`, `en-US`, `fr-FR`, `de-DE`, `es-ES`, `pt-BR`): titolo, descrizione breve (massimo 80 caratteri), descrizione completa, novità della versione in `changelogs/<versionCode>.txt`, icona in `en-US/images/icon.png`. F-Droid li rilegge dal repository a ogni versione.
- In `app/build.gradle.kts` il blocco `dependenciesInfo` è spento: F-Droid lo chiede, altrimenti l'APK firmato contiene un elenco delle librerie cifrato per Google Play.

## 2. Cosa resta da fare

1. **Rendere pubblico il repository**: GitHub › *Settings* › *General* › in fondo *Danger Zone* › *Change repository visibility* › *Public*. F-Droid compila solo da sorgenti pubblici. La storia del repository è stata controllata: niente password, chiavi o file privati.
2. **Mettere l'etichetta alla versione**: F-Droid compila da un tag. Dal clone aggiornato:
   ```bash
   git tag v2.4.1
   git push origin v2.4.1
   ```
   oppure su GitHub › *Releases* › *Draft a new release* › tag `v2.4.1` › *Publish release*.
3. **Chiedere l'inserimento in F-Droid**, in uno dei due modi:
   - **Il più semplice**: un account su GitLab e una richiesta *Request For Packaging* su <https://gitlab.com/fdroid/rfp/-/issues> con il link al repository. Un volontario prepara il file del capitolo 3; può volerci qualche settimana.
   - **Il più rapido**: fork di <https://gitlab.com/fdroid/fdroiddata>, aggiungere il file `metadata/io.github.steve_linux.tsm.yml` del capitolo 3 e aprire una *merge request*. I controlli automatici di F-Droid lo compilano e dicono se manca qualcosa.

Dopo l'approvazione F-Droid compila l'app e la pubblica nel suo catalogo, di solito entro qualche giorno.

## 3. Il file per fdroiddata

```yaml
Categories:
  - Sports & Health
License: GPL-3.0-or-later
AuthorName: Stefano Spagnolo
SourceCode: https://github.com/steve-linux/Tennis-Score-Manager
IssueTracker: https://github.com/steve-linux/Tennis-Score-Manager/issues

AutoName: Tennis Score Manager

RepoType: git
Repo: https://github.com/steve-linux/Tennis-Score-Manager.git

Builds:
  - versionName: 2.4.1
    versionCode: 9
    commit: v2.4.1
    subdir: TennisScoreManager/app
    gradle:
      - yes

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: 2.4.1
CurrentVersionCode: 9
```

Con `UpdateCheckMode: Tags` e `AutoUpdateMode: Version`, ogni nuovo tag `vX.Y.Z` con un `versionCode` più alto viene compilato e pubblicato da F-Droid senza fare altro.

## 4. Da sapere

- **Firma**: l'APK di F-Droid lo firma F-Droid con la sua chiave. Dalla 2.4.1 il nome del pacchetto è `io.github.steve_linux.tsm`, quindi l'app di F-Droid si installa accanto a una vecchia versione `com.tennis.scoremanager` installata da Android Studio, senza conflitti. Le partite sospese e lo storico della vecchia app (`Android/data/com.tennis.scoremanager/files/Storico`) non passano da soli alla nuova (`Android/data/io.github.steve_linux.tsm/files/Storico`): copiali a mano se servono, poi la vecchia app si può disinstallare.
- **Nome del pacchetto** `io.github.steve_linux.tsm` (`applicationId` in `app/build.gradle.kts`; il `namespace` del codice resta `com.tennis.scoremanager`): F-Droid lo userà per sempre, cambiarlo dopo vorrebbe dire pubblicare un'app nuova.
- **Schermate** (facoltative, ma rendono la scheda più chiara): file PNG o JPG presi dal telefono in `fastlane/metadata/android/en-US/images/phoneScreenshots/` con nomi `1.png`, `2.png`… Le altre lingue usano quelle inglesi se non hanno le proprie.
- **Ogni nuova versione**: aumentare `versionCode` e `versionName` in `app/build.gradle.kts`, scrivere `changelogs/<versionCode>.txt` nelle sei lingue (massimo 500 caratteri), poi il tag `vX.Y.Z`.
- **Firmware dei braccialetti**: F-Droid distribuisce solo l'app. I braccialetti si programmano dal sorgente con Arduino IDE (guida, capitolo 5).

## 5. L'app per l'orologio (TSM Orologio)

Il modulo `TennisScoreManager/wear` è un'app a parte, con il suo nome del pacchetto `io.github.steve_linux.tsm.wear`: su F-Droid ha una scheda sua, accanto a quella del telefono.

**Cosa è già pronto**
- Scheda nelle sei lingue in `TennisScoreManager/wear/fastlane/metadata/android/<lingua>/`: titolo, descrizioni, `changelogs/<versionCode>.txt`, icona in `en-US/images/icon.png` e schermate dell'orologio in `images/wearScreenshots/` (inglesi in `en-US`, italiane in `it-IT`; le altre lingue usano quelle inglesi). F-Droid la trova lì perché la build dichiara `subdir: TennisScoreManager/wear` (vedi la loro guida *All About Descriptions, Graphics, and Screenshots*). La scheda del telefono, nella `fastlane/` della radice, resta quella del telefono.
- Solo librerie libere: AndroidX (`activity`, `wear`, `wear.tiles`, `wear.protolayout`, `concurrent-futures`) e la `listenablefuture` di Guava che le Tiles si portano dietro. Niente Google Play Services: l'orologio parla col telefono solo in Bluetooth.
- `dependenciesInfo` spento anche in `wear/build.gradle.kts`; la build di rilascio (R8) è provata sull'emulatore.

**Il file per fdroiddata**: `metadata/io.github.steve_linux.tsm.wear.yml`, da aggiungere con una merge request come quello del telefono. La prima versione da compilare è quella del primo tag che contiene la PR dell'orologio (qui sotto `v2.9.0`, con l'orologio alla 1.1, `versionCode` 2):

```yaml
Categories:
  - Sports & Health
License: GPL-3.0-or-later
AuthorName: Stefano Spagnolo
SourceCode: https://github.com/steve-linux/Tennis-Score-Manager
IssueTracker: https://github.com/steve-linux/Tennis-Score-Manager/issues

AutoName: TSM

RepoType: git
Repo: https://github.com/steve-linux/Tennis-Score-Manager.git

Builds:
  - versionName: '1.1'
    versionCode: 2
    commit: v2.9.0
    subdir: TennisScoreManager/wear
    gradle:
      - yes

AutoUpdateMode: Version
UpdateCheckMode: Tags
CurrentVersion: '1.1'
CurrentVersionCode: 2
```

Con `UpdateCheckMode: Tags` F-Droid guarda `wear/build.gradle.kts` a ogni nuovo tag `vX.Y.Z` e compila l'orologio solo se il suo `versionCode` è salito: i tag sono gli stessi del telefono, ma l'orologio esce solo quando cambia.

**Da sapere**
- **Ogni nuova versione dell'orologio**: aumentare `versionCode` e `versionName` in `wear/build.gradle.kts` e scrivere `wear/fastlane/metadata/android/<lingua>/changelogs/<versionCode>.txt` nelle sei lingue, poi il solito tag.
- **Due app nello stesso repository**: F-Droid avverte che non è un caso del tutto rodato. Se la scheda dell'orologio mostrasse i testi del telefono, chi rivede la merge request può indicare la cartella giusta; i controlli automatici della merge request fanno vedere la scheda prima della pubblicazione.
- **Installarla sull'orologio**: F-Droid gira anche su Wear OS (scomodo sullo schermo piccolo ma funziona); in alternativa si scarica l'APK da F-Droid sul PC e si installa con `adb install` dopo aver attivato il debug via Wi-Fi sull'orologio (Impostazioni › Opzioni sviluppatore).
- **Tasto blu, pause e riepilogo** servono Tennis Score Manager 2.9 o successivo sul telefono: con un telefono più vecchio l'orologio fa solo da braccialetto (punto a chi lo porta, annulla).

