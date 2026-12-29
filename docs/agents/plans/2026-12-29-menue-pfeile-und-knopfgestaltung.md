---
date: 2026-12-29T21:12:24.352839+00:00
git_commit: 87f8d5d9f7f59677ee1b2c1bbb729011ef677a17
branch: main
story: LF-042
topic: "Richtungspfeile, Hinweisklang und stimmungsvolle Menüknöpfe"
tags: [plan, menue, dialmenu, button, speaker, soundstage, page, index-html, mood]
status: ready
---

# PLAN: LF-042 — Richtungspfeile, Hinweisklang und stimmungsvolle Menüknöpfe

Der Knopf eines Drehmenüs zeigt künftig, auf welcher Seite es weitere Menüpunkte gibt:
sichtbar durch blinkende Pfeile `<` `>` am Rand und hörbar durch einen leisen Hinweisklang
hart links bzw. hart rechts, sobald gerade nichts vorgelesen wird. Zugleich verlieren die
Knöpfe ihr Webseiten-Aussehen: gruselig als atmender Lichtkegel, niedlich als pulsierendes
Neonschild.

Hörprobe und Sehprobe, auf denen die Entscheidungen beruhen:
- Hörprobe: https://claude.ai/artifact/Q5uKqT6E1Ybu4J15GmQuN3 (Vorschlag 3 und 4)
- Sehprobe: https://claude.ai/artifact/HQRav5stf9pFxcwqozWP6e (Vorschlag 4 und 1)

## Akzeptanzkriterien

- In jedem Drehmenü (Hauptmenü, Optionen, Zufallsmenü, Pause samt Karte, Ergebnismenü,
  Highscore) trägt der Knopf des gewählten Punkts am linken Rand `<`, wenn links noch ein
  Punkt liegt, und am rechten Rand `>`, wenn rechts noch einer liegt.
- Die Pfeile blinken im 500-ms-Takt zwischen `--button-frame` (hellrot, invertiert
  türkis) und `--ink` (weiß, invertiert schwarz). Bei `prefers-reduced-motion: reduce`
  stehen sie still in `--button-frame`.
- Highscore (nur „Zurück“) und der Zustand ohne Auswahl zeigen keine Pfeile und geben
  keinen Hinweisklang.
- Ist ein Punkt mit Nachbarn gewählt und spricht die Sprachausgabe nicht, ertönt 300 ms
  nach Ende der Sprache der Hinweis, danach alle 4 s, bis wieder gesprochen wird, die
  Auswahl wechselt oder das Menü verlassen wird.
- Der Hinweis erklingt hart links für „links geht es weiter“ und hart rechts für „rechts
  geht es weiter“, unabhängig von der Blickrichtung. Gibt es beide Seiten, folgt rechts
  250 ms nach links.
- Gruselig: Pochen, Sinus links 220 Hz, rechts 330 Hz, 15 ms Anschwellen, 150 ms
  Ausklingen, Tonhöhe fällt dabei auf 80 %.
- Niedlich: Glas, Grundton links 990 Hz, rechts 1320 Hz, 4 ms Anschwellen, 400 ms
  Ausklingen, dazu Oberton ×2,76 mit einem Drittel der Stärke und 150 ms Ausklingen.
- Der Hinweis folgt der Effektlautstärke mit 35 % Anteil. Sind die Effekte aus, ist er
  still.
- Gruselig sind die Knöpfe ein weicher Lichtfleck in `--accent` ohne Rahmen, der alle 5 s
  langsam „atmet“. Niedlich sind sie ein Neonschild: dünne glühende Röhre in
  `--button-frame`, Text mit Neonschein, sanft pulsierend. Bei
  `prefers-reduced-motion: reduce` steht beides still.
- Ein Wechsel der Stimmung in den Optionen ändert die Knopfgestaltung sofort.
- Die Knöpfe der Startseite („Spiel starten“, „Neue Version laden“) zeigen immer den
  Lichtkegel.
- Im invertierten Modus nutzen beide Gestaltungen dieselben Farbvariablen; neue Farbwerte
  gibt es nicht.

## Wesentliche Entscheidungen und Abwägungen

1. **Hinweis wiederholt im Takt:** nach Ende der Ansage 300 ms, dann alle 4 s.
   - Warum: Er soll verfügbar sein, ohne sich aufzudrängen; 4 s wirken wie ein ruhiger
     Puls.
   - Auswirkung: ein Taktgeber in `application`, getrieben von `onFrame` und `Clock`.
2. **Links tief, rechts hoch, nacheinander:** gleiche Klangart, verschiedene Tonhöhe,
   rechts 250 ms später.
   - Warum: Derselbe Ton gleichzeitig auf beiden Seiten verschmilzt zu einer Quelle in der
     Mitte. Richtung und Tonhöhe sichern die Seite doppelt, auch mit nur einem Ohrstöpsel.
   - Auswirkung: zwei Klänge je Stimmung, der rechte wird verzögert abgespielt.
3. **Klang je Stimmung:** gruselig Pochen, niedlich Glas.
   - Warum: ausdrücklicher Wunsch. Bewusste Ausnahme von der Regel, dass Bedienklänge in
     beiden Stimmungen gleich klingen (`docs/design.md`, „Klänge der Stimmung niedlich“).
   - Auswirkung: Abbildung über das vorhandene `Mood.voiceOf`.
4. **Hart links/rechts statt HRTF:** `SoundCue` bekommt eine Stereoseite (`Turn`),
   `WebAudioSoundStage` spielt sie über einen `StereoPannerNode` mit −1 bzw. +1.
   - Warum: Die Seite soll unabhängig von Kopfdrehung und Raum eindeutig sein.
   - Auswirkung: Die Klänge sind wie `EXIT_PING` synthetisch, ohne Dateien.
5. **Sprachstatus über den Port:** `Speaker.isSpeaking()`.
   - Warum: Das passt zum bestehenden Zeitmuster und lässt sich mit Fakes testen; ein
     Rückruf bräuchte neue Verdrahtung und trotzdem Uhr und Bildtakt.
   - Auswirkung: `SpeechSynthesisSpeaker` merkt sich, ob seine Phrasenkette läuft, die
     Pausen zwischen den Phrasen eingeschlossen.
6. **Nachbarn im Knopf:** `Button` trägt die Nachbarn als Wert `MenuEdges`, berechnet von
   `DialMenu.edges()` aus dem vorhandenen `canStep`.
   - Warum: Der Knopf ist das Anzeigeobjekt; `PageScreen` zeichnet nur, was er trägt.
   - Auswirkung: Alle Knopf-Erzeuger reichen die Nachbarn mit.
7. **Außerhalb der Punkte still:** ohne Auswahl keine Pfeile und kein Hinweis.
   - Warum: einfach. Fürs Zurückfinden gibt es schon die Ansage beim Tippen.
8. **Stimmung als Seitenattribut:** `Display.show(Mood)` setzt `data-mood` an `<html>`,
   nach dem Muster von `Display.show(ColorScheme)` und `data-colors`.
   - Warum: Die Gestaltung ist reines CSS und folgt dem Attribut sofort.
   - Auswirkung: Die Startseite kennt die Stimmung nicht und zeigt immer den Lichtkegel.
     Einen eigenen Speicherschlüssel für die Stimmung gibt es nicht.

## Ausgangslage

```
DialMenu<I> ──selected()──► Screen-Erzeuger ──Button(label, value)──► Display.show/slide
   │ canStep(Turn)            (PlayGame, ShownOptions,                    │
   │ (nur PC-Tastatur)         PauseScreen, ResultMenu,                   ▼
   │                           SpokenRandomSetup, HighscoreScreen)   PageScreen.slotWith
   │                                                                   div.button
   ▼                                                                   span.button-label
PlayGame.step (Tastatur)                                               span.button-value
```

- `Button` (`domain/Button.java:5`) kennt nur Beschriftung und Wert.
- `DialMenu.canStep` (`domain/DialMenu.java:44`) beantwortet schon, ob es links oder
  rechts weitergeht. Bisher nutzt es nur `PlayGame.activeMenuCanStep`
  (`application/PlayGame.java:298`).
- Knopf-Erzeuger: `PlayGame.java:799`, `PauseScreen.java:163`, `ResultMenu.java:86`,
  `ShownOptions.java:19`, `SpokenRandomSetup.java:67`, `HighscoreScreen.java:118`.
- `PlayGame.onFrame` (`application/PlayGame.java:179`) treibt die Menüs je Phase.
- `Speaker` (`domain/Speaker.java`) kann `say`, `silence`, `adjust` und `pace`. Er meldet
  nicht, ob gerade gesprochen wird. `SpeechSynthesisSpeaker` reiht Phrasen per `onend`
  aneinander (`infrastructure/speech/SpeechSynthesisSpeaker.java:124`).
  `ShownAndSpokenSpeaker` umhüllt ihn.
- `SoundCue` (`domain/SoundCue.java`) ist räumlich platziert (`source`) oder am Hörer.
  `WebAudioSoundStage.play` (`infrastructure/audio/WebAudioSoundStage.java:96`) leitet
  synthetische Klänge (`Sound.isSynthesized`, nur `EXIT_PING`) an `playPing`.
- `FeltSoundStage.play` tauscht Klänge über `Mood.voiceOf` (`domain/Mood.java:13`).
- `OptionsScreen.applySettings` (`application/OptionsScreen.java:395`) gibt Lautstärken,
  Stimmung und `display.show(settings.colors())` weiter.
- Knopfgestaltung in `src/main/webapp/index.html`: `button, .button` mit Fläche
  `--accent`, 4 px Rahmen `--button-frame` und runden Ecken. Startseite und Spielfläche
  teilen diese Regel.

## Zielbild

```
Vorher (Optionen):
+--------------------------------------+
|              OPTIONEN                |
|  +--------------------------------+  |
|  |                                |  |
|  |          Sprechtempo           |  |
|  |             80 %               |  |
|  |                                |  |
|  +--------------------------------+  |
|  Sprechtempo 80 %                    |
+--------------------------------------+

Nachher, gruselig (Lichtkegel, kein Rahmen):
+--------------------------------------+
|              OPTIONEN                |
|        ░░▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒░░          |
|     ░▒▒▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▓▒▒░        |
|  <  ▒▓▓▓▓▓  Sprechtempo  ▓▓▓▓▓▒   >  |
|     ░▒▒▓▓▓▓▓▓  80 %  ▓▓▓▓▓▓▒▒░       |
|        ░░▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒▒░░          |
|  Sprechtempo 80 %                    |
+--------------------------------------+

Nachher, niedlich (Neonschild):
+--------------------------------------+
|              OPTIONEN                |
|  ╭────────────────────────────────╮  |
|  │ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ │  |
|  │ <        Sprechtempo         > │  |
|  │             80 %               │  |
|  │ ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░ │  |
|  ╰────────────────────────────────╯  |
|  Sprechtempo 80 %                    |
+--------------------------------------+
```

Ablauf des Hinweises:

```
Drehen ─► Ansage „Sprechtempo 80 %“ ─► isSpeaking = false ─► 300 ms ─► links ─250 ms─► rechts
                                                                          │
                                         4 s ◄────────────────────────────┘ ─► links … rechts …
neue Ansage, andere Nachbarn oder Menü verlassen ─► Takt zurückgesetzt
```

Datenfluss:

```
DialMenu.edges() ─► MenuEdges ─► Button.edges ─► PageScreen (span.button-edge)
                         │
PlayGame.onFrame ────────┴─► EdgeHint.pace(edges) ── Speaker.isSpeaking()
                                    │                  Clock.now()
                                    ▼
                    SoundStage.play(SoundCue.hardTo(MENU_EDGE_LEFT, Turn.LEFT))
                                    │ FeltSoundStage: Mood.voiceOf
                                    ▼              (niedlich → MENU_EDGE_GLASS_*)
                    WebAudioSoundStage: Oszillator ─► Hüllkurve ─► StereoPanner ─► effects
```

## Abstraktionen und Wiederverwendung

Vorhanden und genutzt: `DialMenu.canStep`, `Turn`, `Clock`/`Moment`/`Milliseconds`,
`Mood.voiceOf`, `Sound.isSynthesized`, `SoundMix.volumeOf`, `Display` mit dem Muster von
`show(ColorScheme)`, die Test-Fakes `RecordingSpeaker`, `RecordingSoundStage`,
`RecordingDisplay` und `SteppingClock`.

- `src/main/java/lurkingfear/game/domain`
  - `MenuEdges.java` - neu: `record MenuEdges(boolean moreToTheLeft, boolean moreToTheRight)`, `NONE`, `any()`
  - `DialMenu.java` - `edges()` aus `selected` und `canStep`
  - `Button.java` - Feld `edges`, `labeled` mit `MenuEdges.NONE`, `withEdges(MenuEdges)`
  - `Speaker.java` - `boolean isSpeaking()`
  - `SoundCue.java` - Feld `Optional<Turn> side`, Fabrik `hardTo(Sound, Turn)`
  - `Sound.java` - `MENU_EDGE_LEFT`, `MENU_EDGE_RIGHT`, `MENU_EDGE_GLASS_LEFT`, `MENU_EDGE_GLASS_RIGHT`; `isSynthesized` erweitert
  - `Mood.java` - niedliche Stimme der beiden Pochen-Klänge ist Glas
  - `Display.java` - `void show(Mood mood)`
- `src/main/java/lurkingfear/game/application`
  - `EdgeHint.java` - neu: Taktgeber für den Hinweis
  - `PlayGame.java` - `onFrame` gibt `EdgeHint` die Nachbarn des aktiven Menüs; Titelknopf mit Nachbarn
  - `OptionsScreen.java`, `ShownOptions.java`, `PauseScreen.java`, `ResultMenu.java`, `RandomScreen.java`/`SpokenRandomSetup.java`, `HighscoreScreen.java` - Knöpfe mit Nachbarn, `edges()` nach außen
  - `OptionsScreen.applySettings` - `display.show(settings.mood())`
- `src/main/java/lurkingfear/game/infrastructure`
  - `speech/SpeechSynthesisSpeaker.java` - `isSpeaking` aus der laufenden Phrasenkette
  - `page/ShownAndSpokenSpeaker.java` - `isSpeaking` durchreichen
  - `audio/WebAudioSoundStage.java` - synthetische Hinweisklänge, Stereo-Panner
  - `audio/SoundMix.java` - Hinweisklänge mit 0,35
  - `audio/SoundFiles.java` - Hinweisklänge wie `EXIT_PING` ohne Datei
  - `page/PageScreen.java` - Pfeil-Spans im Knopf
  - `page/PageMood.java` - neu: setzt `data-mood`
  - `page/PageDisplay.java` - `show(Mood)` an `PageMood`
- `src/main/webapp/index.html` - Pfeil-Blinken, Lichtkegel, Neonschild, Startseite
- `src/test/java/lurkingfear/game/application` - `RecordingSpeaker` mit Schalter `speaking`, `RecordingDisplay` mit `show(Mood)`

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Blinkende Pfeile im Knopf

Abhängigkeiten: keine

Jeder Menüknopf trägt seine Nachbarn, und die Seite zeichnet blinkende Pfeile am Rand.
Optik der Knöpfe bleibt noch wie heute.

**Aufgaben**:
- [x] `DialMenuTest`: `edges()` ist `NONE` ohne Auswahl, am linken Ende nur rechts, in der
  Mitte beide Seiten, am rechten Ende nur links und bei einem einzigen Punkt `NONE`.
- [x] `MenuEdges` als Record in `domain` anlegen, mit `NONE` und `any()`.
- [x] `DialMenu.edges()` umsetzen:
  ```java
  public MenuEdges edges() {
    return new MenuEdges(canStep(Turn.LEFT), canStep(Turn.RIGHT));
  }
  ```
- [x] `ButtonTest`: `labeled` hat `MenuEdges.NONE`, `withEdges` übernimmt die Nachbarn.
- [x] `Button` um `MenuEdges edges` erweitern; `labeled` und `withEdges(MenuEdges)`.
- [x] Tests in `application` zuerst (mit `RecordingDisplay`), dann alle Knopf-Erzeuger
  umstellen:
  - Hauptmenü: Storymodus hat beide Seiten, Tutorial nur rechts, Optionen nur links
    (`PlayGame.java:799`).
  - Optionen: „Zurück“ nur rechts, Stimmung nur links (`ShownOptions.java:19`).
  - Zufallsmenü (`SpokenRandomSetup.java:67` bzw. `RandomScreen`).
  - Pause samt Karte (`PauseScreen.java:163`).
  - Ergebnismenü mit zwei und drei Punkten (`ResultMenu.java:86`).
  - Highscore: „Zurück“ ohne Pfeile (`HighscoreScreen.java:118`).
- [x] `PageScreen.slotWith`: vor der Beschriftung `span.button-edge.left` mit `<` und
  nach dem Wert `span.button-edge.right` mit `>`, jeweils nur wenn die Seite gesetzt ist.
  Neue Konstanten `BUTTON_EDGE_CLASS`, `LEFT_EDGE_CLASS`, `RIGHT_EDGE_CLASS`.
- [x] `index.html`: `.slot .button { position: relative; }`, Pfeile absolut am linken
  und rechten Rand senkrecht mittig, Größe wie der Knopftext, Stärke 900,
  `animation: edge-blink 1s steps(1) infinite` mit
  `@keyframes edge-blink { 50% { color: var(--ink); } }` und Grundfarbe
  `--button-frame`. Seitlicher Innenabstand des Knopfs so, dass der Text die Pfeile
  nicht überdeckt, auch bei „Himmelsrichtungen“. `prefers-reduced-motion: reduce`
  schaltet die Animation ab.
- [x] Die Schriftgröße `--button-text-size` neu bemessen, falls der zusätzliche
  Innenabstand „Himmelsrichtungen“ sonst trennen würde (Teiler `9.5` prüfen und anpassen).
- [x] `PageLayoutTest`: Die Seite definiert die Pfeil-Klasse und ihr Blinken, und unter
  `prefers-reduced-motion` ist es abgeschaltet.
- [x] `docs/design.md`, „Hauptmenü“ und „Grafik → Spielfläche“: Pfeile, Blinktakt,
  Farben und Verhalten ohne Auswahl beschreiben.

**Automatisierte Verifikation**:
- [x] `gradlew test` grün, darunter die neuen Fälle in `DialMenuTest`, `ButtonTest`,
  `PlayGameTest`, `RandomModeTest` und `PageLayoutTest`.
- [x] `gradlew check -x test` grün (Spotless, Architekturtest).
- [x] `gradlew build` erzeugt die Web-App.

**Manuelle Verifikation**:
- [ ] Im Hauptmenü auf dem Handy: Storymodus zeigt `<` und `>`, Tutorial nur `>`,
  Optionen nur `<`. Die Pfeile blinken hellrot und weiß.
- [ ] Im invertierten Modus blinken sie türkis und schwarz.
- [ ] „Himmelsrichtungen“ steht ungetrennt zwischen den Pfeilen.

### Phase 2: Hinweisklang hart links und rechts

Abhängigkeiten: Phase 1 (`MenuEdges`, `DialMenu.edges()`)

Solange nichts gesprochen wird, klingt der Hinweis im Takt auf den Seiten mit Nachbarn.

**Aufgaben**:
- [x] `Speaker.isSpeaking()` ergänzen. `RecordingSpeaker` bekommt einen Schalter
  `speaking(boolean)` (Vorgabe `false`).
- [x] `SoundCueTest`: `hardTo(sound, Turn.LEFT)` hat keine Quelle und die Seite links.
  Dann `SoundCue` um `Optional<Turn> side` und `hardTo` erweitern. Alle bisherigen
  Fabriken setzen `Optional.empty()`.
- [x] `Sound`: `MENU_EDGE_LEFT`, `MENU_EDGE_RIGHT`, `MENU_EDGE_GLASS_LEFT` und
  `MENU_EDGE_GLASS_RIGHT` anlegen; `isSynthesized` gilt für sie und `EXIT_PING`.
- [x] `MoodTest`: niedlich klingt `MENU_EDGE_LEFT` als `MENU_EDGE_GLASS_LEFT` und rechts
  entsprechend, gruselig unverändert. Dann `Mood.cuteVoiceOf` erweitern.
- [x] `EdgeHintTest` (neu, `application`, mit `SteppingClock`, `RecordingSpeaker`,
  `RecordingSoundStage`):
  - Nachbarn beidseitig, still: nach 299 ms nichts, nach 300 ms links, nach 550 ms rechts.
  - Wiederholung: nach 4300 ms wieder links, nach 4550 ms wieder rechts.
  - Nur rechts: nur der rechte Klang, schon nach 300 ms.
  - Spricht der Speaker, klingt nichts. Endet die Sprache, beginnt der Takt neu mit 300 ms.
  - Ändern sich die Nachbarn oder wird `MenuEdges.NONE` übergeben, beginnt der Takt neu
    bzw. bleibt still. Ein ausstehender rechter Klang entfällt.
- [x] `EdgeHint` umsetzen: `pace(MenuEdges edges)` wird je Bild aufgerufen und merkt sich
  den Beginn der Stille, den nächsten linken und den nächsten rechten Zeitpunkt.
  Konstanten `FIRST_AFTER_SILENCE` = 300 ms, `RIGHT_AFTER_LEFT` = 250 ms,
  `REPEAT_EVERY` = 4000 ms. Spielt
  `SoundCue.hardTo(Sound.MENU_EDGE_LEFT, Turn.LEFT)` und
  `SoundCue.hardTo(Sound.MENU_EDGE_RIGHT, Turn.RIGHT)`.
- [x] `PlayGame.onFrame`: In `IN_MENU`, `IN_OPTIONS`, `IN_HIGHSCORE`, `IN_RANDOM_MENU`,
  `IN_RESULT` und `PAUSED` nach `followHeadingInMenu` `edgeHint.pace(activeMenuEdges())`
  aufrufen, in allen anderen Phasen `edgeHint.pace(MenuEdges.NONE)`. `activeMenuEdges`
  nach dem Muster von `activeMenuCanStep`; die Bildschirmklassen geben `edges()` ihres
  `DialMenu` heraus.
- [x] `PlayGameTest`: Im Hauptmenü erklingen nach Ende der Ansage `MENU_EDGE_LEFT` und
  `MENU_EDGE_RIGHT`; in der Runde nicht. Bestehende Tests prüfen, die exakte Klangfolgen
  über mehr als 300 ms Menüzeit erwarten, und bei Bedarf auf die betroffenen Klänge
  einschränken.
- [x] `SpeechSynthesisSpeaker.isSpeaking`: Das Objekt der laufenden Kette bekommt ein
  Feld `finished`, das nach der letzten Phrase (`onend`), bei `onerror` und bei Abbruch
  auf `true` geht. `isSpeaking` ist `true`, solange eine Kette läuft und nicht fertig ist.
  `silence` beendet sie. `ShownAndSpokenSpeaker` reicht `isSpeaking` durch.
- [x] `WebAudioSoundStage`: `play` leitet synthetische Klänge nach Art weiter: Ping,
  Pochen oder Glas.
  - Pochen: Sinus 220 Hz links bzw. 330 Hz rechts, Frequenz fällt in 160 ms exponentiell
    auf 80 %, Hüllkurve 15 ms exponentiell an, 150 ms aus.
  - Glas: Sinus 990 Hz bzw. 1320 Hz, 4 ms an, 400 ms aus, dazu Sinus ×2,76 mit einem
    Drittel der Stärke, 150 ms aus.
  - Hat der Cue eine `side`, läuft der Klang über einen Stereo-Panner (`pan` −1 bzw. +1)
    in `effects()`, ohne HRTF. TeaVM 0.17.1 bietet dafür
    `AudioContext.createStereoPanner()` und `StereoPannerNode.getPan()`.
- [x] `SoundMix.volumeOf`: die vier Hinweisklänge mit 0,35; `SoundFiles` behandelt sie wie
  `EXIT_PING`.
- [x] `docs/design.md`: neuer Abschnitt „Hinweis auf weitere Menüpunkte“ unter
  „Hauptmenü“ mit Takt, Klängen, Lautstärke und Sprachregel. In „Klänge der Stimmung
  niedlich“ die Ausnahme vermerken (Pochen wird Glas).

**Automatisierte Verifikation**:
- [x] `gradlew test` grün, darunter `EdgeHintTest`, `SoundCueTest`, `MoodTest` und die
  neuen Fälle in `PlayGameTest`.
- [x] `gradlew check -x test` grün (Architekturtest: `EdgeHint` nur mit Domänentypen).
- [x] `gradlew build` erzeugt die Web-App.

**Manuelle Verifikation**:
- [ ] Mit Kopfhörern im Hauptmenü auf Storymodus: nach der Ansage tiefes Pochen links,
  kurz danach höheres rechts, alle 4 s wieder. Kopfdrehen ändert die Seite nicht.
- [ ] Während einer Ansage, auch einer langen mit mehreren Sätzen, pocht es nicht.
- [ ] Auf Tutorial nur rechts, auf Optionen nur links, in Highscore nie.
- [ ] Stimmung niedlich: Glas statt Pochen.
- [ ] Effektlautstärke aus: kein Hinweis.

### Phase 3: Stimmungsvolle Knöpfe

Abhängigkeiten: Phase 1 (Pfeile im Knopf)

Gruselig zeigt der Knopf einen atmenden Lichtkegel, niedlich ein pulsierendes Neonschild.
Die Startseite zeigt immer den Lichtkegel.

**Aufgaben**:
- [x] `Display.show(Mood)` ergänzen, `RecordingDisplay` merkt sich die letzte Stimmung.
- [x] Test in `application`: Nach dem Start und nach dem Wechsel der Stimmung in den
  Optionen erhält das Display die gültige Stimmung. Dann in
  `OptionsScreen.applySettings` `display.show(settings.mood())` aufrufen.
- [x] `PageMood` (neu, `infrastructure/page`) nach dem Muster von `PageColors`: setzt
  `data-mood="cute"` an `<html>` bzw. entfernt das Attribut für gruselig.
  `PageDisplay.show(Mood)` ruft es auf.
- [x] `index.html`, Grundregel: `.slot .button` ohne Fläche, ohne Rahmen und ohne
  Rundung. Startseite: `#intro button` bekommt die Lichtkegel-Gestaltung unabhängig von
  `data-mood`.
- [x] `index.html`, Lichtkegel (Vorgabe, gruselig): `::before` hinter dem Inhalt mit
  `radial-gradient(ellipse closest-side, …)` aus `--accent`, nach außen über
  `color-mix(in srgb, var(--accent) …%, transparent)` ins Durchsichtige,
  `inset: -25% -10%`. Dazu `@keyframes breathe { 50% { opacity: .7; scale: .95; } }`
  mit 5 s, `ease-in-out`, endlos.
- [x] `index.html`, Neonschild (`:root[data-mood='cute'] .slot .button`): Rahmen 3 px
  `--button-frame`, Rundung 0,6 rem, äußerer und innerer `box-shadow`-Schein in
  `--button-frame`, `text-shadow` in `--button-frame`. Dazu
  `@keyframes neon-pulse` (Schein etwas schwächer und wieder stärker) mit etwa 4 s,
  `ease-in-out`, endlos.
- [x] Bei `prefers-reduced-motion: reduce` stehen Atmen und Pulsieren still.
- [x] Kompakte Knöpfe unter Karte und Ergebnistabelle (`data-screen='map'` und
  `'record'`) prüfen: Der Lichtkegel darf Karte und Tabelle nicht überdecken (`::before`
  bei diesen Layouts auf die Knopfhöhe begrenzen), und das Neonschild bleibt einzeilig hoch.
- [x] Gleiten beim Drehen (`slideIn`/`slideOut`) mit beiden Gestaltungen prüfen: Der
  Schein gleitet mit, und `#content` schneidet ihn nicht hart ab.
- [x] `PageLayoutTest`: Die Seite enthält Regeln für `data-mood='cute'`, und unter
  `prefers-reduced-motion` sind Atmen und Pulsieren abgeschaltet. `PagePaletteTest` bleibt
  unverändert grün, es gibt keine neuen Farbwerte.
- [x] `docs/design.md`, „Grafik → Palette und Schrift“, „Spielfläche“ und „Stimmung“:
  Knopfgestaltung je Stimmung, Startseite immer Lichtkegel, `data-mood`. Die alte
  Beschreibung „Fläche `--accent`, dicker Rahmen“ ersetzen.

**Automatisierte Verifikation**:
- [x] `gradlew test` grün, darunter die neuen Fälle zur Stimmung und `PageLayoutTest`.
- [x] `gradlew check -x test` grün.
- [x] `gradlew build` erzeugt die Web-App.

**Manuelle Verifikation**:
- [ ] Gruselig: Knöpfe in Hauptmenü, Optionen, Pause, Karte und Ergebnismenü sind
  atmende rote Lichtflecken ohne Rahmen, die Pfeile blinken an ihrem Rand.
- [ ] Niedlich: Neonschild mit sanft pulsierendem Schein; der Wechsel in den Optionen
  wirkt sofort.
- [ ] Invertiert: beide Gestaltungen in Türkis auf Weiß, gut lesbar.
- [ ] Startseite: „Spiel starten“ als Lichtkegel, auch wenn niedlich eingestellt ist.
- [ ] Karte in der Pause und Ergebnistabelle bleiben frei vom Schein.

## Notizen zur Umsetzung

- Phase 1: Die Knopfschrift teilt die Breite durch 11 statt 9,5, weil der Knopf für die
  Pfeile seitlich 0,7 em mehr Innenabstand hat.
- Phase 1/2: Der Highscore hat zwei Punkte (Zurück und Rekord). Wie im Plan gefordert
  zeigt er trotzdem keine Pfeile und gibt keinen Hinweis (`HighscoreScreen.edges()` ist
  `MenuEdges.NONE`).
- Phase 2: `EdgeHint` spielt über die `FeltSoundStage` (Stimmung, Vibration), nicht über
  die `SeenSoundStage`.
- Phase 3: Der Lichtkegel läuft nach `transparent` aus statt über `color-mix()`, weil
  `PagePaletteTest` Farbfunktionen außerhalb der Palette verbietet.

## Verweise

- `docs/design.md`: „Hauptmenü“, „Ausgang“ (Vorbild des synthetischen Pings), „Grafik“,
  „Stimmung“, „Klänge der Stimmung niedlich“, „Pause“
- `infrastructure/page/MapCanvas.java:15`: Blinktakt des Ziels (500 ms)
- Web Audio `StereoPannerNode`: https://developer.mozilla.org/en-US/docs/Web/API/StereoPannerNode
- `prefers-reduced-motion`: https://developer.mozilla.org/en-US/docs/Web/CSS/@media/prefers-reduced-motion
- `color-mix()`: https://developer.mozilla.org/en-US/docs/Web/CSS/color_value/color-mix
