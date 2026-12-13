# Tennis Score Manager

![Tennis Score Manager](fastlane/metadata/android/en-US/images/featureGraphic.png)

**Sito / Website:** [tennis-score-manager.netlify.app](https://tennis-score-manager.netlify.app/)

[<img src="https://f-droid.org/badge/get-it-on.png" alt="Get it on F-Droid" height="80">](https://f-droid.org/packages/io.github.steve_linux.tsm/)

**Guida / Guide / Anleitung / Guía / Guia:** [Italiano](deliver/GUIDA.md) · [English](deliver/GUIDE.en.md) · [Français](deliver/GUIDE.fr.md) · [Deutsch](deliver/GUIDE.de.md) · [Español](deliver/GUIDE.es.md) · [Português](deliver/GUIDE.pt.md)

**Manuale d'uso illustrato (PDF, in italiano) / Illustrated user manual (PDF, Italian only):** [Manuale_Tennis_Score_Manager.pdf](https://github.com/steve-linux/Tennis-Score-Manager/releases/download/v2.6.0/Manuale_Tennis_Score_Manager.pdf)

**Server del circolo, guida per la segreteria / Club server, guide for the office:** [Italiano](deliver/GUIDA_SERVER.md) · [English](deliver/GUIDE_SERVER.en.md) · [Français](deliver/GUIDE_SERVER.fr.md) · [Deutsch](deliver/GUIDE_SERVER.de.md) · [Español](deliver/GUIDE_SERVER.es.md) · [Português](deliver/GUIDE_SERVER.pt.md)

App Android per tenere il punteggio del tennis (e del padel, che si conta allo stesso modo) secondo le regole ITF, con chiamate vocali da giudice di sedia (italiano, inglese, francese, tedesco, spagnolo e portoghese, anche senza internet), due braccialetti **M5StickS3** collegati in Bluetooth LE (oppure, per pochi euro, due **telecomandini Bluetooth da selfie**: guida, capitolo 6.3) e un tabellone a LED su TV o monitor (secondo telefono col cavo HDMI, Chromecast o browser, sull'hotspot di un telefono).

| Cartella | Contenuto |
|---|---|
| `TennisScoreManager/` | Progetto Android Studio (Kotlin + Jetpack Compose) |
| `firmware/TSM_Band/` | Sketch Arduino per i braccialetti M5StickS3 |
| `deliver/GUIDA.md` | **Guida passo passo**: installazione su Windows, Ubuntu e Fedora, Android Studio, Arduino IDE, uso dell'app, regole applicate. Tradotta in `deliver/GUIDE.en.md`, `.fr`, `.de`, `.es`, `.pt` |
| `deliver/installa_tsm.sh` | Tutto il progetto come blocchi `cat` (alternativa al clone), rigenerabile con `make_installer.py` |
| `deliver/FDROID.md` | Come pubblicare l'app su F-Droid |
| `fastlane/metadata/android/` | Testi e icona della scheda di F-Droid, nelle sei lingue |
| `TennisScoreManager/wear/fastlane/metadata/android/` | La scheda F-Droid dell'app per l'orologio (TSM Orologio), nelle sei lingue |
| `website/` | Sito [tennis-score-manager.netlify.app](https://tennis-score-manager.netlify.app/) in sei lingue: pagine statiche, nessuna build. Netlify lo pubblica da `main` solo quando lo si chiede: `bash deliver/pubblica_sito.sh` (o un commit con `[sito]` nel messaggio); i commit normali e le anteprime si saltano (`netlify.toml`) |

## Avvio rapido

Servono Git, Android Studio e Arduino IDE 2: come installarli su Windows, Ubuntu e Fedora è nella guida, capitolo 1.

```bash
git clone https://github.com/steve-linux/Tennis-Score-Manager.git
```

- **App**: Android Studio › *File › Open* › la sottocartella `TennisScoreManager` del clone › *Run*.
- **Braccialetti**: Arduino IDE › *File › Open* › `firmware/TSM_Band/TSM_Band.ino`, scheda **M5StickS3**, librerie **M5Unified** e **NimBLE-Arduino** (dettagli nella guida, capitolo 5).

## Build e test da terminale

```bash
cd TennisScoreManager
./gradlew testDebugUnitTest assembleDebug
```

Su Windows `.\gradlew testDebugUnitTest assembleDebug` da PowerShell. Serve un JDK 17 o più recente (`JAVA_HOME`): va bene quello incluso in Android Studio, nella sua cartella `jbr`.

I test dell'interfaccia girano sul PC con Robolectric: la prima volta scaricano da Maven Central l'Android che usano (una volta sola, poi resta nella cache).

Versioni: Gradle 8.14.3 · Android Gradle Plugin 8.13.2 · Kotlin 2.2.21 · compileSdk/targetSdk 36 · minSdk 26 (Android 8.0).

## Dove mettere le mani

| Cosa | File |
|---|---|
| Regole del punteggio (annulla = rigioca gli eventi) | `app/.../model/ScoreEngine.kt` + test in `app/src/test` |
| Frasi e chiamate vocali | `app/.../voice/Calls.kt`, parole e ordine di ogni lingua in `voice/CallWords.kt`, correzioni di pronuncia in `voice/Pronunciation.kt` |
| Tempi (25/90/120/30 s), messaggi, flusso partita | `app/.../MatchController.kt` |
| Scuola tennis (corsi, allievi, quote, lezioni annullate o spostate) e planning dei campi (campi, foto, prezzi, prenotazioni, periodi non prenotabili) | `app/.../club/ClubSchool.kt` e `club/ClubPlanning.kt` (in `MatchController` sono `school` e `planning`; `courtPlan` resta leggibile come prima), schermate `ui/screens/SchoolScreen.kt`, `CourtsPlanScreen.kt` |
| Tornei del circolo, squadre e classifica a sfida (il segnapunti parte da lì e il risultato torna da solo) | `app/.../club/ClubCompetitions.kt` (in `MatchController` è `competitions`), cosa chiede al resto dell'app in `club/ClubHost.kt`, schermate `ui/screens/ClubTournamentScreen.kt`, `TeamsScreen.kt`, `LadderScreen.kt` |
| Lavoro dell'allenatore (diario, obiettivi, agenda e pacchetti di lezioni, gruppi, corsi dalla segreteria con presenze e proposte, scheda progressi per l'allievo, partite da fuori, impegni, valutazioni e test, riepilogo del mese, ricevute dei pacchetti, registro presenze PDF/Excel) | `app/.../coach/CoachArea.kt` (in `MatchController` è `coaching`), cosa chiede al resto dell'app in `coach/CoachHost.kt`, schermate `ui/CoachUi.kt`, `ui/CoachCoursesUi.kt`, `ui/screens/LessonsScreen.kt` |
| Scheda partita e risultati tra segreteria e giocatori (convocazione ricevuta, partita preparata, risultato da rimandare e da registrare) | `app/.../club/MatchCardsArea.kt` (in `MatchController` è `cards`; il file aperto con TSM lo smista `receiveCardText` in `MatchController`), `data/MatchCards.kt`, `ui/MatchCardUi.kt` |
| Backup della segreteria (copia sul telefono e sul server, automatico, ripristino) | `app/.../club/OfficeBackups.kt` (in `MatchController` è `office`), `data/OfficeBackup.kt`, `ui/OfficeBackupUi.kt`, `service/DailyBackupJob.kt` |
| Progressi di chi gioca (giocatori dello storico, rating TSM, elenco da spuntare e PDF, obiettivi) | `app/.../player/ProgressArea.kt` (in `MatchController` è `progress`), cosa chiede al resto dell'app in `player/PlayerHost.kt`, `data/Rating.kt`, `data/Goals.kt`, `ui/screens/ProgressScreen.kt`, `ui/RatingUi.kt`, `ui/GoalsUi.kt` |
| Racchette (elenco, incordature, racchetta degli allenamenti, sessioni per racchetta) | `app/.../player/RacketsArea.kt` (in `MatchController` è `racketArea`; racchetta e sensazioni di una partita già giocata restano in `MatchController`), `data/Racket.kt`, `ui/screens/RacketsScreen.kt` |
| Invito alla rivincita (testo, condivisione, calendario) | `app/.../player/RematchInvite.kt` (in `MatchController` è `rematch`; "Come l'ultima volta" resta in `MatchController`), `data/Rematch.kt`, `ui/RematchUi.kt` |
| Trasferimento tra telefoni col QR | `app/.../player/TransferArea.kt` (in `MatchController` è `transfer`), `transfer/Transfer.kt`, `ui/screens/HistoryScreen.kt` (`SendDialog`) |
| Server del circolo dalla parte della segreteria (abbinamento, sincronizzazione, avvisi online, regole, inviti, tunnel, PIN) | `app/.../club/ClubServerArea.kt` (in `MatchController` è `serverArea`), `data/ClubServer.kt`, `ui/screens/ClubServerScreen.kt` |
| Avvisi del circolo (iscritti, convocazioni con la scheda partita, sorteggio, quote, soci, ricevute, CSV) | `app/.../club/ClubNotices.kt` (in `MatchController` è `notices`; la finestra `openNotice` resta in `MatchController`), `data/Notices.kt`, `ui/screens/NoticeScreen.kt` |
| Foto dei giocatori, ritratti di chi non ha la foto, foto ricordo della partita | `app/.../player/PhotosArea.kt` (in `MatchController` è `photos`), `ui/PlayerPhoto.kt`, `data/Storage.kt` (`savePhoto`, `matchPhotos`) |
| Allenamento con la fascia cardio (avvio, fine, riepilogo con racchetta e sensazioni, CSV e PDF) | `app/.../player/WorkoutArea.kt` (in `MatchController` è `workoutArea`; la sessione è `workoutArea.workout`, l'elenco salvato `workouts` resta in `MatchController`), `workout/WorkoutSession.kt`, `ui/screens/WorkoutScreen.kt` |
| Passaggio del profilo a un circolo o a un allenatore (file .tsm con foto, QR senza, casella della segreteria, arrivo del profilo e dell'allievo proposto) | `app/.../club/ProfileTransfer.kt` (in `MatchController` è `profiles`), `data/ProfileCards.kt`, `ui/ProfileShareUi.kt` |
| Casella dei file sul server del circolo (schede, risultati, presenze, proposte viaggiano da soli; "Dal circolo" in Gioca) | `app/.../club/ServerMailbox.kt` (in `MatchController` è `mailbox`), `data/MatchCards.kt` (`InboxItem`) |
| Backup di tutti i dati (automatico, con password) | `app/.../player/PersonalBackups.kt` (in `MatchController` è `backups`), `data/Backup.kt`, `data/BackupCrypt.kt`, `ui/screens/DataScreen.kt`, `service/DailyBackupJob.kt` |
| Cura del database dei giocatori (è lui?, unire, separare un omonimo, togliere o cancellare un allievo) | `app/.../player/PlayersArea.kt` (in `MatchController` è `playersArea`), `data/Players.kt`, `ui/screens/PlayersScreen.kt` |
| Esercizi guidati dell'allenamento dei colpi | `app/.../player/DrillsArea.kt` (in `MatchController` è `drillArea`), `data/Drills.kt`, `ui/screens/DrillsScreen.kt` |
| Voce dell'arbitro nelle impostazioni (frasi generate e registrate, import ZIP, prova voce) | `app/.../player/VoiceSettings.kt` (in `MatchController` è `voiceArea`; le chiamate in partita restano in `MatchController`), `voice/VoicePack.kt`, `voice/Announcer.kt`, `ui/screens/OptionsScreen.kt` |
| Funzioni scelte ("Cosa usi" per Tu e Allenatore, funzioni del circolo) | `app/.../club/FeatureChoices.kt` (in `MatchController` è `features`), `ui/PlayerFeaturesUi.kt`, `ui/ClubFeaturesUi.kt` |
| Prenota un campo dal giocatore (circoli, Cerco compagno, chat, controllo in background) | `app/.../club/PlayerBooking.kt` (in `MatchController` è `book`), `ui/screens/BookCourtScreen.kt`, `service/OnlineAlerts.kt` |
| File dei dati che si leggono ancora dopo un aggiornamento | `app/src/test/.../data/FormatUpgradeTest.kt`, esempi in `app/src/test/resources/formati/<versione>/` |
| Test dell'interfaccia senza telefono (Robolectric: l'app vera sul PC) | `app/src/test/.../ui/AppFlowTest.kt` (nuova partita, punti, annulla, sospendi e riprendi), `ui/StartupTest.kt` (ogni ruolo col tabellone TV acceso: tutte le schede e le schermate), `data/BackupRoundTripTest.kt` (backup, cancellazione e ripristino, anche con password) |
| Telecomandi Bluetooth da selfie (clic, doppio clic, pressione lunga) | `app/.../remote/PressDetector.kt` + test, `remote/RemoteInput.kt` |
| Protocollo Bluetooth (condiviso col firmware) | `app/.../ble/BandProtocol.kt` e in cima a `TSM_Band.ino` |
| Impostazioni dei braccialetti, stima autonomia | `app/.../ble/BandProtocol.kt` (`BandSettings`), `ble/BatteryModel.kt`, `ui/BandSettingsPanel.kt` |
| Testi nelle sei lingue, grafica | `app/.../ui/Strings.kt` (+ `StringsFr/De/Es/Pt.kt`), `ui/screens/`, `ui/Theme.kt` |
| Tunnel del server (Tailscale Funnel, porta riservata) | `server/deploy/tsm-tunnel*`, `server/.../Tunnel.kt`, `ui/screens/ClubServerScreen.kt` (`TunnelSection`) |
| Segreteria da PC (server HTTPS sul telefono, abbinamento, API, import CSV, pagina) | `app/.../desk/`, `app/src/main/assets/desk/`, `ui/screens/DeskScreen.kt`, `service/DeskService.kt` |
| Tabellone TV (pagina, server, telefono-tabellone) | `app/src/main/assets/scoreboard.html`, `app/.../tv/`, `ui/TvSection.kt` — anteprima: `scoreboard.html?demo=1` |
| TSM Arena (tennis sulla TV coi braccialetti) | `app/src/main/assets/arena.html` (gioco e grafica 2D, anteprima `?demo=1`), grafica 3D in `TennisScoreManager/arena3d/` (three.js, `sh build.sh` → `assets/arena/arena3d.js`; giocatore `assets/arena/male.glb`, CC0), `app/.../arena/Arena.kt` (impostazioni e messaggi), `ui/screens/ArenaScreen.kt`, `MatchController.kt` (`openArena`), `tv/TvServer.kt` (`/arena`), `ble/BandProtocol.kt` (`SWING`, `arena`); firmware 2.5: `TSM_Band.ino` (`setArena`, `sendSwing`) |
| Schermata di ricarica del braccialetto | `TSM_Band.ino` (`pollPower`, `drawCharge`) |
| Riconoscimento dei colpi (firmware 2.4) | `TSM_Band.ino` (sezione "colpi": FIFO del BMI270, calibrazione), `swing_detector.*` e `stroke_classifier.*` (copiati da SwingSense); app: `ble/BandProtocol.kt` (`STROKE`, `parseStroke`), `ui/BandSettingsPanel.kt` (`StrokesSection`) |
| Statistiche e cronologia punto per punto del riepilogo | `app/.../data/MatchStats.kt` (+ test), `ui/screens/MatchStatsPanels.kt` |
| Storico, giocatori e importazione dei JSON | `app/.../data/PlayerStats.kt` (+ test), `data/Storage.kt` (`saveFinished`), `ui/screens/HistoryScreen.kt`, `MatchController.kt` (`importMatches`) |
| Trasferimento tra telefoni col QR (storico e partite sospese) | `app/.../transfer/Transfer.kt` (server e `TransferBundle`), `player/TransferArea.kt` (`startSending`, `receiveFrom`), `ui/screens/HistoryScreen.kt` (`SendDialog`) |
| Statistiche in coda agli highlights (schermate, avatar, musica) | `app/.../video/HighlightStats.kt` (partita del video, righe + test), `video/StatsCardRenderer.kt` (disegno), `video/HighlightMaker.kt` (immagini e musica nel montaggio), `video/MusicClip.kt` (brano scelto), `video/StatsMusic.kt` (musica generata + test), `video/VideoPlayerActivity.kt` (`HighlightDialog`) |
| Torneo, categoria, turno, classifica e sesso dei giocatori | `app/.../data/Models.kt` (`SetupData`), `ui/screens/SetupScreen.kt`, `data/Reports.kt` (`eventLine`) |
| Racchetta virtuale (racchette, incordature, ore delle corde, sensazioni, confronto) | `app/.../data/Racket.kt` (`Racket`, `Stringing`, `RacketUse` copiata nella partita, `RacketCatalog`, `RacketStats` + test), `ui/screens/RacketsScreen.kt` (elenco, schede, confronto, `RacketPicker`, `RacketSessionCard`), `player/RacketsArea.kt` (`racketsFor`), `MatchController.kt` (`setMatchRacket`, `setMatchFeel`), `data/Storage.kt` (`rackets.json`) |
| Note della partita nel riepilogo (PDF, testo, .json) | `app/.../data/Models.kt` (`MatchRecord.notes`), `MatchController.kt` (`setNotes`), `ui/screens/SummaryScreen.kt` (`MatchNotesCard`), `data/PdfReport.kt`, `data/Reports.kt` (`text`) |
| Avatar senza foto (ritratti uomo/donna, sesso per nome) | `app/src/main/res/drawable-nodpi/avatar_*.webp`, `ui/PlayerPhoto.kt` (`PlayerAvatar`), `data/Storage.kt` (`playerSex`), `player/PhotosArea.kt` (`isFemale`, `setPlayerSex`), `MatchController.kt` (`tvPhotos`), `/avatar/` in `tv/TvServer.kt` |
| Progressi: filtri ed elenco da spuntare | `app/.../data/ProgressFilter.kt` (+ test), `data/Progress.kt`, `ui/screens/ProgressScreen.kt`, `player/ProgressArea.kt` (`progressItems`, `progressReport`) |
| Telecamera comandata dall'arbitro (inquadratura, registra, diretta, grafica, zoom) | `relay/RelayProtocol.kt` (`CAM_CMD`, `CAM_STATE`, `CAM_FRAME`, `CamCmd`, `CamState`), `relay/PhoneRelay.kt` (`camCommand`, `camFrame`, `sendCamFrame`), `video/CameraActivity.kt` (`onRemote`, `sendPreview`), `ui/CameraRemoteUi.kt` |
| Assistente inquadratura (inclinazione, obiettivo consigliato, livella, grandangolo) | `video/Framing.kt` (+ test), `video/FramingSensors.kt` (`CameraLenses`, `TiltSensor`), `ui/FramingUi.kt`, `video/CameraActivity.kt` (`useLens`, `setLevel`), `CamState.tilt/roll/lens` in `relay/RelayProtocol.kt` |
| Sagoma del campo e taratura per campo | `video/Framing.kt` (`Calib`, `lines`, `project`, + test), `ui/FramingUi.kt` (`CourtOutline`, `CalibrationPanel`), `data/Storage.kt` (`framingCalib`, `framingCalibFor`), `CamCmd.OUTLINE_*`/`CALIB` e `CamState.calib` |
| Rating TSM (Elo dallo storico, classifica, amichevoli) | `data/Rating.kt` (+ test), `ui/RatingUi.kt` (`RatingSection`, `SummaryRatingCard`), `MatchRecord.friendly`, `player/ProgressArea.kt` (`ratingTable`), `MatchController.kt` (`setFriendly`) |
| Rivincita (invito da condividere, calendario, stessa partita pronta in Nuova partita) | `data/Rematch.kt` (+ test), `ui/RematchUi.kt`, `player/RematchInvite.kt` (`rematchText`, `rematchCalendarIntent`), `MatchController.kt` (`prepareRematch`) |
| Allenamento al servizio (braccialetto dentro/fuori, clip per servizio, dove mettere il telefono) | `data/ServeTraining.kt` (+ test), `ui/ServeUi.kt`, `video/CameraActivity.kt` (`EXTRA_SERVE`, `serveOutcome`), `data/Storage.kt` (`saveServeSession`, `serveClipsDir`), `MatchController.serveTraining` |
| Analisi del movimento del servizio (MoveNet sul telefono, tre momenti chiave, dentro contro fuori) | `data/ServePose.kt` (+ test), `video/PoseAnalyzer.kt` (`PoseAnalyzer`, `ServeClipAnalysis`), `video/ServeAnalysisActivity.kt`; dipendenze `de.schliweb:tensorflow-lite-fdroid` (LiteRT compilato dai sorgenti, senza Play Services) e `com.google.ai.edge.litert:litert-api` (solo Java); librerie native di LiteRT solo ARM (su x86 manca solo l'analisi); modello scaricato a richiesta (`video/PoseModel.kt`); video con lo scheletro e zoom in `video/ReplayActivity.kt` (`EXTRA_POSE_DIR`); con più persone si segue chi serve e si coprono le altre (`ServeClipAnalysis.scout`) |
| Allenamento di dritto, rovescio e volée (direzione, dritto/rovescio della volée, posizionamento, analisi preparazione/impatto/finale) | `data/ServeTraining.kt` (`TrainedStroke`, `ShotDirection`, `Wing`), `data/ServePose.kt` (`groundMetrics`, + test), `ui/ServeUi.kt`, `video/CameraActivity.kt` (`EXTRA_STROKE`) |
| Ruolo unico (Tu, Allenatore, Circolo) e le sue schede, prima apertura guidata, Impostazioni (lingua, voce, dispositivi, ruolo, backup, versione), nuova partita in tre passi | `ui/screens/HomeScreen.kt`, `ui/OnboardingUi.kt`, `ui/screens/SettingsScreen.kt`, `Navigator.kt`, `MatchController.kt` (`HomeTab`, `Screen`, `setRole`), `ui/screens/SetupScreen.kt`, `ui/screens/OptionsScreen.kt` |
| Dati al sicuro (scritture sicure, backup automatici, backup con password, dati che restano alla disinstallazione) | `data/SafeFiles.kt`, `data/Backup.kt`, `data/BackupCrypt.kt`, `data/Storage.kt` |
| Allenatore (allievi, lezioni, corsi dalla segreteria, presenze, ricevute e registro PDF/Excel, calendario, Allenatore da PC) | `data/Coaching.kt` (+ test), `data/CourseCards.kt`, `data/ReceiptPdf.kt`, `data/AttendancePdf.kt`, `data/Xlsx.kt`, `ui/CoachUi.kt`, `ui/CoachCoursesUi.kt`, `ui/screens/LessonsScreen.kt`, `desk/CoachApi.kt` + `assets/desk/coach.js` |
| Scheda partita e risultato tra segreteria e giocatori (file .tsm, senza server), passaggio del profilo | `data/MatchCards.kt` (+ test), `data/ProfileCards.kt`, `data/ProgressCards.kt` |
| Analisi video dei colpi (migliori colpi, postura, colpo riconosciuto dal video, catena cinetica, note sulle clip) | `data/StrokeCheck.kt`, `data/StrokeVision.kt`, `data/KineticChain.kt`, `video/ClipNotes.kt`, `video/ServeAnalysisActivity.kt` |
| Intro degli highlights stile tornei | `video/HighlightIntro.kt` (+ test), `video/StatsCardRenderer.kt` (`intro`), `video/HighlightMaker.kt` |
| TSM sulla TV (Android TV: voce LEANBACK, trova il telefono da sola, passa ad Arena, voce dell'arbitro della TV) | `tv/DisplayActivity.kt` (`TvLauncher`, `TvVoice`), `tv/ScoreboardFinder.kt`, `tv/TvServer.kt` (`/arena/say`), `assets/scoreboard.html` |
| Pulsante del ruolo nella prima schermata | `ui/RolesUi.kt` (`RoleSwitchButton`), `ui/screens/HomeScreen.kt` |
| Foto dei giocatori | `app/.../ui/PlayerPhoto.kt` (`PlayerAvatar`, `EditablePlayerAvatar`), `data/Storage.kt` (`savePhoto`), `player/PhotosArea.kt` (`setPhoto`), `/photo/` in `tv/TvServer.kt` e `assets/scoreboard.html` |
| Fasce cardio Bluetooth (battito, calorie, zone, grafici) | `app/.../ble/HeartRateProtocol.kt` (+ test), `ble/HeartRateManager.kt`, `data/HeartStats.kt` (Keytel, zone, + test), `ui/HeartSection.kt`, `MatchController.kt` (`flushHeart`), `ui/screens/MatchStatsPanels.kt` (`HeartChart`, `HeartZones`) |
| Tornei Americano e Mexicano | `app/.../data/Tournament.kt` (turni, coppie, classifica + test), `ui/screens/TournamentScreen.kt`, `MatchController.kt` (`createTournament`, `nextTournamentRound`) |
| Scheda F-Droid (descrizioni, novità di ogni versione) | `fastlane/metadata/android/<lingua>/`, `changelogs/<versionCode>.txt` |
| Orologio Wear OS (telecomando, battito, pause, riepilogo, scorciatoia, quadrante, colpi) | `wear/.../WatchActivity.kt` (schermo, gesti, pause, riepilogo), `WatchBand.kt` (server GATT: servizio dei braccialetti e cardio 0x180D), `WatchProtocol.kt` e `WatchScore.kt` (+ test), `WatchHeart.kt`, `ScoreTile.kt`, `ScoreComplication.kt` (punteggio nel quadrante), `WatchStrokes.kt` (riconoscimento dei colpi copiato dal firmware, + test); sul telefono `ble/BandProtocol.kt` (`EVT_POINT_OTHER`, `names`, `timer`, `result`, `BandSettings.watch`), `ui/BandSettingsPanel.kt` (per l'orologio solo i colpi) e `MatchController.kt` (`pushScore`, `bandTimer`); scheda F-Droid in `wear/fastlane/metadata/android/` |
| Partita in diretta via link (stato del tabellone al server del circolo, pagina /live/CODICE/) | `app/.../club/LiveShare.kt`, `ui/TvSection.kt` (`LiveOnlineCard`), `server/.../Api.kt` (`liveSend`, `liveRead`), `server/.../Main.kt` (pagina `web/live.html`, copiata da `assets/scoreboard.html` in `server/build.gradle.kts`), `assets/scoreboard.html` (`LIVE`) |
| Stile «Televisione» del tabellone | `assets/scoreboard.html` (`renderTv`, anteprima `?demo=1&style=tv`), `tv/TvModels.kt` (`TvSettings.style`) |
| Calendario del telefono (.ics di lezioni e prenotazioni) | `data/IcsCalendar.kt` (+ test), `ui/CalendarExport.kt`, `ui/screens/LessonsScreen.kt`, `ui/screens/BookCourtScreen.kt` |
| Numero in evidenza in cima alle schede, "Al sole", Annulla dopo un'eliminazione | `ui/HeroCard.kt`, `ui/screens/MatchScreen.kt` (`MatchOptions.sun`, `TsmColors.sun`), `MatchController.kt` (`offerUndo`) e `UndoBar` in `ui/Components.kt` |
| Icone per concetto, funzioni usate (solo sul telefono) | `ui/TsmIcons.kt`, `ui/FeatureUsesUi.kt`, `data/Storage.kt` (`featureUses`) |
| Testi tagliati e schermate per lo store | `app/src/test/.../ui/TextFitTest.kt` (tedesco, carattere 1,3×), `ui/StoreScreenshotsTest.kt` (solo con `TSM_SCREENS=1`) + `deliver/make_store_images.py` |

## Licenza

Tennis Score Manager (app e firmware dei braccialetti) è software libero: puoi ridistribuirlo e modificarlo secondo i termini della **GNU General Public License versione 3 o, a tua scelta, qualsiasi versione successiva** (`GPL-3.0-or-later`), pubblicata dalla Free Software Foundation. È distribuito senza alcuna garanzia. Il testo completo è nel file [LICENSE](LICENSE); ogni file sorgente lo dichiara nell'intestazione (`SPDX-License-Identifier: GPL-3.0-or-later`). L'app mostra versione, licenza e link al codice sorgente in fondo alla prima pagina.

### Componenti di terze parti

Sono tutti compatibili con la GPL 3:

| Componente | Usato da | Licenza |
|---|---|---|
| AndroidX, Jetpack Compose, Material 3 | app | Apache 2.0 |
| Kotlin, kotlinx.coroutines, kotlinx.serialization | app | Apache 2.0 |
| ZXing core (QR del tabellone) | app | Apache 2.0 |
| Gradle wrapper (`gradlew`, `gradle/wrapper/`) | compilazione | Apache 2.0 |
| M5Unified, M5GFX | firmware | MIT (i font FreeSans arrivano da Adafruit GFX: BSD) |
| NimBLE-Arduino | firmware | Apache 2.0 |
| Core Arduino per ESP32, ESP-IDF | firmware | LGPL 2.1 o successiva, Apache 2.0 |

Materiale non di codice:

| Materiale | File | Autore e licenza |
|---|---|---|
| Musica delle statistiche negli highlights (primi 31 secondi) | `app/src/main/res/raw/stats_music.m4a` | "Nowhere Land" di Kevin MacLeod ([incompetech.com](https://incompetech.com)), [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/): chi pubblica un video con questa musica ne cita l'autore (l'app lo ricorda nella finestra degli highlights) |
| Ritratti stilizzati di uomo e donna | `app/src/main/res/drawable-nodpi/avatar_*.webp` | Stefano Spagnolo, GPL 3.0 o successiva come il resto dell'app |
| Modello MoveNet SinglePose Thunder int8 (posizione del corpo, per l'analisi del servizio) | non nell'app: l'app lo scarica a richiesta dalla release [`pose-model-1`](https://github.com/steve-linux/Tennis-Score-Manager/releases/tag/pose-model-1) e controlla lo sha256 (`video/PoseModel.kt`) | Google, [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0), da [Kaggle Models](https://www.kaggle.com/models/google/movenet) (versione 1, file non modificato, sha256 `b72fed22…6d222011`) |

Il codice Apache 2.0 si può unire a un programma GPL 3, non a uno "solo GPL 2": per questo la licenza è la 3 o successiva. Il firmware compilato contiene anche le librerie radio e Bluetooth di Espressif, fornite solo in binario: conta solo se un giorno si distribuisce il file `.bin` già compilato (oltre al sorgente), ed è la stessa situazione di firmware GPL per ESP32 come Tasmota e Meshtastic.
