---
date: 2026-12-27T11:48:46+00:00
git_commit: c7ae8dba30816c1d0fce58430e2ab3f9ec06ce67
branch: main
story: LF-028
topic: "Storymodus mit Level 1: Laufen, Wände, Ausgang und wachender Zombie"
tags: [plan, story, arena, walking, touch, sound, wall-hum, exit, zombie, pathfinding, menu]
status: implemented
---

# PLAN: LF-028 — Storymodus mit Level 1

Der Storymodus ist der erste Modus, in dem man sich bewegt. Man läuft durch ein Level aus
Gang und Raum, hört die Wände summen, folgt dem Ping des Ausgangs und muss unterwegs
einen Zombie erledigen, der erst losläuft, wenn er einen sieht. Grundlage ist der Punkt
„Storymodus“ unter TODO in `docs/notes.txt`, präzisiert im Gespräch vom 27.12.2026.

## Akzeptanzkriterien

**Hauptmenü**
- Reihenfolge von links nach rechts: Tutorial (−30°), Storymodus (0°, vorne), Arcade
  (30°), Highscore (60°), Optionen (90°).
- Beim Öffnen ist der Storymodus ausgewählt. Die Eingangsansage nennt ihn statt des
  Tutorials: „Hauptmenü. … Storymodus“.
- Pause- und Optionsmenü bleiben unverändert (erster Punkt vorne).

**Level 1**
- Karte, 1 m je Kachel, Norden oben, Zeile 9 oben:

  ```
  Zeile 9   0 0 0 0 0 0 0 0 Z E
  Zeile 8   0
  Zeile 7   0
  Zeile 6   0
  Zeile 5   0
  Zeile 4   0
  Zeile 3   0
  Zeile 2   0 0 0
  Zeile 1   0 0 0
  Zeile 0   0 P 0
            Spalte 0
  ```

- Alles außer den Kacheln ist Wand. Der Spieler startet in der Mitte von Kachel (1, 0)
  und blickt nach Norden („vorne“ wird wie in jeder Runde beim Start festgelegt).
- Musik wie im Arcade-Modus (`Music.ARCADE`).
- Startansage, in beiden Stimmungen gleich: „Storymodus, Level 1. Finde den Ausgang, er
  pingt alle drei Sekunden. Halte den oberen Rand gedrückt, um in Blickrichtung zu
  laufen.“
- Ein Wisch nach oben nennt zuerst „Oberen Rand gedrückt halten läuft,“ und danach die
  Gesten und den Status wie im Tutorial.

**Laufen**
- Ein Finger, der im obersten Viertel des Bildschirms aufsetzt, startet sofort das
  Laufen. Loslassen oder Abbruch der Berührung beendet es. Diese Berührung ergibt keine
  Geste (kein Tippen, kein Wischen).
- Gelaufen wird mit 1 m/s in Blickrichtung.
- Während des Laufens werden keine weiteren Berührungen ausgewertet, Schießen, Nachladen
  und Waffenwechsel gehen also nur im Stehen.
- Der Spieler hält 0,1 m Abstand zu jeder Wand. Was von der Bewegung in eine Wand führen
  würde, entfällt, der Rest gleitet an der Wand entlang (getrennt nach Ost-West- und
  Nord-Süd-Anteil).
- Kommt der Spieler neu an eine Wand (Bewegung wurde gekappt, im Frame davor nicht),
  erklingt einmal `Sound.WALL_BUMP` beim Spieler, auf Android mit kurzer Vibration.
  Solange er weiter dagegen drückt, kommt nichts Neues. Erst nach einem Frame ohne
  Kappung oder nach Loslassen ist der Hinweis wieder möglich.
- Alle 500 ms Laufzeit erklingt ein Schritt beim Spieler, zufällig einer von drei
  (`PLAYER_STEP_1` bis `_3`, Wiederholung erlaubt). Der erste Schritt kommt sofort beim
  Loslaufen. Im niedlichen Modus dieselben Schritte.
- Pause, Verstecken der Seite und Rundenende beenden das Laufen.
- In Tutorial und Arcade startet ein Finger oben kein Laufen, dort bleibt alles wie
  bisher.

**Wandsummen**
- Jede gerade Wandfläche summt von ihrem dem Spieler nächstgelegenen Punkt aus, sofern
  der Spieler diesen Punkt direkt sehen kann.
- Lautstärke: voll bei 0,1 m, linear fallend auf still bei 2 m. Mit Kachelmitten:
  0,5 m ≈ 80 %, 1,5 m ≈ 25 %, 2,5 m still.
- Der Ton ist tief (etwa 70 Hz) mit leichtem Rauschen und wird über Web Audio erzeugt,
  ohne Datei. Er hängt an der Effektlautstärke.
- In Tutorial und Arcade summen die Außenwände nicht (dort gibt es kein Laufen).
- In Pause und nach Rundenende verstummt das Summen, beim Fortsetzen kommt es wieder.

**Ausgang**
- Die Kachel E pingt alle 3 s, der erste Ping beim Start. Der Ping ist ein kurzer heller
  Sinuston mit Nachklang, über Web Audio erzeugt.
- Er kommt geradlinig aus der Mitte von E. Mit der Entfernung wird er halb so stark
  leiser wie Gegnerklänge (`rolloffFactor` 0,5), aber nie leiser als in 4 m Entfernung.
- Liegt eine Wand zwischen Spieler und Mitte von E, klingt er dumpf (Tiefpass).
- Betritt der Spieler die Kachel E, endet die Runde mit `RoundEnding.EXIT_REACHED`, ohne
  Wartezeit. Die Musik verstummt. Laufende Kugeln und geplante Klänge entfallen.
- Ergebnisanzeige: Überschrift „Level geschafft“, Zeilen wie beim Tutorial.
- Ansage: „Level 1 geschafft. 1 Zombie in 1 Minute 20. 9 Schüsse, 5 Treffer, davon 1
  Kopfschuss. Tippe, um das Hauptmenü zu öffnen.“ (Zahlen als Beispiel, niedlich mit
  Einhorn und Herztreffer wie gewohnt).
- Der Storymodus schreibt keinen Highscore.

**Zombie**
- Ein einziger Zombie mit Arcade-Werten (`ZombieKind.arcade()`: 0,5 m/s, 4 bis 8
  Pistolentreffer) erscheint beim Start in der Mitte von Kachel Z. Danach erscheint
  keiner mehr.
- Er schläft, bis die Sichtlinie zwischen ihm und dem Spieler frei ist. Schlafend steht
  er still und stöhnt wie gewohnt, ohne Schlurfschritte.
- Ab der ersten freien Sichtlinie bleibt er wach, auch wenn die Sicht wieder abreißt.
  Er läuft auf dem kürzesten Weg um die Wände herum auf den Spieler zu und beißt wie
  bisher.
- Was der Zombie von sich gibt (Stöhnen, Schlurfen), klingt dumpf, wenn beim Erklingen
  eine Wand zwischen Spieler und Zombie liegt, genauso wie der Ping des Ausgangs. Ein
  bereits laufender Klang behält seine Klangfarbe.
- Schubsen (3 m) und Rückstoß gleiten an Wänden entlang: Der Teil der Bewegung, der in
  eine Wand führen würde, entfällt, der Rest rutscht an der Wand entlang. Der Zombie
  hält dabei 0,3 m Abstand zu jeder Wand (halbe Körperbreite). Um Ecken wird er nicht
  geschoben, an einer Stirnwand ist Schluss. Durch Wände wird er nie gedrückt.
- Prallt er dabei gegen eine Wand (Bewegung wurde gekappt), erklingt 300 ms nach dem
  Stoß `Sound.WALL_BUMP` an seiner Landeposition, in beiden Stimmungen.
- Diese Regel gilt in allen Modi und für alle Gegner. Im Arcade-Modus rutscht ein
  Gegner am Rand deshalb künftig an der Wand entlang, statt 0,5 m davor stehen zu
  bleiben.
- In Tutorial und Arcade ist die Sicht immer frei, dort ändert sich nichts.

**Schüsse und Zielhilfe**
- Kugeln enden an der ersten Wand, die sie treffen, auch an inneren Wänden. Dort
  erklingt wie bisher der Wandeinschlag.
- Gegner hinter einer Wand werden nicht getroffen.
- Die Zielhilfe berücksichtigt nur Gegner, die der Spieler direkt sehen kann.

**Tod**
- Wie im Arcade-Modus: „Du bist tot …“ bzw. „Du bist verknuddelt …“, Game-over-Musik.

## Wesentliche Entscheidungen und Abwägungen

1. **`Arena` wird zum Grundriss aus Kacheln.** Aus dem Record mit Spalten und Zeilen wird
   eine Klasse mit einer Menge begehbarer Kacheln. `Arena.rectangle(columns, rows)`
   erzeugt Tutorial und Arcade, `Arena.drawn(...)` liest eine Karte aus Textzeilen
   (`0`, `P`, `Z`, `E`, Leerzeichen = Wand, oberste Zeile zuerst).
   - Warum: Schuss, Sichtlinie, Laufen, Summen, Wegfindung, Schubsen und Rückstoß
     brauchen dasselbe Wissen über Wände.
   - Auswirkung: `wallHitFrom` läuft künftig Kachel für Kachel entlang des Strahls.
     `edgeSpotFacing` und `pushedAway` bauen darauf auf und beachten damit innere Wände
     von selbst. Für Rechtecke liefern alle Methoden exakt die bisherigen Ergebnisse,
     abgesichert durch die bestehenden Tests.
2. **Sichtlinie als Fähigkeit der Arena:** `Arena.canSee(from, to)` ist wahr, wenn der
   Strahl von `from` zu `to` keine Wand trifft, bevor er `to` erreicht.
   - Auswirkung: Die Regel „Zombie schläft bis Sichtlinie“ gilt in allen Modi ohne
     Sonderfall, weil im Rechteck die Sicht immer frei ist.
3. **Wegfindung auf dem Kachelraster:** `Arena.nextWaypoint(from, to)` sucht per
   Breitensuche über die vier Nachbarn den kürzesten Kachelweg und liefert den
   entferntesten Punkt dieses Wegs (Kachelmitten, am Ende `to` selbst), den man von
   `from` aus sieht.
   - Warum: Der Zombie läuft so um Ecken, nimmt aber gerade Abkürzungen, wo die Sicht
     frei ist. Für ein Level dieser Größe reicht die Breitensuche je Frame.
4. **Wandflächen werden beim Erzeugen der Arena gesammelt.** Eine `WallFace` ist eine
   größtmögliche gerade Strecke aus Kachelkanten zwischen Boden und Wand, mit der Seite,
   auf der der Boden liegt. `Arena.wallHumsAround(listener)` liefert für jede Fläche den
   nächsten Punkt, prüft die Sichtlinie (vom Spieler zu einem Punkt 1 mm vor der Fläche)
   und berechnet die Lautstärke.
   - Ergebnis: `WallHum(Position source, Loudness loudness)`. `Loudness` ist ein neuer
     Wert zwischen 0 und 1, weil `Volume` nur Zehnerschritte kennt.
5. **Laufen über die Arena:** `Arena.walk(from, direction, distance)` liefert einen
   `Stride(Position reached, boolean blocked)`. Ost-West- und Nord-Süd-Anteil werden
   nacheinander bewegt und jeweils so gekappt, dass 0,1 m Abstand zu jeder Wandkachel
   bleibt.
   - Warum: Das ergibt das Gleiten von selbst und verhindert das Durchrutschen an Ecken.
6. **Der Spieler wird beweglich.** `Round.player` ist nicht mehr `final`.
   `Round.startWalking(now)` und `Round.stopWalking()` schalten das Laufen. `advance`
   bewegt den Spieler zuerst, dann prüft es den Ausgang, dann jagen die Gegner.
   `RoundRules` erhält `Optional<Speed> walkingPace`, nur der Storymodus hat ihn.
   `startWalking` ohne Laufgeschwindigkeit tut nichts.
7. **Gegner erhalten die Arena.** `Enemy.hunt(prey, arena, now)` und
   `Enemy.shoveAwayFrom(prey, arena, now)`. Der Zombie nutzt `canSee`, `nextWaypoint`
   und `shoved`. Der Hund nimmt die Arena an und verhält sich beim Laufen unverändert,
   weil er im Storymodus nicht vorkommt.
8. **Ausgang als Teil der Regeln:** `RoundRules` erhält `Optional<Tile> exit`. `Round`
   plant den Ping alle 3 s und beendet die Runde, sobald die Spielerposition auf der
   Ausgangskachel liegt. Neues `RoundEnding.EXIT_REACHED` mit 0 ms Statistikpause.
9. **Ein einziger Gegner:** `RoundRules` erhält `Optional<Integer> mostEnemiesInAll`.
   Ist er erreicht, plant `Round` keinen weiteren Gegner mehr. Der Storymodus setzt 1.
   Zeitplan: `SpawnSchedule.only(ZOMBIE, 1, 0 ms, 0 ms)`.
10. **Gedämpfter Klang:** `SoundCue` erhält `boolean muffled` und die Fabrik
    `SoundCue.muffledAt(sound, source)`. `SeenSoundStage`, `FeltSoundStage` und
    `MoodMusic` reichen das unverändert durch, `Mood.soundFor` behält es bei
    (`withSound`).
11. **Erzeugte Klänge:** `Sound.EXIT_PING` ist ein erzeugter Klang
    (`Sound.isSynthesized()`). `WebAudioSoundStage` lädt dafür keine Datei, sondern
    spielt ihn über Oszillator und Hüllkurve. `SoundFiles` kennt ihn nicht.
    `SoundMix` erhält je Klang `rolloffOf` (Ping 0,5, sonst 1) und
    `farthestHeardOf` (Ping 4 m, sonst unbegrenzt). Liegt die Quelle weiter weg, setzt
    die Bühne den Panner auf diese Entfernung in derselben Richtung.
12. **Summen als Dauerton über den Port:** `SoundStage.hum(List<WallHum> hums)` wird in
    jedem Frame der Runde aufgerufen. `WebAudioSoundStage` hält dafür einen Vorrat an
    Stimmen (Oszillator 70 Hz plus gefiltertes Rauschen, Panner, Lautstärke), passt
    Position und Lautstärke an und schaltet überzählige Stimmen stumm.
    `hum(List.of())` verstummt alles.
13. **Berührungen mit Aufsetzen und Loslassen:** `TouchInput` meldet zusätzlich
    `onPress(TouchSample, ScreenSize)` beim Aufsetzen und `onRelease()` beim Loslassen
    oder Abbrechen. `ScreenSize.isInTopQuarter(sample)`. `PlayGame.onPress` startet in
    einer Runde mit Laufgeschwindigkeit das Laufen und merkt sich das. `onTouch` wird
    für diese Berührung dann übergangen, `onRelease` beendet das Laufen.
14. **Menü mit wählbarem vorderen Punkt:** `DialMenu(items, front)`. Die Mitte jedes
    Punkts liegt bei `(index − index(front)) × 30°`, `open()` wählt `front`. Der
    bisherige Konstruktor nimmt den ersten Punkt als vorne.
    `MainMenuItem.front()` liefert `STORY`.
15. **Schubsen und Rückstoß gleiten an Wänden:** `Arena.shoved(from, target, push)`
    liefert einen `Stride` wie beim Laufen, mit 0,3 m Wandabstand statt 0,1 m. Die
    Richtung ist vom Spieler weg, Ost-West- und Nord-Süd-Anteil werden einzeln gekappt.
    Es ersetzt `pushedAway` in `Zombie.shoveAwayFrom` und im Rückstoß von
    `Round.strike`. Ist `blocked` gesetzt, plant `Round` `WALL_BUMP` an der
    Landeposition 300 ms später (`KNOCKBACK_FLIGHT`).
    - Warum: Im 1 m breiten Gang steht der Zombie mittig 0,5 m vor beiden Seitenwänden.
      Mit dem bisherigen Anhalten vor der ersten Wand auf der Schubslinie bewegt ihn ein
      leicht schräger Stoß kaum, und er beißt nach dem Bissschutz sofort wieder.
    - Auswirkung: Gilt in allen Modi. `pushedAway` und `EDGE_CLEARANCE` entfallen, wenn
      sie sonst nicht mehr gebraucht werden. Bestehende Rückstoß-Tests am Arenarand
      werden auf das Gleiten angepasst. `edgeSpotFacing` für den Erscheinungsort bleibt.

## Ausgangslage

```
PlayGame ──onTouch(TouchTrace)──▶ GestureRecognizer ──▶ Gesture
    │
    └─advance(now, aim)──▶ Round
                             ├─ player: final Position
                             ├─ rules.arena(): Rechteck, Wände nur am Rand
                             ├─ enemies.hunt(player, now): geradlinig zum Spieler
                             └─ Bullet.wallHit = arena.wallHitFrom(player, aim)
```

- `Arena` (`src/main/java/lurkingfear/game/domain/Arena.java`) ist ein Rechteck.
- `Round` (`Round.java:23`) hält den Spieler fest.
- `Zombie.hunt` (`Zombie.java:57`) läuft geradlinig, `shoveAwayFrom` (`Zombie.java:73`)
  ignoriert Wände.
- `TouchInput` (`infrastructure/touch/TouchInput.java`) meldet nur fertige Berührungen.
- `SoundStage` kennt nur Einzelklänge.
- `DialMenu.centerOf` (`DialMenu.java:68`) legt den ersten Punkt nach vorne.

## Zielbild

```
PlayGame ──onPress / onRelease──▶ Round.startWalking / stopWalking
    │      onTouch (sonst) ──▶ GestureRecognizer
    │
    ├─ stage.placeListener(round.playerPosition())      je Frame
    ├─ stage.hum(round.wallHums())                      je Frame
    └─advance(now, aim)──▶ Round
                             ├─ player bewegt über arena.walk(...)
                             ├─ Schritt-, Anstoß- und Ping-Klänge
                             ├─ Ausgang erreicht ─▶ EXIT_REACHED
                             ├─ enemies.hunt(player, arena, now)
                             │      Zombie: schläft bis arena.canSee,
                             │      dann arena.nextWaypoint
                             └─ Bullet.wallHit = arena.wallHitFrom (Kachel für Kachel)
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Arena.java` - vom Rechteck zum Grundriss
    - `rectangle`, `drawn`, `tutorial`, `arcade`, `storyLevelOne` - Fabriken
    - `wallHitFrom` - Strahl Kachel für Kachel
    - `canSee`, `nextWaypoint`, `walk`, `shoved`, `wallHumsAround` - neu
    - `contains`, `centerOf`, `middle`, `bottomMiddle`, `topMiddle`, `edgeSpotFacing` -
      bleiben, auf den Grundriss umgestellt
    - `pushedAway` - in Phase 1 auf den Grundriss umgestellt, in Phase 3 durch `shoved`
      abgelöst
  - `WallFace.java` - neu, gerade Wandfläche mit nächstem Punkt zu einer Position
  - `WallHum.java` - neu, Quelle und `Loudness`
  - `Loudness.java` - neu, Anteil 0 bis 1
  - `Stride.java` - neu, Ergebnis eines Laufschritts
  - `Level.java` - `STORY`
  - `MainMenuItem.java` - `STORY` an zweiter Stelle, `front()`
  - `DialMenu.java` - vorderer Punkt
  - `RoundRules.java` - `walkingPace`, `exit`, `mostEnemiesInAll`, `story()`
  - `Round.java` - beweglicher Spieler, Laufen, Schritte, Anstoß, Ping, Ausgang,
    Summen, Gegnerlimit, Zielhilfe nur mit Sichtlinie, `story(...)`
  - `RoundEnding.java` - `EXIT_REACHED`
  - `Enemy.java`, `Zombie.java`, `Dog.java` - Arena in `hunt` und `shoveAwayFrom`,
    Zombie schläft und folgt Wegpunkten
  - `Sound.java` - `PLAYER_STEP_1` bis `_3`, `PLAYER_STEPS`, `WALL_BUMP`, `EXIT_PING`,
    `isSynthesized`
  - `SoundCue.java` - `muffled`, `muffledAt`
  - `SoundStage.java` - `hum(List<WallHum>)`
  - `ScreenSize.java` - `isInTopQuarter`
  - `Vibration.java` - `WALL_BUMP` zu `Sound.WALL_BUMP`
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java` - Menüpunkt, Start, Laufen per Berührung, Hörposition, Summen,
    Ansagen, Musik, kein Highscore
  - `FeltSoundStage.java`, `SeenSoundStage.java` - `hum` durchreichen
  - `ShownResult.java`, `SpokenStatistics.java` - Texte für `EXIT_REACHED`
- `src/main/java/lurkingfear/game/infrastructure`
  - `touch/TouchInput.java` - Aufsetzen und Loslassen melden
  - `LurkingFear.java` - neue Rückrufe verdrahten
  - `audio/WebAudioSoundStage.java` - Summstimmen, erzeugter Ping, Tiefpass,
    Entfernungsgrenze
  - `audio/SoundFiles.java` - Schritte und Anstoß, erzeugte Klänge auslassen
  - `audio/SoundMix.java` - Lautstärken, `rolloffOf`, `farthestHeardOf`
- `src/main/webapp/sounds/player/step-01.wav` bis `step-03.wav` - verschoben aus
  `src/main/webapp/sounds/step_01.wav` bis `step_03.wav`
- `src/main/webapp/sounds/player/wall-bump.wav` - neue CC0-Aufnahme
- `src/test/java/lurkingfear/game/application/RecordingSoundStage.java` - `hum`
  aufzeichnen
- `docs/design.md` - neuer Abschnitt „Storymodus“, Hauptmenü aktualisieren, Quelle des
  Anstoßklangs
- `docs/notes.txt` - „Storymodus“ nach DONE

## Umsetzung

### Phase 1: Begehbares Level ohne Gegner

Abhängigkeiten: keine

Im Hauptmenü vorne liegt der Storymodus. Er startet Level 1 ohne Zombie und ohne
Ausgang. Man kann laufen, an Wänden entlanggleiten, hört Schritte, Anstoß und
Wandsummen. Schüsse enden an inneren Wänden.

**Aufgaben**:
- [x] `ArenaTest`: `Arena.drawn` liest Level 1. Genau die 25 Kacheln der Karte sind
  Boden, Start, Zombie und Ausgang liegen auf (1, 0), (8, 9) und (9, 9).
- [x] `ArenaTest`: Für `Arena.rectangle` liefern `wallHitFrom`, `edgeSpotFacing` und
  `pushedAway` die bisherigen Ergebnisse (bestehende Fälle unverändert grün).
- [x] `ArenaTest`: `wallHitFrom` endet an inneren Wänden. Von der Startposition nach Norden
  trifft der Strahl in Level 1 bei y = 3 auf (Spalte 1 hat über Zeile 2 keinen Boden).
- [x] `ArenaTest`: `walk` hält 0,1 m Abstand, gleitet bei schrägem Lauf an der Wand
  entlang und meldet `blocked` nur, wenn gekappt wurde. Kein Durchrutschen an Ecken.
- [x] `ArenaTest`: `wallHumsAround` liefert im Gang links und rechts je eine Fläche mit
  ≈ 80 % (0,5 m Abstand), keine Fläche jenseits von 2 m und keine Fläche, die hinter
  einer Wand liegt.
- [x] `Arena`, `WallFace`, `WallHum`, `Loudness`, `Stride` umsetzen.
- [x] `DialMenuTest`: Ein Menü mit vorderem Punkt legt diesen auf 0°, den davor auf
  −30°, wählt ihn beim Öffnen und meldet beim Drehen nach links den Punkt davor.
- [x] `DialMenu(items, front)` umsetzen, `MainMenuItem` um `STORY` und `front()`
  erweitern, `Level.STORY` ergänzen.
- [x] `RoundRulesTest`: `RoundRules.story()` hat Level-1-Arena, Start in der Mitte von
  (1, 0), Laufgeschwindigkeit 1 m/s. In dieser Phase noch keine Gegner (Gegnerlimit 0)
  und kein Ausgang.
- [x] `RoundRules` um `walkingPace` und `mostEnemiesInAll` erweitern, `story()`
  anlegen. Tutorial und Arcade ohne beides.
- [x] `RoundTest`: Nach `startWalking` bewegt `advance` den Spieler mit 1 m/s in
  Zielrichtung. `stopWalking` hält ihn an. Ohne Laufgeschwindigkeit bewegt sich nichts.
- [x] `RoundTest`: Beim Loslaufen sofort ein Schritt, danach alle 500 ms einer aus
  `Sound.PLAYER_STEPS`, im Stehen keiner.
- [x] `RoundTest`: `WALL_BUMP` genau einmal beim ersten gekappten Frame, erneut erst
  nach einem ungekappten Frame oder neuem Loslaufen.
- [x] `RoundTest`: `wallHums()` liefert die Summen um die aktuelle Spielerposition, in
  Runden ohne Laufgeschwindigkeit und nach Rundenende eine leere Liste.
- [x] `RoundTest`: Eine Kugel aus dem Raum nach Norden endet an der inneren Wand.
- [x] `RoundTest`: Ohne Gegnerlimit läuft das Erscheinen wie bisher, mit Limit 0
  erscheint kein Gegner.
- [x] `Round` umsetzen: beweglicher Spieler, `startWalking`, `stopWalking`, Schritte,
  Anstoß, `wallHums`, Gegnerlimit, `Round.story(now, randomness)`.
- [x] `Sound` um `PLAYER_STEP_1` bis `_3`, `PLAYER_STEPS` und `WALL_BUMP` erweitern,
  `Vibration.WALL_BUMP` (30 ms) ergänzen.
- [x] `SoundStage.hum` ergänzen, in `FeltSoundStage`, `SeenSoundStage` und
  `RecordingSoundStage` durchreichen bzw. aufzeichnen.
- [x] `ScreenSize.isInTopQuarter` mit Test.
- [x] `PlayGameTest`: Das Hauptmenü öffnet mit „Storymodus“, Tippen startet Level 1 mit
  Startansage und Arcade-Musik.
- [x] `PlayGameTest`: Aufsetzen im obersten Viertel lässt den Spieler laufen, die
  Hörposition folgt, Loslassen hält an, und diese Berührung löst keine Geste aus.
  Aufsetzen weiter unten verhält sich wie bisher. In Tutorial und Arcade startet
  Aufsetzen oben kein Laufen.
- [x] `PlayGameTest`: Während des Laufens werden weitere Berührungen ignoriert. Pause
  und Verstecken der Seite beenden das Laufen und lassen das Summen verstummen.
- [x] `PlayGameTest`: Ein Wisch nach oben im Storymodus nennt zuerst den Laufhinweis,
  dann Gesten und Status.
- [x] `PlayGame` umsetzen: `onPress`, `onRelease`, Menütexte, `startRound` für
  `STORY`, je Frame `placeListener` und `hum`, `musicOf(STORY)` = `Music.ARCADE`.
- [x] `TouchInput` meldet Aufsetzen und Loslassen, `LurkingFear` verdrahtet die
  Rückrufe.
- [x] Schrittdateien nach `src/main/webapp/sounds/player/step-01.wav` bis
  `step-03.wav` verschieben (`git mv`), `SoundFiles` eintragen.
- [x] CC0-Aufnahme für den Anstoß suchen (dumpfer Schlag gegen Beton oder Holz, kurz,
  ohne Nachhall), als `src/main/webapp/sounds/player/wall-bump.wav` ablegen, Quelle in
  `docs/design.md` festhalten.
- [x] `WebAudioSoundStage.hum` umsetzen: Stimmenvorrat mit Oszillator 70 Hz plus
  tiefpassgefiltertem Rauschen, HRTF-Panner, sanfte Lautstärkeänderung, überzählige
  Stimmen stumm.
- [x] `docs/design.md`: Hauptmenü aktualisieren, Abschnitt „Storymodus“ mit Karte,
  Laufen, Anstoß und Wandsummen anlegen.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `ArenaTest`, `DialMenuTest`, `RoundRulesTest`, `RoundTest`,
  `PlayGameTest` und für `ScreenSize` laufen grün.
- [x] Bestehende Tests für Tutorial, Arcade, Hund, Zielhilfe und Menüs bleiben grün.
- [x] `gradlew build` läuft durch (Tests, Lint, Architekturtest, TeaVM).

**Manuelle Verifikation**:
- [ ] Hauptmenü: Storymodus liegt vorne, Tutorial links davon, Arcade rechts davon.
- [ ] Im Level hört man direkt neben einer Wand deutlich das Summen aus ihrer Richtung,
  eine Kachel entfernt leise, zwei Kacheln entfernt nichts.
- [ ] Laufen durch den Gang bis nach oben gelingt durch Gleiten auch bei leicht
  schrägem Blick. Der Anstoßklang kommt einmal je Wandkontakt.
- [ ] Schritte klingen natürlich im Wechsel, ein Wisch beginnt nicht versehentlich das
  Laufen.

### Phase 2: Ausgang

Abhängigkeiten: Phase 1

Der Ausgang pingt, klingt hinter Wänden dumpf und beendet beim Betreten das Level mit
eigener Ergebnisanzeige und Ansage.

**Aufgaben**:
- [x] `RoundRulesTest`: `RoundRules.story()` hat den Ausgang auf (9, 9).
- [x] `RoundTest`: Beim Start und dann alle 3 s erklingt `EXIT_PING` aus der Mitte des
  Ausgangs, gedämpft genau dann, wenn eine Wand zwischen Spieler und Ausgang liegt.
- [x] `RoundTest`: Betritt der Spieler die Ausgangskachel, endet die Runde mit
  `EXIT_REACHED`, die Statistik ist sofort fällig, Laufen und Summen enden.
- [x] `RoundRules.exit`, `RoundEnding.EXIT_REACHED`, Ping-Planung und Ausgangsprüfung in
  `Round` umsetzen.
- [x] `SoundCue.muffled` und `SoundCue.muffledAt` ergänzen, `Mood` behält die Dämpfung
  beim Tausch bei (Test in `MoodTest`).
- [x] `Sound.EXIT_PING` mit `isSynthesized()` ergänzen. `SoundFiles` und das Laden in
  `WebAudioSoundStage` lassen erzeugte Klänge aus.
- [x] `WebAudioSoundStage`: Ping als Sinus (etwa 1,3 kHz, 40 ms Anschwellen, 600 ms
  Ausklingen) erzeugen, gedämpft über Tiefpass (etwa 600 Hz). `SoundMix.rolloffOf` und
  `farthestHeardOf` anwenden.
- [x] `SpokenStatisticsTest` und `ShownRecordTest`: „Level 1 geschafft. …“ und „Level
  geschafft“ für `EXIT_REACHED`.
- [x] `ShownResult` und `SpokenStatistics` umsetzen.
- [x] `PlayGameTest`: Im Storymodus verstummt die Musik beim Erreichen des Ausgangs,
  danach kommen Ergebnisanzeige und Ansage, Tippen öffnet das Hauptmenü, und es wird
  kein Highscore gespeichert.
- [x] `PlayGame` umsetzen (`playMusicFor(EXIT_REACHED)`, `isNewHighscore` nur für
  Arcade bleibt).
- [x] `docs/design.md`: Abschnitt „Storymodus“ um Ausgang, Ping und Levelende ergänzen.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `RoundRulesTest`, `RoundTest`, `MoodTest`, `SpokenStatisticsTest`,
  `ShownRecordTest` und `PlayGameTest` laufen grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Am Start ist der Ping klar hörbar, dumpf und aus der Richtung des Ausgangs.
- [ ] Oben im Gang mit freier Sicht klingt er hell.
- [ ] Betreten von E beendet das Level mit „Level geschafft“ und der Ansage, Tippen
  führt ins Hauptmenü.

### Phase 3: Zombie mit Sichtlinie und Wegfindung

Abhängigkeiten: Phase 1, Phase 2

Ein Zombie wacht auf, sobald er den Spieler sieht, und läuft um Wände herum. Schubsen,
Rückstoß, Treffer und Zielhilfe beachten Wände.

**Aufgaben**:
- [x] `ArenaTest`: `canSee` ist im Rechteck immer wahr, in Level 1 vom Start zum Zombie
  falsch und von (0, 9) zum Zombie wahr.
- [x] `ArenaTest`: `nextWaypoint` liefert bei freier Sicht das Ziel selbst, sonst den
  entferntesten sichtbaren Punkt des kürzesten Kachelwegs. Von Z zum Startraum ist das
  zuerst die Ecke (0, 9).
- [x] `canSee` und `nextWaypoint` umsetzen.
- [x] `ZombieTest`: Ein schlafender Zombie bewegt sich nicht und schlurft nicht, stöhnt
  aber. Mit freier Sicht wacht er auf und bleibt wach, auch wenn die Sicht wieder
  abreißt.
- [x] `ZombieTest`: Ein wacher Zombie läuft über die Wegpunkte und beißt, sobald er auf
  0,5 m am Spieler ist.
- [x] `ArenaTest`: `shoved` schiebt im Gang auch bei schrägem Stoß die vollen 3 m den
  Gang entlang, hält 0,3 m Wandabstand, endet an einer Stirnwand, schiebt nie um eine
  Ecke und meldet `blocked`, sobald gekappt wurde. Im Rechteck ohne Wandkontakt gleiches
  Ergebnis wie bisher.
- [x] `Arena.shoved` umsetzen, `pushedAway` ablösen.
- [x] `ZombieTest`: Schubsen im Gang gleitet an der Wand entlang.
- [x] `RoundTest`: Wird ein Gegner durch Schubsen oder Rückstoß an eine Wand gedrückt,
  erklingt 300 ms später `WALL_BUMP` an seiner Landeposition, ohne Wandkontakt nicht.
  Bestehende Rückstoß-Tests am Arenarand auf das Gleiten anpassen.
- [x] `Enemy.hunt` und `Enemy.shoveAwayFrom` um die Arena erweitern, `Zombie` und `Dog`
  anpassen. Die bestehenden Tests der beiden laufen mit Rechteck-Arena unverändert.
- [x] `RoundRulesTest`: `RoundRules.story()` setzt einen einzigen Arcade-Zombie in die
  Mitte von (8, 9), Gegnerlimit 1.
- [x] `RoundTest`: Im Storymodus erscheint genau ein Zombie, nach seinem Tod keiner
  mehr. Die Zielhilfe meldet ihn nicht, solange eine Wand dazwischen liegt. Eine Kugel
  auf ihn durch die Wand trifft nicht.
- [x] `RoundTest`: Das Stöhnen des schlafenden Zombies ist gedämpft, solange eine Wand
  zwischen Spieler und Zombie liegt, und hell bei freier Sicht.
- [x] `Round` umsetzen: Klänge aus `Enemy.soundsDue` ohne Sichtlinie als gedämpft
  markieren.
- [x] `Round` umsetzen: Arena an Gegner weiterreichen, Zielhilfe nur mit sichtbaren
  Gegnern.
- [x] `docs/design.md`: Abschnitt „Storymodus“ um den Zombie ergänzen.
- [x] `docs/notes.txt`: „Storymodus“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `ArenaTest`, `ZombieTest`, `RoundRulesTest` und `RoundTest` laufen
  grün.
- [x] Bestehende Tests für Tutorial, Arcade und Hund bleiben grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Der Zombie stöhnt aus Richtung Ausgang, schlurft aber erst, wenn man oben um die
  Ecke kommt.
- [ ] Weicht man in den Gang zurück, folgt er um die Ecke.
- [ ] Das ganze Level ist bis zum Ausgang spielbar, auch im niedlichen Modus.

## Notizen zur Umsetzung

- Alle drei Phasen wurden auf Wunsch des Nutzers am Stück umgesetzt, die manuelle
  Prüfung folgt gesammelt am Ende.
- `Arena.drawn` liest eine Kachel je Zeichen ohne trennende Leerzeichen (Leerzeichen =
  Wand). Die Marken P, Z und E sind das Enum `TileMark`, abgefragt über
  `Arena.tileMarked`.
- Die Rundentests des Storymodus liegen in `StoryRoundTest`, damit `RoundTest` nicht
  weiter wächst. Die Anstoß-Tests im Arcade-Modus stehen in `RoundTest`.
- Ein schlafender Zombie bewegt sich im Frame des Aufwachens noch nicht, sonst holte er
  die verschlafene Zeit auf einen Schlag nach. Die Zombie-Tests wecken ihre Zombies mit
  `wokenUp`, weil sie `soundsDue` ohne vorheriges `hunt` aufrufen.
- `Arena.shoved` und `Arena.walk` ignorieren beim Kappen quer zur Bewegung Wandkacheln,
  in die der Körper schon hineinragt, damit ein Gegner, der beim Laufen eine Ecke
  geschnitten hat, nicht festklebt.
- Der Anstoß nach einem Rückstoß erklingt nur, wenn der Gegner tatsächlich dorthin
  gestoßen wurde. Der Tutorial-Zombie (Tempo 0) bleibt stehen und prallt deshalb nicht.
- Die Entfernungsgrenze des Pings setzt die Bühne über die Panner-Position um, weil
  `maxDistance` im Modell `inverse` nicht wirkt.
- `wall-bump.wav` ist selbst synthetisiert statt einer CC0-Aufnahme (siehe
  `docs/design.md`, Abschnitt „Storymodus“).
- Die Schrittdateien waren noch nicht versioniert, sie wurden deshalb verschoben statt
  per `git mv`.

## Verweise

- `docs/notes.txt`, TODO „Storymodus“
- `docs/design.md`, Abschnitte „Hauptmenü“, „Zombiehund“, Klangquellen
- `docs/agents/plans/2026-12-23-wand-einschlaege.md` (Wandeinschlag)
- `docs/agents/plans/2026-12-23-hauptmenue.md` (Drehmenü)
