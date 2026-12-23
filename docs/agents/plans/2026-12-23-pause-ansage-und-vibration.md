---
date: 2026-12-23T21:24:44+00:00
git_commit: 4894d968e73fadfe74e90a697ee09e27ddbf3ab9
branch: main
story: LF-016
topic: "Pausen-Ansage im Tutorial und Vibration auf Android"
tags: [plan, tutorial, haptics, options, android]
status: ready
---

# PLAN: LF-016 — Pause im Tutorial ansagen und Vibration auf Android

## Phase 1: Pausen-Ansage im Tutorial
- `GESTURES` in `PlayGame` wird um den Satz „Unten tippen pausiert.“ ergänzt.
- Der Satz kommt so in die Tutorial-Einführung (`ROUND_STARTED`) und in die Ansage beim Wischen nach oben (`describeRound`).
- TDD: Ein Test in `PlayGameTest` prüft, dass die Einführung ins Tutorial den Pausenhinweis enthält.

## Phase 2: Vibration in der Domäne (TDD)
- Neuer Port `Haptics` mit `vibrate(Vibration)` und ein neues Enum `Vibration` mit diesen Mustern:
  - `HIT`: einmal kurz, 40 ms.
  - `HEADSHOT`: zweimal kurz, 40-60-40 ms.
  - `BITE`: lang, 200 ms.
  - `DEATH`: 300-100-300 ms.
  - `MENU_SELECT`: Tick, 15 ms.
  - `MENU_UNSELECT`: ganz leichter Tick, 8 ms.
  - `MENU_CONFIRM`: 30 ms.
- Die Vibration wird aus den Sound-Cues abgeleitet. Jeder Klang mit Vibration hat genau eine zugeordnet:
  - `BODY_IMPACT` → `HIT`, `HEADSHOT` → `HEADSHOT`, `PLAYER_HURT` → `BITE`, `PLAYER_DEATH` → `DEATH`.
  - `MENU_SELECT`, `MENU_UNSELECT` und `MENU_CONFIRM` bekommen jeweils das gleichnamige Muster.
  - Die Vibration kommt also zeitgleich mit dem Klang, auch beim Einschlag nach der Flugzeit der Kugel, und `Round` bleibt unverändert.
- Mehrere Treffer im selben Moment, z. B. eine Schrotflinte auf mehrere Zombies, sollen nur einmal vibrieren. Dafür gilt: Eine Vibration entfällt, solange eine gleich starke oder stärkere noch läuft. Die Reihenfolge von stark nach schwach ist DEATH, BITE, HEADSHOT, HIT, MENU_CONFIRM, MENU_SELECT, MENU_UNSELECT.

## Phase 3: Einstellung „Vibration an/aus“ (TDD)
- Ein neuer Datensatz `GameSettings(AudioSettings audio, boolean vibration)` speichert die Einstellung. `SettingsStore` lädt und speichert künftig `GameSettings`.
- Standardwert ist an. Gespeicherte Einstellungen ohne das neue Feld werden mit „an“ gelesen, so wie heute schon `rate`.
- Neuer Optionspunkt `OptionsItem.VIBRATION`: Tippen schaltet um, die Ansage lautet „Vibration an/aus“, Wischen nach links oder rechts bewirkt nichts.
- Der Punkt erscheint **nur auf Android**. `OptionsScreen` erhält dafür `DevicePlatform`, und auf dem iPhone bleibt das Menü wie bisher.
- Beim Einschalten vibriert das Handy einmal kurz zur Probe, ähnlich wie die Effekt-Vorschau.

## Phase 4: Anbindung in `application`
- Menüklänge spielen außer `PlayGame` auch `OptionsScreen` und `PauseScreen` ab. Deshalb kommt ein Dekorator `FeltSoundStage implements SoundStage` dazu, damit wirklich jeder Klang erfasst wird.
- Er gibt jeden Cue an die echte Bühne weiter und löst die zugehörige Vibration aus, sofern sie eingeschaltet ist.
- `PlayGame` baut ihn aus `SoundStage`, `Haptics` und `Clock`. Der `Clock` wird für die Regel „nur einmal vibrieren“ gebraucht.
- Test-Fake ist `RecordingHaptics`. Diese Tests sind vorgesehen:
  - Treffer, Kopfschuss, Biss und Tod vibrieren.
  - Menü-Auswahl, Abwahl und Bestätigung vibrieren, im Hauptmenü, in den Optionen und im Pausemenü.
  - Ein Fehlschuss vibriert nicht, ebenso wenig bei ausgeschalteter Vibration.
  - Ein Schrotflintentreffer auf mehrere Zombies vibriert nur einmal.

## Phase 5: Infrastruktur
- `NavigatorVibration` in `infrastructure/browser` ruft `navigator.vibrate(...)` per `@JSBody` auf. Fehlt die Funktion, wie in iOS Safari, passiert nichts.
- `AudioSettingsFormat` wird zu `SettingsFormat` und bekommt das Feld `vibration=on|off`. Der vorhandene Integrationstest wird dafür erweitert.
- Verdrahtung in `LurkingFear`.

## Manuelle Prüfung
- iPhone: Das Tutorial sagt die Pause an, die Optionen enthalten keinen Punkt „Vibration“ und es treten keine Fehler auf.
- Android: Treffer, Kopfschuss, Biss und Tod sind spürbar unterscheidbar, und das Abschalten wirkt auch nach einem Neuladen. Dabei gleich LF-011 (Richtungshören, Zielgenauigkeit) mitprüfen.
