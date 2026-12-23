---
date: 2026-12-23T13:59:26.517159+00:00
git_commit: d53212445bf7fd1b433addacbd7fbe091e435cf9
branch: main
story: LF-010
topic: "Arcade mit bis zu 8 Zombies aus zufälligen Richtungen"
tags: [plan, round, round-rules, zombie, arena, bullet, bite-shield]
status: ready
---

# PLAN: LF-010 — Arcade mit bis zu 8 Zombies aus zufälligen Richtungen

Der Arcade-Modus wird zum echten Arcade-Modus. Statt eines einzelnen Zombies von vorne
kommen bis zu 8 Zombies gleichzeitig aus zufälligen Richtungen. Sie erscheinen am
Spielfeldrand in zufälligen Abständen. Nach einem Biss schützt ein kurzer Schutzkegel
vor einem zweiten Biss aus derselben Richtung. Grundlage ist der Punkt „Mehrere Zombies
gleichzeitig“ in `docs/notes.txt`.

## Akzeptanzkriterien

- Arcade: Der erste Zombie erscheint sofort beim Start der Runde. Danach erscheint
  jeweils nach zufälligen 3 bis 10 s ein weiterer, unabhängig von Abschüssen.
- Jeder Zombie erscheint in einer zufälligen Richtung von 0° bis 360°, gemessen vom
  Spieler aus. Er steht auf der Linie vom Spieler zur Wand 0,5 m vor dem Wandpunkt.
  Das sind 9,5 m an der Wandmitte bis etwa 13,4 m in der Ecke.
- Höchstens 8 Zombies sind gleichzeitig im Spiel. Bei 8 setzt der Takt aus. Stirbt
  dann einer, beginnt eine neue Wartezeit von 3 bis 10 s.
- Jeder Zombie läuft, stöhnt, schlurft, beißt, wird zurückgestoßen und ruht wie
  bisher, unabhängig von den anderen. Zombies dürfen sich überlappen.
- Eine Kugel wird nacheinander gegen jeden Zombie gewertet, den sie erreicht, vom
  nächsten zum fernsten:
  - Die Pistolenkugel bleibt im ersten getroffenen Zombie stecken. An einem verfehlten
    fliegt sie vorbei zum nächsten.
  - Die Schrotladung trifft alle Zombies im Kegel, jeden mit 3 Schaden.
  - Ein Wandeinschlag erklingt nur, wenn die Kugel nichts getroffen hat.
- Nach einem Biss gilt 1 s lang ein Schutzkegel von ±45° um die Richtung des Beißers:
  - Ein Zombie, der darin die Beißweite erreicht, beißt nicht. Er wird wie nach einem
    Biss 3 m zurückgestoßen und ruht 2 s. Es erklingt nichts, kein Leben geht verloren.
  - Ein Zombie außerhalb des Kegels beißt normal und erzeugt einen eigenen
    Schutzkegel um seine Richtung.
- Das Tutorial bleibt unverändert: ein stehender Zombie vorne, der nächste 5 s nach dem
  Abschuss, Ende nach 5 Abschüssen.
- Statistik, Status per Wisch nach oben, Pause, Musik und Ansagen bleiben unverändert.

## Wesentliche Entscheidungen und Abwägungen

1. **Eine Regel für das Erscheinen in beiden Modi:** `RoundRules` bekommt eine
   Höchstzahl gleichzeitiger Zombies (`mostZombiesAtOnce`: Tutorial 1, Arcade 8) und
   eine Wartespanne (`shortestSpawnPause`/`longestSpawnPause`: Tutorial 5 bis 5 s,
   Arcade 3 bis 10 s).
   - Der erste Zombie erscheint beim Start.
   - Eine Wartezeit wird gewürfelt, wenn ein Zombie erscheint und danach noch Platz
     ist, oder wenn bei voller Zahl einer stirbt. Sonst läuft eine laufende Wartezeit
     einfach weiter.
   - Warum: Mit Höchstzahl 1 ergibt das genau das heutige Tutorial, ohne Sonderfall.
   - Auswirkung: `Round` hält eine `List<Zombie>` statt eines `Optional<Zombie>`. Je
     Frame erscheint höchstens ein Zombie, zum Zeitpunkt des Frames.
2. **Erscheinungsort als eigenes Value Object:** Das versiegelte Interface `SpawnPoint`
   hat zwei Ausprägungen: `FixedSpot(Position)` für das Tutorial und
   `RandomEdge(Arena, Position player)` für Arcade. `spotFor(randomness)` liefert den
   Ort. Die Richtung ist `fraction() × 360°`.
   - Die Lage am Rand liefert `Arena.edgeSpotFacing(Position from, Angle direction)`:
     `wallHitFrom(from, direction)`, dann 0,5 m zurück Richtung `from`.
   - Warum: Die gewürfelte Richtung bleibt exakt erhalten. Bei `FixedRandomness(0)`
     liegt der Ort wie heute bei (10 | 19,5).
3. **Kugeln merken sich die schon geprüfte Strecke:** `Bullet.pastTarget` (boolean)
   wird zu `Distance judgedUpTo`. Geprüft wird jeweils der nächste lebende Zombie, der
   weiter als `judgedUpTo` und höchstens so weit wie die geflogene Strecke entfernt
   ist und nicht hinter der Wand liegt. Nach der Wertung wird `judgedUpTo` auf seinen
   Abstand gesetzt.
   - Warum: Zombies kommen nur näher, ein schon geprüfter gerät nicht wieder vor die
     Kugel. Es braucht keine Identität für Zombies.
   - Randfall: Ein Zombie, der zurückgestoßen wird, kann theoretisch wieder hinter
     `judgedUpTo` geraten. Das ist bei 20 m/s und 3,5 m Rückstoßabstand vernachlässigbar.
4. **Der Schutzkegel gehört der Runde, nicht dem Zombie:** Biss und Wegschubsen sind
   für den Zombie gleich (3 m zurück, 2 s Ruhe). `Zombie.closeInOn` bleibt unverändert
   und meldet einen `Bite`. Die Runde prüft über das neue Value Object
   `BiteShield(Angle direction, Moment until)`, ob der Biss zählt.
   - `covers(Angle bearing, Moment now)`: `now` liegt vor `until`, und die Abweichung
     ist höchstens 45°, Grenze eingeschlossen.
   - Die Runde hält eine Liste der Schutzkegel und verwirft abgelaufene.
   - Die Richtung ist `player.bearingTo(bite.spot())`.
   - Warum: Kein neuer Zustand im Zombie. Die Regel „zählt der Biss?“ liegt beim
     Spieler.
5. **Runde aus beliebigen Regeln:** `Round.under(RoundRules rules, Moment now,
   Randomness randomness)` wird öffentlich. `Round.tutorial` und `Round.arcade` rufen
   sie auf.
   - Warum: Tests, die das Verhalten eines einzelnen Arcade-Zombies prüfen (Biss,
     Rückstoß, Schrotflinte), laufen mit Arcade-Werten und Höchstzahl 1. Sonst stören
     sie die im 3-s-Takt nachrückenden Zombies. Die Fälle werden nicht abgeschwächt.
6. **Kein Klang beim Wegschubsen:** Ein eigener Schubs-Sound ist gewünscht, kommt aber
   später. Er wird in `docs/notes.txt` notiert.

## Ausgangslage

```
Round
  ├─ RoundRules   arena, player, zombieSpawn (eine Position), zombieKind,
  │               shortestRespawn, longestRespawn, killsToClear
  ├─ Optional<Zombie> zombie      genau einer oder keiner
  ├─ nextSpawn                    gesetzt beim Tod des Zombies
  └─ Bullets                      je Kugel ein Ziel, pastTarget als boolean
```

- `Round.java`: `zombie` ist ein `Optional<Zombie>`. `bury` setzt `nextSpawn` auf 3 bis
  6 s (Arcade) bzw. 5 s (Tutorial) nach dem Tod.
- `RoundRules.arcade()`: Erscheinen immer bei `Arena.frontEdgeStraightAheadOf(middle)`.
- `Round.landBullets` prüft jede Kugel gegen den einen Zombie
  (`bullet.hasArrivedAt(target.position(), now)`).
- `Round.suffer` zieht bei jedem `Bite` ein Leben ab.
- `Zombie.closeInOn` bewegt, beißt, stößt zurück und lässt ruhen. Das bleibt so.

## Zielbild

```
Round
  ├─ RoundRules   arena, player, SpawnPoint, zombieKind,
  │               mostZombiesAtOnce, shortestSpawnPause, longestSpawnPause,
  │               killsToClear
  ├─ List<Zombie> zombies         0 bis mostZombiesAtOnce
  ├─ Optional<Moment> nextSpawn   läuft nur, solange Platz ist
  ├─ List<BiteShield> shields     je zählendem Biss ein Kegel für 1 s
  └─ Bullets                      judgedUpTo als Strecke
```

Ablauf eines Frames in `Round.advance(now)`:

```
1. Kugeln landen lassen       je Kugel nacheinander gegen die erreichten Zombies
2. Erscheinen, wenn fällig    höchstens einer, Ort über SpawnPoint, neue Wartezeit
3. Jeder Zombie rückt vor     → Bite?
                                 im Schutzkegel:   nichts (Zombie ist schon zurück)
                                 sonst:            Leben −1, neuer Schutzkegel,
                                                   Biss + Schmerzlaut oder Tod
4. Geräusche aller Zombies
```

Arcade-Feld von oben, oben ist „vorne“:

```
+--------------------+
|  Z               Z |   Ecke: ca. 13,4 m
|                    |
|Z        P         Z|   Wandmitte: 9,5 m
|                    |
|         Z          |
+--------------------+
```

Schutzkegel nach einem Biss:

```
        \  Schutzkegel  /
         \   ±45°      /
          \  Z1  Z2   /     Z1 beißt, Z2 kommt in der 1 s danach → weggeschubst
           \         /
            \       /
    Z3 ------   P   ------  Z3 seitlich → beißt trotzdem
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Round.java`: `List<Zombie>`, Erscheinungstakt, Kugeln gegen mehrere Ziele,
    `Round.under(...)`, Schutzkegel.
  - `RoundRules.java`: `SpawnPoint zombieSpawn`, `mostZombiesAtOnce`,
    `shortestSpawnPause`, `longestSpawnPause` statt `shortestRespawn`/`longestRespawn`.
  - `SpawnPoint.java` (neu): versiegeltes Interface mit `FixedSpot` und `RandomEdge`.
  - `Arena.java`: `edgeSpotFacing(Position from, Angle direction)`.
    `frontEdgeStraightAheadOf` entfällt, wenn es nicht mehr gebraucht wird.
  - `Bullet.java`: `Distance judgedUpTo` statt `boolean pastTarget`,
    `isDueToJudge(Position target, Moment now)`, `judged(Position target)`.
  - `BiteShield.java` (neu): `record BiteShield(Angle direction, Moment until)`,
    `raisedAgainst(Angle direction, Moment now)`, `covers(Angle bearing, Moment now)`.
- `src/main/java/lurkingfear/game/application`: keine Änderung erwartet.
  `PlayGame` arbeitet nur über `Round`.
- Wiederverwendet: `Zombie` unverändert, `Arena.wallHitFrom`, `Position.towards`,
  `Position.bearingTo`, `Angle.minus`/`magnitude`, `Randomness.durationBetween`,
  `PlayerHealth`, `RoundEnding`, die Fakes `FixedRandomness` (mit `settleOn`),
  `SteppingClock`, `RecordingSoundStage`.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Bis zu 8 Zombies aus zufälligen Richtungen

Abhängigkeiten: keine

Arcade bringt Zombies im Takt von 3 bis 10 s aus zufälligen Richtungen, höchstens 8
gleichzeitig. Kugeln treffen den richtigen Zombie in der Schusslinie. Jeder Biss zählt
in dieser Phase noch.

**Aufgaben**:

- [x] `ArenaTest` zuerst, für `Arena.arcade()` und den Spieler bei (10 | 10):
  - Richtung 0°: (10 | 19,5).
  - Richtung 90°: (19,5 | 10), Richtung 180°: (10 | 0,5), Richtung −90°: (0,5 | 10).
  - Richtung 45°: 0,5 m vor (20 | 20) auf der Diagonalen, also etwa (19,646 | 19,646),
    13,43 m vom Spieler entfernt.
  - Eine schräge Richtung, etwa 30°: Der Ort liegt genau in dieser Richtung
    (`bearingTo` ergibt 30°) und 0,5 m vor `wallHitFrom`.

  Danach `Arena.edgeSpotFacing` umsetzen:

  ```java
  public Position edgeSpotFacing(Position from, Angle direction) {
    Position wallHit = wallHitFrom(from, direction);
    return wallHit.towards(from, EDGE_CLEARANCE);
  }
  ```

- [x] `SpawnPointTest` zuerst:
  - `FixedSpot` liefert immer seine Position.
  - `RandomEdge` bei `fraction` 0 liefert (10 | 19,5), bei 0,25 (19,5 | 10), bei 0,5
    (10 | 0,5), bei 0,75 (0,5 | 10).

  Danach `SpawnPoint` umsetzen.
- [x] `RoundRulesTest` zuerst:
  - Tutorial: `FixedSpot` bei (1,5 | 2,5), höchstens 1 Zombie, 5 bis 5 s, 5 Abschüsse.
  - Arcade: `RandomEdge`, höchstens 8 Zombies, 3 bis 10 s, kein Abschussziel.
  - Fehlerfall: Höchstzahl kleiner als 1.

  Danach `RoundRules` umbauen. Die bisherigen Felder `shortestRespawn` und
  `longestRespawn` heißen `shortestSpawnPause` und `longestSpawnPause`.
- [x] `BulletTest` zuerst:
  - Eine frische Kugel ist für einen Zombie fällig, sobald sie seinen Abstand
    erreicht hat.
  - Nach `judged(target)` ist sie für alle Zombies bis zu diesem Abstand nicht mehr
    fällig, für fernere schon.
  - Hinter der Wand ist kein Zombie fällig.
  - Die bisherigen Fälle zu `passedTarget`/`afterStrike` werden auf `judgedUpTo`
    umgestellt. `bringsWallImpact` bleibt über `struck`.

  Danach `Bullet` umbauen.
- [x] `Round` umbauen:
  - `Round.under(RoundRules, Moment, Randomness)` öffentlich, `tutorial`/`arcade`
    rufen sie auf.
  - `List<Zombie> zombies`, `Optional<Moment> nextSpawn` wie in Entscheidung 1.
  - `landBullets`: Je Kugel in einer Schleife den nächsten fälligen lebenden Zombie
    wählen und werten. Pistole: Treffer beendet die Kugel, Fehlschuss setzt
    `judgedUpTo` und sucht weiter. Schrotflinte: nach jedem Treffer weiter. Danach wie
    bisher `flyOn`.
  - `bury(target, now)`: den Zombie aus der Liste nehmen, zählen, Ende prüfen,
    Wartezeit bei vorher voller Zahl starten.
  - `advance`: jeder Zombie rückt vor, jeder `Bite` geht durch `suffer`. Nach dem Tod
    des Spielers keine weiteren Bisse und Geräusche in diesem Frame.
- [x] `RoundTest` zuerst. Bestehende Fälle zu einem einzelnen Arcade-Zombie (Gehen,
  Biss, Rückstoß, Tod, Schrotflinte) laufen über `Round.under` mit Arcade-Werten und
  Höchstzahl 1. Die Erwartungen bleiben gleich. Neue Fälle für `Round.arcade`:
  - Bei `fraction` 0 erscheint der zweite Zombie nach 3 s, ohne dass der erste
    stirbt. Bei 0,99 erst nach knapp 10 s, nicht früher.
  - Mit `settleOn(0.25)` vor dem Erscheinen ist der neue Zombie von (19,5 | 10) zu
    hören.
  - Nach 8 Zombies erscheint kein neunter, auch nach langer Zeit nicht.
  - Stirbt bei 8 Zombies einer, erscheint der nächste frühestens 3 s danach.
  - Stirbt bei weniger als 8 einer, läuft die bisherige Wartezeit unverändert weiter.
  - Pistole: Zwei Zombies geradeaus hintereinander. Die Kugel trifft nur den vorderen.
  - Pistole: Ein naher Zombie seitlich außerhalb des Trefferwinkels und ein ferner
    geradeaus. Die Kugel fliegt am nahen vorbei und trifft den fernen.
  - Schrotflinte: Zwei Zombies im Kegel werden beide getroffen, ohne Wandeinschlag.
  - Zwei Zombies, die im selben Frame beißen, kosten zwei Leben.
- [x] `RoundTest`, Tutorial: alle bisherigen Fälle laufen unverändert.
- [x] `PlayGameTest`: Arcade-Fälle prüfen und anpassen, wo nachrückende Zombies die
  Erwartung ändern, etwa `biteToDeath` und die Statistik nach 34 s. Die Prüfabsicht
  bleibt erhalten.
- [x] `docs/design.md`, Abschnitt „Arcade“:
  - „Feld und Plätze“: Erscheinen in zufälliger Richtung 0,5 m vor der Wand.
  - „Zombies“: Takt 3 bis 10 s, höchstens 8, Verhalten bei voller Zahl.
  - Neuer Unterabschnitt „Mehrere Ziele“: Reihenfolge der Wertung, Pistole bleibt
    stecken, Schrotflinte trifft alle im Kegel.

**Automatisierte Verifikation**:

- [x] `ArenaTest`, `SpawnPointTest`, `RoundRulesTest`, `BulletTest`, `RoundTest` und
  `PlayGameTest` laufen grün.
- [x] `gradlew test` läuft durch, einschließlich `ArchitectureTest`.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [ ] Arcade: Der erste Zombie ist sofort zu hören, weitere kommen in unterschiedlichen
  Abständen aus verschiedenen Richtungen, auch von hinten.
- [ ] Mit mehreren Zombies lassen sich die Richtungen noch auseinanderhören. Bei
  vielen Zombies wird es nicht unangenehm laut, sonst in `SoundMix` nachregeln.
- [ ] Die Schrotflinte trifft zwei nahe beieinanderstehende Zombies hörbar beide.
- [ ] Das Tutorial verhält sich wie bisher.

### Phase 2: Schutzkegel nach dem Biss

Abhängigkeiten: Phase 1

Nach einem Biss schubst der Spieler 1 s lang Zombies aus derselben Richtung (±45°)
lautlos weg. Zombies aus anderen Richtungen beißen weiterhin.

**Aufgaben**:

- [x] `BiteShieldTest` zuerst. Schutzkegel in Richtung 0°, gehoben bei 0 ms:
  - Deckt 0°, 45° und −45° bei 999 ms ab.
  - Deckt 46° und 180° nicht ab.
  - Deckt bei 1000 ms nichts mehr ab.
  - Richtung 170°: deckt −170° ab (Abweichung über ±180° hinweg).

  Danach `BiteShield` umsetzen:

  ```java
  public record BiteShield(Angle direction, Moment until) {
    private static final Milliseconds DURATION = new Milliseconds(1000);
    private static final double HALF_WIDTH_DEGREES = 45;

    public static BiteShield raisedAgainst(Angle direction, Moment now) {
      return new BiteShield(direction, now.plus(DURATION));
    }

    public boolean covers(Angle bearing, Moment now) {
      return !now.hasReached(until) && bearing.minus(direction).magnitude() <= HALF_WIDTH_DEGREES;
    }
  }
  ```

- [x] `RoundTest` zuerst, für Arcade über `Round.under` mit passend gesteuertem
  `FixedRandomness`:
  - Zwei Zombies aus derselben Richtung, der zweite erreicht die Beißweite 0,5 s nach
    dem Biss des ersten: Es zählt nur ein Biss. Für den zweiten erklingt nichts, er
    steht danach 3,5 m entfernt und ruht 2 s.
  - Kommt der zweite erst 1 s nach dem Biss an, beißt er.
  - Ein Zombie aus 90° beißt 0,5 s nach einem Biss von vorne trotzdem und kostet ein
    Leben.
  - Danach schützt auch sein eigener Kegel: Ein weiterer Zombie aus 90° innerhalb
    von 1 s wird weggeschubst.
  - Zwei Zombies aus derselben Richtung im selben Frame: Der erste beißt, der zweite
    wird weggeschubst.
- [x] `Round`:
  - Feld `List<BiteShield> shields`.
  - In `suffer`: Richtung `player.bearingTo(bite.spot())`. Deckt ein Schutzkegel sie
    ab, bleibt es still. Sonst Leben −1, neuer Kegel, Klänge wie bisher.
  - Abgelaufene Kegel bei jedem `advance` verwerfen.
- [x] `docs/design.md`, Abschnitt „Arcade → Biss und Tod“: Schutzkegel ±45° für 1 s,
  Wegschubsen ohne Klang, Beißer außerhalb des Kegels.
- [-] `docs/notes.txt` nach den Regeln aus `CLAUDE.md`:
  - Unter TODO anhängen: `- Schubs-Sound: Wenn der Spieler nach einem Biss einen
    Zombie aus derselben Richtung wegschubst (LF-010), soll ein eigener Klang
    erklingen, räumlich an der Stelle des Zombies.`
  - „Mehrere Zombies gleichzeitig. …“ erst nach bestandener manueller Prüfung der
    Schrotflinte aus Phase 1 auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:

- [x] `BiteShieldTest` und `RoundTest` laufen grün.
- [x] `gradlew test` läuft durch, einschließlich `ArchitectureTest`.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [ ] Zwei Zombies aus etwa derselben Richtung kosten kurz hintereinander nur ein
  Leben. Der zweite ist danach hörbar weiter weg.
- [ ] Ein Zombie von der Seite oder von hinten beißt trotzdem.

## Notizen zur Umsetzung

- Phase 1: Die Ecke liegt √2 · 10 m − 0,5 m ≈ 13,64 m vom Spieler entfernt, nicht
  13,43 m. `ArenaTest` und `docs/design.md` nennen den richtigen Wert.
- Phase 1: Eine Kugel wertet je Frame alle erreichten Zombies jenseits von `judgedUpTo`
  auf einmal, vom nächsten zum fernsten. So werden auch zwei Zombies im selben Abstand
  (übereinander stehend) beide gewertet. Getroffen setzt `Bullet.afterStriking(target)`
  zugleich `judgedUpTo` und `struck`.
- Phase 1: `RoundRules` bekam `hasRoomBeside(int)` und `spawnPauseFrom(Randomness)`,
  damit die Regel zum Takt bei den Regeln liegt.
- Phase 1: Für die Fälle „kein neunter Zombie“ und „neue Wartezeit bei voller Zahl“
  nutzt `RoundTest` eine stehende Horde (`Round.under` mit Arcade-Regeln, aber
  `ZombieKind.tutorial()`), damit nach 21 s keine Bisse dazwischenkommen.
- Phase 1: `PlayGameTest` brauchte keine Änderung. Die Tests lösen Frames nur in groben
  Abständen aus, nachrückende Zombies verändern die Erwartungen dort nicht.
- Phase 2: Die Schutzkegel-Fälle in `RoundTest` laufen über `Round.under` mit
  Arcade-Regeln und einer festen Wartezeit (0 s, 0,5 s oder 1 s). So kommt der zweite
  Zombie genau so viel später an, wie der Fall verlangt. Die Richtung steuert
  `FixedRandomness.settleOn`.
- Phase 2: `BiteShield` bekam zusätzlich `hasLapsedBy(Moment)`, damit die Runde
  abgelaufene Kegel verwerfen kann.
- Phase 2: Der Schubs-Sound steht unter TODO in `docs/notes.txt`. „Mehrere Zombies
  gleichzeitig“ bleibt offen, bis die Schrotflinte manuell geprüft ist.

## Verweise

- `docs/notes.txt`, Punkt „Mehrere Zombies gleichzeitig“
- `docs/design.md`, Abschnitte „Arcade“ und „Waffen → Schrotflinte“
- Plan LF-006: `docs/agents/plans/2026-12-23-arcade-level.md`
- Plan LF-007: `docs/agents/plans/2026-12-23-schrotflinte.md`
