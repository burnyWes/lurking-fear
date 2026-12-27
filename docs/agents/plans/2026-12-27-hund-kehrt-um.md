---
date: 2026-12-27T08:43:21+00:00
git_commit: deec9f5c79455570421c689d2d1e8b6fd5c0da9c
branch: main
story: LF-027
topic: "Hund kehrt beim Kreisen gelegentlich um"
tags: [plan, enemy, dog, orbit, sound]
status: ready
---

# PLAN: LF-027 — Hund kehrt beim Kreisen gelegentlich um

Der Zombiehund kreist bisher immer in eine Richtung. Künftig kehrt er bei etwa jeder
vierten Kreisbahn einmal um. Er wird dadurch schwerer vorherzusagen, und man hört es an
einem Knurren. Grundlage ist der Punkt „Hund: gelegentlicher Richtungswechsel beim
Kreisen (in LF-023 ausgeklammert)“ unter TODO in `docs/notes.txt`, präzisiert im
Gespräch vom 27.12.2026. Die Gradzahlen aus der älteren Notiz unter „Gegner > Dog“
gelten nicht.

## Akzeptanzkriterien

- Jede neu gewürfelte Kreisbahn entscheidet mit 25 % Wahrscheinlichkeit, ob der Hund auf
  ihr umkehrt. Das gilt für alle drei Stellen, an denen gewürfelt wird: beim Erscheinen,
  beim Vorbeisprung nach dem Biss und nach einem Treffer im Angriffssprung.
- Kehrt er um, kreist er zuerst 0° bis 100° (gleichverteilt) in die gewürfelte Richtung.
  Dann kehrt er auf derselben Bahn um und kreist seine volle gewürfelte Weite (100° bis
  400°) in die Gegenrichtung. Danach greift er an.
- Kehrt er nicht um, verhält er sich genau wie bisher.
- Pro Kreisbahn kehrt er höchstens einmal um.
- Im Moment des Umkehrens knurrt er sofort an seiner Position, eine der drei
  Knurr-Varianten (`Sound.DOG_GROWLS`, im niedlichen Modus das Welpen-Grummeln). Danach
  beginnt der normale Knurr-Takt neu (1,5 bis 3 s bis zum nächsten Knurren).
- Wird er vor dem Umkehren getroffen und ist benommen, läuft er danach zurück auf seinen
  Radius, kreist weiter, und das Umkehren steht noch aus. Wird er nach dem Umkehren
  getroffen, kreist er nur den Rest seiner Weite in der neuen Richtung.
- Ein Treffer im Angriffssprung würfelt wie bisher eine neue Kreisbahn, samt neuer
  Umkehr-Entscheidung.

## Wesentliche Entscheidungen und Abwägungen

1. **Das Umkehren gehört zur Kreisbahn:** `Orbit` erhält das Feld
   `OptionalDouble degreesBeforeTurnaround`.
   - Warum: Alle drei Stellen würfeln über `Orbit.random`. So gilt das Umkehren
     überall, ohne Sonderfall im `Dog`. Weil die Bahn bei Benommenheit erhalten bleibt,
     ergibt sich das gewünschte Verhalten nach Treffern von selbst.
   - Auswirkung: Solange ein Umkehren aussteht, verbraucht `advancedBy` zuerst diese
     Grade. `degreesLeft` bleibt während dieser Zeit unverändert und ist die volle Weite
     nach dem Umkehren.
2. **Umkehren nur bei Würfelwerten ab 0,75:** Reihenfolge der Würfe in `Orbit.random`:
   Radius, Richtung, Weite, Umkehrchance, und nur beim Umkehren die 0° bis 100°.
   - Warum: `FixedRandomness(0)` kehrt dann nie um, die bestehenden `DogTest`-Fälle
     bleiben unverändert gültig.
   - Auswirkung: `OrbitTest` mit Würfelwert 1 kehrt künftig nach 100° um und wird um
     diese Erwartung ergänzt.
3. **Wendepunkt beendet den Schritt:** `Dog.circle` läuft höchstens bis zum Wendepunkt,
   dreht dort die Bahn um und verwirft den Rest des Schritts in diesem Frame.
   - Warum: einfacher Code. Der Verlust beträgt höchstens einen Frame (etwa 16 ms) und
     ist nicht hörbar.
4. **Knurren als fälliges Signal:** Feld `growlDue` analog zu `barkDue`, ausgegeben in
   `Dog.soundsDue`.
   - Warum: gleiches Muster wie das Bellen beim Absprung.
   - Auswirkung: Keine neuen Klänge, keine Änderungen an `Sound`, `SoundFiles`, `Mood`.

## Ausgangslage

```
Annähern ──▶ Angriffssprung (2 m) ──▶ Biss ──▶ Vorbeisprung (2 m hinter dir)
   ▲                                                 │
   │                                                 ▼
   └──── Kreisen ◀──── Kreisbahn erreichen (3–5 m) ◀─ Weglaufen
```

- `Orbit.random` (`src/main/java/lurkingfear/game/domain/Orbit.java:17`) würfelt
  Radius, Richtung und Weite.
- `Dog.circle` (`src/main/java/lurkingfear/game/domain/Dog.java:309`) bewegt den Hund
  auf der Bahn und wechselt nach verbrauchter Weite zu `APPROACHING`.
- `Orbit.random` wird aufgerufen im Konstruktor von `Dog`, in `Dog.passBy` und in
  `Dog.phaseResumedAfterDaze` (Fall `LEAPING`).
- Bei Benommenheit in `CIRCLING` bleibt die Bahn erhalten. Nach `REACHING_ORBIT` kreist
  er den Rest zu Ende.

## Zielbild

```
Kreisen ohne Umkehren (75 %):
  ──────── 100° bis 400° in eine Richtung ────────▶ Annähern

Kreisen mit Umkehren (25 %):
  ── 0° bis 100° ──▶ Umkehren + Knurren
                     ◀──────── volle Weite 100° bis 400° zurück ──── ▶ Annähern
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Orbit.java` - Umkehren als Teil der Bahn
    - `Orbit` - neue Komponente `OptionalDouble degreesBeforeTurnaround`, Validierung
      (nicht negativ)
    - `random` - würfelt Umkehrchance (ab 0,75) und 0° bis 100°
    - `advancedBy` - verbraucht zuerst die Grade bis zum Umkehren
    - `isTurnaroundDue` - Umkehren steht aus und die Grade davor sind aufgebraucht
    - `turnedAround` - Gegenrichtung, ohne ausstehendes Umkehren, volle Weite
    - `degreesUntilNextStop` - Grade bis zum Wendepunkt, sonst `degreesLeft`
  - `Dog.java` - Umkehren beim Kreisen
    - `circle` - läuft bis `degreesUntilNextStop`, kehrt am Wendepunkt um, setzt
      `growlDue`
    - `soundsDue` - gibt bei `growlDue` sofort ein Knurren aus und setzt `nextGrowl` neu
- `src/test/java/lurkingfear/game/domain`
  - `OrbitTest.java` - neue Fälle für Würfeln und Umkehren
  - `DogTest.java` - neue Fälle für Umkehren, Knurren und Benommenheit
- `docs/design.md` - Abschnitt „Zombiehund“, Punkt `CIRCLING`
- `docs/notes.txt` - Eintrag „Hund: gelegentlicher Richtungswechsel“ auf `x`, nach DONE

Bestehende Konstruktoraufrufe `new Orbit(radius, direction, degrees)` bekommen
`OptionalDouble.empty()` als viertes Argument.

## Umsetzung

Abhängigkeiten: keine

Test-getrieben: erst der fehlschlagende Test, dann der Code.

**Aufgaben**:
- [x] `OrbitTest`: Würfelwert 0 ergibt keine ausstehende Umkehr
  (`degreesBeforeTurnaround` leer).
- [x] `OrbitTest`: Würfelwert 1 ergibt Radius 5 m, rechtsherum, 400° Weite und Umkehr
  nach 100°.
- [x] `OrbitTest`: Würfelwert knapp unter 0,75 kehrt nicht um, Würfelwert 0,75 kehrt
  nach 75° um.
- [x] `OrbitTest`: `advancedBy` verbraucht bei ausstehender Umkehr erst deren Grade,
  `degreesLeft` bleibt unverändert, `isTurnaroundDue` wird wahr, `isComplete` bleibt
  falsch.
- [x] `OrbitTest`: `turnedAround` kehrt die Richtung, hat keine ausstehende Umkehr mehr
  und behält die volle Weite.
- [x] `OrbitTest`: lehnt negative Grade bis zum Umkehren ab.
- [x] `Orbit` entsprechend umsetzen.
  ```java
  public record Orbit(
      Distance radius, Turn direction, double degreesLeft,
      OptionalDouble degreesBeforeTurnaround) { ... }
  ```
- [x] `DogTest`: Mit `FixedRandomness(0.8)` erreicht der Hund seine erste Bahn, kreist
  80° rechtsherum, kehrt um, kreist 340° linksherum und greift dann an. Endpeilung und
  Kreisdauer prüfen.
- [x] `DogTest`: Beim Umkehren liefert `soundsDue` sofort ein Knurren an der Position des
  Hundes, auch wenn der normale Knurr-Takt noch nicht fällig ist.
- [x] `DogTest`: Ein Hund, der vor dem Umkehren benommen wird, kehrt nach Rückkehr auf
  seinen Radius noch um.
- [x] `DogTest`: Ein Hund, der nach dem Umkehren benommen wird, kehrt nicht erneut um.
- [x] `Dog.circle` und `Dog.soundsDue` umsetzen.
- [x] `docs/design.md`: Punkt `CIRCLING` im Abschnitt „Zombiehund“ um das Umkehren
  ergänzen (25 %, 0° bis 100°, volle Weite zurück, Knurren).
- [x] `docs/notes.txt`: „Hund: gelegentlicher Richtungswechsel beim Kreisen“ auf `x`
  setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] Neue Fälle in `OrbitTest` und `DogTest` laufen grün.
- [x] Bestehende Fälle in `DogTest`, `RoundTest` und `AimAssistTest` bleiben unverändert
  grün.
- [x] `gradlew build` läuft durch (Tests, Lint, Architekturtest).

**Manuelle Verifikation**:
- [ ] Im Arcade-Modus mit einem Hund im Spiel ist gelegentlich ein Knurren zu hören,
  nach dem der Hund in die Gegenrichtung kreist. Die Richtung der Pfotenschritte
  wechselt hörbar.
- [ ] Ohne Umkehren kreist und greift der Hund an wie bisher.

## Notizen zur Umsetzung

## Verweise

- `docs/agents/plans/2026-12-25-zombiehund.md` (LF-023)
- `docs/design.md`, Abschnitt „Zombiehund“
- `docs/notes.txt`, TODO „Hund: gelegentlicher Richtungswechsel beim Kreisen“
