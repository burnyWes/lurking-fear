---
date: 2026-12-26T08:51:27+00:00
git_commit: e9dc6cc182d15b4403a21a6c1dfac6bdcc749759
branch: main
story: LF-025
topic: "Arcade mit Zombies und Hunden nach Zeitplan"
tags: [plan, arcade, round, round-rules, spawn, dog, zombie]
status: ready
---

# PLAN: LF-025 — Arcade mit Zombies und Hunden nach Zeitplan

Seit LF-023 läuft Arcade zum Testen nur mit dem Zombiehund. Künftig kommen Zombies und
Hunde gemischt. Wie viele gleichzeitig erscheinen dürfen, wächst mit der Spielzeit in
Stufen. Grundlage ist das Gespräch vom 26.12.2026 und der Punkt „Arcade wieder mit Zombies
und Hunden gemischt spielen“ in `docs/notes.txt`.

## Akzeptanzkriterien

- Beim Start erscheint im Arcade sofort genau 1 Zombie (Anfangsphase).
- Die Anfangsphase endet mit dem ersten Abschuss, spätestens aber bei 2:00 Spielzeit.
  Spielzeit ist die Rundenzeit ohne Pausen.
- Danach gelten diese Stufen, jeweils „bis“ zur genannten Zeit:
  - bis 2:00: 2 Plätze, höchstens 0 Hunde
  - bis 3:00: 3 Plätze, höchstens 1 Hund
  - bis 4:00: 4 Plätze, höchstens 1 Hund
  - bis 6:00: 4 Plätze, höchstens 2 Hunde
  - bis 8:00: 6 Plätze, höchstens 2 Hunde
  - danach: 6 Plätze, höchstens 3 Hunde
- Zombies und Hunde belegen die Plätze gemeinsam. Hunde zählen zusätzlich gegen ihre
  eigene Obergrenze.
- Sind 2 oder mehr Hunde im Spiel, erscheinen keine neuen Zombies.
- Ist ein Platz frei, erscheint nach einer zufälligen Wartezeit von 5 bis 20 s ein
  Gegner. Sind alle Plätze voll, setzt der Takt aus. Wird ein Platz frei, durch einen
  Abschuss oder eine neue Stufe, beginnt eine neue Wartezeit. Läuft schon eine, läuft
  sie weiter.
- Ist die Wartezeit um und dürfen beide Arten erscheinen, kommt mit 25 % ein Hund, sonst
  ein Zombie. Darf nur eine Art erscheinen, kommt diese. Darf keine erscheinen, endet
  die Wartezeit ohne Gegner.
- Das Tutorial verhält sich unverändert: 1 Zombie gleichzeitig, der nächste 5 s nach dem
  tödlichen Treffer.
- Ein Zombie verträgt weiter 4 bis 8 Treffer, ein Hund 3 bis 5. Zombie- und Hundeverhalten
  bleiben unverändert.
- `docs/design.md` beschreibt die neuen Regeln, in `docs/notes.txt` ist der Punkt
  „Arcade wieder mit Zombies und Hunden gemischt spielen“ erledigt.

## Wesentliche Entscheidungen und Abwägungen

1. **Plätze und Hunde-Obergrenze statt Sonderregeln:** Eine Stufe besteht aus Zeitgrenze,
   Plätzen und höchstens erlaubten Hunden.
   - Warum: Das deckt alle Vorgaben mit einer Regel ab. „3 Hunde nur bei höchstens 3
     Zombies“ folgt aus 6 Plätzen von selbst.
   - Auswirkung: Zwischen 6 und 8 Minuten sind 4 Zombies und 2 Hunde möglich. So hat es
     der Nutzer bestätigt.
2. **Die Anfangsphase endet mit dem ersten Abschuss oder spätestens bei 2:00.**
   - Warum: So bleibt niemand in einer Runde mit nur einem Gegner hängen.
   - Auswirkung: Die Stufen hängen nur von der Spielzeit ab, die Anfangsphase zusätzlich
     von `Kills.total()`.
3. **Ein Takt für beide Arten, 5 bis 20 s:** Die Art wird erst gewürfelt, wenn die
   Wartezeit um ist.
   - Warum: Eine Uhr ist einfach, und neue Stufen sind ohne Sonderfall abgedeckt.
   - Auswirkung: `Round` prüft nach jedem Erscheinen, jedem Abschuss und in jedem Frame,
     ob ein Platz frei ist und eine Wartezeit starten muss.
4. **Hundeanteil 25 %.**
   - Warum: Der Hund bleibt der besondere, gefährlichere Gegner.
   - Auswirkung: Gewürfelt wird nur, wenn beide Arten erlaubt sind. Tests mit nur einer
     Art verbrauchen also keinen zusätzlichen Zufallswert.
5. **`SpawnSchedule` als Value Object in `RoundRules`, dazu das Value Object `Headcount`,
   alles in `domain`.**
   - Warum: Die Regel lässt sich als reiner Unit-Test mit `FixedRandomness` prüfen, und
     `Round` wird nicht größer.
   - Auswirkung: Aus `RoundRules` fallen `enemies`, `mostEnemiesAtOnce`,
     `shortestSpawnPause` und `longestSpawnPause` heraus. Dafür kommen `zombies`, `dogs`
     und `schedule` hinzu.

## Ausgangslage

```
Round.spawn(now)                       Round.bury(dead, now)
  spot  = rules.enemySpawn()...          wasFull = !rules.hasRoomBeside(size)
  enemy = rules.enemies().appear(...)    enemies.remove(dead)
  nextSpawn = hasRoomBeside(size)        if cleared -> finish
      ? now + spawnPause : empty         else if wasFull -> nextSpawn = now + pause

RoundRules(arena, player, enemySpawn,
           EnemyBlueprint enemies,       <- nur EINE Art
           int mostEnemiesAtOnce,        <- nur EINE Obergrenze
           shortestSpawnPause, longestSpawnPause, killsToClear)
```

- `RoundRules.arcade()` (`src/main/java/lurkingfear/game/domain/RoundRules.java:54`): nur
  `DogKind.arcade()`, höchstens 1, fest 3 s.
- `Round` (`Round.java:326` `bury`, `Round.java:340` `spawn`, `Round.java:79` Prüfung von
  `nextSpawn` in `advance`) kennt keine Spielzeit für Erscheinungen. Die Momente, die
  hereinkommen, sind aber schon pausenbereinigt (`PlayGame.java:495`
  `roundTime.at(clock.now())`), deshalb gilt `now.since(started)` als Spielzeit.
- `Kills` zählt je Art. Statistik und Ansage (`SpokenStatistics`, `EnemyNames`) können
  mit gemischten Gegnern bereits umgehen.
- Testhelfer: `ZombieArcade.rules()` (Arcade nur mit Zombies, 8 Plätze, 3 bis 10 s).
  `RoundTest.java:1430` bis `1485` baut abgewandelte `RoundRules` (`soloArcade`,
  `zombiesArrivingApart`, `standingHorde`). Hundetests ab `RoundTest.java:1008` nutzen
  `Round.arcade(...)`.

## Zielbild

```
RoundRules(arena, player, enemySpawn,
           ZombieKind zombies, DogKind dogs,
           SpawnSchedule schedule, killsToClear)

SpawnSchedule(Optional<Opening> opening, List<SpawnStage> stages,
              Milliseconds shortestPause, Milliseconds longestPause, double dogShare)
  hasRoomBeside(Headcount inPlay, Milliseconds playTime, Kills kills) : boolean
  nextKind(Headcount, Milliseconds playTime, Kills, Randomness) : Optional<EnemyKind>
  pauseFrom(Randomness) : Milliseconds

Opening(int places, Milliseconds latestEnd)
SpawnStage(Optional<Milliseconds> until, int places, int mostDogs)
Headcount(int zombies, int dogs)

Round
  spawn(now):  kind = schedule.nextKind(...)  -> appear via rules.blueprintOf(kind)
               empty -> no enemy
               then planNextSpawn(now)
  bury(...):   ... then planNextSpawn(now)
  advance(now): planNextSpawn(now); if due -> spawn(now)
  planNextSpawn(now): no room -> nextSpawn = empty
                      room and no running pause -> nextSpawn = now + pause
```

Ablauf im gemischten Arcade:

```
0:00  Anfangsphase  [Z]                     1 Platz
0:40  erster Abschuss -> Stufe bis 2:00     2 Plätze, 0 Hunde
      Wartezeit 5-20 s -> Z ... Z
2:00  Stufe bis 3:00 -> 3 Plätze, 1 Hund    freier Platz: 25 % H, 75 % Z
4:00  Stufe bis 6:00 -> 4 Plätze, 2 Hunde   bei 2 H: keine neuen Z
6:00  Stufe bis 8:00 -> 6 Plätze, 2 Hunde
8:00  letzte Stufe   -> 6 Plätze, 3 Hunde
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Headcount.java` - neu: Zombies und Hunde im Spiel, `of(List<Enemy>)`, `total()`,
    `dogs()`
  - `SpawnStage.java` - neu: Zeitgrenze, Plätze, höchstens Hunde, validiert
  - `SpawnSchedule.java` - neu: Anfangsphase, Stufen, Wartezeit, Hundeanteil. Fabriken
    `only(EnemyKind, int places, Milliseconds shortest, Milliseconds longest)` (Phase 1)
    und `arcade()` (Phase 2)
  - `RoundRules.java` - Felder umgestellt, `blueprintOf(EnemyKind)`, `tutorial()` und
    `arcade()` angepasst, `hasRoomBeside` und `spawnPauseFrom` entfallen
  - `Round.java` - `spawn`, `bury`, `advance` und neues `planNextSpawn`
  - `EnemyBlueprint.java`, `ZombieKind.java`, `DogKind.java` - unverändert
- `src/test/java/lurkingfear/game/domain`
  - `ZombieArcade.java` - auf `SpawnSchedule.only(ZOMBIE, 8, 3 s, 10 s)` umgestellt
  - `DogArcade.java` - neu (Phase 2): bisheriger Arcade nur mit Hund für die Hundetests
  - `SpawnScheduleTest.java`, `HeadcountTest.java`, `SpawnStageTest.java` - neu
  - `RoundRulesTest.java`, `RoundTest.java` - angepasst und ergänzt

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Erscheinungsplan einführen, Verhalten unverändert

Abhängigkeiten: keine

`RoundRules` bekommt einen `SpawnSchedule` statt einer Art und einer Obergrenze. Tutorial,
der Arcade nur mit Hund und alle Testrunden laufen danach exakt wie vorher.

**Aufgaben**:
- [x] `HeadcountTest` zuerst, dann `Headcount(int zombies, int dogs)`: keine negativen
  Werte, `of(List<Enemy>)` zählt nach `Enemy.kind()`, `total()`.
- [x] `SpawnStageTest` zuerst, dann `SpawnStage(Optional<Milliseconds> until, int places,
  int mostDogs)`: `places >= 1`, `0 <= mostDogs <= places`.
- [x] `SpawnScheduleTest` zuerst, dann `SpawnSchedule` mit einer Stufe ohne Zeitgrenze:
  - `hasRoomBeside`: Raum für einen Zombie (`total < places`) oder für einen Hund
    (`total < places` und `dogs < mostDogs`). Zombies sind in Phase 1 immer erlaubt,
    solange Plätze frei sind.
  - `nextKind`: Ist nur eine Art erlaubt, kommt sie ohne Wurf. Sind beide erlaubt, kommt
    bei `randomness.fraction() < dogShare` ein Hund. Ist keine erlaubt, kommt `empty`.
  - `pauseFrom(randomness)` = `randomness.durationBetween(shortestPause, longestPause)`.
  - Fabrik `only(ZOMBIE, …)`: `mostDogs = 0`. `only(DOG, …)`: `mostDogs = places`,
    `dogShare = 1`.
  - Validierung: mindestens eine Stufe, nur die letzte ohne `until`, Zeitgrenzen
    aufsteigend, `shortestPause <= longestPause`, `0 <= dogShare <= 1`.
- [x] `RoundRules`: Felder `ZombieKind zombies`, `DogKind dogs`, `SpawnSchedule schedule`
  statt `enemies`, `mostEnemiesAtOnce` und der beiden Pausen. `blueprintOf(EnemyKind)`
  liefert `zombies` oder `dogs`.
  - `tutorial()`: `SpawnSchedule.only(ZOMBIE, 1, 5 s, 5 s)`, `ZombieKind.tutorial()`.
  - `arcade()`: vorerst `SpawnSchedule.only(DOG, 1, 3 s, 3 s)`, `ZombieKind.arcade()`,
    `DogKind.arcade()`.
  - `hasRoomBeside` und `spawnPauseFrom` entfallen.
- [x] `Round`:
  - `spawn(now)`: Die Art kommt aus
    `schedule.nextKind(Headcount.of(enemies), now.since(started), kills, randomness)`.
    Bei `empty` erscheint niemand. Sonst erscheint der Gegner über
    `rules.blueprintOf(kind).appear(spot, now, randomness)`, die Stelle kommt wie bisher
    aus `enemySpawn().spotFor(...)`. Danach folgt immer `planNextSpawn(now)`.
  - `planNextSpawn(now)`: Ohne Platz wird `nextSpawn` leer. Mit Platz und ohne laufende
    Wartezeit gilt `nextSpawn = now + schedule.pauseFrom(randomness)`.
  - `bury`: `wasFull` entfällt, nach dem Abschuss folgt `planNextSpawn(now)`, sofern die
    Runde nicht beendet ist.
  - `advance`: vor der Prüfung von `nextSpawn` folgt `planNextSpawn(now)`.
  - Die Reihenfolge der Zufallswürfe beim Erscheinen bleibt: Stelle, dann Gegner, dann
    Wartezeit. Der Wurf um die Art kommt davor und nur, wenn beide Arten erlaubt sind.
- [x] `ZombieArcade.rules()` und die Helfer in `RoundTest` (`soloArcade`,
  `zombiesArrivingApart`, `standingHorde`) auf `SpawnSchedule.only(ZOMBIE, …)`
  umstellen. `RoundRulesTest` auf die neuen Felder umstellen.
- [x] `docs/design.md`, Abschnitt „Gegner im Arcade“ und „Zombies“: `RoundRules.mostEnemiesAtOnce`
  und `RoundRules.spawnPauseFrom` durch `SpawnSchedule` ersetzen.

**Automatisierte Verifikation**:
- [x] `HeadcountTest`, `SpawnStageTest` und `SpawnScheduleTest` laufen grün.
- [x] Alle bestehenden `RoundTest`-Fälle laufen unverändert grün, besonders
  `a_new_zombie_appears_five_seconds_after_the_lethal_impact`,
  `the_next_arcade_dog_appears_three_seconds_after_the_first_dies`,
  `a_zombie_falling_from_a_full_horde_starts_a_new_spawn_pause` und
  `a_zombie_falling_from_a_horde_with_room_keeps_the_running_spawn_pause`.
- [x] `gradlew spotlessApply`, `gradlew check -x test`, `gradlew test` und `gradlew build`
  laufen durch, der Architekturtest eingeschlossen.

### Phase 2: Gemischter Arcade nach Zeitplan

Abhängigkeiten: Phase 1

`SpawnSchedule.arcade()` bekommt Anfangsphase, Stufen, die Regel „ab 2 Hunden keine
Zombies“, 25 % Hundeanteil und 5 bis 20 s Wartezeit. `RoundRules.arcade()` nutzt ihn.

**Aufgaben**:
- [x] `SpawnScheduleTest` zuerst, dann die Anfangsphase: `Opening(int places,
  Milliseconds latestEnd)`. Solange `kills.total() == 0` und
  `playTime < latestEnd`, gilt die Anfangsphase mit `places` Plätzen und ohne Hunde.
  Danach entscheidet die erste Stufe, deren `until` noch nicht erreicht ist.
  Testfälle:
  - 1 Zombie und keine Abschüsse bei 1:00: kein Platz frei.
  - 1 Zombie und 1 Abschuss bei 1:00: Platz frei, nur Zombie erlaubt.
  - 1 Zombie und keine Abschüsse bei 2:00: Platz frei (Anfangsphase vorbei).
- [x] `SpawnScheduleTest` zuerst, dann die Stufenwahl an den Grenzen. „bis 2:00“ heißt:
  Bei genau 2:00 gilt schon die nächste Stufe. Testfälle je Stufe:
  - bis 2:00: 1 Z, kein Hund erlaubt
  - 2:30: 2 Z, beide Arten erlaubt. 3 Z: voll. 2 Z + 1 H: voll.
  - 3:30: 3 Z + 1 H: voll. 3 Z: nur Zombie.
  - 5:00: 2 Z + 1 H: beide. 2 Z + 2 H: voll. 3 Z + 1 H: voll.
  - 7:00: 4 Z + 2 H: voll. 3 Z + 2 H: kein Zombie (ab 2 Hunden), Hund nicht (Obergrenze
    2), also kein Platz.
  - 9:00: 3 Z + 2 H: nur Hund. 4 Z + 2 H: voll. 3 Z + 3 H: voll. 5 Z: beide.
- [x] `SpawnScheduleTest` zuerst, dann die Regel „ab 2 Hunden keine neuen Zombies“ als
  Konstante in `SpawnSchedule`, sie gilt in jeder Stufe.
- [x] `SpawnScheduleTest` zuerst, dann `SpawnSchedule.arcade()` mit den Werten aus den
  Akzeptanzkriterien: Anfangsphase 1 Platz bis spätestens 2:00, Wartezeit 5 bis 20 s,
  `dogShare = 0.25`. Würfe: `fraction() = 0.24` ergibt einen Hund, `0.25` einen Zombie.
- [x] `RoundRules.arcade()` nutzt `SpawnSchedule.arcade()`. `RoundRulesTest` anpassen.
- [x] Testhelfer `DogArcade.rules()` mit `SpawnSchedule.only(DOG, 1, 3 s, 3 s)` anlegen.
  Die Hundetests in `RoundTest` (ab `the_arcade_dog_barks_from_the_front_edge`) darauf
  umstellen, statt `Round.arcade(...)` zu nutzen.
- [x] `RoundTest` zuerst, dann über `Round.arcade(...)`:
  - `the_arcade_opens_with_a_single_zombie`
  - `the_arcade_waits_for_the_first_kill_before_a_second_enemy`
  - `the_arcade_brings_a_second_zombie_after_two_minutes_without_a_kill`
  - `a_new_stage_starts_a_spawn_pause_without_a_kill`: Bei voller Stufe bis 2:00 startet
    um 2:00 eine Wartezeit von 5 bis 20 s.
  - `a_dog_joins_the_arcade_after_two_minutes_when_chance_favours_it`
  - `two_dogs_hold_back_new_zombies`: `RoundRules` aus dem Arcade mit
    `new SpawnSchedule(Optional.empty(), List.of(new SpawnStage(Optional.empty(), 4, 2)),
    5 s, 5 s, 1.0)`. Es erscheinen 2 Hunde, danach in 60 s kein weiterer Gegner, obwohl
    2 Plätze frei sind.
- [x] `docs/design.md`, Abschnitt „Gegner im Arcade“: Hinweis „nur Hund zum Testen“
  ersetzen durch Anfangsphase, Stufenliste, gemeinsame Plätze, Hunde-Obergrenze, „ab 2
  Hunden keine neuen Zombies“, Wartezeit 5 bis 20 s und 25 % Hundeanteil. Im Abschnitt
  „Zombies“ die Punkte zu 3 bis 10 s und höchstens 8 Zombies durch einen Verweis auf
  „Gegner im Arcade“ ersetzen.
- [x] `docs/notes.txt`: „Arcade wieder mit Zombies und Hunden gemischt spielen (LF-023
  testet nur einen Hund).“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `SpawnScheduleTest` und `RoundTest` laufen grün.
- [x] Alle Hundetests laufen über `DogArcade` unverändert grün.
- [x] `gradlew spotlessApply`, `gradlew check -x test`, `gradlew test` und `gradlew build`
  laufen durch.

**Manuelle Verifikation**:
- [x] Arcade auf dem Handy starten: Am Anfang ist nur ein Zombie zu hören, nach dessen
  Tod kommen nach und nach bis zu 2 Zombies.
- [x] Nach 2 bis 3 Minuten mischt sich hin und wieder ein Hund dazu. Zombies bleiben
  deutlich häufiger.
- [x] Bis etwa 5 Minuten durchhalten: Sind 2 Hunde da, kommen keine neuen Zombies, bis
  einer der Hunde fällt.
- [x] Pause im Spiel verlängert die Stufen nicht: Nach langer Pause kommt keine
  sprunghafte Verstärkung.
- [x] Die Statistik am Ende nennt Zombies und Hunde getrennt.

## Notizen zur Umsetzung

- `SpawnSchedule` hat schon in Phase 1 die Komponente `Optional<Opening>`. Die Logik der
  Anfangsphase kam in Phase 2. `docs/design.md` wurde in Phase 2 einmal vollständig
  umgeschrieben statt in zwei Schritten.
- `dogShare = 1` heißt „keine Zombies“, `dogShare = 0` heißt „keine Hunde“. Damit würfelt
  auch `only(DOG, …)` nicht um die Art.
- Stufentest 3:30: Mit 3 Z und 0 H dürfen beide Arten kommen, weil 4 Plätze und 1 Hund
  erlaubt sind. Der Plan nannte „nur Zombie“. Geprüft wird stattdessen 2 Z + 1 H → nur
  Zombie.
- `two_dogs_hold_back_new_zombies` nutzt `dogShare = 0.5` statt `1.0`, sonst wären
  Zombies schon über den Anteil ausgeschlossen und die Regel ungeprüft. Die Hunde töten
  den Spieler nach etwa 17 s, daher prüft der Test 5 bis 17 s statt 60 s.
- Die Rundentests für Anfangsphase und Stufen nutzen einen Arcade mit stehenden Zombies
  (`standingArcade`), sonst stirbt der Spieler nach 34 s.
- Nicht im Plan: 10 Fälle in `PlayGameTest` setzten den Hund am Arcade-Start voraus. Sie
  erwarten jetzt wieder den Zombie, wie vor LF-023 (Startklänge, 34 s bis zum Tod, Biss
  nach 18 s, Einhorn im niedlichen Modus).
- Nach der Abnahme am 26.12.2026 auf Wunsch des Nutzers: Wartezeit im Arcade 3 bis 15 s
  statt 5 bis 20 s.

## Verweise

- Plan LF-023 Zombiehund: `docs/agents/plans/2026-12-25-zombiehund.md`
- Plan LF-010 Zombie-Horde: `docs/agents/plans/2026-12-23-zombie-horde.md`
- `docs/design.md`, Abschnitte „Arcade“ und „Zombiehund“
- `src/main/java/lurkingfear/game/domain/Round.java`,
  `src/main/java/lurkingfear/game/domain/RoundRules.java`
