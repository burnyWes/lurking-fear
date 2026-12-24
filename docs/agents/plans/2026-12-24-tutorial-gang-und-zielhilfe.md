---
date: 2026-12-24T07:34:00+00:00
git_commit: eec7073f7e50bd235a53c44c816106a1738adef6
branch: main
story: LF-018
topic: "Tutorial-Gang 3 × 20 und Zielhilfe-Töne"
tags: [plan, tutorial, arena, spawn, shotgun, aim-assist, options, settings, sound]
status: ready
---

# PLAN: LF-018 — Tutorial-Gang und Zielhilfe

Das Tutorial wird zu einem langen Gang, in dem die Zombies nacheinander immer weiter hinten
erscheinen und von der Schrotflinte nicht mehr verschoben werden. Dazu kommt die abschaltbare
„Zielhilfe“: Ein Ton zeigt an, dass der nächste Schuss kritisch treffen würde, ein zweiter,
dass dieses Fenster wieder verlassen wurde.

## Akzeptanzkriterien

- Das Tutorial ist ein Gang, 3 Kacheln breit und 20 Kacheln tief. Der Spieler steht vorne in
  der Mitte der ersten Reihe.
- Die fünf Tutorial-Zombies erscheinen nacheinander, jeweils weiter hinten: 2 m, 5 m, 10 m,
  15 m und 19 m vor dem Spieler. Gemessen wird von Kachelmitte zu Kachelmitte.
- Tutorial-Zombies bleiben stehen, auch nach einem Treffer mit der Schrotflinte. In Arcade
  schubst die Schrotflinte unverändert.
- Im Optionsmenü steht rechts von „Musiklautstärke“ der Eintrag „Zielhilfe“. Er ist
  standardmäßig aus, Tippen schaltet um, und die Einstellung bleibt nach dem Neuladen erhalten.
- Ist die Zielhilfe an, kommt der Ton `aim-assist-on`, sobald der nächste Schuss der gezogenen
  Waffe einen Zombie kritisch treffen würde. Das gilt mit Pistole und Schrotflinte, im
  Tutorial und in Arcade.
- Dreht sich der Spieler aus dem Fenster heraus, kommt der Ton `aim-assist-off`. Der Austritt
  liegt 0,3 Grad außerhalb der Eintrittsgrenze.
- Stirbt der anvisierte Zombie, kommt kein Austrittston. Bei Rundenstart und nach dem
  Fortsetzen aus der Pause kommt auch kein Ton.
- Ist die Zielhilfe aus, kommen beide Töne nie.

## Wesentliche Entscheidungen und Abwägungen

1. **Name „Zielhilfe“:** Im Code heißt sie `AIM_ASSIST`. Die Töne sind `Sound.AIM_ASSIST_ON`
   und `Sound.AIM_ASSIST_OFF` mit den Dateien `sounds/player/aim-assist-on.wav` und
   `sounds/player/aim-assist-off.wav`.
   - Warum: Der Name ist verständlich und passt zur Notiz „Aim Assist einbauen“. Die Töne hört
     nur der Spieler, sie gehören deshalb zu `player/`.
   - Auswirkung: Die neuen, noch nicht eingecheckten Dateien `sounds/focus.wav` und
     `sounds/unfocus.wav` werden verschoben und umbenannt.
2. **Das Fenster ist das kritische Fenster:** Ob das Fenster offen ist, entscheidet
   `WeaponKind.judge` gegen jeden lebenden Zombie, also dieselbe Regel wie bei der
   Schussbewertung.
   - Warum: Der Ton bedeutet immer, dass jetzt ein kritischer Treffer möglich ist.
   - Auswirkung: Mit der Schrotflinte gibt es den Ton nur unter 1 m Abstand, im stehenden
     Tutorial also nie.
3. **Hysterese mit festem Puffer von 0,3 Grad:** Eintritt beim kritischen Fenster, Austritt
   erst, wenn der Zielfehler auch nach Abzug von 0,3 Grad außerhalb liegt. Der Puffer steht als
   Konstante im Code.
   - Warum: Das Kompasszittern wird in Grad gemessen. Bei 19 m ist der Kopf nur ±0,21 Grad
     breit, ohne Puffer würde der Ton flattern.
   - Auswirkung: Bei weiten Zielen hält der Ton etwas länger an, als ein kritischer Treffer
     möglich ist. Nach dem Gerätetest lässt sich der Wert leicht anpassen.
4. **Muster aus Straight-Line-Navigation übernommen, kein Code:** Dort gibt es `OnTargetState`
   mit Hysterese (`src/domain/guidance.ts:179-211`) und `ViewCone`
   (`src/domain/viewCone.ts:141-184`). Der Zustand wird dort immer fortgeschrieben, nur die
   Flanken erzeugen Töne, und abgeschaltet werden die Töne erst beim Abspielen
   (`src/main.ts:76-86`).
   - Warum: Das Projekt ist TypeScript, nur das Muster ist übertragbar.
   - Auswirkung: `Round` liefert die Töne immer. `PlayGame` lässt sie weg, wenn die Option aus
     ist. Beim Einschalten mitten in der Runde ist der Zustand deshalb sofort richtig.
5. **Stehende Zombies lassen sich nicht verschieben:** Ein Zombie mit Tempo 0 ignoriert
   Rückstoß und Zurückweichen nach einem Biss. Er macht nur die Ruhepause.
   - Warum: Das ist einfacher und allgemeiner als eine Sonderregel nur fürs Tutorial.
   - Auswirkung: Die Änderung liegt in `Zombie`, `Round` bleibt dafür unverändert.
6. **Stilles Neubestimmen:** Bei Rundenstart, nach dem Tod eines Zombies und nach dem
   Fortsetzen aus der Pause wird der Zustand im nächsten Frame ohne Ton neu bestimmt.
   - Warum: Ein Ton soll nur kommen, wenn der Spieler sich bewegt oder ein Zombie neu erscheint.
   - Auswirkung: `Round` bekommt einen Merker `aimNeedsSettling`.

## Ausgangslage

- `Arena.tutorial()` ist 3 × 3 (`domain/Arena.java:15`). `RoundRules.tutorial()` stellt den
  Spieler auf die Mitte von `bottomMiddle()` (1,5 | 0,5) und den Zombie fest auf die Mitte von
  `topMiddle()` (1,5 | 2,5) (`domain/RoundRules.java:34-45`). Es gibt fünf Kills bis zum Ende
  und höchstens einen Zombie zur Zeit.
- `SpawnPoint.spotFor(Randomness)` kennt nur `FixedSpot` und `RandomEdge`
  (`domain/SpawnPoint.java`).
- `ZombieKind.tutorial()` hat das Tempo 0 (`domain/ZombieKind.java:14`). Die Schrotflinte
  verschiebt trotzdem um bis zu 1,5 m: `Round.strike` ruft `zombie.stagger(...)`
  (`domain/Round.java:259`), und `Zombie.stagger` setzt die Position ungeprüft
  (`domain/Zombie.java:77`).
- Ein kritischer Treffer mit der Pistole liegt innerhalb des halben Kopfwinkels von 0,14 m, mit
  der Schrotflinte nur unter 1 m Abstand (`domain/WeaponKind.java:121-148`).
- `PlayGame.advanceRound` ruft `round.advance(now)` ohne Blickrichtung auf
  (`application/PlayGame.java:365`). Die Blickrichtung gibt es nur beim Schuss.
- Die Optionen sind `BACK, SPEECH_RATE, SPEECH, EFFECTS, MUSIC, VIBRATION`
  (`domain/OptionsItem.java`). `GameSettings(audio, vibration)` wird per `SettingsFormat`
  gespeichert, ein fehlendes Feld wird mit einem Standardwert gelesen.
- Der Precache des Service Workers wird aus dem Dateibaum erzeugt (`build.gradle.kts:59ff`),
  neue Sounddateien kommen also von selbst hinein.

Tutorial vorher, von oben, Spieler unten:

```
+---+---+---+
|   | Z |   |   Reihe 2  (2 m)
+---+---+---+
|   |   |   |
+---+---+---+
|   | S |   |   Reihe 0
+---+---+---+
```

## Zielbild

Tutorial nachher, gekürzt, Zahl = Reihenfolge des Erscheinens:

```
+---+---+---+
|   | 5 |   |   Reihe 19 (19 m), Rückwand
+---+---+---+
      ...
|   | 4 |   |   Reihe 15 (15 m)
      ...
|   | 3 |   |   Reihe 10 (10 m)
      ...
|   | 2 |   |   Reihe 5  (5 m)
      ...
|   | 1 |   |   Reihe 2  (2 m)
+---+---+---+
|   |   |   |
+---+---+---+
|   | S |   |   Reihe 0
+---+---+---+
```

Ablauf der Zielhilfe pro Frame:

```
PlayGame.advanceRound
  └─ round.advance(now, aim)
       ├─ … Kugeln, Spawn, Zombies wie bisher …
       └─ AimAssist.follow(aim, player, drawnWeapon, liveZombies)
            ├─ Neubestimmen fällig → Zustand still setzen, kein Ton
            ├─ aus → an  → SoundCue.atListener(AIM_ASSIST_ON)
            └─ an  → aus → SoundCue.atListener(AIM_ASSIST_OFF)
  └─ play(cues ohne AIM_ASSIST_*, wenn Option aus)
```

Optionsmenü, von links nach rechts:

```
vorher:  Zurück · Sprechtempo · Sprachlautstärke · Effektlautstärke · Musiklautstärke · Vibration
nachher: Zurück · Sprechtempo · Sprachlautstärke · Effektlautstärke · Musiklautstärke · Zielhilfe · Vibration
```

„Vibration“ gibt es nur auf Android.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Arena.java` - `tutorial()` wird 3 × 20.
  - `SpawnPoint.java` - Die Signatur wird `spotFor(int spawnedSoFar, Randomness)`. Neue
    Variante `InSequence(List<Position> spots)`, die die Stelle zur Spawnnummer nimmt. Ab dem
    Ende der Liste bleibt sie bei der letzten Stelle.
  - `RoundRules.java` - `tutorial()` nutzt `InSequence` mit den Reihen 2, 5, 10, 15, 19 in der
    mittleren Spalte.
  - `Round.java` - Neuer Zähler `zombiesSpawned`. `advance(Moment, Angle aim)` ersetzt
    `advance(Moment)`. Neues Feld `AimAssist`, Merker `aimNeedsSettling` mit
    `settleAim()` für die Pause.
  - `Zombie.java` - `stagger` und `recoilFrom` verschieben einen stehenden Zombie nicht.
  - `ZombieKind.java` / `Speed` - `isStationary()`, falls das Tempo 0 sonst nicht
    sprechend abfragbar ist.
  - `AimAssist.java` (neu) - Zustand `onTarget` mit Hysterese, `follow(...)` gibt
    `Optional<Sound>` zurück, `settle(...)` setzt den Zustand ohne Ton.
  - `Angle.java` - `reducedBy(double degrees)` für den Puffer, der Betrag fällt nicht unter 0.
  - `Sound.java` - `AIM_ASSIST_ON`, `AIM_ASSIST_OFF`.
  - `OptionsItem.java` - `AIM_ASSIST` zwischen `MUSIC` und `VIBRATION`.
  - `GameSettings.java` - Drittes Feld `aimAssist`, Standard `false`,
    `withAimAssistToggled()`.
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java` - Übergibt die Blickrichtung an `advance`, filtert die Zielhilfe-Töne nach
    der Einstellung und ruft `round.settleAim()` beim Fortsetzen.
  - `OptionsScreen.java` - Schaltet `AIM_ASSIST` um, spielt beim Einschalten eine Hörprobe und
    stellt die Einstellung für `PlayGame` bereit.
  - `SpokenOptions.java` - Name, Zustand und Hinweis für „Zielhilfe“.
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/SoundFiles.java` - Die zwei neuen Dateipfade.
  - `settings/SettingsFormat.java` - Feld `aimassist=on|off`, fehlt es, gilt aus.
- `src/main/webapp/sounds/player/aim-assist-on.wav`, `aim-assist-off.wav` - die verschobenen
  Dateien.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Tutorial-Gang

Abhängigkeiten: keine

Das Tutorial wird zum 3 × 20-Gang mit fünf Zombies in steigendem Abstand. Stehende Zombies
lassen sich nicht mehr verschieben.

**Aufgaben**:
- [x] TDD `SpawnPointTest`: `InSequence` liefert für die Spawnnummern 0, 1 und 2 die erste,
      zweite und dritte Stelle, über das Listenende hinaus die letzte.
- [x] `SpawnPoint.spotFor(int spawnedSoFar, Randomness)` einführen, `FixedSpot` und
      `RandomEdge` ignorieren die Nummer.
- [x] TDD `ArenaTest`: `Arena.tutorial()` hat 3 Spalten und 20 Reihen.
- [x] TDD `RoundRulesTest`: Die Tutorial-Stellen liegen 2, 5, 10, 15 und 19 m vom Spieler
      entfernt, alle in der mittleren Spalte.
- [x] `Round` zählt `zombiesSpawned` und übergibt die Zahl an `spotFor`.
- [x] TDD `RoundTest`: Im Tutorial erscheint nach jedem Kill der nächste Zombie weiter hinten,
      bis der fünfte Kill die Runde beendet.
- [x] TDD `ZombieTest`: Ein stehender Zombie bleibt nach `stagger` und nach `recoilFrom` an
      seiner Stelle. Ein laufender wird weiterhin verschoben.
- [x] `Zombie.stagger` und `Zombie.recoilFrom` anpassen.
- [x] TDD `RoundTest`: Ein Schrotflintentreffer im Tutorial lässt den Zombie am selben Fleck
      stehen. Der vorhandene Arcade-Rückstoßtest bleibt grün.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.

**Manuelle Verifikation**:
- [ ] Im Tutorial klingen die Zombies hörbar immer weiter entfernt. Der letzte steht hinten an
      der Wand.
- [ ] Ein Schrotflintentreffer im Tutorial verändert die Richtung und Entfernung des Zombies
      nicht.

### Phase 2: Zielhilfe in der Runde

Abhängigkeiten: Phase 1

Die Runde erkennt das kritische Fenster mit Puffer und liefert die beiden Töne. In dieser Phase
spielt `PlayGame` sie immer, die Option kommt in Phase 3.

**Aufgaben**:
- [x] `sounds/focus.wav` nach `sounds/player/aim-assist-on.wav` und `sounds/unfocus.wav` nach
      `sounds/player/aim-assist-off.wav` verschieben.
- [x] `Sound.AIM_ASSIST_ON` und `Sound.AIM_ASSIST_OFF` anlegen und in `SoundFiles` eintragen.
- [x] TDD `AngleTest`: `reducedBy` verkleinert den Betrag und fällt nicht unter 0.
- [x] TDD `AimAssistTest` mit diesen Fällen:
  - Der Blick auf den Kopf eines Zombies 2 m vor dem Spieler mit der Pistole ergibt `AIM_ASSIST_ON`.
  - Bleibt der Blick dort, kommt kein weiterer Ton.
  - Eine Drehung über die kritische Grenze, aber weniger als 0,3 Grad darüber hinaus, ergibt
    keinen Ton.
  - Eine Drehung um mehr als 0,3 Grad darüber hinaus ergibt `AIM_ASSIST_OFF`.
  - Mit der Schrotflinte auf einen Zombie in 2 m kommt kein Ton, auf einen in 0,8 m kommt
    `AIM_ASSIST_ON`.
  - Gibt es mehrere Zombies, genügt einer im Fenster.
  - `settle` setzt den Zustand, ohne einen Ton zu liefern.
- [x] `AimAssist` umsetzen, Konstante `EXIT_ALLOWANCE_DEGREES = 0.3`.
- [x] `Round.advance(Moment, Angle aim)` ruft am Ende `AimAssist` mit den lebenden Zombies und
      `arsenal.drawn()` auf. Alle Aufrufer und Tests werden angepasst.
- [x] `aimNeedsSettling` ist beim Rundenstart gesetzt und nach jedem Kill in `bury`.
      `settleAim()` setzt ihn von außen.
- [x] TDD `RoundTest` mit diesen Fällen:
  - Die erste `advance` einer Runde mit Blick auf den Zombie liefert keinen Zielhilfe-Ton.
  - Nach einem kritischen Kill kommt kein `AIM_ASSIST_OFF`.
  - Nach `settleAim()` kommt kein Ton.
  - Dreht sich der Spieler danach auf den Zombie, kommt `AIM_ASSIST_ON`.
- [x] `PlayGame.advanceRound` und `startRound` übergeben `currentHeading().direction()`.
      `resumeRound` ruft `round.settleAim()`.
- [x] TDD `PlayGameTest`: Ein Schwenk auf den Tutorial-Zombie spielt `AIM_ASSIST_ON` über die
      `RecordingSoundStage`.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft grün, die Precache-Prüfung findet die verschobenen Dateien.

### Phase 3: Optionseintrag „Zielhilfe“

Abhängigkeiten: Phase 2

Die Zielhilfe wird abschaltbar, ist standardmäßig aus und bleibt gespeichert.

**Aufgaben**:
- [x] TDD `OptionsItemTest`: `AIM_ASSIST` steht zwischen `MUSIC` und `VIBRATION`, auf jeder
      Plattform.
- [x] TDD `GameSettingsTest`: Der Standard ist `aimAssist == false`, `withAimAssistToggled()`
      schaltet um und lässt die übrigen Felder unverändert.
- [x] `GameSettings` um `aimAssist` erweitern und alle Konstruktoraufrufe anpassen.
- [x] `SpokenOptions` ergänzen:
  - Name „Zielhilfe“.
  - Zustand „Zielhilfe an.“ oder „Zielhilfe aus.“.
  - Hinweis „Tippe zum Ein- und Ausschalten. Ist sie an, hörst du einen Ton, sobald dein
    nächster Schuss kritisch treffen würde, und einen zweiten, wenn du dieses Fenster wieder
    verlässt.“
- [x] `OptionsScreen.tapOn` schaltet `AIM_ASSIST` um. Beim Einschalten spielt
      `SoundCue.atListener(Sound.AIM_ASSIST_ON)` als Hörprobe. Wischen nach links oder rechts
      bewirkt nichts.
- [x] `OptionsScreen` stellt `aimAssist()` bereit. `PlayGame.play` lässt im Spiel
      `AIM_ASSIST_ON` und `AIM_ASSIST_OFF` weg, wenn sie aus ist.
- [x] TDD `PlayGameTest` mit diesen Fällen:
  - Mit dem Standard kommt beim Schwenk auf den Zombie kein Zielhilfe-Ton.
  - Nach dem Einschalten in den Optionen kommt er.
  - Die Hörprobe kommt beim Einschalten, beim Ausschalten nicht.
  - Ausgewählt wird „Zielhilfe“ angesagt, beim ersten Mal mit Hinweis.
- [x] Integrationstest `SettingsFormatTest`: `aimassist=on|off` wird geschrieben und gelesen,
      ohne das Feld gilt aus.
- [x] `SettingsFormat` um das Feld erweitern.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft grün.

**Manuelle Verifikation**:
- [ ] Rechts von „Musiklautstärke“ steht „Zielhilfe aus“. Tippen schaltet ein, mit Hörprobe.
      Nach dem Neuladen ist sie weiterhin an.
- [ ] Mit eingeschalteter Zielhilfe kommt im Tutorial beim Schwenk auf den Kopf der Ton
      „an“, beim Wegdrehen der Ton „aus“. Bei 15 m und 19 m flattert der Ton nicht. Wenn doch,
      wird `EXIT_ALLOWANCE_DEGREES` angepasst.
- [ ] Nach einem Kopfschuss kommt kein Ton „aus“. Nach dem Fortsetzen aus der Pause kommt kein
      Ton ohne eigene Bewegung.
- [ ] Ist die Zielhilfe aus, kommen im Tutorial und in Arcade keine Zielhilfe-Töne.

## Notizen zur Umsetzung

- Phase 1: Ein Tutorial-Zombie hat 3 Lebenspunkte, die Schrotflinte macht 3 Schaden. Ein
  Schrotflintentreffer tötet ihn also immer, und ein Rückstoß lässt sich im echten Tutorial nicht
  beobachten. Der `RoundTest` prüft das Stehenbleiben deshalb mit einem stehenden Zombie mit 8
  Lebenspunkten in der Arcade-Arena. `ZombieTest` deckt `stagger` und `recoilFrom` direkt ab.
- Phase 1: Im Gang trifft ein Schuss 30 Grad rechts jetzt die rechte Seitenwand nach 3 m statt die
  Stirnwand. Die Zeiten in `RoundTest` und `PlayGameTest` sind entsprechend angepasst, die
  Tutorial-Statistik dauert 23 statt 21 Sekunden.
- Phase 2: `RoundTest` blickt in allen bisherigen Fällen nach links (`LOOKING_AWAY`), wo nie ein
  Zombie steht, damit dort keine Zielhilfe-Töne auftauchen.
- Phase 2: Beim Wechsel auf die Schrotflinte kommt `AIM_ASSIST_OFF`, wenn vorher die Pistole im
  Fenster war, weil das Fenster immer zur gezogenen Waffe gehört.

## Verweise

- Straight-Line-Navigation: `src/domain/guidance.ts:179-211` (`OnTargetState`),
  `src/domain/viewCone.ts:141-184` (`ViewCone`), `src/main.ts:76-86` (stumm per Null-Objekt)
- Vorgängerpläne: `docs/agents/plans/2026-12-22-tutorial-level.md`,
  `docs/agents/plans/2026-12-23-schrotflinten-rueckstoss.md`,
  `docs/agents/plans/2026-12-23-pause-ansage-und-vibration.md`
