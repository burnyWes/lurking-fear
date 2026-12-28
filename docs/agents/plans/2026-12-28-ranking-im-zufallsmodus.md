---
date: 2026-12-28T20:43:36+00:00
git_commit: a58095379ae0919edf2b17812b58b2e9d3492df5
branch: main
story: LF-040
topic: "Ranking für Zufallslevel aus Zeit, Erkundung und getöteten Zombies"
tags: [plan, random-mode, ranking, explored-map, statistics, record-screen, page-screen, docs]
status: ready
---

# PLAN: LF-040 — Ranking im Zufallsmodus

Erreicht man im Zufallsmodus den Fahrstuhl, bewertet das Spiel die Runde mit drei
Einzelrängen (Zeit gemessen an der Levelgröße, Anteil der aufgedeckten Karte, Anteil der
getöteten Zombies) und einem Gesamtrang auf der Skala S, A, B, C, D. Grundlage ist die
Notiz „Levelerkundung im Zufallslevel.“ in `docs/notes.txt` und das Gespräch vom
28.12.2026.

## Akzeptanzkriterien

**Wann es einen Rang gibt**
- Nur im Zufallsmodus und nur, wenn der Fahrstuhl erreicht wurde. Bei Tod bleibt das
  Ergebnis wie heute, ohne Rang.
- Tutorial, Storymodus, Arcade und Highscore bleiben unverändert.

**Rangskala**
- S ab 90 %, A ab 75 %, B ab 60 %, C ab 40 %, darunter D. Die Schwellen gelten für alle
  Einzelränge und den Gesamtrang. Gerechnet wird mit dem genauen Anteil.

**Einzelwerte**
- Zeit: Sollzeit = 1 Sekunde je Bodenkachel des erzeugten Levels. Bis zur Sollzeit 100 %,
  danach gerade fallend bis 0 % beim Dreifachen der Sollzeit, darüber 0 %. Pausen zählen
  nicht (wie heute bei der Dauer).
  - Beispiel Sollzeit 3:00: 3:36 → 90 % (S), 4:30 → 75 % (A), 5:24 → 60 % (B),
    6:36 → 40 % (C), ab 9:00 → 0 % (D).
- Erkundung: aufgedeckte Bodenkacheln der Karte (wie im Pausemenü) geteilt durch alle
  Bodenkacheln des Levels.
- Zombies: endgültig getötete Zombies geteilt durch die Zombies im Level.
- Bei 0 Zombies entfällt der Zombiewert in Rechnung, Ansage und Anzeige.

**Gesamtrang**
- Durchschnitt der Prozentwerte (Zeit, Erkundung, Zombies), bei 0 Zombies nur aus Zeit und
  Erkundung; darauf dieselben Schwellen.

**Ansage**
- Mit Zombies: „Fahrstuhl erreicht. Rang A. Zeit S, Erkundung B, Zombies S. 2 von 3
  Zombies in 3 Minuten 12. 68 Prozent erkundet. 10 Schüsse, 8 Treffer, davon 2
  Kopfschüsse. Tippe, um zum Zufallsmodus zurückzukehren.“
- Ohne Zombies: „Fahrstuhl erreicht. Rang S. Zeit S, Erkundung A. 0 von 0 Zombies in
  2 Minuten 40. 82 Prozent erkundet. 0 Schüsse, 0 Treffer, davon 0 Kopfschüsse. Tippe, um
  zum Zufallsmodus zurückzukehren.“ Die heutige „x von y“-Angabe bleibt, nur der
  Zombierang fehlt.
- Im niedlichen Modus heißen Zombies „Einhörner“ (Rangteil „Einhörner S“), Kopfschüsse
  „Herztreffer“, wie heute über `EnemyNames`.
- Am PC lautet der Schluss „Drücke Enter, …“ wie heute.

**Bildschirm**
- Überschrift „Fahrstuhl erreicht“, darunter die Zeilen:

```
┌──────────────────────────────┐
│ FAHRSTUHL ERREICHT           │
│                              │
│ Rang              A          │  ← Buchstabe deutlich größer
│ Zeit          S, 3:12        │
│ Erkundung     B, 68 %        │
│ Zombies       S, 2 von 3     │
│ Schüsse       10             │
│ Treffer       8              │
│ Kopfschüsse   2              │
│                              │
│ Fahrstuhl erreicht. Rang A … │
└──────────────────────────────┘
```

- Bei 0 Zombies lautet die Zombiezeile „0 von 0“ ohne Rang.
- Prozente werden abgerundet angezeigt und angesagt (89,6 % → „89 %“, Rang A).
- Die Zeile „Dauer“ entfällt bei einem Rang und wird zu „Zeit“.
- Der heutige Bildschirm bei Tod im Zufallsmodus bleibt:

```
┌──────────────────────────────┐
│ GAME OVER                    │
│                              │
│ Zombies       1 von 3        │
│ Dauer         2:05           │
│ Schüsse       7              │
│ Treffer       4              │
│ Kopfschüsse   1              │
└──────────────────────────────┘
```

## Wesentliche Entscheidungen und Abwägungen

1. **Rang als Note S bis D, nur für diese Runde:**
   - Warum: Zufallslevel bleiben ohne Highscore (LF-033), der Rang ist trotzdem eine
     vergleichbare Rückmeldung.
   - Auswirkung: kein Port, kein Speicher.
2. **Drei Einzelränge und ein Gesamtrang aus dem Durchschnitt der Prozente:**
   - Warum: man hört, woran es lag; ein knappes A zählt weniger als ein starkes.
   - Auswirkung: `RandomRanking` hält die Anteile, die Ränge werden daraus abgeleitet.
3. **Sollzeit 1 s je Bodenkachel, linear bis zum Dreifachen:**
   - Warum: misst an der tatsächlichen Größe des erzeugten Levels, großzügig für Spiel nach
     Gehör.
   - Auswirkung: braucht die Bodenkachelzahl aus `GeneratedLevel.arena().floorTiles()`.
4. **Rang nur bei erreichtem Fahrstuhl:**
   - Warum: ein früher Tod soll keinen guten Zeitwert bringen.
5. **0 Zombies: Zombiewert entfällt:**
   - Warum: es gab nichts zu bewerten, „Zombies S“ ohne Zombie wäre irreführend.
   - Auswirkung: `Optional<Share>` für den Zombieanteil.
6. **Ranking in der Domäne:** `Share`, `Rank`, `RandomRanking` als reine Wertobjekte.
   - Warum: reine Fachregel, test-getrieben ohne Fakes.
   - Auswirkung: `RoundStatistics` bleibt unverändert, weil auch der Highscore es
     speichert; der Erkundungsanteil kommt aus `ExploredMap.exploration()`.
7. **Abgerundete Prozentanzeige:**
   - Warum: angezeigter Wert und Rang dürfen sich nicht widersprechen (kein „90 %, A“).
8. **Hervorhebung als Zeile in `RecordScreen`:** optionale erste Zeile, die `PageScreen`
   mit eigener CSS-Klasse und großer Schrift zeigt.
   - Warum: kleinster Eingriff in den Bildschirmaufbau, Highscore-Bildschirm unverändert.
9. **Briefing und Zufallsmenü unverändert:** die Sollzeit wird nicht verraten.

## Ausgangslage

```
Round (ExploredMap: reveal je Frame, Round.java:149)
   │  Fahrstuhl erreicht oder tot
   ▼
RoundStatistics(ending, kills, duration, shots, hits, headshots)
   │
   ▼  PlayGame.java:893–900
SpokenStatistics.of(statistics, newHighscore, mood, level, controls)
RecordScreen(ShownResult.headingOf(...), ShownRecord.rowsOf(statistics, mood, level))
```

- `ExploredMap.revealedFloor()` (`ExploredMap.java:44`) liefert die aufgedeckten
  Bodenkacheln; die Arena kennt sie über `Arena.floorTiles()` (`Arena.java:172`).
  `Round.exploredMap()` (`Round.java:135`) gibt die Karte heraus.
- Die Ausgangskachel wird vor `hasReachedExit()` aufgedeckt (`Round.java:149–150`).
- `RoundStatistics.kills()` zählt nur endgültig tote Zombies (LF-036).
- `PlayedLevel.Random.zombiesInAll()` kennt die Zombiezahl des Levels.
- `SpokenStatistics` und `ShownRecord` bauen für Zufallsrunden schon „x von y“.
- `RecordScreen(heading, rows)` wird in `PageScreen.java:235` als Tabelle `.record`
  gezeigt (`index.html:59–61`).

## Zielbild

```
Round ──▶ RoundStatistics + ExploredMap.exploration() (Share)
                   │
   PlayGame: level ist Random und ending EXIT_REACHED?
                   │ ja
                   ▼
   RandomRanking.of(GeneratedLevel, RoundStatistics, Share exploration)
     ├─ time()        Share  ── Rank.of
     ├─ exploration() Share  ── Rank.of
     ├─ zombies()     Optional<Share> ── Rank.of
     └─ overall()     Rank   (Durchschnitt der vorhandenen Anteile)
                   │
                   ▼
   SpokenStatistics.of(..., Optional<RandomRanking>)
   RecordScreen(heading, Optional<RecordRow> highlight, rows)
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Share.java` (neu) — `record Share(double value)` mit Prüfung 0 ≤ value ≤ 1,
    `of(int part, int whole)`, `average(List<Share>)`, `wholePercent()` (abgerundet).
  - `Rank.java` (neu) — enum `S, A, B, C, D` mit `of(Share)` (Schwellen 0,90 / 0,75 /
    0,60 / 0,40) und `letter()`.
  - `RandomRanking.java` (neu) — `record RandomRanking(Share time, Share exploration,
    Optional<Share> zombies)`; `of(GeneratedLevel, RoundStatistics, Share exploration)`,
    `timeShare(Milliseconds duration, int floorTiles)`, `overall()`, `timeRank()`,
    `explorationRank()`, `zombieRank()`.
  - `ExploredMap.java` — `exploration()`: `Share.of(revealed.size(),
    arena.floorTiles().size())`.
  - `RecordScreen.java` — zusätzliches Feld `Optional<RecordRow> highlight`; zweiter
    Konstruktor `RecordScreen(heading, rows)` ohne Hervorhebung für Highscore und übrige
    Modi.
- `src/main/java/lurkingfear/game/application`
  - `SpokenStatistics.java` — Rangteil und „x Prozent erkundet.“ bei vorhandenem Ranking.
  - `ShownRecord.java` — Zeilen mit Rang („S, 3:12“, „B, 68 %“, „S, 2 von 3“) und
    Hervorhebungszeile „Rang“.
  - `PlayGame.java` — Ranking berechnen und durchreichen (`PlayGame.java:893–900`).
- `src/main/java/lurkingfear/game/infrastructure/page`
  - `PageScreen.java` — Hervorhebungszeile mit eigener Klasse `record-highlight`.
- `src/main/webapp/index.html` — CSS für `.record-highlight td`.
- Tests: `ShareTest`, `RankTest`, `RandomRankingTest`, `ExploredMapTest`,
  `SpokenStatisticsTest`, `ShownRecordTest`, `ScreenTest`, `RandomModeTest`.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Rang in Ansage und Ergebnistabelle

Abhängigkeiten: keine

Nach erreichtem Fahrstuhl im Zufallsmodus werden Einzelränge, Gesamtrang und Erkundung
angesagt und als normale Tabellenzeilen angezeigt (noch ohne große Schrift).

**Aufgaben**:
- [x] `Share` test-getrieben: `of(3, 4)` = 0,75; `of(0, 0)` wirft; Werte außerhalb 0…1
  werfen; `wholePercent()` rundet ab (0,896 → 89, 1,0 → 100); `average` von 0,76 / 0,61 /
  1,0 ≈ 0,79.
- [x] `Rank` test-getrieben: Grenzen genau auf und knapp unter jeder Schwelle (0,90 → S,
  0,8999 → A, 0,75 → A, 0,60 → B, 0,40 → C, 0,3999 → D, 0 → D); `letter()` liefert „S“ …
  „D“.
- [x] `RandomRanking.timeShare` test-getrieben mit Sollzeit 180 s (180 Bodenkacheln):
  0 s und 180 s → 1,0; 216 s → 0,9; 270 s → 0,75; 540 s → 0; 900 s → 0.
- [x] `RandomRanking.of` test-getrieben: Zombieanteil = `kills.countOf(ZOMBIE)` /
  `level.zombies().size()`; bei 0 Zombies `zombies()` leer und `overall()` aus Zeit und
  Erkundung; Beispiel Zeit 0,76, Erkundung 0,61, Zombies 1,0 → `overall()` A; Ränge je
  Einzelwert. Level für den Test über `MazeGenerator.generate` mit `SeededRandomness`
  oder ein kleines `GeneratedLevel` aus `Arena.withFloor`.
- [x] `ExploredMap.exploration()` test-getrieben in `ExploredMapTest`: Start in einem
  Gang deckt nur Nachbarn auf → Anteil < 1; nach Ablaufen aller Kacheln → 1,0.
- [x] `SpokenStatistics.of` um `Optional<RandomRanking> ranking` erweitern. Mit Ranking:
  nach „Fahrstuhl erreicht.“ folgt „Rang A.“, dann „Zeit S, Erkundung B, Zombies S.“
  (ohne Zombies: „Zeit S, Erkundung A.“), nach der Dauer „68 Prozent erkundet.“.
  Bisherige Aufrufer übergeben `Optional.empty()`. Tests in `SpokenStatisticsTest`:
  gruselig mit Zombies, niedlich („Einhörner S“), 0 Zombies, Tod ohne Ranking unverändert,
  PC-Schluss „Drücke Enter“.
- [x] `ShownRecord.rowsOf(round, mood, level, Optional<RandomRanking>)`: mit Ranking Zeilen
  „Rang“ = Buchstabe, „Zeit“ = „S, 3:12“, „Erkundung“ = „B, 68 %“, Zombiezeile
  „S, 2 von 3“ (bei 0 Zombies „0 von 0“), dann Schüsse, Treffer, Kopfschüsse; ohne
  Ranking unverändert. Tests in `ShownRecordTest`.
- [x] `PlayGame` (`PlayGame.java:893–900`): bei `PlayedLevel.Random` und `EXIT_REACHED`
  `RandomRanking.of(random.level(), statistics, round.exploredMap().exploration())`
  berechnen und an `SpokenStatistics` und `ShownRecord` geben, sonst `Optional.empty()`.
- [x] `RandomModeTest`: der vorhandene echte Lauf bis zum Fahrstuhl sagt „Rang “ an und
  zeigt die Zeilen „Rang“, „Zeit“, „Erkundung“; ein Tod im Zufallsmodus zeigt keinen Rang.
- [x] `docs/design.md`, Abschnitt „Zufallsmodus“ (`design.md:373`): Ergebnis mit Rang,
  Sollzeit, Schwellen, Erkundung, 0-Zombie-Fall, keine Rangangabe bei Tod.
- [x] `docs/levels/zufall.md`: Abschnitt „Ranking“ mit Formeln und dem Sollzeit-Beispiel.

**Automatisierte Verifikation**:
- [x] `ShareTest`, `RankTest`, `RandomRankingTest`, `ExploredMapTest`,
  `SpokenStatisticsTest`, `ShownRecordTest`, `RandomModeTest` laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün (inklusive `ArchitectureTest`).

**Manuelle Verifikation**:
- [ ] Auf dem Handy ein kleines Zufallslevel bis zum Fahrstuhl spielen: Ansage beginnt
  mit „Fahrstuhl erreicht. Rang …“, nennt die Einzelränge und den Erkundungsanteil.
- [ ] Ein Level mit 0 Zombies spielen: kein Zombierang in Ansage und Tabelle.
- [ ] Im Zufallsmodus sterben: Ergebnis wie bisher, ohne Rang.

### Phase 2: Großer Gesamtrang

Abhängigkeiten: Phase 1

Der Buchstabe des Gesamtrangs erscheint deutlich größer als die übrigen Tabellenwerte.

**Aufgaben**:
- [x] `RecordScreen` um `Optional<RecordRow> highlight` erweitern, Konstruktor
  `RecordScreen(heading, rows)` setzt `Optional.empty()`. Test in `ScreenTest`: die
  Hervorhebung wird übernommen, ohne sie bleibt sie leer.
- [x] `ShownRecord` liefert die Rangzeile getrennt als Hervorhebung (z. B.
  `highlightOf(Optional<RandomRanking>)`) statt als erste normale Zeile; `PlayGame` reicht
  sie an `RecordScreen` weiter. Tests in `ShownRecordTest` und `RandomModeTest` anpassen.
- [x] `PageScreen.slotWith(...)`: eine vorhandene Hervorhebung als erste Tabellenzeile mit
  Klasse `record-highlight` rendern.
- [x] `index.html`: `.record-highlight td { font-size: 2.5em; line-height: 1; }` (Wert am
  Handy so wählen, dass Tabelle und Überschrift auf ein iPhone im Hochformat passen).
- [x] `docs/design.md`: großer Buchstabe beim Gesamtrang ergänzen.
- [x] `docs/notes.txt`: „Levelerkundung im Zufallslevel.“ auf `x` setzen und nach DONE
  verschieben.

**Automatisierte Verifikation**:
- [x] `ScreenTest`, `ShownRecordTest`, `RandomModeTest` laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Auf dem Handy im Hochformat: Der Gesamtrang steht als großer Buchstabe in der ersten
  Zeile, alle Zeilen sind ohne Abschneiden sichtbar, auch mit invertierten Farben.
- [ ] Am PC im Browser: dieselbe Anzeige, Enter führt zurück ins Zufallsmenü.

## Notizen zur Umsetzung

- `SpokenStatistics.of` hat eine zusätzliche Überladung mit `Optional<RandomRanking>`; die
  bisherige Signatur bleibt und reicht `Optional.empty()` weiter, statt alle Aufrufer zu
  ändern.
- Die Regel „Rang nur im Zufallsmodus bei erreichtem Fahrstuhl“ steckt in
  `PlayedLevel.rankingOf` und ist in `PlayedLevelTest` abgedeckt. Ein echter Tod im
  Zufallsmodus lässt sich in `RandomModeTest` nicht verlässlich herbeiführen (Zombies
  schlafen, bis sie den Spieler sehen), deshalb dort kein eigener Todeslauf.
- Die Hervorhebung nutzt `font-size: 2em` statt 2,5em, damit Überschrift, große Rangzeile
  und sechs Tabellenzeilen sicher auf ein iPhone im Hochformat passen; bei der manuellen
  Prüfung ggf. nachjustieren.

## Verweise

- `docs/notes.txt` — „Levelerkundung im Zufallslevel.“
- `docs/agents/plans/2026-12-28-zufallsmodus.md` — Zufallsmodus (LF-033)
- `docs/agents/plans/2026-12-28-karte-im-pausemenue.md` — aufgedeckte Karte
- `docs/agents/plans/2026-12-28-zombies-stehen-wieder-auf.md` — Kills erst beim
  endgültigen Tod (LF-036)
- `src/main/java/lurkingfear/game/domain/ExploredMap.java`
- `src/main/java/lurkingfear/game/application/PlayGame.java:893`
