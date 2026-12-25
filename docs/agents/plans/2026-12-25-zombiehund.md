---
date: 2026-12-25T14:26:34+00:00
git_commit: 5e5109e167779665644ee17066e32e26ad7fcf83
branch: main
story: LF-023
topic: "Zombiehund als zweite Gegnerart"
tags: [plan, enemy, dog, round, weapons, aim-assist, statistics, highscore, sound]
status: ready
---

# PLAN: LF-023 — Zombiehund als zweite Gegnerart

Der Zombiehund ist die zweite Gegnerart nach dem Zombie. Er ist schnell, springt dich
aus 2 m an, springt nach dem Biss an dir vorbei, umkreist dich und greift erneut an. Zum
Testen läuft im Arcade-Level vorerst nur ein einziger Hund statt der Zombies. Dafür
bekommen Gegner einen gemeinsamen Typ, Trefferzonen mit Ausrichtung und eine Zählung je
Gegnerart in Statistik und Highscore. Grundlage ist der Punkt „Gegner > Dog“ unter TODO
in `docs/notes.txt`, präzisiert im Gespräch vom 25.12.2026.

## Akzeptanzkriterien

**Arcade als Hunde-Test**
- Im Arcade-Level erscheinen keine Zombies. Genau ein Hund ist im Spiel. Er erscheint beim
  Start an einer zufälligen Stelle am Rand (`SpawnPoint.RandomEdge`, 9,5 m entfernt).
- Stirbt der Hund, erscheint fest 3 s später der nächste. Die Runde endet weiterhin nur
  mit dem Tod des Spielers.
- Das Tutorial bleibt unverändert, mit einem stehenden Zombie.

**Bewegung**
- Der Hund läuft mit 2 m/s geradewegs auf den Spieler zu.
- Bei 2 m Abstand springt er. Der Sprung führt in 0,6 s auf Bissweite (0,5 m), also mit
  2,5 m/s.
- Erreicht er die Bissweite, beißt er. Der Biss kostet ein Leben, danach gelten 2 s
  Bissschutz wie beim Zombie. Biss- und Schmerzlaut erklingen wie bisher. Es gibt kein
  Schubsen und keinen Schubs-Klang.
- Direkt nach dem Biss springt er an dir vorbei. Die Richtung weicht zufällig 10° bis 25°
  nach links oder rechts von seiner Anlauflinie ab. Er landet 2 m hinter dir, mit
  2,5 m/s.
- Danach läuft er in derselben Richtung mit 2 m/s weiter, bis er den neu gewürfelten
  Kreisradius erreicht, zufällig 3 bis 5 m.
- Er kreist auf diesem Radius zufällig links- oder rechtsherum, 100° bis 400° weit, ohne
  Richtungswechsel, mit 2 m/s auf der Bahn. Danach läuft er geradewegs heran und springt
  erneut.

**Treffer**
- Der Hund hat 3 bis 5 Lebenspunkte, gewürfelt beim Erscheinen. Das sind 3 bis 5
  Pistolentreffer oder 1 bis 2 Schrottreffer, und ein Krit tötet sofort.
- Ein Treffer während des Angriffssprungs verhindert den Biss. Die Pistole wirft ihn 3 m
  zurück, die Schrotflinte 5 m, jeweils vom Spieler weg und höchstens bis zur Wand
  (`Arena.pushedAway`). Danach ist er 1 s benommen. Dann würfelt er Radius, Richtung und
  Weite neu, läuft geradewegs auf den Radius (heran oder weg) und kreist.
- Ein Treffer außerhalb des Angriffssprungs wirkt wie beim Zombie. Die Schrotflinte stößt
  ihn 1,5 m zurück, danach ist er 1 s benommen und macht weiter, wo er war. Beim Annähern
  nähert er sich weiter. Beim Kreisen läuft er geradewegs zurück auf seinen Radius und
  kreist den Rest seiner Weite zu Ende. Beim Vorbeisprung oder Weglaufen läuft er
  geradewegs auf seinen Radius. Die Pistole bewegt ihn nicht.

**Trefferzonen**
- Der Hund ist ein Rechteck in seiner Laufrichtung: 0,4 m breit, 1,0 m lang. Die Kopfzone
  ist 0,14 m breit, ihre Mitte liegt 0,43 m vor der Körpermitte.
- Die vom Spieler aus sichtbare Breite ergibt sich stufenlos aus dem Winkel zwischen
  Laufrichtung und Blicklinie. Frontal sind es 0,4 m mit Kopf in der Mitte, von der Seite
  1,0 m mit Kopf am vorderen Ende.
- Weicht seine Laufrichtung weniger als 45° von der Richtung ab, die vom Spieler weg
  zeigt, verdeckt der Körper den Kopf. Dann gibt es mit der Pistole keinen Krit, nur
  Treffer.
- Die Schrotflinte trifft innerhalb der sichtbaren Breite plus 3° Streuung. Unter 1 m ist
  ein Schrottreffer weiterhin immer ein Krit, auch von hinten.
- Die Zielhilfe piept, sobald ein Schuss ein Krit wäre. Beim Hund folgt sie also der
  Kopfzone.
- Der Zombie wird genau wie bisher gewertet: 0,6 m Körper, 0,14 m Kopf, beides mittig.

**Klänge im gruseligen Modus**
- Pfoten und Krallen bei jedem Laufschritt (Annähern, Weglaufen, Kreisen), alle 250 bis
  350 ms, 2 Varianten im Wechsel. Still beim Springen, beim Vorbeisprung und beim
  Benommensein.
- Knurren beim Laufen, alle 1,5 bis 3 s, 3 Varianten. Beim Springen und Benommensein
  beginnt kein neues Knurren.
- Bellen beim Absprung zum Angriff und einmal beim Erscheinen.
- Aufjaulen bei jedem Treffer, den er überlebt, zusätzlich zum Einschlagklang.
- Sterbejaulen beim tödlichen Treffer, 1 s danach ein eigener, leichterer Fallklang.
- Der Biss klingt wie beim Zombie (`ZOMBIE_BITE`).
- Alle Klänge sind CC0-Aufnahmen, nach Möglichkeit von einem Dobermann oder einem ähnlich
  großen Hund.

**Klänge im niedlichen Modus**
- Pfoten → leichtes Welpen-Tapsen, 2 Varianten
- Knurren → verspieltes Welpen-Grummeln, 3 Varianten
- Bellen → helles Welpen-Kläffen
- Aufjaulen → kurzes, überraschtes Welpen-Fiepen
- Sterben → zufriedenes Welpenseufzen mit kurzem Glitzer-Tusch
- Fall → weicher Plüsch-Plumps
- Biss → Kussschmatzer wie beim Einhorn

**Statistik und Highscore**
- Gezählt wird je Gegnerart. Die Ansage am Rundenende zählt jede Art mit mindestens einem
  Abschuss einzeln auf, nach Anzahl absteigend, bei Gleichstand Zombies vor Hunden:
  - gruselig: „Du bist tot. 5 Hunde und 2 Zombies in 3 Minuten 10. …“
  - niedlich: „Du bist verknuddelt. 5 Welpen und 2 Einhörner in …“
  - ohne Abschuss: „Keine Gegner in 45 Sekunden. …“ (in beiden Stimmungen)
  - drei oder mehr Arten: „A, B und C“
- Die Rekordansicht zeigt zuerst immer die Zeile „Gegner“ mit der Summe. Darunter folgt je
  Art mit mindestens einem Abschuss eine Zeile („Hunde“/„Welpen“, „Zombies“/„Einhörner“)
  in derselben Reihenfolge, danach Dauer, Schüsse, Treffer, Kopfschüsse und Datum.
- Der Highscore vergleicht die Summe aller Abschüsse, bei Gleichstand gewinnt die kürzere
  Dauer.
- Ein gespeicherter Highscore aus der Zeit vor diesem Plan wird weiter gelesen. Sein Feld
  `zombies=` zählt als Zombie-Abschüsse, Hunde zählen dort 0.
- Das Tutorial gilt weiterhin nach 5 Abschüssen als geschafft.

## Wesentliche Entscheidungen und Abwägungen

1. **Gemeinsamer Gegnertyp:** sealed interface `Enemy`, umgesetzt von `Zombie` und `Dog`.
   `Round`, `Bullet`, `AimAssist` und `RoundRules` kennen nur noch `Enemy`.
   - Warum: Jede Art behält ihre Regeln an einem Ort, weitere Gegner (Runner, Jumper aus
     den Notizen) passen ohne Umbau hinein.
   - Auswirkung: Einmaliger Umbau von `Round`, `Bullet`, `AimAssist` und
     `WeaponKind.judge`. Der Zombie ändert sein Verhalten nicht. Die bestehenden
     `ZombieTest`, `RoundTest`, `BulletTest`, `AimAssistTest` und `WeaponKindTest`
     sichern das ab.
2. **Trefferwertung gegen eine `Silhouette`:** Jeder Gegner liefert seine Silhouette aus
   Sicht des Spielers: die Körperspanne und, wenn sichtbar, die Kopfspanne, jeweils in
   Metern quer zur Blicklinie. `WeaponKind.judge` rechnet den Zielfehler auf diese
   Spannen um.
   - Warum: Nur so lassen sich die ausgerichtete Form des Hundes und der seitlich
     versetzte Kopf abbilden. Für den Zombie ergibt sich exakt die bisherige Rechnung
     (`atan2(Breite / 2, Abstand)`).
   - Auswirkung: `WeaponKind.HEAD_WIDTH_METERS` und `BODY_WIDTH_METERS` wandern in die
     Silhouette des Zombies.
3. **Gegnerart als `EnemyKind`:** Enum `ZOMBIE`, `DOG`. Es trägt Todes-, Fall- und
   Schmerzklang und dient als Schlüssel der Abschusszählung.
   - Warum: Statistik, Ansage und Klänge brauchen dieselbe Unterscheidung, ohne die
     Gegnerklassen abzufragen.
   - Auswirkung: `Round.strike` spielt `kind().deathSound()` und `kind().fallSound()`
     statt fester Zombie-Klänge.
4. **Bauplan je Runde:** `RoundRules.zombieKind` wird zu `EnemyBlueprint enemies`, einem
   sealed interface mit `appear(spot, now, randomness) → Enemy`. Es wird umgesetzt von
   `ZombieKind` (bisher) und dem neuen `DogKind`.
   - Warum: Die Runde erzeugt Gegner, ohne die Art zu kennen.
   - Auswirkung: `ZombieKind.arcade()` bleibt bestehen und getestet, wird aber vorerst
     nicht mehr verwendet. Arcade wird später wieder gemischt, siehe Notiz in
     `docs/notes.txt`.
5. **Biss-Nachgang beim Gegner:** `Round` ruft beim Schubsen `enemy.shoveAwayFrom(player,
   now)`. Der Zombie weicht 3 m zurück wie bisher, der Hund ignoriert das. Den
   Vorbeisprung leitet der Hund selbst in `hunt` ein, sobald er die Bissweite erreicht,
   auch wenn der Bissschutz den Biss gerade verhindert. Der Schubs-Klang erklingt nur,
   wenn der Beißer ein Zombie war.
   - Warum: Der Hund springt aus eigenem Antrieb vorbei. Ein Hund im Schubsbereich eines
     Zombiebisses bleibt in seinem Ablauf.
6. **Rückstoß fragt den Gegner:** `enemy.knockbackFrom(weapon)` liefert die Rückstoßweite.
   Der Zombie liefert `weapon.knockback()`, der Hund im Angriffssprung 3 m (Pistole) bzw.
   5 m (Schrotflinte), sonst `weapon.knockback()`. `Round` stößt nur bei einer Weite über
   0 zurück und ruft dann wie bisher `stagger`.
   - Warum: Die Sonderregel im Sprung gehört zum Hund, nicht zur Waffe.
7. **Abschüsse als Value Object `Kills`:** `RoundStatistics.zombiesKilled` wird zu
   `Kills kills` mit `total()`, `of(EnemyKind)` und `countedKinds()` (Arten mit
   Abschüssen, absteigend sortiert, bei Gleichstand in `EnemyKind`-Reihenfolge).
   - Auswirkung: `Highscore`, `RoundRules.isClearedAfter`, `SpokenStatistics`,
     `ShownRecord` und `HighscoreFormat` arbeiten mit `Kills`.
8. **Highscore-Format abwärtskompatibel:** `zombies=` bleibt, `dogs=` kommt dazu. Fehlt
   `dogs=`, gilt 0.
9. **„Gegner“ in beiden Stimmungen:** Die Summenzeile und „Keine Gegner“ heißen im
   niedlichen Modus genauso.
   - Warum: Die Gesamtzeile ist ein Sammelbegriff. Die Arten selbst bekommen ihre
     niedlichen Namen.
10. **Klangbeschaffung wie in LF-020:** CC0-Quellen von BigSoundBank und OpenGameArt.
    Freesound fällt weg, weil es für Downloads ein Konto verlangt. Originale liegen im
    ignorierten Ordner `audio-sources/dog/` bzw. `audio-sources/cute/puppy/`. Mit `ffmpeg`
    werden sie in Mono-WAV mit 44,1 kHz gewandelt, gekürzt und in der Lautheit
    angeglichen. Quelle, Lizenz und Bearbeitung jeder Datei stehen in `docs/design.md`.
    Lässt sich für einen Klang keine passende CC0-Aufnahme finden, hält der Agent an und
    fragt den Nutzer. Ausnahme: Glitzer-Tusch und Plüsch-Plumps dürfen aus vorhandenen
    CC0-Klängen des Projekts gemischt werden.
    - Warum: Der Nutzer hört ab und entscheidet, die Arbeit liegt nicht bei ihm.
    - Auswirkung: Der Agent kann nicht selbst hören. Abhörrunden sind in der manuellen
      Verifikation eingeplant.
11. **Phasenwechsel auf Framegrenzen:** Erreicht der Hund in einem Frame ein Phasenziel
    (2 m Abstand, Bissweite, Landepunkt, Radius, Kreisende), endet die Bewegung dieses
    Frames dort. Der Rest der Frame-Strecke verfällt.
    - Warum: Bei rund 16 ms je Frame sind das höchstens 4 cm. So bleibt die Logik einfach
      und mit festen Zeitpunkten testbar.

## Ausgangslage

```
Round ── List<Zombie> ── closeInOn(player) → Optional<Bite>
  │                      take(outcome, damage), stagger(landing), recoilFrom(player)
  │                      soundsDue → Stöhnen, Schlurfen
  ├── landBullets → Bullet.isDueToJudge(Zombie) → WeaponKind.judge(aimError, distance)
  │                                               Punktziel: Kopf 0,14 m, Körper 0,6 m
  ├── strike → ZOMBIE_DEATH, ZOMBIE_FALL, Rückstoß nur Schrotflinte (1,5 m)
  ├── suffer → Bissschutz 2 s, shoveAwayAround → Zombies 3 m zurück, ZOMBIE_SHOVE
  └── followAim → AimAssist.follow(aim, player, weapon, List<Position>)

RoundRules(arena, player, SpawnPoint, ZombieKind, mostZombiesAtOnce, Spawnpausen, killsToClear)
RoundStatistics(ending, int zombiesKilled, duration, shotsFired, hits, headshots)
  → Highscore.isBeatenBy, SpokenStatistics, ShownRecord, HighscoreFormat (zombies=)
```

- `Zombie` (`domain/Zombie.java`): `closeInOn` (`:42`) läuft geradeaus und meldet bei
  0,5 m einen `Bite`. `recoilFrom` (`:61`) weicht nach einem Biss 3 m zurück mit 2 s Ruhe.
  `stagger` (`:78`) macht 1 s benommen. Stöhnen und Schlurfen kommen aus `soundsDue`
  (`:87`).
- `Round` (`domain/Round.java`): `advance` (`:62`) wertet zuerst die Kugeln, dann bewegen
  sich die Gegner. `strike` (`:270`) spielt Tod und Fall und stößt bei
  `weapon.knockback() > 0` zurück. `bury` (`:313`) zählt Abschüsse und plant den
  Nachschub.
- `WeaponKind.judge` (`domain/WeaponKind.java:120`) wertet über halbe Winkel von Kopf- und
  Körperbreite. Die Schrotflinte gibt 3° Streuung dazu und unter 1 m immer einen Krit.
- `AimAssist` (`domain/AimAssist.java`) prüft für alle Gegnerpositionen, ob `judge` einen
  Krit ergäbe.
- `RoundRules.arcade()` (`domain/RoundRules.java:54`): bis zu 8 Zombies, Spawnpausen 3
  bis 10 s.
- Klänge: `Sound` → Datei in `infrastructure/audio/SoundFiles.java`, Lautstärke in
  `SoundMix.java`. Niedliche Ersetzung in `Mood.cuteVoiceOf` (`domain/Mood.java:43`).
  Vibration hängt an `BODY_IMPACT`, `HEADSHOT`, `PLAYER_HURT` und `PLAYER_DEATH`
  (`Vibration.accompanying`) und gilt damit ohne Änderung auch für den Hund.
- `SoundFilesTest` prüft, dass jede Datei existiert und jeder niedliche Klang mono ist.

## Zielbild

```
Round ── List<Enemy> ───────────────────────────────────────────────┐
  │                                                                 │
  │   sealed interface Enemy                                        │
  │     position(), kind(), isDead()                                │
  │     hunt(prey, now) → Optional<Bite>                            │
  │     take(outcome, damage)                                       │
  │     knockbackFrom(weapon) → Distance                            │
  │     stagger(landing, now)                                       │
  │     shoveAwayFrom(prey, now)                                    │
  │     silhouetteSeenFrom(player) → Silhouette                     │
  │     soundsDue(now, randomness) → List<SoundCue>                 │
  │        ├── Zombie   (Verhalten wie bisher)                      │
  │        └── Dog      (Phasen, siehe unten)                       │
  │                                                                 │
  ├── Bullet.isDueToJudge(Enemy) → WeaponKind.judge(aimError, distance, silhouette)
  ├── AimAssist.follow(aim, player, weapon, List<Enemy>)
  └── Kills (je EnemyKind) → RoundStatistics → Highscore, Ansage, Rekord, Format

RoundRules(arena, player, SpawnPoint, EnemyBlueprint enemies, mostEnemiesAtOnce, …)
  EnemyBlueprint: ZombieKind (tutorial), DogKind (arcade)
```

Phasen des Hundes:

```
             Erscheinen (Bellen)
                    │
                    v
   ┌──────────► APPROACHING ── 2 m erreicht (Bellen) ──► LEAPING (0,6 s)
   │                                                     │        │
   │                                Bissweite erreicht ◄─┘        │ Treffer
   │                                → Bite                        v
   │                                    │                 DAZED 1 s, danach
   │                                    v                 neue Bahn würfeln
   │                             LEAPING_PAST (2,5 m/s,           │
   │                             Landung 2 m hinter dir)          │
   │                                    │                         │
   │                                    v                         v
   │                             RUNNING_OFF ─────────────► REACHING_ORBIT
   │                             (gleiche Richtung,         (radial auf Radius)
   │                             bis Radius erreicht)             │
   │                                    │                         │
   │                                    v                         │
   └──── Weite gekreist ◄────── CIRCLING ◄───────────────────────┘
```

Ein Schrottreffer außerhalb von `LEAPING` führt in `DAZED` (1 s). Danach geht es so
weiter:
- aus `APPROACHING` zurück nach `APPROACHING`
- aus `CIRCLING` nach `REACHING_ORBIT` mit der restlichen Kreisweite
- aus `LEAPING_PAST` oder `RUNNING_OFF` nach `REACHING_ORBIT` mit voller Kreisweite

Draufsicht Angriff und Vorbeisprung, Hund kommt von vorn, weicht nach rechts ab:

```
            H          APPROACHING bis 2 m, Bellen
            |
            v          LEAPING 0,6 s
            S          Biss bei 0,5 m
            |\
            | \        LEAPING_PAST, 10° bis 25° Abweichung
            |  H       Landung 2 m hinter dir
            |   \
            |    H     RUNNING_OFF bis Radius 3 bis 5 m
                 ↻     CIRCLING 100° bis 400°
```

Silhouette des Hundes aus Spielersicht, mit φ als Winkel zwischen seiner Laufrichtung und
der Blicklinie vom Spieler zum Hund:

```
halbe Körperbreite  = 0,5 m · |sin φ| + 0,2 m · |cos φ|
Kopfmitte quer      = 0,43 m · sin φ        (positiv = rechts aus Spielersicht)
Kopfspanne          = Kopfmitte ± 0,07 m, keine bei |φ| < 45°

frontal (φ = 180°):        Körper ±0,20 m, Kopf −0,07 … +0,07 m
seitlich nach rechts (φ = 90°): Körper ±0,50 m, Kopf +0,36 … +0,50 m
von hinten (φ = 0°):       Körper ±0,20 m, kein Kopf
```

Wertung: Ein Zielfehler `e` trifft auf Abstand `d` die Querposition `d · tan(e)`. Die
Pistole gibt einen Krit, wenn diese Querposition in der Kopfspanne liegt, sonst einen
Treffer, wenn sie in der Körperspanne liegt. Die Schrotflinte trifft, wenn der Zielfehler
innerhalb der Winkel der Körperspanne plus 3° liegt, und unter 1 m ist das immer ein
Krit.

Rekordansicht vorher:

```
Highscore
Zombies        12
Dauer        3:10
Schüsse        40
Treffer        31
Kopfschüsse     5
Datum  23.12.2026
```

Rekordansicht nachher, gruselig:

```
Highscore
Gegner          7
Hunde           5
Zombies         2
Dauer        3:10
Schüsse        40
Treffer        31
Kopfschüsse     5
Datum  25.12.2026
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Enemy.java` - neu: sealed interface, `permits Zombie, Dog`
  - `EnemyKind.java` - neu: `ZOMBIE(ZOMBIE_DEATH, ZOMBIE_FALL, keine)`,
    `DOG(DOG_DEATH, DOG_FALL, DOG_YELP)`, `deathSound()`, `fallSound()`, `painSound()`
    → `Optional<Sound>`
  - `EnemyBlueprint.java` - neu: sealed interface, `appear(Position, Moment,
    Randomness) → Enemy`
  - `ZombieKind.java` - implementiert `EnemyBlueprint`, `appear` liefert einen `Zombie`
  - `DogKind.java` - neu: record `(Speed pace, int fewestHits, int mostHits)`,
    `arcade()` = 2 m/s, 3 bis 5, implementiert `EnemyBlueprint`
  - `Zombie.java` - `implements Enemy`, `closeInOn` → `hunt`, `recoilFrom` →
    `shoveAwayFrom`, neu `kind()`, `knockbackFrom`, `silhouetteSeenFrom` (mittig, 0,6 m
    und 0,14 m)
  - `Dog.java` - neu: Phasen, Bahn, Silhouette, Klänge
  - `DogPhase.java` - neu: Enum `APPROACHING`, `LEAPING`, `LEAPING_PAST`, `RUNNING_OFF`,
    `REACHING_ORBIT`, `CIRCLING`, `DAZED`
  - `Orbit.java` - neu: record `(Distance radius, Turn direction, double degreesLeft)`
    mit `Turn` aus `Turn.java`,
    `random(randomness)` würfelt 3 bis 5 m, links oder rechts, 100° bis 400°
  - `Turn.java` - vorhanden (`LEFT`, `RIGHT`), wiederverwendet für Kreisrichtung und
    Seite des Vorbeisprungs. `RIGHT` heißt von oben gesehen im Uhrzeigersinn, also mit
    wachsender Peilung
  - `Silhouette.java` - neu: record `(LateralSpan body, Optional<LateralSpan> head)`,
    `centered(bodyWidth, headWidth)`, `ofOrientedBody(...)`
  - `LateralSpan.java` - neu: record `(double leftMeters, double rightMeters)`,
    `contains(double)`, `widenedBy(...)`, `anglesAt(Distance)`
  - `Position.java` - neu `ahead(Angle direction, Distance step)` (Punkt in eine
    Richtung) und `aroundBy(Position center, double degrees)` (auf dem Kreis um
    `center` weiterdrehen)
  - `WeaponKind.java` - `judge(Angle aimError, Distance distance, Silhouette)`, Breiten
    wandern in `Zombie`
  - `Bullet.java` - `Enemy` statt `Zombie`, `outcomeAgainst(Enemy)` nutzt die Silhouette
  - `AimAssist.java` - `List<Enemy>` statt `List<Position>`
  - `Round.java` - `List<Enemy> enemies`, `Kills`, Schmerzklang, Todes- und Fallklang je
    Art, Rückstoß über `knockbackFrom`, Schubsen über `shoveAwayFrom`, Schubs-Klang nur
    bei `ZOMBIE`
  - `RoundRules.java` - `EnemyBlueprint enemies`, `mostEnemiesAtOnce`, Arcade mit
    `DogKind.arcade()`, 1 Gegner, 3 s Pause, `isClearedAfter(Kills)`
  - `Kills.java` - neu: `none()`, `plus(EnemyKind)`, `total()`, `of(EnemyKind)`,
    `countedKinds()`
  - `RoundStatistics.java` - `Kills kills` statt `int zombiesKilled`
  - `Highscore.java` - vergleicht `kills().total()`
  - `Sound.java` - `DOG_PAWS_1/2`, `DOG_GROWL_1/2/3`, `DOG_BARK`, `DOG_YELP`,
    `DOG_DEATH`, `DOG_FALL`, `PUPPY_PAWS_1/2`, `PUPPY_GRUMBLE_1/2/3`, `PUPPY_YAP`,
    `PUPPY_SQUEAL`, `PUPPY_SIGH`, `PLUSH_THUMP`, Liste `DOG_GROWLS`
  - `Mood.java` - Zuordnung der Hundeklänge im niedlichen Modus
- `src/main/java/lurkingfear/game/application`
  - `SpokenStatistics.java` - Aufzählung je Art, „Keine Gegner“
  - `ShownRecord.java` - Zeile „Gegner“ und Zeilen je Art
- `src/main/java/lurkingfear/game/infrastructure`
  - `highscore/HighscoreFormat.java` - Feld `dogs=`, fehlend = 0
  - `audio/SoundFiles.java` - Dateien unter `enemies/dog/` und `cute/puppy/`
  - `audio/SoundMix.java` - Lautstärkefaktoren nach Abhören
- `src/main/webapp/sounds`
  - `enemies/dog/` - `paws-01.wav`, `paws-02.wav`, `growl-01.wav` bis `growl-03.wav`,
    `bark.wav`, `yelp.wav`, `death.wav`, `fall.wav`
  - `cute/puppy/` - `paws-01.wav`, `paws-02.wav`, `grumble-01.wav` bis
    `grumble-03.wav`, `yap.wav`, `squeal.wav`, `sigh.wav`, `plush-thump.wav`
- Wiederverwendet: `SpawnPoint.RandomEdge`, `Arena.pushedAway`, `ShoveZone`,
  `PlayerHealth`, `Randomness` mit `FixedRandomness` in den Tests, `Vibration` über die
  vorhandenen Einschlag- und Bissklänge.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Gegner als gemeinsamer Typ, Abschüsse je Art

Abhängigkeiten: keine

Der Zombie wird zum ersten `Enemy`. Die Trefferwertung läuft über `Silhouette`, und
Abschüsse werden je Art gezählt, angesagt, angezeigt und gespeichert. Am Spielverhalten
ändert sich nichts. Neu sind nur die Zeile „Gegner“ in der Rekordansicht und „Keine
Gegner“ in der Ansage.

**Aufgaben**:
- [x] `LateralSpan` und `Silhouette` test-getrieben anlegen. `Silhouette.centered(0.6,
  0.14)` liefert Körper ±0,3 m und Kopf ±0,07 m. `LateralSpan.anglesAt(distance)`
  rechnet mit `atan2`.
- [x] `WeaponKind.judge(aimError, distance, silhouette)`: Die Pistole prüft
  `distance · tan(aimError)` gegen Kopf- und Körperspanne. Die Schrotflinte prüft den
  Zielfehler gegen die Winkel der Körperspanne ±3°, unter 1 m Krit. Die bestehenden
  Fälle in `WeaponKindTest` laufen mit der Zombie-Silhouette unverändert grün.
- [x] `EnemyKind` mit Klängen anlegen. `Enemy` als sealed interface anlegen, zunächst nur
  mit `Zombie` als Umsetzung. `Zombie` umbenennen: `closeInOn` → `hunt`, `recoilFrom` →
  `shoveAwayFrom`. Neu sind `kind()`, `knockbackFrom(weapon)` (liefert
  `weapon.knockback()`) und `silhouetteSeenFrom(player)`.
- [x] `EnemyBlueprint` anlegen, `ZombieKind` setzt es um. In `RoundRules` wird
  `zombieKind` zu `enemies` und `mostZombiesAtOnce` zu `mostEnemiesAtOnce`.
- [x] `Bullet`, `AimAssist` und `Round` auf `Enemy` umstellen. `Round.strike` nutzt
  `kind().deathSound()`, `kind().fallSound()` und `kind().painSound()`.
  `Round.shoveAwayAround` ruft `shoveAwayFrom` und plant `ZOMBIE_SHOVE` nur, wenn der
  Beißer ein `ZOMBIE` ist. Dafür trägt `Bite` die `EnemyKind` des Beißers.
- [x] `Kills` test-getrieben anlegen. `RoundStatistics` bekommt `Kills`. `Round.bury`
  zählt `kills.plus(dead.kind())`. `RoundRules.isClearedAfter` und `Highscore` nutzen
  `total()`.
- [x] `SpokenStatistics`: Aufzählung je Art mit „und“ bzw. „A, B und C“, Namen
  „Zombie/Zombies“, „Hund/Hunde“, niedlich „Einhorn/Einhörner“, „Welpe/Welpen“. Ohne
  Abschuss „Keine Gegner“.
- [x] `ShownRecord`: Zeile „Gegner“ mit Summe, danach die Zeilen je Art aus
  `countedKinds()`.
- [x] `HighscoreFormat`: schreibt `zombies=` und `dogs=`, liest ein fehlendes `dogs=` als
  0.
- [x] Alle Tests, die `RoundStatistics` mit einer Zahl bauen, auf `Kills` umstellen
  (`PlayGameTest`, `ShownRecordTest`, `SpokenStatisticsTest`, `HighscoreTest`,
  `RoundTest`, `HighscoreFormatTest`).
- [x] `docs/design.md`: Abschnitte „Mehrere Ziele“, Trefferwertung und Highscore auf
  Gegner, Silhouette und Zählung je Art anpassen.

**Automatisierte Verifikation**:
- [x] `SilhouetteTest`, `LateralSpanTest`: zentrierte Spannen und Winkel auf 2 m und
  10 m.
- [x] `WeaponKindTest`: Alle bisherigen Erwartungen gelten mit `Silhouette.centered(0.6,
  0.14)`. Neu: Ein seitlich versetzter Kopf gibt einen Krit nur bei passendem
  Zielfehler, und eine Silhouette ohne Kopf gibt mit der Pistole nie einen Krit.
- [x] `ZombieTest`, `RoundTest`, `BulletTest` und `AimAssistTest` laufen nach dem
  Umbenennen ohne geänderte Erwartungen grün. Ausnahme ist die Form der Statistik.
- [x] `KillsTest`: `total`, `of`, Reihenfolge von `countedKinds` (absteigend, Gleichstand
  Zombie vor Hund), keine Arten mit 0.
- [x] `SpokenStatisticsTest`: „2 Zombies in …“, „5 Hunde und 2 Zombies in …“, „1 Hund
  und 1 Zombie in …“, „Keine Gegner in …“, niedlich „5 Welpen und 2 Einhörner in …“.
- [x] `ShownRecordTest`: Zeilen „Gegner 7“, „Hunde 5“, „Zombies 2“, dann Dauer bis
  Datum. Ohne Hunde gibt es keine Zeile „Hunde“, ohne Abschüsse nur „Gegner 0“.
- [x] `HighscoreTest`: Die Summe entscheidet, bei Gleichstand die kürzere Dauer.
- [x] `HighscoreFormatTest`: Schreiben und Lesen mit `dogs=` und Lesen eines alten
  Eintrags ohne `dogs=`.
- [x] `gradlew spotlessApply`, `gradlew check -x test`, `gradlew test` und
  `gradlew build` laufen grün, ebenso der `ArchitectureTest`.

**Manuelle Verifikation**:
- [ ] Highscore-Ansicht öffnen: Der bisherige Rekord erscheint mit „Gegner“ und
  „Zombies“ in gleicher Zahl.
- [ ] Eine Tutorial-Runde schaffen: Die Ansage nennt „5 Zombies in …“.

### Phase 2: Zombiehund im Arcade mit gruseligen Klängen

Abhängigkeiten: Phase 1

Der Hund mit allen Phasen, seiner Silhouette und seinen Klängen. Arcade läuft nur mit
ihm.

**Aufgaben**:
- [x] `Position.ahead(direction, step)` und `Position.aroundBy(center, degrees)`
  test-getrieben ergänzen.
- [x] `Orbit` test-getrieben anlegen: Bei `fraction` 0 ergibt sich 3 m und die kleinste
  Weite 100°, bei knapp 1 ergeben sich 5 m und 400°. Die Richtung wird je nach
  `fraction` links oder rechts. Dazu `advancedBy(degrees)` und `isComplete()`.
- [x] `DogKind` mit `arcade()` (2 m/s, 3 bis 5 Treffer) als `EnemyBlueprint`.
- [x] `Dog` test-getrieben, Phase für Phase:
  - `APPROACHING`: 2 m/s auf den Spieler zu, Ausrichtung zum Spieler. Bei 2 m Abstand
    folgt `LEAPING`, und ein Bellen wird vorgemerkt.
  - `LEAPING`: 2,5 m/s auf den Spieler zu. Bei 0,5 m liefert `hunt` einen `Bite` und
    wechselt in `LEAPING_PAST`. Das Ziel liegt 2 m hinter dem Spieler, gedreht um 10° bis
    25° nach links oder rechts.
  - `LEAPING_PAST`: 2,5 m/s zum Landepunkt, danach `RUNNING_OFF` mit neu gewürfeltem
    `Orbit`.
  - `RUNNING_OFF`: 2 m/s in Richtung des Vorbeisprungs, bis der Abstand den Radius
    erreicht. Danach folgt `CIRCLING`.
  - `REACHING_ORBIT`: 2 m/s geradewegs zum Spieler hin oder von ihm weg, bis der Abstand
    den Radius erreicht. Danach folgt `CIRCLING`.
  - `CIRCLING`: Je Frame dreht er sich um `Weg / Radius` im Bogenmaß um den Spieler, die
    Ausrichtung folgt der Tangente. Ist die Weite gekreist, folgt `APPROACHING`.
  - `DAZED`: 1 s ohne Bewegung, danach geht es weiter wie im Zielbild beschrieben.
  - `knockbackFrom`: in `LEAPING` 3 m (Pistole) bzw. 5 m (Schrotflinte), sonst
    `weapon.knockback()`.
  - `stagger`: Position übernehmen, dann `DAZED`. Kam er aus `LEAPING`, folgt danach ein
    neuer `Orbit` mit `REACHING_ORBIT`.
  - `shoveAwayFrom`: tut nichts.
  - `silhouetteSeenFrom(player)`: Formel aus dem Zielbild, ohne Kopf bei |φ| < 45°.
  - `soundsDue`: das vorgemerkte Bellen, beim ersten Aufruf das Erscheinungs-Bellen.
    In laufenden Phasen (`APPROACHING`, `RUNNING_OFF`, `REACHING_ORBIT`, `CIRCLING`)
    Pfoten alle 250 bis 350 ms im Wechsel und Knurren alle 1,5 bis 3 s. Beim Absprung
    und beim Benommensein werden Pfoten und Knurren auf das Ende der Phase verschoben.
- [x] `RoundRules.arcade()`: `DogKind.arcade()`, höchstens 1 Gegner, Spawnpause fest 3 s.
  Die nicht mehr genutzten Arcade-Konstanten für 8 Zombies und 3 bis 10 s fallen weg.
- [x] `Sound` um die zehn `DOG_…`-Werte und `DOG_GROWLS` ergänzen.
- [x] Klänge beschaffen: CC0-Aufnahmen für Pfoten und Krallen, Knurren, Bellen,
  Aufjaulen, Sterbejaulen und Fall, möglichst von einem Dobermann oder ähnlich großen
  Hund. Originale nach `audio-sources/dog/`, mit `ffmpeg` mono, 44,1 kHz, gekürzt und
  angeglichen nach `src/main/webapp/sounds/enemies/dog/`. Fehlt eine passende Quelle,
  anhalten und den Nutzer fragen.
- [x] `SoundFiles` und `SoundMix` ergänzen. Die Lautstärken orientieren sich am Zombie
  (Schlurfen 3, Fall 3,5) und werden nach dem Abhören angepasst.
- [x] `SoundFilesTest`: Auch jeder Klang unter `sounds/enemies/dog/` ist mono.
- [x] `docs/design.md`: neuer Abschnitt „Zombiehund“ mit Verhalten, Maßen, Trefferzonen
  und Klängen samt Quellen. Im Arcade-Abschnitt steht der Hunde-Test statt der Horde.
- [x] `docs/notes.txt` unter TODO anhängen, ohne Bestehendes zu ändern:
  - `- Arcade wieder mit Zombies und Hunden gemischt spielen (LF-023 testet nur einen Hund).`
  - `- Hund: gelegentlicher Richtungswechsel beim Kreisen (in LF-023 ausgeklammert).`

**Automatisierte Verifikation**:
- [x] `PositionTest`: `ahead` und `aroundBy` für 90° und −90°.
- [x] `OrbitTest`: Grenzen von Radius und Weite, Richtung, Restweite.
- [x] `DogTest` mit `FixedRandomness` und festen Zeitpunkten:
  - Von 9,5 m ist er nach 3,75 s bei 2 m und in `LEAPING`, ein Bellen ist fällig.
  - 0,6 s nach dem Absprung liefert `hunt` einen `Bite` an der Stelle 0,5 m vor dem
    Spieler.
  - Nach dem Vorbeisprung liegt er 2 m hinter dem Spieler, abgewichen um 10° bei
    `fraction` 0.
  - Er läuft bis zum Radius weiter und kreist 100° bei 3 m in etwa 2,6 s.
  - Nach dem Kreisen nähert er sich wieder und springt erneut.
  - Ein Pistolentreffer im Sprung ergibt `knockbackFrom` 3 m, die Schrotflinte 5 m.
    Außerhalb des Sprungs ergeben sie 0 bzw. 1,5 m.
  - Nach `stagger` ruht er 1 s ohne Pfoten und Knurren. Danach kreist er weiter bzw.
    würfelt nach einem Sprungtreffer neu.
  - Pfoten kommen im Abstand von 250 bis 350 ms im Wechsel, Knurren alle 1,5 bis 3 s,
    beides nicht in `LEAPING`, `LEAPING_PAST` und `DAZED`.
  - Silhouette frontal: Körper ±0,2 m, Kopf ±0,07 m. Seitlich nach rechts: Körper
    ±0,5 m, Kopf +0,36 bis +0,5 m. Von hinten: Körper ±0,2 m, kein Kopf. Bei 45° genau
    gibt es einen Kopf, darunter keinen.
  - Er hat 3 Lebenspunkte bei `fraction` 0 und 5 bei knapp 1.
- [x] `RoundTest` (Arcade): Beim Start ist genau ein Hund da. 3 s nach seinem Tod
  erscheint der nächste, vorher keiner. Ein Hundebiss kostet ein Leben ohne
  `ZOMBIE_SHOVE`. Ein überlebter Treffer spielt `DOG_YELP`. Der tödliche Treffer spielt
  `DOG_DEATH` und 1 s später `DOG_FALL`. Ein Pistolentreffer im Sprung verhindert den
  Biss.
- [x] `RoundRulesTest`: Arcade mit `DogKind`, höchstens 1 Gegner, 3 s Pause.
- [x] `AimAssistTest`: Bei einem seitlich kreisenden Hund piept die Zielhilfe auf dem
  vorderen Ende, nicht auf der Körpermitte.
- [x] `SoundFilesTest`: Jede Hundedatei existiert und ist mono.
- [x] `gradlew spotlessApply`, `gradlew check -x test`, `gradlew test` und
  `gradlew build` laufen grün.

**Manuelle Verifikation** (mit Kopfhörern im Arcade-Level, gruselig):
- [ ] Der Hund bellt beim Erscheinen und ist über Pfoten und Knurren aus seiner Richtung
  zu hören, beim Herannahen lauter werdend.
- [ ] Das Bellen beim Absprung ist klar als Warnung erkennbar, und ein Schuss im Sprung
  ist machbar und wirft ihn hörbar zurück.
- [ ] Nach einem Biss ist der Vorbeisprung nach hinten links oder rechts zu hören, danach
  das Kreisen in gleichbleibender Entfernung.
- [ ] Ein Krit gelingt beim kreisenden Hund nur auf das vordere Ende, und die Zielhilfe
  piept dort.
- [ ] Aufjaulen, Sterbejaulen und Fall klingen nach einem großen Hund und sind in der
  Lautstärke stimmig zu Schüssen und Einschlägen.
- [ ] Am Rundenende nennt die Ansage die getöteten Hunde, und die Rekordansicht zeigt
  „Gegner“ und „Hunde“.

### Phase 3: Welpenklänge im niedlichen Modus

Abhängigkeiten: Phase 2

Im niedlichen Modus wird der Hund hörbar zum Welpen.

**Aufgaben**:
- [x] `Sound` um `PUPPY_PAWS_1/2`, `PUPPY_GRUMBLE_1/2/3`, `PUPPY_YAP`, `PUPPY_SQUEAL`,
  `PUPPY_SIGH` und `PLUSH_THUMP` ergänzen.
- [x] `Mood.cuteVoiceOf` test-getrieben: `DOG_PAWS_n` → `PUPPY_PAWS_n`, `DOG_GROWL_n` →
  `PUPPY_GRUMBLE_n`, `DOG_BARK` → `PUPPY_YAP`, `DOG_YELP` → `PUPPY_SQUEAL`, `DOG_DEATH`
  → `PUPPY_SIGH`, `DOG_FALL` → `PLUSH_THUMP`. Der Biss bleibt `ZOMBIE_BITE` →
  `UNICORN_KISS`.
- [x] Klänge beschaffen: CC0-Aufnahmen von Welpen für Tapsen, Grummeln, Kläffen, Fiepen
  und Seufzen. Das Seufzen wird mit einem kurzen Glitzer-Tusch kombiniert, etwa aus
  `fairy-dust-small.wav`. Der Plüsch-Plumps ist ein weicher, dumpfer Aufprall. Originale
  nach `audio-sources/cute/puppy/`, fertige Dateien mono, 44,1 kHz, nach
  `src/main/webapp/sounds/cute/puppy/`. Fehlt eine passende Quelle, anhalten und den
  Nutzer fragen.
- [x] `SoundFiles` und `SoundMix` ergänzen.
- [x] `docs/design.md`: Abschnitt zum niedlichen Modus um die Welpenklänge samt Quellen
  ergänzen.

**Automatisierte Verifikation**:
- [x] `MoodTest`: Jede Hundeklang-Zuordnung im niedlichen Modus. Im gruseligen Modus
  bleiben die Hundeklänge unverändert.
- [x] `SoundFilesTest`: Jede Welpendatei existiert und ist mono.
- [x] `gradlew spotlessApply`, `gradlew check -x test`, `gradlew test` und
  `gradlew build` laufen grün.

**Manuelle Verifikation** (mit Kopfhörern im Arcade-Level, niedlich):
- [ ] Tapsen, Grummeln und Kläffen klingen nach einem Welpen und verraten Richtung und
  Entfernung so gut wie im gruseligen Modus.
- [ ] Ein Treffer bringt ein kurzes Fiepen, das nicht klagend wirkt.
- [ ] Beim Tod erklingt ein zufriedenes Seufzen mit Glitzer und kein Jaulen, danach ein
  weicher Plumps.
- [ ] Ein Biss klingt als Kussschmatzer, und die Ansage am Ende nennt „Welpen“.

## Notizen zur Umsetzung

- Phase 1: Todes-, Fall-, Schmerz- und Schubs-Klang hängen am Gegner (`Enemy.deathSound`,
  `fallSound`, `painSound`, `shoveSound`) statt an `EnemyKind`. So braucht Phase 1 noch
  keine Hundeklänge. `EnemyKind` ist nur der Schlüssel für Zählung und Namen.
- Phase 1: `Bite` bleibt unverändert. `Round` kennt den Beißer aus der Schleife und fragt
  ihn nach seinem Schubs-Klang.
- Phase 1: `RoundRules.isClearedAfter` nimmt weiter eine Zahl, `Round` übergibt
  `kills.total()`. Die Zählung einer Art heißt `Kills.countOf`. `zombieSpawn` heißt jetzt
  `enemySpawn`.
- Phase 1: Die Zielhilfe prüft statt `aimError.reducedBy(0.3°)` den Zielwinkel und die um
  0,3° nach links und rechts verschobenen Winkel. Für mittige Köpfe ist das gleichwertig,
  für den seitlich versetzten Hundekopf ist nur das richtig.
- Phase 1: Die Rekord- und Ansagenamen stehen in `application/EnemyNames`.
- Phase 2: Für Hundepfoten gab es keine CC0-Aufnahme (nur CC-BY). Die Pfoten sind aus
  Kenney-Schritten, höher gestimmt und mit synthetischem Krallenklicken, gebaut. Das
  Bellen stammt von einem Deutschen Schäferhund (BigSoundBank 0112), Knurren von
  qubodup, Jaulen von pauliuw (OpenGameArt). Quellen in `docs/design.md`.
- Phase 2: Die Zombie-Tests in `RoundTest` laufen über `ZombieArcade` (Test-Hilfe mit den
  alten Arcade-Regeln). `PlayGameTest` spielt Arcade in 100-ms-Frames bis zum
  gesuchten Klang, weil der Hund je Frame nur bis zum Ende seiner Phase kommt. Der erste
  Biss fällt nach 4,4 s, der Tod nach 15,2 s.
- Nach der ersten Abhörrunde: Der Hund greift nicht mehr sofort frontal an. Er beginnt in
  `REACHING_ORBIT`, läuft bis auf seinen Radius heran und kreist zuerst. Der erste Biss
  ohne Gegenwehr fällt im Spieltest nach 7,1 s, der Tod nach 17,9 s. Das Bellen ist
  2 Halbtöne tiefer und spielt mit Faktor 3.
- Nach der zweiten Abhörrunde: Ein Rückstoß lässt den Hund 0,3 s später mit dem
  Zombie-Fall aufschlagen. Das Knurren wandert über `Emitter` und `SoundStage.follow` mit
  dem Hund mit.
- Nach der dritten Abhörrunde: Nach einem Rückstoß bleibt der Hund 2 s statt 1 s liegen.
- Phase 3: Für Welpen gab es nur ein CC0-Kläffen (technopeasant). Tapsen, Grummeln,
  Fiepen und Seufzen sind aus den Hundeaufnahmen höher gestimmt, das Seufzen aus dem
  Hecheln zweier Hunde (BigSoundBank 1547). Die Welpenklänge entstehen im selben Skript
  wie die Hundeklänge.
- Phase 2: Der Fall-Klang nutzt `dropLeather` statt eines Hundeklangs, weil es keinen
  passenden CC0-Aufprall eines Hundes gab.

## Verweise

- `docs/notes.txt`, TODO „Gegner > Dog“
- `docs/agents/plans/2026-12-23-zombie-horde.md` (LF-010): Biss, Schubsen, mehrere Ziele
- `docs/agents/plans/2026-12-23-schrotflinten-rueckstoss.md`: Rückstoß und Benommenheit
- `docs/agents/plans/2026-12-24-stimmung-niedlich.md` (LF-020): Klangbeschaffung und
  niedliche Zuordnung
- `docs/agents/plans/2026-12-24-tutorial-gang-und-zielhilfe.md` (LF-018): Zielhilfe
- BigSoundBank „Barking dog 1“: https://bigsoundbank.com/barking-dog-s0916.html
- OpenGameArt „dog growl“: https://opengameart.org/content/dog-growl
- OpenGameArt „dog snarl grunt grumble“:
  https://opengameart.org/content/dog-snarl-grunt-grumble
- OpenGameArt „dog sounds“: https://opengameart.org/content/dog-sounds
