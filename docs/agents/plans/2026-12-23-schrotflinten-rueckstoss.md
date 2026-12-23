---
date: 2026-12-23T18:37:26+00:00
git_commit: d67f7cc9232963e53abadd5ed056dd9b6e32b32a
branch: main
story: LF-014
topic: "Schubs-Klang zeitversetzt und Rückstoß der Schrotflinte"
tags: [plan, round, zombie, weapon, bullet, arena, sound]
status: in-progress
---

# PLAN: LF-014 — Schubs-Klang zeitversetzt und Rückstoß der Schrotflinte

Den Schubs-Klang hört man nicht, weil er gleichzeitig mit Biss (0,64 s) und Schmerzlaut (0,56 s) erklingt. Er wird deshalb 0,5 s später gespielt. Außerdem stößt ein Schrottreffer den Zombie zurück, so wie es in `docs/notes.txt` steht.

## Akzeptanzkriterien

- Der Schubs-Klang erklingt genau 0,5 s nach dem Wegschubsen an der Bissstelle. Stirbt der Spieler vorher, entfällt er. Während der Pause wartet er.
- Ein Schrottreffer, den der Zombie überlebt, stößt ihn 1,5 m vom Spieler weg, entlang der Linie vom Spieler zum Zombie.
- Der Rückstoß endet spätestens 0,5 m vor der Wand. Steht der Zombie schon dort, bleibt er stehen.
- Nach dem Rückstoß taumelt der Zombie 1 s lang: Er stöhnt, schlurft und läuft aber nicht. Ist eine längere Ruhe schon im Gang, wird sie nicht verkürzt.
- Die Ladung trifft jeden Zombie höchstens einmal.
- Der Körpereinschlag erklingt an der Stelle vor dem Rückstoß. Einen eigenen Klang für den Rückstoß gibt es nicht.
- Die Pistole stößt nicht zurück. Ein tödlicher Treffer stößt nicht zurück.

## Wesentliche Entscheidungen und Abwägungen

1. **Schubs-Klang über `Round.schedule`:** Der Klang läuft über die vorhandene Warteschlange.
   - Warum: Sie wird beim Tod geleert und hält in der Pause an.
   - Auswirkung: Der Schubs-Test prüft den Klang zum neuen Zeitpunkt.
2. **Der Rückstoß ist ein Wert der Waffe:** `WeaponKind.knockback()` liefert 0 m für die Pistole und 1,5 m für die Schrotflinte.
   - Warum: Alle Waffenwerte stehen in `WeaponKind`.
   - Auswirkung: `Round.strike` stößt nur zurück, wenn der Zombie noch lebt und der Wert größer als 0 ist.
3. **`Arena` kennt die Wandgrenze:** Eine neue Methode `Arena.pushedAway(from, target, push)` nutzt den Wandabstand von `edgeSpotFacing`.
   - Warum: Ohne Grenze landet ein Zombie hinter der Wand, und `Bullet.isAimedPastWall` macht ihn untreffbar.
   - Auswirkung: Die Methode bekommt eigene Tests in `ArenaTest`.
4. **Das Taumeln steckt im Zombie:** `Zombie.stagger(landing, now)` setzt die neue Stelle. Die Ruhe endet zum späteren von zwei Zeitpunkten: dem bisherigen Ende oder `now + 1 s`. Danach beginnen Lauf- und Schritttakt neu, wie nach einem Biss.
   - Warum: Ruhe und Schlurftakt gehören schon heute dem Zombie.
   - Auswirkung: Die Tests stehen in `ZombieTest`.
5. **Keine Doppeltreffer:** `Bullet` merkt sich, welche Zombies getroffen wurden, und nicht mehr nur das Flag `struck`.
   - Warum: Allein mit `judgedUpTo` würde ein zurückgestoßener Zombie ein zweites Mal gewertet.
   - Auswirkung: `isDueToJudge` schließt die getroffenen Zombies aus, und `bringsWallImpact` prüft, ob die Liste leer ist.

## Ausgangslage

- `Round.suffer` liefert `ZOMBIE_SHOVE` sofort, wenn ein Zombie in den Schutzkegel kommt (bis 1 s nach dem Biss) (`Round.java:141`).
- `Round.strike` zieht Schaden ab und ändert die Position nicht (`Round.java:240`).
- Der Rückstoß nach einem Biss (`Zombie.bite`, 3 m) achtet nicht auf die Wand. Daran ändert dieser Plan nichts.

## Umsetzung

### Phase 1: Schubs-Klang 0,5 s später

Abhängigkeiten: keine

**Aufgaben**:
- [x] `Round`: neue Konstante `SHOVE_DELAY = new Milliseconds(500)`. `suffer` ruft im geschützten Fall `schedule(SoundCue.at(ZOMBIE_SHOVE, bite.spot()), now.plus(SHOVE_DELAY))` auf und gibt `List.of()` zurück.
- [x] `RoundTest.a_zombie_from_the_same_direction_right_after_a_bite_is_shoved_away` zuerst anpassen: Im Schubs-Frame erklingt kein `ZOMBIE_SHOVE`, nach genau 500 ms erklingt er an `BITE_SPOT`. `allSatisfy(... RECOILED)` muss die Zeit nach dem Schubs-Klang prüfen.
- [x] Neuer Test: Stirbt der Spieler, bevor die 500 ms um sind, erklingt `ZOMBIE_SHOVE` nicht.
- [x] `docs/design.md`, Abschnitt „Biss und Tod“: „Es erklingt nichts … steht in `docs/notes.txt`“ durch „`enemies/zombie/shove.wav` erklingt 0,5 s später an der Bissstelle, damit er nicht von Biss und Schmerzlaut überdeckt wird“ ersetzen.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.

**Manuelle Verifikation**:
- [ ] Im Arcade zwei Zombies aus derselben Richtung herankommen lassen: Nach Biss und Schmerzlaut ist das Schubsen deutlich zu hören.

### Phase 2: Rückstoß der Schrotflinte mit Taumeln

Abhängigkeiten: keine

**Aufgaben**:
- [x] `WeaponKindTest` zuerst, dann `WeaponKind.knockback()`: Pistole `new Distance(0)`, Schrotflinte `new Distance(1.5)`.
- [x] `ArenaTest` zuerst, dann `Arena.pushedAway(Position from, Position target, Distance push)`. Die Methode schiebt `target` auf der Linie vom Spieler weg, und zwar höchstens bis `edgeSpotFacing(from, from.bearingTo(target))`. Näher heran schiebt sie nie. Testfälle: in der Mitte volle 1,5 m, 1 m vor der Wand nur 0,5 m, 0,5 m vor der Wand unverändert, schräg zur Ecke.
- [x] `ZombieTest` zuerst, dann `Zombie.stagger(Position landing, Moment now)` mit `STAGGER = new Milliseconds(1000)`. Für `restingUntil` gilt das spätere von bisher und `now + STAGGER`, `lastMoved` und `nextStep` werden auf `restingUntil` gesetzt. Testfälle: neue Stelle, 1 s kein Schlurfen und kein Laufen, Stöhnen geht weiter, nach einem Biss bleibt die Ruhe bei 2 s.
- [x] `BulletTest` zuerst, dann `Bullet` umbauen: `boolean struck` wird zu `List<Zombie> struck`. `isDueToJudge(Zombie target, Moment now)` schließt Zombies in `struck` aus. `afterStriking(Zombie target)` hängt den Zombie an. `bringsWallImpact()` ist `struck.isEmpty()`. Die Aufrufer in `Round` werden angepasst.
- [x] `RoundTest` zuerst, dann `Round.strike`: Lebt der Zombie nach dem Treffer noch und ist `weapon.knockback()` größer als 0, folgt `target.stagger(rules.arena().pushedAway(player, target.position(), weapon.knockback()), now)`. Der Einschlag-Cue bleibt an der Stelle vor dem Rückstoß.
- [x] Neue `RoundTest`-Fälle: Ein Schrottreffer im Arcade stößt um 1,5 m zurück, und das nächste Stöhnen kommt von der neuen Stelle. Die Ladung trifft einen zurückgestoßenen Zombie nur einmal (Schaden 3, ein `BODY_IMPACT`). Ein Pistolentreffer stößt nicht zurück. Bestehende Schrotflinten-Tests, die mit festen Positionen rechnen, werden angepasst.
- [x] `docs/design.md`, Abschnitt „Schrotflinte“: Rückstoß, Wandgrenze, Taumeln und „jeden Zombie nur einmal“ ergänzen. In der Wertetabelle kommt die Zeile „Rückstoß | – | 1,5 m, dann 1 s Taumeln“ dazu.
- [x] `docs/notes.txt`: „Shotgun-Schuss stößt den Zombie um 1,5 m zurück.“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, auch der Architekturtest.
- [x] `gradlew check -x test` läuft grün.

**Manuelle Verifikation**:
- [ ] Im Arcade einen Zombie auf mittlere Entfernung mit der Schrotflinte treffen: Nach dem Einschlag schlurft er kurz nicht, und danach klingt er weiter entfernt.

### Phase 3: Schubsen nur beim Biss, 2 s Bissschutz

Abhängigkeiten: Phase 1. Ergebnis der Rückmeldung zum Test: Der Schutzkegel um den Beißer
war nur 1 s offen, deshalb wurde kaum geschubst.

Neue Regel:
- Ein Biss kostet wie bisher ein Leben. Danach beißt 2 s lang kein Zombie, aus keiner
  Richtung. Wer in dieser Zeit die Beißweite erreicht, bleibt dort und beißt danach.
- Geschubst wird nur bei einem Biss, und zwar der Beißer und jeder Zombie, der höchstens
  1,5 m entfernt ist und höchstens 60° neben der Richtung des Beißers steht. Alle werden
  3 m zurückgestoßen und ruhen 2 s.
- Der Schubs-Klang erklingt je Biss einmal, 0,5 s später an der Bissstelle. Beim
  tödlichen Biss entfällt er.

**Aufgaben**:
- [x] `ShoveZoneTest` zuerst, dann `ShoveZone` (ersetzt `BiteShield`): Spielerposition,
  Richtung des Beißers, `reaches(Position)` bis 1,5 m und ±60°.
- [x] `ZombieTest` zuerst, dann `Zombie`: `closeInOn` meldet den `Bite`, stößt aber nicht
  mehr selbst zurück. Ein Zombie in Beißweite bleibt stehen und meldet den Biss erneut.
  Neue Methode `recoilFrom(Position prey, Moment now)`: 3 m zurück, 2 s Ruhe.
- [x] `RoundTest` zuerst, dann `Round`: Bissschutz 2 s rundum, Schubsen im `ShoveZone`,
  Schubs-Klang je Biss. Die Schildtests werden ersetzt.
- [x] `docs/design.md`, Abschnitt „Biss und Tod“, auf die neue Regel umschreiben.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, auch der Architekturtest.
- [x] `gradlew check -x test` läuft grün.

**Manuelle Verifikation**:
- [ ] Nach jedem Biss ist 0,5 s später das Schubsen zu hören.
- [ ] Zwei Zombies dicht hintereinander: Der zweite wird mit dem ersten weggeschubst.
- [ ] Ein Zombie von der Seite kurz nach einem Biss wartet und beißt erst nach 2 s.

## Verweise

- `docs/agents/plans/2026-12-23-zombie-horde.md` (Schutzkegel, LF-010)
- `docs/agents/plans/2026-12-23-klang-feinschliff.md` (Schubs-Klang, LF-012)
- `docs/agents/plans/2026-12-23-schrotflinte.md` (LF-007)
