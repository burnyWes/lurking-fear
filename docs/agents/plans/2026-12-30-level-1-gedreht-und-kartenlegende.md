---
date: 2026-12-30T22:20:50+00:00
git_commit: 653a0012a68836e22b6fa060ee70773a0c734d34
branch: main
story: LF-046
topic: "Level 1 nach neuer Karte umbauen, um 180° drehen, Startblickrichtung je Level und Kartenlegende"
tags: [plan, story, arena, heading, docs, levels]
status: ready
---

# PLAN: LF-046 — Level 1 gedreht und Kartenlegende

Der Nutzer hat Level 1 in `docs/levels/level-1.md` neu gezeichnet (Stand im Arbeitsbaum
vom 30.12.2026). Das Level wird nach dieser Zeichnung gebaut und dabei samt Raumelementen
um 180° gedreht. Weil der Spieler danach mit dem Gesicht zur Wand stünde, bekommt jedes
Level eine Startblickrichtung; Level 1 startet mit Blick nach Süden. Außerdem werden alle
Level-Dateien in `docs/levels/` auf ein knappes Format gebracht, die Lesart steht künftig
einmal in `docs/levels/legende.md`.

## Akzeptanzkriterien

**Level 1**
- Level 1 entspricht der neuen Zeichnung, um 180° gedreht (Spalte c → 8 − c,
  Zeile r → 9 − r): Start auf (7, 9), Zombie auf (0, 0), Ausgang auf (0, 1), Raum über
  die Spalten 5 bis 8 und die Zeilen 5 bis 9, Gang in Spalte 8 (Zeilen 0 bis 4) und in
  Zeile 0 (Spalten 0 bis 8).
- Die Raumelemente sind mitgedreht:
  - Fenster: Nordwand bei (6, 9), Ostwand bei (8, 7) und (8, 2), Südwand bei (2, 0) und
    (6, 0).
  - Neonröhren über (6, 8), (7, 8), (6, 6), (7, 6), (8, 1), (4, 0) und (0, 0).
  - Tropfen auf (8, 0).
- Das Ereignisfeld 1 auf (8, 4) ist im Code normaler Boden. Es wird in einer eigenen
  Story umgesetzt (`docs/notes.txt`, Ereignisfelder).

**Startblickrichtung**
- Beim Start von Level 1 ist „vorne“ im Level Süden: Wer nach dem Start geradeaus läuft,
  läuft nach Süden, und Klänge werden entsprechend relativ zu „vorne“ verortet.
- Das gilt auch nach „Erneut versuchen“ und nach der Rückkehr aus der Pause.
- Tutorial, Arcade, Level 2, Tresor-Test und Zufallsmodus starten weiter mit Blick nach
  Norden; ihr Verhalten ändert sich nicht.

**Karten**
- `docs/levels/legende.md` erklärt Lesart, alle Zeichen beider Karten, die Lage der
  Fenster, die Blickrichtungszeile, Ereignisfelder, allgemeine Regeln und die Zuordnung
  Level-Datei → Quelle im Code.
- Jede Level-Datei hat das Format aus dem Abschnitt „Zielbild“: Titel, Linie,
  `## Layout`, Linie, `## Positionierung` mit Blickrichtungszeile, gegebenenfalls Linie
  und `## Erläuterungen`. Keine Zeilen- und Spaltenbeschriftung, keine eigene
  Zeichenliste, keine Koordinatenlisten der Raumelemente.
- Tropfen heißen in allen Karten `W` (Wasser), `T` ist nur noch der Tresor.
- `docs/design.md` enthält keine Kopie der Level-1-Karte mehr und beschreibt die
  Startblickrichtung.
- `gradlew build` ist grün.

## Wesentliche Entscheidungen und Abwägungen

1. **Startblickrichtung je Level:** `StoryLevel.startFacing()` liefert eine
   `CompassDirection` (Level 1: `SOUTH`, sonst `NORTH`). `PlayedLevel.startFacing()` gibt
   sie für Story-Levels weiter und für alle anderen Modi `NORTH`. `HeadingReference`
   bekommt neben der Gerätelage beim Start die Weltrichtung, die dann „vorne“ ist.
   - Warum: Nach der Drehung läge vorne die Wand. Die Richtung ist eine Eigenschaft des
     Levels wie Karte und Passwort, deshalb steht sie in `StoryLevel`. `RoundRules`
     bleibt unberührt, weil die Runde nur mit Weltwinkeln rechnet und „vorne“ allein in
     `PlayGame` aus der Gerätelage entsteht. Im Gespräch war `RoundRules` als Träger
     genannt. Das ist hier bewusst verfeinert, weil `RoundRules` drei Konstruktoren hat
     und die Information dort niemand liest.
   - Auswirkung: `PlayGame.startRound` legt „vorne“ mit der Startrichtung des Levels
     fest. Alle anderen Stellen, an denen „vorne“ neu festgelegt wird (Menüs, Pause,
     Ergebnismenü), bleiben bei Norden. Die Rückkehr aus der Pause stellt `roundFront`
     samt Weltrichtung wieder her.
2. **Zwei Karten je Level:** Layout (Boden, Wand, F, N, W) und Positionierung (P, Z, E,
   T, Ziffern).
   - Warum: Eine Kachel kann Spielgeschehen und Klangquelle zugleich tragen (Neonröhre
     über dem Zombie auf (0, 0)).
   - Auswirkung: Die „1“ wandert von der Umgebungskarte auf die Positionierung. Die
     Positionierung entspricht genau dem, was `Arena.drawn` liest, nur mit Leerzeichen
     zwischen den Spalten und mit Ziffern, die der Code als `0` führt.
3. **Notation:** „Blick beim Start: <Richtung>“ unter der Positionierung, `W` = Wasser
   (Tropfen), `T` = Tresor, Ziffern = Ereignisfelder (Text unter „Erläuterungen“, im
   Spiel noch nicht ausgewertet), keine Zeilen- und Spaltenbeschriftung, links zwei
   Zeichen Rand für Fenster an der Westwand. Abschnitte mit Überschrift und zusätzlich
   einer Linie aus Bindestrichen davor.
4. **Ereignisfeld nur notiert:** Die Umsetzung folgt in einer eigenen Story.
5. **`design.md`:** Die Kartenkopie im Abschnitt „Level 1“ fällt weg, es bleibt der
   Verweis auf `level-1.md` wie bei Level 2. Der Satz „blickt nach Norden“ wird durch die
   Startblickrichtung ersetzt.
6. **`zufall.md`:** Bleibt eine Generatorbeschreibung. Nur das Beispiel-Level wird auf
   die neue Notation gebracht (Layout und Positionierung, `W` statt `T`, Verweis auf die
   Legende); Regeln, Größen und Ranking bleiben unverändert.

## Ausgangslage

- `Arena.STORY_LEVEL_ONE` und `STORY_LEVEL_ONE_FIXTURES`
  (`src/main/java/lurkingfear/game/domain/Arena.java:30`) beschreiben die alte Karte:
  Start (1, 0) im 3 × 3-Raum, Gang nach Norden in Spalte 0, oben nach Osten zu Zombie
  (8, 9) und Ausgang (9, 9).
- „Vorne“ entsteht in `PlayGame.fixFront`
  (`src/main/java/lurkingfear/game/application/PlayGame.java:1255`):
  `front = new HeadingReference(headingSource.currentFacing())`. `HeadingReference`
  rechnet `facing − startFacing`, die Weltrichtung beim Start ist also immer Norden
  (Winkel 0).
- `PlayGame.startRound` (`PlayGame.java:1126`) ruft `fixFront()` als Erstes auf. Die Pause
  merkt sich `roundFront` (`PlayGame.java:865`) und stellt ihn danach wieder her
  (`PlayGame.java:924`, `:979`).
- Tests mit festen Koordinaten aus Level 1: `ArenaTest` (rund 20 Stellen ab Zeile 165),
  `ZombieTest` (16 Stellen, Feld `levelOne`), `StoryRoundTest` (Zeilen 246 und 301),
  `PlayGameTest` (unter anderem Zeile 4422), `RoundRulesTest:99`, `StoryLevelTest:24`.
- Die Level-Dateien in `docs/levels/` wiederholen Lesart und Zeichenliste, führen
  Zeilen- und Spaltenbeschriftungen und listen die Raumelemente zusätzlich als
  Koordinaten. `T` bedeutet je nach Karte Tresor oder Tropfen.

## Zielbild

Level 1 im Code (`Arena.drawn`, Zeilen von oben):

```
"     00P0"
"     0000"
"     0000"
"     0000"
"     0000"
"        0"
"        0"
"        0"
"E       0"
"Z00000000"
```

`docs/levels/level-1.md`:

```
# Storymodus, Level 1

-------------------

## Layout

             F
           0 0 0 0
           N N 0 0
           0 0 0 0 F
           N N 0 0
           0 0 0 0
                 0
                 0
                 0 F
  0              N
  N 0 0 0 N 0 0 0 W
      F       F

-------------------

## Positionierung

           0 0 P 0
           0 0 0 0
           0 0 0 0
           0 0 0 0
           0 0 0 0
                 1
                 0
                 0
  E              0
  Z 0 0 0 0 0 0 0 0

Blick beim Start: Süden

-------------------

## Erläuterungen

1 = „Gut, jetzt raus hier und am Ende des Ganges rechts zum Fahrstuhl.“
```

Bei Levels ohne Erläuterungen entfallen die letzte Linie und der Abschnitt. Levels ohne
Raumelemente (Tutorial, Arcade, Tresor-Test) haben trotzdem ein Layout, nur ohne F, N
und W.

Ablauf beim Rundenstart:

```
startRound(chosen)
  └─ fixFrontFacing(chosen.startFacing())
       └─ front = new HeadingReference(gerätelage jetzt, SOUTH)
            └─ headingOf(facing) = facing − gerätelage beim Start + 180°
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `HeadingReference.java` — zweite Komponente `CompassDirection worldFront`, Konstruktor
    mit nur `startFacing` bleibt und setzt `NORTH`.
    - `headingOf` — addiert `worldFront.center()`.
  - `StoryLevel.java` — neue Methode `startFacing()`.
  - `Arena.java` — `STORY_LEVEL_ONE` und `STORY_LEVEL_ONE_FIXTURES` neu.
- `src/main/java/lurkingfear/game/application`
  - `PlayedLevel.java` — neue Methode `startFacing()`.
  - `PlayGame.java` — `startRound` legt „vorne“ mit der Startrichtung fest.
- `docs/levels/` — `legende.md` neu, alle Level-Dateien im neuen Format.
- `docs/design.md` — Abschnitte „Storymodus“ und „Level 1“.

Wiederverwendet wird `CompassDirection` mit `center()` für den Winkel der Richtung.

## Umsetzung

### Phase 1: Level 1 gedreht, mit Blick nach Süden

Abhängigkeiten: keine

Level 1 wird nach der neuen Zeichnung gebaut und gedreht, und der Spieler blickt beim
Start ins Level.

**Aufgaben**:
- [x] `HeadingReferenceTest`: fehlschlagender Test, dass eine Referenz mit Weltrichtung
  `SOUTH` die Gerätelage beim Start als 180° liefert und eine Drehung um 90° nach rechts
  als 270°. Ein weiterer Test hält fest, dass der bisherige Konstruktor Norden bedeutet.
- [x] `HeadingReference` um `CompassDirection worldFront` erweitern:
  ```java
  public record HeadingReference(Angle startFacing, CompassDirection worldFront) {
    public HeadingReference(Angle startFacing) {
      this(startFacing, CompassDirection.NORTH);
    }

    public Heading headingOf(Angle facing) {
      return new Heading(facing.minus(startFacing).plus(worldFront.center()));
    }
  }
  ```
- [x] `Angle.plus` gibt es noch nicht (nur `minus`, `opposite`, `reducedBy`): zuerst
  ein Test in `AngleTest`, dann `plus` passend zu `minus` anlegen.
- [x] `StoryLevelTest`: fehlschlagender Test, dass `ONE` nach `SOUTH` blickt und `TWO`
  sowie `SAFE_TEST` nach `NORTH`. Danach `StoryLevel.startFacing()` umsetzen.
- [x] `PlayedLevel.startFacing()`: `Story` liefert `level().startFacing()`, alle anderen
  Modi `NORTH`.
- [x] `PlayGameTest`: fehlschlagender Test, dass nach dem Start von Level 1 ohne Drehung
  des Geräts der Spieler beim Laufen nach Süden geht (Position sinkt in der Zeile). Ein
  weiterer Test zeigt, dass das nach der Rückkehr aus der Pause und nach „Erneut
  versuchen“ weiter gilt. Ein dritter Test zeigt, dass Level 2 weiter nach Norden
  startet.
- [x] `PlayGame`: `fixFront` bekommt eine Variante mit Weltrichtung, `startRound` ruft
  sie mit `chosen.startFacing()` auf. Die übrigen Aufrufe von `fixFront()` bleiben.
- [x] `ArenaTest`: die Tests zu Level 1 auf die neue Karte umziehen. Gleiche Absicht,
  neue Koordinaten: Laufen gegen Wände und Ecken, Wandsummen im Gang, Raumkacheln,
  Laufwege, `fixtures()` mit der vollständigen neuen Liste.
- [x] `Arena.STORY_LEVEL_ONE` und `STORY_LEVEL_ONE_FIXTURES` auf die gedrehte Karte
  setzen (Zielbild oben, Raumelemente laut Akzeptanzkriterien).
- [x] `ZombieTest`, `StoryRoundTest` und `PlayGameTest` (unter anderem
  `ambienceAround` bei Zeile 4422) auf die neuen Koordinaten umstellen. Wo ein Test nur
  einen Gang oder eine Sichtlinie braucht, die neue Lage im Gang in Spalte 8 oder
  Zeile 0 nehmen.
- [x] `docs/design.md`, Abschnitt „Level 1“: Kartenkopie entfernen, auf
  `docs/levels/level-1.md` verweisen. „blickt nach Norden“ ersetzen durch: Der Spieler
  startet in der Mitte von P und blickt in die Startrichtung des Levels
  (`StoryLevel.startFacing`), „vorne“ wird beim Start festgelegt. Die Neonröhre hängt
  nicht mehr über dem Ausgang, der Satz dazu entfällt.
- [x] `docs/design.md`, Abschnitt „Storymodus“: „Ein weiteres Level braucht nur einen
  neuen Wert in `StoryLevel` und eine Karte in `Arena`“ um die Startrichtung ergänzen.

**Automatisierte Verifikation**:
- [x] `HeadingReferenceTest`, `StoryLevelTest`, `ArenaTest`, `ZombieTest`,
  `StoryRoundTest`, `PlayGameTest` laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün (inklusive Architekturtest).

**Manuelle Verifikation**:
- [ ] Level 1 starten: Geradeaus laufen führt in den Raum, der Gang liegt vorne rechts.
  Am Ende des Gangs geht es nach rechts zum Fahrstuhl.
- [ ] Die Karte im Pausemenü zeigt das gedrehte Level.

### Phase 2: Kartenlegende und aufgeräumte Level-Dateien

Abhängigkeiten: Phase 1

Die Lesart steht einmal in der Legende, die Level-Dateien enthalten nur noch das Level.

**Aufgaben**:
- [x] `docs/levels/legende.md` anlegen mit:
  - Aufbau einer Level-Datei: Layout, Positionierung, Erläuterungen, jeweils mit Linie
    und Überschrift.
  - Lesart: Norden oben, unterste Kartenzeile = Zeile 0, linke Kachelspalte = Spalte 0,
    eine Kachel = 1 m × 1 m, Kacheln durch ein Leerzeichen getrennt, Leerzeichen an einer
    Kachelstelle = Wand, links zwei Zeichen Rand.
  - Layout-Zeichen: `0` Boden, `F` Fenster (steht auf der Wandstelle neben der Kachel,
    deren Wand es trägt, auch oberhalb der obersten und unterhalb der untersten Zeile),
    `N` Neonröhre über der Kachelmitte, `W` Wasser (Tropfen, Kachelmitte).
  - Positionierungszeichen: `0` Boden, `P` Spieler (Start), `Z` Zombie, `E` Ausgang
    (Fahrstuhl), `T` Tresor, Ziffern `1` bis `9` Ereignisfelder (Text unter
    „Erläuterungen“, im Spiel noch nicht ausgewertet, dort normaler Boden).
  - Zeile „Blick beim Start: <Richtung>“: Diese Weltrichtung ist beim Start „vorne“.
  - Allgemeine Regeln: Zombies im Storymodus und im Zufallsmodus schlafen, bis sie den
    Spieler sehen; der Ausgang pingt alle drei Sekunden; mit Tresor pingt erst der Tresor
    und nach dem Öffnen der Ausgang.
  - Zuordnung Level-Datei → Quelle: `tutorial.md` → `Arena.tutorial()`,
    `RoundRules.tutorial()`; `arcade.md` → `Arena.arcade()`, `RoundRules.arcade()`;
    `level-1.md` → `Arena.storyLevelOne()`; `level-2.md` → `Arena.storyLevelTwo()`;
    `safe-test.md` → `Arena.storySafeTest()`; `zufall.md` → `MazeGenerator.generate`;
    Startrichtung → `StoryLevel.startFacing()`.
- [x] `docs/levels/level-1.md` exakt wie im Zielbild.
- [x] `docs/levels/level-2.md` ins neue Format: Layout mit `W` statt `T`, Positionierung,
  „Blick beim Start: Norden“. Die Koordinatenlisten, die Sätze zur Sackgasse und zu den
  zwei Wegen und die Zombie-Liste fallen weg.
- [x] `docs/levels/safe-test.md` ins neue Format, Erläuterung: erreichbar nur über
  „Spiel laden“ mit dem Passwort unten, unten, oben, oben.
- [x] `docs/levels/tutorial.md` ins neue Format. Erläuterungen: Es steht immer nur ein
  Zombie im Raum, er bewegt sich nicht; die Z-Felder sind die Plätze der Reihe nach,
  von unten nach oben, 5 s nach jedem Tod; nach 5 Zombies geschafft, kein Ausgang.
- [x] `docs/levels/arcade.md` ins neue Format. Erläuterungen: Start genau auf der Ecke
  zwischen (9, 9), (10, 9), (9, 10) und (10, 10), P steht auf (10, 10); Gegner erscheinen
  gemischt in zufälliger Richtung 0,5 m vor dem Rand nach dem Arcade-Zeitplan; kein
  Ausgang.
- [x] `docs/levels/zufall.md`: Beispiel-Level auf Layout und Positionierung umstellen
  (Raumkacheln `R` bleiben als Erläuterung des Beispiels), `W` statt `T`, eigene
  Zeichenliste durch Verweis auf `legende.md` ersetzen; Generatorregeln und Ranking
  unverändert. Schritt 6.3 spricht weiter von „Tropfen“.
- [x] `docs/design.md`, Abschnitt „Storymodus“: Der Satz über die Zeichnungen in
  `docs/levels/` nennt Layout, Positionierung und Erläuterungen sowie `legende.md`.

**Automatisierte Verifikation**:
- [x] `docs/levels/legende.md` existiert.
- [x] In `docs/levels/*.md` kommt keine Zeile mehr vor, die mit `Zeile ` beginnt, und
  kein `Spalte 0` als Beschriftung (`grep`).
- [x] Jede Level-Datei außer `zufall.md` enthält `## Layout`, `## Positionierung` und
  genau eine Zeile `Blick beim Start:` (`grep`).
- [x] `gradlew build` läuft grün.

## Notizen zur Umsetzung

- Das Zielbild von `level-1.md` war ab Zeile 1 aufwärts um ein Zeichen nach links
  verrutscht und zeigte die Neonröhren im Raum als `N N 0 0`. Umgesetzt ist die Lage aus
  den Akzeptanzkriterien ((6, 8), (7, 8), (6, 6), (7, 6)) mit durchgehend gleicher
  Spaltenausrichtung. Die Karten stehen in Codeblöcken, damit Markdown sie nicht umbricht.
- Auch der Abschnitt „Raumklänge“ in `design.md` enthielt eine Kopie der Level-1-Karte;
  sie ist durch die allgemeinen Regeln und den Verweis auf `docs/levels/` ersetzt.
- „Level 2 startet weiter nach Norden“ deckt der bestehende Test
  `after_level_one_a_tap_starts_level_two_with_the_arcade_music` ab (Blickrichtung 0°).

## Verweise

- Planungsgespräch vom 30.12.2026
- `docs/notes.txt` — Ereignisfelder (eigene Story)
- `docs/agents/plans/2026-12-27-storymodus-level-1.md` (LF-028)
- `docs/agents/plans/2026-12-27-raumklaenge-level-1.md` (LF-029)
- `docs/agents/plans/2026-12-30-tresor-im-testlevel.md` (LF-045)
