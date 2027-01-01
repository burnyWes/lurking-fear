---
date: 2027-01-01T13:07:12+00:00
git_commit: 1a2f7a2bce103c3cb11c80ec4db709fbce9eacb5
branch: main
story: LF-048
topic: "Ereignisfelder: Zielkette mit sprechenden Feldern und wiederholende Hinweisfelder"
tags: [plan, story, round, goals, arena, speech, pause, map, keyboard, docs]
status: ready
---

# PLAN: LF-048 — Ereignisfelder

Story-Level bekommen Felder aus Kacheln, die sprechen, wenn man sie betritt. Es gibt
Kettenfelder, die einmal sprechen und das Ziel weitersetzen, pingend oder still, und
Hinweisfelder, die ihren Text wiederholen, solange man darauf steht. Die heutige feste
Reihenfolge Tresor, dann Ausgang wird zu einer allgemeinen Zielkette je Level. Erprobt
wird alles in einem neuen Testlevel „Die Felder“. Grundlage ist das Planungsgespräch vom
1.1.2027. Level 3, Trigger-Felder (Klang, Gegner, Bedingung „nach dem Tresor“) und
Rätselfelder sind nicht Teil dieses Plans.

**Erzählperspektive:** Feldtexte stehen immer in der Ich-Form (innerer Monolog),
Startbildschirme immer in der Du-Form (Erzähler).

## Akzeptanzkriterien

**Felder in der Karte**
- Die Ziffern `1` bis `9` in einer Story-Karte (`Arena.drawn`) sind Feldkacheln. Ein
  Feld besteht aus allen Kacheln derselben Ziffer, auch mehreren.
- Jede gezeichnete Ziffer muss in `StoryLevel` als Feld festgelegt sein und umgekehrt.
  Sonst schlägt der Aufbau mit einer Fehlermeldung fehl.

**Zielkette**
- Jedes Story-Level hat eine geordnete Zielkette aus Feldern, Tresor und Ausgang. Level
  1, Level 2 und das Tresor-Testlevel verhalten sich unverändert, ebenso Zufallsmodus,
  Tutorial und Arcade.
- Es pingt nur das aktuelle Glied, und nur wenn es pingt: Tresor, Ausgang und pingende
  Felder. Ist das aktuelle Glied ein stilles Feld, pingt nichts. Beginnt die Kette mit
  einem stillen Feld, herrscht beim Start Ruhe.
- Ein pingendes Feld pingt aus dem Mittelpunkt seiner Kacheln, gedämpft hinter Wänden wie
  heute der Ausgang.
- Betritt man eine Kachel des aktuellen Kettenfeldes, spricht es einmal seinen Text, und
  die Kette rückt weiter. Ein späteres Kettenfeld bleibt stumm, solange es nicht an der
  Reihe ist. Ein erreichtes Kettenfeld spricht nie wieder.
- Das nächste Ziel pingt erst, wenn die Ansage zu Ende ist: dann sofort, danach alle 3 s.
  Unterbricht eine weitere Feldansage die erste, beginnt der Ping nach dem Ende der
  letzten Ansage.

**Hinweisfelder**
- Ein Hinweisfeld gehört nicht zur Kette, pingt nie und ist immer aktiv.
- Beim Betreten spricht es sofort. Solange man darauf steht, spricht es erneut, jeweils
  10 s nach dem Ende der vorigen Ansage.
- Verlässt man es während der Ansage, läuft der Satz zu Ende, danach folgt keine
  Wiederholung. Betritt man es wieder, spricht es sofort erneut.

**Sprache**
- Jede Feldansage unterbricht laufende Sprache und kommt sofort.
- Jeder Feldtext hat eine gruselige und eine niedliche Fassung, je nach Stimmung.

**Letzter Hinweis in der Pause**
- In der Pause wiederholt Wischen nach unten, am PC die Taste `H`, den Text des zuletzt
  gesprochenen Feldes in der aktuellen Stimmung. Gab es in dieser Runde noch keinen,
  kommt „Noch kein Hinweis.“
- In Story-Levels nennt die Pausenbeschreibung (Wischen nach oben oder `I`) die neue
  Geste bzw. Taste.

**Karte und Umgebung**
- Das aktuelle pingende Ziel, also ein pingendes Feld oder der Tresor, blinkt auf der
  Karte in der Pause wie der Ausgang, sobald seine Kacheln erkundet sind, und zwar nur
  die erkundeten Kacheln. Stille Felder und Hinweisfelder erscheinen nie. Der Ausgang
  bleibt wie heute sichtbar, sobald er erkundet ist.
- Die Umgebungsbeschreibung (zwei Finger oder `U`) nennt das aktuelle pingende Ziel,
  wenn es nicht der Ausgang ist: „Ziel vorne rechts, 4 Meter.“ Gemessen wird bis zur
  nächsten erkundeten Kachel des Ziels. Den Ausgang nennt sie wie bisher.

**Testlevel**
- Das Passwort links, links, rechts, rechts in „Spiel laden“ öffnet das Testlevel „Die
  Felder“. Es führt zu keinem anderen Level und ist in `docs/levels/field-test.md`
  gezeichnet.
- Start mit Blick nach Osten. Zielkette: Feld 1 (still), dann Feld 3 (pingend), dann der
  Ausgang. Feld 2 ist ein Hinweisfeld. Es gibt keine Gegner.
- Der Startbildschirm steht in der Du-Form.

## Wesentliche Entscheidungen und Abwägungen

1. **Zielkette ersetzt die feste Reihenfolge in `Goals`:** Die Kette ist eine geordnete
   Liste aus Feldern, Tresor und Ausgang. Nur das aktuelle Glied ist aktiv.
   - Warum: Die Reihenfolge lässt sich an einer Stelle lesen, und kein Feld kann
     übersprungen werden. Das deckt sich mit der Notiz „Zielkette, Ausgang als letztes
     Glied“.
   - Auswirkung: `Goals` nimmt eine Liste von `Goal` entgegen. Level ohne Kette
     (Tutorial, Arcade) haben eine leere Kette. Verzweigte Ziele („drei Sicherungen in
     beliebiger Reihenfolge“) bleiben eine spätere Erweiterung.
2. **Zwei Feldarten:** Kettenfelder (pingend oder still) sprechen einmal und sind nur
   aktiv, wenn sie an der Reihe sind. Hinweisfelder wiederholen, pingen nie und sind
   immer aktiv.
   - Warum: Das hat der Nutzer so festgelegt. Stille Felder findet man zufällig. Das
     Level muss so gebaut sein, dass man nicht daran vorbeikommt, oder das Feld ist
     optional.
   - Auswirkung: `FieldKind` mit `HINT`, `SILENT`, `PINGING`. Ein `HINT`-Feld darf nicht
     in der Kette stehen, ein `SILENT`- oder `PINGING`-Feld muss darin stehen.
3. **Verhalten in der Domäne, Texte in der Anwendung:** `Round` meldet nur die
   Feldnummer, die sprechen soll (`fieldToSpeak`, nach dem Muster von `safeReached`).
   `PlayGame` holt den Text aus `SpokenFields`, spricht ihn und meldet über
   `round.fieldSpoken(now)` das Ende der Ansage, sobald `Speaker.isSpeaking()` falsch
   ist.
   - Warum: Alle deutschen Texte stehen heute in der Anwendungsschicht. Die Domäne lässt
     sich rein mit Nummern testen.
   - Auswirkung: Die Domäne kennt den Zustand „wartet auf das Ende der Ansage“. Pausiert
     man während einer Feldansage, bricht die Pause die Ansage ab. Die Runde erfährt das
     Ende erst nach dem Fortsetzen, wenn „Weiter“ verklungen ist. Das ist gewollt, denn
     während der Pause läuft die Rundenzeit nicht.
4. **Ende der Ansage statt fester Zeit:** Der Ping des nächsten Ziels und die
   Wiederholung des Hinweisfeldes richten sich nach dem Ende der Sprache.
   - Warum: Das hat der Nutzer so festgelegt, damit der Ping nie den Text übertönt und
     zwischen Wiederholungen volle 10 s Ruhe liegen.
   - Auswirkung: Jede Sprache zählt als „noch nicht zu Ende“, auch eine Statusansage,
     die die Feldansage unterbrochen hat. Das ist unkritisch und hält die Regel einfach.
5. **Ping aus dem Mittelpunkt der Feldkacheln:** Ein pingendes Feld aus mehreren Kacheln
   pingt aus dem Mittel seiner Kachelmitten. Dieser Punkt muss auf Boden liegen, sonst
   wird das Level beim Aufbau abgelehnt.
   - Warum: Ein Ort je Ziel, wie beim Ausgang. Bei zwei Kacheln nebeneinander ist das die
     gemeinsame Kante.
   - Auswirkung: `Arena.centerOf(Collection<Tile>)`.
6. **Letzter Hinweis als Feldnummer:** `PlayGame` merkt sich die Nummer des zuletzt
   gesprochenen Feldes, nicht den Text. Beim Wiederholen wird der Text in der aktuellen
   Stimmung geholt. Beim Start jeder Runde ist der Wert leer.
   - Warum: Die Stimmung lässt sich in der Pause umstellen.
   - Auswirkung: Die Wiederholung ist in allen Modi möglich. Ohne Felder antwortet sie
     immer mit „Noch kein Hinweis.“
7. **Das Kartenziel wird allgemein:** Die Karte zeigt das aktuelle pingende Ziel. Das ist
   auch der Tresor, solange er zu ist.
   - Warum: Die Regel lautet „aktuelles pingendes Ziel“, nicht „nur Felder“.
   - Auswirkung: Der Tresor erscheint künftig auf der Karte. `ExitReading` wird zu
     `TargetReading` und dient für Ausgang und Ziel.
8. **Neues Testlevel `StoryLevel.FIELD_TEST`:** Der Gang hat die Form eines U, es gibt
   also nur einen Weg. Das Tresor-Testlevel bleibt unverändert.
   - Warum: Alle Feldarten lassen sich auf kurzem Weg ausprobieren.
   - Auswirkung: Neuer Enum-Wert samt Karte, Startblickrichtung, Passwort, Startbildschirm
     und Feldtexten.

## Ausgangslage

- `Arena.drawn` (`Arena.java:129`) kennt Boden, Wand und `TileMark` (`P`, `Z`, `E`, `T`).
  Bei Ziffern bricht es ab.
- `Goals` (`Goals.java:5`) kennt nur Tresor und Ausgang in fester Reihenfolge.
- `Round.goalPingDue` (`Round.java:340`) pingt alle 3 s `goals.current()`.
  `Round.openSafe` (`Round.java:223`) setzt das Ziel weiter und pingt sofort.
- `Round` spricht nie von sich aus. Für den Tresor gibt es das Muster `safeReached()`:
  ein einmal abholbares Ereignis, das `PlayGame.advanceRound` (`PlayGame.java:1159`)
  abfragt.
- `Speaker.say` unterbricht laufende Sprache bereits (`SpeechSynthesisSpeaker`), und
  `Speaker.isSpeaking()` gibt es schon.
- In der Pause ist Wischen nach unten frei (`PlayGame.java:632`). Am PC belegt
  `KeyboardControls.inPause` nur `U` zusätzlich zum Menü.
- `ExploredMap` kennt nur den Ausgang (`revealedExit`, `ExploredMap.java:75`) für Karte
  und Umgebungsbeschreibung.

```
Round.advance(now)
  ├─ Laufen → Kachel unter dem Spieler
  ├─ Ausgang offen und erreicht? → Level geschafft
  ├─ Tresor erreicht? → safeReached → PlayGame öffnet den Tresor
  ├─ goalPingDue → Ping an goals.current()
  └─ Gegner, Raumklänge, Herzschlag …
```

## Zielbild

```
StoryLevel.FIELD_TEST
  fields():    1 → SILENT, 2 → HINT, 3 → PINGING
  goalChain(): field(1) → field(3) → EXIT
        │
RoundRules.story  ── löst Kette und Felder mit den Kacheln der Arena auf
        │
Round.advance(now)
  ├─ Laufen
  ├─ Ausgang aktuelles Glied und erreicht? → Level geschafft
  ├─ Tresor erreicht? → safeReached
  ├─ aktuelles Kettenfeld betreten? → Kette rückt weiter,
  │     fieldToSpeak = n, Ping ruht bis zum Ende der Ansage
  ├─ Hinweisfeld betreten oder Wiederholung fällig? → fieldToSpeak = n
  ├─ goalPingDue (nur pingende Glieder, nicht während einer Ansage)
  └─ …

PlayGame.advanceRound
  ├─ round.fieldToSpeak() → SpokenFields.of(level, n, mood) → speaker.say
  │                          lastField = n
  └─ round.awaitsFieldSpeech() && !speaker.isSpeaking() → round.fieldSpoken(now)
        ├─ Kettenfeld: nächstes Ziel pingt sofort, dann alle 3 s
        └─ Hinweisfeld, noch darauf: Wiederholung in 10 s
```

Testlevel „Die Felder“ (Positionierung, Norden oben):

```
  E 0 0 3 3
          0
          0
          0
  P 1 2 0 0
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `FieldNumber.java` - neu: Record mit Wert 1 bis 9, `drawnAs(char)`
  - `FieldKind.java` - neu: `HINT`, `SILENT`, `PINGING`
  - `EventField.java` - neu: Record `(FieldNumber number, FieldKind kind)`, Festlegung in
    `StoryLevel`
  - `ChainLink.java` - neu: sealed, `Field(FieldNumber)`, `Safe`, `Exit`, die Kette, wie
    `StoryLevel` sie nennt
  - `Goal.java` - neu: sealed, `Field(FieldNumber, Set<Tile>, boolean pings)`,
    `Safe(Tile)`, `Exit(Tile)`, aufgelöst mit Kacheln
  - `Goals.java` - Umbau zur Kette: `current()`, `pinging()`, `reach…`, `isSafeAt`,
    `isOpenExitAt`, `safeOpened` bleiben im Verhalten gleich
  - `HintField.java` - neu: Record `(FieldNumber, Set<Tile>)` für Hinweisfelder
  - `Arena.java` - `drawn` liest Ziffern in `Map<FieldNumber, Set<Tile>>`,
    `fieldTiles(FieldNumber)`, `drawnFields()`, `centerOf(Collection<Tile>)`, Karte
    `STORY_FIELD_TEST`, `storyFieldTest()`, `equals`/`hashCode` mit Feldern
  - `StoryLevel.java` - `FIELD_TEST`, `fields()`, `goalChain()`, `startFacing`,
    `password`, `arena`, `next`
  - `RoundRules.java` - `goals` (Liste von `Goal`) und `hints` (Liste von `HintField`)
    statt des Aufbaus aus `exit`/`safe`. `exit` und `safe` bleiben für `ExploredMap` und
    `Safe`. Prüfungen: Ziffern und Festlegungen stimmen überein, Art passt zur
    Kettenzugehörigkeit, Mittelpunkt pingender Felder liegt auf Boden.
  - `Round.java` - Kettenfelder, Hinweisfelder, `fieldToSpeak()`, `awaitsFieldSpeech()`,
    `fieldSpoken(Moment)`, `pingingGoalTiles()`
  - `ExitReading.java` → `TargetReading.java` - Umbenennung
  - `ExploredMap.java` - `picture` und `surroundingsOf` nehmen die Kacheln des
    pingenden Ziels an und zeigen bzw. nennen nur erkundete
  - `MapPicture.java`, `Surroundings.java` - zusätzliches Feld `goal`
  - `Key.java` - `H`
- `src/main/java/lurkingfear/game/application`
  - `SpokenFields.java` - neu: Text je `(StoryLevel, FieldNumber, Mood)`, `NO_HINT_YET`
  - `PlayGame.java` - Feldansagen sprechen, Ende melden, `lastField`, Wiederholung in der
    Pause
  - `PausedMap.java` - trägt die Zielkacheln mit
  - `KeyCommand.java`, `KeyboardControls.java` - `REPEAT_HINT` auf `H` in der Pause
  - `SpokenPause.java` - Geste und Taste in der Pausenbeschreibung, nur in Story-Levels
  - `SpokenSurroundings.java` - „Ziel …“
  - `LevelBriefing.java` - Startbildschirm des Testlevels
- `src/main/java/lurkingfear/game/infrastructure`
  - `keyboard/KeyCodes.java` - `"KeyH"` → `Key.H`
  - `page/MapCanvas.java` - Zielkacheln blinken wie der Ausgang

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Zielkette und Kettenfelder

Abhängigkeiten: keine

Ziffern werden zu Feldern, die feste Reihenfolge wird zur Kette, und Kettenfelder
sprechen einmal. Das Testlevel ist spielbar, noch ohne Feld 2: Die unterste Zeile lautet
`P 1 0 0 0`.

**Aufgaben**:
- [x] Test zuerst: `ArenaTest` – Ziffern werden Feldkacheln (mehrere Kacheln je Ziffer,
  Lesereihenfolge), `fieldTiles`, `drawnFields`, `centerOf` mehrerer Kacheln, `0` und
  Leerzeichen bleiben Boden bzw. Wand.
- [x] `FieldNumber`, `FieldKind`, `EventField`, `ChainLink`, `Goal` anlegen. `Arena.drawn`
  liest Ziffern über `FieldNumber.drawnAs`. `TileMark` bleibt unverändert.
- [x] Test zuerst: `GoalsTest` – leere Kette, Ausgang allein, Tresor dann Ausgang (das
  heutige Verhalten bleibt), stilles Feld ohne Ping, pingendes Feld, `reach` nur für das
  aktuelle Glied, `isOpenExitAt` erst, wenn der Ausgang an der Reihe ist.
- [x] `Goals` zur Kette umbauen, der Konstruktor nimmt `List<Goal>`.
- [x] Test zuerst: `RoundRulesTest` – `story` baut die Kette aus `StoryLevel.goalChain()`.
  Level 1 und 2 haben `[Exit]`, das Tresor-Testlevel hat `[Safe, Exit]`. `random` hat
  `[Exit]`, Tutorial und Arcade haben `[]`. Abgelehnt werden: Ziffer ohne Festlegung,
  Festlegung ohne Ziffer, `HINT` in der Kette, `SILENT`/`PINGING` außerhalb der Kette
  und ein pingendes Feld, dessen Mittelpunkt in einer Wand liegt.
- [x] `RoundRules` um `goals` erweitern und die Prüfungen einbauen.
  `StoryLevel.fields()` und `StoryLevel.goalChain()` für alle Level.
- [x] Test zuerst: `StoryRoundTest` bzw. neuer `FieldRoundTest` mit einer kleinen
  gezeichneten Arena:
  - beim Start kein Ping, wenn das erste Glied still ist
  - Betreten des stillen Feldes → `fieldToSpeak()` liefert die Nummer genau einmal,
    `awaitsFieldSpeech()` ist wahr, kein Ping
  - `fieldSpoken(now)` → Ping des nächsten Ziels sofort, danach alle 3 s
  - pingendes Feld pingt aus dem Mittelpunkt, gedämpft hinter Wänden
  - ein späteres Kettenfeld vor seiner Zeit bleibt stumm
  - erneutes Betreten eines erreichten Feldes bleibt stumm
  - der Ausgang beendet das Level erst als aktuelles Glied
  - `SafeRoundTest` bleibt grün
- [x] `Round` umsetzen: Kettenfelder in `advance` prüfen, `fieldToSpeak`,
  `awaitsFieldSpeech`, `fieldSpoken`. `goalPingDue` pingt nur pingende Glieder und ruht,
  solange eine Ansage läuft. `openSafe` wie bisher.
- [x] `StoryLevel.FIELD_TEST`: Titel „Testlevel“, Blick nach Osten, Passwort `LEFT, LEFT,
  RIGHT, RIGHT`, kein Folgelevel. `Arena.storyFieldTest()` mit
  ```java
  List.of("E0033", "    0", "    0", "    0", "P1000")
  ```
  Felder: 1 `SILENT`, 3 `PINGING`. Kette: `field(1)`, `field(3)`, `EXIT`.
  `StoryLevelTest` und `StoryPasswordTest` ergänzen, etwa „Passwort entsperrt das
  Testlevel“ und „Passwörter sind eindeutig“.
- [x] Test zuerst: `PlayGameTest` – Betreten von Feld 1 sagt den gruseligen Text
  (unterbricht laufende Sprache). In der niedlichen Stimmung kommt die niedliche Fassung.
  Erst wenn der `RecordingSpeaker` nicht mehr spricht, pingt Feld 3. Nach Feld 3 pingt
  der Ausgang. Das Ende der Ansage steuert der Test über das vorhandene
  `RecordingSpeaker.speaking(boolean)`.
- [x] `SpokenFields` anlegen mit den Texten des Testlevels (Ich-Form):
  - Feld 1, gruselig: „Der Boden unter mir knarzt. Irgendwo weiter vorn muss der Weg
    hinausführen. Ich folge dem Piepen.“
  - Feld 1, niedlich: „Unter meinen Füßen knistert Glitzer. Irgendwo weiter vorn muss der
    Weg hinausführen. Ich folge dem Piepen.“
  - Feld 3, gruselig: „Diese Tür ist verschlossen. Ich muss zum Fahrstuhl am Ende des
    Gangs.“
  - Feld 3, niedlich: „Diese Tür ist mit Regenbogenband zugeklebt. Ich muss zum
    Fahrstuhl am Ende des Gangs.“
- [x] `PlayGame.advanceRound`: zuerst, wenn `round.awaitsFieldSpeech()` und
  `!speaker.isSpeaking()`, dann `round.fieldSpoken(roundNow())`. Erst danach
  `round.advance` und `round.fieldToSpeak()` abholen und den Text sprechen. Diese
  Reihenfolge stellt sicher, dass das Ende frühestens im nächsten Frame erkannt wird,
  also nicht, bevor die Sprachausgabe überhaupt begonnen hat.
- [x] Test zuerst: `LevelBriefingTest` – Startbildschirm „Testlevel — Die Felder“ in der
  Du-Form: „In diesem Gang sprechen manche Stellen zu dir. Am Anfang pingt nichts. Lauf
  los, du stößt von allein auf die erste.“ Danach folgen die Laufanleitung und das
  Passwort.
- [x] `LevelBriefing` ergänzen (Text für beide Stimmungen gleich, wie beim
  Tresor-Testlevel).
- [x] `docs/levels/field-test.md` nach der Legende anlegen: Layout, Positionierung, Blick
  Osten, Erläuterungen mit Feldarten, Kette, Texten und Passwort.
- [x] `docs/levels/legende.md`: Die Ziffern `1` bis `9` werden ausgewertet (Festlegung in
  `StoryLevel.fields()` und `goalChain()`). Die Feldarten erklären, die Regel Ich-Form
  für Feldtexte und Du-Form für Startbildschirme ergänzen, `field-test.md` in die
  Quellen aufnehmen. Die Regel „Hat ein Level einen Tresor …“ durch die Zielkette
  ersetzen.
- [x] `docs/design.md`: neuer Abschnitt „Ereignisfelder“ unter „Storymodus“ mit Verweis
  auf LF-048. Den Abschnitt „Tresor“ auf die Kette verweisen lassen. `field-test.md` in
  die Liste der Level-Dateien aufnehmen.

**Automatisierte Verifikation**:
- [x] `ArenaTest`, `GoalsTest`, `RoundRulesTest`, `FieldRoundTest`, `StoryLevelTest`,
  `StoryPasswordTest`, `PlayGameTest`, `LevelBriefingTest` sind grün.
- [x] `SafeRoundTest`, `StoryRoundTest` und `RandomRoundTest` sind unverändert grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

### Phase 2: Hinweisfelder

Abhängigkeiten: Phase 1

Hinweisfelder sprechen beim Betreten und wiederholen sich. Feld 2 kommt ins Testlevel.

**Aufgaben**:
- [x] Test zuerst: `FieldRoundTest`
  - Betreten des Hinweisfeldes → `fieldToSpeak()` sofort
  - nach `fieldSpoken(t)` und weiterem Stehen → erneut bei `t + 10 s`, nicht früher
  - Verlassen vor `fieldSpoken` → nach `fieldSpoken` keine Wiederholung
  - erneutes Betreten → sofort
  - das Hinweisfeld ändert weder die Kette noch den Ping
  - Kettenfeld betreten, während das Hinweisfeld spricht → der Ping des nächsten Ziels
    startet erst nach `fieldSpoken` der letzten Ansage
  - Hinweisfeld betreten, während ein Kettenfeld spricht → ebenso
- [x] `HintField` anlegen, `RoundRules.hints` aus `StoryLevel.fields()` mit Art `HINT`.
- [x] `Round` umsetzen: Stand je Hinweisfeld (darauf stehend, Wiederholung fällig ab).
  Es gibt eine gemeinsame „Ansage läuft“-Markierung und eine getrennte Markierung
  „Ping startet nach der Ansage“.
- [x] Testlevel: unterste Zeile `P1200`, Feld 2 `HINT`, Texte in `SpokenFields`:
  - gruselig: „Hier zieht es eiskalt durch eine Ritze. Ich sollte nicht stehen
    bleiben.“
  - niedlich: „Hier duftet es nach Zuckerwatte. Ich sollte nicht stehen bleiben.“
- [x] Test zuerst: `PlayGameTest` – der Text des Hinweisfeldes wiederholt sich 10 s nach
  dem Ende der Ansage.
- [x] `docs/levels/field-test.md` und `docs/design.md` um Feld 2 bzw. die
  Hinweisfeld-Regeln ergänzen.

**Automatisierte Verifikation**:
- [x] `FieldRoundTest` und `PlayGameTest` sind grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

### Phase 3: Letzten Hinweis in der Pause wiederholen

Abhängigkeiten: Phase 1

**Aufgaben**:
- [x] Test zuerst: `KeyboardControlsTest` – `H` in der Pause ergibt `REPEAT_HINT`, in
  anderen Kontexten nichts.
- [x] `Key.H`, `KeyCodes` (`"KeyH"`), `KeyCommand.REPEAT_HINT`,
  `KeyboardControls.inPause`.
- [x] Test zuerst: `PlayGameTest` und `PcPlayGameTest`
  - Wischen nach unten bzw. `H` in der Pause sagt den letzten Feldtext
  - in der inzwischen umgestellten Stimmung kommt die andere Fassung
  - ohne Feldansage in dieser Runde kommt „Noch kein Hinweis.“
  - nach dem Neustart einer Runde gibt es wieder keinen Hinweis
- [x] `PlayGame`: `lastField` setzen beim Sprechen, leeren in `startRound`.
  `SWIPE_DOWN` in `PAUSED` und `REPEAT_HINT` führen zu `repeatLastHint()`.
- [x] Test zuerst: `SpokenPause` bzw. `KeyboardWordingTest` – in Story-Levels nennt die
  Pausenbeschreibung „Wische nach unten für den letzten Hinweis“ bzw. „H wiederholt den
  letzten Hinweis“, in anderen Modi nicht.
- [x] `SpokenPause` und `PauseScreen.describe` ergänzen.
- [x] `docs/design.md`: Abschnitte „Pause/Bedienung“ und „Steuerung am PC/Tastenbelegung“
  ergänzen.

**Automatisierte Verifikation**:
- [x] `KeyboardControlsTest`, `KeyboardWordingTest`, `PlayGameTest`, `PcPlayGameTest`
  sind grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

### Phase 4: Ziel auf der Karte und in der Umgebungsbeschreibung

Abhängigkeiten: Phase 1

**Aufgaben**:
- [x] `ExitReading` in `TargetReading` umbenennen.
- [x] Test zuerst: `ExploredMapTest`
  - das Bild enthält nur die erkundeten Kacheln des übergebenen Ziels
  - `surroundingsOf` liefert `goal` mit Richtung und Entfernung zur nächsten erkundeten
    Zielkachel, leer ohne erkundete Kachel
  - der Ausgang verhält sich wie bisher
- [x] `ExploredMap.picture` und `surroundingsOf` um die Zielkacheln erweitern,
  `MapPicture.goal` und `Surroundings.goal` ergänzen.
- [x] Test zuerst: `FieldRoundTest` bzw. `SafeRoundTest` – `pingingGoalTiles()` liefert
  die Kacheln des aktuellen pingenden Feldes oder des Tresors. Bei stillem Glied,
  Ausgang oder leerer Kette ist die Menge leer.
- [x] `Round.pingingGoalTiles()`. `PausedMap` trägt die Kacheln mit, `PlayGame.pausedMap`
  übergibt sie.
- [x] Test zuerst: `SpokenSurroundingsTest` – „Ziel vorne rechts, 4 Meter.“ steht vor der
  Ausgangsangabe, falls beide vorhanden sind.
- [x] `SpokenSurroundings.goalOf` ergänzen.
- [x] `MapCanvas`: Zielkacheln blinken wie der Ausgang (`--accent` bzw.
  `--map-exit-blink`, bei reduzierter Bewegung dauerhaft Akzent).
- [x] `docs/design.md`: Karten- und Umgebungsabschnitt um das Ziel ergänzen, Hinweis,
  dass der Tresor jetzt erscheint.

**Automatisierte Verifikation**:
- [x] `ExploredMapTest`, `FieldRoundTest`, `SafeRoundTest`, `SpokenSurroundingsTest`
  sind grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

**Manuelle Verifikation** (nach Phase 4, auf dem Handy im Testlevel „Die Felder“):
- [ ] Beim Start ist es still. Auf Feld 1 kommt der Text, und erst danach pingt Feld 3.
- [ ] Auf Feld 2 wiederholt sich der Hinweis mit spürbarer Pause. Beim Verlassen während
  der Ansage läuft der Satz zu Ende, danach ist Ruhe.
- [ ] Der Ping von Feld 3 kommt klar aus der Richtung der beiden Kacheln. Nach Feld 3
  pingt der Fahrstuhl.
- [ ] In der Pause wiederholt Wischen nach unten den letzten Hinweis. Die Karte zeigt
  Feld 3 blinkend, sobald es erkundet ist, und die Umgebungsbeschreibung nennt es als
  „Ziel“.
- [ ] Im niedlichen Modus kommen die niedlichen Fassungen.
- [ ] Level 1, Level 2 und das Tresor-Testlevel spielen sich wie vorher, nur dass der
  Tresor jetzt auf der Karte erscheint.

## Notizen zur Umsetzung

- Alle vier Phasen in einem Zug umgesetzt. Das Testlevel wurde deshalb gleich mit Feld 2
  gezeichnet (`P1200`), die Zwischenstufe `P1000` entfiel.
- Während jeder Feldansage ruht der Ping, auch während einer Hinweisfeld-Ansage. Danach
  läuft der bisherige 3-s-Takt weiter, ein in der Ansage fälliger Ping kommt sofort nach
  ihrem Ende. Nur ein Kettenfeld setzt den Ping neu auf das Ende der Ansage.
- Wischen nach unten in der Pause sagt nun in allen Modi etwas („Noch kein Hinweis.“).
  Der bisherige Test `swipes_in_the_pause_stay_silent` prüft deshalb nur noch links und
  rechts.
- Die Prüfungen der Felder stecken in `RoundRules.story(Arena, List<EventField>,
  List<ChainLink>)`, damit sie sich mit kleinen gezeichneten Karten testen lassen.
  Zusätzlich geprüft: Ein gezeichneter Tresor und `SAFE` in der Kette gehören zusammen.
- `design.md` hat keinen eigenen Karten- oder Umgebungsabschnitt. Karte und Umgebung
  stehen deshalb im neuen Abschnitt „Ereignisfelder“.

## Verweise

- Notizen: `docs/notes.txt`, TODO „Ereignisfelder …“ und „Action-/Triggerzonen …“
  (bleiben offen, weil Trigger und Rätselfelder fehlen)
- Level 3 als späterer Anwendungsfall: `docs/levels/level-3.md`
- Vorbild für die Zielkette und das Ereignismuster: Plan LF-045
  `docs/agents/plans/2026-12-30-tresor-im-testlevel.md`
- Legende: `docs/levels/legende.md`
