// SPDX-FileCopyrightText: 2026 Stefano Spagnolo
// SPDX-License-Identifier: GPL-3.0-or-later

package com.tennis.scoremanager.ui

import androidx.compose.runtime.staticCompositionLocalOf
import com.tennis.scoremanager.ble.BandProtocol
import com.tennis.scoremanager.model.Lang

/**
 * Testi dell'app, uno per lingua (vedi [stringsFor]). Le etichette dei cronometri restano in inglese come sul
 * tabellone ATP. I testi per i braccialetti vanno in maiuscolo e senza accenti (il font è ASCII).
 */
interface Strings {
    val appName: String get() = "Tennis Score Manager"

    /** Sigla del giocatore/squadra 1 o 2 ("G1", "P1"...), usata dove non c'è posto per il nome. */
    val playerTag: (Int) -> String

    /** Data lunga per riepilogo e partite salvate (SimpleDateFormat). */
    val datePattern: String

    // Pagina 1
    val setupTitle: String
    val clubSection: String
    val clubName: String
    val courtNumber: String
    val singles: String
    val doubles: String
    val doublesHint: String
    val sportSection: String
    val sportTennis: String
    val sportPadel: String
    val padelHint: String
    val player1: String
    val player2: String
    val playerName: String
    val clearFields: String
    val next: String
    val back: String

    // Pagina 2
    val optionsTitle: String
    val modeSection: String
    val modeReferee: String
    val modeBands: String
    val modeRefereeHint: String
    val modeBandsHint: String
    val modeRemotes: String
    val modeRemotesHint: String
    val remotesHowTo: String
    val bluetoothSettings: String
    val remoteFor: (String) -> String
    val noRemote: String
    val remoteConnected: String
    val remoteNotConnected: String
    val assignRemote: String
    val removeRemote: String
    val pressRemoteKey: String
    val remotePressed: String
    val remotesScreenOn: String
    val requirements: String
    val bluetooth: String
    val location: String
    val locationServices: String
    val enable: String
    val allow: String
    val ok: String
    // Fasce cardio
    val heartSection: String
    val heartRate: String
    val heartRateHint: String
    val heartHowTo: String
    val strapFor: (String) -> String
    val noStrap: String
    val strapSearching: String
    val strapConnected: String
    val strapConnecting: String
    val strapWaiting: String
    val strapNoContact: String
    val strapRelayed: String
    val strapNoDrops: String
    val strapDrops: (Int, Int) -> String
    val relayTitle: String
    val relayHint: String
    val relayMain: String
    val relayJoin: String
    val relayShowCode: String
    val relayShowQr: String
    val relayScanPrompt: String
    val relayNoSatellite: String
    val relaySatellites: (String) -> String
    val relayStop: String
    val relaySatelliteOn: String
    val relayConnected: String
    val relayDisconnected: String
    val relayPending: (Int) -> String
    val relayPreparing: String
    val relayShowBoard: String
    val workoutTitle: String
    val hcInstall: String
    val hcMissing: String
    val hcFailed: String
    val hcSaved: String
    val hcSave: String
    val workoutHint: String
    val workoutPickStrap: String
    val workoutStart: String
    val workoutPause: String
    val workoutResume: String
    val workoutLap: String
    val workoutEnd: String
    val workoutRecovering: (Int) -> String
    val workoutRecoveringHint: String
    val workoutSaveNow: String
    val workoutHistory: String
    val workoutNone: String
    val workoutDuration: String
    val workoutHrv: String
    val workoutHrvHint: String
    val workoutRecovery: String
    val workoutRecoveryHint: String
    val workoutLaps: String
    val workoutAvgShort: String
    val workoutMaxShort: String
    val workoutRecShort: String
    val workoutShareCsv: String
    val workoutSharePdf: String
    val workoutDeleteTitle: String
    val workoutDeleteText: String
    val workoutChart: String
    val progressTitle: String
    val progressFilters: String
    val progressPeriod: String
    val progressPeriodAll: String
    val progress30: String
    val progress90: String
    val progress365: String
    val progressWeekdays: String
    val progressOpponent: String
    val progressAnyOption: String
    val progressChoose: String
    val progressSelected: (Int, Int) -> String
    val progressSelectAll: String
    val progressSelectNone: String
    val progressNoneMatch: String
    val progressHint: String
    val progressWorkouts: String
    val progressMatches: String
    val progressPlayer: String
    val progressNoPlayers: String
    val progressCount: (Int) -> String
    val progressTooFew: String
    val progressFirstHalf: String
    val progressSecondHalf: String
    val progressTrend: String
    val progressBetter: String
    val progressWorse: String
    val progressSame: String
    val progressList: String
    val progressDate: String
    val progressResult: String
    val progressWon: String
    val progressLost: String
    val progressPointsShort: String
    val progressDfShort: String
    val progressWinnersShort: String
    val progressUeShort: String
    val progressWins: String
    val progressPointsWon: String
    val progressPdf: String
    val progressPrint: String
    val relayWifiOff: String
    val relayWifiOn: String
    val relayJoinCamera: String
    val cameraRoleOn: String
    val cameraOpen: String
    val cameraLiveFailed: (String) -> String
    val cameraNotSupported: String
    val cameraSaved: (Int) -> String
    val cameraSaveFailed: (String) -> String
    val cameraPermissions: String
    val cameraConnecting: String
    val cameraNoReferee: String
    val cameraWaitingScore: String
    val cameraScoreOk: String
    val cameraRec: String
    val cameraStopRec: String
    val cameraGoLive: String
    val cameraStopLive: String
    val cameraOverlay: String
    val cameraStreamSettings: String
    val cameraClose: String
    val cameraStopFirst: String
    /** Telecamera comandata dal telefono dell'arbitro: inquadratura e comandi. */
    val camRemoteTitle: String
    val camRemoteOpen: String
    val camRemoteHint: String
    val camRemoteWaiting: String
    val camRemoteGone: String
    val camRemoteZoom: String
    val camRemoteBattery: (Int) -> String
    val camRemoteFree: (String) -> String
    val cameraNoStreamKey: String
    /** Assistente inquadratura (telefono-telecamera) e scelta dell'obiettivo. */
    val assistTitle: String
    val assistButton: String
    val assistHint: String
    val assistDistance: String
    val assistHeight: String
    val assistCourt: String
    val courtTennisSingles: String
    val courtTennisDoubles: String
    val courtPadel: String
    val assistTiltIs: (String) -> String
    val assistFitsWith: (String) -> String
    val assistCornersOut: (String) -> String
    val assistMinDistance: (String, String) -> String
    val assistTooTall: String
    val assistUseLens: (String) -> String
    val assistShowLevel: String
    val assistHideLevel: String
    val assistPitch: String
    val assistLevel: String
    val assistAimLower: (String) -> String
    val assistAimHigher: (String) -> String
    val assistTurnCw: (String) -> String
    val assistTurnCcw: (String) -> String
    val assistOk: String
    val assistNoSensor: String
    val assistCenter: String
    val lensMain: String
    val lensWide: String
    val cameraLens: String
    val cameraLensBusy: String
    /** Sagoma del campo sull'anteprima della telecamera e sua taratura. */
    val outlineButton: String
    val outlineTitle: String
    val outlineShow: String
    val outlineHide: String
    val outlineHint: String
    val calibDistance: String
    val calibHeight: String
    val calibPan: String
    val calibLateral: String
    val calibFov: String
    val calibPitch: String
    val outlineLoaded: (String) -> String
    val outlineReset: String
    val outlineDone: String
    val cameraStreamHint: String
    val cameraStreamUrl: String
    val cameraStreamKey: String
    val videoTitle: String
    val videoHint: String
    val videoNone: String
    val videoPoints: (Int) -> String
    val videoDeleteTitle: String
    val videoDeleteText: String
    val videoYoutubeChapters: String
    val videoNoPoints: String
    val videoPoint: String
    val videoGame: String
    val videoSet: String
    val videoStart: String
    val videoKind: (String) -> String
    val videoImport: String
    val videoImportHint: String
    val videoTagHowTo: String
    val videoTagTooEarly: String
    val videoPointFor: (String) -> String
    val videoAgainTitle: String
    val videoAgainText: (Int) -> String
    val videoReopen: String
    val videoRestart: String
    val videoRestartAsk: (Int) -> String
    val videoRestartShort: String
    val videoUndoShort: String
    val introForm: String
    val formWin: String
    val formLoss: String
    val introLastMeeting: String
    val videoChaptersCopied: String
    val videoChaptersFew: String
    val videoTagStart: String
    val videoTagDone: String
    val videoTagSetupTitle: String
    val videoFirstServer: String
    val videoTagSetupHint: String
    val hlTitle: String
    val hlBig: String
    val hlRallies: String
    val hlMax: String
    val hlCustom: String
    val hlMusic: String
    val hlMusicPick: String
    val hlMusicReset: String
    val hlMusicHint: String
    val hlMusicCredit: (String) -> String
    val eventSection: String
    val eventName: String
    val eventCategory: String
    val eventRound: String
    val eventHint: String
    val playerRank: String
    val hlStats: String
    val hlStatsHint: (Int, Int) -> String
    val hlStatsNone: String
    val hlLastPoint: String
    val hlIntro: String
    val hlIntroHint: (Int) -> String
    val introHeight: String
    val introClub: String
    val introRecord: String
    val introH2h: String
    val cardTitle: (String) -> String
    val cardFinal: String
    val cardPartial: String
    val cardBreakPoints: String
    val cardRallies: String
    val cardShortRallies: String
    val cardLongRallies: String
    val hlNone: String
    val hlPreview: (Int, String) -> String
    val hlHint: String
    val hlCreate: String
    val hlMaking: (Int) -> String
    val hlDone: String
    val hlFailed: String
    val hlOrderHint: String
    val hlUp: String
    val hlDown: String
    val coachTitle: String
    val coachPlayer: String
    val coachAll: String
    val coachPoint: String
    val coachWon: String
    val coachLost: String
    val coachServe: String
    val coachServing: String
    val coachReturning: String
    val coachServeKind: String
    val coachFirst: String
    val coachSecond: String
    val coachEnd: String
    val coachSituation: String
    val coachBreak: String
    val coachSetMatch: String
    val coachApply: String
    val coachClear: String
    val coachCount: (Int) -> String
    val coachSummary: (Int, Int) -> String
    val coachPlay: String
    val coachNone: String
    val replayTitle: String
    val replayHint: String
    val replayLastPoint: String
    val replayPrevPoint: String
    val replaySinceLast: String
    val replayWaiting: String
    val replayFailed: String
    val replayClose: String
    val replayOnBoard: String
    val replayAlsoOnBoard: String
    val replayNoCamera: String
    val cameraReplaySent: String
    val cameraReplayNone: String
    val relayOwnNetwork: (String) -> String
    val relayJoinWaiting: String
    val relayJoinRefused: String
    val relayJoinLost: String
    val relayJoinByHand: (String, String) -> String
    val heartAge: String
    val heartWeight: String
    val heartMale: String
    val heartFemale: String
    val heartProfileHint: String
    val heartStat: String
    val heartAvg: String
    val heartMax: String
    val heartCalories: String
    val heartChart: String
    /** "medio 138 · max 176 bpm" */
    val heartLine: (Int, Int) -> String
    /** "~620 kcal (stima)" */
    val caloriesLine: (Int) -> String
    val heartZones: String
    /** "Z3 Moderata": zone da 0 a 4. */
    val zoneName: (Int) -> String
    val heartZonesHint: String
    val bandFor: (String) -> String
    val noBand: String
    val bandConnected: String
    val bandConnecting: String
    val bandIdle: String
    val bandOff: String
    val battery: String
    val bandCharging: (Int) -> String
    val bandChargeFull: String
    val autoSearch: String
    val autoSearchOff: String
    val identify: String
    val swapBands: String
    val bandsOffAtEnd: String
    val bandsOffAtEndHint: String
    val bandNotReady: String

    // Impostazioni del braccialetto
    val bandSettings: String
    val settingsShort: String
    val bandSettingsNeedLink: String
    val bandFirmwareOld: String
    val bandFirmware: (String) -> String
    val bandName: String
    val brightness: String
    val scoreTime: String
    val scoreTimeHint: String
    val beeperVolume: String
    val mute: String
    val off: String
    val flipDisplay: String
    val flipDisplayHint: String
    val autoOff: String
    val pairTimeout: String
    val lostTimeout: String
    val idleTimeout: String
    val estimateFull: (String) -> String
    val estimateNow: (String, Int) -> String
    val estimateBreakdown: (String, String, String, String) -> String
    val estimateMeasured: String
    val estimateTheory: String
    val copyToOther: String

    // Colpi (braccialetti con firmware 2.4)
    val strokes: String
    /** Nome del colpo BandProtocol.STROKE_* ("Dritto"). */
    val strokeName: (Int) -> String
    /** Sigla del colpo per la schermata partita ("D"). */
    val strokeAbbr: (Int) -> String
    val strokeOther: String
    val strokeRecognition: String
    val strokeRecognitionHint: String
    val strokeOnBand: String
    val strokeOnBandHint: String
    val strokeCalibration: String
    val strokeCalibrationHint: String
    val calibrate: String
    val calibrateStop: String
    val undoExample: String
    val clearExamples: String
    val strokesReady: String
    val strokesNotReady: String
    val strokesFirmwareOld: String
    /** Riepilogo: velocità di rotazione del polso al picco del colpo (°/s). */
    val wristSpeed: String
    val maxShort: String
    /** Riepilogo: colpi per punto (lunghezza degli scambi). */
    val strokesPerPoint: String
    val rallyAverage: String
    val rallyLongest: String
    val rallyShort: String
    val rallyMedium: String
    val rallyLong: String
    // Riepilogo: schede, statistiche e cronologia punto per punto
    val tabSummary: String
    val tabStats: String
    val tabChronology: String
    val periodMatch: String
    /** "Set 1", "Set 2"... */
    val periodSet: (Int) -> String
    val statsHint: String
    val statsHintDetailed: String
    val statServe: String
    val statReturn: String
    val statPoints: String
    val statGames: String
    val statServicePoints: String
    val statServiceGames: String
    val statBreakSaved: String
    val statReturnPoints: String
    val statReturnGames: String
    val statBreakWon: String
    val statTotalPoints: String
    val statStreak: String
    val statLast10: String
    val statMatchPointsSaved: String
    val statTotalGames: String
    val statGamePointsWon: String
    val statSetPointsWon: String
    val statMatchPointsWon: String
    val statLoveGames: String
    val statBestGameRun: String
    val statSetsFromBreakDown: String
    val statTimes: String
    val statSetDurations: String
    val statLongestGame: String
    /** "12' (14 punti)" */
    val longestGameValue: (String, Int) -> String
    val statAces: String
    val statDoubleFaults: String
    val statFirstServeIn: String
    val statFirstServeWon: String
    val statSecondServeWon: String
    val statWinners: String
    val statErrors: String
    val statUnforcedErrors: String
    val statForcedErrors: String
    val detailAskOutcome: String
    val detailAskErrorType: String
    val detailUnforced: String
    val detailForced: String
    val detailWinnerOf: (String) -> String
    val detailErrorOf: (String) -> String
    val trendTitle: String
    val trendHint: String
    val trendPointsAvg: (Int) -> String
    val trendDetailTitle: (Int) -> String
    val detailedStats: String
    val detailedStatsHint: String
    val btnAce: String
    val btnFault: String
    val btnDoubleFault: String
    val btnWinner: String
    val btnError: String
    val btnPoint: String
    val firstServe: String
    val secondServe: String
    /** "servizio di Rossi": sotto il tasto Ace. */
    val serveOf: (String) -> String
    val statStrokesTotal: String
    val statAvgWristSpeed: String
    val serveLost: String
    val markerBreak: String
    val markerSet: String
    val markerMatch: String
    val chronoGame: String
    val chronoBreak: String
    val chronoSet: String
    val chronoMatch: String
    val chronoTiebreak: String
    val powerOff: String
    /** Conferma di "Spegni" dal pannello del braccialetto (nome del braccialetto). */
    val bandPowerOffTitle: String
    val bandPowerOffText: (String) -> String
    val languageSection: String
    val languageHint: String
    val audioSection: String
    val voiceCalls: String
    val voiceFiles: (Int, Int) -> String
    val voiceFilesHint: String
    val generateVoice: String
    val generating: (Int, Int) -> String
    /** "Genera file" non arrivato in fondo: restano i file di prima. */
    val voiceGenerationFailed: String
    val importVoiceZip: String
    val voiceImportFailed: String
    val deleteCustomVoice: String
    val deleteCustomConfirmTitle: String
    val deleteCustomConfirmText: (Int) -> String
    val ttsEngine: String
    val engineDefault: String
    val ttsVoice: String
    val voiceAuto: String
    val voiceName: (String) -> String
    val online: String
    val offline: String
    val voiceNet: String
    val voiceLocal: String
    val voiceStandard: String
    val voiceFilesMode: String
    val voiceFilesModeHint: String
    val customRecordings: (Int, Int) -> String
    /** Intestazione di LEGGIMI.txt nella cartella voce (lingue, formati) e titolo della colonna delle chiavi. */
    val voiceReadme: (String, String) -> String
    val voiceReadmeKey: String
    val testVoice: String
    val stopVoiceTest: String
    val ttsMissing: String
    val installVoice: String
    /** Il motore di sintesi vocale non parte: installare una voce non serve. */
    val ttsEngineError: String
    val openTtsSettings: String
    val formatSection: String
    val formatBestOfThree: String
    val formatBestOfThreeHint: String
    val formatMatchTiebreak: String
    val formatMatchTiebreakHint: String
    val formatBestOfFive: String
    val formatBestOfFiveHint: String
    val formatProSet: String
    val formatProSetHint: String
    val formatMatchTiebreakOnly: String
    val formatMatchTiebreakOnlyHint: String
    val gamesPerSetTitle: String
    val gamesShort: String
    val gamesShortHint: String
    val setTiebreak: String
    val labelShortSets: String
    val labelTiebreak7: String
    val labelNoTiebreak: String
    val gamesN: (Int) -> String
    val setTiebreakHint: (Int) -> String
    val labelSets: (Int) -> String
    val labelProSet: (Int) -> String
    val noAd: String
    val noAdHint: String
    val goldenPoint: String
    val goldenPointHint: String
    val starPoint: String
    val starPointHint: String
    /** No-Ad nella riga del formato (riepilogo, resoconto, immagine). */
    val noAdShort: String get() = "No-Ad"
    val coinToss: String
    val tossCoin: String
    val tossWinner: (String) -> String
    val tossHint: String
    val serving: String
    val courtSides: String
    val umpireView: String
    val swapSides: String
    val firstServerOf: (String) -> String
    val left: String
    val right: String
    val net: String
    val umpireChair: String

    val locationDialogTitle: String
    val locationDialogText: String
    val continueWithout: String
    val addressLookup: String
    val addressLookupHint: String
    val bandsRequiredTitle: String
    val bandsRequiredText: String
    val bandsMissingTitle: String
    /** Giocatori senza braccialetto (uno o due: singolare o plurale). */
    val bandsMissingText: (List<String>) -> String
    val remotesMissingTitle: String
    val remotesMissingText: (List<String>) -> String
    val continueAnyway: String
    val cancel: String

    // Pagina 3
    val startMatch: String
    val startHint: String
    val startHintBands: String
    val startHintRemotes: String
    val startButton: String
    val resumeSaved: String
    val noSavedMatches: String
    val savedMatchesTitle: String
    val delete: String
    /** Conferma prima di eliminare una partita sospesa ("Rossi vs Bianchi"). */
    val deleteSavedTitle: String
    val deleteSavedText: (String) -> String
    val vs: String

    // Partita
    val matchTime: String
    val shotClock: String get() = "Shot Clock"
    val changeoverTime: String get() = "Changeover Time"
    val medicalTime: String get() = "Medical Timeout"
    val toiletTime: String get() = "Toilet Break"
    val warmupTime: String get() = "Warm-up"
    val setBreakTime: String get() = "Set Break Time"
    val tiebreakTime: String get() = "Tie-Break Time"
    val setsHeader: String
    val gamesHeader: String
    val onServe: String
    val undoPoint: String
    val lockScreen: String
    val lockedTitle: String
    val unlockHint: String
    val suspend: String
    val resume: String
    val audioOn: String
    val audioOff: String
    val sunMode: String
    val newMatch: String
    val suspendedOverlay: String
    val endDialogTitle: String
    /** Vincitore, punteggio, doppio (il verbo va al plurale: "Vincono Rossi e Bianchi"). */
    val endDialogText: (String, String, Boolean) -> String
    val matchConcluded: String
    val undoLastPoint: String
    val retireButton: String
    val retireTitle: String
    val retireHint: String
    val retireUndo: String
    val retireCall: (String) -> String
    val retireBy: (String) -> String
    val umpireButton: String
    val penaltyCode: String
    val penaltyTime: String
    val penaltyHint: String
    val penaltyWho: String
    val penaltyOutWarning: String
    val penaltyOutPoint: String
    val penaltyOutGame: String
    val penaltyOutServe: String
    val penaltyUndone: String
    val penaltyList: String
    val penaltyWarnCode: (String) -> String
    val penaltyWarnTime: (String) -> String
    val penaltyPoint: (String) -> String
    val penaltyGame: (String) -> String
    val penaltyServe: (String) -> String
    val penaltyCount: (Int, Int) -> String
    val retireUndone: String
    /** "Annulla punto" corto, per il tasto accanto a Sospendi e Arbitro. */
    val undoShort: String
    /** "Nuova partita" corto, per il tasto in fondo alla partita. */
    val disqualifyButton: String
    val disqualifyTitle: String
    val disqualifyHint: String
    val disqualifyUndo: String
    val disqualifyUndone: String
    val ctDisqualified: String
    val ctDisqualifiedLong: String
    val breakMedical: String
    val breakToilet: String
    val breakWho: String
    val breakUndone: String
    val breakList: String
    val warmupButton: String
    val ctNoShow: String
    val ctNoShowLong: String
    val tmWalkoverUs: String
    val tmWalkoverThem: String
    val tvMedical: String
    val tvToilet: String
    val tvWarmup: String
    val disqualifyCall: (String) -> String
    val disqualifyBy: (String) -> String
    val breakMedicalCall: (String) -> String
    val breakToiletCall: (String) -> String
    val breakCount: (Int, Int) -> String
    val serverFixButton: String
    val serverFixWho: String
    val endsFixButton: String
    val endsFixed: String
    val fixUndone: String
    val serverFixed: (String) -> String
    val scoreSetButton: String
    val scoreSetHint: String
    val scoreSetDone: String
    val scoreSetAdd: String
    val scoreSetGames: String
    val scoreSetPoints: String
    val scoreSetTbPoints: String
    val scoreSetServer: String
    val scoreSetBad: String
    val scoreSetApplied: String
    val receiveOrderButton: String
    val receiveSet: String
    val shotOutAsk: String
    val newBalls: String
    val newBallsHint: String
    val newBallsOff: String
    val newBallsAnim: String
    val newBallsAnimHint: String
    val newBallsCall: String
    val newBallsPreview: String
    val noteButton: String
    val noteHint: String
    val noteAdded: String
    val receiveWho: (String) -> String
    val receiving: (String) -> String
    val tdNewsBooked: String
    val tdNewsCancelled: String
    val tdNewsReadAll: String
    val tdNewsRead: String
    val tdNewsHint: String
    val tdNewsTitle: (Int) -> String
    val tdNotifyOn: String
    val tdNotifyHint: String
    val tdNotifyBlocked: String
    val srvCopyLink: String
    val srvLinkCopied: String
    val srvSendWhatsApp: String
    val srvSendEmail: String
    val srvSendHint: String
    val srvRevoked: String
    val srvChkTitle: String
    val srvChkPaired: String
    val srvChkLocal: String
    val srvChkLocalNo: String
    val srvChkSync: String
    val srvChkSyncNo: String
    val srvChkOpen: String
    val srvChkOpenNo: String
    val srvChkCourts: String
    val srvChkCourtsAll: String
    val srvChkPublic: String
    val srvChkPublicNo: String
    val srvChkRemote: String
    val srvChkRemoteNo: String
    val srvChkAlerts: String
    val srvChkAlertsNo: String
    val srvChkAgain: String
    val srvChkChecking: String
    val srvInviteLocalOnly: String
    val srvPinSet: String
    val srvPinReset: String
    val srvPinResetDone: String
    val pbAddClub: String
    val pbAddCancel: String
    val pbPinTitle: String
    val pbPinHint: String
    val pbPinPhone: String
    val pbPinPin: String
    val pbPinPin2: String
    val pbPinSave: String
    val pbPinSaved: String
    val pbPinChange: String
    val pbPinMismatch: String
    val pbLoginTitle: String
    val pbLoginText: String
    val pbLoginClub: String
    val pbLoginGo: String
    val pbPinActive: (String) -> String
    val pbErrLogin: String
    val pbErrPinReset: String
    val pbErrPhoneTaken: String
    val pbErrPinFormat: String
    val pbErrPhone: String
    val pbPinRequiredTitle: String
    val pbPinRequiredText: String
    val pbPinSaveTip: String
    val pbSeekAlertNew: String
    val pbNewsHint: String
    val pbSeekAlerts: String
    val pbSeekAlertsHint: String
    val pbNewsTitle: (Int) -> String
    val pbOffline: String
    val pbOfflineShort: String
    val pbRetry: String
    val pbHaveInvite: String
    val pbHaveInviteHint: String
    val pbCachedMine: String
    val pbSomeOffline: (String) -> String
    val pbChat: String
    val pbChatSend: String
    val pbChatYou: String
    val pbChatNone: String
    val pbChatPlaceholder: String
    val pbBoardTitle: String
    val pbBoardRead: String
    val pbBoardHint: String
    val pbChatNew: String
    val pbErrChat: String
    val pbErrChatMany: String
    val srvBoard: String
    val srvBoardHint: String
    val srvChats: String
    val srvChatsHint: String
    val srvChatDelete: String
    val srvChatsNone: String
    val pbBoardUnread: (Int) -> String
    val pbTabChat: String
    val pbClubChat: String
    val pbClubChatHint: String
    val pbClubChatAlerts: String
    val pbClubChatAlertsHint: String
    val pbDmOpen: String
    val pbDmOpenHint: String
    val pbDmHint: String
    val pbDmWrite: String
    val pbDmNobody: String
    val pbDmNone: String
    val pbDmNew: String
    val pbBlock: String
    val pbUnblock: (String) -> String
    val pbBlockedList: String
    val pbBlockAsk: (String) -> String
    val pbReport: String
    val pbReported: String
    val pbErrUserBlocked: String
    val pbErrDmClosed: String
    val pbClubUnread: (Int) -> String
    val pbDmFrom: (String) -> String
    val pbClubEntryHint: String
    val pbYesterday: String
    val pbMsgEdit: String
    val pbMsgDelete: String
    val pbMsgEdited: String
    val pbMsgEditing: String
    val pbMsgDeleteAsk: String
    val pbErrEditLate: String
    val pbMsgDeletedMine: String
    val pbMsgDeletedBy: (String) -> String
    val serveOrderTitle: (Int) -> String
    val whoServesFirst: (String) -> String
    val confirm: String
    val exit: String
    val exitConfirmText: String
    val exitConfirmBands: String

    // Messaggi del riquadro arancione
    val msgChangeEnds: String
    val msgTiebreak: String
    val msgMatchTiebreak: String
    val msgSetWon: (String) -> String
    val msgSetPoint: String
    val msgMatchPoint: String
    val msgBreakPoint: String
    val msgDecidingPoint: String
    val msgPointUndone: String
    val msgSecondServe: String
    val msgFaultUndone: String
    val msgSuspended: String
    val msgResumed: String
    val msgBandConnected: (String) -> String
    val msgBandLost: (String) -> String
    val msgRemoteConnected: (String) -> String
    val msgRemoteLost: (String) -> String
    val msgBandOff: (String, Int?) -> String
    val msgBandBatteryLow: (String, Int) -> String
    val bandBatteryLow: String
    val autonomy: (String) -> String
    val bandsBattery: String

    // Notifica mentre la partita è in corso
    val notifChannel: String
    val notifText: (bands: Boolean, tv: Boolean) -> String
    /** Nessuna partita in corso (riepilogo, nuova partita) ma tabellone TV acceso. */
    val notifTvOnly: String

    // Braccialetti (solo ASCII, poche lettere)
    val bandPaired: String
    val bandPlay: String
    val bandChangeEnds: String
    val bandTiebreak: String
    val bandSet: String
    val bandSuspended: String
    val bandGameSetMatch: String
    val bandMatchOver: String
    val bandAppClosed: String
    val bandOffFromApp: String

    // Riepilogo
    val summaryTitle: String
    val winner: String
    val duration: String
    val startTime: String
    val endTime: String
    val date: String
    val club: String
    val court: String
    val place: String
    val placeUnavailable: String
    val openMap: String
    val format: String
    val pointsWon: String
    val gamesWon: String
    val result: String
    val saveHistory: String
    val historyTitle: String
    val historySubtitle: String
    val historyImport: String
    val historyMatches: String
    val historyPlayers: String
    val historyEmpty: String
    val historyPlayersEmpty: String
    /** "Vinte 3 · perse 1" */
    val historyRecord: (Int, Int) -> String
    val historyHeadToHead: String
    val historyDeleteTitle: String
    val historyDeleteText: String
    /** Partite importate: nello storico e tra le sospese. */
    val historyImported: (Int, Int) -> String
    val historyImportFailed: String
    // Trasferimento tra telefoni con QR (Storico › Trasferisci)
    val transferTitle: String
    val transferHint: String
    val transferSend: String
    val transferReceive: String
    val transferShowQr: String
    val transferSent: String
    val transferClose: String
    val transferScanPrompt: String
    val transferNoNetwork: String
    val transferBadCode: String
    val transferFailed: String
    val transferEmpty: String
    // Foto dei giocatori
    val photoHint: String
    val photoChange: String
    val photoRemove: String
    val photoNeedsName: String
    val photoError: String
    val matchPhotosTitle: String
    val matchPhotosHint: String
    val addPhotos: String
    val takePhoto: String
    val matchPhotosFull: String
    val matchNotesTitle: String
    /** Rating TSM (Elo dalle partite dello storico) e classifica. */
    val ratingTitle: String
    val ratingHint: String
    val ratingProvisional: (Int) -> String
    val ratingCalc: (Int) -> String
    val ratingMatches: (Int, Int) -> String
    val ratingLast: (String) -> String
    val ratingRanking: String
    val ratingNone: String
    val ratingFriendly: String
    val ratingFriendlyHint: String
    val ratingInMatch: String
    val ratingNotCounted: String
    val ratingShowAll: String
    val ratingShowLess: String
    /** Rivincita: invito da condividere, calendario e stessa partita in Nuova partita. */
    val rematchTitle: String
    val rematchHint: String
    val rematchAsk: String
    val rematchVersus: String
    val rematchLast: (String, String) -> String
    val rematchWhen: String
    val rematchPlace: String
    val rematchNote: String
    val rematchNoteHint: String
    val rematchSend: String
    val rematchCalendar: String
    val rematchPrepare: String
    val rematchEvent: (String) -> String
    val rematchNoCalendar: String
    val rematchPreview: String
    /** Allenamento al servizio: telefono a fianco di chi serve, braccialetto per dentro e fuori. */
    val serveStart: String
    val serveNoBand: String
    val serveBandOk: (String) -> String
    val serveSideDeuce: String
    val serveSideAd: String
    val serveFirst: String
    val serveSecond: String
    val serveTargetT: String
    val serveTargetBody: String
    val serveTargetWide: String
    val serveTargetNone: String
    val serveIn: String
    val serveOut: String
    val serveUndo: String
    val serveSayIn: (Int, Int) -> String
    val serveSayOut: (Int, Int) -> String
    val serveSayUndo: String
    val serveWaiting: String
    val serveDetected: String
    val serveEnd: String
    val serveSummary: String
    val serveCountLine: (Int, Int) -> String
    val serveBySide: String
    val serveByKind: String
    val serveByTarget: String
    val serveWrist: (Int, Int) -> String
    val servePlayAll: String
    val servePlayIn: String
    val servePlayOut: String
    val serveSessions: String
    val serveDelete: String
    val serveDeleteAsk: String
    val servePlaceTitle: String
    val servePlaceText: String
    val servePlaceShow: String
    val serveNoClips: String
    val servePlaceServer: String
    val servePlacePhone: String
    val servePlaceAlt: String
    /** Analisi del movimento del servizio (posizione del corpo dalle clip). */
    val poseTitle: String
    val poseHint: String
    val poseAnalyzeAll: String
    val poseAnalyzing: (Int, Int) -> String
    val poseNoBody: String
    val poseUnreliable: String
    val poseTrophy: String
    val poseKnee: String
    val poseContact: String
    val poseKneeMetric: String
    val poseElbowMetric: String
    val poseHeightMetric: String
    val poseTossMetric: String
    val poseTiltMetric: String
    val poseTimingMetric: String
    val poseHeightValue: (String) -> String
    val poseInVsOut: String
    val poseServe: (Int) -> String
    val poseNoClip: String
    val poseDone: String
    /** Modello MoveNet scaricato a richiesta. */
    val poseModelTitle: String
    val poseModelHint: String
    val poseModelDownload: String
    val poseModelDownloading: (Int) -> String
    val poseModelFailed: String
    val poseModelBad: String
    val poseModelDelete: String
    val poseUnsupported: String
    val poseWatch: String
    val poseManyPeople: (Int) -> String
    val poseZoomHint: String
    val poseRedo: String
    /** Allenamento di dritto, rovescio e volée (oltre al servizio). */
    val strokeTrainingTitle: String
    /** Cartella in Documenti/Tennis Score Manager con le quattro cartelle dei colpi. */
    val moreHelp: String
    val moreHelpHint: String
    val helpSearch: String
    val helpNoResults: String
    val helpNext: String
    val helpRead: String
    val trainRecOn: String
    val trainRecStarting: String
    val trainRecOldFw: String
    val trainPause: String
    val trainResume: String
    val trainPaused: String
    val trainAutoPaused: String
    /** Indicatore dell'allenamento: clip salvate e spazio. */
    val trainMemory: (Int, String) -> String
    val trainSayPaused: String
    val trainSayAutoPaused: String
    val trainSayResumed: String
    /** Sul braccialetto (maiuscolo, testo semplice). */
    val trainBandPaused: String
    val trainBandResume: String
    val trainBandGo: String
    val trainWho: String
    val trainNoStudent: String
    val trainChange: String
    val studentsTitle: String
    val studentsHint: String
    val studentNew: String
    val studentEdit: String
    val studentName: String
    val studentHand: String
    val handRight: String
    val handLeft: String
    val studentManage: String
    val studentNone: String
    val studentStrokes: String
    val studentStrokesNone: String
    val studentMovement: String
    val studentMovementNone: String
    val studentMatches: String
    val studentMatchesNone: String
    val studentWon: String
    val studentLost: String
    val studentNotes: String
    val studentNotesHint: String
    val studentTrainNow: String
    val studentDelete: String
    val studentPhotoHint: String
    val studentSessions: (Int) -> String
    val studentLast: (String) -> String
    val studentShots: (Int) -> String
    val studentWonLost: (Int, Int) -> String
    val studentDeleteAsk: (String) -> String
    val studentRacket: String
    val studentRacketPick: String
    val studentPurge: String
    val studentPurgeConfirm: String
    val studentPurgeAsk: (String, Int) -> String
    val playerMatchesHint: (Int, String) -> String
    val studentPickExisting: String
    val studentFromExisting: String
    val playersTitle: String
    val playersHint: String
    val playersSearch: String
    val playersNone: String
    val playerTwin: String
    val playerStudentToggle: String
    val playerStudentToggleHint: String
    val playerMerge: String
    val playerMergeHint: String
    val playerSplit: String
    val questionTitle: String
    val questionNo: String
    val playerMergeAsk: (String, String) -> String
    val playerSplitHint: (String) -> String
    val playerSplitDo: (Int) -> String
    val questionText: (String) -> String
    val questionYes: (String) -> String
    val playerNewTitle: String
    val playerFirstName: String
    val playerLastName: String
    val playerNickname: String
    val playerNameRule: String
    val playerIncomplete: String
    val playerComplete: String
    val playerTwinWarning: (String) -> String
    val meWho: String
    val meNew: String
    val meIsYou: String
    val meThisIsMe: String
    val dataTitle: String
    val dataHint: String
    val dataBackup: String
    val dataBackupHint: String
    val dataVideosHint: String
    val dataBackupDo: String
    val dataBackupDone: String
    val dataBackupFailed: String
    val dataBusy: String
    val dataRestore: String
    val dataRestoreHint: String
    val dataRestoreDo: String
    val dataRestoreDone: String
    val dataNotBackup: String
    val dataWipe: String
    val dataWipeHint: String
    val dataWipeVideos: String
    val dataWipeVideosHint: String
    val dataWipeAsk: String
    val dataWipeAsk2: String
    val dataWipeConfirm: String
    val dataWipeDone: String
    val dataVideos: (Int) -> String
    val dataRestoreAsk: (String, String, Boolean) -> String
    val tabTournaments: String
    val roleCoach: String
    /** Il pulsante in alto nella prima schermata che cambia ruolo (Tu, Allenatore, Circolo). */
    val roleSwitch: String
    val roleClub: String
    val roleYouHint: String
    val roleCoachHint: String
    val roleClubHint: String
    val rolesTitle: String
    val rolesHint: String
    val clubNoName: String
    val clubNoCourts: String
    val clubCourtsLabel: String
    val clubCourtsHint: String
    val backupDueTitle: String
    val backupReminder: String
    val backupReminderHint: String
    val onbRolesTitle: String
    val onbTodayHint: String
    val onbTaskClub: String
    val onbTaskCoach: String
    val onbTaskPlay: String
    val onbToday: String
    val onbClubTitle: String
    val onbPrivacyTitle: String
    val onbPrivacyText: String
    val backupDueHint: (String?) -> String
    val drillsTitle: String
    val drillsHint: String

    // TSM Arena
    val arenaTitle: String get() = "TSM Arena"
    val arenaHint: String
    val arenaNow: String
    val arenaPause: String
    val arenaResume: String
    val arenaRestart: String
    val arenaRestartAsk: String
    val arenaVolume: String
    val arenaNowHint: String
    val arenaPlayers: String
    val arenaVsCpu: String
    val arenaTwoPlayers: String
    val arenaYou: String
    val arenaBandReady: String
    val arenaBandMissing: String
    val arenaBandOld: String
    val arenaTv: String
    val arenaTvHint: String
    val arenaScreens: (Int) -> String
    val arenaHowTo: String
    val arenaMatch: String
    val arenaLevel: String
    val arenaEasy: String
    val arenaNormal: String
    val arenaHard: String
    val arenaGames: String
    val arenaStrict: String
    val arenaStrictHint: String
    val arenaVoice: String
    val arenaTvLag: String
    val arenaLagLow: String
    val arenaLagMedium: String
    val arenaLagHigh: String
    val arenaTvLagHint: String
    val arenaPreview: String
    val arenaGraphics: String
    val arenaGfx2d: String
    val arenaGfxLow: String
    val arenaGfxReal: String
    val arenaGfxHint: String
    val arenaWrist: String
    val arenaSpin: String
    val arenaSpinHint: String
    val arenaWristAim: String
    val arenaWristAimHint: String
    val arenaAimCalibrate: String
    val arenaAimForget: String
    val arenaAimNone: String
    val arenaAimWeak: String
    val arenaWristOld: String
    val arenaAimPartial: String
    val arenaMoveCamera: String
    val arenaMoveFront: String
    val arenaMoveBack: String
    val arenaMoveFrontHint: String
    val arenaMoveBackHint: String
    val arenaModeMatch: String
    val arenaModeDrill: String
    val arenaDrillHint: String
    val arenaDrillKind: String
    val arenaDrillBalls: String
    val arenaDrillPace: String
    val arenaDrillTarget: String
    val arenaDrillTargetHint: String
    val arenaDrillKinds: List<String>
    val arenaDrillPaces: List<String>
    val arenaDrillTargets: List<String>
    val arenaMove: String
    val arenaMoveAuto: String
    val arenaMoveAided: String
    val arenaMoveOwn: String
    val arenaMoveHint: String
    val arenaMoveTwo: String
    val arenaMoveSetup: String
    val arenaMoveModel: String
    val arenaMoveDownload: String
    val arenaMoveDlFail: String
    val arenaMoveNoCamera: String
    val arenaMoveAllow: String
    val arenaMoveNotSeen: String
    val arenaMoveSlow: String
    val arenaMoveFlip: String
    val arenaMoveFlipHint: String
    val arenaMoveUnsupported: String
    val arenaMoveStart: String
    val arenaMoveSeen: (Int) -> String
    val arenaMoveDownloading: (Int) -> String
    val arenaCalTitle: String
    val arenaCalIntro: String
    val arenaCalStart: String
    val arenaCalSkip: String
    val arenaCalUndo: String
    val arenaCalCancel: String
    val arenaCalShotHint: String
    val arenaCalDoneTitle: String
    val arenaCalRedo: String
    val arenaCalPlay: String
    val arenaCalNeeded: String
    val arenaCalNeededHint: String
    val arenaCalTips: List<String>
    val arenaCalQuality: List<String>
    val arenaCalStrokes: List<String>
    val arenaCalStepOf: (Int, Int) -> String
    val arenaAimStep: (Int) -> String
    val arenaAimDone: (Boolean, Boolean) -> String
    val arenaAimShots: (Int, Int) -> String
    val drillNew: String
    val drillsNone: String
    val drillName: String
    val drillAddStep: String
    val drillDelete: String
    val drillThen: String
    val drillChoose: String
    val drillFree: String
    val drillSayDone: String
    val drillBandNext: String
    val drillFinished: String
    val drillStep: (Int) -> String
    val drillShots: (Int) -> String
    val drillDeleteAsk: (String) -> String
    val drillSayNext: (String) -> String
    val drillStepOf: (Int, Int) -> String
    val drillTemplateName: (Int) -> String
    val drillSession: (String) -> String
    val reportTitle: String
    val reportHint: String
    val report30: String
    val reportAll: String
    val reportEmpty: String
    val reportExamples: String
    val reportShotIn: String
    val reportShotOut: String
    val reportPdf: String
    val reportImage: String
    val reportFailed: String
    val reportPeriod: (String, String) -> String
    val reportCoach: (String) -> String
    val compareWith: String
    val comparePick: String
    val compareNone: String
    val compareOverlay: String
    val compareThisSession: String
    val membersTitle: String
    val membersHint: String
    val membersNone: String
    val membersNew: String
    val membersAll: String
    val membersTodo: String
    val membersPickTitle: String
    val membersPickHint: String
    val membersNewPlayer: String
    val memberSection: String
    val memberEnroll: String
    val memberEdit: String
    val memberRemove: String
    val memberPhone: String
    val memberEmail: String
    val memberBirth: String
    val memberSince: String
    val memberNumber: String
    val memberFitpNumber: String
    val memberFitpYear: String
    val memberFitpAgonist: String
    val memberFitpNonAgonist: String
    val memberFitpOther: String
    val memberRanking: String
    val memberRankingLabel: String
    val memberMedical: String
    val memberMedicalAgonistic: String
    val memberMedicalNon: String
    val memberMedicalUntil: String
    val memberMedicalNote: String
    val memberPrivacy: String
    val memberPhotos: String
    val memberGuardian: String
    val memberGuardianPhone: String
    val memberMinor: String
    val memberNotSet: String
    val memberOk: String
    val memberYes: String
    val issueNoPrivacy: String
    val issueNoMedical: String
    val issueMedicalExpired: String
    val issueNoGuardian: String
    val issueNoContact: String
    val membersCount: (Int, Int) -> String
    val memberRemoveAsk: (String) -> String
    val issueNoFitp: (Int) -> String
    val issueMedicalSoon: (String) -> String
    val memberMedicalShort: (String) -> String
    val paymentsTitle: String
    val paymentsHint: String
    val paymentsExport: String
    val paymentsExportHint: String
    val paymentsCsvName: String
    val paymentsCsvHeader: String
    val feesTitle: String
    val feesNone: String
    val feeNew: String
    val feeName: String
    val feeAmount: String
    val feeDue: String
    val feeKindMembership: String
    val feeKindFitp: String
    val feeKindCourse: String
    val feeKindTournament: String
    val feeKindOther: String
    val feeDelete: String
    val feeChargeAll: String
    val feeChargeAllDone: String
    val dueTitle: String
    val dueNone: String
    val chargeNew: String
    val chargeFree: String
    val chargeLabel: String
    val chargePaid: String
    val chargeUnpaid: String
    val chargeCancelled: String
    val chargeCancel: String
    val chargeDelete: String
    val chargeDeleteAsk: String
    val chargeCancelAsk: String
    val payRecord: String
    val payAmount: String
    val payDate: String
    val payCash: String
    val payTransfer: String
    val payPos: String
    val paySatispay: String
    val payOther: String
    val payRef: String
    val payReceipt: String
    val payReceiptNow: String
    val payDelete: String
    val payDeleteAsk: String
    val receiptTitle: String
    val receiptNotFiscal: String
    val receiptReceivedFrom: String
    val receiptFor: String
    val receiptAmount: String
    val receiptMethod: String
    val receiptSignature: String
    val moneyInvalid: String
    val paymentsIncome: (Int, String) -> String
    val paymentsOpen: (String, Int) -> String
    val feeDueShort: (String) -> String
    val feeChargedLine: (Int, Int) -> String
    val feeDeleteAsk: (String) -> String
    val feeChargeAllAsk: (String, Int) -> String
    val chargePartial: (String) -> String
    val chargeLate: (String) -> String
    val payReceiptNo: (String) -> String
    val issueFeeDue: (String) -> String
    val ctTitle: String
    val ctHint: String
    val ctNew: String
    val ctNone: String
    val ctOpen: String
    val ctRunning: String
    val ctDone: String
    val ctSocial: String
    val ctDoubles: String
    val ctSingles: String
    val ctFormatGroups: String
    val ctFormatKnockout: String
    val ctDraw: String
    val ctMakeKnockout: String
    val ctTabEntries: String
    val ctTabDraw: String
    val ctTabMatches: String
    val ctUndoDraw: String
    val ctDrawTooFew: String
    val ctPaidOnlyShort: String
    val ctAddEntry: String
    val ctNoEntries: String
    val ctInOrder: String
    val ctBye: String
    val ctWalkover: String
    val ctRetired: String
    val ctNotDrawn: String
    val ctColWon: String
    val ctColSets: String
    val ctColGames: String
    val ctGroupsFirst: String
    val ctToPlay: String
    val ctPlayed: String
    val ctWinner: String
    val ctScore: String
    val ctWalkoverLong: String
    val ctRetiredLong: String
    val ctWhere: String
    val ctCourt: String
    val ctTime: String
    val ctClearResult: String
    val ctEditDraw: String
    val ctEditDone: String
    val ctEditHint: String
    val ctEditGroupsHint: String
    val ctEditPicked: String
    val ctEditSubs: String
    val ctEditNo: String
    val ctEditFitp: String
    val ctEdited: (Int) -> String
    val ctSeedHint: String
    val ctSeedAuto: String
    val ctRemoveEntry: String
    val ctName: String
    val ctFitpHint: String
    val ctSocialHint: String
    val ctCategory: String
    val ctGroupsCount: String
    val ctQualify: String
    val ctStart: String
    val ctEnd: String
    val ctFee: String
    val ctPaidOnly: String
    val ctPaidOnlyHint: String
    val ctLimit: String
    val ctFitpCode: String
    val ctReferee: String
    val ctDelete: String
    val ctFinal: String
    val ctSemi: String
    val ctQuarter: String
    val ctLast16: String
    val ctLast32: String
    val ctNotMember: String
    val ctNoMedical: String
    val ctMedicalNotAgonistic: String
    val ctNoFitpCard: String
    val ctNotAgonistCard: String
    val ctRankTooHigh: String
    val ctUnpaid: String
    val ctEntriesCount: (Int) -> String
    val ctChampion: (String) -> String
    val ctLimitShort: (String) -> String
    val ctDrawAsk: (Int) -> String
    val ctDrawExcluded: (Int) -> String
    val ctDates: (String, String) -> String
    val ctFeeLine: (String) -> String
    val ctFitpCodeLine: (String) -> String
    val ctRefereeLine: (String) -> String
    val ctGroup: (String) -> String
    val ctSeedN: (Int) -> String
    val ctPickPartner: (String) -> String
    val ctDeleteAsk: (String) -> String
    val ctFeeName: (String) -> String
    val ctRoundN: (Int) -> String
    val ntWhenTbd: String
    val ntDues: String
    val ntMemberTodo: String
    val ntMemberHow: String
    val ntKindEntries: String
    val ntKindNext: String
    val ntKindOrder: String
    val ntKindDraw: String
    val ntKindFree: String
    val ntDuesButton: String
    val ntMembersButton: String
    val ntMembersTodo: String
    val ntMembersAll: String
    val ntAll: String
    val ntShare: String
    val ntNoContact: String
    val ntNoApp: String
    val ntNobody: String
    val ntText: String
    val ntHint: String
    val ntPickDay: String
    val ntChoose: String
    val ntButton: String
    val ntSent: String
    val ntHello: (String) -> String
    val ntHelloParent: (String) -> String
    val ntEntered: (String) -> String
    val ntFeePaid: (String) -> String
    val ntFeeDue: (String) -> String
    val ntMatch: (String, String) -> String
    val ntTotal: (String) -> String
    val ntOrderTitle: (String, String) -> String
    val ntOrderAll: (String) -> String
    val ntDrawText: (String) -> String
    val ntEntriesList: (String) -> String
    val ntEmailAll: (Int) -> String
    val ntSmsAll: (Int) -> String
    val ntOneByOne: (Int, Int) -> String
    val planTitle: String
    val planHint: String
    val planSettings: String
    val planDay: String
    val planToday: String
    val bkNew: String
    val bkDuration: String
    val bkConflict: String
    val bkAddPlayer: String
    val bkGuests: String
    val bkNote: String
    val bkPrice: String
    val bkLights: String
    val bkRepeatNo: String
    val bkNotify: String
    val bkDelete: String
    val bkDeleteAsk: String
    val bkDeleteOne: String
    val bkDeleteSeries: String
    val planOpen: String
    val planClose: String
    val planSlot: String
    val planPrice: String
    val planPriceLights: String
    val planLightsFrom: String
    val planTournamentMinutes: String
    val bkPlay: String
    val bkLesson: String
    val bkClosed: String
    val bkOther: String
    val bkTitle: String
    val planBusy: (Int) -> String
    val bkSkipped: (String) -> String
    val bkMinutes: (Int) -> String
    val bkCharge: (Int) -> String
    val bkRepeatWeeks: (Int) -> String
    val bkNotice: (String) -> String
    val blkTitle: String
    val blkHint: String
    val blkNew: String
    val blkNone: String
    val blkLabel: String
    val blkCourse: String
    val blkTournament: String
    val blkMaintenance: String
    val blkAllCourts: String
    val blkFrom: String
    val blkTo: String
    val blkDays: String
    val blkAllDay: String
    val blkStart: String
    val blkEnd: String
    val blkDelete: String
    val blkEveryDay: String
    val crtCovered: String
    val crtOpen: String
    val crtHeating: String
    val crtNoLightsWarn: String
    val crtTitle: String
    val crtClay: String
    val crtGrass: String
    val crtHard: String
    val crtLightsShort: String
    val crtHeatedShort: String
    val crtLights: String
    val crtPricesHint: String
    val crtHeatingSupplement: String
    val bkPayWhere: String
    val bkPayCourt: String
    val blkBlocked: (String) -> String
    val blkCell: (String) -> String
    val blkFromTournament: (String) -> String
    val crtHeatingPrice: (String) -> String
    val ntPayCourt: (String) -> String
    val ntPayHow: String
    val bkPayOnline: String
    val payOptionsNone: String
    val ptTitle: String
    val ptHint: String
    val ptNew: String
    val ptName: String
    val ptDetails: String
    val ptOnline: String
    val ptOnlineHint: String
    val ptOnlineShort: String
    val ptAtClub: String
    val ptDelete: String
    val crtNew: String
    val crtName: String
    val crtDelete: String
    val crtExists: String
    val crtPhotos: String
    val crtPhotosAfter: String
    val crtPhotoAdd: String
    val crtPhotoRemove: String
    val blkShort: String
    val clubNameHint: String
    val clubCourtsElsewhere: String
    val ntPayOnline: (String) -> String
    val bkPaidWith: (String) -> String
    val crtDeleteAsk: (String, Int) -> String
    val crtPhotosCount: (Int) -> String
    val tvGroupsTitle: String
    val ctTvShow: String
    val ctTvHide: String
    val ctTvOff: String
    val tvNoMatches: String
    val scTitle: String
    val scHint: String
    val scNew: String
    val scNone: String
    val scSoon: String
    val scNotify: String
    val scTabStudents: String
    val scTabLessons: String
    val scTabFees: String
    val scAddStudent: String
    val scRemoveStudent: String
    val scNoLessons: String
    val scCancelled: String
    val scToMark: String
    val scPast: String
    val scUpcoming: String
    val scNoFee: String
    val scMonthly: String
    val scSeasonFee: String
    val scChargeStudents: String
    val scCancelLesson: String
    val scWhoWasThere: String
    val scNotifyCancelled: String
    val scName: String
    val scLevel: String
    val scCoach: String
    val scCoachPick: String
    val scSchedule: String
    val scAddSlot: String
    val scScheduleHint: String
    val scNoMax: String
    val scFee: String
    val scDelete: String
    val scSeason: String
    val scCancelledTitle: String
    val scStudentsCount: (Int, Int) -> String
    val scNext: (String) -> String
    val scCoachLine: (String) -> String
    val scAttendance: (Int, Int) -> String
    val scPresent: (Int, Int) -> String
    val scShowAll: (Int) -> String
    val scCharged: (Int) -> String
    val scMax: (Int) -> String
    val scDeleteAsk: (String) -> String
    val scCancelledNotice: (String) -> String
    val tmTitle: String
    val tmHint: String
    val tmNew: String
    val tmNone: String
    val tmNewFixture: String
    val tmTabRoster: String
    val tmTabFixtures: String
    val tmAddPlayer: String
    val tmRosterEmpty: String
    val tmCaptain: String
    val tmNoFixtures: String
    val tmAvailability: String
    val tmYes: String
    val tmMaybe: String
    val tmNo: String
    val tmAskAll: String
    val tmCallUp: String
    val tmRubbers: String
    val tmSendResult: String
    val tmTheirs: String
    val tmTheirs2: String
    val tmScoreOurs: String
    val tmWeWon: String
    val tmTheyWon: String
    val tmOpponent: String
    val tmHome: String
    val tmAway: String
    val tmPlace: String
    val tmMeeting: String
    val tmHoldCourts: String
    val tmDeleteFixture: String
    val tmDeleteFixtureAsk: String
    val tmName: String
    val tmChampionship: String
    val tmSeason: String
    val tmFitp: String
    val tmFitpHint: String
    val tmSingles: String
    val tmDoubles: String
    val tmPickCaptain: String
    val tmDelete: String
    val tmOngoing: String
    val tmWon: String
    val tmLost: String
    val tmDraw: String
    val tmReplyYesNo: String
    val tmAvailabilityTitle: String
    val tmCallUpTitle: String
    val tmResultTitle: String
    val tmRecord: (Int, Int) -> String
    val tmDrawn: (Int) -> String
    val tmPlayers: (Int) -> String
    val tmMeetingLine: (String) -> String
    val tmCourtsHeld: (String) -> String
    val tmAskMissing: (Int) -> String
    val tmSendCallUp: (Int) -> String
    val tmOurs: (Int) -> String
    val tmHours: (Int) -> String
    val tmCaptainLine: (String) -> String
    val tmDeleteAsk: (String) -> String
    val tmAskAvailability: (String) -> String
    val tmCalledUp: (String) -> String
    val tmSingleN: (Int) -> String
    val tmDoubleN: (Int) -> String
    val transferPickTitle: String
    val transferPickHint: String
    val transferPickAll: String
    val transferPickNone: String
    val transferPickWeek: String
    val transferPickPlayer: String
    val transferSuspended: String
    val transferSendN: (Int) -> String
    val susNone: String
    val historySuspended: (Int) -> String
    val historySuspendedTab: String
    val susDeleteN: (Int) -> String
    val susDeleteAsk: (Int) -> String
    val setupPickPlayer: String
    val setupChange: String
    val setupNotInDb: (String) -> String
    val playerHeight: String
    val playerWeight: String
    val playerBodyHint: String
    val playerClub: String
    val playerBackhand: String
    val backhandOne: String
    val backhandTwo: String
    val playerAge: (Int) -> String
    // Segreteria da PC.
    val deskTitle: String
    val deskHint: String
    val deskIntro: String
    val deskStart: String
    val deskShare: String
    val deskScan: String
    val deskScanHint: String
    val deskScanBad: String
    val deskStop: String
    val deskFailed: String
    val deskAddress: String
    val deskWarning: String
    val deskCode: String
    val deskCodeHint: String
    val deskNoNetwork: String
    val deskFingerprint: String
    val deskDisconnect: String
    val deskAskTitle: String
    val deskAllow: String
    val deskDeny: String
    val deskNotif: String
    val deskConnected: (String) -> String
    val deskAsk: (String) -> String
    // Server del circolo (facoltativo).
    val srvTitle: String
    val srvButtonHint: String
    val srvIntro: String
    val srvAddress: String
    val srvAddressHint: String
    val srvSetupCode: String
    val srvSetupHint: String
    val srvPair: String
    val srvConnected: (String) -> String
    val srvLastSync: (String) -> String
    val srvNeverSynced: String
    val srvSyncNow: String
    val srvSynced: String
    val srvUnpair: String
    val srvUnpairAsk: String
    val srvOpen: String
    val srvOpenHint: String
    val srvDaysAhead: String
    val srvMaxFuture: String
    val srvMaxMinutes: String
    val srvCancelHours: String
    val srvNotice: String
    val srvCourts: String
    val srvPayInfo: String
    val srvPayLinkHint: String
    val srvPlayers: (Int) -> String
    val srvInviteHow: String
    val srvInvite: String
    val srvInviteHint: String
    val srvInviteCode: (String) -> String
    val srvInviteUntil: (String) -> String
    val srvShare: String
    val srvShareText: (String, String) -> String
    val srvLinked: (String) -> String
    val srvRevoke: String
    val srvOnlineTag: String
    val srvErrNet: String
    val srvErrCode: String
    val srvErrAuth: String
    val srvErrNotTsm: String
    val srvErrOther: (String) -> String
    val srvTunnelTitle: String
    val srvTunnelHint: String
    val srvTunnelOn: String
    val srvTunnelOff: String
    val srvTunnelOpen: String
    val srvTunnelWorking: String
    val srvTunnelLogin: String
    val srvTunnelEnable: String
    val srvTunnelKey: String
    val srvTunnelFail: String
    val srvTunnelUpdate: String
    val srvTunnelReady: (String) -> String
    val srvPublicUrl: String
    val srvPublicUrlHint: String
    val srvErrPairLocal: String
    // Prenota un campo (il giocatore).
    val pbTitle: String
    val pbEntryJoined: (String) -> String
    val pbJoinIntro: String
    val pbScan: String
    val pbScanPrompt: String
    val pbInvite: String
    val pbServer: String
    val pbJoin: String
    val pbMine: String
    val pbNone: String
    val pbCancel: String
    val pbCancelAsk: String
    val pbCancelled: String
    val pbCallOffice: String
    val pbDay: String
    val pbToday: String
    val pbFree: String
    val pbBusy: String
    val pbMineCell: String
    val pbBlocked: String
    val pbConfirm: String
    val pbDuration: String
    val pbHeating: String
    val pbLights: String
    val pbPrice: String
    val pbFreePrice: String
    val pbPay: (String) -> String
    val pbPayNow: String
    val pbClosed: String
    val pbRules: (Int, Int) -> String
    val pbCancelRule: (Int) -> String
    val pbLeave: String
    val pbLeaveAsk: String
    val pbErrNet: String
    val pbErrInvite: String
    val pbErrUrl: String
    val pbErrTries: String
    val pbErrAuth: String
    val pbErrClosed: String
    val pbErrCourt: String
    val pbErrPast: String
    val pbErrSoon: String
    val pbErrFar: String
    val pbErrSlot: String
    val pbErrLong: String
    val pbErrBlocked: String
    val pbErrTaken: String
    val pbErrMany: String
    val pbErrLate: String
    val pbErrSynced: String
    val srvAlerts: String
    val srvAlertsHint: String
    val srvAlertsOff: String
    val srvAlertChannel: String
    val srvAlertNew: (String) -> String
    val srvAlertGone: (String) -> String
    val srvAlertMany: (Int) -> String
    val srvRemind: String
    val pbReminders: String
    val pbRemindersHint: (Int) -> String
    val pbAlertChannel: String
    val pbAlertReminder: String
    val pbAlertRemoved: String
    val pbWaiting: String
    val pbWaitText: String
    val pbWaitAny: String
    val pbWaitAsk: String
    val pbWaitAdded: String
    val pbWaitList: String
    val pbWaitFreed: String
    val pbWaitAnyCourt: String
    val pbWaitRemove: String
    val pbBookNow: String
    val pbErrFreeNow: String
    val pbErrManyWaits: String
    val pbAlertFreed: String
    // Statistiche dei campi.
    val stTitle: String
    val stLast4w: String
    val stOccupancy: String
    val stRevenue: String
    val stBookings: String
    val stOnline: (Int) -> String
    val stTournaments: (String) -> String
    val stByCourt: String
    val stHoursOf: (String, String) -> String
    val stBlocked: (String) -> String
    val stCount: (Int) -> String
    val stHeat: String
    val stHeatHint: String
    val stTop: String
    val stNone: String
    val stRevenueHint: String
    val pbSeekTitle: String
    val pbSeekNew: String
    val pbSeekDay: String
    val pbSeekFrom: String
    val pbSeekTo: String
    val pbSeekSingles: String
    val pbSeekDoubles: String
    val pbSeekLevel: String
    val pbSeekNote: String
    val pbSeekPublish: String
    val pbSeekPublished: String
    val pbSeekJoin: String
    val pbSeekJoined: String
    val pbSeekLeave: String
    val pbSeekRemove: String
    val pbSeekYours: String
    val pbSeekNoCourt: String
    val pbSeekNone: String
    val pbSeekHint: String
    val pbSeekWho: (String) -> String
    val pbSeekNeed: (Int) -> String
    val pbSeekBooked: (String) -> String
    val pbErrFull: String
    val pbErrManySeeks: String
    val pbSeekAlertJoined: String
    val pbSeekAlertFound: String
    val pbSeekAlertNoCourt: String
    // Classifica a sfida.
    val ldTitle: String
    val ldHint: String
    val ldNew: String
    val ldName: String
    val ldNone: String
    val ldPlayers: (Int) -> String
    val ldOpenCount: (Int) -> String
    val ldRanking: String
    val ldEmpty: String
    val ldAdd: String
    val ldArrange: String
    val ldDone: String
    val ldRemove: String
    val ldChallengeNew: String
    val ldWho: String
    val ldWhom: (Int) -> String
    val ldNobody: String
    val ldOpen: String
    val ldHistory: String
    val ldVs: (String, String) -> String
    val ldBy: (String) -> String
    val ldLate: String
    val ldResult: String
    val ldScore: String
    val ldWinner: String
    val ldNotify: String
    val ldCancel: String
    val ldBeats: (String, String) -> String
    val ldHolds: (String, String) -> String
    val ldMoved: (Int, Int) -> String
    val ldPositions: (Int, Int) -> String
    val ldSettings: String
    val ldReach: String
    val ldDays: String
    val ldDelete: String
    val ldDeleteAsk: String
    val ldNoticeTitle: String
    // Funzioni del circolo.
    val cfTitle: String
    val cfHint: String
    val cfBase: String
    val cfExtra: String
    val cfAsk: String
    val cfChoose: String
    val cfServerPaired: String
    val cfStatsHint: String
    val pbTabBook: String
    val pbTabMine: (Int) -> String
    val pbTabSeek: String
    // Circolo › Oggi.
    val tdTitle: String
    val tdCourts: (Int) -> String
    val tdCourtsNone: String
    val tdOnline: (Int) -> String
    val tdToCollect: (String) -> String
    val tdPeople: (Int) -> String
    val tdMembers: (Int) -> String
    val tdBlocking: (Int) -> String
    val tdMatches: (Int) -> String
    val tdLessons: (Int) -> String
    val tdFixtures: (Int) -> String
    val tdChallenges: (Int) -> String
    val tdLate: (Int) -> String
    val tdNothing: String
    // Cosa usi (Tu e Allenatore) e Altro a gruppi.
    val pfTitle: String
    val pfEntryHint: String
    val pfHint: String
    val pfAsk: String
    val pfChoose: String
    val pfBands: String
    val pfBandsHint: String
    val pfHeart: String
    val pfHeartHint: String
    val pfTraining: String
    val pfTrainingHint: String
    val pfVideo: String
    val pfVideoHint: String
    val pfProgress: String
    val pfProgressHint: String
    val pfRackets: String
    val pfRacketsHint: String
    val pfPadelHint: String
    val moreGroupHelp: String
    /** Segreteria da PC: l'avviso del browser spiegato prima, browser per browser. */
    val deskFirstTitle: String
    val deskFirstWhy: String
    val deskFirstSteps: String
    /** Backup della segreteria (Campi). */
    val obTitle: String
    val obHint: String
    val obAuto: String
    val obAutoHint: String
    val obNever: String
    val obShare: String
    val obRestoreFile: String
    val obRestoreAsk: String
    val obRestored: String
    val obNotBackup: String
    val obCopies: String
    val obRestore: String
    val obRestoreTitle: String
    val obLast: (String) -> String
    val obServerLast: (String) -> String
    val obDue: String
    val obServerFail: String
    /** Nuova partita più corta: si riparte come l'ultima volta, dritti al sorteggio. */
    val playLikeLastHint: String
    val likeLastTitle: String
    val likeLastChange: String
    val playLikeLast: (String) -> String
    /** Backup e dati: il backup automatico di tutti i dati. */
    val autoBackup: String
    val autoBackupHint: String
    val autoBackupNone: String
    val autoBackupNow: String
    val autoBackupShare: String
    val autoBackupCopies: String
    val autoBackupLast: (String) -> String
    /** Progressi: obiettivi e il mio anno. */
    val goalsTitle: String
    val goalsHint: String
    val goalsNone: String
    val goalNew: String
    val goalWhat: String
    val goalTarget: String
    val goalWindowLabel: String
    val goalNeedMe: String
    val goalMatchesMonth: String
    val goalWorkoutsWeek: String
    val goalDelete: String
    val yrTitle: String
    val yrHint: String
    val yrMatches: String
    val yrWon: String
    val yrHours: String
    val yrRival: String
    val yrNone: String
    val yrShare: String
    val goalAtLeast: (String) -> String
    val goalAtMost: (String) -> String
    val goalReached: (String) -> String
    val goalReachedBanner: (String) -> String
    val goalNow: (String) -> String
    val yrBestMonth: (String) -> String
    val goalWindow: (Int) -> String
    val goalMore: (Int) -> String
    val yrOf: (Int) -> String
    val yrStreak: (Int) -> String
    val yrAces: (Int) -> String
    val yrWorkouts: (Int) -> String
    /** Progressi › Calendario e Prenota › Invita. */
    val calTitle: String
    val calHint: String
    val calNoneDay: String
    val pbInviteSend: String
    val pbBookedInvite: String
    val calStreak: (Int) -> String
    val pbInviteText: (String, String) -> String
    /** La scadenza nella scheda del socio, dopo il tipo di certificato. */
    val memberValidUntil: (String) -> String
    val strokeFolderName: String
    /** Nome della cartella Documenti come la mostra il telefono. */
    val documentsFolder: String
    val strokeAllSessions: (Int) -> String
    val strokeSessionsTitle: (String) -> String
    val strokeSessionsWhere: (String) -> String
    val strokeSpace: (String, Int) -> String
    val strokeSelectAll: String
    val strokeSelectHint: String
    val strokeDeleteN: (Int) -> String
    val strokeVideosN: (Int) -> String
    val strokeDeleteAsk: (Int) -> String
    val strokeVideosAsk: (Int) -> String
    val strokeNoVideos: String
    val strokeAnalysed: String
    val strokeTrend: String
    val strokeNone: String
    val progressStrokes: String
    val progressStrokesHint: String
    val strokeTrainingHint: String
    val dirCross: String
    val dirMiddle: String
    val dirLine: String
    val dirNone: String
    val wingFh: String
    val wingBh: String
    val byDirection: String
    val byWing: String
    val strokeWaiting: String
    val strokeDetected: String
    val placeHitter: String
    val placeGroundText: String
    val placeVolleyText: String
    val posePrep: String
    val poseFinish: String
    val poseInFrontMetric: String
    val poseBackswingMetric: String
    val poseFinishMetric: String
    val poseTimingGround: String
    val poseHintGround: String
    val poseAnalyzeShots: String
    val poseAnalyzingShot: (Int, Int) -> String
    /** Prima schermata a cinque schede (Gioca, Allenati, Video, Progressi, Altro). */
    val tabPlay: String
    val tabTrain: String
    val tabProgress: String
    val tabMore: String
    val playNewMatchHint: String
    val playResume: (String) -> String
    val playTournamentHint: String
    val playAsBoardHint: String
    val playAsCamera: String
    val playAsCameraHint: String
    val trainCardio: String
    val trainCardioHint: String
    val videoRecord: String
    val videoRecordHint: String
    val videoLibrary: String
    val videoLibraryHint: String
    val progressHistoryHint: String
    val progressTrendHint: String
    val progressRacketsHint: String
    val moreDevices: String
    val moreDevicesHint: String
    val moreVoice: String
    val moreVoiceHint: String
    val statusBands: (Int) -> String
    val statusStraps: (Int) -> String
    val statusCamera: String
    val statusTv: String
    val statusNone: String
    val playTournament: String
    val step1Hint: String
    val step2Hint: String
    val moreDetails: String
    val moreDetailsHint: String
    /** Prima accensione guidata e profilo Tu. */
    val onbWelcome: String
    val onbLang: String
    val onbUseTitle: String
    val onbUseReferee: String
    val onbUseRefereeHint: String
    val onbUseBands: String
    val onbUseBandsHint: String
    val onbUseTrain: String
    val onbUseTrainHint: String
    val onbUseVideo: String
    val onbUseVideoHint: String
    val onbNameTitle: String
    val onbNameHint: String
    val onbSkip: String
    val onbStart: String
    val moreProfile: String
    val moreProfileHint: String
    val moreTour: String
    val moreTourHint: String
    val matchNotesHint: String
    val formatPdf: String
    val shareChoose: String
    val shareChooseHint: String
    val shareImage: String
    val sharePdf: String
    // Tornei Americano e Mexicano
    val tournamentTitle: String
    val tournamentSubtitle: String
    val tournamentNew: String
    val tournamentAmericano: String
    val tournamentMexicano: String
    val tournamentPlayersCount: (Int) -> String
    val tournamentRound: (Int) -> String
    val tournamentFinished: String
    val tournamentKindTitle: String
    val tournamentName: String
    val tournamentAmericanoHint: String
    val tournamentMexicanoHint: String
    val tournamentPlayers: String
    val tournamentPlayersHint: String
    val tournamentAddPlayer: String
    val tournamentNeedPlayers: String
    val tournamentCourts: String
    val tournamentCourtsHint: (Int, Int) -> String
    val tournamentScoring: String
    val tournamentScoringPoints: String
    val tournamentScoringTime: String
    val tournamentMinutesN: (Int) -> String
    val tournamentPointsN: (Int) -> String
    val tournamentTimeHint: String
    val tournamentPointsHint: String
    val tournamentSuggested: (Int) -> String
    val tournamentCreate: String
    val tournamentShare: String
    val tournamentNextRound: String
    val tournamentRounds: String
    val tournamentStandings: String
    val tournamentResting: String
    val tournamentFinish: String
    val tournamentMissingResults: String
    val tournamentFinishText: String
    val tournamentDeleteTitle: String
    val tournamentDeleteText: String
    val tournamentCourt: (Int) -> String
    val tournamentScoreHint: (Int) -> String
    val tournamentCount: String
    val tournamentStartTimer: String
    val tournamentTimeUp: String
    val tournamentMatchOver: String
    val tournamentSave: String
    val tournamentPointsShort: String
    val tournamentPlayedShort: String
    val tournamentWonShort: String
    val tournamentStandingsHint: String
    val tournamentRoundsPlayed: (Int) -> String
    /** "Nuova partita" o "Esci" dal riepilogo senza averlo salvato né condiviso. */
    val share: String
    val saveDialogTitle: String
    val fileName: String
    val folder: String
    val chooseFolder: String
    val defaultFolder: String
    val formatReport: String
    val formatData: String
    val formatImage: String
    val save: String
    val savedTo: (String) -> String
    val saveError: String
    val shareSubject: String
    val shareSubjectPadel: String
    val playerDefault: (Int) -> String
    val teamJoiner: String
    val generatedWith: String

    // Tabellone TV: testi della pagina (maiuscolo, come un tabellone a LED)
    val tvVs: String get() = "VS"
    val tvGames: String get() = "GAMES"
    val tvSet: String get() = "SET"
    val tvSec: String get() = "SEC"
    val tvServe: String
    val tvChangeover: String
    val tvSetBreak: String
    val tvTiebreakBreak: String
    val tvWaiting: String
    val tvReady: String
    val tvSuspended: String
    val tvWinner: String
    val tvTiebreak: String get() = "TIE-BREAK"
    val tvMatchTiebreak: String get() = "MATCH TIE-BREAK"
    val tvLost: String
    val tvFullscreen: String
    /** Titolo della pagina (scheda del browser, trasmissione dello schermo). */
    val tvPageTitle: String

    // Tabellone TV: impostazioni sul telefono dell'arbitro
    val tvSection: String
    val tvEnable: String
    val tvEnableHint: String
    val tvAddress: String
    val tvNoNetwork: String
    val tvScreens: (Int) -> String
    val tvQrHint: String
    val tvLook: String
    val liveText: (String) -> String
    val liveWaiting: String
    val liveShareLink: String
    val liveHint: String
    val liveTitle: String
    val tvStyleTv: String
    val tvStyleSegments: String
    val tvTitle: String
    val tvTitleHint: (String) -> String
    val tvColorOf: (String) -> String
    val tvShowClock: String
    val tvShowTimers: String
    val tvShowSets: String
    val tvShowMessages: String
    val tvShowServe: String
    val tvGhost: String
    val tvPreview: String
    val tvChromecastHint: String

    // Telefono usato come tabellone
    val displayMode: String
    val displaySearching: String
    val displaySteps: String
    /** Al posto di [displaySteps] quando l'app gira su una TV (Android TV). */
    val displayStepsTv: String
    val displayManual: String
    val displayConnect: String
    val displayNotFound: String
    val displayOnMonitor: String
    val displayShowHere: String
    val displayBackAgain: String
    val displayRetry: String

    // In fondo ad Altro: versione, licenza (GPL) e link al codice sorgente

    // Racchetta virtuale
    val racketTitle: String
    val racketHint: String
    val racketMine: String
    val racketCompare: String
    val racketAdd: String
    val racketNew: String
    val racketEdit: String
    val racketNone: String
    val racketEmpty: String
    val racketField: String
    val racketCatalog: String
    val racketCatalogHint: String
    val racketName: String
    val racketBrand: String
    val racketModel: String
    val racketWeight: String
    val racketBalance: String
    val racketHead: String
    val racketPattern: String
    val racketOwner: String
    val racketCheckHours: String
    val racketRetired: String
    val racketRetiredHint: String
    val racketDeleteTitle: String
    val racketDeleteText: String
    val stringTitle: String
    val stringNew: String
    val stringHistory: String
    val stringNone: String
    val stringType: String
    val stringTypeName: (Int) -> String
    val stringCatalog: String
    val stringCross: String
    val stringGauge: String
    val stringMains: String
    val stringCrosses: String
    val stringDate: String
    val stringNotes: String
    val stringHours: (String, Int) -> String
    val stringCheck: String
    val stringCheckNote: String
    val stringDeleteTitle: String
    val racketHours: String
    val racketSessions: (Int) -> String
    val compareByRacket: String
    val compareByString: String
    val compareA: String
    val compareB: String
    val compareTooFew: String
    val compareNote: String
    val compareSessions: String
    val comparePerMatch: (String) -> String
    val compareStrokes: String
    val compareRated: (Int) -> String
    val feelTitle: String
    val feelHint: String
    val feelControl: String
    val feelComfort: String
    val feelPower: String
    val feelFatigue: String
    val racketUsed: String

    val aboutLicense: (String) -> String
    val aboutSource: String

    val unreadableTitle: String
    val unreadableHint: (String) -> String
    val autoBackupOnTitle: String
    val autoBackupOnHint: String

    val leaveTitle: String
    val leaveToMenu: String
    val closeApp: String
    val keepPlaying: String
    val done: String
    val matchPlace: String
    val matchPlaceHint: String

    val step3Hint: String
    val otherRules: String
    val playerDetails: String

    val tabPlanning: String
    val playThisPhone: String
    val rolesFeatures: String
    val rolesFeaturesHint: String
    val moreGroupClub: String
    val pbMineEntryHint: String
    val pbSeekEntryHint: String

    val settingsTitle: String
    val settingsHint: String
    val aboutTitle: String
    val aboutVersion: (String, Int) -> String
    val aboutSite: String
    val coachTrainTitle: String

    val coDiary: String
    val coDiaryHint: String
    val coDiaryAdd: String
    val coDiaryNone: String
    val coGoals: String
    val coGoalNew: String
    val coGoalsNone: String
    val coGoalLine: (String, Int) -> String
    val coGoalNow: (Int, Int) -> String
    val coGoalNoData: String
    val coGoalReached: (String) -> String
    val coGoalTarget: String
    val coGoalWindow: String
    val coAgenda: String
    val widgetNone: String
    val widgetBooking: (String) -> String
    val widgetLesson: (String) -> String
    val a11yClear: String
    val a11yMenu: String
    val a11yNext: String
    val a11yPrev: String
    val a11yRemove: String
    val a11yMore: String
    val a11yLess: String
    val undoAction: String
    val undoWorkoutDeleted: String
    val undoStringDeleted: String
    val undoRacketDeleted: String
    val undoMatchesDeleted: (String) -> String
    val undoMatchDeleted: String
    val usesReset: String
    val usesTimes: (Int) -> String
    val usesNone: String
    val usesHint: String
    val usesTitle: String
    val heroInOf: (String) -> String
    val heroWinner: (String, String) -> String
    val heroLastTraining: (String) -> String
    val heroLastMatch: (String) -> String
    val coTrainTab: String
    val icsNone: String
    val icsBooking: (String) -> String
    val icsLesson: (String) -> String
    val icsBookingsName: String
    val icsLessonsName: String
    val icsAddHint: String
    val icsAdd: String
    val coAgendaHint: String
    val coNextLesson: (String) -> String
    val coLessons: String
    val coLessonNew: String
    val coNoLessons: String
    val coUpcoming: String
    val coToMark: String
    val coDone: String
    val coCancelLesson: String
    val coCancelled: String
    val coWhen: String
    val coMinutes: (Int) -> String
    val coPlace: String
    val coNote: String
    val coWho: String
    val coRemindTomorrow: (Int) -> String
    val coRemind: (String) -> String
    val coNotify: String
    val coPacks: String
    val coPackNew: String
    val coPackLine: (Int, String) -> String
    val coBalance: (Int, Int, Int) -> String
    val coDue: (String) -> String
    val coPaid: String
    val coMarkPaid: String
    val coPackLessons: String
    val coPackPrice: String
    val coPackPaidNow: String
    val coPaidAsk: (String) -> String
    val coUnpaid: String
    val coUnpaidAsk: (String) -> String
    val coPackDelete: String
    val coPackDeleteAsk: (String) -> String
    val coPackHold: String
    val coWrite: String
    val coWriteTitle: String
    val coGuardian: String
    val coGuardianPhone: String
    val coConsent: String
    val coConsentHint: String
    val coConsentGiven: (String) -> String
    val coConsentMissing: String
    val coMatchWith: String
    val coSearch: String
    val coSortName: String
    val coSortLast: String
    val coAway: String
    val coAwayHint: String
    val coGroups: String
    val coGroupNew: String
    val coGroupName: String
    val coGroupCount: (Int) -> String
    val coAll: String
    val coNever: String
    val roleNow: (String) -> String
    val coBookCourt: String
    val ctScoreFromYou: String
    val cmTitle: String
    val cmHint: (Int) -> String
    val cmPick: String
    val clubPhone: String
    val clubPhoneHint: String
    val ctRules: String
    val ctRulesFree: String
    val ctRulesHint: String
    val ctConvoke: String
    val ntCardHowTo: String
    val ntCardAttached: (String) -> String
    val mcTitle: String
    val mcPrepare: String
    val mcHint: String
    val mcBusy: String
    val mcNotValid: String
    val onbRestore: String
    val onbRestoreHint: String
    val dataWipeCopies: String
    val dataWipeCopiesHint: String
    val mrTitle: String
    val mrFilePrefix: String
    val mrSend: String
    val mrSendAgain: String
    val mrReady: String
    val mrSame: String
    val mrBadCode: String
    val mrNotFound: String
    val mrApply: String
    val mrReplace: String
    val mrApplied: String
    val mcNoOffice: String
    val asServe: String
    val asForehand: String
    val asBackhand: String
    val asVolley: String
    val asMovement: String
    val asTactics: String
    val asMental: String
    val evTitle: String
    val evLast: (String) -> String
    val evNew: String
    val evNone: String
    val evNote: String
    val evPresence: String
    val evAbsences: (Int) -> String
    val evTrendUp: String
    val evTrendDown: String
    val ftTitle: String
    val ftNew: String
    val ftNone: String
    val ftSprint: String
    val ftSpider: String
    val ftJump: String
    val ftYoyo: String
    val rkTitle: String
    val rkNow: (String) -> String
    val rkNone: String
    val rkUpdate: String
    val rkHint: String
    val seTitle: String
    val seAdd: String
    val seName: String
    val sePlace: String
    val seNone: String
    val mmTitle: String
    val mmAdd: String
    val mmEvent: String
    val mmOpponent: String
    val mmOppRank: String
    val mmScore: String
    val laPresent: String
    val laAbsent: String
    val laExcused: String
    val laRecovery: String
    val laRecoveryHint: String
    val laToRecover: (Int) -> String
    val ccTitle: String
    val ccToMark: (Int) -> String
    val ccToSend: String
    val ccSent: (String) -> String
    val ccNothingYet: String
    val ccSendAttendance: String
    val ccLessonNote: String
    val ccNotYet: String
    val ccIncomingTitle: String
    val ccIncomingHint: String
    val ccAccept: String
    val ccUpdate: String
    val ccAttendanceTitle: String
    val ccAttReady: String
    val ccAttSame: String
    val ccAttBadCode: String
    val ccAttNotFound: String
    val ccAttendanceApplied: String
    val ccLessonsMarked: (Int) -> String
    val ccFrom: (String) -> String
    val ccSendToCoach: String
    val ccCardText: (String, Int) -> String
    val ccCardHowTo: String
    val ccFilePrefix: String
    val ccAttendancePrefix: String
    val ccAttendanceText: (String, Int) -> String
    val ccPropose: String
    val ccProposeHint: String
    val ccLevel: String
    val ccProposalPrefix: String
    val ccProposalText: (String) -> String
    val ccProposalTitle: String
    val ccProposalCourse: String
    val ccNoCourse: String
    val ccProposalAdd: String
    val ccProposalApplied: (String) -> String
    val ccMatchPrefix: String
    val ccMatchShare: String
    val cmMonth: String
    val cmMonthHint: String
    val cmMonthTitle: (String) -> String
    val cmPrivate: (Int, String, Int) -> String
    val cmCourses: (Int, String) -> String
    val cmPresence: (Int) -> String
    val cmPaid: (String) -> String
    val cmSend: String
    val cmEmpty: String
    val rpAll: String
    val rpText: (String) -> String
    val dictNote: String
    val dictPrompt: String
    val dictNoApp: String
    val dictAdded: String
    val dictMic: String
    val rcReceipt: String
    val rcSend: String
    val rcPrint: String
    val rcFailed: String
    val rgTitle: String
    val rgShort: String
    val rgPdf: String
    val rgTotal: String
    val rgLegend: String
    val rcPack: (Int) -> String
    val rcText: (String) -> String
    val rcFor: (String, String) -> String
    val xlSave: String
    val xlStudent: String
    val xlNumber: String
    val xlReceipts: String
    val ccDeskTitle: String
    val ccDeskHint: String
    val ccDeskNote: String
    val ccDeskPrint: String
    val ccDeskReport30: String
    val ccDeskReportAll: String
    val ccDeskSaveAttendance: String
    val ccDeskSent: String
    val ccUpload: String
    val ccUploadHint: String
    val calAdd: String
    val calShort: String
    val calRepeat: String
    val calNoApp: String
    val rmChannel: String
    val rmSend: String
    val rmMatch: String
    val rmSetting: String
    val rmSettingHint: String
    val rmTomorrow: (Int) -> String
    val pcSend: String
    val pcTitle: String
    val pcHint: String
    val pcSave: String
    val pcSection: String
    val pcText: String
    val pcFrom: (String) -> String
    val pcUpdated: (String) -> String
    val pcNext: (String) -> String
    val pcLessonsLeft: (Int) -> String
    val ibHint: String
    val ibNew: String
    val ibApplied: String
    val ibSentServer: String
    val ibTitle: (Int) -> String
    val ccNew: String
    val ccNewHint: String
    val ccName: String
    val ccSlots: String
    val ccAddSlot: String
    val ccPickStudents: String
    val ccOwn: String
    val ccOwnTag: String
    val ccClubCourses: String
    val ccColor: String
    val pkOnlyChosen: String
    val pkAllShown: String
    val pkAll: String
    val pkNone: String
    val pkAddGroup: String
    val pkClear: String
    val pkChosen: (Int) -> String
    val pkMore: (Int) -> String
    val ccLessonsCount: String
    val ccSkipHolidays: String
    val ccSkipHolidaysHint: String
    val hdHoliday: String
    val ccEndAuto: (String) -> String
    val bzTitle: String
    val bzNew: String
    val bzHint: String
    val bzBusy: String
    val bzVacation: String
    val bzTournament: String
    val bzSick: String
    val bzOther: String
    val bzNote: String
    val bzNone: String
    val bzFrom: String
    val bzTo: String
    val bzClashHint: String
    val ccSkipBusy: String
    val ccSkipBusyHint: String
    val pfFilePrefix: String
    val pfNotProfile: String
    val pfSend: String
    val pfSendHint: String
    val pfAlways: String
    val pfPhoto: String
    val pfContacts: String
    val pfBirth: String
    val pfPlay: String
    val pfBody: String
    val pfGuardian: String
    val pfFitp: String
    val pfMedical: String
    val pfMedicalHint: String
    val pfAsFile: String
    val pfAsFileHint: String
    val pfAsQr: String
    val pfAsQrHint: String
    val pfReceive: String
    val pfScanPrompt: String
    val pfIncomingTitle: String
    val pfNew: String
    val pfAddAsNew: String
    val pfAsStudent: String
    val pfAsMember: String
    val pfAdd: String
    val pfComplete: String
    val pfNothing: String
    val pfShareText: (String) -> String
    val pfAdded: (String) -> String
    val pfCompleted: (String) -> String
    val pfFrom: (String) -> String
    val pfExisting: (String) -> String
    val pfQrTitle: (String) -> String
    val scMove: String
    val scMoveTitle: String
    val scMoveHint: String
    val scMoveTo: String
    val scMakeup: String
    val scMoveBack: String
    val scMovedTitle: String
    val scNotifyMoved: String
    val scMoveHoliday: String
    val scMakeupOn: (String) -> String
    val scMovedFrom: (String) -> String
    val scMovedNotice: (String) -> String
    val blkYearly: String
    val blkYearlyHint: String
    val blkPatron: String
    val clClosed: String
    val scSkipDays: String
    val scSkipDaysHint: String
    val clCancelThem: String
    val clKeepThem: String
    val clLessonsHit: (Int) -> String
    val agMonth: String
    val agList: String
    val agDayEmpty: String
    val scCoachAway: (String) -> String
    val scCoachAwayCount: (Int) -> String
    val pfOfficeSent: String
    val pfOfficeFailed: String
    val pfToOffice: (String) -> String
    val pfReceiveFile: String
    val bpTitle: String
    val bpHint: String
    val bpNew: String
    val bpAgain: String
    val bpMismatch: String
    val bpChange: String
    val bpAsk: String
    val bpWrong: String
    val bpSet: String
    val bpRemoved: String
    val bpLocked: String
    val strokeStar: String
    val strokeUnstar: String
    val strokeBest: String
    val strokeBestHint: String
    val trainReplayLast: String
    val trainReplayPaused: String
    val fxTitle: String
    val fxHint: String
    val fxVsBest: String
    val fxVsIn: String
    val fxUsual: String
    val fxOutsRecurring: String
    val fxElbowBent: String
    val fxKneesStiff: String
    val fxContactLow: String
    val fxTossTilted: String
    val fxContactBehind: String
    val fxPrepShort: String
    val fxFinishLow: String
    val fxElbowLess: String
    val fxKneesLess: String
    val fxContactLower: String
    val fxContactLater: String
    val fxPrepShorter: String
    val fxFinishLower: String
    val psTrunk: String
    val psShoulders: String
    val psStance: String
    val lessonShot: String
    val lessonRecord: String
    val lessonRecordHint: String
    val lessonCount: (Int) -> String
    val lessonWaiting: String
    val lessonAgenda: (String) -> String
    val lessonMarkHint: String
    val vsGuess: (String) -> String
    val vsMove: (String) -> String
    val vsMoved: String
    val vsUnknown: String
    val lessonFolder: String
    val lessonNoBand: String
    val fps60Title: String
    val fps60Hint: String
    val kcTitle: String
    val kcHint: String
    val kcLegs: String
    val kcHips: String
    val kcShoulders: String
    val kcElbow: String
    val kcWrist: String
    val kcInOrder: String
    val kcOutOfOrder: (String, String) -> String
    val anAnnotate: String
    val anArrow: String
    val anCircle: String
    val anDraw: String
    val anUndo: String
    val anVoice: String
    val anVoiceStop: String
    val anVoicePlay: String
    val anSaved: String
    val anNotes: String
    val anNoMic: String
    val anHint: String
    val bzClash: (Int) -> String
    val ccDeleteAsk: (String) -> String
    val mrWinner: (String) -> String
    val mrPending: (String) -> String
    val mrConflict: (String) -> String

    // Prima schermata più semplice: aree, da fare, primi passi, procedure guidate, pagine vuote spiegate
    val todoTitle: (Int) -> String
    val wzStep: (Int, Int) -> String
    val fsTitle: (Int, Int) -> String
    val fsHide: String
    val fsName: String
    val fsBands: String
    val fsFirstMatch: String
    val fsFirstStudent: String
    val fsFirstLesson: String
    val fsClubName: String
    val fsCourts: String
    val fsFirstMember: String
    val fsFirstFee: String
    val mfTitle: (Int) -> String
    val moreActions: String
    val stTabCard: String
    val stTabLessons: String
    val stTabTraining: String
    val planManage: String
    val wzWhen: String
    val wzWho: String
    val wzPay: String
    val wzTournament: String
    val wzFormula: String
    val wzDates: String
    val wzFee: String
    val wzWhoPays: String
    val wzNoMembers: String
    val wzChargeAsk: String
    val wzChargeAll: (Int) -> String
    val wzChargeLater: String
    val wzCourse: String
    val wzSchedule: String
    val wzSeats: String
    val bwTitle: String
    val bwPrep: String
    val bwPrepHint: String
    val bwBandHint: (String) -> String
    val bwReady: String
    val bwDoneHint: String
    val dvRemotes: (Int) -> String
    val dvOn: String
    val dvOff: String
    val egStudentsTitle: String
    val egStudents1: String
    val egStudents2: String
    val egStudents3: String
    val egMembersTitle: String
    val egMembers1: String
    val egMembers2: String
    val egMembers3: String
    val egTournamentsTitle: String
    val egTournaments1: String
    val egTournaments2: String
    val egTournaments3: String
    val egFeesTitle: String
    val egFees1: String
    val egFees2: String
    val egFees3: String
    val cmNone: String
    val cmEmptyText: String
    val strapPartnersAdd: String
    val heartPartners: String
    val heartFirsts: String
    val resumeMatch: String
    val cnTabNotes: String
    val cnGeneral: String
    val cnGeneralHint: String
    val cnNewHint: String
    val cnAdd: String
    val cnNone: String
    val cnSearch: String
    val cnAll: String
    val cn30: String
    val cn90: String
    val cnYear: String
    val cnTagAll: String
    val cnTagNone: String
    val cnTactics: String
    val cnFitness: String
    val cnMental: String
    val cnCount: (Int) -> String
    val cnDelete: String
    val pcStrokes: String
    val pcNotes: String
    val cnShared: String
    val cnDeleteAsk: String
    val cnReport: String
    val cnReportTitle: (String) -> String
    val cnAsk: String
    val cnAskHint: String
    val cnAskRequest: String
    val cnAskProgress: String
    val cnAskParents: String
    val cnAskPlan: String
    val cnAskFirstName: String
    val cnAskSends: (Int) -> String
    val cnAskOpen: String
    val cnAskPrompt: (String, String) -> String
    val reportWithNotes: String
    val reportWithNotesHint: String
    val trModeStroke: String
    val trModeStrokeHint: String
    val trModeLesson: String
    val trModeLessonHint: String
    val dlTitle: String
    val dlHint: String
    val dlFromLibrary: String
    val dlReturn: String
    val dlOverhead: String
    val dlFootwork: String
    val dlBeginner: String
    val dlIntermediate: String
    val dlAdvanced: String
    val dlPlayers: String
    val dlPlayersN: (Int) -> String
    val dlCount: (Int) -> String
    val dlNone: String
    val dlOriginal: String
    val dlLegend: String
    val dlGoal: String
    val dlHow: String
    val dlEasier: String
    val dlHarder: String
    val dlSafety: String
    val dlAdd: String
    val dlUse: String
    val dlReady: (String) -> String
    val dlShots: (Int, Int) -> String
    val drillMineCount: (Int) -> String
    val dlStart: String
    val dlAdded: String
    val dlInList: String
    val trainStartKeys: String
    val dlTimer: String
    val dtPrep: String
    val dtWork: String
    val dtRest: String
    val dtDone: String
    val dtPause: String
    val dtResume: String
    val dtStop: String
    val dtVoiceOff: String
    val dtSayLast: String
    val dtSayTen: String
    val dtSayDone: String
    val dtRound: (Int, Int) -> String
    val dtSayGo: (Int, Int) -> String
    val dtSayRest: (Int) -> String
    val dtPlan: (Int, Int, Int) -> String
}

object ItStrings : Strings {
    override val playerTag: (Int) -> String = { "G$it" }
    override val datePattern = "EEEE d MMMM yyyy"

    override val setupTitle = "Nuova partita"
    override val clubSection = "Circolo e campo"
    override val clubName = "Nome circolo tennis"
    override val courtNumber = "Numero campo"
    override val singles = "Singolare"
    override val doubles = "Doppio"
    override val doublesHint = "Nel doppio inserisci due nomi per squadra: il conteggio segue le regole ITF del doppio."
    override val sportSection = "Sport"
    override val sportTennis = "Tennis"
    override val sportPadel = "Padel"
    override val padelHint = "Stesse regole del tennis: doppio e golden point (punto d'oro) sono già impostati, ma si possono cambiare."
    override val player1 = "Giocatore 1"
    override val player2 = "Giocatore 2"
    override val playerName = "Nome"
    override val clearFields = "Svuota campi"
    override val next = "Avanti"
    override val back = "Indietro"

    override val optionsTitle = "Modalità e regole"
    override val modeSection = "Modalità di gioco"
    override val modeReferee = "Arbitro"
    override val modeBands = "Braccialetti"
    override val modeRefereeHint = "Il punteggio si assegna dal telefono, come il giudice di sedia."
    override val modeBandsHint = "Ogni giocatore assegna il punto col tasto grande del proprio braccialetto."
    override val modeRemotes = "Telecomandi"
    override val modeRemotesHint = "Ogni giocatore assegna il punto con un telecomandino Bluetooth da selfie (1–3 €): un clic = punto, doppio clic o pressione lunga = annulla. Se il telecomando ha due tasti, l'altro annulla con un clic."
    override val remotesHowTo = "1. Accoppia i telecomandi nelle impostazioni Bluetooth del telefono, come una tastiera. 2. Tocca «Associa» sotto il giocatore e premi sul suo telecomando il tasto per il punto: un eventuale secondo tasto annullerà."
    override val bluetoothSettings = "Impostazioni Bluetooth"
    override val remoteFor: (String) -> String = { "Telecomando di $it" }
    override val noRemote = "Nessuno"
    override val remoteConnected = "Collegato"
    override val remoteNotConnected = "Non collegato: premi un tasto per svegliarlo"
    override val assignRemote = "Associa"
    override val removeRemote = "Togli"
    override val pressRemoteKey = "Premi un tasto del telecomando…"
    override val remotePressed = "Tasto ricevuto"
    override val remotesScreenOn = "Durante la partita tieni l'app aperta: lo schermo resta acceso da solo. A schermo bloccato o con un'altra app davanti i tasti non arrivano."
    override val requirements = "Requisiti"
    override val bluetooth = "Bluetooth"
    override val location = "Permesso posizione"
    override val locationServices = "Posizione attiva"
    override val enable = "Attiva"
    override val allow = "Consenti"
    override val ok = "OK"
    // Fasce cardio
    override val heartSection = "Battito cardiaco"
    override val heartRate = "Fasce cardio"
    override val heartRateHint = "Battito e calorie da fasce toraciche Bluetooth (Coospo, Magene, Polar, Garmin…), con qualsiasi modalità."
    override val heartHowTo = "Bagna gli elettrodi, indossa la fascia e sceglila qui sotto: la fascia di ogni giocatore va scelta una volta sola."
    override val strapFor: (String) -> String = { "Fascia di $it" }
    override val noStrap = "Nessuna"
    override val strapSearching = "Ricerca delle fasce…"
    override val strapConnected = "Collegata"
    override val strapConnecting = "Collegamento…"
    override val strapWaiting = "In attesa: indossala e bagna gli elettrodi"
    override val strapNoContact = "Non tocca la pelle"
    override val strapRelayed = "Dal secondo telefono"
    override val strapNoDrops = "nessuno stacco"
    override val strapDrops: (Int, Int) -> String = { n, s -> "$n ${if (n == 1) "stacco" else "stacchi"} ($s s)" }
    override val relayTitle = "Secondo telefono"
    override val relayHint = "Con un telefono per fondo campo fasce e braccialetti hanno sempre un telefono vicino: il secondo li sente e fa da ponte con questo, che tiene la partita, e può mostrare il tabellone. Questo telefono crea una rete sua, senza SIM né dati, e l'altro ci entra da solo inquadrando il codice."
    override val relayMain = "Usa un secondo telefono"
    override val relayJoin = "Fai da secondo telefono"
    override val relayShowCode = "Mostra il codice"
    override val relayShowQr = "Sull'altro telefono, in pagina 2 › Secondo telefono, tocca Fai da secondo telefono e inquadra questo codice."
    override val relayScanPrompt = "Inquadra il codice del telefono principale"
    override val relayNoSatellite = "Nessun secondo telefono collegato"
    override val relaySatellites: (String) -> String = { "Secondo telefono collegato: $it" }
    override val relayStop = "Smetti"
    override val relaySatelliteOn = "Questo telefono fa da secondo telefono: segue le fasce scelte sul principale e gli gira il battito. Lascialo a fondo campo con l'app aperta."
    override val relayConnected = "Collegato al telefono principale"
    override val relayDisconnected = "Telefono principale non raggiungibile: riprovo…"
    override val relayPending: (Int) -> String = { "$it misure da inviare" }
    override val relayPreparing = "Preparazione della rete…"
    override val relayShowBoard = "Mostra il tabellone"
    override val workoutTitle = "Allenamento"
    override val hcInstall = "Per usarlo va aggiornato o installato Health Connect"
    override val hcMissing = "Health Connect non c'è su questo telefono"
    override val hcFailed = "Health Connect non ha accettato l'allenamento"
    override val hcSaved = "Salvato in Health Connect"
    override val hcSave = "Salva in Health Connect"
    override val workoutHint = "Battito con la fascia cardio, senza partita: giri, HRV e recupero."
    override val workoutPickStrap = "Scegli la fascia qui sotto: bagna gli elettrodi e indossala."
    override val workoutStart = "Avvia"
    override val workoutPause = "Pausa"
    override val workoutResume = "Riprendi"
    override val workoutLap = "Giro"
    override val workoutEnd = "Fine"
    override val workoutRecovering: (Int) -> String = { "Recupero: ancora $it s" }
    override val workoutRecoveringHint = "Resta fermo: si misura quanto scende il battito nel primo minuto."
    override val workoutSaveNow = "Salva subito"
    override val workoutHistory = "Allenamenti salvati"
    override val workoutNone = "Nessun allenamento salvato."
    override val workoutDuration = "Durata"
    override val workoutHrv = "HRV (RMSSD)"
    override val workoutHrvHint = "Variabilità tra un battito e l'altro, misurata durante l'allenamento: confrontala con i tuoi allenamenti simili, non con quelli degli altri."
    override val workoutRecovery = "Recupero in 1 minuto"
    override val workoutRecoveryHint = "Recupero: quanto scende il battito nel minuto dopo la fine (più scende, meglio è)."
    override val workoutLaps = "Giri"
    override val workoutAvgShort = "media"
    override val workoutMaxShort = "max"
    override val workoutRecShort = "recupero"
    override val workoutShareCsv = "CSV"
    override val workoutSharePdf = "PDF"
    override val workoutDeleteTitle = "Eliminare l'allenamento?"
    override val workoutDeleteText = "Verrà tolto da questo telefono."
    override val workoutChart = "Battito durante l'allenamento"
    override val progressTitle = "Progressi"
    override val progressFilters = "Filtri"
    override val progressPeriod = "Periodo"
    override val progressPeriodAll = "Tutto"
    override val progress30 = "30 giorni"
    override val progress90 = "3 mesi"
    override val progress365 = "1 anno"
    override val progressWeekdays = "Giorni della settimana"
    override val progressOpponent = "Avversario"
    override val progressAnyOption = "Tutti"
    override val progressChoose = "Da confrontare"
    override val progressSelected: (Int, Int) -> String = { a, b -> "$a scelti su $b" }
    override val progressSelectAll = "Tutti"
    override val progressSelectNone = "Nessuno"
    override val progressNoneMatch = "Niente con questi filtri."
    override val progressHint = "Confronta allenamenti e partite nel tempo per vedere se migliori: documento da condividere o stampare."
    override val progressWorkouts = "Allenamenti"
    override val progressMatches = "Partite"
    override val progressPlayer = "Giocatore"
    override val progressNoPlayers = "Nessuna partita finita nello storico."
    override val progressCount: (Int) -> String = { n -> if (n == 1) "1 voce" else "$n voci" }
    override val progressTooFew = "Servono almeno 2 allenamenti o partite per confrontare."
    override val progressFirstHalf = "Prima metà"
    override val progressSecondHalf = "Seconda metà"
    override val progressTrend = "Tendenza"
    override val progressBetter = "migliora"
    override val progressWorse = "peggiora"
    override val progressSame = "stabile"
    override val progressList = "Elenco"
    override val progressDate = "Data"
    override val progressResult = "Esito"
    override val progressWon = "Vinta"
    override val progressLost = "Persa"
    override val progressPointsShort = "Punti"
    override val progressDfShort = "DF"
    override val progressWinnersShort = "Vinc."
    override val progressUeShort = "EG"
    override val progressWins = "Partite vinte"
    override val progressPointsWon = "Punti vinti"
    override val progressPdf = "PDF"
    override val progressPrint = "Stampa"
    override val relayWifiOff = "Il Wi-Fi di questo telefono è spento: accendilo (senza collegarti a nessuna rete) per entrare nella rete del principale."
    override val relayWifiOn = "Attiva il Wi-Fi"
    override val relayJoinCamera = "Fai da telecamera"
    override val cameraRoleOn = "Questo telefono fa da telecamera: riceve il punteggio dall'arbitro e lo mette sul video."
    override val cameraOpen = "Apri la telecamera"
    override val cameraLiveFailed: (String) -> String = { "Diretta non riuscita: $it" }
    override val cameraNotSupported = "Questo telefono non riesce a registrare in 1080p."
    override val cameraSaved: (Int) -> String = { n -> "Video salvato in Film/Tennis Score Manager, con $n punti segnati." }
    override val cameraSaveFailed: (String) -> String = { "Video salvato solo in $it" }
    override val cameraPermissions = "Servono i permessi di fotocamera e microfono."
    override val cameraConnecting = "Collegamento…"
    override val cameraNoReferee = "Senza arbitro: solo video"
    override val cameraWaitingScore = "In attesa del punteggio"
    override val cameraScoreOk = "Punteggio collegato"
    override val cameraRec = "Registra"
    override val cameraStopRec = "Ferma"
    override val cameraGoLive = "Diretta"
    override val cameraStopLive = "Ferma diretta"
    override val cameraOverlay = "Grafica"
    override val cameraStreamSettings = "Diretta: server"
    override val cameraClose = "Chiudi"
    override val cameraStopFirst = "Prima ferma registrazione e diretta."
    override val camRemoteTitle = "Telecamera"
    override val camRemoteOpen = "Inquadratura e comandi della telecamera"
    override val camRemoteHint = "Quello che vede il telefono-telecamera, come finisce nel video. I comandi valgono come sul suo schermo."
    override val camRemoteWaiting = "In attesa dell'inquadratura…"
    override val camRemoteGone = "Telecamera non collegata"
    override val camRemoteZoom = "Zoom"
    override val camRemoteBattery: (Int) -> String = { "Batteria $it%" }
    override val camRemoteFree: (String) -> String = { "Libero $it" }
    override val cameraNoStreamKey = "Manca la chiave della diretta: mettila sul telefono-telecamera (Impostazioni)."
    override val assistTitle = "Assistente inquadratura"
    override val assistButton = "Inquadra"
    override val assistHint = "Dove hai messo il telefono: l'app calcola l'inclinazione che tiene nel video tutte e due le linee di fondo e il giocatore lontano, e dice quale obiettivo usare."
    override val assistDistance = "Distanza dietro la linea di fondo (m)"
    override val assistHeight = "Altezza dell'obiettivo da terra (m)"
    override val assistCourt = "Campo"
    override val courtTennisSingles = "Tennis singolare"
    override val courtTennisDoubles = "Tennis doppio"
    override val courtPadel = "Padel"
    override val assistTiltIs: (String) -> String = { "Inclinazione consigliata: $it verso il basso" }
    override val assistFitsWith: (String) -> String = { "Ci sta tutto il campo con l'obiettivo $it." }
    override val assistCornersOut: (String) -> String = { "Gli angoli vicini del campo restano fuori anche con l'obiettivo $it: allontana il telefono dalla linea di fondo." }
    override val assistMinDistance: (String, String) -> String = { a, b -> "Con l'obiettivo $a servono almeno $b dietro la linea di fondo." }
    override val assistTooTall = "In altezza non ci sta tutto: allontana il telefono o alzalo."
    override val assistUseLens: (String) -> String = { "Usa l'obiettivo $it" }
    override val assistShowLevel = "Mostra la livella"
    override val assistHideLevel = "Nascondi la livella"
    override val assistPitch = "Inclinazione"
    override val assistLevel = "Livella"
    override val assistAimLower: (String) -> String = { "punta più in basso di $it" }
    override val assistAimHigher: (String) -> String = { "punta più in alto di $it" }
    override val assistTurnCw: (String) -> String = { "gira in senso orario di $it" }
    override val assistTurnCcw: (String) -> String = { "gira in senso antiorario di $it" }
    override val assistOk = "a posto"
    override val assistNoSensor = "Questo telefono non ha il sensore di gravità: la livella non c'è."
    override val assistCenter = "Destra e sinistra i sensori non le sanno: guarda sull'anteprima che la rete sia al centro."
    override val lensMain = "principale"
    override val lensWide = "grandangolo"
    override val cameraLens = "Obiettivo"
    override val cameraLensBusy = "Ferma registrazione e diretta per cambiare obiettivo."
    override val outlineButton = "Sagoma"
    override val outlineTitle = "Sagoma del campo"
    override val outlineShow = "Mostra la sagoma del campo"
    override val outlineHide = "Nascondi la sagoma"
    override val outlineHint = "Sposta i cursori finché le linee disegnate coincidono con quelle vere: allora distanza, altezza e direzione sono quelle giuste e l'inclinazione consigliata diventa precisa. La taratura viene ricordata per questo campo."
    override val calibDistance = "Distanza"
    override val calibHeight = "Altezza"
    override val calibPan = "Direzione"
    override val calibLateral = "Spostamento laterale"
    override val calibFov = "Campo visivo"
    override val calibPitch = "Correzione inclinazione"
    override val outlineLoaded: (String) -> String = { "Taratura di $it ripresa" }
    override val outlineReset = "Azzera le correzioni"
    override val outlineDone = "Fine"
    override val cameraStreamHint = "Per YouTube: YouTube Studio › Trasmetti dal vivo › copia la chiave dello stream. Per altri servizi (Twitch, Facebook, un server tuo) cambia anche il server (rtmp:// o rtmps://)."
    override val cameraStreamUrl = "Server RTMP"
    override val cameraStreamKey = "Chiave dello stream"
    override val videoTitle = "Video"
    override val videoHint = "Le partite registrate dal telefono-telecamera, da rivedere punto per punto."
    override val videoNone = "Nessun video: registra una partita col telefono-telecamera (pagina 2 › Secondo telefono › Fai da telecamera)."
    override val videoPoints: (Int) -> String = { n -> if (n == 1) "1 punto" else "$n punti" }
    override val videoDeleteTitle = "Eliminare il video?"
    override val videoDeleteText = "Il video viene tolto anche dalla galleria, insieme ai suoi capitoli."
    override val videoYoutubeChapters = "Capitoli YouTube"
    override val videoNoPoints = "Questo video non ha punti segnati: era registrato senza il punteggio dell'arbitro."
    override val videoPoint = "Punto"
    override val videoGame = "Game"
    override val videoSet = "Set"
    override val videoStart = "Inizio"
    override val videoKind: (String) -> String = { k -> when (k) { "ACE" -> "Ace"; "DOUBLE_FAULT" -> "Doppio fallo"; "WINNER" -> "Vincente"; "UNFORCED_ERROR" -> "Errore gratuito"; "FORCED_ERROR" -> "Errore forzato"; "ERROR" -> "Errore"; else -> k } }
    override val videoImport = "Importa video"
    override val videoImportHint = "Un video dal telefono (anche fatto con un'altra fotocamera): i punti si segnano guardandolo. Il file resta dov'è."
    override val videoTagHowTo = "Guarda il video e, a fine punto, tocca chi l'ha vinto; poi, se vuoi, com'è finito. Il punteggio si calcola da solo."
    override val videoTagTooEarly = "Porta il video dopo l'ultimo punto segnato."
    override val videoPointFor: (String) -> String = { "Punto $it" }
    override val videoAgainTitle = "Video già importato"
    override val videoAgainText: (Int) -> String = { n -> "Questo video ha già $n punti segnati. Puoi riaprirlo così com'è o ricominciare da capo: i punti segnati si cancellano (nomi e chi serve per primo restano)." }
    override val videoReopen = "Riapri"
    override val videoRestart = "Ricomincia da capo"
    override val videoRestartAsk: (Int) -> String = { n -> "Cancellare i $n punti segnati e ricominciare da capo?" }
    override val videoRestartShort = "Da capo"
    override val videoUndoShort = "Annulla"
    override val introForm = "Forma (ultime 5)"
    override val formWin = "V"
    override val formLoss = "S"
    override val introLastMeeting = "Ultima volta"
    override val videoChaptersCopied = "Copiati: incollali nella descrizione del video su YouTube e i game diventano capitoli sulla barra del video."
    override val videoChaptersFew = "YouTube mostra i capitoli solo se sono almeno tre: segna i punti di almeno tre game."
    override val videoTagStart = "Segna i punti"
    override val videoTagDone = "Ho finito di segnare"
    override val videoTagSetupTitle = "Chi gioca?"
    override val videoFirstServer = "Chi serve per primo"
    override val videoTagSetupHint = "Formato e regole sono quelli di pagina 2."
    override val hlTitle = "Highlights"
    override val hlBig = "Palle break, set e match point"
    override val hlRallies = "Scambi lunghi (dai braccialetti)"
    override val hlMax = "Durata massima"
    override val hlCustom = "Altra durata (minuti)"
    override val hlMusic = "Musica di intro e statistiche"
    override val hlMusicPick = "Scegli un brano"
    override val hlMusicReset = "Usa quella dell'app"
    override val hlMusicHint = "Un brano dal telefono: se ne usa l'inizio, con dissolvenza. Usa solo musica che hai il diritto di mettere nei tuoi video."
    override val hlMusicCredit: (String) -> String = { "Se pubblichi il video, nei crediti scrivi: $it" }
    override val eventSection = "Torneo"
    override val eventName = "Nome del torneo"
    override val eventCategory = "Categoria o tabellone (es. Open, Lim. 4.1, Over 45)"
    override val eventRound = "Turno (es. Quarti, Finale)"
    override val eventHint = "Facoltativi: compaiono nel riepilogo, nel PDF e nelle statistiche degli highlights."
    override val playerRank = "Classifica (es. 4.1, NC)"
    override val hlStats = "Statistiche a fine video"
    override val hlStatsHint: (Int, Int) -> String = { n, sec -> "$n schermate con le statistiche della partita ($sec s) dopo i punti." }
    override val hlStatsNone = "Statistiche non disponibili: la partita del video non è nello storico."
    override val hlLastPoint = "Ultimo punto della partita"
    override val hlIntro = "Intro come nei tornei (all'inizio)"
    override val hlIntroHint: (Int) -> String = { "Presentazione dei giocatori ($it s): foto o avatar, classifica e dati del giocatore, prima dei punti." }
    override val introHeight = "Altezza"
    override val introClub = "Circolo"
    override val introRecord = "Vittorie – sconfitte"
    override val introH2h = "Scontri diretti"
    override val cardTitle: (String) -> String = { "Statistiche ${it.lowercase()}" }
    override val cardFinal = "Risultato finale"
    override val cardPartial = "Parziale"
    override val cardBreakPoints = "Palle break"
    override val cardRallies = "Scambi"
    override val cardShortRallies = "Punti vinti fino a 8 colpi"
    override val cardLongRallies = "Punti vinti da 9 colpi in su"
    override val hlNone = "Nessun punto adatto: segna ace, vincenti o gioca con i braccialetti."
    override val hlPreview: (Int, String) -> String = { n, t -> "$n punti · $t" }
    override val hlHint = "Se supera la durata, prima si accorciano i pezzi, poi restano fuori i punti meno importanti. Il video va in galleria."
    override val hlCreate = "Crea"
    override val hlMaking: (Int) -> String = { "Montaggio… $it%" }
    override val hlDone = "Highlights pronti, salvati in Film/Tennis Score Manager."
    override val hlFailed = "Montaggio non riuscito."
    override val hlOrderHint = "In alto le voci con la precedenza: se il video supera la durata, restano fuori prima quelle in fondo."
    override val hlUp = "Sposta su"
    override val hlDown = "Sposta giù"
    override val coachTitle = "Filtri allenatore"
    override val coachPlayer = "Giocatore"
    override val coachAll = "Tutti"
    override val coachPoint = "Punti"
    override val coachWon = "Vinti"
    override val coachLost = "Persi"
    override val coachServe = "Servizio"
    override val coachServing = "Al servizio"
    override val coachReturning = "In risposta"
    override val coachServeKind = "Battuta"
    override val coachFirst = "Prima"
    override val coachSecond = "Seconda"
    override val coachEnd = "Com'è finito"
    override val coachSituation = "Situazione"
    override val coachBreak = "Palle break"
    override val coachSetMatch = "Set e match point"
    override val coachApply = "Applica"
    override val coachClear = "Togli il filtro"
    override val coachCount: (Int) -> String = { n -> if (n == 1) "1 punto" else "$n punti" }
    override val coachSummary: (Int, Int) -> String = { n, w -> "$n punti · $w vinti (${if (n > 0) w * 100 / n else 0}%)" }
    override val coachPlay = "Riproduci"
    override val coachNone = "Nessun punto con questo filtro"
    override val replayTitle = "Moviola"
    override val replayHint = "Dal telefono-telecamera: il punto contestato dall'inizio, anche se è passato un po' di tempo."
    override val replayLastPoint = "Ultimo punto"
    override val replayPrevPoint = "Punto prima"
    override val replaySinceLast = "Dall'ultimo punto segnato"
    override val replayWaiting = "In arrivo dalla telecamera…"
    override val replayFailed = "Moviola non arrivata: controlla che la telecamera sia aperta e collegata."
    override val replayClose = "Chiudi"
    override val replayOnBoard = "Tabellone"
    override val replayAlsoOnBoard = "Anche sul tabellone"
    override val replayNoCamera = "Nessuna telecamera collegata."
    override val cameraReplaySent = "Moviola mandata all'arbitro"
    override val cameraReplayNone = "Moviola non disponibile: niente video in memoria"
    override val relayOwnNetwork: (String) -> String = { "Rete creata da questo telefono: $it" }
    override val relayJoinWaiting = "Conferma sullo schermo il collegamento alla rete del telefono principale."
    override val relayJoinRefused = "Collegamento alla rete rifiutato: tocca Smetti e inquadra di nuovo il codice."
    override val relayJoinLost = "Rete del telefono principale persa: riprovo…"
    override val relayJoinByHand: (String, String) -> String = { n, p -> "Dalle impostazioni Wi-Fi collegati alla rete $n (password $p)." }
    override val heartAge = "Età"
    override val heartWeight = "Peso (kg)"
    override val heartMale = "Uomo"
    override val heartFemale = "Donna"
    override val heartProfileHint = "Età, peso e sesso servono solo a stimare le calorie."
    override val heartStat = "Battito"
    override val heartAvg = "Battito medio"
    override val heartMax = "Battito massimo"
    override val heartCalories = "Calorie (stima)"
    override val heartChart = "Battito durante la partita"
    override val heartLine: (Int, Int) -> String = { a, m -> "medio $a · max $m bpm" }
    override val caloriesLine: (Int) -> String = { "~$it kcal (stima)" }
    override val heartZones = "Tempo nelle zone cardio"
    override val zoneName: (Int) -> String = { "Z${it + 1} " + listOf("Molto leggera", "Leggera", "Moderata", "Intensa", "Massima").getOrElse(it) { "" } }
    override val heartZonesHint = "Zone in percentuale del battito massimo stimato dall'età (208 − 0,7 × età): serve l'età di chi indossa la fascia."
    override val bandFor: (String) -> String = { "Braccialetto di $it" }
    override val noBand = "Nessuno"
    override val bandConnected = "Connesso"
    override val bandConnecting = "Connessione…"
    override val bandIdle = "Non connesso"
    override val bandOff = "Spento"
    override val battery = "Batteria"
    override val bandCharging: (Int) -> String = { "In carica $it%" }
    override val bandChargeFull = "Carica completa"
    override val autoSearch = "Ricerca automatica: accendi i braccialetti (tasto laterale), si associano da soli."
    override val autoSearchOff = "La ricerca parte quando i requisiti qui sopra sono a posto."
    override val identify = "Identifica"
    override val swapBands = "Scambia G1 ↔ G2"
    override val bandsOffAtEnd = "Spegni i braccialetti a fine partita e all'uscita"
    override val bandsOffAtEndHint = "Si riaccendono con un clic sul tasto laterale."
    override val bandNotReady = "Braccialetto non collegato"

    override val bandSettings = "Impostazioni braccialetto"
    override val settingsShort = "Impostazioni"
    override val bandSettingsNeedLink = "Collega il braccialetto per vedere e cambiare le impostazioni."
    override val bandFirmwareOld = "Il firmware di questo braccialetto non ha le impostazioni: carica TSM_Band.ino 2.0."
    override val bandFirmware: (String) -> String = { "Firmware $it" }
    override val bandName = "Nome"
    override val brightness = "Luminosità display"
    override val scoreTime = "Punteggio visibile dopo ogni punto"
    override val scoreTimeHint = "Il riepilogo di fine game resta 2 secondi in più."
    override val beeperVolume = "Volume cicalino"
    override val mute = "Muto"
    override val off = "No"
    override val flipDisplay = "Display capovolto"
    override val flipDisplayHint = "Per portare il braccialetto sull'altro polso."
    override val autoOff = "Spegnimento automatico"
    override val pairTimeout = "All'accensione, se nessun telefono si collega"
    override val lostTimeout = "Se perde il collegamento col telefono"
    override val idleTimeout = "Se resta collegato ma inattivo"
    override val estimateFull: (String) -> String = { "Autonomia stimata $it da carica piena" }
    override val estimateNow: (String, Int) -> String = { h, p -> "$h con la carica attuale ($p%)" }
    override val estimateBreakdown: (String, String, String, String) -> String = { tot, base, dsp, snd ->
        "Consumo medio $tot mA: scheda e Bluetooth $base · display $dsp · cicalino $snd"
    }
    override val estimateMeasured = "Base misurata su questo braccialetto durante l'uso."
    override val estimateTheory = "Stima teorica: dopo 20 minuti di uso si corregge col consumo misurato."
    override val copyToOther = "Copia sull'altro braccialetto"
    override val strokes = "Colpi"
    override val strokeName: (Int) -> String = { listOf("Dritto", "Rovescio", "Servizio", "Volée").getOrElse(it) { "?" } }
    override val strokeAbbr: (Int) -> String = { listOf("D", "R", "S", "V").getOrElse(it) { "?" } }
    override val strokeOther = "Non riconosciuti"
    override val strokeRecognition = "Riconoscimento colpi"
    override val strokeRecognitionHint = "Il braccialetto riconosce dritto, rovescio, servizio e volée di chi lo indossa. Il sensore di movimento acceso consuma un po' di più."
    override val strokeOnBand = "Mostra il colpo sul braccialetto"
    override val strokeOnBandHint = "Per un attimo, solo se il display non mostra altro."
    override val strokeCalibration = "Calibrazione"
    override val strokeCalibrationHint = "Indossa il braccialetto come in partita, tocca Calibra e fai 5-10 colpi di quel tipo, con una pausa tra uno e l'altro. Gli esempi restano nel braccialetto."
    override val calibrate = "Calibra"
    override val calibrateStop = "Fine"
    override val undoExample = "Annulla l'ultimo"
    override val clearExamples = "Cancella gli esempi"
    override val strokesReady = "Pronto: riconosce i colpi calibrati."
    override val strokesNotReady = "Servono almeno 3 esempi per 2 colpi."
    override val strokesFirmwareOld = "Per riconoscere i colpi carica il firmware TSM_Band 2.4."
    override val wristSpeed = "Velocità del polso"
    override val maxShort = "max"
    override val strokesPerPoint = "Colpi per punto"
    override val rallyAverage = "media"
    override val rallyLongest = "più lungo"
    override val rallyShort = "brevi"
    override val rallyMedium = "medi"
    override val rallyLong = "lunghi"
    override val tabSummary = "Riassunto"
    override val tabStats = "Statistiche"
    override val tabChronology = "Cronologia"
    override val periodMatch = "Partita"
    override val periodSet: (Int) -> String = { "Set $it" }
    override val statsHint = "Calcolate dai punti segnati nell'app e, coi braccialetti, dai colpi. Ace, doppi falli, prime di servizio ed errori non si possono sapere."
    override val statsHintDetailed = "Calcolate dai punti segnati nell'app, con ace, falli, vincenti ed errori delle statistiche dettagliate e, coi braccialetti, dai colpi. Un punto dato col tasto «Punto» (o da braccialetti e telecomandi) conta senza dettaglio."
    override val statServe = "Servizio"
    override val statReturn = "Risposta"
    override val statPoints = "Punti"
    override val statGames = "Game"
    override val statServicePoints = "Punti vinti al servizio"
    override val statServiceGames = "Game vinti al servizio"
    override val statBreakSaved = "Palle break salvate"
    override val statReturnPoints = "Punti vinti in risposta"
    override val statReturnGames = "Game vinti in risposta"
    override val statBreakWon = "Palle break vinte"
    override val statTotalPoints = "Totale punti vinti"
    override val statStreak = "Punti di fila (max)"
    override val statLast10 = "Ultimi 10 punti"
    override val statMatchPointsSaved = "Match point annullati"
    override val statTotalGames = "Totale game vinti"
    override val statGamePointsWon = "Palle game trasformate"
    override val statSetPointsWon = "Set point trasformati"
    override val statMatchPointsWon = "Match point trasformati"
    override val statLoveGames = "Game vinti a zero"
    override val statBestGameRun = "Game di fila (max)"
    override val statSetsFromBreakDown = "Set vinti da sotto di un break"
    override val statTimes = "Tempi"
    override val statSetDurations = "Durata dei set"
    override val statLongestGame = "Game più lungo"
    override val longestGameValue: (String, Int) -> String = { t, n -> "$t ($n punti)" }
    override val statAces = "Ace"
    override val statDoubleFaults = "Doppi falli"
    override val statFirstServeIn = "Prime di servizio in campo"
    override val statFirstServeWon = "Punti vinti con la prima"
    override val statSecondServeWon = "Punti vinti con la seconda"
    override val statWinners = "Vincenti"
    override val statErrors = "Errori"
    override val statUnforcedErrors = "Errori gratuiti"
    override val statForcedErrors = "Errori forzati"
    override val detailAskOutcome = "Com'è finito il punto?"
    override val detailAskErrorType = "Errore gratuito o forzato?"
    override val detailUnforced = "Gratuito"
    override val detailForced = "Forzato"
    override val detailWinnerOf: (String) -> String = { x -> "Vincente $x" }
    override val detailErrorOf: (String) -> String = { x -> "Errore $x" }
    override val trendTitle = "Andamento"
    override val trendHint = "Punti vinti partita per partita (ultime 12; piena = partita vinta, linea = 50%)."
    override val trendPointsAvg: (Int) -> String = { n -> "Punti vinti in media: $n%" }
    override val trendDetailTitle: (Int) -> String = { n -> "Medie per partita ($n con statistiche dettagliate)" }
    override val detailedStats = "Statistiche dettagliate"
    override val detailedStatsHint = "Per chi segna da bordo campo: al posto dei due tasti grandi ci sono ace, fallo e, per ciascun giocatore, vincente, errore e punto. Servono per ace, doppi falli, prime di servizio, vincenti ed errori."
    override val btnAce = "Ace"
    override val btnFault = "Fallo"
    override val btnDoubleFault = "Doppio fallo"
    override val btnWinner = "Vincente"
    override val btnError = "Errore"
    override val btnPoint = "Punto"
    override val firstServe = "prima"
    override val secondServe = "seconda"
    override val serveOf: (String) -> String = { "servizio di $it" }
    override val statStrokesTotal = "Colpi totali"
    override val statAvgWristSpeed = "Velocità media del polso"
    override val serveLost = "Servizio perso"
    override val markerBreak = "PB"
    override val markerSet = "SP"
    override val markerMatch = "MP"
    override val chronoGame = "GAME"
    override val chronoBreak = "BREAK"
    override val chronoSet = "SET"
    override val chronoMatch = "PARTITA"
    override val chronoTiebreak = "Tie-break"
    override val powerOff = "Spegni"
    override val bandPowerOffTitle = "Spegnere il braccialetto?"
    override val bandPowerOffText: (String) -> String = { "$it si spegne subito. Per riaccenderlo: un clic sul tasto laterale." }
    override val languageSection = "Lingua"
    override val languageHint = "Vale per le schermate, la voce dell'arbitro, il tabellone TV e i braccialetti."
    override val audioSection = "Audio e voce"
    override val voiceCalls = "Chiamate vocali dell'arbitro"
    override val voiceFiles: (Int, Int) -> String = { n, tot -> "File generati: $n/$tot" }
    override val voiceFilesHint = "Tutto funziona senza internet con le voci installate sul telefono. Le registrazioni personalizzate (ZIP) hanno sempre la precedenza sulla sintesi vocale."
    override val generateVoice = "Genera file"
    override val generating: (Int, Int) -> String = { n, tot -> "Generazione $n/$tot…" }
    override val voiceGenerationFailed = "Generazione non completata: i file vocali di prima restano com'erano."
    override val importVoiceZip = "Importa ZIP"
    override val voiceImportFailed = "ZIP non leggibile o incompleto: nessuna registrazione è cambiata."
    override val deleteCustomVoice = "Rimuovi registrazioni"
    override val deleteCustomConfirmTitle = "Rimuovere le registrazioni?"
    override val deleteCustomConfirmText: (Int) -> String = { n -> "Le registrazioni personalizzate in italiano ($n) vengono cancellate dal telefono. Per riaverle bisogna importare di nuovo lo ZIP." }
    override val ttsEngine = "Motore sintesi vocale"
    override val engineDefault = "Predefinito del telefono"
    override val ttsVoice = "Voce"
    override val voiceAuto = "Automatica"
    override val voiceName: (String) -> String = { "Voce $it" }
    override val online = "online"
    override val offline = "offline"
    override val voiceNet = "serve internet"
    override val voiceLocal = "sul telefono"
    override val voiceStandard = "Voce standard"
    override val voiceFilesMode = "Usa file audio pre-generati"
    override val voiceFilesModeHint = "Di norma ogni chiamata è letta in un'unica frase (più naturale). Attivalo per usare i file generati, ad esempio per portarti offline una voce online."
    override val customRecordings: (Int, Int) -> String = { n, tot -> "Registrazioni personalizzate: $n/$tot" }
    override val voiceReadme: (String, String) -> String = { langs, formats ->
        "TENNIS SCORE MANAGER - FILE VOCALI\n" +
            "Metti le registrazioni in voice/<lingua>/ ($langs) con il nome della chiave.\n" +
            "Formati: $formats. I nomi dei giocatori sono sempre letti dal TTS.\n" +
            "La cartella tts/ contiene i file generati dall'app: le tue registrazioni hanno la precedenza."
    }
    override val voiceReadmeKey = "CHIAVE"
    override val testVoice = "Prova voce"
    override val stopVoiceTest = "Ferma la prova"
    override val ttsMissing = "Voce italiana della sintesi vocale non installata sul telefono."
    override val installVoice = "Installa voce"
    override val ttsEngineError = "Sintesi vocale non disponibile: controlla il motore in Impostazioni di Android."
    override val openTtsSettings = "Apri impostazioni"
    override val formatSection = "Formato partita"
    override val formatBestOfThree = "3 set · tie-break a 7"
    override val formatBestOfThreeHint = "Al meglio dei tre set, tie-break sul 6-6 in ogni set."
    override val formatMatchTiebreak = "2 set + super tie-break a 10"
    override val formatMatchTiebreakHint = "Sull'1-1 il terzo set è un match tie-break a 10 punti (2 di scarto)."
    override val formatBestOfFive = "5 set · tie-break a 7"
    override val formatBestOfFiveHint = "Al meglio dei cinque set, tie-break sul 6-6 in ogni set."
    override val formatProSet = "Pro set"
    override val formatProSetHint = "Un solo set a 8 o 10 game con 2 di scarto, tie-break sull'8-8 o sul 10-10."
    override val formatMatchTiebreakOnly = "Solo super tie-break a 10"
    override val formatMatchTiebreakOnlyHint = "La partita è un unico match tie-break a 10 punti (2 di scarto)."
    override val gamesPerSetTitle = "Game per set"
    override val gamesShort = "4 game (set brevi)"
    override val gamesShortHint = "Set brevi: vince il set chi arriva a 4 game con 2 di scarto; tie-break sul 4-4."
    override val setTiebreak = "Tie-break nei set"
    override val labelShortSets = "set a 4 game"
    override val labelTiebreak7 = "tie-break a 7"
    override val labelNoTiebreak = "senza tie-break"
    override val gamesN: (Int) -> String = { "$it game" }
    override val setTiebreakHint: (Int) -> String = { "Tie-break a 7 quando i game sono $it pari. Spento, il set continua finché uno non ha 2 game di scarto." }
    override val labelSets: (Int) -> String = { "$it set" }
    override val labelProSet: (Int) -> String = { "pro set a $it" }
    override val noAd = "No-Ad (punto decisivo)"
    override val noAdHint = "Sul 40-40 si gioca un solo punto: chi lo vince vince il game."
    override val goldenPoint = "Golden point"
    override val goldenPointHint = "Punto d'oro: sul 40-40 si gioca un solo punto e chi lo vince vince il game. Toglilo per giocare ai vantaggi."
    override val starPoint = "Star point"
    override val starPointHint = "Regola FIP dal 2026: sul 40-40 si giocano al massimo due vantaggi; alla terza parità un solo punto decide il game. Spenti golden point e star point si gioca ai vantaggi."
    override val coinToss = "Sorteggio (Coin Toss)"
    override val tossCoin = "Lancia la moneta"
    override val tossWinner: (String) -> String = { "Vince il sorteggio: $it" }
    override val tossHint = "Chi vince sceglie: servizio, risposta o campo. Imposta qui la scelta."
    override val serving = "Al servizio"
    override val courtSides = "Lati del campo"
    override val umpireView = "Vista dal giudice di sedia"
    override val swapSides = "Inverti lati"
    override val firstServerOf: (String) -> String = { "Serve per primo ($it)" }
    override val left = "Sinistra"
    override val right = "Destra"
    override val net = "RETE"
    override val umpireChair = "Giudice di sedia"

    override val locationDialogTitle = "Abilita la posizione"
    override val locationDialogText = "Se non abiliti la posizione non potrai averla nei dati riepilogativi della partita."
    override val continueWithout = "Continua senza"
    override val addressLookup = "Cerca l'indirizzo del campo"
    override val addressLookupHint = "Nel riepilogo, accanto alle coordinate. Usa il servizio di geocodifica del telefono: con i servizi Google le coordinate vengono inviate a Google."
    override val bandsRequiredTitle = "Bluetooth e posizione obbligatori"
    override val bandsRequiredText = "Per usare i braccialetti devi attivare il Bluetooth, concedere il permesso di posizione e tenere attiva la posizione."
    override val bandsMissingTitle = "Braccialetti non associati"
    override val bandsMissingText: (List<String>) -> String = {
        (if (it.size > 1) "Mancano i braccialetti per: " else "Manca il braccialetto per: ") + it.joinToString(", ") + ". Continuare lo stesso?"
    }
    override val remotesMissingTitle = "Telecomandi non associati"
    override val remotesMissingText: (List<String>) -> String = {
        (if (it.size > 1) "Mancano i telecomandi per: " else "Manca il telecomando per: ") + it.joinToString(", ") + ". Continuare lo stesso?"
    }
    override val continueAnyway = "Continua"
    override val cancel = "Annulla"

    override val startMatch = "INIZIO PARTITA"
    override val startHint = "Premi il pulsante per iniziare"
    override val startHintBands = "Premi il pulsante oppure il tasto grande di un braccialetto"
    override val startHintRemotes = "Premi il pulsante oppure un telecomando"
    override val startButton = "Inizia partita"
    override val resumeSaved = "Riprendi partita sospesa"
    override val noSavedMatches = "Nessuna partita sospesa salvata."
    override val savedMatchesTitle = "Partite sospese"
    override val delete = "Elimina"
    override val deleteSavedTitle = "Eliminare la partita sospesa?"
    override val deleteSavedText: (String) -> String = { "La partita $it non si potrà più riprendere." }
    override val vs = "vs"

    override val matchTime = "Match Time"
    override val setsHeader = "SET"
    override val gamesHeader = "GAME"
    override val undoPoint = "Annulla punto"
    override val lockScreen = "Blocca schermo"
    override val lockedTitle = "Schermo bloccato"
    override val unlockHint = "Tieni premuto il lucchetto per sbloccare. Braccialetti e telecomandi continuano a funzionare."
    override val suspend = "Sospendi"
    override val resume = "Riprendi"
    override val audioOn = "Audio acceso"
    override val audioOff = "Audio spento"
    override val onServe = "Al servizio"
    override val sunMode = "Al sole"
    override val newMatch = "Nuova partita"
    override val suspendedOverlay = "PARTITA SOSPESA"
    override val endDialogTitle = "Gioco, set, partita"
    override val endDialogText: (String, String, Boolean) -> String = { name, score, team -> "${if (team) "Vincono" else "Vince"} $name\n$score" }
    override val matchConcluded = "Partita conclusa"
    override val undoLastPoint = "Annulla ultimo punto"
    override val retireButton = "Ritiro"
    override val retireTitle = "Chi si ritira?"
    override val retireHint = "La partita finisce col punteggio attuale e vince l'avversario. Potrai annullare prima di confermare."
    override val retireUndo = "Annulla il ritiro"
    override val retireCall: (String) -> String = { "$it si ritira" }
    override val retireBy: (String) -> String = { "Ritiro di $it" }
    override val umpireButton = "Arbitro"
    override val penaltyCode = "Violazione di condotta"
    override val penaltyTime = "Violazione di tempo"
    override val penaltyHint = "Condotta: 1° avvertimento, 2° punto all'avversario, poi un game. Tempo: 1° avvertimento, poi chi serve perde il servizio e chi risponde il punto. Annulla lo toglie."
    override val penaltyWho = "A chi va il richiamo?"
    override val penaltyOutWarning = "Avvertimento"
    override val penaltyOutPoint = "Punto all'avversario"
    override val penaltyOutGame = "Game all'avversario"
    override val penaltyOutServe = "Perde il servizio"
    override val penaltyUndone = "Richiamo annullato"
    override val penaltyList = "Richiami"
    override val penaltyWarnCode: (String) -> String = { "Violazione di condotta, avvertimento a $it" }
    override val penaltyWarnTime: (String) -> String = { "Violazione di tempo, avvertimento a $it" }
    override val penaltyPoint: (String) -> String = { "Penalità di un punto a $it" }
    override val penaltyGame: (String) -> String = { "Penalità di un game a $it" }
    override val penaltyServe: (String) -> String = { "Violazione di tempo, $it perde il servizio" }
    override val penaltyCount: (Int, Int) -> String = { c, t -> "condotta $c · tempo $t" }
    override val retireUndone = "Ritiro annullato"
    override val undoShort = "Annulla"
    override val disqualifyButton = "Squalifica"
    override val disqualifyTitle = "Chi viene squalificato?"
    override val disqualifyHint = "Dopo i game di penalità, o per un fatto grave, l'arbitro può squalificare: la partita finisce col punteggio attuale e vince l'avversario."
    override val disqualifyUndo = "Annulla la squalifica"
    override val disqualifyUndone = "Squalifica annullata"
    override val ctDisqualified = "squal."
    override val ctDisqualifiedLong = "Vinta per squalifica"
    override val breakMedical = "Medical timeout (3 minuti)"
    override val breakToilet = "Bagno o cambio d'abiti (5 minuti)"
    override val breakWho = "Chi chiede la pausa?"
    override val breakUndone = "Pausa annullata"
    override val breakList = "Pause"
    override val warmupButton = "Riscaldamento (5 minuti)"
    override val ctNoShow = "doppio w.o."
    override val ctNoShowLong = "Doppio w.o.: non si presenta nessuno dei due"
    override val tmWalkoverUs = "W.o. a nostro favore"
    override val tmWalkoverThem = "W.o. a loro favore"
    override val tvMedical = "MEDICAL TIMEOUT"
    override val tvToilet = "PAUSA"
    override val tvWarmup = "RISCALDAMENTO"
    override val disqualifyCall: (String) -> String = { "Squalifica: $it" }
    override val disqualifyBy: (String) -> String = { "Squalifica di $it" }
    override val breakMedicalCall: (String) -> String = { "Medical timeout per $it" }
    override val breakToiletCall: (String) -> String = { "Pausa per $it" }
    override val breakCount: (Int, Int) -> String = { m, t -> "medical $m · bagno $t" }
    override val serverFixButton = "Correggi chi serve"
    override val serverFixWho = "Chi deve servire adesso? Il punteggio resta com'è: i punti giocati valgono."
    override val endsFixButton = "Correggi i lati del campo"
    override val endsFixed = "Lati del campo scambiati"
    override val fixUndone = "Correzione annullata"
    override val serverFixed: (String) -> String = { "Ora serve $it" }
    override val scoreSetButton = "Imposta punteggio"
    override val scoreSetHint = "Per una partita iniziata senza l'app, o da rimettere in pari col campo: si continua da qui. Quei punti non entrano nelle statistiche."
    override val scoreSetDone = "Set finiti"
    override val scoreSetAdd = "Aggiungi un set"
    override val scoreSetGames = "Game del set in corso"
    override val scoreSetPoints = "Punti del game"
    override val scoreSetTbPoints = "Punti del tie-break"
    override val scoreSetServer = "Chi serve adesso"
    override val scoreSetBad = "Questo punteggio non si può giocare con le regole della partita."
    override val scoreSetApplied = "Punteggio impostato"
    override val receiveOrderButton = "Ordine di risposta"
    override val receiveSet = "Ordine di risposta impostato"
    override val shotOutAsk = "25 secondi passati: violazione di tempo?"
    override val newBalls = "Cambio palle"
    override val newBallsHint = "Dopo i primi game e poi ogni tot, come stabilito dal torneo: l'app lo ricorda all'arbitro. Se tocca all'inizio di un tie-break, si rimanda al secondo game del set dopo."
    override val newBallsOff = "No"
    override val newBallsAnim = "Animazione del cambio palle"
    override val newBallsAnimHint = "Sul telefono e sul tabellone TV, a ogni cambio palle."
    override val newBallsCall = "Palle nuove"
    override val newBallsPreview = "Prova l'animazione"
    override val noteButton = "Aggiungi una nota"
    override val noteHint = "es. pioggia, partita interrotta per 20 minuti"
    override val noteAdded = "Nota aggiunta: la trovi nel riepilogo"
    override val receiveWho: (String) -> String = { "Chi risponde da destra (parità) in $it?" }
    override val receiving: (String) -> String = { "Risponde $it" }
    override val tdNewsBooked = "Ha prenotato"
    override val tdNewsCancelled = "Ha disdetto"
    override val tdNewsReadAll = "Segna tutte come lette"
    override val tdNewsRead = "Letta"
    override val tdNewsHint = "Tocca un messaggio per aprire il planning di quel giorno."
    override val tdNewsTitle: (Int) -> String = { if (it == 1) "1 novità dalle prenotazioni online" else "$it novità dalle prenotazioni online" }
    override val tdNotifyOn = "Avvisami anche sul PC"
    override val tdNotifyHint = "Una notifica del browser quando un giocatore prenota o disdice, anche con la pagina in un'altra scheda (lasciala aperta)."
    override val tdNotifyBlocked = "Il browser non mostra notifiche per questa pagina: le novità si vedono qui, accanto a Oggi e nel titolo della scheda."
    override val srvCopyLink = "Copia il link"
    override val srvLinkCopied = "Link copiato"
    override val srvSendWhatsApp = "Manda con WhatsApp"
    override val srvSendEmail = "Manda per email"
    override val srvSendHint = "Si apre il messaggio già scritto: lo mandi tu."
    override val srvRevoked = "Non prenota più online"
    override val srvChkTitle = "Controlli"
    override val srvChkPaired = "Telefono abbinato al server"
    override val srvChkLocal = "Il server risponde nella rete del circolo"
    override val srvChkLocalNo = "Non risponde: il telefono è sullo stesso Wi-Fi del server, e il server è acceso? Fuori dal circolo è normale."
    override val srvChkSync = "Planning inviato al server"
    override val srvChkSyncNo = "Non ancora: tocca Invia ora."
    override val srvChkOpen = "Prenotazioni online aperte"
    override val srvChkOpenNo = "Spente: i giocatori vedono il planning ma non prenotano."
    override val srvChkCourts = "Campi prenotabili online"
    override val srvChkCourtsAll = "tutti"
    override val srvChkPublic = "Indirizzo da internet"
    override val srvChkPublicNo = "Manca: gli inviti funzionano solo nella rete del circolo. Accendi l'accesso da internet qui sotto."
    override val srvChkRemote = "Il server risponde da internet"
    override val srvChkRemoteNo = "Non risponde: l'accesso da internet è spento, o il server non ha internet."
    override val srvChkAlerts = "Avvisi delle prenotazioni sul telefono"
    override val srvChkAlertsNo = "Spenti (facoltativo)."
    override val srvChkAgain = "Ricontrolla"
    override val srvChkChecking = "Controllo…"
    override val srvInviteLocalOnly = "Senza indirizzo da internet questo invito funziona solo con il Wi-Fi del circolo."
    override val srvPinSet = "Ha scelto un PIN: rientra da solo con numero e PIN."
    override val srvPinReset = "Azzera il PIN"
    override val srvPinResetDone = "PIN azzerato: il socio rientra con un nuovo invito e se ne sceglie un altro."
    override val pbAddClub = "Aggiungi un circolo"
    override val pbAddCancel = "Annulla"
    override val pbPinTitle = "Rientra da solo con numero e PIN"
    override val pbPinHint = "Scegli un PIN: se cambi telefono o esci, rientri da solo, senza chiedere un nuovo invito."
    override val pbPinPhone = "Il tuo numero di telefono"
    override val pbPinPin = "PIN (da 4 a 8 cifre)"
    override val pbPinPin2 = "Ripeti il PIN"
    override val pbPinSave = "Salva il PIN"
    override val pbPinSaved = "PIN salvato: d'ora in poi rientri con numero e PIN."
    override val pbPinChange = "Cambia PIN"
    override val pbPinMismatch = "I due PIN sono diversi."
    override val pbLoginTitle = "Hai già un PIN?"
    override val pbLoginText = "Entra con il tuo numero di telefono e il PIN."
    override val pbLoginClub = "Indirizzo del circolo o vecchio link d'invito"
    override val pbLoginGo = "Entra con il PIN"
    override val pbPinActive: (String) -> String = { "Rientri con il numero che finisce per $it e il tuo PIN." }
    override val pbErrLogin = "Numero o PIN sbagliati."
    override val pbErrPinReset = "Troppi tentativi: il PIN non vale più. Chiedi alla segreteria un nuovo invito."
    override val pbErrPhoneTaken = "Questo numero è già usato da un altro giocatore: chiedi alla segreteria."
    override val pbErrPinFormat = "Il PIN deve avere da 4 a 8 cifre."
    override val pbErrPhone = "Scrivi il numero di telefono completo."
    override val pbPinRequiredTitle = "Ultimo passo: scegli il tuo PIN"
    override val pbPinRequiredText = "Ti serve per rientrare da solo se cambi telefono o esci: così non devi chiedere un nuovo invito. Si fa una volta sola."
    override val pbPinSaveTip = "Se il telefono ti propone di salvarlo nel gestore delle password, accetta. Se no, scrivilo in un posto sicuro."
    override val pbSeekAlertNew = "Nuovo annuncio: cerco compagno"
    override val pbNewsHint = "Tocca un annuncio per aprirlo in Compagni e rispondere."
    override val pbSeekAlerts = "Avvisami dei nuovi annunci"
    override val pbSeekAlertsHint = "Una notifica quando qualcuno del circolo cerca un compagno. Spenta, gli annunci si vedono lo stesso qui e in Gioca."
    override val pbNewsTitle: (Int) -> String = { if (it == 1) "1 novità dal circolo" else "$it novità dal circolo" }
    override val pbOffline = "Il server del circolo non risponde: riprova tra poco. Si riaccende da solo appena torna."
    override val pbOfflineShort = "Server del circolo non raggiungibile"
    override val pbRetry = "Riprova"
    override val pbHaveInvite = "Ho un invito del circolo"
    override val pbHaveInviteHint = "Se il circolo ha il server TSM"
    override val pbCachedMine = "Le tue prenotazioni, dall'ultimo controllo"
    override val pbSomeOffline: (String) -> String = { "Non risponde: $it" }
    override val pbChat = "Chat"
    override val pbChatSend = "Invia"
    override val pbChatYou = "Tu"
    override val pbChatNone = "Ancora nessun messaggio."
    override val pbChatPlaceholder = "Scrivi un messaggio…"
    override val pbBoardTitle = "Bacheca del circolo"
    override val pbBoardRead = "Leggi"
    override val pbBoardHint = "Qui scrive la segreteria del circolo."
    override val pbChatNew = "Nuovo messaggio: cerco compagno"
    override val pbErrChat = "Questa chat è solo per chi partecipa all'annuncio."
    override val pbErrChatMany = "Stai scrivendo troppo: aspetta qualche minuto."
    override val srvBoard = "Bacheca del circolo"
    override val srvBoardHint = "Un avviso per tutti i giocatori: arriva con una notifica. I messaggi restano 30 giorni. Tieni premuto un messaggio per toglierlo."
    override val srvChats = "Chat e segnalazioni"
    override val srvChatsHint = "La chat del circolo, quelle di Cerco compagno e i messaggi privati che i soci hanno segnalato (solo quelli): togli quelli fuori luogo. Tieni premuto un messaggio per toglierlo."
    override val srvChatDelete = "Togli"
    override val srvChatsNone = "Nessuna chat."
    override val pbBoardUnread: (Int) -> String = { if (it == 1) "1 messaggio da leggere in bacheca" else "$it messaggi da leggere in bacheca" }
    override val pbTabChat = "Chat"
    override val pbClubChat = "Chat del circolo"
    override val pbClubChatHint = "Qui leggono e scrivono tutti i soci collegati. Siate gentili: la segreteria può togliere i messaggi, e con la bandierina segnali quelli fuori luogo."
    override val pbClubChatAlerts = "Notifiche della chat del circolo"
    override val pbClubChatAlertsHint = "Spente: i messaggi li leggi qui quando vuoi."
    override val pbDmOpen = "Possono scrivermi i soci"
    override val pbDmOpenHint = "Acceso: compari nell'elenco e gli altri soci possono scriverti. Spento: non compari, ma puoi scrivere tu a chi l'ha acceso."
    override val pbDmHint = "Lo leggete solo voi due. Se un messaggio non va, segnalalo con la bandierina: solo allora lo vede la segreteria."
    override val pbDmWrite = "Scrivi a un socio"
    override val pbDmNobody = "Ancora nessun socio ha acceso «Possono scrivermi i soci»."
    override val pbDmNone = "Nessuna conversazione."
    override val pbDmNew = "Messaggio da un socio"
    override val pbBlock = "Blocca"
    override val pbUnblock: (String) -> String = { "Sblocca $it" }
    override val pbBlockedList = "Bloccati"
    override val pbBlockAsk: (String) -> String = { "Bloccare $it? Non potrà più scriverti e non leggerai più i suoi messaggi, neanche nella chat del circolo." }
    override val pbReport = "Segnala"
    override val pbReported = "Segnalato alla segreteria"
    override val pbErrUserBlocked = "Non puoi scrivere a questo socio."
    override val pbErrDmClosed = "Questo socio non riceve messaggi privati."
    override val pbClubUnread: (Int) -> String = { if (it == 1) "1 messaggio nuovo nella chat del circolo" else "$it messaggi nuovi nella chat del circolo" }
    override val pbDmFrom: (String) -> String = { "Messaggio da $it" }
    override val pbClubEntryHint = "Scrivi a tutti i soci del circolo"
    override val pbYesterday = "Ieri"
    override val pbMsgEdit = "Modifica"
    override val pbMsgDelete = "Elimina"
    override val pbMsgEdited = "modificato"
    override val pbMsgEditing = "Modifica del messaggio"
    override val pbMsgDeleteAsk = "Eliminare il messaggio? Per tutti resterà «Messaggio eliminato»."
    override val pbErrEditLate = "Un messaggio si può modificare solo nei primi 15 minuti."
    override val pbMsgDeletedMine = "Hai eliminato il messaggio"
    override val pbMsgDeletedBy: (String) -> String = { "$it ha eliminato il messaggio" }
    override val serveOrderTitle: (Int) -> String = { "Ordine di servizio · set $it" }
    override val whoServesFirst: (String) -> String = { "Chi serve per primo in $it?" }
    override val confirm = "Conferma"
    override val exit = "Esci"
    override val exitConfirmText = "La partita resta salvata tra le partite sospese e potrai riprenderla."
    override val exitConfirmBands = "I braccialetti vengono spenti."

    override val msgChangeEnds = "CAMBIO CAMPO"
    override val msgTiebreak = "TIE-BREAK"
    override val msgMatchTiebreak = "SUPER TIE-BREAK"
    override val msgSetWon: (String) -> String = { "SET $it" }
    override val msgSetPoint = "SET POINT"
    override val msgMatchPoint = "MATCH POINT"
    override val msgBreakPoint = "PALLA BREAK"
    override val msgDecidingPoint = "PUNTO DECISIVO"
    override val msgPointUndone = "PUNTO ANNULLATO"
    override val msgSecondServe = "SECONDA DI SERVIZIO"
    override val msgFaultUndone = "FALLO ANNULLATO"
    override val msgSuspended = "PARTITA SOSPESA"
    override val msgResumed = "PARTITA RIPRESA"
    override val msgBandConnected: (String) -> String = { "BRACCIALETTO $it CONNESSO" }
    override val msgBandLost: (String) -> String = { "BRACCIALETTO $it DISCONNESSO" }
    override val msgRemoteConnected: (String) -> String = { "TELECOMANDO $it COLLEGATO" }
    override val msgRemoteLost: (String) -> String = { "TELECOMANDO $it SCOLLEGATO" }
    override val msgBandOff: (String, Int?) -> String = { n, why ->
        "BRACCIALETTO $n SPENTO" + when (why) {
            BandProtocol.OFF_IDLE -> " (INATTIVO)"
            BandProtocol.OFF_BATTERY -> " (BATTERIA SCARICA)"
            BandProtocol.OFF_TIMEOUT -> " (NESSUN TELEFONO)"
            else -> ""
        }
    }
    override val msgBandBatteryLow: (String, Int) -> String = { n, p -> "BRACCIALETTO $n: BATTERIA $p%" }
    override val bandBatteryLow = "BATTERIA BASSA"
    override val autonomy: (String) -> String = { "autonomia ~$it" }
    override val bandsBattery = "Batteria braccialetti"

    override val notifChannel = "Partita in corso"
    override val notifText: (Boolean, Boolean) -> String = { bands, tv ->
        "Partita in corso · " + when {
            bands && tv -> "braccialetti e tabellone TV attivi"
            tv -> "tabellone TV attivo"
            else -> "braccialetti attivi"
        }
    }
    override val notifTvOnly = "Tabellone TV attivo"

    override val bandPaired = "ASSOCIATO A"
    override val bandPlay = "GIOCO"
    override val bandChangeEnds = "CAMBIO CAMPO"
    override val bandTiebreak = "TIE-BREAK"
    override val bandSet = "SET"
    override val bandSuspended = "SOSPESA"
    override val bandGameSetMatch = "GAME SET MATCH"
    override val bandMatchOver = "FINE PARTITA"
    override val bandAppClosed = "APP CHIUSA"
    override val bandOffFromApp = "SPEGNIMENTO"

    override val summaryTitle = "Partita conclusa"
    override val winner = "Vincitore"
    override val duration = "Durata"
    override val startTime = "Inizio"
    override val endTime = "Fine"
    override val date = "Data"
    override val club = "Circolo"
    override val court = "Campo"
    override val place = "Luogo"
    override val placeUnavailable = "Posizione non disponibile"
    override val openMap = "Apri nella mappa"
    override val format = "Formato"
    override val pointsWon = "Punti vinti"
    override val gamesWon = "Game vinti"
    override val result = "Risultato"
    override val saveHistory = "Salva file"
    override val historyTitle = "Storico"
    override val historySubtitle = "Partite finite salvate su questo telefono"
    override val historyImport = "Importa"
    override val historyMatches = "Partite"
    override val historyPlayers = "Giocatori"
    override val historyEmpty = "Ancora nessuna partita finita. Ogni partita conclusa entra qui da sola; con «Importa» aggiungi quelle salvate come JSON su un altro telefono."
    override val historyPlayersEmpty = "I giocatori compaiono qui quando finisci una partita coi loro nomi scritti in Nuova partita."
    override val historyRecord: (Int, Int) -> String = { w, l -> "Vinte $w · perse $l" }
    override val historyHeadToHead = "Scontri diretti"
    override val historyDeleteTitle = "Eliminare la partita?"
    override val historyDeleteText = "La partita sparisce dallo storico di questo telefono. I file già salvati o condivisi restano."
    override val historyImported: (Int, Int) -> String = { d, o -> "Importate: $d nello storico, $o tra le partite sospese" }
    override val historyImportFailed = "Nessuna partita importata: scegli i file JSON salvati dall'app."
    override val transferTitle = "Trasferisci"
    override val transferHint = "Sposta storico e partite sospese su un altro telefono con un codice QR. I due telefoni devono essere sulla stessa rete Wi-Fi, oppure uno collegato all'hotspot dell'altro. Su quello nuovo le partite si aggiungono a quelle che ha già."
    override val transferSend = "Invia"
    override val transferReceive = "Ricevi"
    override val transferShowQr = "Sull'altro telefono apri Storico › Trasferisci › Ricevi e inquadra questo codice. Lascia aperta questa finestra finché non ha finito."
    override val transferSent = "Inviato all'altro telefono. Puoi chiudere."
    override val transferClose = "Chiudi"
    override val transferScanPrompt = "Inquadra il codice dell'altro telefono"
    override val transferNoNetwork = "Questo telefono non è su una rete Wi-Fi o un hotspot: collega i due telefoni alla stessa rete e riprova."
    override val transferBadCode = "Questo non è un codice di Tennis Score Manager."
    override val transferFailed = "Trasferimento non riuscito: i due telefoni sono sulla stessa rete? Sull'altro la finestra col codice deve restare aperta."
    override val transferEmpty = "L'altro telefono non ha partite da inviare."
    override val photoHint = "La foto resta su questo telefono e si ritrova dal nome del giocatore; passa a un altro telefono col trasferimento dello storico."
    override val photoChange = "Cambia foto"
    override val photoRemove = "Togli foto"
    override val photoNeedsName = "Scrivi prima il nome del giocatore: la foto si ritrova dal nome."
    override val photoError = "Non riesco a leggere questa foto."
    override val matchPhotosTitle = "Foto della partita"
    override val matchPhotosHint = "Fino a 10 foto ricordo: restano su questo telefono, finiscono nel PDF e passano all'altro telefono col trasferimento."
    override val addPhotos = "Aggiungi foto"
    override val takePhoto = "Scatta"
    override val matchPhotosFull = "Ci sono già 10 foto per questa partita."
    override val matchNotesTitle = "Note"
    override val ratingTitle = "Rating TSM"
    override val ratingHint = "Calcolato sul telefono dalle partite finite dello storico: sale quando vinci, di più contro chi ha un rating più alto e con un punteggio netto. Nel doppio conta la media della coppia. Le amichevoli non contano."
    override val ratingProvisional: (Int) -> String = { "provvisorio: ancora $it partite" }
    override val ratingCalc: (Int) -> String = { if (it == 1) "rating in calcolo: ancora 1 partita" else "rating in calcolo: ancora $it partite" }
    override val ratingMatches: (Int, Int) -> String = { a, b -> "$a partite, $b vinte" }
    override val ratingLast: (String) -> String = { "Ultima partita: $it" }
    override val ratingRanking = "Classifica TSM"
    override val ratingNone = "Ancora nessuna partita che conti per il rating."
    override val ratingFriendly = "Amichevole"
    override val ratingFriendlyHint = "Non conta per il rating TSM"
    override val ratingInMatch = "Rating TSM dopo questa partita"
    override val ratingNotCounted = "Questa partita non conta per il rating TSM."
    override val ratingShowAll = "Mostra tutti"
    override val ratingShowLess = "Mostra meno"
    override val rematchTitle = "Rivincita"
    override val rematchHint = "Proponi un'altra partita: l'invito pronto da mandare su WhatsApp o dove preferisci, la data in calendario e la stessa partita pronta in Nuova partita."
    override val rematchAsk = "Rivincita?"
    override val rematchVersus = "contro"
    override val rematchLast: (String, String) -> String = { a, b -> "Ultima volta: $a per $b" }
    override val rematchWhen = "Quando"
    override val rematchPlace = "Dove"
    override val rematchNote = "Nota (facoltativa)"
    override val rematchNoteHint = "es. campo già prenotato, porto io le palline"
    override val rematchSend = "Manda l'invito"
    override val rematchCalendar = "Metti in calendario"
    override val rematchPrepare = "Prepara la partita"
    override val rematchEvent: (String) -> String = { "Rivincita: $it" }
    override val rematchNoCalendar = "Nessuna app di calendario su questo telefono."
    override val rematchPreview = "Il messaggio"
    override val serveStart = "Inizia"
    override val serveNoBand = "Nessun braccialetto collegato: segna dentro e fuori coi tasti sullo schermo."
    override val serveBandOk: (String) -> String = { "Braccialetto $it: tasto grande dentro, tasto piccolo fuori, tasto grande tenuto premuto annulla" }
    override val serveSideDeuce = "Destra"
    override val serveSideAd = "Sinistra"
    override val serveFirst = "Prima"
    override val serveSecond = "Seconda"
    override val serveTargetT = "Al T"
    override val serveTargetBody = "Al corpo"
    override val serveTargetWide = "Esterno"
    override val serveTargetNone = "Nessuno"
    override val serveIn = "Dentro"
    override val serveOut = "Fuori"
    override val serveUndo = "Annulla l'ultimo"
    override val serveSayIn: (Int, Int) -> String = { a, b -> "Dentro. $a su $b" }
    override val serveSayOut: (Int, Int) -> String = { a, b -> "Fuori. $a su $b dentro" }
    override val serveSayUndo = "Annullato"
    override val serveWaiting = "Servi: il braccialetto riconosce il servizio"
    override val serveDetected = "Servizio riconosciuto: dentro o fuori?"
    override val serveEnd = "Fine"
    override val serveSummary = "Riepilogo dell'allenamento"
    override val serveCountLine: (Int, Int) -> String = { a, b -> "$a su $b dentro" }
    override val serveBySide = "Per lato"
    override val serveByKind = "Prima e seconda"
    override val serveByTarget = "Per bersaglio"
    override val serveWrist: (Int, Int) -> String = { a, b -> "Polso: in media $a °/s sui servizi dentro, $b °/s su quelli fuori" }
    override val servePlayAll = "Rivedi tutti"
    override val servePlayIn = "Rivedi solo i dentro"
    override val servePlayOut = "Rivedi solo i fuori"
    override val serveSessions = "Sessioni"
    override val serveDelete = "Elimina"
    override val serveDeleteAsk = "Eliminare la sessione e le sue clip?"
    override val servePlaceTitle = "Dove mettere il telefono"
    override val servePlaceText = "• A fianco di chi serve, dal lato del braccio che colpisce (a destra per un destro), a 3-4 m di distanza, all'altezza della linea di fondo o mezzo metro dietro.\n• Obiettivo a 1-1,2 m da terra, telefono in orizzontale e dritto, puntato su chi serve.\n• Nell'inquadratura ci deve stare tutta la persona, dai piedi alla racchetta in alto (circa 2,7 m): se la testa della racchetta esce, allontana il telefono o usa il grandangolo.\n• Per vedere anche dove va la palla: 3-4 m dietro chi serve, un po' di lato, a 1,5-2 m d'altezza.\n• Mai davanti a chi serve né sulla traiettoria della palla."
    override val servePlaceShow = "Dove mettere il telefono?"
    override val serveNoClips = "Nessuna clip: senza telecamera si contano solo dentro e fuori."
    override val servePlaceServer = "chi serve"
    override val servePlacePhone = "telefono"
    override val servePlaceAlt = "in alternativa"
    override val poseTitle = "Analisi del movimento"
    override val poseHint = "L'app trova la posizione del corpo nelle clip, tutto sul telefono, e misura tre momenti: caricamento, ginocchia più piegate e impatto. Sono stime da un video di lato: valgono soprattutto per confrontare i tuoi servizi dentro con quelli fuori."
    override val poseAnalyzeAll = "Analizza i servizi"
    override val poseAnalyzing: (Int, Int) -> String = { a, b -> "Analisi del servizio $a di $b…" }
    override val poseNoBody = "Corpo non riconosciuto: inquadra tutta la persona, di lato, con buona luce."
    override val poseUnreliable = "Misure poco sicure: il corpo si vede male"
    override val poseTrophy = "Caricamento"
    override val poseKnee = "Ginocchia"
    override val poseContact = "Impatto"
    override val poseKneeMetric = "Ginocchio più piegato"
    override val poseElbowMetric = "Gomito all'impatto"
    override val poseHeightMetric = "Altezza dell'impatto"
    override val poseTossMetric = "Braccio del lancio (dalla verticale)"
    override val poseTiltMetric = "Spalle al caricamento"
    override val poseTimingMetric = "Dal caricamento all'impatto"
    override val poseHeightValue: (String) -> String = { "$it × la statura" }
    override val poseInVsOut = "Dentro e fuori a confronto"
    override val poseServe: (Int) -> String = { "Servizio $it" }
    override val poseNoClip = "Senza clip"
    override val poseDone = "Analisi finita"
    override val poseModelTitle = "Modello per riconoscere il corpo"
    override val poseModelHint = "Per l'analisi serve il modello MoveNet di Google (7 MB, licenza Apache 2.0). Si scarica una volta sola dalla pagina del progetto su GitHub e resta sul telefono; le clip non lasciano mai il telefono."
    override val poseModelDownload = "Scarica il modello (7 MB)"
    override val poseModelDownloading: (Int) -> String = { "Download del modello… $it%" }
    override val poseModelFailed = "Download non riuscito: controlla la connessione e riprova."
    override val poseModelBad = "Il file scaricato non è quello atteso e non è stato usato: riprova più tardi."
    override val poseModelDelete = "Elimina il modello (7 MB)"
    override val poseUnsupported = "L'analisi del movimento non è disponibile su questo dispositivo (processore x86)."
    override val poseWatch = "Guarda il video con lo scheletro"
    override val poseManyPeople: (Int) -> String = { "$it persone nell'inquadratura: seguito chi colpisce (controlla nelle immagini)." }
    override val poseZoomHint = "Tocca un'immagine per ingrandirla; due dita per lo zoom, doppio tocco per tornare normale."
    override val poseRedo = "Rifai l'analisi"
    override val strokeTrainingTitle = "Allenamento dei colpi"
    override val moreHelp = "Aiuto"
    override val moreHelpHint = "Come si usa ogni funzione"
    override val helpSearch = "Cerca nella guida"
    override val helpNoResults = "Nessun risultato: prova con un'altra parola."
    override val helpNext = "Sezione dopo"
    override val helpRead = "Leggi il capitolo"
    override val trainRecOn = "Riconoscimento colpi acceso: la clip parte dal colpo"
    override val trainRecStarting = "Accendo il riconoscimento dei colpi…"
    override val trainRecOldFw = "Firmware senza riconoscimento dei colpi (serve la 2.4): l'istante del colpo si stima dal tasto"
    override val trainPause = "Pausa"
    override val trainResume = "Riprendi"
    override val trainPaused = "In pausa: telecamera spenta, i tasti non segnano. Tasto grande o Riprendi per continuare."
    override val trainAutoPaused = "Pausa automatica dopo 5 minuti senza colpi: tasto grande, Riprendi o un colpo per continuare."
    override val trainMemory: (Int, String) -> String = { n, mb -> "Memoria attiva · si salvano solo i colpi segnati · $n clip, $mb" }
    override val trainSayPaused = "Allenamento in pausa"
    override val trainSayAutoPaused = "Nessun colpo da cinque minuti: allenamento in pausa"
    override val trainSayResumed = "Si riprende"
    override val trainBandPaused = "Pausa"
    override val trainBandResume = "Il tasto grande riprende"
    override val trainBandGo = "Si riprende"
    override val trainWho = "Chi si allena"
    override val trainNoStudent = "Nessun allievo"
    override val trainChange = "Cambia"
    override val studentsTitle = "Allievi"
    override val studentsHint = "Allenamenti, partite e note"
    override val studentNew = "Nuovo allievo"
    override val studentEdit = "Modifica"
    override val studentName = "Nome (come nelle partite)"
    override val studentHand = "Mano"
    override val handRight = "Destro"
    override val handLeft = "Mancino"
    override val studentManage = "Gestisci"
    override val studentNone = "Ancora nessun allievo: aggiungine uno, poi sceglilo in Allenati prima di toccare Inizia."
    override val studentStrokes = "Colpi"
    override val studentStrokesNone = "Ancora nessun allenamento: scegli l'allievo in Allenati e tocca Inizia."
    override val studentMovement = "Movimento: ultima sessione analizzata e quella prima"
    override val studentMovementNone = "Analizza le clip di una sessione (Analisi del movimento) per vedere le misure."
    override val studentMatches = "Partite"
    override val studentMatchesNone = "Nessuna partita nello storico con questo nome."
    override val studentWon = "Vinta"
    override val studentLost = "Persa"
    override val studentNotes = "Note dell'allenatore"
    override val studentNotesHint = "Cosa lavorare, obiettivi, sensazioni…"
    override val studentTrainNow = "Allena i colpi"
    override val studentDelete = "Togli l'allievo"
    override val studentPhotoHint = "Tocca per la foto: la stessa delle partite."
    override val studentSessions: (Int) -> String = { n -> if (n == 1) "1 sessione" else "$n sessioni" }
    override val studentLast: (String) -> String = { "ultima: $it" }
    override val studentShots: (Int) -> String = { n -> if (n == 1) "1 colpo" else "$n colpi" }
    override val studentWonLost: (Int, Int) -> String = { w, l -> "$w vinte, $l perse" }
    override val studentDeleteAsk: (String) -> String = { "Togliere $it dagli allievi? Le sue sessioni restano, senza allievo." }
    override val studentRacket = "Racchetta"
    override val studentRacketPick = "Scegli la sua racchetta"
    override val studentPurge = "Cancella il giocatore e i suoi dati"
    override val studentPurgeConfirm = "Cancella tutto"
    override val studentPurgeAsk: (String, Int) -> String = { name, n -> "Cancellare $name e tutti i suoi dati da questo telefono? Si cancellano le sue $n sessioni con video e analisi, le note e la foto; la racchetta resta ma non è più sua. Le partite nello storico restano (ci sono anche gli avversari). Non si può annullare." }
    override val playerMatchesHint: (Int, String) -> String = { n, d -> if (n == 1) "1 partita, $d" else "$n partite, l'ultima $d" }
    override val studentPickExisting = "Tocca il giocatore se è lui: le sue partite sono già nel database."
    override val studentFromExisting = "Allievo dal database dei giocatori: con le sue partite."
    override val playersTitle = "Giocatori"
    override val playersHint = "Unisci i doppioni, separa gli omonimi"
    override val playersSearch = "Cerca"
    override val playersNone = "Ancora nessun giocatore: si aggiungono da soli con le partite."
    override val playerTwin = "omonimo"
    override val playerStudentToggle = "Allievo"
    override val playerStudentToggleHint = "Compare tra gli Allievi (ruolo Allenatore) e in Chi si allena"
    override val playerMerge = "Unisci con un altro giocatore"
    override val playerMergeHint = "La stessa persona scritta in due modi o creata due volte: le sue partite e sessioni passano a questo giocatore."
    override val playerSplit = "Separa un omonimo"
    override val questionTitle = "Chi è?"
    override val questionNo = "No, un'altra persona"
    override val playerMergeAsk: (String, String) -> String = { a, b -> "Unire $a a $b? Le partite e le sessioni di $a diventano di $b. Non si può annullare." }
    override val playerSplitHint: (String) -> String = { "Spunta le partite che sono di un'altra persona di nome $it: diventeranno di un giocatore nuovo." }
    override val playerSplitDo: (Int) -> String = { n -> if (n == 1) "Sposta 1 partita" else "Sposta $n partite" }
    override val questionText: (String) -> String = { "$it arriva da un altro telefono insieme alle partite. È uno dei tuoi?" }
    override val questionYes: (String) -> String = { "Sì, è $it" }
    override val playerNewTitle = "Nuovo giocatore"
    override val playerFirstName = "Nome *"
    override val playerLastName = "Cognome *"
    override val playerNickname = "Soprannome (facoltativo)"
    override val playerNameRule = "Nome e cognome sono obbligatori. In partita, sul tabellone e nella voce si usa il soprannome se c'è, sennò nome e cognome."
    override val playerIncomplete = "da completare"
    override val playerComplete = "Completa nome e cognome"
    override val playerTwinWarning: (String) -> String = { "C'è già un $it: se è lui sceglilo sopra, se è un'altra persona va bene così." }
    override val meWho = "Chi sei?"
    override val meNew = "Sono nuovo"
    override val meIsYou = "Sei tu"
    override val meThisIsMe = "Sono io"
    override val dataTitle = "Backup e dati"
    override val dataHint = "Backup, ripristino e cancellazione"
    override val dataBackup = "Backup"
    override val dataBackupHint = "Un file ZIP con partite, giocatori, allievi, sessioni dei colpi con le analisi, racchette, allenamenti, tornei, foto, impostazioni e registrazioni della voce. Salvalo dove vuoi (anche su un PC o in una chiavetta): nessun cloud."
    override val dataVideosHint = "Le clip dei colpi, la moviola e gli highlights: il file diventa grande."
    override val dataBackupDo = "Crea il backup"
    override val dataBackupDone = "Backup salvato."
    override val dataBackupFailed = "Il backup non è riuscito: controlla lo spazio libero e riprova."
    override val dataBusy = "Un momento…"
    override val dataRestore = "Ripristina"
    override val dataRestoreHint = "Rimette i dati di un backup su questo telefono, anche nuovo. Sostituisce tutto quello che c'è adesso: se ti serve, prima fai un backup."
    override val dataRestoreDo = "Ripristina"
    override val dataRestoreDone = "Ripristino fatto. L'app ora si chiude: riaprila e ritrovi i dati del backup."
    override val dataNotBackup = "Questo file non è un backup di Tennis Score Manager (o è rovinato): non è cambiato niente."
    override val dataWipe = "Cancella tutti i dati"
    override val dataWipeHint = "Partite, giocatori, allievi, sessioni, note, racchette, foto e impostazioni: l'app torna come appena installata. I file che hai salvato tu in Documenti e i video della galleria restano."
    override val dataWipeVideos = "Anche i video"
    override val dataWipeVideosHint = "Le clip dei colpi, la moviola e gli highlights dell'app."
    override val dataWipeAsk = "Cancellare tutti i dati dell'app da questo telefono? Se ti servono, prima fai un backup."
    override val dataWipeAsk2 = "Sicuro? Non si può annullare."
    override val dataWipeConfirm = "Cancella tutto"
    override val dataWipeDone = "Fatto. L'app ora si chiude: riaprendola riparte da capo."
    override val dataVideos: (Int) -> String = { mb -> "Includi i video ($mb MB)" }
    override val dataRestoreAsk: (String, String, Boolean) -> String = { date, app, videos -> "Backup del $date (app $app" + (if (videos) ", con i video" else ", senza video") + "). Sostituisce tutti i dati di adesso: se ti servono, prima fai un backup." }
    override val tabTournaments = "Tornei"
    override val roleCoach = "Allenatore"
    override val roleClub = "Circolo"
    override val roleSwitch = "Cambia ruolo"
    override val roleYouHint = "Giochi: segnapunti, allenamenti, video, progressi, racchette e le prenotazioni al tuo circolo."
    override val roleCoachHint = "I tuoi allievi: allenamenti dei colpi, esercizi, agenda delle lezioni, pacchetti, report e note; con Partita con… li fai giocare tra loro."
    override val roleClubHint = "La segreteria: oggi, planning dei campi, soci e quote, scuola tennis, tornei e squadre."
    override val rolesTitle = "Ruolo"
    override val rolesHint = "Scegli un ruolo solo: l'app mostra le sue funzioni e nient'altro. Puoi cambiarlo quando vuoi dalle Impostazioni: i dati restano tutti."
    override val clubNoName = "Il circolo"
    override val clubNoCourts = "Tocca per scrivere nome e campi"
    override val clubCourtsLabel = "Campi (uno per riga)"
    override val clubCourtsHint = "Es. Campo 1, Campo 2, Centrale: si toccano in Nuova partita e servono a tornei e tabelloni."
    override val backupDueTitle = "È ora di fare un backup"
    override val backupReminder = "Promemoria del backup"
    override val backupReminderHint = "Ogni 30 giorni, nella prima schermata, ti ricorda di salvare un backup."
    override val onbRolesTitle = "Chi usa l'app?"
    override val onbTodayHint = "Si cambia quando vuoi dal pulsante in alto a destra: i dati restano."
    override val onbTaskClub = "Gestire un circolo"
    override val onbTaskCoach = "Seguire i miei allievi"
    override val onbTaskPlay = "Segnare una partita"
    override val onbToday = "Cosa vuoi fare oggi?"
    override val onbClubTitle = "Il tuo circolo"
    override val onbPrivacyTitle = "I tuoi dati"
    override val onbPrivacyText = "Partite, giocatori, video e note restano su questo telefono: nessun account, nessun server. Se segui allievi (anche minorenni), chiedi il loro consenso a riprenderli e a tenerne i dati; li puoi cancellare quando vuoi. Ogni giorno l'app ne fa una copia in Documenti; ogni tanto mettine una anche fuori dal telefono (Altro › Impostazioni › Backup e dati)."
    override val backupDueHint: (String?) -> String = { last -> if (last == null) "Non hai ancora mai salvato un backup: tocca per farlo." else "Ultimo backup: $last. Tocca per farne uno nuovo." }
    override val drillsTitle = "Esercizi"
    override val drillsHint = "Esercizi guidati: un colpo e i passi in fila (es. 20 dritti incrociati, poi 20 lungolinea)"

    // TSM Arena
    override val arenaHint = "Tennis sulla TV col braccialetto"
    override val arenaNow = "Partita sulla TV"
    override val arenaPause = "Pausa"
    override val arenaResume = "Riprendi"
    override val arenaRestart = "Nuova partita"
    override val arenaRestartAsk = "Ricominciare da zero? La partita in corso si perde."
    override val arenaVolume = "Volume sulla TV"
    override val arenaNowHint = "La pausa si mette anche col tasto piccolo del braccialetto o col tasto play/pausa del telecomando della TV."
    override val arenaPlayers = "Giocatori"
    override val arenaVsCpu = "Contro il telefono"
    override val arenaTwoPlayers = "Due giocatori"
    override val arenaYou = "Tu"
    override val arenaBandReady = "Braccialetto collegato"
    override val arenaBandMissing = "Braccialetto non collegato (Dispositivi)"
    override val arenaBandOld = "Braccialetto da aggiornare al firmware 2.5"
    override val arenaTv = "Sulla TV"
    override val arenaTvHint = "Apri l'indirizzo nel browser della TV (o inquadra il QR) sulla stessa rete o sull'hotspot di questo telefono. Premi OK una volta sulla pagina per sentire l'audio."
    override val arenaScreens: (Int) -> String = { n: Int -> "TV collegate: $n" }
    override val arenaHowTo = "Braccialetto sul polso della racchetta, spazio intorno a te: fai uno swing o premi il tasto grande per iniziare. Il tasto piccolo mette in pausa."
    override val arenaMatch = "Partita"
    override val arenaLevel = "Livello"
    override val arenaEasy = "Facile"
    override val arenaNormal = "Normale"
    override val arenaHard = "Difficile"
    override val arenaGames = "Game per vincere"
    override val arenaStrict = "Conta solo il colpo giusto"
    override val arenaStrictHint = "Un dritto al posto del rovescio (o il contrario) è punto perso. Lo riconosce la taratura dei colpi di Arena o, senza, la calibrazione dei colpi del braccialetto."
    override val arenaVoice = "Voce dell'arbitro"
    override val arenaTvLag = "Ritardo della TV"
    override val arenaLagLow = "Basso"
    override val arenaLagMedium = "Medio"
    override val arenaLagHigh = "Alto"
    override val arenaTvLagHint = "Se colpisci sempre in ritardo anche quando ti sembra giusto, alza il valore. Basso per monitor e TV in modalità gioco."
    override val arenaPreview = "Prova sul telefono"
    override val arenaGraphics = "Grafica"
    override val arenaGfx2d = "2D"
    override val arenaGfxLow = "3D semplice"
    override val arenaGfxReal = "3D realistica"
    override val arenaGfxHint = "Se la TV va a scatti, il gioco passa da solo a una grafica più leggera (realistica, poi semplice, poi 2D)."
    override val arenaWrist = "Colpi col polso"
    override val arenaSpin = "Effetto col polso"
    override val arenaSpinHint = "Colpo dal basso verso l'alto: la palla parte col top (passa alta sopra la rete e rimbalza alta). Dall'alto verso il basso: col back (bassa e più lenta)."
    override val arenaWristAim = "Direzione col polso"
    override val arenaWristAimHint = "Dopo la taratura è il gesto a decidere se la palla va incrociata o lungolinea, e il tempo la sposta solo un po'. Senza taratura decide il tempo."
    override val arenaAimCalibrate = "Taratura"
    override val arenaAimForget = "Togli"
    override val arenaAimNone = "Direzione non tarata"
    override val arenaAimWeak = "Incrociato e lungolinea si somigliano: rifai la taratura con gesti più diversi."
    override val arenaWristOld = "Per l'effetto e la direzione col polso serve il firmware 2.6 sul braccialetto."
    override val arenaAimPartial = "Taratura incompleta: servono almeno 3 colpi incrociati e 3 lungolinea dello stesso colpo. Rifalla fino in fondo almeno per il dritto."
    override val arenaMoveCamera = "Fotocamera"
    override val arenaMoveFront = "Davanti"
    override val arenaMoveBack = "Dietro, più larga"
    override val arenaMoveFrontHint = "Vedi l'anteprima sul telefono. Il telefono può stare in verticale o in orizzontale: in orizzontale inquadra molto più in largo."
    override val arenaMoveBackHint = "Inquadra di più (usa il grandangolo, se c'è), ma lo schermo guarda la TV: sistemalo con l'anteprima e poi giralo. Meglio in orizzontale."
    override val arenaModeMatch = "Partita"
    override val arenaModeDrill = "Lanciapalle"
    override val arenaDrillHint = "Al posto della partita, una macchina lancia una serie di palle da colpire: niente punteggio, alla fine la TV dice quante ne hai colpite, quante in campo e quante a segno."
    override val arenaDrillKind = "Esercizio"
    override val arenaDrillBalls = "Palle"
    override val arenaDrillPace = "Ritmo"
    override val arenaDrillTarget = "Bersaglio"
    override val arenaDrillTargetHint = "Con un bersaglio la TV dice prima di ogni palla dove mandarla; conta a segno se rimbalza in quella metà campo, oltre metà del campo del servizio."
    override val arenaDrillKinds = listOf("Dritti", "Rovesci", "Alternati", "A caso")
    override val arenaDrillPaces = listOf("Lento", "Medio", "Veloce")
    override val arenaDrillTargets = listOf("Dove vuoi", "Incrociato", "Lungolinea", "Alternati")
    override val arenaMove = "Spostamenti"
    override val arenaMoveAuto = "Automatici"
    override val arenaMoveAided = "Aiutati"
    override val arenaMoveOwn = "Solo tuoi"
    override val arenaMoveHint = "Automatici: l'avatar corre da solo verso la palla. Aiutati: ti segue mentre ti sposti davanti alla TV, e vicino alla palla si mette al posto giusto. Solo tuoi: va dove sei tu, e se non arrivi in tempo il colpo è debole o non c'è."
    override val arenaMoveTwo = "Gli spostamenti con la fotocamera ci sono solo nella partita contro il telefono."
    override val arenaMoveSetup = "Appoggia il telefono sotto la TV (meglio in orizzontale) rivolto verso di te. I bordi dell'inquadratura sono le righe laterali del campo: mettiti alla distanza in cui l'immagine copre lo spazio che hai per muoverti, con tutto il corpo dentro. Il centro dell'immagine è il centro del campo; per spostarlo dove sei adesso premi la freccia su del telecomando della TV."
    override val arenaMoveModel = "Serve il riconoscimento del corpo (5 MB, si scarica una volta sola; poi funziona senza internet e l'immagine non lascia il telefono)."
    override val arenaMoveDownload = "Scarica"
    override val arenaMoveDlFail = "Scaricamento non riuscito: riprova."
    override val arenaMoveNoCamera = "Serve il permesso di usare la fotocamera."
    override val arenaMoveAllow = "Consenti"
    override val arenaMoveNotSeen = "Non ti vedo: mettiti tutto nell'inquadratura."
    override val arenaMoveSlow = "Il telefono va piano: l'avatar ti seguirà un po' in ritardo."
    override val arenaMoveFlip = "Inverti destra e sinistra"
    override val arenaMoveFlipHint = "Se ti sposti a destra e l'avatar va a sinistra."
    override val arenaMoveUnsupported = "Questo telefono non può usare il riconoscimento del corpo."
    override val arenaMoveStart = "Avvia la fotocamera"
    override val arenaMoveSeen: (Int) -> String = { n: Int -> "Ti vedo · $n immagini al secondo" }
    override val arenaMoveDownloading: (Int) -> String = { n: Int -> "Scaricamento… $n%" }
    override val arenaCalTitle = "Taratura dei colpi"
    override val arenaCalIntro = "Per decidere la direzione col polso, Arena impara come fai i tuoi colpi: 4 gesti, 4 colpi ciascuno. Ci vogliono circa due minuti, una volta sola per ogni giocatore."
    override val arenaCalStart = "Inizia"
    override val arenaCalSkip = "Gioca senza direzione col polso"
    override val arenaCalUndo = "Rifai l'ultimo"
    override val arenaCalCancel = "Annulla"
    override val arenaCalShotHint = "Fai il colpo come se mandassi la palla dove indica la freccia."
    override val arenaCalDoneTitle = "Taratura finita"
    override val arenaCalRedo = "Rifai"
    override val arenaCalPlay = "Gioca"
    override val arenaCalNeeded = "Prima di giocare serve la taratura dei colpi"
    override val arenaCalNeededHint = "Con la direzione col polso accesa, Arena parte solo dopo la taratura di chi gioca. Se non vuoi farla, gioca senza: la direzione la decide il tempo."
    override val arenaCalTips = listOf("Braccialetto ben stretto, sul polso della racchetta, come quando giochi.", "Racchetta in mano, senza palla, con spazio intorno.", "Prima di ogni colpo fermati mezzo secondo in posizione di attesa.", "Fai il colpo vero, alla tua velocità: a ogni colpo preso il telefono suona e vibra.")
    override val arenaCalQuality = listOf("Da rifare: i due gesti si somigliano", "Così così", "Buona")
    override val arenaCalStrokes = listOf("Dritto", "Rovescio")
    override val arenaCalStepOf: (Int, Int) -> String = { a: Int, b: Int -> "Gesto $a di $b" }
    override val arenaAimStep: (Int) -> String = { g: Int -> listOf("Dritto incrociato", "Dritto lungolinea", "Rovescio incrociato", "Rovescio lungolinea").getOrElse(g) { "" } }
    override val arenaAimDone: (Boolean, Boolean) -> String = { fore: Boolean, back: Boolean -> if (fore && back) "Tarato: dritto e rovescio" else if (fore) "Tarato: dritto" else "Tarato: rovescio" }
    override val arenaAimShots: (Int, Int) -> String = { a: Int, b: Int -> "Colpo $a di $b" }
    override val drillNew = "Nuovo esercizio"
    override val drillsNone = "Ancora nessun esercizio."
    override val drillName = "Nome dell'esercizio"
    override val drillAddStep = "Aggiungi un passo"
    override val drillDelete = "Elimina l'esercizio"
    override val drillThen = ", poi "
    override val drillChoose = "Esercizio"
    override val drillFree = "Libero (nessun esercizio)"
    override val drillSayDone = "Esercizio finito"
    override val drillBandNext = "Prossimo"
    override val drillFinished = "Esercizio finito"
    override val drillStep: (Int) -> String = { "Passo $it" }
    override val drillShots: (Int) -> String = { n -> if (n == 1) "1 colpo" else "$n colpi" }
    override val drillDeleteAsk: (String) -> String = { "Eliminare l'esercizio $it? Le sessioni fatte restano." }
    override val drillSayNext: (String) -> String = { "Ora $it" }
    override val drillStepOf: (Int, Int) -> String = { i, n -> "Passo $i di $n" }
    override val drillTemplateName: (Int) -> String = { listOf("Dritto: incrociati e lungolinea", "Rovescio: incrociati e lungolinea", "Servizio: al T ed esterno, da destra e da sinistra", "Volée: di dritto e di rovescio").getOrElse(it) { "?" } }
    override val drillSession: (String) -> String = { "Esercizio: $it" }
    override val reportTitle = "Report per l'allievo"
    override val reportHint = "Colpi con la percentuale dentro e l'andamento, il movimento, un colpo dentro e uno fuori con le immagini, le partite e le tue note. Lo mandi su WhatsApp o dove vuoi."
    override val report30 = "Ultimi 30 giorni"
    override val reportAll = "Tutto"
    override val reportEmpty = "Ancora niente da raccontare in questo periodo."
    override val reportExamples = "Colpi d'esempio"
    override val reportShotIn = "colpo dentro"
    override val reportShotOut = "colpo fuori"
    override val reportPdf = "PDF completo"
    override val reportImage = "Immagine per WhatsApp"
    override val reportFailed = "Il report non è riuscito: riprova."
    override val reportPeriod: (String, String) -> String = { a, b -> "dal $a al $b" }
    override val reportCoach: (String) -> String = { "allenatore: $it" }
    override val compareWith = "Confronta con un altro colpo"
    override val comparePick = "Con quale colpo?"
    override val compareNone = "Nessun altro colpo di questo tipo analizzato e con il video."
    override val compareOverlay = "Sovrapponi"
    override val compareThisSession = "questa sessione"
    override val membersTitle = "Soci"
    override val membersHint = "Tessere, certificati e contatti"
    override val membersNone = "Ancora nessun socio: aggiungilo con Nuovo socio."
    override val membersNew = "Nuovo socio"
    override val membersAll = "Tutti"
    override val membersTodo = "Da sistemare"
    override val membersPickTitle = "Chi si iscrive?"
    override val membersPickHint = "Scegli un giocatore che c'è già o creane uno nuovo."
    override val membersNewPlayer = "Giocatore nuovo"
    override val memberSection = "Socio del circolo"
    override val memberEnroll = "Iscrivi come socio"
    override val memberEdit = "Dati del socio"
    override val memberRemove = "Togli dai soci"
    override val memberPhone = "Telefono"
    override val memberEmail = "Email"
    override val memberBirth = "Data di nascita"
    override val memberSince = "Socio dal"
    override val memberNumber = "Tessera del circolo"
    override val memberFitpNumber = "Tessera FITP"
    override val memberFitpYear = "Anno della tessera FITP"
    override val memberFitpAgonist = "Agonista"
    override val memberFitpNonAgonist = "Non agonista"
    override val memberFitpOther = "Altro"
    override val memberRankingLabel = "Classifica FITP"
    override val memberRanking = "Classifica FITP (es. 4.1)"
    override val memberMedical = "Certificato medico"
    override val memberMedicalAgonistic = "Agonistico"
    override val memberMedicalNon = "Non agonistico"
    override val memberMedicalUntil = "Scade il"
    override val memberMedicalNote = "Si tengono solo il tipo e la scadenza: il certificato resta nel suo fascicolo."
    override val memberPrivacy = "Consenso al trattamento dei dati"
    override val memberPhotos = "Consenso a foto e video"
    override val memberGuardian = "Genitore o tutore"
    override val memberGuardianPhone = "Telefono del genitore"
    override val memberMinor = "Minorenne: servono il genitore e il suo telefono."
    override val memberNotSet = "non impostata"
    override val memberOk = "in regola"
    override val memberYes = "Sì"
    override val issueNoPrivacy = "manca il consenso privacy"
    override val issueNoMedical = "manca il certificato medico"
    override val issueMedicalExpired = "certificato scaduto"
    override val issueNoGuardian = "mancano i dati del genitore"
    override val issueNoContact = "nessun contatto"
    override val membersCount: (Int, Int) -> String = { n, todo -> "$n ${if (n == 1) "socio" else "soci"} · $todo da sistemare" }
    override val memberRemoveAsk: (String) -> String = { "Togliere $it dai soci? Tessere, certificato e consensi si cancellano; il giocatore e le sue partite restano." }
    override val issueNoFitp: (Int) -> String = { "manca la tessera FITP $it" }
    override val issueMedicalSoon: (String) -> String = { "certificato in scadenza il $it" }
    override val memberMedicalShort: (String) -> String = { "certificato fino al $it" }
    override val paymentsTitle = "Quote e pagamenti"
    override val paymentsHint = "Chi deve, chi ha pagato, ricevute"
    override val paymentsExport = "Esporta i pagamenti (CSV)"
    override val paymentsExportHint = "Tutti i pagamenti dell'anno, con numero di ricevuta, metodo e riferimento: si apre con un foglio di calcolo, per il commercialista."
    override val paymentsCsvName = "Pagamenti"
    override val paymentsCsvHeader = "Data;Ricevuta;Nome;Descrizione;Metodo;Riferimento;Importo"
    override val feesTitle = "Quote"
    override val feesNone = "Nessuna quota: creane una con Nuova quota (es. Quota sociale 2027)."
    override val feeNew = "Nuova quota"
    override val feeName = "Nome (es. Quota sociale 2027)"
    override val feeAmount = "Importo"
    override val feeDue = "Da pagare entro"
    override val feeKindMembership = "Quota sociale"
    override val feeKindFitp = "Tessera FITP"
    override val feeKindCourse = "Corso"
    override val feeKindTournament = "Torneo"
    override val feeKindOther = "Altro"
    override val feeDelete = "Elimina la quota"
    override val feeChargeAll = "Addebita a tutti i soci"
    override val feeChargeAllDone = "Tutti i soci hanno già questa quota."
    override val dueTitle = "Da incassare"
    override val dueNone = "Nessuna quota da incassare."
    override val chargeNew = "Nuovo addebito"
    override val chargeFree = "Altro importo"
    override val chargeLabel = "Descrizione"
    override val chargePaid = "pagato"
    override val chargeUnpaid = "da pagare"
    override val chargeCancelled = "annullato"
    override val chargeCancel = "Annulla l'addebito"
    override val chargeDelete = "Elimina l'addebito"
    override val chargeDeleteAsk = "Eliminare questo addebito?"
    override val chargeCancelAsk = "Annullare l'addebito? Non si deve più; i pagamenti fatti restano nel registro."
    override val payRecord = "Registra pagamento"
    override val payAmount = "Importo pagato"
    override val payDate = "Data"
    override val payCash = "Contanti"
    override val payTransfer = "Bonifico"
    override val payPos = "POS"
    override val paySatispay = "Satispay"
    override val payOther = "Altro"
    override val payRef = "Riferimento (CRO, causale…)"
    override val payReceipt = "Ricevuta"
    override val payReceiptNow = "Ricevuta subito (PDF)"
    override val payDelete = "Annulla il pagamento"
    override val payDeleteAsk = "Annullare questo pagamento? Il numero della ricevuta non si riusa."
    override val receiptTitle = "Ricevuta"
    override val receiptNotFiscal = "Documento non fiscale"
    override val receiptReceivedFrom = "Ricevuto da"
    override val receiptFor = "Per"
    override val receiptAmount = "Importo"
    override val receiptMethod = "Metodo"
    override val receiptSignature = "Firma"
    override val moneyInvalid = "Importo non valido"
    override val paymentsIncome: (Int, String) -> String = { y, a -> "Incassato nel $y: $a" }
    override val paymentsOpen: (String, Int) -> String = { a, n -> "Da incassare: $a da $n ${if (n == 1) "persona" else "persone"}" }
    override val feeDueShort: (String) -> String = { "entro il $it" }
    override val feeChargedLine: (Int, Int) -> String = { paid, total -> "$paid pagati su $total" }
    override val feeDeleteAsk: (String) -> String = { "Eliminare la quota $it? Gli addebiti già fatti restano." }
    override val feeChargeAllAsk: (String, Int) -> String = { name, n -> "Addebitare $name a $n ${if (n == 1) "socio" else "soci"} che non ${if (n == 1) "l'ha" else "l'hanno"} ancora?" }
    override val chargePartial: (String) -> String = { "mancano $it" }
    override val chargeLate: (String) -> String = { "in ritardo: mancano $it" }
    override val payReceiptNo: (String) -> String = { "Ricevuta n. $it" }
    override val issueFeeDue: (String) -> String = { "da pagare: $it" }
    override val ctTitle = "Tornei del circolo"
    override val ctHint = "Iscrizioni, tabellone e risultati"
    override val ctNew = "Nuovo torneo"
    override val ctNone = "Nessun torneo: crealo con Nuovo torneo."
    override val ctOpen = "Iscrizioni aperte"
    override val ctRunning = "In corso"
    override val ctDone = "Conclusi"
    override val ctSocial = "Sociale"
    override val ctDoubles = "Doppio"
    override val ctSingles = "Singolare"
    override val ctFormatGroups = "Gironi + tabellone"
    override val ctFormatKnockout = "Eliminazione diretta"
    override val ctDraw = "Sorteggio"
    override val ctMakeKnockout = "Tabellone finale"
    override val ctTabEntries = "Iscritti"
    override val ctTabDraw = "Tabellone"
    override val ctTabMatches = "Partite"
    override val ctUndoDraw = "Rifai il sorteggio"
    override val ctDrawTooFew = "Servono almeno due iscritti in regola."
    override val ctPaidOnlyShort = "solo chi ha pagato"
    override val ctAddEntry = "Iscrivi"
    override val ctNoEntries = "Nessun iscritto."
    override val ctInOrder = "in regola"
    override val ctBye = "bye"
    override val ctWalkover = "w.o."
    override val ctRetired = "rit."
    override val ctNotDrawn = "Il tabellone si fa col sorteggio, dalla scheda Iscritti."
    override val ctColWon = "V"
    override val ctColSets = "Set"
    override val ctColGames = "Game"
    override val ctGroupsFirst = "Il tabellone finale si fa a gironi finiti."
    override val ctToPlay = "Da giocare"
    override val ctPlayed = "Giocate"
    override val ctWinner = "Chi ha vinto"
    override val ctScore = "Punteggio (es. 6-4 3-6 10-8)"
    override val ctWalkoverLong = "Vinta a tavolino (w.o.)"
    override val ctRetiredLong = "Ritiro durante la partita"
    override val ctWhere = "Dove e quando"
    override val ctCourt = "Campo"
    override val ctTime = "Ora"
    override val ctClearResult = "Cancella il risultato"
    override val ctEditDraw = "Modifica tabellone"
    override val ctEditDone = "Fine modifiche"
    override val ctEditHint = "Tocca un giocatore o un bye, poi l'altro posto: i due si scambiano. Quello che ha già un risultato non si sposta."
    override val ctEditGroupsHint = "Tocca due iscritti di gironi diversi: si scambiano. Chi ha già un risultato non si sposta."
    override val ctEditPicked = "Ora tocca il posto con cui scambiare."
    override val ctEditSubs = "Oppure metti al suo posto:"
    override val ctEditNo = "Non si può: un incontro resterebbe senza giocatori o ha già un risultato."
    override val ctEditFitp = "Torneo FITP: modifica solo se lo consente il giudice arbitro. Le modifiche restano segnate."
    override val ctEdited: (Int) -> String = { "Modifiche a mano al tabellone: $it" }
    override val ctSeedHint = "Testa di serie: di solito dalla classifica FITP; qui la si sceglie a mano."
    override val ctSeedAuto = "dalla classifica"
    override val ctRemoveEntry = "Ritira l'iscrizione"
    override val ctName = "Nome del torneo"
    override val ctFitpHint = "FITP: tessera agonistica dell'anno, certificato agonistico valido all'inizio e classifica nel limite."
    override val ctSocialHint = "Sociale: certificato medico valido; chi non è socio si segnala."
    override val ctCategory = "Categoria (es. Singolare maschile, Over 45)"
    override val ctGroupsCount = "Gironi"
    override val ctQualify = "Passano da ogni girone"
    override val ctStart = "Inizio"
    override val ctEnd = "Fine"
    override val ctFee = "Quota d'iscrizione (per giocatore)"
    override val ctPaidOnly = "Nel tabellone solo chi ha pagato"
    override val ctPaidOnlyHint = "Chi non ha pagato resta tra gli iscritti ma non entra nel sorteggio."
    override val ctLimit = "Classifica massima (es. 4.1; vuoto = open)"
    override val ctFitpCode = "Codice del torneo FITP"
    override val ctReferee = "Giudice arbitro"
    override val ctDelete = "Elimina il torneo"
    override val ctFinal = "Finale"
    override val ctSemi = "Semifinali"
    override val ctQuarter = "Quarti di finale"
    override val ctLast16 = "Ottavi di finale"
    override val ctLast32 = "Sedicesimi di finale"
    override val ctNotMember = "non socio"
    override val ctNoMedical = "certificato non valido"
    override val ctMedicalNotAgonistic = "certificato non agonistico"
    override val ctNoFitpCard = "manca la tessera FITP dell'anno"
    override val ctNotAgonistCard = "tessera non agonista"
    override val ctRankTooHigh = "classifica oltre il limite"
    override val ctUnpaid = "iscrizione da pagare"
    override val ctEntriesCount: (Int) -> String = { "$it ${if (it == 1) "iscritto" else "iscritti"}" }
    override val ctChampion: (String) -> String = { "Vince $it" }
    override val ctLimitShort: (String) -> String = { "lim. $it" }
    override val ctDrawAsk: (Int) -> String = { "Entrano nel sorteggio $it iscritti in regola, in ordine di classifica per le teste di serie." }
    override val ctDrawExcluded: (Int) -> String = { "$it non ${if (it == 1) "entra" else "entrano"}: non in regola (vedi Iscritti)." }
    override val ctDates: (String, String) -> String = { a, b -> if (a == b) a else "dal $a al $b" }
    override val ctFeeLine: (String) -> String = { "iscrizione $it" }
    override val ctFitpCodeLine: (String) -> String = { "codice FITP $it" }
    override val ctRefereeLine: (String) -> String = { "giudice arbitro $it" }
    override val ctGroup: (String) -> String = { "Girone $it" }
    override val ctSeedN: (Int) -> String = { "testa di serie n. $it" }
    override val ctPickPartner: (String) -> String = { "Il compagno di $it" }
    override val ctDeleteAsk: (String) -> String = { "Eliminare il torneo $it? Le iscrizioni non pagate si cancellano, i pagamenti restano nel registro." }
    override val ctFeeName: (String) -> String = { "Iscrizione $it" }
    override val ctRoundN: (Int) -> String = { "$it° turno" }
    override val ntWhenTbd = "orario da definire"
    override val ntDues = "risulta ancora da pagare:"
    override val ntMemberTodo = "per essere in regola col circolo manca:"
    override val ntMemberHow = "Passa in segreteria quando puoi. Grazie!"
    override val ntKindEntries = "Iscrizione e quota"
    override val ntKindNext = "Prossima partita (a ciascuno)"
    override val ntKindOrder = "Ordine di gioco di un giorno"
    override val ntKindDraw = "Tabellone (immagine)"
    override val ntKindFree = "Messaggio libero"
    override val ntDuesButton = "Sollecita chi deve"
    override val ntMembersButton = "Avvisa i soci"
    override val ntMembersTodo = "A chi deve sistemare qualcosa"
    override val ntMembersAll = "Messaggio a tutti i soci"
    override val ntAll = "A tutti"
    override val ntShare = "Condividi (gruppo WhatsApp, Telegram, social)"
    override val ntNoContact = "nessun contatto"
    override val ntNoApp = "Nessuna app per questo invio."
    override val ntNobody = "Nessuno da avvisare."
    override val ntText = "Testo del messaggio"
    override val ntHint = "Si apre l'app con il messaggio già scritto: controllalo e premi Invia. La spunta ricorda chi hai già avvisato."
    override val ntPickDay = "Quale giorno?"
    override val ntChoose = "Che avviso?"
    override val ntButton = "Avvisi ai partecipanti"
    override val ntSent = "avvisato"
    override val ntHello: (String) -> String = { "Ciao $it," }
    override val ntHelloParent: (String) -> String = { "Buongiorno, un avviso per $it:" }
    override val ntEntered: (String) -> String = { "l'iscrizione al torneo $it è confermata." }
    override val ntFeePaid: (String) -> String = { "Iscrizione pagata: $it." }
    override val ntFeeDue: (String) -> String = { "Iscrizione da pagare: $it, in segreteria." }
    override val ntMatch: (String, String) -> String = { r, t -> "$r di $t:" }
    override val ntTotal: (String) -> String = { "Totale: $it" }
    override val ntOrderTitle: (String, String) -> String = { t, d -> "Ordine di gioco – $t, $d" }
    override val ntOrderAll: (String) -> String = { "Partite in programma – $it" }
    override val ntDrawText: (String) -> String = { "Il tabellone di $it" }
    override val ntEntriesList: (String) -> String = { "Iscritti al torneo $it:" }
    override val ntEmailAll: (Int) -> String = { "Email a tutti in copia nascosta ($it)" }
    override val ntSmsAll: (Int) -> String = { "SMS a tutti ($it)" }
    override val ntOneByOne: (Int, Int) -> String = { done, n -> "Uno per uno ($done su $n)" }
    override val planTitle = "Planning dei campi"
    override val planHint = "Prenotazioni, lezioni e chiusure, giorno per giorno; le partite dei tornei ci sono già"
    override val planSettings = "Orari e prezzi"
    override val planDay = "Giorno"
    override val planToday = "Torna a oggi"
    override val bkNew = "Nuova prenotazione"
    override val bkDuration = "Durata"
    override val bkConflict = "Il campo è già occupato in quell'orario."
    override val bkAddPlayer = "Aggiungi giocatore"
    override val bkGuests = "Ospiti (nomi separati da virgola)"
    override val bkNote = "Nota"
    override val bkPrice = "Prezzo"
    override val bkLights = "Con le luci"
    override val bkRepeatNo = "Non si ripete"
    override val bkNotify = "Avvisa i giocatori"
    override val bkDelete = "Elimina la prenotazione"
    override val bkDeleteAsk = "Eliminare la prenotazione? Gli addebiti non pagati si tolgono."
    override val bkDeleteOne = "Solo questa"
    override val bkDeleteSeries = "Questa e le prossime della serie"
    override val planOpen = "Apertura"
    override val planClose = "Chiusura"
    override val planSlot = "Durata di una casella"
    override val planPrice = "Prezzo all'ora"
    override val planPriceLights = "Prezzo all'ora con le luci"
    override val planLightsFrom = "Luci dalle"
    override val planTournamentMinutes = "Durata di una partita di torneo"
    override val bkPlay = "Gioco"
    override val bkLesson = "Lezione"
    override val bkClosed = "Chiuso"
    override val bkOther = "Altro"
    override val bkTitle = "Prenotazione"
    override val planBusy: (Int) -> String = { "${it}h occupato" }
    override val bkSkipped: (String) -> String = { "Saltate perché il campo era occupato: $it" }
    override val bkMinutes: (Int) -> String = { if (it % 60 == 0) "${it / 60} h" else if (it > 60) "${it / 60} h ${it % 60}'" else "$it min" }
    override val bkCharge: (Int) -> String = { "Addebita ai giocatori (diviso per $it)" }
    override val bkRepeatWeeks: (Int) -> String = { "Ogni settimana per $it settimane" }
    override val bkNotice: (String) -> String = { "Prenotazione: $it" }
    override val blkTitle = "Campi non prenotabili"
    override val blkHint = "Per corsi, tornei e manutenzione: in quegli orari non si prenota (le lezioni dei corsi sì, e le partite del torneo si vedono sopra)."
    override val blkNew = "Nuovo periodo non prenotabile"
    override val blkNone = "Nessun periodo non prenotabile."
    override val blkLabel = "Nome (es. Scuola tennis, Torneo sociale)"
    override val blkCourse = "Corso"
    override val blkTournament = "Torneo"
    override val blkMaintenance = "Manutenzione"
    override val blkAllCourts = "Tutti i campi"
    override val blkFrom = "Dal"
    override val blkTo = "Al"
    override val blkDays = "Giorni"
    override val blkAllDay = "Tutto il giorno"
    override val blkStart = "Dalle"
    override val blkEnd = "Alle"
    override val blkDelete = "Elimina"
    override val blkEveryDay = "tutti i giorni"
    override val crtCovered = "coperto"
    override val crtOpen = "scoperto"
    override val crtHeating = "Riscaldamento"
    override val crtNoLightsWarn = "Questo campo non ha le luci."
    override val crtTitle = "Campi"
    override val crtClay = "Terra"
    override val crtGrass = "Erba"
    override val crtHard = "Cemento"
    override val crtLightsShort = "luci"
    override val crtHeatedShort = "riscaldato"
    override val crtLights = "Luci"
    override val crtPricesHint = "Prezzi di questo campo: vuoti = quelli generali."
    override val crtHeatingSupplement = "Supplemento riscaldamento all'ora"
    override val bkPayWhere = "Come si paga"
    override val bkPayCourt = "Al campo"
    override val blkBlocked: (String) -> String = { "Non prenotabile: $it" }
    override val blkCell: (String) -> String = { "Non prenotabile\n$it" }
    override val blkFromTournament: (String) -> String = { "Dal torneo: $it" }
    override val crtHeatingPrice: (String) -> String = { "+$it all'ora" }
    override val ntPayCourt: (String) -> String = { "Si paga al campo: $it a testa." }
    override val ntPayHow = "Puoi pagare con:"
    override val bkPayOnline = "Online"
    override val payOptionsNone = "Nessun modo di pagamento a distanza con link, IBAN o numero: aggiungilo in Quote e pagamenti › Modi di pagamento."
    override val ptTitle = "Modi di pagamento"
    override val ptHint = "Quelli che il circolo accetta, scelti da chi lo gestisce: si scelgono quando si registra un pagamento. Quelli a distanza (Satispay, PayPal, Revolut, Bancomat Pay, bonifico, un link SumUp…) con link, IBAN o numero vanno negli avvisi e nei solleciti."
    override val ptNew = "Nuovo modo di pagamento"
    override val ptName = "Nome (es. Satispay, PayPal, Bonifico)"
    override val ptDetails = "Link, IBAN o numero (facoltativo)"
    override val ptOnline = "Si paga a distanza"
    override val ptOnlineHint = "Va negli avvisi e nei solleciti, con il link, l'IBAN o il numero."
    override val ptOnlineShort = "a distanza"
    override val ptAtClub = "in segreteria"
    override val ptDelete = "Elimina"
    override val crtNew = "Nuovo campo"
    override val crtName = "Nome del campo"
    override val crtDelete = "Elimina il campo"
    override val crtExists = "C'è già un campo con questo nome."
    override val crtPhotos = "Foto"
    override val crtPhotosAfter = "Le foto si aggiungono dopo aver salvato il campo."
    override val crtPhotoAdd = "Aggiungi foto"
    override val crtPhotoRemove = "Togli la foto"
    override val blkShort = "Non prenotabili"
    override val clubNameHint = "Negli avvisi e sulle ricevute"
    override val clubCourtsElsewhere = "I campi si creano, si rinominano e si eliminano in Campi › I campi."
    override val ntPayOnline: (String) -> String = { "Si paga a distanza: $it a testa." }
    override val bkPaidWith: (String) -> String = { "Pagato: $it" }
    override val crtDeleteAsk: (String, Int) -> String = { name, n -> "Eliminare $name?" + if (n > 0) " Si cancellano anche le $n prenotazioni da oggi in poi." else "" }
    override val crtPhotosCount: (Int) -> String = { "$it foto" }
    override val tvGroupsTitle = "Gironi"
    override val ctTvShow = "Mostra sul tabellone TV"
    override val ctTvHide = "Togli dal tabellone TV"
    override val ctTvOff = "Tabellone TV spento: accendilo in Dispositivi"
    override val tvNoMatches = "Nessuna partita in programma"
    override val scTitle = "Scuola tennis"
    override val scHint = "Corsi, allievi, presenze e quote"
    override val scNew = "Nuovo corso"
    override val scNone = "Nessun corso: crealo con Nuovo corso."
    override val scSoon = "Da iniziare"
    override val scNotify = "Avvisa gli allievi"
    override val scTabStudents = "Allievi"
    override val scTabLessons = "Lezioni"
    override val scTabFees = "Quote"
    override val scAddStudent = "Aggiungi allievo"
    override val scRemoveStudent = "Togli dal corso"
    override val scNoLessons = "Nessuna lezione: aggiungi gli orari al corso."
    override val scCancelled = "annullata"
    override val scToMark = "da segnare"
    override val scPast = "Fatte"
    override val scUpcoming = "Prossime"
    override val scNoFee = "Nessuna quota per questo corso: impostala in Modifica."
    override val scMonthly = "al mese"
    override val scSeasonFee = "per la stagione"
    override val scChargeStudents = "Addebita agli allievi"
    override val scCancelLesson = "Lezione annullata"
    override val scWhoWasThere = "Chi c'era"
    override val scNotifyCancelled = "Annulla e avvisa gli allievi"
    override val scName = "Nome del corso (es. SAT Under 10 · Gruppo A)"
    override val scLevel = "Livello (es. Principianti, Agonisti)"
    override val scCoach = "Istruttore"
    override val scCoachPick = "Scegli l'istruttore dal database"
    override val scSchedule = "Orari"
    override val scAddSlot = "Aggiungi un orario"
    override val scScheduleHint = "Negli orari con un campo, quel campo diventa non prenotabile nel planning per tutta la stagione."
    override val scNoMax = "Nessun limite di posti"
    override val scFee = "Quota"
    override val scDelete = "Elimina il corso"
    override val scSeason = "stagione"
    override val scCancelledTitle = "Lezione annullata"
    override val scStudentsCount: (Int, Int) -> String = { n, max -> "$n ${if (n == 1) "allievo" else "allievi"}" + if (max > 0) " su $max" else "" }
    override val scNext: (String) -> String = { "prossima: $it" }
    override val scCoachLine: (String) -> String = { "istruttore $it" }
    override val scAttendance: (Int, Int) -> String = { p, t -> "presente $p su $t" }
    override val scPresent: (Int, Int) -> String = { p, t -> "$p su $t" }
    override val scShowAll: (Int) -> String = { "Mostra tutte ($it)" }
    override val scCharged: (Int) -> String = { "$it addebiti nuovi" }
    override val scMax: (Int) -> String = { "Al massimo $it allievi" }
    override val scDeleteAsk: (String) -> String = { "Eliminare il corso $it? I campi tornano prenotabili; le quote già addebitate restano nel registro." }
    override val scCancelledNotice: (String) -> String = { "La lezione del corso $it è annullata:" }
    override val tmTitle = "Squadre e campionati"
    override val tmHint = "Rosa, incontri e convocazioni"
    override val tmNew = "Nuova squadra"
    override val tmNone = "Nessuna squadra: creala con Nuova squadra."
    override val tmNewFixture = "Nuovo incontro"
    override val tmTabRoster = "Rosa"
    override val tmTabFixtures = "Incontri"
    override val tmAddPlayer = "Aggiungi giocatore"
    override val tmRosterEmpty = "Nessun giocatore in rosa."
    override val tmCaptain = "capitano"
    override val tmNoFixtures = "Nessun incontro: aggiungilo con Nuovo incontro."
    override val tmAvailability = "Disponibilità"
    override val tmYes = "Sì"
    override val tmMaybe = "Forse"
    override val tmNo = "No"
    override val tmAskAll = "Chiedi la disponibilità a tutti"
    override val tmCallUp = "Convocati"
    override val tmRubbers = "Partite"
    override val tmSendResult = "Manda il risultato"
    override val tmTheirs = "Avversario"
    override val tmTheirs2 = "Secondo avversario"
    override val tmScoreOurs = "Punteggio dal nostro lato (es. 6-4 3-6 10-8)"
    override val tmWeWon = "Vinta"
    override val tmTheyWon = "Persa"
    override val tmOpponent = "Squadra avversaria (es. TC Altro)"
    override val tmHome = "in casa"
    override val tmAway = "trasferta"
    override val tmPlace = "Dove si gioca"
    override val tmMeeting = "Ritrovo (ora e luogo)"
    override val tmHoldCourts = "Campi tenuti per l'incontro (non prenotabili nel planning)"
    override val tmDeleteFixture = "Elimina l'incontro"
    override val tmDeleteFixtureAsk = "Eliminare questo incontro? I campi tenuti tornano prenotabili."
    override val tmName = "Nome della squadra (es. TC Prova D1)"
    override val tmChampionship = "Campionato (es. Serie D1 maschile)"
    override val tmSeason = "Stagione"
    override val tmFitp = "Campionato FITP"
    override val tmFitpHint = "In rosa e tra i convocati si controllano tessera agonistica e certificato agonistico del giorno dell'incontro."
    override val tmSingles = "Singolari per incontro"
    override val tmDoubles = "Doppi per incontro"
    override val tmPickCaptain = "Scegli il capitano"
    override val tmDelete = "Elimina la squadra"
    override val tmOngoing = "in corso"
    override val tmWon = "vinto"
    override val tmLost = "perso"
    override val tmDraw = "pari"
    override val tmReplyYesNo = "Rispondi a questo messaggio con SÌ, NO o FORSE."
    override val tmAvailabilityTitle = "Disponibilità"
    override val tmCallUpTitle = "Convocazione"
    override val tmResultTitle = "Risultato"
    override val tmRecord: (Int, Int) -> String = { w, l -> "V $w · P $l" }
    override val tmDrawn: (Int) -> String = { "N $it" }
    override val tmPlayers: (Int) -> String = { "$it ${if (it == 1) "giocatore" else "giocatori"}" }
    override val tmMeetingLine: (String) -> String = { "Ritrovo: $it" }
    override val tmCourtsHeld: (String) -> String = { "Campi tenuti: $it" }
    override val tmAskMissing: (Int) -> String = { "Richiedi a chi non ha risposto ($it)" }
    override val tmSendCallUp: (Int) -> String = { "Manda la convocazione ($it)" }
    override val tmOurs: (Int) -> String = { if (it == 1) "Il nostro giocatore" else "I nostri due giocatori" }
    override val tmHours: (Int) -> String = { "Per $it ore" }
    override val tmCaptainLine: (String) -> String = { "Capitano: $it" }
    override val tmDeleteAsk: (String) -> String = { "Eliminare la squadra $it con i suoi incontri? I campi tenuti tornano prenotabili." }
    override val tmAskAvailability: (String) -> String = { "sei disponibile per $it?" }
    override val tmCalledUp: (String) -> String = { "sei convocato per $it." }
    override val tmSingleN: (Int) -> String = { "Singolare $it" }
    override val tmDoubleN: (Int) -> String = { "Doppio $it" }
    override val transferPickTitle = "Quali partite invii?"
    override val transferPickHint = "Scegli le partite da mandare all'altro telefono: con loro vanno le foto e le schede dei loro giocatori."
    override val transferPickAll = "Tutte"
    override val transferPickNone = "Nessuna"
    override val transferPickWeek = "Ultimi 7 giorni"
    override val transferPickPlayer = "Di un giocatore…"
    override val transferSuspended = "sospesa"
    override val transferSendN: (Int) -> String = { "Invia ($it)" }
    override val susNone = "Nessuna partita sospesa."
    override val historySuspended: (Int) -> String = { "$it ${if (it == 1) "partita sospesa" else "partite sospese"}" }
    override val historySuspendedTab = "Sospese"
    override val susDeleteN: (Int) -> String = { "Elimina ($it)" }
    override val susDeleteAsk: (Int) -> String = { "Eliminare $it partite sospese? Non si potranno più riprendere." }
    override val setupPickPlayer = "Scegli il giocatore"
    override val setupChange = "Cambia"
    override val setupNotInDb: (String) -> String = { "$it non è nel database: sceglilo dall'elenco o crealo." }
    override val playerHeight = "Altezza (cm)"
    override val playerWeight = "Peso (kg)"
    override val playerBodyHint = "Con data di nascita e sesso servono alle calorie della fascia cardio."
    override val playerClub = "Circolo di appartenenza"
    override val playerBackhand = "Rovescio"
    override val backhandOne = "1 mano"
    override val backhandTwo = "2 mani"
    override val playerAge: (Int) -> String = { "$it anni" }
    override val memberValidUntil: (String) -> String = { "fino al $it" }
    override val deskTitle = "Segreteria da PC"
    override val deskHint = "Soci, pagamenti e planning dal PC"
    override val deskIntro = "Il computer apre una pagina servita da questo telefono: i dati restano qui, cifrati durante il viaggio. Telefono e computer devono stare sulla stessa rete. Si spegne da solo dopo mezz'ora senza nessuno collegato."
    override val deskStart = "Accendi"
    override val deskShare = "Condividi l'indirizzo"
    override val deskScan = "Inquadra il QR del computer"
    override val deskScanHint = "La pagina sul computer mostra un QR: inquadralo, poi tocca Consenti."
    override val deskScanBad = "QR non valido o scaduto: aggiorna la pagina sul computer."
    override val deskStop = "Spegni"
    override val deskFailed = "Non si è acceso: riprova."
    override val deskAddress = "Scrivi questo indirizzo nel browser del computer"
    override val deskWarning = "Poi il browser se lo ricorda. Se l'avviso torna senza che tu abbia cambiato telefono o reinstallato l'app, non proseguire e confronta l'impronta qui sotto con quella del browser."
    override val deskCode = "Codice di accesso"
    override val deskCodeHint = "Se non puoi usare la fotocamera, scrivilo sul computer. Vale una volta sola e cambia ogni 5 minuti. Non dirlo a nessuno."
    override val deskNoNetwork = "Nessuna rete: collega il telefono al Wi-Fi o accendi l'hotspot."
    override val deskFingerprint = "Impronta del certificato (SHA-256), da confrontare nel browser se vuoi controllare"
    override val deskDisconnect = "Scollega il computer"
    override val deskAskTitle = "Consenti l'accesso?"
    override val deskAllow = "Consenti"
    override val deskDeny = "Rifiuta"
    override val deskNotif = "Acceso: il computer può gestire i dati del circolo"
    override val deskConnected: (String) -> String = { x -> "Collegato: $x" }
    override val deskAsk: (String) -> String = { x -> "Il computer $x ha scritto il codice giusto e potrà vedere e cambiare i dati del circolo. Sei tu?" }
    override val srvTitle = "Server del circolo"
    override val srvButtonHint = "Facoltativo: i giocatori prenotano da soli"
    override val srvIntro = "Facoltativo. Con un piccolo server al circolo (un Raspberry Pi o un vecchio PC) i giocatori invitati prenotano i campi da soli dal telefono, anche da iPhone, con le regole decise qui. Senza server tutto resta com'è: si prenota in segreteria."
    override val srvAddress = "Indirizzo del server"
    override val srvAddressHint = "Come lo scrive il server all'avvio, es. http://192.168.1.50:8080 (o https://… da internet)"
    override val srvSetupCode = "Codice di abbinamento"
    override val srvSetupHint = "Lo scrive il server all'avvio e nel file setup-code.txt. Vale una volta sola."
    override val srvPair = "Abbina"
    override val srvConnected: (String) -> String = { "Collegato a $it" }
    override val srvLastSync: (String) -> String = { "Planning inviato: $it" }
    override val srvNeverSynced = "Planning non ancora inviato"
    override val srvSyncNow = "Invia ora"
    override val srvSynced = "Planning inviato"
    override val srvUnpair = "Scollega il server"
    override val srvUnpairAsk = "Scollegare il server? I giocatori non potranno prenotare finché non lo abbini di nuovo (servirà un nuovo codice: sudo tsm-reset-admin sulla chiavetta, sudo ./reset-admin.sh nel kit). Le prenotazioni già nel planning restano."
    override val srvOpen = "Prenotazioni online aperte"
    override val srvOpenHint = "Spente: i giocatori vedono il planning ma non prenotano"
    override val srvDaysAhead = "Fin quanti giorni avanti"
    override val srvMaxFuture = "Prenotazioni per giocatore"
    override val srvMaxMinutes = "Durata massima"
    override val srvCancelHours = "Disdetta da soli fino a (ore prima)"
    override val srvNotice = "Prenota fino a (minuti prima)"
    override val srvCourts = "Campi prenotabili online"
    override val srvPayInfo = "Come si paga (lo leggono i giocatori)"
    override val srvPayLinkHint = "Con un link (PayPal.me, Satispay, banca) i giocatori hanno il tasto Paga accanto alle prenotazioni."
    override val srvPlayers: (Int) -> String = { "Giocatori collegati: $it" }
    override val srvInviteHow = "Per invitare un giocatore: apri la sua scheda e tocca Invito per prenotare online."
    override val srvInvite = "Invito per prenotare online"
    override val srvInviteHint = "Il giocatore inquadra il QR con la fotocamera (o apre il link) e prenota dalla pagina del circolo. Su iPhone: Condividi › Aggiungi alla schermata Home. Con l'app TSM: Altro › Ho un invito del circolo › Inquadra il QR."
    override val srvInviteCode: (String) -> String = { "Codice: $it" }
    override val srvInviteUntil: (String) -> String = { "Vale una volta, fino al $it" }
    override val srvShare = "Condividi il link"
    override val srvShareText: (String, String) -> String = { a, b -> "Prenota i campi di $a da qui: $b" }
    override val srvLinked: (String) -> String = { "Prenota online · ultimo accesso $it" }
    override val srvRevoke = "Togli l'accesso online"
    override val srvOnlineTag = "online"
    override val srvErrNet = "Il server non risponde: controlla l'indirizzo e che il telefono sia sulla stessa rete (o su internet)."
    override val srvErrCode = "Codice sbagliato o già usato."
    override val srvErrAuth = "Il server non riconosce più questo telefono: scollega e abbina di nuovo."
    override val srvErrNotTsm = "A quell'indirizzo non c'è un server del circolo TSM."
    override val srvErrOther: (String) -> String = { "Errore del server: $it" }
    override val srvTunnelTitle = "Accesso da internet senza toccare il router"
    override val srvTunnelHint = "I giocatori prenotano anche da casa: basta un account gratuito Tailscale, senza aprire porte."
    override val srvTunnelOn = "Attiva"
    override val srvTunnelOff = "Disattiva"
    override val srvTunnelOpen = "Apri Tailscale"
    override val srvTunnelWorking = "Il server sta preparando il collegamento: può volerci qualche minuto."
    override val srvTunnelLogin = "Apri Tailscale ed entra col tuo account (o creane uno gratuito). Poi torna qui."
    override val srvTunnelEnable = "Ultimo passo: apri Tailscale e conferma l'attivazione di Funnel. Poi torna qui."
    override val srvTunnelKey = "Per non dover rientrare ogni sei mesi: su login.tailscale.com, in Machines, scegli Disable key expiry per questo server."
    override val srvTunnelFail = "Non è andata: controlla che il server abbia internet e riprova."
    override val srvTunnelUpdate = "Per usarlo aggiorna il server: rilancia install.sh con il kit nuovo."
    override val srvTunnelReady: (String) -> String = { "Attivo: $it. Gli inviti usano questo indirizzo." }
    override val srvPublicUrl = "Indirizzo da internet (facoltativo)"
    override val srvPublicUrlHint = "es. https://tcprova.duckdns.org: lo usano gli inviti (da casa e su iPhone) e la segreteria fuori dal circolo"
    override val srvErrPairLocal = "L'abbinamento si fa solo dalla rete del circolo: usa l'indirizzo locale (http://…:8080)."
    override val pbTitle = "Prenota un campo"
    override val pbEntryJoined: (String) -> String = { "$it: campi liberi e le tue prenotazioni" }
    override val pbJoinIntro = "Inquadra il QR d'invito che ti ha dato la segreteria del circolo, oppure incolla il link dell'invito (o scrivi il codice e l'indirizzo del circolo)."
    override val pbScan = "Inquadra il QR"
    override val pbScanPrompt = "Inquadra il QR d'invito del circolo"
    override val pbInvite = "Link o codice d'invito"
    override val pbServer = "Indirizzo del circolo (solo col codice)"
    override val pbJoin = "Entra"
    override val pbMine = "Le tue prenotazioni"
    override val pbNone = "Nessuna prenotazione"
    override val pbCancel = "Disdici"
    override val pbCancelAsk = "Disdire questa prenotazione?"
    override val pbCancelled = "Prenotazione disdetta"
    override val pbCallOffice = "Per disdirla ora chiama la segreteria."
    override val pbDay = "Scegli il giorno"
    override val pbToday = "Oggi"
    override val pbFree = "Libero"
    override val pbBusy = "Occupato"
    override val pbMineCell = "Tuo"
    override val pbBlocked = "Non prenotabile"
    override val pbConfirm = "Conferma"
    override val pbDuration = "Durata"
    override val pbHeating = "Riscaldamento"
    override val pbLights = "Con le luci"
    override val pbPrice = "Prezzo"
    override val pbFreePrice = "gratis"
    override val pbPay: (String) -> String = { "Pagamento: $it" }
    override val pbPayNow = "Paga"
    override val pbClosed = "Le prenotazioni online in questo momento sono chiuse: si vede il planning ma non si prenota."
    override val pbRules: (Int, Int) -> String = { a, b -> "Prenoti fino a $a giorni avanti, al massimo $b prenotazioni per volta." }
    override val pbCancelRule: (Int) -> String = { "Disdici da solo fino a $it ore prima." }
    override val pbLeave = "Esci da questo circolo"
    override val pbLeaveAsk = "Uscire su questo telefono? Per rientrare serve un nuovo invito della segreteria."
    override val pbErrNet = "Il server del circolo non risponde. Riprova tra poco."
    override val pbErrInvite = "Invito sbagliato o scaduto: chiedine uno nuovo alla segreteria."
    override val pbErrUrl = "Col codice serve anche l'indirizzo del circolo (o usa il link dell'invito)."
    override val pbErrTries = "Troppi tentativi: riprova tra un quarto d'ora."
    override val pbErrAuth = "Questo telefono non è più collegato al circolo: chiedi un nuovo invito alla segreteria."
    override val pbErrClosed = "Le prenotazioni online sono chiuse."
    override val pbErrCourt = "Questo campo non si prenota online."
    override val pbErrPast = "Quest'ora è già passata."
    override val pbErrSoon = "È troppo tardi per prenotare quest'ora: chiama la segreteria."
    override val pbErrFar = "Non si può ancora prenotare questo giorno."
    override val pbErrSlot = "Scegli un orario del planning."
    override val pbErrLong = "La prenotazione è troppo lunga."
    override val pbErrBlocked = "In quest'ora il campo non è prenotabile."
    override val pbErrTaken = "Qualcuno ha appena prenotato quest'ora."
    override val pbErrMany = "Hai già il massimo di prenotazioni: aspetta di giocarne una o disdicine una."
    override val pbErrLate = "È tardi per disdire da solo: chiama la segreteria."
    override val pbErrSynced = "Il circolo non ha ancora pubblicato il planning."
    override val srvAlerts = "Avvisami delle prenotazioni online"
    override val srvAlertsHint = "Una notifica quando un giocatore prenota o disdice: ogni 15 minuti circa, anche ad app chiusa"
    override val srvAlertsOff = "Le notifiche di TSM sono spente nelle impostazioni del telefono: accendile per ricevere gli avvisi."
    override val srvAlertChannel = "Prenotazioni online"
    override val srvAlertNew: (String) -> String = { "Nuova prenotazione: $it" }
    override val srvAlertGone: (String) -> String = { "Disdetta: $it" }
    override val srvAlertMany: (Int) -> String = { "$it novità nelle prenotazioni online" }
    override val srvRemind = "Promemoria ai giocatori (ore prima, 0 = no)"
    override val pbReminders = "Promemoria sul telefono"
    override val pbRemindersHint: (Int) -> String = { "Una notifica $it ore prima della partita e se la segreteria toglie una tua prenotazione" }
    override val pbAlertChannel = "Le tue prenotazioni"
    override val pbAlertReminder = "Promemoria della partita"
    override val pbAlertRemoved = "Prenotazione tolta dalla segreteria"
    override val pbWaiting = "In attesa"
    override val pbWaitText = "Questa casella è occupata. Se si libera ti avvisiamo subito: vince chi prenota per primo."
    override val pbWaitAny = "Va bene un campo qualsiasi a quest'ora"
    override val pbWaitAsk = "Avvisami se si libera"
    override val pbWaitAdded = "Sei in lista d'attesa"
    override val pbWaitList = "In lista d'attesa"
    override val pbWaitFreed = "Si è liberato!"
    override val pbWaitAnyCourt = "Un campo qualsiasi"
    override val pbWaitRemove = "Togli"
    override val pbBookNow = "Prenota"
    override val pbErrFreeNow = "Si è appena liberata: prenotala subito!"
    override val pbErrManyWaits = "Sei già in attesa per 3 caselle: togline una prima."
    override val pbAlertFreed = "Si è liberato un campo: prenotalo!"
    override val stTitle = "Statistiche dei campi"
    override val stLast4w = "4 settimane"
    override val stOccupancy = "Occupazione"
    override val stRevenue = "Incassi"
    override val stBookings = "Prenotazioni"
    override val stOnline: (Int) -> String = { "Di cui online: $it" }
    override val stTournaments: (String) -> String = { "Partite dei tornei: $it h" }
    override val stByCourt = "Campo per campo"
    override val stHoursOf: (String, String) -> String = { a, b -> "$a h su $b" }
    override val stBlocked: (String) -> String = { "non prenotabili $it h" }
    override val stCount: (Int) -> String = { if (it == 1) "1 prenotazione" else "$it prenotazioni" }
    override val stHeat = "Quando si gioca"
    override val stHeatHint = "Occupazione per giorno e ora, tutti i campi insieme: più chiaro = più pieno."
    override val stTop = "Chi prenota di più"
    override val stNone = "Nessuna prenotazione in questo periodo."
    override val stRevenueHint = "Incassi = prezzo delle prenotazioni di gioco e lezione, pagate o no."
    override val pbSeekTitle = "Cerco compagno"
    override val pbSeekNew = "Pubblica un annuncio"
    override val pbSeekDay = "Giorno"
    override val pbSeekFrom = "Dalle"
    override val pbSeekTo = "Alle"
    override val pbSeekSingles = "Singolo"
    override val pbSeekDoubles = "Doppio"
    override val pbSeekLevel = "Livello (es. NC, 4.3)"
    override val pbSeekNote = "Nota (facoltativa)"
    override val pbSeekPublish = "Pubblica"
    override val pbSeekPublished = "Annuncio pubblicato"
    override val pbSeekJoin = "Ci sto"
    override val pbSeekJoined = "Ci sei! Quando siete al completo il campo si prenota da solo."
    override val pbSeekLeave = "Mi tolgo"
    override val pbSeekRemove = "Togli l'annuncio"
    override val pbSeekYours = "Il tuo annuncio"
    override val pbSeekNoCourt = "Al completo, ma nessun campo libero: prenotatelo voi."
    override val pbSeekNone = "Nessun annuncio: pubblicane uno, gli altri giocatori del circolo lo vedranno."
    override val pbSeekHint = "Gli altri giocatori lo vedono e toccano Ci sto; quando siete al completo il server prenota il primo campo libero nella fascia scelta."
    override val pbSeekWho: (String) -> String = { "Ci sono: $it" }
    override val pbSeekNeed: (Int) -> String = { if (it == 1) "ne manca 1" else "ne mancano $it" }
    override val pbSeekBooked: (String) -> String = { "Campo prenotato: $it" }
    override val pbErrFull = "L'annuncio è già al completo."
    override val pbErrManySeeks = "Hai già 3 annunci aperti: togline uno prima."
    override val pbSeekAlertJoined = "Qualcuno risponde al tuo annuncio"
    override val pbSeekAlertFound = "Partita trovata: campo prenotato!"
    override val pbSeekAlertNoCourt = "Giocatori trovati, ma nessun campo libero"
    override val ldTitle = "Classifica a sfida"
    override val ldHint = "Chi vince prende il posto dell'altro"
    override val ldNew = "Nuova classifica"
    override val ldName = "Nome (es. Singolare maschile)"
    override val ldNone = "Nessuna classifica: creane una e aggiungi i giocatori."
    override val ldPlayers: (Int) -> String = { if (it == 1) "1 giocatore" else "$it giocatori" }
    override val ldOpenCount: (Int) -> String = { if (it == 1) "1 sfida aperta" else "$it sfide aperte" }
    override val ldRanking = "Classifica"
    override val ldEmpty = "Aggiungi i giocatori: il primo aggiunto è il numero 1, poi li sistemi a mano."
    override val ldAdd = "Aggiungi giocatori"
    override val ldArrange = "Sistema la classifica"
    override val ldDone = "Fatto"
    override val ldRemove = "Togli dalla classifica"
    override val ldChallengeNew = "Nuova sfida"
    override val ldWho = "Chi sfida?"
    override val ldWhom: (Int) -> String = { "Chi è sfidato? (fino a $it posti più su)" }
    override val ldNobody = "Nessuno da sfidare adesso: sono già impegnati in un'altra sfida o troppo lontani."
    override val ldOpen = "Sfide da giocare"
    override val ldHistory = "Sfide giocate"
    override val ldVs: (String, String) -> String = { a, b -> "$a sfida $b" }
    override val ldBy: (String) -> String = { "da giocare entro il $it" }
    override val ldLate = "Scaduta: giocatela o annullatela"
    override val ldResult = "Risultato"
    override val ldScore = "Punteggio (dal lato dello sfidante)"
    override val ldWinner = "Chi ha vinto"
    override val ldNotify = "Avvisa"
    override val ldCancel = "Annulla la sfida"
    override val ldBeats: (String, String) -> String = { a, b -> "$a batte $b" }
    override val ldHolds: (String, String) -> String = { a, b -> "$a respinge $b" }
    override val ldMoved: (Int, Int) -> String = { a, b -> "dal $a° al $b° posto" }
    override val ldPositions: (Int, Int) -> String = { a, b -> "$a° contro $b°" }
    override val ldSettings = "Regole"
    override val ldReach = "Si sfida fino a quanti posti più su"
    override val ldDays = "Giorni per giocare la sfida"
    override val ldDelete = "Elimina la classifica"
    override val ldDeleteAsk = "Eliminare la classifica? Le partite giocate restano nello storico."
    override val ldNoticeTitle = "Sfida della classifica"
    override val cfTitle = "Funzioni del circolo"
    override val cfHint = "Scegli cosa usa il tuo circolo: le funzioni spente non compaiono nei menu. Puoi cambiarle quando vuoi, i dati restano."
    override val cfBase = "Di base"
    override val cfExtra = "In più"
    override val cfAsk = "Il tuo circolo non usa tutto? Scegli le funzioni che servono: l'app mostrerà solo quelle."
    override val cfChoose = "Scegli le funzioni"
    override val cfServerPaired = "Il server è collegato: per spegnerlo, prima Scollega in Server del circolo."
    override val cfStatsHint = "Occupazione dei campi, incassi, quando si gioca e chi prenota di più"
    override val pbTabBook = "Prenota"
    override val pbTabMine: (Int) -> String = { "Le mie ($it)" }
    override val pbTabSeek = "Compagni"
    override val tdTitle = "Oggi"
    override val tdCourts: (Int) -> String = { "Oggi in campo: $it" }
    override val tdCourtsNone = "Nessuna prenotazione oggi"
    override val tdOnline: (Int) -> String = { "di cui online: $it" }
    override val tdToCollect: (String) -> String = { "Da incassare: $it" }
    override val tdPeople: (Int) -> String = { if (it == 1) "da 1 persona" else "da $it persone" }
    override val tdMembers: (Int) -> String = { "Soci da sistemare: $it" }
    override val tdBlocking: (Int) -> String = { if (it == 1) "1 non può giocare (certificato o tessera)" else "$it non possono giocare (certificato o tessera)" }
    override val tdMatches: (Int) -> String = { "Partite dei tornei oggi: $it" }
    override val tdLessons: (Int) -> String = { "Lezioni oggi: $it" }
    override val tdFixtures: (Int) -> String = { "Incontri delle squadre in settimana: $it" }
    override val tdChallenges: (Int) -> String = { "Sfide da giocare: $it" }
    override val tdLate: (Int) -> String = { if (it == 1) "1 scaduta" else "$it scadute" }
    override val tdNothing = "Niente in programma oggi."
    override val pfTitle = "Cosa usi"
    override val pfEntryHint = "Tieni solo quello che ti serve: il resto non compare"
    override val pfHint = "Quello che spegni non compare nei menu e nelle schermate. Puoi cambiarlo quando vuoi, i dati restano."
    override val pfAsk = "Usi solo una parte dell'app? Scegli cosa usi: il resto sparisce dai menu."
    override val pfChoose = "Scegli cosa usi"
    override val pfBands = "Braccialetti e telecomandi"
    override val pfBandsHint = "I giocatori segnano il punto dal polso o da un telecomando; spento, si segna solo da arbitro"
    override val pfHeart = "Fasce cardio"
    override val pfHeartHint = "Battito nella partita e allenamento con la fascia"
    override val pfTraining = "Allenamento dei colpi e allievi"
    override val pfTrainingHint = "Servizio, dritto, rovescio e volée col braccialetto; gli allievi per chi allena"
    override val pfVideo = "Video e telecamera"
    override val pfVideoHint = "Il telefono che riprende la partita, gli highlights e la moviola"
    override val pfProgress = "Progressi e rating"
    override val pfProgressHint = "Il tuo andamento partita dopo partita; lo storico resta comunque"
    override val pfRackets = "Racchette"
    override val pfRacketsHint = "Le tue racchette, le corde e la racchetta virtuale"
    override val pfPadelHint = "La scelta tennis o padel nella nuova partita"
    override val moreGroupHelp = "Aiuto"
    override val deskFirstTitle = "La prima volta il browser dirà «La connessione non è privata»"
    override val deskFirstWhy = "È normale e non è un pericolo: la pagina la serve questo telefono, con un certificato fatto da lui e non da un'azienda che il browser conosce. Il collegamento resta cifrato."
    override val deskFirstSteps = "• Chrome o Edge: Avanzate › Procedi su … (non sicuro)\n• Firefox: Avanzate… › Accetta il rischio e continua\n• Safari: Mostra dettagli › visita questo sito web"
    override val obTitle = "Backup della segreteria"
    override val obHint = "Tutti i dati del circolo in un file"
    override val obAuto = "Backup automatico ogni giorno"
    override val obAutoHint = "Solo se è cambiato qualcosa. Sul telefono restano le ultime 14 copie, e sul server del circolo se c'è."
    override val obNever = "Ancora nessun backup"
    override val obShare = "Fai un backup e mandalo (Drive, email…)"
    override val obRestoreFile = "Ripristina da un file"
    override val obRestoreAsk = "Quello che c'è adesso nella segreteria viene sostituito da questo backup. Prima il telefono fa una copia di adesso."
    override val obRestored = "Segreteria ripristinata"
    override val obNotBackup = "Questo file non è un backup della segreteria di TSM."
    override val obCopies = "Le ultime copie sul telefono"
    override val obRestore = "Ripristina"
    override val obRestoreTitle = "Ripristinare questo backup?"
    override val obLast: (String) -> String = { "Ultimo backup: $it" }
    override val obServerLast: (String) -> String = { x -> "Sul server: " }
    override val obDue = "Backup della segreteria da fare"
    override val obServerFail = "Backup sul server non riuscito"
    override val playLikeLastHint = "Stessi giocatori, campo e regole: si va dritti al sorteggio"
    override val likeLastTitle = "Come l'ultima volta"
    override val likeLastChange = "Cambia modalità o regole"
    override val playLikeLast: (String) -> String = { "Come l'ultima volta: $it" }
    override val autoBackup = "Backup automatico ogni giorno"
    override val autoBackupHint = "Senza video, solo se è cambiato qualcosa. Le ultime 5 copie stanno in Documenti › Tennis Score Manager › Backup e restano anche se disinstalli l'app: da lì le mandi su Drive o le copi sul PC."
    override val autoBackupNone = "Ancora nessuna copia automatica"
    override val autoBackupNow = "Fai una copia adesso"
    override val autoBackupShare = "Manda"
    override val autoBackupCopies = "Copie automatiche"
    override val autoBackupLast: (String) -> String = { "Ultima copia: $it" }
    override val goalsTitle = "Obiettivi"
    override val goalsHint = "Un traguardo e una barra che si riempie: le medie sono sulle tue ultime partite."
    override val goalsNone = "Nessun obiettivo: scegline uno."
    override val goalNew = "Nuovo obiettivo"
    override val goalWhat = "Che cosa"
    override val goalTarget = "Traguardo"
    override val goalWindowLabel = "Sulle ultime"
    override val goalNeedMe = "Per gli obiettivi e il tuo anno l'app deve sapere chi sei: Altro › Tu."
    override val goalMatchesMonth = "Partite in 30 giorni"
    override val goalWorkoutsWeek = "Allenamenti in 7 giorni"
    override val goalDelete = "Togli"
    override val yrTitle = "Il mio anno"
    override val yrHint = "Il tuo anno in un'immagine"
    override val yrMatches = "partite"
    override val yrWon = "vinte"
    override val yrHours = "ore in campo"
    override val yrRival = "Il rivale"
    override val yrNone = "Nessuna partita in quest'anno."
    override val yrShare = "Condividi"
    override val goalAtLeast: (String) -> String = { "almeno $it" }
    override val goalAtMost: (String) -> String = { "al massimo $it" }
    override val goalReached: (String) -> String = { "Raggiunto il $it" }
    override val goalReachedBanner: (String) -> String = { "Obiettivo raggiunto: $it" }
    override val goalNow: (String) -> String = { "adesso $it" }
    override val yrBestMonth: (String) -> String = { "Il mese con più partite: $it" }
    override val goalWindow: (Int) -> String = { if (it == 1) "nell'ultima partita" else "sulle ultime $it partite" }
    override val goalMore: (Int) -> String = { if (it == 1) "ancora 1 partita per dirlo" else "ancora $it partite per dirlo" }
    override val yrOf: (Int) -> String = { "Il mio $it" }
    override val yrStreak: (Int) -> String = { if (it == 1) "Serie più lunga: 1 vittoria" else "Serie più lunga: $it vittorie di fila" }
    override val yrAces: (Int) -> String = { "Ace: $it" }
    override val yrWorkouts: (Int) -> String = { if (it == 1) "1 allenamento" else "$it allenamenti" }
    override val calTitle = "Calendario"
    override val calHint = "I giorni con partite e allenamenti: tocca un giorno per vedere cosa hai fatto."
    override val calNoneDay = "Niente in questo giorno."
    override val pbInviteSend = "Invita"
    override val pbBookedInvite = "Prenotato! Qui sotto puoi invitare chi gioca con te."
    override val calStreak: (Int) -> String = { if (it == 1) "Hai giocato o ti sei allenato questa settimana" else "Da $it settimane di fila giochi o ti alleni" }
    override val pbInviteText: (String, String) -> String = { a, b -> "Ho prenotato un campo a $a: $b. Ci sei?" }
    override val strokeFolderName = "Allenamento colpi"
    override val documentsFolder = "Documenti"
    override val strokeAllSessions: (Int) -> String = { n -> "Tutte le sessioni ($n)" }
    override val strokeSessionsTitle: (String) -> String = { "Sessioni · $it" }
    override val strokeSessionsWhere: (String) -> String = { "Video e analisi in $it" }
    override val strokeSpace: (String, Int) -> String = { mb, n -> "$n sessioni · video: $mb" }
    override val strokeSelectAll = "Seleziona tutte"
    override val strokeSelectHint = "Tieni premuta una sessione per selezionarla, poi cancella le sessioni o solo i loro video."
    override val strokeDeleteN: (Int) -> String = { n -> "Elimina ($n)" }
    override val strokeVideosN: (Int) -> String = { n -> "Solo i video ($n)" }
    override val strokeDeleteAsk: (Int) -> String = { n -> "Eliminare $n sessioni con i loro video? Non si può annullare." }
    override val strokeVideosAsk: (Int) -> String = { n -> "Eliminare i video di $n sessioni? Restano i conteggi, le misure dell'analisi e le immagini dei momenti chiave." }
    override val strokeNoVideos = "video eliminati"
    override val strokeAnalysed = "analizzata"
    override val strokeTrend = "Colpi dentro, sessione dopo sessione"
    override val strokeNone = "Ancora nessuna sessione di questo colpo."
    override val progressStrokes = "Allenamento dei colpi"
    override val progressStrokesHint = "Percentuale di colpi dentro, sessione dopo sessione."
    override val strokeTrainingHint = "Telefono sul cavalletto, braccialetto al polso: scegli il colpo e poi tasto grande dentro, tasto piccolo fuori (tenendo premuto il grande annulli l'ultimo). Ogni colpo diventa una clip da rivedere."
    override val dirCross = "Incrociato"
    override val dirMiddle = "Al centro"
    override val dirLine = "Lungolinea"
    override val dirNone = "Nessuna"
    override val wingFh = "Di dritto"
    override val wingBh = "Di rovescio"
    override val byDirection = "Per direzione"
    override val byWing = "Di dritto e di rovescio"
    override val strokeWaiting = "Colpisci: il braccialetto riconosce il colpo"
    override val strokeDetected = "Colpo riconosciuto: dentro o fuori?"
    override val placeHitter = "chi colpisce"
    override val placeGroundText = "• Di lato a chi colpisce, perpendicolare alla direzione dei colpi, a 4-5 m: fuori dal corridoio, all'altezza del punto in cui si colpisce (di solito un passo dietro la linea di fondo).\n• Obiettivo a circa 1 m da terra, telefono in orizzontale e dritto.\n• Nell'inquadratura deve stare tutto lo swing: dalla preparazione al finale il polso si muove di circa 2 m avanti e indietro; se esce, allontana il telefono o usa il grandangolo.\n• Tienilo dallo stesso lato per tutta la sessione, così i colpi si confrontano.\n• Mai sulla traiettoria della palla: fuori dal campo, protetto dalla recinzione o da un carrello."
    override val placeVolleyText = "• Di lato a chi gioca a rete, a 3-4 m, fuori dal corridoio, all'altezza del giocatore (circa 2 m dalla rete).\n• Obiettivo a circa 1 m da terra, telefono in orizzontale e dritto.\n• Il giocatore intero nell'inquadratura, con lo spazio per il passo in avanti verso la rete.\n• Mai sulla traiettoria della palla."
    override val posePrep = "Preparazione"
    override val poseFinish = "Finale"
    override val poseInFrontMetric = "Impatto davanti al corpo"
    override val poseBackswingMetric = "Ampiezza della preparazione"
    override val poseFinishMetric = "Altezza del finale"
    override val poseTimingGround = "Dalla preparazione all'impatto"
    override val poseHintGround = "L'app trova la posizione del corpo nelle clip, tutto sul telefono, e misura tre momenti: preparazione (polso più indietro), impatto e finale. Sono stime da un video di lato: valgono soprattutto per confrontare i tuoi colpi dentro con quelli fuori."
    override val poseAnalyzeShots = "Analizza i colpi"
    override val poseAnalyzingShot: (Int, Int) -> String = { a, b -> "Analisi del colpo $a di $b…" }
    override val tabPlay = "Gioca"
    override val tabTrain = "Allenati"
    override val tabProgress = "Progressi"
    override val tabMore = "Altro"
    override val playNewMatchHint = "Chi gioca, regole e punteggio"
    override val playResume: (String) -> String = { "Riprendi: $it" }
    override val playTournamentHint = "Americano o Mexicano"
    override val playAsBoardHint = "Lo schermo diventa il tabellone"
    override val playAsCamera = "Filma la partita con l'arbitro"
    override val playAsCameraHint = "Il punteggio arriva dall'arbitro"
    override val trainCardio = "Allenamento con la fascia"
    override val trainCardioHint = "Battito, giri, HRV e recupero"
    override val videoRecord = "Filma senza arbitro"
    override val videoRecordHint = "Registra un video di allenamento o di partita"
    override val videoLibrary = "I tuoi video"
    override val videoLibraryHint = "Capitoli, highlights e moviola"
    override val progressHistoryHint = "Le partite finite, riepiloghi e PDF"
    override val progressTrendHint = "Rating TSM, classifica e confronto nel tempo"
    override val progressRacketsHint = "Statistiche e sensazioni per racchetta"
    override val moreDevices = "Dispositivi"
    override val moreDevicesHint = "Braccialetti, fasce, telecomandi, TV"
    override val moreVoice = "Voce dell'arbitro"
    override val moreVoiceHint = "Chiamate, motore e voci registrate"
    override val statusBands: (Int) -> String = { "Braccialetti $it/2" }
    override val statusStraps: (Int) -> String = { "Fasce $it" }
    override val statusCamera = "Telecamera collegata"
    override val statusTv = "Tabellone TV"
    override val statusNone = "Nessun dispositivo collegato"
    override val playTournament = "Torneo tra amici"
    override val step1Hint = "Passo 1 di 3 · Chi gioca. Tutto facoltativo: puoi andare avanti anche senza nomi."
    override val step2Hint = "Passo 2 di 3 · Come segni il punteggio e le regole della partita."
    override val moreDetails = "Altri dettagli"
    override val moreDetailsHint = "Circolo, campo e torneo, se vuoi"
    override val onbWelcome = "Benvenuto in Tennis Score Manager"
    override val onbLang = "Scegli la lingua"
    override val onbUseTitle = "Come userai TSM?"
    override val onbUseReferee = "Segno il punteggio di una partita"
    override val onbUseRefereeHint = "Dal telefono, da arbitro o mentre giochi"
    override val onbUseBands = "Gioco coi braccialetti"
    override val onbUseBandsHint = "Ogni giocatore segna i punti dal polso"
    override val onbUseTrain = "Mi alleno"
    override val onbUseTrainHint = "Fascia cardio, servizio, dritto, rovescio, volée"
    override val onbUseVideo = "Riprendo le partite"
    override val onbUseVideoHint = "Video, highlights e moviola"
    override val onbNameTitle = "Come ti chiami?"
    override val onbNameHint = "Serve per i tuoi progressi e il rating TSM. Puoi lasciarlo vuoto e scriverlo dopo in Altro › Tu."
    override val onbSkip = "Salta"
    override val onbStart = "Inizia"
    override val moreProfile = "Tu"
    override val moreProfileHint = "Il tuo nome, per progressi e rating"
    override val moreTour = "Presentazione dell'app"
    override val moreTourHint = "Le prime domande, di nuovo"
    override val matchNotesHint = "Scrivi qui le tue note sulla partita: finiscono nel PDF, nel testo condiviso e nei file salvati."
    override val formatPdf = "PDF completo (risultato, statistiche, cronologia, foto)"
    override val shareChoose = "Cosa condividi?"
    override val shareChooseHint = "L'immagine col testo va bene per WhatsApp e i social; il PDF ha anche statistiche, cronologia e foto della partita."
    override val shareImage = "Immagine"
    override val sharePdf = "PDF completo"
    override val tournamentTitle = "Torneo"
    override val tournamentSubtitle = "Americano e Mexicano: coppie che cambiano a ogni turno"
    override val tournamentNew = "Nuovo torneo"
    override val tournamentAmericano = "Americano"
    override val tournamentMexicano = "Mexicano"
    override val tournamentPlayersCount: (Int) -> String = { n -> "$n giocatori" }
    override val tournamentRound: (Int) -> String = { n -> "Turno $n" }
    override val tournamentFinished = "Concluso"
    override val tournamentKindTitle = "Tipo di torneo"
    override val tournamentName = "Nome del torneo (facoltativo)"
    override val tournamentAmericanoHint = "Le coppie cambiano a ogni turno: ognuno gioca con e contro più persone possibile."
    override val tournamentMexicanoHint = "Primo turno come nell'Americano, poi per classifica: nello stesso campo 1° e 4° contro 2° e 3°."
    override val tournamentPlayers = "Giocatori"
    override val tournamentPlayersHint = "Da 4 a 16, ognuno col suo nome: la classifica è personale. Chi ha la foto nello storico la ritrova qui."
    override val tournamentAddPlayer = "Aggiungi giocatore"
    override val tournamentNeedPlayers = "Servono almeno 4 giocatori, tutti con nomi diversi."
    override val tournamentCourts = "Campi"
    override val tournamentCourtsHint: (Int, Int) -> String = { a, b -> "Partite per turno: $a · a riposo a ogni turno: $b" }
    override val tournamentScoring = "Punteggio"
    override val tournamentScoringPoints = "A punti"
    override val tournamentScoringTime = "A tempo"
    override val tournamentMinutesN: (Int) -> String = { n -> "$n minuti" }
    override val tournamentPointsN: (Int) -> String = { n -> "$n punti" }
    override val tournamentTimeHint = "Si gioca per i minuti scelti, poi si scrive il risultato (o lo si conta punto per punto col cronometro)."
    override val tournamentPointsHint = "Ogni scambio vale un punto e si serve 4 volte a testa a turno; la partita finisce quando i punti delle due coppie sommati fanno il totale (es. 13-11 a 24)."
    override val tournamentSuggested: (Int) -> String = { n -> "Turni consigliati: $n (ognuno gioca una volta con tutti)." }
    override val tournamentCreate = "Inizia il torneo"
    override val tournamentShare = "Condividi classifica"
    override val tournamentNextRound = "Turno successivo"
    override val tournamentRounds = "Turni"
    override val tournamentStandings = "Classifica"
    override val tournamentResting = "A riposo"
    override val tournamentFinish = "Termina torneo"
    override val tournamentMissingResults = "Mancano dei risultati in questo turno: scrivili prima di passare al successivo."
    override val tournamentFinishText = "La classifica resta com'è e il torneo va tra quelli conclusi."
    override val tournamentDeleteTitle = "Eliminare il torneo?"
    override val tournamentDeleteText = "Il torneo e la sua classifica spariscono da questo telefono."
    override val tournamentCourt: (Int) -> String = { n -> "Campo $n" }
    override val tournamentScoreHint: (Int) -> String = { n -> "I due punteggi sommati devono fare $n." }
    override val tournamentCount = "Conta punto per punto"
    override val tournamentStartTimer = "Avvia il cronometro"
    override val tournamentTimeUp = "Tempo scaduto: finite lo scambio e salvate il risultato."
    override val tournamentMatchOver = "Partita finita: salva il risultato."
    override val tournamentSave = "Salva risultato"
    override val tournamentPointsShort = "Punti"
    override val tournamentPlayedShort = "G"
    override val tournamentWonShort = "V"
    override val tournamentStandingsHint = "Punti = punti fatti dalla propria coppia in tutte le partite; a parità contano le vittorie (V) e la differenza punti. G = partite giocate."
    override val tournamentRoundsPlayed: (Int) -> String = { n -> "Turni giocati: $n" }
    override val share = "Condividi"
    override val saveDialogTitle = "Salva file"
    override val fileName = "Nome"
    override val folder = "Cartella"
    override val chooseFolder = "Scegli cartella"
    override val defaultFolder = "Cartella dell'app (predefinita)"
    override val formatReport = "Resoconto (.txt)"
    override val formatData = "Dati partita (.json)"
    override val formatImage = "Immagine (.png)"
    override val save = "Salva"
    override val savedTo: (String) -> String = { "Salvato in $it" }
    override val saveError = "Salvataggio non riuscito"
    override val shareSubject = "Risultato partita di tennis"
    override val shareSubjectPadel = "Risultato partita di padel"
    override val playerDefault: (Int) -> String = { "Giocatore $it" }
    override val teamJoiner = " e "
    override val generatedWith = "Creato con Tennis Score Manager"

    override val tvServe = "SERVIZIO"
    override val tvChangeover = "CAMBIO CAMPO"
    override val tvSetBreak = "PAUSA SET"
    override val tvTiebreakBreak = "PAUSA"
    override val tvWaiting = "IN ATTESA DELLA PARTITA"
    override val tvReady = "IN ATTESA DEL VIA"
    override val tvSuspended = "PARTITA SOSPESA"
    override val tvWinner = "VINCE"
    override val tvLost = "CONNESSIONE PERSA - RICONNESSIONE..."
    override val tvFullscreen = "SCHERMO INTERO"
    override val tvPageTitle = "Tabellone TSM"

    override val tvSection = "Tabellone su TV"
    override val tvEnable = "Tabellone su TV o monitor"
    override val tvEnableHint = "Un altro telefono (o un computer, o un Chromecast) mostra il punteggio in diretta su un monitor. I telefoni devono stare sulla stessa rete: l'hotspot di uno dei due."
    override val tvAddress = "Indirizzo del tabellone"
    override val tvNoNetwork = "Nessuna rete: accendi l'hotspot su uno dei due telefoni e collega l'altro."
    override val tvScreens: (Int) -> String = { if (it == 0) "Nessun tabellone collegato" else if (it == 1) "1 tabellone collegato" else "$it tabelloni collegati" }
    override val tvQrHint = "Sull'altro telefono: apri Tennis Score Manager e tocca «Usa come tabellone» (si collega da solo), oppure inquadra il codice con la fotocamera e aprilo nel browser."
    override val tvLook = "Aspetto del tabellone"
    override val liveText: (String) -> String = { x -> "Segui la partita in diretta: $x" }
    override val liveWaiting = "Il link compare appena il server risponde."
    override val liveShareLink = "Condividi il link"
    override val liveHint = "Chi ha il link segue il punteggio dal telefono o dal PC; da casa se il server del circolo è raggiungibile da internet."
    override val liveTitle = "Partita in diretta online"
    override val tvStyleTv = "Televisione"
    override val tvStyleSegments = "Segmenti"
    override val tvTitle = "Scritta in basso"
    override val tvTitleHint: (String) -> String = { if (it.isEmpty()) "Vuota: nessuna scritta" else "Vuota: «$it» (circolo e campo di Nuova partita)" }
    override val tvColorOf: (String) -> String = { "Colore di $it" }
    override val tvShowClock = "Tempo partita"
    override val tvShowTimers = "Cronometro servizio e pause"
    override val tvShowSets = "Set conclusi"
    override val tvShowMessages = "Messaggi (palla break, set point...)"
    override val tvShowServe = "Pallina di chi serve"
    override val tvGhost = "Segmenti spenti visibili"
    override val tvPreview = "Anteprima su questo telefono"
    override val tvChromecastHint = "Con un Chromecast: sul telefono-tabellone usa il pulsante «Trasmetti» delle impostazioni rapide («Trasmissione schermo» fino ad Android 14, «Smart View» sui Samsung). Il Chromecast vuole una rete con internet: accendi i dati mobili sul telefono che fa l'hotspot."

    override val displayMode = "Usa come tabellone"
    override val displaySearching = "Cerco il telefono dell'arbitro…"
    override val displaySteps = "1. Accendi l'hotspot su uno dei due telefoni e collega l'altro.\n2. Sul telefono dell'arbitro: pagina 2 → «Tabellone su TV» acceso.\n3. Collega questo telefono al monitor (cavo USB-C/HDMI) o trasmetti lo schermo a un Chromecast."
    override val displayStepsTv = "Sul telefono apri TSM Arena (Allenati › TSM Arena) oppure accendi il «Tabellone su TV» (pagina 2).\nTelefono e TV sulla stessa rete Wi-Fi: questa TV trova il telefono da sola e passa da sola dal tabellone ad Arena."
    override val displayManual = "Indirizzo (es. 192.168.43.1:8080)"
    override val displayConnect = "Collega"
    override val displayNotFound = "Non trovato. Controlla che i due telefoni siano sulla stessa rete e che il tabellone sia acceso nell'app dell'arbitro."
    override val displayOnMonitor = "Il tabellone è sul monitor esterno"
    override val displayShowHere = "Mostra anche qui"
    override val displayBackAgain = "Premi di nuovo indietro per uscire"
    override val displayRetry = "Cerca di nuovo"

    // Racchetta virtuale
    override val racketTitle = "Racchette"
    override val racketHint = "Confronta statistiche e sensazioni con racchette, corde o tensioni diverse."
    override val racketMine = "Le mie racchette"
    override val racketCompare = "Confronto"
    override val racketAdd = "Aggiungi racchetta"
    override val racketNew = "Nuova racchetta"
    override val racketEdit = "Modifica"
    override val racketNone = "Nessuna"
    override val racketEmpty = "Nessuna racchetta. Aggiungi le tue racchette con corde e tensione: poi scegli quella usata prima di ogni partita o allenamento."
    override val racketField = "Racchetta"
    override val racketCatalog = "Dal catalogo"
    override val racketCatalogHint = "Dati del produttore, indicativi: se hai misurato la tua racchetta correggili."
    override val racketName = "Soprannome (A, B…)"
    override val racketBrand = "Marca"
    override val racketModel = "Modello"
    override val racketWeight = "Peso (g)"
    override val racketBalance = "Bilanciamento (mm)"
    override val racketHead = "Piatto corde (cm²)"
    override val racketPattern = "Schema corde"
    override val racketOwner = "Di chi è (nome scritto in Nuova partita)"
    override val racketCheckHours = "Controllo corde dopo (ore)"
    override val racketRetired = "Messa da parte"
    override val racketRetiredHint = "Non si propone più prima di giocare, ma resta nei confronti."
    override val racketDeleteTitle = "Eliminare la racchetta?"
    override val racketDeleteText = "Le partite e gli allenamenti già giocati ne conservano una copia e restano nel confronto."
    override val stringTitle = "Incordatura"
    override val stringNew = "Nuova incordatura"
    override val stringHistory = "Storico incordature"
    override val stringNone = "Nessuna incordatura registrata."
    override val stringType = "Tipo di corda"
    override val stringTypeName: (Int) -> String = { listOf("Monofilamento", "Multifilamento", "Sintetico", "Budello", "Ibrido").getOrElse(it) { "" } }
    override val stringCatalog = "Corde comuni"
    override val stringCross = "Corda delle orizzontali"
    override val stringGauge = "Calibro (mm)"
    override val stringMains = "Verticali (kg)"
    override val stringCrosses = "Orizzontali (kg)"
    override val stringDate = "Data dell'incordatura"
    override val stringNotes = "Note"
    override val stringHours: (String, Int) -> String = { h, max -> "$h h di gioco dall'ultima incordatura · controllo a $max h" }
    override val stringCheck = "Ore di controllo raggiunte: dai un'occhiata alle corde."
    override val stringCheckNote = "Le ore sono quelle delle partite e degli allenamenti associati alla racchetta. Dal solo tempo l'app non può sapere quanta tensione è rimasta."
    override val stringDeleteTitle = "Eliminare l'incordatura?"
    override val racketHours = "Ore di gioco"
    override val racketSessions: (Int) -> String = { n -> if (n == 1) "1 sessione" else "$n sessioni" }
    override val compareByRacket = "Per racchetta"
    override val compareByString = "Per incordatura"
    override val compareA = "Configurazione A"
    override val compareB = "Configurazione B"
    override val compareTooFew = "Per confrontare servono partite o allenamenti con almeno due configurazioni diverse. Scegli la racchetta in Nuova partita o nell'allenamento, oppure associala dal riepilogo."
    override val compareNote = "I numeri dicono com'è andata con ciascuna configurazione, non quale sia la migliore: contano anche avversario, superficie, condizioni e forma del giorno."
    override val compareSessions = "Sessioni"
    override val comparePerMatch: (String) -> String = { "$it a partita" }
    override val compareStrokes = "Colpi dei braccialetti"
    override val compareRated: (Int) -> String = { n -> if (n == 1) "sensazioni da 1 sessione" else "sensazioni da $n sessioni" }
    override val feelTitle = "Sensazioni"
    override val feelHint = "Come ti sei trovato? Da 1 (poco) a 5 (molto); ritocca per togliere."
    override val feelControl = "Controllo"
    override val feelComfort = "Comfort"
    override val feelPower = "Potenza"
    override val feelFatigue = "Fatica"
    override val racketUsed = "Racchetta usata"

    override val aboutLicense: (String) -> String = { "Tennis Score Manager $it · software libero con licenza GNU GPL versione 3 o successiva, senza alcuna garanzia." }
    override val aboutSource = "Codice sorgente"

    override val unreadableTitle = "Alcuni dati non si leggevano"
    override val unreadableHint: (String) -> String = { "$it: ne ho messo da parte una copia, che non tocco. Se ti manca qualcosa, tocca qui e ripristina l'ultimo backup." }
    override val autoBackupOnTitle = "Il backup ora è automatico"
    override val autoBackupOnHint = "Ogni giorno, se è cambiato qualcosa, una copia di tutti i dati (senza video) va in Documenti › Tennis Score Manager › Backup. Tocca per vederlo o spegnerlo."

    override val leaveTitle = "Uscire dalla partita?"
    override val leaveToMenu = "Torna al menu"
    override val closeApp = "Chiudi l'app"
    override val keepPlaying = "Continua a giocare"
    override val done = "Fatto"
    override val matchPlace = "Luogo della partita"
    override val matchPlaceHint = "Dalla posizione del telefono, nel riepilogo e nel PDF. Resta sul telefono."

    override val step3Hint = "Passo 3 di 3 · Chi serve per primo e da che lato si parte."
    override val otherRules = "Altre regole"
    override val playerDetails = "Classifica, uomo/donna, racchetta"

    override val tabPlanning = "Planning"
    override val playThisPhone = "Questo telefono"
    override val rolesFeatures = "Ruolo e funzioni"
    override val rolesFeaturesHint = "Cambia ruolo e scegli cosa tenere"
    override val moreGroupClub = "Il circolo"
    override val pbMineEntryHint = "Prenotazioni, attese, promemoria"
    override val pbSeekEntryHint = "Trova con chi giocare"

    override val settingsTitle = "Impostazioni"
    override val settingsHint = "Lingua, voce, dispositivi, backup"
    override val aboutTitle = "Informazioni"
    override val aboutVersion: (String, Int) -> String = { v, n -> "Versione $v (build $n)" }
    override val aboutSite = "Sito e guida"
    override val coachTrainTitle = "Allena un allievo"

    override val coDiary = "Diario delle lezioni"
    override val coDiaryHint = "Cosa avete fatto e cosa resta da fare: una riga per lezione, con la data."
    override val coDiaryAdd = "Aggiungi al diario"
    override val coDiaryNone = "Ancora niente nel diario."
    override val coGoals = "Obiettivi"
    override val coGoalNew = "Nuovo obiettivo"
    override val coGoalsNone = "Nessun obiettivo: fissane uno su un colpo."
    override val coGoalLine: (String, Int) -> String = { k, p -> "$k: $p% dentro" }
    override val coGoalNow: (Int, Int) -> String = { p, n -> "ora $p% nelle ultime $n sessioni" }
    override val coGoalNoData = "Ancora nessuna sessione di questo colpo"
    override val coGoalReached: (String) -> String = { "Raggiunto il $it" }
    override val coGoalTarget = "Colpi dentro (%)"
    override val coGoalWindow = "Sulla media delle ultime sessioni"
    override val coAgenda = "Agenda delle lezioni"
    override val widgetNone = "Nessun impegno in programma"
    override val widgetBooking: (String) -> String = { x -> "Prossima prenotazione: $x" }
    override val widgetLesson: (String) -> String = { x -> "Prossima lezione: $x" }
    override val a11yClear = "Cancella il testo"
    override val a11yMenu = "Altre azioni"
    override val a11yNext = "Successivo"
    override val a11yPrev = "Precedente"
    override val a11yRemove = "Togli"
    override val a11yMore = "Più"
    override val a11yLess = "Meno"
    override val undoAction = "Annulla"
    override val undoWorkoutDeleted = "Allenamento eliminato"
    override val undoStringDeleted = "Incordatura eliminata"
    override val undoRacketDeleted = "Racchetta eliminata"
    override val undoMatchesDeleted: (String) -> String = { x -> "Partite eliminate: $x" }
    override val undoMatchDeleted = "Partita eliminata"
    override val usesReset = "Azzera"
    override val usesTimes: (Int) -> String = { n -> if (n == 1) "1 volta" else "$n volte" }
    override val usesNone = "Ancora niente: si conta da questa versione."
    override val usesHint = "Contate solo su questo telefono, non vanno a nessuno: servono a capire cosa tenere e cosa spegnere in Ruolo e funzioni."
    override val usesTitle = "Le funzioni che usi di più"
    override val heroInOf: (String) -> String = { x -> "$x dentro" }
    override val heroWinner: (String, String) -> String = { a, b -> "$a batte $b" }
    override val heroLastTraining: (String) -> String = { x -> "Ultimo allenamento · $x" }
    override val heroLastMatch: (String) -> String = { x -> "Ultima partita · $x" }
    override val coTrainTab = "Allenamenti"
    override val icsNone = "Niente da aggiungere: nessun appuntamento in arrivo"
    override val icsBooking: (String) -> String = { x -> "Tennis · $x" }
    override val icsLesson: (String) -> String = { x -> "Lezione: $x" }
    override val icsBookingsName = "Prenotazioni TSM"
    override val icsLessonsName = "Lezioni TSM"
    override val icsAddHint = "Le prossime lezioni in un file per il calendario del telefono (Google, Samsung, Outlook): importandolo di nuovo si aggiornano, senza doppioni."
    override val icsAdd = "Aggiungi al calendario"
    override val coAgendaHint = "Lezioni, promemoria e lezioni rimaste"
    override val coNextLesson: (String) -> String = { "Prossima: $it" }
    override val coLessons = "Lezioni"
    override val coLessonNew = "Nuova lezione"
    override val coNoLessons = "Nessuna lezione in programma."
    override val coUpcoming = "In programma"
    override val coToMark = "Passate, da segnare"
    override val coDone = "Fatta"
    override val coCancelLesson = "Annulla la lezione"
    override val coCancelled = "Annullata"
    override val coWhen = "Quando"
    override val coMinutes: (Int) -> String = { "$it min" }
    override val coPlace = "Dove (campo, circolo)"
    override val coNote = "Nota"
    override val coWho = "Chi"
    override val coRemindTomorrow: (Int) -> String = { "Ricorda le lezioni di domani ($it)" }
    override val coRemind: (String) -> String = { "Ti ricordo la lezione: $it." }
    override val coNotify = "Avvisa"
    override val coPacks = "Pacchetti di lezioni"
    override val coPackNew = "Nuovo pacchetto"
    override val coPackLine: (Int, String) -> String = { n, p -> "$n lezioni · $p" }
    override val coBalance: (Int, Int, Int) -> String = { a, b, c -> "Comprate $a, fatte $b, rimaste $c" }
    override val coDue: (String) -> String = { "Da pagare: $it" }
    override val coPaid = "Pagato"
    override val coMarkPaid = "Segna pagato"
    override val coPackLessons = "Numero di lezioni"
    override val coPackPrice = "Prezzo del pacchetto"
    override val coPackPaidNow = "Già pagato"
    override val coPaidAsk: (String) -> String = { "Segnare pagato il pacchetto ($it)? Prende il prossimo numero di ricevuta." }
    override val coUnpaid = "Segna non pagato"
    override val coUnpaidAsk: (String) -> String = { "Togliere il pagamento e la ricevuta $it? Se l'hai già mandata, quella ricevuta non vale più." }
    override val coPackDelete = "Elimina il pacchetto"
    override val coPackDeleteAsk: (String) -> String = { "Eliminare il pacchetto ($it)? Le lezioni fatte restano." }
    override val coPackHold = "Tieni premuto un pacchetto per togliere il pagamento o eliminarlo."
    override val coWrite = "Scrivi"
    override val coWriteTitle = "Messaggio agli allievi"
    override val coGuardian = "Genitore o tutore"
    override val coGuardianPhone = "Telefono del genitore"
    override val coConsent = "Consenso a riprese e dati"
    override val coConsentHint = "Segna quando l'allievo (o il genitore, se è minorenne) ha accettato di essere ripreso e che i suoi dati restino qui."
    override val coConsentGiven: (String) -> String = { "Consenso dato il $it" }
    override val coConsentMissing = "Consenso a riprese e dati non segnato"
    override val coMatchWith = "Partita con…"
    override val coSearch = "Cerca un allievo"
    override val coSortName = "Per nome"
    override val coSortLast = "Per ultima volta"
    override val coAway = "Da rivedere"
    override val coAwayHint = "Non li vedi da più di 2 settimane"
    override val coGroups = "Gruppi"
    override val coGroupNew = "Nuovo gruppo"
    override val coGroupName = "Nome del gruppo"
    override val coGroupCount: (Int) -> String = { if (it == 1) "1 allievo" else "$it allievi" }
    override val coAll = "Tutti"
    override val coNever = "mai visto"
    override val roleNow: (String) -> String = { "Ruolo: $it" }
    override val coBookCourt = "Prenota il campo"
    override val ctScoreFromYou = "Per tenere il punteggio dal campo: Impostazioni › Ruolo › Tu, poi Gioca › Partite del circolo. Il risultato torna qui da solo."
    override val cmTitle = "Partite del circolo"
    override val cmHint: (Int) -> String = { if (it == 1) "1 partita di torneo, squadra o sfida da giocare" else "$it partite di tornei, squadre e sfide da giocare" }
    override val cmPick = "Tocca una partita: Nuova partita si apre con giocatori, torneo e turno già scritti e a fine partita il risultato torna nel circolo."
    override val clubPhone = "Telefono della segreteria"
    override val clubPhoneHint = "Va nelle schede partita: chi tiene il punteggio rimanda qui il risultato."
    override val ctRules = "Regole delle partite"
    override val ctRulesFree = "A scelta in campo"
    override val ctRulesHint = "Vanno nella scheda partita che parte con la convocazione: in campo sono già impostate."
    override val ctConvoke = "Convoca"
    override val ntCardHowTo = "Chi tiene il punteggio: apri il file allegato con Tennis Score Manager (Condividi › TSM), la partita è già pronta."
    override val ntCardAttached: (String) -> String = { "Allegata la scheda partita: $it" }
    override val mcTitle = "Scheda partita del circolo"
    override val mcPrepare = "Prepara la partita"
    override val mcHint = "Nuova partita si apre con giocatori, regole, torneo e turno già scritti; a fine partita il risultato va rimandato alla segreteria."
    override val mcBusy = "C'è una partita in corso: finiscila o sospendila, poi riapri il file."
    override val mcNotValid = "Questo file non è una scheda partita di Tennis Score Manager."
    override val onbRestore = "Avevi già l'app? Ripristina i tuoi dati"
    override val onbRestoreHint = "Le copie automatiche restano in Documenti › Tennis Score Manager › Backup anche se disinstalli l'app: scegli la più recente."
    override val dataWipeCopies = "Anche le copie automatiche"
    override val dataWipeCopiesHint = "Le copie in Documenti › Tennis Score Manager › Backup restano anche se disinstalli l'app: accendi per toglierle."
    override val mrTitle = "Risultato dal campo"
    override val mrFilePrefix = "Risultato"
    override val mrSend = "Manda il risultato alla segreteria"
    override val mrSendAgain = "Rimanda il risultato alla segreteria"
    override val mrReady = "È la partita convocata: registrandolo, il tabellone si aggiorna."
    override val mrSame = "Questo risultato è già registrato."
    override val mrBadCode = "Il codice non è quello della scheda mandata per questa partita: il risultato non si registra."
    override val mrNotFound = "La partita non c'è più (cancellata o annullata) in questo telefono."
    override val mrApply = "Registra"
    override val mrReplace = "Sostituisci"
    override val mrApplied = "Risultato registrato"
    override val mcNoOffice = "Manca il telefono della segreteria (Altro › Il circolo): senza, chi gioca dovrà scegliere a chi mandare il risultato."
    override val asServe = "Servizio"
    override val asForehand = "Dritto"
    override val asBackhand = "Rovescio"
    override val asVolley = "Gioco a rete"
    override val asMovement = "Movimento"
    override val asTactics = "Tattica"
    override val asMental = "Testa e grinta"
    override val evTitle = "Valutazione tecnica"
    override val evLast: (String) -> String = { "Valutazione del $it" }
    override val evNew = "Nuova valutazione"
    override val evNone = "Nessuna valutazione: dai un voto da 1 a 5 a ogni aspetto e segui come cambia."
    override val evNote = "Nota (cosa lavorare)"
    override val evPresence = "Presenze"
    override val evAbsences: (Int) -> String = { "Assenze: $it" }
    override val evTrendUp = "in crescita"
    override val evTrendDown = "in calo"
    override val ftTitle = "Test fisici"
    override val ftNew = "Nuovo test"
    override val ftNone = "Nessun test: scatto, spider, salto e yo-yo, con la data."
    override val ftSprint = "Scatto 20 m (s)"
    override val ftSpider = "Spider test (s)"
    override val ftJump = "Salto in lungo da fermo (cm)"
    override val ftYoyo = "Yo-yo test (livello)"
    override val rkTitle = "Classifica"
    override val rkNow: (String) -> String = { "Classifica: $it" }
    override val rkNone = "Classifica non scritta"
    override val rkUpdate = "Aggiorna la classifica"
    override val rkHint = "Es. 4.2: le classifiche di prima restano nella storia."
    override val seTitle = "Classifica e tornei"
    override val seAdd = "Aggiungi un torneo"
    override val seName = "Torneo"
    override val sePlace = "Dove"
    override val seNone = "Nessun torneo in programma."
    override val mmTitle = "Risultati da fuori"
    override val mmAdd = "Aggiungi un risultato"
    override val mmEvent = "Torneo o campionato"
    override val mmOpponent = "Avversario"
    override val mmOppRank = "Classifica dell'avversario"
    override val mmScore = "Punteggio (dal lato dell'allievo)"
    override val laPresent = "Presente"
    override val laAbsent = "Assente"
    override val laExcused = "Giustificato"
    override val laRecovery = "Lezione di recupero"
    override val laRecoveryHint = "Non scala dal pacchetto: recupera un'assenza giustificata."
    override val laToRecover: (Int) -> String = { "Da recuperare: $it" }
    override val ccTitle = "I miei corsi"
    override val ccToMark: (Int) -> String = { "$it da segnare" }
    override val ccToSend = "Presenze da mandare alla segreteria"
    override val ccSent: (String) -> String = { "Presenze mandate il $it" }
    override val ccNothingYet = "Segna le presenze lezione per lezione, poi mandale alla segreteria."
    override val ccSendAttendance = "Manda le presenze"
    override val ccLessonNote = "Cosa avete fatto (va nel diario di chi c'era)"
    override val ccNotYet = "La lezione non c'è ancora stata."
    override val ccIncomingTitle = "Scheda corso"
    override val ccIncomingHint = "Il corso va in Allievi › I miei corsi e gli iscritti diventano tuoi allievi, con i contatti dei genitori. Le presenze le segni lì e le rimandi alla segreteria."
    override val ccAccept = "Aggiungi ai miei corsi"
    override val ccUpdate = "Aggiorna il corso"
    override val ccAttendanceTitle = "Presenze dall'allenatore"
    override val ccAttReady = "Le presenze si aggiungono al corso: per ogni lezione vale quella dell'allenatore."
    override val ccAttSame = "Queste presenze ci sono già."
    override val ccAttBadCode = "Il codice non è quello della scheda corso mandata: le presenze non si registrano."
    override val ccAttNotFound = "Il corso non c'è in questo telefono."
    override val ccAttendanceApplied = "Presenze registrate"
    override val ccLessonsMarked: (Int) -> String = { if (it == 1) "1 lezione segnata" else "$it lezioni segnate" }
    override val ccFrom: (String) -> String = { "da $it" }
    override val ccSendToCoach = "Manda all'allenatore"
    override val ccCardText: (String, Int) -> String = { a, b -> "Corso $a: $b iscritti" }
    override val ccCardHowTo = "Apri il file con Tennis Score Manager (Condividi › TSM): il corso va tra i tuoi con gli allievi; le presenze le rimandi da lì."
    override val ccFilePrefix = "Corso"
    override val ccAttendancePrefix = "Presenze"
    override val ccAttendanceText: (String, Int) -> String = { a, b -> "Presenze del corso $a: $b lezioni segnate" }
    override val ccPropose = "Proponi alla segreteria"
    override val ccProposeHint = "Per iscriverlo a un corso: alla segreteria arrivano i suoi dati e i contatti."
    override val ccLevel = "Livello"
    override val ccProposalPrefix = "Allievo"
    override val ccProposalText: (String) -> String = { "Ti propongo un allievo nuovo: $it" }
    override val ccProposalTitle = "Allievo proposto dall'allenatore"
    override val ccProposalCourse = "Iscrivilo al corso"
    override val ccNoCourse = "Nessun corso per ora"
    override val ccProposalAdd = "Aggiungi"
    override val ccProposalApplied: (String) -> String = { "$it aggiunto ai giocatori" }
    override val ccMatchPrefix = "Partita"
    override val ccMatchShare = "File della partita (per l'allenatore)"
    override val cmMonth = "Riepilogo del mese"
    override val cmMonthHint = "Lezioni, ore e incassi del mese"
    override val cmMonthTitle: (String) -> String = { "Riepilogo $it" }
    override val cmPrivate: (Int, String, Int) -> String = { a, b, c -> "Lezioni private: $a ($b), $c allievi" }
    override val cmCourses: (Int, String) -> String = { a, b -> "Lezioni dei corsi: $a ($b)" }
    override val cmPresence: (Int) -> String = { "presenze $it%" }
    override val cmPaid: (String) -> String = { "Pacchetti incassati: $it" }
    override val cmSend = "Manda alla segreteria"
    override val cmEmpty = "Niente in questo mese."
    override val rpAll = "Report a tutti"
    override val rpText: (String) -> String = { "Il report degli ultimi 30 giorni $it, in allegato." }
    override val dictNote = "Detta una nota"
    override val dictPrompt = "Parla: cosa ha fatto bene, cosa migliorare"
    override val dictNoApp = "Su questo telefono non c'è la dettatura vocale (serve l'app di Google o un'altra app di riconoscimento vocale)."
    override val dictAdded = "Nota aggiunta al diario"
    override val dictMic = "Detta"
    override val rcReceipt = "Ricevuta"
    override val rcSend = "Manda all'allievo"
    override val rcPrint = "Stampa"
    override val rcFailed = "Il PDF non si è potuto fare."
    override val rgTitle = "Registro presenze"
    override val rgShort = "Registro"
    override val rgPdf = "Registro presenze (PDF)"
    override val rgTotal = "Totale"
    override val rgLegend = "✓ presente · ✗ assente · — lezione annullata · vuoto: da segnare"
    override val rcPack: (Int) -> String = { "Pacchetto di $it lezioni" }
    override val rcText: (String) -> String = { "In allegato la ricevuta n. $it. Grazie!" }
    override val rcFor: (String, String) -> String = { g, n -> "$g, per $n" }
    override val xlSave = "Salva in Excel"
    override val xlStudent = "Allievo"
    override val xlNumber = "Numero"
    override val xlReceipts = "Ricevute"
    override val ccDeskTitle = "Allenatore da PC"
    override val ccDeskHint = "Allievi e ricevute dal computer"
    override val ccDeskNote = "I dati restano sul telefono: la pagina li legge da lì."
    override val ccDeskPrint = "Stampa la pagina"
    override val ccDeskReport30 = "Report 30 giorni (PDF)"
    override val ccDeskReportAll = "Report completo (PDF)"
    override val ccDeskSaveAttendance = "Salva le presenze"
    override val ccDeskSent = "Le presenze si mandano alla segreteria dal telefono (I miei corsi › Manda le presenze)."
    override val ccUpload = "Carica un file"
    override val ccUploadHint = "Un file ricevuto su WhatsApp Web o per email: risultato dal campo, presenze dell'allenatore, allievo proposto."
    override val calAdd = "Aggiungi al calendario"
    override val calShort = "Calendario"
    override val calRepeat = "Ogni settimana nel calendario"
    override val calNoApp = "Su questo telefono non c'è un'app del calendario."
    override val rmChannel = "Promemoria"
    override val rmSend = "Presenze del corso da mandare"
    override val rmMatch = "Oggi giochi"
    override val rmSetting = "Promemoria"
    override val rmSettingHint = "Lezioni di domani, presenze da mandare, partita del giorno: notifiche sul telefono."
    override val rmTomorrow: (Int) -> String = { if (it == 1) "Domani 1 lezione: avvisa gli allievi" else "Domani $it lezioni: avvisa gli allievi" }
    override val pcSend = "Manda la scheda progressi"
    override val pcTitle = "Scheda progressi"
    override val pcHint = "I progressi che ti manda l'allenatore: valutazione, obiettivi, test, classifica e prossime lezioni. Li trovi in Progressi."
    override val pcSave = "Salva nei miei progressi"
    override val pcSection = "Dal mio allenatore"
    override val pcText = "Ecco la tua scheda progressi: aprila con Tennis Score Manager (Condividi › TSM) e la trovi in Progressi."
    override val pcFrom: (String) -> String = { "dal tuo allenatore $it" }
    override val pcUpdated: (String) -> String = { "aggiornata il $it" }
    override val pcNext: (String) -> String = { "Prossima lezione: $it" }
    override val pcLessonsLeft: (Int) -> String = { if (it == 1) "Ti resta 1 lezione nel pacchetto" else "Lezioni rimaste nel pacchetto: $it" }
    override val ibHint = "Convocazioni, schede e risultati arrivati dal server del circolo: tocca per aprirli uno alla volta."
    override val ibNew = "Nuovo dal circolo"
    override val ibApplied = "Registrato dal campo"
    override val ibSentServer = "Mandato alla segreteria dal server del circolo."
    override val ibTitle: (Int) -> String = { if (it == 1) "Dal circolo: 1 file da aprire" else "Dal circolo: $it file da aprire" }
    override val ccNew = "Nuovo corso"
    override val ccNewHint = "Gruppi, preagonistica, camp"
    override val ccName = "Nome del corso"
    override val ccSlots = "Orari"
    override val ccAddSlot = "Aggiungi l'orario"
    override val ccPickStudents = "Allievi del corso"
    override val ccOwn = "Corso tuo: le presenze restano qui, non si mandano alla segreteria."
    override val ccOwnTag = "Corso mio"
    override val ccClubCourses = "Corsi della segreteria"
    override val ccColor = "Colore"
    override val pkOnlyChosen = "Solo i selezionati"
    override val pkAllShown = "Scegli quelli mostrati"
    override val pkAll = "Tutti"
    override val pkNone = "Nessuno"
    override val pkAddGroup = "Aggiungi un gruppo…"
    override val pkClear = "Togli tutti"
    override val pkChosen: (Int) -> String = { if (it == 1) "1 scelto" else "$it scelti" }
    override val pkMore: (Int) -> String = { "Altri $it: scrivi un nome per cercarli" }
    override val ccLessonsCount = "Numero di lezioni"
    override val ccSkipHolidays = "Salta le feste"
    override val ccSkipHolidaysHint = "Le lezioni nei giorni di festa nazionale non contano e risultano annullate (si rimettono dall'appello)."
    override val hdHoliday = "Festa"
    override val ccEndAuto: (String) -> String = { "Fine: $it (calcolata)" }
    override val bzTitle = "I miei impegni"
    override val bzNew = "Impegno"
    override val bzHint = "I giorni in cui non ci sei: sono in arancione nel calendario e ti avvisano se una lezione ci cade."
    override val bzBusy = "Occupato"
    override val bzVacation = "Ferie"
    override val bzTournament = "Torneo"
    override val bzSick = "Malattia"
    override val bzOther = "Altro"
    override val bzNote = "Nota (facoltativa)"
    override val bzNone = "Nessun impegno in programma."
    override val bzFrom = "Dal"
    override val bzTo = "Al"
    override val bzClashHint = "Le lezioni dei corsi si annullano dall'appello, quelle private dall'agenda."
    override val ccSkipBusy = "Salta i miei impegni"
    override val ccSkipBusyHint = "Anche le lezioni nei tuoi giorni occupati non contano e risultano annullate."
    override val pfFilePrefix = "Profilo"
    override val pfNotProfile = "Questo QR non è un profilo TSM."
    override val pfSend = "Passa il profilo"
    override val pfSendHint = "A un nuovo circolo o allenatore: scegli i dati da mandare. Note, diario, valutazioni e pagamenti restano qui."
    override val pfAlways = "Nome, cognome e soprannome vanno sempre."
    override val pfPhoto = "Foto"
    override val pfContacts = "Telefono ed email"
    override val pfBirth = "Data di nascita e sesso"
    override val pfPlay = "Mano, rovescio e circolo"
    override val pfBody = "Altezza e peso"
    override val pfGuardian = "Genitore o tutore"
    override val pfFitp = "Tessera FITP e classifica"
    override val pfMedical = "Certificato medico"
    override val pfMedicalHint = "È un dato sanitario: mandalo solo se la persona è d'accordo."
    override val pfAsFile = "Manda il file"
    override val pfAsFileHint = "WhatsApp, email, Telegram…: si apre con Condividi › TSM. Con la foto."
    override val pfAsQr = "Mostra il QR"
    override val pfAsQrHint = "Telefono contro telefono, senza foto: l'altro lo legge con Ricevi un profilo."
    override val pfReceive = "Ricevi un profilo (QR)"
    override val pfScanPrompt = "Inquadra il QR del profilo"
    override val pfIncomingTitle = "Profilo arrivato"
    override val pfNew = "Giocatore nuovo"
    override val pfAddAsNew = "Aggiungi come nuovo"
    override val pfAsStudent = "Tra i miei allievi"
    override val pfAsMember = "Iscrivi come socio"
    override val pfAdd = "Aggiungi"
    override val pfComplete = "Completa"
    override val pfNothing = "Solo il nome: non c'è altro da mandare."
    override val pfShareText: (String) -> String = { "Il profilo di $it per Tennis Score Manager: aprilo con TSM (Condividi › TSM)." }
    override val pfAdded: (String) -> String = { "$it aggiunto ai giocatori" }
    override val pfCompleted: (String) -> String = { "Scheda di $it completata" }
    override val pfFrom: (String) -> String = { "Da: $it" }
    override val pfExisting: (String) -> String = { "C'è già $it: si completa con i dati che mancano, niente si cancella." }
    override val pfQrTitle: (String) -> String = { "Profilo di $it" }
    override val scMove = "Sposta"
    override val scMoveTitle = "Sposta la lezione"
    override val scMoveHint = "Resta la stessa lezione nel registro: cambiano solo giorno, ora o campo."
    override val scMoveTo = "Nuovo giorno"
    override val scMakeup = "Recupero in fondo al corso"
    override val scMoveBack = "Rimetti com'era"
    override val scMovedTitle = "Lezione spostata"
    override val scNotifyMoved = "Sposta e avvisa gli iscritti"
    override val scMoveHoliday = "Quel giorno è festa"
    override val scMakeupOn: (String) -> String = { "Recupero: $it" }
    override val scMovedFrom: (String) -> String = { "Spostata dal $it" }
    override val scMovedNotice: (String) -> String = { "La lezione del corso $it è spostata:" }
    override val blkYearly = "Ogni anno"
    override val blkYearlyHint = "Si ripete ogni anno negli stessi giorni: festa del patrono, chiusura estiva."
    override val blkPatron = "Festa del patrono"
    override val clClosed = "Circolo chiuso"
    override val scSkipDays = "Salta feste e chiusure"
    override val scSkipDaysHint = "Le lezioni nelle feste nazionali e nei giorni di chiusura del circolo (Non prenotabili su tutti i campi per tutto il giorno) non contano e risultano annullate."
    override val clCancelThem = "Annulla quelle lezioni"
    override val clKeepThem = "Lasciale"
    override val clLessonsHit: (Int) -> String = { if (it == 1) "1 lezione dei corsi cade in questi giorni" else "$it lezioni dei corsi cadono in questi giorni" }
    override val agMonth = "Mese"
    override val agList = "Elenco"
    override val agDayEmpty = "Niente in programma."
    override val scCoachAway: (String) -> String = { "Istruttore assente: $it" }
    override val scCoachAwayCount: (Int) -> String = { if (it == 1) "1 lezione con l'istruttore assente" else "$it lezioni con l'istruttore assente" }
    override val pfOfficeSent = "Profilo arrivato alla segreteria."
    override val pfOfficeFailed = "Non arrivato: controlla la rete o manda il file."
    override val pfToOffice: (String) -> String = { "Manda alla segreteria di $it" }
    override val pfReceiveFile = "Ricevi un profilo (file)"
    override val bpTitle = "Proteggi i backup con una password"
    override val bpHint = "I backup (anche le copie automatiche in Documenti) si aprono solo con la password: se finiscono su Drive o in altre mani, i dati restano chiusi. Se la dimentichi non si aprono più. Le copie automatiche di prima, senza password, vengono sostituite da una protetta."
    override val bpNew = "Password (almeno 6 caratteri)"
    override val bpAgain = "Ripeti la password"
    override val bpMismatch = "Le due password non sono uguali, o sono più corte di 6 caratteri."
    override val bpChange = "Cambia la password dei backup"
    override val bpAsk = "Questo backup è protetto: scrivi la password."
    override val bpWrong = "Password sbagliata."
    override val bpSet = "Password messa: i backup sono protetti."
    override val bpRemoved = "Password tolta: i prossimi backup non sono protetti."
    override val bpLocked = "protetto"
    override val strokeStar = "Metti tra i migliori colpi"
    override val strokeUnstar = "Togli dai migliori colpi"
    override val strokeBest = "I migliori colpi"
    override val strokeBestHint = "I colpi con la stella: esempi da rivedere e da confrontare. Il loro video resta anche con «Solo i video»."
    override val trainReplayLast = "Rivedi l'ultimo"
    override val trainReplayPaused = "Allenamento in pausa: Riprendi (o il tasto grande) quando hai finito di rivedere."
    override val fxTitle = "Da guardare col maestro"
    override val fxHint = "Possibili problemi trovati dalle misure: sono stime da un video di lato, da confermare col maestro."
    override val fxVsBest = "Confronto coi tuoi migliori colpi"
    override val fxVsIn = "Confronto coi colpi dentro di questa sessione"
    override val fxUsual = "di solito"
    override val fxOutsRecurring = "Nei colpi fuori torna spesso"
    override val fxElbowBent = "Gomito piegato all'impatto"
    override val fxKneesStiff = "Gambe poco piegate"
    override val fxContactLow = "Impatto basso"
    override val fxTossTilted = "Braccio del lancio inclinato"
    override val fxContactBehind = "Impatto dietro al corpo"
    override val fxPrepShort = "Preparazione corta"
    override val fxFinishLow = "Finale basso"
    override val fxElbowLess = "Gomito più piegato del solito"
    override val fxKneesLess = "Gambe meno piegate del solito"
    override val fxContactLower = "Impatto più basso del solito"
    override val fxContactLater = "Impatto più indietro del solito"
    override val fxPrepShorter = "Preparazione più corta del solito"
    override val fxFinishLower = "Finale più basso del solito"
    override val psTrunk = "Busto (dalla verticale)"
    override val psShoulders = "Linea delle spalle"
    override val psStance = "Base (distanza dei piedi)"
    override val lessonShot = "Lezione"
    override val lessonRecord = "Registra la lezione"
    override val lessonRecordHint = "Telefono fisso a fondo campo e braccialetto al polso di chi gioca: ogni colpo riconosciuto diventa una clip, messa da sola tra dritti, rovesci, servizi e volée. Non serve premere niente; subito dopo un colpo il tasto grande lo segna dentro, il piccolo fuori."
    override val lessonCount: (Int) -> String = { n -> if (n == 1) "Lezione · 1 colpo" else "Lezione · $n colpi" }
    override val lessonWaiting = "Lezione · ogni colpo riconosciuto diventa una clip"
    override val lessonAgenda: (String) -> String = { t -> "Lezione dell'agenda: $t" }
    override val lessonMarkHint = "Dentro o fuori (facoltativo): subito dopo il colpo"
    override val vsGuess: (String) -> String = { x -> "Dal video sembra: $x" }
    override val vsMove: (String) -> String = { x -> "Sposta tra: $x" }
    override val vsMoved = "Colpo spostato: l'analisi si rifà nel colpo giusto"
    override val vsUnknown = "Il braccialetto non l'ha riconosciuto"
    override val lessonFolder = "Lezioni"
    override val lessonNoBand = "Nessun braccialetto collegato: senza, la lezione non registra i colpi."
    override val fps60Title = "Video a 60 fotogrammi al secondo"
    override val fps60Hint = "Movimenti più nitidi al rallentatore; i video occupano quasi il doppio."
    override val kcTitle = "Catena cinetica (in prova)"
    override val kcHint = "Quando ogni parte arriva alla sua velocità massima, rispetto all'impatto: nel colpo ideale dalle gambe al polso. Stima da un video di lato e con pochi fotogrammi al secondo: da prendere con cautela."
    override val kcLegs = "Gambe"
    override val kcHips = "Anche"
    override val kcShoulders = "Spalle"
    override val kcElbow = "Gomito"
    override val kcWrist = "Polso"
    override val kcInOrder = "In ordine: dalle gambe al polso"
    override val kcOutOfOrder: (String, String) -> String = { a, b -> "Fuori ordine: $a prima di $b" }
    override val anAnnotate = "Annota"
    override val anArrow = "Freccia"
    override val anCircle = "Cerchio"
    override val anDraw = "A mano"
    override val anUndo = "Togli l'ultimo"
    override val anVoice = "Nota vocale"
    override val anVoiceStop = "Ferma"
    override val anVoicePlay = "Ascolta"
    override val anSaved = "Nota salvata con la clip"
    override val anNotes = "Note sulla clip"
    override val anNoMic = "Per la nota vocale serve il permesso del microfono"
    override val anHint = "Trascina sull'immagine per disegnare; la nota vocale si registra e si ascolta qui."
    override val bzClash: (Int) -> String = { if (it == 1) "1 lezione cade nei tuoi impegni" else "$it lezioni cadono nei tuoi impegni" }
    override val ccDeleteAsk: (String) -> String = { "Togliere il corso $it e le sue presenze?" }
    override val mrWinner: (String) -> String = { "Vince $it" }
    override val mrPending: (String) -> String = { "Risultato da mandare: $it" }
    override val mrConflict: (String) -> String = { "Nel tabellone c'è già un altro risultato ($it): vuoi sostituirlo?" }

    override val todoTitle: (Int) -> String = { "Da fare ($it)" }
    override val wzStep: (Int, Int) -> String = { a, b -> "Passo $a di $b" }
    override val fsTitle: (Int, Int) -> String = { a, b -> "Primi passi · $a di $b" }
    override val fsHide = "Nascondi"
    override val fsName = "Scrivi il tuo nome"
    override val fsBands = "Collega i braccialetti"
    override val fsFirstMatch = "Gioca la prima partita"
    override val fsFirstStudent = "Aggiungi il primo allievo"
    override val fsFirstLesson = "Metti la prima lezione in agenda"
    override val fsClubName = "Scrivi il nome del circolo"
    override val fsCourts = "Aggiungi i campi"
    override val fsFirstMember = "Iscrivi il primo socio"
    override val fsFirstFee = "Crea la prima quota"
    override val mfTitle: (Int) -> String = { "Altre funzioni ($it spente)" }
    override val moreActions = "Altre azioni"
    override val stTabCard = "Scheda"
    override val stTabLessons = "Lezioni"
    override val stTabTraining = "Allenamento"
    override val planManage = "Campi, orari e chiusure"
    override val wzWhen = "Quando e dove"
    override val wzWho = "Chi gioca"
    override val wzPay = "Prezzo e ripetizione"
    override val wzTournament = "Il torneo"
    override val wzFormula = "Formula e regole"
    override val wzDates = "Date e iscrizioni"
    override val wzFee = "La quota"
    override val wzWhoPays = "A chi addebitarla"
    override val wzNoMembers = "Non ci sono ancora soci: potrai addebitarla più avanti dalla quota o dalla scheda di ciascuno."
    override val wzChargeAsk = "Addebitarla subito a tutti i soci, o più avanti a mano a chi serve?"
    override val wzChargeAll: (Int) -> String = { "A tutti i soci ($it)" }
    override val wzChargeLater = "Più avanti, a mano"
    override val wzCourse = "Il corso"
    override val wzSchedule = "Giorni e orari"
    override val wzSeats = "Posti e quota"
    override val bwTitle = "Collega i braccialetti passo passo"
    override val bwPrep = "Prepara il telefono"
    override val bwPrepHint = "Il telefono cerca i braccialetti vicini col Bluetooth: servono il Bluetooth acceso, il permesso e la posizione attiva. Tocca i pulsanti finché sono tutti verdi."
    override val bwBandHint: (String) -> String = { n -> "Accendi il braccialetto di $n e tienilo vicino al telefono, poi sceglilo qui sotto. Con Identifica si illumina: così sei sicuro che sia quello giusto." }
    override val bwReady = "Pronti"
    override val bwDoneHint = "Valgono per tutte le partite: non serve rifarlo ogni volta. Se i giocatori sono invertiti, scambiali col pulsante qui sotto."
    override val dvRemotes: (Int) -> String = { if (it == 0) "Nessuno associato" else "$it associati" }
    override val dvOn = "Acceso"
    override val dvOff = "Spento"
    override val egStudentsTitle = "Il tuo primo allievo"
    override val egStudents1 = "Tocca Nuovo allievo e scrivi nome e cognome."
    override val egStudents2 = "Se ha già l'app, fatti mandare il suo profilo col QR."
    override val egStudents3 = "Dalla sua scheda: Allena i colpi, lezioni, obiettivi e report."
    override val egMembersTitle = "Il primo socio"
    override val egMembers1 = "Tocca Nuovo socio e scegli il giocatore, o crealo."
    override val egMembers2 = "Segna tessera, certificato medico e consensi."
    override val egMembers3 = "Le quote si addebitano da Quote e pagamenti, a tutti in un tocco."
    override val egTournamentsTitle = "Il primo torneo"
    override val egTournaments1 = "Tocca Nuovo torneo: nome, formula e date, un passo alla volta."
    override val egTournaments2 = "Iscrivi i giocatori, poi fai il sorteggio."
    override val egTournaments3 = "Le partite si segnano col segnapunti dal ruolo Tu: il risultato torna qui."
    override val egFeesTitle = "La prima quota"
    override val egFees1 = "Tocca Nuova quota: nome, importo e scadenza."
    override val egFees2 = "Addebitala a tutti i soci in un tocco, o a mano a chi serve."
    override val egFees3 = "Quando pagano, segna il pagamento: la ricevuta è pronta."

    override val cmNone = "Nessuna da giocare adesso"
    override val cmEmptyText = "Qui compaiono le partite di tornei, squadre e sfide del tuo circolo quando sono pronte da giocare: le segni col segnapunti e il risultato torna al circolo. Arrivano con la scheda partita della segreteria o, se sei nel circolo, da sole."

    override val strapPartnersAdd = "Doppio: aggiungi le fasce dei compagni"
    override val heartPartners = "compagni"
    override val heartFirsts = "primi giocatori"

    override val resumeMatch = "Riprendi partita"

    override val cnTabNotes = "Note"
    override val cnGeneral = "Nota generale"
    override val cnGeneralHint = "Obiettivi e cose da ricordare sempre"
    override val cnNewHint = "Scrivi o detta una nota…"
    override val cnAdd = "Aggiungi nota"
    override val cnNone = "Ancora nessuna nota: scrivila o dettala qui sopra."
    override val cnSearch = "Cerca nelle note"
    override val cnAll = "Tutto"
    override val cn30 = "30 giorni"
    override val cn90 = "3 mesi"
    override val cnYear = "12 mesi"
    override val cnTagAll = "Tutte"
    override val cnTagNone = "Senza argomento"
    override val cnTactics = "Tattica"
    override val cnFitness = "Fisico"
    override val cnMental = "Testa"
    override val cnCount: (Int) -> String = { if (it == 1) "1 nota" else "$it note" }
    override val cnDelete = "Elimina nota"
    override val pcStrokes = "Allenamento dei colpi"
    override val pcNotes = "Dal tuo maestro"
    override val cnShared = "Visibile all'allievo (va nella scheda progressi)"
    override val cnDeleteAsk = "Eliminare questa nota? Non si può annullare."
    override val cnReport = "Resoconto"
    override val cnReportTitle: (String) -> String = { "Note dell'allenatore su $it" }
    override val cnAsk = "Chiedi un riassunto"
    override val cnAskHint = "L'app prepara la richiesta con le note che vedi (filtri compresi) e la passa all'assistente che scegli tu (Gemini, ChatGPT, Claude…). Le note escono dal telefono: controlla che non ci sia niente che non vuoi condividere."
    override val cnAskRequest = "Cosa vuoi sapere?"
    override val cnAskProgress = "Cosa è migliorato e cosa lavorare adesso"
    override val cnAskParents = "Un messaggio breve per i genitori"
    override val cnAskPlan = "Un piano per le prossime 4 lezioni"
    override val cnAskFirstName = "Solo il nome, senza cognome"
    override val cnAskSends: (Int) -> String = { if (it == 1) "Si passa 1 nota" else "Si passano $it note" }
    override val cnAskOpen = "Apri l'assistente"
    override val cnAskPrompt: (String, String) -> String = { name, req -> "Sono un allenatore di tennis. Qui sotto ci sono le mie note sull'allievo $name, dalla più vecchia alla più recente (data, ora, argomento). Rispondi in italiano, in modo breve e pratico, usando solo quello che c'è nelle note.\n\nRichiesta: $req" }

    override val reportWithNotes = "Con le note dell'allenatore"
    override val reportWithNotesHint = "Nota generale e note del periodo, divise per argomento. Spegnilo se sono solo per te."

    override val trModeStroke = "Un colpo"
    override val trModeStrokeHint = "Scegli il colpo e dopo ognuno segni dentro o fuori: percentuale e progressi."
    override val trModeLesson = "Tutta la lezione"
    override val trModeLessonHint = "Non premi niente: ogni colpo diventa una clip, divisa da sola per tipo."

    override val dlTitle = "Raccolta di esercizi"
    override val dlHint = "Esercizi illustrati per colpo e livello"
    override val dlFromLibrary = "Esercizi pronti da aggiungere ai tuoi"
    override val dlReturn = "Risposta"
    override val dlOverhead = "Smash"
    override val dlFootwork = "Gioco di gambe"
    override val dlBeginner = "Principiante"
    override val dlIntermediate = "Intermedio"
    override val dlAdvanced = "Avanzato"
    override val dlPlayers = "Giocatori"
    override val dlPlayersN: (Int) -> String = { if (it == 1) "1 giocatore" else "$it giocatori" }
    override val dlCount: (Int) -> String = { if (it == 1) "1 esercizio" else "$it esercizi" }
    override val dlNone = "Nessun esercizio con questi filtri."
    override val dlOriginal = "Testi e disegni scritti per l'app. Per ora in italiano."
    override val dlLegend = "Il campo visto da dietro A. La palla vola ad arco, un colore per ogni colpo in ordine (1 rosso, 2 arancio, 3 giallo, 4 azzurro); gli ovali col numero: dove deve arrivare. Tratteggio: chi si sposta; riquadro tratteggiato: dove tornare. In arancio col cesto: chi lancia le palle; triangoli: coni."
    override val dlGoal = "Obiettivo"
    override val dlHow = "Come si fa"
    override val dlEasier = "Più facile"
    override val dlHarder = "Più difficile"
    override val dlSafety = "Da adattare all'età e alla condizione di chi si allena; non sostituisce il parere di un medico o di un preparatore."
    override val dlAdd = "Aggiungi ai miei esercizi"

    override val dlUse = "Usa questo esercizio"
    override val dlReady: (String) -> String = { "Esercizio scelto ($it): premi Inizia" }

    override val dlShots: (Int, Int) -> String = { a, b -> if (a == b) "Colpo $a" else "Colpi $a-$b" }

    override val drillMineCount: (Int) -> String = { "$it esercizi per questo colpo: tocca Cambia per sceglierne un altro" }

    override val dlStart = "Avvia esercizio"
    override val dlAdded = "Aggiunto ai tuoi esercizi"
    override val dlInList = "Già nei miei esercizi"

    override val trainStartKeys = "Si avvia anche col tasto grande del braccialetto o con un clic del telecomando."
    override val dlTimer = "Avvia con il timer"
    override val dtPrep = "Preparati"
    override val dtWork = "Lavoro"
    override val dtRest = "Recupero"
    override val dtDone = "Finito"
    override val dtPause = "Pausa"
    override val dtResume = "Riprendi"
    override val dtStop = "Ferma il timer"
    override val dtVoiceOff = "La voce è spenta: il timer si vede ma non parla."
    override val dtSayLast = "Ultimo giro: via!"
    override val dtSayTen = "Ancora dieci secondi"
    override val dtSayDone = "Finito, ottimo lavoro!"
    override val dtRound: (Int, Int) -> String = { a, b -> "Giro $a di $b" }
    override val dtSayGo: (Int, Int) -> String = { a, b -> "Giro $a di $b: via!" }
    override val dtSayRest: (Int) -> String = { "Recupero, $it secondi" }
    override val dtPlan: (Int, Int, Int) -> String = { r, w, p -> "$r giri · lavoro $w s · recupero $p s" }
}

object EnStrings : Strings {
    override val playerTag: (Int) -> String = { "P$it" }
    override val datePattern = "EEEE, d MMMM yyyy"

    override val setupTitle = "New match"
    override val clubSection = "Club and court"
    override val clubName = "Tennis club name"
    override val courtNumber = "Court number"
    override val singles = "Singles"
    override val doubles = "Doubles"
    override val doublesHint = "In doubles enter two names per team: scoring follows the ITF doubles rules."
    override val sportSection = "Sport"
    override val sportTennis = "Tennis"
    override val sportPadel = "Padel"
    override val padelHint = "Same rules as tennis: doubles and golden point are already set, but you can change them."
    override val player1 = "Player 1"
    override val player2 = "Player 2"
    override val playerName = "Name"
    override val clearFields = "Clear fields"
    override val next = "Next"
    override val back = "Back"

    override val optionsTitle = "Mode and rules"
    override val modeSection = "Play mode"
    override val modeReferee = "Umpire"
    override val modeBands = "Wristbands"
    override val modeRefereeHint = "Points are scored on the phone, like a chair umpire."
    override val modeBandsHint = "Each player scores with the big button on their own wristband."
    override val modeRemotes = "Remotes"
    override val modeRemotesHint = "Each player scores with a Bluetooth selfie remote (€1–3): one click = point, double click or long press = undo. If the remote has two buttons, the other one undoes with a single click."
    override val remotesHowTo = "1. Pair the remotes in the phone's Bluetooth settings, like a keyboard. 2. Tap “Assign” under the player and press the button for the point on their remote: a second button, if any, will undo."
    override val bluetoothSettings = "Bluetooth settings"
    override val remoteFor: (String) -> String = { "$it's remote" }
    override val noRemote = "None"
    override val remoteConnected = "Connected"
    override val remoteNotConnected = "Not connected: press a key to wake it up"
    override val assignRemote = "Assign"
    override val removeRemote = "Remove"
    override val pressRemoteKey = "Press a key on the remote…"
    override val remotePressed = "Key received"
    override val remotesScreenOn = "Keep the app open during the match: the screen stays on by itself. With the screen locked or another app in front, the keys don't get through."
    override val requirements = "Requirements"
    override val bluetooth = "Bluetooth"
    override val location = "Location permission"
    override val locationServices = "Location on"
    override val enable = "Turn on"
    override val allow = "Allow"
    override val ok = "OK"
    // Fasce cardio
    override val heartSection = "Heart rate"
    override val heartRate = "Heart rate straps"
    override val heartRateHint = "Heart rate and calories from Bluetooth chest straps (Coospo, Magene, Polar, Garmin…), in any mode."
    override val heartHowTo = "Wet the electrodes, put the strap on and pick it below: each player's strap only needs picking once."
    override val strapFor: (String) -> String = { "$it's strap" }
    override val noStrap = "None"
    override val strapSearching = "Searching for straps…"
    override val strapConnected = "Connected"
    override val strapConnecting = "Connecting…"
    override val strapWaiting = "Waiting: put it on and wet the electrodes"
    override val strapNoContact = "Not touching the skin"
    override val strapRelayed = "Via second phone"
    override val strapNoDrops = "no dropouts"
    override val strapDrops: (Int, Int) -> String = { n, s -> "$n ${if (n == 1) "dropout" else "dropouts"} ($s s)" }
    override val relayTitle = "Second phone"
    override val relayHint = "With one phone behind each baseline, straps and bands always have a phone nearby: the second one hears them and acts as a bridge to this one, which keeps the match, and it can show the scoreboard. This phone creates its own network, with no SIM or data needed, and the other one joins it by itself by scanning the code."
    override val relayMain = "Use a second phone"
    override val relayJoin = "Act as second phone"
    override val relayShowCode = "Show the code"
    override val relayShowQr = "On the other phone, in page 2 › Second phone, tap Act as second phone and scan this code."
    override val relayScanPrompt = "Scan the main phone's code"
    override val relayNoSatellite = "No second phone connected"
    override val relaySatellites: (String) -> String = { "Second phone connected: $it" }
    override val relayStop = "Stop"
    override val relaySatelliteOn = "This phone is acting as second phone: it follows the straps picked on the main phone and passes the heart rate on. Leave it behind the baseline with the app open."
    override val relayConnected = "Connected to the main phone"
    override val relayDisconnected = "Main phone not reachable: retrying…"
    override val relayPending: (Int) -> String = { "$it readings to send" }
    override val relayPreparing = "Setting up the network…"
    override val relayShowBoard = "Show the scoreboard"
    override val workoutTitle = "Workout"
    override val hcInstall = "Health Connect needs to be updated or installed first"
    override val hcMissing = "Health Connect is not on this phone"
    override val hcFailed = "Health Connect did not accept the workout"
    override val hcSaved = "Saved to Health Connect"
    override val hcSave = "Save to Health Connect"
    override val workoutHint = "Heart rate with the chest strap, no match: laps, HRV and recovery."
    override val workoutPickStrap = "Pick the strap below: wet the electrodes and put it on."
    override val workoutStart = "Start"
    override val workoutPause = "Pause"
    override val workoutResume = "Resume"
    override val workoutLap = "Lap"
    override val workoutEnd = "Finish"
    override val workoutRecovering: (Int) -> String = { "Recovery: $it s left" }
    override val workoutRecoveringHint = "Stay still: it measures how much your heart rate drops in the first minute."
    override val workoutSaveNow = "Save now"
    override val workoutHistory = "Saved workouts"
    override val workoutNone = "No saved workouts."
    override val workoutDuration = "Duration"
    override val workoutHrv = "HRV (RMSSD)"
    override val workoutHrvHint = "Variability between one beat and the next, measured during the workout: compare it with your own similar workouts, not with other people's."
    override val workoutRecovery = "Recovery in 1 minute"
    override val workoutRecoveryHint = "Recovery: how much the heart rate drops in the minute after the end (the more, the better)."
    override val workoutLaps = "Laps"
    override val workoutAvgShort = "avg"
    override val workoutMaxShort = "max"
    override val workoutRecShort = "recovery"
    override val workoutShareCsv = "CSV"
    override val workoutSharePdf = "PDF"
    override val workoutDeleteTitle = "Delete the workout?"
    override val workoutDeleteText = "It will be removed from this phone."
    override val workoutChart = "Heart rate during the workout"
    override val progressTitle = "Progress"
    override val progressFilters = "Filters"
    override val progressPeriod = "Period"
    override val progressPeriodAll = "All time"
    override val progress30 = "30 days"
    override val progress90 = "3 months"
    override val progress365 = "1 year"
    override val progressWeekdays = "Days of the week"
    override val progressOpponent = "Opponent"
    override val progressAnyOption = "All"
    override val progressChoose = "To compare"
    override val progressSelected: (Int, Int) -> String = { a, b -> "$a of $b selected" }
    override val progressSelectAll = "All"
    override val progressSelectNone = "None"
    override val progressNoneMatch = "Nothing matches these filters."
    override val progressHint = "Compare workouts and matches over time to see whether you are improving: a document to share or print."
    override val progressWorkouts = "Workouts"
    override val progressMatches = "Matches"
    override val progressPlayer = "Player"
    override val progressNoPlayers = "No finished matches in the history."
    override val progressCount: (Int) -> String = { n -> if (n == 1) "1 entry" else "$n entries" }
    override val progressTooFew = "At least 2 workouts or matches are needed to compare."
    override val progressFirstHalf = "First half"
    override val progressSecondHalf = "Second half"
    override val progressTrend = "Trend"
    override val progressBetter = "better"
    override val progressWorse = "worse"
    override val progressSame = "steady"
    override val progressList = "List"
    override val progressDate = "Date"
    override val progressResult = "Result"
    override val progressWon = "Won"
    override val progressLost = "Lost"
    override val progressPointsShort = "Points"
    override val progressDfShort = "DF"
    override val progressWinnersShort = "Win."
    override val progressUeShort = "UE"
    override val progressWins = "Matches won"
    override val progressPointsWon = "Points won"
    override val progressPdf = "PDF"
    override val progressPrint = "Print"
    override val relayWifiOff = "This phone's Wi-Fi is off: turn it on (no need to join any network) to get onto the main phone's network."
    override val relayWifiOn = "Turn on Wi-Fi"
    override val relayJoinCamera = "Act as camera"
    override val cameraRoleOn = "This phone acts as a camera: it gets the score from the umpire and puts it on the video."
    override val cameraOpen = "Open the camera"
    override val cameraLiveFailed: (String) -> String = { "Live stream failed: $it" }
    override val cameraNotSupported = "This phone cannot record in 1080p."
    override val cameraSaved: (Int) -> String = { n -> "Video saved in Movies/Tennis Score Manager, with $n points marked." }
    override val cameraSaveFailed: (String) -> String = { "Video saved only in $it" }
    override val cameraPermissions = "Camera and microphone permissions are needed."
    override val cameraConnecting = "Connecting…"
    override val cameraNoReferee = "No umpire: video only"
    override val cameraWaitingScore = "Waiting for the score"
    override val cameraScoreOk = "Score connected"
    override val cameraRec = "Record"
    override val cameraStopRec = "Stop"
    override val cameraGoLive = "Go live"
    override val cameraStopLive = "Stop live"
    override val cameraOverlay = "Overlay"
    override val cameraStreamSettings = "Live: server"
    override val cameraClose = "Close"
    override val cameraStopFirst = "Stop recording and live stream first."
    override val camRemoteTitle = "Camera"
    override val camRemoteOpen = "Camera view and controls"
    override val camRemoteHint = "What the camera phone sees, as it ends up in the video. The controls work as on its own screen."
    override val camRemoteWaiting = "Waiting for the picture…"
    override val camRemoteGone = "Camera not connected"
    override val camRemoteZoom = "Zoom"
    override val camRemoteBattery: (Int) -> String = { "Battery $it%" }
    override val camRemoteFree: (String) -> String = { "Free $it" }
    override val cameraNoStreamKey = "No live stream key: set it on the camera phone (Settings)."
    override val assistTitle = "Framing assistant"
    override val assistButton = "Framing"
    override val assistHint = "Where you put the phone: the app works out the tilt that keeps both baselines and the far player in the video, and tells you which lens to use."
    override val assistDistance = "Distance behind the baseline (m)"
    override val assistHeight = "Lens height above the ground (m)"
    override val assistCourt = "Court"
    override val courtTennisSingles = "Tennis singles"
    override val courtTennisDoubles = "Tennis doubles"
    override val courtPadel = "Padel"
    override val assistTiltIs: (String) -> String = { "Suggested tilt: $it downwards" }
    override val assistFitsWith: (String) -> String = { "The whole court fits with the $it lens." }
    override val assistCornersOut: (String) -> String = { "The near corners of the court stay out even with the $it lens: move the phone further back from the baseline." }
    override val assistMinDistance: (String, String) -> String = { a, b -> "With the $a lens you need at least $b behind the baseline." }
    override val assistTooTall = "Not everything fits vertically: move the phone back or raise it."
    override val assistUseLens: (String) -> String = { "Use the $it lens" }
    override val assistShowLevel = "Show the level"
    override val assistHideLevel = "Hide the level"
    override val assistPitch = "Tilt"
    override val assistLevel = "Level"
    override val assistAimLower: (String) -> String = { "aim $it lower" }
    override val assistAimHigher: (String) -> String = { "aim $it higher" }
    override val assistTurnCw: (String) -> String = { "turn $it clockwise" }
    override val assistTurnCcw: (String) -> String = { "turn $it anticlockwise" }
    override val assistOk = "OK"
    override val assistNoSensor = "This phone has no gravity sensor: no level."
    override val assistCenter = "The sensors can't tell left from right: check on the preview that the net is in the middle."
    override val lensMain = "main"
    override val lensWide = "wide"
    override val cameraLens = "Lens"
    override val cameraLensBusy = "Stop recording and live stream to change lens."
    override val outlineButton = "Outline"
    override val outlineTitle = "Court outline"
    override val outlineShow = "Show the court outline"
    override val outlineHide = "Hide the outline"
    override val outlineHint = "Move the sliders until the drawn lines match the real ones: then distance, height and direction are right and the suggested tilt becomes accurate. The calibration is remembered for this court."
    override val calibDistance = "Distance"
    override val calibHeight = "Height"
    override val calibPan = "Direction"
    override val calibLateral = "Sideways offset"
    override val calibFov = "Field of view"
    override val calibPitch = "Tilt correction"
    override val outlineLoaded: (String) -> String = { "Calibration for $it restored" }
    override val outlineReset = "Reset corrections"
    override val outlineDone = "Done"
    override val cameraStreamHint = "For YouTube: YouTube Studio › Go live › copy the stream key. For other services (Twitch, Facebook, your own server) also change the server (rtmp:// or rtmps://)."
    override val cameraStreamUrl = "RTMP server"
    override val cameraStreamKey = "Stream key"
    override val videoTitle = "Videos"
    override val videoHint = "Matches recorded by the camera phone, to watch point by point."
    override val videoNone = "No videos: record a match with the camera phone (page 2 › Second phone › Act as camera)."
    override val videoPoints: (Int) -> String = { n -> if (n == 1) "1 point" else "$n points" }
    override val videoDeleteTitle = "Delete the video?"
    override val videoDeleteText = "The video is also removed from the gallery, together with its chapters."
    override val videoYoutubeChapters = "YouTube chapters"
    override val videoNoPoints = "This video has no points marked: it was recorded without the umpire's score."
    override val videoPoint = "Point"
    override val videoGame = "Game"
    override val videoSet = "Set"
    override val videoStart = "Start"
    override val videoKind: (String) -> String = { k -> when (k) { "ACE" -> "Ace"; "DOUBLE_FAULT" -> "Double fault"; "WINNER" -> "Winner"; "UNFORCED_ERROR" -> "Unforced error"; "FORCED_ERROR" -> "Forced error"; "ERROR" -> "Error"; else -> k } }
    override val videoImport = "Import video"
    override val videoImportHint = "A video from the phone (even shot with another camera): the points are marked while watching it. The file stays where it is."
    override val videoTagHowTo = "Watch the video and, at the end of each point, tap who won it; then, if you like, how it ended. The score is worked out by itself."
    override val videoTagTooEarly = "Move the video past the last marked point."
    override val videoPointFor: (String) -> String = { "Point $it" }
    override val videoAgainTitle = "Video already imported"
    override val videoAgainText: (Int) -> String = { n -> "This video already has $n marked points. You can reopen it as it is or start over: the marked points are deleted (names and first server stay)." }
    override val videoReopen = "Reopen"
    override val videoRestart = "Start over"
    override val videoRestartAsk: (Int) -> String = { n -> "Delete the $n marked points and start over?" }
    override val videoRestartShort = "Restart"
    override val videoUndoShort = "Undo"
    override val introForm = "Form (last 5)"
    override val formWin = "W"
    override val formLoss = "L"
    override val introLastMeeting = "Last time"
    override val videoChaptersCopied = "Copied: paste them into the video description on YouTube and the games become chapters on the video bar."
    override val videoChaptersFew = "YouTube only shows chapters when there are at least three: mark the points of at least three games."
    override val videoTagStart = "Mark the points"
    override val videoTagDone = "Done marking"
    override val videoTagSetupTitle = "Who is playing?"
    override val videoFirstServer = "Who serves first"
    override val videoTagSetupHint = "Format and rules are the ones on page 2."
    override val hlTitle = "Highlights"
    override val hlBig = "Break, set and match points"
    override val hlRallies = "Long rallies (from the wristbands)"
    override val hlMax = "Maximum length"
    override val hlCustom = "Other length (minutes)"
    override val hlMusic = "Intro and statistics music"
    override val hlMusicPick = "Choose a track"
    override val hlMusicReset = "Use the app's own"
    override val hlMusicHint = "A track from the phone: its beginning is used, with fades. Only use music you have the right to put in your videos."
    override val hlMusicCredit: (String) -> String = { "If you publish the video, credit: $it" }
    override val eventSection = "Tournament"
    override val eventName = "Tournament name"
    override val eventCategory = "Category or draw (e.g. Open, 4.1 limit, Over 45)"
    override val eventRound = "Round (e.g. Quarterfinal, Final)"
    override val eventHint = "Optional: they appear in the summary, the PDF and the highlights statistics."
    override val playerRank = "Ranking (e.g. 4.1, NR)"
    override val hlStats = "Statistics at the end of the video"
    override val hlStatsHint: (Int, Int) -> String = { n, sec -> "$n screens with the match statistics ($sec s) after the points." }
    override val hlStatsNone = "Statistics not available: the video's match is not in the history."
    override val hlLastPoint = "Last point of the match"
    override val hlIntro = "Tournament-style intro (at the start)"
    override val hlIntroHint: (Int) -> String = { "Player presentation ($it s): photo or avatar, ranking and player details, before the points." }
    override val introHeight = "Height"
    override val introClub = "Club"
    override val introRecord = "Wins – losses"
    override val introH2h = "Head to head"
    override val cardTitle: (String) -> String = { "$it statistics" }
    override val cardFinal = "Final"
    override val cardPartial = "Partial"
    override val cardBreakPoints = "Break points"
    override val cardRallies = "Rallies"
    override val cardShortRallies = "Points won up to 8 shots"
    override val cardLongRallies = "Points won with 9+ shots"
    override val hlNone = "No suitable points: mark aces, winners or play with the wristbands."
    override val hlPreview: (Int, String) -> String = { n, t -> "$n points · $t" }
    override val hlHint = "If it is too long, clips are shortened first, then the least important points are left out. The video goes to the gallery."
    override val hlCreate = "Create"
    override val hlMaking: (Int) -> String = { "Editing… $it%" }
    override val hlDone = "Highlights ready, saved in Movies/Tennis Score Manager."
    override val hlFailed = "Editing failed."
    override val hlOrderHint = "Items at the top take precedence: if the video is too long, those at the bottom are left out first."
    override val hlUp = "Move up"
    override val hlDown = "Move down"
    override val coachTitle = "Coach filters"
    override val coachPlayer = "Player"
    override val coachAll = "All"
    override val coachPoint = "Points"
    override val coachWon = "Won"
    override val coachLost = "Lost"
    override val coachServe = "Serve"
    override val coachServing = "Serving"
    override val coachReturning = "Returning"
    override val coachServeKind = "Serve"
    override val coachFirst = "First"
    override val coachSecond = "Second"
    override val coachEnd = "How it ended"
    override val coachSituation = "Situation"
    override val coachBreak = "Break points"
    override val coachSetMatch = "Set and match points"
    override val coachApply = "Apply"
    override val coachClear = "Remove filter"
    override val coachCount: (Int) -> String = { n -> if (n == 1) "1 point" else "$n points" }
    override val coachSummary: (Int, Int) -> String = { n, w -> "$n points · $w won (${if (n > 0) w * 100 / n else 0}%)" }
    override val coachPlay = "Play"
    override val coachNone = "No points with this filter"
    override val replayTitle = "Replay"
    override val replayHint = "From the camera phone: the challenged point from the start, even if some time has passed."
    override val replayLastPoint = "Last point"
    override val replayPrevPoint = "Previous point"
    override val replaySinceLast = "Since the last scored point"
    override val replayWaiting = "Coming from the camera…"
    override val replayFailed = "Replay did not arrive: check that the camera is open and connected."
    override val replayClose = "Close"
    override val replayOnBoard = "Scoreboard"
    override val replayAlsoOnBoard = "Also on the scoreboard"
    override val replayNoCamera = "No camera connected."
    override val cameraReplaySent = "Replay sent to the umpire"
    override val cameraReplayNone = "Replay not available: no video in memory"
    override val relayOwnNetwork: (String) -> String = { "Network created by this phone: $it" }
    override val relayJoinWaiting = "Confirm on screen the connection to the main phone's network."
    override val relayJoinRefused = "Network connection declined: tap Stop and scan the code again."
    override val relayJoinLost = "Main phone's network lost: retrying…"
    override val relayJoinByHand: (String, String) -> String = { n, p -> "In the Wi-Fi settings, connect to the network $n (password $p)." }
    override val heartAge = "Age"
    override val heartWeight = "Weight (kg)"
    override val heartMale = "Man"
    override val heartFemale = "Woman"
    override val heartProfileHint = "Age, weight and sex are only used to estimate calories."
    override val heartStat = "Heart rate"
    override val heartAvg = "Average heart rate"
    override val heartMax = "Maximum heart rate"
    override val heartCalories = "Calories (estimate)"
    override val heartChart = "Heart rate during the match"
    override val heartLine: (Int, Int) -> String = { a, m -> "average $a · max $m bpm" }
    override val caloriesLine: (Int) -> String = { "~$it kcal (estimate)" }
    override val heartZones = "Time in heart rate zones"
    override val zoneName: (Int) -> String = { "Z${it + 1} " + listOf("Very light", "Light", "Moderate", "Hard", "Maximum").getOrElse(it) { "" } }
    override val heartZonesHint = "Zones as a percentage of the maximum heart rate estimated from age (208 − 0.7 × age): the wearer's age is needed."
    override val bandFor: (String) -> String = { "$it's wristband" }
    override val noBand = "None"
    override val bandConnected = "Connected"
    override val bandConnecting = "Connecting…"
    override val bandIdle = "Not connected"
    override val bandOff = "Off"
    override val battery = "Battery"
    override val bandCharging: (Int) -> String = { "Charging $it%" }
    override val bandChargeFull = "Fully charged"
    override val autoSearch = "Searching automatically: switch the wristbands on (side button), they pair by themselves."
    override val autoSearchOff = "The search starts once the requirements above are met."
    override val identify = "Identify"
    override val swapBands = "Swap P1 ↔ P2"
    override val bandsOffAtEnd = "Switch the wristbands off at match end and on exit"
    override val bandsOffAtEndHint = "One click on the side button switches them back on."
    override val bandNotReady = "Wristband not connected"

    override val bandSettings = "Wristband settings"
    override val settingsShort = "Settings"
    override val bandSettingsNeedLink = "Connect the wristband to see and change its settings."
    override val bandFirmwareOld = "This wristband's firmware has no settings: upload TSM_Band.ino 2.0."
    override val bandFirmware: (String) -> String = { "Firmware $it" }
    override val bandName = "Name"
    override val brightness = "Display brightness"
    override val scoreTime = "Score shown after each point"
    override val scoreTimeHint = "The end-of-game summary stays 2 seconds longer."
    override val beeperVolume = "Beeper volume"
    override val mute = "Mute"
    override val off = "Off"
    override val flipDisplay = "Flip display"
    override val flipDisplayHint = "To wear the wristband on the other wrist."
    override val autoOff = "Automatic power-off"
    override val pairTimeout = "At power-on, if no phone connects"
    override val lostTimeout = "If the phone link is lost"
    override val idleTimeout = "If connected but idle"
    override val estimateFull: (String) -> String = { "Estimated battery life $it from full" }
    override val estimateNow: (String, Int) -> String = { h, p -> "$h at the current charge ($p%)" }
    override val estimateBreakdown: (String, String, String, String) -> String = { tot, base, dsp, snd ->
        "Average draw $tot mA: board and Bluetooth $base · display $dsp · beeper $snd"
    }
    override val estimateMeasured = "Base draw measured on this wristband while in use."
    override val estimateTheory = "Theoretical estimate: after 20 minutes of use it switches to the measured draw."
    override val copyToOther = "Copy to the other wristband"
    override val strokes = "Strokes"
    override val strokeName: (Int) -> String = { listOf("Forehand", "Backhand", "Serve", "Volley").getOrElse(it) { "?" } }
    override val strokeAbbr: (Int) -> String = { listOf("F", "B", "S", "V").getOrElse(it) { "?" } }
    override val strokeOther = "Not recognized"
    override val strokeRecognition = "Stroke recognition"
    override val strokeRecognitionHint = "The wristband recognizes the wearer's forehand, backhand, serve and volley. The motion sensor uses a little more battery."
    override val strokeOnBand = "Show the stroke on the wristband"
    override val strokeOnBandHint = "Briefly, only when the display shows nothing else."
    override val strokeCalibration = "Calibration"
    override val strokeCalibrationHint = "Wear the wristband as in a match, tap Calibrate and play 5-10 strokes of that type, with a short pause between them. The examples are stored in the wristband."
    override val calibrate = "Calibrate"
    override val calibrateStop = "Done"
    override val undoExample = "Undo the last one"
    override val clearExamples = "Clear the examples"
    override val strokesReady = "Ready: it recognizes the calibrated strokes."
    override val strokesNotReady = "At least 3 examples for 2 strokes are needed."
    override val strokesFirmwareOld = "To recognize strokes, upload the TSM_Band 2.4 firmware."
    override val wristSpeed = "Wrist speed"
    override val maxShort = "max"
    override val strokesPerPoint = "Strokes per point"
    override val rallyAverage = "average"
    override val rallyLongest = "longest"
    override val rallyShort = "short"
    override val rallyMedium = "medium"
    override val rallyLong = "long"
    override val tabSummary = "Summary"
    override val tabStats = "Statistics"
    override val tabChronology = "Point by point"
    override val periodMatch = "Match"
    override val periodSet: (Int) -> String = { "Set $it" }
    override val statsHint = "Worked out from the points scored in the app and, with the wristbands, from the strokes. Aces, double faults, first serves and errors can't be known."
    override val statsHintDetailed = "Worked out from the points scored in the app, with the aces, faults, winners and errors of the detailed stats and, with the wristbands, from the strokes. A point given with “Point” (or by wristbands and remotes) counts without detail."
    override val statServe = "Serve"
    override val statReturn = "Return"
    override val statPoints = "Points"
    override val statGames = "Games"
    override val statServicePoints = "Service points won"
    override val statServiceGames = "Service games won"
    override val statBreakSaved = "Break points saved"
    override val statReturnPoints = "Return points won"
    override val statReturnGames = "Return games won"
    override val statBreakWon = "Break points won"
    override val statTotalPoints = "Total points won"
    override val statStreak = "Points in a row (max)"
    override val statLast10 = "Last 10 points"
    override val statMatchPointsSaved = "Match points saved"
    override val statTotalGames = "Total games won"
    override val statGamePointsWon = "Game points converted"
    override val statSetPointsWon = "Set points converted"
    override val statMatchPointsWon = "Match points converted"
    override val statLoveGames = "Love games won"
    override val statBestGameRun = "Games in a row (max)"
    override val statSetsFromBreakDown = "Sets won from a break down"
    override val statTimes = "Times"
    override val statSetDurations = "Set durations"
    override val statLongestGame = "Longest game"
    override val longestGameValue: (String, Int) -> String = { t, n -> "$t ($n points)" }
    override val statAces = "Aces"
    override val statDoubleFaults = "Double faults"
    override val statFirstServeIn = "First serves in"
    override val statFirstServeWon = "Points won on 1st serve"
    override val statSecondServeWon = "Points won on 2nd serve"
    override val statWinners = "Winners"
    override val statErrors = "Errors"
    override val statUnforcedErrors = "Unforced errors"
    override val statForcedErrors = "Forced errors"
    override val detailAskOutcome = "How did the point end?"
    override val detailAskErrorType = "Unforced or forced error?"
    override val detailUnforced = "Unforced"
    override val detailForced = "Forced"
    override val detailWinnerOf: (String) -> String = { x -> "Winner $x" }
    override val detailErrorOf: (String) -> String = { x -> "Error $x" }
    override val trendTitle = "Trend"
    override val trendHint = "Points won match by match (last 12; filled = match won, line = 50%)."
    override val trendPointsAvg: (Int) -> String = { n -> "Average points won: $n%" }
    override val trendDetailTitle: (Int) -> String = { n -> "Averages per match ($n with detailed stats)" }
    override val detailedStats = "Detailed stats"
    override val detailedStatsHint = "For someone scoring from the side of the court: instead of the two big buttons there are ace, fault and, for each player, winner, error and point. Needed for aces, double faults, first serves, winners and errors."
    override val btnAce = "Ace"
    override val btnFault = "Fault"
    override val btnDoubleFault = "Double fault"
    override val btnWinner = "Winner"
    override val btnError = "Error"
    override val btnPoint = "Point"
    override val firstServe = "1st serve"
    override val secondServe = "2nd serve"
    override val serveOf: (String) -> String = { "serving: $it" }
    override val statStrokesTotal = "Total strokes"
    override val statAvgWristSpeed = "Average wrist speed"
    override val serveLost = "Lost serve"
    override val markerBreak = "BP"
    override val markerSet = "SP"
    override val markerMatch = "MP"
    override val chronoGame = "GAME"
    override val chronoBreak = "BREAK"
    override val chronoSet = "SET"
    override val chronoMatch = "MATCH"
    override val chronoTiebreak = "Tiebreak"
    override val powerOff = "Power off"
    override val bandPowerOffTitle = "Power off the wristband?"
    override val bandPowerOffText: (String) -> String = { "$it switches off now. To turn it back on: one click on the side button." }
    override val languageSection = "Language"
    override val languageHint = "Applies to the screens, the umpire's voice, the TV scoreboard and the wristbands."
    override val audioSection = "Audio and voice"
    override val voiceCalls = "Umpire voice calls"
    override val voiceFiles: (Int, Int) -> String = { n, tot -> "Generated files: $n/$tot" }
    override val voiceFilesHint = "Everything works offline with the voices installed on the phone. Custom recordings (ZIP) always take precedence over text-to-speech."
    override val generateVoice = "Generate files"
    override val generating: (Int, Int) -> String = { n, tot -> "Generating $n/$tot…" }
    override val voiceGenerationFailed = "Generation not completed: the previous voice files are unchanged."
    override val importVoiceZip = "Import ZIP"
    override val voiceImportFailed = "ZIP unreadable or incomplete: no recordings were changed."
    override val deleteCustomVoice = "Remove recordings"
    override val deleteCustomConfirmTitle = "Remove the recordings?"
    override val deleteCustomConfirmText: (Int) -> String = { n -> "The custom English recordings ($n) are deleted from the phone. To get them back, import the ZIP again." }
    override val ttsEngine = "Speech engine"
    override val engineDefault = "Phone default"
    override val ttsVoice = "Voice"
    override val voiceAuto = "Automatic"
    override val voiceName: (String) -> String = { "Voice $it" }
    override val online = "online"
    override val offline = "offline"
    override val voiceNet = "needs internet"
    override val voiceLocal = "on the phone"
    override val voiceStandard = "Standard voice"
    override val voiceFilesMode = "Use pre-generated audio files"
    override val voiceFilesModeHint = "By default each call is read as one sentence (more natural). Turn this on to play the generated files, e.g. to take an online voice offline."
    override val customRecordings: (Int, Int) -> String = { n, tot -> "Custom recordings: $n/$tot" }
    override val voiceReadme: (String, String) -> String = { langs, formats ->
        "TENNIS SCORE MANAGER - VOICE FILES\n" +
            "Put your recordings in voice/<language>/ ($langs), named after the key.\n" +
            "Formats: $formats. Player names are always read by text-to-speech.\n" +
            "The tts/ folder holds the files generated by the app: your recordings take precedence."
    }
    override val voiceReadmeKey = "KEY"
    override val testVoice = "Test voice"
    override val stopVoiceTest = "Stop the test"
    override val ttsMissing = "English text-to-speech voice is not installed on this phone."
    override val installVoice = "Install voice"
    override val ttsEngineError = "Text-to-speech is not available: check the engine in Android Settings."
    override val openTtsSettings = "Open settings"
    override val formatSection = "Match format"
    override val formatBestOfThree = "3 sets · tie-break to 7"
    override val formatBestOfThreeHint = "Best of three sets, tie-break at 6-6 in every set."
    override val formatMatchTiebreak = "2 sets + match tie-break to 10"
    override val formatMatchTiebreakHint = "At one set all the third set is a 10-point match tie-break (win by 2)."
    override val formatBestOfFive = "5 sets · tie-break to 7"
    override val formatBestOfFiveHint = "Best of five sets, tie-break at 6-6 in every set."
    override val formatProSet = "Pro set"
    override val formatProSetHint = "A single set to 8 or 10 games, win by 2, tie-break at 8-8 or 10-10."
    override val formatMatchTiebreakOnly = "Match tie-break to 10 only"
    override val formatMatchTiebreakOnlyHint = "The match is a single 10-point match tie-break (win by 2)."
    override val gamesPerSetTitle = "Games per set"
    override val gamesShort = "4 games (short sets)"
    override val gamesShortHint = "Short sets: the first to 4 games with a 2-game lead wins the set; tie-break at 4-4."
    override val setTiebreak = "Tie-break in sets"
    override val labelShortSets = "sets to 4 games"
    override val labelTiebreak7 = "tie-break to 7"
    override val labelNoTiebreak = "no tie-break"
    override val gamesN: (Int) -> String = { "$it games" }
    override val setTiebreakHint: (Int) -> String = { "Tie-break to 7 at $it-$it. Off, the set goes on until someone leads by 2 games." }
    override val labelSets: (Int) -> String = { "$it sets" }
    override val labelProSet: (Int) -> String = { "pro set to $it" }
    override val noAd = "No-Ad (deciding point)"
    override val noAdHint = "At deuce a single deciding point is played."
    override val goldenPoint = "Golden point"
    override val goldenPointHint = "At deuce a single point decides the game. Turn it off to play advantages."
    override val starPoint = "Star point"
    override val starPointHint = "FIP rule since 2026: at deuce at most two advantages are played; at the third deuce a single point decides the game. With golden point and star point both off, advantages are played."
    override val coinToss = "Coin toss"
    override val tossCoin = "Toss the coin"
    override val tossWinner: (String) -> String = { "Toss won by: $it" }
    override val tossHint = "The winner chooses serve, receive or end. Set the choice here."
    override val serving = "Serving"
    override val courtSides = "Court ends"
    override val umpireView = "Chair umpire's view"
    override val swapSides = "Swap ends"
    override val firstServerOf: (String) -> String = { "Serves first ($it)" }
    override val left = "Left"
    override val right = "Right"
    override val net = "NET"
    override val umpireChair = "Chair umpire"

    override val locationDialogTitle = "Turn on location"
    override val locationDialogText = "Without location it cannot be included in the match summary."
    override val continueWithout = "Continue without"
    override val addressLookup = "Look up the court address"
    override val addressLookupHint = "Shown in the summary next to the coordinates. Uses the phone's geocoding service: with Google services the coordinates are sent to Google."
    override val bandsRequiredTitle = "Bluetooth and location required"
    override val bandsRequiredText = "To use the wristbands turn on Bluetooth, allow location and keep location on."
    override val bandsMissingTitle = "Wristbands not assigned"
    override val bandsMissingText: (List<String>) -> String = {
        (if (it.size > 1) "No wristbands for: " else "No wristband for: ") + it.joinToString(", ") + ". Continue anyway?"
    }
    override val remotesMissingTitle = "Remotes not assigned"
    override val remotesMissingText: (List<String>) -> String = {
        (if (it.size > 1) "Missing remotes for: " else "Missing remote for: ") + it.joinToString(", ") + ". Continue anyway?"
    }
    override val continueAnyway = "Continue"
    override val cancel = "Cancel"

    override val startMatch = "MATCH START"
    override val startHint = "Press the button to start"
    override val startHintBands = "Press the button or the big button on a wristband"
    override val startHintRemotes = "Press the button or a remote"
    override val startButton = "Start match"
    override val resumeSaved = "Resume suspended match"
    override val noSavedMatches = "No suspended match saved."
    override val savedMatchesTitle = "Suspended matches"
    override val delete = "Delete"
    override val deleteSavedTitle = "Delete the suspended match?"
    override val deleteSavedText: (String) -> String = { "The match $it can no longer be resumed." }
    override val vs = "vs"

    override val matchTime = "Match Time"
    override val setsHeader = "SETS"
    override val gamesHeader = "GAMES"
    override val undoPoint = "Undo point"
    override val lockScreen = "Lock screen"
    override val lockedTitle = "Screen locked"
    override val unlockHint = "Press and hold the lock to unlock. Wristbands and remotes keep working."
    override val suspend = "Suspend"
    override val resume = "Resume"
    override val audioOn = "Audio on"
    override val audioOff = "Audio off"
    override val onServe = "On Serve"
    override val sunMode = "Sunlight"
    override val newMatch = "New match"
    override val suspendedOverlay = "MATCH SUSPENDED"
    override val endDialogTitle = "Game, set and match"
    override val endDialogText: (String, String, Boolean) -> String = { name, score, team -> "$name ${if (team) "win" else "wins"}\n$score" }
    override val matchConcluded = "Match concluded"
    override val undoLastPoint = "Undo last point"
    override val retireButton = "Retire"
    override val retireTitle = "Who is retiring?"
    override val retireHint = "The match ends at the current score and the opponent wins. You can undo before confirming."
    override val retireUndo = "Undo retirement"
    override val retireCall: (String) -> String = { "$it retires" }
    override val retireBy: (String) -> String = { "Retirement: $it" }
    override val umpireButton = "Umpire"
    override val penaltyCode = "Code violation"
    override val penaltyTime = "Time violation"
    override val penaltyHint = "Code: 1st warning, 2nd point to the opponent, then a game. Time: 1st warning, then the server loses a serve and the receiver a point. Undo removes it."
    override val penaltyWho = "Who gets it?"
    override val penaltyOutWarning = "Warning"
    override val penaltyOutPoint = "Point to the opponent"
    override val penaltyOutGame = "Game to the opponent"
    override val penaltyOutServe = "Loses a serve"
    override val penaltyUndone = "Penalty undone"
    override val penaltyList = "Penalties"
    override val penaltyWarnCode: (String) -> String = { "Code violation, warning, $it" }
    override val penaltyWarnTime: (String) -> String = { "Time violation, warning, $it" }
    override val penaltyPoint: (String) -> String = { "Point penalty, $it" }
    override val penaltyGame: (String) -> String = { "Game penalty, $it" }
    override val penaltyServe: (String) -> String = { "Time violation, loss of serve, $it" }
    override val penaltyCount: (Int, Int) -> String = { c, t -> "code $c · time $t" }
    override val retireUndone = "Retirement undone"
    override val undoShort = "Undo"
    override val disqualifyButton = "Disqualification"
    override val disqualifyTitle = "Who is disqualified?"
    override val disqualifyHint = "After the penalty games, or for a serious offence, the umpire can disqualify: the match ends at the current score and the opponent wins."
    override val disqualifyUndo = "Undo disqualification"
    override val disqualifyUndone = "Disqualification undone"
    override val ctDisqualified = "def."
    override val ctDisqualifiedLong = "Won by disqualification"
    override val breakMedical = "Medical timeout (3 minutes)"
    override val breakToilet = "Toilet or change of attire (5 minutes)"
    override val breakWho = "Who asks for the break?"
    override val breakUndone = "Break undone"
    override val breakList = "Breaks"
    override val warmupButton = "Warm-up (5 minutes)"
    override val ctNoShow = "double w.o."
    override val ctNoShowLong = "Double w.o.: neither one shows up"
    override val tmWalkoverUs = "W.o. in our favour"
    override val tmWalkoverThem = "W.o. in their favour"
    override val tvMedical = "MEDICAL TIMEOUT"
    override val tvToilet = "BREAK"
    override val tvWarmup = "WARM-UP"
    override val disqualifyCall: (String) -> String = { "Disqualification: $it" }
    override val disqualifyBy: (String) -> String = { "Disqualification: $it" }
    override val breakMedicalCall: (String) -> String = { "Medical timeout for $it" }
    override val breakToiletCall: (String) -> String = { "Break for $it" }
    override val breakCount: (Int, Int) -> String = { m, t -> "medical $m · toilet $t" }
    override val serverFixButton = "Fix who serves"
    override val serverFixWho = "Who should serve now? The score stays as it is: the points played count."
    override val endsFixButton = "Fix the ends"
    override val endsFixed = "Ends swapped"
    override val fixUndone = "Correction undone"
    override val serverFixed: (String) -> String = { "Now serving: $it" }
    override val scoreSetButton = "Set the score"
    override val scoreSetHint = "For a match started without the app, or to get back in line with the court: play goes on from here. Those points are not in the statistics."
    override val scoreSetDone = "Finished sets"
    override val scoreSetAdd = "Add a set"
    override val scoreSetGames = "Games in the current set"
    override val scoreSetPoints = "Points in the game"
    override val scoreSetTbPoints = "Tie-break points"
    override val scoreSetServer = "Who serves now"
    override val scoreSetBad = "This score cannot be played with the rules of the match."
    override val scoreSetApplied = "Score set"
    override val receiveOrderButton = "Receiving order"
    override val receiveSet = "Receiving order set"
    override val shotOutAsk = "25 seconds gone: time violation?"
    override val newBalls = "Ball change"
    override val newBallsHint = "After the first games and then every few, as the tournament decides: the app reminds the umpire. If it falls at the start of a tie-break, it moves to the second game of the next set."
    override val newBallsOff = "No"
    override val newBallsAnim = "Ball change animation"
    override val newBallsAnimHint = "On the phone and on the TV scoreboard, at every ball change."
    override val newBallsCall = "New balls"
    override val newBallsPreview = "Try the animation"
    override val noteButton = "Add a note"
    override val noteHint = "e.g. rain, match stopped for 20 minutes"
    override val noteAdded = "Note added: you will find it in the summary"
    override val receiveWho: (String) -> String = { "Who receives on the right (deuce) side in $it?" }
    override val receiving: (String) -> String = { "Receiving: $it" }
    override val tdNewsBooked = "Booked"
    override val tdNewsCancelled = "Cancelled"
    override val tdNewsReadAll = "Mark all as read"
    override val tdNewsRead = "Read"
    override val tdNewsHint = "Tap a message to open that day's schedule."
    override val tdNewsTitle: (Int) -> String = { if (it == 1) "1 online booking update" else "$it online booking updates" }
    override val tdNotifyOn = "Alert me on the PC too"
    override val tdNotifyHint = "A browser notification when a player books or cancels, even with the page in another tab (leave it open)."
    override val tdNotifyBlocked = "The browser shows no notifications for this page: updates appear here, next to Today and in the tab title."
    override val srvCopyLink = "Copy the link"
    override val srvLinkCopied = "Link copied"
    override val srvSendWhatsApp = "Send with WhatsApp"
    override val srvSendEmail = "Send by email"
    override val srvSendHint = "The message opens already written: you send it."
    override val srvRevoked = "No longer books online"
    override val srvChkTitle = "Checks"
    override val srvChkPaired = "Phone paired with the server"
    override val srvChkLocal = "The server answers on the club network"
    override val srvChkLocalNo = "No answer: is the phone on the same Wi-Fi as the server, and is the server on? Away from the club this is normal."
    override val srvChkSync = "Schedule sent to the server"
    override val srvChkSyncNo = "Not yet: tap Send now."
    override val srvChkOpen = "Online booking open"
    override val srvChkOpenNo = "Off: players see the schedule but cannot book."
    override val srvChkCourts = "Courts bookable online"
    override val srvChkCourtsAll = "all"
    override val srvChkPublic = "Address from the internet"
    override val srvChkPublicNo = "Missing: invitations work only on the club network. Turn on internet access below."
    override val srvChkRemote = "The server answers from the internet"
    override val srvChkRemoteNo = "No answer: internet access is off, or the server has no internet."
    override val srvChkAlerts = "Booking alerts on the phone"
    override val srvChkAlertsNo = "Off (optional)."
    override val srvChkAgain = "Check again"
    override val srvChkChecking = "Checking…"
    override val srvInviteLocalOnly = "Without an address from the internet, this invitation works only on the club Wi-Fi."
    override val srvPinSet = "Has chosen a PIN: signs back in with number and PIN."
    override val srvPinReset = "Reset the PIN"
    override val srvPinResetDone = "PIN reset: the member signs back in with a new invitation and chooses another one."
    override val pbAddClub = "Add a club"
    override val pbAddCancel = "Cancel"
    override val pbPinTitle = "Sign back in yourself with number and PIN"
    override val pbPinHint = "Choose a PIN: if you change phone or sign out, you get back in yourself, without asking for a new invitation."
    override val pbPinPhone = "Your phone number"
    override val pbPinPin = "PIN (4 to 8 digits)"
    override val pbPinPin2 = "Repeat the PIN"
    override val pbPinSave = "Save the PIN"
    override val pbPinSaved = "PIN saved: from now on you sign in with number and PIN."
    override val pbPinChange = "Change PIN"
    override val pbPinMismatch = "The two PINs are different."
    override val pbLoginTitle = "Already have a PIN?"
    override val pbLoginText = "Sign in with your phone number and PIN."
    override val pbLoginClub = "Club address or old invitation link"
    override val pbLoginGo = "Sign in with PIN"
    override val pbPinActive: (String) -> String = { "You sign in with the number ending in $it and your PIN." }
    override val pbErrLogin = "Wrong number or PIN."
    override val pbErrPinReset = "Too many attempts: the PIN no longer works. Ask the club office for a new invitation."
    override val pbErrPhoneTaken = "This number is already used by another player: ask the club office."
    override val pbErrPinFormat = "The PIN must have 4 to 8 digits."
    override val pbErrPhone = "Type the full phone number."
    override val pbPinRequiredTitle = "Last step: choose your PIN"
    override val pbPinRequiredText = "You need it to sign back in yourself if you change phone or sign out, without asking for a new invitation. You do it only once."
    override val pbPinSaveTip = "If the phone offers to save it in the password manager, accept. Otherwise, write it down somewhere safe."
    override val pbSeekAlertNew = "New post: looking for a partner"
    override val pbNewsHint = "Tap a post to open it in Partners and answer."
    override val pbSeekAlerts = "Tell me about new posts"
    override val pbSeekAlertsHint = "A notification when someone at the club looks for a partner. Off, the posts still show here and in Play."
    override val pbNewsTitle: (Int) -> String = { if (it == 1) "1 update from the club" else "$it updates from the club" }
    override val pbOffline = "The club server does not answer: try again shortly. It switches back on by itself when it returns."
    override val pbOfflineShort = "Club server not reachable"
    override val pbRetry = "Try again"
    override val pbHaveInvite = "I have a club invitation"
    override val pbHaveInviteHint = "If your club has the TSM server"
    override val pbCachedMine = "Your bookings, as of the last check"
    override val pbSomeOffline: (String) -> String = { "Not answering: $it" }
    override val pbChat = "Chat"
    override val pbChatSend = "Send"
    override val pbChatYou = "You"
    override val pbChatNone = "No messages yet."
    override val pbChatPlaceholder = "Write a message…"
    override val pbBoardTitle = "Club notice board"
    override val pbBoardRead = "Read"
    override val pbBoardHint = "The club office writes here."
    override val pbChatNew = "New message: looking for a partner"
    override val pbErrChat = "This chat is only for the players in the post."
    override val pbErrChatMany = "You are writing too much: wait a few minutes."
    override val srvBoard = "Club notice board"
    override val srvBoardHint = "A notice for all players: it arrives with a notification. Messages stay 30 days. Long-press a message to remove it."
    override val srvChats = "Chats and reports"
    override val srvChatsHint = "The club chat, the Looking for a partner chats and the private messages members have reported (only those): remove out-of-place ones. Long-press a message to remove it."
    override val srvChatDelete = "Remove"
    override val srvChatsNone = "No chats."
    override val pbBoardUnread: (Int) -> String = { if (it == 1) "1 unread message on the notice board" else "$it unread messages on the notice board" }
    override val pbTabChat = "Chat"
    override val pbClubChat = "Club chat"
    override val pbClubChatHint = "Every connected member reads and writes here. Be kind: the office can remove messages, and the flag reports out-of-place ones."
    override val pbClubChatAlerts = "Club chat notifications"
    override val pbClubChatAlertsHint = "Off: read the messages here whenever you like."
    override val pbDmOpen = "Members can write to me"
    override val pbDmOpenHint = "On: you are in the list and other members can write to you. Off: you are not, but you can write to those who turned it on."
    override val pbDmHint = "Only the two of you read this. If a message is not OK, report it with the flag: only then does the office see it."
    override val pbDmWrite = "Write to a member"
    override val pbDmNobody = "No member has turned on “Members can write to me” yet."
    override val pbDmNone = "No conversations."
    override val pbDmNew = "Message from a member"
    override val pbBlock = "Block"
    override val pbUnblock: (String) -> String = { "Unblock $it" }
    override val pbBlockedList = "Blocked"
    override val pbBlockAsk: (String) -> String = { "Block $it? They will no longer be able to write to you and you will no longer see their messages, not even in the club chat." }
    override val pbReport = "Report"
    override val pbReported = "Reported to the office"
    override val pbErrUserBlocked = "You cannot write to this member."
    override val pbErrDmClosed = "This member does not receive private messages."
    override val pbClubUnread: (Int) -> String = { if (it == 1) "1 new message in the club chat" else "$it new messages in the club chat" }
    override val pbDmFrom: (String) -> String = { "Message from $it" }
    override val pbClubEntryHint = "Write to every member of the club"
    override val pbYesterday = "Yesterday"
    override val pbMsgEdit = "Edit"
    override val pbMsgDelete = "Delete"
    override val pbMsgEdited = "edited"
    override val pbMsgEditing = "Editing message"
    override val pbMsgDeleteAsk = "Delete the message? Everyone will see “Message deleted”."
    override val pbErrEditLate = "A message can only be edited in the first 15 minutes."
    override val pbMsgDeletedMine = "You deleted this message"
    override val pbMsgDeletedBy: (String) -> String = { "$it deleted this message" }
    override val serveOrderTitle: (Int) -> String = { "Serving order · set $it" }
    override val whoServesFirst: (String) -> String = { "Who serves first for $it?" }
    override val confirm = "Confirm"
    override val exit = "Exit"
    override val exitConfirmText = "The match stays saved among suspended matches and can be resumed."
    override val exitConfirmBands = "The wristbands are switched off."

    override val msgChangeEnds = "CHANGE ENDS"
    override val msgTiebreak = "TIE-BREAK"
    override val msgMatchTiebreak = "MATCH TIE-BREAK"
    override val msgSetWon: (String) -> String = { "SET $it" }
    override val msgSetPoint = "SET POINT"
    override val msgMatchPoint = "MATCH POINT"
    override val msgBreakPoint = "BREAK POINT"
    override val msgDecidingPoint = "DECIDING POINT"
    override val msgPointUndone = "POINT UNDONE"
    override val msgSecondServe = "SECOND SERVE"
    override val msgFaultUndone = "FAULT UNDONE"
    override val msgSuspended = "MATCH SUSPENDED"
    override val msgResumed = "MATCH RESUMED"
    override val msgBandConnected: (String) -> String = { "WRISTBAND $it CONNECTED" }
    override val msgBandLost: (String) -> String = { "WRISTBAND $it DISCONNECTED" }
    override val msgRemoteConnected: (String) -> String = { "REMOTE $it CONNECTED" }
    override val msgRemoteLost: (String) -> String = { "REMOTE $it DISCONNECTED" }
    override val msgBandOff: (String, Int?) -> String = { n, why ->
        "WRISTBAND $n OFF" + when (why) {
            BandProtocol.OFF_IDLE -> " (IDLE)"
            BandProtocol.OFF_BATTERY -> " (BATTERY EMPTY)"
            BandProtocol.OFF_TIMEOUT -> " (NO PHONE)"
            else -> ""
        }
    }
    override val msgBandBatteryLow: (String, Int) -> String = { n, p -> "WRISTBAND $n: BATTERY $p%" }
    override val bandBatteryLow = "LOW BATTERY"
    override val autonomy: (String) -> String = { "about $it left" }
    override val bandsBattery = "Wristband battery"

    override val notifChannel = "Match in progress"
    override val notifText: (Boolean, Boolean) -> String = { bands, tv ->
        "Match in progress · " + when {
            bands && tv -> "wristbands and TV scoreboard on"
            tv -> "TV scoreboard on"
            else -> "wristbands on"
        }
    }
    override val notifTvOnly = "TV scoreboard on"

    override val bandPaired = "PAIRED WITH"
    override val bandPlay = "PLAY"
    override val bandChangeEnds = "CHANGE ENDS"
    override val bandTiebreak = "TIE-BREAK"
    override val bandSet = "SET"
    override val bandSuspended = "SUSPENDED"
    override val bandGameSetMatch = "GAME SET MATCH"
    override val bandMatchOver = "MATCH OVER"
    override val bandAppClosed = "APP CLOSED"
    override val bandOffFromApp = "POWER OFF"

    override val summaryTitle = "Match concluded"
    override val winner = "Winner"
    override val duration = "Duration"
    override val startTime = "Start"
    override val endTime = "End"
    override val date = "Date"
    override val club = "Club"
    override val court = "Court"
    override val place = "Place"
    override val placeUnavailable = "Location not available"
    override val openMap = "Open in maps"
    override val format = "Format"
    override val pointsWon = "Points won"
    override val gamesWon = "Games won"
    override val result = "Result"
    override val saveHistory = "Save files"
    override val historyTitle = "History"
    override val historySubtitle = "Finished matches saved on this phone"
    override val historyImport = "Import"
    override val historyMatches = "Matches"
    override val historyPlayers = "Players"
    override val historyEmpty = "No finished matches yet. Every match you finish lands here by itself; with “Import” you add matches saved as JSON on another phone."
    override val historyPlayersEmpty = "Players show up here when you finish a match with their names written in New match."
    override val historyRecord: (Int, Int) -> String = { w, l -> "Won $w · lost $l" }
    override val historyHeadToHead = "Head to head"
    override val historyDeleteTitle = "Delete the match?"
    override val historyDeleteText = "The match disappears from this phone's history. Files already saved or shared stay."
    override val historyImported: (Int, Int) -> String = { d, o -> "Imported: $d into history, $o into suspended matches" }
    override val historyImportFailed = "No match imported: pick JSON files saved by the app."
    override val transferTitle = "Transfer"
    override val transferHint = "Move history and suspended matches to another phone with a QR code. Both phones must be on the same Wi-Fi network, or one connected to the other's hotspot. On the new phone the matches are added to the ones it already has."
    override val transferSend = "Send"
    override val transferReceive = "Receive"
    override val transferShowQr = "On the other phone open History › Transfer › Receive and scan this code. Keep this window open until it has finished."
    override val transferSent = "Sent to the other phone. You can close."
    override val transferClose = "Close"
    override val transferScanPrompt = "Scan the other phone's code"
    override val transferNoNetwork = "This phone is not on a Wi-Fi network or hotspot: connect both phones to the same network and try again."
    override val transferBadCode = "This is not a Tennis Score Manager code."
    override val transferFailed = "Transfer failed: are both phones on the same network? On the other one the window with the code must stay open."
    override val transferEmpty = "The other phone has no matches to send."
    override val photoHint = "The photo stays on this phone and is found again from the player's name; it moves to another phone with the history transfer."
    override val photoChange = "Change photo"
    override val photoRemove = "Remove photo"
    override val photoNeedsName = "Write the player's name first: the photo is found again from the name."
    override val photoError = "This photo can't be read."
    override val matchPhotosTitle = "Match photos"
    override val matchPhotosHint = "Up to 10 souvenir photos: they stay on this phone, go into the PDF and move to the other phone with the transfer."
    override val addPhotos = "Add photos"
    override val takePhoto = "Take photo"
    override val matchPhotosFull = "This match already has 10 photos."
    override val matchNotesTitle = "Notes"
    override val ratingTitle = "TSM rating"
    override val ratingHint = "Worked out on the phone from the finished matches in the history: it goes up when you win, more against higher-rated players and with a clear score. In doubles the pair's average counts. Friendlies don't count."
    override val ratingProvisional: (Int) -> String = { "provisional: $it more matches" }
    override val ratingCalc: (Int) -> String = { if (it == 1) "rating being worked out: 1 more match" else "rating being worked out: $it more matches" }
    override val ratingMatches: (Int, Int) -> String = { a, b -> "$a matches, $b won" }
    override val ratingLast: (String) -> String = { "Last match: $it" }
    override val ratingRanking = "TSM ranking"
    override val ratingNone = "No match counts for the rating yet."
    override val ratingFriendly = "Friendly"
    override val ratingFriendlyHint = "Doesn't count for the TSM rating"
    override val ratingInMatch = "TSM rating after this match"
    override val ratingNotCounted = "This match doesn't count for the TSM rating."
    override val ratingShowAll = "Show all"
    override val ratingShowLess = "Show less"
    override val rematchTitle = "Rematch"
    override val rematchHint = "Suggest another match: an invite ready to send on WhatsApp or wherever you like, the date in your calendar and the same match ready in New match."
    override val rematchAsk = "Rematch?"
    override val rematchVersus = "vs"
    override val rematchLast: (String, String) -> String = { a, b -> "Last time: $a to $b" }
    override val rematchWhen = "When"
    override val rematchPlace = "Where"
    override val rematchNote = "Note (optional)"
    override val rematchNoteHint = "e.g. court already booked, I'll bring the balls"
    override val rematchSend = "Send the invite"
    override val rematchCalendar = "Add to calendar"
    override val rematchPrepare = "Set up the match"
    override val rematchEvent: (String) -> String = { "Rematch: $it" }
    override val rematchNoCalendar = "No calendar app on this phone."
    override val rematchPreview = "The message"
    override val serveStart = "Start"
    override val serveNoBand = "No wristband connected: mark in and out with the buttons on the screen."
    override val serveBandOk: (String) -> String = { "Wristband $it: big button in, small button out, big button held down undoes" }
    override val serveSideDeuce = "Deuce side"
    override val serveSideAd = "Ad side"
    override val serveFirst = "First"
    override val serveSecond = "Second"
    override val serveTargetT = "Down the T"
    override val serveTargetBody = "Body"
    override val serveTargetWide = "Wide"
    override val serveTargetNone = "None"
    override val serveIn = "In"
    override val serveOut = "Out"
    override val serveUndo = "Undo the last one"
    override val serveSayIn: (Int, Int) -> String = { a, b -> "In. $a of $b" }
    override val serveSayOut: (Int, Int) -> String = { a, b -> "Out. $a of $b in" }
    override val serveSayUndo = "Undone"
    override val serveWaiting = "Serve: the wristband recognises the serve"
    override val serveDetected = "Serve recognised: in or out?"
    override val serveEnd = "Done"
    override val serveSummary = "Practice summary"
    override val serveCountLine: (Int, Int) -> String = { a, b -> "$a of $b in" }
    override val serveBySide = "By side"
    override val serveByKind = "First and second"
    override val serveByTarget = "By target"
    override val serveWrist: (Int, Int) -> String = { a, b -> "Wrist: on average $a °/s on serves in, $b °/s on serves out" }
    override val servePlayAll = "Watch all"
    override val servePlayIn = "Watch only the ins"
    override val servePlayOut = "Watch only the outs"
    override val serveSessions = "Sessions"
    override val serveDelete = "Delete"
    override val serveDeleteAsk = "Delete the session and its clips?"
    override val servePlaceTitle = "Where to put the phone"
    override val servePlaceText = "• Beside the server, on the hitting-arm side (right for a right-hander), 3-4 m away, level with the baseline or half a metre behind.\n• Lens 1-1.2 m above the ground, phone in landscape and level, pointed at the server.\n• The whole person must be in the frame, from the feet to the racket at the top (about 2.7 m): if the racket head goes out, move the phone back or use the wide lens.\n• To also see where the ball goes: 3-4 m behind the server, a little to the side, 1.5-2 m high.\n• Never in front of the server or in the ball's path."
    override val servePlaceShow = "Where to put the phone?"
    override val serveNoClips = "No clips: without the camera only ins and outs are counted."
    override val servePlaceServer = "server"
    override val servePlacePhone = "phone"
    override val servePlaceAlt = "alternative"
    override val poseTitle = "Movement analysis"
    override val poseHint = "The app finds the body position in the clips, all on the phone, and measures three moments: loading, deepest knee bend and contact. They are estimates from a side view: they are most useful to compare your serves in with your serves out."
    override val poseAnalyzeAll = "Analyse the serves"
    override val poseAnalyzing: (Int, Int) -> String = { a, b -> "Analysing serve $a of $b…" }
    override val poseNoBody = "Body not recognised: frame the whole person, from the side, in good light."
    override val poseUnreliable = "Unreliable measurements: the body is hard to see"
    override val poseTrophy = "Loading"
    override val poseKnee = "Knees"
    override val poseContact = "Contact"
    override val poseKneeMetric = "Deepest knee bend"
    override val poseElbowMetric = "Elbow at contact"
    override val poseHeightMetric = "Contact height"
    override val poseTossMetric = "Tossing arm (from vertical)"
    override val poseTiltMetric = "Shoulders at loading"
    override val poseTimingMetric = "From loading to contact"
    override val poseHeightValue: (String) -> String = { "$it × body height" }
    override val poseInVsOut = "Ins and outs compared"
    override val poseServe: (Int) -> String = { "Serve $it" }
    override val poseNoClip = "No clip"
    override val poseDone = "Analysis done"
    override val poseModelTitle = "Model to recognise the body"
    override val poseModelHint = "The analysis needs Google's MoveNet model (7 MB, Apache 2.0 licence). It is downloaded once from the project's GitHub page and stays on the phone; the clips never leave the phone."
    override val poseModelDownload = "Download the model (7 MB)"
    override val poseModelDownloading: (Int) -> String = { "Downloading the model… $it%" }
    override val poseModelFailed = "Download failed: check the connection and try again."
    override val poseModelBad = "The downloaded file is not the expected one and was not used: try again later."
    override val poseModelDelete = "Delete the model (7 MB)"
    override val poseUnsupported = "Movement analysis isn't available on this device (x86 processor)."
    override val poseWatch = "Watch the video with the skeleton"
    override val poseManyPeople: (Int) -> String = { "$it people in the frame: the hitter was followed (check in the images)." }
    override val poseZoomHint = "Tap an image to enlarge it; two fingers to zoom, double tap to go back."
    override val poseRedo = "Analyse again"
    override val strokeTrainingTitle = "Stroke practice"
    override val moreHelp = "Help"
    override val moreHelpHint = "How to use every feature"
    override val helpSearch = "Search the guide"
    override val helpNoResults = "No results: try another word."
    override val helpNext = "Next section"
    override val helpRead = "Read the chapter"
    override val trainRecOn = "Stroke recognition on: the clip starts from the shot"
    override val trainRecStarting = "Turning on stroke recognition…"
    override val trainRecOldFw = "Firmware without stroke recognition (2.4 needed): the moment of the shot is guessed from the key"
    override val trainPause = "Pause"
    override val trainResume = "Resume"
    override val trainPaused = "Paused: camera off, buttons don't score. Big button or Resume to carry on."
    override val trainAutoPaused = "Paused automatically after 5 minutes without shots: big button, Resume or a shot to carry on."
    override val trainMemory: (Int, String) -> String = { n, mb -> "Memory on · only marked shots are saved · $n clips, $mb" }
    override val trainSayPaused = "Practice paused"
    override val trainSayAutoPaused = "No shots for five minutes: practice paused"
    override val trainSayResumed = "Back to it"
    override val trainBandPaused = "Paused"
    override val trainBandResume = "The big button resumes"
    override val trainBandGo = "Resumed"
    override val trainWho = "Who is practising"
    override val trainNoStudent = "No student"
    override val trainChange = "Change"
    override val studentsTitle = "Students"
    override val studentsHint = "Practice, matches and notes"
    override val studentNew = "New student"
    override val studentEdit = "Edit"
    override val studentName = "Name (as in matches)"
    override val studentHand = "Hand"
    override val handRight = "Right-handed"
    override val handLeft = "Left-handed"
    override val studentManage = "Manage"
    override val studentNone = "No students yet: add one, then choose them in Practice before tapping Start."
    override val studentStrokes = "Strokes"
    override val studentStrokesNone = "No practice yet: choose the student in Practice and tap Start."
    override val studentMovement = "Movement: last analysed session and the one before"
    override val studentMovementNone = "Analyse the clips of a session (Movement analysis) to see the measurements."
    override val studentMatches = "Matches"
    override val studentMatchesNone = "No matches in the history with this name."
    override val studentWon = "Won"
    override val studentLost = "Lost"
    override val studentNotes = "Coach's notes"
    override val studentNotesHint = "What to work on, goals, feelings…"
    override val studentTrainNow = "Practise strokes"
    override val studentDelete = "Remove student"
    override val studentPhotoHint = "Tap for the photo: the same as in matches."
    override val studentSessions: (Int) -> String = { n -> if (n == 1) "1 session" else "$n sessions" }
    override val studentLast: (String) -> String = { "last: $it" }
    override val studentShots: (Int) -> String = { n -> if (n == 1) "1 shot" else "$n shots" }
    override val studentWonLost: (Int, Int) -> String = { w, l -> "$w won, $l lost" }
    override val studentDeleteAsk: (String) -> String = { "Remove $it from the students? Their sessions stay, without a student." }
    override val studentRacket = "Racket"
    override val studentRacketPick = "Pick their racket"
    override val studentPurge = "Delete player and their data"
    override val studentPurgeConfirm = "Delete everything"
    override val studentPurgeAsk: (String, Int) -> String = { name, n -> "Delete $name and all their data from this phone? Their $n sessions with videos and analysis, the notes and the photo are deleted; the racket stays but is no longer theirs. Matches in the history stay (the opponents are in them too). This cannot be undone." }
    override val playerMatchesHint: (Int, String) -> String = { n, d -> if (n == 1) "1 match, $d" else "$n matches, last $d" }
    override val studentPickExisting = "Tap the player if it's them: their matches are already in the database."
    override val studentFromExisting = "Student from the players database: with their matches."
    override val playersTitle = "Players"
    override val playersHint = "Merge duplicates, split homonyms"
    override val playersSearch = "Search"
    override val playersNone = "No players yet: they add themselves with the matches."
    override val playerTwin = "same name"
    override val playerStudentToggle = "Student"
    override val playerStudentToggleHint = "Shows among the Students (Coach role) and in Who is practising"
    override val playerMerge = "Merge with another player"
    override val playerMergeHint = "The same person written two ways or created twice: their matches and sessions move to this player."
    override val playerSplit = "Split a homonym"
    override val questionTitle = "Who is it?"
    override val questionNo = "No, someone else"
    override val playerMergeAsk: (String, String) -> String = { a, b -> "Merge $a into $b? The matches and sessions of $a become $b's. This cannot be undone." }
    override val playerSplitHint: (String) -> String = { "Tick the matches that belong to another person called $it: they will go to a new player." }
    override val playerSplitDo: (Int) -> String = { n -> if (n == 1) "Move 1 match" else "Move $n matches" }
    override val questionText: (String) -> String = { "$it comes from another phone with the matches. Is it one of yours?" }
    override val questionYes: (String) -> String = { "Yes, it's $it" }
    override val playerNewTitle = "New player"
    override val playerFirstName = "First name *"
    override val playerLastName = "Last name *"
    override val playerNickname = "Nickname (optional)"
    override val playerNameRule = "First and last name are required. In the match, on the scoreboard and in the voice the nickname is used if there is one, otherwise first and last name."
    override val playerIncomplete = "to complete"
    override val playerComplete = "Complete first and last name"
    override val playerTwinWarning: (String) -> String = { "There is already a $it: if it's them pick them above, if it's someone else that's fine." }
    override val meWho = "Who are you?"
    override val meNew = "I'm new"
    override val meIsYou = "This is you"
    override val meThisIsMe = "This is me"
    override val dataTitle = "Backup and data"
    override val dataHint = "Backup, restore and delete"
    override val dataBackup = "Backup"
    override val dataBackupHint = "A ZIP file with matches, players, students, stroke sessions with their analysis, rackets, workouts, tournaments, photos, settings and voice recordings. Save it wherever you like (even on a PC or a USB stick): no cloud."
    override val dataVideosHint = "Stroke clips, replay and highlights: the file gets big."
    override val dataBackupDo = "Create the backup"
    override val dataBackupDone = "Backup saved."
    override val dataBackupFailed = "The backup did not work: check the free space and try again."
    override val dataBusy = "One moment…"
    override val dataRestore = "Restore"
    override val dataRestoreHint = "Puts the data of a backup on this phone, even a new one. It replaces everything that is here now: if you need it, make a backup first."
    override val dataRestoreDo = "Restore"
    override val dataRestoreDone = "Restore done. The app now closes: open it again and you will find the data of the backup."
    override val dataNotBackup = "This file is not a Tennis Score Manager backup (or it is damaged): nothing has changed."
    override val dataWipe = "Delete all data"
    override val dataWipeHint = "Matches, players, students, sessions, notes, rackets, photos and settings: the app goes back to just installed. Files you saved in Documents and videos in the gallery stay."
    override val dataWipeVideos = "Videos too"
    override val dataWipeVideosHint = "The app's stroke clips, replay and highlights."
    override val dataWipeAsk = "Delete all the app's data from this phone? If you need it, make a backup first."
    override val dataWipeAsk2 = "Sure? This cannot be undone."
    override val dataWipeConfirm = "Delete everything"
    override val dataWipeDone = "Done. The app now closes: when you open it again it starts from scratch."
    override val dataVideos: (Int) -> String = { mb -> "Include the videos ($mb MB)" }
    override val dataRestoreAsk: (String, String, Boolean) -> String = { date, app, videos -> "Backup of $date (app $app" + (if (videos) ", with videos" else ", without videos") + "). It replaces all the data here now: if you need it, make a backup first." }
    override val tabTournaments = "Tournaments"
    override val roleCoach = "Coach"
    override val roleClub = "Club"
    override val roleSwitch = "Switch role"
    override val roleYouHint = "You play: scoring, training, videos, progress, rackets and bookings at your club."
    override val roleCoachHint = "Your students: stroke practice, drills, lesson schedule, packs, reports and notes; with Match with… they play each other."
    override val roleClubHint = "The club office: today, court planner, members and fees, tennis school, tournaments and teams."
    override val rolesTitle = "Role"
    override val rolesHint = "Pick one role: the app shows its features and nothing else. You can change it any time in Settings: all the data stays."
    override val clubNoName = "The club"
    override val clubNoCourts = "Tap to write name and courts"
    override val clubCourtsLabel = "Courts (one per line)"
    override val clubCourtsHint = "E.g. Court 1, Court 2, Centre: you tap them in New match and they serve tournaments and scoreboards."
    override val backupDueTitle = "Time for a backup"
    override val backupReminder = "Backup reminder"
    override val backupReminderHint = "Every 30 days, on the first screen, it reminds you to save a backup."
    override val onbRolesTitle = "Who uses the app?"
    override val onbTodayHint = "Change it any time with the button at the top right: your data stays."
    override val onbTaskClub = "Run a club"
    override val onbTaskCoach = "Follow my students"
    override val onbTaskPlay = "Score a match"
    override val onbToday = "What do you want to do today?"
    override val onbClubTitle = "Your club"
    override val onbPrivacyTitle = "Your data"
    override val onbPrivacyText = "Matches, players, videos and notes stay on this phone: no account, no server. If you coach students (even minors), ask for their consent to film them and keep their data; you can delete it whenever you like. Every day the app copies them to Documents; now and then keep a copy off the phone too (More › Settings › Backup and data)."
    override val backupDueHint: (String?) -> String = { last -> if (last == null) "You have never saved a backup yet: tap to make one." else "Last backup: $last. Tap to make a new one." }
    override val drillsTitle = "Drills"
    override val drillsHint = "Guided drills: a stroke and its steps in a row (e.g. 20 cross-court forehands, then 20 down the line)"

    // TSM Arena
    override val arenaHint = "Tennis on the TV with your wristband"
    override val arenaNow = "Game on the TV"
    override val arenaPause = "Pause"
    override val arenaResume = "Resume"
    override val arenaRestart = "New game"
    override val arenaRestartAsk = "Start again from zero? The game in progress is lost."
    override val arenaVolume = "Volume on the TV"
    override val arenaNowHint = "You can also pause with the small wristband key or the play/pause key of the TV remote."
    override val arenaPlayers = "Players"
    override val arenaVsCpu = "Against the phone"
    override val arenaTwoPlayers = "Two players"
    override val arenaYou = "You"
    override val arenaBandReady = "Wristband connected"
    override val arenaBandMissing = "Wristband not connected (Devices)"
    override val arenaBandOld = "Wristband needs firmware 2.5"
    override val arenaTv = "On the TV"
    override val arenaTvHint = "Open the address in the TV browser (or scan the QR) on the same network or on this phone's hotspot. Press OK once on the page to hear the sound."
    override val arenaScreens: (Int) -> String = { n: Int -> "TVs connected: $n" }
    override val arenaHowTo = "Wristband on your racket wrist, space around you: swing or press the big key to start. The small key pauses."
    override val arenaMatch = "Match"
    override val arenaLevel = "Level"
    override val arenaEasy = "Easy"
    override val arenaNormal = "Normal"
    override val arenaHard = "Hard"
    override val arenaGames = "Games to win"
    override val arenaStrict = "Only the right stroke counts"
    override val arenaStrictHint = "A forehand instead of a backhand (or vice versa) loses the point. Recognised by the Arena stroke calibration or, without it, by the wristband's stroke calibration."
    override val arenaVoice = "Umpire voice"
    override val arenaTvLag = "TV delay"
    override val arenaLagLow = "Low"
    override val arenaLagMedium = "Medium"
    override val arenaLagHigh = "High"
    override val arenaTvLagHint = "If you are always late even when it feels right, raise it. Low for monitors and TVs in game mode."
    override val arenaPreview = "Try on the phone"
    override val arenaGraphics = "Graphics"
    override val arenaGfx2d = "2D"
    override val arenaGfxLow = "Simple 3D"
    override val arenaGfxReal = "Realistic 3D"
    override val arenaGfxHint = "If the TV stutters, the game switches by itself to lighter graphics (realistic, then simple, then 2D)."
    override val arenaWrist = "Strokes with the wrist"
    override val arenaSpin = "Spin with the wrist"
    override val arenaSpinHint = "Swing low to high: the ball goes with topspin (high over the net, high bounce). High to low: with slice (low and slower)."
    override val arenaWristAim = "Direction with the wrist"
    override val arenaWristAimHint = "After calibration your swing decides whether the ball goes cross-court or down the line, and timing only nudges it. Without calibration, timing decides."
    override val arenaAimCalibrate = "Calibrate"
    override val arenaAimForget = "Remove"
    override val arenaAimNone = "Direction not calibrated"
    override val arenaAimWeak = "Cross-court and down the line look alike: calibrate again with more different swings."
    override val arenaWristOld = "Spin and direction with the wrist need firmware 2.6 on the wristband."
    override val arenaAimPartial = "Calibration not finished: at least 3 cross-court and 3 down-the-line swings of the same stroke are needed. Do it to the end at least for the forehand."
    override val arenaMoveCamera = "Camera"
    override val arenaMoveFront = "Front"
    override val arenaMoveBack = "Back, wider"
    override val arenaMoveFrontHint = "You see the preview on the phone. The phone can stand upright or sideways: sideways it frames much wider."
    override val arenaMoveBackHint = "It frames more (it uses the wide-angle, if there is one), but the screen faces the TV: set it up with the preview, then turn it round. Best sideways."
    override val arenaModeMatch = "Match"
    override val arenaModeDrill = "Ball machine"
    override val arenaDrillHint = "Instead of a match, a machine feeds a series of balls to hit: no score, at the end the TV says how many you hit, how many went in and how many were on target."
    override val arenaDrillKind = "Drill"
    override val arenaDrillBalls = "Balls"
    override val arenaDrillPace = "Pace"
    override val arenaDrillTarget = "Target"
    override val arenaDrillTargetHint = "With a target the TV says before each ball where to send it; it counts as on target if it bounces in that half of the court, beyond the middle of the service box."
    override val arenaDrillKinds = listOf("Forehands", "Backhands", "Alternating", "Random")
    override val arenaDrillPaces = listOf("Slow", "Medium", "Fast")
    override val arenaDrillTargets = listOf("Anywhere", "Cross-court", "Down the line", "Alternating")
    override val arenaMove = "Movement"
    override val arenaMoveAuto = "Automatic"
    override val arenaMoveAided = "Assisted"
    override val arenaMoveOwn = "All yours"
    override val arenaMoveHint = "Automatic: the avatar runs to the ball by itself. Assisted: it follows you as you move in front of the TV, and near the ball it gets into the right spot. All yours: it goes where you are, and if you don't get there in time the shot is weak or missing."
    override val arenaMoveTwo = "Camera movement is only available in the match against the phone."
    override val arenaMoveSetup = "Stand the phone below the TV (sideways is best) facing you. The edges of the frame are the sidelines of the court: stand at the distance where the picture covers the space you have to move in, with all of you inside. The middle of the picture is the middle of the court; to move it to where you are now press the up arrow on the TV remote."
    override val arenaMoveModel = "Body tracking is needed (5 MB, downloaded once; then it works offline and the picture never leaves the phone)."
    override val arenaMoveDownload = "Download"
    override val arenaMoveDlFail = "Download failed: try again."
    override val arenaMoveNoCamera = "Permission to use the camera is needed."
    override val arenaMoveAllow = "Allow"
    override val arenaMoveNotSeen = "Can't see you: get fully into the frame."
    override val arenaMoveSlow = "The phone is slow: the avatar will follow you with some delay."
    override val arenaMoveFlip = "Swap right and left"
    override val arenaMoveFlipHint = "If you move right and the avatar goes left."
    override val arenaMoveUnsupported = "This phone can't use body tracking."
    override val arenaMoveStart = "Start the camera"
    override val arenaMoveSeen: (Int) -> String = { n: Int -> "I can see you · $n frames a second" }
    override val arenaMoveDownloading: (Int) -> String = { n: Int -> "Downloading… $n%" }
    override val arenaCalTitle = "Stroke calibration"
    override val arenaCalIntro = "To pick the direction with your wrist, Arena learns how you hit: 4 swings, 4 shots each. It takes about two minutes, once per player."
    override val arenaCalStart = "Start"
    override val arenaCalSkip = "Play without wrist direction"
    override val arenaCalUndo = "Redo the last one"
    override val arenaCalCancel = "Cancel"
    override val arenaCalShotHint = "Swing as if you were sending the ball where the arrow points."
    override val arenaCalDoneTitle = "Calibration done"
    override val arenaCalRedo = "Redo"
    override val arenaCalPlay = "Play"
    override val arenaCalNeeded = "Calibrate your strokes before playing"
    override val arenaCalNeededHint = "With wrist direction on, Arena starts only after the player's calibration. If you don't want to do it, play without: timing decides the direction."
    override val arenaCalTips = listOf("Wristband tight, on the racket wrist, as when you play.", "Racket in hand, no ball, with space around you.", "Before each swing, hold still for half a second in the ready position.", "Swing for real, at your speed: the phone beeps and vibrates at each swing it takes.")
    override val arenaCalQuality = listOf("Redo: the two swings look alike", "So-so", "Good")
    override val arenaCalStrokes = listOf("Forehand", "Backhand")
    override val arenaCalStepOf: (Int, Int) -> String = { a: Int, b: Int -> "Swing $a of $b" }
    override val arenaAimStep: (Int) -> String = { g: Int -> listOf("Forehand cross-court", "Forehand down the line", "Backhand cross-court", "Backhand down the line").getOrElse(g) { "" } }
    override val arenaAimDone: (Boolean, Boolean) -> String = { fore: Boolean, back: Boolean -> if (fore && back) "Calibrated: forehand and backhand" else if (fore) "Calibrated: forehand" else "Calibrated: backhand" }
    override val arenaAimShots: (Int, Int) -> String = { a: Int, b: Int -> "Swing $a of $b" }
    override val drillNew = "New drill"
    override val drillsNone = "No drills yet."
    override val drillName = "Drill name"
    override val drillAddStep = "Add a step"
    override val drillDelete = "Delete the drill"
    override val drillThen = ", then "
    override val drillChoose = "Drill"
    override val drillFree = "Free (no drill)"
    override val drillSayDone = "Drill finished"
    override val drillBandNext = "Next"
    override val drillFinished = "Drill finished"
    override val drillStep: (Int) -> String = { "Step $it" }
    override val drillShots: (Int) -> String = { n -> if (n == 1) "1 shot" else "$n shots" }
    override val drillDeleteAsk: (String) -> String = { "Delete the drill $it? Sessions already done stay." }
    override val drillSayNext: (String) -> String = { "Now $it" }
    override val drillStepOf: (Int, Int) -> String = { i, n -> "Step $i of $n" }
    override val drillTemplateName: (Int) -> String = { listOf("Forehand: cross-court and down the line", "Backhand: cross-court and down the line", "Serve: T and wide, deuce and ad side", "Volley: forehand and backhand").getOrElse(it) { "?" } }
    override val drillSession: (String) -> String = { "Drill: $it" }
    override val reportTitle = "Report for the student"
    override val reportHint = "Strokes with the percentage in and its trend, movement, one shot in and one out with the pictures, matches and your notes. Send it on WhatsApp or wherever you like."
    override val report30 = "Last 30 days"
    override val reportAll = "Everything"
    override val reportEmpty = "Nothing to report in this period yet."
    override val reportExamples = "Example shots"
    override val reportShotIn = "shot in"
    override val reportShotOut = "shot out"
    override val reportPdf = "Full PDF"
    override val reportImage = "Image for WhatsApp"
    override val reportFailed = "The report did not work: try again."
    override val reportPeriod: (String, String) -> String = { a, b -> "from $a to $b" }
    override val reportCoach: (String) -> String = { "coach: $it" }
    override val compareWith = "Compare with another shot"
    override val comparePick = "With which shot?"
    override val compareNone = "No other shot of this kind analysed and with its video."
    override val compareOverlay = "Overlay"
    override val compareThisSession = "this session"
    override val membersTitle = "Members"
    override val membersHint = "Cards, certificates and contacts"
    override val membersNone = "No members yet: add one with New member."
    override val membersNew = "New member"
    override val membersAll = "All"
    override val membersTodo = "To sort out"
    override val membersPickTitle = "Who is joining?"
    override val membersPickHint = "Pick a player who is already there or create a new one."
    override val membersNewPlayer = "New player"
    override val memberSection = "Club member"
    override val memberEnroll = "Enrol as member"
    override val memberEdit = "Member details"
    override val memberRemove = "Remove from members"
    override val memberPhone = "Phone"
    override val memberEmail = "Email"
    override val memberBirth = "Date of birth"
    override val memberSince = "Member since"
    override val memberNumber = "Club card"
    override val memberFitpNumber = "FITP card"
    override val memberFitpYear = "FITP card year"
    override val memberFitpAgonist = "Competitive"
    override val memberFitpNonAgonist = "Non-competitive"
    override val memberFitpOther = "Other"
    override val memberRankingLabel = "FITP ranking"
    override val memberRanking = "FITP ranking (e.g. 4.1)"
    override val memberMedical = "Medical certificate"
    override val memberMedicalAgonistic = "Competitive"
    override val memberMedicalNon = "Non-competitive"
    override val memberMedicalUntil = "Expires on"
    override val memberMedicalNote = "Only the type and expiry are kept: the certificate stays in its file."
    override val memberPrivacy = "Consent to data processing"
    override val memberPhotos = "Consent to photos and videos"
    override val memberGuardian = "Parent or guardian"
    override val memberGuardianPhone = "Parent's phone"
    override val memberMinor = "Under 18: the parent and their phone are needed."
    override val memberNotSet = "not set"
    override val memberOk = "all in order"
    override val memberYes = "Yes"
    override val issueNoPrivacy = "privacy consent missing"
    override val issueNoMedical = "medical certificate missing"
    override val issueMedicalExpired = "certificate expired"
    override val issueNoGuardian = "parent details missing"
    override val issueNoContact = "no contact"
    override val membersCount: (Int, Int) -> String = { n, todo -> "$n ${if (n == 1) "member" else "members"} · $todo to sort out" }
    override val memberRemoveAsk: (String) -> String = { "Remove $it from members? Cards, certificate and consents are deleted; the player and their matches stay." }
    override val issueNoFitp: (Int) -> String = { "FITP card $it missing" }
    override val issueMedicalSoon: (String) -> String = { "certificate expires on $it" }
    override val memberMedicalShort: (String) -> String = { "certificate until $it" }
    override val paymentsTitle = "Fees and payments"
    override val paymentsHint = "Who owes, who paid, receipts"
    override val paymentsExport = "Export payments (CSV)"
    override val paymentsExportHint = "All the year's payments, with receipt number, method and reference: it opens in a spreadsheet, for the accountant."
    override val paymentsCsvName = "Payments"
    override val paymentsCsvHeader = "Date;Receipt;Name;Description;Method;Reference;Amount"
    override val feesTitle = "Fees"
    override val feesNone = "No fees: create one with New fee (e.g. Membership 2027)."
    override val feeNew = "New fee"
    override val feeName = "Name (e.g. Membership 2027)"
    override val feeAmount = "Amount"
    override val feeDue = "Due by"
    override val feeKindMembership = "Membership"
    override val feeKindFitp = "FITP card"
    override val feeKindCourse = "Course"
    override val feeKindTournament = "Tournament"
    override val feeKindOther = "Other"
    override val feeDelete = "Delete fee"
    override val feeChargeAll = "Charge all members"
    override val feeChargeAllDone = "All members already have this fee."
    override val dueTitle = "To collect"
    override val dueNone = "Nothing to collect."
    override val chargeNew = "New charge"
    override val chargeFree = "Other amount"
    override val chargeLabel = "Description"
    override val chargePaid = "paid"
    override val chargeUnpaid = "to pay"
    override val chargeCancelled = "cancelled"
    override val chargeCancel = "Cancel the charge"
    override val chargeDelete = "Delete the charge"
    override val chargeDeleteAsk = "Delete this charge?"
    override val chargeCancelAsk = "Cancel the charge? It is no longer owed; payments made stay in the register."
    override val payRecord = "Record payment"
    override val payAmount = "Amount paid"
    override val payDate = "Date"
    override val payCash = "Cash"
    override val payTransfer = "Bank transfer"
    override val payPos = "Card (POS)"
    override val paySatispay = "Satispay"
    override val payOther = "Other"
    override val payRef = "Reference (transfer ID, note…)"
    override val payReceipt = "Receipt"
    override val payReceiptNow = "Receipt now (PDF)"
    override val payDelete = "Cancel the payment"
    override val payDeleteAsk = "Cancel this payment? The receipt number is not reused."
    override val receiptTitle = "Receipt"
    override val receiptNotFiscal = "Non-fiscal document"
    override val receiptReceivedFrom = "Received from"
    override val receiptFor = "For"
    override val receiptAmount = "Amount"
    override val receiptMethod = "Method"
    override val receiptSignature = "Signed by"
    override val moneyInvalid = "Invalid amount"
    override val paymentsIncome: (Int, String) -> String = { y, a -> "Collected in $y: $a" }
    override val paymentsOpen: (String, Int) -> String = { a, n -> "To collect: $a from $n ${if (n == 1) "person" else "people"}" }
    override val feeDueShort: (String) -> String = { "by $it" }
    override val feeChargedLine: (Int, Int) -> String = { paid, total -> "$paid paid of $total" }
    override val feeDeleteAsk: (String) -> String = { "Delete the fee $it? Charges already made stay." }
    override val feeChargeAllAsk: (String, Int) -> String = { name, n -> "Charge $name to $n ${if (n == 1) "member" else "members"} who ${if (n == 1) "doesn't" else "don't"} have it yet?" }
    override val chargePartial: (String) -> String = { "$it left" }
    override val chargeLate: (String) -> String = { "late: $it left" }
    override val payReceiptNo: (String) -> String = { "Receipt no. $it" }
    override val issueFeeDue: (String) -> String = { "to pay: $it" }
    override val ctTitle = "Club tournaments"
    override val ctHint = "Entries, draw and results"
    override val ctNew = "New tournament"
    override val ctNone = "No tournaments: create one with New tournament."
    override val ctOpen = "Entries open"
    override val ctRunning = "In progress"
    override val ctDone = "Finished"
    override val ctSocial = "Social"
    override val ctDoubles = "Doubles"
    override val ctSingles = "Singles"
    override val ctFormatGroups = "Groups + draw"
    override val ctFormatKnockout = "Knockout"
    override val ctDraw = "Draw"
    override val ctMakeKnockout = "Final draw"
    override val ctTabEntries = "Entries"
    override val ctTabDraw = "Draw sheet"
    override val ctTabMatches = "Matches"
    override val ctUndoDraw = "Redo the draw"
    override val ctDrawTooFew = "At least two entries in order are needed."
    override val ctPaidOnlyShort = "paid only"
    override val ctAddEntry = "Enter"
    override val ctNoEntries = "No entries."
    override val ctInOrder = "in order"
    override val ctBye = "bye"
    override val ctWalkover = "w/o"
    override val ctRetired = "ret."
    override val ctNotDrawn = "The draw sheet comes from the draw, on the Entries tab."
    override val ctColWon = "W"
    override val ctColSets = "Sets"
    override val ctColGames = "Games"
    override val ctGroupsFirst = "The final draw is made once the groups are over."
    override val ctToPlay = "To play"
    override val ctPlayed = "Played"
    override val ctWinner = "Winner"
    override val ctScore = "Score (e.g. 6-4 3-6 10-8)"
    override val ctWalkoverLong = "Won by walkover (w/o)"
    override val ctRetiredLong = "Retired during the match"
    override val ctWhere = "Where and when"
    override val ctCourt = "Court"
    override val ctTime = "Time"
    override val ctClearResult = "Clear the result"
    override val ctEditDraw = "Edit draw sheet"
    override val ctEditDone = "Done editing"
    override val ctEditHint = "Tap a player or a bye, then the other place: the two swap. Anything that already has a result cannot move."
    override val ctEditGroupsHint = "Tap two entries from different groups: they swap. Anyone with a result cannot move."
    override val ctEditPicked = "Now tap the place to swap with."
    override val ctEditSubs = "Or put in this place:"
    override val ctEditNo = "Not possible: a match would have no players or already has a result."
    override val ctEditFitp = "FITP tournament: edit only if the referee allows it. Edits stay recorded."
    override val ctEdited: (Int) -> String = { "Manual edits to the draw sheet: $it" }
    override val ctSeedHint = "Seed: usually from the FITP ranking; here you choose it by hand."
    override val ctSeedAuto = "from the ranking"
    override val ctRemoveEntry = "Withdraw the entry"
    override val ctName = "Tournament name"
    override val ctFitpHint = "FITP: this year's competitive card, competitive certificate valid at the start and ranking within the limit."
    override val ctSocialHint = "Social: valid medical certificate; non-members are flagged."
    override val ctCategory = "Category (e.g. Men's singles, Over 45)"
    override val ctGroupsCount = "Groups"
    override val ctQualify = "Qualify from each group"
    override val ctStart = "Start"
    override val ctEnd = "End"
    override val ctFee = "Entry fee (per player)"
    override val ctPaidOnly = "Only paid entries in the draw"
    override val ctPaidOnlyHint = "Who hasn't paid stays among the entries but is not drawn."
    override val ctLimit = "Maximum ranking (e.g. 4.1; empty = open)"
    override val ctFitpCode = "FITP tournament code"
    override val ctReferee = "Referee"
    override val ctDelete = "Delete the tournament"
    override val ctFinal = "Final"
    override val ctSemi = "Semi-finals"
    override val ctQuarter = "Quarter-finals"
    override val ctLast16 = "Round of 16"
    override val ctLast32 = "Round of 32"
    override val ctNotMember = "not a member"
    override val ctNoMedical = "certificate not valid"
    override val ctMedicalNotAgonistic = "certificate not competitive"
    override val ctNoFitpCard = "no FITP card for this year"
    override val ctNotAgonistCard = "non-competitive card"
    override val ctRankTooHigh = "ranking above the limit"
    override val ctUnpaid = "entry fee to pay"
    override val ctEntriesCount: (Int) -> String = { "$it ${if (it == 1) "entry" else "entries"}" }
    override val ctChampion: (String) -> String = { "Winner: $it" }
    override val ctLimitShort: (String) -> String = { "lim. $it" }
    override val ctDrawAsk: (Int) -> String = { "$it entries in order go into the draw, seeded by ranking." }
    override val ctDrawExcluded: (Int) -> String = { "$it ${if (it == 1) "is" else "are"} left out: not in order (see Entries)." }
    override val ctDates: (String, String) -> String = { a, b -> if (a == b) a else "$a to $b" }
    override val ctFeeLine: (String) -> String = { "entry fee $it" }
    override val ctFitpCodeLine: (String) -> String = { "FITP code $it" }
    override val ctRefereeLine: (String) -> String = { "referee $it" }
    override val ctGroup: (String) -> String = { "Group $it" }
    override val ctSeedN: (Int) -> String = { "seed no. $it" }
    override val ctPickPartner: (String) -> String = { "$it's partner" }
    override val ctDeleteAsk: (String) -> String = { "Delete the tournament $it? Unpaid entry fees are removed, payments stay in the register." }
    override val ctFeeName: (String) -> String = { "Entry $it" }
    override val ctRoundN: (Int) -> String = { "Round $it" }
    override val ntWhenTbd = "time to be confirmed"
    override val ntDues = "still to pay:"
    override val ntMemberTodo = "to be in order with the club you still need:"
    override val ntMemberHow = "Drop by the club office when you can. Thanks!"
    override val ntKindEntries = "Entry and fee"
    override val ntKindNext = "Next match (to each)"
    override val ntKindOrder = "Order of play for a day"
    override val ntKindDraw = "Draw sheet (image)"
    override val ntKindFree = "Free message"
    override val ntDuesButton = "Remind who owes"
    override val ntMembersButton = "Notify members"
    override val ntMembersTodo = "Those with something to sort out"
    override val ntMembersAll = "Message to all members"
    override val ntAll = "To everyone"
    override val ntShare = "Share (WhatsApp group, Telegram, social)"
    override val ntNoContact = "no contact"
    override val ntNoApp = "No app for this."
    override val ntNobody = "Nobody to notify."
    override val ntText = "Message text"
    override val ntHint = "The app opens with the message already written: check it and press Send. The tick remembers who you've already notified."
    override val ntPickDay = "Which day?"
    override val ntChoose = "Which notice?"
    override val ntButton = "Notify participants"
    override val ntSent = "notified"
    override val ntHello: (String) -> String = { "Hi $it," }
    override val ntHelloParent: (String) -> String = { "Hello, a notice about $it:" }
    override val ntEntered: (String) -> String = { "your entry to the $it tournament is confirmed." }
    override val ntFeePaid: (String) -> String = { "Entry fee paid: $it." }
    override val ntFeeDue: (String) -> String = { "Entry fee to pay: $it, at the club office." }
    override val ntMatch: (String, String) -> String = { r, t -> "$r of $t:" }
    override val ntTotal: (String) -> String = { "Total: $it" }
    override val ntOrderTitle: (String, String) -> String = { t, d -> "Order of play – $t, $d" }
    override val ntOrderAll: (String) -> String = { "Scheduled matches – $it" }
    override val ntDrawText: (String) -> String = { "The $it draw" }
    override val ntEntriesList: (String) -> String = { "Entries for $it:" }
    override val ntEmailAll: (Int) -> String = { "Email to all in BCC ($it)" }
    override val ntSmsAll: (Int) -> String = { "SMS to all ($it)" }
    override val ntOneByOne: (Int, Int) -> String = { done, n -> "One by one ($done of $n)" }
    override val planTitle = "Court planner"
    override val planHint = "Bookings, lessons and closures, day by day; tournament matches are already in"
    override val planSettings = "Hours and prices"
    override val planDay = "Day"
    override val planToday = "Back to today"
    override val bkNew = "New booking"
    override val bkDuration = "Duration"
    override val bkConflict = "The court is already taken at that time."
    override val bkAddPlayer = "Add player"
    override val bkGuests = "Guests (names separated by commas)"
    override val bkNote = "Note"
    override val bkPrice = "Price"
    override val bkLights = "With lights"
    override val bkRepeatNo = "Doesn't repeat"
    override val bkNotify = "Notify the players"
    override val bkDelete = "Delete booking"
    override val bkDeleteAsk = "Delete the booking? Unpaid charges are removed."
    override val bkDeleteOne = "This one only"
    override val bkDeleteSeries = "This and the next in the series"
    override val planOpen = "Opening"
    override val planClose = "Closing"
    override val planSlot = "Length of a slot"
    override val planPrice = "Price per hour"
    override val planPriceLights = "Price per hour with lights"
    override val planLightsFrom = "Lights from"
    override val planTournamentMinutes = "Length of a tournament match"
    override val bkPlay = "Play"
    override val bkLesson = "Lesson"
    override val bkClosed = "Closed"
    override val bkOther = "Other"
    override val bkTitle = "Booking"
    override val planBusy: (Int) -> String = { "${it}h booked" }
    override val bkSkipped: (String) -> String = { "Skipped because the court was taken: $it" }
    override val bkMinutes: (Int) -> String = { if (it % 60 == 0) "${it / 60} hr" else if (it > 60) "${it / 60} hr ${it % 60} mins" else "$it mins" }
    override val bkCharge: (Int) -> String = { "Charge the players (split by $it)" }
    override val bkRepeatWeeks: (Int) -> String = { "Every week for $it weeks" }
    override val bkNotice: (String) -> String = { "Booking: $it" }
    override val blkTitle = "Non-bookable courts"
    override val blkHint = "For courses, tournaments and maintenance: no booking at those times (course lessons yes, and tournament matches show on top)."
    override val blkNew = "New non-bookable period"
    override val blkNone = "No non-bookable periods."
    override val blkLabel = "Name (e.g. Tennis school, Social tournament)"
    override val blkCourse = "Course"
    override val blkTournament = "Tournament"
    override val blkMaintenance = "Maintenance"
    override val blkAllCourts = "All courts"
    override val blkFrom = "From"
    override val blkTo = "To"
    override val blkDays = "Days"
    override val blkAllDay = "All day"
    override val blkStart = "From"
    override val blkEnd = "Until"
    override val blkDelete = "Delete"
    override val blkEveryDay = "every day"
    override val crtCovered = "indoor"
    override val crtOpen = "outdoor"
    override val crtHeating = "Heating"
    override val crtNoLightsWarn = "This court has no lights."
    override val crtTitle = "Courts"
    override val crtClay = "Clay"
    override val crtGrass = "Grass"
    override val crtHard = "Hard"
    override val crtLightsShort = "lights"
    override val crtHeatedShort = "heated"
    override val crtLights = "Lights"
    override val crtPricesHint = "Prices for this court: empty = the general ones."
    override val crtHeatingSupplement = "Heating supplement per hour"
    override val bkPayWhere = "How it's paid"
    override val bkPayCourt = "At the court"
    override val blkBlocked: (String) -> String = { "Not bookable: $it" }
    override val blkCell: (String) -> String = { "Not bookable\n$it" }
    override val blkFromTournament: (String) -> String = { "From the tournament: $it" }
    override val crtHeatingPrice: (String) -> String = { "+$it per hour" }
    override val ntPayCourt: (String) -> String = { "Pay at the court: $it each." }
    override val ntPayHow = "You can pay with:"
    override val bkPayOnline = "Online"
    override val payOptionsNone = "No remote payment method with a link, IBAN or number: add one in Fees and payments › Payment methods."
    override val ptTitle = "Payment methods"
    override val ptHint = "The ones the club accepts, chosen by whoever runs it: you pick one when recording a payment. Remote ones (Satispay, PayPal, Revolut, Bancomat Pay, bank transfer, a SumUp link…) with a link, IBAN or number go into notices and reminders."
    override val ptNew = "New payment method"
    override val ptName = "Name (e.g. Satispay, PayPal, Bank transfer)"
    override val ptDetails = "Link, IBAN or number (optional)"
    override val ptOnline = "Paid remotely"
    override val ptOnlineHint = "It goes into notices and reminders, with the link, IBAN or number."
    override val ptOnlineShort = "remote"
    override val ptAtClub = "at the office"
    override val ptDelete = "Delete"
    override val crtNew = "New court"
    override val crtName = "Court name"
    override val crtDelete = "Delete the court"
    override val crtExists = "There is already a court with this name."
    override val crtPhotos = "Photos"
    override val crtPhotosAfter = "Photos can be added once the court is saved."
    override val crtPhotoAdd = "Add photos"
    override val crtPhotoRemove = "Remove photo"
    override val blkShort = "Not bookable"
    override val clubNameHint = "In notices and on receipts"
    override val clubCourtsElsewhere = "Courts are created, renamed and deleted in Courts › Courts."
    override val ntPayOnline: (String) -> String = { "Pay remotely: $it each." }
    override val bkPaidWith: (String) -> String = { "Paid: $it" }
    override val crtDeleteAsk: (String, Int) -> String = { name, n -> "Delete $name?" + if (n > 0) " The $n bookings from today on are deleted too." else "" }
    override val crtPhotosCount: (Int) -> String = { "$it ${if (it == 1) "photo" else "photos"}" }
    override val tvGroupsTitle = "Groups"
    override val ctTvShow = "Show on the TV scoreboard"
    override val ctTvHide = "Remove from the TV scoreboard"
    override val ctTvOff = "TV scoreboard off: turn it on in Devices"
    override val tvNoMatches = "No matches scheduled"
    override val scTitle = "Tennis school"
    override val scHint = "Courses, students, attendance, fees"
    override val scNew = "New course"
    override val scNone = "No courses: create one with New course."
    override val scSoon = "Starting soon"
    override val scNotify = "Notify the students"
    override val scTabStudents = "Students"
    override val scTabLessons = "Lessons"
    override val scTabFees = "Fees"
    override val scAddStudent = "Add student"
    override val scRemoveStudent = "Remove from the course"
    override val scNoLessons = "No lessons: add times to the course."
    override val scCancelled = "cancelled"
    override val scToMark = "to mark"
    override val scPast = "Held"
    override val scUpcoming = "Upcoming"
    override val scNoFee = "No fee for this course: set it in Edit."
    override val scMonthly = "per month"
    override val scSeasonFee = "for the season"
    override val scChargeStudents = "Charge the students"
    override val scCancelLesson = "Lesson cancelled"
    override val scWhoWasThere = "Who was there"
    override val scNotifyCancelled = "Cancel and notify the students"
    override val scName = "Course name (e.g. Juniors U10 · Group A)"
    override val scLevel = "Level (e.g. Beginners, Competitive)"
    override val scCoach = "Coach"
    override val scCoachPick = "Pick the coach from the database"
    override val scSchedule = "Times"
    override val scAddSlot = "Add a time"
    override val scScheduleHint = "For times with a court, that court becomes not bookable in the planner for the whole season."
    override val scNoMax = "No limit on places"
    override val scFee = "Fee"
    override val scDelete = "Delete the course"
    override val scSeason = "season"
    override val scCancelledTitle = "Lesson cancelled"
    override val scStudentsCount: (Int, Int) -> String = { n, max -> "$n ${if (n == 1) "student" else "students"}" + if (max > 0) " of $max" else "" }
    override val scNext: (String) -> String = { "next: $it" }
    override val scCoachLine: (String) -> String = { "coach $it" }
    override val scAttendance: (Int, Int) -> String = { p, t -> "attended $p of $t" }
    override val scPresent: (Int, Int) -> String = { p, t -> "$p of $t" }
    override val scShowAll: (Int) -> String = { "Show all ($it)" }
    override val scCharged: (Int) -> String = { "$it new charges" }
    override val scMax: (Int) -> String = { "At most $it students" }
    override val scDeleteAsk: (String) -> String = { "Delete the course $it? Courts become bookable again; fees already charged stay in the register." }
    override val scCancelledNotice: (String) -> String = { "The $it lesson is cancelled:" }
    override val tmTitle = "Teams and leagues"
    override val tmHint = "Roster, fixtures and call-ups"
    override val tmNew = "New team"
    override val tmNone = "No teams: create one with New team."
    override val tmNewFixture = "New fixture"
    override val tmTabRoster = "Roster"
    override val tmTabFixtures = "Fixtures"
    override val tmAddPlayer = "Add player"
    override val tmRosterEmpty = "No players in the roster."
    override val tmCaptain = "captain"
    override val tmNoFixtures = "No fixtures: add one with New fixture."
    override val tmAvailability = "Availability"
    override val tmYes = "Yes"
    override val tmMaybe = "Maybe"
    override val tmNo = "No"
    override val tmAskAll = "Ask everyone's availability"
    override val tmCallUp = "Called up"
    override val tmRubbers = "Rubbers"
    override val tmSendResult = "Send the result"
    override val tmTheirs = "Opponent"
    override val tmTheirs2 = "Second opponent"
    override val tmScoreOurs = "Score from our side (e.g. 6-4 3-6 10-8)"
    override val tmWeWon = "Won"
    override val tmTheyWon = "Lost"
    override val tmOpponent = "Opposing team (e.g. TC Other)"
    override val tmHome = "home"
    override val tmAway = "away"
    override val tmPlace = "Where it's played"
    override val tmMeeting = "Meeting point (time and place)"
    override val tmHoldCourts = "Courts held for the fixture (not bookable in the planner)"
    override val tmDeleteFixture = "Delete the fixture"
    override val tmDeleteFixtureAsk = "Delete this fixture? Held courts become bookable again."
    override val tmName = "Team name (e.g. TC Test D1)"
    override val tmChampionship = "Championship (e.g. Men's Series D1)"
    override val tmSeason = "Season"
    override val tmFitp = "FITP championship"
    override val tmFitpHint = "In the roster and call-up, the competitive card and competitive certificate for the match day are checked."
    override val tmSingles = "Singles per fixture"
    override val tmDoubles = "Doubles per fixture"
    override val tmPickCaptain = "Pick the captain"
    override val tmDelete = "Delete the team"
    override val tmOngoing = "in progress"
    override val tmWon = "won"
    override val tmLost = "lost"
    override val tmDraw = "draw"
    override val tmReplyYesNo = "Reply to this message with YES, NO or MAYBE."
    override val tmAvailabilityTitle = "Availability"
    override val tmCallUpTitle = "Call-up"
    override val tmResultTitle = "Result"
    override val tmRecord: (Int, Int) -> String = { w, l -> "W $w · L $l" }
    override val tmDrawn: (Int) -> String = { "D $it" }
    override val tmPlayers: (Int) -> String = { "$it ${if (it == 1) "player" else "players"}" }
    override val tmMeetingLine: (String) -> String = { "Meeting: $it" }
    override val tmCourtsHeld: (String) -> String = { "Courts held: $it" }
    override val tmAskMissing: (Int) -> String = { "Ask those who haven't replied ($it)" }
    override val tmSendCallUp: (Int) -> String = { "Send the call-up ($it)" }
    override val tmOurs: (Int) -> String = { if (it == 1) "Our player" else "Our two players" }
    override val tmHours: (Int) -> String = { "For $it hours" }
    override val tmCaptainLine: (String) -> String = { "Captain: $it" }
    override val tmDeleteAsk: (String) -> String = { "Delete the team $it with its fixtures? Held courts become bookable again." }
    override val tmAskAvailability: (String) -> String = { "are you available for $it?" }
    override val tmCalledUp: (String) -> String = { "you're called up for $it." }
    override val tmSingleN: (Int) -> String = { "Singles $it" }
    override val tmDoubleN: (Int) -> String = { "Doubles $it" }
    override val transferPickTitle = "Which matches do you send?"
    override val transferPickHint = "Pick the matches to send to the other phone: their players' photos and cards go with them."
    override val transferPickAll = "All"
    override val transferPickNone = "None"
    override val transferPickWeek = "Last 7 days"
    override val transferPickPlayer = "Of a player…"
    override val transferSuspended = "suspended"
    override val transferSendN: (Int) -> String = { "Send ($it)" }
    override val susNone = "No suspended matches."
    override val historySuspended: (Int) -> String = { "$it suspended ${if (it == 1) "match" else "matches"}" }
    override val historySuspendedTab = "Suspended"
    override val susDeleteN: (Int) -> String = { "Delete ($it)" }
    override val susDeleteAsk: (Int) -> String = { "Delete $it suspended matches? They can't be resumed any more." }
    override val setupPickPlayer = "Pick the player"
    override val setupChange = "Change"
    override val setupNotInDb: (String) -> String = { "$it is not in the database: pick them from the list or create them." }
    override val playerHeight = "Height (cm)"
    override val playerWeight = "Weight (kg)"
    override val playerBodyHint = "With date of birth and sex they're used for the heart strap's calories."
    override val playerClub = "Home club"
    override val playerBackhand = "Backhand"
    override val backhandOne = "1 hand"
    override val backhandTwo = "2 hands"
    override val playerAge: (Int) -> String = { "$it years old" }
    override val memberValidUntil: (String) -> String = { "until $it" }
    override val deskTitle = "Office from PC"
    override val deskHint = "Members, payments and planner on a PC"
    override val deskIntro = "The computer opens a page served by this phone: the data stays here and is encrypted in transit. Phone and computer must be on the same network. It turns itself off after half an hour with nobody connected."
    override val deskStart = "Turn on"
    override val deskShare = "Share the address"
    override val deskScan = "Scan the computer's QR"
    override val deskScanHint = "The page on the computer shows a QR: scan it, then tap Allow."
    override val deskScanBad = "Invalid or expired QR: reload the page on the computer."
    override val deskStop = "Turn off"
    override val deskFailed = "It did not start: try again."
    override val deskAddress = "Type this address in the computer's browser"
    override val deskWarning = "After that the browser remembers it. If the warning comes back without you changing phone or reinstalling the app, do not continue and compare the fingerprint below with the browser's."
    override val deskCode = "Access code"
    override val deskCodeHint = "If you cannot use the camera, type it on the computer. It works once and changes every 5 minutes. Keep it to yourself."
    override val deskNoNetwork = "No network: connect the phone to Wi-Fi or turn on the hotspot."
    override val deskFingerprint = "Certificate fingerprint (SHA-256), to compare in the browser if you want to check"
    override val deskDisconnect = "Disconnect the computer"
    override val deskAskTitle = "Allow access?"
    override val deskAllow = "Allow"
    override val deskDeny = "Deny"
    override val deskNotif = "On: the computer can manage the club data"
    override val deskConnected: (String) -> String = { x -> "Connected: $x" }
    override val deskAsk: (String) -> String = { x -> "Computer $x entered the right code and will be able to view and change the club data. Is it you?" }
    override val srvTitle = "Club server"
    override val srvButtonHint = "Optional: players book by themselves"
    override val srvIntro = "Optional. With a small server at the club (a Raspberry Pi or an old PC) invited players book courts by themselves from their phone, iPhone too, with the rules set here. Without a server nothing changes: bookings go through the club office."
    override val srvAddress = "Server address"
    override val srvAddressHint = "As the server prints it at start-up, e.g. http://192.168.1.50:8080 (or https://… from the internet)"
    override val srvSetupCode = "Pairing code"
    override val srvSetupHint = "The server prints it at start-up and in the file setup-code.txt. It works only once."
    override val srvPair = "Pair"
    override val srvConnected: (String) -> String = { "Connected to $it" }
    override val srvLastSync: (String) -> String = { "Schedule sent: $it" }
    override val srvNeverSynced = "Schedule not sent yet"
    override val srvSyncNow = "Send now"
    override val srvSynced = "Schedule sent"
    override val srvUnpair = "Disconnect the server"
    override val srvUnpairAsk = "Disconnect the server? Players cannot book until you pair it again (it will need a new code: sudo tsm-reset-admin on the USB stick, sudo ./reset-admin.sh in the kit). Bookings already in the schedule stay."
    override val srvOpen = "Online booking open"
    override val srvOpenHint = "Off: players see the schedule but cannot book"
    override val srvDaysAhead = "How many days ahead"
    override val srvMaxFuture = "Bookings per player"
    override val srvMaxMinutes = "Longest booking"
    override val srvCancelHours = "Self-cancel up to (hours before)"
    override val srvNotice = "Book up to (minutes before)"
    override val srvCourts = "Courts bookable online"
    override val srvPayInfo = "How to pay (players read this)"
    override val srvPayLinkHint = "With a link (PayPal.me, Satispay, bank) players get a Pay button next to their bookings."
    override val srvPlayers: (Int) -> String = { "Connected players: $it" }
    override val srvInviteHow = "To invite a player: open their card and tap Invite to book online."
    override val srvInvite = "Invite to book online"
    override val srvInviteHint = "The player scans the QR with the camera (or opens the link) and books from the club page. On iPhone: Share › Add to Home Screen. With the TSM app: More › I have a club invitation › Scan the QR."
    override val srvInviteCode: (String) -> String = { "Code: $it" }
    override val srvInviteUntil: (String) -> String = { "Works once, until $it" }
    override val srvShare = "Share the link"
    override val srvShareText: (String, String) -> String = { a, b -> "Book the courts at $a here: $b" }
    override val srvLinked: (String) -> String = { "Books online · last seen $it" }
    override val srvRevoke = "Remove online access"
    override val srvOnlineTag = "online"
    override val srvErrNet = "The server does not answer: check the address and that the phone is on the same network (or online)."
    override val srvErrCode = "Wrong or already used code."
    override val srvErrAuth = "The server no longer knows this phone: disconnect and pair again."
    override val srvErrNotTsm = "There is no TSM club server at that address."
    override val srvErrOther: (String) -> String = { "Server error: $it" }
    override val srvTunnelTitle = "Internet access without touching the router"
    override val srvTunnelHint = "Players can book from home too: a free Tailscale account is all you need, with no ports to open."
    override val srvTunnelOn = "Turn on"
    override val srvTunnelOff = "Turn off"
    override val srvTunnelOpen = "Open Tailscale"
    override val srvTunnelWorking = "The server is preparing the connection: this may take a few minutes."
    override val srvTunnelLogin = "Open Tailscale and sign in with your account (or create a free one). Then come back here."
    override val srvTunnelEnable = "Last step: open Tailscale and confirm turning on Funnel. Then come back here."
    override val srvTunnelKey = "To avoid signing in again every six months: on login.tailscale.com, under Machines, choose Disable key expiry for this server."
    override val srvTunnelFail = "It did not work: check that the server has internet access and try again."
    override val srvTunnelUpdate = "To use this, update the server: run install.sh again with the new kit."
    override val srvTunnelReady: (String) -> String = { "On: $it. Invitations use this address." }
    override val srvPublicUrl = "Address from the internet (optional)"
    override val srvPublicUrlHint = "e.g. https://tcprova.duckdns.org: used by invitations (from home and on iPhone) and by the office away from the club"
    override val srvErrPairLocal = "Pairing works only from the club network: use the local address (http://…:8080)."
    override val pbTitle = "Book a court"
    override val pbEntryJoined: (String) -> String = { "$it: free courts and your bookings" }
    override val pbJoinIntro = "Scan the invitation QR the club office gave you, or paste the invitation link (or type the code and the club address)."
    override val pbScan = "Scan the QR"
    override val pbScanPrompt = "Scan the club invitation QR"
    override val pbInvite = "Invitation link or code"
    override val pbServer = "Club address (code only)"
    override val pbJoin = "Join"
    override val pbMine = "Your bookings"
    override val pbNone = "No bookings"
    override val pbCancel = "Cancel"
    override val pbCancelAsk = "Cancel this booking?"
    override val pbCancelled = "Booking cancelled"
    override val pbCallOffice = "To cancel it now, call the club office."
    override val pbDay = "Pick the day"
    override val pbToday = "Today"
    override val pbFree = "Free"
    override val pbBusy = "Taken"
    override val pbMineCell = "Yours"
    override val pbBlocked = "Not bookable"
    override val pbConfirm = "Confirm"
    override val pbDuration = "Length"
    override val pbHeating = "Heating"
    override val pbLights = "With lights"
    override val pbPrice = "Price"
    override val pbFreePrice = "free"
    override val pbPay: (String) -> String = { "Payment: $it" }
    override val pbPayNow = "Pay"
    override val pbClosed = "Online booking is closed right now: you can see the schedule but not book."
    override val pbRules: (Int, Int) -> String = { a, b -> "You can book up to $a days ahead, at most $b bookings at a time." }
    override val pbCancelRule: (Int) -> String = { "You can cancel yourself up to $it hours before." }
    override val pbLeave = "Leave this club"
    override val pbLeaveAsk = "Sign out on this phone? You will need a new invitation from the office to come back."
    override val pbErrNet = "The club server is not answering. Try again shortly."
    override val pbErrInvite = "Wrong or expired invitation: ask the club office for a new one."
    override val pbErrUrl = "With the code you also need the club address (or use the invitation link)."
    override val pbErrTries = "Too many attempts: try again in fifteen minutes."
    override val pbErrAuth = "This phone is no longer connected to the club: ask the office for a new invitation."
    override val pbErrClosed = "Online booking is closed."
    override val pbErrCourt = "This court cannot be booked online."
    override val pbErrPast = "This time has already passed."
    override val pbErrSoon = "It is too late to book this time: call the club office."
    override val pbErrFar = "This day cannot be booked yet."
    override val pbErrSlot = "Pick a time from the schedule."
    override val pbErrLong = "The booking is too long."
    override val pbErrBlocked = "The court cannot be booked at this time."
    override val pbErrTaken = "Someone has just booked this time."
    override val pbErrMany = "You already have the most bookings allowed: play one or cancel one first."
    override val pbErrLate = "It is too late to cancel yourself: call the club office."
    override val pbErrSynced = "The club has not published the schedule yet."
    override val srvAlerts = "Notify me of online bookings"
    override val srvAlertsHint = "A notification when a player books or cancels: about every 15 minutes, even with the app closed"
    override val srvAlertsOff = "TSM notifications are off in the phone settings: turn them on to get the alerts."
    override val srvAlertChannel = "Online bookings"
    override val srvAlertNew: (String) -> String = { "New booking: $it" }
    override val srvAlertGone: (String) -> String = { "Cancelled: $it" }
    override val srvAlertMany: (Int) -> String = { "$it changes in online bookings" }
    override val srvRemind = "Reminder to players (hours before, 0 = none)"
    override val pbReminders = "Reminders on the phone"
    override val pbRemindersHint: (Int) -> String = { "A notification $it hours before the match and if the office removes one of your bookings" }
    override val pbAlertChannel = "Your bookings"
    override val pbAlertReminder = "Match reminder"
    override val pbAlertRemoved = "Booking removed by the club office"
    override val pbWaiting = "Waiting"
    override val pbWaitText = "This slot is taken. If it becomes free we tell you right away: whoever books first gets it."
    override val pbWaitAny = "Any court at this time is fine"
    override val pbWaitAsk = "Tell me if it frees up"
    override val pbWaitAdded = "You are on the waiting list"
    override val pbWaitList = "On the waiting list"
    override val pbWaitFreed = "It's free now!"
    override val pbWaitAnyCourt = "Any court"
    override val pbWaitRemove = "Remove"
    override val pbBookNow = "Book"
    override val pbErrFreeNow = "It has just become free: book it now!"
    override val pbErrManyWaits = "You are already waiting for 3 slots: remove one first."
    override val pbAlertFreed = "A court is free: book it!"
    override val stTitle = "Court statistics"
    override val stLast4w = "4 weeks"
    override val stOccupancy = "Occupancy"
    override val stRevenue = "Revenue"
    override val stBookings = "Bookings"
    override val stOnline: (Int) -> String = { "Of which online: $it" }
    override val stTournaments: (String) -> String = { "Tournament matches: $it h" }
    override val stByCourt = "Court by court"
    override val stHoursOf: (String, String) -> String = { a, b -> "$a h of $b" }
    override val stBlocked: (String) -> String = { "not bookable $it h" }
    override val stCount: (Int) -> String = { if (it == 1) "1 booking" else "$it bookings" }
    override val stHeat = "When people play"
    override val stHeatHint = "Occupancy by day and hour, all courts together: brighter = fuller."
    override val stTop = "Who books most"
    override val stNone = "No bookings in this period."
    override val stRevenueHint = "Revenue = price of play and lesson bookings, paid or not."
    override val pbSeekTitle = "Looking for a partner"
    override val pbSeekNew = "Post a request"
    override val pbSeekDay = "Day"
    override val pbSeekFrom = "From"
    override val pbSeekTo = "To"
    override val pbSeekSingles = "Singles"
    override val pbSeekDoubles = "Doubles"
    override val pbSeekLevel = "Level (e.g. NC, 4.3)"
    override val pbSeekNote = "Note (optional)"
    override val pbSeekPublish = "Post"
    override val pbSeekPublished = "Request posted"
    override val pbSeekJoin = "I'm in"
    override val pbSeekJoined = "You're in! When you are complete the court is booked by itself."
    override val pbSeekLeave = "I'm out"
    override val pbSeekRemove = "Remove the request"
    override val pbSeekYours = "Your request"
    override val pbSeekNoCourt = "Complete, but no free court: book one yourselves."
    override val pbSeekNone = "No requests: post one, the other club players will see it."
    override val pbSeekHint = "Other players see it and tap I'm in; when you are complete the server books the first free court in the chosen time."
    override val pbSeekWho: (String) -> String = { "In: $it" }
    override val pbSeekNeed: (Int) -> String = { "$it missing" }
    override val pbSeekBooked: (String) -> String = { "Court booked: $it" }
    override val pbErrFull = "This request is already complete."
    override val pbErrManySeeks = "You already have 3 open requests: remove one first."
    override val pbSeekAlertJoined = "Someone answered your post"
    override val pbSeekAlertFound = "Match found: court booked!"
    override val pbSeekAlertNoCourt = "Players found, but no free court"
    override val ldTitle = "Challenge ladder"
    override val ldHint = "The winner takes the other's place"
    override val ldNew = "New ladder"
    override val ldName = "Name (e.g. Men's singles)"
    override val ldNone = "No ladders: create one and add the players."
    override val ldPlayers: (Int) -> String = { if (it == 1) "1 player" else "$it players" }
    override val ldOpenCount: (Int) -> String = { if (it == 1) "1 open challenge" else "$it open challenges" }
    override val ldRanking = "Ranking"
    override val ldEmpty = "Add the players: the first one added is number 1, then arrange them by hand."
    override val ldAdd = "Add players"
    override val ldArrange = "Arrange the ranking"
    override val ldDone = "Done"
    override val ldRemove = "Remove from the ladder"
    override val ldChallengeNew = "New challenge"
    override val ldWho = "Who challenges?"
    override val ldWhom: (Int) -> String = { "Who is challenged? (up to $it places above)" }
    override val ldNobody = "Nobody to challenge right now: they are busy with another challenge or too far up."
    override val ldOpen = "Challenges to play"
    override val ldHistory = "Challenges played"
    override val ldVs: (String, String) -> String = { a, b -> "$a challenges $b" }
    override val ldBy: (String) -> String = { "to be played by $it" }
    override val ldLate = "Overdue: play it or cancel it"
    override val ldResult = "Result"
    override val ldScore = "Score (challenger's side)"
    override val ldWinner = "Who won"
    override val ldNotify = "Notify"
    override val ldCancel = "Cancel the challenge"
    override val ldBeats: (String, String) -> String = { a, b -> "$a beats $b" }
    override val ldHolds: (String, String) -> String = { a, b -> "$a holds off $b" }
    override val ldMoved: (Int, Int) -> String = { a, b -> "from $a to $b" }
    override val ldPositions: (Int, Int) -> String = { a, b -> "$a vs $b" }
    override val ldSettings = "Rules"
    override val ldReach = "How many places up one can challenge"
    override val ldDays = "Days to play the challenge"
    override val ldDelete = "Delete the ladder"
    override val ldDeleteAsk = "Delete the ladder? Matches played stay in the history."
    override val ldNoticeTitle = "Ladder challenge"
    override val cfTitle = "Club features"
    override val cfHint = "Choose what your club uses: features turned off do not appear in the menus. You can change them any time, the data stays."
    override val cfBase = "Basics"
    override val cfExtra = "Extras"
    override val cfAsk = "Your club doesn't use everything? Choose the features you need: the app will show only those."
    override val cfChoose = "Choose the features"
    override val cfServerPaired = "The server is connected: to turn it off, first Disconnect in Club server."
    override val cfStatsHint = "Court occupancy, revenue, when people play and who books most"
    override val pbTabBook = "Book"
    override val pbTabMine: (Int) -> String = { "Mine ($it)" }
    override val pbTabSeek = "Partners"
    override val tdTitle = "Today"
    override val tdCourts: (Int) -> String = { "On court today: $it" }
    override val tdCourtsNone = "No bookings today"
    override val tdOnline: (Int) -> String = { "of which online: $it" }
    override val tdToCollect: (String) -> String = { "To collect: $it" }
    override val tdPeople: (Int) -> String = { if (it == 1) "from 1 person" else "from $it people" }
    override val tdMembers: (Int) -> String = { "Members to sort out: $it" }
    override val tdBlocking: (Int) -> String = { "$it cannot play (certificate or card)" }
    override val tdMatches: (Int) -> String = { "Tournament matches today: $it" }
    override val tdLessons: (Int) -> String = { "Lessons today: $it" }
    override val tdFixtures: (Int) -> String = { "Team fixtures this week: $it" }
    override val tdChallenges: (Int) -> String = { "Challenges to play: $it" }
    override val tdLate: (Int) -> String = { "$it overdue" }
    override val tdNothing = "Nothing planned today."
    override val pfTitle = "What you use"
    override val pfEntryHint = "Keep only what you need: the rest does not appear"
    override val pfHint = "What you turn off does not appear in menus and screens. You can change it any time, the data stays."
    override val pfAsk = "Do you use only part of the app? Choose what you use: the rest disappears from the menus."
    override val pfChoose = "Choose what you use"
    override val pfBands = "Wristbands and remotes"
    override val pfBandsHint = "Players score from the wrist or a remote; off, you score as umpire only"
    override val pfHeart = "Heart rate straps"
    override val pfHeartHint = "Heart rate in the match and training with the strap"
    override val pfTraining = "Stroke training and students"
    override val pfTrainingHint = "Serve, forehand, backhand and volley with the wristband; students for coaches"
    override val pfVideo = "Video and camera"
    override val pfVideoHint = "The phone filming the match, highlights and replay"
    override val pfProgress = "Progress and rating"
    override val pfProgressHint = "Your trend match after match; the history stays anyway"
    override val pfRackets = "Rackets"
    override val pfRacketsHint = "Your rackets, strings and the virtual racket"
    override val pfPadelHint = "The tennis or padel choice in a new match"
    override val moreGroupHelp = "Help"
    override val deskFirstTitle = "The first time, the browser will say “Your connection is not private”"
    override val deskFirstWhy = "That's normal and not a danger: the page is served by this phone, with a certificate it made itself rather than one from a company the browser knows. The connection stays encrypted."
    override val deskFirstSteps = "• Chrome or Edge: Advanced › Proceed to … (unsafe)\n• Firefox: Advanced… › Accept the Risk and Continue\n• Safari: Show Details › visit this website"
    override val obTitle = "Office backup"
    override val obHint = "All the club's data in one file"
    override val obAuto = "Automatic backup every day"
    override val obAutoHint = "Only if something changed. The phone keeps the last 14 copies, and so does the club server if there is one."
    override val obNever = "No backup yet"
    override val obShare = "Back up and send it (Drive, email…)"
    override val obRestoreFile = "Restore from a file"
    override val obRestoreAsk = "What the office has now is replaced by this backup. The phone first makes a copy of now."
    override val obRestored = "Office restored"
    override val obNotBackup = "This file isn't a TSM office backup."
    override val obCopies = "Latest copies on the phone"
    override val obRestore = "Restore"
    override val obRestoreTitle = "Restore this backup?"
    override val obLast: (String) -> String = { "Last backup: $it" }
    override val obServerLast: (String) -> String = { x -> "On the server: " }
    override val obDue = "Office backup due"
    override val obServerFail = "Backup to the server failed"
    override val playLikeLastHint = "Same players, court and rules: straight to the coin toss"
    override val likeLastTitle = "Like last time"
    override val likeLastChange = "Change mode or rules"
    override val playLikeLast: (String) -> String = { "Like last time: $it" }
    override val autoBackup = "Automatic backup every day"
    override val autoBackupHint = "Without videos, only if something changed. The last 5 copies are in Documents › Tennis Score Manager › Backup and stay even if you uninstall the app: from there send them to Drive or copy them to the PC."
    override val autoBackupNone = "No automatic copy yet"
    override val autoBackupNow = "Make a copy now"
    override val autoBackupShare = "Send"
    override val autoBackupCopies = "Automatic copies"
    override val autoBackupLast: (String) -> String = { "Last copy: $it" }
    override val goalsTitle = "Goals"
    override val goalsHint = "A target and a bar that fills up: averages are over your latest matches."
    override val goalsNone = "No goals: pick one."
    override val goalNew = "New goal"
    override val goalWhat = "What"
    override val goalTarget = "Target"
    override val goalWindowLabel = "Over the last"
    override val goalNeedMe = "For goals and your year the app needs to know who you are: More › You."
    override val goalMatchesMonth = "Matches in 30 days"
    override val goalWorkoutsWeek = "Workouts in 7 days"
    override val goalDelete = "Remove"
    override val yrTitle = "My year"
    override val yrHint = "Your year in one picture"
    override val yrMatches = "matches"
    override val yrWon = "won"
    override val yrHours = "hours on court"
    override val yrRival = "The rival"
    override val yrNone = "No matches this year."
    override val yrShare = "Share"
    override val goalAtLeast: (String) -> String = { "at least $it" }
    override val goalAtMost: (String) -> String = { "at most $it" }
    override val goalReached: (String) -> String = { "Reached on $it" }
    override val goalReachedBanner: (String) -> String = { "Goal reached: $it" }
    override val goalNow: (String) -> String = { "now $it" }
    override val yrBestMonth: (String) -> String = { "Month with most matches: $it" }
    override val goalWindow: (Int) -> String = { if (it == 1) "in the last match" else "over the last $it matches" }
    override val goalMore: (Int) -> String = { if (it == 1) "1 more match to tell" else "$it more matches to tell" }
    override val yrOf: (Int) -> String = { "My $it" }
    override val yrStreak: (Int) -> String = { if (it == 1) "Longest streak: 1 win" else "Longest streak: $it wins in a row" }
    override val yrAces: (Int) -> String = { "Aces: $it" }
    override val yrWorkouts: (Int) -> String = { if (it == 1) "1 workout" else "$it workouts" }
    override val calTitle = "Calendar"
    override val calHint = "Days with matches and workouts: tap a day to see what you did."
    override val calNoneDay = "Nothing on this day."
    override val pbInviteSend = "Invite"
    override val pbBookedInvite = "Booked! Below you can invite whoever plays with you."
    override val calStreak: (Int) -> String = { if (it == 1) "You played or trained this week" else "$it weeks in a row of playing or training" }
    override val pbInviteText: (String, String) -> String = { a, b -> "I booked a court at $a: $b. Are you in?" }
    override val strokeFolderName = "Stroke practice"
    override val documentsFolder = "Documents"
    override val strokeAllSessions: (Int) -> String = { n -> "All sessions ($n)" }
    override val strokeSessionsTitle: (String) -> String = { "Sessions · $it" }
    override val strokeSessionsWhere: (String) -> String = { "Videos and analysis in $it" }
    override val strokeSpace: (String, Int) -> String = { mb, n -> "$n sessions · videos: $mb" }
    override val strokeSelectAll = "Select all"
    override val strokeSelectHint = "Press and hold a session to select it, then delete the sessions or only their videos."
    override val strokeDeleteN: (Int) -> String = { n -> "Delete ($n)" }
    override val strokeVideosN: (Int) -> String = { n -> "Videos only ($n)" }
    override val strokeDeleteAsk: (Int) -> String = { n -> "Delete $n sessions with their videos? This cannot be undone." }
    override val strokeVideosAsk: (Int) -> String = { n -> "Delete the videos of $n sessions? Counts, analysis measurements and key-moment pictures stay." }
    override val strokeNoVideos = "videos deleted"
    override val strokeAnalysed = "analysed"
    override val strokeTrend = "Shots in, session after session"
    override val strokeNone = "No sessions of this stroke yet."
    override val progressStrokes = "Stroke practice"
    override val progressStrokesHint = "Percentage of shots in, session after session."
    override val strokeTrainingHint = "Phone on the tripod, wristband on the wrist: choose the stroke, then big button in, small button out (hold the big one to undo the last). Every shot becomes a clip to watch again."
    override val dirCross = "Cross-court"
    override val dirMiddle = "Middle"
    override val dirLine = "Down the line"
    override val dirNone = "None"
    override val wingFh = "Forehand"
    override val wingBh = "Backhand"
    override val byDirection = "By direction"
    override val byWing = "Forehand and backhand"
    override val strokeWaiting = "Hit: the wristband recognises the shot"
    override val strokeDetected = "Shot recognised: in or out?"
    override val placeHitter = "hitter"
    override val placeGroundText = "• Beside the hitter, at right angles to the direction of the shots, 4-5 m away: outside the alley, level with where the ball is hit (usually a step behind the baseline).\n• Lens about 1 m above the ground, phone in landscape and level.\n• The whole swing must be in the frame: from preparation to finish the wrist moves about 2 m back and forth; if it goes out, move the phone back or use the wide lens.\n• Keep it on the same side for the whole session, so the shots can be compared.\n• Never in the ball's path: off the court, protected by the fence or a ball cart."
    override val placeVolleyText = "• Beside the net player, 3-4 m away, outside the alley, level with the player (about 2 m from the net).\n• Lens about 1 m above the ground, phone in landscape and level.\n• The whole player in the frame, with room for the step forward towards the net.\n• Never in the ball's path."
    override val posePrep = "Preparation"
    override val poseFinish = "Finish"
    override val poseInFrontMetric = "Contact in front of the body"
    override val poseBackswingMetric = "Preparation size"
    override val poseFinishMetric = "Finish height"
    override val poseTimingGround = "From preparation to contact"
    override val poseHintGround = "The app finds the body position in the clips, all on the phone, and measures three moments: preparation (wrist furthest back), contact and finish. They are estimates from a side view: most useful to compare your shots in with your shots out."
    override val poseAnalyzeShots = "Analyse the shots"
    override val poseAnalyzingShot: (Int, Int) -> String = { a, b -> "Analysing shot $a of $b…" }
    override val tabPlay = "Play"
    override val tabTrain = "Train"
    override val tabProgress = "Progress"
    override val tabMore = "More"
    override val playNewMatchHint = "Who plays, rules and scoring"
    override val playResume: (String) -> String = { "Resume: $it" }
    override val playTournamentHint = "Americano or Mexicano"
    override val playAsBoardHint = "The screen becomes the scoreboard"
    override val playAsCamera = "Film the match with an umpire"
    override val playAsCameraHint = "The score comes from the umpire"
    override val trainCardio = "Workout with the strap"
    override val trainCardioHint = "Heart rate, laps, HRV and recovery"
    override val videoRecord = "Film without an umpire"
    override val videoRecordHint = "Record a practice or match video"
    override val videoLibrary = "Your videos"
    override val videoLibraryHint = "Chapters, highlights and replays"
    override val progressHistoryHint = "Finished matches, summaries and PDF"
    override val progressTrendHint = "TSM rating, ranking and comparison over time"
    override val progressRacketsHint = "Statistics and feel per racket"
    override val moreDevices = "Devices"
    override val moreDevicesHint = "Wristbands, straps, remotes, TV"
    override val moreVoice = "Umpire's voice"
    override val moreVoiceHint = "Calls, engine and your recordings"
    override val statusBands: (Int) -> String = { "Wristbands $it/2" }
    override val statusStraps: (Int) -> String = { "Straps $it" }
    override val statusCamera = "Camera connected"
    override val statusTv = "TV scoreboard"
    override val statusNone = "No device connected"
    override val playTournament = "Friends tournament"
    override val step1Hint = "Step 1 of 3 · Who plays. All optional: you can go on even without names."
    override val step2Hint = "Step 2 of 3 · How you keep score and the match rules."
    override val moreDetails = "More details"
    override val moreDetailsHint = "Club, court and tournament, if you like"
    override val onbWelcome = "Welcome to Tennis Score Manager"
    override val onbLang = "Choose the language"
    override val onbUseTitle = "How will you use TSM?"
    override val onbUseReferee = "I keep score of a match"
    override val onbUseRefereeHint = "On the phone, as umpire or while playing"
    override val onbUseBands = "I play with the wristbands"
    override val onbUseBandsHint = "Each player scores points from the wrist"
    override val onbUseTrain = "I train"
    override val onbUseTrainHint = "Heart-rate strap, serve, forehand, backhand, volley"
    override val onbUseVideo = "I film matches"
    override val onbUseVideoHint = "Videos, highlights and replay"
    override val onbNameTitle = "What's your name?"
    override val onbNameHint = "It's used for your progress and TSM rating. You can leave it empty and add it later in More › You."
    override val onbSkip = "Skip"
    override val onbStart = "Start"
    override val moreProfile = "You"
    override val moreProfileHint = "Your name, for progress and rating"
    override val moreTour = "App introduction"
    override val moreTourHint = "The first questions, again"
    override val matchNotesHint = "Write your notes on the match here: they go into the PDF, the shared text and the saved files."
    override val formatPdf = "Full PDF (result, statistics, log, photos)"
    override val shareChoose = "What do you share?"
    override val shareChooseHint = "The image with text is right for WhatsApp and social media; the PDF also has statistics, the log and the match photos."
    override val shareImage = "Image"
    override val sharePdf = "Full PDF"
    override val tournamentTitle = "Tournament"
    override val tournamentSubtitle = "Americano and Mexicano: partners change every round"
    override val tournamentNew = "New tournament"
    override val tournamentAmericano = "Americano"
    override val tournamentMexicano = "Mexicano"
    override val tournamentPlayersCount: (Int) -> String = { n -> "$n players" }
    override val tournamentRound: (Int) -> String = { n -> "Round $n" }
    override val tournamentFinished = "Finished"
    override val tournamentKindTitle = "Tournament type"
    override val tournamentName = "Tournament name (optional)"
    override val tournamentAmericanoHint = "Partners change every round: everyone plays with and against as many people as possible."
    override val tournamentMexicanoHint = "First round as in the Americano, then by standings: on the same court 1st and 4th against 2nd and 3rd."
    override val tournamentPlayers = "Players"
    override val tournamentPlayersHint = "From 4 to 16, each with their own name: the standings are individual. Players with a photo in the history get it here too."
    override val tournamentAddPlayer = "Add player"
    override val tournamentNeedPlayers = "At least 4 players are needed, all with different names."
    override val tournamentCourts = "Courts"
    override val tournamentCourtsHint: (Int, Int) -> String = { a, b -> "Matches per round: $a · sitting out each round: $b" }
    override val tournamentScoring = "Scoring"
    override val tournamentScoringPoints = "By points"
    override val tournamentScoringTime = "By time"
    override val tournamentMinutesN: (Int) -> String = { n -> "$n minutes" }
    override val tournamentPointsN: (Int) -> String = { n -> "$n points" }
    override val tournamentTimeHint = "Play for the chosen minutes, then write the result (or count it point by point with the timer)."
    override val tournamentPointsHint = "Every rally is a point and each player serves 4 times in turn; the match ends when the two pairs' points add up to the total (e.g. 13-11 at 24)."
    override val tournamentSuggested: (Int) -> String = { n -> "Suggested rounds: $n (everyone partners everyone once)." }
    override val tournamentCreate = "Start the tournament"
    override val tournamentShare = "Share standings"
    override val tournamentNextRound = "Next round"
    override val tournamentRounds = "Rounds"
    override val tournamentStandings = "Standings"
    override val tournamentResting = "Sitting out"
    override val tournamentFinish = "Finish tournament"
    override val tournamentMissingResults = "Some results of this round are missing: write them before moving on."
    override val tournamentFinishText = "The standings stay as they are and the tournament moves to the finished ones."
    override val tournamentDeleteTitle = "Delete the tournament?"
    override val tournamentDeleteText = "The tournament and its standings disappear from this phone."
    override val tournamentCourt: (Int) -> String = { n -> "Court $n" }
    override val tournamentScoreHint: (Int) -> String = { n -> "The two scores must add up to $n." }
    override val tournamentCount = "Count point by point"
    override val tournamentStartTimer = "Start the timer"
    override val tournamentTimeUp = "Time is up: finish the rally and save the result."
    override val tournamentMatchOver = "Match over: save the result."
    override val tournamentSave = "Save result"
    override val tournamentPointsShort = "Pts"
    override val tournamentPlayedShort = "P"
    override val tournamentWonShort = "W"
    override val tournamentStandingsHint = "Points = points scored by your pair in all matches; ties are broken by wins (W) and point difference. P = matches played."
    override val tournamentRoundsPlayed: (Int) -> String = { n -> "Rounds played: $n" }
    override val share = "Share"
    override val saveDialogTitle = "Save files"
    override val fileName = "Name"
    override val folder = "Folder"
    override val chooseFolder = "Choose folder"
    override val defaultFolder = "App folder (default)"
    override val formatReport = "Report (.txt)"
    override val formatData = "Match data (.json)"
    override val formatImage = "Image (.png)"
    override val save = "Save"
    override val savedTo: (String) -> String = { "Saved to $it" }
    override val saveError = "Saving failed"
    override val shareSubject = "Tennis match result"
    override val shareSubjectPadel = "Padel match result"
    override val playerDefault: (Int) -> String = { "Player $it" }
    override val teamJoiner = " and "
    override val generatedWith = "Made with Tennis Score Manager"

    override val tvSet = "SETS"
    override val tvServe = "SERVE"
    override val tvChangeover = "CHANGEOVER"
    override val tvSetBreak = "SET BREAK"
    override val tvTiebreakBreak = "BREAK"
    override val tvWaiting = "WAITING FOR THE MATCH"
    override val tvReady = "READY TO PLAY"
    override val tvSuspended = "MATCH SUSPENDED"
    override val tvWinner = "WINNER"
    override val tvLost = "CONNECTION LOST - RECONNECTING..."
    override val tvFullscreen = "FULL SCREEN"
    override val tvPageTitle = "TSM Scoreboard"

    override val tvSection = "TV scoreboard"
    override val tvEnable = "Scoreboard on a TV or monitor"
    override val tvEnableHint = "Another phone (or a computer, or a Chromecast) shows the live score on a monitor. The phones must be on the same network: one phone's hotspot."
    override val tvAddress = "Scoreboard address"
    override val tvNoNetwork = "No network: turn on the hotspot on one phone and connect the other."
    override val tvScreens: (Int) -> String = { if (it == 0) "No scoreboard connected" else if (it == 1) "1 scoreboard connected" else "$it scoreboards connected" }
    override val tvQrHint = "On the other phone: open Tennis Score Manager and tap «Use as scoreboard» (it connects by itself), or scan the code with the camera and open it in the browser."
    override val tvLook = "Scoreboard look"
    override val liveText: (String) -> String = { x -> "Follow the match live: $x" }
    override val liveWaiting = "The link appears as soon as the server answers."
    override val liveShareLink = "Share the link"
    override val liveHint = "Anyone with the link follows the score on a phone or PC; from home if the club server is reachable from the internet."
    override val liveTitle = "Live match online"
    override val tvStyleTv = "Television"
    override val tvStyleSegments = "Segments"
    override val tvTitle = "Bottom line"
    override val tvTitleHint: (String) -> String = { if (it.isEmpty()) "Empty: no text" else "Empty: «$it» (club and court from New match)" }
    override val tvColorOf: (String) -> String = { "Colour of $it" }
    override val tvShowClock = "Match time"
    override val tvShowTimers = "Serve clock and breaks"
    override val tvShowSets = "Finished sets"
    override val tvShowMessages = "Messages (break point, set point...)"
    override val tvShowServe = "Ball next to the server"
    override val tvGhost = "Unlit segments visible"
    override val tvPreview = "Preview on this phone"
    override val tvChromecastHint = "With a Chromecast: on the scoreboard phone use the «Cast» tile in Quick Settings («Screen Cast» up to Android 14, «Smart View» on Samsung). The Chromecast needs a network with internet: turn on mobile data on the hotspot phone."

    override val displayMode = "Use as scoreboard"
    override val displaySearching = "Looking for the umpire's phone…"
    override val displaySteps = "1. Turn on the hotspot on one phone and connect the other.\n2. On the umpire's phone: page 2 → «TV scoreboard» on.\n3. Connect this phone to the monitor (USB-C/HDMI cable) or cast the screen to a Chromecast."
    override val displayStepsTv = "On the phone open TSM Arena (Train › TSM Arena) or turn on the «TV scoreboard» (page 2).\nPhone and TV on the same Wi-Fi network: this TV finds the phone by itself and switches between scoreboard and Arena on its own."
    override val displayManual = "Address (e.g. 192.168.43.1:8080)"
    override val displayConnect = "Connect"
    override val displayNotFound = "Not found. Check that both phones are on the same network and the scoreboard is on in the umpire's app."
    override val displayOnMonitor = "The scoreboard is on the external monitor"
    override val displayShowHere = "Show here too"
    override val displayBackAgain = "Press back again to exit"
    override val displayRetry = "Search again"

    // Racchetta virtuale
    override val racketTitle = "Rackets"
    override val racketHint = "Compare stats and feel across different rackets, strings or tensions."
    override val racketMine = "My rackets"
    override val racketCompare = "Comparison"
    override val racketAdd = "Add racket"
    override val racketNew = "New racket"
    override val racketEdit = "Edit"
    override val racketNone = "None"
    override val racketEmpty = "No rackets yet. Add your rackets with strings and tension, then pick the one you use before each match or workout."
    override val racketField = "Racket"
    override val racketCatalog = "From catalogue"
    override val racketCatalogHint = "Manufacturer specs, approximate: correct them if you measured your racket."
    override val racketName = "Nickname (A, B…)"
    override val racketBrand = "Brand"
    override val racketModel = "Model"
    override val racketWeight = "Weight (g)"
    override val racketBalance = "Balance (mm)"
    override val racketHead = "Head size (cm²)"
    override val racketPattern = "String pattern"
    override val racketOwner = "Owner (name as in New match)"
    override val racketCheckHours = "Check strings after (hours)"
    override val racketRetired = "Retired"
    override val racketRetiredHint = "No longer offered before playing, but kept in comparisons."
    override val racketDeleteTitle = "Delete the racket?"
    override val racketDeleteText = "Matches and workouts already played keep a copy of it and stay in the comparison."
    override val stringTitle = "Stringing"
    override val stringNew = "New stringing"
    override val stringHistory = "Stringing history"
    override val stringNone = "No stringing recorded."
    override val stringType = "String type"
    override val stringTypeName: (Int) -> String = { listOf("Polyester", "Multifilament", "Synthetic gut", "Natural gut", "Hybrid").getOrElse(it) { "" } }
    override val stringCatalog = "Common strings"
    override val stringCross = "Cross string"
    override val stringGauge = "Gauge (mm)"
    override val stringMains = "Mains (kg)"
    override val stringCrosses = "Crosses (kg)"
    override val stringDate = "Stringing date"
    override val stringNotes = "Notes"
    override val stringHours: (String, Int) -> String = { h, max -> "$h h played since the last stringing · check at $max h" }
    override val stringCheck = "Check hours reached: have a look at the strings."
    override val stringCheckNote = "Hours come from the matches and workouts linked to the racket. From time alone the app cannot tell how much tension is left."
    override val stringDeleteTitle = "Delete the stringing?"
    override val racketHours = "Hours played"
    override val racketSessions: (Int) -> String = { n -> if (n == 1) "1 session" else "$n sessions" }
    override val compareByRacket = "By racket"
    override val compareByString = "By stringing"
    override val compareA = "Setup A"
    override val compareB = "Setup B"
    override val compareTooFew = "To compare you need matches or workouts with at least two different setups. Pick the racket in New match or in the workout, or link it from the summary."
    override val compareNote = "The numbers show how each setup went, not which one is best: opponent, surface, conditions and form matter too."
    override val compareSessions = "Sessions"
    override val comparePerMatch: (String) -> String = { "$it per match" }
    override val compareStrokes = "Wristband strokes"
    override val compareRated: (Int) -> String = { n -> if (n == 1) "feel from 1 session" else "feel from $n sessions" }
    override val feelTitle = "Feel"
    override val feelHint = "How did it feel? From 1 (low) to 5 (high); tap again to clear."
    override val feelControl = "Control"
    override val feelComfort = "Comfort"
    override val feelPower = "Power"
    override val feelFatigue = "Fatigue"
    override val racketUsed = "Racket used"

    override val aboutLicense: (String) -> String = { "Tennis Score Manager $it · free software under the GNU GPL version 3 or later, with absolutely no warranty." }
    override val aboutSource = "Source code"

    override val unreadableTitle = "Some data could not be read"
    override val unreadableHint: (String) -> String = { "$it: I set a copy aside and will not touch it. If something is missing, tap here and restore the latest backup." }
    override val autoBackupOnTitle = "Backup is now automatic"
    override val autoBackupOnHint = "Every day, if something changed, a copy of all data (without videos) goes to Documents › Tennis Score Manager › Backup. Tap to see it or turn it off."

    override val leaveTitle = "Leave the match?"
    override val leaveToMenu = "Back to the menu"
    override val closeApp = "Close the app"
    override val keepPlaying = "Keep playing"
    override val done = "Done"
    override val matchPlace = "Match location"
    override val matchPlaceHint = "From the phone's location, in the summary and the PDF. It stays on the phone."

    override val step3Hint = "Step 3 of 3 · Who serves first and which side each player starts on."
    override val otherRules = "Other rules"
    override val playerDetails = "Ranking, man/woman, racket"

    override val tabPlanning = "Planner"
    override val playThisPhone = "This phone"
    override val rolesFeatures = "Role and features"
    override val rolesFeaturesHint = "Change role and choose what to keep"
    override val moreGroupClub = "The club"
    override val pbMineEntryHint = "Bookings, waiting lists, reminders"
    override val pbSeekEntryHint = "Find someone to play with"

    override val settingsTitle = "Settings"
    override val settingsHint = "Language, voice, devices, backup"
    override val aboutTitle = "About"
    override val aboutVersion: (String, Int) -> String = { v, n -> "Version $v (build $n)" }
    override val aboutSite = "Website and guide"
    override val coachTrainTitle = "Coach a student"

    override val coDiary = "Lesson diary"
    override val coDiaryHint = "What you did and what is left to do: one line per lesson, with the date."
    override val coDiaryAdd = "Add to the diary"
    override val coDiaryNone = "Nothing in the diary yet."
    override val coGoals = "Goals"
    override val coGoalNew = "New goal"
    override val coGoalsNone = "No goals: set one on a stroke."
    override val coGoalLine: (String, Int) -> String = { k, p -> "$k: $p% in" }
    override val coGoalNow: (Int, Int) -> String = { p, n -> "now $p% over the last $n sessions" }
    override val coGoalNoData = "No sessions of this stroke yet"
    override val coGoalReached: (String) -> String = { "Reached on $it" }
    override val coGoalTarget = "Shots in (%)"
    override val coGoalWindow = "On the average of the last sessions"
    override val coAgenda = "Lesson schedule"
    override val widgetNone = "Nothing scheduled"
    override val widgetBooking: (String) -> String = { x -> "Next booking: $x" }
    override val widgetLesson: (String) -> String = { x -> "Next lesson: $x" }
    override val a11yClear = "Clear text"
    override val a11yMenu = "More actions"
    override val a11yNext = "Next"
    override val a11yPrev = "Previous"
    override val a11yRemove = "Remove"
    override val a11yMore = "More"
    override val a11yLess = "Less"
    override val undoAction = "Undo"
    override val undoWorkoutDeleted = "Workout deleted"
    override val undoStringDeleted = "Stringing deleted"
    override val undoRacketDeleted = "Racket deleted"
    override val undoMatchesDeleted: (String) -> String = { x -> "Matches deleted: $x" }
    override val undoMatchDeleted = "Match deleted"
    override val usesReset = "Reset"
    override val usesTimes: (Int) -> String = { n -> if (n == 1) "once" else "$n times" }
    override val usesNone = "Nothing yet: counting starts with this version."
    override val usesHint = "Counted only on this phone and sent to nobody: they help you see what to keep and what to switch off in Role and features."
    override val usesTitle = "The features you use most"
    override val heroInOf: (String) -> String = { x -> "$x in" }
    override val heroWinner: (String, String) -> String = { a, b -> "$a beat $b" }
    override val heroLastTraining: (String) -> String = { x -> "Last practice · $x" }
    override val heroLastMatch: (String) -> String = { x -> "Last match · $x" }
    override val coTrainTab = "Training"
    override val icsNone = "Nothing to add: no upcoming appointments"
    override val icsBooking: (String) -> String = { x -> "Tennis · $x" }
    override val icsLesson: (String) -> String = { x -> "Lesson: $x" }
    override val icsBookingsName = "TSM bookings"
    override val icsLessonsName = "TSM lessons"
    override val icsAddHint = "Upcoming lessons in a file for your phone's calendar (Google, Samsung, Outlook): importing it again updates them, with no duplicates."
    override val icsAdd = "Add to calendar"
    override val coAgendaHint = "Lessons, reminders and lessons left"
    override val coNextLesson: (String) -> String = { "Next: $it" }
    override val coLessons = "Lessons"
    override val coLessonNew = "New lesson"
    override val coNoLessons = "No lessons scheduled."
    override val coUpcoming = "Scheduled"
    override val coToMark = "Past, to be marked"
    override val coDone = "Done"
    override val coCancelLesson = "Cancel the lesson"
    override val coCancelled = "Cancelled"
    override val coWhen = "When"
    override val coMinutes: (Int) -> String = { "$it min" }
    override val coPlace = "Where (court, club)"
    override val coNote = "Note"
    override val coWho = "Who"
    override val coRemindTomorrow: (Int) -> String = { "Remind tomorrow's lessons ($it)" }
    override val coRemind: (String) -> String = { "A reminder of your lesson: $it." }
    override val coNotify = "Notify"
    override val coPacks = "Lesson packs"
    override val coPackNew = "New pack"
    override val coPackLine: (Int, String) -> String = { n, p -> "$n lessons · $p" }
    override val coBalance: (Int, Int, Int) -> String = { a, b, c -> "Bought $a, done $b, left $c" }
    override val coDue: (String) -> String = { "To pay: $it" }
    override val coPaid = "Paid"
    override val coMarkPaid = "Mark as paid"
    override val coPackLessons = "Number of lessons"
    override val coPackPrice = "Pack price"
    override val coPackPaidNow = "Already paid"
    override val coPaidAsk: (String) -> String = { "Mark the pack ($it) as paid? It takes the next receipt number." }
    override val coUnpaid = "Mark as unpaid"
    override val coUnpaidAsk: (String) -> String = { "Remove the payment and receipt $it? If you already sent it, that receipt is no longer valid." }
    override val coPackDelete = "Delete the pack"
    override val coPackDeleteAsk: (String) -> String = { "Delete the pack ($it)? Lessons already given stay." }
    override val coPackHold = "Press and hold a pack to remove the payment or delete it."
    override val coWrite = "Write"
    override val coWriteTitle = "Message to students"
    override val coGuardian = "Parent or guardian"
    override val coGuardianPhone = "Parent's phone"
    override val coConsent = "Consent to filming and data"
    override val coConsentHint = "Mark it when the student (or the parent, for a minor) agreed to be filmed and to have their data kept here."
    override val coConsentGiven: (String) -> String = { "Consent given on $it" }
    override val coConsentMissing = "Consent to filming and data not marked"
    override val coMatchWith = "Match with…"
    override val coSearch = "Search a student"
    override val coSortName = "By name"
    override val coSortLast = "By last time"
    override val coAway = "Not seen lately"
    override val coAwayHint = "Not seen for more than 2 weeks"
    override val coGroups = "Groups"
    override val coGroupNew = "New group"
    override val coGroupName = "Group name"
    override val coGroupCount: (Int) -> String = { if (it == 1) "1 student" else "$it students" }
    override val coAll = "All"
    override val coNever = "never seen"
    override val roleNow: (String) -> String = { "Role: $it" }
    override val coBookCourt = "Book the court"
    override val ctScoreFromYou = "To keep the score on court: Settings › Role › You, then Play › Club matches. The result comes back here by itself."
    override val cmTitle = "Club matches"
    override val cmHint: (Int) -> String = { if (it == 1) "1 tournament, team or challenge match to play" else "$it tournament, team and challenge matches to play" }
    override val cmPick = "Tap a match: New match opens with players, event and round already filled in, and at the end the result goes back to the club."
    override val clubPhone = "Club office phone"
    override val clubPhoneHint = "It goes in the match cards: whoever keeps the score sends the result back here."
    override val ctRules = "Match rules"
    override val ctRulesFree = "Chosen on court"
    override val ctRulesHint = "They go in the match card sent with the call-up: on court they are already set."
    override val ctConvoke = "Call up"
    override val ntCardHowTo = "Whoever keeps the score: open the attached file with Tennis Score Manager (Share › TSM), the match is ready."
    override val ntCardAttached: (String) -> String = { "Match card attached: $it" }
    override val mcTitle = "Club match card"
    override val mcPrepare = "Prepare the match"
    override val mcHint = "New match opens with players, rules, tournament and round already filled in; at the end the result is to be sent back to the club office."
    override val mcBusy = "A match is in progress: finish or suspend it, then open the file again."
    override val mcNotValid = "This file is not a Tennis Score Manager match card."
    override val onbRestore = "Had the app before? Restore your data"
    override val onbRestoreHint = "The automatic copies stay in Documents › Tennis Score Manager › Backup even if you uninstall the app: pick the latest one."
    override val dataWipeCopies = "The automatic copies too"
    override val dataWipeCopiesHint = "The copies in Documents › Tennis Score Manager › Backup stay even if you uninstall the app: turn on to remove them."
    override val mrTitle = "Result from the court"
    override val mrFilePrefix = "Result"
    override val mrSend = "Send the result to the club office"
    override val mrSendAgain = "Send the result again"
    override val mrReady = "It is the match that was called up: recording it updates the draw."
    override val mrSame = "This result is already recorded."
    override val mrBadCode = "The code is not the one of the card sent for this match: the result is not recorded."
    override val mrNotFound = "The match is no longer on this phone (deleted or cancelled)."
    override val mrApply = "Record"
    override val mrReplace = "Replace"
    override val mrApplied = "Result recorded"
    override val mcNoOffice = "The club office phone is missing (More › The club): without it, players will have to choose who to send the result to."
    override val asServe = "Serve"
    override val asForehand = "Forehand"
    override val asBackhand = "Backhand"
    override val asVolley = "Net play"
    override val asMovement = "Movement"
    override val asTactics = "Tactics"
    override val asMental = "Mental game"
    override val evTitle = "Technical assessment"
    override val evLast: (String) -> String = { "Assessment of $it" }
    override val evNew = "New assessment"
    override val evNone = "No assessment yet: give each aspect a mark from 1 to 5 and follow how it changes."
    override val evNote = "Note (what to work on)"
    override val evPresence = "Attendance"
    override val evAbsences: (Int) -> String = { "Absences: $it" }
    override val evTrendUp = "improving"
    override val evTrendDown = "slipping"
    override val ftTitle = "Fitness tests"
    override val ftNew = "New test"
    override val ftNone = "No tests yet: sprint, spider, jump and yo-yo, with the date."
    override val ftSprint = "20 m sprint (s)"
    override val ftSpider = "Spider drill (s)"
    override val ftJump = "Standing long jump (cm)"
    override val ftYoyo = "Yo-yo test (level)"
    override val rkTitle = "Ranking"
    override val rkNow: (String) -> String = { "Ranking: $it" }
    override val rkNone = "No ranking written"
    override val rkUpdate = "Update the ranking"
    override val rkHint = "E.g. 4.2: the previous rankings stay in the history."
    override val seTitle = "Ranking and tournaments"
    override val seAdd = "Add a tournament"
    override val seName = "Tournament"
    override val sePlace = "Where"
    override val seNone = "No tournaments planned."
    override val mmTitle = "Results from elsewhere"
    override val mmAdd = "Add a result"
    override val mmEvent = "Tournament or league"
    override val mmOpponent = "Opponent"
    override val mmOppRank = "Opponent's ranking"
    override val mmScore = "Score (from the student's side)"
    override val laPresent = "Present"
    override val laAbsent = "Absent"
    override val laExcused = "Excused"
    override val laRecovery = "Make-up lesson"
    override val laRecoveryHint = "It doesn't count against the pack: it makes up for an excused absence."
    override val laToRecover: (Int) -> String = { "To make up: $it" }
    override val ccTitle = "My courses"
    override val ccToMark: (Int) -> String = { "$it to mark" }
    override val ccToSend = "Attendance to send to the club office"
    override val ccSent: (String) -> String = { "Attendance sent on $it" }
    override val ccNothingYet = "Mark attendance lesson by lesson, then send it to the club office."
    override val ccSendAttendance = "Send attendance"
    override val ccLessonNote = "What you did (goes in the diary of those present)"
    override val ccNotYet = "The lesson hasn't taken place yet."
    override val ccIncomingTitle = "Course card"
    override val ccIncomingHint = "The course goes to Students › My courses and the participants become your students, with their parents' contacts. You mark attendance there and send it back to the office."
    override val ccAccept = "Add to my courses"
    override val ccUpdate = "Update the course"
    override val ccAttendanceTitle = "Attendance from the coach"
    override val ccAttReady = "The attendance is added to the course: for each lesson the coach's version counts."
    override val ccAttSame = "This attendance is already there."
    override val ccAttBadCode = "The code is not the one of the course card sent: the attendance is not recorded."
    override val ccAttNotFound = "The course is not on this phone."
    override val ccAttendanceApplied = "Attendance recorded"
    override val ccLessonsMarked: (Int) -> String = { if (it == 1) "1 lesson marked" else "$it lessons marked" }
    override val ccFrom: (String) -> String = { "from $it" }
    override val ccSendToCoach = "Send to the coach"
    override val ccCardText: (String, Int) -> String = { a, b -> "Course $a: $b participants" }
    override val ccCardHowTo = "Open the file with Tennis Score Manager (Share › TSM): the course goes among yours with the students; you send attendance back from there."
    override val ccFilePrefix = "Course"
    override val ccAttendancePrefix = "Attendance"
    override val ccAttendanceText: (String, Int) -> String = { a, b -> "Attendance for course $a: $b lessons marked" }
    override val ccPropose = "Propose to the club office"
    override val ccProposeHint = "To enrol them in a course: the club office receives their details and contacts."
    override val ccLevel = "Level"
    override val ccProposalPrefix = "Student"
    override val ccProposalText: (String) -> String = { "I'm proposing a new student: $it" }
    override val ccProposalTitle = "Student proposed by the coach"
    override val ccProposalCourse = "Enrol in the course"
    override val ccNoCourse = "No course for now"
    override val ccProposalAdd = "Add"
    override val ccProposalApplied: (String) -> String = { "$it added to the players" }
    override val ccMatchPrefix = "Match"
    override val ccMatchShare = "Match file (for the coach)"
    override val cmMonth = "Monthly summary"
    override val cmMonthHint = "Lessons, hours and takings this month"
    override val cmMonthTitle: (String) -> String = { "Summary $it" }
    override val cmPrivate: (Int, String, Int) -> String = { a, b, c -> "Private lessons: $a ($b), $c students" }
    override val cmCourses: (Int, String) -> String = { a, b -> "Course lessons: $a ($b)" }
    override val cmPresence: (Int) -> String = { "attendance $it%" }
    override val cmPaid: (String) -> String = { "Packs paid: $it" }
    override val cmSend = "Send to the club office"
    override val cmEmpty = "Nothing this month."
    override val rpAll = "Report to everyone"
    override val rpText: (String) -> String = { "The report for the last 30 days $it, attached." }
    override val dictNote = "Dictate a note"
    override val dictPrompt = "Speak: what went well, what to improve"
    override val dictNoApp = "There is no voice dictation on this phone (it needs the Google app or another speech recognition app)."
    override val dictAdded = "Note added to the diary"
    override val dictMic = "Dictate"
    override val rcReceipt = "Receipt"
    override val rcSend = "Send to the student"
    override val rcPrint = "Print"
    override val rcFailed = "The PDF could not be made."
    override val rgTitle = "Attendance register"
    override val rgShort = "Register"
    override val rgPdf = "Attendance register (PDF)"
    override val rgTotal = "Total"
    override val rgLegend = "✓ present · ✗ absent · — lesson cancelled · blank: to be marked"
    override val rcPack: (Int) -> String = { "Pack of $it lessons" }
    override val rcText: (String) -> String = { "Attached is receipt no. $it. Thank you!" }
    override val rcFor: (String, String) -> String = { g, n -> "$g, for $n" }
    override val xlSave = "Save as Excel"
    override val xlStudent = "Student"
    override val xlNumber = "Number"
    override val xlReceipts = "Receipts"
    override val ccDeskTitle = "Coach from PC"
    override val ccDeskHint = "Students and receipts on the computer"
    override val ccDeskNote = "The data stays on the phone: the page reads it from there."
    override val ccDeskPrint = "Print the page"
    override val ccDeskReport30 = "30-day report (PDF)"
    override val ccDeskReportAll = "Full report (PDF)"
    override val ccDeskSaveAttendance = "Save attendance"
    override val ccDeskSent = "Attendance is sent to the club office from the phone (My courses › Send attendance)."
    override val ccUpload = "Upload a file"
    override val ccUploadHint = "A file received on WhatsApp Web or by email: result from the court, coach's attendance, proposed student."
    override val calAdd = "Add to calendar"
    override val calShort = "Calendar"
    override val calRepeat = "Weekly in the calendar"
    override val calNoApp = "There is no calendar app on this phone."
    override val rmChannel = "Reminders"
    override val rmSend = "Course attendance to send"
    override val rmMatch = "You play today"
    override val rmSetting = "Reminders"
    override val rmSettingHint = "Tomorrow's lessons, attendance to send, today's match: notifications on the phone."
    override val rmTomorrow: (Int) -> String = { if (it == 1) "1 lesson tomorrow: notify the students" else "$it lessons tomorrow: notify the students" }
    override val pcSend = "Send the progress card"
    override val pcTitle = "Progress card"
    override val pcHint = "The progress your coach sends you: assessment, goals, tests, ranking and next lessons. You find them in Progress."
    override val pcSave = "Save in my progress"
    override val pcSection = "From my coach"
    override val pcText = "Here is your progress card: open it with Tennis Score Manager (Share › TSM) and you'll find it in Progress."
    override val pcFrom: (String) -> String = { "from your coach $it" }
    override val pcUpdated: (String) -> String = { "updated on $it" }
    override val pcNext: (String) -> String = { "Next lesson: $it" }
    override val pcLessonsLeft: (Int) -> String = { if (it == 1) "1 lesson left in the pack" else "Lessons left in the pack: $it" }
    override val ibHint = "Call-ups, cards and results from the club server: tap to open them one at a time."
    override val ibNew = "New from the club"
    override val ibApplied = "Recorded from the court"
    override val ibSentServer = "Sent to the club office through the club server."
    override val ibTitle: (Int) -> String = { if (it == 1) "From the club: 1 file to open" else "From the club: $it files to open" }
    override val ccNew = "New course"
    override val ccNewHint = "Groups, pre-competition, camps"
    override val ccName = "Course name"
    override val ccSlots = "Times"
    override val ccAddSlot = "Add the time"
    override val ccPickStudents = "Course students"
    override val ccOwn = "Your course: attendance stays here, it isn't sent to the club office."
    override val ccOwnTag = "My course"
    override val ccClubCourses = "Club office courses"
    override val ccColor = "Colour"
    override val pkOnlyChosen = "Chosen only"
    override val pkAllShown = "Pick those shown"
    override val pkAll = "All"
    override val pkNone = "None"
    override val pkAddGroup = "Add a group…"
    override val pkClear = "Remove all"
    override val pkChosen: (Int) -> String = { "$it chosen" }
    override val pkMore: (Int) -> String = { "$it more: type a name to find them" }
    override val ccLessonsCount = "Number of lessons"
    override val ccSkipHolidays = "Skip holidays"
    override val ccSkipHolidaysHint = "Lessons on national holidays don't count and are marked cancelled (you can restore them from the roll call)."
    override val hdHoliday = "Holiday"
    override val ccEndAuto: (String) -> String = { "End: $it (calculated)" }
    override val bzTitle = "My commitments"
    override val bzNew = "Commitment"
    override val bzHint = "Days you're not available: they show in orange in the calendar and you're warned if a lesson falls on them."
    override val bzBusy = "Busy"
    override val bzVacation = "Holiday"
    override val bzTournament = "Tournament"
    override val bzSick = "Sick"
    override val bzOther = "Other"
    override val bzNote = "Note (optional)"
    override val bzNone = "No commitments planned."
    override val bzFrom = "From"
    override val bzTo = "To"
    override val bzClashHint = "Course lessons are cancelled from the roll call, private ones from the agenda."
    override val ccSkipBusy = "Skip my commitments"
    override val ccSkipBusyHint = "Lessons on your busy days don't count either and are marked cancelled."
    override val pfFilePrefix = "Profile"
    override val pfNotProfile = "This QR code is not a TSM profile."
    override val pfSend = "Pass on the profile"
    override val pfSendHint = "To a new club or coach: choose the data to send. Notes, diary, evaluations and payments stay here."
    override val pfAlways = "First name, last name and nickname always go."
    override val pfPhoto = "Photo"
    override val pfContacts = "Phone and email"
    override val pfBirth = "Date of birth and sex"
    override val pfPlay = "Hand, backhand and club"
    override val pfBody = "Height and weight"
    override val pfGuardian = "Parent or guardian"
    override val pfFitp = "FITP card and ranking"
    override val pfMedical = "Medical certificate"
    override val pfMedicalHint = "It's health data: send it only if the person agrees."
    override val pfAsFile = "Send the file"
    override val pfAsFileHint = "WhatsApp, email, Telegram…: it opens with Share › TSM. With the photo."
    override val pfAsQr = "Show the QR code"
    override val pfAsQrHint = "Phone to phone, without photo: the other one reads it with Receive a profile."
    override val pfReceive = "Receive a profile (QR)"
    override val pfScanPrompt = "Frame the profile QR code"
    override val pfIncomingTitle = "Profile received"
    override val pfNew = "New player"
    override val pfAddAsNew = "Add as new"
    override val pfAsStudent = "Among my students"
    override val pfAsMember = "Enrol as member"
    override val pfAdd = "Add"
    override val pfComplete = "Complete"
    override val pfNothing = "Name only: nothing else to send."
    override val pfShareText: (String) -> String = { "$it's profile for Tennis Score Manager: open it with TSM (Share › TSM)." }
    override val pfAdded: (String) -> String = { "$it added to players" }
    override val pfCompleted: (String) -> String = { "$it's card completed" }
    override val pfFrom: (String) -> String = { "From: $it" }
    override val pfExisting: (String) -> String = { "$it is already here: missing data is filled in, nothing is deleted." }
    override val pfQrTitle: (String) -> String = { "$it's profile" }
    override val scMove = "Move"
    override val scMoveTitle = "Move the lesson"
    override val scMoveHint = "It stays the same lesson in the register: only the day, time or court change."
    override val scMoveTo = "New day"
    override val scMakeup = "Make-up at the end of the course"
    override val scMoveBack = "Put it back"
    override val scMovedTitle = "Lesson moved"
    override val scNotifyMoved = "Move and notify the students"
    override val scMoveHoliday = "That day is a holiday"
    override val scMakeupOn: (String) -> String = { "Make-up: $it" }
    override val scMovedFrom: (String) -> String = { "Moved from $it" }
    override val scMovedNotice: (String) -> String = { "The $it lesson has been moved:" }
    override val blkYearly = "Every year"
    override val blkYearlyHint = "Repeats every year on the same days: patron saint's day, summer closure."
    override val blkPatron = "Patron saint's day"
    override val clClosed = "Club closed"
    override val scSkipDays = "Skip holidays and closures"
    override val scSkipDaysHint = "Lessons on national holidays and on club closure days (Not bookable on all courts all day) don't count and are marked cancelled."
    override val clCancelThem = "Cancel those lessons"
    override val clKeepThem = "Keep them"
    override val clLessonsHit: (Int) -> String = { if (it == 1) "1 course lesson falls on these days" else "$it course lessons fall on these days" }
    override val agMonth = "Month"
    override val agList = "List"
    override val agDayEmpty = "Nothing planned."
    override val scCoachAway: (String) -> String = { "Coach away: $it" }
    override val scCoachAwayCount: (Int) -> String = { if (it == 1) "1 lesson with the coach away" else "$it lessons with the coach away" }
    override val pfOfficeSent = "Profile delivered to the club office."
    override val pfOfficeFailed = "Not delivered: check the connection or send the file."
    override val pfToOffice: (String) -> String = { "Send to the $it office" }
    override val pfReceiveFile = "Receive a profile (file)"
    override val bpTitle = "Protect backups with a password"
    override val bpHint = "Backups (including the automatic copies in Documents) open only with the password: if they end up on Drive or in other hands, the data stays locked. If you forget it they can't be opened. The previous automatic copies without a password are replaced by a protected one."
    override val bpNew = "Password (at least 6 characters)"
    override val bpAgain = "Repeat the password"
    override val bpMismatch = "The two passwords don't match, or are shorter than 6 characters."
    override val bpChange = "Change the backup password"
    override val bpAsk = "This backup is protected: type the password."
    override val bpWrong = "Wrong password."
    override val bpSet = "Password set: backups are protected."
    override val bpRemoved = "Password removed: the next backups aren't protected."
    override val bpLocked = "protected"
    override val strokeStar = "Add to best shots"
    override val strokeUnstar = "Remove from best shots"
    override val strokeBest = "Best shots"
    override val strokeBestHint = "Starred shots: examples to watch again and compare. Their video stays even with “Videos only”."
    override val trainReplayLast = "Replay last"
    override val trainReplayPaused = "Training paused: Resume (or the big button) when you're done watching."
    override val fxTitle = "Check with the coach"
    override val fxHint = "Possible issues found from the measurements: estimates from a side video, to be confirmed with the coach."
    override val fxVsBest = "Compared with your best shots"
    override val fxVsIn = "Compared with the shots in this session"
    override val fxUsual = "usually"
    override val fxOutsRecurring = "Often in the shots out"
    override val fxElbowBent = "Bent elbow at contact"
    override val fxKneesStiff = "Legs barely bent"
    override val fxContactLow = "Low contact"
    override val fxTossTilted = "Tilted toss arm"
    override val fxContactBehind = "Contact behind the body"
    override val fxPrepShort = "Short backswing"
    override val fxFinishLow = "Low finish"
    override val fxElbowLess = "Elbow more bent than usual"
    override val fxKneesLess = "Legs less bent than usual"
    override val fxContactLower = "Contact lower than usual"
    override val fxContactLater = "Contact later than usual"
    override val fxPrepShorter = "Backswing shorter than usual"
    override val fxFinishLower = "Finish lower than usual"
    override val psTrunk = "Trunk (from vertical)"
    override val psShoulders = "Shoulder line"
    override val psStance = "Stance (feet apart)"
    override val lessonShot = "Lesson"
    override val lessonRecord = "Record the lesson"
    override val lessonRecordHint = "Phone fixed behind the baseline and band on the player's wrist: every recognized shot becomes a clip, filed on its own among forehands, backhands, serves and volleys. Nothing to press; right after a shot the big button marks it in, the small one out."
    override val lessonCount: (Int) -> String = { n -> if (n == 1) "Lesson · 1 shot" else "Lesson · $n shots" }
    override val lessonWaiting = "Lesson · every recognized shot becomes a clip"
    override val lessonAgenda: (String) -> String = { t -> "Agenda lesson: $t" }
    override val lessonMarkHint = "In or out (optional): right after the shot"
    override val vsGuess: (String) -> String = { x -> "From the video it looks like: $x" }
    override val vsMove: (String) -> String = { x -> "Move to: $x" }
    override val vsMoved = "Shot moved: the analysis is redone under the right stroke"
    override val vsUnknown = "The band did not recognize it"
    override val lessonFolder = "Lessons"
    override val lessonNoBand = "No band connected: without it the lesson does not record any shots."
    override val fps60Title = "Video at 60 frames per second"
    override val fps60Hint = "Sharper movements in slow motion; videos take almost twice the space."
    override val kcTitle = "Kinetic chain (trial)"
    override val kcHint = "When each body part reaches its top speed, relative to contact: in the ideal stroke from the legs to the wrist. Estimated from a side video with few frames per second: take it with caution."
    override val kcLegs = "Legs"
    override val kcHips = "Hips"
    override val kcShoulders = "Shoulders"
    override val kcElbow = "Elbow"
    override val kcWrist = "Wrist"
    override val kcInOrder = "In order: from the legs to the wrist"
    override val kcOutOfOrder: (String, String) -> String = { a, b -> "Out of order: $a before $b" }
    override val anAnnotate = "Annotate"
    override val anArrow = "Arrow"
    override val anCircle = "Circle"
    override val anDraw = "Freehand"
    override val anUndo = "Remove the last"
    override val anVoice = "Voice note"
    override val anVoiceStop = "Stop"
    override val anVoicePlay = "Listen"
    override val anSaved = "Note saved with the clip"
    override val anNotes = "Notes on the clip"
    override val anNoMic = "The voice note needs the microphone permission"
    override val anHint = "Drag on the picture to draw; the voice note is recorded and played here."
    override val bzClash: (Int) -> String = { if (it == 1) "1 lesson falls on your commitments" else "$it lessons fall on your commitments" }
    override val ccDeleteAsk: (String) -> String = { "Remove the course $it and its attendance?" }
    override val mrWinner: (String) -> String = { "Winner: $it" }
    override val mrPending: (String) -> String = { "Result to send: $it" }
    override val mrConflict: (String) -> String = { "There is already a different result ($it): replace it?" }

    override val todoTitle: (Int) -> String = { "To do ($it)" }
    override val wzStep: (Int, Int) -> String = { a, b -> "Step $a of $b" }
    override val fsTitle: (Int, Int) -> String = { a, b -> "First steps · $a of $b" }
    override val fsHide = "Hide"
    override val fsName = "Enter your name"
    override val fsBands = "Connect the wristbands"
    override val fsFirstMatch = "Play your first match"
    override val fsFirstStudent = "Add your first student"
    override val fsFirstLesson = "Put your first lesson in the diary"
    override val fsClubName = "Enter the club name"
    override val fsCourts = "Add the courts"
    override val fsFirstMember = "Sign up your first member"
    override val fsFirstFee = "Create your first fee"
    override val mfTitle: (Int) -> String = { "More features ($it off)" }
    override val moreActions = "More actions"
    override val stTabCard = "Profile"
    override val stTabLessons = "Lessons"
    override val stTabTraining = "Training"
    override val planManage = "Courts, hours and closures"
    override val wzWhen = "When and where"
    override val wzWho = "Who's playing"
    override val wzPay = "Price and repeat"
    override val wzTournament = "The tournament"
    override val wzFormula = "Format and rules"
    override val wzDates = "Dates and entries"
    override val wzFee = "The fee"
    override val wzWhoPays = "Who to charge"
    override val wzNoMembers = "There are no members yet: you can charge it later from the fee or from each player's profile."
    override val wzChargeAsk = "Charge it now to all members, or later by hand to whoever needs it?"
    override val wzChargeAll: (Int) -> String = { "All members ($it)" }
    override val wzChargeLater = "Later, by hand"
    override val wzCourse = "The course"
    override val wzSchedule = "Days and times"
    override val wzSeats = "Places and fee"
    override val bwTitle = "Connect the wristbands step by step"
    override val bwPrep = "Get the phone ready"
    override val bwPrepHint = "The phone looks for nearby wristbands over Bluetooth: it needs Bluetooth on, the permission and location turned on. Tap the buttons until they are all green."
    override val bwBandHint: (String) -> String = { n -> "Turn on $n's wristband and keep it close to the phone, then pick it below. Identify makes it light up, so you know it is the right one." }
    override val bwReady = "Ready"
    override val bwDoneHint = "They work for every match: no need to do this again each time. If the players are the wrong way round, swap them with the button below."
    override val dvRemotes: (Int) -> String = { if (it == 0) "None paired" else "$it paired" }
    override val dvOn = "On"
    override val dvOff = "Off"
    override val egStudentsTitle = "Your first student"
    override val egStudents1 = "Tap New student and enter first and last name."
    override val egStudents2 = "If they already have the app, have them send you their profile by QR."
    override val egStudents3 = "From their profile: Practise strokes, lessons, goals and reports."
    override val egMembersTitle = "Your first member"
    override val egMembers1 = "Tap New member and pick the player, or create one."
    override val egMembers2 = "Record the membership card, medical certificate and consents."
    override val egMembers3 = "Fees are charged from Fees and payments, to everyone in one tap."
    override val egTournamentsTitle = "Your first tournament"
    override val egTournaments1 = "Tap New tournament: name, format and dates, one step at a time."
    override val egTournaments2 = "Enter the players, then make the draw."
    override val egTournaments3 = "Matches are scored with the scoreboard from the You role: the result comes back here."
    override val egFeesTitle = "Your first fee"
    override val egFees1 = "Tap New fee: name, amount and due date."
    override val egFees2 = "Charge it to all members in one tap, or by hand to whoever needs it."
    override val egFees3 = "When they pay, record the payment: the receipt is ready."

    override val cmNone = "None to play right now"
    override val cmEmptyText = "Tournament, team and challenge matches from your club show up here when they are ready to play: you score them with the scoreboard and the result goes back to the club. They arrive with the match card from the club office or, if you have joined the club, by themselves."

    override val strapPartnersAdd = "Doubles: add the partners' straps"
    override val heartPartners = "partners"
    override val heartFirsts = "first players"

    override val resumeMatch = "Resume match"

    override val cnTabNotes = "Notes"
    override val cnGeneral = "General note"
    override val cnGeneralHint = "Goals and things to always remember"
    override val cnNewHint = "Write or dictate a note…"
    override val cnAdd = "Add note"
    override val cnNone = "No notes yet: write or dictate one above."
    override val cnSearch = "Search the notes"
    override val cnAll = "All"
    override val cn30 = "30 days"
    override val cn90 = "3 months"
    override val cnYear = "12 months"
    override val cnTagAll = "All"
    override val cnTagNone = "No topic"
    override val cnTactics = "Tactics"
    override val cnFitness = "Fitness"
    override val cnMental = "Mental"
    override val cnCount: (Int) -> String = { if (it == 1) "1 note" else "$it notes" }
    override val cnDelete = "Delete note"
    override val pcStrokes = "Stroke practice"
    override val pcNotes = "From your coach"
    override val cnShared = "Visible to the student (goes in the progress card)"
    override val cnDeleteAsk = "Delete this note? It cannot be undone."
    override val cnReport = "Summary"
    override val cnReportTitle: (String) -> String = { "Coach's notes on $it" }
    override val cnAsk = "Ask for a summary"
    override val cnAskHint = "The app prepares the request with the notes you see (filters included) and hands it to the assistant you choose (Gemini, ChatGPT, Claude…). The notes leave the phone: check there is nothing you don't want to share."
    override val cnAskRequest = "What do you want to know?"
    override val cnAskProgress = "What has improved and what to work on now"
    override val cnAskParents = "A short message for the parents"
    override val cnAskPlan = "A plan for the next 4 lessons"
    override val cnAskFirstName = "First name only, no surname"
    override val cnAskSends: (Int) -> String = { if (it == 1) "1 note will be passed on" else "$it notes will be passed on" }
    override val cnAskOpen = "Open the assistant"
    override val cnAskPrompt: (String, String) -> String = { name, req -> "I am a tennis coach. Below are my notes on my student $name, from oldest to newest (date, time, topic). Answer in English, briefly and practically, using only what is in the notes.\n\nRequest: $req" }

    override val reportWithNotes = "With the coach's notes"
    override val reportWithNotesHint = "General note and the notes of the period, split by topic. Turn it off if they are just for you."

    override val trModeStroke = "One stroke"
    override val trModeStrokeHint = "Pick the stroke and mark each one in or out: percentage and progress."
    override val trModeLesson = "The whole lesson"
    override val trModeLessonHint = "You press nothing: every stroke becomes a clip, sorted by type by itself."

    override val dlTitle = "Drill library"
    override val dlHint = "Illustrated drills by stroke and level"
    override val dlFromLibrary = "Ready-made drills to add to yours"
    override val dlReturn = "Return"
    override val dlOverhead = "Overhead"
    override val dlFootwork = "Footwork"
    override val dlBeginner = "Beginner"
    override val dlIntermediate = "Intermediate"
    override val dlAdvanced = "Advanced"
    override val dlPlayers = "Players"
    override val dlPlayersN: (Int) -> String = { if (it == 1) "1 player" else "$it players" }
    override val dlCount: (Int) -> String = { if (it == 1) "1 drill" else "$it drills" }
    override val dlNone = "No drills with these filters."
    override val dlOriginal = "Texts and drawings written for the app. In Italian for now."
    override val dlLegend = "The court seen from behind A. The ball flies in an arc, one colour per shot in order (1 red, 2 orange, 3 yellow, 4 blue); numbered ovals: where it should land. Dashed: who moves; dashed box: where to recover. Orange with a basket: who feeds; triangles: cones."
    override val dlGoal = "Goal"
    override val dlHow = "How to do it"
    override val dlEasier = "Easier"
    override val dlHarder = "Harder"
    override val dlSafety = "Adapt it to the age and fitness of whoever trains; it does not replace the advice of a doctor or a trainer."
    override val dlAdd = "Add to my drills"

    override val dlUse = "Use this drill"
    override val dlReady: (String) -> String = { "Drill picked ($it): press Start" }

    override val dlShots: (Int, Int) -> String = { a, b -> if (a == b) "Shot $a" else "Shots $a-$b" }

    override val drillMineCount: (Int) -> String = { "$it drills for this stroke: tap Change to pick another" }

    override val dlStart = "Start drill"
    override val dlAdded = "Added to your drills"
    override val dlInList = "Already in my drills"

    override val trainStartKeys = "You can also start with the band's big button or a click of the remote."
    override val dlTimer = "Start with the timer"
    override val dtPrep = "Get ready"
    override val dtWork = "Work"
    override val dtRest = "Rest"
    override val dtDone = "Done"
    override val dtPause = "Pause"
    override val dtResume = "Resume"
    override val dtStop = "Stop the timer"
    override val dtVoiceOff = "The voice is off: the timer is shown but does not speak."
    override val dtSayLast = "Last round: go!"
    override val dtSayTen = "Ten seconds left"
    override val dtSayDone = "Done, great work!"
    override val dtRound: (Int, Int) -> String = { a, b -> "Round $a of $b" }
    override val dtSayGo: (Int, Int) -> String = { a, b -> "Round $a of $b: go!" }
    override val dtSayRest: (Int) -> String = { "Rest, $it seconds" }
    override val dtPlan: (Int, Int, Int) -> String = { r, w, p -> "$r rounds · work $w s · rest $p s" }
}

fun stringsFor(lang: Lang): Strings = when (lang) {
    Lang.IT -> ItStrings
    Lang.EN -> EnStrings
    Lang.FR -> FrStrings
    Lang.DE -> DeStrings
    Lang.ES -> EsStrings
    Lang.PT -> PtStrings
}

val LocalStrings = staticCompositionLocalOf<Strings> { ItStrings }
