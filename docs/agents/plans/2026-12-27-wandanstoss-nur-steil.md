---
date: 2026-12-27T19:17:29+00:00
git_commit: 8cd6e2b801fee348126c29e9b53898fb9fb08839
branch: main
story: LF-030
topic: "Wandanstoß nur bei steilem Auflaufen (±45°)"
tags: [plan, story, arena, round, sound, walking, wall-bump]
status: ready
---

# PLAN: LF-030 — Wandanstoß nur bei steilem Auflaufen

Der Anstoß-Sound (`Sound.WALL_BUMP`) kommt beim Laufen zu oft: Schon ein winziger,
gekappter Querschritt beim Entlanggleiten an einer Wand löst ihn aus. Künftig erklingt er
nur, wenn der Spieler höchstens 45° von der Wandsenkrechten abweichend gegen die Wand
läuft. Flachere Winkel bleiben still. Grundlage ist das Gespräch vom 27.12.2026.

## Akzeptanzkriterien

- Läuft der Spieler mit höchstens 45° Abweichung von der Wandsenkrechten gegen eine Wand,
  erklingt beim ersten Kontakt einmal `WALL_BUMP` (samt 30 ms Vibration auf Android).
  Genau 45° zählt als Anstoß.
- Flachere Winkel als 45° lösen keinen Ton aus; der Spieler gleitet still an der Wand
  entlang.
- In einer Ecke, in der beide Bewegungsanteile gekappt werden, erklingt der Anstoß immer.
- Dreht sich der Spieler beim Gehen an der Wand von flach auf steil ein, kommt kein
  sofortiger Knall, aber ab dem nächsten Schritt der Anstoß im Takt. Drehen im Stehen
  ergibt keinen Ton.
- Solange der Spieler weiter steil gegen die Wand geht, erklingt zu jedem Schritt
  (alle 500 ms) zusätzlich ein Anstoß. Fällt die erste Berührung auf einen Schritt,
  erklingt nur ein Anstoß.
- Ein Frame ohne Kappung, Stehenbleiben und erneutes Loslaufen machen die nächste
  Berührung wieder neu.
- Der Anstoß weggestoßener Gegner (`Round.scheduleWallBumpAfter`) bleibt unverändert.

## Wesentliche Entscheidungen und Abwägungen

1. **Winkel aus der gewollten Bewegung:** `Arena.moveKeepingClear` prüft, ob ein
   gekappter Anteil mindestens so groß ist wie der jeweils andere Anteil der gewollten
   Bewegung.
   - Warum: Die Kappung je Achse gibt es schon. Alle Wände sind achsparallel, daher
     entspricht `|gekappter Anteil| >= |anderer Anteil|` genau der Grenze von ±45° zur
     Wandsenkrechten.
   - Auswirkung: `Stride` bekommt `headOn` neben `blocked`. Die Entscheidung liegt in der
     Domäne, die Infrastruktur bleibt unberührt.
2. **Merker zählt jede Berührung, Wiederholung im Schritttakt:**
   `leaningOnWall = stride.blocked()` bleibt. Ein Anstoß erklingt bei
   `stride.headOn() && (stepDue || !leaningOnWall)`.
   - Warum: Die erste steile Berührung soll sofort knallen, weiteres Drücken im
     Schritttakt, zusätzlich zum Schritt (Nachtrag nach dem ersten Test des Nutzers).
     Eindrehen beim Gehen löst keinen sofortigen Knall aus.
   - Auswirkung: Wer flach an die Wand kommt und eindreht, hört den Anstoß erst mit dem
     nächsten Schritt.
3. **Ein Frame Abstand genügt:** keine Hysterese.
   - Warum: Die 45°-Regel nimmt bereits den Großteil der überflüssigen Anstöße weg.
   - Auswirkung: `StoryRoundTest.the_bump_sounds_again_after_a_frame_off_the_wall`
     bleibt unverändert gültig.

## Ausgangslage

```
Round.walk                                         Round.java:223
  └─ Arena.walk(player, Blickrichtung, Strecke)    Arena.java:225
       └─ moveKeepingClear                         Arena.java:302
            1. Ost-West-Anteil kappen (0,1 m Abstand)
            2. Nord-Süd-Anteil kappen
            blocked = irgendein Anteil gekappt
  └─ blocked && !leaningOnWall → WALL_BUMP         Round.java:236
     leaningOnWall = blocked                       Round.java:239
```

`Stride` ist `record Stride(Position reached, boolean blocked)` mit der Fabrik
`standingAt`. `blocked` nutzen außerdem `Arena.shoved` und `Round.scheduleWallBumpAfter`
für weggestoßene Gegner.

## Zielbild

```
moveKeepingClear
  rightCapped = Ost-West-Anteil gekappt
  aheadCapped = Nord-Süd-Anteil gekappt
  blocked = rightCapped || aheadCapped
  headOn  = (rightCapped && |rightward| >= |ahead|)
         || (aheadCapped && |ahead| >= |rightward|)

Round.walk
  stride.headOn() && (stepDue || !leaningOnWall) → WALL_BUMP
  leaningOnWall = stride.blocked()
```

Die Winkelgrenze, bezogen auf die Wandsenkrechte:

```
            Wand
  ═══════════════════════
     \    |    /
      \   |   /      innerhalb ±45° → Anstoß
       \  |  /
  ------\ | /------  flacher → still entlanggleiten
         \|/
          ●  Spieler
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Stride.java` - neues Feld `headOn`
    - `Stride(Position reached, boolean blocked, boolean headOn)`
    - `standingAt` - liefert `headOn = false`
  - `Arena.java` - `moveKeepingClear` ermittelt die Kappung je Achse und daraus `headOn`
  - `Round.java` - `walk` verlangt `stride.headOn()` für den Anstoß
- `src/test/java/lurkingfear/game/domain`
  - `ArenaTest.java` - neue Fälle zu `headOn`
  - `StoryRoundTest.java` - neue Fälle zum Anstoß beim Laufen
- `docs/design.md` - Abschnitt „Laufen“, Punkt „Anstoß“

Alle Stellen, die `new Stride(` aufrufen, passt die Umsetzung an; der Compiler zeigt sie.

## Umsetzung

Abhängigkeiten: keine

Der Anstoß erklingt nur noch beim steilen Auflaufen auf eine Wand.

**Aufgaben**:
- [x] `ArenaTest`: fehlschlagende Fälle für `headOn` schreiben
  - frontal gegen die Wand (`walking_stops_a_tenth_of_a_meter_before_a_wall...` um
    `headOn` ergänzen): `headOn` wahr
  - schräg im Gang (`walking_slanted_in_the_corridor_slides_along_the_wall`, 20°):
    `blocked` wahr, `headOn` falsch
  - genau 45° gegen eine gerade Wand: `headOn` wahr
  - in eine Ecke, beide Anteile gekappt: `headOn` wahr
  - frei im Raum: `headOn` falsch
- [x] `Stride` um `headOn` erweitern, `standingAt` liefert `false`
- [x] `Arena.moveKeepingClear`: Kappung je Achse ermitteln, `blocked` und `headOn` daraus
  bilden

  ```java
  boolean rightCapped = Math.abs(start.rightMeters() + rightward - reachedRight) > MEASURING_TOLERANCE_METERS;
  boolean aheadCapped = Math.abs(start.aheadMeters() + ahead - reachedAhead) > MEASURING_TOLERANCE_METERS;
  boolean headOn =
      (rightCapped && Math.abs(rightward) >= Math.abs(ahead))
          || (aheadCapped && Math.abs(ahead) >= Math.abs(rightward));
  return new Stride(new Position(reachedRight, reachedAhead), rightCapped || aheadCapped, headOn);
  ```

  Exakt 45° liefert über `sin`/`cos` zwei fast, aber nicht genau gleiche Anteile. Den
  Vergleich deshalb mit `MEASURING_TOLERANCE_METERS` abfedern, wenn der Test für 45° sonst
  rot bleibt, also etwa `Math.abs(rightward) >= Math.abs(ahead) - MEASURING_TOLERANCE_METERS`.
- [x] `StoryRoundTest`: fehlschlagende Fälle schreiben
  - flach an eine Wand laufen und daran entlanggleiten: kein `WALL_BUMP`
  - flach an der Wand, dann steil eindrehen, ohne sich zu lösen: kein `WALL_BUMP`
  - steil, aber nicht frontal (etwa 30° Abweichung) gegen die Wand: genau ein `WALL_BUMP`
  - die bestehenden Tests `bumping_into_a_wall_sounds_once...`,
    `the_bump_sounds_again_after_a_frame_off_the_wall` und
    `the_bump_sounds_again_after_walking_anew` bleiben unverändert grün
- [x] `Round.walk`: Bedingung auf `stride.headOn() && !leaningOnWall` ändern,
  `leaningOnWall = stride.blocked()` beibehalten
- [x] `docs/design.md`, Abschnitt „Laufen“, Punkt „Anstoß“: Er erklingt, wenn die Bewegung
  neu gekappt wird und der Spieler dabei höchstens 45° von der Wandsenkrechten abweicht
  (in Ecken immer). Flaches Auflaufen und Eindrehen an der Wand bleiben still.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `ArenaTest` und `StoryRoundTest` laufen grün
- [x] Bestehende Anstoßtests in `RoundTest` (Gegner gegen die Wand) und `StoryRoundTest`
  laufen unverändert grün
- [x] `gradlew test` läuft durch
- [x] `gradlew build` läuft durch (Spotless, Architekturtest, TeaVM)

**Manuelle Verifikation**:
- [ ] Im Storymodus schräg und flach durch den Gang laufen: kein Anstoß-Sound
- [ ] Frontal und leicht schräg gegen eine Wand laufen und weiterdrücken: sofort ein Anstoß,
  dann einer zu jedem Schritt
- [ ] Flach an der Wand entlanggleiten und dann im Gehen eindrehen: Anstoß ab dem nächsten
  Schritt; im Stehen drehen: kein Ton

## Notizen zur Umsetzung

- Nachtrag nach dem ersten manuellen Test: Ein einziger Anstoß beim Dauerdrücken war zu
  wenig. Er wiederholt sich jetzt mit jedem Schritt (`Round.walk`, `stepDue`). Die Tests
  `pressing_head_on_against_a_wall_bumps_with_every_step`,
  `a_first_contact_on_a_step_bumps_only_once`,
  `a_first_contact_between_steps_bumps_at_once` und
  `turning_towards_the_wall_while_sliding_along_it_bumps_from_the_next_step_on` halten das
  fest.

- Der 45°-Fall nach Westen startet bei (2,5 | 2), weil man von (1,5 | 2) aus in den offenen
  Gang läuft und gar nicht anstößt.
- Der Vergleich der Anteile ist mit `MEASURING_TOLERANCE_METERS` abgefedert
  (`Arena.atLeastAsLarge`), damit genau 45° sicher als Anstoß zählt.

## Verweise

- `docs/design.md`, Abschnitt „Laufen“
- `src/main/java/lurkingfear/game/domain/Arena.java:225` (`walk`), `:302` (`moveKeepingClear`)
- `src/main/java/lurkingfear/game/domain/Round.java:223` (`walk`)
