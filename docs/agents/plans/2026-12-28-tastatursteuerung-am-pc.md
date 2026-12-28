---
date: 2026-12-28T12:33:04+00:00
git_commit: 0fb729b2d95ead864624903f0543d00147aecde2
branch: main
story: LF-037
topic: "Tastatursteuerung am PC"
tags: [plan, input, keyboard, platform, dial-menu, options, pause, map, speech]
status: implemented
---

# PLAN: LF-037 — Tastatursteuerung am PC

Wird das Spiel im Browser am PC geöffnet, ist es vollständig mit der Tastatur spielbar. Die
Pfeiltasten ersetzen das Drehen und Laufen, Leertaste und Enter ersetzen das Tippen, einzelne
Buchstaben ersetzen die Wischgesten. Auf Handys bleibt alles, wie es ist. Erledigt damit den
Punkt „PC-Modus einbauen“ aus `docs/notes.txt`.

## Akzeptanzkriterien

- Am PC, also wenn das Browser-Kennzeichen weder Android noch iPhone oder iPad nennt, ist das
  Spiel vollständig mit der Tastatur spielbar. Auf iPhone und Android ändert sich nichts.
- Die Startansage am PC lautet: „Screenreader jetzt ausschalten, bei NVDA mit NVDA plus Q.
  Drücke Enter, um das Hauptmenü zu öffnen.“
- Am PC wird keine Lagesensor-Freigabe angefragt, und es erscheint keine Fehlermeldung zum
  Lagesensor.
- In allen Drehmenüs (Hauptmenü, Optionen, Pause, Highscore, Zufallsmenü) springt Pfeil links
  oder rechts genau einen Punkt pro Druck weiter, mit derselben Ansage, demselben Klang und
  derselben Gleitbewegung wie beim Drehen mit dem Handy. Am Rand bleibt die Auswahl stehen, und
  der Punkt wird erneut angesagt. Tastenwiederholungen werden ignoriert.
- Leertaste und Enter bestätigen überall dort, wo heute Tippen bestätigt oder umschaltet.
- Escape wirkt so:
  - In der Runde pausiert es.
  - Im Pausemenü setzt es fort, wie „Weiter“.
  - In Optionen, Highscore und Zufallsmenü springt es sofort zurück dorthin, woher man kam,
    als wäre „Zurück“ gewählt.
  - Im Briefing und auf dem Ergebnisbildschirm wirkt es wie Enter.
  - Im Hauptmenü sagt es „Hauptmenü“ und den gewählten Punkt an.
  - Auf dem Startbildschirm tut es nichts.
- I ersetzt überall „nach oben wischen“.
- In Optionen und Zufallsmenü erhöht Pfeil hoch den Wert und Pfeil runter senkt ihn. Das ersetzt
  „nach rechts wischen“ und „nach links wischen“. Hält man die Taste, wiederholt sich die
  Änderung.
- In der Runde gilt:
  - Pfeil links und rechts drehen gleichmäßig mit dem eingestellten Drehtempo, solange die Taste
    gedrückt ist. Mit gedrückter Umschalttaste geht es dreimal so schnell.
  - Pfeil hoch läuft vorwärts und Pfeil runter rückwärts, solange die Taste gedrückt ist.
  - Die Leertaste schießt einmal pro Druck, ohne Dauerfeuer.
  - R lädt nach, C wechselt die Waffe.
- In der Pause mit Karte gilt:
  - W, A, S und D verschieben die Karte mit einer Bildbreite pro Sekunde.
  - Pfeil hoch zoomt hinein, Pfeil runter zoomt heraus. Von 3 auf 10 Kacheln dauert es 2
    Sekunden, der Zoomklang erklingt wie heute bei jeder ganzen Kachel.
  - U sagt die Umgebung an.
- Die Optionen am PC haben den neuen Punkt „Drehtempo“:
  - einstellbar von 45 bis 180 Grad pro Sekunde in Schritten von 15, voreingestellt 90
  - Leertaste oder Enter setzt auf 90 zurück
  - die Ansage nennt beide Tempi, zum Beispiel „Drehtempo 90 Grad pro Sekunde, schnell 270.“
  - die Einstellung wird gespeichert
  - „Vibration“ gibt es am PC nicht
- Pfeiltasten und Leertaste scrollen die Seite nicht.
- Verliert das Fenster den Fokus, gelten alle gehaltenen Tasten als losgelassen. Man läuft dann
  nicht weiter, dreht sich nicht weiter und die Karte bewegt sich nicht weiter.
- Alle gesprochenen Hilfen am PC nennen Tasten und keine Gesten.

## Wesentliche Entscheidungen und Abwägungen

1. **Plattform `PC`:** `DevicePlatform` bekommt den Wert `PC`. Er wird einmal beim Start am
   Browser-Kennzeichen erkannt:
   - „Android“ ergibt Android.
   - „iPhone“ oder „iPad“ ergibt iPhone. Dazu zählt auch ein „Macintosh“ mit
     `navigator.maxTouchPoints > 1`, denn so meldet sich iPadOS.
   - Alles andere ergibt PC.
   - Warum: Das Verhalten ist eindeutig und testbar. Ein Wechsel der Eingabeart mitten im Spiel
     ist nicht nötig.
   - Auswirkung: Am PC gibt es keine Lagesensor-Anfrage und keine Touch-Anbindung. Die
     Blickrichtung kommt aus `KeyboardHeading`.
2. **Tastatur als Domänenbegriff:**
   - In `domain` kommen dazu: `Key`, `HeldKeys`, `KeyboardHeading`, `TurnSpeed`, dazu
     `MapView.shifted` und `MapView.zoomed`.
   - Die Zuordnung von Taste zu Befehl je Bildschirm übernimmt `KeyboardControls` in
     `application`.
   - Die Browser-Anbindung übernimmt `KeyboardInput` in `infrastructure/keyboard`.
   - Warum: Alle Regeln lassen sich ohne Browser testen. Das folgt dem Muster aus
     `TouchSession` und `Gesture`.
   - Auswirkung: `PlayGame` bekommt `onKeyPressed`, `onKeyReleased` und `onKeysReleased`. Die
     Gesten- und die Tastenzweige rufen dieselben privaten Aktionen auf.
3. **Menüschritte drehen die Tastatur-Blickrichtung:** Ein Pfeildruck im Drehmenü dreht
   `KeyboardHeading` um genau einen Menüpunkt (`DialMenu.ITEM_WIDTH`, 30°). Danach übernimmt das
   vorhandene `DialMenu.turnTo` im nächsten Frame die neue Auswahl.
   - Warum: Ansage, Klang, Gleitbewegung, `resumeAt` und `fixFront` funktionieren dadurch ohne
     Änderung.
   - Auswirkung: `DialMenu` bekommt nur `canStep(Turn)`, damit die Auswahl am Rand stehen
     bleibt.
4. **Halten statt Wiederholen:**
   - Drehen, Laufen, Karte verschieben und Zoomen richten sich danach, ob die Taste gerade
     gedrückt ist. Das wertet ein Frame-Takt aus.
   - Wiederholungen zählen nur für Pfeil hoch und runter in Optionen und Zufallsmenü.
   - Alle anderen Tasten wirken einmal pro Druck.
5. **Screenreader:** Es gibt kein `role="application"`. Die Startansage bittet stattdessen, den
   Screenreader auszuschalten.
   - Warum: So wünscht es der Nutzer. Es entspricht dem Vorgehen auf dem Handy.
6. **Hilfetexte je Steuerungsart:**
   - Die Anwendungsschicht bekommt `ControlScheme` mit den Werten `TOUCH` und `KEYBOARD`, abgeleitet
     aus `DevicePlatform`.
   - Jede Ansage, die heute eine Geste nennt, bekommt eine Fassung mit Tasten.
   - Auswirkung: Ein Test stellt sicher, dass am PC keine Ansage „wisch“, „tipp“ oder „Finger“
     enthält.
7. **Drehtempo:**
   - `TurnSpeed` ist ein Value Object mit 45 bis 180 Grad pro Sekunde in Schritten von 15,
     voreingestellt 90.
   - Schnelldrehen ist immer das Dreifache.
   - Es ist ein eigener Punkt in den Optionen und nur am PC sichtbar, so wie „Vibration“ nur auf
     Android sichtbar ist.
8. **Tasten nach Position:** `KeyboardInput` liest `event.code` (`KeyW`, `ArrowUp`, `Space` …)
   und nicht `event.key`.
   - Warum: WASD liegt dann auch bei anderen Tastaturbelegungen an derselben Stelle. Die
     Buchstaben I, R, C und U sind bei QWERTZ und QWERTY gleich.

## Ausgangslage

```
touchstart/move/end ─► TouchInput ─► TouchSession ─► TouchOutcome ─► PlayGame.respondTo(…)
                                        └ GestureRecognizer            je Phase: Menü,
deviceorientation ─► DeviceOrientationHeading ─► HeadingSource         Optionen, Pause …
                                                  └► PlayGame.currentHeading() pro Frame
```

- Die Drehmenüs wählen über die Blickrichtung aus (`DialMenu.turnTo`,
  `src/main/java/lurkingfear/game/domain/DialMenu.java:45`). Jeder Punkt ist 30° breit.
  `PlayGame.onFrame` ruft das in jeder Phase auf (`PlayGame.java:174`).
- Auf Gesten reagiert `PlayGame.respondTo(Gesture)` (`PlayGame.java:262`):
  - nach unten wischen schießt
  - nach rechts wischen lädt nach
  - nach links wischen wechselt die Waffe
  - mit zwei Fingern tippen pausiert, in der Pause sagt es die Umgebung an
  - nach oben wischen gibt Infos (`inform`, `PlayGame.java:452`)
- Laufen beginnt, wenn der Finger im oberen oder unteren Viertel gedrückt bleibt
  (`PlayGame.java:236`).
- Optionen und Zufallsmenü ändern Werte durch Wischen nach rechts oder links
  (`OptionsScreen.java:136`, `RandomScreen.java:81`). Die Karte in der Pause reagiert auf
  Verschieben und Zusammenziehen (`PauseScreen.java:66`).
- `DevicePlatform` kennt nur `IPHONE` und `ANDROID`. Alles, was nicht Android ist, gilt als
  iPhone (`PlatformDetection.java:12`).
- `StartPage` fragt immer die Lagesensor-Freigabe an (`StartPage.java:26`). Am PC liefert
  `DeviceOrientationHeading` keine Daten und wirft „Lagesensor liefert keine Daten“
  (`DeviceOrientationHeading.java:24`).
- Gesten werden in diesen Klassen erwähnt: `SpokenControls`, `SpokenMenu`, `SpokenOptions`,
  `SpokenPause`, `SpokenHighscore`, `SpokenRandomSetup`, `SpokenStatistics`, `LevelBriefing` und
  `PlayGame` (`HOW_TO_OPEN_MENU_ON_*`).

## Zielbild

```
keydown/keyup/blur ─► KeyboardInput (infrastructure/keyboard)
                        │ event.code → Key, repeat-Flag, preventDefault für Pfeile/Leertaste
                        ▼
                   PlayGame.onKeyPressed(Key, repeated) / onKeyReleased(Key) / onKeysReleased()
                        │
                        ├─► HeldKeys (domain)            merkt gedrückte Tasten
                        ├─► KeyboardControls (application)
                        │     commandFor(Key, KeyContext) → Optional<KeyCommand>
                        │     z. B. (SPACE, ROUND) → SHOOT, (SPACE, MENU) → CONFIRM,
                        │           (ESCAPE, OPTIONS) → BACK, (ARROW_UP, OPTIONS) → RAISE
                        └─► onFrame: KeyboardHeading.turn(...) in der Runde,
                                     MapView.shifted/zoomed in der Pause

HeadingSource am PC = KeyboardHeading (domain)
   ├ in der Runde: dreht pro Frame um TurnSpeed × verstrichene Zeit, ×3 mit Umschalt
   └ im Drehmenü:  turnBy(±30°) pro Pfeildruck, wenn DialMenu.canStep(Turn)
```

So sieht die Startansage am PC aus. Der Bildschirm bleibt dabei unverändert, nur die
Ansage ist anders.

Vorher, alles außer Android:

```
VoiceOver jetzt mit Dreifachklick ausschalten. Halte das iPhone vor dich und tippe,
um das Hauptmenü zu öffnen.
```

Nachher, am PC:

```
Screenreader jetzt ausschalten, bei NVDA mit NVDA plus Q. Drücke Enter, um das
Hauptmenü zu öffnen.
```

Die Optionen am PC, von links nach rechts:

```
Zurück · Sprechtempo · Sprache · Effekte · Musik · Zielhilfe · Richtungen · Drehtempo · Farben · Stimmung
```

Auf Android steht an der Stelle von „Drehtempo“ weiterhin „Vibration“. Auf dem iPhone fehlen
beide.

Tastenbelegung am PC:

```
Bildschirm           Taste                Wirkung
Start                Enter / Leertaste    Hauptmenü öffnen
Drehmenüs            Pfeil links/rechts   ein Punkt weiter
                     Enter / Leertaste    bestätigen bzw. umschalten
                     I                    Infos
                     Escape               zurück (Hauptmenü: Ansage)
Optionen, Zufall     Pfeil hoch/runter    Wert erhöhen/senken (mit Wiederholung)
Briefing, Ergebnis   Enter/Leertaste/Esc  weiter
Runde                Pfeil links/rechts   drehen (Umschalt: dreifach)
                     Pfeil hoch/runter    vorwärts/rückwärts laufen
                     Leertaste            schießen
                     R / C                nachladen / Waffe wechseln
                     I                    Status
                     Escape               Pause
Pause                Escape               weiterspielen
                     W A S D              Karte verschieben
                     Pfeil hoch/runter    Karte hinein-/herauszoomen
                     U                    Umgebung ansagen
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `DevicePlatform.java`: neuer Wert `PC`, dazu `usesKeyboard()`. `canVibrate()` bleibt nur für
    Android wahr.
  - `Key.java` (neu): Enum mit `ARROW_LEFT`, `ARROW_RIGHT`, `ARROW_UP`, `ARROW_DOWN`, `SPACE`,
    `ENTER`, `ESCAPE`, `SHIFT`, `I`, `R`, `C`, `U`, `W`, `A`, `S`, `D`.
  - `HeldKeys.java` (neu): `press(Key)` liefert, ob die Taste neu gedrückt wurde. Dazu kommen
    `release(Key)`, `releaseAll()`, `isHeld(Key)` und `turn()`. `turn()` gibt
    `Optional<Turn>` zurück. Ist nur eine Drehtaste gedrückt, ist es deren Richtung. Sind beide
    gedrückt, gewinnt die zuletzt gedrückte. `walkDirection()` gibt `Optional<WalkDirection>`
    zurück, nach derselben Regel.
  - `TurnSpeed.java` (neu): Value Object `degreesPerSecond`, 45 bis 180 in Schritten von 15.
    Dazu kommen `standard()` (90), `faster()`, `slower()`, `fast()` (×3) und
    `angleAfter(Milliseconds, boolean fast)`.
  - `KeyboardHeading.java` (neu): implementiert `HeadingSource`. Dazu kommen
    `turn(Turn, Angle)` und `turnBy(Angle)`, jeweils mit Umbruch über `Angle`.
  - `DialMenu.java`: `canStep(Turn)` gibt an, ob in der Richtung ein Nachbarpunkt existiert.
    `ITEM_WIDTH` wird `public`.
  - `MapView.java`: `shifted(double rightMeters, double aheadMeters, TileBounds)` und
    `zoomed(double tilesAcrossDelta, TileBounds)`, jeweils auf 3 bis 10 Kacheln und die Grenzen
    geklemmt. `zoomSoundTowards` wird wiederverwendet.
  - `OptionsItem.java`: neuer Punkt `TURN_SPEED` zwischen `DIRECTIONS` und `VIBRATION`. Er wird
    nur angeboten, wenn `platform.usesKeyboard()`.
  - `GameSettings.java`: neues Feld `TurnSpeed turnSpeed` und `withTurnSpeed`.
- `src/main/java/lurkingfear/game/application`
  - `KeyCommand.java` (neu): Enum mit `CONFIRM`, `INFORM`, `BACK`, `STEP_LEFT`, `STEP_RIGHT`,
    `RAISE`, `LOWER`, `SHOOT`, `RELOAD`, `SWITCH_WEAPON`, `PAUSE`, `DESCRIBE_SURROUNDINGS`.
  - `KeyContext.java` (neu): Enum mit diesen Werten:
    - `SPLASH`: der Startbildschirm vor dem ersten Hauptmenü
    - `AWAITING`: Briefing und Ergebnisbildschirme
    - `MAIN_MENU`
    - `ADJUSTABLE_MENU`: Optionen und Zufallsmenü
    - `PLAIN_MENU`: Highscore
    - `ROUND`
    - `PAUSE`

    `PlayGame` unterscheidet `SPLASH` von `AWAITING_MENU` nach einer Runde über ein Merkmal, das
    `openMainMenu` setzt.
  - `KeyboardControls.java` (neu): `commandFor(Key, KeyContext, boolean repeated)` ist die reine
    Zuordnungstabelle. Wiederholungen liefern nur in `ADJUSTABLE_MENU` für `ARROW_UP` und
    `ARROW_DOWN` einen Befehl.
  - `ControlScheme.java` (neu): `TOUCH` oder `KEYBOARD`, mit `of(DevicePlatform)`.
  - `PlayGame.java`:
    - neue Methoden `onKeyPressed`, `onKeyReleased` und `onKeysReleased`
    - `keyContext()` leitet den Kontext aus `Phase` ab
    - `onFrame` dreht in der Runde und bewegt die Karte in der Pause, wenn die Tastatur genutzt
      wird
    - die Gestenzweige werden zu benannten Aktionen umgebaut, zum Beispiel `shoot()`,
      `reload()`, `switchWeapon()`, `goBack()` und `confirmInPhase()`, die beide Eingabearten
      aufrufen
    - am PC wird `KeyboardHeading` als `headingSource` genutzt
  - `OptionsScreen.java`: Neue Methoden `raiseSelected()`, `lowerSelected()` und
    `switchSelected()` werden von `respondTo(Gesture)` und vom Tastenweg gemeinsam genutzt.
    `TURN_SPEED` wird behandelt: Erhöhen und Senken ändern das Tempo, Bestätigen setzt es zurück.
    Ein Getter `turnSpeed()` kommt dazu.
  - `RandomScreen.java`: `raiseSelected()` und `lowerSelected()` werden auf dieselbe Weise
    herausgelöst.
  - `PauseScreen.java`: `shift(rightMeters, aheadMeters)` und `zoom(tilesAcrossDelta)` nutzen
    `MapView.shifted` und `MapView.zoomed` und spielen den Zoomklang.
  - `SpokenControls`, `SpokenMenu`, `SpokenOptions`, `SpokenPause`, `SpokenHighscore`,
    `SpokenRandomSetup`, `SpokenStatistics`, `LevelBriefing`: Texte je `ControlScheme`.
  - Am PC kommt in `PlayGame` die Startansage `HOW_TO_OPEN_MENU_ON_PC` dazu.
- `src/main/java/lurkingfear/game/infrastructure`
  - `keyboard/KeyboardInput.java` (neu): Lauscht auf `window` auf `keydown`, `keyup` und `blur`.
    `preventDefault` gilt für Pfeiltasten und Leertaste. Unbekannte Tasten werden ignoriert. Das
    `repeat`-Flag wird weitergereicht.
  - `keyboard/KeyCodes.java` (neu): Die reine Zuordnung `keyOf(String code)` gibt
    `Optional<Key>` zurück. `ShiftLeft` und `ShiftRight` ergeben `SHIFT`.
  - `browser/PlatformDetection.java`: erkennt PC, iPhone, iPad und Android wie oben beschrieben.
  - `page/StartPage.java`: Am PC wird keine Lagesensor-Freigabe angefragt.
  - `LurkingFear.java`: Am PC wird `KeyboardInput` angebunden statt `TouchInput` und
    `BackNavigationGuard`.
  - `settings/SettingsFormat.java`: Das Feld `turn` speichert `TurnSpeed`. Fehlt es, gilt der
    Standardwert.
- `src/test/java/lurkingfear/game/application`
  - `PcPlayGameTest.java` (neu): spielt `PlayGame` mit `DevicePlatform.PC` und den vorhandenen
    Fakes (`SteppingClock`, `RecordingSpeaker`, `RecordingSoundStage`, `RecordingDisplay` …)
    nur über Tasten durch.

## Logging und Beobachtbarkeit

Es gibt keine Änderungen. Fehler aus dem Tastenweg laufen wie beim Touch-Weg über
`FailureReport.guarding`.

## Umsetzung

### Phase 1: PC erkennen und Menüs per Tastatur

Abhängigkeiten: keine

Am PC startet das Spiel ohne Lagesensor. Man öffnet das Hauptmenü mit Enter und bedient alle
Drehmenüs, die Optionen, das Zufallsmenü und die Highscores mit der Tastatur. Briefing und
Ergebnisbildschirm lassen sich mit der Tastatur weiterschalten.

**Aufgaben**:
- [x] `DevicePlatform`: Wert `PC` und `usesKeyboard()` hinzufügen. Die `switch`-Ausdrücke über
  `DevicePlatform` ergänzen, etwa `PlayGame.howToOpenMenuOn`.
- [x] `PlatformDetection`: Die Erkennung wird als reine Funktion `of(String userAgent, int
  maxTouchPoints)` herausgelöst. Sie erkennt Android, iPhone und iPad, auch ein iPad, das sich
  als „Macintosh“ mit `maxTouchPoints > 1` meldet, sonst `PC`. `current()` liest beide Werte aus
  dem Browser und ruft `of` auf.
- [x] `Key` und `HeldKeys` in `domain` test-getrieben anlegen. Zuerst `press` mit dem
  Rückgabewert „neu gedrückt“, `release` und `releaseAll`. Die Richtungsabfragen kommen in
  Phase 2.
- [x] `KeyboardHeading` in `domain` test-getrieben anlegen: `currentFacing()` und
  `turnBy(Angle)` mit Umbruch.
- [x] `DialMenu.canStep(Turn)` test-getrieben ergänzen. Am vordersten oder letzten Punkt ist es
  falsch, ebenso wenn nichts ausgewählt ist. `ITEM_WIDTH` wird `public`.
- [x] `KeyCommand`, `KeyContext` und `KeyboardControls` in `application` test-getrieben
  anlegen, zunächst für die Kontexte `SPLASH`, `AWAITING`, `MAIN_MENU`, `ADJUSTABLE_MENU` und
  `PLAIN_MENU`:
  - Enter und Leertaste ergeben `CONFIRM`.
  - I ergibt `INFORM`.
  - Escape ergibt `BACK` in den Menüs, `CONFIRM` in `AWAITING` und nichts in `SPLASH`.
  - Pfeil links und rechts ergeben `STEP_LEFT` und `STEP_RIGHT`.
  - Pfeil hoch und runter ergeben in `ADJUSTABLE_MENU` `RAISE` und `LOWER`.
  - Wiederholungen werden außer bei `RAISE` und `LOWER` verworfen.
- [x] `PlayGame`: `onKeyPressed(Key, boolean repeated)`, `onKeyReleased(Key)` und
  `onKeysReleased()` ergänzen und die Befehle auf die vorhandenen Aktionen abbilden:
  - `CONFIRM` wirkt wie Tippen in der jeweiligen Phase. Das Briefing startet damit, die Phasen
    `AWAITING_*` gehen weiter.
  - `STEP_*` ruft `keyboardHeading.turnBy(±ITEM_WIDTH)` auf, wenn das aktive Menü
    `canStep(turn)` erlaubt. Sonst wird der gewählte Punkt erneut angesagt.
  - `BACK` führt in Optionen zu `returnFromOptions()`, im Highscore zu `returnToMainMenu()` und
    im Zufallsmenü zu `returnFromRandomMenu()`. Im Hauptmenü sagt es „Hauptmenü“ und den
    gewählten Punkt an.
  - Die Wirkung von Escape auf Start- und Ergebnisbildschirm ergibt sich aus der Tabelle in
    `KeyboardControls`.
  - Die Gesten-Phasenlogik in benannte Methoden herauslösen, damit beide Wege dieselben
    Aktionen aufrufen.
- [x] `PlayGame`: Ist `platform.usesKeyboard()`, wird intern ein `KeyboardHeading` als
  Blickrichtung genutzt. `fixFront`, `currentHeading` und `onFrame` bleiben unverändert.
- [x] `OptionsScreen` und `RandomScreen`: `raiseSelected()`, `lowerSelected()` und
  `switchSelected()` aus `respondTo(Gesture)` herauslösen und für `RAISE`, `LOWER` und
  `CONFIRM` nutzen.
- [x] `HighscoreScreen`: `CONFIRM` wirkt wie Tippen, der gewählte Punkt wird also erneut
  angesagt.
- [x] `ControlScheme` anlegen. Die Startansage `HOW_TO_OPEN_MENU_ON_PC` lautet „Screenreader
  jetzt ausschalten, bei NVDA mit NVDA plus Q. Drücke Enter, um das Hauptmenü zu öffnen.“
- [x] Menü-Hilfetexte mit Tastenfassung je `ControlScheme`:
  - `SpokenMenu`: `HOW_TO_CHOOSE` und `HOW_TO_CHOOSE_AND_REPEAT`, zum Beispiel „Wähle mit Pfeil
    links und rechts, bestätige mit Enter, I wiederholt.“
  - `SpokenOptions`: `hintFor`, `HOW_TO_SWITCH`, `HOW_TO_TOGGLE`, `HOW_TO_CHANGE_VOLUME`,
    `howToReturnTo`, zum Beispiel „Pfeil hoch für lauter, Pfeil runter für leiser.“ und
    „Escape geht zurück.“
  - `SpokenRandomSetup`, `SpokenHighscore`, `SpokenStatistics` (Hinweis zum Weitermachen),
    `LevelBriefing` (Hinweis zum Starten).
  - Die Screen-Klassen bekommen das `ControlScheme` über den Konstruktor aus `PlayGame`.
- [x] `KeyCodes.keyOf(String code)` und `KeyboardInput` in `infrastructure/keyboard` anlegen:
  - Listener auf `window` für `keydown`, `keyup` und `blur`
  - `preventDefault` für Pfeiltasten und Leertaste
  - `event.repeat` wird weitergereicht
- [x] `StartPage.onStart`: Am PC wird `OrientationPermission.request` übersprungen.
  `LurkingFear` bindet am PC `KeyboardInput` an, `TouchInput` und `BackNavigationGuard` nur auf
  Handys.
- [x] `docs/design.md`: Neuer Abschnitt „Steuerung am PC“ mit der Erkennung, der Startansage und
  der Tastenbelegung für die Menüs.

**Automatisierte Verifikation**:
- [x] `DialMenuTest`: `canStep` ist am Rand falsch und in der Mitte wahr, ebenso ohne Auswahl
  falsch.
- [x] `HeldKeysTest`: Ein erneuter Druck ohne Loslassen ist kein neuer Druck. `releaseAll`
  leert alles.
- [x] `KeyboardHeadingTest`: `turnBy(30)` von 350° ergibt 20°.
- [x] `KeyboardControlsTest`: Die Tabelle für die Menükontexte stimmt, auch dass
  Wiederholungen verworfen werden.
- [x] `PcPlayGameTest`:
  - Die Startansage nennt NVDA und Enter.
  - Enter öffnet das Hauptmenü.
  - Ausgangspunkt ist „Storymodus“. Pfeil rechts wählt nach einem Frame „Zufallsmodus“, mit
    `MENU_SELECT`-Klang.
  - Pfeil links zweimal: Zuerst wird „Tutorial“ gewählt. Der zweite Druck dreht nicht weiter
    und sagt „Tutorial“ erneut an.
  - Escape auf dem Startbildschirm tut nichts. Escape auf dem Ergebnisbildschirm wirkt wie
    Enter.
  - Enter auf „Optionen“ öffnet die Optionen.
  - Pfeil hoch auf „Musik“ macht sie lauter.
  - Escape führt zurück ins Hauptmenü.
  - Escape im Highscore und im Zufallsmenü springt zurück.
  - Escape und Enter im Briefing starten die Runde.
  - Escape im Hauptmenü sagt „Hauptmenü“ an.
- [x] `PlatformDetectionTest`: Windows-Chrome ergibt `PC`, iPadOS-Safari (Macintosh, 5
  Touchpunkte) ergibt `IPHONE`, Android-Chrome ergibt `ANDROID`, macOS-Safari ohne Touchpunkte
  ergibt `PC`.
- [x] `KeyCodesTest`: `KeyW` ergibt `W`, `ShiftRight` ergibt `SHIFT`, `F5` ergibt nichts.
- [x] Ein Test über alle Menüansagen mit `ControlScheme.KEYBOARD` stellt sicher, dass kein
  „wisch“, „tipp“ und „Finger“ vorkommt.
- [x] Die bestehenden Tests mit iPhone und Android bleiben grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [x] Am PC in Chrome: „Spiel starten“, die Startansage ertönt, es kommt keine
  Lagesensor-Meldung. Enter öffnet das Hauptmenü, die Pfeiltasten wählen Punkte mit Klang und
  Gleitbewegung. Optionen ändern sich mit Pfeil hoch und runter. Escape springt zurück. Die
  Seite scrollt nicht.

### Phase 2: Runde per Tastatur

Abhängigkeiten: Phase 1

Mit der Tastatur kann man in der Runde drehen, laufen, schießen, nachladen, die Waffe wechseln,
den Status abfragen und pausieren. Escape in der Pause setzt das Spiel fort.

**Aufgaben**:
- [x] `HeldKeys.turn()` und `HeldKeys.walkDirection()` test-getrieben ergänzen. Ist nur eine
  Taste gedrückt, gilt deren Richtung. Sind beide gedrückt, gilt die zuletzt gedrückte. Wird
  sie losgelassen, gilt wieder die andere.
- [x] `TurnSpeed` test-getrieben anlegen: Grenzen 45 und 180, Schritt 15, `standard()` ist 90,
  `fast()` das Dreifache, `angleAfter(Milliseconds, fast)`.
- [x] `KeyboardHeading.turn(Turn, Angle)` ergänzen.
- [x] `KeyboardControls`, Kontexte `ROUND` und `PAUSE`:
  - In `ROUND` ergibt die Leertaste `SHOOT`, R ergibt `RELOAD`, C ergibt `SWITCH_WEAPON`, I
    ergibt `INFORM` und Escape ergibt `PAUSE`.
  - In `PAUSE` ergeben Enter und Leertaste `CONFIRM`, Escape ergibt `BACK` (also weiter), I
    ergibt `INFORM` und die Pfeile links und rechts ergeben `STEP_*`.
  - Pfeil hoch und runter erzeugen in der Runde keinen Befehl, weil sie über `HeldKeys`
    wirken.
- [x] `PlayGame`:
  - `SHOOT`, `RELOAD` und `SWITCH_WEAPON` rufen dieselben Aktionen auf wie die Wischgesten.
  - `PAUSE` ruft `pause()` auf, `BACK` im Pausemenü ruft `resumeRound()` auf.
  - Laufen: Drücken oder Loslassen von Pfeil hoch oder runter in `IN_ROUND` setzt
    `round.startWalking(roundNow(), direction)` oder `round.stopWalking()` auf Grundlage von
    `HeldKeys.walkDirection()`, wenn `round.allowsWalking()`.
  - Werden in der Runde alle Tasten losgelassen (`onKeysReleased`), stoppt das Laufen.
  - Nach `resumeRound` startet das Laufen erst mit einem neuen Druck, wie beim Touch-Weg.
- [x] `PlayGame.onFrame` in `IN_ROUND`, wenn die Tastatur genutzt wird: Vor `advanceRound()`
  dreht `keyboardHeading.turn(turn, turnSpeed.angleAfter(sinceLastFrame,
  heldKeys.isHeld(SHIFT)))`. Den Zeitpunkt des letzten Frames liefert `clock`. Beim Eintritt in
  die Runde und nach der Pause wird er neu gesetzt, damit es keinen Sprung gibt.
  `turnSpeed` kommt in dieser Phase noch aus `TurnSpeed.standard()`.
- [x] Hilfetexte mit Tastenfassung:
  - `SpokenControls.GESTURES` und `WALKING` bekommen eine Tastenfassung, zum Beispiel
    „Leertaste schießt, R lädt nach, C wechselt die Waffe, I sagt den Status an, Escape
    pausiert. Pfeil links und rechts drehen, mit Umschalt schneller. Pfeil hoch läuft vorwärts,
    Pfeil runter rückwärts.“
  - Dazu die Tutorial- und Level-Ansagen in `LevelBriefing` und in `PlayGame.describeRound`.
  - `SpokenPause` bekommt die Hinweise ohne Karte, zum Beispiel „Escape spielt weiter.“
- [x] `docs/design.md`, Abschnitt „Steuerung am PC“: um die Runde und das Drehtempo ergänzen.

**Automatisierte Verifikation**:
- [x] `HeldKeysTest`: Die zuletzt gedrückte Richtung gewinnt, beim Loslassen gilt die andere.
- [x] `TurnSpeedTest`: Die Grenzen halten, `fast` ist 270 bei 90, `angleAfter(500 ms)` ergibt
  45°.
- [x] `KeyboardControlsTest`: Die Tabelle für `ROUND` und `PAUSE` stimmt, Wiederholungen der
  Leertaste werden verworfen.
- [x] `PcPlayGameTest`:
  - Im Tutorial: Pfeil rechts eine halbe Sekunde lang gedrückt dreht um 45°, mit Umschalt um
    135°.
  - Die Leertaste schießt einmal, eine Wiederholung schießt nicht.
  - R lädt nach, C wechselt die Waffe.
  - Im Story-Level 1: Pfeil hoch gehalten ändert die Position, beim Loslassen bleibt sie
    stehen. Pfeil runter läuft rückwärts.
  - Escape pausiert, Escape im Pausemenü setzt fort.
  - `onKeysReleased` stoppt Laufen und Drehen.
  - I sagt den Status an.
- [x] Ein Test über die Runden- und Tutorialansagen mit `ControlScheme.KEYBOARD` stellt sicher,
  dass keine Gestenwörter vorkommen.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [x] Am PC Tutorial und Story-Level 1 spielen:
  - Drehen fühlt sich gleichmäßig an, mit Umschalt spürbar schneller.
  - Zielhilfe und Richtungsklang folgen dem Drehen.
  - Laufen und Schießen gleichzeitig funktioniert.
  - Wechselt man mitten im Laufen per Alt+Tab das Fenster, bleibt man stehen.

### Phase 3: Karte und Umgebung in der Pause

Abhängigkeiten: Phase 2

Am PC lässt sich die Karte in der Pause mit WASD verschieben und mit Pfeil hoch und runter
zoomen. U sagt die Umgebung an.

**Aufgaben**:
- [x] `MapView.shifted(rightMeters, aheadMeters, bounds)` und
  `MapView.zoomed(tilesAcrossDelta, bounds)` test-getrieben ergänzen. Der Zoom wird auf 3 bis 10
  Kacheln geklemmt und bleibt um die Mitte, die Mitte wird auf die Grenzen geklemmt.
- [x] `PauseScreen.shift(...)` und `PauseScreen.zoom(...)`: zeichnen neu und spielen
  `zoomSoundTowards`. Ohne Karte tun sie nichts.
- [x] `KeyboardControls` in `PAUSE`: U ergibt `DESCRIBE_SURROUNDINGS`. W, A, S, D und Pfeil
  hoch und runter erzeugen keinen Befehl, weil sie über `HeldKeys` wirken.
- [x] `HeldKeys`: `mapShift()` gibt den Rechts- und Vorwärtsanteil aus W, A, S, D zurück, jeweils
  −1, 0 oder 1. `zoomDirection()` gibt `Optional` mit hinein oder heraus aus Pfeil hoch und
  runter zurück.
- [x] `PlayGame.onFrame` in `PAUSED`, wenn die Tastatur genutzt wird:
  - Verschieben um `tilesAcross × Sekunden` Meter.
  - Zoomen um `3,5 × Sekunden` Kacheln. Pfeil hoch verringert `tilesAcross`, die Karte zoomt
    also hinein.
  - Der Zeitpunkt des letzten Frames wird beim Öffnen der Pause neu gesetzt.
- [x] `PlayGame`: `DESCRIBE_SURROUNDINGS` ruft `pauseScreen.describeSurroundings(...)` auf.
- [x] `SpokenPause`: Die Hinweise mit Karte bekommen eine Tastenfassung, zum Beispiel „W, A, S
  und D verschieben die Karte, Pfeil hoch und runter zoomen, U sagt die Umgebung an.“
- [x] `docs/design.md`, Abschnitt „Steuerung am PC“: um die Karte ergänzen.

**Automatisierte Verifikation**:
- [x] `MapViewTest`:
  - `shifted` verschiebt um Meter und klemmt an den Grenzen.
  - `zoomed(-10)` bleibt bei 3 Kacheln, `zoomed(+10)` bei 10 Kacheln.
- [x] `HeldKeysTest`: `mapShift` mit W und D zugleich ergibt (1, 1), mit A und D zugleich
  (0, 0).
- [x] `PcPlayGameTest`:
  - In der Pause von Level 1 verschiebt D, eine Sekunde gehalten, die Kartenmitte um 5 m
    nach rechts.
  - Pfeil hoch, eine Sekunde gehalten, verringert die Kacheln von 5 auf 3. Dabei erklingen
    `MAP_ZOOM_IN`-Klänge.
  - U sagt die Umgebung an.
- [x] Ein Test über die Pauseansagen mit `ControlScheme.KEYBOARD` stellt sicher, dass keine
  Gestenwörter vorkommen.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [x] Am PC in der Pause von Level 1: Die Karte gleitet mit WASD gleichmäßig, Zoom und
  Zoomklang passen, U sagt die Umgebung an.

### Phase 4: Drehtempo in den Optionen

Abhängigkeiten: Phase 2

Das Drehtempo lässt sich am PC in den Optionen einstellen und wird gespeichert.

**Aufgaben**:
- [x] `GameSettings`: Feld `turnSpeed` mit `TurnSpeed.standard()` als Standard und
  `withTurnSpeed(TurnSpeed)` ergänzen. Alle `with…`-Methoden und Aufrufer anpassen.
- [x] `OptionsItem.TURN_SPEED` zwischen `DIRECTIONS` und `VIBRATION` einfügen. `isOfferedOn`
  zeigt ihn nur, wenn `platform.usesKeyboard()`. `channel()` liefert für ihn nichts.
- [x] `OptionsScreen`:
  - `RAISE` ergibt `turnSpeed.faster()`, `LOWER` ergibt `slower()`, `CONFIRM` ergibt
    `standard()`.
  - An der Grenze kommt eine Grenzansage wie beim Sprechtempo.
  - Jede Änderung spielt den `MENU_SELECT`-Klang.
  - Der Getter `turnSpeed()` kommt dazu.
- [x] `SpokenOptions`:
  - `stateOf(TURN_SPEED)` lautet „Drehtempo 90 Grad pro Sekunde, schnell 270.“
  - `hintFor(TURN_SPEED)` lautet „Pfeil hoch für schneller, Pfeil runter für langsamer, Enter
    setzt auf 90 zurück.“
  - Die Grenzansagen lauten „Schneller geht es nicht.“ und „Langsamer geht es nicht.“, im Stil
    der vorhandenen `fasterLimit` und `slowerLimit`.
- [x] `ShownOptions.buttonOf(TURN_SPEED, …)` zeigt zum Beispiel „Drehtempo 90°/s“.
- [x] `PlayGame.onFrame` nutzt `options.turnSpeed()` statt `TurnSpeed.standard()`.
- [x] `SettingsFormat`: Das Feld `turn` speichert die Grad pro Sekunde. Fehlt es oder ist es
  ungültig, gilt der Standard.
- [x] `docs/design.md`, Abschnitt „Steuerung am PC“: das Drehtempo in den Optionen ergänzen.
- [x] `docs/notes.txt`: „PC-Modus einbauen, …“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `OptionsItemTest`: Am PC enthält die Liste `TURN_SPEED` und nicht `VIBRATION`. Auf
  Android enthält sie `VIBRATION` und nicht `TURN_SPEED`. Auf dem iPhone fehlen beide.
- [x] `GameSettingsTest`: Standard ist 90, `withTurnSpeed` ändert nur das Drehtempo.
- [x] `SettingsFormatTest`: Hin und zurück mit 120 klappt. Alte Einstellungen ohne `turn`
  ergeben 90.
- [x] `PcPlayGameTest`:
  - In den Optionen auf „Drehtempo“ macht Pfeil hoch daraus 105, mit der Ansage
    „Drehtempo 105 Grad pro Sekunde, schnell 315.“
  - Enter setzt auf 90 zurück.
  - In der Runde dreht Pfeil rechts bei 180 in einer halben Sekunde um 90°.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [x] Am PC das Drehtempo auf 45 stellen und eine Runde spielen: Drehen ist spürbar langsamer.
  Nach einem Neuladen ist der Wert noch da.

## Notizen zur Umsetzung

- Escape und „Zurück“ setzen am PC die Tastatur-Blickrichtung auf den Punkt zurück, an dem das
  Untermenü geöffnet wurde (`KeyboardHeading.faceAgain`). So landet man im Hauptmenü wieder auf
  „Optionen“, „Highscore“ oder „Zufallsmodus“ und nicht auf einem leeren Bereich. Ebenso setzt
  „Weiter“ in der Pause die Blickrichtung von vor der Pause wieder her.
- Ein Pfeildruck im Drehmenü wertet die neue Auswahl sofort aus und nicht erst im nächsten
  Frame. Zwei schnelle Drücke zwischen zwei Frames können so nicht über den Rand hinaus führen.
- `HeldKeys.zoomDirection()` liefert `ZoomDirection`, `mapShift()` den neuen Wert `MapShift`.
  `TurnSpeed.fast()` heißt `fastDegreesPerSecond()`, weil 270 kein gültiges Drehtempo ist.
- `KeyboardInput` ignoriert Tasten mit Strg, Alt oder Meta, damit etwa Strg+R weiter neu lädt.
  `preventDefault` gilt für alle belegten Tasten, und beim Start wird der Fokus vom
  Startknopf genommen, damit Enter ihn nicht erneut auslöst. `NumpadEnter` zählt als Enter.
- Die Grenzansagen des Drehtempos lauten wörtlich „Schneller geht es nicht.“ und „Langsamer
  geht es nicht.“
- Am PC nennt das Tutorial „dreh dich mit Pfeil links und rechts dorthin“ statt „mit dem
  Handy“. Die Laufhilfe nennt am PC auch das Drehen, weil Level 1 sonst nichts dazu sagt.
- Der Kartentest nutzt W und D für 0,2 Sekunden, weil die erkundete Karte im Tutorial nur
  wenige Kacheln groß ist und die Mitte sonst an ihrem Rand hängen bleibt.
- Der Introtext in `index.html` spricht weiter vom Handy und vom Lagesensor. Er wird nicht
  vorgelesen und blieb unverändert.

## Verweise

- `docs/notes.txt`: „PC-Modus einbauen, damit man das Spiel auch auf dem PC mit Tastatur
  spielen kann.“
- `docs/design.md`: Abschnitte zu Gesten, Drehmenüs und „Informationen per Wisch nach oben“
- MDN `KeyboardEvent.code`: https://developer.mozilla.org/docs/Web/API/KeyboardEvent/code
- MDN `KeyboardEvent.repeat`: https://developer.mozilla.org/docs/Web/API/KeyboardEvent/repeat
- iPadOS meldet sich als Macintosh: https://developer.apple.com/forums/thread/119186
