---
date: 2026-12-23T12:46:13.045659+00:00
git_commit: 7805b810d7998edb184896b328337df03b0d9a08
branch: main
story: LF-008
topic: "Musik, Optionsmenü mit Lautstärken und Informationen per Wisch nach oben"
tags: [plan, music, menu, options, settings, gesture, status, play-game, audio, speech]
status: ready
---

# PLAN: LF-008 — Musik, Optionsmenü und Wisch nach oben

Menüs und Level bekommen Musik. Das Hauptmenü bekommt rechts den Punkt „Optionen“, in dem
Musik, Sprache und Effekte lauter, leiser sowie ein- und ausgeschaltet werden. Nach oben
wischen sagt überall an, wo man gerade steht, im Spiel den Status. Grundlage sind „Musik
einbauen.“ und „Steuerung: Nach oben wischen gibt Informationen.“ in `docs/notes.txt`.

## Akzeptanzkriterien

- **Musik**
  - Vor dem ersten Tippen läuft keine Musik.
  - Hauptmenü und Optionsmenü: `startmenu` in Schleife. Beim Wechsel zwischen den beiden
    läuft das Stück ohne Neustart weiter.
  - Tutorial-Runde: `tutorial` in Schleife. Arcade-Runde: `arcade` in Schleife.
  - Tod des Spielers: `gameover` startet mit dem Todesschrei und läuft einmal durch,
    auch während der Statistik.
  - Tutorial geschafft: Die Musik verstummt bis zum nächsten Öffnen des Menüs.
  - Wechsel sind hart, ohne Überblendung.
  - Die Musik liegt als AAC unter `src/main/webapp/music/**.m4a` und wird gestreamt.
    Die WAV-Originale liegen im ignorierten Ordner `audio-sources/music/`.
- **Nach oben wischen**
  - Vor dem ersten Tippen: Die Anleitung zu VoiceOver kommt noch einmal.
  - Hauptmenü: „Hauptmenü. Arcade-Modus. Dreh dich, um zu wählen, tippe zum
    Bestätigen.“ Ohne Auswahl: „Hauptmenü. Kein Menüpunkt ausgewählt. Dreh dich zurück
    nach vorne.“
  - Optionsmenü: „Optionen.“, der ausgewählte Punkt mit Zustand und seine Bedienung.
  - Arcade: „Pistole, 12 von 15 Schuss. 2 von 3 Leben.“ Beim Nachladen: „Pistole, lädt
    nach. 2 von 3 Leben.“
  - Tutorial: zuerst die Erklärung der Gesten, dann der Status.
  - Zwischen Tod und Statistik: nichts. Nach der Statistik: die Statistik noch einmal.
  - Die Eingangsansagen von Hauptmenü und Tutorial nennen die neue Geste.
- **Optionsmenü**
  - Hauptmenü: Tutorial −15° bis +15°, Arcade +15° bis +45°, Optionen +45° bis +75°.
  - Das Öffnen der Optionen legt ein neues „vorne“ fest. Zurück −15° bis +15°, Musik
    +15° bis +45°, Sprache +45° bis +75°, Effekte +75° bis +105°. „Zurück“ ist beim
    Öffnen ausgewählt.
  - „Zurück“ stellt das alte „vorne“ des Hauptmenüs wieder her und wählt den Punkt in
    Blickrichtung, also meist „Optionen“. Angesagt wird nur „Hauptmenü.“ und der Punkt.
  - Musik und Effekte: Tippen schaltet ein und aus. Nach rechts wischen 10 Prozent
    lauter, nach links 10 Prozent leiser, von 0 bis 100.
  - „Aus“ merkt sich die Lautstärke. Wischen bei „aus“ ändert den Wert und sagt ihn an,
    schaltet aber nicht ein.
  - Sprache: Tippen sagt „Die Sprache lässt sich nicht ausschalten.“ Lautstärke 20 bis
    100 Prozent.
  - Hörproben: Musik durch die laufende Menümusik. Sprache durch die Ansage des neuen
    Werts in der neuen Lautstärke. Effekte durch den Pistolenschuss in der neuen
    Lautstärke, auch wenn die Effekte aus sind. Ein laufender Probeschuss bricht ab.
  - Am Rand: „100 Prozent, lauter geht nicht.“ bzw. „… leiser geht nicht.“
  - Startwerte: Musik an, 50 Prozent. Sprache 100 Prozent. Effekte an, 100 Prozent.
  - Die Einstellungen bleiben über einen Neustart hinweg erhalten.

## Wesentliche Entscheidungen und Abwägungen

1. **Musikformat:** AAC mit 128 kbit/s, gestreamt über ein einziges `<audio>`-Element,
   das über `MediaElementAudioSourceNode` und einen `GainNode` im gemeinsamen
   `AudioContext` läuft.
   - Warum: rund 5 MB statt 56 MB, kaum Arbeitsspeicher. Auf iOS ist
     `HTMLMediaElement.volume` nicht setzbar, Lautstärke geht nur über Web Audio. AAC
     spielen Safari, Chrome und Firefox auf Android.
   - Auswirkung: Beim Neustart einer Schleife ist eine minimale Lücke möglich. Ein
     einziges Element, dessen `src` wechselt, bleibt nach dem ersten Abspielen im Tippen
     freigegeben, auch wenn `gameover` später aus dem Frame-Takt startet.
2. **Eigener Port `MusicPlayer`** neben `SoundStage`.
   - Warum: Dauermusik ist etwas anderes als räumliche Einzelgeräusche.
   - Auswirkung: Ein zweiter Audio-Adapter teilt sich den `AudioContext` über eine
     neue Klasse `SharedAudioContext`.
3. **Allgemeines Drehmenü `DialMenu<I>`** ersetzt `MainMenu`.
   - Warum: Haupt- und Optionsmenü verhalten sich gleich.
   - Auswirkung: `MainMenu`, `MenuItem` und `MainMenuTest` werden umgebaut.
4. **Lautstärke-Regeln in der Domäne:** `Volume`, `ChannelSetting`, `AudioSettings`,
   gespeichert über den Port `SettingsStore` und `localStorage`.
   - Warum: Untergrenze und „Sprache nicht abschaltbar“ sind Fachlichkeit.
   - Auswirkung: Reine Unit-Tests, In-Memory-Fake für den Speicher.
5. **Gesundheit nur auf Anfrage:** Die Notiz „Keine Ansage der verbleibenden Bisse“
   meint ungefragte Ansagen. Auf Wisch nach oben wird die Gesundheit genannt.
   - Auswirkung: Die Auslegung steht in `docs/design.md`, `docs/notes.txt` bleibt
     unverändert.

## Ausgangslage

```
Spiel starten ──► AWAITING_MENU ──Tippen──► IN_MENU ──Tippen──► IN_ROUND
                       ▲                                             │
                       └──────────── Statistik angesagt ◄────────────┘
```

- `MainMenu` wählt über die Ordinalzahl von `MenuItem` (Tutorial 0°, Arcade 30°).
- `GestureRecognizer.swipeDirection` verwirft Wischen nach oben (Test
  `rejects_swipe_up`).
- `WebAudioSoundStage` lädt alle Effekte als Puffer, ohne Gesamtlautstärke. Den
  `AudioContext` legt sie selbst an.
- Magazin (`Firearm.roundsInMagazine`) und Gesundheit (`Round.health`) sind privat.
- `LurkingFear` baut den `Speaker` als Lambda aus Bildschirm und Sprachausgabe.

## Zielbild

```
Spiel starten ──► AWAITING_MENU ──Tippen──► IN_MENU ◄──Zurück── IN_OPTIONS
                       ▲                      │  └──Optionen──►     │
                       │                      Tippen                │
                       │                      ▼                     │
                       └──── Statistik ◄── IN_ROUND           Musik: MENU
Musik:  keine / GAME_OVER / still     MENU       TUTORIAL|ARCADE
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `DialMenu.java` - neu, generisch über die Punkte, ersetzt `MainMenu.java`
  - `MenuChange.java` - wird generisch: `Selected<I>(I item)`, `Unselected<I>()`
  - `MainMenuItem.java` - neu, ersetzt `MenuItem.java`: `TUTORIAL`, `ARCADE`, `OPTIONS`
  - `OptionsItem.java` - neu: `BACK`, `MUSIC`, `SPEECH`, `EFFECTS`
  - `Gesture.java` - `SWIPE_UP`
  - `GestureRecognizer.java` - erkennt `SWIPE_UP`
  - `Music.java`, `MusicPlayer.java` - neu
  - `Volume.java`, `ChannelSetting.java`, `AudioChannel.java`, `AudioSettings.java`,
    `SettingsStore.java` - neu
  - `WeaponStatus.java`, `PlayerStatus.java` - neu
  - `Firearm`, `Arsenal`, `Round`, `PlayerHealth` - lesende Methoden für den Status
  - `Speaker`, `SoundStage` - `adjust(Volume)`, `SoundStage.preview(Sound, Volume)`
- `src/main/java/lurkingfear/game/application`
  - `PlayGame.java` - Musik, Phase `IN_OPTIONS`, Wisch nach oben
  - `SpokenStatus.java`, `SpokenOptions.java` - neu, Ansagetexte
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/SharedAudioContext.java` - neu, aus `WebAudioSoundStage.context()` gelöst
  - `audio/MediaElementMusicPlayer.java`, `audio/MusicFiles.java` - neu
  - `audio/WebAudioSoundStage.java` - Effekt-`GainNode`, `adjust`, `preview`
  - `speech/SpeechSynthesisSpeaker.java` - `utterance.volume`
  - `settings/LocalStorageSettingsStore.java`, `settings/AudioSettingsFormat.java` - neu
  - `page/ShownAndSpokenSpeaker.java` - neu, ersetzt das Lambda in `LurkingFear`
  - `LurkingFear.java` - verdrahtet Musik und Einstellungen
- `src/test/java/lurkingfear/game/application`
  - `RecordingMusicPlayer.java`, `InMemorySettingsStore.java` - neue Fakes
  - `RecordingSpeaker`, `RecordingSoundStage` - zeichnen `adjust` und `preview` auf

## Logging und Beobachtbarkeit

- Fehlt eine Musikdatei oder lässt sie sich nicht abspielen, meldet der Player das wie
  fehlende Effekte über `FailureReport`: „Musik fehlt: levels/arcade.m4a“.

## Umsetzung

### Phase 1: Musik

Abhängigkeiten: keine

Die vier Stücke laufen in den festgelegten Situationen, vorerst mit fester Lautstärke
50 Prozent.

**Aufgaben**:
- [x] Nach Rückfrage ffmpeg installieren: `scoop install ffmpeg`.
- [x] `audio-sources/` in `.gitignore` eintragen (`/audio-sources/`).
- [x] Die vier WAV-Dateien nach `audio-sources/music/menus/` und
      `audio-sources/music/levels/` verschieben.
- [x] Umwandeln, je Datei:
      `ffmpeg -i audio-sources/music/levels/arcade.wav -c:a aac -b:a 128k src/main/webapp/music/levels/arcade.m4a`
      Ergebnis: `music/menus/startmenu.m4a`, `music/menus/gameover.m4a`,
      `music/levels/tutorial.m4a`, `music/levels/arcade.m4a`.
- [x] `domain/Music.java`: `MENU`, `TUTORIAL`, `ARCADE`, `GAME_OVER` mit `loops()`;
      nur `GAME_OVER` läuft nicht in Schleife.
- [x] `domain/MusicPlayer.java`: `play(Music music)`, `stop()`. Ein `play` mit dem
      laufenden Stück lässt es weiterlaufen.
- [x] `domain/Round`: `ending()` lesend, damit `PlayGame` Tod und geschafftes Tutorial
      unterscheidet.
- [x] `application/PlayGame`: Konstruktor nimmt `MusicPlayer`.
      - Menü öffnen: `play(MENU)`.
      - Runde starten: `play(TUTORIAL)` bzw. `play(ARCADE)`.
      - In `advanceRound`: Wird die Runde in diesem Frame vorbei, bei `PLAYER_KILLED`
        `play(GAME_OVER)`, bei `CLEARED` `stop()`.
- [x] Test-Fake `application/RecordingMusicPlayer` zeichnet die Aufrufe auf.
- [x] `infrastructure/audio/SharedAudioContext`: übernimmt `context()` samt
      `AudioSession.mixWithSpeech()` und `resume()` aus `WebAudioSoundStage`. Beide
      Audio-Adapter bekommen ihn im Konstruktor.
- [x] `infrastructure/audio/MusicFiles`: `Music` auf `music/menus/startmenu.m4a` usw.
- [x] `infrastructure/audio/MediaElementMusicPlayer`:
      - ein `Audio`-Element, einmal über `createMediaElementSource` an einen `GainNode`
        (0,5) und die Ausgabe gehängt
      - `play`: bei anderem Stück `src` und `loop` setzen, `currentTime = 0`, `play()`
      - `stop`: `pause()`
      - Fehler beim Laden oder ein abgelehntes `play()`-Promise gehen an `onMissing`
- [x] `LurkingFear`: Player bauen und an `PlayGame` geben.
- [x] `docs/design.md`: Abschnitt „Musik“ mit Zuordnung, Format, Streaming und dem
      Grund für den `GainNode` (iOS).

**Automatisierte Verifikation**:
- [x] `PlayGameTest`: Vor dem ersten Tippen wird keine Musik gespielt.
- [x] `PlayGameTest`: Menü öffnen spielt `MENU`.
- [x] `PlayGameTest`: Tutorial bzw. Arcade starten spielt `TUTORIAL` bzw. `ARCADE`.
- [x] `PlayGameTest`: Der dritte Biss spielt `GAME_OVER` genau einmal.
- [x] `PlayGameTest`: Das geschaffte Tutorial stoppt die Musik.
- [x] `MusicTest`: Nur `GAME_OVER` läuft nicht in Schleife.
- [x] `git check-ignore audio-sources/music/levels/arcade.wav` meldet die Datei.
- [x] Die vier `.m4a`-Dateien liegen unter `src/main/webapp/music/` und
      `build/site/music/`. Unter `src/main/webapp` liegt keine `.wav` mehr in `music/`.
- [x] `gradlew build` läuft grün.

**Manuelle Verifikation**:
- [x] iPhone: Nach dem Tippen ins Menü läuft die Menümusik, zusammen mit Sprache und
      Effekten.
- [x] iPhone: Tutorial und Arcade spielen ihre Musik. Der Wechsel ist sofort.
- [x] iPhone: Beim Tod startet `gameover` hörbar, obwohl kein Tippen vorausging.
- [x] iPhone: Die Lücke beim Neustart der 4-s-Menüschleife stört nicht.
- [x] iPhone: Die Zombies bleiben bei 50 Prozent Musik gut ortbar.

### Phase 2: Nach oben wischen

Abhängigkeiten: keine

Der Wisch nach oben wiederholt in jeder Lage die passende Information, im Spiel den
Status.

**Aufgaben**:
- [x] `domain/Gesture`: `SWIPE_UP`.
- [x] `domain/GestureRecognizer.swipeDirection`: Ist die senkrechte Achse dominant und
      die Bewegung nach oben, ergibt das `SWIPE_UP`.
- [x] `domain/Firearm`: `roundsInMagazine(Moment now)` und `isReloading(Moment now)`,
      beide schließen ein fälliges Nachladen vorher ab.
- [x] `domain/WeaponStatus`: Record aus `WeaponKind kind`, `int roundsInMagazine`,
      `boolean reloading`.
- [x] `domain/Arsenal.status(Moment now)` liefert den `WeaponStatus` der gezogenen Waffe.
- [x] `domain/PlayerHealth.maximum()` liefert 3.
- [x] `domain/PlayerStatus`: Record aus `WeaponStatus weapon`, `PlayerHealth health`.
      `Round.status(Moment now)` liefert ihn.
- [x] `application/SpokenStatus.of(PlayerStatus)`:
      „Pistole, 12 von 15 Schuss. 2 von 3 Leben.“ bzw.
      „Schrotflinte, lädt nach. 2 von 3 Leben.“
- [x] `application/PlayGame`:
      - Ein Feld `awaitingInformation` merkt die VoiceOver-Anleitung bzw. nach der Runde
        die Statistik.
      - Ein Feld merkt das laufende Level (`TUTORIAL` oder `ARCADE`).
      - `SWIPE_UP` je Phase:
        - `AWAITING_MENU` sagt `awaitingInformation`.
        - `IN_MENU` sagt die Menüansage aus den Akzeptanzkriterien.
        - `IN_ROUND` bei laufender Runde: Status, im Tutorial nach der
          Gesten-Erklärung. Bei beendeter Runde nichts.
- [x] `PlayGame`: `MENU_INTRODUCTION` wird „Hauptmenü. Dreh dich, um zu wählen, tippe
      zum Bestätigen, nach oben wischen wiederholt. “ `ROUND_STARTED` endet auf „…
      nach links wischen wechselt die Waffe, nach oben wischen sagt den Status an.“
- [x] `docs/design.md`: Abschnitt „Informationen per Wisch nach oben“, samt Auslegung
      der Gesundheitsansage (Entscheidung 5).
- [x] `docs/design.md`, Abschnitt M5: Wisch nach oben als sechste Geste ergänzen.

**Automatisierte Verifikation**:
- [x] `GestureRecognizerTest`: `rejects_swipe_up` wird `recognizes_swipe_up`. Ein
      leicht schräger Wisch nach oben zählt ebenfalls als `SWIPE_UP`.
- [x] `FirearmTest`: Patronenzahl nach Schüssen. „Lädt nach“ während des Nachladens,
      danach volles Magazin.
- [x] `ArsenalTest`: Der Status zeigt die gezogene Waffe, auch direkt nach einem Wechsel.
- [x] `RoundTest`: Der Status zeigt die Gesundheit nach einem Biss.
- [x] `SpokenStatusTest`: Beide Formulierungen aus den Akzeptanzkriterien.
- [x] `PlayGameTest`: Wisch nach oben vor dem ersten Tippen wiederholt die Anleitung.
- [x] `PlayGameTest`: Im Hauptmenü mit und ohne Auswahl.
- [x] `PlayGameTest`: Im Tutorial Erklärung plus Status, in Arcade nur der Status.
- [x] `PlayGameTest`: Zwischen Tod und Statistik keine Ansage, danach die Statistik
      erneut.
- [x] `gradlew build` läuft grün.

**Manuelle Verifikation**:
- [x] iPhone: Nach oben wischen wird zuverlässig erkannt und nie mit dem Schuss nach
      unten verwechselt.
- [x] iPhone: Die Statusansage stimmt nach Schüssen, beim Nachladen und nach einem Biss.

### Phase 3: Optionsmenü mit Lautstärken

Abhängigkeiten: Phase 1 (Musik), Phase 2 (Wisch nach oben)

Im Optionsmenü werden Musik, Sprache und Effekte eingestellt. Die Einstellungen wirken
sofort und bleiben gespeichert.

**Aufgaben**:
- [x] `domain/DialMenu<I>`:
      - Konstruktor mit `List<I> items`. Der Punkt mit Index `n` liegt bei `n · 30°`.
      - `open()` wählt den ersten Punkt.
      - `resumeAt(Heading heading)` leert die Auswahl und wählt den Punkt in
        Blickrichtung.
      - `selected()` und `turnTo(Heading)` wie bisher.
      - `ITEM_WIDTH` und `HOLD_MARGIN` unverändert.
- [x] `domain/MenuChange<I>` generisch machen. `MainMenu`, `MenuItem` und
      `MainMenuTest` entfallen zugunsten von `DialMenu`, `MainMenuItem` und
      `DialMenuTest`.
- [x] `domain/MainMenuItem` (`TUTORIAL`, `ARCADE`, `OPTIONS`) und `domain/OptionsItem`
      (`BACK`, `MUSIC`, `SPEECH`, `EFFECTS`).
- [x] `domain/Volume`:
      - Record `int percent`, 0 bis 100 in Zehnerschritten, sonst
        `IllegalArgumentException`
      - `louder()`, `quieter(Volume floor)`, `isMaximum()`, `isAtLeast(Volume)`
      - `fraction()` liefert 0,0 bis 1,0
      - Konstanten `SILENT` und `FULL`
- [x] `domain/ChannelSetting`: Record `boolean on`, `Volume level`, mit `toggled()`,
      `louder()`, `quieter(Volume floor)` und `effective()` (aus: `SILENT`).
- [x] `domain/AudioChannel`: `MUSIC`, `SPEECH`, `EFFECTS`.
- [x] `domain/AudioSettings`: Record aus `music`, `speech`, `effects`.
      - `defaults()`: Musik an mit 50, Sprache an mit 100, Effekte an mit 100.
      - `canSwitchOff(channel)`: falsch für `SPEECH`. Dann wirft `toggled(channel)`.
      - `louder(channel)` und `quieter(channel)` mit Untergrenze 20 für `SPEECH`,
        sonst 0.
      - `settingOf(channel)`.
- [x] `domain/SettingsStore`: `Optional<AudioSettings> load()`,
      `void save(AudioSettings settings)`.
- [x] Ports: `Speaker.adjust(Volume)`, `SoundStage.adjust(Volume)`,
      `SoundStage.preview(Sound, Volume)` (bricht die vorige Probe ab),
      `MusicPlayer.adjust(Volume)`.
- [x] `application/SpokenOptions`:
      - Namen „Zurück“, „Musik“, „Sprache“, „Effekte“
      - Zustand „Musik an, 50 Prozent.“, „Sprache 100 Prozent.“
      - Bedienhinweise je Punkt
      - Randansagen „… lauter geht nicht.“ / „… leiser geht nicht.“
      - „Die Sprache lässt sich nicht ausschalten.“
- [x] `application/PlayGame`, Konstruktor: Er nimmt `SettingsStore`. `begin()` lädt die
      Einstellungen, sonst `defaults()`, und wendet sie auf alle drei Ports an.
- [x] `application/PlayGame`, Optionsmenü öffnen: Phase `IN_OPTIONS`. Das Öffnen merkt
      das Hauptmenü-„vorne“ und legt ein neues fest. Angesagt wird: „Optionen. Dreh
      dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt. Zurück.“
      Die Musik `MENU` läuft weiter.
- [x] `application/PlayGame`, Auswahl: Name und Zustand werden angesagt. Der
      Bedienhinweis kommt bei der ersten Auswahl eines Punkts je Besuch im Optionsmenü
      und bei jedem Wisch nach oben.
- [x] `application/PlayGame`, Tippen:
      - „Zurück“ stellt das alte „vorne“ wieder her, `mainMenu.resumeAt(…)`, und sagt
        „Hauptmenü.“ samt Punkt an.
      - Musik und Effekte schalten um.
      - Sprache sagt den Hinweis.
      - Ohne Auswahl der bekannte Hinweis.
- [x] `application/PlayGame`, Wischen nach links und rechts: Es ändert den Kanal und
      sagt den neuen Zustand an. Bei Effekten folgt `preview(PISTOL_SHOT, neuer Wert)`.
      Am Rand kommt die Randansage. Auf „Zurück“ und im Hauptmenü bewirkt Wischen
      nichts.
- [x] `application/PlayGame`, nach jeder Änderung: Ports nachstellen
      (`effective()`) und `settingsStore.save(…)`.
- [x] Test-Fakes: `application/InMemorySettingsStore`. `RecordingSpeaker`,
      `RecordingSoundStage` und `RecordingMusicPlayer` zeichnen `adjust` und `preview`
      auf.
- [x] `infrastructure/audio/WebAudioSoundStage`:
      - ein Effekt-`GainNode`, über den Ziel und Panner laufen
      - `adjust` setzt seinen Wert
      - `preview` spielt mittig über einen eigenen Gain mit dem übergebenen Wert, am
        Effekt-Regler vorbei, und stoppt die vorige Probe
- [x] `infrastructure/audio/MediaElementMusicPlayer.adjust` setzt den Gain.
- [x] `infrastructure/speech/SpeechSynthesisSpeaker`: Er merkt den Wert und setzt
      `utterance.volume` vor `speak()`.
- [x] `infrastructure/page/ShownAndSpokenSpeaker`: zeigt an und spricht, `adjust` geht
      an die Sprachausgabe. Er ersetzt das Lambda in `LurkingFear`.
- [x] `infrastructure/settings/AudioSettingsFormat`: wandelt in einen Text wie
      `music=on:50;speech=100;effects=on:100` und zurück. Ungültiges ergibt
      `Optional.empty()`.
- [x] `infrastructure/settings/LocalStorageSettingsStore`: speichert unter dem
      Schlüssel `lurking-fear.audio-settings`.
- [x] `LurkingFear`: `LocalStorageSettingsStore` verdrahten.
- [x] `docs/design.md`:
      - Abschnitt „Optionen“ mit Bereichen, Bedienung, Startwerten und Speicherung
      - Hauptmenü-Bereiche um „Optionen“ ergänzen
      - Hinweis auf das Absenken von Tönen während der Sprache auf iOS
        (WebKit-Bug 278598)
- [x] `docs/notes.txt`: „Musik einbauen.“ und „Steuerung: Nach oben wischen gibt
      Informationen.“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `DialMenuTest`: Die bisherigen Fälle aus `MainMenuTest` gelten für beliebige
      Punkte, ebenso `resumeAt`.
- [x] `VolumeTest`: Grenzen, Zehnerschritte, `louder` bei 100 und `quieter` an der
      Untergrenze bleiben stehen.
- [x] `ChannelSettingTest`: Aus und wieder an stellt die Lautstärke her. Wischen bei
      „aus“ ändert den Wert, schaltet aber nicht ein.
- [x] `AudioSettingsTest`: Startwerte. Sprache nicht abschaltbar, Untergrenze 20.
- [x] `PlayGameTest`: Optionen öffnen, „Zurück“ zeigt im Hauptmenü wieder „Optionen“.
      Die Musik startet dabei nicht neu.
- [x] `PlayGameTest`: Musik lauter und leiser stellt `MusicPlayer.adjust` nach und
      speichert.
- [x] `PlayGameTest`: Effekte leiser spielt die Probe mit dem neuen Wert, auch bei
      „aus“.
- [x] `PlayGameTest`: Sprache leiser stoppt bei 20, Tippen auf Sprache sagt den
      Hinweis.
- [x] `PlayGameTest`: Gespeicherte Einstellungen wirken beim `begin()`.
- [x] `PlayGameTest`: Wisch nach oben im Optionsmenü nennt Punkt, Zustand und Hinweis.
- [x] `AudioSettingsFormatTest`: Hin- und Rückweg. Ungültige Texte ergeben `empty`.
- [x] `ArchitectureTest` und `gradlew build` laufen grün.

**Manuelle Verifikation**:
- [x] iPhone: Optionen rechts neben Arcade finden, öffnen, mit „Zurück“ wieder auf
      „Optionen“ landen.
- [x] iPhone: Die Musiklautstärke ändert sich hörbar in Zehnerschritten. Aus und an
      funktioniert.
- [x] iPhone: Die Sprachlautstärke ändert sich hörbar (`utterance.volume` auf iOS).
- [x] iPhone: Der Probeschuss der Effekte erklingt in der neuen Lautstärke, schnelles
      Wischen überlagert nichts.
- [x] iPhone: Nach Neuladen der Seite gelten die eingestellten Werte.

## Notizen zur Umsetzung

- ffmpeg 9.1 über scoop installiert. Die `.m4a`-Dateien sind zusammen rund 5,2 MB groß.
- Ein abgelehntes `play()` meldet „Musik blockiert: …“ statt „Musik fehlt: …“. Ein
  `AbortError` beim schnellen Wechsel der Stücke wird nicht gemeldet.
- Neues `domain/Level` (`TUTORIAL`, `ARCADE`) für das laufende Level, weil
  `MainMenuItem` auch `OPTIONS` enthält.
- Die Optionen liegen in `application/OptionsScreen`, damit `PlayGame` nur die Phasen
  steuert. Gemeinsame Menütexte stehen in `application/SpokenMenu`.
- `Volume.isMaximum()` und `isAtLeast()` entfallen: Den Rand erkennt `OptionsScreen`
  daran, dass sich die Einstellung nicht ändert.
- Der Probeschuss der Effekte erklingt auch am Rand, damit man die Grenze hört.
- „Zurück“ spielt wie jede Bestätigung den Bestätigungston.
- Bedienhinweise: „Tippe zum Ein- und Ausschalten. Wische nach rechts für lauter, nach
  links für leiser.“, bei Sprache nur der zweite Satz, bei Zurück „Tippe, um zum
  Hauptmenü zurückzukehren.“
- Manuelle Prüfung am 2026-12-23: Der gestreamte Menü-Loop ruckelte beim Neustart.
  Die Menümusik liegt deshalb als `music/menus/startmenu.wav` vor und läuft als
  dekodierter Puffer mit `loop`. Der Player heißt jetzt `WebAudioMusicPlayer`, das
  Laden von Dateien teilt er mit `WebAudioSoundStage` über `AudioFiles`.
- Die Erklärung im Tutorial beim Wisch nach oben lässt „Vor dir steht ein Zombie.“ weg,
  weil das nach einem Abschuss nicht mehr stimmt.

## Verweise

- `docs/notes.txt`: „Musik einbauen.“, „Steuerung: Nach oben wischen gibt
  Informationen.“, „Gesundheit des Spielers akustisch darstellen“
- `docs/agents/plans/2026-12-23-hauptmenue.md` (LF-005), Drehmenü und Haltezuschlag
- `docs/design.md`, Abschnitte M2 (Audio-Session `ambient`), M5, Hauptmenü
- https://caniuse.com/mdn-api_speechsynthesisutterance_volume
- https://developer.mozilla.org/en-US/docs/Web/API/SpeechSynthesisUtterance/volume
- https://bugs.webkit.org/show_bug.cgi?id=278598
