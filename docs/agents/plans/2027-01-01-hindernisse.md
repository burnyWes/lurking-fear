---
date: 2027-01-01T13:57:11+00:00
git_commit: 68a3043196bf970402d01783d677b4254e10a8f9
branch: main
story: LF-049
topic: "Hindernisse: kleine (s) und mittlere (m) Hindernisse im Level, im Klang, im Bild und auf der Karte"
tags: [plan, story, arena, round, enemies, audio, display, map, surroundings, docs]
status: done
---

# PLAN: LF-049 — Hindernisse

Story-Level bekommen Hindernisse, die eine ganze Kachel belegen: kleine (`s`, etwa eine
Kiste) und mittlere (`m`, etwa ein Regal). Beide versperren den Weg. Über ein kleines
Hindernis hinweg sieht und schießt man, ein mittleres wirkt dagegen wie eine Wand. Man
hört Hindernisse an einem höher gestimmten Wandsummen, sieht sie als niedrigere Schemen,
findet sie auf der Karte und hört sie in der Umgebungsbeschreibung. Erprobt wird alles in
einem neuen Testlevel „Die Hindernisse“.

Das ist der erste von drei Bausteinen vor Level 3. Danach folgen Trigger-Felder samt
Hunde-Boss und dann Level 3 selbst. Grundlage ist das Planungsgespräch vom 1.1.2027.
Hindernisse im Zufallsmodus folgen später in einem eigenen Plan (Notiz in
`docs/notes.txt`).

## Akzeptanzkriterien

**Einlesen**
- `Arena.drawn` liest `s` als kleines und `m` als mittleres Hindernis. Eine
  Hinderniskachel ist kein Boden.
- Eine Neonröhre darf über einem Hindernis hängen. Tropfstellen auf einem Hindernis und
  Fenster zwischen Boden und Hindernis werden beim Aufbau abgelehnt.

**Laufen**
- Spieler, Zombies und Hunde laufen weder auf noch durch ein Hindernis, auch nicht beim
  Schubsen, beim Rückstoß der Schrotflinte oder beim Sprung des Hundes.
- Die Wegfindung führt um Hindernisse herum, auch wenn der Gegner sein Opfer über ein
  kleines Hindernis hinweg sieht.
- Läuft man gegen ein Hindernis, klingt es genauso wie bei einer Wand.

**Kleines Hindernis `s`**
- Gegner sehen darüber hinweg und wachen auf.
- Schüsse fliegen darüber und treffen Gegner dahinter.
- Es dämpft keine Klänge, und Fenster sowie Licht dahinter bleiben sichtbar.

**Mittleres Hindernis `m`**
- Bei Sicht, Schüssen (Einschlag wie in der Wand), Dämpfung und Licht wirkt es wie eine
  Wand.

**Wahrnehmung im Spiel**
- Hindernisse summen wie Wände, nur höher gestimmt:
  - Wand: 70 Hz Ton, Rauschen um 1800 Hz, wie bisher
  - `m`: etwa 105 Hz und 2700 Hz
  - `s`: etwa 140 Hz und 3600 Hz
  - Die Werte stehen als Konstanten an einer Stelle.
- Der Schemen wächst vom unteren Bildschirmrand nach oben: bei `s` bis ein Drittel, bei
  `m` bis zwei Drittel der Höhe. Bei einer Wand bleibt er wie bisher über die volle Höhe.

**Karte**
- Ein aufgedecktes Hindernis erscheint als gefülltes Quadrat mit schmalem Bodenrand in
  `--map-obstacle`: normal `#081550`, invertiert `#f7eaaf`, das exakte Komplement.
  `s` und `m` sehen gleich aus.
- An Kanten zwischen Boden und Hindernis wird keine Wandlinie gezeichnet. Die Kante eines
  Hindernisses zur Wand bekommt eine Wandlinie.
- Hindernisse werden wie Boden aufgedeckt, sobald man daneben steht. Der
  Erkundungsanteil zählt nur begehbaren Boden.

**Umgebungsbeschreibung**
- Je Richtung zählt das Nächste, was den Weg versperrt. Beispiel:
  „Wand rechts 3 Meter, hinten unbekannt. Niedriges Hindernis vorne, 1 Meter.“ Für `m`
  heißt es „Hohes Hindernis“.
- Hindernisse teilen einen Raum nicht. Die Raumgröße zählt ihre Kacheln mit.

**Testlevel**
- Das Passwort ↑ ↑ ↓ ↓ in „Spiel laden“ öffnet das Testlevel „Die Hindernisse“. Es führt
  zu keinem anderen Level und ist in `docs/levels/obstacle-test.md` gezeichnet.
- Start mit Blick nach Norden, Zielkette nur der Ausgang, ein Zombie hinter `s` und einer
  hinter `m`.
- Der Startbildschirm steht in der Du-Form.

**Unverändert**
- Tutorial, Arcade, Zufallsmodus, Level 1 und 2 sowie die Tresor- und Feld-Testlevel
  verhalten sich wie bisher.

## Wesentliche Entscheidungen und Abwägungen

1. **Eine Sperre je Nicht-Boden-Kachel:** Neues Enum `Barrier` mit `WALL`, `MEDIUM`,
   `SMALL`. Die Arena hält neben `floor` eine `Map<Tile, Barrier>` der Hindernisse. Jede
   Kachel, die weder Boden noch Hindernis ist, ist `WALL`.
   - Warum: Jede Frage an die Arena entscheidet anhand der Sperre. Laufen sperrt alles
     außer Boden, Sicht und Schüsse sperren `WALL` und `MEDIUM`.
   - Auswirkung: `Barrier.blocksSight()`. `Barrier.drawnAs(char)` liest `s` und `m`.
2. **Zwei Strahlen statt einem:** `traceRay` bekommt, was passierbar ist, und meldet, an
   welcher Sperre er endet.
   - Sichtstrahl: Boden und `SMALL` sind passierbar. Ihn nutzen `canSee`,
     `wallHitFrom`, also Schüsse, Dämpfung, Aufwachen und Licht.
   - Laufstrahl: nur Boden ist passierbar. Ihn nutzen das neue `canWalkStraight`, das
     neue `obstructionFrom` für die Umgebungsbeschreibung, `tilesCrossed`, `nextWaypoint`
     und die Sprungweite des Hundes (`Dog.freeFlightTo`).
   - Warum: Sieht ein Zombie sein Opfer über eine Kiste hinweg, darf er nicht geradeaus
     in die Kiste laufen.
   - Auswirkung: `nextWaypoint` kürzt nur noch über `canWalkStraight` ab. Der Hund
     entscheidet, ob er direkt anläuft oder sucht (`Dog.java:126`, `Dog.java:275`,
     `Dog.java:514`), ebenfalls über `canWalkStraight`. Er wacht aber weiter über
     `canSee` auf (`Dog.java:121`).
3. **Ein Ziel in einer Hinderniskachel ist sichtbar, wenn der Sichtstrahl erst an dieser
   Kachel endet.**
   - Warum: Eine Neonröhre über einem Regal hängt an der Decke und soll nicht gedämpft
     klingen.
   - Auswirkung: Diese Sonderregel steht in `canSee`. Für Boden ändert sich nichts.
4. **Sperre in Wandfläche und Summen:** `WallFace` und `WallHum` tragen die `Barrier`.
   `FaceLine` gruppiert zusätzlich nach Sperre, damit eine Fläche nie halb Wand und halb
   Hindernis ist.
   - Warum: Das Summen kommt schon heute von Wandflächen (`Arena.wallHumsAround`). So
     summt jedes Hindernis ohne neuen Mechanismus.
   - Auswirkung: Tonhöhe und Schemenhöhe ergeben sich außen aus der Sperre.
5. **Die Höhe bleibt in der Domäne, Klang und Bild werden außen abgeleitet.**
   - Die Frequenzen stehen in `WebAudioSoundStage`, als Record `HumPitch` je `Barrier`.
   - Der Höhenanteil des Schemens steht in `WallShade`, das heute schon die
     Bildschirmlage berechnet (`heightShare`: 1/3, 2/3, 1).
   - `PageEffects` setzt `top` auf `(1 − heightShare) · 100 %`.
   - Warum: Das entspricht dem Onion-Schnitt. Die Domäne kennt keine Hertz und kein CSS.
6. **Dämpfung bleibt ein Ja oder Nein.** Eine halbe Dämpfung hinter `m` ist bewusst
   ausgelassen.
   - Warum: So hat es der Nutzer festgelegt. Sie käme erst, wenn sie im Spiel fehlt.
7. **Die Karte führt Hindernisse getrennt vom Boden:** `ExploredMap` deckt Hindernisse in
   einer eigenen Menge auf. `MapPicture.obstacles` trägt sie zur Karte.
   - Warum: Der Erkundungsanteil (`ExploredMap.exploration`) zählt nur begehbaren Boden.
   - Auswirkung: `roomTiles` und `roomAround` betrachten Boden und Hindernisse als
     Raumfläche. `sizeOfRevealed` und `passagesOutOf` nutzen Boden und Hindernisse, die
     aufgedeckt sind.
8. **Die Umgebungsbeschreibung nennt die Art:** `WallReading` trägt statt
   `Optional<Distance>` ein `Optional<Obstruction>` mit `Barrier` und `Distance`.
   - Warum: Man soll ohne Karte wissen, ob man über ein Hindernis schießen kann.
   - Auswirkung: `SpokenSurroundings` sagt zuerst einen Satz für Wände samt unbekannten
     Richtungen, dann je Hindernisart einen eigenen Satz. Die Einheit „Meter“ steht
     jeweils nach der ersten Zahl eines Satzes. Sind alle vier Richtungen Hindernisse,
     entfällt der Wandsatz.
9. **Hindernisse stehen in beiden Level-Karten.** In den Level-Dateien stehen `s` und `m`
   im Layout und in der Positionierung. Im Code stehen sie in der Kartenzeile wie `Z` oder
   `E`.
   - Warum: So hat es der Nutzer festgelegt. Beim Platzieren der Gegner sieht man die
     Hindernisse.
   - Auswirkung: Die Legende ändert sich. `level-3.md` ist schon nachgepflegt.
10. **Eigenes Testlevel `StoryLevel.OBSTACLE_TEST`.**
    - Warum: Wie beim Tresor- und beim Feld-Testlevel lässt sich alles auf kleinem Raum
      prüfen.
    - Auswirkung: Ein neuer Enum-Wert samt Karte, Startblickrichtung, Passwort,
      Startbildschirm und leerer Feldliste.

## Ausgangslage

- `Arena` kennt nur Boden und Wand. `Arena.drawn` (`Arena.java:142`) bricht bei
  unbekannten Zeichen mit „unknown tile“ ab.
- Alle Fragen zur Sicht laufen über `traceRay` (`Arena.java:356`). Er endet an der
  ersten Kachel, die kein Boden ist. `canSee` und `wallHitFrom` bauen darauf auf.
- Das Laufen (`reachable`, `Arena.java:547`) und die Wegfindung (`shortestPath`,
  `floorNeighborsOf`) fragen `isFloor`.
- `nextWaypoint` (`Arena.java:401`) läuft direkt auf das Ziel zu, wenn `canSee` es
  erlaubt.
- Wandflächen (`collectWallFaces`, `Arena.java:637`) entstehen an jeder Kante zwischen
  Boden und Nicht-Boden. Aus ihnen entstehen Summen (`wallHumsAround`) und Schemen
  (`WallShade`, `SeenSoundStage.shadesOf`).
- `WebAudioSoundStage.newHumVoice` (`WebAudioSoundStage.java:272`) erzeugt das Summen
  aus festen 70 Hz und einem Rauschen um 1800 Hz.
- `.shade` in `index.html:120` reicht von `top: 0` bis `bottom: 0`.
- `ExploredMap` deckt nur Boden auf. Wandlinien entstehen an Kanten zu Nicht-Boden
  (`ExploredMap.java:52`). Die Wandangabe misst über `tilesCrossed` und `wallHitFrom`
  (`ExploredMap.java:129`).
- `SpokenSurroundings.wallsOf` sagt alle vier Richtungen in einem Satz „Wand …“.

```
Arena (Boden | Wand)
  ├─ traceRay ── canSee ── Aufwachen, Dämpfung, Licht, Schüsse, nextWaypoint
  │           └─ wallHitFrom ── Schüsse, Wandangabe, Hundesprung
  ├─ reachable/isFloor ── Laufen, Schubsen
  ├─ shortestPath ── Wegfindung
  └─ wallFaces ── wallHumsAround ── Summen, Schemen
```

## Zielbild

```
Arena (Boden | Barrier: WALL, MEDIUM, SMALL)
  ├─ Sichtstrahl (Boden, SMALL passierbar)
  │     ├─ canSee ── Aufwachen, Dämpfung, Licht, Treffer
  │     └─ wallHitFrom ── Flugbahn der Kugel
  ├─ Laufstrahl (nur Boden passierbar)
  │     ├─ canWalkStraight ── nextWaypoint, Hund: direkt anlaufen oder suchen
  │     ├─ obstructionFrom ── Wandangabe mit Art
  │     └─ tilesCrossed, freeFlightTo
  ├─ reachable/isFloor ── Laufen, Schubsen (unverändert)
  └─ wallFaces (mit Barrier) ── WallHum(barrier)
          ├─ WebAudioSoundStage: HumPitch je Barrier
          └─ WallShade.heightShare ── PageEffects: top
```

Testlevel „Die Hindernisse“ (Positionierung, Norden oben):

```
  E 0 0 0 0 0 0
  0 0 Z 0 Z 0 0
  0 0 s 0 m 0 0
  0 0 0 0 0 0 0
  0 0 0 P 0 0 0
```

Umgebungsbeschreibung im Testlevel, Spieler in der Mitte der Kachel südlich der Kiste,
Blick nach Norden:

```
Ohne Kiste: „Wand vorne 3,5 Meter, rechts 4,5, hinten 1,5, links 2,5.“
Mit Kiste:  „Wand rechts 4,5 Meter, hinten 1,5, links 2,5. Niedriges Hindernis vorne, 0,5 Meter.“
```

Karte (▒ Boden, ▓ Hindernis mit Bodenrand, █ Wand):

```
 ██████████████████
 █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒█
 █▒▒▒▓▓▒▒▒▒▒▒▓▓▒▒▒█
 █▒▒▒▓▓▒▒▒▒▒▒▓▓▒▒▒█
 █▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒█
 ██████████████████
```

Schemen im Spiel:

```
 ┌──────────────────────────┐
 │                  ░▒▓▒░   │   Wand: volle Höhe
 │      ░▒▓▒░       ░▒▓▒░   │   m: zwei Drittel
 │      ░▒▓▒░  ░▒▒░ ░▒▓▒░   │   s: ein Drittel
 │      ░▒▓▒░  ░▒▒░ ░▒▓▒░   │
 └──────────────────────────┘
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Barrier.java` - neu: `WALL`, `MEDIUM`, `SMALL`, `blocksSight()`, `drawnAs(char)`
  - `Obstruction.java` - neu: Record `(Barrier barrier, Distance distance)`
  - `Arena.java` - Hindernisse beim Einlesen. Neu sind `barrierAt(Tile)`,
    `obstacles()`, `canWalkStraight`, `obstructionFrom` und der parametrisierte
    `traceRay`. `canSee` bekommt die Sonderregel für Hinderniskacheln, `nextWaypoint`
    kürzt über `canWalkStraight` ab, `tilesCrossed` folgt dem Laufstrahl. `FaceLine` und
    `WallFace` tragen die Sperre. `roomTiles` und `roomAround` zählen Hindernisse mit.
    Dazu kommen `requireFitting` für Röhre, Tropfstelle und Fenster, `equals`/`hashCode`
    mit Hindernissen, die Karte `STORY_OBSTACLE_TEST` und `storyObstacleTest()`.
  - `WallFace.java` - zusätzliches Feld `barrier`
  - `WallHum.java` - zusätzliches Feld `barrier`
  - `WallShade.java` - zusätzliches Feld `heightShare`
  - `Dog.java` - `canWalkStraight` beim Anlaufen und Suchen, `freeFlightTo` über den
    Laufstrahl
  - `ExploredMap.java` - Hindernisse getrennt aufdecken, `wallLines` ohne
    Boden-Hindernis-Kanten und mit Hindernis-Wand-Kanten, `obstacles()`, Wandangabe über
    `obstructionFrom`, Raum und Durchgänge mit aufgedeckten Hindernissen
  - `WallReading.java` - `Optional<Obstruction>` statt `Optional<Distance>`
  - `MapPicture.java` - zusätzliches Feld `obstacles`
  - `StoryLevel.java` - `OBSTACLE_TEST`: `arena`, `startFacing`, `next`, `password`,
    `fields`, `goalChain`
- `src/main/java/lurkingfear/game/application`
  - `SpokenSurroundings.java` - Wandsatz und Hindernissätze
  - `LevelBriefing.java` - Startbildschirm „Die Hindernisse“
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/WebAudioSoundStage.java` - `HumVoice` hält Ton und Bandpass, `HumPitch` je
    `Barrier`, Frequenzen gleiten wie die Lautstärke
  - `page/PageEffects.java` - `place` für Schemen setzt zusätzlich `top`
  - `page/MapCanvas.java` - `drawObstacles` zwischen Boden und Wänden
- `src/main/webapp/index.html` - `--map-obstacle` in beiden Farbschemen
- `docs/levels/legende.md`, `docs/levels/obstacle-test.md`, `docs/design.md`

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Hindernisse im Level

Abhängigkeiten: keine

Hindernisse werden eingelesen und sperren Laufen, Sicht, Schüsse und Dämpfung je nach
Art. Das Testlevel ist spielbar. Hindernisse summen darin noch wie Wände und erscheinen
weder auf der Karte noch in der Umgebungsbeschreibung. An Kanten zu Hindernissen zeichnet
die Karte bis Phase 3 Wandlinien.

**Aufgaben**:
- [x] Test zuerst: `BarrierTest`: `drawnAs` für `s` und `m`, sonst leer. `blocksSight`
  gilt für `WALL` und `MEDIUM`, nicht für `SMALL`.
- [x] `Barrier` anlegen.
- [x] Test zuerst: `ArenaTest` mit kleinen gezeichneten Karten:
  - `s` und `m` sind keine Bodenkacheln, `barrierAt` liefert die Art, außerhalb `WALL`.
  - `walk` und `shoved` halten vor beiden Arten.
  - `canSee` sieht über `s`, nicht über `m`. `wallHitFrom` fliegt über `s` und endet an
    `m`.
  - `canWalkStraight` ist an beiden Arten falsch.
  - `nextWaypoint` führt um `s` herum, obwohl das Ziel sichtbar ist.
  - Ein Punkt in einer `m`-Kachel ist sichtbar, wenn der Strahl erst an dieser Kachel
    endet.
  - `wallHumsAround` liefert Summen an Hinderniskanten mit der richtigen Sperre. Eine
    Fläche ist nie gemischt.
  - `roomAround` umfasst Hindernisse im Raum.
  - Eine Röhre auf `s` oder `m` ist erlaubt. Eine Tropfstelle auf einem Hindernis und
    ein Fenster zwischen Boden und Hindernis werden abgelehnt.
  - Bestehende Arenen ohne Hindernisse verhalten sich unverändert.
- [x] `Arena` umsetzen. `traceRay` bekommt die Passierbarkeit als Parameter und liefert
  Trefferpunkt und Sperre. Dazu kommen `canSee` mit Sonderregel, `canWalkStraight`,
  `obstructionFrom` und `nextWaypoint` über `canWalkStraight`. `WallFace.barrier` und
  `WallHum.barrier` kommen dazu, `FaceLine` gruppiert nach Sperre.
- [x] Test zuerst: `ZombieTest` bzw. `DogTest`:
  - Ein Zombie hinter `s` wacht auf und läuft außen herum, statt an der Kiste zu hängen.
  - Ein Zombie hinter `m` schläft.
  - Ein Hund, der sein Opfer über `s` sieht, sucht einen Weg herum. Sein Sprung endet
    vor einem Hindernis.
- [x] `Dog` auf `canWalkStraight` und den Laufstrahl umstellen.
- [x] Test zuerst: `ObstacleRoundTest` mit dem Testlevel oder einer kleinen Karte:
  - Ein Schuss über `s` trifft den Zombie dahinter.
  - Ein Schuss auf `m` schlägt in `m` ein und trifft nicht.
  - Das Stöhnen hinter `m` ist gedämpft (`behindWall`), hinter `s` nicht.
  - Gegen `s` zu laufen ergibt `WALL_BUMP`.
  - Ein Fenster hinter `s` bleibt sichtbar, hinter `m` nicht.
- [x] Prüfen, dass `Round` ohne weitere Änderungen besteht. Nur falls nötig, nachziehen.
- [x] `StoryLevel.OBSTACLE_TEST`:
  - Titel „Testlevel“, Blick nach Norden, Passwort `UP, UP, DOWN, DOWN`, kein
    Folgelevel, keine Felder, Kette `[EXIT]`
  - `Arena.storyObstacleTest()` mit
    ```java
    List.of("E000000", "00Z0Z00", "00s0m00", "0000000", "000P000")
    ```
  - `StoryLevelTest`, `StoryPasswordTest` und `RoundRulesTest` ergänzen, etwa „Passwort
    entsperrt das Hindernis-Testlevel“ und „Passwörter sind eindeutig“.
- [x] Test zuerst: `LevelBriefingTest`. Der Startbildschirm heißt „Testlevel — Die
  Hindernisse“ und steht in der Du-Form: „In diesem Raum stehen eine Kiste und ein Regal.
  Über die Kiste kannst du hinwegschießen, das Regal hält Kugeln auf wie eine Wand. Hinter
  beiden lauert ein Zombie. Der Fahrstuhl ist hinten links.“ Danach folgen die
  Laufanleitung und das Passwort.
- [x] `LevelBriefing` ergänzen. Der Text ist für beide Stimmungen gleich, wie bei den
  anderen Testleveln.
- [x] `docs/levels/obstacle-test.md` nach der Legende anlegen: Layout, Positionierung,
  Blick Norden, Erläuterungen mit Passwort und dem, was sich prüfen lässt.
- [x] `docs/levels/legende.md`:
  - `s` und `m` unter „Zeichen im Layout“ und „Zeichen in der Positionierung“
  - neuer Abschnitt „Hindernisse“ mit den Regeln für Laufen, Sicht, Schüsse und
    Dämpfung
  - Röhre über Hindernis erlaubt, Tropfstelle nicht
  - `obstacle-test.md` in die Quellen aufnehmen
- [x] `docs/design.md`: neuer Abschnitt „Hindernisse“ unter „Storymodus“ mit Verweis auf
  LF-049. `obstacle-test.md` in die Liste der Level-Dateien aufnehmen.

**Automatisierte Verifikation**:
- [x] `BarrierTest`, `ArenaTest`, `ZombieTest`, `DogTest`, `ObstacleRoundTest`,
  `StoryLevelTest`, `StoryPasswordTest`, `RoundRulesTest` und `LevelBriefingTest` sind
  grün.
- [x] `StoryRoundTest`, `SafeRoundTest`, `FieldRoundTest` und `RandomRoundTest` sind
  unverändert grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

### Phase 2: Summen und Schemen nach Höhe

Abhängigkeiten: Phase 1

**Aufgaben**:
- [x] Test zuerst: `WallShadeTest`: `heightShare` ist 1 für `WALL`, 2/3 für `MEDIUM` und
  1/3 für `SMALL`. Lage, Breite und Deckkraft bleiben wie bisher.
- [x] `WallShade.heightShare` aus `WallHum.barrier` ableiten.
- [x] `PageEffects.shade`: `top` auf `(1 − heightShare) · 100 %` setzen. Das bestehende
  `bottom: 0` aus `.shade` bleibt.
- [x] `WebAudioSoundStage`:
  - `HumVoice` hält `tone` und `bandPass`.
  - `HumPitch` je `Barrier` (Ton- und Rauschfrequenz) steht als Konstanten an einer
    Stelle: Wand 70 Hz und 1800 Hz, `MEDIUM` 105 Hz und 2700 Hz, `SMALL` 140 Hz und
    3600 Hz.
  - `hum` setzt die Frequenzen je Stimme mit `setTargetAtTime` und
    `HUM_GLIDE_SECONDS`.
- [x] `docs/design.md`, Abschnitt „Hindernisse“: Tonhöhen und Schemenhöhen ergänzen.

**Automatisierte Verifikation**:
- [x] `WallShadeTest` ist grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

### Phase 3: Karte und Umgebungsbeschreibung

Abhängigkeiten: Phase 1

**Aufgaben**:
- [x] Test zuerst: `ExploredMapTest`:
  - Neben einem Hindernis zu stehen deckt es auf. `obstacles()` liefert es.
  - `exploration()` zählt nur Boden.
  - `wallLines` enthält keine Kante zwischen Boden und Hindernis, aber die Kante
    zwischen Hindernis und Wand.
  - Die Wandangabe liefert die nächste Sperre mit Art und Entfernung, für die Kiste im
    Testlevel etwa `SMALL` und 0,5 m.
  - Ein Raum mit Hindernis gilt als ein Raum mit voller Größe, sobald Boden und
    Hindernisse aufgedeckt sind.
- [x] `Obstruction` anlegen, `WallReading` umstellen, `ExploredMap` umsetzen.
  `MapPicture.obstacles` ergänzen, `ExploredMap.picture` füllt es.
- [x] Test zuerst: `SpokenSurroundingsTest`:
  - nur Wände: wie bisher
  - Wände und ein `s`: „Wand rechts 4,5 Meter, hinten 1,5, links 2,5. Niedriges
    Hindernis vorne, 0,5 Meter.“
  - `m`: „Hohes Hindernis …“
  - zwei Richtungen mit `s`: „Niedriges Hindernis vorne 1 Meter, links 2.“
  - alle vier Richtungen Hindernisse: kein Wandsatz
  - unbekannte Richtungen bleiben im Wandsatz.
- [x] `SpokenSurroundings.wallsOf` auf Wandsatz und Hindernissätze umbauen.
- [x] `index.html`: `--map-obstacle: #081550` im normalen und `#f7eaaf` im invertierten
  Schema.
- [x] `MapCanvas.drawObstacles`: Jedes Hindernis wird als Quadrat mit einem Rand von
  etwa 15 % der Kachel gefüllt, gezeichnet nach dem Boden und vor Ziel, Ausgang und
  Wänden.
- [x] `docs/design.md`, Abschnitt „Hindernisse“: Karte und Umgebungsbeschreibung
  ergänzen.

**Automatisierte Verifikation**:
- [x] `ExploredMapTest` und `SpokenSurroundingsTest` sind grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

**Manuelle Verifikation** (nach Phase 3, auf dem Handy im Testlevel „Die Hindernisse“):
- [x] Kiste, Regal und Außenwand klingen unterscheidbar. Die Kiste summt am höchsten.
  Die Frequenzen gegebenenfalls nachstimmen.
- [x] Die Schemen von Kiste und Regal sind niedriger als die der Wand, die Kiste am
  niedrigsten.
- [x] Der Zombie hinter der Kiste wacht sofort auf, läuft außen herum und lässt sich über
  die Kiste hinweg erschießen.
- [x] Der Zombie hinter dem Regal schläft, sein Stöhnen klingt gedämpft, und ein Schuss
  auf das Regal schlägt dort ein.
- [x] Auf der Karte erscheinen beide Hindernisse als dunkelblaue Quadrate ohne
  Wandlinien, auch invertiert.
- [x] Die Umgebungsbeschreibung nennt „Niedriges Hindernis“ bzw. „Hohes Hindernis“.
- [x] Level 1, Level 2 und die übrigen Testlevel spielen sich wie vorher.

## Notizen zur Umsetzung

- `--map-obstacle` nach der Prüfung auf dem Handy dunkler gestellt: normal `#040b2c`,
  invertiert `#fbf4d3`.
- `Arena.edgeSpotFacing` nutzt den Laufstrahl, damit ein Spawn-Punkt nie in einem
  Hindernis landet.

## Verweise

- Notizen: `docs/notes.txt`, TODO „Kleine und große Hindernisse …“ und die `m`-Einträge
  zu Schemenfarben und Hindernissen im Zufallsmodus
- Level 3 als Anwendungsfall: `docs/levels/level-3.md` (Hindernisse schon in beiden
  Karten)
- Vorbilder für Testlevel und Aufbau: Plan LF-045
  `docs/agents/plans/2026-12-30-tresor-im-testlevel.md`, Plan LF-048
  `docs/agents/plans/2027-01-01-ereignisfelder.md`
- Wandschemen: Plan `docs/agents/plans/2026-12-28-wandschemen.md`
- Legende: `docs/levels/legende.md`
