---
date: 2027-01-01T23:29:50+00:00
git_commit: e21d3aba983e66d126e2cf4b31b86341677558d5
branch: main
story: LF-053
topic: "Medikit benutzen, Heilanzeige, leerer Vorrat rot und Fundbereiche in der Umgebungsansage"
tags: [plan, story, health, medikit, hud, touch, keyboard, map, surroundings, docs]
status: done
---

# PLAN: LF-053 — Medikit, Heilanzeige und Fundbereiche

Im Storymodus kann ich ein Medikit per Wisch mit zwei Fingern nach oben (PC: `M`)
benutzen. Es stellt sofort die volle Gesundheit her, eine grüne Vignette leuchtet auf.
Das HUD zeigt die Medikits neben den Leben und färbt einen leeren Vorrat rot. Die
Umgebungsansage in der Pause nennt, wo noch etwas liegt.

## Akzeptanzkriterien

- Steht der Vorrat der gezogenen Waffe auf 0, wird im HUD „/ 0“ rot. Das unbegrenzte
  „/ ∞“ der anderen Modi bleibt unverändert.
- Im Storymodus steht unten rechts neben den Leben ein Verbandskasten-Symbol mit der Zahl
  der Medikits, bei 0 rot. In Tutorial, Arcade und Zufallsmodus ist es verborgen.
- Im Spiel benutzt ein Wisch mit zwei Fingern nach oben (PC: Taste `M`) ein Medikit:
  - Bei weniger als 3 Leben: volle Gesundheit, ein Medikit weniger. Es erklingt
    `items/medikit.wav`, die grüne Vignette leuchtet auf, der Herzschlag endet.
  - Bei voller Gesundheit wird nichts verbraucht: „Ich bin unverletzt.“ (niedlich:
    „Mir geht es prima.“).
  - Ohne Medikit: „Ich habe kein Medikit.“ (auch niedlich, denn der Rundenstatus sagt in
    beiden Stimmungen „Medikit“).
- Die grüne Vignette verhält sich wie die rote bei einem Biss. Farbe `--heal` ist
  `#10a02a`, invertiert das exakte RGB-Komplement `#ef5fd5`.
- Der Küchenschrank `e` in Level 1 erklärt beim Fund: „Mit einem Wisch mit zwei Fingern
  nach oben benutze ich es.“ (PC: „Mit der Taste M benutze ich es.“).
- Die Umgebungsansage in der Pause (Zwei-Finger-Tipp, PC: `U`) ergänzt am Ende:
  - „Hier liegt noch etwas.“, wenn ich in einem roten Bereich stehe
  - die übrigen roten Bereiche nach Entfernung sortiert, gemessen bis zur nächsten
    Kachel des Bereichs: „Fundbereich hinten rechts, 12 Meter.“ oder „Fundbereiche
    hinten rechts 12 Meter, links 20 Meter.“ Richtungen nach der Einstellung Kompass oder
    relativ, wie beim Ziel.
  - Es zählen nur erkundete Bereiche mit noch nicht aufgesammeltem Fundstück, also
    genau das, was die Karte rot zeichnet. Ohne rote Bereiche bleibt die Ansage wie heute.
- Der Wisch nach oben in der Pause („In 2 Bereichen liegt noch etwas.“) bleibt unverändert.

## Wesentliche Entscheidungen und Abwägungen

1. **Heilen per eigener Geste, ohne Pause:** Wisch mit zwei Fingern nach oben, PC `M`.
   - Warum: Heilen mitten im Spiel ist spannender als ein Punkt im Pausemenü. Der Wisch
     liegt nahe am Wisch nach oben und kollidiert nicht mit dem Schuss (nach unten).
   - Auswirkung: Neue Geste `Gesture.TWO_FINGER_SWIPE_UP` in `TouchSession`, neue Taste
     `Key.M`, neuer `KeyCommand.USE_MEDIKIT`.
2. **Ein Medikit heilt sofort voll:** 3 von 3 Leben, keine Heilzeit.
   - Warum: Bei nur 3 Leben einfach und gut hörbar.
   - Auswirkung: `PlayerHealth.healed()`, `Round.useMedikit` mit drei Ergebnissen.
3. **Grüne Vignette über einen eigenen Klang:** `Sound.PLAYER_HEALED` → `Flash.HEAL`.
   - Warum: Die rote Vignette hängt schon so am Klang `PLAYER_HURT`
     (`SeenSoundStage.flashOf`).
   - Auswirkung: `SoundFiles` zeigt `PLAYER_HEALED` auf `items/medikit.wav`, `Mood`
     bildet ihn niedlich wie die Aufsammelklänge ab.
4. **Medikits im HUD immer sichtbar im Storymodus:** bei 0 rot, passend zu „leer ist rot“.
   - Auswirkung: `PlayerStatus` bekommt `Optional<Integer> medikits` (leer in den Modi
     ohne Medikits), abgeleitet aus dem begrenzten Vorrat des `Loadout`.
5. **Die Geste steht nicht in `SpokenControls`:** Tutorial und Arcade haben keine
   Medikits. Man lernt sie beim Fund. Die Startbildschirme von Level 2 und 3 bleiben
   unverändert, auch wenn man dort per Passwort mit einem Medikit startet.
6. **Nur rote Bereiche werden angesagt, alle mit Richtung und Entfernung:**
   - Warum: Hören und Sehen stimmen überein, nichts Unerkundetes wird verraten.
   - Auswirkung: `Surroundings` bekommt `standingInFindArea` und `findAreas` als Liste
     von `TargetReading`. `ExploredMap.surroundingsOf` nimmt die Bereiche entgegen,
     `PausedMap` reicht sie durch.

## Ausgangslage

- `PlayerHealth` (`domain/PlayerHealth.java`) zählt verbleibende Bisse, höchstens 3, und
  kennt nur `afterBite()`.
- `Round` zählt Medikits (`domain/Round.java:39`, Fund in `Round.java:201`). Beim letzten
  Leben startet der Herzschlag (`Round.suffer`, `Round.java:556`), er endet nie.
- `TouchSession` (`domain/TouchSession.java`) erkennt mit zwei Fingern nur den Tipp
  (`TouchSession.java:70`). Bewegen sich zwei Finger, entstehen `Pinched`/`Rotated`, die
  nur die Kartenansicht in der Pause nutzt (`PlayGame.java:591`).
- `PlayGame.respondInRound` (`application/PlayGame.java:855`) belegt alle Gesten.
  `KeyboardControls.inRound` kennt Leertaste, R, C, I und Escape.
- `PageScreen.showRound` (`infrastructure/page/PageScreen.java:188`) zeigt Waffe, Magazin,
  Vorrat („/ 23“) und Leben. Der Vorrat wird nie rot.
- `PageEffects.flash` blendet die rote `#vignette` bei `Flash.HIT` aus.
- `ExploredMap.surroundingsOf` (`domain/ExploredMap.java:125`) nennt das nächste
  erkundete Ziel, `SpokenSurroundings.targetOf` spricht „Ziel vorne links, 8 Meter.“
- `PausedMap.revealedFindAreas` zählt die roten Bereiche für den Wisch nach oben.
- `SpokenInspection.levelOneSpot` spricht den Küchenschrank `e`, die Schrotflinte erklärt
  ihren Wechsel per `ControlScheme` (`e21d3ab`).

## Zielbild

```
Wisch mit zwei Fingern nach oben / Taste M im Spiel:
  respondInRound(TWO_FINGER_SWIPE_UP) -> useMedikit()
      -> round.useMedikit(now)
           | HEALED        -> PLAYER_HEALED (Klang + grüne Vignette), Herzschlag aus
           | UNHURT        -> "Ich bin unverletzt."
           | NONE_CARRIED  -> "Ich habe kein Medikit."
```

HUD im Storymodus, vorher:

```
  oben rechts:   [Pistole]  0 / 0
  unten rechts:  + 1
```

nachher (leerer Vorrat, keine Medikits):

```
  oben rechts:   [Pistole]  0 / 0        "0", "/ 0" und Symbol rot
  unten rechts:  + 1   [Koffer] 0        "0" rot
```

nachher (Vorrat und Medikit vorhanden):

```
  oben rechts:   [Pistole]  7 / 23
  unten rechts:  + 1   [Koffer] 1
```

Umgebungsansage in der Pause, vorher:

```
Du schaust nach Norden. Wand vorne 2 Meter, ... Ziel vorne links, 8 Meter.
```

nachher:

```
Du schaust nach Norden. Wand vorne 2 Meter, ... Ziel vorne links, 8 Meter.
Hier liegt noch etwas. Fundbereich hinten rechts, 12 Meter.
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `PlayerHealth.java` – `healed()`, `isFull()`
  - `MedikitUse.java` – neu: Enum `HEALED`, `UNHURT`, `NONE_CARRIED`
  - `Round.java` – `useMedikit(Moment)` liefert `MedikitUse` und die Klänge, setzt
    `nextHeartbeat` zurück
  - `PlayerStatus.java` – `medikits` als `Optional<Integer>`
  - `Sound.java`, `Mood.java` – `PLAYER_HEALED`
  - `Flash.java` – `HEAL`
  - `Gesture.java` – `TWO_FINGER_SWIPE_UP`
  - `TouchSession.java` – merkt sich beide Spuren, erkennt den Zwei-Finger-Wisch, wenn der
    letzte Finger abhebt
  - `GestureRecognizer.java` – Wischrichtung einer einzelnen Spur wiederverwenden
  - `Key.java` – `M`
  - `Surroundings.java` – `standingInFindArea`, `findAreas`
  - `ExploredMap.java` – `surroundingsOf` mit roten Bereichen
- `src/main/java/lurkingfear/game/application`
  - `KeyCommand.java`, `KeyboardControls.java` – `USE_MEDIKIT` auf `M`
  - `PlayGame.java` – `useMedikit()` für Geste und Taste, nur `IN_ROUND`
  - `SpokenMedikit.java` – neu: „Ich bin unverletzt.“, „Ich habe kein Medikit.“, Hinweis
    zur Geste
  - `SpokenInspection.java` – Hinweis am Küchenschrank `e`
  - `SeenSoundStage.java` – `PLAYER_HEALED` → `Flash.HEAL`
  - `SpokenStatus.java` – an `Optional<Integer> medikits` anpassen
  - `PausedMap.java` – rote Bereiche an `surroundingsOf` weiterreichen
  - `SpokenSurroundings.java` – Sätze zu den Fundbereichen
- `src/main/java/lurkingfear/game/infrastructure`
  - `page/PageScreen.java` – Vorrat rot, Medikit-Anzeige
  - `page/PageEffects.java` – `#heal-vignette`
  - `audio/SoundFiles.java` – `PLAYER_HEALED` → `items/medikit.wav`
  - `keyboard/KeyCodes.java` – `M`
- `src/main/webapp/index.html` – `--heal` (normal und invertiert), `#heal-vignette`,
  `#medikits` mit `.medikit`-Symbol per CSS

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: HUD — leerer Vorrat rot und Medikit-Anzeige

Abhängigkeiten: keine

**Aufgaben**:
- [x] `PlayerStatus`: `medikits` wird `Optional<Integer>`. `Round.status` liefert es nur
  bei begrenztem Vorrat. Tests (`RoundScreenTest`, `SpokenStatusTest`) anpassen,
  `SpokenStatus` nennt Medikits weiter nur bei mehr als 0.
- [x] `PageScreen.showRound`: `#reserve` bekommt `EMPTY_CLASS`, wenn der Vorrat 0 ist.
- [x] `index.html`: `#medikits` im Block `#lives` mit `.medikit`-Symbol (Kasten mit Kreuz
  per CSS, Farbe `--ink`) und `#medikits-left`. `.hud-separator.empty` darf rot werden.
- [x] `PageScreen.showRound`: `#medikits` nur bei vorhandener Zahl zeigen, die Zahl bei 0
  mit `EMPTY_CLASS`.
- [x] `docs/design.md`: HUD-Abschnitt um Medikits und roten Vorrat ergänzen.
- [x] `notes.txt`: „Vorrat im HUD rot zeichnen, wenn er leer ist.“ auf `x` setzen und nach
  DONE verschieben.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin `SpokenStatusTest` und `RoundScreenTest`.
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Neues Spiel: HUD zeigt „[Koffer] 0“ rot. Alle Schuss abgeben und nachladen: „0 / 0“
  komplett rot. Küchenschrank leeren: „[Koffer] 1“ weiß.
- [ ] Arcade: kein Medikit-Symbol, „/ ∞“ wie bisher.

### Phase 2: Medikit benutzen

Abhängigkeiten: Phase 1

**Aufgaben**:
- [x] `PlayerHealthTest`: `healed()` ergibt 3 von 3, `isFull()`.
- [x] `PlayerHealth.healed()` und `isFull()` anlegen.
- [x] `RoundTest` (oder neuer `MedikitRoundTest`): Bei 1 Leben und 1 Medikit ergibt
  `useMedikit` `HEALED`, 3 Leben, 0 Medikits, Klang `PLAYER_HEALED` am Hörer, danach kein
  Herzschlag mehr. Bei voller Gesundheit `UNHURT` ohne Verbrauch, ohne Medikit
  `NONE_CARRIED`. Nach dem Ende der Runde passiert nichts.
- [x] `MedikitUse` und `Round.useMedikit(Moment)` anlegen.
- [x] `Sound.PLAYER_HEALED`, `Mood` (niedlich wie die Aufsammelklänge), `SoundFiles` auf
  `items/medikit.wav`, `Flash.HEAL`, `SeenSoundStage.flashOf`.
- [x] `index.html`: `--heal: #10a02a`, invertiert `#ef5fd5`, `#heal-vignette` als
  `.effect` mit Verlauf wie `#vignette`. `PageEffects.flash`: `HEAL` → `fadeOut`.
- [x] `TouchSessionTest`: Zwei Finger wischen nach oben → `TWO_FINGER_SWIPE_UP`, egal
  welcher zuerst abhebt. Nur einer wischt, oder einer nach unten → nichts. Zwei-Finger-Tipp
  bleibt unverändert.
- [x] `Gesture.TWO_FINGER_SWIPE_UP`, `TouchSession` merkt sich die Spur des zuerst
  abgehobenen Fingers und erkennt beim letzten die Geste. `PasswordStroke` und alle
  übrigen `switch` über `Gesture` ergänzen (außerhalb des Spiels ohne Wirkung).
- [x] `KeyboardControlsTest`: `M` im Spiel ergibt `USE_MEDIKIT`, sonst nichts.
- [x] `Key.M`, `KeyCodes`, `KeyCommand.USE_MEDIKIT`, `KeyboardControls.inRound`.
- [x] `SpokenMedikit`: Sätze für `UNHURT` (gruselig/niedlich) und `NONE_CARRIED`,
  Hinweis zur Geste in Ich-Form für den Fund je `ControlScheme`.
- [x] `PlayGame`: `respondInRound(TWO_FINGER_SWIPE_UP)` und `USE_MEDIKIT` über
  `whileRoundRuns` rufen `useMedikit()`: Klänge spielen, Sätze sprechen, HUD neu zeigen.
- [x] `PlayGameTest`: Level 1 nach einem Biss, Küchenschrank geleert, Geste heilt und HUD
  meldet 0 Medikits. Ohne Medikit kommt die Ansage.
- [x] `SpokenInspection`: Küchenschrank `e` hängt beim Fund den Hinweis an (gruselig und
  niedlich). `SpokenInspectionTest` erweitern.
- [x] `docs/design.md`: Gesten, Tastenbelegung, Abschnitt Medikit. `docs/levels/level-1.md`:
  Text am Küchenschrank.
- [x] `notes.txt`: „Klären, wie Health benutzt und angezeigt wird.“ und „Klären, wie man
  ein Medikit benutzt und wie man den Vorrat an Heilung sieht und hört (HUD).“ auf `x`
  setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin `PlayerHealthTest`, `TouchSessionTest`,
  `KeyboardControlsTest`, `SpokenInspectionTest` und `PlayGameTest`.
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Neues Spiel auf dem Handy: Küchenschrank untersuchen, der Hinweis zur Geste kommt.
  Zwei-Finger-Wisch bei voller Gesundheit: „Ich bin unverletzt.“
- [ ] Sich beißen lassen bis zum Herzschlag, Zwei-Finger-Wisch: Medikit-Klang, grüne
  Vignette, Herzschlag verstummt, HUD „+ 3 [Koffer] 0“.
- [ ] Noch einmal wischen nach einem Biss: „Ich habe kein Medikit.“
- [ ] Am PC dasselbe mit `M`, in invertierten Farben ist die Vignette magenta.

### Phase 3: Fundbereiche in der Umgebungsansage

Abhängigkeiten: keine

**Aufgaben**:
- [x] `ExploredMapTest`: `surroundingsOf` mit roten Bereichen meldet „hier“, wenn der
  Spieler auf einer Kachel eines Bereichs steht, und die übrigen erkundeten Bereiche mit
  Richtung und Entfernung zur nächsten Kachel, nach Entfernung sortiert. Unerkundete
  Bereiche fehlen.
- [x] `Surroundings` um `standingInFindArea` und `List<TargetReading> findAreas`
  erweitern, `ExploredMap.surroundingsOf` mit `List<Set<Tile>> findAreas`.
- [x] `PausedMap.surroundingsFor` reicht die roten Bereiche durch.
- [x] `SpokenSurroundingsTest`: „Hier liegt noch etwas.“, ein Bereich „Fundbereich hinten
  rechts, 12 Meter.“, mehrere „Fundbereiche hinten rechts 12 Meter, links 20 Meter.“,
  keiner ändert nichts.
- [x] `SpokenSurroundings.of`: Sätze nach Ausgang anhängen, Einheit wie bei
  `readingsOf` nur einmal.
- [x] `PlayGameTest`: Level 1, Pause vor dem Leeren des Küchenschranks, Zwei-Finger-Tipp
  nennt „Hier liegt noch etwas.“
- [x] `docs/levels/legende.md` und `docs/design.md`: Ansage der roten Bereiche in der
  Umgebung.
- [x] `notes.txt`: „Die Karte sagt noch nicht, dass im Raum noch etwas liegt.“ und „Die
  Karte soll irgendwie sagen, dass es generell noch rote Areale gibt, und am besten auch
  irgendwie, wo.“ auf `x` setzen und nach DONE verschieben.
- [x] Plan auf `status: done` setzen, erledigte Notizen prüfen.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin `ExploredMapTest`, `SpokenSurroundingsTest` und
  `PlayGameTest`.
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Neues Spiel: Im Apartment pausieren, Zwei-Finger-Tipp sagt „Hier liegt noch etwas.“
  Nach dem Leeren von Schrank und Küchenschrank fehlt der Satz.

## Notizen zur Umsetzung

- `Round.useMedikit()` braucht keinen Zeitpunkt und wirft wie `shoot` und `reload` nach
  dem Ende der Runde. `PlayGame` ruft es nur über `whileRoundRuns` bzw. bei laufender
  Runde.
- Ein Zwei-Finger-Tipp hat Vorrang: Hebt der zweite Finger als Tipp ab, bleibt es beim
  Tipp, auch wenn der erste nach oben gewischt hat.
- Mehrere Fundbereiche nennen „Meter“ hinter jeder Entfernung, wie in den
  Akzeptanzkriterien („hinten rechts 12 Meter, links 20 Meter“), nicht nur einmal wie
  bei den Wänden.

## Verweise

- `docs/agents/plans/2027-01-01-fundstuecke-und-untersuchen.md` – LF-052, Fundstücke,
  Vorrat, rote Bereiche
- `docs/agents/plans/2026-12-27-hud.md` – HUD
- `docs/agents/plans/2026-12-28-karte-im-pausemenue.md` – Karte und Umgebungsansage
- `docs/design.md`, `docs/levels/legende.md`
