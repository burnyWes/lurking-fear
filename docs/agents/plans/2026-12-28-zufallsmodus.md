---
date: 2026-12-28T08:03:44+00:00
git_commit: 1a102a73facbc87359e746701e511d02985f58dd
branch: main
story: LF-033
topic: "Zufallsmodus mit wählbarer Levelgröße und Zombiezahl"
tags: [plan, main-menu, random-menu, maze-generator, arena, round-rules, briefing, statistics, settings, play-game, docs]
status: ready
---

# PLAN: LF-033 — Zufallsmodus

Ein vierter Spielmodus „Zufall“ zwischen Story und Arcade. Er öffnet ein eigenes Menü, in
dem man Levelgröße und Zombiezahl wählt. „Start“ zeigt ein Briefing, ein Tippen startet
ein frisch erzeugtes Labyrinth mit Räumen, Raumklängen, schlafenden Zombies und einem
pingenden Fahrstuhl als Ziel. Grundlage ist die Notiz „Randomize-Modus einbauen“ in
`docs/notes.txt` und das Gespräch vom 27. und 28.12.2026.

## Akzeptanzkriterien

**Hauptmenü**
- Das Hauptmenü lautet von links nach rechts: Tutorial, Storymodus, Zufallsmodus,
  Arcade-Modus, Highscore, Optionen. Vorne bleibt der Storymodus, der Zufallsmodus liegt
  30° rechts davon.

**Zufallsmenü**
- Tippen auf „Zufallsmodus“ öffnet das Zufallsmenü mit den Punkten Zurück, Levelgröße,
  Zombies, Start (von links nach rechts). Vorne ist „Start“.
- Beim Öffnen wird angesagt: „Zufallsmodus. Dreh dich, um zu wählen, wische nach rechts
  oder links zum Ändern, tippe zum Bestätigen. Start: Mittel, 3 Zombies.“
- Beim Drehen auf einen Punkt wird angesagt: „Zurück“, „Levelgröße: Mittel“,
  „Zombies: 3“ bzw. „Zombies: Zufällig“, „Start: Mittel, 3 Zombies“.
- Auf „Levelgröße“ ändert Wischen nach rechts/links die Größe Klein ↔ Mittel ↔ Groß, auf
  „Zombies“ die Zahl 0 … Höchstwert, danach „Zufällig“. An den Enden bleibt der Wert
  stehen und wird erneut angesagt.
- Höchstwerte: Klein 5, Mittel 10, Groß 15. Wird die Größe verkleinert und liegt die
  Zahl darüber, wird sie gekappt: „Levelgröße: Klein. Zombies auf 5 gesenkt.“
  „Zufällig“ bleibt beim Größenwechsel „Zufällig“.
- Tippen auf „Levelgröße“ oder „Zombies“ sagt „Wische nach rechts oder links, um zu
  ändern.“ Tippen auf „Zurück“ führt ins Hauptmenü, Tippen auf „Start“ ins Briefing.
- Nach oben wischen wiederholt Titel, gewählten Punkt und Bedienhinweis.
- Größe und Zombies werden bei jeder Änderung gespeichert und nach einem Neustart der App
  wiederhergestellt. Standard: Mittel, 3 Zombies.

**Briefing**
- Überschrift „Zufall — Ein unbekanntes Stockwerk“, Text wie unter *Briefing-Texte*, in
  gruseliger oder niedlicher Fassung, mit passendem Anzahl-Satz.
- Bei „Zufällig“ verrät das Briefing die Zahl nicht.

**Level**
- Jeder Start erzeugt ein neues Level: ein Gänge-Labyrinth (1 m breit) mit eingestreuten
  Räumen von 2 × 2 bis 5 × 5 Kacheln.
- Größen: Klein 11 × 11 (2 Räume), Mittel 17 × 17 (4 Räume), Groß 25 × 25 (7 Räume).
- Jede Bodenkachel ist von jeder anderen erreichbar. Die Räume schaffen Querverbindungen.
- Der Spieler startet auf einer zufälligen Gangkachel (nicht in einem Raum).
- Der Ausgang liegt zufällig unter den Kacheln im Drittel mit dem weitesten Laufweg vom
  Start und pingt alle drei Sekunden, gedämpft hinter Wänden.
- Zombies liegen auf verschiedenen Kacheln, nicht auf dem Ausgang, mindestens 5 Kacheln
  Laufweg vom Start entfernt und ohne Sichtlinie zum Start. Sie schlafen, bis sie den
  Spieler sehen, wie im Storymodus.
- „Zufällig“ würfelt beim Start: Klein 2–5, Mittel 4–10, Groß 5–15.
- Raumklänge:
  - Fenster in Außenwänden, etwa eins je 15 m Außenwand, mindestens eins
  - eine Neonröhre über jedem Raum, weitere an Gangkreuzungen
  - ein oder zwei Tropfen, bevorzugt in Sackgassen
  - zwischen zwei Raumklängen mindestens 4 m Abstand
- Man startet mit frischer Ausrüstung, es läuft die Arcade-Musik, die Statusansage ist
  die des Storymodus.

**Ergebnis**
- Der Ergebnisbildschirm zeigt Dauer, „x von y“ Zombies, Schüsse, Treffer, Kopfschüsse.
  Bei „Zufällig“ wird y erst hier verraten. Kein Highscore.
- Ansage bei Erfolg „Fahrstuhl erreicht.“, bei Tod wie bisher, zum Schluss
  „Tippe, um zum Zufallsmodus zurückzukehren.“
- Tippen führt zurück ins Zufallsmenü mit der letzten Einstellung, „Start“ ist gewählt.

## Briefing-Texte

Überschrift: „Zufall — Ein unbekanntes Stockwerk“

### Gruselig, erster Absatz

Der Fahrstuhl hält, wo er will. Die Türen öffnen sich auf ein Stockwerk, das du nicht
kennst. Kein Plan, keine Erinnerung, nur Gänge, Türen und Räume, die nach Staub riechen.
Irgendwo hier gibt es einen Fahrstuhl, der dich weiterbringt. Er piept alle drei
Sekunden, folge dem Ton. Klingt er dumpf, liegen Wände zwischen dir und ihm.
{Anzahl-Satz}

Anzahl-Satz gruselig:
- n ≥ 2: „Du bist nicht allein: {n} Zombies warten in der Dunkelheit. Sie schlafen, bis
  sie dich sehen.“
- n = 1: „Du bist nicht allein: 1 Zombie wartet in der Dunkelheit. Er schläft, bis er
  dich sieht.“
- Zufällig: „Du bist nicht allein: Unbekannt viele Zombies warten in der Dunkelheit. Sie
  schlafen, bis sie dich sehen.“
- n = 0: „Es ist still. Zu still. Aber du scheinst allein zu sein.“

### Niedlich, erster Absatz

Der Fahrstuhl hält, wo er will. Die Türen öffnen sich auf ein Stockwerk, das du nicht
kennst. Kein Plan, keine Erinnerung, nur Gänge, Türen und Räume, die nach Zuckerwatte
duften. Irgendwo hier gibt es einen Fahrstuhl, der dich weiterbringt. Er piept alle drei
Sekunden, folge dem Ton. Klingt er dumpf, liegen Wände zwischen dir und ihm.
{Anzahl-Satz}

Anzahl-Satz niedlich:
- n ≥ 2: „Du bist nicht allein: {n} Einhörner dösen hier herum. Sie wachen auf, sobald
  sie dich sehen.“
- n = 1: „Du bist nicht allein: 1 Einhorn döst hier herum. Es wacht auf, sobald es dich
  sieht.“
- Zufällig: „Du bist nicht allein: Unbekannt viele Einhörner dösen hier herum. Sie wachen
  auf, sobald sie dich sehen.“
- n = 0: „Kein Schnauben, kein Hufgetrappel. Du scheinst allein zu sein.“

### Zweiter Absatz (beide Stimmungen)

Halte den oberen Rand gedrückt, um in Blickrichtung zu laufen. Nach unten wischen
schießt, nach rechts wischen lädt nach, nach links wischen wechselt die Waffe, nach oben
wischen sagt den Status an, unten tippen pausiert.

## Wesentliche Entscheidungen und Abwägungen

1. **Labyrinth mit Räumen:** Gänge-Labyrinth, in das Räume von 2 × 2 bis 5 × 5
   freigeräumt werden.
   - Warum: Abwechslung, Platz für Kämpfe, Wandsummen bleiben in Gängen tragfähig.
   - Auswirkung: Generator in zwei Schritten, ungerade Seitenlängen 11, 17, 25.
2. **Drei Größenstufen:** Klein, Mittel, Groß; Standard Mittel.
   - Warum: kurze Ansagen, überschaubarer Test- und Laufzeitaufwand.
   - Auswirkung: `LevelSize` trägt Seitenlänge, Raumzahl und Höchstwert der Zombies.
3. **Zombiezahl 0 … Höchstwert, dann „Zufällig“:** gewürfelt vom unteren Drittel
   (aufgerundet) bis zum Höchstwert, verraten erst im Ergebnis.
   - Warum: 0 erlaubt reines Erkunden, „Zufällig“ hält die Spannung, ohne ein großes
     Level fast leer zu lassen.
   - Auswirkung: Ergebnis braucht „x von y“, Briefing einen Anzahl-Satz mit vier Fällen.
4. **Start auf Gangkachel, Ausgang im weitesten Drittel:** Laufweg per Breitensuche.
   - Warum: langer, aber unvorhersehbarer Weg.
   - Auswirkung: `Arena` bekommt eine öffentliche Laufweg-Messung.
5. **Zombies fair verteilt:** ≥ 5 Kacheln Laufweg, keine Sichtlinie zum Start.
   - Warum: man kann sich erst orientieren.
   - Auswirkung: Generator würfelt bei Engpass neu, notfalls das ganze Level.
6. **Raumklänge nach Regeln:** Fenster außen, Neonröhren in Räumen und an Kreuzungen,
   Tropfen in Sackgassen, Mindestabstand 4 m.
   - Warum: Orientierungspunkte im Labyrinth.
   - Auswirkung: eigener Generatorschritt mit eigenen Tests.
7. **Generator in der Domäne:** `MazeGenerator` mit `Randomness`.
   - Warum: reine Fachlogik, deterministisch testbar.
   - Auswirkung: `RoundRules.random(...)` nutzt denselben Aufbau wie `story(...)`.
8. **Eigener Speicher:** Port `RandomSetupStore`, eigener localStorage-Schlüssel.
   - Warum: die Einstellung gehört nicht zu den Optionen.
   - Auswirkung: `GameSettings` und `SettingsFormat` bleiben unverändert.
9. **Zufallsmenü nach Vorbild der Optionen, vorne „Start“:**
   - Warum: bekannte Bedienung, schnelle Folgerunden (Ergebnis → Tippen → Tippen → Tippen).
   - Auswirkung: neue Phase in `PlayGame`, Rückkehr nach dem Ergebnis ins Zufallsmenü.
10. **Kein Highscore, Ergebnis wie im Storymodus:**
    - Warum: Zufallslevel sind ungleich schwer.
    - Auswirkung: `isNewHighscore` bleibt auf Arcade beschränkt.

## Ausgangslage

```
Hauptmenü (DialMenu<MainMenuItem>, vorne STORY)
  Tutorial · Story · Arcade · Highscore · Optionen
        │ tippen (PlayGame.confirm, PlayGame.java:425)
        ▼
  LevelBriefing (BRIEFING) ──tippen──▶ startRound → Round.tutorial/story/arcade
                                              │
                                              ▼
                                  RecordScreen + SpokenStatistics
                                  ──tippen──▶ Hauptmenü (AWAITING_MENU)
                                             bzw. nächstes Story-Level
```

- `Arena` (`domain/Arena.java`) nimmt beliebige Bodenkacheln an, berechnet Wandflächen,
  Wandsummen, Sichtlinien (`canSee`) und Wege (`shortestPath`, privat, BFS). Erzeugt wird
  sie heute nur über `rectangle(...)` und `drawn(...)`; der Konstruktor ist privat.
- `RoundRules.story(StoryLevel)` (`RoundRules.java:79`) baut eine Runde aus einer Arena mit
  P/Z/E: `SpawnPoint.InSequence`, `SpawnSchedule.only(ZOMBIE, n, 0, 0)`,
  `mostEnemiesInAll = n`, Gehtempo 1 m/s, Ausgang.
- `SpawnStage` verlangt `places ≥ 1`, `SpawnPoint.InSequence` mindestens einen Ort — für
  0 Zombies braucht es eine Sonderbehandlung.
- `SpokenStatistics.of(..., Optional<StoryLevel>)` und `ShownRecord.rowsOf(...)` kennen
  kein „x von y“; `ShownResult.headingOf` zeigt bei `EXIT_REACHED` „Level geschafft“.
- `OptionsScreen` ist das Vorbild für ein Drehmenü mit Werten, die per Wischen geändert
  werden; `LocalStorageSettingsStore` + `SettingsFormat` das Vorbild für den Speicher.

## Zielbild

```
Hauptmenü
  Tutorial · Story · Zufall · Arcade · Highscore · Optionen
        │ tippen auf „Zufall“
        ▼
  Zufallsmenü (IN_RANDOM_MENU, RandomScreen)
    Zurück · Levelgröße · Zombies · Start(vorne)
        │ „Start“: MazeGenerator.generate(setup, randomness) → GeneratedLevel
        ▼
  LevelBriefing.random(...) ──tippen──▶ Round.under(RoundRules.random(level))
                                              │
                                              ▼
                              Ergebnis („x von y“, ohne Highscore)
                              ──tippen──▶ Zufallsmenü, „Start“ gewählt
```

Zufallsmenü auf dem Bildschirm (`MenuScreen`):

```
┌──────────────────────────────┐
│ Zufallsmodus                 │
│                              │
│   ┌──────────────────────┐   │
│   │ Start: Mittel,       │   │
│   │ 3 Zombies            │   │
│   └──────────────────────┘   │
└──────────────────────────────┘
```

Schematisches Beispiel eines mittleren Levels (17 × 17, Zeile 0 unten, P Start,
E Ausgang, Z Zombie, Leerzeichen Wand; von Hand gezeichnet, kein Generatorergebnis):

```
0 0 0 0 0   0 0 0 0 0 0 0 0 0 0 0 E
0       0   0                   0
0   0 0 0   0 0 0 0 0   0 0 0 0 0
0   0               0   0
0   0 0 0 0 0 0     0 0 0 0 0 0 0 0
0   0 0 0 0 0 0           0       0
0   0 0 0 0 0 0   0 0 0   0   0 0 0
0   0 0 0 0 0 0   0   0   0   0
0 0 0 0 0 0 0 0 0 0   0 0 0   0 Z 0
          0           0         0
0 0 0 0 0 0   0 0 0 0 0   0 0 0 0 0 0
0             0 0 0 0     0 0 0 0
0 0 0 0 0 0   0 0 0 0     0 0 0 0
          0   0 0 0 0     0 0 0 0
0 0 Z 0   0   0           0
0     0   0   0 0 0 0 0   0 0 0 0 0
0 0   0 0 0         P 0         0 0
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Level.java` — `RANDOM` ergänzen.
  - `MainMenuItem.java` — `RANDOM` zwischen `STORY` und `ARCADE`.
  - `LevelSize.java` (neu) — `SMALL(11, 2, 5)`, `MEDIUM(17, 4, 10)`, `LARGE(25, 7, 15)`:
    `sideLength()`, `rooms()`, `mostZombies()`, `fewestRolledZombies()` (Drittel
    aufgerundet), `larger()`, `smaller()` (an den Enden unverändert).
  - `ZombieCount.java` (neu) — `sealed interface` mit `Exact(int)` und `Rolled`:
    `next(LevelSize)`, `previous(LevelSize)`, `cappedTo(LevelSize)`,
    `resolve(LevelSize, Randomness)`.
  - `RandomSetup.java` (neu) — `record(LevelSize size, ZombieCount zombies)`,
    `defaults()`, `withLargerSize()`, `withSmallerSize()` (kappt), `withMoreZombies()`,
    `withFewerZombies()`.
  - `RandomSetupStore.java` (neu) — Port `Optional<RandomSetup> load()`,
    `void save(RandomSetup)`.
  - `RandomMenuItem.java` (neu) — `BACK, SIZE, ZOMBIES, START`, `fromLeftToRight()`,
    `front()` = `START`.
  - `GeneratedLevel.java` (neu) — `record(Arena arena, Tile start, Tile exit,
    List<Tile> zombies)` mit Prüfung, dass alles in der Arena liegt.
  - `MazeGenerator.java` (neu) — `GeneratedLevel generate(LevelSize, int zombies,
    Randomness)`.
  - `Arena.java` — `withFloor(Set<Tile>)` als öffentliche Fabrik,
    `walkingDistancesFrom(Tile)` (BFS, nutzt `floorNeighborsOf`), `floorTiles()`.
  - `RoundRules.java` — `random(GeneratedLevel)`; gemeinsamer privater Aufbau mit
    `story(...)`.
  - `Round.java` — `random(GeneratedLevel, Moment, Randomness)`.
- `src/main/java/lurkingfear/game/application`
  - `RandomScreen.java` (neu) — Zufallsmenü, nach dem Muster von `OptionsScreen`.
  - `SpokenRandomSetup.java` (neu) — Namen und Ansagen („Mittel“, „Zombies: Zufällig“,
    Kapp-Hinweis).
  - `PlayedLevel.java` (neu) — `sealed interface`: `Tutorial`, `Arcade`,
    `Story(StoryLevel)`, `Random(GeneratedLevel, RandomSetup)`; ersetzt die Paare
    `Level` + `Optional<StoryLevel>` in `PlayGame`, `LevelBriefing`, `SpokenStatistics`.
  - `LevelBriefing.java` — Zufallstext.
  - `SpokenStatistics.java`, `ShownRecord.java`, `ShownResult.java` — „x von y“,
    „Fahrstuhl erreicht“, Rückweg ins Zufallsmenü.
  - `PlayGame.java` — Phasen `IN_RANDOM_MENU`, `AWAITING_RANDOM_MENU`, neuer Port im
    Konstruktor.
- `src/main/java/lurkingfear/game/infrastructure`
  - `settings/LocalStorageRandomSetupStore.java` (neu), Schlüssel
    `lurking-fear.random-setup`.
  - `settings/RandomSetupFormat.java` (neu) — `size=medium;zombies=3` bzw.
    `zombies=random`.
  - `LurkingFear.java` — Store verdrahten.
- Tests: `FixedRandomness` für Einzelfälle; für Eigenschaftstests über viele Level ein
  neuer Test-Fake `SeededRandomness` (`java.util.Random` mit festem Startwert) in
  `src/test/java/lurkingfear/game/domain`.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Spielbares Zufallslabyrinth

Abhängigkeiten: keine

Von Hauptmenü über Zufallsmenü und Briefing in ein reines Gänge-Labyrinth (noch ohne Räume
und Raumklänge) und über das Ergebnis zurück ins Zufallsmenü.

**Aufgaben**:
- [x] `LevelSize` test-getrieben: Werte, `larger()`/`smaller()` mit Enden,
  `fewestRolledZombies()` = 2/4/5.
- [x] `ZombieCount` test-getrieben: `next` von 0 bis Höchstwert, dann `Rolled`, dort
  stehen bleiben; `previous` von `Rolled` auf Höchstwert, bei 0 stehen bleiben;
  `cappedTo` senkt nur zu hohe `Exact`-Werte; `resolve` liefert die Zahl bzw. würfelt
  im Bereich (mit `FixedRandomness` 0.0 → Untergrenze, 0.999 → Höchstwert).
- [x] `RandomSetup` test-getrieben: Standard Mittel/3, `withSmallerSize()` von Mittel/8
  ergibt Klein/5, `Rolled` bleibt erhalten.
- [x] `RandomMenuItem` mit `front()` = `START`.
- [x] `Arena.withFloor(Set<Tile>)`, `walkingDistancesFrom(Tile)` und `floorTiles()`
  test-getrieben in `ArenaTest` (Laufweg um eine Wand herum statt Luftlinie).
- [x] `SeededRandomness` als Test-Fake anlegen.
- [x] `MazeGenerator` test-getrieben, Schritt Labyrinth: Tiefensuche („recursive
  backtracker“) auf Zellen mit geraden Koordinaten, Durchbrüche auf den ungeraden
  Zwischenkacheln. Über 200 Startwerte je Größe prüfen:
  - Arena ist `sideLength × sideLength` groß, jede Bodenkachel erreichbar
  - Start ist Bodenkachel; Ausgang gehört zum Drittel der weitesten Laufwege vom Start
  - Zombies: richtige Anzahl, paarweise verschieden, nicht auf Ausgang oder Start,
    Laufweg ≥ 5, `canSee(start, zombie)` ist falsch
  - 0 Zombies liefert eine leere Liste
  - Bei unmöglicher Verteilung wird neu erzeugt; nach 50 Fehlversuchen
    `IllegalStateException` (Test mit einer künstlich zu hohen Zahl)
- [x] `GeneratedLevel` mit Gültigkeitsprüfung.
- [x] `RoundRules.random(GeneratedLevel)`: gemeinsamer Aufbau mit `story(...)`. Bei 0
  Zombies `mostEnemiesInAll = 0`, `SpawnSchedule.only(ZOMBIE, 1, …)` und
  `SpawnPoint.FixedSpot(Ausgangsmitte)`, damit nie gespawnt wird. Tests in
  `RoundRulesTest`: Werte übernommen; Runde ohne Zombies spawnt auch nach 60 s keinen.
- [x] `Round.random(...)`; ein `StoryRoundTest`-artiger Test: Ausgang erreicht beendet
  die Runde mit `EXIT_REACHED`.
- [x] `RandomSetupStore` (Port), `InMemoryRandomSetupStore` (Test-Fake in `application`).
- [x] `RandomSetupFormat` + `LocalStorageRandomSetupStore`; `RandomSetupFormatTest`:
  Hin- und Rückweg für alle Größen, Zahl und `random`; kaputter Text → leer; zu hohe Zahl
  für die Größe wird beim Lesen gekappt.
- [x] `SpokenRandomSetup`: „Klein/Mittel/Groß“, „Zombies: 3“, „Zombies: Zufällig“,
  „Start: Mittel, 3 Zombies“ (bei 1: „1 Zombie“, bei Zufällig: „zufällig viele Zombies“),
  Kapp-Hinweis „Zombies auf 5 gesenkt.“ Im niedlichen Modus „Einhörner“ statt „Zombies“
  über `EnemyNames`.
- [x] `RandomScreen` nach dem Muster von `OptionsScreen`: `open(RandomSetup)`,
  `resumeAtStart()`, `turnTo`, `respondTo`, `describe`, `isBackSelected`,
  `isStartSelected`, `setup()`. Speichert bei jeder Änderung. Anzeige `MenuScreen`
  „Zufallsmodus“ mit Knopf des gewählten Punkts.
- [x] `PlayedLevel` einführen und `PlayGame`, `LevelBriefing`, `SpokenStatistics` darauf
  umstellen, ohne Verhaltensänderung für Tutorial, Story und Arcade (bestehende Tests
  bleiben grün).
- [x] `LevelBriefing` Zufallstext wie unter *Briefing-Texte*, Tests in
  `LevelBriefingTest` für n = 0, 1, 3, Zufällig, beide Stimmungen.
- [x] Ergebnis: `SpokenStatistics` beginnt bei Zufall mit „Fahrstuhl erreicht.“, nennt
  „x von y Zombies“ und schließt mit „Tippe, um zum Zufallsmodus zurückzukehren.“;
  `ShownRecord` zeigt in der Zombiezeile „x von y“; `ShownResult` zeigt
  „Fahrstuhl erreicht“. Tests in `SpokenStatisticsTest` und `ShownRecordTest`.
- [x] `MainMenuItem.RANDOM` mit Namen „Zufallsmodus“ in `PlayGame.nameOf`.
- [x] `PlayGame`: Phase `IN_RANDOM_MENU` (Drehen, Wischen, Tippen auf Zurück/Start);
  „Start“ ruft `MazeGenerator.generate(size, zombies.resolve(size, randomness),
  randomness)` und öffnet das Briefing; Runde mit Arcade-Musik und Story-Statusansage;
  nach dem Ergebnis Phase `AWAITING_RANDOM_MENU`, Tippen öffnet das Zufallsmenü mit
  „Start“ gewählt und neu festgelegtem Vorne. „Zurück“ führt ins Hauptmenü (aus dem
  Hauptmenü kommend an die alte Drehposition, nach einer Runde frisch geöffnet).
- [x] `PlayGameTest`: Hauptmenü → Zufall → Zurück; Start → Briefing → Tippen → Runde;
  Ergebnis → Tippen → Zufallsmenü mit „Start“; gespeicherte Einstellung wird beim Öffnen
  angesagt; kein Highscore wird gespeichert.
- [x] `LurkingFear` verdrahtet `LocalStorageRandomSetupStore`.
- [x] `docs/notes.txt`: Notiz „Randomize-Modus einbauen“ erst nach Phase 3 auf `x`.

**Automatisierte Verifikation**:
- [x] Neue Tests für `LevelSize`, `ZombieCount`, `RandomSetup`, `Arena`,
  `MazeGenerator`, `RoundRules`, `RandomSetupFormat`, `LevelBriefing`,
  `SpokenStatistics`, `ShownRecord`, `PlayGame` laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün (inklusive `ArchitectureTest`).
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Auf dem Handy: Zufallsmodus liegt rechts von Story, Menü vorne auf „Start“,
  Ansagen und Kappung wie beschrieben.
- [ ] App neu laden: Größe und Zombies sind erhalten.
- [ ] Ein mittleres Labyrinth mit 3 Zombies durchspielen: Ausgangs-Ping führt zum Ziel,
  Zombies wachen erst bei Sichtkontakt auf, Ergebnis zeigt „x von 3“, Tippen führt ins
  Zufallsmenü.
- [ ] Mit „Zufällig“ spielen: Briefing nennt keine Zahl, Ergebnis verrät sie.

### Phase 2: Räume

Abhängigkeiten: Phase 1

Der Generator räumt nach dem Labyrinth Räume frei.

**Aufgaben**:
- [x] `MazeGenerator` test-getrieben, Schritt Räume: je Größe `rooms()` Rechtecke mit
  Breite und Höhe je 2 bis 5, vollständig innerhalb der Arena, untereinander mindestens
  eine Kachel Abstand; alle Kacheln eines Raums werden Boden. Passt ein Raum nach 30
  Versuchen nicht, wird das Level neu erzeugt.
- [x] `GeneratedLevel` um `List<Room> rooms` erweitern (`Room` als `record` mit
  Ecke, Breite, Höhe, `contains(Tile)`, `center()`).
- [x] Startkachel nur noch auf Gangkacheln (nicht in einem Raum).
- [x] Eigenschaftstests über 200 Startwerte je Größe: richtige Raumzahl, Raummaße 2–5,
  Raumkacheln sind Boden, alles erreichbar, Start nicht in einem Raum, mindestens eine
  Schleife (es gibt eine Kachel mit zwei verschiedenen kürzesten Vorgängern bzw. die
  Zahl der Nachbarkanten übersteigt Kacheln − 1).
- [x] Test, der die Zahl der Wandflächen großer Level misst und eine Obergrenze festhält
  (Wert aus dem ersten Lauf plus Spielraum), damit spätere Generatoränderungen die
  Wandsummen-Last nicht unbemerkt erhöhen.

**Automatisierte Verifikation**:
- [x] Neue `MazeGenerator`-Tests laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.

**Manuelle Verifikation**:
- [ ] Auf dem Handy ein großes Level mit 15 Zombies spielen: kein spürbares Ruckeln
  beim Gehen und Drehen, Wandsummen klingen sauber.
- [ ] Räume sind beim Durchlaufen hörbar (Wandsummen verschwinden in der Raummitte).

### Phase 3: Raumklänge und Dokumentation

Abhängigkeiten: Phase 2

Der Generator setzt Fenster, Neonröhren und Tropfen; die Generatorregeln werden
dokumentiert.

**Aufgaben**:
- [x] `MazeGenerator` test-getrieben, Schritt Raumklänge, in dieser Reihenfolge, jeweils
  nur mit ≥ 4 m Abstand zu bereits gesetzten Raumklängen:
  1. Fenster: Anzahl = max(1, Außenwandlänge / 15 m gerundet), zufällig an Randkacheln
     mit `Fixture.window(tile, Seite nach außen)`.
  2. Neonröhre über der Mittelkachel jedes Raums (bei gerader Seitenlänge die Kachel
     links unten der Mitte); passt sie nicht, entfällt sie.
  3. Tropfen: zufällig 1 oder 2, bevorzugt in Sackgassen (Gangkachel mit genau einem
     Bodennachbarn), sonst auf beliebigen Gangkacheln.
  4. Neonröhren an Gangkreuzungen (Gangkachel mit mindestens drei Bodennachbarn), solange
     der Abstand es zulässt, insgesamt höchstens eine Neonröhre je 20 Bodenkacheln.
- [x] Die Arena des `GeneratedLevel` trägt die Raumklänge (`withFixtures`).
- [x] Eigenschaftstests über 200 Startwerte je Größe: mindestens ein Fenster, alle
  Fenster an Außenwänden, Abstände ≥ 4 m, 1–2 Tropfen, Neonröhrenzahl im Rahmen,
  `Arena` akzeptiert alle Raumklänge.
- [x] `docs/levels/zufall.md` anlegen: Größen, Generatorschritte, Regeln für Start,
  Ausgang, Zombies und Raumklänge, ein Beispiel-Level in der Schreibweise von
  `level-2.md`.
- [x] `docs/design.md` um den Zufallsmodus ergänzen, falls dort die Spielmodi beschrieben
  sind.
- [x] `docs/notes.txt`: „Randomize-Modus einbauen“ auf `x` setzen und nach DONE
  verschieben.

**Automatisierte Verifikation**:
- [x] Neue `MazeGenerator`-Tests laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Auf dem Handy mehrere Level aller Größen spielen: Fenster, Neonröhren und Tropfen
  sind verteilt hörbar, überlagern sich nicht und helfen bei der Orientierung.
- [ ] Im niedlichen Modus: Briefing, Menüansagen und Ergebnis sprechen von Einhörnern.

## Notizen zur Umsetzung

- Alle drei Phasen wurden in einem Zug umgesetzt (auf Wunsch: „komplett umsetzen und direkt
  pushen“). Die manuellen Prüfungen aller Phasen stehen noch aus.
- `Level` wurde nicht um `RANDOM` ergänzt, sondern gelöscht: `PlayedLevel` ersetzt es
  vollständig, sonst hätte es keine Verwendung mehr gehabt.
- Zusätzliche Bausteine: `Room` (Phase 2), `FixtureLayout` (Raumklänge, Phase 3) und
  `TileGrid` (Kachelreihenfolge, Nachbarn, Ziehen ohne Zurücklegen) in der Domäne.
  `RandomSetup.rollZombies` würfelt die Zahl für den Start.
- Kein einziger Tropfen passt → das Level wird neu erzeugt, damit immer 1–2 Tropfen
  hörbar sind. Auch die Neonröhren über Räumen zählen zur Obergrenze „eine je 20
  Bodenkacheln“.
- `MainMenuItem.RANDOM` verschiebt Arcade, Highscore und Optionen um 30° nach rechts. In
  `PlayGameTest` wurden die Winkel entsprechend angepasst.
- Mit `FixedRandomness(0)` findet der Generator nie ein Level (alle Räume übereinander).
  Die Menü- und Rundentests des Zufallsmodus stehen deshalb in eigenem `RandomModeTest`
  mit `SeededRandomness`, einschließlich eines echten Laufs durch ein kleines Labyrinth
  bis zum Fahrstuhl.
- Wandflächen großer Level: höchstens 264 über 200 Startwerte, Obergrenze im Test 300.

## Verweise

- `docs/notes.txt` — „Randomize-Modus einbauen: Levelgröße und Anzahl der Gegner wählbar
  machen.“
- `docs/agents/plans/2026-12-27-level-startbildschirme.md` — Briefing-Muster (LF-032)
- `docs/agents/plans/2026-12-27-storymodus-level-2.md` — Aufbau von Story-Runden
- `docs/levels/level-2.md` — Schreibweise für Level-Dokumente
- `src/main/java/lurkingfear/game/application/OptionsScreen.java` — Vorbild Drehmenü
- `src/main/java/lurkingfear/game/domain/Arena.java` — Boden, Wände, Wege, Sichtlinien
