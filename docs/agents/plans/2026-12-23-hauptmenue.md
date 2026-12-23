---
date: 2026-12-23T08:39:05.554693+00:00
git_commit: c2e86db365532e6041b1c4c9eff179147afd31b5
branch: main
story: LF-005
topic: "Hauptmenü mit Auswahl durch Drehen"
tags: [plan, main-menu, play-game, heading, sound]
status: ready
---

# PLAN: LF-005 — Hauptmenü mit Auswahl durch Drehen

Vor dem Spiel steht künftig ein Hauptmenü mit zwei Punkten: Tutorial (vorne) und
Arcade (rechts daneben). Ausgewählt wird durch Drehen, bestätigt durch Tippen. Beide
Punkte starten vorerst die Tutorial-Runde. Nach jeder Runde geht es zurück ins Menü.
Grundlage ist der Punkt „Main Menu“ in `docs/notes.txt`. Story und Options kommen später.

## Akzeptanzkriterien

- Nach „Spiel starten“ wird angesagt: „VoiceOver jetzt mit Dreifachklick ausschalten.
  Halte das iPhone vor dich und tippe, um das Hauptmenü zu öffnen.“
- Das Tippen legt „vorne“ fest und öffnet das Menü mit der Ansage „Hauptmenü. Dreh dich,
  um zu wählen, tippe zum Bestätigen. Tutorial“. Beim Öffnen ist Tutorial ausgewählt.
- Die Bereiche grenzen ohne Lücke aneinander:
  - Tutorial: −22,5° bis +22,5°
  - Arcade: +22,5° bis +67,5°
- Der ausgewählte Punkt bleibt ausgewählt, bis man 5° über seine Grenze hinausdreht:
  - nach Arcade bei mehr als +27,5°
  - zurück nach Tutorial bei weniger als +17,5°
  - Abwählen bei weniger als −27,5° und bei mehr als +72,5°
- Von außerhalb wird an der Nenngrenze wieder ausgewählt:
  - Tutorial ab −22,5°
  - Arcade ab +67,5°
- Wechselt die Auswahl, kommt der Auswahl-Ton (mittig) und danach die Ansage des Namens:
  „Tutorial“ oder „Arcade-Modus“. Der Name steht auch auf dem Bildschirm.
- Wer das Menü verlässt, hört den Abwählen-Ton (mittig). Es gibt keine Ansage.
- Zittern unter 5° an einer Grenze löst weder Ton noch Ansage aus.
- Tippen oben oder unten auf einen ausgewählten Punkt spielt den Bestätigungs-Ton und
  startet die Tutorial-Runde.
  - Das gilt für Tutorial und Arcade gleich.
  - Die Runde legt „vorne“ neu fest.
- Tippen ohne Auswahl sagt „Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.“
  Ein Bestätigungs-Ton kommt dabei nicht.
- Wischen im Menü bewirkt nichts.
- Die Statistik-Ansage endet mit „Tippe, um das Hauptmenü zu öffnen.“ Das Tippen öffnet
  das Menü mit neuem „vorne“.

## Wesentliche Entscheidungen und Abwägungen

1. **Feste Richtungen im Raum:** Jeder Punkt hat einen festen Bereich von 45°. Tutorial
   liegt vorne, die weiteren Punkte folgen rechts.
   - Warum: Feste Plätze kann man sich merken. Story und Options lassen sich später
     rechts anhängen, ohne Umbau.
   - Auswirkung: `MainMenu` rechnet mit `Heading` relativ zur `HeadingReference` beim
     Öffnen.
2. **Hysterese mit Gedächtnis, 5°, keine Lücken:** Der ausgewählte Punkt klebt, so wie
   in `straight-line-navigation` (`src/domain/viewCone.ts:86-90`, 20° hinein, 25° heraus).
   - Warum: Es flackert nicht, und trotzdem ist immer eindeutig, was ausgewählt ist.
   - Auswirkung: Eine benannte Konstante in `MainMenu`. Die Fälle werden
     test-getrieben entwickelt.
3. **Menütöne mittig, Name per Sprache:** Die Töne laufen über `SoundCue.atListener`.
   - Warum: Bedienklänge sollen nicht wie Spielereignisse klingen, und für Blinde ist
     der Name unverzichtbar.
4. **Erst tippen, dann Menü:** Das Tippen legt „vorne“ fest.
   - Warum: `DeviceOrientationHeading.currentFacing()` wirft eine Ausnahme, solange nach
     der Freigabe noch kein Wert da ist. Außerdem hält man das iPhone beim Ausschalten
     von VoiceOver nicht nach vorne.
5. **Arcade ohne eigenes Verhalten:** Es gibt keinen Spielmodus und keine Zusatzansage.
   - Warum: Das ist ein kurzer Zwischenzustand.
6. **`PlayTutorial` wird zu `PlayGame`:** Der Anwendungsfall bekommt drei Zustände:
   `AWAITING_MENU`, `IN_MENU` und `IN_ROUND`.
   - Warum: Der Wechsel zwischen Menü und Runde ist fachlicher Ablauf und gehört nicht
     in die Verdrahtung.
   - Auswirkung: `PlayTutorialTest` wird zu `PlayGameTest`. Der Helfer `startRound()`
     läuft künftig über das Menü.
7. **Tondateien:** `menu-select.wav`, `menu-unselect.wav` und `menu-confirm.wav` liegen
   bereits in `src/main/webapp/sounds/`. Der Nutzer hat sie als `arrow-key.wav`,
   `escape-key.wav` und `enter-key.wav` geliefert, sie wurden umbenannt.

## Ausgangslage

```
„Spiel starten“ ──► Ansage: „… tippe, um das Tutorial zu starten“
                ──Tippen──► TutorialRound (vorne = Blickrichtung beim Tippen)
                ──Ende──► Statistik: „… Tippe, um noch einmal zu spielen.“
                ──Tippen──► neue TutorialRound
```

- `PlayTutorial` (`application/PlayTutorial.java`) kennt nur zwei Zustände: Runde läuft
  oder Runde läuft nicht.
- `SpokenStatistics.java:24` enthält „Tippe, um noch einmal zu spielen.“

## Zielbild

```
„Spiel starten“
   ──► AWAITING_MENU   „… tippe, um das Hauptmenü zu öffnen.“
   ──Tippen──► IN_MENU „Hauptmenü. … Tutorial“
   ──Tippen auf Punkt──► IN_ROUND
   ──Rundenende, Statistik──► AWAITING_MENU   „… Tippe, um das Hauptmenü zu öffnen.“
```

Der Menüraum von oben gesehen, Blick nach oben:

```
  Tutorial
  −22,5…+22,5°
        │           Arcade
        │           +22,5…+67,5°
        │         ╱
        │       ╱
        │     ╱
        │   ╱
        ● ╱
      Spieler
```

Außerhalb von −22,5° bis +67,5° ist nichts ausgewählt.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `MenuItem.java` (neu): `enum` mit `TUTORIAL` und `ARCADE`, in der Reihenfolge von
    links nach rechts.
  - `MenuChange.java` (neu): `sealed interface` mit `Selected(MenuItem item)` und
    `Unselected()`.
  - `MainMenu.java` (neu):
    - `open()` wählt `TUTORIAL` aus.
    - `turnTo(Heading)` liefert `Optional<MenuChange>`.
    - `selected()` liefert `Optional<MenuItem>`.
    - Konstanten `ITEM_WIDTH = 45` und `HOLD_MARGIN = 5`.
  - `Sound.java` (Phase 2): neue Werte `MENU_SELECT`, `MENU_UNSELECT`, `MENU_CONFIRM`.
- `src/main/java/lurkingfear/game/application`
  - `PlayTutorial.java` wird zu `PlayGame.java`: Zustände, Menüablauf, neue Ansagen.
  - `SpokenStatistics.java`: neuer Schlusssatz.
- `src/main/java/lurkingfear/game/infrastructure`
  - `LurkingFear.java`: verdrahtet `PlayGame` statt `PlayTutorial`.
  - `audio/SoundFiles.java` (Phase 2): bildet die drei Menütöne auf Dateien ab.
    `SoundMix` bleibt beim Standard `FULL`.
- Wiederverwendet werden `HeadingReference`, `Heading`, `Angle`, `GestureRecognizer`,
  `SoundCue.atListener` sowie die Test-Fakes `FakeHeadingSource`,
  `RecordingSoundStage` und `RecordingSpeaker`.

## Umsetzung

### Phase 1: Hauptmenü mit Drehauswahl und Ansagen

Abhängigkeiten: keine

Nach dieser Phase ist das Menü vollständig per Sprachausgabe bedienbar, nur die drei
Menütöne fehlen noch.

**Aufgaben**:

- [x] `MainMenuTest` zuerst schreiben, dann `MenuItem`, `MenuChange` und `MainMenu`
  umsetzen. Die Fälle:
  - Beim Öffnen ist Tutorial ausgewählt.
  - Bei +27 bleibt Tutorial ausgewählt, bei +28 wechselt es zu Arcade (`Selected(ARCADE)`).
  - Arcade bleibt bei +18 ausgewählt, bei +17 wechselt es zu Tutorial.
  - Bei −28 wird Tutorial abgewählt (`Unselected`), bei +73 wird Arcade abgewählt.
  - Von außerhalb: bei −23 noch nichts, bei −22 Tutorial; bei +68 noch nichts, bei +67
    Arcade.
  - Hin und her zwischen +20 und +25 bei ausgewähltem Tutorial ergibt keine Meldung.
  - Bei unveränderter Auswahl ergibt `turnTo` ein leeres `Optional`.
  - 180° ist außerhalb.

  Skizze der Regel:

  ```java
  Optional<MenuItem> next =
      selected.filter(item -> holds(item, heading)).or(() -> itemAt(heading));
  ```

- [x] `PlayTutorial` und `PlayTutorialTest` in `PlayGame` und `PlayGameTest` umbenennen.
- [x] Tests in `PlayGameTest` zuerst schreiben, dann `PlayGame` umbauen:
  - `begin()` sagt den neuen Starttext an.
  - Das erste Tippen öffnet das Menü und sagt „Hauptmenü. … Tutorial“ an. Dabei startet
    noch keine Runde und es kommt kein Ton.
  - Eine Drehung um 30° sagt „Arcade-Modus“ an, die Rückdrehung „Tutorial“.
  - Tippen auf Tutorial oder auf Arcade startet die Runde. Die Zombie-Töne erklingen
    in der neuen Richtung vorne.
  - Tippen nach dem Herausdrehen sagt „Kein Menüpunkt ausgewählt. Dreh dich zurück nach
    vorne.“ und startet nichts.
  - Wischen im Menü bleibt stumm.
  - Nach der Statistik öffnet das Tippen das Menü, nicht die Runde. Dabei wird „vorne“
    neu festgelegt.
  - Die übrigen Tests ziehen mit um. `startRound()` lautet künftig `begin()`, Drehen
    nach `FRONT`, Tippen, Tippen.
- [x] `PlayGame`: Zustand als `enum Phase { AWAITING_MENU, IN_MENU, IN_ROUND }`.
  - `onFrame` in `IN_MENU` reicht `menu.turnTo(currentHeading())` weiter und sagt einen
    neuen Punkt an.
  - Endet die Runde, wechselt der Zustand nach der Statistik-Ansage zu `AWAITING_MENU`.
  - Die Namen „Tutorial“ und „Arcade-Modus“ liegen als `Announcement`-Konstanten in
    `PlayGame`.
- [x] `SpokenStatistics` und `SpokenStatisticsTest`: Der Schlusssatz lautet „Tippe, um das
  Hauptmenü zu öffnen.“
- [x] `LurkingFear.java`: `PlayGame` verdrahten, die Variable heißt `game`.
- [x] `docs/design.md`: Neuer Abschnitt „Hauptmenü“ mit Bereichen, Haltezuschlag und
  Ablauf, mit Verweis auf `straight-line-navigation`.

**Automatisierte Verifikation**:

- [x] `MainMenuTest` und `PlayGameTest` laufen grün.
- [x] `gradlew test` läuft durch, einschließlich `ArchitectureTest`.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [x] Nach „Spiel starten“ und Tippen kommt die Menüansage mit „Tutorial“.
- [x] Bei einer Drehung nach rechts wird „Arcade-Modus“ angesagt, beim Zurückdrehen
  „Tutorial“. An der Grenze flackert nichts.
- [x] Tippen auf beide Punkte startet das Tutorial. Der Zombie steht vorne.
- [x] Nach der Statistik führt das Tippen zurück ins Menü.

### Phase 2: Menütöne

Abhängigkeiten: Phase 1

**Aufgaben**:

- [x] Die Dateien `menu-select.wav`, `menu-unselect.wav` und `menu-confirm.wav` liegen in
  `src/main/webapp/sounds/`.
- [x] Tests in `PlayGameTest` zuerst schreiben:
  - Ein Wechsel spielt `SoundCue.atListener(MENU_SELECT)`.
  - Das Herausdrehen spielt `atListener(MENU_UNSELECT)`.
  - Tippen auf einen Punkt spielt zuerst `atListener(MENU_CONFIRM)` und danach die
    Rundentöne.
  - Tippen ohne Auswahl spielt keinen Ton.
  - Das Öffnen des Menüs spielt keinen Ton.
- [x] `Sound`: `MENU_SELECT`, `MENU_UNSELECT` und `MENU_CONFIRM` ergänzen.
- [x] `SoundFiles`: die drei Werte auf die Dateien abbilden.
- [x] `PlayGame`: Töne bei `Selected`, `Unselected` und beim Bestätigen abspielen.

**Automatisierte Verifikation**:

- [x] `gradlew test` läuft durch.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch, und die drei Dateien liegen in der Ausgabe unter
  `sounds/`.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [x] Auswahl-Ton und Name sind beide verständlich, der Ton kommt mittig.
- [x] Der Abwählen-Ton kommt links ab etwa −27,5° und rechts ab etwa +72,5°.
- [x] Der Bestätigungs-Ton geht nicht in der Ansage und den Zombie-Tönen des
  Rundenstarts unter. Die Lautstärke passt.

## Notizen zur Umsetzung

- Nach der manuellen Prüfung am 2026-12-23 sind die Menüpunkte schmaler geworden,
  30° statt 45°. Damit gilt: Tutorial −15° bis +15°, Arcade +15° bis +45°. Gewechselt
  wird bei mehr als +20° bzw. weniger als +10°, abgewählt bei weniger als −20° und mehr
  als +50°. Der Haltezuschlag bleibt bei 5°.
- In derselben Runde ist der Kopfschuss enger geworden: In `ShotOutcome` sinkt die
  Kopfbreite von 0,2 m auf 0,14 m, das sind ±2° in 2 m Abstand statt ±2,9°.

## Verweise

- `docs/notes.txt`, Abschnitt „Main Menu“
- `docs/design.md`, Messungen M2 bis M4
- `../straight-line-navigation/src/domain/viewCone.ts:86-90`, `docs/design.md:133-136`
- `src/main/java/lurkingfear/game/application/PlayTutorial.java`
- `src/main/java/lurkingfear/game/infrastructure/sensor/DeviceOrientationHeading.java:24`
