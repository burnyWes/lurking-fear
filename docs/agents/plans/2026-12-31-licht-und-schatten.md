---
date: 2026-12-31T14:03:46.607153+00:00
git_commit: 4706f9f50a8b6c6148ccec96c80d14934ea532c7
branch: main
story: LF-047
topic: "Licht und Schatten: flackernde Neonröhren und Fensterlicht"
tags: [plan, display, effects, fixtures, page]
status: ready
---

# PLAN: LF-047 — Licht und Schatten

Die Raumelemente werden sichtbar, so verschwommen, wie ein Blinder sie wahrnimmt:

- Flackert eine Neonröhre, blitzt zu jedem Knacks ein weicher Lichtfleck auf. Er ist schwächer als der Mündungsblitz und liegt in der Richtung der Röhre.
- Fenster sind ruhige, kalte, graublaue Vierecke auf Augenhöhe, aus der Nähe mit einem Lichtfleck auf dem Boden davor.

Draußen ist eine regnerische Nacht mit Stadtschein.

## Akzeptanzkriterien

**Röhrenblitz**
- Flackert eine frei sichtbare Röhre, erscheint zu jedem Knacks des Klangs ein kurzer, verschwommener Lichtfleck in `--ink`. Er ist in etwa 20 ms hell und in etwa 150 ms wieder aus.
  - `neon-flicker-01`: ein Blitz nach 50 ms.
  - `neon-flicker-02`: Blitze nach 50, 370 und 920 ms.
- Die waagrechte Lage folgt dem Winkel zur Blickrichtung: 0° liegt in der Mitte, ±90° am Bildschirmrand. Zwischen 90° und 110° bleibt der Blitz am Rand und blendet linear aus, ab 110° ist er nicht zu sehen.
- Der helle Kern sitzt in der oberen Bildhälfte, bei 25 % der Höhe.
- Die Deckkraft ist höchstens 0,5 und folgt der Lautstärke des Flackerns. Sie ist 0 ab 8 m.
- Die Breite wächst mit der Lautstärke linear von 20 % auf 60 % der Bildschirmbreite.
- Liegt eine Wand zwischen Spieler und Röhre (`muffled`), blitzt nichts.
- Lage und Stärke werden beim Einsatz festgelegt und wandern beim Drehen nicht mit.
- Mehrere Röhren können gleichzeitig blitzen.

**Fensterlicht**
- Jedes frei sichtbare Fenster erscheint als verschwommenes Viereck in `--window-glow` (`#2e3a52`, invertiert das Komplement `#d1c5ad`) auf Augenhöhe, also mittig in der Höhe.
- Die Deckkraft des Vierecks ist fest 0,3 und hängt nicht vom Abstand ab. Es gibt keine Abstandsgrenze, nur die Sicht zählt.
- Das Fenster ist 0,8 m breit und sitzt mittig auf seiner Wandkante.
  - Die linke und die rechte Bildkante ergeben sich aus den Winkeln der beiden Fensterkanten, mit derselben Winkelabbildung wie oben.
  - Bei schrägem Blick wird das Fenster von selbst schmaler.
  - Die Höhe ist 1,5 × die Breite.
- Liegen beide Fensterkanten über 110° von der Blickrichtung entfernt, ist das Fenster nicht zu sehen. Kanten zwischen 90° und 110° werden am Rand festgehalten.
- Bis 3 m Abstand liegt in der unteren Bildhälfte ein breiter Lichtfleck. Er ist doppelt so breit wie das Fenster, liegt waagrecht unter dessen Mitte und hat eine Deckkraft von 0,15, die linear auf 0 bei 3 m fällt.

**Für beide**
- Die Ebenen von unten nach oben: `#shades`, `#windows`, `#tubes`, `#muzzle`, `#pulse`, `#vignette`, dann der Inhalt.
- In der Pause, nach Rundenende und beim Wechsel auf einen anderen Bildschirm verschwindet alles. Tutorial und Arcade haben weder Röhren noch Fenster.
- Im niedlichen Modus blitzt und leuchtet es genauso. Es gibt keinen Schalter.
- `docs/notes.txt` hat zwei neue TODO-Einträge: Gewitter und Schattenrisse von Gegnern vor Fenstern.

## Wesentliche Entscheidungen und Abwägungen

1. **Röhrenblitz verortet wie die Wandschemen:** Lage nach dem Winkel zur Blickrichtung, Ausblenden zwischen 90° und 110°.
   - Warum: Das Bild erzählt dasselbe wie der Raumklang.
   - Auswirkung: Die Winkelabbildung von `WallShade` wird gemeinsam genutzt, siehe `ScreenBearing`.
2. **Kein Licht durch Wände:** Röhren hinter einer Wand blitzen nicht, Fenster hinter einer Wand leuchten nicht.
   - Warum: Das ist physikalisch stimmig und verrät, ob der Weg frei ist.
3. **Stärke der Röhre folgt der Lautstärke:** höchstens 0,5 Deckkraft, Breite von 20 % auf 60 %.
   - Warum: „nicht so hell wie ein Schuss“, und die Nähe soll am Bild ablesbar sein.
4. **Ein Blitz je Knacks:** Die Zeitpunkte stehen am `Sound` (`Sound.flickerPeaks()`).
   - Warum: Bild und Ton bleiben im Gleichtakt, und die Zeitpunkte sind testbar.
   - Auswirkung: Wird eine Flacker-Datei ausgetauscht, müssen ihre Zeitpunkte nachgezogen werden. Das steht in `docs/design.md`.
5. **Fenster heller als die Wand:** Nacht mit Stadtschein ergibt ein kaltes, mattes Graublau.
   - Warum: Ein Fenster, das dunkler ist als eine fast schwarze Wand, wäre unsichtbar.
6. **Echte Geometrie für Fenster:** Die Breite folgt aus den Winkeln der Kanten, die Helligkeit ist fest, und es gibt keine Abstandsgrenze.
   - Warum: Eine leuchtende Fläche wird mit dem Abstand nur kleiner, nicht dunkler. Licht reicht weiter als der Regenklang.
7. **Fensterlicht über `Round`, nicht über den Klang-Port:** `PlayGame` ruft in jedem Bild `display.glow(round.windowGlows(heading))` auf.
   - Warum: Der Regenklang erreicht die Bühne nur bis 8 m, und Licht gehört nicht in `SoundStage`.
   - Auswirkung: `holdRound` leert das Fensterlicht wie das Summen.
8. **Röhrenblitz über `SeenSoundStage.play`:** Aus einem Flacker-Cue, der nicht `muffled` ist, entsteht ein `TubeFlicker`, der an `Display.flicker` geht.
   - Warum: Ort, Lautstärke und Verdeckung stecken schon im Cue, und `SeenSoundStage` kennt Position und Blickrichtung.
9. **Darstellung über CSS-Variablen:** Die Farben kommen aus `--ink` und `--window-glow`, transparente Verläufe gibt es statt `--surface`.
   - Warum: Das Invertieren ergibt von selbst das exakte Komplement, und darunterliegende Schemen bleiben sichtbar.
10. **Kein Verzicht bei reduzierter Bewegung:** Der Röhrenblitz verhält sich wie der Mündungsblitz.
    - Warum: Er ist ein Ereignis wie ein Schuss und keine Dauerbewegung.
11. **Verworfen:** Regenschlieren, weil ein Blinder sie nicht sähe, und Wandschemen im Fensterlicht.

## Ausgangslage

- Röhren flackern heute nur hörbar. `Round.fixtureSoundsDue` (`Round.java:349`) erzeugt `SoundCue.at(flacker, röhre).quieter(lautstärke)`, und der Cue ist `muffled`, wenn die Röhre nicht zu sehen ist (`Round.java:365`).
- Fenster sind nur als Regenschleife zu hören (`Arena.ambienceAround`, `Arena.java:405`). Sie liegen auf der Mitte einer Wandkante (`Fixture.window`).
- Die Klangdateien:
  - `neon-flicker-01.wav` dauert 0,51 s und knackt einmal, bei etwa 50 ms.
  - `neon-flicker-02.wav` dauert 1,45 s und knackt dreimal, bei etwa 50, 370 und 920 ms. Gemessen mit `ffmpeg astats` in Fenstern von 46 ms.

```
PlayGame.advanceRound
  ├─ play(cues) ──> SeenSoundStage.play ──flashOf──> Display.flash(Flash)   Schüsse, Herz, Treffer
  ├─ stage.hum  ──> SeenSoundStage.hum  ──────────> Display.shade(...)      Wandschemen
  └─ stage.ambience                                                         nur Klang
```

Die Effektebenen in `index.html:114-120` sind `#shades`, `#muzzle`, `#pulse` und `#vignette`.

## Zielbild

```
PlayGame.advanceRound
  ├─ play(cues) ──> SeenSoundStage.play ──┬─flashOf──> Display.flash(Flash)
  │                                       └─TubeFlicker.of(cue, ort, blick)──> Display.flicker(TubeFlicker)  neu
  ├─ stage.hum  ──> ... Display.shade(...)
  ├─ stage.ambience
  └─ display.glow(round.windowGlows(heading)) ──> Display.glow(List<WindowGlow>)                        neu
```

Die Ebenen von unten nach oben:

```
Hintergrund (--surface)
#shades    Wandschemen
#windows   Fensterlicht (neu, opacity 1, Kinder .window und .window-floor)
#tubes     Röhrenblitze (neu, opacity 1, je Blitz ein .tube)
#muzzle    Mündungsblitz
#pulse     Herzschlag
#vignette  Treffer, Tod
Inhalt     Text, HUD
```

Röhre flackert vorne links, nahe:

```
+------------------------+
|   ░▒▓▒░                |
|  ░▒▓█▓▒░               |
|   ░▒▓▒░     Text       |
|     ░                  |
+------------------------+
```

Fenster vorne rechts in 2 m Abstand, mit Bodenfleck:

```
+------------------------+
|            ░▒▒▒░       |
|            ▒▓▓▓▒  Text |
|            ░▒▒▒░       |
|          ░░░░░░░░░     |
|        ░░░░░░░░░░░░░   |
+------------------------+
```

Zeitverlauf eines Blitzes bei `neon-flicker-02`:

```
Deckkraft
 ▲
 █        █              █
 █▄       █▄             █▄
 ██▄▁     ██▄▁           ██▄▁
 +-----+-----+-----+-----+-----+--► Zeit
 0    250   500   750  1000  1250 ms
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `ScreenBearing.java` (neu): Abbildung eines Winkels zur Blickrichtung auf den Bildschirm. Herausgelöst aus `WallShade`.
    - `static ScreenBearing of(Position from, Position target, Heading heading)`
    - `double share()`: 0 bis 1, mit ±90° auf dem Rand
    - `double visibility()`: 1 bis 90°, dann linear auf 0 bei 110°
  - `WallShade.java`: nutzt `ScreenBearing`, das Verhalten bleibt gleich und `WallShadeTest` unverändert grün.
  - `Sound.java`: `List<Milliseconds> flickerPeaks()`. `NEON_FLICKER_1` hat `[50]`, `NEON_FLICKER_2` hat `[50, 370, 920]`, alle anderen eine leere Liste.
  - `TubeFlicker.java` (neu): `record TubeFlicker(double centerShare, double widthShare, double opacity, List<Milliseconds> peaks)`
    - `static Optional<TubeFlicker> of(SoundCue cue, Position listener, Heading heading)` liefert leer, wenn der Klang keine Spitzen hat, der Cue `muffled` ist, keine Quelle hat oder die Deckkraft 0 ist.
    - `opacity = 0.5 * cue.loudness * visibility`, `widthShare = 0.2 + 0.4 * cue.loudness`
  - `Fixture.java`: `List<Position> windowEdges()` liefert die beiden Kanten 0,4 m links und rechts der Mitte entlang der Wandkante. Liegt die Mitte auf einer ganzzahligen Ostkoordinate, verläuft die Wand von Nord nach Süd.
  - `Arena.java`: `List<Fixture> windowsInSightOf(Position listener)` prüft die Sicht auf einen Punkt knapp vor dem Fenster auf der Bodenseite, analog `WallFace.justBefore`.
  - `WindowGlow.java` (neu): `record WindowGlow(double leftShare, double rightShare, double floorOpacity)`
    - `static Optional<WindowGlow> of(Fixture window, Position listener, Heading heading)`: Beide Kanten laufen über `ScreenBearing`. Die Werte werden sortiert, die Kanten auf den Rand geklemmt. Das Ergebnis ist leer, wenn beide Kanten unsichtbar sind (`visibility` 0).
    - `floorOpacity = 0.15 * max(0, 1 - abstand / 3 m)`
  - `Round.java`: `List<WindowGlow> windowGlows(Heading heading)` ist leer, wenn `!allowsWalking()`, analog `wallHums`.
  - `Display.java`: `void flicker(TubeFlicker flicker)` und `void glow(List<WindowGlow> glows)`
- `src/main/java/lurkingfear/game/application`
  - `SeenSoundStage.java`: `play` ruft vor dem Weiterreichen `TubeFlicker.of(cue, listener, heading).ifPresent(display::flicker)` auf.
  - `PlayGame.java`: `advanceRound` ruft `display.glow(round.windowGlows(currentHeading()))` auf, `holdRound` ruft `display.glow(List.of())` auf.
- `src/main/java/lurkingfear/game/infrastructure/page`
  - `PageDisplay.java`: `flicker` und `glow` leiten an `PageEffects` weiter.
  - `PageEffects.java`: `TUBES_ID`, `TUBE_CLASS`, `WINDOWS_ID`, `WINDOW_CLASS` und `WINDOW_FLOOR_CLASS`.
    - `flicker(TubeFlicker)` legt je Blitz ein `div` in `#tubes` an. Es spielt eine Web-Animation mit einer Spitze je Zeitpunkt und entfernt sich an deren Ende selbst.
    - `glow(List<WindowGlow>)` nutzt einen Pool von Paaren (Viereck und Bodenfleck) in `#windows`, nach dem Muster von `shade`.
    - `clear()` bricht laufende Röhrenblitze ab und blendet das Fensterlicht aus.
- `src/main/webapp/index.html`
  - `--window-glow: #2e3a52` (normal) und `#d1c5ad` (invertiert)
  - `<div id="windows" class="effect"></div>` und `<div id="tubes" class="effect"></div>` zwischen `#shades` und `#muzzle`
  - `#surface > #windows, #surface > #tubes { opacity: 1; }`
  - `.tube { position: absolute; top: 0; height: 50%; background: radial-gradient(ellipse at center, var(--ink), transparent 70%); opacity: 0; }`
  - `.window { position: absolute; top: 50%; transform: translateY(-50%); aspect-ratio: 2 / 3; background: radial-gradient(ellipse at center, var(--window-glow) 40%, transparent 75%); }`
  - `.window-floor { position: absolute; top: 60%; bottom: 0; background: radial-gradient(ellipse at top, var(--window-glow), transparent 70%); }`
- `src/test/java/lurkingfear/game/application/RecordingDisplay.java`: zeichnet `flicker` als Liste `flickers()` und `glow` als letzten Stand `glows()` auf.

Animation eines Röhrenblitzes (in `@JSBody`): Die Dauer ist die letzte Spitze plus 170 ms. Je Spitze `t` gibt es die Schlüsselbilder Deckkraft 0 bei `t`, `opacity` bei `t + 20` und 0 bei `t + 170`, jeweils als `offset = ms / dauer`.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Röhrenblitz

Abhängigkeiten: keine

Jedes sichtbare Flackern einer Neonröhre blitzt im Takt der Knackser in Richtung der Röhre auf.

**Aufgaben**:
- [x] `domain/ScreenBearingTest` (zuerst rot): vorne ergibt 0,5, links 0, rechts 1, 45° rechts 0,75. Die Sichtbarkeit ist 1 bis 90°, 0,5 bei 100° und 0 ab 110°.
- [x] `domain/ScreenBearing.java` anlegen und `WallShade` darauf umstellen. `WallShadeTest` bleibt grün.
- [x] `domain/SoundTest` (zuerst rot): `NEON_FLICKER_1.flickerPeaks()` ist `[50]`, `NEON_FLICKER_2` ist `[50, 370, 920]`, `PISTOL_SHOT` ist leer. Danach `Sound.flickerPeaks()` ergänzen.
- [x] `domain/TubeFlickerTest` (zuerst rot). Der Spieler steht im Ursprung und blickt nach Norden:
  - Eine Röhre direkt vorne mit voller Lautstärke ergibt Mitte 0,5, Breite 0,6 und Deckkraft 0,5.
  - Mit Lautstärke 0,5 ergibt sie Breite 0,4 und Deckkraft 0,25.
  - Eine Röhre bei 100° rechts ergibt Mitte 1,0 und die halbe Deckkraft.
  - Liegt die Röhre hinten, ist der Cue `muffled` oder ist der Klang kein Flackern, ist das Ergebnis leer.
  - Die Spitzen werden vom `Sound` übernommen.
- [x] `domain/TubeFlicker.java` anlegen, bis der Test grün ist.
- [x] `domain/Display.java`: `flicker(TubeFlicker)` ergänzen. `RecordingDisplay` bekommt `flickers()`.
- [x] `PlayGameTest` (zuerst rot):
  - In einem Testlevel mit einer Röhre vor dem Spieler blitzt es, sobald das erste Flackern fällig ist.
  - Mit einer Wand dazwischen blitzt es nicht.
  - Muster für die Zeitsteuerung: vorhandene Tests zu Flacker- und Tropfklängen.
- [x] `application/SeenSoundStage.play`: `TubeFlicker.of(...)` an `display.flicker` geben.
- [x] `PageDisplay.flicker` → `PageEffects.flicker`. Dazu kommen `#tubes`, die Klasse `.tube`, die Animation mit mehreren Spitzen und das Abbrechen in `clear()`.
- [x] `index.html`: `#tubes` zwischen `#shades` und `#muzzle` einfügen und das CSS für `#tubes` und `.tube` ergänzen.
- [x] `PageLayoutTest`:
  - `the_surface_holds_the_effects` um `TUBES_ID` erweitern.
  - Neuer Test `the_tube_flickers_lie_between_wall_shades_and_muzzle_flash`.
  - Neuer Test: `.tube` nutzt `var(--ink)` und `transparent`.
  - Neuer Test: `#surface > #tubes` setzt `opacity: 1`.
- [x] `docs/design.md`: Unterabschnitt „Röhrenblitz“ unter „Raumklänge“ mit Zeitpunkten, Stärke, Lage und Ebene. Dazu der Hinweis, dass die Zeitpunkte beim Austausch einer Flacker-Datei nachgezogen werden müssen.

**Automatisierte Verifikation**:
- [x] `gradlew test` ist grün, insbesondere `ScreenBearingTest`, `SoundTest`, `TubeFlickerTest`, `WallShadeTest`, die neuen Fälle in `PlayGameTest` und `PageLayoutTest`.
- [x] `gradlew check -x test` und `gradlew build` sind grün.

**Manuelle Verifikation**:
- [ ] In Level 1 blitzt eine sichtbare Röhre im Takt der Knackser, beim Dreifach-Knacks dreimal.
- [ ] Der Blitz liegt in der Richtung der Röhre und oben im Bild. Nahe Röhren blitzen größer und heller als ferne.
- [ ] Der Blitz ist deutlich schwächer als der Pistolenblitz und verschwommen.
- [ ] Röhren hinter einer Wand oder hinter dem Spieler blitzen nicht.
- [ ] Im invertierten Modus ist der Blitz dunkel auf hellem Grund.

### Phase 2: Fensterlicht

Abhängigkeiten: Phase 1 (`ScreenBearing`)

Sichtbare Fenster erscheinen als ruhige, kalte Vierecke, und aus der Nähe kommt ein Lichtfleck auf dem Boden dazu.

**Aufgaben**:
- [x] `domain/FixtureTest` (zuerst rot): `windowEdges()` eines Fensters an der Nordwand liegt 0,4 m westlich und östlich der Mitte, an der Ostwand 0,4 m südlich und nördlich. Danach `Fixture.windowEdges()` ergänzen.
- [x] `domain/ArenaTest` (zuerst rot):
  - `windowsInSightOf` liefert ein Fenster im selben Raum.
  - Hinter einer Zwischenwand liefert es keines.
  - Neonröhren liefert es nie.
  - Danach `Arena.windowsInSightOf` ergänzen.
- [x] `domain/WindowGlowTest` (zuerst rot). Der Spieler blickt nach Norden auf ein Fenster an der Nordwand:
  - Aus 1 m Abstand liegen die Kanten symmetrisch um 0,5, mit einer Breite von etwa 0,24.
  - Aus 4 m Abstand ist die Breite etwa 0,06.
  - Schräger Blick: Das Fenster steht 2 m vorne und 2 m rechts. Es ist schmaler als bei frontalem Blick aus gleichem Abstand.
  - Der Bodenfleck hat bei 1,5 m eine Deckkraft von 0,075 und ist ab 3 m bei 0.
  - Liegt das Fenster hinten, ist das Ergebnis leer.
  - Liegt eine Kante bei 100°, wird sie auf den Rand geklemmt.
- [x] `domain/WindowGlow.java` anlegen, bis der Test grün ist.
- [x] `domain/Round.windowGlows(Heading)`, leer, wenn `!allowsWalking()`.
- [x] `domain/Display.java`: `glow(List<WindowGlow>)` ergänzen. `RecordingDisplay` bekommt `glows()`.
- [x] `PlayGameTest` (zuerst rot):
  - In Level 1 ist `display.glows()` nicht leer, sobald der Spieler sich zu einem sichtbaren Fenster dreht.
  - In der Pause ist die Liste leer.
  - Im Arcade ist die Liste leer.
- [x] `application/PlayGame`: `advanceRound` ruft `display.glow(round.windowGlows(currentHeading()))` auf, `holdRound` ruft `display.glow(List.of())` auf.
- [x] `PageDisplay.glow` → `PageEffects.glow` mit einem Pool aus `.window` und `.window-floor`. `clear()` blendet das Fensterlicht aus.
  - Die Lage des Vierecks ist `left = leftShare`, `width = rightShare - leftShare`, mit Deckkraft 0,3.
  - Der Bodenfleck ist doppelt so breit und liegt mittig darunter, mit `floorOpacity`.
- [x] `index.html`:
  - `--window-glow` in beiden Paletten ergänzen.
  - `#windows` zwischen `#shades` und `#tubes` einfügen.
  - Das CSS für `#windows`, `.window` und `.window-floor` ergänzen.
- [x] `PageLayoutTest`:
  - `the_surface_holds_the_effects` um `WINDOWS_ID` erweitern.
  - Neuer Test: `#windows` liegt zwischen `#shades` und `#tubes`.
  - Neuer Test: `.window` und `.window-floor` nutzen `var(--window-glow)`.
  - Neuer Test: `#surface > #windows` setzt `opacity: 1`.
- [x] `PagePaletteTest`: `--window-glow` in die erwarteten Variablen aufnehmen. Das Komplement prüft der Test bereits.
- [x] `docs/design.md`: Unterabschnitt „Fensterlicht“ unter „Raumklänge“ mit Farbe, Geometrie, Bodenfleck, Sichtbarkeit und Ebene.
- [x] `docs/notes.txt` unter TODO anhängen:
  - `- Gewitter: alle 40 bis 120 s leuchten sichtbare Fenster grell auf, der Raum hellt schwach auf, 1 bis 3 s später Donner aus Richtung des nächsten Fensters (Donner-Klang unter freier Lizenz nötig).`
  - `- Schattenrisse: läuft ein Gegner zwischen Spieler und Fenster durch, verdunkelt sich das Fenster kurz.`

**Automatisierte Verifikation**:
- [x] `gradlew test` ist grün, insbesondere `FixtureTest`, `ArenaTest`, `WindowGlowTest`, die neuen Fälle in `PlayGameTest`, `PageLayoutTest` und `PagePaletteTest`.
- [x] `gradlew check -x test` und `gradlew build` sind grün.

**Manuelle Verifikation**:
- [ ] In Level 1 und Level 2 erscheinen sichtbare Fenster als matte, kalte Vierecke in ihrer Richtung. Nahe Fenster sind größer, ferne klein.
- [ ] Bei schrägem Blick ist das Fenster schmaler.
- [ ] Direkt vor einem Fenster erscheint der Lichtfleck auf dem Boden, ab 3 m ist er weg.
- [ ] Fenster hinter einer Wand oder hinter dem Spieler sind nicht zu sehen.
- [ ] Fensterlicht ist deutlich ruhiger und schwächer als ein Röhrenblitz. Text bleibt lesbar.
- [ ] Im invertierten Modus sind die Fenster blass sandfarben.
- [ ] In der Pause und auf dem Ergebnisbildschirm ist kein Fensterlicht zu sehen.

## Notizen zur Umsetzung

- `PlayGameTest`, Röhre hinter der Wand: Level 1 hat keinen Ort, an dem nur verdeckte Röhren
  vor dem Spieler liegen. Der Test stellt den Spieler in den Gang (8,5 | 3,0) mit Blick
  nach Norden. Dort liegen die verdeckten Röhren vor ihm, nur die Röhre (7 | 8) ist durch
  die Türöffnung sichtbar. Geprüft wird, dass genau deren Flackern blitzt.
- `PlayGameTest`, Fensterlicht: Von der Startposition in Level 1 ist in jeder Blickrichtung
  ein Fenster zu sehen. Der Test prüft deshalb, dass das Licht nach dem Drehen nicht leer
  ist und sich mit der Blickrichtung ändert.
- `WindowGlow.of` rechnet die zweite Kante über die Winkeldifferenz zur ersten aus und nicht
  einzeln normalisiert. So läuft ein Fenster, das hinter die Schulter reicht, zu seinem
  eigenen Bildrand und nicht quer über den Bildschirm.
- Der Röhrenblitz übergibt die Zeitpunkte als `int[]` an `@JSBody`, wie `NavigatorVibration`.

## Verweise

- `docs/agents/plans/2026-12-28-wandschemen.md`: Muster für Winkelabbildung, Pool und Ebenen
- `docs/agents/plans/2026-12-28-muendungsblitz.md`: Muster für Blitz-Animation und `PageLayoutTest`
- `docs/agents/plans/2026-12-27-raumklaenge-level-1.md`: Raumelemente und Flackern
- `docs/design.md`, Abschnitte „Wandschemen“ und „Raumklänge“
- `src/main/java/lurkingfear/game/domain/Round.java:349`: `fixtureSoundsDue`
- `src/main/java/lurkingfear/game/domain/Arena.java:393`: `wallHumsAround` mit `justBefore`
