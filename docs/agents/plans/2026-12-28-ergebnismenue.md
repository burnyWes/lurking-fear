---
date: 2026-12-28T21:26:05+00:00
git_commit: 8f1c51d799ce6b845ff51bd83cdf17261e9a7b10
branch: main
story: LF-041
topic: "Ergebnismenü mit Erneut versuchen und Zurück zum Menü"
tags: [plan, result, record-screen, page-screen, play-game, statistics, random-mode, story, docs]
status: ready
---

# PLAN: LF-041 — Ergebnismenü

Nach dem Ende einer Runde gibt es statt eines einzigen Tippens ein Drehmenü. „Erneut
versuchen“ startet dieselbe Runde sofort noch einmal, die anderen Einträge führen ins
Menü des Modus oder ins Hauptmenü. Grundlage ist das Gespräch vom 28.12.2026.

## Akzeptanzkriterien

**Allgemein**
- Nach jeder Statistik öffnet sich das Ergebnismenü. Einzige Ausnahme: Du hast ein
  Story-Level geschafft, auf das noch eines folgt. Dann startet ein Tippen wie bisher das
  nächste Level („Tippe, um Level 2 zu starten.“).
- Das Ergebnis bleibt als Tabelle stehen, darunter steht der Knopf des gewählten
  Eintrags. Beim Drehen gleitet nur der Knopf, die Tabelle bleibt, wo sie ist.
- „Vorne“ ist die Blickrichtung beim Erscheinen der Statistik. Vorne liegt „Erneut
  versuchen“, die übrigen Einträge folgen rechts davon in 30°-Schritten.
- Die Ansage endet nach der Statistik mit
  „Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt. Erneut
  versuchen.“
  Am PC lautet der Schluss: „Wähle mit Pfeil links und rechts, bestätige mit Enter, I
  wiederholt. Erneut versuchen.“
- Drehst du dich auf einen Eintrag, ertönt `MENU_SELECT`, und der Name wird angesagt.
  Drehst du dich weg, ertönt `MENU_UNSELECT`. Tippst du ohne Auswahl, wird
  „Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.“ angesagt.
- Wischen nach oben oder I wiederholt die Statistik ohne ihren alten Schluss. Danach
  folgen der gewählte Eintrag und der Bedienhinweis, zum Beispiel
  „… davon 1 Kopfschuss. Hauptmenü. Dreh dich, um zu wählen, tippe zum Bestätigen.“
- Am PC wählen Pfeil links und rechts in Schritten aus. Enter oder Leertaste bestätigt,
  Escape wirkt wie der Eintrag rechts von „Erneut versuchen“, führt also ins Menü des
  Modus.
- „Erneut versuchen“ startet die Runde sofort, ohne Briefing. Vorne ist dann die
  aktuelle Blickrichtung, und die Musik des Levels läuft.

**Story, Tutorial, Arcade**
- Die Einträge von links nach rechts: „Erneut versuchen“, „Hauptmenü“.
- In der Story wiederholt „Erneut versuchen“ dasselbe Level mit der Ausrüstung vom
  Levelbeginn. Das gilt nach einem Tod genauso wie nach dem geschafften letzten Level.
- Im Arcade-Modus zählt eine wiederholte Runde wie gewohnt für den Highscore.
- „Hauptmenü“ spielt `MENU_CLOSE` und öffnet das Hauptmenü, so wie heute nach der
  Statistik: Das Menü wird frisch ausgerichtet, die Eingangsansage kommt, und die
  Menümusik läuft.

**Zufallsmodus**
- Die Einträge von links nach rechts: „Erneut versuchen“, „Zufallsmodus“, „Hauptmenü“.
  Das gilt nach einem Tod genauso wie nach dem Ranking.
- „Erneut versuchen“ startet dasselbe Labyrinth mit denselben Zombies an denselben
  Stellen.
- „Zufallsmodus“ öffnet das Zufallsmenü wie heute nach der Statistik. Zurück aus diesem
  Menü geht es frisch ins Hauptmenü.
- „Hauptmenü“ verhält sich wie in der Story.

## Wesentliche Entscheidungen und Abwägungen

1. **Ein Drehmenü mit Knopf unter dem Ergebnis, nach dem Muster der Pause:**
   `RecordScreen` bekommt ein `Optional<Button>`.
   - Warum: Das Ergebnis soll beim Drehen sichtbar bleiben, so wie die Karte in der
     Pause.
   - Auswirkung: `PageScreen` zeigt die Tabelle eines `RecordScreen` mit Knopf in einem
     festen Bereich außerhalb des gleitenden Slots, so wie die Karte in `mapFrame`. Im
     Slot steht nur der Knopf. Ein `RecordScreen` ohne Knopf, etwa im Highscore, wird
     unverändert im Slot dargestellt.
2. **„Erneut versuchen“ liegt vorne, damit startet ein Tippen ohne Drehen sofort neu.**
   - Warum: Das ist die häufigste Wahl, und sie entspricht „Weiter“ in der Pause.
   - Auswirkung: Ein reflexartiges Tippen nach dem Tod startet die nächste Runde. Das hat
     der Nutzer bewusst so entschieden.
3. **`ResultMenuItem` in `domain` und `ResultMenu` in `application`, aufgebaut wie
   `PauseScreen`.**
   - Warum: `PlayGame` hat schon fast 1000 Zeilen. Pause, Highscore und Zufallsmenü
     haben je eine eigene Klasse.
   - Auswirkung: `ResultMenu` kümmert sich um die Auswahl, die Ansagen und die Anzeige.
     `PlayGame` entscheidet nur noch, was beim Bestätigen passiert.
4. **Der erneute Versuch nutzt `briefedLevel` und `briefedLoadout`.**
   - Warum: Dort liegen schon das erzeugte Labyrinth (`PlayedLevel.Random`) und die
     Ausrüstung vom Levelbeginn.
   - Auswirkung: Es braucht keinen neuen Zustand. „Erneut versuchen“ ruft
     `startRound(briefedLevel, briefedLoadout)` auf.
5. **Neue Phase `IN_RESULT`, die Phase `AWAITING_RANDOM_MENU` entfällt.**
   - Warum: Nach einer Runde wartet das Spiel nur noch im Ergebnismenü oder auf das
     nächste Story-Level.
   - Auswirkung: `AWAITING_MENU` gilt nur noch für den Startbildschirm.
     `openRandomMenuAfterRound` bleibt und wird aus dem Ergebnismenü aufgerufen.
6. **Der Schluss der Statistik-Ansage kommt aus dem Ergebnismenü.** `SpokenStatistics`
   behält nur den Schluss „Tippe, um Level N zu starten.“
   - Warum: Der Menühinweis hängt vom Eingabegerät ab und gehört zum Menü. Die Statistik
     soll man auch ohne Schluss wiederholen können.
   - Auswirkung: `SpokenStatistics.of(...)` liefert die Statistik ohne Schluss, es sei
     denn, es folgt ein Story-Level. `ResultMenu` hängt den Menühinweis an.

## Ausgangslage

```
advanceRound() ── statisticsDue ──► RecordScreen + SpokenStatistics (mit Schluss)
                                      │
     Story geschafft, Folgelevel  ────┼──► AWAITING_NEXT_LEVEL  ── Tippen ─► Briefing N+1
     Zufallsmodus                 ────┼──► AWAITING_RANDOM_MENU ── Tippen ─► Zufallsmenü
     sonst                        ────┴──► AWAITING_MENU        ── Tippen ─► Hauptmenü
```

- `application/PlayGame.java:893-916`: Statistik, Anzeige und Wahl der Warte-Phase.
- `application/SpokenStatistics.java:117-133`: `closingFor` liefert die
  „Tippe, um …“-Sätze.
- `application/PauseScreen.java`: Vorbild für ein Drehmenü mit Knopf unter einem
  festen Inhalt (`MapScreen`).
- `infrastructure/page/PageScreen.java:197-247`: `slide` schiebt den ganzen Slot hinaus.
  Bei einem `RecordScreen` steckt die Tabelle im Slot (`slotWith(highlight, rows)`). Die
  Karte liegt dagegen fest in `mapFrame` (`showMapOf`).
- `application/KeyboardControls.java`: `AWAITING` deutet Escape als Bestätigung,
  `PLAIN_MENU` als `BACK`.

## Zielbild

```
advanceRound() ── statisticsDue ──► SpokenStatistics
                                      │
     Story geschafft, Folgelevel  ────┼──► AWAITING_NEXT_LEVEL (unverändert)
     sonst                        ────┴──► IN_RESULT: ResultMenu.open(...)
                                             │
                          RETRY ─────────────┼──► startRound(briefedLevel, briefedLoadout)
                          RANDOM_MENU (Zufall)┼─► openRandomMenuAfterRound()
                          MAIN_MENU ─────────┴──► MENU_CLOSE + openMainMenu()
                          Escape ────────────────► wie der Eintrag rechts von RETRY
```

Anzeige, nach vorne geschaut:

```
+--------------------------------+
|           Game over            |
|   Zeit             1:42        |
|   Zombies          3 von 7     |
|   Schüsse          12          |
|   ...                          |
|                                |
|      [ Erneut versuchen ]      |
+--------------------------------+
```

Anzeige, um 30° nach rechts gedreht:

```
+--------------------------------+
|           Game over            |
|   Zeit             1:42        |
|   Zombies          3 von 7     |
|   Schüsse          12          |
|   ...                          |
|                                |
|         [ Hauptmenü ]          |
+--------------------------------+
```

Im Zufallsmodus steht 30° rechts „Zufallsmodus“ und 60° rechts „Hauptmenü“.

## Abstraktionen und Wiederverwendung

Genutzt werden `DialMenu`, `MenuChange`, `Button`, `SpokenMenu` (`turnToChoose`,
`tapToConfirm`, `swipeUpRepeats`, `howToChoose`, `NOTHING_SELECTED`), `ShownResult`,
`ShownRecord` sowie `briefedLevel` und `briefedLoadout`.

- `src/main/java/lurkingfear/game/domain`
  - `ResultMenuItem.java` — neu: das Enum `RETRY`, `RANDOM_MENU`, `MAIN_MENU`
    - `fromLeftToRight(boolean withRandomMenu)` — ohne Zufallsmodus nur `RETRY`,
      `MAIN_MENU`
  - `RecordScreen.java` — neue Komponente `Optional<Button> button`. Der vorhandene
    Zwei-Argument-Konstruktor setzt `Optional.empty()`, ein weiterer Konstruktor nimmt
    die Hervorhebung ohne Knopf an.
- `src/main/java/lurkingfear/game/application`
  - `ResultMenu.java` — neu, aufgebaut wie `PauseScreen`
    - `open(RecordScreen record, Announcement statistics, boolean withRandomMenu)` —
      öffnet das Menü vorne und sagt Statistik, Menühinweis und „Erneut versuchen.“ an
    - `turnTo`, `canStep`, `selected`, `repeatSelected`, `describe` und `escapeTarget()`.
      `escapeTarget()` liefert den Eintrag rechts von `RETRY`.
  - `SpokenResult.java` — neu: `nameOf(ResultMenuItem)` mit „Erneut versuchen“,
    „Zufallsmodus“ und „Hauptmenü“. Dazu kommen der Hinweis beim Öffnen und der Hinweis
    beim Wiederholen.
  - `SpokenStatistics.java` — `closingFor` nur noch für „Tippe, um Level N zu starten.“
  - `PlayGame.java` — Phase `IN_RESULT`, `AWAITING_RANDOM_MENU` entfällt, Methode
    `confirmInResult(ResultMenuItem)`
- `src/main/java/lurkingfear/game/infrastructure/page`
  - `PageScreen.java` — ein fester Tabellenbereich für einen `RecordScreen` mit Knopf,
    der Knopf im Slot
- `src/main/webapp/index.html` — `#record-frame` als fester Tabellenbereich über dem
  Knopf, entsprechend `#map-frame`
- `src/test/java/lurkingfear/game/infrastructure/page/PageLayoutTest.java` — prüft den
  neuen Bereich
- `docs/design.md` — Ende einer Runde, Story-Ablauf, Zufallsmodus, Tastatur, Wischen
  nach oben

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Ergebnismenü für Story, Tutorial und Arcade

Abhängigkeiten: keine

Nach Tod, Tutorial-Ende, Arcade-Ende und dem letzten Story-Level erscheint das
Ergebnismenü mit „Erneut versuchen“ und „Hauptmenü“. Im Zufallsmodus bleibt es in dieser
Phase beim alten Tippen ins Zufallsmenü.

**Aufgaben**:
- [x] Test zuerst: `RecordScreen` übernimmt einen Knopf, und die alten Konstruktoren
      liefern `Optional.empty()`.
- [x] `ResultMenuItem` mit `fromLeftToRight(boolean withRandomMenu)` anlegen, test-getrieben.
- [x] `RecordScreen` um `Optional<Button> button` erweitern. Die Aufrufer in
      `HighscoreScreen` und `PlayGame` bleiben auf den Konstruktoren ohne Knopf.
- [x] `SpokenStatistics.of(...)`: Der Schluss „Tippe, um das Hauptmenü zu öffnen.“
      entfällt. „Tippe, um Level N zu starten.“ bleibt. Der Schluss des Zufallsmodus
      bleibt bis Phase 2. Erwartungen in `SpokenStatisticsTest` anpassen: Story-,
      Tutorial- und Arcade-Texte enden nach „davon … Kopfschüsse.“
- [x] `SpokenResult` und `ResultMenu` anlegen. Ansage beim Öffnen:
      ```java
      statistics
          .then(SpokenMenu.howToChooseAndRepeat(controls))
          .then(SpokenResult.nameOf(ResultMenuItem.RETRY) + ".")
      ```
      Ansage bei `describe()`: die Statistik, dann der gewählte Eintrag mit Punkt, dann
      `SpokenMenu.howToChoose(controls)`. Ohne Auswahl folgt auf die Statistik
      `NOTHING_SELECTED`.
      Die Anzeige ist
      `new RecordScreen(heading, highlight, rows, menu.selected().map(item -> Button.labeled(SpokenResult.nameOf(item))))`.
      Beim Drehen ruft `ResultMenu` `display.slide(...)` auf und spielt die Klänge zum
      Wählen und Abwählen.
- [x] `PlayGame`: Phase `IN_RESULT` in alle `switch`-Anweisungen aufnehmen. Dazu gehören
      `onFrame` und `followHeadingInMenu` (`resultMenu.turnTo`), `keyContext`
      (`PLAIN_MENU`), `activeMenuCanStep`, `repeatSelected`, `goBack`
      (`confirmInResult(resultMenu.escapeTarget())`), `respondTo(Gesture)` (Tippen
      bestätigt), `confirmInPhase` (ohne Auswahl wird `NOTHING_SELECTED` gesagt) und
      `inform` (`resultMenu.describe()`).
- [x] `PlayGame.advanceRound`: Ohne Folgelevel in der Story wird `fixFront()` aufgerufen,
      die Phase wird `IN_RESULT`, und `resultMenu.open(...)` übernimmt Anzeige und
      Ansage. Mit Folgelevel bleibt alles beim Alten. Der Zufallsmodus bleibt in dieser
      Phase noch auf `AWAITING_RANDOM_MENU`.
- [x] `PlayGame.confirmInResult`: `RETRY` ruft `speaker.silence()` und
      `startRound(briefedLevel, briefedLoadout)` auf. `MAIN_MENU` spielt `MENU_CLOSE`
      und ruft `openMainMenu()` auf.
- [x] `PageScreen`: Ein `RecordScreen` mit Knopf zeigt die Tabelle in einem festen
      Bereich (`showRecordOf`, entsprechend `showMapOf`), im Slot steht nur der Knopf.
      `slide` lässt die Tabelle stehen. Beim Wechsel auf einen anderen Screen wird der
      Bereich ausgeblendet.
- [x] Tests in `PlayGameTest`:
  - `dying_offers_retry_in_front_and_the_main_menu_to_the_right`: prüft die Ansage, den
    Knopf unter der Tabelle und den Knopf „Hauptmenü“ nach einer Drehung um 30°.
  - `retry_restarts_the_same_story_level_with_the_loadout_from_its_start`: ohne
    Briefing, mit der Level-Musik.
  - `retry_after_the_last_story_level_replays_it`.
  - `the_main_menu_entry_closes_the_result_and_opens_the_main_menu`.
  - `swipe_up_in_the_result_repeats_statistics_and_selection`.
  - `a_tap_beside_the_entries_asks_to_turn_back`.
  - `retry_in_the_arcade_counts_for_the_highscore`.
  - `finishing_the_tutorial_offers_retry`.
  - Die vorhandenen Tests mit „Tippe, um das Hauptmenü zu öffnen.“ (etwa
    `PlayGameTest.java:812` und `:4236`) anpassen.
  - `PlayGameTest.java:4203` und `:4329` bleiben, weil das Folgelevel unverändert ist.
- [x] Tests in `PcPlayGameTest`:
  - `the_result_is_chosen_with_arrows_and_enter`.
  - `escape_in_the_result_opens_the_main_menu`.
  - Die Erwartung bei `PcPlayGameTest.java:513` anpassen.
- [x] `src/main/webapp/index.html`: einen festen Tabellenbereich `#record-frame` neben
      `#map-frame` anlegen. Er ist anfangs `hidden`, steht im Raster über dem Slot und
      ist mit `[hidden]` ausgeblendet. `PageLayoutTest` prüft das in
      `the_surface_holds_the_record_frame`, und `the_style_defines_every_class_the_screen_uses`
      deckt neue Klassen ab.
- [x] `docs/design.md` anpassen:
  - Abschnitt Hauptmenü, Zeile 79: Nach der Statistik kommt das Ergebnismenü.
  - Story-Ablauf, Zeilen 147–153 und 326–327: Tod und letztes Level führen ins
    Ergebnismenü, „Erneut versuchen“ nutzt die Ausrüstung vom Levelbeginn.
  - Arcade und Tod, Zeilen 502–506.
  - Wischen nach oben, Zeile 760.
  - Tastatursteuerung: Pfeile, Enter und Escape im Ergebnis.

**Automatisierte Verifikation**:
- [x] `gradlew test` ist grün, mit den neuen Tests aus `PlayGameTest`, `PcPlayGameTest`,
      `SpokenStatisticsTest` und für `ResultMenuItem`/`RecordScreen`.
- [x] `gradlew check -x test` ist grün, inklusive Architekturtest.
- [x] `gradlew build` erzeugt die JavaScript-Ausgabe.

**Manuelle Verifikation**:
- [ ] Am Handy im Storymodus sterben: Das Ergebnis bleibt stehen, darunter steht
      „Erneut versuchen“. Beim Drehen nach rechts gleitet nur der Knopf zu
      „Hauptmenü“.
- [ ] Ein Tippen auf „Erneut versuchen“ startet dasselbe Level sofort, mit der Ausrüstung
      vom Levelbeginn.
- [ ] Am PC im Arcade-Modus sterben: Mit Pfeil rechts und Enter geht es ins Hauptmenü,
      Escape führt ebenfalls dorthin.

### Phase 2: Ergebnismenü im Zufallsmodus

Abhängigkeiten: Phase 1

Nach dem Tod oder dem Ranking im Zufallsmodus erscheint das Ergebnismenü mit „Erneut
versuchen“, „Zufallsmodus“ und „Hauptmenü“.

**Aufgaben**:
- [x] Test zuerst in `RandomModeTest`:
      `reaching_the_lift_offers_retry_the_random_menu_and_the_main_menu`. Er prüft die
      Ansage mit Rang, die drei Knöpfe bei 0°, 30° und 60° und den Highscore, der leer
      bleibt. Er ersetzt `reaching_the_lift_shows_the_result_and_a_tap_returns_to_the_random_menu`.
- [x] `retry_replays_the_same_maze_with_the_same_zombies`: Nach „Erneut versuchen“
      steht der Hörer wieder am Start desselben `GeneratedLevel`, es kommt kein
      Briefing, und die Arcade-Musik läuft.
- [x] `the_random_mode_entry_returns_to_the_random_menu`: prüft die Ansage
      „Start: Klein, 0 Zombies.“ und die Menümusik. Ein Zurück öffnet frisch das
      Hauptmenü.
- [x] `the_main_menu_entry_skips_the_random_menu`.
- [x] `dying_in_the_random_mode_offers_the_same_three_entries`.
- [x] `back_after_a_round_plays_the_closing_sound` auf den neuen Weg umstellen: Drehung
      um 30° und Tippen öffnen das Zufallsmenü, „Zurück“ spielt `MENU_CLOSE`.
- [x] `PlayGame.advanceRound`: Der Zufallsmodus wechselt ebenfalls nach `IN_RESULT`, mit
      `withRandomMenu = level instanceof PlayedLevel.Random`.
- [x] `PlayGame.confirmInResult`: `RANDOM_MENU` spielt `MENU_CLOSE` und ruft
      `openRandomMenuAfterRound()` auf.
- [x] `AWAITING_RANDOM_MENU` aus `Phase` und allen `switch`-Anweisungen entfernen.
- [x] `SpokenStatistics.closingFor`: Den Zweig für den Zufallsmodus entfernen. Die
      Erwartungen in `SpokenStatisticsTest` für den Zufallsmodus anpassen (Zeilen
      316–415).
- [x] `docs/design.md` anpassen:
  - Abschnitt Zufallsmodus, Zeilen 354–363: Der Ablauf „Ergebnis → Tippen“ wird durch
    das Ergebnismenü ersetzt, dazu der Weg ins Zufallsmenü und der direkte Weg ins
    Hauptmenü.
  - Zeilen 373 und 396: das Ergebnis mit dem Menü.

**Automatisierte Verifikation**:
- [x] `gradlew test` ist grün, mit den neuen Tests in `RandomModeTest` und angepasstem
      `SpokenStatisticsTest`.
- [x] `gradlew check -x test` ist grün.
- [x] `gradlew build` erzeugt die JavaScript-Ausgabe.

**Manuelle Verifikation**:
- [ ] Im Zufallsmodus den Fahrstuhl erreichen: Unter Rang und Werten steht „Erneut
      versuchen“, rechts davon folgen „Zufallsmodus“ und „Hauptmenü“.
- [ ] „Erneut versuchen“ startet hörbar dasselbe Labyrinth, die Zombies stehen an
      denselben Stellen.
- [ ] Im Zufallsmodus sterben und „Hauptmenü“ wählen: Das Hauptmenü öffnet sich
      direkt, ohne Umweg über das Zufallsmenü.

## Notizen zur Umsetzung

- `SpokenResult` enthält neben `nameOf` die Ansagen beim Öffnen (`onOpening`) und beim
  Wiederholen (`onRepeating`), damit `KeyboardWordingTest` sie ohne `PlayGame` prüfen kann.
- `KeyboardWordingTest.the_results_name_keys_and_no_gestures` verlangt kein „Drücke Enter“
  mehr in jeder Statistik, weil nur noch das Folgelevel einen Schluss hat. Der Menühinweis
  wird in `the_result_menu_names_keys_and_no_gestures` geprüft.
- `RandomModeTest.dying_in_the_random_mode_offers_the_same_three_entries` stirbt mit 4
  Zombies drei Kacheln vor dem Fahrstuhl (Seed 11). Der Tod trat bei 3 bis 5 Zombies und
  1 bis 3 Kacheln Abstand zuverlässig ein.

- Nach der ersten Rückmeldung: Ohne Auswahl fiel `PageScreen` auf die alte Darstellung
  zurück (Tabelle im gleitenden Slot). Deshalb trägt `RecordScreen` jetzt einen
  `ButtonSlot`, der auch leer sein kann. Die Ansagezeile ist auf diesem Bildschirm
  ausgeblendet, weil der lange Text unter dem Knopf störte.

## Verweise

- `docs/agents/plans/2026-12-28-zufallsmodus.md` (LF-033): Zufallsmenü und Ablauf nach
  der Runde.
- `docs/agents/plans/2026-12-28-tastatursteuerung-am-pc.md`: Tastenkontexte.
- `application/PauseScreen.java`: Vorbild für ein Drehmenü mit festem Inhalt und Knopf.
- `docs/design.md`: Ablauf am Rundenende.
