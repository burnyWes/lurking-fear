---
date: 2026-12-27T16:52:43+00:00
git_commit: 00d068b27c09dbdf5df7fca8d3a47d29d1c1df1c
branch: main
story: LF-029
topic: "Raumklänge in Level 1: Regen an Fenstern, flackernde Neonröhren, Tropfen und leiseres Wandsummen"
tags: [plan, story, arena, sound, ambience, fixture, wall-hum, web-audio]
status: done
---

# PLAN: LF-029 — Raumklänge in Level 1

Level 1 des Storymodus bekommt Raumelemente, die man hört: Regen an Fenstern, brummende
und flackernde Neonröhren an der Decke und eine Tropfstelle in der Ecke. Sie sollen
akustisch zeigen, wie der Raum gebaut ist. Außerdem wird das Wandsummen etwas leiser.
Grundlage sind die TODO-Punkte „Wandrauschen noch etwas leiser“, „Tropfendes Wasser …“ und
„umgebung level 1“ in `docs/notes.txt`, präzisiert im Gespräch vom 27.12.2026.

## Akzeptanzkriterien

**Wandsummen**
- Die Gesamtlautstärke sinkt gleichmäßig von 0,1 auf 0,07 (`SoundMix.WALL_HUM`). Klang,
  Reichweite und Verhalten bleiben gleich.

**Raumelemente in Level 1** (Spalte 0 links, Zeile 9 oben)

```
           F   F   F   F   F
Zeile 9   T N 0 N 0 N 0 N Z E(N)
Zeile 8 F 0
Zeile 7   N
Zeile 6 F 0
Zeile 5   N
Zeile 4 F 0
Zeile 3   N
Zeile 2 F 0 0 0
Zeile 1   N 0 N
Zeile 0 F 0 P 0
```

- Fenster (F) sind keine Kacheln, sondern liegen in der Wand:
  - Nordwand über (0, 9), (2, 9), (4, 9), (6, 9), (8, 9)
  - Westwand neben (0, 8), (0, 6), (0, 4), (0, 2), (0, 0)
- Neonröhren (N) hängen über der Kachelmitte von (1, 9), (3, 9), (5, 9), (7, 9), (9, 9),
  (0, 7), (0, 5), (0, 3), (0, 1) und (2, 1).
- Die Tropfstelle (T) liegt in der Mitte von (0, 9).
- Gegner, Ausgang, Startposition und Wände bleiben unverändert.

**Klang der Elemente**
- Fenster: Regen in Endlosschleife, Ausschnitt von etwa 30 s aus BigSoundBank #1295 mit
  weich überblendeter Naht. Er klingt aus der Mitte der Wandkante auf Ohrhöhe.
- Neonröhre:
  - Sehr dezentes Brummen (BigSoundBank #2118) in Endlosschleife, 1,2 m über Ohrhöhe.
  - Jede Röhre flackert für sich in unregelmäßigen Abständen von 4 bis 12 s. Gespielt
    wird zufällig einer von zwei Flackerklängen (BigSoundBank #2143, #2146), aus derselben
    Höhe.
- Tropfstelle: alle 1,5 bis 4 s (unregelmäßig) einer der vier Tropfen aus „Ambient Water
  Drips“ in zufälliger Reihenfolge, auf Ohrhöhe.

**Lautstärke und Dämpfung**
- Jeder Raumklang ist an seiner Quelle voll laut, wird mit dem Abstand am Boden linear
  leiser und ist ab 8 m still. Bei 4 m Abstand klingt er also halb so laut.
- Liegt eine Wand zwischen Spieler und Quelle, klingt sie dumpf (Tiefpass wie bei Gegnern
  und Ausgangs-Ping). Laufende Schleifen gleiten in etwa 0,2 s zwischen hell und dumpf.
- Flacker- und Tropfklänge behalten Lautstärke und Klangfarbe, die sie beim Erklingen
  hatten.

**Wann sie klingen**
- Beim Start von Level 1 laufen die Schleifen sofort. Der erste Flacker- bzw. Tropfklang
  jedes Elements kommt nach seiner ersten Zufallspause.
- In Pause, bei verdeckter Seite und nach Rundenende verstummen alle Raumklänge. Beim
  Fortsetzen kommen die Schleifen zurück.
- Tutorial und Arcade haben keine Raumelemente.
- Im niedlichen Modus klingt alles gleich.

**Quellen**
- Die Tropfen stehen unter CC-BY 3.0. Die Nennung steht in `docs/design.md` und in
  `src/main/webapp/sounds/CREDITS.txt`, die mit dem Spiel ausgeliefert wird.

## Wesentliche Entscheidungen und Abwägungen

1. **Raumelemente sind Teil der Arena.** Neuer Wert `Fixture(FixtureKind kind, Position
   spot)` mit `FixtureKind.WINDOW`, `NEON_TUBE` und `DRIP`. Die Fabriken sind
   `Fixture.window(Tile, WallFace.Side)` (Mitte der Kante auf dieser Seite der Kachel),
   `Fixture.neonTube(Tile)` und `Fixture.drip(Tile)` (jeweils Kachelmitte).
   `FixtureKind.hangsFromCeiling()` ist nur für `NEON_TUBE` wahr. `Arena` erhält
   `fixtures()`. Level 1 bekommt die Liste im Code neben `STORY_LEVEL_ONE`, alle anderen
   Arenen eine leere Liste.
   - Warum: Fenster liegen zwischen Kacheln und passen nicht in eine zweite Textkarte.
   - Auswirkung: `Arena.drawn(rows)` bleibt, `Arena.storyLevelOne()` hängt die Elemente
     an, zum Beispiel über `withFixtures(List<Fixture>)`. Ein Fenster muss an einer
     Wandkante liegen, die Kachel daneben muss Boden sein. Sonst wirft der Aufbau eine
     Ausnahme.
2. **Die Domäne rechnet die Lautstärke.** Eine Regel für alle Raumklänge: `Loudness` linear
   von voll bei 0 m bis still ab 8 m, gemessen am Boden. Sie liegt bei `Fixture`
   (`loudnessFor(Position listener)`) bzw. in einem kleinen Wert `Earshot`.
   - Warum: Die 8 m stehen an genau einer Stelle und sind ohne Browser testbar. Quellen
     außerhalb erreichen die Bühne gar nicht, das spart auf dem Handy Rechenzeit.
   - Auswirkung: `SoundCue` erhält `Loudness loudness` (Standard `Loudness.FULL`) und
     `quieter(Loudness)`. Hat ein Klang eine eigene Lautstärke unter voll, setzt die Bühne
     den Panner ohne Entfernungsabfall (`rolloffFactor` 0) und multipliziert die
     Lautstärke. Alle bestehenden Klänge bleiben voll und unverändert.
3. **Schleifen über einen eigenen Port.** `SoundStage.ambience(List<AmbientSound>
   sounds)` wird wie `hum` in jedem Frame aufgerufen. `AmbientSound(Fixture fixture,
   Loudness loudness, boolean muffled)`. `Round.ambience()` liefert die hörbaren Schleifen
   (Fenster und Röhren) um den Spieler, in Runden ohne Laufen und nach Rundenende eine
   leere Liste.
   - Auswirkung: `WebAudioSoundStage` hält je `FixtureKind` mit Schleife einen Vorrat an
     Stimmen (Puffer in Schleife, Tiefpass, Lautstärke, HRTF-Panner ohne
     Entfernungsabfall). Je Frame setzt es Position, Lautstärke und Tiefpassfrequenz und
     schaltet überzählige Stimmen stumm. Röhren liegen 1,2 m über der Hörposition.
     `ambience(List.of())` verstummt alles.
4. **Flackern und Tropfen plant `Round`.** Je Röhre und für die Tropfstelle hält `Round`
   den nächsten Zeitpunkt, gezogen mit `Randomness.durationBetween` (Röhre 4–12 s,
   Tropfen 1,5–4 s), und den Klang mit `Randomness.oneOf`. Fällige Klänge liegen innerhalb
   von 8 m und kommen als `SoundCue.at(sound, spot).quieter(loudness)`, gedämpft über
   `muffledUnlessInSight`. Liegt die Quelle weiter weg, wird nur der nächste Zeitpunkt
   gezogen.
   - Warum: Das ist derselbe Weg wie beim Ausgangs-Ping, die Zufallsquelle ist in Tests
     steuerbar.
   - Auswirkung: Neue Klänge `NEON_FLICKER_1`, `NEON_FLICKER_2` (`Sound.NEON_FLICKERS`) und
     `DRIP_1` bis `DRIP_4` (`Sound.DRIPS`). Die Schleifen sind ebenfalls `Sound`-Einträge
     (`RAIN_ON_WINDOW`, `NEON_HUM`), damit `SoundFiles` und das Laden unverändert
     funktionieren. `FixtureKind.loop()` liefert sie. Für die Röhrenhöhe trägt
     `SoundCue` keine Höhe, die Bühne erkennt Flackern an `Sound.comesFromCeiling()`.
5. **Mischung in `SoundMix`.** Grundlautstärken je Klang: Regen 0,6, Röhrenbrummen 0,15
   („sehr dezent“), Flackern 0,5, Tropfen 0,8. Die Werte sind Startwerte für die manuelle
   Prüfung.
6. **Kein Sonderweg im niedlichen Modus.** `Mood.voiceOf` gibt die neuen Klänge
   unverändert zurück, das ist der bestehende Standardfall.
7. **Dateien.** Gespeichert als WAV, 16 bit, mono, wie die übrigen Klänge:
   - `sounds/ambience/rain-window.wav`: aus #1295 einen Ausschnitt von etwa 30 s mit
     `ffmpeg` schneiden, das Ende über etwa 1 s auf den Anfang überblenden.
   - `sounds/ambience/neon-hum.wav`: #2118, falls nötig mit kurzer Überblendung an der Naht.
   - `sounds/ambience/neon-flicker-01.wav` (#2143) und `neon-flicker-02.wav` (#2146).
   - `sounds/ambience/drip-01.wav` bis `drip-04.wav` (Ambient Water Drips 1–4).

## Ausgangslage

```
PlayGame.advanceRound (je Frame)
  ├─ round.advance(now, aim) → SoundCues   (Einzelklänge, ggf. behindWall)
  ├─ stage.placeListener(round.playerPosition())
  ├─ round.emitterPositions() → stage.follow
  └─ stage.hum(round.wallHums())           (Dauerton, Stimmenvorrat)
```

- `SoundMix.WALL_HUM = 0.1f` (`SoundMix.java:17`) bestimmt die Gesamtlautstärke des
  Summens.
- `Arena` kennt Boden, Marken und Wandflächen, aber keine Raumelemente.
  `STORY_LEVEL_ONE` steht in `Arena.java:28`.
- `Round.exitPingDue` (`Round.java:244`) und `muffledUnlessInSight` (`Round.java:253`)
  zeigen das Muster für geplante, gedämpfte Ortsklänge.
- `WebAudioSoundStage.hum` und `newHumVoice` (`WebAudioSoundStage.java:150`) zeigen das
  Muster für Dauerstimmen. `place` setzt jede Quelle auf y = 0.
- `SoundCue` hat keine eigene Lautstärke. Die Entfernung wirkt nur über den Panner
  (`inverse`, `SoundMix.rolloffOf`).
- `PlayGame.java:287` lässt das Summen bei Pause und Verstecken mit `stage.hum(List.of())`
  verstummen.

## Zielbild

```
PlayGame.advanceRound (je Frame)
  ├─ round.advance(now, aim) → SoundCues
  │     └─ fällige Flacker- und Tropfklänge: at(spot).quieter(loudness), ggf. behindWall
  ├─ stage.placeListener(...)
  ├─ stage.hum(round.wallHums())
  └─ stage.ambience(round.ambience())       ← neu: Regen und Brummen
                         │
Arena.fixtures() ─▶ Fixture(kind, spot) ─▶ loudnessFor(listener)  (linear, still ab 8 m)
                                           arena.canSee(...)      → muffled
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Fixture.java` - neu, Raumelement mit Art und Ort, `window`, `neonTube`, `drip`,
    `loudnessFor`
  - `FixtureKind.java` - neu, `WINDOW`, `NEON_TUBE`, `DRIP`, `hangsFromCeiling`, `loop`
  - `AmbientSound.java` - neu, Schleife mit Lautstärke und Dämpfung
  - `Arena.java` - `fixtures()`, Liste für Level 1, Prüfung der Fensterlage
  - `Round.java` - `ambience()`, Planung von Flackern und Tropfen
  - `SoundCue.java` - `loudness`, `quieter`
  - `Sound.java` - `RAIN_ON_WINDOW`, `NEON_HUM`, `NEON_FLICKER_1`/`_2`, `DRIP_1`–`_4`,
    `NEON_FLICKERS`, `DRIPS`, `comesFromCeiling`
  - `SoundStage.java` - `ambience(List<AmbientSound>)`
  - `Mood.java` - unverändert, der Standardfall behält die neuen Klänge
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java` - je Frame `stage.ambience(round.ambience())`, bei Pause, Verstecken
    und Rundenende `stage.ambience(List.of())`
  - `FeltSoundStage.java`, `SeenSoundStage.java` - `ambience` durchreichen
- `SoundCue.withSound` behält beim Tausch der Stimmung die Lautstärke
- `src/main/java/lurkingfear/game/infrastructure/audio`
  - `WebAudioSoundStage.java` - Schleifenstimmen, gleitender Tiefpass, Deckenhöhe,
    Lautstärke aus `SoundCue.loudness`
  - `SoundMix.java` - `WALL_HUM` 0,07, Grundlautstärken der neuen Klänge
  - `SoundFiles.java` - Pfade der neuen Dateien
- `src/main/webapp/sounds/ambience/` - acht neue WAV-Dateien
- `src/main/webapp/sounds/CREDITS.txt` - neu, Nennung der CC-BY-Tropfen
- `src/test/java/lurkingfear/game/application/RecordingSoundStage.java` - `ambience`
  aufzeichnen
- `docs/design.md` - im Abschnitt „Storymodus“ neuer Unterabschnitt „Raumklänge“, im
  Unterabschnitt „Wandsummen“ die neue Lautstärke
- `docs/notes.txt` - erledigte Punkte nach DONE, neuer TODO-Punkt

## Logging und Beobachtbarkeit

Keine Änderungen. Fehlende Dateien meldet wie bisher `wakeAndLoad` mit „Geräusch fehlt: …“.

## Umsetzung

### Phase 1: Leiseres Summen, Regen an den Fenstern und brummende Röhren

Abhängigkeiten: keine

Das Wandsummen wird leiser. In Level 1 hört man den Regen an den Fenstern und das dezente
Brummen der Röhren, räumlich, gedämpft hinter Wänden und ab 8 m still.

**Aufgaben**:
- [x] `SoundMix.WALL_HUM` von 0,1 auf 0,07 senken.
- [x] `FixtureTest`: `Fixture.window(new Tile(0, 9), Side.NORTH)` liegt bei (0,5 | 10,0),
  `Fixture.window(new Tile(0, 8), Side.WEST)` bei (0,0 | 8,5). Röhre und Tropfstelle
  liegen in der Kachelmitte. Nur die Röhre hängt an der Decke.
- [x] `FixtureTest`: `loudnessFor` ist an der Quelle voll, bei 4 m halb und ab 8 m still.
  Gemessen wird am Boden, die Deckenhöhe zählt nicht mit.
- [x] `Fixture`, `FixtureKind` und `AmbientSound` umsetzen.
- [x] `ArenaTest`: `Arena.storyLevelOne().fixtures()` enthält genau die 10 Fenster, 10
  Röhren und die Tropfstelle an den Orten der Akzeptanzkriterien. `tutorial()` und
  `arcade()` haben keine.
- [x] `ArenaTest`: Ein Fenster an einer Kante ohne Wand dahinter oder neben einer
  Wandkachel wird abgelehnt.
- [x] `Arena.fixtures()` und die Liste für Level 1 umsetzen.
- [x] `StoryRoundTest`: `ambience()` liefert am Start nur Fenster und Röhren innerhalb von
  8 m mit passender Lautstärke, Tropfstelle nie. Eine Quelle hinter einer Wand ist
  `muffled`, eine sichtbare nicht.
- [x] `StoryRoundTest`: Nach Laufen in den Gang ändern sich Auswahl und Lautstärken
  passend zur neuen Position.
- [x] `RoundTest`: In Tutorial und Arcade sowie nach Rundenende liefert `ambience()` eine
  leere Liste.
- [x] `Round.ambience()` umsetzen.
- [x] `Sound` um `RAIN_ON_WINDOW` und `NEON_HUM` erweitern, `FixtureKind.loop()`.
  In `SoundFiles` `ambience/rain-window.wav` und `ambience/neon-hum.wav` eintragen.
- [x] `SoundStage.ambience` ergänzen, in `FeltSoundStage`, `SeenSoundStage` und
  `RecordingSoundStage` durchreichen bzw. aufzeichnen.
- [x] `PlayGameTest`: Im Storymodus erhält die Bühne je Frame die Raumklänge. Pause,
  Verstecken der Seite und Levelende lassen sie verstummen, Fortsetzen bringt sie zurück.
  Im Arcade-Modus kommt nur die leere Liste an.
- [x] `PlayGame` umsetzen: `stage.ambience(round.ambience())` neben `stage.hum`, Verstummen
  an denselben Stellen wie das Summen.
- [x] Dateien erzeugen: `rain-window.wav` (#1295, Ausschnitt ~30 s, Naht überblendet, mono,
  16 bit) und `neon-hum.wav` (#2118, mono, 16 bit) nach `src/main/webapp/sounds/ambience/`.
  Mit `ffprobe` Länge und Kanäle prüfen.
- [x] `WebAudioSoundStage.ambience` umsetzen: Stimmenvorrat je Art mit
  `AudioBufferSourceNode` in Schleife, Tiefpass (hell 20 kHz, dumpf 600 Hz, über
  `setTargetAtTime` mit etwa 0,07 s Zeitkonstante, also rund 0,2 s bis zum Ziel),
  Lautstärke, HRTF-Panner mit `rolloffFactor` 0. Röhren liegen 1,2 m über der
  Hörposition. Überzählige Stimmen gleiten auf 0. Fehlt ein Puffer noch, wird die Stimme
  übersprungen.
- [x] `SoundMix`: Grundlautstärke Regen 0,6, Röhrenbrummen 0,15.
- [x] `docs/design.md`: im Abschnitt „Storymodus“ Unterabschnitt „Raumklänge“ mit Karte,
  Reichweite, Dämpfung und Quellen von Regen und Brummen. Im Unterabschnitt
  „Wandsummen“ die Lautstärke 0,07 nachtragen.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `FixtureTest`, `ArenaTest`, `StoryRoundTest`, `RoundTest` und
  `PlayGameTest` laufen grün.
- [x] Bestehende Tests für Tutorial, Arcade, Storymodus und Stimmung bleiben grün.
- [x] `ffprobe` meldet für beide neuen Dateien mono, Länge etwa 30 s bzw. 9,9 s.
- [x] `gradlew build` läuft durch (Tests, Lint, Architekturtest, TeaVM).

**Manuelle Verifikation**:
- [x] Das Wandsummen ist hörbar leiser als bisher, aber direkt an der Wand noch klar zu
  orten.
- [x] Am Start hört man links den Regen an den Fenstern der Westwand und über sich die
  beiden Röhren des Raums. Das Brummen ist dezent.
- [x] Unter einer Röhre klingt das Brummen von oben, nicht aus einer Seite.
- [x] Im Gang wechseln Regen links und Röhre über einem beim Laufen erkennbar ab.
- [x] Ein Fenster oder eine Röhre um die Ecke klingt dumpf und wird beim Herumgehen ohne
  Knacken hell.
- [x] Die Schleifen haben keine hörbare Naht.

### Phase 2: Flackern und Tropfen

Abhängigkeiten: Phase 1

Die Röhren flackern unregelmäßig, in der Ecke oben links tropft es. Beides klingt aus
seiner Quelle, mit derselben Reichweite und Dämpfung wie die Schleifen.

**Aufgaben**:
- [x] `SoundCueTest`: Ein neuer Klang ist voll laut. `quieter(loudness)` setzt die
  Lautstärke, `behindWall`, `followedBy` und `withSound` behalten sie.
- [x] `SoundCue.loudness` und `quieter` umsetzen.
- [x] `MoodTest`: Der Tausch der Stimme behält die Lautstärke. Flacker- und Tropfklänge
  bleiben im niedlichen Modus gleich.
- [x] `StoryRoundTest`: Jede Röhre flackert nach ihrer Zufallspause von 4 bis 12 s, danach
  erneut nach einer neuen Pause. Der Klang ist einer aus `Sound.NEON_FLICKERS`, aus der
  Mitte der Röhre, mit der Lautstärke nach Abstand.
- [x] `StoryRoundTest`: Die Tropfstelle tropft nach 1,5 bis 4 s mit einem Klang aus
  `Sound.DRIPS`, aus der Mitte von (0, 9).
- [x] `StoryRoundTest`: Liegt die Quelle 8 m oder weiter weg, erklingt nichts, der nächste
  Zeitpunkt wird trotzdem gezogen. Hinter einer Wand ist der Klang gedämpft.
- [x] `StoryRoundTest`: Nach Rundenende kommen keine Flacker- oder Tropfklänge mehr.
- [x] `Round` umsetzen: nächster Zeitpunkt je Element mit Einzelklang, Auswahl per
  `Randomness`, Lautstärke über `Fixture.loudnessFor`, Dämpfung über
  `muffledUnlessInSight`.
- [x] `Sound` um `NEON_FLICKER_1`, `NEON_FLICKER_2`, `DRIP_1`–`DRIP_4`, `NEON_FLICKERS`,
  `DRIPS` und `comesFromCeiling()` (wahr für Brummen und Flackern) erweitern.
  In `SoundFiles` `ambience/neon-flicker-01.wav`, `-02.wav` und `ambience/drip-01.wav`
  bis `-04.wav` eintragen.
- [x] Dateien erzeugen: #2143 und #2146 als `neon-flicker-01.wav` und `-02.wav`, Ambient
  Water Drips 1–4 als `drip-01.wav` bis `-04.wav`, jeweils mono, 16 bit.
- [x] `src/main/webapp/sounds/CREDITS.txt` anlegen: „Ambient Water Drips“ von der Blender
  Foundation (Yo Frankie!), https://opengameart.org/content/ambient-water-drips, CC-BY
  3.0, verwendet als `ambience/drip-01.wav` bis `-04.wav`, umgewandelt nach WAV mono.
- [x] `WebAudioSoundStage.play` umsetzen: Ist `cue.loudness()` unter voll, bekommt der
  Panner `rolloffFactor` 0, und die Lautstärke wird mit dem Anteil multipliziert. Klänge
  mit `comesFromCeiling` liegen 1,2 m über der Hörposition.
- [x] `SoundMix`: Grundlautstärke Flackern 0,5, Tropfen 0,8.
- [x] `docs/design.md`: „Raumklänge“ um Flackern, Tropfen, Takte und Quellen ergänzen,
  dabei die CC-BY-Nennung.
- [x] `docs/notes.txt`: „Wandrauschen noch etwas leiser“, „Tropfendes Wasser zusätzlich
  als Orientierungssound …“ und „umgebung level 1“ auf `x` setzen und nach DONE
  verschieben. Unter TODO anhängen: „- Raumklänge im niedlichen Modus eventuell
  anpassen.“

**Automatisierte Verifikation**:
- [x] Neue Fälle in `SoundCueTest`, `MoodTest` und `StoryRoundTest` laufen grün.
- [x] Bestehende Tests bleiben grün. Bestehende Klänge sind weiter voll laut und klingen
  unverändert.
- [x] `ffprobe` meldet für alle sechs neuen Dateien mono.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [x] Die Röhren in der Nähe flackern unregelmäßig, von oben und nicht im Gleichtakt.
- [x] Oben im Gang hört man die Tropfen aus der Ecke, sie werden beim Näherkommen lauter.
- [x] Ping des Ausgangs und Zombie bleiben neben den Raumklängen gut zu hören.
- [x] Im niedlichen Modus klingen die Raumklänge gleich.

## Notizen zur Umsetzung

- Schleifenstimmen hält `WebAudioSoundStage` nicht als Vorrat je Art, sondern je Raumelement
  (`Map<Fixture, AmbientVoice>`). So springt eine Stimme nie von einer Quelle zur anderen.
  Eine Stimme entsteht, sobald ihre Quelle hörbar ist, beginnt an zufälliger Stelle der
  Schleife (sonst klingen die Fenster phasengleich) und wird nach dem Ausblenden gestoppt.
  Das spart auf dem Handy Rechenzeit gegenüber dauernd laufenden stummen Stimmen.
- Takt und Klangauswahl von Flackern und Tropfen stehen als `Recurrence` an `FixtureKind`,
  `Round` plant sie. `SoundCue.isQuieterThanFull()` sagt der Bühne, wann sie den
  Entfernungsabfall abschaltet.
- `Earshot` entfällt, die 8 m stehen einmal in `Fixture`.
- `Arena.ambienceAround` liefert die Schleifen (wie `wallHumsAround`), `Round.ambience`
  reicht sie nur während des Laufens weiter.
- Regen: Ausschnitt ab 10 s der Aufnahme #1295. Brummen: Naht über 0,1 s überblendet,
  dadurch 9,8 s lang.
- Die Raumklänge laufen an der Stimmung vorbei direkt zur Bühne, im niedlichen Modus
  bleiben sie also gleich.
- Nach der manuellen Prüfung: Röhrenbrummen auf 0,015 gesenkt (die Aufnahme liegt bei
  −9 dB im Mittel), danach alle Raumklänge und das Wandsummen halbiert. Endwerte: Wandsummen
  0,035, Regen 0,3, Brummen 0,0075, Flackern 0,25, Tropfen 0,4.
- Anordnung nach der überarbeiteten Karte in `docs/notes.txt`: Fenster über (2, 9) und
  (6, 9), neben (0, 6) und (0, 2) sowie unter (1, 0); Röhren über (4, 9), (9, 9), (0, 4),
  (0, 1) und (2, 1). Die aktuelle Karte steht in `docs/design.md`, „Raumklänge“.

## Verweise

- `docs/notes.txt`, TODO „Wandrauschen noch etwas leiser“, „Tropfendes Wasser …“,
  „umgebung level 1“
- `docs/agents/plans/2026-12-27-storymodus-level-1.md` (LF-028, Wandsummen, Ping, Dämpfung)
- `docs/design.md`, Abschnitt „Storymodus“
- Klangquellen:
  - Regen: https://bigsoundbank.com/rain-on-car-windshield-s1295.html (CC0)
  - Röhrenbrummen: https://bigsoundbank.com/neon-or-transformer-1-s2118.html (CC0)
  - Flackern: https://bigsoundbank.com/flashing-light-bulb-1-s2143.html und
    https://bigsoundbank.com/flashing-light-bulb-4-s2146.html (CC0)
  - Tropfen: https://opengameart.org/content/ambient-water-drips (CC-BY 3.0)
- Direkte Downloads ohne Konto:
  - https://bigsoundbank.com/UPLOAD/flac/1295.flac
  - https://bigsoundbank.com/UPLOAD/flac/2118.flac
  - https://bigsoundbank.com/UPLOAD/flac/2143.flac
  - https://bigsoundbank.com/UPLOAD/flac/2146.flac
  - https://opengameart.org/sites/default/files/amb_waterdrip_1.flac bis `_4.flac`
- Bereits geladene Kandidaten (Notizblock, kann verschwinden):
  `C:\Users\BenjaminR\AppData\Local\Temp\claude\s\336507081478\scratchpad\ambience-candidates\`
