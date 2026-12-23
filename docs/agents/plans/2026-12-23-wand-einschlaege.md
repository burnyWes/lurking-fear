---
date: 2026-12-23T08:07:08.512231+00:00
git_commit: 6a67f3607efb6d0b9c164541f2edd936719133a7
branch: main
story: LF-004
topic: "Fehlschüsse schlagen hörbar in der Wand ein"
tags: [plan, arena, bullet, tutorial-round, sound]
status: ready
---

# PLAN: LF-004 — Fehlschüsse schlagen hörbar in der Wand ein

Bisher verschwinden Kugeln, die nichts treffen, lautlos. Künftig schlagen sie hörbar in
der Arenawand ein, und zwar räumlich dort, wo die Schusslinie die Wand trifft, und zu
dem Zeitpunkt, an dem die Kugel mit 20 m/s dort ankommt. So hört man bei einem
Fehlschuss, wohin man geschossen hat. Grundlage ist der Punkt „Fehlschuss-Sound“ in
`docs/notes.txt`.

## Akzeptanzkriterien

- Jede abgefeuerte Kugel endet genau einmal: als Treffer im Zombie oder als Einschlag
  in der Wand.
- Der Wand-Einschlag (`bullet-impact-concrete.wav`) erklingt räumlich an dem Punkt, an
  dem die Schusslinie die Arenawand trifft. Er kommt dann, wenn die Kugel mit 20 m/s
  dort ankommt, auf den Frame genau. Im Tutorial dauert das:
  - nach vorne geradeaus 125 ms
  - zur Seite 75 ms
  - nach hinten 25 ms
- Eine Kugel, die am Zombie vorbeigeht, fliegt weiter und schlägt hinter ihm in der
  Wand ein. Sie wird nur einmal gegen den Zombie bewertet.
- Liegt die Wand in Schussrichtung näher als der Zombie, schlägt die Kugel in der Wand
  ein und wird nicht gegen den Zombie bewertet.
- Erreicht eine Kugel in einem einzigen Frame sowohl die Entfernung des Zombies als
  auch die Wand, gilt die Reihenfolge der Flugbahn. Zuerst wird sie gegen den Zombie
  bewertet. Verfehlt sie ihn, folgt im selben Frame der Wand-Einschlag.
- Ist kein Zombie da oder ist er schon tot, schlägt die Kugel in der Wand ein.
- Endet die Runde, verfallen alle noch fliegenden Kugeln ohne Wand-Einschlag.
- Die Statistik bleibt unverändert. Ein Wand-Einschlag zählt nicht als Treffer.
- Der Wand-Einschlag läuft mit Lautstärke `2` (`SoundMix`), wie der Körpertreffer.
- `Arena.span()` ist entfernt.

## Wesentliche Entscheidungen und Abwägungen

1. **Fehlschüsse fliegen weiter:** Eine Kugel, die den Zombie verfehlt, wird nicht mehr
   entfernt, sondern fliegt bis zur Wand.
   - Warum: Gerade ein knapper Fehlschuss soll hörbar sein, damit man lernt, auf
     welcher Seite des Zombies man vorbeigeschossen hat.
   - Auswirkung: Jede Kugel endet einheitlich im Zombie oder in der Wand.
2. **Die Arena berechnet den Wandpunkt:** `Arena.wallHitFrom(Position origin, Angle aim)`
   schneidet den Strahl mit dem Rechteck der Arena und liefert den Schnittpunkt.
   - Warum: Die Wände gehören zur Arena. Die Rechnung hat keinen Zustand und ist gut
     zu testen, auch für die Ecken.
   - Auswirkung: `TutorialRound` berechnet den Punkt einmal beim Abfeuern und gibt ihn
     der Kugel mit. `Arena.span()` wird überflüssig.
3. **Die Kugel kennt ihren Wandpunkt und weiß, ob sie am Zombie vorbei ist:** `Bullet`
   bekommt die Felder `Position wallHit` und `boolean pastTarget`. Weil `Bullet` ein
   unveränderlicher `record` ist, liefert `passedTarget()` nach einem Fehlschuss eine
   Kopie mit `pastTarget = true`.
   - Warum: Eine verfehlende Kugel darf nicht in jedem Frame neu bewertet werden. Das
     wäre falsch, sobald sich Zombies bewegen.
   - Auswirkung: `landBullets` ersetzt die Kugel in der Liste, statt sie zu entfernen.
4. **Neuer Ton `Sound.WALL_IMPACT` mit doppelter Lautstärke:** Er wird auf
   `bullet-impact-concrete.wav` abgebildet. Seine Lautstärke `2` steht in `SoundMix`,
   wie beim Körpertreffer.
   - Warum: Der Einschlag fällt 25 bis 146 ms nach dem Schuss in dessen Nachhall von
     2,1 s. Mit normaler Lautstärke drohte er unterzugehen, wie damals der Kopfschuss.
   - Auswirkung: Ist er zu laut oder zu leise, wird nur ein Wert nachgestellt.
5. **Kein Höhenmodell:** Wir rechnen weiter in 2D. Der Einschlag liegt in Ohrhöhe.

## Ausgangslage

```
 y=3 ───────────────────────  vordere Wand
     │       │   Z   │       │   Zombie bei (1,5 | 2,5)
     │       │       │       │
     │       │   P   │       │   Spieler bei (1,5 | 0,5)
 y=0 ───────────────────────  hintere Wand
    x=0                     x=3
```

- `domain/TutorialRound.java:95` – `landBullets`: Erreicht eine Kugel die Entfernung
  des Zombies, wird sie bewertet und immer entfernt, auch bei einem Fehlschuss. Ohne
  Zombie verschwindet sie hinter `span` lautlos.
- `domain/TutorialRound.java:115` – `strike` liefert bei `MISS` keine Töne.
- `domain/Bullet.java` – `hasReached`, `hasFlownBeyond`, `outcomeAgainst`
- `domain/Arena.java:30` – `span()`, nur von `TutorialRound` genutzt
- `infrastructure/audio/SoundFiles.java`, `SoundMix.java` – Abbildung und Lautstärke
- `bullet-impact-concrete.wav` liegt bereits in `src/main/webapp/sounds/` (0,24 s).

## Zielbild

```
shoot(aim, now)
   └─ Bullet(player, aim, now, 20 m/s, wallHit = arena.wallHitFrom(player, aim))

advance(now), je Kugel:
   1. Nicht pastTarget, Zombie lebt, Zombie näher als wallHit, Zombie erreicht?
        → bewerten (strike)
          Treffer → Kugel entfernt, Treffer-Töne wie bisher
          MISS    → Kugel ersetzt durch bullet.passedTarget(), weiter mit 2.
   2. wallHit erreicht?
        → WALL_IMPACT an wallHit, Kugel entfernt
   3. Rundenende während der Auswertung → übrige Kugeln verwerfen
```

Beispiel: Schuss 30° rechts im Tutorial. Die Wand liegt bei (2,943 | 3,0), 2,887 m
entfernt. Nach 100 ms wird die Kugel gegen den Zombie bewertet (`MISS`). Ab 145 ms ist
`WALL_IMPACT` an diesem Punkt zu hören.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Arena.java` – neu `Position wallHitFrom(Position origin, Angle aim)`. Der Ursprung
    muss in der Arena liegen. Gewinnt der kleinere Strahlparameter von senkrechter und
    waagerechter Wand, trifft der Strahl diese Wand. `span()` entfällt.
  - `Bullet.java` – Felder `Position wallHit` und `boolean pastTarget`. Neu sind
    `hasReachedWall(Moment)`, `isAimedPastWall(Position target)` (die Wand ist näher als
    das Ziel) und `passedTarget()`. `hasFlownBeyond` entfällt.
  - `Sound.java` – `WALL_IMPACT`
  - `TutorialRound.java` – Feld `arena` statt `span`; `fire` berechnet den Wandpunkt;
    `landBullets` nach dem Zielbild; `strike` meldet, ob die Kugel getroffen hat
- `src/main/java/lurkingfear/game/infrastructure/audio`
  - `SoundFiles.java` – `WALL_IMPACT -> "bullet-impact-concrete.wav"`
  - `SoundMix.java` – `WALL_IMPACT` mit Lautstärke `2`
- Bleibt, wie es ist: `ShotOutcome`, `Zombie`, `Position.distanceTo/bearingTo`,
  `SoundCue.at`, `WebAudioSoundStage`, `PlayTutorial`

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

Abhängigkeiten: keine.

Fehlschüsse und Kugeln ohne Ziel schlagen räumlich und zeitlich passend in der Wand ein.

**Aufgaben**:

- [x] TDD `ArenaTest` für `wallHitFrom` vom Spielerplatz (1,5 | 0,5) im Tutorial:
  - geradeaus (0°) → (1,5 | 3,0)
  - nach hinten (180°) → (1,5 | 0,0)
  - nach rechts (90°) → (3,0 | 0,5)
  - nach links (−90°) → (0,0 | 0,5)
  - 30° rechts → (2,943 | 3,0)
  - genau in die Ecke rechts vorne (atan2(1,5; 2,5) ≈ 30,96°) → (3,0 | 3,0)
  - ein Ursprung außerhalb der Arena wird abgelehnt
- [x] `Arena.wallHitFrom` umsetzen, `span()` und seinen Test entfernen
- [x] TDD `BulletTest`: `hasReachedWall` bei 2,5 m Wandabstand nach 124 ms nein, nach
  125 ms ja; `passedTarget()` setzt `pastTarget`; `isAimedPastWall` ist wahr, wenn die
  Wand näher liegt als das Ziel
- [x] `Bullet` umbauen, `hasFlownBeyond` entfernen
- [x] `Sound.WALL_IMPACT` anlegen, in `SoundFiles` und `SoundMix` (Lautstärke `2`)
  eintragen
- [x] `TutorialRoundTest` umschreiben:
  - `a_miss_is_heard_only_as_the_shot` wird zu: Ein Fehlschuss (30°) ist bei 100 ms
    noch still, bei 145 ms ist `WALL_IMPACT` an (2,943 | 3,0) zu hören.
  - `a_bullet_without_a_target_vanishes_silently_beyond_the_arena` wird zu: Ohne Zombie
    schlägt die Kugel nach 125 ms an (1,5 | 3,0) ein und trifft den später
    erscheinenden Zombie nicht.
  - `a_bullet_arriving_after_the_lethal_impact_hits_nothing`: Die zweite Kugel schlägt
    bei 175 ms in der Wand ein.
- [x] Neue Tests in `TutorialRoundTest`:
  - Ein Schuss nach hinten schlägt nach 25 ms an (1,5 | 0,0) ein.
  - Ein Fehlschuss wird nur einmal bewertet: Mehrere `advance()` zwischen 100 und
    144 ms bleiben still, danach kommt genau ein `WALL_IMPACT`.
  - Zombie und Wand im selben Frame: Ein Fehlschuss, der erst bei 200 ms ausgewertet
    wird, liefert genau einen `WALL_IMPACT`.
  - Ein Treffer erzeugt keinen `WALL_IMPACT`.
  - Endet die Runde, kommt von noch fliegenden Kugeln kein `WALL_IMPACT` mehr.
  - Die Statistik zählt einen Wand-Einschlag nicht als Treffer.
- [x] `TutorialRound.landBullets` und `fire` umbauen, bis alle Tests grün sind
- [x] `PlayTutorialTest.turning_away_makes_the_shot_miss`: Nach 145 ms und einem
  `onFrame()` ist genau `WALL_IMPACT` zu hören.
- [x] `docs/notes.txt`: den Punkt „Fehlschuss-Sound“ auf `x` setzen und nach DONE
  verschieben

**Automatisierte Verifikation**:

- [x] `gradlew test` grün
- [x] `gradlew check -x test` grün (Lint und Architekturtest)
- [x] `gradlew build` grün (TeaVM-Ausgabe)

**Manuelle Verifikation**:

- [x] iPhone mit Kopfhörern: Ein Schuss knapp rechts am Zombie vorbei schlägt hörbar
  rechts hinter ihm ein. Ein Schuss zur Seite schlägt seitlich und früher ein, ein
  Schuss nach hinten sofort hinter dir.
- [x] Der Wand-Einschlag ist gegen den Schuss gut hörbar, aber nicht unangenehm laut,
  auch nicht direkt hinter dir.

## Notizen zur Umsetzung

## Verweise

- `docs/notes.txt` – Punkt „Fehlschuss-Sound“
- `docs/agents/plans/2026-12-23-fliegende-kugeln.md` – LF-003, fliegende Kugeln und
  `span()`
