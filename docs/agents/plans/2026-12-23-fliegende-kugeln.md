---
date: 2026-12-23T07:39:49.110470+00:00
git_commit: ad26daaa4c6ba998e817eb93b660be5bb1850f79
branch: main
story: LF-003
topic: "Fliegende Kugeln mit 20 m/s"
tags: [plan, tutorial-round, pistol, bullet, play-tutorial]
status: ready
---

# PLAN: LF-003 — Fliegende Kugeln mit 20 m/s

Der feste Versatz von 100 ms zwischen Schuss und Einschlag wird durch eine echte
Flugbahn ersetzt. Die Kugel fliegt mit 20 m/s, und erst beim Ankommen wird bewertet,
ob sie trifft. Grundlage ist der offene Punkt „Geschossgeschwindigkeit“ in
`docs/notes.txt`.

Im Tutorial steht der Zombie 2 m entfernt. Bei 20 m/s braucht die Kugel dafür genau
100 ms, hörbar ändert sich also nichts. Das Modell ist damit aber bereit für Zombies,
die sich bewegen oder weiter weg stehen.

## Akzeptanzkriterien

- Beim Abdrücken ist nur der Schuss zu hören. Einschlag- und Todesgeräusch kommen erst,
  wenn die Kugel mit 20 m/s die Entfernung zum Zombie zurückgelegt hat. Im Tutorial
  sind das 2 m, also 100 ms, auf den Frame genau.
- Ob die Kugel trifft (Kopf, Körper oder vorbei), wird erst beim Ankommen bewertet,
  gegen die dann aktuelle Position des Zombies.
- Schüsse zählen beim Abdrücken, Treffer und Kopfschüsse erst beim Einschlag.
- Ist der Zombie schon tot, wenn eine weitere Kugel ankommt, verfehlt sie.
- Kugeln, die verfehlen oder kein Ziel haben, verschwinden lautlos, sobald sie weiter
  als die Diagonale der Arena geflogen sind (im Tutorial etwa 4,24 m).
- Die 5 s bis zum Respawn beginnen mit dem tödlichen Einschlag.
- Die Runde endet mit dem Einschlag der fünften tödlichen Kugel. Im nächsten Frame
  sagt `PlayTutorial` die Statistik an, genau einmal. Kugeln, die dann noch fliegen,
  verfallen.
- `IMPACT_AFTER_SHOT` ist entfernt.

## Wesentliche Entscheidungen und Abwägungen

1. **Echte Flugbahn statt verzögertem Ton:** `TutorialRound` verwaltet die fliegenden
   Kugeln und bewertet sie in `advance()`.
   - Warum: Das bleibt stimmig, sobald sich Gegner bewegen.
   - Auswirkung: `shoot()` liefert nur noch den Schuss-Ton oder das Klicken. Die
     Treffer-Töne kommen aus `advance()` und starten ohne Verzögerung, höchstens einen
     Frame (etwa 16 ms) nach dem rechnerischen Einschlag.
2. **Geschwindigkeit hängt an der Waffe:** neues Value Object `Speed` (Meter pro
   Sekunde). `Pistol` legt die Mündungsgeschwindigkeit mit 20 m/s fest.
   - Warum: Die Shotgun bekommt später eigene Werte.
   - Auswirkung: Die Geschwindigkeit wird an genau einer Stelle geändert.
3. **`Bullet` als Value Object:** Startpunkt, Zielrichtung, Abschuss-Zeitpunkt und
   Geschwindigkeit, dazu `travelledBy(Moment)`, das die zurückgelegte `Distance`
   liefert.
   - Warum: reine Rechnung ohne Zustand, leicht zu testen.
   - Auswirkung: `TutorialRound` hält eine Liste fliegender Kugeln.
4. **Lebensdauer über die Arena:** `Arena.span()` liefert die Diagonale.
   - Warum: Ohne Grenze würden Kugeln ohne Ziel nie verschwinden. Einen Einschlag in
     der Wand gibt es bewusst noch nicht.
5. **Ansage am Rundenende in `onFrame()`:** Die Runde endet jetzt beim Einschlag, und
   der passiert in `advance()`.

## Ausgangslage

```
Wischen nach unten
   │
   ▼
TutorialRound.shoot(aim, now)
   ├─ PISTOL_SHOT beim Hörer, sofort
   └─ strike(): Treffer wird sofort bewertet (ShotOutcome.judge)
        ├─ BODY_IMPACT / HEADSHOT am Zombie, delayedBy(100 ms)
        └─ tot? ZOMBIE_DEATH, delayedBy(100 ms); bury(now), Runde ggf. vorbei
   │
   ▼
PlayTutorial.shoot(): Runde vorbei? → Statistik ansagen
```

- `domain/TutorialRound.java:11` — `IMPACT_AFTER_SHOT = 100 ms`, verwendet in
  `impactAt()`
- `domain/TutorialRound.java:53` — `shoot()`, `fire()`, `strike()`
- `application/PlayTutorial.java:95` — `shoot()` sagt die Statistik an
- `TutorialRoundTest.java:16` — `AFTER_THE_SHOT = 100 ms`

## Zielbild

```
t=0 ms    shoot()   → PISTOL_SHOT, Bullet startet         shotsFired++
t=16 ms   advance() → Bullet bei 0,32 m, fliegt weiter
  …
t=100 ms  advance() → Bullet bei 2,0 m ≥ Entfernung zum Zombie
          ├─ ShotOutcome.judge(aim − bearing, distance)
          ├─ HEADSHOT / BODY_IMPACT am Zombie              hits++ / headshots++
          └─ tot → ZOMBIE_DEATH, bury(now): Respawn now + 5 s oder Rundenende
          Bullet wird entfernt (auch bei Fehlschuss)
kein Zombie / verfehlt → Bullet fliegt weiter, ab travelled > arena.span() lautlos weg
PlayTutorial.onFrame(): nach advance() Runde vorbei? → Statistik ansagen
```

Je Bullet gilt in `advance(now)`:

1. Lebt ein Zombie und ist `travelledBy(now)` mindestens so groß wie die Entfernung
   vom Startpunkt zum Zombie, wird die Kugel bewertet. Danach ist sie verbraucht,
   egal ob Treffer oder nicht.
2. Sonst wird die Kugel entfernt, sobald `travelledBy(now)` größer ist als
   `arena.span()`.
3. Endet die Runde während der Auswertung, werden die übrigen Kugeln verworfen.

Eine Kugel, die den Zombie verfehlt, wird beim Erreichen seiner Entfernung trotzdem
entfernt. Es gibt nur einen Zombie, und dahinter kommt nichts mehr, was sie treffen
könnte. Das entspricht „verschwindet lautlos“.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Speed.java` — neu: `record Speed(double metersPerSecond)`, darf nicht negativ
    sein, `Distance over(Milliseconds)`
  - `Bullet.java` — neu: `record Bullet(Position origin, Angle aim, Moment fired, Speed speed)`,
    `Distance travelledBy(Moment now)`
  - `Arena.java` — `Distance span()` (Diagonale)
  - `Pistol.java` — Konstante `MUZZLE_VELOCITY = new Speed(20)` und Zugriff `muzzleVelocity()`
  - `TutorialRound.java` — `IMPACT_AFTER_SHOT` und `impactAt()` mit Verzögerung
    entfallen; `List<Bullet> bulletsInFlight`; `fire()` startet eine Kugel;
    `advance()` bewertet ankommende Kugeln; `strike()` und `bury()` arbeiten mit dem
    Zeitpunkt des Einschlags
- `src/main/java/lurkingfear/game/application`
  - `PlayTutorial.java` — `onFrame()` prüft nach `advance()` auf das Rundenende und
    sagt an; die Prüfung in `shoot()` entfällt
- Bleibt, wie es ist: `ShotOutcome.judge`, `Position.distanceTo/bearingTo`,
  `Moment.since`. `SoundCue.delayedBy` bleibt erhalten, falls es noch anderswo
  gebraucht wird; sonst entfernen, wenn es danach ungenutzt ist.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

Abhängigkeiten: keine.

Kugeln fliegen in der Domäne mit 20 m/s. Treffer, Tod, Respawn und Rundenende hängen
am Einschlag, und die Anwendung sagt das Rundenende im Frame an.

**Aufgaben**:

- [x] TDD `SpeedTest`: negative Geschwindigkeit wird abgelehnt; 20 m/s über 100 ms
  ergeben 2 m
- [x] `Speed` umsetzen
- [x] TDD `BulletTest`: `travelledBy(fired)` ist 0 m, nach 100 ms 2 m bei 20 m/s
- [x] `Bullet` umsetzen
- [x] TDD `ArenaTest`: `Arena.tutorial().span()` ist etwa 4,243 m (√18)
- [x] `Arena.span()` umsetzen
- [x] TDD `PistolTest`: Mündungsgeschwindigkeit ist 20 m/s
- [x] `Pistol.muzzleVelocity()` umsetzen
- [x] `TutorialRoundTest` umschreiben: `AFTER_THE_SHOT` heißt jetzt `FLIGHT_TIME`
  (100 ms); `impact()` ohne `delayedBy`; `shoot()` liefert nur `PISTOL_SHOT`; die
  Treffer-Töne liefert `advance(START.plus(FLIGHT_TIME))`
- [x] Neue Tests in `TutorialRoundTest`:
  - bei 99 ms ist noch kein Einschlag zu hören, bei 100 ms schon
  - mehrere Körpertreffer hintereinander, der dritte Einschlag tötet
  - eine zweite Kugel, die nach dem tödlichen Einschlag ankommt, verfehlt; `hits`
    zählt sie nicht
  - der Respawn kommt 5 s nach dem Einschlag, nicht nach dem Abdrücken
  - `statistics()` zählt Treffer erst nach dem Einschlag; vorher ist die Runde nicht
    vorbei
  - die Runde endet erst mit dem fünften tödlichen Einschlag
  - eine Kugel ohne Ziel (kein Zombie da) bleibt stumm und ist nach Überschreiten
    von `span()` aus der Liste verschwunden (beobachtbar daran, dass sie einen später
    erscheinenden Zombie nicht trifft)
- [x] `TutorialRound` umbauen, bis alle Tests grün sind
- [x] `PlayTutorialTest` anpassen: Nach dem Wischen ist nur der Schuss zu hören;
  der Kopfschuss kommt nach `clock` + 100 ms und einem `onFrame()`; die Ansage am
  Rundenende kommt aus `onFrame()` und nur einmal
- [x] `PlayTutorial.onFrame()` und `shoot()` umbauen
- [x] `docs/notes.txt`: den Punkt „Geschossgeschwindigkeit“ auf `x` setzen und nach
  DONE verschieben

**Automatisierte Verifikation**:

- [x] `gradlew test` grün
- [x] `gradlew check -x test` grün (Lint und Architekturtest)
- [x] `gradlew build` grün (TeaVM-Ausgabe)

**Manuelle Verifikation**:

- [ ] iPhone mit Kopfhörern: Kopf- und Körpertreffer klingen wie bisher, der Zombie
  erscheint 5 s nach dem Tod wieder, und am Ende wird die Statistik angesagt.

## Notizen zur Umsetzung

- `Bullet` hat neben `travelledBy` auch `hasReached(target, now)`,
  `hasFlownBeyond(span, now)` und `outcomeAgainst(target)`. Damit liegt die Bewertung
  bei der Kugel, `TutorialRound` fragt nur noch ab.
- In `advance()` werden die Kugeln **vor** dem Respawn ausgewertet. Eine Kugel ohne
  Ziel, die schon über `span()` hinaus ist, verschwindet so, bevor ein neuer Zombie
  erscheint, auch wenn dazwischen kein Frame lag.
- `SoundCue.delayedBy` war danach ungenutzt. Entfernt wurde es zusammen mit dem Feld
  `delay`, das immer 0 gewesen wäre. `WebAudioSoundStage` startet Töne jetzt sofort.
- Wegen des Einschlags bei 100 ms dauert die Runde in `PlayTutorialTest` 20,5 s. Die
  Ansage lautet deshalb „21 Sekunden“ statt „20 Sekunden“.

## Verweise

- `docs/notes.txt` — Punkt „Geschossgeschwindigkeit“
- `docs/agents/plans/2026-12-22-tutorial-level.md` — LF-002, fester Versatz von 100 ms
