---
date: 2026-12-29T22:08:30+00:00
git_commit: 1aa2c387f361cbb3235d8a71fa6b9692628ddd62
branch: main
story: LF-043
topic: "Hund mit Wänden, Hunde im Zufallsmodus und Hunderang"
tags: [plan, dog, arena, random-mode, maze-generator, ranking, briefing, settings]
status: ready
---

# PLAN: LF-043 — Hund und Wände

Der Hund kommt künftig in jeder Arena mit Wänden zurecht: Er schläft still, bis er den
Spieler sieht, verfolgt ihn ohne Sicht über den kürzesten Weg, gleitet an Wänden entlang,
kehrt in Ecken um und springt auf die Absprungstelle statt zielsuchend. Damit man das
hört, kommen Hunde als eigener Menüpunkt in den Zufallsmodus, samt eigenem Rang im
Ranking. Grundlage ist die Notiz „Wegfindung für den Hund durchdenken …“ in
`docs/notes.txt` und das Gespräch vom 29.12.2026.

## Akzeptanzkriterien

**Verhalten des Hundes (jede Arena)**
- Ein Hund schläft nach dem Erscheinen und ist dabei vollständig still: kein Bellen,
  Knurren oder Trappeln.
- Er wacht auf, sobald er freie Sicht auf den Spieler hat (`Arena.canSee`), bellt einmal
  und jagt los. Er schläft nie wieder ein.
- Ohne Sicht folgt der wache Hund `Arena.nextWaypoint` mit seinem Lauftempo (2 m/s) und
  trappelt und knurrt dabei.
- Bekommt er Sicht, würfelt er eine neue Bahn (`Orbit.random`) und läuft sie an.
- Verliert er in einer Laufphase (Bahn erreichen, Kreisen, Anlauf, Weglaufen) die Sicht,
  verfolgt er wieder.
- Kein Weg des Hundes führt durch eine Wand. Er hält 0,2 m Abstand zur Wand und gleitet
  an ihr entlang, ohne eigenes Geräusch.
- Kreisen: Er zielt auf den nächsten Punkt seiner Bahn und gleitet an Wänden. Der
  Fortschritt zählt den tatsächlich überstrichenen Winkel um den Spieler.
- Kommt er beim Kreisen auf 2 m an den Spieler heran, bricht er das Kreisen ab, bellt
  und springt.
- Steckt er beim Kreisen fest, kehrt er um und knurrt. Steckt er auch in der
  Gegenrichtung sofort fest, geht er in den Anlauf.
- Steckt er beim Bahn-Erreichen oder Weglaufen fest, beginnt er an Ort und Stelle zu
  kreisen.
- Sprung: Beim Absprung merkt er sich die Stelle des Spielers und fliegt geradlinig
  darauf zu. Er verfolgt den Spieler im Flug nicht mehr.
- Gebissen wird, wenn die Mitte des Spielers höchstens 0,5 m vom in diesem Schritt
  geflogenen Linienstück entfernt ist. Der Biss liegt an der nächstgelegenen Stelle.
- Fehlsprung: Er fliegt über die gemerkte Stelle hinaus, landet mit Landeklang
  (`landingSound`) und läuft dann weg.
- Vorbeiflug nach Biss oder Fehlsprung: Von den Landestellen links- und rechtsversetzt
  (10° bis 25°, 2 m) nimmt er die mit dem längeren freien Flugweg. Bei Gleichstand
  entscheidet der Zufall. Eine Wand kürzt den Flug.
- Rückstoß durch Schüsse bleibt über `arena.shoved` begrenzt. Nach der Benommenheit
  verfolgt er den Spieler, wenn er ihn nicht sieht, sonst läuft er wie heute eine Bahn an.
- Im Arcade-Modus wacht ein Hund sofort auf, weil er immer Sicht hat. Hörbar bleibt
  alles wie heute, nur der Sprung zielt auf die Absprungstelle.

**Zufallsmenü und Einstellungen**
- Menüpunkte von links nach rechts: Zurück, Levelgröße, Zombies, Hunde, Start.
- „Hunde“ ist 0 bis zum Höchstwert oder „Zufällig“, die Vorgabe ist 0. Höchstwerte:
  Klein 2, Mittel 3, Groß 5. „Zufällig“ würfelt Klein 1 bis 2, Mittel 1 bis 3,
  Groß 2 bis 5 (Drittel-Regel wie bei Zombies).
- Wird das Level verkleinert und die Hundezahl dadurch gesenkt, kommt die Ansage
  „Hunde auf 2 gesenkt.“, im niedlichen Modus „Welpen auf 2 gesenkt.“.
- Im niedlichen Modus heißt der Menüpunkt „Welpen“.
- Gespeicherte Einstellungen ohne Hundefeld werden als 0 Hunde gelesen.
- Startknopf und Ansage: „Start: Mittel, 3 Zombies, 1 Hund“, bei „Zufällig“
  „zufällig viele Hunde“. Bei 0 Hunden bleibt der Text wie heute.

**Level und Briefing**
- Hunde stehen auf eigenen Kacheln nach denselben Regeln wie Zombies: Mindestabstand zum
  Start, außer Sicht, nicht auf dem Ausgang, keine Kachel doppelt.
- Alle Gegner des Levels stehen beim Start der Runde auf ihren Kacheln. Story-Level
  verhalten sich unverändert.
- Briefing, gruselig: nach den Zombiesätzen „Irgendwo liegt 1 Hund auf der Lauer.“ und
  „Er bleibt stumm, bis er dich sieht, dann bellt er und jagt dich.“ Bei mehreren Hunden:
  „Irgendwo liegen 2 Hunde auf der Lauer.“ und „Sie bleiben stumm, bis sie dich sehen,
  dann bellen sie und jagen dich.“ Bei „Zufällig“: „Irgendwo liegen unbekannt viele Hunde
  auf der Lauer.“ und der Mehrzahlsatz.
- Briefing, niedlich: „Irgendwo kuschelt 1 Welpe in einer Ecke.“ und „Er bleibt still,
  bis er dich sieht, dann bellt er und tollt los.“ Bei mehreren Welpen: „Irgendwo
  kuscheln 2 Welpen in einer Ecke.“ und „Sie bleiben still, bis sie dich sehen, dann
  bellen sie und tollen los.“ Bei „Zufällig“: „unbekannt viele Welpen“.
- Ohne Zombies, aber mit Hunden: „Du bist nicht allein:“ leitet den Hundesatz ein, also
  „Du bist nicht allein: Irgendwo liegt 1 Hund auf der Lauer.“.
- „Es ist still. Zu still. …“ und die niedliche Entsprechung kommen nur, wenn beide
  Zahlen fest 0 sind.

**Ranking und Ergebnis**
- Neuer Einzelrang „Hunde“: getötete Hunde ÷ Hunde im Level, dieselben Schwellen.
- Gesamtrang: Durchschnitt aller vorhandenen Anteile (Zeit, Erkundung, Zombies falls
  welche, Hunde falls welche).
- Bei 0 Hunden entfallen Hunderang, Hundezeile und Hundeteil der Ansage, alles bleibt wie
  heute.
- Ansage, Beispiel: „Fahrstuhl erreicht. Rang A. Zeit S, Erkundung B, Zombies S,
  Hunde C. 2 von 3 Zombies, 1 von 2 Hunden in 3 Minuten 12. 68 Prozent erkundet. …“
- Im niedlichen Modus „Welpen C“ und „1 von 2 Welpen“.
- Game Over im Zufallsmodus: Zeile „Hunde 1 von 2“ ohne Rang, sobald Hunde im Level sind.
- Tutorial, Story, Arcade-Spawns, Highscore und Statistik bleiben unverändert.

**Bildschirm „Fahrstuhl erreicht“ mit Hunden**

```
┌──────────────────────────────┐
│ FAHRSTUHL ERREICHT           │
│                              │
│ Rang              A          │
│ Zeit          S, 3:12        │
│ Erkundung     B, 68 %        │
│ Zombies       S, 2 von 3     │
│ Hunde         C, 1 von 2     │
│ Schüsse       10             │
│ Treffer       8              │
│ Kopfschüsse   2              │
└──────────────────────────────┘
```

**Bildschirm „Game Over“ im Zufallsmodus mit Hunden**

```
┌──────────────────────────────┐
│ GAME OVER                    │
│                              │
│ Zombies       1 von 3        │
│ Hunde         0 von 2        │
│ Dauer         2:05           │
│ Schüsse       7              │
│ Treffer       4              │
│ Kopfschüsse   1              │
└──────────────────────────────┘
```

## Wesentliche Entscheidungen und Abwägungen

1. **Wandfest in jeder Arena, nicht nur in offenen Räumen:**
   - Warum: Der Hund soll im Zufallsmodus und später im Endgegner-Level einsetzbar sein.
   - Auswirkung: `Dog.hunt` nutzt die übergebene `Arena`, also `canSee`,
     `nextWaypoint` und eine wandbegrenzte Bewegung.
2. **Schlafen bis Sicht, völlig still:**
   - Warum: gleiches Prinzip wie beim Zombie, aber als lautloser Überraschungsgegner.
   - Auswirkung: neue Phase `ASLEEP` als Anfangszustand; das bisherige Startbellen wird
     zum Aufwachbellen.
3. **Verfolgung ohne Sicht, Neustart bei Sicht:**
   - Warum: bewährte Wegfindung des Zombies, hörbar suchend.
   - Auswirkung: neue Phase `TRACKING`; jede Laufphase prüft Sicht.
4. **Gleiten an Wänden mit 0,2 m Abstand:**
   - Warum: Das vorhandene `moveKeepingClear` liefert Gleiten und `Stride.blocked`;
     0,2 m entspricht der halben Körperbreite (`BODY_HALF_WIDTH_METERS`).
   - Auswirkung: `Arena` bekommt eine Bewegung mit dem Abstand des Hundes.
5. **Kreisfortschritt nach überstrichenem Winkel:**
   - Warum: Gleiten verzerrt die Bahn, die gelaufene Strecke passt nicht mehr zum Bogen.
   - Auswirkung: `Dog.circle` rechnet den Winkel aus den Peilungen vor und nach dem
     Schritt.
6. **Feststecken = kaum Fortschritt:** Ein Schritt gilt als festgesteckt, wenn die
   Bewegung blockiert ist und weniger als ein Zehntel der Schrittweite erreicht wurde.
   - Warum: Gleiten ist blockiert, aber nicht festgesteckt.
   - Auswirkung: eine benannte Konstante im `Dog`, Tests mit Ecken.
7. **Sprung auf die Absprungstelle, Trefferzone 0,5 m:**
   - Warum: Ausweichen wird möglich und belohnt; 0,5 m entspricht der heutigen Bissweite.
   - Auswirkung: Bissprüfung über den Abstand Punkt–Linienstück statt Abstand zum Ziel.
8. **Landung auf der freieren Seite:**
   - Warum: Er landet seltener in einer Wand direkt am Spieler.
   - Auswirkung: `passBy` vergleicht beide versetzten Flugwege über die Arena.
9. **Landeklang nur nach Fehlsprung:**
   - Warum: Der Fehlsprung soll hörbar enden. Nach einem Biss bleibt es wie heute.
10. **Allgemeine Gegneranzahl statt `ZombieCount`:** `ZombieCount` wird zu `EnemyCount`
    mit Grenzen je Gegnerart aus `LevelSize`.
    - Warum: eine Zählerlogik für beide Arten statt einer Kopie.
    - Auswirkung: `RandomSetup` bekommt `dogs`; `LevelSize` bekommt `mostDogs`;
      `RandomSetupFormat` schreibt `dogs=…` und liest ein fehlendes Feld als 0.
11. **Platzierte Gegner im Labyrinth:** `GeneratedLevel` bekommt `dogs` als Kachelliste.
    `RoundRules` für Story- und Zufallslevel tragen eine Liste von Platzierungen
    (`EnemyPlacement(EnemyKind, Position)`), und der Spawn setzt Art und Stelle aus
    dieser Liste.
    - Warum: Im Labyrinth soll nichts zufällig nachkommen, und die Gegnerart muss zur
      Kachel passen.
    - Auswirkung: Story-Level erzeugen ausschließlich Zombie-Platzierungen; ihr Verhalten
      bleibt durch `StoryRoundTest` abgesichert.
12. **Hunderang als `Optional<Share>`:**
    - Warum: gleiches Muster wie bei 0 Zombies.
    - Auswirkung: `RandomRanking`, `SpokenStatistics`, `ShownRecord`.

## Ausgangslage

```
Dog.hunt(prey, arena, now)          arena wird nicht benutzt
  REACHING_ORBIT ─► CIRCLING ─► APPROACHING ─► LEAPING ─► LEAPING_PAST ─► RUNNING_OFF
        ▲                                         (Ziel = Spieler        │
        └─────────────────────────────────────────  in jedem Schritt)  ◄─┘
  DAZED nach Treffer, danach REACHING_ORBIT oder APPROACHING
```

- `Dog.java:96` `hunt` bewegt nur über `Position.towards/ahead/aroundBy`, ohne Arena.
- `Dog.java:41` `barkDue = true`: Der Hund bellt beim Erscheinen.
- `Dog.java:202` `leap` zielt in jedem Schritt neu auf `prey`, Biss bei 0,5 m.
- `Dog.java:216` `passBy` würfelt die Seite, Landung 2 m hinter dem Spieler.
- `Orbit.java` 3 bis 5 m Radius, 100° bis 400°, optionale Umkehr.
- `Arena.java:356` `walk` und `Arena.java:404` `moveKeepingClear` liefern ein `Stride`
  mit `blocked`; Abstand 0,1 m (`WALKING_CLEARANCE_METERS`).
- `Arena.java:311` `canSee`, `Arena.java:323` `nextWaypoint`.
- `Zombie.java:66` zeigt Schlaf bis Sicht und Wegfindung.
- `Round.java:487` begrenzt den Rückstoß über `arena.shoved`; `Round.java:490` spielt
  dabei `landingSound`.
- Hunde kommen nur im Arcade-Modus vor (`RoundRules.java:58`). Story und Zufall nutzen
  `SpawnSchedule.only(EnemyKind.ZOMBIE, …)` mit `SpawnPoint.InSequence`
  (`RoundRules.java:88`).
- Zufallsmodus: `RandomMenuItem` (BACK, SIZE, ZOMBIES, START), `RandomSetup(size,
  zombies)`, `ZombieCount` (Exact, Rolled), `LevelSize` mit `mostZombies`,
  `MazeGenerator.zombiesOutOfSight`, `RandomSetupFormat` (`size=…;zombies=…`).
- Ranking: `RandomRanking(time, exploration, Optional<Share> zombies)`;
  Ausgabe in `SpokenStatistics` und `ShownRecord`.

## Zielbild

```
ASLEEP ──(Sicht, Bellen)──► REACHING_ORBIT
                                 │
TRACKING ◄──(Sicht verloren)── jede Laufphase
   │  nextWaypoint, 2 m/s
   └──(Sicht)──► REACHING_ORBIT (neue Bahn)

REACHING_ORBIT ──(Radius erreicht oder festgesteckt)──► CIRCLING
CIRCLING ──(≤ 2 m am Spieler, Bellen)──► LEAPING
CIRCLING ──(festgesteckt)──► Umkehr ──(wieder fest)──► APPROACHING
CIRCLING ──(Bahn fertig)──► APPROACHING ──(2 m)──► LEAPING
LEAPING (fester Zielpunkt) ──(Spieler ≤ 0,5 m an Linie: Biss)──► LEAPING_PAST
LEAPING ──(Zielpunkt erreicht, kein Biss)──► LEAPING_PAST (Fehlsprung)
LEAPING ──(Wand)──► RUNNING_OFF
LEAPING_PAST (freiere Seite) ──(gelandet oder Wand)──► RUNNING_OFF
RUNNING_OFF ──(Bahn erreicht oder festgesteckt)──► CIRCLING
DAZED ──► wie heute, ohne Sicht TRACKING
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Dog.java` - Kern der Änderung
    - `hunt` - Sicht prüfen, `ASLEEP`, `TRACKING`, Bewegung über die Arena
    - `leap`, `passBy`, `leapPast` - fester Zielpunkt, Trefferzone, freiere Seite
    - `circle` - Gleiten, Winkel-Fortschritt, Abbruch bei 2 m, Umkehr beim Feststecken
    - `soundsDue` - still im Schlaf, Landeklang nach Fehlsprung
  - `DogPhase.java` - `ASLEEP`, `TRACKING`; `isRunning` schließt `TRACKING` ein
  - `Orbit.java` - Umkehr auf Anstoß, ohne die Umkehr-Würfelei zu verbrauchen
  - `Arena.java` - Bewegung mit wählbarem Abstand, etwa `move(from, direction,
    distance, clearance)`, `walk` nutzt sie mit 0,1 m
  - `Position.java` - neu: Abstand zu einem Linienstück und nächstgelegener Punkt darauf
    (für die Trefferzone); mit `PositionTest`
  - `ZombieCount.java` → `EnemyCount.java` - Grenzen je `EnemyKind` aus `LevelSize`
  - `LevelSize.java` - `mostDogs` (2, 3, 5), `mostOf(EnemyKind)`,
    `fewestRolledOf(EnemyKind)`
  - `RandomSetup.java` - Feld `dogs`, `withMoreDogs`, `withFewerDogs`, `rollDogs`
  - `RandomMenuItem.java` - `DOGS` zwischen `ZOMBIES` und `START`
  - `MazeGenerator.java` - Zombies und Hunde aus demselben Kandidatenpool
  - `GeneratedLevel.java` - `dogs`, Prüfungen wie bei Zombies, auch gegen Überlappung
  - `EnemyPlacement.java` - neu: `EnemyKind kind`, `Position spot`
  - `RoundRules.java` - Platzierungen für Story und Zufall
  - `Round.java` - Spawn aus Platzierungen
  - `RandomRanking.java` - `Optional<Share> dogs`, `dogRank()`
- `src/main/java/lurkingfear/game/application`
  - `RandomScreen.java` - Hunde erhöhen und senken, Senkungsansage
  - `SpokenRandomSetup.java` - Bezeichnung, Wert, Startknopf, `loweredTo` je Art
  - `LevelBriefing.java` - Hundesätze in `company`
  - `PlayedLevel.java` - `dogsInAll()`
  - `SpokenStatistics.java` - Hunderang und „x von y Hunden“
  - `ShownRecord.java` - Hundezeile mit und ohne Rang
- `src/main/java/lurkingfear/game/infrastructure/settings`
  - `RandomSetupFormat.java` - Feld `dogs`, fehlend = 0

Wiederverwendet: `Arena.canSee`, `Arena.nextWaypoint`, `moveKeepingClear`, `Stride`,
`Orbit.random`, `EnemyNames`, `Share`, `Rank`, `FixedRandomness`, `DogArcade`.

## Umsetzung

### Phase 1: Hund wandfest

Abhängigkeiten: keine

Der Hund schläft, verfolgt, gleitet und springt auf die Absprungstelle. Alles reine
Domäne, test-getrieben. Im Arcade-Modus bleibt das Verhalten hörbar wie heute.

**Aufgaben**:
- [x] `ArenaTest`: Bewegung mit wählbarem Abstand gleitet an einer Wand, meldet
  `blocked` und hält den Abstand; `walk` bleibt bei 0,1 m.
- [x] `Arena`: Bewegung mit wählbarem Abstand als öffentliche Methode, `walk` darauf
  umstellen.
- [x] `DogPhase`: `ASLEEP` und `TRACKING`; `isRunning` gilt für `TRACKING`, nicht für
  `ASLEEP`.
- [x] `DogTest` zuerst, dann `Dog`: Ein frischer Hund ist `ASLEEP` und meldet keine
  Klänge; ohne Sicht bleibt er still liegen; mit Sicht wechselt er nach
  `REACHING_ORBIT` und bellt einmal.
- [x] `DogTest` zuerst, dann `Dog`: Wach und ohne Sicht wechselt er nach `TRACKING`,
  folgt `nextWaypoint` mit 2 m/s und trappelt; bei Sicht neue Bahn und
  `REACHING_ORBIT`.
- [x] `DogTest` zuerst, dann `Dog`: Verliert er in `REACHING_ORBIT`, `CIRCLING`,
  `APPROACHING` oder `RUNNING_OFF` die Sicht, wechselt er nach `TRACKING`.
- [x] `DogTest` zuerst, dann `Dog`: Alle Laufbewegungen gehen über die Arena-Bewegung mit
  0,2 m Abstand; der Hund steht nie in einer Wand (Test mit gezeichneter Arena und
  vielen Schritten unter `SeededRandomness`).
- [x] `DogTest` zuerst, dann `Dog.circle`: Kreisen an einer Wand gleitet; Fortschritt
  nach überstrichenem Winkel; bei ≤ 2 m zum Spieler bellt er und springt.
- [x] `DogTest` zuerst, dann `Dog.circle` und `Orbit`: In einer Ecke kehrt er um und
  knurrt; steckt er auch in der Gegenrichtung fest, wechselt er nach `APPROACHING`.
- [x] `DogTest` zuerst, dann `Dog`: Steckt er in `REACHING_ORBIT` oder `RUNNING_OFF`
  fest, beginnt er zu kreisen.
- [x] `DogTest` zuerst, dann `Dog.leap`: Der Zielpunkt wird beim Absprung festgelegt;
  ein Spieler ≤ 0,5 m neben der Fluglinie wird gebissen; ein Spieler, der 0,6 m quer
  ausweicht, nicht; ein Spieler, der rückwärts auf der Linie zurückweicht, wird
  gebissen.
- [x] `DogTest` zuerst, dann `Dog.passBy` und `leapPast`: Nach Biss oder Fehlsprung
  landet er auf der Seite mit dem längeren freien Flugweg; ein Wandstück kürzt den Flug;
  nach einem Fehlsprung erklingt `landingSound` an der Landestelle.
- [x] `DogTest` zuerst, dann `Dog.recover`: Nach der Benommenheit ohne Sicht `TRACKING`.
- [x] Bestehende `DogTest`- und `RoundTest`-Fälle mit `Arena.arcade()` anpassen, wo der
  Weckschritt den Zeitablauf verschiebt; das beobachtbare Arcade-Verhalten bleibt.

**Automatisierte Verifikation**:
- [x] `gradlew test --tests "*DogTest" --tests "*ArenaTest" --tests "*OrbitTest"` grün
- [x] `gradlew test` grün
- [x] `gradlew check -x test` grün (Lint, Architekturtest)

### Phase 2: Hunde im Zufallsmodus

Abhängigkeiten: Phase 1

Menüpunkt, Speicherformat, Platzierung im Generator, Platzierungen in den Regeln,
Briefing und Startknopf. Danach ist ein Zufallslevel mit Hunden spielbar.

**Aufgaben**:
- [x] `LevelSizeTest` zuerst, dann `LevelSize`: `mostOf(DOG)` 2, 3, 5;
  `fewestRolledOf(DOG)` 1, 1, 2; Zombiewerte unverändert.
- [x] `ZombieCount` → `EnemyCount` umbenennen (inklusive `ZombieCountTest` →
  `EnemyCountTest`); `next`, `previous`, `cappedTo`, `resolve` bekommen die Gegnerart.
- [x] `RandomSetupTest` zuerst, dann `RandomSetup`: Feld `dogs`, Vorgabe `Exact(0)`,
  `withMoreDogs`, `withFewerDogs`, Verkleinern senkt beide Zahlen, `rollDogs`.
- [x] `RandomSetupFormatTest` zuerst, dann `RandomSetupFormat`: schreibt
  `size=…;zombies=…;dogs=…`; liest alte Einträge ohne `dogs` als 0.
- [x] `RandomMenuItem`: `DOGS` zwischen `ZOMBIES` und `START`.
- [x] `RandomModeTest` zuerst, dann `RandomScreen` und `SpokenRandomSetup`: Hunde
  erhöhen und senken, Bezeichnung „Hunde“ bzw. „Welpen“, Wert „0“ bis „5“ oder
  „Zufällig“, Senkungsansage je Art, Startknopf mit Hundeteil nur bei Hunden.
- [x] `MazeGeneratorTest` zuerst, dann `MazeGenerator`: Zombies und Hunde aus demselben
  Kandidatenpool, keine Kachel doppelt, `generate(size, zombies, dogs, randomness)`.
- [x] `GeneratedLevel`: Feld `dogs` mit denselben Prüfungen, keine Überlappung mit
  Zombies.
- [x] `EnemyPlacement` neu; `RoundRulesTest` zuerst, dann `RoundRules`: Story- und
  Zufallsregeln tragen Platzierungen; `Round` setzt beim Spawn Art und Stelle aus der
  Liste.
- [x] `RandomRoundTest`: Ein Zufallslevel mit Hunden erzeugt schlafende Hunde auf ihren
  Kacheln; `StoryRoundTest` bleibt unverändert grün.
- [x] `PlayedLevel.Random.dogsInAll()`; `PlayGame.java:618` ruft
  `MazeGenerator.generate(setup.size(), setup.rollZombies(randomness),
  setup.rollDogs(randomness), randomness)`.
- [x] `RandomScreen.change` (`RandomScreen.java:149`): Senkt das Verkleinern beide
  Zahlen, folgen beide Ansagen nacheinander („Zombies auf 5 gesenkt. Hunde auf 2
  gesenkt.“).
- [x] `LevelBriefingTest` zuerst, dann `LevelBriefing.company`: Hundesätze gruselig und
  niedlich, Einzahl, Mehrzahl, „unbekannt viele“, nur Hunde, Stille nur bei 0 und 0.

**Automatisierte Verifikation**:
- [x] `gradlew test` grün
- [x] `gradlew check -x test` grün
- [x] `gradlew build` grün (TeaVM-Übersetzung)

**Manuelle Verifikation**:
- [ ] Zufallsmodus, Klein, 0 Zombies, 1 Hund: Briefing nennt den Hund; der Hund ist bis
  zum Sichtkontakt stumm, bellt dann und jagt.
- [ ] Um eine Ecke gehen: Man hört den Hund über den Gang folgen, nicht durch die Wand.
- [ ] In einem Raum: Der Hund kreist hörbar an den Wänden entlang, kehrt in Ecken um und
  springt, wenn er nah kommt.
- [ ] Beim Bellen vor dem Sprung quer weggehen: Der Sprung verfehlt, man hört die Landung.
- [ ] Mit dem Rücken zur Wand stehen: Der Hund landet nach dem Biss nicht in der Wand.
- [ ] Arcade: Hunde verhalten sich hörbar wie bisher.

### Phase 3: Ranking mit Hunden

Abhängigkeiten: Phase 2

Hunderang, Gesamtrang, Ansage und Ergebnisbildschirme.

**Aufgaben**:
- [x] `RandomRankingTest` zuerst, dann `RandomRanking`: `Optional<Share> dogs` aus
  getöteten Hunden ÷ `level.dogs().size()`; `dogRank()`; Gesamtrang aus allen
  vorhandenen Anteilen; bei 0 Hunden wie heute.
- [x] `SpokenStatisticsTest` zuerst, dann `SpokenStatistics`: „Hunde C“ nach dem
  Zombierang, „1 von 2 Hunden“ nach der Zombiezahl, „Welpen“ im niedlichen Modus;
  ohne Hunde unverändert.
- [x] `ShownRecordTest` zuerst, dann `ShownRecord`: Zeile „Hunde C, 1 von 2“ mit Rang,
  „Hunde 0 von 2“ bei Game Over; ohne Hunde keine Zeile.
- [x] `PlayedLevelTest`: Ranking eines Zufallslevels mit Hunden.

**Automatisierte Verifikation**:
- [x] `gradlew test` grün
- [x] `gradlew check -x test` grün
- [x] `gradlew build` grün

**Manuelle Verifikation**:
- [ ] Zufallslevel mit Zombies und Hunden bis zum Fahrstuhl spielen: Ansage und
  Bildschirm zeigen den Hunderang wie skizziert.
- [ ] Im selben Setup sterben: Game Over zeigt „Hunde x von y“ ohne Rang.

## Notizen zur Umsetzung

Hier während der Umsetzung Rückmeldungen, Probleme und Entscheidungen festhalten.

- Phase 1, Umkehr beim Kreisen: „sofort wieder fest“ heißt jetzt „wieder fest, bevor er
  seit der Umkehr 45° um den Spieler weitergekommen ist“. In einem 1 m breiten Gang
  gleitet er nach der Umkehr noch bis zur Gegenwand und wäre dort nie *sofort* fest; er
  hätte endlos hin- und hergependelt und dabei geknurrt.
- Phase 1, Kreisen abseits der Bahn: Liegt er nach dem Gleiten mehr als 5 cm neben seiner
  Bahn, läuft er tangential mit höchstens 30° Korrektur zur Bahn hin. Ein Zielpunkt direkt
  auf der Bahn hätte ihn sonst quer gegen die Wand laufen und feststecken lassen.
- Phase 1, Aufwachen: Er läuft im Weckschritt schon los. Dadurch bleibt der Arcade-Modus
  Bild für Bild wie bisher, `RoundTest` brauchte keine Anpassung.
- Phase 2: `RandomSetup`, `GeneratedLevel`, `RoundRules` und `MazeGenerator.generate` behalten
  ihre bisherige Form als zusätzlichen Konstruktor bzw. Überladung ohne Hunde. Das hält
  Arcade-, Story- und Testaufrufe unverändert. Der Generator zieht Zombies und Hunde aus
  demselben Pool und würfelt in derselben Reihenfolge wie bisher, gleiche Seeds ohne
  Hunde ergeben also dieselben Level.
- Phase 2: Story-Level stellen jetzt alle Zombies schon beim Rundenstart auf ihre Kacheln
  statt einen pro Bild; `StoryRoundTest` bleibt unverändert grün.
- Phase 3: Die Hundezahl in der Ansage steht im Dativ („1 von 2 Hunden“). Dafür hat
  `EnemyNames` eine eigene Dativ-Mehrzahl; Zombies und Einhörner klingen wie bisher.
- Rückmeldung nach dem ersten Test: Spieler direkt an der Wand wurden fast nie gebissen.
  Der Sprung endete beim ersten Wandkontakt, auch wenn der Hund nur entlanggleiten wollte.
  Jetzt endet er erst, wenn er wirklich feststeckt.
- Rückmeldung nach dem ersten Test: Nach einem Angriff um die Ecke wirkte der Hund
  verwirrt. Fand er den Spieler innerhalb seiner neuen Bahn wieder, lief er zum Erreichen
  der Bahn wieder weg, verlor die Sicht und kam zurück. Jetzt greift er in diesem Fall
  direkt an.
- Rückmeldung nach dem zweiten Test: In einer Ecke blieb der Hund nach dem Biss direkt vor
  dem Spieler hängen, bellte ununterbrochen und biss alle zwei Sekunden. Der Vorbeiflug
  endete an der Wand, das Weglaufen steckte fest, das Kreisen begann unter 2 m und löste
  sofort den nächsten Sprung aus. Jetzt dreht er beim Weglaufen einmal direkt vom Spieler
  weg, bevor er an Ort und Stelle kreist. Und beim Kreisen springt er erst, wenn er auf
  dieser Bahn schon einmal weiter als 2 m entfernt war.

## Verweise

- `docs/notes.txt` - „Wegfindung für den Hund durchdenken …“
- `docs/agents/plans/2026-12-25-zombiehund.md` (LF-023)
- `docs/agents/plans/2026-12-27-hund-kehrt-um.md`
- `docs/agents/plans/2026-12-28-zufallsmodus.md`
- `docs/agents/plans/2026-12-28-ranking-im-zufallsmodus.md` (LF-040)
- `docs/agents/plans/2026-12-28-rueckwaerts-laufen.md`
