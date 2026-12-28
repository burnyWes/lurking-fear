---
date: 2026-12-28T09:38:55+00:00
git_commit: 531f59e3d2bfd6d2561346ac89d78adb75abd0e0
branch: main
story: LF-035
topic: "Karte im Pausemenü, Umgebungsansage und einheitliche Menüklänge"
tags: [plan, pause, map, surroundings, speech, round, arena, touch-session, gestures, page-screen, canvas, sounds, menus, options, settings, random-menu]
status: ready
---

# PLAN: LF-035 — Karte im Pausemenü

In Tutorial, Story und Zufallsmodus zeigt das Pausemenü eine Karte, die sich beim
Erkunden nach und nach aufdeckt. Man kann sie mit zwei Fingern zoomen und mit einem
Finger verschieben. Der Knopf rückt dafür nach unten. Ein Zwei-Finger-Tippen in der
Pause beschreibt die Umgebung mit Worten. Außerdem bekommen alle Menüs
einen einheitlichen Klang fürs Öffnen und Starten, einen fürs Schließen und Zurück
und einen Klang beim Ändern von Werten.

Grundlage sind die Notiz „Karte im Pausemenü.“ in `docs/notes.txt`, das Gespräch vom
28.12.2026 und die vom Nutzer hinzugefügten Dateien `pause-open.wav`, `pause-close.wav`,
`zoom-in.wav` und `zoom-out.wav` in `src/main/webapp/sounds/`.

## Akzeptanzkriterien

**Menüklänge**
- `MENU_OPEN` (Datei aus `pause-open.wav`) spielt in diesen Fällen:
  - beim Öffnen der Pause, per Zwei-Finger-Tippen und bei der Rückkehr aus dem
    Hintergrund
  - beim Bestätigen eines Hauptmenüeintrags
  - bei „Start“ im Zufallsmenü
  - bei „Optionen“ in der Pause
- `MENU_CLOSE` (Datei aus `pause-close.wav`) spielt in diesen Fällen:
  - bei „Weiter“ und „Hauptmenü“ in der Pause
  - beim Zurückgehen aus Optionen, Highscore oder Zufallsmenü ins Hauptmenü, auch aus
    dem Zufallsmenü nach einer Runde
  - beim Zurückgehen aus den Optionen in die Pause
- Beide Klänge vibrieren 30 ms, so wie heute die Bestätigung. `MENU_CONFIRM` und
  `menu/confirm.wav` entfallen.
- Ändert sich in den Optionen oder im Zufallsmenü ein Wert tatsächlich, spielt
  `MENU_SELECT`.
  - Ausgenommen sind Einträge, die schon ein eigenes Hörbeispiel spielen:
    Lautstärken, Stimmung und Zielhilfe.
  - Am Anschlag ist wie bisher nur die Grenzansage zu hören, ohne Klang.
- Diese Stellen bleiben wie heute ohne Klang:
  - das Hauptmenü öffnen
  - aus dem Briefing die Runde starten

**Karte: Aufbau und Darstellung**
- In Tutorial, Story und Zufall zeigt die Pause von oben nach unten:
  - eine kleine Überschrift
  - die Karte mit dünnem Rahmen in der Textfarbe
  - einen niedrigen Knopf
  - den Ansagetext
- Arcade zeigt das Pausemenü wie bisher, ohne Karte.
- Beim Drehen gleitet nur der Knopf hinaus und hinein, die Karte bleibt stehen.
- Die Karte dreht sich nicht. „Vorne“, also die Startrichtung des Levels, ist oben.
- Farben in der normalen Darstellung:
  - Boden `#102aa0`
  - Wände `#ffffff`
  - Spieler `#00ff00`
  - Unbekanntes in der Hintergrundfarbe
- Invertiert gelten die exakten Komplemente:
  - Boden `#efd55f`
  - Wände `#000000`
  - Spieler `#ff00ff`
- Der Spieler wird als Pfeil gezeichnet:
  - Er ist 0,7 Kachel lang, mit einer Kerbe hinten von 40 % der Pfeillänge.
  - Er hat eine dünne Kontur in der Hintergrundfarbe.
  - Er sitzt an der genauen Position des Spielers.
  - Er zeigt in die Blickrichtung zum Zeitpunkt der Pause.
- Der Ausgang erscheint, sobald seine Kachel aufgedeckt ist.
  - Er wechselt alle 500 ms zwischen Akzentfarbe und Weiß, invertiert zwischen
    `#5fefd5` und `#000000`.
  - Bei „Bewegung reduzieren“ bleibt er dauerhaft in der Akzentfarbe.
- Gegner zeigt die Karte nicht.

**Karte: Aufdecken**
- Jede Kachel, auf der der Spieler steht, deckt sich selbst auf und dazu ihre vier
  geraden Nachbarn.
- Ein diagonaler Nachbar wird nur aufgedeckt, wenn eine der beiden Kacheln dazwischen
  Boden ist.
- Das Aufdecken beginnt mit der Startkachel und gilt nur für die laufende Runde.
- Eine Wandlinie liegt an jeder Kante zwischen aufgedecktem Boden und Wand. An Kanten
  zwischen aufgedecktem und unbekanntem Boden gibt es keine Linie.

**Karte: Zoom und Verschieben**
- Beim Öffnen der Pause steht der Spieler in der Mitte des Rahmens.
- Die Zoomstufe gibt an, wie viele Kacheln auf die kürzere Rahmenseite passen.
  - Sie reicht stufenlos von 3 bis 10.
  - Beim ersten Öffnen nach dem Laden der Seite steht sie auf 5.
  - Danach bleibt sie über Pausen und Runden hinweg erhalten, bis die Seite neu geladen
    wird. Gespeichert wird sie nicht.
- Gezoomt wird mit zwei Fingern, wenn der erste Finger auf der Karte aufgesetzt hat.
  - Der Punkt zwischen den Fingern bleibt dabei an seinem Platz.
  - Bewegen sich beide Finger gemeinsam, verschiebt sich die Karte mit.
- Wechselt der ganzzahlige Anteil der Zoomstufe, spielt einmal ein Zoom-Klang.
  - Beispiele: von 5,0 auf 4,9 spielt `zoom-in`, von 5,9 auf 6,0 spielt `zoom-out`.
  - Am Anschlag ändert sich die Stufe nicht mehr, deshalb spielt dann kein Klang.
- Ein Finger, der auf der Karte aufsetzt und sich bewegt, verschiebt sie in alle
  Richtungen.
  - Die Rahmenmitte bleibt dabei im kleinsten Rechteck um alle aufgedeckten Kacheln.
  - Dieselbe Grenze gilt nach dem Zoomen.
- Ein Ziehen, das auf der Karte beginnt, löst keine Wischgeste aus.
- Ein Tippen bestätigt überall, auch auf der Karte.
- Außerhalb der Karte bleiben alle Gesten wie bisher.

**Umgebungsansage**
- In Leveln mit Karte sagt ein Zwei-Finger-Tippen in der Pause die Umgebung an.
  - In der Runde pausiert das Zwei-Finger-Tippen weiter.
  - In Arcade bewirkt es in der Pause nichts.
  - Die Ansage lässt sich beliebig oft wiederholen und unterbricht laufende Sprache.
- Die Richtungen beziehen sich auf die Karte.
  - Norden ist oben, also die Startrichtung des Levels, Osten ist rechts.
  - Die Blickrichtung ist die vom Zeitpunkt der Pause.
- Die Ansage besteht aus diesen Teilen in dieser Reihenfolge:
  1. **Blickrichtung**: in beiden Modi, auf 8 Himmelsrichtungen gerundet (Fächer von
     je 45°). Beispiel: „Du schaust nach Nordosten.“
  2. **Wände**:
     - Mit Himmelsrichtungen werden Norden, Osten, Süden und Westen genannt.
     - Im relativen Modus werden vorne, rechts, hinten und links genannt, gemessen
       entlang der genauen Blickrichtung.
     - Gemessen wird von der genauen Position aus und auf halbe Meter gerundet,
       mindestens 0,5.
     - Liegt auf dem Weg zur Wand eine noch nicht aufgedeckte Kachel, heißt es
       „unbekannt“.
     - Beispiel: „Wand Norden 1,5 Meter, Osten unbekannt, Süden 0,5, Westen 1.“
  3. **Raum oder Gang**:
     - Ein Raum besteht aus zusammenhängenden Bodenkacheln, die jeweils zu einem
       2×2-Bodenblock gehören. Jede andere Bodenkachel ist Gang.
     - Im Raum wird die Größe genannt, sobald alle Kacheln des Raums aufgedeckt sind:
       „Raum 3 mal 4 Meter.“ Sonst heißt es: „Raumgröße noch unbekannt.“
     - Danach folgen die Richtungen, in die aufgedeckte Gänge aus dem Raum führen:
       „Gänge nach Norden und Westen.“ Ist kein Gang bekannt, entfällt der Satz.
     - Im Gang werden die Richtungen genannt, in die er von der eigenen Kachel aus
       weiterführt: „Gang nach Norden und Süden.“
  4. **Ausgang**: nur wenn er aufgedeckt ist, mit Richtung in 8 Stufen und Luftlinie in
     ganzen Metern: „Ausgang Nordosten, 4 Meter.“
- Im relativen Modus heißen die Richtungen bei Gängen und beim Ausgang vorne, vorne
  rechts, rechts, hinten rechts, hinten, hinten links, links und vorne links.
  - Gänge folgen der Hauptrichtung, die der Blickrichtung am nächsten liegt.
- Neue Option „Richtungen“ mit den Werten „Himmelsrichtungen“ (Standard) und „relativ“.
  - Sie steht im Optionsmenü direkt nach „Zielhilfe“.
  - Tippen schaltet um, Wischen nach rechts oder links wählt den Wert. Am Anschlag
    kommt eine Grenzansage.
  - Sie wird dauerhaft gespeichert.
- In Leveln mit Karte enthält die Hilfe der Pause zusätzlich den Satz „mit zwei Fingern
  tippen beschreibt die Umgebung“.
  - Er steht beim Öffnen hinter „nach oben wischen wiederholt“ und beim Wischen nach
    oben hinter „tippe zum Bestätigen“.
  - In Arcade bleibt die Hilfe unverändert.

## Wesentliche Entscheidungen und Abwägungen

1. **Karte nur in Leveln mit Laufen:**
   - Warum: In Arcade steht man auf einer offenen Fläche, die Karte zeigte nichts.
   - Auswirkung: `PlayedLevel.hasMap()` ist bei Tutorial, Story und Random `true`, bei
     Arcade `false`.
2. **Aufgedecktes Wissen in der Domäne, als Teil von `Round`:**
   - Warum: Die Regel zum Aufdecken ist Fachlogik und lässt sich ohne Browser testen.
   - Auswirkung: Die neue Klasse `ExploredMap` deckt beim Erzeugen der Runde und nach
     jedem Gehen in `Round.advance` auf. `Round.exploredMap()` gibt sie heraus.
3. **Kartenansicht als Wertobjekt `MapView`:**
   - Warum: Grenzen, Zoom um den Fingermittelpunkt und die Klangschwellen sollen reine
     Unit-Tests haben.
   - Auswirkung: `MapView` rechnet in Kacheln und Metern und bekommt den Kartenrahmen
     in Pixeln. `PauseScreen` hält die aktuelle Ansicht bis zum Neuladen der Seite.
4. **Gesten auf der Karte in `TouchSession`:**
   - Warum: Das schließt an LF-034 an. Was eine Geste ist, entscheidet die Domäne.
   - Auswirkung:
     - Neu ist `fingerMoved(...)`. Neue Ergebnisse sind `TouchOutcome.Panned` und
       `TouchOutcome.Pinched`.
     - Den Kartenrahmen erfährt `TouchSession` über `ScreenSize.mapFrame()`.
     - Den Rahmen liefert `PageScreen` nur, solange die Karte sichtbar ist.
     - Ein Ziehen auf der Karte unterdrückt die Wischgesten. Tippen bleibt erhalten.
5. **Eigener Screen und eigenes Neuzeichnen:**
   - Warum: Die Karte darf beim Drehen nicht mitgleiten. Verschieben und Zoomen
     brauchen ein schnelles Neuzeichnen, ohne den Knopf neu aufzubauen.
   - Auswirkung:
     - Neu sind der Screen `MapScreen(heading, button, picture)` und die Methode
       `Display.redraw(MapPicture)`.
     - Gezeichnet wird in einem `<canvas>` im neuen Element `#map-frame`.
     - Farben kommen aus CSS-Variablen je Farbschema. Das Blinken regelt die Seite.
6. **Blickrichtung beim Anhalten festhalten:**
   - Warum: `openPause()` setzt `front` neu. Danach ist die Blickrichtung aus der Runde
     verloren. `Round` speichert sie nicht.
   - Auswirkung: `PlayGame.suspendRound()` merkt sich `currentHeading().direction()`.
     Das deckt auch die Pause nach der Rückkehr aus dem Hintergrund ab.
7. **Einheitliche Menüklänge:**
   - Warum: Öffnen und Schließen sollen in allen Menüs gleich klingen.
   - Auswirkung:
     - In `Sound` ersetzen `MENU_OPEN` und `MENU_CLOSE` den Eintrag `MENU_CONFIRM`.
     - In `Vibration` wird `MENU_CONFIRM` zu `MENU_TRANSITION` (30 ms) umbenannt.
     - Die Dateien wandern nach `sounds/menu/open.wav`, `close.wav`, `zoom-in.wav` und
       `zoom-out.wav`.
8. **Umgebung als Domänenbericht, Sprache in der Anwendung:**
   - Warum: Räume erkennen, Abstände messen und Unbekanntes erkennen ist Fachlogik.
     Die Formulierung gehört wie bei `SpokenStatus` in die Anwendungsschicht.
   - Auswirkung:
     - `ExploredMap.surroundingsOf(Position, Angle)` liefert einen `Surroundings`-Bericht.
     - `SpokenSurroundings` formuliert ihn je nach `DirectionStyle`.
     - Räume erkennt die `Arena` über die 2×2-Regel, für alle Level gleich. Die
       Raumliste des Zufallsmodus wird dafür nicht genutzt.
9. **Unbekannte Wände ausdrücklich nennen:**
   - Warum: Die Ansage verrät nichts Unerkundetes, bleibt aber vollständig.
   - Auswirkung: Ein Wandstrahl prüft alle durchquerten Kacheln auf „aufgedeckt“.
10. **Richtungsmodus als Einstellung:**
    - Warum: Wer sich im Spiel dreht, denkt eher relativ, auf der Karte eher in
      Himmelsrichtungen.
    - Auswirkung:
      - Neu sind `DirectionStyle` in `GameSettings`, `OptionsItem.DIRECTIONS` und ein
        Feld in `SettingsFormat`.
      - Ältere gespeicherte Einstellungen ohne dieses Feld lesen sich als
        `COMPASS`.

## Ausgangslage

```
PlayGame (application)
  TWO_FINGER_TAP in Runde -> pause() -> suspendRound() -> openPause()
                                                           fixFront()
                                                           PauseScreen.open()
                                                             MENU_CONFIRM
                                                             display.show(MenuScreen)
  PAUSED: onFrame -> PauseScreen.turnTo(heading) -> display.slide(MenuScreen, turn)

TouchInput (infrastructure)   touchstart/touchend/touchcancel je Finger,
                              touchmove nur preventDefault
TouchSession (domain)         fingerDown/fingerUp/fingerCancelled
                              -> HoldStarted, HoldEnded, Recognized(gesture)

Round (domain)                kennt Position, aber weder Blickrichtung noch
                              Erkundetes
Arena (domain)                Bodenkacheln; alles andere ist Wand (ganze Kacheln)
```

Pause heute (`#surface` hat drei gleich hohe Rasterzeilen):

```
+---------------------------+
| PAUSE                     |
|                           |
+---------------------------+
| [         WEITER        ] |
| [                       ] |
+---------------------------+
|                           |
| Ansagetext                |
+---------------------------+
```

Heutige Stellen mit `MENU_CONFIRM`:
- `PauseScreen.java:35`
- `PlayGame.java:308`, `:324`, `:401`, `:409`, `:417`, `:424`, `:506` und `:534`

## Zielbild

Pause mit Karte (`#surface[data-screen='map']`):

```
+---------------------------+
| PAUSE                     |   kleine Überschrift
+---------------------------+
|+-------------------------+|
||     ###########         ||
||     #.........#         ||   Karte (canvas), dünner Rahmen
||     #....▲....#         ||   Spieler mittig beim Öffnen
||     #.........######    ||
||     ####.####.....▓     ||   ▓ = Ausgang, blinkt
||        #.#              ||   Gang ins Unbekannte: keine Linie
|+-------------------------+|
+---------------------------+
| [         WEITER        ] |   niedriger Knopf, gleitet beim Drehen
+---------------------------+
| Ansagetext                |
+---------------------------+
```

Spielerpfeil, zeigt nach vorne:

```
        ▲
       / \
      /   \
     /  ^  \
    /  / \  \
   /__/   \__\
```

Ablauf:

```
PlayGame
  suspendRound(): pausedFacing = currentHeading().direction()
  openPause():    pauseScreen.open(level.hasMap()
                      ? Optional.of(new PausedMap(round.exploredMap(),
                                                  round.playerPosition(), pausedFacing))
                      : Optional.empty())
  respondTo(Panned)  -> PAUSED: pauseScreen.pan(panned)
  respondTo(Pinched) -> PAUSED: pauseScreen.pinch(pinched)

PauseScreen
  open(map):  MENU_OPEN, view = view.centeredOn(player), display.show(MapScreen)
  turnTo:     display.slide(MapScreen, turn)            (nur der Knopf gleitet)
  pan/pinch:  view = view.panned/pinched(..., bounds)
              Zoom-Klang bei Stufenwechsel
              display.redraw(picture)

TouchSession
  erster Finger setzt im mapFrame auf -> Berührung gehört der Karte
    fingerMoved (ein Finger)        -> Panned(rechts, runter, frame)
    zweiter Finger, fingerMoved     -> Pinched(mitteVorher, mitteNachher, spreizung, frame)
    erster Finger ab                -> HoldEnded + Recognized nur bei Tippen

PageScreen / MapCanvas (infrastructure)
  MapScreen -> data-screen="map", #map-frame sichtbar, Canvas zeichnen,
               Knopf im Slot von #content
  mapFrame() -> Optional<ScreenArea> aus getBoundingClientRect des Canvas
```

## Abstraktionen und Wiederverwendung

Wiederverwendet werden:
- `Arena.contains` und `Arena.floorTiles`
- `RoundRules.exit()`
- `Tile`, `Position` und `Angle`
- `DialMenu`, `Button` und `MenuChange`
- `GestureRecognizer.recognizesTap`
- `SoundCue.atListener`
- die Rahmenbedingungen von `PageScreen.slide`

Die Dateien im Einzelnen:

- `src/main/java/lurkingfear/game/domain`
  - `Sound.java`: `MENU_CONFIRM` entfällt, neu sind `MENU_OPEN`, `MENU_CLOSE`,
    `MAP_ZOOM_IN` und `MAP_ZOOM_OUT`.
  - `Vibration.java`: `MENU_CONFIRM` wird zu `MENU_TRANSITION(30)`, genutzt für
    `MENU_OPEN` und `MENU_CLOSE`. Die Zoom-Klänge vibrieren nicht.
  - `ExploredMap.java`: neu. Veränderlich, gehört der `Round`.
    - `reveal(Tile)` deckt nach der Regel aus Variante C auf.
    - `revealedFloor()` und `wallLines()` liefern den Bodenbestand und die Wandlinien.
    - `revealedExit()` liefert den Ausgang, sobald er aufgedeckt ist.
    - `bounds()` liefert das umschließende Rechteck.
    - `picture(Position, Angle, MapView)` erzeugt das Bild für die Anzeige.
  - `WallLine.java`: neu, `record WallLine(Position from, Position to)` für eine
    Kachelkante.
  - `TileBounds.java`: neu, das Rechteck um die Kacheln.
    - Komponenten: `leftColumn`, `bottomRow`, `rightColumn`, `topRow`.
    - `clamp(Position)` hält einen Punkt innerhalb von `[leftColumn, rightColumn + 1]`
      und `[bottomRow, topRow + 1]` in Metern.
  - `MapView.java`: neu, `record MapView(double tilesAcross, Position center)`.
    - `standard()`, `centeredOn(Position)`, `panned(...)`, `pinched(...)` und
      `zoomSoundTowards(MapView)`.
  - `MapPicture.java`: neu, ein Wertobjekt mit allem, was die Seite zum Zeichnen
    braucht.
    - `floor`, `walls`, `exit`, `player`, `facing` und `view`.
  - `MapScreen.java`: neu, `record MapScreen(String heading, Optional<Button> button,
    MapPicture picture) implements Screen`.
  - `Screen.java`: `permits` um `MapScreen` erweitert.
  - `Display.java`: neue Methode `void redraw(MapPicture picture)`.
  - `ScreenArea.java`: neu, `record ScreenArea(double left, double top, double width,
    double height)`.
    - `contains(TouchSample)` und `shorterSide()`.
  - `ScreenPoint.java`: neu, `record ScreenPoint(double x, double y)`.
  - `ScreenSize.java`: neue Komponente `Optional<ScreenArea> mapFrame`.
    - Der Konstruktor mit zwei Parametern bleibt und setzt `Optional.empty()`.
  - `TouchSession.java`: neu sind `fingerMoved(...)`, der Zustand „Berührung gehört der
    Karte“ und die letzten Samples je Finger.
  - `TouchOutcome.java`: neue Records.
    - `Panned(double rightward, double downward, ScreenArea frame)`
    - `Pinched(ScreenPoint midpointBefore, ScreenPoint midpointAfter, double spread,
      ScreenArea frame)`
  - Für die Umgebungsansage (Phase 4) kommen neu dazu:
    - `CompassDirection.java`: 8 Himmelsrichtungen.
    - `DirectionStyle.java`: `COMPASS` und `RELATIVE`.
    - `Surroundings.java`, `WallReading.java`, `Place.java`, `RoomSize.java` und
      `ExitReading.java`: der Bericht.
    - `Arena.java`: `roomTiles()`, `roomAround(Tile)` und `tilesCrossed(Position,
      Angle)`.
    - `ExploredMap.java`: `surroundingsOf(...)`.
    - `GameSettings.java`: Komponente `directions`.
    - `OptionsItem.java`: `DIRECTIONS`.
  - `Round.java`: Feld `ExploredMap explored`.
    - Es deckt im Konstruktor und nach `walk(...)` in `advance` die Kachel unter dem
      Spieler auf.
    - Getter `exploredMap()`.
- `src/main/java/lurkingfear/game/application`
  - `PlayedLevel.java`: `hasMap()`.
  - `PausedMap.java`: neu, `record PausedMap(ExploredMap map, Position player, Angle
    facing)`.
  - `PauseScreen.java`: Feld `MapView view` und `Optional<PausedMap> map`.
    - `open(Optional<PausedMap>)`, `pan(Panned)`, `pinch(Pinched)`.
    - Neue Klänge `MENU_OPEN` und Zoom.
    - `selectionScreen()` liefert `MapScreen` oder `MenuScreen`.
  - `PlayGame.java`: `onFingerMoved(...)`, Feld `pausedFacing`, die Weitergabe von
    `Panned` und `Pinched` und die Klänge `MENU_OPEN` und `MENU_CLOSE`.
  - `OptionsScreen.java` und `RandomScreen.java`: `MENU_SELECT` bei tatsächlicher
    Wertänderung. `OptionsScreen` bekommt außerdem den Eintrag „Richtungen“.
  - `SpokenOptions.java`: Texte für „Richtungen“.
  - `SpokenSurroundings.java`: neu, formuliert die Umgebungsansage.
  - `SpokenPause.java`: Hinweis auf das Zwei-Finger-Tippen.
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/SoundFiles.java`: Pfade für die vier neuen Klänge, `menu/confirm.wav`
    entfällt.
  - `touch/TouchInput.java`: Ein zusätzlicher Listener meldet `touchmove` als
    `onFingerMoved`.
    - Den Kartenrahmen holt er über einen übergebenen
      `Supplier<Optional<ScreenArea>>`.
  - `page/PageScreen.java`: Zeigt `MapScreen` an, liefert `mapFrame()` und
    `redraw(MapPicture)`.
  - `page/MapCanvas.java`: neu, zeichnet ein `MapPicture` in den Canvas.
    - Berücksichtigt `devicePixelRatio`, Farben aus CSS-Variablen, Blinken und
      Neuzeichnen bei `resize`.
  - `page/PageDisplay.java`: Leitet `redraw` weiter. Effekte werden für `MapScreen`
    wie bei Menüs gelöscht.
  - `LurkingFear.java`: Verdrahtet `onFingerMoved` und `PageScreen::mapFrame`.
  - `settings/SettingsFormat.java`: Feld `directions`.
- `src/main/webapp`
  - `index.html`:
    - Neue CSS-Variablen `--map-floor`, `--map-wall`, `--map-player` und
      `--map-exit-blink` für beide Farbschemata.
    - Neues Element `#map-frame` mit `<canvas id="map">`.
    - Raster für `data-screen='map'`.
  - `sounds/`:
    - `pause-open.wav` wird zu `menu/open.wav`, `pause-close.wav` zu `menu/close.wav`.
    - `zoom-in.wav` und `zoom-out.wav` wandern nach `menu/`.
    - `menu/confirm.wav` wird gelöscht.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Einheitliche Menüklänge

Abhängigkeiten: keine

Alle Menüs klingen beim Öffnen und Starten, beim Schließen und Zurück und beim Ändern
von Werten einheitlich.

**Aufgaben**:
- [ ] Die Dateien verschieben: `sounds/pause-open.wav` nach `sounds/menu/open.wav`,
  `sounds/pause-close.wav` nach `sounds/menu/close.wav`, `sounds/zoom-in.wav` und
  `sounds/zoom-out.wav` nach `sounds/menu/`. Danach `sounds/menu/confirm.wav` löschen.
- [ ] `Sound`: `MENU_CONFIRM` ersetzen durch `MENU_OPEN` und `MENU_CLOSE`. Die Zoom-Klänge
  `MAP_ZOOM_IN` und `MAP_ZOOM_OUT` kommen gleich mit dazu.
- [ ] `Vibration` test-getrieben in `VibrationTest` anpassen:
  - `MENU_CONFIRM` heißt künftig `MENU_TRANSITION(30)`.
  - `MENU_OPEN` und `MENU_CLOSE` vibrieren 30 ms.
  - `MAP_ZOOM_IN` und `MAP_ZOOM_OUT` vibrieren nicht.
- [ ] `SoundFiles`: Pfade `menu/open.wav`, `menu/close.wav`, `menu/zoom-in.wav` und
  `menu/zoom-out.wav` eintragen.
- [ ] `PauseScreen.open`: `MENU_OPEN` spielen.
- [ ] `PlayGame` umstellen:
  - `MENU_OPEN` spielen in `confirm(MainMenuItem)`, bei „Start“ in
    `respondInRandomMenu` und in `openOptionsFromPause`.
  - `MENU_CLOSE` spielen in `resumeRound`, bei `MAIN_MENU` in `confirmInPause`, in
    `returnToMainMenu`, in `returnFromRandomMenu` (Zweig nach einer Runde) und in
    `returnToPause`.
- [ ] `OptionsScreen`: `MENU_SELECT` spielen, sobald sich der Wert ändert. Am Anschlag
  bleibt es still. Das gilt bei:
  - Sprechtempo schneller, langsamer und Zurücksetzen auf normal
  - Vibration ein und aus
  - Farben
  - Sprache, Effekte und Musik ein und aus
  - Ausgenommen sind Lautstärke, Stimmung und Zielhilfe.
- [ ] `RandomScreen`: `MENU_SELECT` spielen, wenn sich Größe oder Zombieanzahl ändert.
- [ ] Tests in `PlayGameTest` mit `RecordingSoundStage`. Erwartet wird jeweils der
  genannte Klang:
  - [ ] Zwei-Finger-Tippen in einer Runde spielt `MENU_OPEN`.
  - [ ] Rückkehr aus dem Hintergrund in die Pause spielt `MENU_OPEN`.
  - [ ] Hauptmenüeintrag bestätigen spielt `MENU_OPEN`. Geprüft wird an Tutorial und
    Optionen.
  - [ ] „Weiter“ spielt `MENU_CLOSE`.
  - [ ] „Hauptmenü“ in der Pause spielt `MENU_CLOSE`.
  - [ ] „Optionen“ in der Pause spielt `MENU_OPEN`, „Zurück“ dort spielt
    `MENU_CLOSE`.
  - [ ] „Zurück“ aus dem Highscore spielt `MENU_CLOSE`.
  - [ ] Das Hauptmenü öffnen und eine Runde aus dem Briefing starten spielen keinen
    Menüklang.
- [ ] Tests in `RandomModeTest`:
  - [ ] „Start“ spielt `MENU_OPEN`.
  - [ ] „Zurück“ nach einer Runde spielt `MENU_CLOSE`.
  - [ ] Eine geänderte Größe spielt `MENU_SELECT`.
  - [ ] Am Größen-Anschlag spielt nichts.
- [ ] Tests für die Optionen in `PlayGameTest`:
  - [ ] Farben umschalten spielt `MENU_SELECT`.
  - [ ] Sprechtempo am Anschlag spielt nichts.
  - [ ] Effekte-Lautstärke spielt nur das Hörbeispiel, ohne `MENU_SELECT`.
  - [ ] Stimmung wechseln spielt nur ihr Hörbeispiel.

**Automatisierte Verifikation**:
- [ ] `VibrationTest`, `PlayGameTest` und `RandomModeTest` grün
- [ ] Kein Treffer mehr für `MENU_CONFIRM` und `confirm.wav` in `src/`
- [ ] `gradlew test` grün
- [ ] `gradlew check -x test` grün
- [ ] `gradlew build` grün

**Manuelle Verifikation**:
- [ ] Auf dem Handy klingen Pause öffnen, Hauptmenüeinträge und „Start“ mit dem neuen
  Öffnen-Klang.
- [ ] „Weiter“, „Hauptmenü“ und alle „Zurück“ klingen mit dem Schließen-Klang.
- [ ] Werte ändern klingt wie der Wechsel eines Menüpunkts.

### Phase 2: Karte anzeigen

Abhängigkeiten: Phase 1

Die Pause zeigt in Tutorial, Story und Zufall die aufgedeckte Karte mit Spieler und
Ausgang, zentriert auf den Spieler und mit Zoom 5. Gesten gibt es noch keine.

**Aufgaben**:
- [ ] `WallLine` und `TileBounds` anlegen. `TileBounds.clamp` wird test-getrieben in
  `TileBoundsTest` entwickelt:
  - [ ] ein Punkt im Rechteck bleibt unverändert
  - [ ] ein Punkt außerhalb wird je Achse auf den Rand gesetzt, wobei der rechte und der
    obere Rand bei `+1` liegen
- [ ] `ExploredMap` test-getrieben in `ExploredMapTest` entwickeln, Arenen mit
  `Arena.drawn`:
  - [ ] Startkachel im Gang: Die Kachel und ihre vier geraden Nachbarn aus Boden sind
    aufgedeckt.
  - [ ] Eine Diagonale ist aufgedeckt, wenn eine Kachel dazwischen Boden ist, zum
    Beispiel in einer Raumecke.
  - [ ] Eine Diagonale hinter einer Wandecke bleibt verborgen, wie im Beispiel aus der
    Diskussion.
  - [ ] Wandlinien liegen an Kanten zwischen aufgedecktem Boden und Wand.
  - [ ] An einer Kante zu unbekanntem Boden liegt keine Wandlinie.
  - [ ] Am Rand der Arena (Kachelzeile oder -spalte 0) liegt eine Wandlinie.
  - [ ] Der Ausgang ist leer, bis seine Kachel aufgedeckt ist, danach vorhanden.
  - [ ] `bounds()` umschließt genau die aufgedeckten Kacheln.
- [ ] `Round`: `ExploredMap` mit `rules.arena()` und `rules.exit()` erzeugen. Aufdecken
  im Konstruktor und in `advance` nach `walk(...)`, Getter `exploredMap()`. Tests in
  `StoryRoundTest` und `RandomRoundTest`:
  - [ ] Zum Rundenstart ist die Startkachel aufgedeckt.
  - [ ] Nach dem Laufen sind die Kacheln entlang des Wegs aufgedeckt.
- [ ] `MapView` mit `standard()` (5 Kacheln, Mittelpunkt `(0, 0)`) und
  `centeredOn(Position)` anlegen. In `MapViewTest`:
  - [ ] Die Standardstufe ist 5.
  - [ ] `centeredOn` ändert nur den Mittelpunkt.
- [ ] `MapPicture`, `MapScreen` sowie `Screen.permits` und `Display.redraw(MapPicture)`
  anlegen bzw. anpassen. `RecordingDisplay` zeichnet `redraw` auf. Den Test zu
  `MapScreen` in `ScreenTest` ergänzen, dass eine leere Überschrift abgelehnt wird.
- [ ] `PlayedLevel.hasMap()`: `true` außer bei `Arcade`.
- [ ] `PlayGame.suspendRound()`: `pausedFacing = currentHeading().direction()`.
  `openPause()` übergibt `Optional<PausedMap>` an `PauseScreen.open`.
- [ ] `PauseScreen` umstellen:
  - `open(Optional<PausedMap>)` setzt `view = view.centeredOn(player)`.
  - `selectionScreen()` liefert bei vorhandener Karte
    `MapScreen(SpokenPause.HEADING, button, map.picture(...))`.
  - `resumeAt` und `turnTo` nutzen denselben Screen.
- [ ] Tests in `PlayGameTest`:
  - [ ] Die Pause im Tutorial zeigt einen `MapScreen`, dessen Spielerposition gleich
    der Rundenposition ist.
  - [ ] Der Ansichtsmittelpunkt ist gleich der Spielerposition, der Zoom ist 5.
  - [ ] Die Blickrichtung im Bild ist die Richtung beim Anhalten, auch wenn man sich in
    der Pause dreht.
  - [ ] Die Pause in Arcade zeigt einen `MenuScreen`.
  - [ ] Beim Drehen in der Pause wird ein `MapScreen` mit dem neuen Knopf gleitend
    gezeigt.
  - [ ] Pause nach der Rückkehr aus dem Hintergrund zeigt die Karte.
  - [ ] Nach den Optionen zurück in die Pause zeigt wieder die Karte.
- [ ] `index.html` anpassen:
  - Variablen `--map-floor`, `--map-wall`, `--map-player` und `--map-exit-blink` für
    beide Schemata, mit den Werten aus den Akzeptanzkriterien. `--map-exit-blink` ist
    `#ffffff` bzw. `#000000`.
  - `<div id="map-frame" hidden><canvas id="map"></canvas></div>` zwischen `#heading`
    und `#content` einfügen.
  - Für `#surface[data-screen='map']` gilt `grid-template-rows: auto minmax(0, 1fr)
    auto auto`.
  - `#map-frame` sitzt in Zeile 2 mit dünnem Rahmen `var(--ink)`. `#content` sitzt in
    Zeile 3 mit fester Höhe von etwa `clamp(4.5rem, 12dvh, 7rem)`. `#footer` sitzt in
    Zeile 4.
  - Die Überschrift wird klein, wie `.briefing-heading`.
- [ ] `MapCanvas` (infrastructure/page) zeichnet ein `MapPicture`:
  - Größe: Pixel je Kachel = kürzere Seite des Canvas / `tilesAcross`. Der
    Ansichtsmittelpunkt liegt in der Canvas-Mitte, „vorne“ zeigt nach oben. Gerechnet
    wird mit `devicePixelRatio`.
  - Reihenfolge:
    - Hintergrund `--surface`
    - Bodenkacheln `--map-floor`
    - Ausgang im Blinkzustand
    - Wandlinien `--map-wall`, Breite etwa 6 % einer Kachel, mindestens 2 px
    - Pfeil
  - Pfeil:
    - Spitze vorne, zwei hintere Ecken.
    - Eine Kerbe, deren Mittelpunkt 40 % der Länge nach innen versetzt ist.
    - Länge 0,7 Kachel, gedreht um `facing`.
    - Füllung `--map-player`, Kontur `--surface`.
  - Blinken: Solange die Karte sichtbar ist, wird alle 500 ms neu gezeichnet und
    zwischen `--accent` und `--map-exit-blink` gewechselt. Gilt
    `prefers-reduced-motion: reduce`, bleibt `--accent`.
  - Bei `resize` wird das letzte Bild neu gezeichnet.
- [ ] `PageScreen` anpassen:
  - Für `MapScreen` werden `data-screen="map"` gesetzt, `#map-frame` sichtbar gemacht
    und der Knopf im Slot gezeigt.
  - `slide` lässt nur den Slot gleiten und zeichnet die Karte neu.
  - Bei allen anderen Screens wird `#map-frame` versteckt und das Blinken gestoppt.
  - `redraw(MapPicture)` zeichnet nur den Canvas neu.
  - `showHeadingOf` und `slotOf` werden um `MapScreen` ergänzt.
- [ ] `PageDisplay.redraw` an `PageScreen` weiterleiten.

**Automatisierte Verifikation**:
- [ ] `TileBoundsTest`, `ExploredMapTest`, `MapViewTest` und `ScreenTest` grün
- [ ] neue Fälle in `StoryRoundTest`, `RandomRoundTest` und `PlayGameTest` grün
- [ ] `gradlew test` grün
- [ ] `gradlew check -x test` grün, einschließlich Architekturtest
- [ ] `gradlew build` grün (TeaVM)

**Manuelle Verifikation**:
- [ ] Im Story-Level 2 zeigt die Pause nach einigen Schritten die erkundeten Gänge in
  Blau mit weißen Wänden, und ein Gang ins Unbekannte endet offen.
- [ ] Der grüne Pfeil steht in der Mitte und zeigt in die Blickrichtung. Die Kerbe
  hinten ist klar zu erkennen.
- [ ] Der Ausgang blinkt rot und weiß, sobald man ihn aufgedeckt hat.
- [ ] Mit invertierten Farben (Optionen aus der Pause) erscheinen gelber Boden, schwarze
  Wände und ein magentafarbener Pfeil.
- [ ] Beim Drehen gleitet nur der Knopf, die Karte bleibt stehen.
- [ ] In Arcade sieht die Pause aus wie bisher.

### Phase 3: Zoomen und verschieben

Abhängigkeiten: Phase 2

Die Karte lässt sich mit zwei Fingern zoomen und mit einem Finger verschieben. Die
Zoomstufe bleibt bis zum Neuladen erhalten.

**Aufgaben**:
- [ ] `ScreenArea` mit `contains(TouchSample)` und `shorterSide()` sowie `ScreenPoint`
  anlegen. Dazu Tests in `ScreenAreaTest`.
- [ ] `ScreenSize`: Komponente `Optional<ScreenArea> mapFrame` mit Konstruktor ohne
  Rahmen. In `ScreenSizeTest` ergänzen, dass der Rahmen standardmäßig fehlt.
- [ ] `MapView` test-getrieben in `MapViewTest` erweitern:
  ```java
  public MapView panned(double rightwardPixels, double downwardPixels,
                        ScreenArea frame, TileBounds bounds)
  public MapView pinched(ScreenPoint midpointBefore, ScreenPoint midpointAfter,
                         double spread, ScreenArea frame, TileBounds bounds)
  public Optional<Sound> zoomSoundTowards(MapView next)
  ```
  - [ ] Verschieben um eine kürzere Rahmenseite nach rechts bewegt den Mittelpunkt um
    `tilesAcross` Meter nach links. Ein Ziehen nach unten bewegt ihn nach vorne (oben
    auf der Karte).
  - [ ] Verschieben hält den Mittelpunkt in `bounds`.
  - [ ] Spreizen um den Faktor 2 halbiert `tilesAcross`, Zusammenziehen verdoppelt es.
  - [ ] `tilesAcross` bleibt zwischen 3 und 10.
  - [ ] Der Kartenpunkt unter `midpointBefore` liegt danach unter `midpointAfter`,
    sowohl bei reinem Zoom als auch bei Zoom mit Verschiebung.
  - [ ] Nach dem Zoomen hält die Ansicht den Mittelpunkt in `bounds`.
  - [ ] Ein Wechsel des ganzzahligen Anteils ergibt `MAP_ZOOM_IN` (z. B. 5,0 → 4,9)
    bzw. `MAP_ZOOM_OUT` (z. B. 5,9 → 6,0). Ohne Wechsel kommt nichts, auch am
    Anschlag (10 → 10) nicht.
- [ ] `TouchOutcome.Panned` und `TouchOutcome.Pinched` anlegen.
- [ ] `TouchSession.fingerMoved(int, TouchSample, ScreenSize)` test-getrieben in
  `TouchSessionTest`:
  - [ ] Setzt der erste Finger im `mapFrame` auf und bewegt sich, kommt `Panned` mit
    der Differenz zum vorigen Sample.
  - [ ] Setzt der erste Finger außerhalb des Rahmens oder ganz ohne Rahmen auf, ergibt
    eine Bewegung nichts. Das Wischen wird beim Abheben wie bisher erkannt.
  - [ ] Ein Wisch, der auf der Karte begann, meldet beim Abheben nur `HoldEnded`, aber
    keine Geste.
  - [ ] Ein Tippen auf der Karte meldet beim Abheben weiterhin `TAP_TOP` oder
    `TAP_BOTTOM`.
  - [ ] Liegt der erste Finger auf der Karte und bewegt sich der zweite oder der erste
    Finger, kommt `Pinched` mit dem Mittelpunkt vorher und nachher und der Spreizung
    (Abstand nachher geteilt durch Abstand vorher).
  - [ ] Bei zwei Fingern kommt kein `Panned` mehr.
  - [ ] Hebt der zweite Finger ab, während der erste liegen bleibt, verschiebt der
    erste wieder (`Panned`).
  - [ ] Bewegungen unbekannter oder weiterer Finger ergeben nichts.
  - [ ] Die bisherigen Fälle aus LF-034 bleiben grün.
- [ ] `PauseScreen` erweitern:
  - `pan(Panned)` und `pinch(Pinched)` berechnen die neue Ansicht mit
    `map.bounds()` und spielen den Zoom-Klang über `SoundCue.atListener`.
  - Danach rufen sie `display.redraw(...)` auf.
  - Ohne Karte bewirken sie nichts.
  - Das Feld `view` bleibt über `open` hinweg erhalten. Nur der Mittelpunkt wird neu
    gesetzt.
- [ ] `PlayGame` erweitern:
  - `onFingerMoved(int, TouchSample, ScreenSize)` leitet an `TouchSession` weiter.
  - `respondTo` reicht `Panned` und `Pinched` in `PAUSED` an `PauseScreen` weiter und
    ignoriert sie sonst.
- [ ] Tests in `PlayGameTest`. Der Test-Bildschirm hat dafür einen `mapFrame`:
  - [ ] Ziehen auf der Karte verschiebt die Ansicht (`redraw` mit neuem Mittelpunkt).
  - [ ] Ein schnelles Ziehen nach oben auf der Karte sagt keinen Status an.
  - [ ] Ein Wisch nach oben außerhalb der Karte sagt den Status an.
  - [ ] Spreizen mit zwei Fingern zoomt hinein und spielt `MAP_ZOOM_IN`.
  - [ ] Die Zoomstufe bleibt nach „Weiter“ und erneutem Pausieren erhalten, auch in
    einer neuen Runde. Der Mittelpunkt steht dann wieder auf dem Spieler.
  - [ ] Ein Tippen auf der Karte bestätigt „Weiter“.
  - [ ] In Arcade bewirkt Ziehen in der Pause nichts.
- [ ] `TouchInput`:
  - `touchmove` meldet je geändertem Finger `onFingerMoved`, mit weiterhin
    `preventDefault`.
  - `currentScreen()` ergänzt `mapFrame` aus dem übergebenen Supplier.
- [ ] `PageScreen.mapFrame()`: Ist `#map-frame` sichtbar, liefert sie
  `getBoundingClientRect()` des Canvas als `ScreenArea`, sonst `Optional.empty()`.
- [ ] `LurkingFear`: `failures.guarding(game::onFingerMoved)` und `screen::mapFrame`
  verdrahten. `PageScreen.current()` wird dafür einmal erzeugt und geteilt.
- [ ] `docs/notes.txt`: „Karte im Pausemenü.“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [ ] `ScreenAreaTest`, `ScreenSizeTest`, `MapViewTest` und `TouchSessionTest` grün
- [ ] neue Fälle in `PlayGameTest` grün
- [ ] `gradlew test` grün
- [ ] `gradlew check -x test` grün
- [ ] `gradlew build` grün

**Manuelle Verifikation**:
- [ ] Auf dem Handy zoomt die Karte mit zwei Fingern flüssig, und der Punkt zwischen
  den Fingern bleibt stehen.
- [ ] Bei jeder ganzen Kachelzahl klingt ein Zoom-Klang, am Anschlag nicht.
- [ ] Mit einem Finger lässt sich die Karte in alle Richtungen verschieben. Sie stoppt,
  wenn die Rahmenmitte den Rand des Aufgedeckten erreicht.
- [ ] Nach „Weiter“ und erneutem Pausieren ist der Zoom unverändert, und der Spieler
  steht in der Mitte.
- [ ] Nach oben wischen über der Überschrift oder dem Knopf sagt den Status an, auf der
  Karte nicht.
- [ ] Browser und Screen-Reader zoomen oder scrollen die Seite dabei nicht.

### Phase 4: Umgebungsansage

Abhängigkeiten: Phase 2 (`ExploredMap`, `PausedMap`, Blickrichtung beim Anhalten)

Ein Zwei-Finger-Tippen in der Pause beschreibt Blickrichtung, Wände, Raum oder Gang und
den Ausgang. Eine neue Option schaltet zwischen Himmelsrichtungen und relativen
Richtungen um.

**Aufgaben**:
- [ ] `CompassDirection` test-getrieben in `CompassDirectionTest`:
  - Die Werte sind `NORTH`, `NORTH_EAST`, `EAST`, `SOUTH_EAST`, `SOUTH`, `SOUTH_WEST`,
    `WEST` und `NORTH_WEST`.
  - `static CompassDirection of(Angle)` rundet in 45°-Fächern.
  - [ ] 0° und 22° ergeben `NORTH`, 23° ergibt `NORTH_EAST`, 180° und -180° ergeben
    `SOUTH`, -90° ergibt `WEST`.
  - `Angle center()` liefert die Mitte des Fächers.
  - `boolean isMain()` gilt für die vier Hauptrichtungen.
- [ ] `DirectionStyle` (`COMPASS` und `RELATIVE`) mit `toggled()` anlegen. Dazu ein
  Test in `DirectionStyleTest`.
- [ ] `GameSettings` erweitern:
  - Neue Komponente `DirectionStyle directions` und Methode `withDirections(...)`.
  - `defaults()` setzt `COMPASS`.
  - Alle bestehenden `with…`-Methoden geben das neue Feld weiter.
  - Dazu Tests in `GameSettingsTest`.
- [ ] `SettingsFormat` um den Schlüssel `directions=compass|relative` erweitern.
  - Fehlt er, gilt `COMPASS`.
  - Dazu Tests im bestehenden Test des Formats: Hin- und Rückweg sowie ein alter
    Text ohne Schlüssel.
- [ ] `OptionsItem.DIRECTIONS` direkt nach `AIM_ASSIST` einfügen, ohne Kanal. In
  `OptionsItemTest` die Reihenfolge anpassen.
- [ ] `SpokenOptions` erweitern:
  - Name „Richtungen“.
  - Zustände „Richtungen Himmelsrichtungen.“ und „Richtungen relativ.“
  - Ein Hinweis wie bei den Farben.
  - Eine Grenzansage `directionsLimit(...)`.
- [ ] `OptionsScreen` erweitern:
  - Tippen schaltet um.
  - Wischen nach rechts wählt „Himmelsrichtungen“, Wischen nach links wählt
    „relativ“.
  - Am Anschlag kommt die Grenzansage.
  - Bei einer Änderung spielt `MENU_SELECT` (siehe Phase 1).
  - Ein Getter `directions()` gibt den Wert heraus.
- [ ] `Arena` erweitern, test-getrieben in `ArenaTest`:
  - [ ] `roomTiles()` liefert die Menge aller Bodenkacheln, die zu einem 2×2-Bodenblock
    gehören. Ein 1 Kachel breiter Gang gehört nicht dazu, ein 3×3-Block gehört ganz
    dazu.
  - [ ] `roomAround(Tile)` liefert `Optional<Set<Tile>>` mit der zusammenhängenden
    Raumfläche (Nachbarn geradeaus) bzw. `Optional.empty()` im Gang.
  - [ ] `tilesCrossed(Position, Angle)` liefert die Kacheln, die ein Strahl bis zur Wand
    durchquert, mit demselben Verfahren wie `wallHitFrom`.
- [ ] `Surroundings` als Domänenbericht anlegen:
  ```java
  public record Surroundings(
      CompassDirection facing,
      List<WallReading> walls,
      Place place,
      Optional<ExitReading> exit) {}

  public record WallReading(Angle direction, Optional<Distance> distance) {}

  public sealed interface Place {
    record Room(Optional<RoomSize> size, List<Angle> passages) implements Place {}
    record Passage(List<Angle> continuations) implements Place {}
  }

  public record RoomSize(int widthMeters, int depthMeters) {}

  public record ExitReading(Angle bearing, Distance distance) {}
  ```
  - `WallReading.distance` fehlt, wenn die Wand unbekannt ist.
  - `RoomSize` bekommt die Breite (Ost–West) und die Tiefe (Nord–Süd).
  - Richtungen stehen als `Angle` im Bericht. Die Benennung übernimmt
    `SpokenSurroundings`.
- [ ] `ExploredMap.surroundingsOf(Position player, Angle facing, DirectionStyle style)`
  test-getrieben in `SurroundingsTest`. Für die Messrichtungen der Wände gilt:
  `COMPASS` misst 0°, 90°, 180° und -90°, `RELATIVE` misst `facing`, `facing + 90°`,
  `facing + 180°` und `facing - 90°`.
  - [ ] Die Blickrichtung 30° ergibt `NORTH_EAST`.
  - [ ] Eine Wand 1,3 m entfernt wird auf 1,5 m gerundet.
  - [ ] Eine Wand 0,1 m entfernt ergibt mindestens 0,5 m.
  - [ ] Eine Wand hinter einer unaufgedeckten Kachel ergibt eine leere `distance`.
  - [ ] Im relativen Modus wird entlang `facing` gemessen, also schräg, wenn der Blick
    schräg liegt.
  - [ ] Im ganz aufgedeckten 3×4-Raum ist `Room.size` gleich `RoomSize(3, 4)`.
  - [ ] Im teilweise aufgedeckten Raum ist `Room.size` leer.
  - [ ] `Room.passages` enthält die Hauptrichtungen der Raumseiten, an denen ein
    aufgedeckter Gang anschließt, und keine Gänge, die noch unbekannt sind.
  - [ ] Im Gang enthält `Passage.continuations` die Hauptrichtungen der aufgedeckten
    Bodennachbarn der eigenen Kachel.
  - [ ] Ein aufgedeckter Ausgang ergibt eine Peilung und eine Entfernung in ganzen
    Metern. Ein unaufgedeckter Ausgang ergibt nichts.
- [ ] `SpokenSurroundings` (application) test-getrieben in `SpokenSurroundingsTest`:
  - Die Methode ist `static Announcement of(Surroundings, Angle facing, DirectionStyle)`.
  - Richtungsnamen mit `COMPASS`: Norden, Nordosten, Osten, Südosten, Süden,
    Südwesten, Westen, Nordwesten.
  - Richtungsnamen mit `RELATIVE`: vorne, vorne rechts, rechts, hinten rechts,
    hinten, hinten links, links, vorne links.
  - Eine Peilung wird relativ zu `facing` in 45°-Fächer gerundet. Gänge werden auf
    Hauptrichtungen gerundet.
  - Die Zahlen werden deutsch geschrieben, also „1,5“ und „3“.
  - [ ] Mit Himmelsrichtungen im Raum lautet die Ansage: „Du schaust nach Nordosten.
    Wand Norden 1,5 Meter, Osten unbekannt, Süden 0,5, Westen 1. Raum 3 mal 4 Meter.
    Gänge nach Norden und Westen. Ausgang Nordosten, 4 Meter.“
  - [ ] Relativ im Gang lautet die Ansage: „Du schaust nach Osten. Wand vorne 0,5
    Meter, rechts unbekannt, hinten 0,5, links unbekannt. Gang nach rechts und links.“
  - [ ] Ist die erste Wand unbekannt, steht „Meter“ hinter der ersten genannten Zahl,
    zum Beispiel „Wand Norden unbekannt, Osten 3 Meter, …“.
  - [ ] Bei unbekannter Raumgröße heißt es „Raumgröße noch unbekannt.“
  - [ ] Ein einziger Gang lautet „Gang nach Norden.“ bzw. „Gänge nach …“ bei mehreren.
  - [ ] Im Raum ohne bekannte Gänge entfällt der Gangsatz.
- [ ] `PauseScreen` erweitern:
  - Neu ist `describeSurroundings(DirectionStyle)`. Ohne Karte bewirkt sie nichts.
  - Mit Karte sagt sie `SpokenSurroundings.of(map.map().surroundingsOf(...), ...)` an.
  - Die Hilfe beim Öffnen und bei `describe` bekommt mit Karte den Zusatz „mit zwei
    Fingern tippen beschreibt die Umgebung“. Der Text steht einmal in `SpokenPause`.
- [ ] `PlayGame.respondInPause`: `TWO_FINGER_TAP` ruft
  `pauseScreen.describeSurroundings(options.directions())` auf.
- [ ] Tests in `PlayGameTest`:
  - [ ] Ein Zwei-Finger-Tippen in der Pause im Tutorial sagt eine Ansage, die mit „Du
    schaust nach Norden.“ beginnt.
  - [ ] Nach dem Umschalten auf „relativ“ in den Optionen aus der Pause enthält die
    Ansage „Wand vorne“.
  - [ ] In Arcade bewirkt ein Zwei-Finger-Tippen in der Pause nichts. Der Test aus
    LF-034 „Zwei-Finger-Tippen in der Pause bewirkt nichts“ wird dafür auf Arcade
    umgestellt.
  - [ ] Die Pausenhilfe enthält mit Karte den Zusatz, in Arcade nicht.
  - [ ] Die Option „Richtungen“ wird gespeichert und nach einem Neustart
    wiederhergestellt (`InMemorySettingsStore`).

**Automatisierte Verifikation**:
- [ ] `CompassDirectionTest`, `DirectionStyleTest`, `GameSettingsTest`,
  `OptionsItemTest`, `ArenaTest`, `SurroundingsTest` und `SpokenSurroundingsTest` grün
- [ ] Test des Einstellungsformats grün
- [ ] neue Fälle in `PlayGameTest` grün
- [ ] `gradlew test` grün
- [ ] `gradlew check -x test` grün
- [ ] `gradlew build` grün

**Manuelle Verifikation**:
- [ ] Im Zufallsmodus beschreibt ein Zwei-Finger-Tippen in der Pause Blickrichtung,
  Wände, Raum bzw. Gang und, wenn aufgedeckt, den Ausgang, und zwar passend zur Karte.
- [ ] Nach dem Umschalten der Option auf „relativ“ nennt die Ansage vorne, rechts,
  hinten und links. Die Einleitung mit der Himmelsrichtung bleibt.
- [ ] Die Ansage ist kurz genug, um sie in der Pause bequem anzuhören.

## Notizen zur Umsetzung

## Verweise

- `docs/notes.txt`, Notiz „Karte im Pausemenü.“
- `docs/agents/plans/2026-12-28-rueckwaerts-laufen.md` (`TouchSession`,
  Zwei-Finger-Pause)
- `docs/agents/plans/2026-12-23-pause-menue.md` (heutige Pause)
- `docs/agents/plans/2026-12-24-farben-invertieren.md` (Farbschema und Komplemente)
- `docs/agents/plans/2026-12-28-zufallsmodus.md` (generierte Level, Ausgang)
