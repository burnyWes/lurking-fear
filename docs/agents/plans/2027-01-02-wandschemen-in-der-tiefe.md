---
date: 2027-01-02T14:20:43.198042+00:00
git_commit: 2081b7420f095643d1a3814718880929bf6bc828
branch: main
story: LF-056
topic: "Wandschemen verlaufen mit dem Abstand in den Hintergrund"
tags: [plan, display, effects, walls, page, domain]
status: ready
---

# PLAN: LF-056 — Wandschemen in der Tiefe

Je weiter eine Wand weg ist, desto schemenhafter wird ihr Schemen: Er wird früher und gleichmäßiger blasser und verliert seinen satten Kern. Aus der Nähe ist er ein kräftiger Streifen, aus der Ferne nur noch ein weicher Hauch. Die Reichweite bleibt bei 1 m, das Wandsummen klingt unverändert.

## Akzeptanzkriterien

- Die Wandschemen reichen weiter nur bis 1 m und bleiben an das Wandsummen gekoppelt. Das Summen klingt genau wie bisher (Lautstärke = Quadrat der Nähe).
- Die Nähe ist 1 bei 0,1 m und 0 bei 1 m, dazwischen linear.
- Die Deckkraft eines Schemens ist Nähe × Sichtbarkeit am Bildrand. Zum Beispiel 0,56 bei 0,5 m und 0,28 bei 0,75 m geradeaus.
- Die Breite wächst linear mit der Nähe von 20 % auf 100 % der Bildschirmbreite.
- Der satte Kern des Streifens wächst linear mit der Nähe:
  - Bei Nähe 1 reicht er von 20 % bis 80 % der Streifenbreite.
  - Bei Nähe 0 schrumpft er auf einen Punkt in der Mitte (50 %).
  - Außerhalb des Kerns läuft der Streifen zu seinen Kanten hin durchsichtig aus.
- Höhe je Barriere, Lage nach Winkel, das Ausblenden zwischen 90° und 110°, Farben, Invertieren, Ebenen sowie das Verschwinden in Pause und nach Rundenende bleiben unverändert.

## Wesentliche Entscheidungen und Abwägungen

1. **Die Reichweite bleibt bei 1 m:** Die Schemen entstehen weiter nur aus `WallHum`.
   - Warum: Der Eingriff ist klein, und der abgestimmte Klang bleibt unberührt.
   - Auswirkung: Eine eigene Sichtweite von etwa 4 m, unabhängig vom Summen, ist die Reserve-Idee, falls das hier nicht tief genug wirkt.
2. **Blasser und an den Kanten weicher statt Weichzeichner:** Es gibt kein `filter: blur()`.
   - Warum: Ein Weichzeichner, der sich in jedem Bild ändert, kostet auf dem Handy spürbar Leistung. Ein Verlauf mit wandernden Stopps ist billig.
   - Auswirkung: Die Unschärfe gibt es nur seitlich, oben und unten nicht.
3. **Deckkraft und Breite folgen linear der Nähe:** Bisher folgten sie der quadratischen Lautstärke.
   - Warum: Eine Wand ist früher als Hauch da und klingt bei 1 m ohne Sprung aus.
4. **Der Kern reicht nah von 20 % bis 80 % und schrumpft fern auf nichts:** Neues Feld `coreShare = 0.6 * nearness` in `WallShade`.
   - Warum: Die Spanne ist groß. Bei 0,5 m (Nähe ≈ 0,44, Kern ≈ 37 % bis 63 %) sieht es etwa aus wie heute mit 35 % bis 65 %.
   - Auswirkung: `PageEffects` setzt je Schemen die CSS-Variablen `--core-start` und `--core-end`, und der Verlauf von `.shade` greift darauf zu.
5. **Neues Value Object `Nearness`, `WallHum` trägt die Nähe:** `WallHum.loudness()` leitet die Lautstärke als Quadrat der Nähe ab.
   - Warum: Die Kurve für den Ton steht an einer Stelle, und das Bild hängt nicht von ihr ab. Die Grenzen 0,1 m und 1 m stehen weiter nur in `Arena`.
   - Auswirkung: Die Aufrufer von `hum.loudness()` (`WebAudioSoundStage`, `ArenaTest`) bleiben unverändert. Wo heute ein `WallHum` entsteht (`Arena`, `WallShadeTest`), wird künftig eine Nähe übergeben.

## Ausgangslage

```
Arena.wallHumsAround ──► WallHum(Punkt, Loudness, Barrier)
                              │
SeenSoundStage.hum ──► WallShade.of ──► Display.shade ──► PageEffects #shades (div-Pool)
                   └──► Ton (WebAudioSoundStage, hum.loudness())
```

- `Arena.humLoudnessAt` (`Arena.java:733-741`) berechnet die Nähe linear zwischen 0,1 m und 1 m und gibt ihr Quadrat als `Loudness` zurück. Die Nähe selbst geht dabei verloren.
- `WallShade.of` (`WallShade.java:12-25`): Die Deckkraft ist Lautstärke × Sichtbarkeit, die Breite ist `0.2 + 0.8 * loudness`.
- `.shade` (`index.html:127`) hat einen festen Verlauf: `transparent, var(--wall-shade) 35%, var(--wall-shade) 65%, transparent`.
- `PageEffects.placeShade` (`PageEffects.java:175-189`) setzt `left`, `width`, `top` und `opacity`.

## Zielbild

```
Arena.wallHumsAround ──► WallHum(Punkt, Nearness, Barrier)
                              │   loudness() = Nearness²
SeenSoundStage.hum ──► WallShade.of (Nähe linear, coreShare) ──► PageEffects (--core-start/--core-end)
                   └──► Ton (unverändert über hum.loudness())
```

Ein Schemen geradeaus, von nah nach fern:

Nah (0,1 m), Kern 20 % bis 80 %, volle Breite, Deckkraft 1:
```
|  ░▓████████████▓░  |
```

Mitte (0,5 m), Kern etwa 37 % bis 63 %, Breite etwa 56 %, Deckkraft 0,56:
```
|    ░▒▓██████▓▒░    |
```

Fern (0,9 m), Kern etwa 47 % bis 53 %, Breite etwa 29 %, Deckkraft 0,11:
```
|      ░░▒▒▒▒░░      |
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Nearness.java` (neu): `record Nearness(double fraction)`
    - Prüft, dass der Wert zwischen 0 und 1 liegt, wie `Loudness`.
    - Konstanten `NONE` und `FULL`, dazu `isNone()`.
    - `loudness()` liefert `new Loudness(fraction * fraction)`.
  - `WallHum.java`: `record WallHum(Position source, Nearness nearness, Barrier barrier)` mit `Loudness loudness()`, das an `nearness.loudness()` weitergibt.
  - `Arena.java`: `humLoudnessAt` wird zu `humNearnessAt(Distance)` und liefert `Nearness`. `wallHumsAround` prüft `isNone()` statt `isSilent()`.
  - `WallShade.java`: `record WallShade(double centerShare, double widthShare, double opacity, double heightShare, double coreShare)`
    - Nutzt `hum.nearness().fraction()` statt der Lautstärke.
    - `coreShare = WIDEST_CORE * nearness` mit `WIDEST_CORE = 0.6`.
- `src/main/java/lurkingfear/game/infrastructure/page`
  - `PageEffects.java`: `placeShade` bekommt zusätzlich `coreStartPercent` und `coreEndPercent` und setzt sie per `style.setProperty('--core-start', …)` und `style.setProperty('--core-end', …)`.
    - `coreStartPercent = (0.5 - coreShare / 2) * PERCENT`
    - `coreEndPercent = (0.5 + coreShare / 2) * PERCENT`
- `src/main/webapp/index.html`
  - `.shade`: `background: linear-gradient(to right, transparent, var(--wall-shade) var(--core-start, 35%), var(--wall-shade) var(--core-end, 65%), transparent);`
- `src/test/java/lurkingfear/game/domain`: `WallShadeTest`, `ArenaTest`, neu `NearnessTest`
- `src/test/java/lurkingfear/game/infrastructure/page/PageLayoutTest.java`: Verlauf von `.shade` nutzt die Kern-Variablen.
- `docs/design.md`: Unterabschnitt „Wandschemen“ (`design.md:444-461`)

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Schemen verblassen linear mit dem Abstand

Abhängigkeiten: keine

`WallHum` trägt die Nähe. Der Ton bleibt gleich, die Schemen werden linear mit der Nähe blasser und schmaler.

**Aufgaben**:
- [ ] `domain/NearnessTest` (zuerst rot):
  - Werte unter 0 oder über 1 werden abgelehnt.
  - `new Nearness(0.5).loudness()` ist `new Loudness(0.25)`.
  - `Nearness.NONE.isNone()` ist wahr, `Nearness.FULL.isNone()` ist falsch.
- [ ] `domain/Nearness.java` anlegen, bis `NearnessTest` grün ist.
- [ ] `ArenaTest` (zuerst rot durch die fehlende Methode):
  - `the_walls_beside_the_corridor_hum_at_about_thirty_percent` bleibt inhaltlich gleich (0,309) und prüft zusätzlich `hum.nearness().fraction()` ≈ 0,556.
  - `walls_one_meter_away_or_farther_stay_silent` bleibt bei `(0.3 / 0.9)²` für die Lautstärke und prüft zusätzlich die Nähe `0.3 / 0.9`.
- [ ] `domain/WallHum.java` auf `Nearness` umstellen, mit `loudness()`. `Arena.humLoudnessAt` wird zu `humNearnessAt`, `wallHumsAround` übergibt die Nähe. `ArenaTest` ist grün.
- [ ] `WallShadeTest` auf `Nearness` umstellen (zuerst rot):
  - Der Helfer `shadeOf` nimmt `Nearness` statt `Loudness`.
  - `a_quieter_wall_is_narrower_and_fainter` wird zu `a_farther_wall_is_narrower_and_fainter`: Nähe 0,3 ergibt Breite 0,44 und Deckkraft 0,3.
  - Neu `the_shade_fades_linearly_with_nearness_while_the_hum_fades_by_its_square`: Aus `new WallHum(wallAt(0), new Nearness(0.5), Barrier.WALL)` entsteht ein Schemen mit Deckkraft 0,5. Die Lautstärke des Summens ist 0,25.
  - `a_silent_wall_casts_no_shade` nutzt `Nearness.NONE`.
  - `an_obstacle_keeps_the_place_width_and_opacity_of_a_wall` nutzt `new Nearness(0.3)`.
- [ ] `domain/WallShade.java`: Deckkraft und Breite aus `hum.nearness().fraction()` berechnen. `WallShadeTest` ist grün.
- [ ] `docs/design.md`, „Wandschemen“: Die Deckkraft ist die Nähe (linear zwischen 0,1 m und 1 m) mal die Sichtbarkeit, die Breite wächst linear mit der Nähe. Das Summen folgt weiter dem Quadrat der Nähe. Verweis auf Plan LF-056.

**Automatisierte Verifikation**:
- [ ] `gradlew test` ist grün, insbesondere `NearnessTest`, `ArenaTest`, `WallShadeTest` und die Schemen-Fälle in `PlayGameTest`.
- [ ] `gradlew check -x test` ist grün, einschließlich Architekturtest.

**Manuelle Verifikation**:
- [ ] In Level 1 taucht eine Wand beim Zugehen schon bei etwa 0,8 m als blasser Hauch auf und wird gleichmäßig kräftiger.
- [ ] Bei 1 m verschwindet der Schemen ohne sichtbaren Sprung.
- [ ] Das Wandsummen klingt wie vorher.

### Phase 2: Die Kanten werden mit dem Abstand weicher

Abhängigkeiten: Phase 1

Der satte Kern des Streifens wächst mit der Nähe. Fern bleibt nur ein weicher Hauch.

**Aufgaben**:
- [ ] `WallShadeTest` (zuerst rot):
  - Neu `a_wall_right_before_you_has_a_wide_solid_core`: Bei `Nearness.FULL` ist `coreShare` 0,6.
  - Neu `a_distant_wall_loses_its_solid_core`: Bei Nähe 0,1 ist `coreShare` 0,06. Bei Nähe 0,5 ist er 0,3.
  - Neu `an_obstacle_keeps_the_core_of_a_wall`: Ein `Barrier.SMALL` hat denselben `coreShare` wie eine Wand.
- [ ] `domain/WallShade.java`: Feld `coreShare` mit `WIDEST_CORE = 0.6` ergänzen. `WallShadeTest` ist grün.
- [ ] `PageEffects.shade` und `placeShade`: `--core-start` und `--core-end` in Prozent über `style.setProperty` setzen.
- [ ] `index.html`: Der Verlauf von `.shade` nutzt `var(--core-start, 35%)` und `var(--core-end, 65%)`.
- [ ] `PageLayoutTest`: Neu `the_wall_shade_core_follows_the_nearness`. Die Regel `.shade` enthält `var(--core-start` und `var(--core-end`. `the_wall_shade_is_painted_in_its_own_color` bleibt grün.
- [ ] `docs/design.md`, „Wandschemen“: Der satte Kern reicht nah von 20 % bis 80 % und schrumpft mit dem Abstand linear auf einen Punkt in der Mitte. Er wird über die CSS-Variablen `--core-start` und `--core-end` gesetzt. Es gibt bewusst keinen Weichzeichner.

**Automatisierte Verifikation**:
- [ ] `gradlew test` ist grün, insbesondere `WallShadeTest`, `PageLayoutTest` und `PagePaletteTest`.
- [ ] `gradlew check -x test` und `gradlew build` sind grün.

**Manuelle Verifikation**:
- [ ] Aus der Ferne ist ein Schemen ein weicher Hauch ohne Kante, direkt an der Wand ein satter Streifen mit kurzem Verlauf.
- [ ] In einem Gang sind die Wände links und rechts als weiche, blasse Schemen zu sehen. Text bleibt lesbar.
- [ ] Im invertierten Modus verhalten sich die sandfarbenen Schemen genauso.
- [ ] Hindernisse mit zwei Dritteln und einem Drittel Höhe werden ebenso weich.
- [ ] Das Spiel läuft auf dem Handy flüssig wie vorher.

## Notizen zur Umsetzung

- Reserve-Idee, falls die Tiefe nicht reicht: eine eigene Sichtweite der Wände von etwa 4 m, unabhängig vom Summen, mit einer eigenen Abfrage in `Arena`.

## Verweise

- `docs/agents/plans/2026-12-28-wandschemen.md` (LF-039): Ursprung der Wandschemen
- `docs/design.md`, Abschnitt „Wandschemen“
- `src/main/java/lurkingfear/game/domain/Arena.java:636` (`wallHumsAround`) und `:733` (`humLoudnessAt`)
- `src/main/java/lurkingfear/game/domain/WallShade.java`
- `src/main/java/lurkingfear/game/infrastructure/page/PageEffects.java:88` (`shade`) und `:175` (`placeShade`)
- `src/main/webapp/index.html:127` (`.shade`)
