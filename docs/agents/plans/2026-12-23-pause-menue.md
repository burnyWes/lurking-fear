---
date: 2026-12-23T13:28:13.674833+00:00
git_commit: f35d6b6fe1013bd4838d491eacfea2484f935ec7
branch: main
story: LF-009
topic: "Pause-Menü mit Weiter und Hauptmenü"
tags: [plan, pause, menu, round-time, music, play-game, visibility]
status: ready
---

# PLAN: LF-009 — Pause-Menü

Tippen unten in einer laufenden Runde öffnet ein Pause-Menü als Drehmenü: vorne „Weiter“,
rechts „Hauptmenü“. In der Pause steht die Rundenzeit still, die Level-Musik läuft halb
so laut weiter. Geht die Seite in den Hintergrund, pausiert das Spiel automatisch.
Ziel: zielgenaues Fortsetzen ohne Orientierungsverlust und kein Sofort-Biss nach App-Wechsel.

## Akzeptanzkriterien

- Tippen unten in einer laufenden Runde (Tutorial oder Arcade) öffnet das Pause-Menü.
  Tippen oben bleibt in der Runde ohne Wirkung.
- Zwischen Tod und Statistik und nach Rundenende öffnet Tippen unten keine Pause.
- Die Pause legt „vorne“ in der aktuellen Blickrichtung fest: Weiter −15° bis +15°,
  Hauptmenü +15° bis +45°. Beim Öffnen ist Weiter ausgewählt.
- Pausieren: Bestätigungsklang mittig, Ansage „Pause. Dreh dich, um zu wählen, tippe zum
  Bestätigen, nach oben wischen wiederholt. Weiter.“
- Drehen: Auswahlklang und Name („Weiter“, „Hauptmenü“). Verlassen: Abwahlklang ohne Ansage.
- Wisch nach oben: „Pause. <Punkt>. Dreh dich, um zu wählen, tippe zum Bestätigen.
  <Status der Runde>“. Ohne Auswahl: „Pause. Kein Menüpunkt ausgewählt. Dreh dich zurück
  nach vorne. <Status>“. Im Tutorial ohne Gestenerklärung.
- Tippen oben und unten bestätigen in der Pause. Ohne Auswahl: Hinweis zum Zurückdrehen.
  Wischen nach unten, links und rechts bewirkt nichts.
- In der Pause stehen Zombie, Kugeln, Nachladen, Feuerpause, Wiedererscheinen und die
  Rundendauer der Statistik still. Laufende Geräusche klingen aus, neue entstehen nicht.
- Weiter: Bestätigungsklang, Ansage „Weiter.“, die Runde läuft genau dort weiter, mit dem
  unveränderten „vorne“ der Runde.
- Hauptmenü: Die Runde wird ohne Statistik verworfen. Das Hauptmenü öffnet wie nach dem
  Start: neues „vorne“, Tutorial ausgewählt, Menümusik in voller eingestellter Lautstärke.
- Die Level-Musik läuft in der Pause mit der Hälfte der eingestellten Lautstärke, nach
  Weiter wieder voll. Ist die Musik aus, bleibt sie aus.
- Geht die Seite während einer laufenden Runde in den Hintergrund, steht die Rundenzeit
  sofort still. Bei der Rückkehr öffnet sich das Pause-Menü mit neuem „vorne“ und Ansage.
  In Menüs, in der Pause und nach Rundenende bewirkt das nichts.
- `docs/design.md` hat einen Abschnitt „Pause“.

## Wesentliche Entscheidungen und Abwägungen

1. **Pause nur per Tippen unten.**
   - Warum: alte Steuerungsnotiz „Press Bottom: Menu“. Tippen oben bleibt frei für „Gehen“.
   - Auswirkung: `respondInRound` unterscheidet `TAP_BOTTOM` von `TAP_TOP`.
2. **Eigenes „vorne“ der Pause, die Runde behält ihr „vorne“.**
   - Warum: Weiter ist sofort ausgewählt, die Zielrichtung bleibt nach Weiter erhalten.
   - Auswirkung: `PlayGame` merkt sich `roundFront`, analog zu `mainMenuFront`.
3. **Domänenbaustein `RoundTime` rechnet Pausen aus der Uhrzeit heraus.**
   - Warum: Stillstand in der Pause ist eine fachliche Regel. `Round`, `Zombie`,
     `Firearm` und `Bullet` bekommen schon heute jeden Zeitpunkt von außen und bleiben
     unverändert.
   - Auswirkung: `PlayGame` reicht `roundTime.at(clock.now())` statt `clock.now()` an die Runde.
4. **`PauseScreen` in `application` nach dem Vorbild von `OptionsScreen`.**
   - Warum: Die Bedienung eines Drehmenüs ist dort schon gekapselt.
   - Auswirkung: neues Enum `PauseMenuItem` (`CONTINUE`, `MAIN_MENU`) im `DialMenu`.
5. **Leisere Musik über `MusicPlayer.muffle()` und `unmuffle()`, Faktor 0,5.**
   - Warum: `Volume` kennt nur 10-Prozent-Schritte, 50 % von 50 % wären nicht darstellbar.
   - Auswirkung: `WebAudioMusicPlayer` setzt den Gain auf `volume.fraction() * Faktor`.
6. **„Hauptmenü“ in der Pause verwirft die Runde ohne Statistik.**
   - Warum: kein Zwischenschritt gewünscht.
   - Auswirkung: kein neuer `RoundEnding`. Der Wechsel geht über das bestehende `openMainMenu()`.
7. **Laufende Effekte klingen aus.**
   - Warum: kurze Klänge, kein Umbau von `SoundStage` nötig.
   - Auswirkung: Das Nachladegeräusch kann in der Pause zu Ende klingen, während das
     Nachladen selbst stillsteht.
8. **Automatische Pause über `visibilitychange`.**
   - Warum: Heute springt der Zombie nach einem App-Wechsel um die verpasste Zeit vor.
   - Auswirkung: `PlayGame.onHidden()` hält sofort an, `PlayGame.onVisible()` öffnet das
     Pause-Menü erst bei der Rückkehr, mit „vorne“ und Ansage.

## Ausgangslage

```
AWAITING_MENU ──Tippen──▶ IN_MENU ──Optionen──▶ IN_OPTIONS
     ▲                      │  ▲                     │
     │                      │  └──────Zurück─────────┘
     │               Tutorial/Arcade
     │                      ▼
     └──Statistik fällig── IN_ROUND   (Tippen: ohne Wirkung, PlayGame.java:139)
```

- `PlayGame` übergibt `clock.now()` direkt an `Round.advance/shoot/reload/switchWeapon/status`.
- `OptionsScreen` kapselt ein `DialMenu<OptionsItem>` mit Ansagen und Klängen.
- `MusicPlayer` kennt `play`, `stop` und `adjust(Volume)`.
- `UpdateNotice` hört schon auf `visibilitychange` (`UpdateNotice.java:34`).

## Zielbild

```
IN_ROUND ──Tippen unten / onHidden→onVisible──▶ PAUSED
   ▲                                              │
   └──────────────Weiter──────────────────────────┤
                                                  └──Hauptmenü──▶ IN_MENU
```

Pause-Menü, von oben gesehen, „vorne“ = Blickrichtung beim Pausieren:

```
            Weiter (0°)
               │   Hauptmenü (+30°)
               │  /
               │ /
             Spieler
```

Zeitachse der Runde:

```
Uhr:        0 ──── 10s ──[Pause 30s]── 40s ──── 45s
Rundenzeit: 0 ──── 10s ─────────────── 10s ──── 15s
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `RoundTime.java` (neu): Wanduhr → Rundenzeit
    - `RoundTime.startingAt(Moment)`, `at(Moment)`, `pause(Moment)`, `resume(Moment)`, `isPaused()`
  - `PauseMenuItem.java` (neu): `CONTINUE`, `MAIN_MENU`, `fromLeftToRight()`
  - `MusicPlayer.java`: neue Methoden `muffle()` und `unmuffle()`
  - `DialMenu`: unverändert wiederverwendet
- `src/main/java/lurkingfear/game/application`
  - `PauseScreen.java` (neu): Drehmenü, Ansagen, `open()`, `turnTo`, `describe(status)`,
    `selected()`
  - `SpokenPause.java` (neu): Texte „Pause.“, „Weiter“, „Hauptmenü“
  - `PlayGame.java`: Phase `PAUSED`, `roundTime`, `roundFront`, `pauseFront`,
    `respondInPause`, `pause()`, `resumeRound()`, `onHidden()`, `onVisible()`
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/WebAudioMusicPlayer.java`: Faktor für die Absenkung im Gain
  - `page/PageVisibility.java` (neu): `visibilitychange` → `onHidden` und `onVisible`
  - `LurkingFear.java`: `PageVisibility` an `game::onHidden` und `game::onVisible` anbinden
- `src/test/java/lurkingfear/game`
  - `domain/RoundTimeTest.java` (neu)
  - `application/PlayGameTest.java`: Pause-Tests
  - `application/RecordingMusicPlayer.java`: `muffle` und `unmuffle` aufzeichnen

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Pause-Menü per Tippen unten

Abhängigkeiten: keine

Tippen unten pausiert die Runde. Das Pause-Menü mit Weiter und Hauptmenü ist vollständig
bedienbar, die Rundenzeit steht still.

**Aufgaben**:
- [x] `RoundTimeTest` zuerst: läuft mit der Uhr; steht in der Pause still; zählt mehrere
      Pausen zusammen; doppeltes `pause`/`resume` ist wirkungslos
- [x] `RoundTime` in `domain` umsetzen
- [x] `PauseMenuItem` in `domain` anlegen
- [x] `SpokenPause` und `PauseScreen` in `application` anlegen (Ansage beim Öffnen,
      Auswahl- und Abwahlklang, `describe` mit Status)
- [x] `PlayGameTest` zuerst um die Pause-Fälle erweitern:
  - Tippen unten öffnet die Pause mit Bestätigungsklang und Ansage
  - Tippen oben in der Runde bleibt stumm
  - nach dem Tod und nach Rundenende kein Pausieren
  - Zombie rückt in der Pause nicht vor (Arcade: Biss kommt erst nach Pause + Restweg)
  - Kugel landet erst nach Weiter, Rundendauer der Statistik ohne Pausenzeit
  - Drehen nach +30° wählt „Hauptmenü“, Drehen nach außerhalb spielt den Abwahlklang
  - Wisch nach oben nennt Punkt, Bedienung und Status
  - Wischen nach unten, links und rechts in der Pause bleibt stumm
  - Weiter: Bestätigungsklang, „Weiter.“, Zielrichtung relativ zum alten „vorne“ der Runde
  - Hauptmenü: neues „vorne“, Tutorial ausgewählt, Menümusik, keine Statistik
- [x] `PlayGame`: Phase `PAUSED`, `RoundTime` je Runde, alle Rundenaufrufe über
      `roundTime.at(clock.now())`, `roundFront` und `pauseFront`, `respondInPause`
- [x] `docs/design.md`: Abschnitt „Pause“ (Bereiche, Ansagen, Stillstand, Hauptmenü,
      ausklingende Geräusche)

**Automatisierte Verifikation**:
- [x] `RoundTimeTest` und die neuen Fälle in `PlayGameTest` laufen grün
- [x] `gradlew test` läuft durch
- [x] `gradlew check -x test` läuft durch, einschließlich `ArchitectureTest`

**Manuelle Verifikation**:
- [x] Arcade am iPhone: Tippen unten pausiert, der Zombie bleibt hörbar stehen
- [x] Weiter: Die Runde läuft weiter, der Zombie kommt aus derselben Richtung wie vorher
- [x] Hauptmenü: Das Menü öffnet mit Tutorial und Menümusik

### Phase 2: Leisere Musik in der Pause

Abhängigkeiten: Phase 1

Die Level-Musik läuft in der Pause mit halber eingestellter Lautstärke.

**Aufgaben**:
- [x] `RecordingMusicPlayer` zeichnet `muffle` und `unmuffle` auf
- [x] `PlayGameTest` zuerst: Pausieren ruft `muffle`, Weiter ruft `unmuffle`; Hauptmenü
      ruft `unmuffle` vor `play MENU`; die Level-Musik wird dabei nicht neu gestartet
- [x] `MusicPlayer` um `muffle()` und `unmuffle()` erweitern, `PlayGame`/`PauseScreen` rufen sie
- [x] `WebAudioMusicPlayer`: Feld `muffled`, Gain = `volume.fraction() * MUFFLED_FACTOR`
      (0,5) bzw. `* 1`, auch in `adjust` und beim Anlegen des Gains
- [x] `docs/design.md`: Abschnitt „Musik“ um die Absenkung in der Pause ergänzen

**Automatisierte Verifikation**:
- [x] Neue Fälle in `PlayGameTest` laufen grün
- [x] `gradlew build` läuft durch

**Manuelle Verifikation**:
- [x] Am iPhone ist die Level-Musik in der Pause hörbar leiser und nach Weiter wieder normal laut

### Phase 3: Automatische Pause im Hintergrund

Abhängigkeiten: Phase 1 und 2

Beim Verlassen der Seite steht die Runde sofort still, bei der Rückkehr meldet sich das
Pause-Menü.

**Aufgaben**:
- [x] `PlayGameTest` zuerst:
  - `onHidden` in der Runde hält die Rundenzeit an und senkt die Musik ab, noch ohne Ansage
  - `onVisible` danach öffnet das Pause-Menü mit „vorne“ in der aktuellen Blickrichtung
    und Ansage
  - `onHidden`/`onVisible` in Menüs, in der Pause und nach Rundenende bewirken nichts
- [x] `PlayGame.onHidden()` und `onVisible()` umsetzen, mit Merker für die ausstehende
      Pause-Eröffnung
- [x] `PageVisibility` in `infrastructure/page`: Listener auf `visibilitychange`, liest
      `document.visibilityState`
- [x] `LurkingFear`: `PageVisibility` nach dem Start anbinden, geschützt über `failures.guarding`
- [x] `docs/design.md`: Abschnitt „Pause“ um die automatische Pause ergänzen

**Automatisierte Verifikation**:
- [x] Neue Fälle in `PlayGameTest` laufen grün
- [x] `gradlew build` läuft durch

**Manuelle Verifikation**:
- [x] Arcade am iPhone: iPhone sperren, nach 20 s entsperren. Das Pause-Menü meldet sich,
      und nach Weiter beißt der Zombie nicht sofort

## Notizen zur Umsetzung

- Test am iPhone (2026-12-23): Die halbe Lautstärke war in der Pause noch zu laut. Der
  Faktor sinkt von 0,5 auf 0,25.

## Verweise

- `docs/design.md`, Abschnitte „Hauptmenü“, „Musik“, „Optionen“
- `docs/agents/plans/2026-12-23-musik-und-optionen.md` (LF-008, Muster von `OptionsScreen`)
- https://developer.mozilla.org/en-US/docs/Web/API/Document/visibilitychange_event
