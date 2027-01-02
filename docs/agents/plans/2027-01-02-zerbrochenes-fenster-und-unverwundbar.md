---
date: 2027-01-02T13:49:00+00:00
git_commit: 89232f3b128fd5678ad340b4ae39fcca5f03e1c8
branch: main
story: LF-055
topic: "Zerbrochenes Fenster mit offenem Regen und eigener Ansage, Unverwundbarkeit in Testleveln"
tags: [plan, story, trigger, window, ambience, audio, inspection, health, hud, test-levels, docs]
status: ready
---

# PLAN: LF-055 — Zerbrochenes Fenster und unverwundbar in Testleveln

Wenn der Trigger in Level 3 (und im Testlevel „Der Hund“) das Fenster zerbrechen lässt,
klingt es bisher danach weiter wie ein heiles Fenster. Künftig prasselt offener Regen
herein, und der Wisch nach oben beschreibt das zerbrochene Fenster. Damit der Nutzer das
im Testlevel prüfen kann, ohne Level 3 zu spielen, ist man in allen Testleveln
unverwundbar.

Erledigt die Notiz „Zerbrochenes Fenster in Level 3 textlich und akustisch anpassen.“

## Akzeptanzkriterien

- Löst der Trigger aus, blendet der Regen gegen die Scheibe an diesem Fenster aus, und der
  offene Regen blendet an derselben Stelle ein. Es gibt keinen harten Schnitt.
- Der offene Regen ist lauter als der Fensterregen und reicht 12 m weit (Fensterregen: 8 m).
  Hinter einer Wand klingt er dumpf wie alle Raumklänge.
- Im niedlichen Modus klingt der offene Regen genauso wie im gruseligen.
- Wisch nach oben am zerbrochenen Fenster:
  - Level 3, gruselig: „Ein zerborstenes Fenster. Regen und Wind peitschen herein, am Boden
    knirschen Scherben. Hier ist der Hund durchgekommen.“
  - Level 3, niedlich: „Ein offenes Fenster. Der Regen hüpft herein und lässt die
    Glitzerscherben funkeln. Hier ist das Hündchen hereingehüpft.“
  - Testlevel, gruselig: „Ein zerbrochenes Fenster. Der Regen prasselt herein.“
  - Testlevel, niedlich: „Ein offenes Fenster. Der Regen tanzt herein.“
  - Vor dem Zerbrechen bleiben die bisherigen Fenstertexte.
- In allen vier Testleveln (Tresor, Felder, Hindernisse, Hund) senkt ein Biss die Gesundheit
  nicht. Bissklang, Schmerzlaut, Vibration und Wegschubsen bleiben. Es gibt kein
  Herzpochen, kein schweres Atmen und keinen Tod.
- In den Testleveln steht im HUD „∞“ statt der Zahl der verbleibenden Bisse. Die
  Statusansage (Wisch nach oben ins Leere) sagt „Unverwundbar.“ statt „3 von 3 Leben.“
- In Level 1 bis 3, im Tutorial, in der Arcade und im Zufallsmodus verletzen Bisse wie
  bisher.

## Wesentliche Entscheidungen und Abwägungen

1. **Der Zustand „zerbrochen“ gehört zur Runde:** `Round` hält
   `Optional<Fixture> brokenWindow`, gesetzt in `noticeTrigger`.
   - Warum: `Arena` ist die unveränderliche Karte, das Zerbrechen geschieht im Spiel.
   - Auswirkung: `Round.ambience()` und `Round.inspectionOf` werten den Zustand aus.
2. **Umgebungsklänge tragen ihren Klang:** `AmbientSound` bekommt `Sound loop`.
   `Arena.ambienceAround(Position listener, Set<Fixture> broken)` wählt für ein
   zerbrochenes Fenster `Sound.RAIN_OPEN` mit Reichweite 12 m, sonst den Loop der
   Fixture-Art mit 8 m. Die bisherige Signatur ohne `broken` bleibt als Kurzform für die
   leere Menge, damit vorhandene Aufrufer und Tests unverändert bleiben.
   - Warum: Die Tonausgabe liest den Loop heute fest aus `fixture.kind().loop()`.
   - Auswirkung: `WebAudioSoundStage` kennt den Klang aus dem `AmbientSound`.
3. **Überblenden über den Stimmenschlüssel:** `WebAudioSoundStage.ambientVoices` wird von
   `Fixture` auf das Paar aus `Fixture` und `Sound` geschlüsselt.
   - Warum: Wechselt der Klang, ist die alte Stimme nicht mehr „gehört“ und blendet mit dem
     vorhandenen `fadeOut` aus, während die neue Stimme von 0 über `setTargetAtTime`
     einblendet. Dafür braucht es keinen neuen Mechanismus.
   - Auswirkung: keine weitere Änderung am Ein- und Ausblenden.
4. **Reichweite als Wert:** `Fixture.loudnessFor(Position, Distance)` misst gegen eine
   übergebene Reichweite. Die heutige Fassung ohne Reichweite ruft sie mit 8 m auf.
   - Warum: Die Reichweite hängt am Zustand des Fensters, nicht an der Fixture-Art.
5. **Niedlicher Modus ohne Sonderweg:** `Mood.voiceOf` gibt `RAIN_OPEN` unverändert zurück
   (vorhandener Standardfall `default -> sound`).
6. **Inspektion erfährt den Zustand:** `Inspection.Window(boolean broken)`.
   `SpokenInspection.windowIn(level, mood, broken)` liefert die neuen Texte. Für
   `ONE`, `TWO`, `SAFE_TEST`, `FIELD_TEST` und `OBSTACLE_TEST` gibt es kein zerbrochenes
   Fenster, dort wirft `broken = true` eine `IllegalArgumentException`, wie es
   `noSpot` für fehlende Fundstellen tut.
7. **Unverwundbarkeit ist eine Rundenregel:** `StoryLevel.isTest()` ist für die vier
   Testlevel wahr. `RoundRules` bekommt `boolean invulnerable`, gesetzt in
   `RoundRules.story(StoryLevel)` über `withInvulnerability()`. `Round.suffer` lässt dann
   `health` unverändert und überspringt Herzpochen und Tod. Klänge, Haptik und Schubsen
   laufen wie bisher.
   - Warum: fachliche Regel, ohne Browser testbar. `Bauart: onion` verlangt sie in der
     Domäne.
   - Auswirkung: `PlayerStatus` bekommt `boolean invulnerable`. `PageScreen` zeigt „∞“,
     `SpokenStatus` sagt „Unverwundbar.“, ohne das Level zu kennen.
8. **Klangdatei:** `sounds/ambience/rain-open.wav` aus BigSoundBank #1019 „Summer rain on
   a terrace“ (CC0), 30 s ab 10 s, auf mono gemischt, 44,1 kHz, 16 Bit, das Ende über 1 s
   auf den Anfang überblendet. Das Original liegt als OGG unter
   `audio-sources/ambience/bigsoundbank/1019.ogg`, erzeugt wird die Datei in
   `audio-sources/ambience/build_window_sounds.sh`. CC0 braucht keinen Eintrag in
   `CREDITS.txt`, die Herkunft steht wie beim Fensterregen in `docs/design.md`.
9. **Nicht enthalten:** Das zerbrochene Fenster wird nicht anders gezeichnet, und es
   leuchtet weiterhin wie ein heiles Fenster.

## Ausgangslage

```text
Round.tick
  └─ noticeTrigger            Round.java:483
       ├─ triggerFired = true
       ├─ bossDueAt = jetzt + 0,8 s
       └─ SoundCue WINDOW_SHATTER am Fenster (gedämpft, wenn nicht in Sicht)

PlayGame (je Frame)           PlayGame.java:1235
  └─ stage.ambience(round.ambience())
        └─ Arena.ambienceAround(player)          Arena.java:648
              └─ je Fixture mit Loop: AmbientSound(fixture, loudness 8 m, muffled)
  WebAudioSoundStage.ambience                    WebAudioSoundStage.java:341
        └─ Stimme je Fixture, Klang = fixture.kind().loop()

Round.inspectionOf            Round.java:174
  └─ Inspected.Window -> new Inspection.Window()
SpokenInspection.windowIn(level, mood)           SpokenInspection.java:235

Round.suffer                  Round.java:577
  └─ health = health.afterBite(), Herzpochen, Tod, Schubsen, Bissklang
PageScreen.show               PageScreen.java:228   lives-left = bitesLeft
SpokenStatus.health           SpokenStatus.java:69  "3 von 3 Leben."
```

## Zielbild

```text
Round.noticeTrigger
  └─ zusätzlich: brokenWindow = Optional.of(window)

Round.ambience()
  └─ Arena.ambienceAround(player, brokenWindows())
        ├─ heiles Fenster:      AmbientSound(fixture, RAIN_ON_WINDOW, loudness 8 m, muffled)
        └─ zerbrochenes Fenster: AmbientSound(fixture, RAIN_OPEN,     loudness 12 m, muffled)
WebAudioSoundStage.ambience
  └─ Stimme je (Fixture, Sound): Wechsel = alte blendet aus, neue blendet ein

Round.inspectionOf
  └─ Inspected.Window w -> new Inspection.Window(brokenWindow.contains(w.window()))

Round.suffer
  └─ rules.invulnerable() ? health bleibt : health.afterBite() …
Round.status() -> PlayerStatus(…, invulnerable)
  ├─ PageScreen: "∞" statt bitesLeft
  └─ SpokenStatus: "Unverwundbar."
```

HUD vorher (Testlevel, zwei Bisse kassiert):

```text
+ 1   ▣ 0
```

HUD nachher (Testlevel, beliebig viele Bisse):

```text
+ ∞   ▣ 0
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Sound.java` - neuer Wert `RAIN_OPEN`
  - `AmbientSound.java` - Feld `Sound loop`
  - `Fixture.java` - `loudnessFor(Position, Distance)`, Konstanten für 8 m und 12 m
  - `Arena.java` - `ambienceAround(Position, Set<Fixture>)`
  - `Round.java` - `brokenWindow`, `ambience()`, `inspectionOf`, `suffer`, `status()`
  - `Inspection.java` - `Window(boolean broken)`
  - `StoryLevel.java` - `isTest()`
  - `RoundRules.java` - Feld `invulnerable`, `withInvulnerability()`, `story(StoryLevel)`
  - `PlayerStatus.java` - Feld `invulnerable` (vorhandene Konstruktoren setzen `false`)
- `src/main/java/lurkingfear/game/application`
  - `SpokenInspection.java` - `windowIn(level, mood, broken)`
  - `SpokenStatus.java` - „Unverwundbar.“
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/SoundFiles.java` - `RAIN_OPEN -> "ambience/rain-open.wav"`
  - `audio/SoundMix.java` - Grundlautstärke `RAIN_OPEN` 0,9 (doppelt so laut wie der
    Fensterregen mit 0,45, Feinabstimmung in der manuellen Prüfung)
  - `audio/WebAudioSoundStage.java` - Stimmenschlüssel `(Fixture, Sound)`, Klang aus
    `AmbientSound.loop()`
  - `page/PageScreen.java` - „∞“ bei `invulnerable`
- `src/main/webapp/sounds/ambience/rain-open.wav` - neu
- `audio-sources/ambience/bigsoundbank/1019.ogg` - Original, neu
- `audio-sources/ambience/build_window_sounds.sh` - Schnitt für `rain-open.wav`
- `audio-sources/ambience/SOURCES.txt` - Eintrag für #1019
- `docs/design.md` - Abschnitte Trigger-Felder und Raumklänge, Testlevel unverwundbar
- `docs/levels/level-3.md`, `docs/levels/dog-test.md` - offener Regen, neue Texte

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Offener Regen nach dem Zerbrechen

Abhängigkeiten: keine

Nach dem Klirren blendet der Regen gegen die Scheibe aus und der offene Regen ein, lauter
und bis 12 m hörbar.

**Aufgaben**:
- [x] Test zuerst, `FixtureTest`: `loudnessFor` mit 12 m ist bei 6 m halb so laut und ab
  12 m still. Die Fassung ohne Reichweite verhält sich wie bisher.
- [x] `Fixture.loudnessFor(Position, Distance)` einführen.
- [x] Test zuerst, `ArenaTest`: `ambienceAround(listener, Set.of(window))` liefert für das
  Fenster `RAIN_OPEN` mit der Lautstärke für 12 m. Ein Fenster 10 m entfernt ist dann
  hörbar, heil wäre es still. Andere Fixtures behalten ihren Loop.
- [x] `Sound.RAIN_OPEN`, `AmbientSound.loop`, `Arena.ambienceAround(Position, Set<Fixture>)`.
  Die Kurzform ohne Menge delegiert mit `Set.of()`.
- [x] Test zuerst, `TriggerRoundTest`: Vor dem Auslösen liefert `Round.ambience()` am
  Trigger-Fenster `RAIN_ON_WINDOW`, danach `RAIN_OPEN`.
- [x] `Round.brokenWindow` in `noticeTrigger` setzen, in `ambience()` übergeben.
- [x] Test zuerst, `MoodTest`: `RAIN_OPEN` bleibt im niedlichen Modus unverändert.
- [x] `SoundFiles` und `SoundMix` um `RAIN_OPEN` ergänzen. `SoundTest` oder der vorhandene
  Vollständigkeitstest der Dateizuordnung deckt den neuen Wert ab.
- [x] `WebAudioSoundStage.ambience` auf den Schlüssel `(Fixture, Sound)` umstellen und den
  Klang aus `AmbientSound.loop()` lesen.
- [x] `1019.ogg` von https://bigsoundbank.com/UPLOAD/ogg/1019.ogg nach
  `audio-sources/ambience/bigsoundbank/` laden, Schnitt in `build_window_sounds.sh`
  ergänzen, Skript ausführen, `rain-open.wav` prüfen (mono, 44,1 kHz, 16 Bit, 30 s).
- [x] `SOURCES.txt`, `docs/design.md` (Raumklänge: Schleife „zerbrochenes Fenster“,
  Reichweite 12 m, Herkunft #1019; Trigger-Felder: offener Regen nach dem Klirren),
  `docs/levels/level-3.md` und `docs/levels/dog-test.md` nachziehen.

**Automatisierte Verifikation**:
- [x] `FixtureTest`, `ArenaTest`, `TriggerRoundTest`, `MoodTest` grün
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

**Manuelle Verifikation**:
- [ ] Testlevel „Der Hund“ (Passwort rechts, rechts, links, links): Nach dem Tresor und
  dem Klirren blendet der Regen gegen die Scheibe weich in den offenen Regen über. Er kommt
  aus Richtung des Fensters und ist deutlich lauter.
- [ ] Der offene Regen ist auch aus größerem Abstand hörbar, klingt hinter Wänden dumpf und
  überdeckt die übrigen Orientierungsklänge nicht. Sonst die Grundlautstärke in
  `SoundMix` anpassen.

### Phase 2: Ansage am zerbrochenen Fenster

Abhängigkeiten: Phase 1

Der Wisch nach oben am zerbrochenen Fenster beschreibt es, in Level 3 mit dem Hinweis auf
den Hund.

**Aufgaben**:
- [x] Test zuerst, `InspectionRoundTest` oder `TriggerRoundTest`: Vor dem Trigger liefert
  die Inspektion am Fenster `Inspection.Window(false)`, danach `Inspection.Window(true)`.
- [x] `Inspection.Window(boolean broken)`, `Round.inspectionOf` anpassen.
- [x] Test zuerst, `SpokenInspectionTest`: die vier neuen Texte für `THREE` und `DOG_TEST`
  in beiden Stimmungen. Die bisherigen Texte gelten bei `broken = false`.
  `broken = true` in `ONE` wirft.
- [x] `SpokenInspection.windowIn(level, mood, broken)` mit den Texten aus den
  Akzeptanzkriterien.
- [x] `docs/levels/level-3.md` und `docs/levels/dog-test.md` um die Texte ergänzen.

**Automatisierte Verifikation**:
- [x] `SpokenInspectionTest` und der Rundentest grün
- [x] `gradlew test`
- [x] `gradlew check -x test`

**Manuelle Verifikation**:
- [ ] Testlevel „Der Hund“: Vor dem Tresor sagt das Fenster „Ein Fenster. Es regnet
  stark.“, nach dem Klirren „Ein zerbrochenes Fenster. Der Regen prasselt herein.“
- [ ] Level 3: Nach dem Klirren sagt das Südfenster an `H` den langen Text mit „Hier ist
  der Hund durchgekommen.“

### Phase 3: Unverwundbar in Testleveln

Abhängigkeiten: keine

In allen Testleveln kostet ein Biss keine Gesundheit, im HUD steht „∞“.

**Aufgaben**:
- [x] Test zuerst, `StoryLevelTest`: `isTest()` ist genau für `SAFE_TEST`, `FIELD_TEST`,
  `OBSTACLE_TEST` und `DOG_TEST` wahr.
- [x] `StoryLevel.isTest()`.
- [x] Test zuerst, `RoundRulesTest`: `RoundRules.story(DOG_TEST).invulnerable()` ist wahr,
  `story(THREE)`, `tutorial()`, `arcade()` und `random(…)` sind es nicht.
- [x] `RoundRules.invulnerable`, `withInvulnerability()`, Setzen in `story(StoryLevel)`.
- [x] Test zuerst, `TriggerRoundTest` oder ein Bisstest im Testlevel: Nach mehreren Bissen
  ist die Gesundheit voll, die Runde endet nicht, Bissklang und `PLAYER_HURT` erklingen,
  der Gegner wird weggeschubst. Dasselbe in Level 3 senkt die Gesundheit.
- [x] `Round.suffer` beachtet `rules.invulnerable()`.
- [x] Test zuerst, `PlayerStatus` über `Round.status()`: `invulnerable` folgt der Regel.
  `SpokenStatusTest`: „Unverwundbar.“ statt der Lebenszahl.
- [x] `PlayerStatus.invulnerable`, `SpokenStatus.health`, `PageScreen` zeigt „∞“.
- [x] `docs/design.md`: Abschnitt zu den Testleveln um die Unverwundbarkeit ergänzen.

**Automatisierte Verifikation**:
- [x] `StoryLevelTest`, `RoundRulesTest`, `SpokenStatusTest` und der Bisstest grün
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

**Manuelle Verifikation**:
- [ ] Testlevel „Der Hund“: Der Hund beißt mehrmals, man hört Biss und Schmerzlaut, aber
  kein Herzpochen, und man stirbt nicht. Im HUD steht „∞“.
- [ ] Level 3: Bisse verletzen wie bisher, im HUD steht die Zahl.

## Notizen zur Umsetzung

## Verweise

- Notiz: „Zerbrochenes Fenster in Level 3 textlich und akustisch anpassen.“ (`docs/notes.txt`)
- LF-050 Trigger und Boss-Hund: `docs/agents/plans/2027-01-01-trigger-und-boss-hund.md`
- LF-029 Raumklänge: `docs/agents/plans/2026-12-27-raumklaenge-level-1.md`
- Klang: https://bigsoundbank.com/summer-rain-on-terrace-s1019.html (CC0)
