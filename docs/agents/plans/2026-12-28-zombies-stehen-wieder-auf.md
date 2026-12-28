---
date: 2026-12-28T10:43:32+00:00
git_commit: fa07e13debbf7b4930255940b4159c5405f99346
branch: main
story: LF-036
topic: "Zombies stehen wieder auf"
tags: [plan, zombie, zombie-kind, round, round-rules, kills, sounds, story, random-mode]
status: ready
---

# PLAN: LF-036 — Zombies stehen wieder auf

Im Story- und im Zufallsmodus kann ein erschossener Zombie nach einer Weile wieder
aufstehen. Er stöhnt, wartet kurz und jagt den Spieler erneut. Zuerst wird mit
Testwerten gebaut (100 %, genau 10 Sekunden), nach dem Handytest werden die
endgültigen Werte gesetzt (30 %, 10 Sekunden bis 2 Minuten).

Grundlage ist das Gespräch vom 28.12.2026.

## Akzeptanzkriterien

- Zombies stehen nur im Story- und im Zufallsmodus wieder auf. Tutorial und Arcade
  bleiben unverändert.
- Ein kritisch getöteter Zombie steht nie wieder auf. Kritisch ist jeder Treffer mit
  `ShotOutcome.CRITICAL`, also der Kopfschuss mit der Pistole und die Schrotflinte aus
  weniger als 1 Meter.
- Ein Zombie steht höchstens 2-mal auf.
- Bei jedem Aufstehen bekommt er neu gewürfelte 1–4 Lebenspunkte, also 1–4
  Pistolentreffer.
- Solange er liegt:
  - macht er keine Geräusche,
  - beißt er nicht,
  - wird er beim Biss eines anderen nicht weggestoßen,
  - fliegen Kugeln über ihn hinweg,
  - ignoriert ihn die Zielhilfe.
- Ablauf beim Aufstehen, gemessen ab dem Aufstehtermin:
  - 0 s: Aufstehklang `ZOMBIE_RISE` an seiner Stelle
  - 0,75 s: ein Stöhnen
  - 2 s: er läuft los, mit dem ersten Schlurfschritt
  - danach stöhnt er wie gewohnt alle 2–5 s
- Ein aufgestandener Zombie jagt den Spieler sofort, auch ohne Sichtkontakt.
- Ein Kill zählt erst, wenn der Zombie endgültig liegen bleibt. Wer bei Rundenende noch
  auf das Aufstehen wartet, zählt nicht als Kill.
- Todesschrei und Hinfallgeräusch klingen bei jedem Umfallen wie heute.
- `sounds/enemies/zombie/rise.wav` ist `fall.wav` rückwärts, auf genau 1 s gestreckt
  und dadurch tiefer.
- In der Stimmung „niedlich“ bleibt der Aufstehklang unverändert, so wie heute das
  Hinfallgeräusch. Das Stöhnen wird dort wie gewohnt zum Wiehern.
- Phase 1: Aufstehwahrscheinlichkeit 100 %, Wartezeit genau 10 Sekunden.
- Phase 2: Aufstehwahrscheinlichkeit 30 %, Wartezeit zufällig zwischen 10 Sekunden und
  2 Minuten.

## Wesentliche Entscheidungen und Abwägungen

1. **Kills zählen erst beim endgültigen Tod.**
   - Warum: Wunsch des Nutzers. „X von Y Zombies“ im Zufallsmodus kann so nie über Y
     steigen.
   - Auswirkung: Ein liegender Zombie mit Aufstehtermin bleibt in der Gegnerliste der
     Runde und wird erst beim endgültigen Tod begraben.
2. **Neues Value Object `ZombieRevival`, als `Optional` an `ZombieKind`.**
   - Warum: `ZombieKind` beschreibt schon heute, was einen Zombie ausmacht.
     `RoundRules.walkingToTheExit` setzt es für Story und Zufall. Tutorial und Arcade
     bekommen es nicht.
   - Auswirkung: Die Test- und Endwerte stehen an genau einer Stelle. Phase 2 ändert nur
     dort.
3. **Der Zombie verwaltet seinen Zustand selbst: stehend, liegend mit Aufstehtermin
   oder endgültig tot.**
   - Warum: Das Aufstehen ist eine Regel des Zombies, nicht der Runde.
   - Auswirkung: Die Entscheidung fällt beim tödlichen Treffer. Dafür bekommt
     `Enemy.take` zusätzlich `Moment now` und `Randomness randomness`. `Dog` nimmt die
     neuen Parameter entgegen und nutzt sie nicht.
4. **`isDead()` heißt künftig „endgültig tot“, neu ist `isDown()` für „liegt am
   Boden“.**
   - Warum: Die Runde braucht beide Fragen: Wer wird begraben? Wer zählt im Kampf mit?
   - Auswirkung: Treffer, Zielhilfe und Wegstoßen in `Round` beachten nur Gegner, die
     nicht `isDown()` sind.
5. **Die Aufstehklänge kommen aus `Zombie.soundsDue`, das Warten über `restingUntil`.**
   - Warum: So entstehen heute schon Stöhnen und Schritte. Die Ruhe nach dem Aufstehen
     nutzt die vorhandene Mechanik.
   - Auswirkung: `awake` bleibt beim Umfallen gesetzt, damit er sofort weiterjagt.
6. **Der Aufstehklang wird einmalig mit `ffmpeg` erzeugt und als Datei eingecheckt.**
   - Warum: Das ist einfacher als Rückwärtsspielen zur Laufzeit in Web Audio.
   - Auswirkung: `fall.wav` hat keinen Eintrag in `sounds/CREDITS.txt`. Deshalb braucht
     auch `rise.wav` keinen.

## Ausgangslage

Heute verläuft der tödliche Treffer so (`Round.strike`, `Round.java:466`):

```
Treffer → enemy.take(outcome, damage)
        → enemy.isDead()?
            ja → ZOMBIE_DEATH sofort
               → ZOMBIE_FALL nach 1 s (FALL_DELAY, geplant über schedule)
               → bury(): aus enemies und emitters entfernen, kills + 1,
                         Zielhilfe neu ausrichten, Rundenende oder nächster Spawn
```

- `Zombie` merkt sich `lifePoints`, `awake`, `restingUntil`, `nextMoan` und `nextStep`.
- `hunt()` bewegt den Zombie erst, wenn `awake` gesetzt ist und er nicht mehr ruht.
- `soundsDue()` liefert Stöhnen und Schlurfen. Bei `isDead()` liefert es nichts.
- `ZombieKind(pace, fewestHits, mostHits)` hat zwei Fabriken: `tutorial()` und
  `arcade()`. Story und Zufall nutzen `ZombieKind.arcade()` über
  `RoundRules.walkingToTheExit` (`RoundRules.java:85`).
- Die Pistole macht 1 Schaden, die Schrotflinte 3. `CRITICAL` setzt die Lebenspunkte
  sofort auf 0.

## Zielbild

Zustände eines Zombies:

```
            tödlicher Treffer
 STEHEND ─────────────────────────┐
    ▲                             ▼
    │                ┌── kritisch, oder schon 2-mal aufgestanden,
    │                │   oder kein ZombieRevival, oder Wurf ≥ Wahrscheinlichkeit
    │                │        → ENDGÜLTIG TOT (isDead, isDown)
    │                │
    │                └── sonst → LIEGEND (isDown, nicht isDead)
    │                             Aufstehtermin = jetzt + Wartezeit
    │                             Lebenspunkte danach schon gewürfelt (1–4)
    │   Aufstehtermin erreicht        │
    └─────────────────────────────────┘
        risings + 1, ruht bis Termin + 2 s
```

Zeitstrahl beim Aufstehen:

```
Termin+0 s   ZOMBIE_RISE           (soundsDue)
Termin+0,75 s Stöhnen               (nextMoan = Termin + 0,75 s)
Termin+2 s   Schlurfschritt, jagt  (restingUntil = Termin + 2 s, awake bleibt true)
```

`Round` beim Treffer:

```
strike → target.take(outcome, damage, now, randomness)
       → target.isDown()?
           ja → ZOMBIE_DEATH, ZOMBIE_FALL nach 1 s, aimNeedsSettling = true
                target.isDead()? ja → bury (kills + 1, ggf. Spawn oder Rundenende)
                                 nein → bleibt in enemies, steht später von selbst auf
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `ZombieRevival.java` - neu, Record mit `chance` (0..1), `shortestDelay`,
    `longestDelay`, `mostRisings`, `fewestHitsAfterRising`, `mostHitsAfterRising`.
    Validierung im kompakten Konstruktor.
    - `inTheMaze()` - Fabrik mit den Werten für Story und Zufall
    - `allowsRisingAfter(int risingsSoFar, ShotOutcome fatalShot, Randomness)` -
      kritisch → `false`; `risingsSoFar >= mostRisings` → `false`; sonst
      `randomness.fraction() < chance`
    - `delay(Randomness)` - nutzt `Randomness.durationBetween`
    - `lifePointsAfterRising(Randomness)` - nutzt `Randomness.wholeNumberBetween`
  - `ZombieKind.java` - neue Komponente `Optional<ZombieRevival> revival`.
    `tutorial()` und `arcade()` setzen `Optional.empty()`. Neu ist
    `withRevival(ZombieRevival)`.
  - `Zombie.java` - Zustand liegend mit Aufstehtermin, Zählung der Wiederauferstehungen,
    Aufstehklang und Stöhnen nach dem Aufstehen
    - `take(outcome, damage, now, randomness)` - beim Erreichen von 0 Lebenspunkten
      fällt die Entscheidung über `ZombieRevival`
    - `isDown()` und `isDead()` - neu geschnitten
    - `hunt()` - steht bei erreichtem Termin auf und ruht dann bis Termin + 2 s
    - `soundsDue()` - liegend still, am Aufstehtermin `ZOMBIE_RISE`
  - `Enemy.java` - `take` bekommt `Moment now, Randomness randomness`, neu ist
    `boolean isDown()`.
  - `Dog.java` - neue Signatur von `take`, `isDown()` liefert `isDead()`.
  - `Round.java` - `strike`, `targetsDueToJudge`, `enemiesInSight` und
    `shoveAwayAround` beachten nur stehende Gegner.
  - `RoundRules.java` - `walkingToTheExit` nutzt
    `ZombieKind.arcade().withRevival(ZombieRevival.inTheMaze())`.
  - `Sound.java` - neuer Eintrag `ZOMBIE_RISE`.
- `src/main/java/lurkingfear/game/infrastructure/audio`
  - `SoundFiles.java` - `ZOMBIE_RISE -> "enemies/zombie/rise.wav"`
  - `SoundMix.java` - `ZOMBIE_RISE` in dieselbe Gruppe wie `ZOMBIE_FALL`
    (`ZOMBIE_LANDING`)
- `src/main/webapp/sounds/enemies/zombie/rise.wav` - neu, erzeugt mit `ffmpeg`
- `Mood.cuteVoiceOf` bleibt unverändert, der `default`-Zweig gibt `ZOMBIE_RISE` durch.

Vorhandene Testhilfen: `FixedRandomness` (`settleOn`) und `SeededRandomness` in
`src/test/java/lurkingfear/game/domain`.

## Umsetzung

### Phase 1: Zombies stehen wieder auf (Testwerte)

Abhängigkeiten: keine

Das gesamte Verhalten entsteht mit den Testwerten `chance = 1.0` und einer festen
Wartezeit von 10 s (`shortestDelay = longestDelay = 10 000 ms`). Domäne und Runde
werden test-getrieben gebaut: erst der fehlschlagende Test, dann der Code.

**Aufgaben**:
- [x] `ZombieRevivalTest` schreiben, dann `ZombieRevival` anlegen:
  - [x] Die Validierung lehnt ungültige Werte ab: `chance` außerhalb 0..1,
    `longestDelay < shortestDelay`, `mostRisings < 0`, `fewestHitsAfterRising < 1`,
    `mostHitsAfterRising < fewestHitsAfterRising`.
  - [x] `CRITICAL` verhindert das Aufstehen immer.
  - [x] Nach `mostRisings` Wiederauferstehungen ist Schluss.
  - [x] Der Wurf `fraction() < chance` entscheidet.
  - [x] Die Lebenspunkte liegen zwischen 1 und 4.
  - [x] `inTheMaze()` liefert 100 %, 10 s, höchstens 2-mal, 1–4 Treffer.
- [x] `ZombieKind` um `Optional<ZombieRevival> revival` und `withRevival` erweitern und
  in `ZombieKindTest` abdecken. `tutorial()` und `arcade()` sind ohne Revival.
- [x] `Enemy.take` auf `take(ShotOutcome, Damage, Moment, Randomness)` umstellen und
  `boolean isDown()` ergänzen. Für `Dog` gilt `isDown() == isDead()`. Alle
  Aufrufer in Haupt- und Testcode anpassen (etwa 22 Stellen in den Tests).
- [x] `ZombieTest` um diese Fälle erweitern, dann `Zombie` umbauen:
  - [x] Ohne Revival ist ein Zombie bei 0 Lebenspunkten wie heute `isDead()` und
    `isDown()`.
  - [x] Mit Revival und einem nicht-kritischen tödlichen Treffer ist er `isDown()`,
    aber nicht `isDead()`.
  - [x] Ein kritischer Treffer heißt `isDead()`, auch mit Revival.
  - [x] Liegend liefern `hunt()` keinen Biss und keine Bewegung und `soundsDue()`
    nichts.
  - [x] Am Aufstehtermin liefert `soundsDue()` `ZOMBIE_RISE` an seiner Position und
    0,75 s später ein Stöhnen, vorher keines.
  - [x] Zwischen Termin und Termin + 2 s bewegt er sich nicht und schlurft nicht.
    Danach jagt er und schlurft.
  - [x] Er jagt auch, wenn der Spieler nicht in Sicht ist (`awake` bleibt gesetzt).
  - [x] Nach dem Aufstehen hat er die vorab gewürfelten 1–4 Lebenspunkte. Mit
    `FixedRandomness` lässt sich prüfen, dass genau so viele Pistolentreffer nötig
    sind.
  - [x] Nach dem 2. Aufstehen ist der nächste tödliche Treffer endgültig.
  - [x] `take` auf einen liegenden oder toten Zombie wirft `IllegalStateException`.
  - [x] `shoveAwayFrom` und `stagger` lassen einen liegenden Zombie unberührt. Die
    Runde ruft sie nicht auf, aber der Zombie schützt sich selbst.
- [x] `Round` umbauen, test-getrieben in `StoryRoundTest` und `RandomRoundTest`:
  - [x] Ein nicht-kritisch erschossener Story-Zombie spielt Todesschrei und
    Hinfallgeräusch, zählt aber nicht als Kill.
  - [x] Nach 10 s ist `ZOMBIE_RISE` zu hören.
  - [x] Ein kritisch erschossener Zombie zählt sofort als Kill und steht nicht auf.
  - [x] Ein Zombie, der zweimal aufgestanden ist, zählt beim dritten Tod als Kill.
  - [x] Kugeln fliegen über einen liegenden Zombie hinweg und treffen den Zombie
    dahinter.
  - [x] Die Zielhilfe meldet für einen liegenden Zombie nichts.
  - [x] Beißt ein anderer Zombie, wird der liegende nicht weggestoßen.
  - [x] Wird der Ausgang erreicht, während ein Zombie liegt, zählt er nicht in
    `statistics().kills()`.
  - [x] Tutorial und Arcade: Ein erschossener Zombie wird wie bisher sofort begraben
    (`RoundTest` bleibt grün).
- [x] Bestehende Story- und Zufallstests, die Zombies erschießen und Kills oder
  Rundenende erwarten, an das Aufstehen anpassen: die Treffer kritisch machen oder die
  Erwartung bewusst umstellen. Keine Tests löschen, um grün zu werden.
- [x] `RoundRules.walkingToTheExit` auf
  `ZombieKind.arcade().withRevival(ZombieRevival.inTheMaze())` umstellen und in
  `RoundRulesTest` absichern: Story und Zufall mit Revival, Tutorial und Arcade ohne.
- [x] `Sound.ZOMBIE_RISE` anlegen, in `SoundFiles.fileOf` auf
  `enemies/zombie/rise.wav` abbilden und in `SoundMix` der Gruppe `ZOMBIE_LANDING`
  zuordnen.
- [x] Klangdatei erzeugen (Mono, 48 kHz wie `fall.wav`):
  ```
  ffmpeg -i src/main/webapp/sounds/enemies/zombie/fall.wav \
    -af "areverse,asetrate=19924,aresample=48000" \
    src/main/webapp/sounds/enemies/zombie/rise.wav
  ```
- [x] Prüfen, dass `docs/notes.txt` keinen Eintrag hat, der durch diese Story erledigt
  ist. Wenn doch, auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `ZombieRevivalTest`, `ZombieKindTest`, `ZombieTest`, `StoryRoundTest`,
  `RandomRoundTest`, `RoundRulesTest` und `RoundTest` laufen grün.
- [x] `SoundFilesTest` läuft grün, die Datei für `ZOMBIE_RISE` existiert also.
- [x] `ffprobe` zeigt für `rise.wav` Mono, 48 000 Hz und eine Länge von genau 1 s
  (0,415 s / 0,415).
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün, Lint und Architekturtest eingeschlossen.
- [x] `gradlew build` läuft durch, die TeaVM-Übersetzung eingeschlossen.

**Manuelle Verifikation** (Handy, Story- oder Zufallsmodus):
- [x] Ein Zombie, der mit dem Körper erschossen wird, steht nach etwa 10 s wieder auf.
  Erst kommt der Aufstehklang, dann das Stöhnen, dann läuft er nach etwa 2 s los.
- [x] Der Aufstehklang ist gut erkennbar und wirkt wie ein schwerfälliges Aufrichten.
- [x] Der aufgestandene Zombie fällt nach 1–4 Pistolentreffern wieder um.
- [x] Nach dem zweiten Aufstehen bleibt er liegen.
- [x] Ein Kopfschuss lässt ihn sofort endgültig liegen.
- [x] Solange er liegt, gibt die Zielhilfe keinen Ton für ihn.
- [x] Ein aufgestandener Zombie findet den Spieler auch um Ecken herum.
- [x] Im Tutorial und in Arcade steht kein Zombie wieder auf.

Hier hält die Umsetzung an, bis der Nutzer die Testwerte freigibt.

### Phase 2: Endgültige Werte

Abhängigkeiten: Phase 1, und der Nutzer hat die manuelle Verifikation bestätigt.

`ZombieRevival.inTheMaze()` bekommt die endgültigen Werte.

**Aufgaben**:
- [x] `ZombieRevivalTest` auf die Endwerte umstellen: `inTheMaze()` liefert 30 %,
  10 s bis 120 s, höchstens 2-mal, 1–4 Treffer. Danach `inTheMaze()` anpassen.
- [x] Testfälle ergänzen: Mit `fraction() = 0.29` steht er auf, mit `0.3` nicht.
  Die Wartezeit liegt bei `fraction() = 0` bei 10 s und bei `fraction()` nahe 1 knapp
  unter 120 s.
- [x] Story- und Zufallstests aus Phase 1, die stillschweigend auf 100 % und genau 10 s
  bauen, auf eine gesteuerte Zufallsquelle (`FixedRandomness`) oder eigene
  `RoundRules` mit festem `ZombieRevival` umstellen.

**Automatisierte Verifikation**:
- [x] `ZombieRevivalTest`, `ZombieTest`, `StoryRoundTest` und `RandomRoundTest` laufen
  grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (Handy):
- [ ] Über mehrere Story- oder Zufallsrunden steht etwa jeder dritte mit dem Körper
  erschossene Zombie wieder auf, mit spürbar unterschiedlicher Wartezeit.

## Notizen zur Umsetzung

Hier während der Umsetzung Rückmeldungen, Probleme und Entscheidungen festhalten.

- Phase 1: Keine bestehenden Story- oder Zufallstests mussten angepasst werden. Sie
  erschießen ihre Zombies per Kopfschuss oder prüfen keine Kills.
- Phase 1: Der Zombie steht über `riseIfDue` in `hunt`, `soundsDue` und `take` auf, damit
  der Aufstehtermin nicht von der Reihenfolge der Aufrufe in `Round` abhängt.
- Phase 1: Der Eintrag „Zombies stehen wieder auf.“ in `docs/notes.txt` bleibt offen,
  bis Phase 2 abgeschlossen ist.
- Handytest Phase 1: Der Aufstehklang soll langsamer sein. Faktor von 0,75 auf 0,6
  gesenkt (`asetrate=28800`), Länge jetzt etwa 0,69 s.
- Handytest Phase 1: Aufstehklang auf genau 1 s gestreckt (`asetrate=19924`, also
  48 000 × 0,415), das Stöhnen kommt schon 0,75 s nach dem Aufstehtermin.
- Phase 2: `ZombieTest` und `StoryRoundTest` nutzen jetzt eine eigene feste Regel
  `ALWAYS_AFTER_TEN_SECONDS` statt `inTheMaze()`. Der Test in `RandomRoundTest` nutzt die
  echten Regeln mit `FixedRandomness(0)`: Der Wurf 0 liegt unter 30 %, die Wartezeit ist
  dann genau 10 s.
- Phase 2: Der Eintrag „Zombies stehen wieder auf.“ in `docs/notes.txt` ist auf `x`
  gesetzt und nach DONE verschoben.

## Verweise

- `src/main/java/lurkingfear/game/domain/Round.java` — `strike`, `bury`,
  `targetsDueToJudge`, `enemiesInSight`, `shoveAwayAround`
- `src/main/java/lurkingfear/game/domain/Zombie.java`
- `src/main/java/lurkingfear/game/domain/ZombieKind.java`
- `src/main/java/lurkingfear/game/domain/RoundRules.java` — `walkingToTheExit`
- `src/main/java/lurkingfear/game/domain/WeaponKind.java` — `judgeCharge`, also
  kritische Schrotflintentreffer
- `src/main/java/lurkingfear/game/application/ShownRecord.java:37` — Anzeige „X von Y
  Zombies“
- `src/main/java/lurkingfear/game/infrastructure/audio/SoundMix.java`,
  `SoundFiles.java`
