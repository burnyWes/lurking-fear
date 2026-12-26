---
date: 2026-12-26T07:28:07+00:00
git_commit: 4a66fa2b10f60218d2a60402d3f878f338c0cb90
branch: main
story: LF-024
topic: "Zielhilfe in Stufen: kritisch, Treffer, beides oder aus"
tags: [plan, aim-assist, options, settings, sound, round]
status: done
---

# PLAN: LF-024 — Zielhilfe in Stufen

Die Zielhilfe meldet bisher nur, dass der nächste Schuss kritisch treffen würde. Künftig
wählt man in den Optionen zwischen vier Stufen: aus, kritisch, Treffer, Treffer und
kritisch. Für „Treffer“ (ein Gegner im Fadenkreuz) kommen zwei neue Töne hinzu. Die
Stufen wechselt man in den Optionen per Wisch nach links oder rechts. Grundlage ist das
Gespräch vom 26.12.2026.

## Akzeptanzkriterien

- Die Zielhilfe hat die Stufen aus, kritisch, Treffer, Treffer und kritisch. Standard ist
  „aus“ mit „kritisch“ als gemerkter Stufe.
- „kritisch“: Krit-an beim Eintritt ins Krit-Fenster, Krit-aus beim Verlassen, wie
  bisher.
- „Treffer“: Treffer-an, sobald der Schuss der gezogenen Waffe einen Gegner treffen
  würde, also auf Körper oder Kopf, bei der Schrotflinte mit dem Körper im Streukegel.
  Treffer-aus beim Verlassen. Der Austrittspuffer beträgt 0,3°.
- „Treffer und kritisch“: beide Fenster. Fallen Wechsel in denselben Frame, kommt
  Treffer-an vor Krit-an und Krit-aus vor Treffer-aus.
- Bei Rundenstart, nach der Pause und nach dem Tod des anvisierten Gegners kommt für keines der
  beiden Fenster ein Ton, wie bisher.
- Optionen: Ein Wisch nach rechts gibt mehr, einer nach links weniger Hilfe. An den
  Grenzen heißt es „Zielhilfe Treffer und kritisch, mehr geht nicht.“ und „Zielhilfe aus,
  weniger geht nicht.“
- Tippen wechselt zwischen „aus“ und der zuletzt gewählten Stufe.
- Die Ansage lautet „Zielhilfe <Stufe>.“, der Knopf zeigt „aus“, „kritisch“, „Treffer“
  oder „Treffer und kritisch“.
- Hörprobe: der Eintrittston der neuen Stufe. Bei „Treffer und kritisch“ kommt
  Treffer-an, nach 150 ms Krit-an. Bei „aus“ kommen die Austrittstöne der vorigen Stufe,
  Krit-aus vor Treffer-aus, ebenfalls 150 ms auseinander. Wer die Optionen verlässt,
  verwirft einen noch ausstehenden Ton.
- Gespeichert wird `aimassist=on|off:critical|hit|hitandcritical`. Alte Werte:
  `aimassist=on` wird zu „an, kritisch“, `off` oder ein fehlender Wert zu „aus, kritisch“.
- Neue Töne `aim-hit-on.wav` (540 → 405 Hz) und `aim-hit-off.wav` (400 → 565 Hz) im
  Format der Krit-Töne. Die Stimmung „niedlich“ lässt alle vier Zielhilfe-Töne
  unverändert.

## Wesentliche Entscheidungen und Abwägungen

1. **Zwei neue Töne für das Treffer-Fenster:** Ein- und Austritt, analog zum Krit.
   - Warum: Man soll auch hören, wann man vom Gegner herunter ist.
   - Auswirkung: `AimAssist` verfolgt zwei Fenster und liefert eine Liste von Klängen.
2. **Synthetische Töne eine Oktave tiefer:** Gleittöne mit derselben Bewegung wie die
   Krit-Töne: Der Eintritt fällt, der Austritt steigt. Sie haben dasselbe Format (Stereo,
   44,1 kHz, 16 bit, 0,126 s, Spitzenpegel etwa 8000) und werden mit 5 ms ein- und
   ausgeblendet. Ein Python-Skript im Scratchpad erzeugt sie einmalig. Eingecheckt werden
   nur die WAV-Dateien.
   - Warum: Tief steht für Körper, hoch für Kopf, und die Töne gehören erkennbar zur
     Familie der Krit-Töne.
   - Auswirkung: Für die Erzeugung bleibt kein Werkzeug im Repository zurück.
3. **Leiter mit Grenzen, Tippen merkt sich die Stufe:** Das Modell ist
   `AimAssistSetting(boolean on, AimAssistLevel level)`, analog zu `ChannelSetting`.
   - Warum: Das bildet „Tippen merkt sich die letzte Stufe“ direkt ab, ohne ungültige
     Kombinationen.
   - Auswirkung: `GameSettings.aimAssist` wird von `boolean` zu `AimAssistSetting`.
     `more()` von „aus“ führt immer zu „an, kritisch“, `less()` von „kritisch“ führt zu
     „aus“ und merkt sich „kritisch“.
4. **Die Domäne rechnet immer beide Fenster, gefiltert wird in `PlayGame`:** Hierfür ist
   `AimAssistSetting.allows(Sound)` zuständig.
   - Warum: Das folgt dem bisherigen Schnitt, und die Runde kennt keine Einstellungen.
   - Auswirkung: Ein Stufenwechsel in der Pause wirkt sofort, ohne dass die Runde neu
     bestimmt werden muss.
5. **Umbenennung:** `AIM_ASSIST_ON/OFF` wird zu `AIM_CRITICAL_ON/OFF`, die Dateien heißen
   dann `aim-critical-on.wav` und `aim-critical-off.wav`. Neu kommen `AIM_HIT_ON/OFF` mit
   `aim-hit-on.wav` und `aim-hit-off.wav`.
   - Warum: Bei zwei Fenstern ist „aim assist on“ mehrdeutig.
6. **Zeitversetzte Hörprobe:** `OptionsScreen` bekommt eine `Clock` und hält höchstens
   eine anstehende `ScheduledCue`. `PlayGame.onFrame` lässt sie im Zustand `IN_OPTIONS`
   fällig werden.
   - Warum: So klingt es wie beim echten Schwenk.
   - Auswirkung: Ein neuer Wechsel ersetzt den anstehenden Ton. Beim Öffnen und
     Verlassen der Optionen wird er verworfen.
7. **Benennung der Stufen:** aus, kritisch, Treffer, Treffer und kritisch. Hinweis:
   „Tippe zum Ein- und Ausschalten. Wische nach rechts für mehr, nach links für weniger
   Zielhilfe. Bei Treffer hörst du einen tiefen Ton, sobald dein Schuss treffen würde, bei
   kritisch einen hohen, sobald er kritisch treffen würde. Verlässt du das Ziel, folgt
   jeweils ein zweiter Ton.“

## Ausgangslage

```
TouchInput ─► OptionsScreen.tapOn(AIM_ASSIST) ─► GameSettings.aimAssist (boolean)
                                                     │
                                                     ▼
                              SettingsFormat  "aimassist=on|off"  (localStorage)

Round.advance ─► followAim ─► AimAssist.follow(...)
                                 └─ wouldStrikeCritically? (CRITICAL, 0,3° Austrittspuffer)
                                 ├─ aus → an  → Sound.AIM_ASSIST_ON
                                 └─ an  → aus → Sound.AIM_ASSIST_OFF
PlayGame.isWanted ─► filtert beide Töne, wenn options.aimAssist() falsch ist
```

- `domain/AimAssist.java`: Ein einziger Zustand `onTarget`. `follow` gibt ein
  `Optional<Sound>` zurück, `settle` setzt den Zustand ohne Ton.
- `application/OptionsScreen.java:154` (`tapOn`): `AIM_ASSIST` schaltet um und spielt
  `AIM_ASSIST_ON` oder `AIM_ASSIST_OFF` als Hörprobe. Wischen hat keine Wirkung
  (`PlayGameTest.swipes_on_the_aim_assist_do_nothing`).
- `application/PlayGame.java:503` (`isWanted`): Hier wird gefiltert.
- Der Optionsknopf heute:

```
┌──────────────────────┐
│       Zielhilfe      │
│          aus         │
└──────────────────────┘
```

## Zielbild

```
Round.advance ─► followAim ─► AimAssist.follow(...) ─► List<Sound>
                                 ├─ Treffer-Fenster (judge ≠ MISS, 0,3° Puffer)
                                 │    aus → an  → AIM_HIT_ON
                                 │    an  → aus → AIM_HIT_OFF
                                 └─ Krit-Fenster (judge = CRITICAL, 0,3° Puffer)
                                      aus → an  → AIM_CRITICAL_ON
                                      an  → aus → AIM_CRITICAL_OFF
   Reihenfolge je Frame: HIT_ON, CRITICAL_ON, CRITICAL_OFF, HIT_OFF

PlayGame.isWanted ─► options.aimAssist().allows(sound)

AimAssistSetting.allows:
   aus                   → kein Zielhilfe-Ton
   kritisch              → AIM_CRITICAL_*
   Treffer               → AIM_HIT_*
   Treffer und kritisch  → alle vier
   Nicht-Zielhilfe-Töne  → immer erlaubt
```

Bedienung in den Optionen:

```
links ◄────────────────────────────────────────────► rechts
  aus  ─  kritisch  ─  Treffer  ─  Treffer und kritisch
```

Der Optionsknopf danach, zum Beispiel:

```
┌──────────────────────┐
│       Zielhilfe      │
│ Treffer und kritisch │
└──────────────────────┘
```

Ablauf der Hörprobe bei „Treffer und kritisch“:

```
Wisch rechts ─► play(AIM_HIT_ON) jetzt
             └► ScheduledCue(AIM_CRITICAL_ON, jetzt + 150 ms)
PlayGame.onFrame (IN_OPTIONS) ─► options.turnTo(...)
                              └► options.playDueSample()  ─► AIM_CRITICAL_ON
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `AimAssistLevel.java` (neu): `CRITICAL`, `HIT`, `HIT_AND_CRITICAL`, mit `more()` und
    `less()` als `Optional`, `allows(Sound)`, `entrySounds()` und `exitSounds()` (die
    Listen in Abspielreihenfolge).
  - `AimAssistSetting.java` (neu): `record AimAssistSetting(boolean on, AimAssistLevel level)`
    mit `defaults()`, `more()`, `less()`, `toggled()`, `allows(Sound)`, `isMost()`,
    `isLeast()`.
  - `GameSettings.java`: `boolean aimAssist` wird zu `AimAssistSetting aimAssist`.
    `withAimAssistToggled` entfällt, neu ist `withAimAssist(AimAssistSetting)`.
  - `AimAssist.java`: zwei Zustände `onHitTarget` und `onCriticalTarget`. `follow`
    liefert `List<Sound>`, `settle` setzt beide.
  - `Sound.java`: Umbenennung, die neuen Konstanten, `isAimAssist()` umfasst alle vier.
    Welche Töne zu welcher Stufe gehören, regelt allein `AimAssistLevel.allows`.
  - `Round.java`: `followAim` übernimmt die Liste.
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java`: `isWanted` nutzt `options.aimAssist().allows(...)`. `onFrame`
    spielt die fällige Hörprobe. Der Konstruktor gibt `clock` an `OptionsScreen` weiter.
  - `OptionsScreen.java`: `aimAssist()` gibt `AimAssistSetting` zurück. Neu sind
    Wischen, Tippen und Hörprobe für die Zielhilfe sowie `playDueSample()`.
  - `SpokenOptions.java`, `ShownOptions.java`: Stufennamen, Grenzansagen und Hinweis.
- `src/main/java/lurkingfear/game/infrastructure`
  - `settings/SettingsFormat.java`: neues Format, alte Werte bleiben lesbar.
  - `audio/SoundFiles.java`: vier Pfade.
- `src/main/webapp/sounds/player`: Umbenennung und zwei neue Dateien.
- Wiederverwendet werden `ScheduledCue` und `Clock` (`SteppingClock` in den Tests),
  `WeaponKind.judge` und `ShotOutcome.isHit()`.

## Umsetzung

### Phase 1: Treffer-Fenster in der Runde

Abhängigkeiten: keine

Die Runde meldet beide Fenster, die Einstellung kennt Stufen, und gespeichert wird im
neuen Format. Die Optionen schalten weiterhin nur an und aus, mit „kritisch“ als Stufe.
Das sichtbare Verhalten bleibt also gleich.

**Aufgaben**:
- [x] Ein Python-Skript im Scratchpad erzeugt `aim-hit-on.wav` (Gleitton 540 → 405 Hz)
      und `aim-hit-off.wav` (400 → 565 Hz): Sinus, Stereo, 44,1 kHz, 16 bit, 5552
      Frames, Spitze etwa 8000, 5 ms Ein- und Ausblendung. Ablage in
      `src/main/webapp/sounds/player/`.
- [x] Mit `git mv` werden `aim-assist-on.wav` und `aim-assist-off.wav` zu
      `aim-critical-on.wav` und `aim-critical-off.wav`.
- [x] `Sound`: `AIM_ASSIST_ON/OFF` wird zu `AIM_CRITICAL_ON/OFF`, neu kommen
      `AIM_HIT_ON/OFF`. `isAimAssist()` umfasst alle vier. Nutzungen in Haupt- und
      Testcode nachziehen.
- [x] `SoundFiles`: vier Pfade eintragen.
- [x] `MoodTest.the_cute_mood_keeps_menu_landing_heartbeat_aim_assist_and_its_own_sounds`:
      alle vier Zielhilfe-Töne aufnehmen.
- [x] Testgetrieben `AimAssistLevel` anlegen: Reihenfolge, `more()`/`less()`,
      `allows(Sound)`, `entrySounds()`/`exitSounds()`.
- [x] Testgetrieben `AimAssistSetting` anlegen: `defaults()` ist „aus, kritisch“,
      `more()` von „aus“ führt zu „an, kritisch“, `less()` von „an, kritisch“ zu „aus,
      kritisch“, `more()` und `less()` innerhalb von „an“ wechseln die Stufe, an den
      Grenzen bleibt alles unverändert. `toggled()` behält die Stufe. `allows` erlaubt bei
      „aus“ keinen Zielhilfe-Ton und Nicht-Zielhilfe-Töne immer.
      ```java
      public record AimAssistSetting(boolean on, AimAssistLevel level) {
        public static AimAssistSetting defaults() {
          return new AimAssistSetting(false, AimAssistLevel.CRITICAL);
        }
        public AimAssistSetting more() {
          if (!on) {
            return new AimAssistSetting(true, AimAssistLevel.CRITICAL);
          }
          return level.more().map(next -> new AimAssistSetting(true, next)).orElse(this);
        }
        public AimAssistSetting less() {
          return level.less()
              .filter(previous -> on)
              .map(previous -> new AimAssistSetting(true, previous))
              .orElse(new AimAssistSetting(false, level));
        }
      }
      ```
- [x] `GameSettings`: Feld umstellen, `withAimAssist(AimAssistSetting)` statt
      `withAimAssistToggled`. `GameSettingsTest` anpassen.
- [x] Testgetrieben `AimAssist` mit zwei Fenstern: Das Treffer-Fenster nutzt
      `judge(...).isHit()` mit demselben Puffer. `follow` liefert `List<Sound>` in der
      Reihenfolge `AIM_HIT_ON`, `AIM_CRITICAL_ON`, `AIM_CRITICAL_OFF`, `AIM_HIT_OFF`.
- [x] `Round.followAim` auf die Liste umstellen.
- [x] `SettingsFormat`: schreibt `aimassist=on:critical`, liest `on`, `off`,
      `on:<stufe>`, `off:<stufe>` und einen fehlenden Wert. Eine unbekannte Stufe macht
      die gespeicherten Einstellungen ungültig, wie bei der Stimmung.
- [x] `OptionsScreen`: `aimAssist()` gibt `AimAssistSetting` zurück. Tippen nutzt
      `toggled()`. Hörprobe beim Einschalten ist `level.entrySounds()`, beim Ausschalten
      `level.exitSounds()`, vorerst gleichzeitig. Ansage und Knopf bleiben „an“ und
      „aus“.
- [x] `PlayGame.isWanted`: `options.aimAssist().allows(cue.sound())`.

**Automatisierte Verifikation**:
- [x] `AimAssistLevelTest` und `AimAssistSettingTest` laufen grün.
- [x] `AimAssistTest`: Schwenk aus dem Leeren auf den Körper eines Zombies in 5 m liefert
      `AIM_HIT_ON`. Weiter auf den Kopf liefert `AIM_CRITICAL_ON`. Direkt vom Leeren auf
      den Kopf in einem Frame liefert `[AIM_HIT_ON, AIM_CRITICAL_ON]`. Vom Kopf weg ins
      Leere liefert `[AIM_CRITICAL_OFF, AIM_HIT_OFF]`. Innerhalb von 0,3° außerhalb des
      Körperrands kommt noch kein `AIM_HIT_OFF`. Schrotflinte auf 2 m liefert nur
      `AIM_HIT_ON`, auf 0,8 m beide Töne. `settle` liefert keinen Ton für beide Fenster.
- [x] `RoundTest`: Beim Tod des anvisierten Gegners und nach `settleAim()` kommt für beide
      Fenster kein Ton.
- [x] `PlayGameTest`: Gespeichert ist „an, Treffer“, dann kommt beim Schwenk auf den
      Körper `AIM_HIT_ON` und auf den Kopf kein `AIM_CRITICAL_ON`. Bei „an, kritisch“
      kommt kein `AIM_HIT_*`. Bei „aus“ kommt kein Zielhilfe-Ton.
- [x] `SettingsFormatTest`: Hin- und Rückweg für alle Kombinationen, Altwerte `on` und
      `off`, fehlendes Feld, unbekannte Stufe ergibt `Optional.empty()`.
- [x] `SoundFilesTest.every_sound_has_its_file` läuft grün.
- [x] `gradlew test` und `gradlew check -x test` laufen durch.

### Phase 2: Stufenwahl in den Optionen

Abhängigkeiten: Phase 1

In den Optionen wählt man die Stufe per Wisch. Ansagen, Knopf und Hinweis zeigen die
Stufe, und die Hörprobe kommt zeitversetzt.

**Aufgaben**:
- [x] Testgetrieben in `OptionsScreen`: `SWIPE_RIGHT`/`SWIPE_LEFT` auf `AIM_ASSIST` rufen
      `more()`/`less()` auf. Ändert sich nichts, kommt die Grenzansage. Sonst wird
      gespeichert, die Stufe angesagt und die Hörprobe gespielt.
- [x] Hörprobe: Beim Wechsel auf „an“ spielt `entrySounds()` der neuen Stufe, beim
      Wechsel auf „aus“ `exitSounds()` der vorigen Stufe. Der erste Ton spielt sofort,
      ein zweiter wird als `ScheduledCue` 150 ms später vorgemerkt. Ein neuer Wechsel
      ersetzt den vorgemerkten Ton, `open(...)` und das Verlassen verwerfen ihn.
- [x] `OptionsScreen` bekommt `Clock` im Konstruktor und neu `playDueSample()`.
      `PlayGame` reicht `clock` durch und ruft `playDueSample()` in `onFrame` bei
      `IN_OPTIONS` auf.
- [x] `OptionsScreen.close()` verwirft den vorgemerkten Ton. `PlayGame` ruft es auf,
      wenn „Zurück“ getippt wird (`PlayGame.java:187`), bevor es zu Hauptmenü oder Pause
      wechselt.
- [x] `SpokenOptions`: `adjectiveOf(AimAssistSetting)` gibt „aus“, „kritisch“, „Treffer“
      oder „Treffer und kritisch“ zurück. `stateOf(AIM_ASSIST)` ergibt dann „Zielhilfe
      Treffer.“. Neu sind `aimAssistLimit(AimAssistSetting)` mit „Zielhilfe Treffer und
      kritisch, mehr geht nicht.“ und „Zielhilfe aus, weniger geht nicht.“ sowie der
      neue Hinweis aus Entscheidung 7.
- [x] `ShownOptions.valueOf(AIM_ASSIST)` zeigt den Stufennamen.
- [x] `PlayGameTest.swipes_on_the_aim_assist_do_nothing` wird durch die neuen Tests
      ersetzt. `a_tap_switches_the_aim_assist_on_and_off_each_with_its_own_sample` wird
      an die Stufen angepasst.
- [x] `docs/design.md` nachführen: Zielhilfe mit zwei Fenstern und Tönen (Abschnitt bei
      Zeile 297, Hund bei Zeile 236), Bedienung der Stufen im Optionsabschnitt (bei Zeile
      467), Knopfwerte (bei Zeile 867), Speicherformat (bei Zeile 534) und Liste der
      unveränderten Klänge im niedlichen Modus (bei Zeile 566).

**Automatisierte Verifikation**:
- [x] `PlayGameTest`: Von „aus“ führen drei Wische nach rechts über „kritisch“ und
      „Treffer“ zu „Treffer und kritisch“, mit Ansagen „Zielhilfe kritisch.“, „Zielhilfe
      Treffer.“, „Zielhilfe Treffer und kritisch.“ und gespeicherter Stufe. Ein vierter
      Wisch ergibt „Zielhilfe Treffer und kritisch, mehr geht nicht.“, ohne zu speichern
      und ohne Hörprobe.
- [x] `PlayGameTest`: Ein Wisch nach links bei „aus“ ergibt „Zielhilfe aus, weniger geht
      nicht.“
- [x] `PlayGameTest`: Tippen bei „an, Treffer“ schaltet auf „aus“ und wieder auf „an,
      Treffer“.
- [x] `PlayGameTest`: Wechsel auf „Treffer und kritisch“ spielt sofort `AIM_HIT_ON`.
      `AIM_CRITICAL_ON` kommt erst nach 150 ms (`SteppingClock`) im nächsten `onFrame`.
      Wechsel auf „aus“ von „Treffer und kritisch“ spielt sofort `AIM_CRITICAL_OFF` und
      nach 150 ms `AIM_HIT_OFF`.
- [x] `PlayGameTest`: Wer innerhalb der 150 ms die Optionen verlässt, hört den
      vorgemerkten Ton nicht mehr.
- [x] `PlayGameTest`: Der Knopf zeigt den Stufennamen, und der Hinweis beim ersten
      Anwählen ist der neue Text.
- [x] `gradlew test` und `gradlew check -x test` laufen durch.

**Manuelle Verifikation**:
- [x] In den Optionen klingen die Hörproben aller Stufen unterscheidbar, und bei
      „Treffer und kritisch“ kommen die beiden Töne hörbar nacheinander.
- [x] Im Tutorial mit „Treffer und kritisch“: Beim Schwenk über den Zombie kommen
      Treffer-an, Krit-an, Krit-aus und Treffer-aus in dieser Reihenfolge. Die tiefen
      Töne sind im Spiel gut hörbar und flattern am Körperrand nicht.
- [x] Mit der Schrotflinte auf Abstand kommt nur der Treffer-Ton.
- [x] Nach einem Neuladen ist die gewählte Stufe noch eingestellt. Ein vor dem Update
      eingeschalteter Spielstand startet mit „kritisch“.

## Notizen zur Umsetzung

- Phase 1 und 2 wurden in einem Durchgang umgesetzt. Die Zwischenstufe der Optionen aus
  Phase 1 (nur an/aus, Hörproben gleichzeitig) entfiel, die Optionen entstanden direkt in
  der Endfassung.
- `AimAssistSetting` kommt ohne `isMost()`/`isLeast()` aus: Die Grenze erkennt
  `OptionsScreen` daran, dass sich die Einstellung nicht ändert, die Richtung der
  Grenzansage folgt aus `on()`.
- Nach dem Abhören (2026-12-26) wurden die Treffer-Töne getauscht: `aim-hit-on.wav`
  steigt jetzt (400 → 565 Hz), `aim-hit-off.wav` fällt (540 → 405 Hz).

## Verweise

- `docs/agents/plans/2026-12-24-tutorial-gang-und-zielhilfe.md` (Ursprung der Zielhilfe)
- `docs/agents/plans/2026-12-25-zombiehund.md` (Trefferzonen mit Ausrichtung)
- `docs/design.md`, Abschnitte Waffen, Optionen, Speicherung, Stimmung
