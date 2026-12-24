---
date: 2026-12-24T08:21:26+00:00
git_commit: 7a501f8641001b2e289f925e498cce45cf09e731
branch: main
story: LF-019
topic: "Optionen im Pausenmenü"
tags: [plan, pause, options, menu]
status: implemented
---

# PLAN: LF-019 — Optionen im Pausenmenü

Das Pausenmenü bekommt „Optionen“ als zweiten Punkt zwischen „Weiter“ und „Hauptmenü“.
Die Optionen öffnen dort wie aus dem Hauptmenü, „Zurück“ führt aber in die Pause zurück.

## Akzeptanzkriterien

- Das Pausenmenü bietet von links nach rechts „Weiter“ (−15° bis +15°), „Optionen“
  (+15° bis +45°) und „Hauptmenü“ (+45° bis +75°).
- Tippen auf „Optionen“ in der Pause spielt den Bestätigungsklang, legt ein neues „vorne“
  fest und öffnet die Optionen mit derselben Eingangsansage wie aus dem Hauptmenü
  („Optionen. Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen
  wiederholt. Zurück.“).
- In den Optionen aus der Pause lautet der Hinweis zu „Zurück“ „Tippe, um zur Pause
  zurückzukehren.“, bei der ersten Auswahl wie beim Wisch nach oben. Aus dem Hauptmenü
  bleibt er „Tippe, um zum Hauptmenü zurückzukehren.“
- Ein Wisch nach oben in den Optionen aus der Pause sagt dasselbe wie sonst in den
  Optionen, ohne Rundenstatus.
- „Zurück“ spielt den Bestätigungsklang, stellt das „vorne“ der Pause wieder her und wählt
  den Punkt in Blickrichtung. Angesagt wird nur „Pause.“ und der Punkt, etwa „Pause.
  Optionen“, ohne Auswahl „Pause. Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.“
- In den Optionen aus der Pause steht die Rundenzeit still. Die Level-Musik läuft
  gedämpft weiter, es gibt kein `unmuffle` und keinen Musikwechsel.
- Wird die Seite in den Optionen aus der Pause verborgen und wieder gezeigt, ändert sich
  nichts.
- Geänderte Einstellungen wirken nach „Weiter“ sofort in der Runde, etwa die Zielhilfe.
- „Weiter“ nach dem Besuch der Optionen setzt die Runde mit ihrem alten „vorne“ fort.
- „Hauptmenü“ in der Pause verhält sich wie bisher, nur eine Stelle weiter rechts.

## Wesentliche Entscheidungen und Abwägungen

1. **„Zurück“ kehrt dorthin zurück, woher man kam:** Die Optionen kennen ihre Herkunft.
   - Warum: Aus der Pause erwartet man, wieder in der Pause zu landen.
   - Auswirkung: neues Enum `OptionsOrigin { MAIN_MENU, PAUSE }` in `application`.
     `OptionsScreen.open(OptionsOrigin)` merkt es sich, `SpokenOptions.hintFor` nimmt es
     für `BACK` entgegen, `PlayGame.respondInOptions` verzweigt danach.
2. **Das „vorne“ der Pause wird gemerkt:** wie `mainMenuFront` beim Hauptmenü.
   - Warum: Nach „Zurück“ blickt man wieder auf „Optionen“.
   - Auswirkung: neues Feld `pauseFront` in `PlayGame` und `PauseScreen.resumeAt(Heading)`.
     `roundFront` bleibt unberührt, „Weiter“ nutzt ihn wie bisher.
3. **Level-Musik bleibt gedämpft:** Es gibt keine Menümusik und keine volle Lautstärke in
   den Optionen aus der Pause.
   - Warum: Man soll hören, dass die Runde nur pausiert. Das Verhältnis der Lautstärken
     bleibt hörbar.
   - Auswirkung: Musik und Rundenzeit brauchen keinen neuen Code.
4. **Fachlich ändert sich nur `PauseMenuItem`:** `OPTIONS` wird zweiter Eintrag.
   - Warum: Die Reihenfolge der Einträge bestimmt die Winkel in `DialMenu`.
   - Auswirkung: Tests, die in der Pause bei +30° „Hauptmenü“ erwarten, zielen künftig auf
     +60°.

## Ausgangslage

```
IN_MENU ──"Optionen"──► IN_OPTIONS ──"Zurück"──► IN_MENU   (mainMenuFront)
IN_ROUND ──Tippen unten──► SUSPENDED ──► PAUSED
                                          ├─ "Weiter"    ──► IN_ROUND (roundFront)
                                          └─ "Hauptmenü" ──► IN_MENU  (Runde verworfen)
```

- `PauseMenuItem` hat `CONTINUE` und `MAIN_MENU` (`PauseMenuItem.java:5`), je 30° breit
  (`DialMenu.java:8`).
- `PlayGame.respondInOptions` (`PlayGame.java:174`) ruft bei „Zurück“ immer
  `returnToMainMenu()`.
- `SpokenOptions.hintFor(BACK)` ist fest „Tippe, um zum Hauptmenü zurückzukehren.“
  (`SpokenOptions.java:49`).
- `PauseScreen` kann sich nicht an eine Blickrichtung zurücksetzen.
- `onHidden`/`onVisible` reagieren nur auf `IN_ROUND` und `SUSPENDED`
  (`PlayGame.java:134`).

## Zielbild

```
PAUSED
 ├─ "Weiter"    ──► IN_ROUND (roundFront)
 ├─ "Optionen"  ──► IN_OPTIONS (origin PAUSE, pauseFront gemerkt)
 │                    └─ "Zurück" ──► PAUSED (pauseFront, "Pause. Optionen")
 └─ "Hauptmenü" ──► IN_MENU (Runde verworfen)
```

Pausenmenü vorher:

```
Weiter      −15° bis +15°
Hauptmenü   +15° bis +45°
```

Pausenmenü nachher:

```
Weiter      −15° bis +15°
Optionen    +15° bis +45°
Hauptmenü   +45° bis +75°
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `PauseMenuItem.java` - `OPTIONS` zwischen `CONTINUE` und `MAIN_MENU`
- `src/main/java/lurkingfear/game/application`
  - `OptionsOrigin.java` - neu, `MAIN_MENU`, `PAUSE`
  - `OptionsScreen.java` - `open(OptionsOrigin)`, Feld `origin`, `origin()` oder
    `returnsToPause()` für `PlayGame`, Hinweis über `SpokenOptions.hintFor(item, origin)`
  - `SpokenOptions.java` - `hintFor(OptionsItem, OptionsOrigin)`, für `BACK` je Herkunft
    „Tippe, um zum Hauptmenü zurückzukehren.“ bzw. „Tippe, um zur Pause zurückzukehren.“
  - `SpokenPause.java` - `nameOf(OPTIONS)` = „Optionen“
  - `PauseScreen.java` - `resumeAt(Heading)` über `DialMenu.resumeAt`, sagt
    „Pause. “ und den Punkt oder `SpokenMenu.NOTHING_SELECTED`
  - `PlayGame.java`
    - `confirmInPause` - Fall `OPTIONS`: Bestätigungsklang, `pauseFront = front`,
      `fixFront()`, Phase `IN_OPTIONS`, `options.open(OptionsOrigin.PAUSE)`
    - `openOptions` - `options.open(OptionsOrigin.MAIN_MENU)`
    - `respondInOptions` - „Zurück“ je Herkunft zu `returnToMainMenu()` oder
      `returnToPause()`
    - `returnToPause` - neu: Bestätigungsklang, `front = pauseFront`, Phase `PAUSED`,
      `pauseScreen.resumeAt(currentHeading())`
- Vorhandenes wird genutzt: `DialMenu.resumeAt`, `fixFront`, `isWanted` (liest die
  Zielhilfe bei jedem Abspielen, wirkt also nach „Weiter“ sofort).

## Umsetzung

Test-getrieben in `PlayGameTest`: jeder Test zuerst rot, dann der Code.

**Aufgaben**:
- [x] Test: In der Pause wählt +30° „Optionen“ mit Auswahlklang, +60° „Hauptmenü“.
  `PauseMenuItem.OPTIONS` und `SpokenPause.nameOf(OPTIONS)` ergänzen.
- [x] Bestehende Pausentests anpassen, die bei +30° „Hauptmenü“ erwarten, vor allem
  `the_main_menu_from_the_pause_drops_the_round` → +60°.
- [x] Test: Tippen auf „Optionen“ in der Pause spielt `MENU_CONFIRM` und sagt die
  Eingangsansage der Optionen. `confirmInPause` um `OPTIONS` erweitern.
- [x] Test: Auswahl von „Zurück“ nach dem Wegdrehen sowie Wisch nach oben in den Optionen
  aus der Pause sagen „Zurück. Tippe, um zur Pause zurückzukehren.“, ohne Rundenstatus.
  Aus dem Hauptmenü bleibt der alte Hinweis (bestehender Test bei Zeile 928).
  `OptionsOrigin`, `OptionsScreen.open(OptionsOrigin)` und
  `SpokenOptions.hintFor(item, origin)` einführen.
- [x] Test: „Zurück“ aus den Optionen der Pause spielt `MENU_CONFIRM`, sagt „Pause.
  Optionen“ und nach Drehen auf +0° „Weiter“ relativ zum alten „vorne“ der Pause, obwohl
  die Optionen mit anderer Blickrichtung geöffnet wurden. `pauseFront`,
  `returnToPause()` und `PauseScreen.resumeAt` umsetzen.
- [x] Test: „Zurück“ aus den Optionen der Pause in einer Blickrichtung ohne Punkt sagt
  „Pause. Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.“
- [x] Test: In den Optionen aus der Pause stehen Rundenzeit und Zombie still (Uhr weit
  vorstellen, nach „Zurück“ und „Weiter“ kein Biss, Statistik ohne die Zeit). Die
  Musikaufrufe enthalten nach `muffle` weder `unmuffle` noch `play MENU`, bis „Weiter“
  kommt.
- [x] Test: Seite in den Optionen aus der Pause verbergen und wieder zeigen ändert weder
  Ansage noch Phase. Danach führt „Zurück“ weiterhin in die Pause.
- [x] Test: Zielhilfe in den Optionen der Pause einschalten, „Zurück“, „Weiter“, danach
  ertönt der Zielhilfe-Ton in der Runde. Gegenprobe zu
  `continuing_from_the_pause_sounds_no_aim_assist`.
- [x] Test: „Weiter“ nach dem Besuch der Optionen setzt die Runde mit `roundFront` fort,
  der Zombie kommt aus derselben Richtung.
- [x] `docs/design.md`, Abschnitt „Pause“: Bereiche um „Optionen“ ergänzen, „Hauptmenü“
  auf +45° bis +75°, Bedienung von „Optionen“ und Rückkehr beschreiben, mit Verweis auf
  LF-019.
- [x] `docs/design.md`, Abschnitt „Optionen“: Herkunft aus der Pause, abweichender Hinweis
  zu „Zurück“, gedämpfte Level-Musik, Rückkehr in die Pause.
- [x] `docs/design.md`, Abschnitt „Musik“: die Dämpfung der Pause gilt auch in den
  Optionen aus der Pause.

**Automatisierte Verifikation**:
- [x] Die neuen und angepassten Tests in `PlayGameTest` laufen grün: `gradlew test`
- [x] Lint und Architekturtest laufen durch: `gradlew check -x test`
- [x] Build läuft durch: `gradlew build`

**Manuelle Verifikation**:
- [ ] Am Handy eine Runde starten, unten tippen, nach rechts auf „Optionen“ drehen und
  tippen: Die Optionen öffnen, die Level-Musik bleibt leise.
- [ ] Musiklautstärke ändern, „Zurück“: „Pause. Optionen“ ist zu hören, „Weiter“ setzt die
  Runde fort, und die Musik spielt mit der neuen Lautstärke.

## Notizen zur Umsetzung

## Verweise

- `docs/agents/plans/2026-12-23-pause-menue.md` (LF-009)
- `docs/agents/plans/2026-12-23-musik-und-optionen.md` (LF-008)
- `docs/design.md`, Abschnitte „Pause“, „Optionen“, „Musik“
