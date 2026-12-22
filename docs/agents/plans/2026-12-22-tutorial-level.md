---
date: 2026-12-22T20:28:26+00:00
git_commit: f6f7128a59bb4af4fcd9de7aa3b3af1325c8f8ff
branch: main
story: LF-002
topic: "Tutorial-Level: fünf stehende Zombies erschießen"
tags: [plan, tutorial, combat, web-audio, game]
status: ready
---

# LF-002 – Tutorial-Level: fünf stehende Zombies erschießen

## Ziel
Nach „Spiel starten“ und einem Tippen steht 2 m vor dir ein Zombie. Er schlurft und stöhnt. Du drehst dich zu ihm und schießt ihn ab. Nach 5 Zombies kommt eine Statistik, und ein Tippen startet die nächste Runde.

## Geräusche – liegen in `src/main/webapp/sounds/`
Alle Dateien sind Stereo-WAV. Der Panner mischt sie auf mono herunter (`channelCount = 1`, `channelCountMode = 'explicit'`), damit die Richtung nicht verfälscht wird.
- `zombie-shuffle-01.wav`, `zombie-shuffle-02.wav`: je ein schlurfender Schritt von 0,5 s, abwechselnd in kurzen, leicht zufälligen Abständen (keine Schleife)
- `zombie-moan-01.wav` bis `zombie-moan-04.wav`: Stöhnen in vier Varianten, zufällig gewählt
- `bullet-impact-body.wav`: Treffer
- `zombie-headshot.wav`: kritischer Treffer
- `zombie-death.wav`: Tod
- `beretta-shoot.wav`: Schuss, nicht räumlich
- `beretta-empty.wav`: trockenes Klicken
- `reload.wav`: Nachladen (3,4 s). Zwei getrennte Geräusche sind in `docs/notes.txt` vermerkt.
- `bullet-impact-concrete.wav`: bleibt vorerst ungenutzt (Wand-Einschlag später)

## Phase 1: Umbau – `perception` wird zu `game`, die Messabläufe fallen weg
- [x] Das Paket umbenennen und `AimRun`, `DirectionTestRun`, `MeasurementSession`, `GestureCheck` sowie die Messabläufe entfernen.
- [x] In `.claude/projekt.md` den Kontext `game` eintragen. Der Architekturtest bleibt grün.

## Phase 2: Domäne per TDD
- [x] Value Objects `Arena` (3×3 Kacheln zu je 1 m), `Tile`, `Position`, `Distance` und `Angle`
- [x] `ShotOutcome` mit den Werten `MISS`, `HIT` und `CRITICAL`. Der Trefferwinkel ergibt sich als arctan(Breite/2 ÷ Entfernung): Körper 0,6 m, Kopf 0,2 m, ohne Untergrenze.
- [x] `Zombie` mit 3 Lebenspunkten. Ein Treffer zieht 1 ab, ein kritischer Treffer tötet sofort.
- [x] `Pistol` mit 15 Schuss. Ist das Magazin leer, gibt es nur ein Klicken. Nachladen dauert 3,1 s, so lange wie das hörbare Geräusch in `reload.wav`. In dieser Zeit ist kein Schuss möglich. Bei vollem Magazin gibt es nur ein Klicken.
- [x] `TutorialRound`: Der Zombie steht auf der mittleren Kachel oben, nach einem Tod folgt nach 5 s ein neuer, nach 5 Toden ist die Runde vorbei. Dazu zählt sie Zeit, Schüsse, Treffer und Kopfschüsse.
- [x] Ports `Clock` und `Randomness`, damit Stöhnabstände (2–5 s) und Zeitabläufe testbar sind

## Phase 3: Ablauf `PlayTutorial` (application)
- [x] Tippen: „vorne“ festlegen und die Runde starten. Wischen nach unten: Schuss. Wischen nach rechts: Nachladen. Die übrigen Gesten bleiben stumm.
- [x] Port `SoundStage` (Geräusch-Name, Position, Schleife ja/nein) und `Speaker` für die Statistik
- [x] Ansage am Ende, zum Beispiel: „Tutorial geschafft. 5 Zombies in 1 Minute 42. 23 Schüsse, 14 Treffer, davon 3 Kopfschüsse. Tippe, um noch einmal zu spielen.“

## Phase 4: Adapter und Verdrahtung (infrastructure)
- [x] Geräusche beim Tippen auf „Spiel starten“ per `fetch` und `decodeAudioData` vorladen. Fehlt eine Datei, wird das angesagt und angezeigt.
- [x] `SoundStage` über HRTF-`PannerNode` mit dem Entfernungsmodell, der Schuss ohne Panner
- [x] Startseite und Bildlauf (`FrameLoop`) an `PlayTutorial` anschließen

## Fehlschuss
Ein Fehlschuss ist nur am Schuss zu hören. Den Einschlag in der Wand gibt es vorerst nicht, er ist in `docs/notes.txt` vermerkt.

## Verifikation
- [x] Automatisch: `gradlew build` mit allen Tests und dem Architekturtest grün
- [ ] Manuell auf dem iPhone mit Kopfhörern: Der Zombie ist hörbar und zu orten, Treffer und Kopfschuss sind unterscheidbar, Nachladen ist spürbar, die Statistik stimmt.
