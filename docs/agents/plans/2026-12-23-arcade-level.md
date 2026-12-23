---
date: 2026-12-23T09:36:52.108133+00:00
git_commit: f7939c6d397a3e813195a33abb80984291b1879c
branch: main
story: LF-006
topic: "Arcade-Level mit gehendem und beißendem Zombie"
tags: [plan, round, zombie, arena, player-health, play-game, sound]
status: ready
---

# PLAN: LF-006 — Arcade-Level mit gehendem und beißendem Zombie

Der Menüpunkt „Arcade“ startet künftig eine eigene Runde. Auf einem 20×20-Feld kommt
immer ein Zombie von vorne, läuft auf den Spieler zu und beißt ihn. Nach drei Bissen
ist der Spieler tot und die Statistik wird angesagt. Grundlage sind die Punkte „Gegner
→ Zombie“, „Trefferpunkte“ und „Main Menu“ in `docs/notes.txt`.

## Akzeptanzkriterien

- Tippen auf „Arcade“ im Menü startet die Arcade-Runde. Angesagt wird nur
  „Arcade-Modus“.
- Das Feld hat 20×20 Kacheln zu je 1 m. Der Spieler steht genau im Mittelpunkt bei
  (10 | 10).
- Der Zombie erscheint vorne bei (10 | 19,5), also 9,5 m geradeaus. Er läuft sofort
  los, gleichmäßig mit 0,5 m/s geradewegs auf den Spieler zu.
- Schlurfen und Stöhnen erklingen an seiner aktuellen Stelle. Schüsse werden gegen
  seine aktuelle Position gewertet.
- Er verträgt zufällig 4 bis 8 Treffer, ein Kopfschuss tötet sofort. Treffer halten
  ihn nicht auf.
- Bei 0,5 m Abstand beißt er:
  - Der Biss erklingt räumlich an seiner Stelle, der Schmerzlaut mittig.
  - Danach wird er sofort 3 m zurückgestoßen, auf 3,5 m Abstand.
  - Dort bleibt er 2 s stehen. Er stöhnt, schlurft aber nicht, und man kann auf ihn
    schießen. Dann läuft er wieder los.
- Der Spieler verträgt drei Bisse. Bisse werden nie angesagt.
- Beim dritten Biss stirbt der Spieler:
  - Statt Biss und Schmerzlaut erklingt nur der Todesschrei (mittig).
  - Die Runde ist vorbei. Zombie, Kugeln und Gesten sind still.
  - 3 s nach dem Tod kommt die Ansage „Du bist tot. 7 Zombies in 3 Minuten 12. 40
    Schüsse, 30 Treffer, davon 4 Kopfschüsse. Tippe, um das Hauptmenü zu öffnen.“
    Die Zeit ist die überlebte Zeit bis zum Tod.
  - Erst danach öffnet Tippen das Menü.
- Der nächste Zombie erscheint zufällig 3 bis 6 s nach dem Tod des vorigen, wieder an
  derselben Stelle. Die Runde endet nur durch den Tod des Spielers.
- Das Tutorial verhält sich unverändert:
  - 3×3-Feld, stehender Zombie, fest 3 Treffer
  - 5 s bis zum nächsten Zombie, Ende nach 5 Abschüssen
  - Statistik „Tutorial geschafft. …“ sofort

## Wesentliche Entscheidungen und Abwägungen

1. **Eine Runde, Regeln je Modus:** `TutorialRound` wird zu `Round` mit den
   Fabrikmethoden `Round.tutorial(…)` und `Round.arcade(…)`. Die Einstellwerte stehen im
   Value Object `RoundRules`.
   - Warum: Die Modi unterscheiden sich heute nur in Werten sowie im Gehen und Beißen
     des Zombies. Die Schusslogik soll es nur einmal geben.
   - Auswirkung: `TutorialRoundTest` wird zu `RoundTest`, die bisherigen Fälle laufen
     gegen `Round.tutorial`.
2. **Zombie-Art von außen:** `ZombieKind` beschreibt Schrittgeschwindigkeit und die
   Spanne der Trefferpunkte. Beim Erscheinen werden die Trefferpunkte über
   `Randomness` gewürfelt.
   - Tutorial: 0 m/s, 3 bis 3 Treffer. Arcade: 0,5 m/s, 4 bis 8 Treffer.
   - Warum: Der Tutorial-Zombie kommt mit 0 m/s nie in Beißnähe. Dafür braucht es
     keinen Sonderfall, und er schlurft wie bisher auf der Stelle.
3. **Der Zombie bewegt sich selbst:** `Zombie.closeInOn(prey, now)` rückt ihn um die
   seit dem letzten Aufruf vergangene Zeit vor, höchstens bis auf Beißweite. Erreicht er
   sie, beißt er, wird zurückgestoßen, ruht 2 s und meldet einen `Bite`.
   - Warum: Bewegen, Beißen, Rückstoß und Ruhe sind Verhalten des Zombies, nicht der
     Runde.
   - Auswirkung: `Zombie.position` ist nicht mehr `final`.
4. **Gesundheit als Value Object:** `PlayerHealth` zählt die verbleibenden Bisse,
   anfangs drei. Es gibt keine Ansage. Eine hörbare Darstellung über Atmung oder
   Herzschlag folgt später und steht in `docs/notes.txt`.
5. **Ausgang der Runde:** Das Enum `RoundEnding` (`CLEARED`, `PLAYER_KILLED`) bestimmt
   den ersten Satz der Statistik und die Pause davor (0 s oder 3 s).
   - Warum: Der lange Todesschrei soll hörbar sein, die Ansage soll aber nicht auf
     sein Ende warten.
   - Auswirkung: `Round.statisticsDue(now)`. `PlayGame` bleibt in `IN_ROUND`, bis die
     Statistik angesagt ist, und ignoriert Gesten einer beendeten Runde.
6. **Feldmitte statt Kachelmitte:** `Arena.middle()` liefert (10 | 10). Der
   Erscheinungsort ist `Arena.frontEdgeStraightAheadOf(player)`, also die Mitte der
   Randkachel geradeaus.
   - Warum: `topMiddle()` liegt bei 20 Spalten auf (10,5 | 19,5) und damit schräg vor
     dem Spieler. Die spätere Bewegung soll ohnehin flüssig und nicht an Kacheln
     gebunden sein.
7. **Ganzzahliger Zufall:** `Randomness.wholeNumberBetween(smallest, largest)` liefert
   eine Zahl einschließlich beider Grenzen. Sie wird für die 4 bis 8 Treffer gebraucht.
8. **Geräusche nach Herkunft sortiert (bereits erledigt):** `src/main/webapp/sounds/`
   ist in Unterordner gegliedert. Die gelieferten Dateien `bite.wav`, `hit.wav` und
   `die.wav` heißen jetzt `enemies/zombie/bite.wav`, `player/hurt.wav` und
   `player/death.wav`. `SoundFiles` verweist bereits auf die neuen Pfade.

## Ausgangslage

```
Menü ──Tippen (Tutorial oder Arcade)──► PlayGame.startRound()
                                          └─► TutorialRound.begin()   (3×3, fest)
```

- `PlayGame.java:142` startet für beide Menüpunkte `TutorialRound`.
- `TutorialRound` legt fest:
  - das Feld (`Arena.tutorial()`)
  - die Plätze (`bottomMiddle`, `topMiddle`)
  - die 5 s bis zum nächsten Zombie (`RESPAWN_DELAY`)
  - das Ende nach 5 Abschüssen (`ZOMBIES_TO_KILL`)
- `Zombie` hat eine `final` Position und fest 3 Lebenspunkte. Er stöhnt alle 2–5 s und
  schlurft alle 0,8–1,2 s.
- `SpokenStatistics` beginnt fest mit „Tutorial geschafft.“.
- `Bullet.hasArrivedAt(target, now)` vergleicht die geflogene Strecke mit dem aktuellen
  Abstand zum Ziel. Ein näherkommender Zombie wird also ohne Änderung richtig getroffen.
- `Arena.wallHitFrom` rechnet mit jeder Feldgröße.

## Zielbild

```
Menü ──Tutorial──► Round.tutorial(now, randomness)  ─┐
     ──Arcade────► Round.arcade(now, randomness)    ─┤
                                                      ▼
Round (Aggregat)
  ├─ RoundRules     Arena, Spielerplatz, Erscheinungsort, ZombieKind,
  │                 Wartezeit (kürzeste/längste), Abschüsse bis zum Ziel (optional)
  ├─ Pistol, Bullets in flight
  ├─ Optional<Zombie>   closeInOn(player, now) → Optional<Bite>
  ├─ PlayerHealth       drei Bisse
  └─ Ende: RoundEnding  CLEARED | PLAYER_KILLED → statisticsDue(now)
```

Ablauf eines Frames in `Round.advance(now)`:

```
1. Kugeln landen lassen          (wie bisher, gegen die aktuelle Zombie-Position)
2. Neuen Zombie erscheinen lassen, wenn fällig
3. Zombie rückt vor              → Bite? → Gesundheit −1
                                   lebt:  ZOMBIE_BITE an der Biss-Stelle + PLAYER_HURT mittig
                                   tot:   nur PLAYER_DEATH mittig, Runde vorbei
4. Geräusche des Zombies         (Stöhnen immer, Schlurfen nicht während der Ruhe)
```

Arcade-Feld von oben, verkleinert, oben ist „vorne“:

```
+---------Z----------+   (10 | 19,5)  Erscheinen
|                    |
|         ↓          |
|         z          |   (10 | 13,5)  nach dem Biss zurückgestoßen, ruht 2 s
|         P          |   (10 | 10)    Spieler, Biss bei 0,5 m Abstand
|                    |
+--------------------+
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `TutorialRound.java` → `Round.java`: Regeln aus `RoundRules`, Zombie rückt vor,
    `PlayerHealth`, `RoundEnding`, `statisticsDue`.
  - `RoundRules.java` (neu): `tutorial()` und `arcade()`.
  - `ZombieKind.java` (neu): `pace`, `fewestHits`, `mostHits`, `lifePoints(randomness)`.
  - `Zombie.java`: Erscheinen mit `ZombieKind`, bewegliche Position, `closeInOn`,
    Ruhephase, Schlurfen nur beim Gehen.
  - `Bite.java` (neu): `record Bite(Position spot)`.
  - `PlayerHealth.java` (neu): `full()`, `afterBite()`, `isDead()`.
  - `RoundEnding.java` (neu): `CLEARED`, `PLAYER_KILLED` mit `statisticsPause()`.
  - `RoundStatistics.java`: zusätzliches Feld `RoundEnding ending`.
  - `Arena.java`: `arcade()`, `middle()`, `frontEdgeStraightAheadOf(Position)`.
  - `Randomness.java`: `wholeNumberBetween(int, int)`.
  - `Sound.java`: `ZOMBIE_BITE`, `PLAYER_HURT`, `PLAYER_DEATH`.
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java`: Runde je Menüpunkt, Ansage „Arcade-Modus“, Statistik erst bei
    `statisticsDue`, Gesten einer beendeten Runde ignorieren.
  - `SpokenStatistics.java`: erster Satz je `RoundEnding`.
- `src/main/java/lurkingfear/game/infrastructure/audio`
  - `SoundFiles.java`: drei neue Zuordnungen. Die Ordnerpfade sind schon umgestellt.
- Wiederverwendet: `Bullet`, `Pistol`, `ShotOutcome`, `Speed.over`,
  `Position.distanceTo`, `Randomness.durationBetween`, `SoundCue.at`/`atListener` sowie
  die Fakes `FixedRandomness`, `SteppingClock`, `RecordingSoundStage`,
  `RecordingSpeaker` und `FakeHeadingSource`.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Arcade-Runde mit stehendem Zombie

Abhängigkeiten: keine

Arcade startet eine eigene Runde auf dem 20×20-Feld. Der Zombie steht noch vorne bei
(10 | 19,5), hat aber schon 4 bis 8 Trefferpunkte und kommt 3 bis 6 s nach dem Tod des
vorigen. Die Runde endet in dieser Phase noch nicht.

**Aufgaben**:

- [x] `RandomnessTest` zuerst:
  - `wholeNumberBetween(4, 8)` liefert bei `fraction` 0 den Wert 4, bei 0,99 den Wert 8
    und bei 0,5 den Wert 6.
  - Gleiche Grenzen liefern genau diesen Wert.

  Danach in `Randomness` umsetzen:

  ```java
  default int wholeNumberBetween(int smallest, int largest) {
    int choices = largest - smallest + 1;
    return smallest + Math.min((int) (choices * fraction()), choices - 1);
  }
  ```

- [x] `ArenaTest` zuerst:
  - `Arena.arcade()` hat 20×20 Kacheln.
  - `middle()` liegt bei (10 | 10).
  - `frontEdgeStraightAheadOf((10 | 10))` liegt bei (10 | 19,5).
  - Ein Schuss von (10 | 10) geradeaus trifft die Wand bei (10 | 20).

  Danach `Arena` erweitern.
- [x] `ZombieKind` test-getrieben anlegen:
  - `ZombieKind.tutorial()`: 0 m/s, 3 bis 3 Treffer.
  - `ZombieKind.arcade()`: 0,5 m/s, 4 bis 8 Treffer.
  - `lifePoints(randomness)` liefert einen Wert in der Spanne.
  - Fehlerfälle: Die kleinste Zahl ist kleiner als 1, oder die größte ist kleiner als
    die kleinste.
- [x] `ZombieTest` umstellen und zuerst erweitern:
  - Ein Zombie mit 5 gewürfelten Trefferpunkten überlebt 4 Treffer und stirbt am
    fünften.
  - Ein Kopfschuss tötet weiterhin sofort.

  Danach `Zombie` umbauen: `Zombie.appear(Position spot, ZombieKind kind, Moment now,
  Randomness randomness)` statt des öffentlichen Konstruktors, `LIFE_POINTS` entfällt.
- [x] `TutorialRound`/`TutorialRoundTest` in `Round`/`RoundTest` umbenennen.
  `Round.tutorial(now, randomness)` ersetzt `TutorialRound.begin`. Alle bisherigen
  Tests laufen unverändert gegen das Tutorial.
- [x] `RoundRules` anlegen:
  - Felder: `arena`, `player`, `zombieSpawn`, `zombieKind`, `shortestRespawn`,
    `longestRespawn`, `Optional<Integer> killsToClear`
  - `RoundRules.tutorial()` übernimmt die heutigen Werte: `bottomMiddle`, `topMiddle`,
    5 s bis 5 s, 5 Abschüsse.
  - `RoundRules.arcade()`: `Arena.arcade()`, `middle()`,
    `frontEdgeStraightAheadOf(middle())`, `ZombieKind.arcade()`, 3 s bis 6 s, kein
    Ziel.
  - `Round` liest alle bisherigen Konstanten aus den Regeln. Die Wartezeit läuft über
    `randomness.durationBetween`.
- [x] Neue Fälle in `RoundTest` zuerst, für `Round.arcade`:
  - Der Spieler steht bei (10 | 10).
  - Der erste Zombie ist von (10 | 19,5) zu hören.
  - Ein Kopfschuss geradeaus tötet ihn, sobald die Kugel 9,5 m geflogen ist (475 ms
    bei 20 m/s).
  - Bei `fraction` 0 erscheint der nächste nach 3 s, bei 0,99 nach knapp 6 s, nicht
    früher.
  - Nach vielen Abschüssen ist die Runde nicht vorbei.
- [x] `PlayGameTest` zuerst:
  - Der bisherige Test `a_tap_on_arcade_starts_the_tutorial_round_straight_ahead` wird
    zu `a_tap_on_arcade_starts_the_arcade_round_straight_ahead`.
    - Angesagt wird nur „Arcade-Modus“.
    - Der Hörer steht bei (10 | 10).
    - Der Zombie ist von (10 | 19,5) zu hören.
  - Tutorial sagt weiterhin „Vor dir steht ein Zombie. …“ an.
- [x] `PlayGame`:
  - `confirm()` reicht den ausgewählten `MenuItem` an `startRound(item)` weiter.
  - Dort wird je nach Punkt `Round.tutorial` oder `Round.arcade` gestartet und
    `ROUND_STARTED` oder `ARCADE` angesagt.
- [x] `docs/design.md`:
  - Im Abschnitt „Hauptmenü → Ablauf“ den Satz „Arcade startet vorerst ebenfalls die
    Tutorial-Runde.“ ersetzen.
  - Neuen Abschnitt „Arcade“ anlegen mit Feld, Spielerplatz, Erscheinungsort,
    Trefferpunkten und Wartezeit.

**Automatisierte Verifikation**:

- [x] `RandomnessTest`, `ArenaTest`, `ZombieKindTest`, `ZombieTest`, `RoundTest` und
  `PlayGameTest` laufen grün.
- [x] `gradlew test` läuft durch, einschließlich `ArchitectureTest`.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [x] „Arcade“ wählen: Angesagt wird nur „Arcade-Modus“. Der Zombie ist deutlich
  leiser und ferner als im Tutorial, aber geradeaus ortbar.
- [x] Mit Körpertreffern braucht er spürbar mehr als 3 Treffer. Ein Kopfschuss trifft
  auf 9,5 m nur selten, tötet aber sofort.
- [x] Der nächste Zombie kommt nach unterschiedlich langen Pausen.
- [x] Das Tutorial verhält sich wie bisher.

### Phase 2: Gehender Zombie

Abhängigkeiten: Phase 1

Der Arcade-Zombie läuft gleichmäßig mit 0,5 m/s auf den Spieler zu und bleibt vorerst
in 0,5 m Abstand stehen. Seine Geräusche und die Trefferwertung folgen seiner
aktuellen Position.

**Aufgaben**:

- [x] `ZombieTest` zuerst. Ein Arcade-Zombie erscheint bei (10 | 19,5), der Spieler
  steht bei (10 | 10):
  - Nach 2 s steht er bei (10 | 18,5).
  - Zwei Aufrufe nach je 1 s ergeben dasselbe wie einer nach 2 s.
  - Er nähert sich höchstens bis auf 0,5 m, also bis (10 | 10,5), auch nach sehr
    langer Zeit.
  - Er läuft auch schräg genau auf den Spieler zu, etwa von (0,5 | 0,5) nach (10 | 10):
    Der Abstand nimmt um 0,5 m je Sekunde ab, die Richtung bleibt gleich.
  - Ein Zombie mit 0 m/s bleibt stehen und schlurft weiter.
  - Stöhnen und Schlurfen erklingen an der Position zum Zeitpunkt des Geräuschs.
  - Ein toter Zombie bewegt sich nicht mehr.
- [x] `Zombie.closeInOn(Position prey, Moment now)`:
  - Die Position wird um `pace.over(now.since(lastMoved))` Richtung Beute verschoben,
    gedeckelt auf Beißweite `BITE_REACH = 0,5 m`.
  - `lastMoved` wird auf `now` gesetzt.
  - In dieser Phase ist der Rückgabewert noch `void`.
- [x] `Position`: Hilfsmethode, um eine Strecke auf eine andere Position zu gehen,
  etwa `towards(Position target, Distance step)`. Test in `PositionTest` zuerst.
- [x] `RoundTest` zuerst:
  - Im Arcade-Modus ist das Schlurfen nach 2 s von (10 | 18,5) zu hören.
  - Eine geradeaus abgefeuerte Kugel trifft den näherkommenden Zombie früher als einen
    stehenden. Bei 4 s nach dem Erscheinen ist er 7,5 m entfernt, die Kugel braucht
    375 ms.
  - Das Tutorial bleibt unverändert, der Zombie steht bei (1,5 | 2,5).
- [x] `Round.advance`: Nach dem Landen der Kugeln und dem Erscheinen rückt der Zombie
  auf den Spieler vor (`closeInOn(player, now)`). Danach werden seine Geräusche
  eingesammelt.
- [x] `docs/design.md`, Abschnitt „Arcade“: Geschwindigkeit, gleichmäßige Bewegung und
  Geräusche an der aktuellen Stelle ergänzen.

**Automatisierte Verifikation**:

- [x] `PositionTest`, `ZombieTest` und `RoundTest` laufen grün.
- [x] `gradlew test` läuft durch.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [x] Man hört den Zombie Schritt für Schritt näherkommen und lauter werden. Nach etwa
  18 s steht er direkt vor einem.
- [x] Wenn man sich wegdreht, bleibt seine Richtung im Raum stehen.
- [x] Treffer auf den näherkommenden Zombie klingen zeitlich stimmig.

### Phase 3: Biss, Rückstoß und Tod

Abhängigkeiten: Phase 2. Die Tondateien liegen bereits unter
`src/main/webapp/sounds/enemies/zombie/bite.wav`, `player/hurt.wav` und
`player/death.wav`.

Der Zombie beißt bei 0,5 m, wird 3 m zurückgestoßen und ruht 2 s. Nach drei Bissen
stirbt der Spieler, und 3 s später kommt die Statistik.

**Aufgaben**:

- [x] `PlayerHealthTest` zuerst:
  - `full()` lebt.
  - Nach einem und nach zwei Bissen lebt der Spieler noch.
  - Nach dem dritten Biss ist er tot.
  - Ein Biss bei einem Toten wirft `IllegalStateException`.

  Danach `PlayerHealth` als Record mit `bitesLeft` umsetzen.
- [x] `RoundEndingTest` zuerst: `CLEARED` hat 0 s Pause, `PLAYER_KILLED` 3 s. Danach
  `RoundEnding` umsetzen.
- [x] `ZombieTest` zuerst. Arcade-Zombie bei (10 | 19,5), Spieler bei (10 | 10):
  - Nach 18 s meldet `closeInOn` einen `Bite` mit der Stelle (10 | 10,5).
  - Unmittelbar danach steht er bei (10 | 13,5).
  - In den folgenden 2 s bleibt er bei (10 | 13,5). Er stöhnt in dieser Zeit, schlurft
    aber nicht.
  - Ab 2 s nach dem Biss läuft er wieder: 1 s später steht er bei (10 | 13,0).
  - Bis zum nächsten Biss vergehen 2 s Ruhe und 6 s Weg.
  - Ein Zombie mit 0 m/s beißt nie.
- [x] `Zombie`:
  - `closeInOn` liefert `Optional<Bite>`.
  - Beim Erreichen der Beißweite:
    - Die Biss-Stelle wird gemerkt.
    - Er wird auf `BITE_REACH + RECOIL` (0,5 m + 3 m) Abstand entlang derselben Linie
      zurückgesetzt.
    - `restingUntil = now + 2 s` und `lastMoved = restingUntil`.
  - Während der Ruhe bewegt er sich nicht und schlurft nicht.
  - Der Takt des Schlurfens wird beim Weitergehen neu gestartet.
- [x] `RoundTest` zuerst, für Arcade:
  - Beim ersten Biss erklingen `ZOMBIE_BITE` an (10 | 10,5) und `PLAYER_HURT` mittig.
    Die Runde läuft weiter.
  - Beim zweiten Biss gilt dasselbe.
  - Beim dritten Biss erklingt nur `PLAYER_DEATH` mittig, ohne Biss und Schmerzlaut.
    `isOver()` ist wahr.
  - `statistics()` meldet `PLAYER_KILLED`, die Dauer reicht bis zum dritten Biss.
  - `statisticsDue` ist bis 2.999 ms nach dem Tod falsch und ab 3.000 ms wahr.
  - Nach dem Tod liefert `advance` nichts mehr: kein Stöhnen, keine Kugeln.
  - Ein Zombie, der während der Ruhe getötet wird, zählt normal, und der nächste
    erscheint nach 3 bis 6 s.
  - Tutorial: `statistics()` meldet `CLEARED`, `statisticsDue` ist sofort wahr.
- [x] `Round`:
  - Feld `PlayerHealth health = PlayerHealth.full()`.
  - In `advance`: `zombie.closeInOn(player, now).ifPresent(bite -> …)`.
    - Ist der Spieler danach tot: `PLAYER_DEATH`, Ende `PLAYER_KILLED`, fliegende
      Kugeln verwerfen.
    - Sonst: Biss und Schmerzlaut.
  - Das Erreichen von `killsToClear` endet mit `CLEARED`.
  - `statisticsDue(now)` prüft `finished + ending.statisticsPause()`.
- [x] `RoundStatistics` um `RoundEnding ending` erweitern.
- [x] `SpokenStatisticsTest` zuerst:
  - `PLAYER_KILLED` beginnt mit „Du bist tot. “, `CLEARED` weiterhin mit „Tutorial
    geschafft. “.
  - Der Rest ist gleich, etwa: „Du bist tot. 7 Zombies in 3 Minuten 12. 40 Schüsse,
    30 Treffer, davon 4 Kopfschüsse. Tippe, um das Hauptmenü zu öffnen.“
- [x] `SpokenStatistics`: den ersten Satz aus `ending` ableiten.
- [x] `PlayGameTest` zuerst:
  - Arcade: Nach dem dritten Biss wird noch nichts angesagt. 3 s später kommt „Du bist
    tot. …“.
  - Wischen und Tippen in diesen 3 s bewirken nichts und werfen keine Ausnahme.
  - Nach der Ansage öffnet Tippen das Menü.
  - Das Tutorial sagt die Statistik weiterhin mit dem tödlichen Einschlag an.
- [x] `PlayGame`:
  - `advanceRound()` sagt die Statistik erst bei `round.statisticsDue(now)` an und
    wechselt dann nach `AWAITING_MENU`.
  - `respondInRound` ignoriert Gesten, solange `round.isOver()` gilt.
  - `stage.face` läuft weiter, auch während der Pause.
- [x] `Sound`: `ZOMBIE_BITE`, `PLAYER_HURT` und `PLAYER_DEATH` ergänzen.
- [x] `SoundFiles`: Zuordnungen ergänzen:
  - `ZOMBIE_BITE` → `enemies/zombie/bite.wav`
  - `PLAYER_HURT` → `player/hurt.wav`
  - `PLAYER_DEATH` → `player/death.wav`

  `SoundMix` bleibt beim Standard, solange der Test auf dem iPhone nichts anderes zeigt.
- [x] `docs/design.md`, Abschnitt „Arcade“: Beißweite, Rückstoß, Ruhe, drei Bisse,
  Todesschrei und die 3 s bis zur Statistik ergänzen.
- [x] `docs/notes.txt`: Die erledigten Fragen unter „Zombie“ („Wann beginnt er, sich zu
  bewegen?“, „Was passiert, wenn er den Spieler gebissen hat?“) nach den Regeln aus
  `CLAUDE.md` behandeln. Nur nachweislich Erledigtes auf `x` setzen und nach DONE
  verschieben.

**Automatisierte Verifikation**:

- [x] `PlayerHealthTest`, `RoundEndingTest`, `ZombieTest`, `RoundTest`,
  `SpokenStatisticsTest` und `PlayGameTest` laufen grün.
- [x] `gradlew test` läuft durch, einschließlich `ArchitectureTest`.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch, und die Ausgabe enthält `sounds/enemies/zombie/bite.wav`,
  `sounds/player/hurt.wav` und `sounds/player/death.wav`.

**Manuelle Verifikation** (iPhone, Kopfhörer):

- [ ] Der Biss kommt hörbar von vorne, der Schmerzlaut aus dem Kopf. Beides ist ohne
  Ansage als „gebissen“ zu verstehen.
- [ ] Nach dem Biss ist der Zombie deutlich weiter weg, steht kurz und kommt dann
  wieder.
- [ ] Beim dritten Biss kommt der Todesschrei. Die Statistik setzt nach etwa 3 s ein
  und ist trotz des ausklingenden Schreis verständlich.
- [ ] Tippen während des Schreis bewirkt nichts. Nach der Ansage führt Tippen ins Menü.
- [ ] Lautstärke von Biss, Schmerzlaut und Todesschrei passt zum Rest. Sonst in
  `SoundMix` nachregeln.

## Notizen zur Umsetzung

- Vor Phase 1 erledigt: Die Geräusche sind in Unterordner sortiert, und `SoundFiles`
  ist umgestellt. Das ist noch nicht committet und kommt mit Phase 1 in den ersten
  Commit oder als eigener Commit davor.
  - `enemies/zombie/`: moan-01 bis moan-04, shuffle-01, shuffle-02, death, headshot,
    bite
  - `player/`: hurt, death
  - `weapons/pistol/`: shot, empty, reload
  - `impacts/`: body, concrete
  - `menu/`: select, unselect, confirm

## Verweise

- `docs/notes.txt`, Abschnitte „Gegner → Zombie“, „Trefferpunkte“, „Main Menu“
- `docs/design.md`, Abschnitte „M2 – Lautlos-Schalter“ und „Hauptmenü“
- Plan LF-005: `docs/agents/plans/2026-12-23-hauptmenue.md`
