---
date: 2026-12-28T08:52:40+00:00
git_commit: e34c9459cfc653871c82bde1c708568eb99869fb
branch: main
story: LF-034
topic: "Rückwärts laufen und Pause mit zwei Fingern"
tags: [plan, touch-input, gestures, touch-session, round, walking, pause, briefing, play-game, docs]
status: ready
---

# PLAN: LF-034 — Rückwärts laufen

In Levels mit Laufen soll man rückwärts gehen können, indem man das untere Viertel des
Bildschirms gedrückt hält, analog zum Vorwärtslaufen am oberen Rand. Weil heute ein
Tippen unten die Runde pausiert, wandert die Pause auf ein Tippen mit zwei Fingern.
Grundlage sind die Notiz „Rückwärts laufen.“ in `docs/notes.txt` und das Gespräch vom
28.12.2026.

## Akzeptanzkriterien

**Pause**
- Ein Tippen mit zwei Fingern pausiert jede laufende Runde: Tutorial, Story, Zufall und
  Arcade.
- Als Zwei-Finger-Tippen gilt: Ein zweiter Finger setzt auf, während schon ein Finger
  liegt, und dieser zweite Finger ist selbst ein Tippen (höchstens 400 ms, höchstens
  20 px Bewegung). Wie lange der erste Finger schon liegt, spielt keine Rolle.
- Ein Tippen unten pausiert in keiner Runde mehr, auch nicht in Arcade.
- Ein zweiter Finger beendet ein laufendes Vorwärts- oder Rückwärtslaufen sofort.
- Hat ein zweiter Finger aufgesetzt, löst kein Finger dieser Berührung beim Abheben mehr
  eine Ein-Finger-Geste aus (kein Schuss, kein Nachladen, kein Status).
- Außerhalb von Runden, also in Menüs, Briefings, Ergebnisansagen und der Pause selbst,
  bewirkt ein Zwei-Finger-Tippen nichts. Ein-Finger-Gesten funktionieren dort wie bisher.
- Die angesagte Gestenliste endet mit „… nach oben wischen sagt den Status an, mit zwei
  Fingern tippen pausiert.“

**Rückwärts laufen**
- In einem Level mit Laufen bewegt sich die Figur entgegen der Blickrichtung, solange
  ein Finger im unteren Viertel liegt. Die Blickrichtung bleibt dabei unverändert.
- Rückwärts läuft die Figur mit halbem Lauftempo des Levels. Die Schritte klingen alle
  750 ms, vorwärts weiter alle 500 ms.
- Ein Rückwärtsanstoß an eine Wand klingt genauso wie beim Vorwärtslaufen, nach denselben
  Regeln (nur steil, beim ersten Anstoß und dann im Schrittrhythmus).
- Arcade (ohne Laufen) reagiert auf das Halten unten nicht.
- Der angesagte Lauftext lautet: „Halte den oberen Rand gedrückt, um vorwärts zu laufen,
  den unteren Rand, um rückwärts zu gehen.“

**Code**
- Gestenliste und Lauftext stehen jeweils nur an einer Stelle im Code.

## Wesentliche Entscheidungen und Abwägungen

1. **Pause per Zwei-Finger-Tippen, einheitlich in allen Runden:**
   - Warum: Das untere Viertel wird fürs Rückwärtslaufen frei. Eine einzige Regel ist
     blind leichter zu verinnerlichen als eine, die vom Level abhängt.
   - Auswirkung: Neue Geste `Gesture.TWO_FINGER_TAP`. In `PlayGame.respondInRound`
     pausiert nur noch sie. `TAP_BOTTOM` bleibt als Geste für Menüs erhalten.
   - Verworfen: Halten oder Tippen unten nach Dauer unterscheiden (verzögert das
     Rückwärtslaufen) und eine Pausezone zwischen Mitte und unterem Viertel (blind schwer
     zu treffen).
2. **Ein zweiter Finger beendet das Laufen und darf mitten im Laufen pausieren:**
   - Warum: Die Pause muss in brenzligen Lagen ohne Loslassen erreichbar sein, und die
     Figur soll beim Pausieren höchstens einen winzigen Schritt machen.
   - Auswirkung: Die Erkennung bewertet nur den zweiten Finger als Tippen, nicht die
     Gesamtdauer der Berührung.
3. **Fingerverwaltung in der Domäne (`TouchSession`):**
   - Warum: Welche Finger zählen, wann ein Halten endet und wann eine Geste gilt, ist
     Fachlogik und soll ohne Browser testbar sein.
   - Auswirkung: `TouchInput` meldet nur rohe Ereignisse je Finger (Aufsetzen, Abheben,
     Abbrechen mit Finger-ID). `TouchSession` übersetzt sie in Ergebnisse für `PlayGame`.
4. **Laufrichtung als Domänentyp `WalkDirection`:**
   - Warum: Tempo, Schrittabstand und Bewegungsrichtung hängen fachlich an der Richtung.
   - Auswirkung: `Round.startWalking(Moment, WalkDirection)`. Die Richtung legt den
     Faktor fürs Tempo (1 bzw. 0,5), den Schrittabstand (500 bzw. 750 ms) und die
     Bewegungsrichtung relativ zur Blickrichtung fest. `Arena.walk` bleibt unverändert.
5. **Rückwärtslaufen setzt sofort ein:**
   - Warum: Die Pause liegt nicht mehr unten, also gibt es nichts zu unterscheiden.
   - Auswirkung: Halten im unteren Viertel startet das Laufen beim Aufsetzen, genau wie
     oben.
6. **Hilfetexte zusammenführen:**
   - Warum: Die Gestenliste steht heute doppelt (`LevelBriefing.java:20-26` und
     `PlayGame.java:62-68`), der Lauftext ebenfalls (`LevelBriefing.java:30` und `:33`).
   - Auswirkung: Neue Klasse `SpokenControls` in `application` mit den Konstanten
     `GESTURES` und `WALKING`. `LevelBriefing` und `PlayGame` nutzen sie.

## Ausgangslage

```
Browser touch events
        |
        v
TouchInput (infrastructure)        verfolgt genau einen Finger, ignoriert weitere
   | onPress(sample, screen)       beim Aufsetzen
   | onTouch(trace, screen)        beim Abheben, Start- und Endpunkt
   | onRelease()                   beim Abheben oder Abbrechen
   v
PlayGame (application)
   onPress:   oberes Viertel + Runde mit Laufen -> round.startWalking(now), walkingTouch
   onTouch:   walkingTouch ? ignorieren : GestureRecognizer -> respondTo(gesture)
   onRelease: walkingTouch -> round.stopWalking()
   respondInRound: TAP_BOTTOM -> pause()
        |
        v
Round (domain)
   walk(now, aim): arena.walk(player, aim, pace * dt), Schritt alle 500 ms, Wandanstoß
```

Bildschirmaufteilung heute:

```
+---------------------------+
|  oberes Viertel: halten   |  vorwärts laufen
+---------------------------+
|  obere Hälfte: tippen     |  TAP_TOP (in Runden ohne Wirkung)
+---------------------------+
|  untere Hälfte: tippen    |  TAP_BOTTOM: Pause
+---------------------------+
   überall: wischen        schießen, nachladen, Waffe wechseln, Status
```

## Zielbild

```
Browser touch events
        |
        v
TouchInput (infrastructure)        verfolgt alle Finger mit ID
   | onFingerDown(id, sample, screen)
   | onFingerUp(id, sample, screen)
   | onFingerCancelled(id)
   v
PlayGame (application)
   leitet an TouchSession weiter und reagiert auf deren Ergebnisse:
     HoldStarted(sample, screen) -> oberes Viertel: FORWARD, unteres Viertel: BACKWARD
     HoldEnded                   -> round.stopWalking()
     Recognized(gesture)         -> respondTo(gesture)
   respondInRound: TWO_FINGER_TAP -> pause(), TAP_BOTTOM/TAP_TOP -> nichts
        |
        v
TouchSession (domain)              erster Finger: Halten und Ein-Finger-Geste
                                   zweiter Finger: beendet Halten, Tippen -> TWO_FINGER_TAP
Round (domain)
   walk(now, aim): Richtung = direction.relativeTo(aim), Tempo * paceFactor,
                   Schrittabstand je Richtung
```

Bildschirmaufteilung danach:

```
+---------------------------+
|  oberes Viertel: halten   |  vorwärts laufen
+---------------------------+
|  Mitte                    |  wischen wie bisher, tippen ohne Wirkung
+---------------------------+
|  unteres Viertel: halten  |  rückwärts laufen (halbes Tempo)
+---------------------------+
   überall: zwei Finger tippen   Pause
```

Ablauf in `TouchSession` (eine Berührung beginnt mit dem ersten Finger und endet, wenn
alle Finger oben sind):

```
erster Finger auf        -> HoldStarted
erster Finger ab         -> solo: HoldEnded + Recognized(Ein-Finger-Geste, falls erkannt)
                            nach zweitem Finger: nichts
zweiter Finger auf       -> HoldEnded (falls das Halten noch läuft), Berührung gilt als
                            mehrfingrig
zweiter Finger ab        -> ist er ein Tippen: Recognized(TWO_FINGER_TAP), sonst nichts
weitere Finger           -> ignoriert
Abbruch eines Fingers    -> wie Abheben ohne Geste; HoldEnded, falls das Halten läuft
```

## Abstraktionen und Wiederverwendung

Genutzt werden `GestureRecognizer` und `GestureThresholds` (Tippen-Schwellen für den
zweiten Finger), `TouchTrace`, `TouchSample`, `ScreenSize`, `Speed`, `Milliseconds` und
`Arena.walk`.

- `src/main/java/lurkingfear/game/domain`
  - `Gesture.java` - neue Konstante `TWO_FINGER_TAP`; `isTap()` bleibt für sie `false`,
    damit Menüs sie ignorieren
  - `GestureRecognizer.java` - neue öffentliche Methode `recognizesTap(TouchTrace)`,
    damit `TouchSession` den zweiten Finger prüfen kann
  - `TouchSession.java` - neu, verwaltet Finger nach dem Ablauf oben
  - `TouchOutcome.java` - neu, `sealed interface` mit `HoldStarted(TouchSample,
    ScreenSize)`, `HoldEnded`, `Recognized(Gesture)`
  - `ScreenSize.java` - neue Methode `isInBottomQuarter(TouchSample)`
  - `WalkDirection.java` - neu, `FORWARD` und `BACKWARD` mit Tempofaktor,
    Schrittabstand und `heading(Angle aim)`
  - `Angle.java` - neue Methode `opposite()` (180° gedreht, normalisiert)
  - `Round.java` - `startWalking(Moment, WalkDirection)`, `walk` nutzt die Richtung;
    Konstante `STEP_INTERVAL` wandert in `WalkDirection`
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java` - `onFingerDown`, `onFingerUp`, `onFingerCancelled` statt `onPress`,
    `onTouch`, `onRelease`; Feld `recognizer` und `walkingTouch` ersetzt durch
    `TouchSession`; `respondInRound` mit `TWO_FINGER_TAP`; eigene Gestenliste entfällt
  - `SpokenControls.java` - neu, `GESTURES` und `WALKING`
  - `LevelBriefing.java` - nutzt `SpokenControls`
  - `OptionsScreen.java`, `RandomScreen.java` - `switch (gesture)` um `TWO_FINGER_TAP`
    ohne Wirkung ergänzen
- `src/main/java/lurkingfear/game/infrastructure`
  - `touch/TouchInput.java` - verfolgt alle Finger, meldet Ereignisse je Finger-ID
  - `LurkingFear.java` - verdrahtet die drei neuen Rückrufe

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Pause mit zwei Fingern

Abhängigkeiten: keine

Die Pause wandert auf ein Tippen mit zwei Fingern, ein zweiter Finger beendet das
Laufen, und das Tippen unten pausiert nicht mehr. Danach ist das Spiel vollständig
bedienbar und das untere Viertel frei.

**Aufgaben**:
- [x] `Gesture.TWO_FINGER_TAP` ergänzen; `GestureTest` stellt sicher, dass `isTap()`
  dafür `false` ist.
- [x] `GestureRecognizer` um eine öffentliche Prüfung `recognizesTap(TouchTrace)`
  erweitern (test-getrieben in `GestureRecognizerTest`), die heutige private `isTap`
  wird darauf umgestellt.
- [x] `TouchOutcome` als `sealed interface` mit `HoldStarted`, `HoldEnded`,
  `Recognized` anlegen.
- [x] `TouchSession` test-getrieben in `TouchSessionTest` entwickeln:
  ```java
  public final class TouchSession {
    public TouchSession(GestureRecognizer recognizer) { ... }
    public List<TouchOutcome> fingerDown(int finger, TouchSample sample, ScreenSize screen)
    public List<TouchOutcome> fingerUp(int finger, TouchSample sample, ScreenSize screen)
    public List<TouchOutcome> fingerCancelled(int finger)
  }
  ```
  Testfälle:
  - [x] erster Finger auf meldet `HoldStarted` mit Startpunkt und Bildschirm
  - [x] erster Finger ab nach einem Wisch meldet `HoldEnded` und die erkannte Geste
  - [x] erster Finger ab ohne erkennbare Geste meldet nur `HoldEnded`
  - [x] zweiter Finger auf meldet `HoldEnded`
  - [x] zweiter Finger tippt kurz, während der erste liegt: `TWO_FINGER_TAP`
  - [x] zweiter Finger tippt kurz, während der erste schon lange liegt: `TWO_FINGER_TAP`
  - [x] zweiter Finger liegt zu lange oder bewegt sich zu weit: keine Geste
  - [x] erster Finger ab nach einem zweiten Finger: keine Geste, auch bei Wischbewegung
  - [x] Abheben in umgekehrter Reihenfolge (erster vor zweitem) ergibt trotzdem
    `TWO_FINGER_TAP`
  - [x] ein dritter Finger wird ignoriert
  - [x] Abbruch des ersten Fingers meldet `HoldEnded` ohne Geste
  - [x] nach dem Abheben aller Finger beginnt die nächste Berührung frisch als Ein-Finger-
    Berührung
  - [x] Abheben eines unbekannten Fingers ergibt nichts
- [x] `PlayGame`: `onPress`, `onTouch`, `onRelease` durch `onFingerDown(int,
  TouchSample, ScreenSize)`, `onFingerUp(int, TouchSample, ScreenSize)` und
  `onFingerCancelled(int)` ersetzen. Sie reichen an `TouchSession` weiter und arbeiten
  die Ergebnisse ab: `HoldStarted` im oberen Viertel einer Runde mit Laufen startet das
  Laufen, `HoldEnded` stoppt es, `Recognized` geht an `respondTo`. Felder `recognizer`
  und `walkingTouch` entfallen.
- [x] `PlayGame.respondInRound`: `TWO_FINGER_TAP -> pause()`, `TAP_BOTTOM` und `TAP_TOP`
  ohne Wirkung.
- [x] `OptionsScreen` und `RandomScreen`: `TWO_FINGER_TAP` im `switch (gesture)` ohne
  Wirkung ergänzen; übrige Bildschirme prüfen, ob sie über `isTap()` oder Gleichheit
  reagieren (keine Änderung nötig, wenn ja).
- [x] `SpokenControls` anlegen mit `GESTURES`, letzte Zeile „mit zwei Fingern tippen
  pausiert.“; `LevelBriefing.GESTURES` und die Gestenliste in `PlayGame` darauf
  umstellen. Der Lauftext wandert unverändert als `WALKING` mit, damit er nur noch an
  einer Stelle steht.
- [x] `TouchInput`: alle Finger über ihre ID verfolgen und je Finger `onFingerDown`,
  `onFingerUp`, `onFingerCancelled` melden; `touchcancel` meldet jeden abgebrochenen
  Finger aus `getChangedTouches()`.
- [x] `LurkingFear`: die drei neuen Rückrufe über `failures.guarding` verdrahten.
- [x] `PlayGameTest` und `RandomModeTest` umstellen: Hilfsmethode `touch(game, trace)`,
  die Finger 0 an Start- und Endpunkt auf- und absetzt, ersetzt alle Aufrufe von
  `onTouch`; die Laufen-Tests nutzen `onFingerDown` und `onFingerUp`. Erwartete
  Gestenliste in `PlayGameTest` und `LevelBriefingTest` auf die neue Pausenzeile
  anpassen.
- [x] Neue Tests in `PlayGameTest`:
  - [x] Zwei-Finger-Tippen in einer Runde öffnet die Pause
  - [x] Tippen unten in einer Runde öffnet keine Pause, auch in Arcade
  - [x] Zwei-Finger-Tippen während des Vorwärtslaufens stoppt das Laufen und pausiert
  - [x] zweiter Finger, der nicht tippt, stoppt das Laufen ohne Pause
  - [x] Zwei-Finger-Tippen im Hauptmenü und in der Pause bewirkt nichts

**Automatisierte Verifikation**:
- [x] `TouchSessionTest`, `GestureTest`, `GestureRecognizerTest` grün
- [x] neue und angepasste Tests in `PlayGameTest`, `RandomModeTest`, `LevelBriefingTest`
  grün
- [x] `gradlew test` grün
- [x] `gradlew check -x test` grün (Lint und Architekturtest)
- [x] `gradlew build` grün (TeaVM-Übersetzung)

**Manuelle Verifikation**:
- [ ] Auf dem Handy pausiert ein Tippen mit zwei Fingern eine laufende Runde.
- [ ] Während man oben hält und läuft, pausiert ein kurzes Tippen mit einem zweiten
  Finger, und die Figur bleibt stehen.
- [ ] Ein Tippen unten pausiert nicht mehr.
- [ ] Screen-Reader und Browser lösen beim Zwei-Finger-Tippen keine eigene Aktion aus
  (Zoom, Scrollen).

### Phase 2: Rückwärts laufen

Abhängigkeiten: Phase 1

Halten im unteren Viertel lässt die Figur mit halbem Tempo rückwärts gehen.

**Aufgaben**:
- [x] `Angle.opposite()` test-getrieben in `AngleTest`, Normalform (-180°, 180°]:
  0° wird 180°, 90° wird -90°, -90° wird 90°, 180° wird 0°.
- [x] `WalkDirection` test-getrieben in `WalkDirectionTest`:
  ```java
  public enum WalkDirection {
    FORWARD(1.0, new Milliseconds(500)),
    BACKWARD(0.5, new Milliseconds(750));

    public Angle heading(Angle aim)
    public Speed paceFrom(Speed walkingPace)
    public Milliseconds stepInterval()
  }
  ```
  `Speed` bekommt dafür `scaledBy(double)` mit Test in `SpeedTest`.
- [x] `ScreenSize.isInBottomQuarter(TouchSample)` mit Test in `ScreenSizeTest`.
- [x] `Round.startWalking(Moment, WalkDirection)` test-getrieben in `StoryRoundTest`
  bzw. `RandomRoundTest`:
  - [x] rückwärts bewegt sich die Figur entgegen der Blickrichtung
  - [x] rückwärts legt die Figur in gleicher Zeit die halbe Strecke zurück
  - [x] rückwärts folgen Schritte im Abstand von 750 ms, vorwärts weiter 500 ms
  - [x] Rückwärtsanstoß an eine Wand spielt `WALL_BUMP` nach denselben Regeln
  - [x] bestehende Aufrufe von `startWalking(now)` auf `FORWARD` umstellen
- [x] `PlayGame`: `HoldStarted` im unteren Viertel einer Runde mit Laufen startet
  `BACKWARD`, im oberen Viertel `FORWARD`.
- [x] `SpokenControls.WALKING` auf „Halte den oberen Rand gedrückt, um vorwärts zu
  laufen, den unteren Rand, um rückwärts zu gehen.“ ändern; erwartete Texte in
  `LevelBriefingTest` anpassen.
- [x] Neue Tests in `PlayGameTest`:
  - [x] Halten unten in einem Level mit Laufen bewegt die Figur rückwärts
  - [x] Halten unten in Arcade bewegt nichts und pausiert nicht
  - [x] Loslassen unten stoppt das Rückwärtslaufen
- [x] `docs/notes.txt`: „Rückwärts laufen.“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `AngleTest`, `SpeedTest`, `WalkDirectionTest`, `ScreenSizeTest` grün
- [x] neue Fälle in `StoryRoundTest`, `RandomRoundTest`, `PlayGameTest`,
  `LevelBriefingTest` grün
- [x] `gradlew test` grün
- [x] `gradlew check -x test` grün
- [x] `gradlew build` grün

**Manuelle Verifikation**:
- [ ] Auf dem Handy läuft man im Zufallsmodus rückwärts, solange man unten hält, und
  hört dabei langsamere Schritte.
- [ ] Rückwärts gegen eine Wand klingt der Wandanstoß.
- [ ] Die Briefings sagen den neuen Lauftext und die neue Pausenzeile an.

## Notizen zur Umsetzung

- `PlayGame` behält ein Feld `walkingTouch`: Endet ein Halten, das gelaufen ist, darf die
  zugleich gemeldete Ein-Finger-Geste nicht ausgelöst werden (Wisch am Ende eines Laufens).
  `TouchSession` meldet `HoldEnded` und `Recognized` unabhängig davon, ob gelaufen wurde,
  denn ob ein Halten läuft, entscheidet erst `PlayGame` je nach Runde und Zone.
- Die Rückrufe von `TouchInput` nutzen das neue Interface `FingerListener`;
  `FailureReport.guarding` hat dafür und für `IntConsumer` je eine Überladung.
- Rückwärts fallen die Schritte bei 100-ms-Frames auf 0, 800, 1600 … ms, weil der nächste
  Schritt 750 ms nach dem Frame fällig wird, in dem der vorige klang.

## Verweise

- `docs/notes.txt`, Notiz „Rückwärts laufen.“
- `docs/agents/plans/2026-12-23-pause-menue.md` (heutige Pause)
- `docs/agents/plans/2026-12-27-wandanstoss-nur-steil.md` (Regeln des Wandanstoßes)
- `docs/agents/plans/2026-12-27-storymodus-level-1.md` (Laufen am oberen Rand)
