---
date: 2026-12-28T20:11:48.803784+00:00
git_commit: c68a7e79c79c679fa8c8fc18a7fe79df08271495
branch: main
story: LF-039
topic: "Dunkelblaue Wandschemen zum Wandsummen"
tags: [plan, display, effects, walls, page]
status: ready
---

# PLAN: LF-039 — Dunkelblaue Wandschemen

Zu jedem Wandsummen erscheint ein fast schwarzer, dunkelblauer Schemen auf dem Bildschirm. Er ist ein senkrechter Streifen, dessen Lage dem Winkel zur Blickrichtung folgt und dessen Deckkraft und Breite mit der Lautstärke wachsen. Die Schemen sind subtil, aber erkennbar, und erzählen dasselbe wie der Ton.

## Akzeptanzkriterien

- Für jedes Wandsummen (`WallHum`) erscheint ein weicher, senkrechter Streifen über die ganze Bildschirmhöhe in `--wall-shade: #050d30`.
- Die waagrechte Lage folgt linear dem Winkel zur Blickrichtung:
  - 0° liegt in der Mitte.
  - −90° liegt am linken Rand, +90° am rechten Rand.
  - ±45° liegt auf halbem Weg zwischen Mitte und Rand.
- Zwischen 90° und 110° bleibt der Streifen am Rand stehen und blendet linear aus. Ab 110° ist er nicht zu sehen.
- Die Deckkraft entspricht der Lautstärke des Summens: voll bei 0,1 m Abstand, unsichtbar ab 1 m.
- Die Breite wächst linear mit der Lautstärke von 20 % auf 100 % der Bildschirmbreite.
- Im invertierten Modus ist die Farbe das exakte Komplement `#faf2cf`.
- Die Schemen bilden die unterste Effektebene:
  - Mündungsblitz, Herzschlag-Puls, Treffer-Vignette und Text liegen darüber.
  - Die Effekte verdecken einander nicht.
- In Pause und nach Rundenende verschwinden die Schemen, ebenso beim Wechsel auf einen anderen Bildschirm als die Runde.
- In Tutorial und Arcade gibt es keine Schemen, weil dort nichts summt.
- Es gibt keinen Schalter in den Optionen.

## Wesentliche Entscheidungen und Abwägungen

1. **Richtung als Ich-Perspektive:** Die waagrechte Lage entspricht dem Winkel zur Blickrichtung. Vorne liegt die Bildmitte, hinten sieht man nichts.
   - Warum: Der Nutzer möchte, dass das Bild dem räumlichen Summen entspricht. Was hinter einem liegt, sieht man nicht.
   - Auswirkung: Wände mit einem Winkel über 90° blenden aus.
2. **Weiches Ausblenden zwischen 90° und 110°:**
   - Warum: Beim Gehen entlang einer Wand liegt ihr nächster Punkt genau bei 90°. Ein harter Schnitt würde dort flackern.
   - Auswirkung: Der Streifen bleibt am Rand und verliert über 20° hinweg seine Deckkraft.
3. **Senkrechter Streifen, der kräftiger und breiter wird:**
   - Warum: Eine Wand steht senkrecht da. Mehrere Wände, etwa in einer Ecke, ergeben getrennte Streifen.
4. **Farbe `#050d30`, fast schwarz:**
   - Warum: Der Nutzer will die Schemen subtil, aber erkennbar.
   - Auswirkung: neue Variable `--wall-shade` in beiden Paletten. `PagePaletteTest` prüft das Komplement bereits für jede Variable.
5. **Value Object `WallShade` in `domain`:** Es hält die Bildschirmanteile für Mitte, Breite und Deckkraft. Die Fabrik `WallShade.of(hum, listener, heading)` liefert ein `Optional`.
   - Warum: Die Abbildung ist reine Logik und lässt sich ohne Browser testen, wie bei `MapPicture`.
6. **Port-Methode `Display.shade(List<WallShade>)` statt eines `Flash`:**
   - Warum: Die Schemen sind dauerhaft sichtbar und ändern sich mit jedem Bild. Ein Blitz dagegen feuert einmal und vergeht.
   - Auswirkung: `SeenSoundStage` merkt sich Position und Blickrichtung und berechnet in `hum(...)` die Schemen.
7. **Darstellung über einen Pool von Kind-`div`s in einer neuen Ebene `#shades`:**
   - Warum: Jedes `div` bekommt `left`, `width` und `opacity`, die Farbe kommt über `var(--wall-shade)`. So folgt das Invertieren von selbst. Das Muster entspricht dem Pool `humVoices` in `WebAudioSoundStage`.
8. **Kein Schalter:**
   - Warum: Die Schemen sind subtil, und auch der Mündungsblitz hat keinen Schalter.

## Ausgangslage

`PlayGame.advanceRound` (`PlayGame.java:878-887`) ruft in jedem Bild nacheinander `stage.face(...)`, `stage.placeListener(...)` und `stage.hum(round.wallHums())` auf. In der Pause bekommt `stage.hum` eine leere Liste (`PlayGame.java:664`). `SeenSoundStage.hum` reicht die Summen nur an den Ton weiter (`SeenSoundStage.java:54`).

```
PlayGame --hum--> SeenSoundStage --hum--> FeltSoundStage --> WebAudioSoundStage (HRTF)
                        |
                        +--flash--> Display (nur kurze Blitze)
```

Die Effektebenen in `index.html:118-120` sind von unten nach oben `#muzzle`, `#pulse` und `#vignette`. Alle tragen die Klasse `.effect`, die `opacity: 0` setzt (`index.html:89`).

## Zielbild

```
PlayGame --hum--> SeenSoundStage --hum--> ... (unverändert)
                        |
                        +--shade(List<WallShade>)--> Display --> PageEffects #shades
```

Die Ebenen von unten nach oben:

```
Hintergrund (--surface)
#shades    Wandschemen (neu, opacity 1, Kinder .shade)
#muzzle    Mündungsblitz
#pulse     Herzschlag
#vignette  Treffer, Tod
Inhalt     Text, HUD
```

Bildschirm bei einer Wand vorne in der Nähe:

```
+------------------------+
|         ░▒▒░           |
|         ░▒▒░           |
|         ░▒▒░  Text     |
|         ░▒▒░           |
|         ░▒▒░           |
+------------------------+
```

Bildschirm in einem Gang, die Wände links und rechts mit etwa 30 %:

```
+------------------------+
|▒░                    ░▒|
|▒░                    ░▒|
|▒░       Text         ░▒|
|▒░                    ░▒|
|▒░                    ░▒|
+------------------------+
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `WallShade.java` (neu): `record WallShade(double centerShare, double widthShare, double opacity)`
    - `of(WallHum hum, Position listener, Heading heading)`: Der Winkel ist `listener.bearingTo(hum.source()).minus(heading.direction())`.
      - `centerShare = 0.5 + 0.5 * clamp(degrees / 90, -1, 1)`
      - `widthShare = 0.2 + 0.8 * loudness`
      - `opacity = loudness * visibility`. Dabei ist `visibility` 1 bis 90° und fällt dann linear auf 0 bei 110°.
      - Liefert `Optional.empty()`, wenn `opacity` 0 ist.
  - `Display.java`: neue Methode `void shade(List<WallShade> shades)`
- `src/main/java/lurkingfear/game/application`
  - `SeenSoundStage.java`: merkt sich Position und Blickrichtung aus `placeListener` und `face`. Startwerte sind `new Position(0, 0)` und `new Heading(new Angle(0))`. `hum` ruft `display.shade(...)` auf und reicht danach weiter.
- `src/main/java/lurkingfear/game/infrastructure/page`
  - `PageDisplay.java`: `shade` → `effects.shade`
  - `PageEffects.java`: `SHADES_ID = "shades"`, `SHADE_CLASS = "shade"`, `shade(List<WallShade>)` mit einem wachsenden Pool von Kind-`div`s. Überzählige `div`s bekommen `opacity: 0`. `clear()` blendet auch die Schemen aus.
- `src/main/webapp/index.html`
  - `--wall-shade: #050d30` (normal) und `#faf2cf` (invertiert)
  - `<div id="shades" class="effect"></div>` vor `#muzzle`
  - `#surface > #shades { opacity: 1; }`, denn `#surface > .effect` ist spezifischer als `#shades` allein
  - `.shade { position: absolute; top: 0; bottom: 0; background: linear-gradient(to right, transparent, var(--wall-shade) 35%, var(--wall-shade) 65%, transparent); }`
- `src/test/java/lurkingfear/game/application/RecordingDisplay.java`: zeichnet `shade` auf, mit `shades()` als letzter Stand.
- `docs/design.md`: Unterabschnitt „Wandschemen“ unter „Wandsummen“

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

**Aufgaben**:
- [x] `domain/WallShadeTest` (zuerst rot). Der Spieler steht im Ursprung und blickt nach Norden:
  - Eine Wand genau vorne mit voller Lautstärke ergibt Mitte 0,5, Breite 1,0 und Deckkraft 1,0.
  - Eine Wand links (−90°) ergibt Mitte 0,0, eine Wand rechts ergibt Mitte 1,0.
  - Eine Wand bei 45° rechts ergibt Mitte 0,75.
  - Mit Lautstärke 0,3 ist die Breite 0,44 und die Deckkraft 0,3.
  - Bei 100° steht der Schemen am Rand (Mitte 1,0) und hat die halbe Deckkraft.
  - Bei 110° und direkt hinten (180°) gibt es keinen Schemen.
  - Wer nach Osten blickt, sieht eine Wand im Osten in der Mitte.
- [x] `domain/WallShade.java` anlegen, bis `WallShadeTest` grün ist.
- [x] `domain/Display.java`: `shade(List<WallShade>)` ergänzen. `RecordingDisplay` hält dazu den letzten Stand vor und bietet `shades()` an.
- [x] `PlayGameTest` (zuerst rot):
  - Nach dem Start von Level 1 und einem Bild ist `display.shades()` nicht leer.
  - Nach dem Tipp mit zwei Fingern zur Pause ist die Liste leer, analog zu `the_walls_fall_silent_in_the_pause`.
  - Im Arcade bleibt die Liste leer.
- [x] `application/SeenSoundStage.java`: Position und Blickrichtung merken, in `hum` die Schemen berechnen und an `display.shade` geben.
- [x] `index.html`:
  - Variable `--wall-shade` in beiden Paletten ergänzen.
  - `#shades` als erstes Kind von `#surface` vor `#muzzle` einfügen.
  - CSS für `#shades` und `.shade` ergänzen.
- [x] `PageEffects`: `SHADES_ID`, `SHADE_CLASS` und `shade(...)` ergänzen. Die `div`s werden per `@JSBody` angelegt und gestaltet, mit `left` und `width` in Prozent und `opacity` als Zahl. `clear()` blendet die Schemen aus.
- [x] `PageDisplay.shade` leitet an `effects.shade` weiter.
- [x] `PageLayoutTest`:
  - `the_surface_holds_the_effects` um `SHADES_ID` erweitern.
  - Neuer Test `the_wall_shades_lie_beneath_all_other_effects`: `#shades` steht vor `#muzzle`.
  - Neuer Test: `.shade` nutzt `var(--wall-shade)`.
- [x] `docs/design.md`: den Unterabschnitt „Wandschemen“ unter „Wandsummen“ ergänzen, mit Farbe, Winkelabbildung, Ausblenden zwischen 90° und 110°, Breite, Deckkraft und Ebene.

**Automatisierte Verifikation**:
- [x] `gradlew test` ist grün, insbesondere `WallShadeTest`, die neuen Fälle in `PlayGameTest` und `PageLayoutTest` sowie `PagePaletteTest` mit dem Komplement von `--wall-shade`.
- [x] `gradlew check -x test` und `gradlew build` sind grün.

**Manuelle Verifikation**:
- [ ] In Level 1 erscheint beim Gehen auf eine Wand zu ein Schemen in der Mitte, der mit der Nähe kräftiger und breiter wird.
- [ ] Beim Drehen wandert der Schemen zur Seite und verschwindet, wenn die Wand hinter einem liegt.
- [ ] Beim Gehen entlang einer Wand flackert der Schemen am Rand nicht.
- [ ] Die Schemen sind subtil, aber erkennbar. Text bleibt lesbar.
- [ ] Im invertierten Modus sind die Schemen blass sandfarben auf Weiß.
- [ ] Mündungsblitz, Herzschlag und Treffer-Vignette bleiben über den Schemen sichtbar.
- [ ] In der Pause und auf dem Ergebnisbildschirm sind keine Schemen zu sehen.

## Notizen zur Umsetzung

- Beim Start von Level 1 liegt die einzige summende Wand genau hinter dem Spieler (180°), es gibt also zu Recht keinen Schemen. Der Test in `PlayGameTest` dreht sich deshalb erst zur Wand um (`the_wall_behind_the_start_casts_its_shade_once_faced`). Der Pausentest macht das genauso.
- `WallShade` klemmt mit `Math.max`/`Math.min` statt mit `Math.clamp`, weil nicht sicher ist, dass TeaVM 0.17 `Math.clamp` kennt.
- `PagePaletteTest` erwartet die neue Variable `--wall-shade` in der Palette.
- Zusätzlicher Layouttest: `#surface > #shades` setzt `opacity: 1`.

## Verweise

- `docs/design.md`, Abschnitt „Wandsummen“
- `docs/agents/plans/2026-12-28-muendungsblitz.md`: Muster für Effektebenen und `PageLayoutTest`
- `src/main/java/lurkingfear/game/domain/Arena.java:368`: `wallHumsAround`
- `src/main/java/lurkingfear/game/infrastructure/audio/WebAudioSoundStage.java:163`: Pool der Summen-Stimmen
