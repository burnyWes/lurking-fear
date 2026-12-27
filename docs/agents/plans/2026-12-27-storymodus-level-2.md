---
date: 2026-12-27T19:51:35+00:00
git_commit: f05174f052892908d5ee9d52f57cdbec393c6210
branch: main
story: LF-031
topic: "Storymodus Level 2: drei Zombies, Weiterspielen nach Level 1 und mitgenommene Ausrüstung"
tags: [plan, story, arena, level, loadout, zombie, round, spoken-statistics, docs]
status: ready
---

# PLAN: LF-031 — Storymodus Level 2

Der Storymodus bekommt ein zweites Level im Stil von Level 1. Es ist länger und
verwinkelter und hat drei Zombies. Damit lässt sich prüfen, ob die Orientierung über
Wandsummen, Raumklänge und Ausgangs-Ping trägt. Level 2 schließt direkt an Level 1 an.
Gesundheit, gezogene Waffe und Munition werden mitgenommen. Außerdem bekommt jedes Level
eine eigene Zeichnung in `docs/levels/`. Grundlage ist das Gespräch vom 27.12.2026.

**Der Nutzer möchte den Aufbau von Level 2 nicht kennen.** Karte und Raumelemente stehen
deshalb nur in `docs/levels/level-2.md` und im Code. Dieser Plan, `docs/design.md`,
Commit-Nachrichten und Rückmeldungen im Gespräch nennen keine Maße, Koordinaten oder
Wegbeschreibungen von Level 2.

## Akzeptanzkriterien

**Ablauf**
- Nach Level 1 sagt die Ansage „Level 1 geschafft. … Tippe, um Level 2 zu starten.“ Ein
  Tippen startet Level 2. „Vorne“ wird dabei neu festgelegt, wie bei jedem Rundenstart.
  Ein Wisch nach oben wiederholt die Ansage.
- Nach Level 2 sagt die Ansage „Level 2 geschafft. … Tippe, um das Hauptmenü zu
  öffnen.“ Ein Tippen öffnet das Hauptmenü.
- Wer in Level 1 oder Level 2 stirbt, landet wie bisher nach einem Tippen im Hauptmenü.
- Wer aus der Pause ins Hauptmenü geht, verliert den Durchlauf.
- Der Menüpunkt Storymodus startet immer Level 1 mit voller Ausrüstung.
- Die Ergebnisanzeige („Level geschafft“) und die Ansage nennen nur die Werte des gerade
  gespielten Levels: Gegner, Zeit, Schüsse, Treffer, Kopfschüsse.
- Der Storymodus schreibt weiterhin keinen Highscore.

**Level 2**
- Karte und Raumelemente genau wie in `docs/levels/level-2.md`.
- Musik, Ausgangs-Ping, Laufen, Wandsummen, Wandanstoß und Raumklänge funktionieren wie
  in Level 1, ebenso der Laufhinweis beim Wisch nach oben.
- Drei Zombies mit Arcade-Werten (`ZombieKind.arcade()`). Jeder steht beim Start auf
  seinem Z-Feld, schläft und stöhnt, bis er freie Sicht auf den Spieler hat. Danach
  bleibt er wach und folgt um Wände herum, wie in Level 1. Es erscheinen keine weiteren
  Gegner.
- Startansage, in beiden Stimmungen gleich: „Level 2. Finde den Ausgang. Waffen und
  Gesundheit hast du aus Level 1 mitgenommen.“

**Mitgenommene Ausrüstung**
- Level 2 beginnt mit dem Stand vom Ende von Level 1:
  - gezogene Waffe,
  - Schuss im Magazin der Pistole,
  - Schuss im Magazin der Schrotflinte,
  - verbleibende Bisse.
- Ein Nachladen, das beim Betreten des Ausgangs noch läuft, zählt als fertig. Die Waffe
  startet dann mit vollem Magazin.
- Startet der Spieler mit 1 verbleibenden Biss, schlägt das Herz sofort beim Start und
  dann wie gewohnt alle 800 ms.
- Status, Bildschirmanzeige und Wisch nach oben zeigen von Anfang an den mitgenommenen
  Stand.

**Leveldateien**
- `docs/levels/tutorial.md`, `arcade.md`, `level-1.md` und `level-2.md` zeichnen jedes
  Level in der Form aus `docs/notes.txt`: Kachelkarte, Umgebungskarte und Legende.
- Die vier Dateien wurden zusammen mit diesem Plan angelegt.

## Wesentliche Entscheidungen und Abwägungen

1. **Karte von Level 2 nur in `docs/levels/level-2.md`:** Die Umsetzung überträgt
   Kachelzeilen und Raumelemente von dort nach `Arena.storyLevelTwo()`.
   - Warum: Der Nutzer will das Level blind erkunden. Der Plan bleibt trotzdem
     vollständig.
   - Auswirkung: Tests für Level 2 prüfen gegen die Datei. Weder `docs/design.md` noch
     Rückmeldungen im Gespräch beschreiben den Aufbau.
2. **`StoryLevel` als Enum in der Domäne** mit `ONE` und `TWO`:
   - Inhalt: `number()`, `arena()` (`Arena.storyLevelOne()` bzw. `storyLevelTwo()`) und
     `next()` (`Optional<StoryLevel>`, für `TWO` leer).
   - `RoundRules.story(StoryLevel)` ersetzt `story()`. `Round.story(StoryLevel, now,
     randomness, loadout)` ersetzt `Round.story(now, randomness)`.
   - `Level.STORY` bleibt. `PlayGame` merkt sich zusätzlich das laufende Story-Level.
   - Warum: Ein drittes Level braucht dann nur einen neuen Enum-Wert und eine Karte.
3. **Mehrfache Zombie-Marken:**
   - In `Arena.drawn` darf `Z` mehrfach vorkommen, `P` und `E` bleiben einmalig.
     `TileMark` erhält `allowsSeveral()` (nur `ZOMBIE`).
   - `Arena.tilesMarked(TileMark)` liefert alle Felder in Lesereihenfolge: oberste Zeile
     zuerst, darin von links nach rechts. `tileMarked` bleibt für einmalige Marken und
     wirft bei einer mehrfachen Marke.
   - `RoundRules.story(level)` setzt die Zombies über
     `SpawnPoint.InSequence(Mitten aller Z-Felder)`. Gegnerlimit und Plätze im Zeitplan
     sind die Anzahl der Z-Felder, Pausen 0 ms
     (`SpawnSchedule.only(ZOMBIE, anzahl, 0 ms, 0 ms)`).
   - Folge: Der erste Zombie erscheint im Konstruktor, die weiteren in den nächsten
     `advance`-Aufrufen zum selben Zeitpunkt. In Level 1 ändert sich nichts.
4. **`Loadout` als Wert in der Domäne:**
   `record Loadout(WeaponKind drawn, int pistolRounds, int shotgunRounds, PlayerHealth health)`.
   - Prüfungen: Schusszahlen zwischen 0 und Magazingröße, Gesundheit nicht tot.
   - `Loadout.fresh()`: Pistole gezogen, beide Magazine voll, volle Gesundheit.
   - `Arsenal(Loadout)` und `Firearm(kind, roundsInMagazine)` übernehmen den Stand. Der
     bisherige parameterlose Konstruktor `new Arsenal()` entfällt zugunsten von
     `new Arsenal(Loadout.fresh())`.
   - `Round.under(rules, now, randomness, loadout)` startet damit. `under(rules, now,
     randomness)` reicht `Loadout.fresh()` durch.
   - `Round.loadout(now)` liefert den Stand am Ende. `Firearm.roundsOnceReloaded(now)`
     zählt ein laufendes Nachladen als fertig.
   - Warum: Die Ausrüstung ist fachlicher Zustand. `PlayGame` reicht sie nur weiter.
5. **Herzschlag beim Start:** Ist die Gesundheit beim Start `isOnTheBrink()`, setzt der
   Konstruktor von `Round` `nextHeartbeat` auf den Startzeitpunkt.
6. **Weiterspielen in `PlayGame`:**
   - Neue Phase `AWAITING_NEXT_LEVEL`. Wird `EXIT_REACHED` erreicht und hat das Level
     ein `next()`, merkt sich `PlayGame` `round.loadout(now)` und das nächste Level.
     Nach der Ergebnisansage wechselt es in diese Phase statt nach `AWAITING_MENU`.
   - Ein Tippen startet die nächste Runde mit dem gemerkten Stand. Ein Wisch nach oben
     wiederholt `awaitingInformation`.
   - Der Menüpunkt Storymodus startet `StoryLevel.ONE` mit `Loadout.fresh()`.
   - `startRound` erhält Story-Level und Ausrüstung. Tutorial und Arcade starten mit
     `Loadout.fresh()`.
7. **Levelbezogene Ergebnisansage:** Die Signatur wird
   `SpokenStatistics.of(statistics, newHighscore, mood, Optional<StoryLevel> storyLevel)`.
   - Eröffnung bei `EXIT_REACHED`: „Level <n> geschafft. “
   - Schluss: „Tippe, um Level <n+1> zu starten.“, wenn das Ende `EXIT_REACHED` ist
     und `storyLevel.next()` existiert. Sonst wie bisher „Tippe, um das Hauptmenü zu
     öffnen.“
   - `ShownResult` bleibt bei „Level geschafft“.
8. **Startansagen bleiben in `PlayGame`:** Level 1 behält `STORY_STARTED`. Level 2 bekommt
   „Level 2. Finde den Ausgang. Waffen und Gesundheit hast du aus Level 1 mitgenommen.“
   Der zweite Satz kommt erst in Phase 2 dazu, wenn die Mitnahme wirklich gilt.

## Ausgangslage

```
Hauptmenü ──Storymodus──▶ PlayGame.startRound(STORY)
                              └─ Round.story(now, randomness)
                                   ├─ RoundRules.story(): Arena.storyLevelOne(),
                                   │    SpawnPoint.FixedSpot(einziges Z), Limit 1
                                   ├─ new Arsenal()            (immer voll)
                                   └─ PlayerHealth.full()
Ausgang ──▶ EXIT_REACHED ──▶ SpokenStatistics „Level 1 geschafft. … Hauptmenü …“
                         ──▶ Phase AWAITING_MENU ──Tippen──▶ Hauptmenü
```

- `Arena.drawn` (`Arena.java:79`) wirft, wenn eine Marke doppelt vorkommt.
  `tileMarked` (`Arena.java:131`) kennt nur einmalige Marken.
- `RoundRules.story()` (`RoundRules.java:75`) ist fest auf Level 1 und einen Zombie
  eingestellt.
- `Round` legt `Arsenal` (`Round.java:27`) und `PlayerHealth` (`Round.java:39`) selbst
  an. `Firearm` beginnt immer mit vollem Magazin (`Firearm.java:12`).
- `PlayGame.advanceRound` (`PlayGame.java:481`) wechselt nach jeder Ergebnisansage in
  `AWAITING_MENU`.
- `SpokenStatistics.openingFor` (`SpokenStatistics.java:42`) sagt fest „Level 1
  geschafft.“

## Zielbild

```
Hauptmenü ──Storymodus──▶ startRound(STORY, StoryLevel.ONE, Loadout.fresh())
                              └─ Round.story(level, now, randomness, loadout)
                                   ├─ RoundRules.story(level): level.arena(),
                                   │    InSequence(alle Z), Limit = Anzahl Z
                                   ├─ new Arsenal(loadout)
                                   └─ health = loadout.health(), Herzschlag ggf. sofort
Ausgang ──▶ EXIT_REACHED
   ├─ level.next() vorhanden: carried = round.loadout(now)
   │    „Level 1 geschafft. … Tippe, um Level 2 zu starten.“
   │    Phase AWAITING_NEXT_LEVEL ──Tippen──▶ startRound(STORY, TWO, carried)
   └─ sonst: „Level 2 geschafft. … Hauptmenü …“ ──▶ AWAITING_MENU
```

## Abstraktionen und Wiederverwendung

- `docs/levels/` - neu, eine Zeichnung je Level (bereits angelegt)
  - `tutorial.md`, `arcade.md`, `level-1.md`, `level-2.md`
- `src/main/java/lurkingfear/game/domain`
  - `StoryLevel.java` - neu, `number`, `arena`, `next`
  - `Loadout.java` - neu, `fresh`, Prüfungen
  - `TileMark.java` - `allowsSeveral`
  - `Arena.java` - mehrfache Marken in `drawn`, `tilesMarked`, `storyLevelTwo` mit
    Karte und Raumelementen aus `docs/levels/level-2.md`
  - `RoundRules.java` - `story(StoryLevel)` statt `story()`
  - `Firearm.java` - Konstruktor mit Schusszahl, `roundsOnceReloaded`
  - `Arsenal.java` - Konstruktor mit `Loadout`, `loadout(now, health)`
  - `Round.java` - `under(..., loadout)`, `story(level, ..., loadout)`, `loadout(now)`,
    Herzschlag beim Start
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java` - Story-Level und mitgenommene Ausrüstung,
    `AWAITING_NEXT_LEVEL`, Startansage Level 2
  - `SpokenStatistics.java` - Levelnummer und Schluss
- Wiederverwendet: `SpawnPoint.InSequence`, `SpawnSchedule.only`, `Fixture`,
  `Arena.drawn`, `Round.heartbeatDue`
- Tests: `ArenaTest`, `RoundRulesTest`, `StoryRoundTest`, `ZombieTest`, `FirearmTest`,
  `ArsenalTest`, neuer `LoadoutTest`, `SpokenStatisticsTest`, `PlayGameTest`
- `docs/design.md` - Abschnitt „Storymodus“: Levelfolge, Verweis auf `docs/levels/`,
  Ausrüstung

## Umsetzung

### Phase 1: Level 2 spielbar nach Level 1

Abhängigkeiten: keine

Nach Level 1 startet ein Tippen Level 2 mit drei schlafenden Zombies. Danach geht es ins
Hauptmenü. In dieser Phase beginnt Level 2 noch mit voller Ausrüstung.

**Aufgaben**:
- [x] `docs/levels/tutorial.md`, `arcade.md`, `level-1.md` und `level-2.md` anlegen
  (bei der Planung erledigt).
- [x] `ArenaTest`: `Arena.drawn` erlaubt mehrere `Z` und liefert sie über
  `tilesMarked(ZOMBIE)` in Lesereihenfolge. Ein doppeltes `P` oder `E` wirft weiterhin,
  `tileMarked(ZOMBIE)` bei mehreren Z ebenfalls.
- [x] `ArenaTest`: `storyLevelOne().tilesMarked(ZOMBIE)` ist genau das bisherige Z-Feld
  (der bestehende Test wird von `tileMarked` auf `tilesMarked` umgestellt).
- [x] `ArenaTest`: `Arena.storyLevelTwo()` hat genau die Kacheln, die Marken P, E und
  die drei Z sowie die Raumelemente aus `docs/levels/level-2.md`. Jede Kachel ist vom
  Start aus erreichbar, geprüft per Breitensuche über `contains` im Test.
- [x] `TileMark.allowsSeveral`, `Arena.drawn`, `Arena.tilesMarked` und
  `Arena.storyLevelTwo` umsetzen. Die Kachelzeilen und Raumelemente stammen aus
  `docs/levels/level-2.md`.
- [x] `StoryLevel` mit `number`, `arena` und `next` anlegen und mit einem kleinen
  `StoryLevelTest` absichern (`ONE.next()` ist `TWO`, `TWO.next()` ist leer).
- [x] `RoundRulesTest`: `RoundRules.story(StoryLevel.ONE)` entspricht dem bisherigen
  `story()`. `story(TWO)` hat die Arena von Level 2, den Start auf P, den Ausgang auf E,
  ein Gegnerlimit von 3 und als Erscheinungsorte die Mitten der drei Z in Lesereihenfolge.
- [x] `RoundRules.story(StoryLevel)` umsetzen, `story()` entfernen und die Aufrufer
  anpassen.
- [x] `StoryRoundTest`: In Level 2 stehen nach den ersten Frames zum Startzeitpunkt
  genau drei schlafende Zombies auf den Z-Feldern. Danach erscheint keiner mehr, auch
  nicht nach dem Tod eines Zombies.
- [x] `StoryRoundTest`: Ein Zombie in Level 2 wacht erst auf, wenn er freie Sicht auf den
  Spieler hat. Die anderen schlafen weiter.
- [x] `Round.story(StoryLevel, now, randomness)` umsetzen und die Aufrufer anpassen.
- [x] `SpokenStatisticsTest`: Nach Level 1 heißt es „Level 1 geschafft. … Tippe, um
  Level 2 zu starten.“, nach Level 2 „Level 2 geschafft. … Tippe, um das Hauptmenü zu
  öffnen.“ Tod, Tutorial und Arcade bleiben unverändert.
- [x] `SpokenStatistics.of(..., Optional<StoryLevel>)` umsetzen.
- [x] `PlayGameTest`: Nach „Level 1 geschafft“ startet ein Tippen Level 2 mit der
  Ansage „Level 2. Finde den Ausgang.“ und Arcade-Musik. Ein Wisch nach oben davor
  wiederholt die Ergebnisansage.
- [x] `PlayGameTest`: Nach „Level 2 geschafft“ öffnet ein Tippen das Hauptmenü. Ein
  erneuter Storymodus startet Level 1.
- [x] `PlayGameTest`: Wer in Level 2 stirbt, kommt nach einem Tippen ins Hauptmenü.
  Pause und dann Hauptmenü verlässt Level 2 ebenso.
- [x] `PlayGame` umsetzen: Feld für das laufende Story-Level, Phase
  `AWAITING_NEXT_LEVEL`, `startRound` mit Story-Level, Startansage für Level 2,
  `SpokenStatistics` mit Story-Level, Wisch nach oben in der neuen Phase.
- [x] `docs/design.md`, Abschnitt „Storymodus“:
  - Levelfolge (Tippen startet Level 2, danach Hauptmenü) beschreiben.
  - Unter „Level 2“ nur einen Verweis auf `docs/levels/level-2.md`, drei Zombies und die
    Startansage eintragen, ohne Karte.
  - Bei Level 1 auf `docs/levels/level-1.md` verweisen.
  - Die neue Ergebnisansage eintragen.

**Automatisierte Verifikation**:
- [x] Neue und angepasste Fälle in `ArenaTest`, `StoryLevelTest`, `RoundRulesTest`,
  `StoryRoundTest`, `SpokenStatisticsTest` und `PlayGameTest` laufen grün.
- [x] Bestehende Tests für Level 1, Tutorial und Arcade bleiben grün.
- [x] `gradlew build` läuft durch (Tests, Lint, Architekturtest, TeaVM).

**Manuelle Verifikation**:
- [ ] Nach Level 1 sagt die Ansage „Tippe, um Level 2 zu starten.“, und ein Tippen
  startet Level 2.
- [ ] In Level 2 hört man mehrere Zombies stöhnen, hinter Wänden dumpf, und kann sie
  auseinanderhalten.
- [ ] Level 2 lässt sich nur mit Gehör bis zum Ausgang durchspielen, auch im niedlichen
  Modus.

### Phase 2: Ausrüstung mitnehmen

Abhängigkeiten: Phase 1

Level 2 beginnt mit Gesundheit, gezogener Waffe und Munition vom Ende von Level 1.

**Aufgaben**:
- [x] `LoadoutTest`: `Loadout.fresh()` hat die Pistole gezogen, beide Magazine voll und
  3 Bisse. Negative oder zu große Schusszahlen und tote Gesundheit werden abgelehnt.
- [x] `Loadout` umsetzen.
- [x] `FirearmTest`: Eine Waffe mit vorgegebener Schusszahl beginnt damit.
  `roundsOnceReloaded` liefert während des Nachladens die volle Magazingröße, sonst den
  aktuellen Stand.
- [x] `ArsenalTest`: `new Arsenal(loadout)` zieht die vorgegebene Waffe und übernimmt
  beide Schusszahlen. `loadout(now, health)` gibt den Stand zurück, ein laufendes
  Nachladen zählt als fertig.
- [x] `Firearm` und `Arsenal` umsetzen. Bisherige Aufrufe von `new Arsenal()` stellen
  auf `Loadout.fresh()` um.
- [x] `StoryRoundTest`: Eine Runde mit Ausrüstung (Schrotflinte gezogen, 6 Schuss
  Pistole, 2 Schuss Schrotflinte, 1 Biss) meldet diesen Stand in `status`. Nach einem
  Waffenwechsel hat die Pistole 6 Schuss.
- [x] `StoryRoundTest`: Mit 1 verbleibenden Biss erklingt `HEARTBEAT` beim ersten
  `advance` und dann alle 800 ms. Mit voller Gesundheit erklingt er nicht.
- [x] `StoryRoundTest`: `loadout(now)` nach dem Ausgang gibt Waffe, Schusszahlen und
  Gesundheit zurück. Ein laufendes Nachladen zählt dabei als volles Magazin.
- [x] `Round` umsetzen: `under(rules, now, randomness, loadout)`,
  `story(level, now, randomness, loadout)`, `loadout(now)`, Herzschlag beim Start.
- [x] `PlayGameTest`: Wer Level 1 mit 6 Schuss in der Pistole und 1 Biss beendet, sieht
  und hört in Level 2 von Anfang an diesen Stand, über `RoundScreen` und den Wisch nach
  oben. Die gezogene Waffe bleibt gezogen.
- [x] `PlayGameTest`: Die Startansage von Level 2 lautet „Level 2. Finde den Ausgang.
  Waffen und Gesundheit hast du aus Level 1 mitgenommen.“
- [x] `PlayGameTest`: Ein neuer Storymodus aus dem Hauptmenü beginnt mit voller
  Ausrüstung, auch nach einem Durchlauf mit Verlusten.
- [x] `PlayGame` umsetzen: Ausrüstung beim Erreichen des Ausgangs merken und an
  `startRound` geben, Startansage ergänzen.
- [x] `docs/design.md`, Abschnitt „Storymodus“: mitgenommene Ausrüstung und Herzschlag
  beim Start beschreiben.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `LoadoutTest`, `FirearmTest`, `ArsenalTest`, `StoryRoundTest` und
  `PlayGameTest` laufen grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Level 1 mit angebrochenem Magazin und einem Biss beenden: Level 2 beginnt mit
  derselben Waffe, demselben Magazinstand und sofortigem Herzschlag.
- [ ] Nach einem Tod in Level 2 startet der Storymodus aus dem Hauptmenü wieder mit voller
  Ausrüstung bei Level 1.

## Notizen zur Umsetzung

- Die Notiz „Jedes Level soll einen Startscreen mit Infos/Story bekommen.“ wurde bei der
  Planung unter TODO in `docs/notes.txt` angehängt. Sie gehört nicht zu diesem Plan.
- Beim Rückmelden an den Nutzer den Aufbau von Level 2 nicht beschreiben.

## Verweise

- `docs/levels/level-2.md` (Karte, nur für die Umsetzung)
- `docs/agents/plans/2026-12-27-storymodus-level-1.md` (LF-028)
- `docs/agents/plans/2026-12-27-raumklaenge-level-1.md` (LF-029)
- `docs/design.md`, Abschnitt „Storymodus“
- `docs/notes.txt`, Form der Levelzeichnungen
