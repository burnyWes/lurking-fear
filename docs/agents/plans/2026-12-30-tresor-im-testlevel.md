---
date: 2026-12-30T20:17:31+00:00
git_commit: 6105bbf3bcf1a01710da35275f51e1487f7f3120
branch: main
story: LF-045
topic: "Tresor-Rätsel in einem winzigen Testlevel, erreichbar über Spiel laden"
tags: [plan, story, round, safe, puzzle, touch, gesture, keyboard, sound, page, docs]
status: ready
---

# PLAN: LF-045 — Tresor im Testlevel

Das erste Rätsel des Spiels: ein Tresor, den man nach Gehör knackt. Er steht in einem
winzigen Testlevel ohne Gegner, das nur über „Spiel laden“ erreichbar ist. Der Tresor
pingt wie der Ausgang. Wer ihn betritt, öffnet einen eigenen Screen, in dem das Spiel
stillsteht. Dort dreht man mit zwei Fingern an einem Zahlenrad. Erst nach dem Öffnen
pingt der Ausgang. Grundlage sind die Grill-Sitzung und das Planungsgespräch vom
30.12.2026. Die weiteren Ideen daraus (Story-Felder, Trigger, Flächen, Hund-Boss) stehen
in `docs/notes.txt` und sind nicht Teil dieses Plans.

## Akzeptanzkriterien

**Testlevel**
- Das Passwort ↓ ↓ ↑ ↑ in „Spiel laden“ öffnet das Briefing des Testlevels. Kein
  anderes Level führt dorthin, und es führt zu keinem anderen Level.
- Die Karte ist winzig und hat keine Gegner: Start `P`, Tresor `T` und Ausgang `E`. Sie
  ist in `docs/levels/safe-test.md` gezeichnet.
- Das Briefing hat den Titel „Testlevel“ und den Untertitel „Der Tresor“. Der Text
  lautet: „Irgendwo in diesem Raum steht ein Tresor. Er pingt alle drei Sekunden.“
  Danach folgt die Anleitung zum Laufen wie in Level 1. Gezeigt wird das Passwort.
- Am Ende stehen „Testlevel geschafft.“ in der Ansage und „Level geschafft“ in der
  Anzeige, danach öffnet sich das Ergebnismenü. „Erneut versuchen“ startet das
  Testlevel neu und würfelt dabei eine neue Kombination.

**Zielkette**
- Zuerst pingt der Tresor mit `Sound.EXIT_PING`, beim Start sofort und dann alle 3 s,
  dumpf hinter Wänden, genau wie heute der Ausgang. Der Ausgang ist stumm, und wer ihn
  betritt, löst nichts aus.
- Wer das Tresorfeld betritt, öffnet den Tresor-Screen. Wer schon auf dem Feld steht,
  etwa nach dem Verlassen des Screens, öffnet ihn erst wieder, nachdem er das Feld
  verlassen und erneut betreten hat.
- Ist der Tresor offen, pingt der Ausgang sofort und dann alle 3 s. Das Tresorfeld ist
  danach ein gewöhnlicher Boden.
- Level 1, Level 2 und der Zufallsmodus verhalten sich unverändert, denn ihre Kette hat
  nur ein Glied, den Ausgang.

**Tresor-Screen**
- Beim Öffnen steht das Spiel still: Die Rundenzeit hält an, das Laufen endet, Summen
  und Raumklänge verstummen, und die Musik ist gedämpft wie in der Pause.
- Eingangsansage: „Ein Tresor. Dreh mit zwei Fingern am Rad. Dreh zurück, um eine Zahl
  festzulegen. Drei Zahlen öffnen ihn. Wische nach unten, um zu gehen.“ Am PC heißt es
  statt „Dreh mit zwei Fingern“ „Dreh mit Pfeil links und rechts“ und statt „Wische nach
  unten“ „Drücke Pfeil runter“. Der Text verrät nicht, dass die gesuchte Zahl anders
  klingt.
- Das Rad hat 40 Zahlen von 0 bis 39 und steht beim Öffnen auf 0. Es läuft im Kreis,
  nach 39 kommt 0.
- Jede Zahl, die man überdreht oder erreicht, tickt (`SAFE_TICK`). Ist sie die gesuchte
  Zahl des aktuellen Schritts, erklingt stattdessen das Klonk (`SAFE_CLUNK`), egal aus
  welcher Richtung man kommt. Auf Android vibriert das Gerät beim Klonk 30 ms lang.
- Eine Zahl ist festgelegt, sobald man mindestens zwei Zahlen gegen die bisherige
  Richtung zurückdreht. Festgelegt wird die Zahl, an der man umgekehrt hat, und es
  erklingt das Einrasten (`SAFE_LOCK`). Die erste Bewegung nach dem Öffnen oder nach
  einem Festlegen setzt nur die Richtung und legt nichts fest.
- Nach der dritten festgelegten Zahl wird geprüft:
  - Ist die Kombination falsch, rattert es (`SAFE_RATTLE`). Das Rad steht wieder auf
    0, keine Zahl ist mehr festgelegt, und man bleibt im Screen.
  - Ist sie richtig, erklingt das Öffnen (`SAFE_OPEN`) und danach „Der Tresor ist offen.
    Darin liegt ein Schlüssel.“ Erst wenn die Ansage verklungen ist, läuft die Runde mit
    dem „vorne“ von vor dem Tresor weiter, und der Ausgang pingt.
- Die Kombination aus drei Zahlen wird bei jedem Rundenstart neu gewürfelt. Sie bleibt
  gleich, wenn man den Screen verlässt und zurückkommt. Die erste Zahl liegt mindestens
  drei Zahlen von 0 entfernt, jede weitere mindestens drei von der vorigen, im Kreis
  gemessen.
- Gesten im Tresor:
  - Wisch nach oben: „Tresor. Zahl 2 von 3.“ (die Zahl, die als Nächstes festgelegt
    wird) und dann die Eingangsansage ohne „Ein Tresor.“
  - Wisch nach unten: verlassen. Es erklingt `MENU_CLOSE`, das Rad springt auf 0, die
    festgelegten Zahlen verfallen, und die Runde läuft sofort weiter, mit dem „vorne“
    von vor dem Tresor.
  - Tippen mit zwei Fingern: Pause. „Weiter“ führt zurück in den Tresor, mit
    unveränderter Radstellung, und sagt „Tresor.“ an.
  - Tippen und Wisch nach links oder rechts bewirken nichts.
- Am PC: Pfeil links dreht um eine Zahl gegen den Uhrzeigersinn, Pfeil rechts im
  Uhrzeigersinn. Gedrückthalten wiederholt. Pfeil runter verlässt den Tresor, `I`
  informiert, Escape pausiert.
- Darstellung: ein Rad im Schatten ohne Zahlen, mit einem Strich, der bei Radstellung 0
  auf 12 Uhr steht und sich mitdreht, darunter drei Kerben, von denen sich je
  festgelegter Zahl eine füllt. Beide Farbschemata (normal und invertiert) werden
  unterstützt.

```
┌──────────────────────┐
│        Tresor        │
│                      │
│        ╭──┃──╮       │   Rad im Schatten,
│       │       │      │   nur der Strich dreht sich mit
│        ╰─────╯       │
│                      │
│       ●   ●   ○      │   zwei Zahlen festgelegt
└──────────────────────┘
```

**Rotor**
- Zwei Finger auf dem Bildschirm drehen das Rad: Je 6° Drehung der Verbindungslinie
  zwischen den Fingern dreht es um eine Zahl, im Uhrzeigersinn auch im Uhrzeigersinn.
  Reste unter 6° werden mitgezählt und gehen nicht verloren.
- Umgreifen, also Finger heben und neu aufsetzen, dreht das Rad nicht.
- Ein Tippen mit zwei Fingern (unter 400 ms, höchstens 20 px Weg) pausiert weiterhin.

## Wesentliche Entscheidungen und Abwägungen

1. **`Safe` als Domänenobjekt mit der ganzen Regel:** Kombination, Radstellung,
   Drehrichtung, Rest der Fingerdrehung, festgelegte Zahlen und die Prüfung liegen in
   `Safe`. Sein einziger Eingang ist `turn(Angle)`, er liefert die Klänge als
   `List<SoundCue>`.
   - Warum: Die Regel lässt sich rein und test-getrieben entwickeln, und Tastatur und
     Finger nutzen denselben Eingang. Eine Taste entspricht 6°.
   - Auswirkung: `SafeScreen` in `application` orchestriert nur, nach dem Muster von
     `PasswordScreen`.
2. **Zielkette in `RoundRules` und `Round`:** `RoundRules` trägt statt
   `Optional<Tile> exit` die Kette `Goals`. Sie besteht aus einem optionalen Tresor und
   dem optionalen Ausgang. `Round` pingt das aktuelle Ziel, bemerkt das Betreten des
   Tresorfelds als Übergang und hält den `Safe` über die ganze Runde.
   - Warum: Das ist der kleinste Schnitt der späteren Ereignisfelder, und die
     Kombination überlebt so ein Verlassen des Screens.
   - Auswirkung: `RoundRules.story`, `random` und `walkingToTheExit` bauen eine Kette
     aus nur dem Ausgang. `ExploredMap` bekommt weiterhin den Ausgang.
3. **`PlayGame` erfährt vom Tresor über `Round.safeReached()`**, so wie heute über
   `statisticsDue`. Die Methode meldet einen neuen Übergang genau einmal. Neue Phasen
   sind `IN_SAFE` und `SAFE_OPENED`. Die zweite wartet in `onFrame`, bis
   `Speaker.isSpeaking()` falsch ist.
   - Warum: Das bleibt nah an den bestehenden Phasen. `isSpeaking` wird bereits von
     `EdgeHint` verwendet.
   - Auswirkung: Die Pause muss wissen, wohin „Weiter“ führt. Sie bekommt ein
     `PauseOrigin` mit `ROUND` und `SAFE`, nach dem Muster von `OptionsOrigin`.
4. **`StoryLevel.SAFE_TEST` mit Titel statt Nummer:** `StoryLevel` bekommt `title()`
   („Level 1“, „Level 2“, „Testlevel“). Briefing und `SpokenStatistics` verwenden den
   Titel statt `"Level " + number()`. `next()` ist für `SAFE_TEST` leer.
   - Warum: Das Testlevel ist kein nummeriertes Level der Folge.
   - Auswirkung: `number()` wird zu `title()`, wo es nur der Anzeige dient. Die Ansage
     „um Level 2 zu starten“ nutzt den Titel des nächsten Levels.
5. **Drehung als neues `TouchOutcome.Rotated(Angle turned)`:** `TouchSession.pinch`
   misst neben dem Abstand auch den Winkel der Verbindungslinie und meldet beides.
   - Warum: Zwei Finger werden für das Zoomen der Karte schon verfolgt.
   - Auswirkung: `pinch` liefert eine Liste. Die Pause nutzt weiter nur `Pinched`, der
     Tresor nur `Rotated`.
6. **Klänge per Skript:** `audio-sources/safe/build_safe_sounds.py` erzeugt fünf
   Mono-WAVs unter `sounds/safe/`. Tick und Klonk teilen den Anschlag, das Klonk hat
   deutlich mehr Bass und klingt länger nach. In beiden Stimmungen sind sie gleich.
   - Warum: Sofort verfügbar, lizenzfrei, und Tick und Klonk sind exakt aufeinander
     abgestimmt. Eigene Aufnahmen kann der Nutzer später ohne Codeänderung einsetzen.
7. **Darstellung als eigener `Screen`-Typ `SafeView(Angle mark, int locked)`**, als
   Zeichnung auf einer Canvas im Stil von `MapCanvas`.
   - Warum: Das Rad soll Bild sein, nicht Text.
   - Auswirkung: Bis Phase 2 zeigt der Screen eine schlichte `NoticeScreen` („Tresor“,
     „Zahl n von 3“).
8. **Design-Dokument:** Es bekommt einen neuen Abschnitt „Tresor“ und die Messung M6
   „Rotor“. Die veraltete Angabe „Tippen unten in einer laufenden Runde pausiert“ wird
   berichtigt: Pausiert wird mit Tippen mit zwei Fingern (`PlayGame.respondInRound`).

## Ausgangslage

```
Story-Menü ─ Laden ─► PasswordScreen ─► StoryLevel.unlockedBy(password)
                                              │
                                              ▼
                              LevelBriefing (Titel, Text, Passwort)
                                              │ Tippen
                                              ▼
                  Round.story(level)  ◄── RoundRules.story: P, Z, E aus der Karte
                        │
     advance():  laufen → Ausgang betreten? → finish(EXIT_REACHED)
                        └─ sonst: Ausgangs-Ping alle 3 s
                                              │
                                              ▼
                  next() vorhanden? → nächstes Level : Ergebnismenü
```

- `StoryLevel` (`domain/StoryLevel.java`): `ONE`, `TWO`, mit `number()`, `arena()`,
  `next()`, `password()` und `unlockedBy`.
- `TileMark` (`domain/TileMark.java`): `P`, `Z`, `E`. `Arena.drawn` liest die Zeichnung.
- `RoundRules` (`domain/RoundRules.java:17`) trägt `Optional<Tile> exit`. `Round` pingt
  ihn (`exitPingDue`, `domain/Round.java:293`) und beendet die Runde beim Betreten
  (`hasReachedExit`, `reachExit`).
- `PlayGame` (`application/PlayGame.java`) steuert über `Phase` alle Zustände. Die
  Passworteingabe ist das Muster für einen eigenen Screen (`PasswordScreen`,
  `ENTERING_PASSWORD`). Die Pause hält die Runde an (`suspendRound`, `openPause`,
  `resumeRound`).
- `TouchSession` (`domain/TouchSession.java`) verfolgt zwei Finger und meldet `Pinched`.
- Klänge: `Sound`, `SoundFiles`, `Vibration.accompanying`, `Mood.voiceOf`. Erzeugte
  Klänge entstehen per Skript unter `audio-sources/`.

## Zielbild

```
Round.story(SAFE_TEST)
   │  Goals: [Tresor T] → [Ausgang E]
   ▼
advance(): aktuelles Ziel pingt
   │  T betreten (Übergang) ─► safeReached() ─► PlayGame: IN_SAFE
   │                                              │  SafeScreen
   │                                              │  turn(Angle) ─► Safe ─► Klänge
   │                                              │  Wisch runter ─► round.leaveSafe() ─► IN_ROUND
   │                                              │  zwei Finger tippen ─► Pause(SAFE)
   │                                              ▼
   │                                     Safe offen ─► Ansage ─► SAFE_OPENED
   │                                              │  isSpeaking() == false
   │                                              ▼
   │                                     IN_ROUND, Ziel = Ausgang, pingt sofort
   ▼
E betreten ─► EXIT_REACHED ─► „Testlevel geschafft.“ ─► Ergebnismenü
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Safe.java` - neu: Tresor mit `rolled(Randomness)`, `turn(Angle)`, `leave()`,
    `isOpen()`, `locked()`, `mark()`
  - `Combination.java` - neu: drei `DialNumber`, prüft die Abstände im Konstruktor
  - `DialNumber.java` - neu: 0 bis 39, `plus(int)` im Kreis, `stepsTo(DialNumber)`
  - `Goals.java` - neu: Kette aus optionalem Tresorfeld und optionalem Ausgang, mit
    `current()` und `safeOpened()`
  - `Round.java` - Zielkette statt `rules.exit()`, `safeReached()`, `safe()`,
    `leaveSafe()`, `openSafe()`, Ping des aktuellen Ziels
  - `RoundRules.java` - `Goals goals` statt `Optional<Tile> exit`, `story` liest `T`
  - `TileMark.java` - `SAFE('T')`
  - `Arena.java` - `STORY_SAFE_TEST`, `storySafeTest()`
  - `StoryLevel.java` - `SAFE_TEST`, `title()`, Passwort ↓ ↓ ↑ ↑
  - `Sound.java` - `SAFE_TICK`, `SAFE_CLUNK`, `SAFE_LOCK`, `SAFE_RATTLE`, `SAFE_OPEN`
  - `Vibration.java` - `SAFE_CLUNK(30)`, zugeordnet zu `Sound.SAFE_CLUNK`
  - `TouchSession.java` - `pinch` meldet zusätzlich `Rotated`
  - `TouchOutcome.java` - `Rotated(Angle turned)`
  - `SafeView.java` - neu: `Screen` mit Strichwinkel und Zahl der gefüllten Kerben
  - `Screen.java` - `SafeView` in `permits`
- `src/main/java/lurkingfear/game/application`
  - `SafeScreen.java` - neu: öffnen, drehen, beschreiben, Ansagen, Anzeige
  - `SpokenSafe.java` - neu: Texte des Tresors für Touch und PC
  - `PlayGame.java` - Phasen `IN_SAFE` und `SAFE_OPENED`, Pause mit Herkunft
  - `PauseOrigin.java` - neu: `ROUND`, `SAFE`
  - `KeyContext.java`, `KeyCommand.java`, `KeyboardControls.java` - `SAFE`,
    `TURN_DIAL_LEFT`, `TURN_DIAL_RIGHT`, `LEAVE_SAFE`
  - `LevelBriefing.java`, `SpokenStatistics.java` - `SAFE_TEST` und `title()`
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/SoundFiles.java` - Pfade `safe/*.wav`
  - `page/SafeCanvas.java` - neu: zeichnet Rad, Strich und Kerben
  - `page/PageScreen.java` - zeigt `SafeView`
- `audio-sources/safe/build_safe_sounds.py` - neu
- `src/main/webapp/sounds/safe/*.wav` - neu, erzeugt; Eintrag in `CREDITS.txt`
- `docs/levels/safe-test.md` - neu: Karte des Testlevels
- `docs/design.md` - Abschnitt „Tresor“, M6, Berichtigung der Pausegeste

## Umsetzung

### Phase 1: Testlevel und Tresor, spielbar am PC

Abhängigkeiten: keine

Das Testlevel ist über das Passwort erreichbar. Der Tresor pingt, öffnet seinen Screen,
lässt sich per Tastatur knacken, verlassen und pausieren. Danach pingt der Ausgang. Der
Screen zeigt vorerst Text.

**Aufgaben**:
- [x] `DialNumberTest`, `DialNumber`: 0 bis 39, `plus(-1)` von 0 ergibt 39, `stepsTo`
  misst den kürzeren Weg im Kreis.
- [x] `CombinationTest`, `Combination`: genau drei Zahlen, die erste mindestens 3 von 0
  entfernt, jede weitere mindestens 3 von der vorigen. Gewürfelt über `Randomness` mit
  `Combination.rolled(randomness)`, das bei zu nahen Zahlen neu zieht.
- [x] `SafeTest`, `Safe` mit den Fällen:
  - `turn` um 6° tickt einmal, um 18° dreimal. Reste summieren sich, 4° und dann 2°
    ergeben einen Tick.
  - Erreicht oder überdreht man die gesuchte Zahl, kommt das Klonk statt des Ticks, aus
    beiden Richtungen.
  - Eine Umkehr um eine Zahl legt nichts fest, eine um zwei legt die Umkehrzahl fest
    und spielt `SAFE_LOCK`.
  - Drei richtige Zahlen spielen `SAFE_OPEN` und machen `isOpen()` wahr.
  - Eine falsche dritte Zahl spielt `SAFE_RATTLE`, das Rad steht auf 0, `locked()` ist 0.
  - `leave()` setzt Rad und festgelegte Zahlen zurück und behält die Kombination.
  - `mark()` liefert 0° bei 0 und 9° je Zahl (360° / 40).
  - Nach `isOpen()` bewirkt `turn` nichts mehr.
- [x] `Sound`: die fünf Tresorklänge. `Mood.voiceOf` gibt sie in beiden Stimmungen
  unverändert zurück. `Vibration.SAFE_CLUNK(30)` gehört zu `Sound.SAFE_CLUNK`.
- [x] `audio-sources/safe/build_safe_sounds.py`: erzeugt `tick.wav`, `clunk.wav`,
  `lock.wav`, `rattle.wav` und `open.wav` (mono, 44,1 kHz) unter
  `src/main/webapp/sounds/safe/`. `SoundFiles` ordnet sie zu, und `CREDITS.txt` nennt
  sie als selbst synthetisiert.
- [x] `GoalsTest`, `Goals`: Eine Kette nur aus dem Ausgang liefert sofort den Ausgang.
  Eine Kette aus Tresor und Ausgang liefert den Tresor, nach `safeOpened()` den Ausgang.
- [x] `TileMark.SAFE('T')`, einmalig. `RoundRules` ersetzt `exit` durch `goals`, und
  `story` liest `T` mit `tilesMarked`, sodass Levels ohne `T` keinen Tresor haben.
  Bestehende Tests für `RoundRules` und `Round` bleiben unverändert grün.
- [x] `RoundTest` für die Zielkette:
  - Der Tresor pingt beim Start und alle 3 s, der Ausgang nicht.
  - Das Betreten des Tresorfelds meldet `safeReached()` genau einmal. Wer dort bleibt,
    löst nichts erneut aus. Wer hinaus- und wieder hineingeht, löst es erneut aus.
  - Wer den Ausgang vor dem Öffnen betritt, beendet die Runde nicht.
  - Nach `openSafe()` pingt der Ausgang sofort, und das Betreten beendet die Runde mit
    `EXIT_REACHED`.
  - Die Kombination stammt aus der `Randomness` der Runde und bleibt über `leaveSafe()`
    hinweg gleich.
- [x] `Arena.STORY_SAFE_TEST` und `storySafeTest()`, genau wie in
  `docs/levels/safe-test.md` (neu, Form wie `level-1.md`):

  ```
  T000E
  0   0
  P   0
  ```

- [x] `StoryLevel.SAFE_TEST`: `title()` gibt „Testlevel“ zurück, für `ONE` und `TWO`
  „Level 1“ und „Level 2“. `next()` ist leer, und das Passwort ist ↓ ↓ ↑ ↑.
  `StoryLevelTest`: `unlockedBy` findet es, kein `next()` führt zu ihm.
- [x] `LevelBriefing`: `SAFE_TEST` mit dem Titel „Testlevel“, dem Untertitel „Der
  Tresor“ und dem Text aus den Akzeptanzkriterien plus `SpokenControls.walking`.
  `LevelBriefingTest` ergänzen.
- [x] `SpokenStatistics`: Die Story-Zeile und die Ansage des nächsten Levels nutzen
  `title()`. `SpokenStatisticsTest`: „Testlevel geschafft.“, und die Texte für Level 1
  und 2 bleiben unverändert.
- [x] `SpokenSafe`: Eingangsansage, Beschreibung („Tresor. Zahl n von 3.“), „Der Tresor
  ist offen. Darin liegt ein Schlüssel.“, jeweils für Touch und PC über `ControlScheme`.
- [x] `SafeScreen` (Muster `PasswordScreen`): `open(Safe)` zeigt `NoticeScreen("Tresor",
  "Zahl n von 3")` und spricht die Eingangsansage. `turn(Angle)` spielt die Klänge und
  aktualisiert die Anzeige. `describe()` und `announceOpened()`.
- [x] `PlayGame`:
  - Nach `advanceRound` öffnet `round.safeReached()` den Tresor. Dabei wird die Runde
    wie in `suspendRound` angehalten, `roundFront` gemerkt, und die Phase wird `IN_SAFE`.
  - `IN_SAFE`: Wisch nach oben beschreibt, Wisch nach unten ruft `leaveSafe()` auf, und
    die Runde läuft weiter (Klang `MENU_CLOSE`, ohne Ansage „Weiter.“). Tippen mit zwei
    Fingern öffnet die Pause mit `PauseOrigin.SAFE`.
  - Ist der Safe nach einem `turn` offen, folgen `round.openSafe()`, die Ansage, und
    die Phase wird `SAFE_OPENED`. In `onFrame` wird die Runde fortgesetzt, sobald
    `!speaker.isSpeaking()`.
  - Pause: „Weiter“ mit Herkunft `SAFE` kehrt nach `IN_SAFE` zurück und sagt „Tresor.“
    an, mit Herkunft `ROUND` verhält sie sich wie bisher.
- [x] Tastatur: `KeyContext.SAFE`, `KeyCommand.TURN_DIAL_LEFT` und `TURN_DIAL_RIGHT`
  (wiederholen beim Halten), `LEAVE_SAFE` auf Pfeil runter, `I` informiert, Escape
  pausiert. `KeyboardControlsTest` ergänzen.
- [x] `PlayGameTest` und `PcPlayGameTest` mit dem Testlevel:
  - Laden über das Passwort, dann Briefing, dann Runde.
  - Der Spieler erreicht den Tresor, und der Screen öffnet sich mit der Ansage.
  - Mit der Kombination aus `FixedRandomness` knacken, dann folgt die Ansage. Die Runde
    läuft erst nach dem Ende der Ansage weiter (`RecordingSpeaker` meldet das Sprechen),
    und der Ausgang pingt.
  - Wisch nach unten verlässt den Tresor, und die Runde läuft.
  - Pause aus dem Tresor, „Weiter“ führt zurück.
  - Ausgang betreten, „Testlevel geschafft.“, Ergebnismenü.
- [x] `docs/design.md`: Abschnitt „Tresor“ unter „Storymodus“ mit Testlevel, Zielkette,
  Regeln, Gesten, Tastatur und Klängen. Die Pausegeste unter „Pause“ wird auf Tippen
  mit zwei Fingern berichtigt.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, inklusive aller neuen Tests oben.
- [x] `gradlew check -x test` läuft grün, inklusive Architekturtest.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Am PC: Testlevel laden, dem Ping zum Tresor folgen, mit den Pfeiltasten Klonk und
  Einrasten hören, einen Fehlversuch und eine Öffnung durchspielen, verlassen und
  zurückkehren, aus dem Tresor pausieren und dann zum Ausgang gehen.
- [ ] Tick und Klonk sind gut unterscheidbar, ohne dass das Klonk aufdringlich wirkt.

### Phase 2: Das Rad im Schatten

Abhängigkeiten: Phase 1

Der Tresor-Screen zeigt das Rad statt Text.

**Aufgaben**:
- [x] `SafeView(Angle mark, int locked)` als `Screen`, `locked` zwischen 0 und 3, mit
  einem Test für die Grenzen. `Screen` erweitert `permits`.
- [x] `SafeScreen` zeigt `SafeView` statt `NoticeScreen`, nach jedem Drehen, Festlegen
  und Zurücksetzen. `PlayGameTest` prüft über `RecordingDisplay` Strichwinkel und Kerben.
- [x] `infrastructure/page/SafeCanvas.java` zeichnet:
  - ein Rad als Scheibe im Schatten (dunkler Verlauf, keine Ziffern),
  - den Strich vom Mittelpunkt zum Rand, um `mark` im Uhrzeigersinn gedreht,
  - drei Kerben darunter, gefüllt gemäß `locked`.

  Die Farben kommen aus `PageColors`, damit auch das invertierte Schema stimmt.
- [x] `PageScreen` zeigt bei `SafeView` die Überschrift „Tresor“ und die Canvas,
  sonst ist die Canvas verborgen.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Im Browser: Das Rad zeigt keine Zahlen, der Strich dreht sich mit den Pfeiltasten,
  nach 40 Schritten steht er wieder auf 12 Uhr, und die Kerben füllen sich beim
  Festlegen und leeren sich beim Rattern.
- [ ] Mit invertierten Farben ist das Rad ebenso gut zu erkennen.

### Phase 3: Rotor-Geste und Vibration auf dem Handy

Abhängigkeiten: Phase 1

Zwei Finger drehen das Rad. Die Werte werden auf dem iPhone gemessen und nachgestellt.

**Aufgaben**:
- [x] `TouchSessionTest`, `TouchSession`:
  - Zwei Finger, deren Verbindungslinie sich um 12° im Uhrzeigersinn dreht, melden
    `Rotated` mit insgesamt 12°.
  - Ein reines Spreizen meldet `Pinched` und eine Drehung um 0°.
  - Das Aufsetzen eines neuen Fingerpaars dreht nicht.
  - Ein kurzes Tippen mit zwei Fingern bleibt `TWO_FINGER_TAP`.

  Dabei gilt die Bildschirmachse nach unten: Ein positiver Winkel bedeutet Drehung im
  Uhrzeigersinn, wie man es auf dem Display sieht.
- [x] `PlayGame.respondTo`: `Rotated` dreht in `IN_SAFE` das Rad über
  `safeScreen.turn`. In allen anderen Phasen wird es ignoriert. `Pinched` bleibt der
  Pause vorbehalten.
- [x] `PlayGameTest`: Eine Fingerdrehung um 18° im Tresor ergibt drei Ticks, und die
  Vibration beim Klonk kommt über `RecordingHaptics`.
- [x] `docs/design.md`: Messung M6 „Rotor“ unter „Messungen auf dem iPhone“ mit den
  Werten aus der manuellen Verifikation. Falls die Messung andere Werte ergibt,
  Fingergrad pro Zahl und Umkehrschwelle in `Safe` nachstellen.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Auf dem iPhone ohne VoiceOver: Mit zwei Fingern drehen, jede Zahl tickt
  gleichmäßig, und das Zittern beim Lauschen springt nicht zwischen zwei Zahlen hin und
  her.
- [ ] Eine Umkehr um zwei Zahlen legt zuverlässig fest, versehentliche Umkehrungen
  kommen beim normalen Drehen nicht vor.
- [ ] Umgreifen dreht das Rad nicht, und Tippen mit zwei Fingern pausiert.
- [ ] Ein Durchgang vom Laden bis zum Ausgang gelingt nur über Touch.
- [ ] Auf Android vibriert das Klonk spürbar.

## Notizen zur Umsetzung

- `RoundRules` behält `Optional<Tile> exit` und bekommt zusätzlich `Optional<Tile> safe`.
  `Round` baut daraus die `Goals`. Ein zweiter Konstruktor ohne `safe` hält die
  bestehenden Aufrufer und Tests unverändert.
- `Combination.rolled` zieht nicht neu, sondern würfelt den Abstand zur vorigen Zahl
  zwischen 3 und 37. So liegt jede Zahl ohne Schleife weit genug entfernt.
- Die Zwischenlösung mit `NoticeScreen` entfiel: `SafeScreen` zeigt von Anfang an
  `SafeView`.
- Statt `SafeCanvas` zeichnet `infrastructure/page/SafeDial` das Rad als SVG im Slot.
  Die Farben kommen als CSS-Variablen (`--wall-shade`, `--surface`, `--ink`,
  `--accent`), so stimmen beide Farbschemata ohne eigene Canvas und ohne Neuzeichnen
  bei Größenänderung.
- Die dritte Zahl spielt nur `SAFE_OPEN` oder `SAFE_RATTLE`, ohne vorheriges
  `SAFE_LOCK`.
- Nach dem ersten Test am PC (30.12.2026): Das Einrasten erst nach zwei Zahlen zurück
  irritierte. Jetzt legt schon der erste Schritt in die andere Richtung fest, und die
  dritte Zahl öffnet nach 1 s Stillstehen (`Safe.rest`, aufgerufen in jedem Frame mit
  der Uhrzeit, nicht der angehaltenen Rundenzeit).
- Am Handy kam auf dem Tresor-Screen keine Geste an. Ursache: Der Lauf-Finger setzte
  auf einem Element auf, das beim Wechsel zum Tresor ersetzt wurde. iOS schickt das
  Loslassen an das entfernte Element, es erreicht `#surface` nie, und das Spiel hielt
  den Finger für gedrückt. Abhilfe: `#surface * { pointer-events: none; }` und
  `TouchInput` bricht Finger ab, die beim nächsten Aufsetzen nicht mehr auf dem
  Bildschirm liegen.
- `TouchSession` meldet `Rotated` auch ohne Kartenrahmen, `Pinched` weiterhin nur auf
  der Karte.
- `SafeTest` prüft die Radstellung über das paketinterne `Safe.dial()`.
- M6 „Rotor“ steht mit den vorläufigen Werten in `docs/design.md`. Die Messwerte folgen
  nach der manuellen Prüfung auf dem iPhone.

## Verweise

- Grill-Sitzung und Planungsgespräch vom 30.12.2026, Ergebnisse in `docs/notes.txt`
- `docs/agents/plans/2026-12-30-neues-spiel-und-spiel-laden.md` (Passwörter)
- `docs/agents/plans/2026-12-27-storymodus-level-1.md` (Ausgang, Laufen)
- `application/PasswordScreen.java` (Muster eines eigenen Screens)
- `domain/TouchSession.java` (Verfolgung zweier Finger)
- `audio-sources/dog/build_dog_sounds.py` (Muster für erzeugte Klänge)
