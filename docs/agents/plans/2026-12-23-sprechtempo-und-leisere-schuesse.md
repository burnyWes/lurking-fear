---
date: 2026-12-23T21:01:45+00:00
git_commit: 7abc133e312f395512759259a7c2366e00396eff
branch: main
story: LF-015
topic: "Leisere Schüsse und einstellbares Sprechtempo"
tags: [plan, options, audio-settings, speech, sound]
status: ready
---

# PLAN: LF-015 — Leisere Schüsse und einstellbares Sprechtempo

Die Schüsse werden etwas leiser. Das Sprechtempo lässt sich in den Optionen einstellen und wird wie die Lautstärken gespeichert. Die Optionen bekommen eine neue Reihenfolge und eindeutigere Namen.

## Akzeptanzkriterien

- Pistolen- und Schrotschuss spielen in `SoundMix` mit 0,3 statt 0,4, die Effektprobe in den Optionen damit ebenfalls.
- Optionen von links nach rechts: Zurück (−15° bis +15°), Sprechtempo (+15° bis +45°), Sprachlautstärke (+45° bis +75°), Effektlautstärke (+75° bis +105°), Musiklautstärke (+105° bis +135°).
- Ansagen: „Sprechtempo 100 Prozent.“, „Sprachlautstärke 100 Prozent.“, „Effektlautstärke an, 100 Prozent.“, „Musiklautstärke an, 50 Prozent.“
- Sprechtempo: nach rechts wischen 10 Prozent schneller, nach links 10 Prozent langsamer, von 50 bis 200 Prozent. Am Rand „200 Prozent, schneller geht nicht.“ bzw. „50 Prozent, langsamer geht nicht.“ Tippen setzt auf 100 Prozent zurück und sagt „Sprechtempo 100 Prozent.“
- Hinweis Sprechtempo: „Tippe, um auf 100 Prozent zurückzusetzen. Wische nach rechts für schneller, nach links für langsamer.“
- Das neue Tempo gilt sofort, schon für die Ansage des neuen Werts. 100 Prozent entspricht dem Browser-Tempo 1,0.
- Startwert 100 Prozent (bisher fest 1,5).
- Gespeichert wird mit den anderen Werten: `music=on:50;speech=100;effects=on:100;rate=100`. Fehlt `rate`, gilt 100 Prozent und der Rest bleibt. Ein ungültiger `rate`-Wert verwirft alles.
- Beim Start wird das gespeicherte Tempo angewendet.
- „Die Sprache lässt sich nicht ausschalten.“ bleibt beim Tippen auf „Sprachlautstärke“.

## Wesentliche Entscheidungen und Abwägungen

1. **Schusslautstärke:** beide Waffen 0,3.
   - Warum: etwa 2,5 dB leiser, passt zu „ein wenig“.
   - Auswirkung: nur `SoundMix` und `docs/design.md`.
2. **Tempo-Modell:** Value Object `SpeechRate` als viertes Feld von `AudioSettings`, Port `Speaker` bekommt `pace(SpeechRate)`.
   - Warum: ein Speicherort, ein Lade- und Speicherweg; `AudioSettings` bleibt „Klangeinstellungen“.
   - Auswirkung: alle Konstruktor-Aufrufe von `AudioSettings` und alle `Speaker` (auch `RecordingSpeaker`) werden angepasst.
3. **Tippen auf Sprechtempo:** zurück auf 100 Prozent.
   - Warum: schneller Ausweg bei unverständlichem Tempo.
   - Auswirkung: eigener Fall in `OptionsScreen` neben den Kanälen.
4. **Migration:** fehlendes `rate` → 100 Prozent, der Rest bleibt.
   - Warum: Niemand verliert durch das Update seine Lautstärken.
   - Auswirkung: `AudioSettingsFormat.read` liest `rate` optional.
5. **Startwert 100 statt 1,5.**
   - Warum: Wunsch des Nutzers.
   - Auswirkung: Das Spiel spricht nach dem Update für alle langsamer, bis man umstellt.
6. **Namen:** „Sprechtempo“, „Sprachlautstärke“, „Effektlautstärke“, „Musiklautstärke“.
   - Warum: neben dem Tempo wäre „Sprache“ mehrdeutig; einheitlich mit „…lautstärke“.

## Ausgangslage

```
OptionsItem (Enum-Reihenfolge = Drehmenü, je 30°)
  BACK 0°  |  MUSIC 30°  |  SPEECH 60°  |  EFFECTS 90°

AudioSettings(music, speech, effects)          domain
  │ OptionsScreen.change → store.save
  ▼
LocalStorageSettingsStore  "lurking-fear.audio-settings"
AudioSettingsFormat        "music=on:50;speech=100;effects=on:100"

SpeechSynthesisSpeaker     FAST_RATE = 1.5 fest
SoundMix                   PISTOL_SHOT 0.4, SHOTGUN_SHOT 0.4
```

- `OptionsItem.channel()` ordnet jeden Punkt einem `AudioChannel` zu; `OptionsScreen.respondTo` arbeitet nur über Kanäle.
- `AudioSettingsFormat.fieldOf` wirft bei fehlendem Feld, dann gilt alles als ungültig.

## Zielbild

```
domain
  SpeechRate(percent)           50..200, Schritte 10, NORMAL = 100
    faster() / slower()         am Rand unverändert
    factor()                    percent / 100.0
  AudioSettings(music, speech, effects, speechRate)
    faster() / slower() / withNormalSpeechRate()
  Speaker                       say, adjust(Volume), pace(SpeechRate)
  OptionsItem                   BACK, SPEECH_RATE, SPEECH, EFFECTS, MUSIC
application
  OptionsScreen                 Tempo-Fall: Tippen, Wischen, applySettings → pace
  SpokenOptions                 neue Namen, Tempo-Zustand, Hinweise, Randansagen
infrastructure
  SpeechSynthesisSpeaker        rate = speechRate.factor()
  ShownAndSpokenSpeaker         reicht pace durch
  AudioSettingsFormat           "…;rate=100", fehlt → NORMAL
  SoundMix                      Schüsse 0.3
```

Optionen vorher:

```
  Zurück | Musik | Sprache | Effekte
```

Optionen nachher:

```
  Zurück | Sprechtempo | Sprachlautstärke | Effektlautstärke | Musiklautstärke
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `SpeechRate.java` - neu, nach dem Muster von `Volume`
  - `AudioSettings.java` - Komponente `speechRate`, `defaults()` mit `SpeechRate.NORMAL`, `faster`, `slower`, `withNormalSpeechRate`; `with(...)` reicht `speechRate` durch
  - `Speaker.java` - `pace(SpeechRate)`
  - `OptionsItem.java` - neue Reihenfolge, `SPEECH_RATE` mit `channel()` leer
- `src/main/java/lurkingfear/game/application`
  - `OptionsScreen.java` - `respondTo`/`switchSelected` unterscheiden `SPEECH_RATE`; `applySettings` ruft `speaker.pace`
  - `SpokenOptions.java` - Namen, `stateOf` für `SPEECH_RATE`, `hintFor`, `fasterLimit`/`slowerLimit`
- `src/main/java/lurkingfear/game/infrastructure`
  - `speech/SpeechSynthesisSpeaker.java` - `FAST_RATE` entfällt, Feld `rate`
  - `page/ShownAndSpokenSpeaker.java` - `pace` delegieren
  - `settings/AudioSettingsFormat.java` - `rate` schreiben und optional lesen
  - `audio/SoundMix.java` - `SHOT`, `SHOTGUN_SHOT` = 0.3
- `src/test/java/lurkingfear/game`
  - `application/RecordingSpeaker.java` - Tempo aufzeichnen, `speechRate()`, `speechRateOfLastSpoken()`
  - `domain/SpeechRateTest.java` - neu
  - `domain/AudioSettingsTest.java`, `application/PlayGameTest.java`, `infrastructure/settings/AudioSettingsFormatTest.java` - anpassen und ergänzen

## Umsetzung

### Phase 1: Leisere Schüsse

Abhängigkeiten: keine

**Aufgaben**:
- [x] `SoundMix`: `SHOT` und `SHOTGUN_SHOT` auf `0.3f`.
- [x] `docs/design.md`, „Sounds und Lautstärke“: Schüsse spielen seit LF-015 mit 0,3 (vorher 0,4), etwa 2,5 dB leiser.

**Automatisierte Verifikation**:
- [x] `gradlew test` und `gradlew check -x test` grün.

**Manuelle Verifikation**:
- [ ] Am iPhone klingen Pistolen- und Schrotschuss im Spiel etwas leiser, aber noch kräftig.

### Phase 2: Optionen neu ordnen und benennen

Abhängigkeiten: keine

Reihenfolge Zurück, Sprachlautstärke, Effektlautstärke, Musiklautstärke; das Tempo folgt in Phase 3 an zweiter Stelle.

**Aufgaben**:
- [x] Tests in `PlayGameTest` zuerst umstellen: Winkel (`turnToOption`) und Ansagen („Musiklautstärke an, 50 Prozent.“, „Sprachlautstärke 20 Prozent.“, „Effektlautstärke aus, 100 Prozent.“ …).
- [x] `OptionsItem`: Reihenfolge `BACK, SPEECH, EFFECTS, MUSIC`.
- [x] `SpokenOptions.nameOf`: „Sprachlautstärke“, „Effektlautstärke“, „Musiklautstärke“.
- [x] `docs/design.md`, „Optionen“: Bereiche und Namen.

**Automatisierte Verifikation**:
- [x] Angepasste Optionstests in `PlayGameTest` grün.
- [x] `gradlew test` und `gradlew check -x test` grün.

### Phase 3: Einstellbares Sprechtempo

Abhängigkeiten: Phase 2

**Aufgaben**:
- [x] `SpeechRateTest` zuerst: Grenzen 50 und 200, nur 10er-Schritte, `faster`/`slower` mit Halt am Rand, `factor()` 1.0 bei 100, `NORMAL` = 100.
- [x] `SpeechRate` als Record nach dem Muster von `Volume`.
- [x] `AudioSettingsTest` zuerst, dann `AudioSettings`: Komponente `speechRate`, Startwert `NORMAL`, `faster`, `slower`, `withNormalSpeechRate`.
- [x] `Speaker.pace(SpeechRate)`; `RecordingSpeaker` zeichnet Tempo und Tempo der letzten Ansage auf; `ShownAndSpokenSpeaker` delegiert.
- [x] `PlayGameTest` zuerst, dann `OptionsItem` (`BACK, SPEECH_RATE, SPEECH, EFFECTS, MUSIC`), `SpokenOptions` und `OptionsScreen`:
  - Auswahl bei +30°: „Sprechtempo 100 Prozent.“ mit Hinweis beim ersten Mal
  - Wisch rechts: „Sprechtempo 110 Prozent.“, gesprochen schon mit 110
  - Wisch links am Rand: „50 Prozent, langsamer geht nicht.“; rechts am Rand: „200 Prozent, schneller geht nicht.“
  - Tippen: zurück auf 100, „Sprechtempo 100 Prozent.“
  - Änderung wird gespeichert; `begin` wendet Start- bzw. gespeichertes Tempo an
  - übrige Optionstests auf die neuen Winkel (+60°, +90°, +120°) umstellen
- [x] `SpeechSynthesisSpeaker`: `FAST_RATE` entfernen, Feld `rate` mit `SpeechRate.NORMAL`, `pace` setzt es, `say` übergibt `rate.factor()`.
- [x] `AudioSettingsFormatTest` zuerst, dann `AudioSettingsFormat`: schreibt `;rate=<percent>`; fehlt `rate` → `NORMAL`; ungültiges `rate` (z. B. `999`, `abc`, `15`) → `Optional.empty()`.
- [x] `docs/design.md`: Abschnitt „Optionen“ (Bereich Sprechtempo, Bedienung, Startwert, Speicherformat mit `rate`, Migration) und „Umsetzung der Lautstärken“ um `SpeechSynthesisUtterance.rate` (https://developer.mozilla.org/en-US/docs/Web/API/SpeechSynthesisUtterance/rate) ergänzen; M3-Hinweis auf festes Tempo, falls vorhanden, nachziehen.

**Automatisierte Verifikation**:
- [x] `SpeechRateTest`, `AudioSettingsTest`, `AudioSettingsFormatTest` und Optionstests in `PlayGameTest` grün.
- [x] `gradlew test`, `gradlew check -x test` (inkl. Architekturtest) und `gradlew build` grün.

**Manuelle Verifikation**:
- [ ] Am iPhone: Wischen beim Sprechtempo verändert hörbar das Tempo, 50 und 200 Prozent sind deutlich unterschiedlich, Tippen setzt zurück.
- [ ] Nach Neuladen der Seite sind Tempo und Lautstärken erhalten; ein vorher gespeicherter Stand ohne Tempo behält seine Lautstärken.

## Notizen zur Umsetzung

- Phase 2 und 3: Die Optionswinkel der Tests wurden zweimal verschoben (Phase 2 auf +30°/+60°/+90°, Phase 3 auf +60°/+90°/+120°).
- In `docs/design.md` gab es keinen M3-Hinweis auf das feste Tempo; der frühere Wert 1,5 steht jetzt unter „Startwerte und Speicherung“.

## Verweise

- `docs/agents/plans/2026-12-23-musik-und-optionen.md` (LF-008)
- `docs/design.md`, Abschnitte „Sounds und Lautstärke“ und „Optionen“
- https://developer.mozilla.org/en-US/docs/Web/API/SpeechSynthesisUtterance/rate
