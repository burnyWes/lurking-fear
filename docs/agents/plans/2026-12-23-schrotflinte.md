---
date: 2026-12-23T11:55:47.600258+00:00
git_commit: 98b7706d849c35b1bcc277526a2fc8ac1d215fbe
branch: main
story: LF-007
topic: "Schrotflinte als zweite Waffe mit Waffenwechsel"
tags: [plan, weapon, arsenal, round, bullet, zombie, play-game, sound]
status: implemented
---

# PLAN: LF-007 — Schrotflinte als zweite Waffe mit Waffenwechsel

In Tutorial und Arcade trägt der Spieler künftig Pistole und Schrotflinte und wechselt
durch Wischen nach links. Die Schrotflinte hat 6 Schuss und schießt langsam, streut in
einem Kegel und macht dreifachen Schaden. Unter 1 m trifft sie immer kritisch. Grundlage
sind „Shotgun im Tutorial-Level einbauen“, „Steuerung → Swipe Left: Change Gun“ und
„Trefferpunkte“ in `docs/notes.txt`.

## Akzeptanzkriterien

- **Ausrüstung**
  - In Tutorial und Arcade trägt man Pistole und Schrotflinte.
  - Jede Runde beginnt mit der Pistole.
  - Jede Waffe hat ihr eigenes Magazin. Die Munition ist unbegrenzt.
- **Waffenwechsel**
  - Nach links wischen wechselt die Waffe.
  - Dabei erklingt `weapons/switch.wav` mittig, immer derselbe Sound.
  - Danach sagt die Sprachausgabe „Pistole“ oder „Schrotflinte“.
  - Der Wechsel dauert 0,5 s. Bis dahin bewirken Schießen und Nachladen nichts.
  - Erneutes Wischen nach links in dieser Zeit wechselt zurück. Die 0,5 s, der Sound und
    die Ansage beginnen von vorn.
  - Ein Wechsel bricht ein laufendes Nachladen ab. Das Magazin bleibt so voll wie vorher.
- **Schrotflinte**
  - Das Magazin fasst 6 Schuss.
  - Nach jedem Schuss gilt eine Feuerpause von 3,3 s. Das ist die Länge von
    `shot.wav` einschließlich Repetieren.
  - Ein Wischen nach unten in der Feuerpause bewirkt nichts.
  - Die Feuerpause läuft weiter, wenn man die Waffe wechselt.
  - Nachladen dauert 6,2 s und füllt das ganze Magazin auf einmal. Es ist auch während
    der Feuerpause erlaubt.
  - Geschossen wird erst wieder, wenn Nachladen und Feuerpause beide abgelaufen sind.
  - Leeres Magazin oder Nachladen bei vollem Magazin: `weapons/shotgun/empty.wav`.
  - Nachladen: `weapons/shotgun/reload.wav`, vorerst eine Kopie von
    `pistol/reload.wav`.
- **Treffer der Schrotflinte**
  - Die Ladung fliegt mit 20 m/s Spielgeschwindigkeit.
  - Sie trifft einen Zombie, wenn die Zielabweichung höchstens den halben Körperwinkel
    plus 3° beträgt. Das sind ±4,8° auf 9,5 m und ±7,9° auf 3,5 m.
  - Die Ladung streut ohne Zufall.
  - Ein Treffer zieht 3 Lebenspunkte ab, ein Pistolentreffer weiterhin 1.
  - Ein Arcade-Zombie mit 4 bis 8 Punkten braucht 2 bis 3 Treffer. Der Tutorial-Zombie
    stirbt am ersten.
  - Ist der Zombie beim Einschlag näher als 1,0 m, ist der Treffer kritisch.
  - Ein kritischer Treffer tötet sofort und klingt wie der Kopfschuss.
  - Ab 1,0 m gibt es nie einen kritischen Treffer, auch nicht bei genauem Kopfschuss.
  - Die Ladung fliegt nach einem Treffer weiter.
  - Ein Wandeinschlag erklingt nur, wenn die Ladung nichts getroffen hat.
- **Pistole:** Ihr Verhalten bleibt unverändert:
  - keine Feuerpause
  - 15 Schuss, 3,1 s Nachladen
  - Kopfschuss über die Kopfbreite
  - Die Kugel bleibt im ersten Treffer stecken.
- **Ansagen und Statistik**
  - Die Tutorial-Ansage lautet: „Vor dir steht ein Zombie. Nach unten wischen schießt,
    nach rechts wischen lädt nach, nach links wischen wechselt die Waffe.“
  - Arcade sagt weiterhin nur „Arcade-Modus“ an.
  - Die Statistik bleibt unverändert.
    - „Schüsse“ zählt jedes Abfeuern.
    - „Treffer“ zählt jeden getroffenen Zombie.
    - „Kopfschüsse“ zählt alle kritischen Treffer.
- **Lautstärke:** Der Schrotschuss startet in `SoundMix` mit 0,4 und wird am iPhone
  nachgeregelt.

## Wesentliche Entscheidungen und Abwägungen

1. **Waffenart als Enum `WeaponKind` (`PISTOL`, `SHOTGUN`):** Das Enum hält die festen
   Werte und die Trefferregel jeder Waffe:
   - Magazin
   - Nachladezeit
   - Feuerpause
   - Mündungsgeschwindigkeit
   - `Damage`
   - Sounds für Schuss, Leer und Nachladen
   - `judge(Angle aimError, Distance distance)`

   - Warum: Die Waffen unterscheiden sich nur in Werten und in der Regel für Treffer
     und kritische Treffer.
   - Auswirkung: `ShotOutcome.judge` wird zur Regel der Pistole. `ShotOutcomeTest`
     läuft dann gegen `WeaponKind.PISTOL.judge`. Die Schrotflinte bekommt den Kegel und
     den Nahschuss.
2. **`Pistol` wird zu `Firearm`:** Die Klasse beschreibt eine Waffe mit Zustand:
   - Magazin
   - Ende des Nachladens
   - Ende der Feuerpause

   Sie wird mit einer `WeaponKind` erzeugt und bekommt `abortReload()`.
   - Auswirkung: `PistolTest` wird zu `FirearmTest`. Die bisherigen Fälle laufen gegen
     `PISTOL`, neue Fälle gegen `SHOTGUN`.
   - `TriggerPull` bekommt `NOT_READY` für Feuerpause und Wechsel.
   - `ReloadAttempt` bekommt `NOT_READY` für den Wechsel.
3. **Neues `Arsenal` in der `Round`:** Es hält beide `Firearm`, die gezogene Waffe und
   das Ende des Wechsels.
   - `switchWeapon(now)` bricht das Nachladen der abgegebenen Waffe ab.
   - Während des Wechsels liefern `pullTrigger` und `reload` den Wert `NOT_READY`.
   - Warum: Die Regeln für den Wechsel gehören zur Ausrüstung, nicht zur Runde.
4. **Schaden als Value Object `Damage`:** `Zombie.take(ShotOutcome, Damage)` zieht bei
   `HIT` den Schaden ab, höchstens bis 0. `CRITICAL` setzt die Lebenspunkte weiter
   auf 0.
   - Warum: `isDead()` prüft auf genau 0. Bei 4 Punkten und zwei Treffern zu je 3
     darf kein negativer Wert entstehen.
5. **Die Kugel kennt ihre Waffe:** `Bullet` trägt die `WeaponKind`. Geschwindigkeit,
   Wertung und Schaden kommen daher.
   - In Phase 2 fliegen Ladungen der Schrotflinte nach einem Treffer weiter.
   - Sie merken sich, dass sie getroffen haben (`struck`). Davon hängt ab, ob ein
     Wandeinschlag erklingt.
6. **Die Ansage der Waffe macht `PlayGame`:** Nach `round.switchWeapon(now)` sagt es
   den Namen von `round.drawnWeapon()` an, so wie es auch die Menüpunkte benennt.
   - Das ist ein bewusst vorläufiger Ersatz für eigene Wechselsounds je Waffe. Dazu
     kommt eine Notiz in `docs/notes.txt`.
7. **Mehrere gleichzeitige Zombies gehören nicht in diesen Plan:** Fachlich ist die
   Ladung schon für Mehrfachtreffer gebaut. Geprüft wird das erst mit mehreren Zombies.
   Dazu kommt eine Notiz in `docs/notes.txt`.
8. **Sounddateien (bereits erledigt):** Die gelieferten Dateien sind umbenannt und
   einsortiert, aber noch nicht eingecheckt:
   - `weapons/shotgun/shot.wav` ← `shotgun_shoot.wav`, 3,34 s
   - `weapons/shotgun/empty.wav` ← `shotgun-empty.wav`
   - `weapons/shotgun/reload.wav` ← Kopie von `pistol/reload.wav`
   - `weapons/switch.wav` ← `change_weapon.wav`, vorerst bitgleich mit
     `pistol/empty.wav`

## Ausgangslage

```
PlayGame.respondInRound(gesture)                 PlayGame.java:108
  SWIPE_DOWN  → round.shoot(aim, now)
  SWIPE_RIGHT → round.reload(now)
  SWIPE_LEFT  → nichts

Round                                            Round.java
  ├─ Pistol (final, fest)                        15 Schuss, 3100 ms, 20 m/s, keine Feuerpause
  ├─ Bullets in flight                           bleiben im ersten Treffer stecken
  │    Bullet.outcomeAgainst → ShotOutcome.judge (Kopf 0,14 m, Körper 0,6 m)
  └─ Optional<Zombie>
       Zombie.take(outcome): HIT → lifePoints--, CRITICAL → 0
```

- `Round.shoot` und `Round.reload` spielen fest `PISTOL_SHOT`, `PISTOL_EMPTY` und
  `PISTOL_RELOAD`.
- Ein Fehlschuss fliegt als `passedTarget()` weiter bis zur Wand und erzeugt dort
  `WALL_IMPACT`.

## Zielbild

```
PlayGame.respondInRound(gesture)
  SWIPE_DOWN  → round.shoot(aim, now)
  SWIPE_RIGHT → round.reload(now)
  SWIPE_LEFT  → round.switchWeapon(now) + Ansage „Pistole“ | „Schrotflinte“

Round
  ├─ Arsenal
  │    ├─ Firearm(PISTOL)    eigenes Magazin
  │    ├─ Firearm(SHOTGUN)   eigenes Magazin, Feuerpause 3,3 s
  │    ├─ drawn              PISTOL zu Beginn
  │    └─ switchedAt + 0,5 s → bis dahin NOT_READY
  ├─ Bullets in flight (mit WeaponKind)
  │    weapon.judge(aimError, distance) → MISS | HIT | CRITICAL
  │    SHOTGUN: nach Treffer weiter, Wand nur ohne Treffer (Phase 2)
  └─ Optional<Zombie>
       take(outcome, weapon.damage())
```

Werte je Waffe:

```
PISTOL                         SHOTGUN
  Magazin           15           Magazin           6
  Nachladen         3100 ms      Nachladen         6200 ms
  Feuerpause        keine        Feuerpause        3300 ms
  Geschwindigkeit   20 m/s       Geschwindigkeit   20 m/s
  Schaden           1            Schaden           3
  Treffer           Körperwinkel Treffer           Körperwinkel + 3°
  Kritisch          Kopfwinkel   Kritisch          Abstand < 1,0 m
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `WeaponKind.java` (neu): Werte je Waffe und `judge(aimError, distance)`.
  - `Damage.java` (neu): `record Damage(int lifePoints)`, mindestens 1.
  - `Pistol.java` → `Firearm.java`:
    - Konstruktor mit `WeaponKind`
    - Feuerpause
    - `abortReload()`
    - `kind()`
  - `Arsenal.java` (neu): `drawn()`, `switchWeapon(now)`, `pullTrigger(now)`,
    `reload(now)`.
  - `TriggerPull.java`, `ReloadAttempt.java`: jeweils `NOT_READY`.
  - `ShotOutcome.java`: `judge` wandert nach `WeaponKind`. `MISS`, `HIT`, `CRITICAL`
    und `isHit()` bleiben.
  - `Bullet.java`:
    - Feld `WeaponKind weapon`. Die Geschwindigkeit kommt aus der Waffe.
    - `outcomeAgainst` nutzt `weapon.judge`.
    - Ab Phase 2: Feld `struck` und `afterStrike()`.
  - `Zombie.java`: `take(ShotOutcome, Damage)`.
  - `Round.java`:
    - `Arsenal` statt `Pistol`
    - `switchWeapon(now)` und `drawnWeapon()`
    - Sounds aus der `WeaponKind`
    - Schaden in `strike`
  - `Sound.java`: `SHOTGUN_SHOT`, `SHOTGUN_EMPTY`, `SHOTGUN_RELOAD`, `WEAPON_SWITCH`.
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java`:
    - `SWIPE_LEFT` wechselt und sagt die Waffe an.
    - Die Tutorial-Ansage wird ergänzt.
- `src/main/java/lurkingfear/game/infrastructure/audio`
  - `SoundFiles.java`: vier neue Zuordnungen.
  - `SoundMix.java`: `SHOTGUN_SHOT` mit 0,4.
- Wiederverwendet:
  - `Moment`, `Milliseconds`, `Speed`, `Angle`, `Distance`
  - `Position.distanceTo`, `Position.bearingTo`, `Arena.wallHitFrom`
  - die Fakes `FixedRandomness`, `SteppingClock`, `RecordingSoundStage`,
    `RecordingSpeaker` und `FakeHeadingSource`

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Schrotflinte ziehen, schießen und nachladen

Abhängigkeiten: keine. Die Sounddateien liegen bereits an Ort und Stelle.

Beide Waffen sind in jeder Runde dabei, und Wischen nach links wechselt mit Sound und
Ansage. Die Schrotflinte hat Magazin, Feuerpause, Nachladen, Kegeltreffer und dreifachen
Schaden. Kritische Treffer gibt es mit ihr in dieser Phase noch nicht, die Ladung bleibt
wie die Pistolenkugel im ersten Treffer stecken.

**Aufgaben**:

- [x] `DamageTest` zuerst: `new Damage(0)` wirft `IllegalArgumentException`. Danach
  `Damage` anlegen.
- [x] `WeaponKindTest` zuerst:
  - Die Fälle aus `ShotOutcomeTest` laufen gegen `WeaponKind.PISTOL.judge`.
  - `SHOTGUN` auf 9,5 m: Bei 4,5° Abweichung ist es `HIT`, bei 5,0° `MISS`. Die
    Pistole verfehlt bei 4,5°.
  - `SHOTGUN` auf 2 m bei 0° Abweichung ist `HIT`, nicht `CRITICAL`.
  - Werte: `PISTOL` hat 15 Schuss, 3100 ms, keine Feuerpause und Schaden 1. `SHOTGUN`
    hat 6 Schuss, 6200 ms, 3300 ms und Schaden 3. Beide fliegen mit 20 m/s.
  - Sounds: `PISTOL` → `PISTOL_SHOT`/`PISTOL_EMPTY`/`PISTOL_RELOAD`, `SHOTGUN` →
    `SHOTGUN_SHOT`/`SHOTGUN_EMPTY`/`SHOTGUN_RELOAD`.

  Danach `WeaponKind` umsetzen. `ShotOutcome.judge` entfällt, `ShotOutcomeTest`
  behält nur `only_a_miss_is_no_hit`.
- [x] `PistolTest` → `FirearmTest`, alle bisherigen Fälle gegen `new Firearm(PISTOL)`.
  Neue Fälle zuerst:
  - Die Schrotflinte feuert 6 Schuss, danach klickt sie nur noch.
  - Nach einem Schuss liefert ein Abdrücken bis 3299 ms `NOT_READY`, ab 3300 ms
    `FIRED`.
  - Nachladen in der Feuerpause startet sofort. Abdrücken geht erst, wenn beides
    abgelaufen ist.
  - Das Magazin ist nach 6200 ms voll, nicht nach 6199 ms.
  - Die Pistole feuert zweimal im selben Moment.
  - `abortReload()`: Das Magazin bleibt wie vorher, danach startet `reload` neu.

  Danach `Pistol` in `Firearm` umbenennen und erweitern. `TriggerPull.NOT_READY`
  ergänzen.
- [x] `ArsenalTest` zuerst:
  - Zu Beginn ist `PISTOL` gezogen.
  - `switchWeapon(now)` liefert `SHOTGUN`, ein zweiter Wechsel wieder `PISTOL`.
  - Bis 499 ms nach dem Wechsel liefern `pullTrigger` und `reload` den Wert
    `NOT_READY`, ab 500 ms feuert die neue Waffe.
  - Ein zweiter Wechsel nach 300 ms startet die 0,5 s neu.
  - Die Magazine sind getrennt: 3 Schuss Pistole, Wechsel, 6 Schuss Flinte, Wechsel
    zurück, dann sind noch 12 Schuss in der Pistole.
  - Ein Wechsel während des Nachladens bricht es ab. Zurück gewechselt, ist das
    Magazin so leer wie vorher.
  - Die Feuerpause der Flinte läuft über einen Wechsel hinweg weiter.

  Danach `Arsenal` umsetzen und `ReloadAttempt.NOT_READY` ergänzen.
- [x] `ZombieTest` zuerst:
  - Ein Zombie mit 4 Punkten überlebt einen Treffer mit `Damage(3)` und stirbt am
    zweiten.
  - Ein Zombie mit 3 Punkten stirbt am ersten Treffer mit `Damage(3)`.
  - `CRITICAL` tötet unabhängig vom Schaden.

  Danach `take(ShotOutcome, Damage)` mit Untergrenze 0 umsetzen.
- [x] `BulletTest` zuerst:
  - Die Geschwindigkeit kommt aus der Waffe.
  - Eine Ladung der Schrotflinte wertet 4,5° Abweichung auf 9,5 m als `HIT`.

  Danach `Bullet` um `WeaponKind weapon` erweitern. Das Feld `speed` entfällt.
- [x] `RoundTest` zuerst, für Tutorial und Arcade:
  - `drawnWeapon()` ist zu Beginn `PISTOL`.
  - `switchWeapon(now)` liefert `WEAPON_SWITCH` mittig, danach ist `SHOTGUN` gezogen.
  - Ein Schuss innerhalb der 0,5 s nach dem Wechsel ist stumm und zählt nicht als
    Schuss.
  - Mit der Flinte erklingt `SHOTGUN_SHOT` mittig. Ein zweiter Schuss vor 3,3 s ist
    stumm und zählt nicht.
  - Tutorial: Ein Flintentreffer tötet den Zombie (3 Punkte) mit `BODY_IMPACT` und
    `ZOMBIE_DEATH`.
  - Arcade mit `fraction` 0 (4 Punkte): Der erste Treffer lässt ihn leben, der zweite
    tötet. Die Statistik zählt 2 Schüsse und 2 Treffer.
  - Nach 6 Flintenschüssen erklingt `SHOTGUN_EMPTY`. `reload` spielt `SHOTGUN_RELOAD`,
    bei vollem Magazin `SHOTGUN_EMPTY`.
  - Ein Wechsel während des Nachladens bricht es ab.
  - Die Pistole verhält sich unverändert, alle bisherigen Fälle bleiben grün.
- [x] `Round`:
  - `Arsenal` statt `Pistol`.
  - `switchWeapon(now)` liefert `List.of(SoundCue.atListener(Sound.WEAPON_SWITCH))`.
  - `drawnWeapon()`.
  - `shoot` und `reload` nehmen die Sounds aus `arsenal.drawn()`. `NOT_READY` liefert
    keine Sounds.
  - `fire` erzeugt die `Bullet` mit der gezogenen `WeaponKind`.
  - `strike` ruft `target.take(outcome, bullet.weapon().damage())` auf.
  - `switchWeapon` prüft `requireRunning()`.
- [x] `Sound`: `SHOTGUN_SHOT`, `SHOTGUN_EMPTY`, `SHOTGUN_RELOAD` und `WEAPON_SWITCH`
  ergänzen.
- [x] `PlayGameTest` zuerst:
  - Wischen nach links in der Runde spielt `WEAPON_SWITCH` und sagt „Schrotflinte“ an,
    ein zweites Mal „Pistole“.
  - Nach dem Wechsel und 0,5 s ist ein Wischen nach unten als `SHOTGUN_SHOT` zu hören.
  - `a_tap_on_the_tutorial_explains_the_round` erwartet den neuen Satz.
  - `other_gestures_stay_silent_during_the_round` deckt nur noch die beiden Arten zu
    tippen ab.
  - Wischen nach links nach dem Ende der Runde bewirkt nichts.
- [x] `PlayGame`:
  - `SWIPE_LEFT` → `play(round.switchWeapon(now))`, danach
    `speaker.say(nameOf(round.drawnWeapon()))`.
  - Ansagen `PISTOL` → „Pistole“, `SHOTGUN` → „Schrotflinte“.
  - `ROUND_STARTED` bekommt den ergänzten Satz.
- [x] `SoundFiles`: Zuordnungen ergänzen:
  - `SHOTGUN_SHOT` → `weapons/shotgun/shot.wav`
  - `SHOTGUN_EMPTY` → `weapons/shotgun/empty.wav`
  - `SHOTGUN_RELOAD` → `weapons/shotgun/reload.wav`
  - `WEAPON_SWITCH` → `weapons/switch.wav`
- [x] `SoundMix`: `SHOTGUN_SHOT` mit 0,4.
- [x] Die vier Sounddateien mit der Phase einchecken.

**Automatisierte Verifikation**:

- [x] `DamageTest`, `WeaponKindTest`, `FirearmTest`, `ArsenalTest`, `ZombieTest`,
  `BulletTest`, `ShotOutcomeTest`, `RoundTest` und `PlayGameTest` laufen grün.
- [x] `gradlew test` läuft durch, einschließlich `ArchitectureTest`.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [ ] Tutorial: Die Ansage nennt das Wischen nach links. Wischen nach links spielt den
  Wechselsound und sagt „Schrotflinte“ an, ein zweites Mal „Pistole“.
- [ ] Der Schrotschuss ist deutlich als andere Waffe erkennbar. Die Lautstärke in
  `SoundMix` ist so eingestellt, dass er den Einschlag nicht überdeckt. Der eingestellte
  Wert steht in den Notizen zur Umsetzung.
- [ ] Ein Wischen nach unten während des Repetierens bleibt stumm. Nach dem Ende des
  Sounds schießt die Flinte wieder.
- [ ] Ein Flintentreffer tötet den Tutorial-Zombie. Im Arcade-Modus braucht es 2 bis 3
  Treffer, auch etwas neben dem Zombie trifft man noch.
- [ ] Nach 6 Schuss klickt die Flinte. Das Nachladen dauert spürbar länger als bei der
  Pistole.

### Phase 2: Kritischer Nahschuss und weiterfliegende Ladung

Abhängigkeiten: Phase 1

Ein Flintentreffer unter 1,0 m ist kritisch. Die Ladung fliegt nach einem Treffer
weiter. Ein Wandeinschlag erklingt nur, wenn sie nichts getroffen hat. Dazu kommen die
Dokumentation und die Notizen.

**Aufgaben**:

- [x] `WeaponKindTest` zuerst:
  - `SHOTGUN` auf 0,99 m bei 0° ist `CRITICAL`.
  - `SHOTGUN` auf 0,9 m bei 15° ist `CRITICAL`, denn der Kegel deckt dort ±21,4° ab.
  - `SHOTGUN` auf genau 1,0 m bei 0° ist `HIT`.
  - `SHOTGUN` auf 0,9 m bei 30° ist `MISS`.
  - `PISTOL` auf 0,9 m bei 5° bleibt `HIT`, nicht `CRITICAL`.

  Danach die Regel der Flinte erweitern: Bei einem Treffer und einem Abstand unter
  1,0 m ist er `CRITICAL`.
- [x] `BulletTest` zuerst:
  - `afterStrike()` einer Flintenladung ist an diesem Ziel vorbei und hat `struck`.
  - `bringsWallImpact()` ist bei `struck` falsch.
  - Eine Pistolenkugel bleibt stecken: `piercesTargets()` ist falsch.

  Danach `Bullet` um `struck` erweitern. `WeaponKind` bekommt `piercesTargets()`:
  `SHOTGUN` wahr, `PISTOL` falsch.
- [x] `RoundTest` zuerst:
  - Arcade, Flinte gezogen: Der Zombie steht 0,9 m vor dem Spieler, das ist 17,2 s
    nach dem Erscheinen. Ein Schuss geradeaus tötet ihn sofort mit `HEADSHOT` und
    `ZOMBIE_DEATH`. Die Statistik zählt einen Kopfschuss.
  - Derselbe Schuss erzeugt danach keinen `WALL_IMPACT`, auch nicht, wenn die Ladung
    die Wand erreicht.
  - Ein Flintentreffer auf 9,5 m, der den Zombie nicht tötet, erzeugt ebenfalls keinen
    `WALL_IMPACT`.
  - Ein Flintenschuss daneben erzeugt `WALL_IMPACT` an der Wand.
  - Pistole: Der Treffer bleibt stecken, ein Fehlschuss erzeugt weiterhin
    `WALL_IMPACT`.
- [x] `Round.strike`: Bei `piercesTargets()` wird die Kugel durch `afterStrike()`
  ersetzt und fliegt weiter. Sonst wird sie wie bisher entfernt. `flyOn` spielt
  `WALL_IMPACT` nur bei `bringsWallImpact()`.
- [x] `docs/design.md`: Neuer Abschnitt „Waffen“ mit
  - den Werten beider Waffen
  - dem Wechsel mit 0,5 s, Abbruch des Nachladens, Ansage und gemeinsamem
    Wechselsound
  - Kegel ±3°, dreifachem Schaden und Nahschuss unter 1 m
  - dem Weiterfliegen der Ladung, Wandeinschlag nur ohne Treffer
  - der Herkunft der Sounds: `shotgun/reload.wav` ist eine Kopie, `switch.wav` vorerst
    gleich `pistol/empty.wav`, die Feuerpause entspricht der Länge von `shot.wav`
  - dem eingestellten Lautstärkewert
- [x] `docs/notes.txt`, unten unter TODO anhängen:
  - `- Waffenwechsel: Jede Waffe bekommt einen eigenen Wechselsound (weapons/switch.wav
    ist vorerst eine Kopie von pistol/empty.wav). Danach entfällt die Ansage
    „Pistole“/„Schrotflinte“.`
  - `- Mehrere Zombies gleichzeitig. Dann prüfen, ob die Schrotflinte wie vorgesehen
    mehrere Zombies im Kegel trifft.`
- [x] `docs/notes.txt`: „Shotgun im Tutorial-Level einbauen.“ auf `x` setzen und nach
  DONE verschieben.

**Automatisierte Verifikation**:

- [x] `WeaponKindTest`, `BulletTest` und `RoundTest` laufen grün.
- [x] `gradlew test` läuft durch.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [ ] Arcade: Den Zombie bis kurz vor den Biss herankommen lassen, dann mit der Flinte
  schießen. Er stirbt sofort mit dem Kopfschuss-Geräusch.
- [ ] Ein Flintentreffer auf größere Entfernung ist ohne Wandeinschlag zu hören. Ein
  Schuss weit daneben schlägt hörbar in der Wand ein.

## Notizen zur Umsetzung

- Beide Phasen wurden auf Wunsch in einem Zug umgesetzt. `Bullet` hat deshalb gleich
  das Feld `struck`, und die manuelle Prüfung von Phase 1 und 2 steht noch aus.
- `Firearm.abortReload(Moment now)` bekommt den Zeitpunkt, anders als im Plan
  (`abortReload()`). So geht ein Nachladen, das schon abgelaufen, aber noch nicht
  verbucht ist, beim Wechsel nicht verloren (`FirearmTest.a_reload_finished_before_the_abort_is_kept`).
- Während des Nachladens liefert `Firearm.pullTrigger` weiterhin `BLOCKED_BY_RELOAD`,
  in der Feuerpause `NOT_READY`. `Round` behandelt beide stumm.
- `Bullet.piercesTargets()` reicht an `WeaponKind.piercesTargets()` durch.
- Nahschuss im `RoundTest`: Der Einschlag wird 50 ms nach dem Schuss bei 17,2 s geprüft
  und nur über die Sounds, weil die Position nach 17,2 s Gehweg ein Gleitkommawert ist.
- `SoundMix`: Der Schrotschuss steht vorläufig auf 0,4. Der am iPhone eingestellte Wert
  ist noch einzutragen.

## Verweise

- `docs/notes.txt`: „Shotgun im Tutorial-Level einbauen“, „Steuerung“,
  „Trefferpunkte“
- `docs/design.md`: M4 (Zielgenauigkeit 2 bis 3°), Abschnitt „Arcade“
- `docs/agents/plans/2026-12-23-arcade-level.md` (LF-006)
- `src/main/java/lurkingfear/game/domain/Round.java`, `Pistol.java`,
  `ShotOutcome.java`, `Bullet.java`, `Zombie.java`
