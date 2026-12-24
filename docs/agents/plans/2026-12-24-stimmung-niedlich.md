---
date: 2026-12-24T11:01:04+00:00
git_commit: cc270b6bab97ca4fd1df0c6d9856e16f5e2711c7
branch: main
story: LF-020
topic: "Stimmung: niedlicher Klangmodus"
tags: [plan, options, settings, sound, music]
status: ready
---

# PLAN: LF-020 — Stimmung: niedlicher Klangmodus

Die Optionen bekommen ganz rechts den Punkt „Stimmung“ mit den Zuständen „gruselig“ und
„niedlich“. Im niedlichen Modus ändern sich nur Klänge und Musik: Aus Zombies werden
hörbar Einhörner, aus Schüssen Feenstaub, und jede Musik wird durch ein und dasselbe
niedliche Stück ersetzt. Ansagen, Vibration und Spielregeln bleiben unverändert. Damit
ist der TODO-Punkt „Niedlichkeitsmodus“ aus `docs/notes.txt` erledigt.

## Akzeptanzkriterien

**Menüpunkt**
- In den Optionen liegt ganz rechts der Punkt „Stimmung“: auf Android hinter
  „Vibration“ (+195° bis +225°), auf dem iPhone hinter „Zielhilfe“ (+165° bis +195°).
- Die Auswahl sagt „Stimmung gruselig.“ bzw. „Stimmung niedlich.“ an. Bei der ersten
  Auswahl je Besuch und bei jedem Wisch nach oben folgt der Hinweis „Tippe zum
  Umschalten. Wische nach links für niedlich, nach rechts für gruselig.“
- Tippen schaltet zwischen beiden Zuständen um. Wischen nach links stellt „niedlich“
  ein, Wischen nach rechts „gruselig“.
- Wischen zum schon geltenden Zustand sagt „Stimmung niedlich, niedlicher geht nicht.“
  bzw. „Stimmung gruselig, gruseliger geht nicht.“ und ändert nichts, also auch keine
  Klangprobe und kein Musikwechsel.

**Speichern und Umschalten**
- Die Stimmung wird gespeichert. Gespeicherte Einstellungen ohne Stimmung starten mit
  „gruselig“, ebenso der erste Start.
- Nach jedem Umschalten wechselt die laufende Musik sofort in die neue Stimmung und
  beginnt von vorn. Aus der Pause bleibt sie dabei gedämpft. Danach erklingt mittig eine
  Klangprobe (bei „niedlich“ ein Wiehern, bei „gruselig“ ein Stöhnen), dann die Ansage.

**Musik im niedlichen Modus**
- Menü, Optionen, Highscore, Tutorial und Arcade spielen ein und dasselbe niedliche
  Stück in Schleife.
- Zwischen Hauptmenü, Optionen und Highscore läuft es ohne Neustart weiter. Bei jedem
  Wechsel zwischen Menü, Tutorial und Arcade beginnt es von vorn.
- Beim Tod des Spielers verstummt die Musik, es gibt kein Game-over-Stück. Nach dem
  geschafften Tutorial verstummt sie wie bisher.

**Klänge im niedlichen Modus**
- Ersetzt werden:
  - Schlurfen 1 und 2 → Pferdehufe auf weichem Boden, zwei Varianten
  - Stöhnen 1 bis 4 → Wiehern, vier Varianten
  - Pistolenschuss → kurzes, helles Feenstaub-Glitzern
  - Schrotflintenschuss → größerer, vollerer Glitzerstoß
  - Kopfschuss/Krit → Kinderjubel mit Klatschen
  - Körpertreffer → weiches „Plopp“ wie Kissen oder Seifenblase
  - Wandeinschlag → helles Glöckchen-„Pling“, klar vom Körpertreffer unterscheidbar
  - Zombie-Tod → zufriedenes Schnauben mit kurzem Glitzer-Tusch
  - Biss → Kussschmatzer
  - Spieler verletzt → kurzes Kichern
  - Spielertod → enttäuschtes „Ooooh“ einer Kindergruppe
  - Leeres Magazin (beide Waffen) → Quietscheentchen
  - Magazin raus (beide Waffen) → Korken ploppt aus einem Fläschchen
  - Magazin rein (beide Waffen) → Korken wird aufgesetzt
  - Wechsel zur Pistole → kurzes Sandbeutel-Rascheln
  - Wechsel zur Schrotflinte → längeres, schwereres Beutel-Rascheln
- Unverändert bleiben: Menüklänge (Auswahl, Abwahl, Bestätigung), Aufschlag, Schubsen,
  Herzschlag, Zielhilfe an und aus.
- Die Probe beim Ändern der Effektlautstärke spielt in der niedlichen Stimmung den
  Feenstaub.
- Vibrationen und Ansagen bleiben in beiden Stimmungen gleich (die Sprache sagt weiter
  „Zombie“).
- Alle neuen Dateien stehen unter CC0 oder sind selbst erzeugt. Herkunft und
  Bearbeitung stehen in `docs/design.md`.

## Wesentliche Entscheidungen und Abwägungen

1. **Name „Stimmung“:** Zustände „gruselig“ und „niedlich“, Tippen schaltet um, Wischen
   links = niedlich, rechts = gruselig.
   - Warum: kurz, beide Zustände gleichwertig, passt zum Wischen in zwei Richtungen.
   - Auswirkung: `OptionsItem.MOOD`, Texte in `SpokenOptions`.
2. **Fachbegriff `Mood`:** Enum `Mood { SCARY, CUTE }` in `domain`, neues Feld in
   `GameSettings`, gespeichert als `mood=scary|cute`.
   - Warum: Es ist eine Einstellung wie Zielhilfe oder Vibration.
   - Auswirkung: `SettingsFormat` liest ein fehlendes Feld als `scary`.
3. **Die Domäne kennt die niedlichen Klänge:** `Sound` bekommt eigene Werte für jeden
   Ersatzklang. `Mood.voiceOf(Sound)` bildet ab, welcher Klang in der Stimmung
   erklingt.
   - Warum: Die Zuordnung ist eine fachliche Regel und in `domain` ohne Fakes testbar.
     `SoundFiles` und `SoundMix` bleiben reine Tabellen.
   - Auswirkung: `FeltSoundStage` übersetzt vor dem Abspielen, die Vibration richtet
     sich weiter nach dem ursprünglichen Klang. Beim Start werden die Klänge beider
     Stimmungen vorgeladen, das sind 20 Dateien mehr.
4. **Musik über `MoodMusic` in `application`:** `Music` bekommt den Wert `CUTE`.
   `MoodMusic` implementiert `MusicPlayer`, umhüllt den echten Spieler, merkt sich das
   angeforderte Stück und setzt die Regeln um: neues angefordertes Stück → im niedlichen
   Modus `stop()` und `play(CUTE)`, gleiches Stück → nichts, `GAME_OVER` → `stop()`,
   Stimmungswechsel → aktuelles Stück in neuer Stimmung neu starten.
   - Warum: `PlayGame` ruft weiter nur `play(Music.MENU)` usw., und die Regeln sind mit
     `RecordingMusicPlayer` testbar.
   - Auswirkung: `WebAudioMusicPlayer` bleibt unverändert, `MusicFiles` bekommt eine
     Zeile. Das Stück wird als `.m4a` gestreamt wie die Level-Musik. Die Dämpfung der
     Pause bleibt erhalten, weil `stop()` den Zustand `muffled` nicht zurücksetzt.
5. **Klangbeschaffung:** Der Agent sucht CC0-Klänge (Kenney, Freesound mit Filter
   CC0), wandelt sie mit `ffmpeg` in Mono-WAV mit 44,1 kHz, kürzt sie und gleicht die
   Lautheit an. Findet sich für einen Klang nichts Passendes unter CC0, wird er mit
   Python/numpy synthetisiert (wie `heartbeat.wav`). Originale liegen im ignorierten
   Ordner `audio-sources/cute/`.
   - Warum: Der Nutzer hört ab und entscheidet, die Arbeit liegt nicht bei ihm.
   - Auswirkung: Der Agent kann nicht selbst hören. Mehrere Abhörrunden sind
     eingeplant, Rückmeldungen kommen in die Notizen zur Umsetzung.
6. **Wischen zum geltenden Zustand:** Ansage „… niedlicher/gruseliger geht nicht.“
   statt Stille.
   - Warum: Gleich wie bei den Grenzen von Lautstärke und Tempo.

## Ausgangslage

```
Round, Zombie, WeaponKind ─► FeltSoundStage ─► WebAudioSoundStage ─► SoundFiles: Sound → Datei
                             (Vibration)
PlayGame ──────────────────────────────────► WebAudioMusicPlayer ─► MusicFiles: Music → Datei
OptionsScreen ─► GameSettings ─► SettingsStore ─► SettingsFormat (LocalStorage)
```

- `Sound` (`domain/Sound.java`) hat 31 Werte, `Music` (`domain/Music.java`) 4 Stücke.
- `WebAudioSoundStage.wakeAndLoad` lädt alle `Sound.values()` vor und meldet fehlende
  Dateien mit „Geräusch fehlt: …“.
- `WebAudioMusicPlayer.play` überspringt das gerade laufende Stück, `stop()` leert
  `current`. Der Zustand `muffled` ist davon unabhängig.
- `PlayGame` ruft `music.play(Music.MENU)` beim Öffnen des Hauptmenüs (`:323`),
  `play(musicOf(level))` beim Rundenstart (`:383`), `play(GAME_OVER)` beim Tod und
  `stop()` nach dem geschafften Tutorial (`:417`).
- `OptionsScreen.applySettings` (`:216`) überträgt Einstellungen auf Sprecher, Bühne
  und Musik. `restoreSettings` ruft es beim Start auf.
- `OptionsScreen.respondTo` (`:96`) leitet Wischen nach rechts/links an `raise`/`lower`
  weiter, die heute nur Tempo und Lautstärken kennen.

## Zielbild

```
Round, Zombie, WeaponKind ─► FeltSoundStage ──────────────► WebAudioSoundStage
                             Vibration nach Original-Klang
                             Mood.voiceOf(sound) ──► gespielter Klang

PlayGame ─► MoodMusic ─► WebAudioMusicPlayer
            angefordertes Stück + Mood ──► CUTE / Original / Stille

OptionsScreen ─► GameSettings(audio, vibration, aimAssist, mood)
              └► applySettings: stage.tune(mood), music.tune(mood)
```

Optionen von links nach rechts (Android):

```
Zurück │ Sprechtempo │ Sprachlautstärke │ Effektlautstärke │ Musiklautstärke │ Zielhilfe │ Vibration │ Stimmung
  0°       30°             60°                90°               120°            150°        180°       210°
```

Auf dem iPhone fehlt „Vibration“, „Stimmung“ liegt dann bei 180°. Die Winkel ergeben
sich aus `DialMenu`, sie werden nicht eigens programmiert. Weil `DialMenu` den
kürzesten Winkelabstand misst, erreicht man 210° auf Android auch mit einer Drehung um
150° nach links; mit „Zurück“ (−15° bis +15°) überschneidet sich das nicht.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Mood.java` - neu: Enum `SCARY`, `CUTE`, `voiceOf(Sound)`, `toggled()`,
    `sample()` (Wiehern bzw. Stöhnen für die Klangprobe)
  - `GameSettings.java` - Feld `mood`, `withMood(Mood)`, Standard `SCARY`
  - `OptionsItem.java` - `MOOD` hinter `VIBRATION`, `channel()` liefert leer
  - `Sound.java` - neue Werte für die Ersatzklänge
  - `Music.java` - neuer Wert `CUTE`, `loops()` gilt auch für ihn
- `src/main/java/lurkingfear/game/application`
  - `MoodMusic.java` - neu: `MusicPlayer`-Hülle mit `tune(Mood)`
  - `FeltSoundStage.java` - `tune(Mood)`, übersetzt in `play` und `preview`
  - `OptionsScreen.java` - Tippen und Wischen für `MOOD`, Klangprobe, `applySettings`
    stimmt Bühne und Musik ein, Typ des Musikfelds `MoodMusic`
  - `SpokenOptions.java` - Name, Zustand, Hinweis und Grenzsätze für `MOOD`
  - `PlayGame.java` - umhüllt den `MusicPlayer` mit `MoodMusic` und reicht ihn an
    `OptionsScreen` weiter
- `src/main/java/lurkingfear/game/infrastructure`
  - `settings/SettingsFormat.java` - Feld `mood=scary|cute`, fehlend = `scary`
  - `audio/SoundFiles.java` - Dateien unter `cute/…`
  - `audio/SoundMix.java` - Lautstärkefaktoren der neuen Klänge, wo nötig
  - `audio/MusicFiles.java` - `CUTE -> "cute/cute.m4a"`
- `src/main/webapp`
  - `music/cute/cute.m4a` - das niedliche Stück
  - `sounds/cute/unicorn/` - `hooves-01.wav`, `hooves-02.wav`, `neigh-01.wav` bis
    `neigh-04.wav`, `snort.wav`, `kiss.wav`
  - `sounds/cute/impacts/` - `pop.wav`, `bell.wav`
  - `sounds/cute/player/` - `giggle.wav`, `aww.wav`, `cheer.wav`
  - `sounds/cute/weapons/` - `fairy-dust-small.wav`, `fairy-dust-burst.wav`,
    `squeak.wav`, `cork-out.wav`, `cork-in.wav`, `pouch-short.wav`, `pouch-long.wav`
- Tests: `MoodTest`, `GameSettingsTest`, `OptionsItemTest`, `MoodMusicTest`
  (mit `RecordingMusicPlayer`), `PlayGameTest` (mit `RecordingSoundStage`,
  `InMemorySettingsStore`), `SettingsFormatTest`, neu `SoundFilesTest` und
  `MusicFilesTest`

Neue `Sound`-Werte und ihre Zuordnung in `Mood.CUTE`:

- `ZOMBIE_SHUFFLE_1/2` → `UNICORN_HOOVES_1/2`
- `ZOMBIE_MOAN_1..4` → `UNICORN_NEIGH_1..4`
- `ZOMBIE_DEATH` → `UNICORN_SNORT`
- `ZOMBIE_BITE` → `UNICORN_KISS`
- `BODY_IMPACT` → `SOFT_POP`
- `WALL_IMPACT` → `BELL_PLING`
- `HEADSHOT` → `CHILDREN_CHEER`
- `PLAYER_HURT` → `PLAYER_GIGGLE`
- `PLAYER_DEATH` → `CHILDREN_AWW`
- `PISTOL_SHOT` → `FAIRY_DUST_SMALL`, `SHOTGUN_SHOT` → `FAIRY_DUST_BURST`
- `PISTOL_EMPTY`, `SHOTGUN_EMPTY` → `SQUEAKY_TOY`
- `PISTOL_MAGAZINE_OUT`, `SHOTGUN_MAGAZINE_OUT` → `CORK_OUT`
- `PISTOL_MAGAZINE_IN`, `SHOTGUN_MAGAZINE_IN` → `CORK_IN`
- `PISTOL_SWITCH` → `POUCH_RUSTLE_SHORT`, `SHOTGUN_SWITCH` → `POUCH_RUSTLE_LONG`
- alle übrigen (Menü, `ZOMBIE_FALL`, `ZOMBIE_SHOVE`, `HEARTBEAT`, `AIM_ASSIST_*`) und
  die neuen Werte selbst → unverändert
- `Mood.SCARY.voiceOf(sound)` liefert immer `sound`

## Logging und Beobachtbarkeit

Keine neuen Logs. Fehlende Dateien meldet weiter die vorhandene Ansage „Geräusch fehlt:
…“ bzw. „Musik fehlt: …“.

## Umsetzung

### Phase 1: Stimmung und niedliche Musik

Abhängigkeiten: keine

Der Punkt „Stimmung“ ist bedienbar, wird gespeichert und schaltet die Musik um. Die
Klangprobe beim Umschalten kommt erst in Phase 2, weil das Wiehern vorher fehlt.

**Aufgaben**:
- [x] `MoodTest` (nur `toggled`) und `Mood` anlegen: `SCARY`, `CUTE`,
  `toggled()`. `voiceOf` folgt in Phase 2.
- [x] `GameSettingsTest`: Standard `SCARY`, `withMood` ändert nur die Stimmung. Dann
  `GameSettings` um `mood` erweitern, alle Konstruktoraufrufe anpassen.
- [x] `OptionsItemTest`: `MOOD` steht auf Android hinter `VIBRATION`, auf dem iPhone
  hinter `AIM_ASSIST`. Dann `OptionsItem.MOOD` ergänzen.
- [x] `SettingsFormatTest`: `mood=cute` wird geschrieben und gelesen, ein fehlendes
  Feld ergibt `SCARY`, ein ungültiger Wert ergibt `Optional.empty()`. Dann
  `SettingsFormat` ergänzen.
- [x] `Music.CUTE` ergänzen (`MusicTest`: läuft in Schleife).
- [x] `MoodMusicTest` mit `RecordingMusicPlayer`, je ein Test für:
  - gruselig: `play(MENU)` wird durchgereicht, `play(GAME_OVER)` ebenso
  - niedlich: `play(MENU)` → `stop`, `play CUTE`
  - niedlich: zweimal `play(MENU)` → nur ein Start
  - niedlich: `play(MENU)`, dann `play(TUTORIAL)` → zweiter `stop`, `play CUTE`
  - niedlich: `play(GAME_OVER)` → nur `stop`
  - `tune(CUTE)` während `TUTORIAL` läuft → `stop`, `play CUTE`; `tune(SCARY)` danach
    → `stop`, `play TUTORIAL`
  - `tune` mit gleicher Stimmung oder ohne angefordertes Stück → kein Aufruf
  - `muffle`, `unmuffle`, `adjust` werden durchgereicht
- [x] `MoodMusic` umsetzen:
  ```java
  final class MoodMusic implements MusicPlayer {
    private final MusicPlayer heard;
    private Mood mood = Mood.SCARY;
    private Optional<Music> requested = Optional.empty();
    void tune(Mood changed) { ... }
    @Override public void play(Music music) { ... }
    @Override public void stop() { requested = Optional.empty(); heard.stop(); }
  }
  ```
- [x] `PlayGame`: `this.music = new MoodMusic(music)`, an `OptionsScreen` übergeben.
- [x] `PlayGameTest` für den Menüpunkt:
  - Auswahl sagt „Stimmung gruselig.“ und beim ersten Mal den Hinweis an
  - Tippen schaltet auf niedlich, sagt „Stimmung niedlich.“, speichert `CUTE`
  - Wischen links stellt niedlich ein, Wischen rechts gruselig
  - Wischen zum geltenden Zustand sagt „Stimmung niedlich, niedlicher geht nicht.“ bzw.
    „Stimmung gruselig, gruseliger geht nicht.“ und spielt keine Musik neu
  - Umschalten im Hauptmenü: `RecordingMusicPlayer` erhält `stop`, `play CUTE`
  - Umschalten aus der Pause: Musik wechselt, kein `unmuffle`
  - gespeicherte Stimmung `CUTE`: Hauptmenü spielt `CUTE`, Rundenstart startet `CUTE`
    neu, Tod endet mit `stop`
  - Wisch nach oben auf „Stimmung“ nennt Zustand und Hinweis
- [x] `SpokenOptions`: Name „Stimmung“, `stateOf` („Stimmung gruselig.“), Hinweis,
  `cuterLimit`/`scarierLimit`.
- [x] `OptionsScreen`: `tapOn(MOOD)` → `change(settings.withMood(mood.toggled()))`,
  `raise(MOOD)` → gruselig, `lower(MOOD)` → niedlich; `applySettings` ruft
  `music.tune(settings.mood())`.
- [x] `MusicFiles`: `CUTE -> "cute/cute.m4a"`, nicht aus dem Puffer.
- [x] Niedliches Musikstück suchen (CC0, verspielt, ruhig, gut schleifbar), Original
  in `audio-sources/cute/music/`, mit
  `ffmpeg -i <datei>.wav -c:a aac -b:a 128k src/main/webapp/music/cute/cute.m4a`
  umwandeln, Lautheit an `music/levels/tutorial.m4a` angleichen (mit `ffmpeg`
  `loudnorm` gemessen).
- [x] Neuer `MusicFilesTest`: für jeden `Music`-Wert existiert die Datei unter
  `src/main/webapp/music/`.
- [x] `docs/design.md`: Abschnitt „Stimmung“ (Menüpunkt, Bedienung, Speicherung, Musik
  im niedlichen Modus, Quelle und Lizenz des Stücks), unter „Optionen > Bereiche“ den
  Winkel von „Stimmung“ nachtragen.

**Automatisierte Verifikation**:
- [x] `MoodMusicTest`, `GameSettingsTest`, `OptionsItemTest`, `SettingsFormatTest`,
  `MusicFilesTest` und die neuen Fälle in `PlayGameTest` laufen grün
- [x] `gradlew spotlessApply` und `gradlew check -x test` laufen durch
- [x] `gradlew test` läuft grün, auch `ArchitectureTest`
- [x] `gradlew build` läuft durch

**Manuelle Verifikation**:
- [x] Auf dem iPhone in den Optionen ganz rechts „Stimmung“ finden. Tippen und Wischen
  schalten um, die Ansagen stimmen.
- [x] Im niedlichen Modus läuft das niedliche Stück im Menü, beginnt beim Start von
  Tutorial bzw. Arcade von vorn und verstummt beim Tod.
- [x] Umschalten aus der Pause: Das Stück wechselt gedämpft und läuft nach „Weiter“ voll.
- [x] Nach einem Neuladen der Seite gilt die gewählte Stimmung weiter.
- [x] Das Musikstück gefällt und schleift ohne störenden Bruch.

### Phase 2: Niedliche Klänge

Abhängigkeiten: Phase 1

Alle Ersatzklänge kommen hinzu, die Bühne übersetzt sie je Stimmung, und das Umschalten
spielt eine Klangprobe.

**Aufgaben**:
- [x] `MoodTest`: `SCARY.voiceOf` gibt für jeden `Sound` diesen selbst zurück; `CUTE`
  bildet jede Zeile der Zuordnungstabelle ab; Menüklänge, `ZOMBIE_FALL`,
  `ZOMBIE_SHOVE`, `HEARTBEAT`, `AIM_ASSIST_ON/OFF` bleiben; `sample()` ist bei `CUTE`
  `UNICORN_NEIGH_1`, bei `SCARY` `ZOMBIE_MOAN_1`.
- [x] Neue Werte in `Sound` ergänzen (siehe Liste unter *Abstraktionen*), dann
  `Mood.voiceOf` und `Mood.sample` umsetzen.
- [x] `FeltSoundStage`: `tune(Mood)`; `play` reicht `cue` mit `mood.voiceOf(cue.sound())`
  an die Bühne, die Vibration bekommt den ursprünglichen Klang; `preview` übersetzt
  ebenfalls. Dazu `SoundCue.withSound(Sound)` in `domain` (mit Test in `SoundCueTest`),
  damit die Position erhalten bleibt.
- [x] `PlayGameTest`:
  - gespeicherte Stimmung `CUTE`: ein Schuss spielt `FAIRY_DUST_SMALL`, ein
    Schrotflintenschuss `FAIRY_DUST_BURST`, ein Krit `CHILDREN_CHEER`, Schlurfen
    `UNICORN_HOOVES_*`, Stöhnen `UNICORN_NEIGH_*`, Menüauswahl weiter `MENU_SELECT`
  - Vibration beim Krit bleibt im niedlichen Modus erhalten (`RecordingHaptics`)
  - Probe der Effektlautstärke spielt im niedlichen Modus `FAIRY_DUST_SMALL`
  - Umschalten der Stimmung spielt mittig `UNICORN_NEIGH_1` bzw. `ZOMBIE_MOAN_1`, nach
    dem Musikwechsel und vor der Ansage; Wischen zum geltenden Zustand spielt nichts
- [x] `OptionsScreen`: `stage.tune(settings.mood())` in `applySettings`, nach jedem
  echten Wechsel `stage.play(SoundCue.atListener(settings.mood().sample()))`.
- [x] `SoundFiles`: Dateien der neuen Werte unter `cute/…` eintragen.
- [x] Neuer `SoundFilesTest`: für jeden `Sound`-Wert existiert die Datei unter
  `src/main/webapp/sounds/`, und jede WAV-Datei unter `sounds/cute/` ist Mono.
- [x] Klänge besorgen: für jeden Eintrag eine CC0-Quelle (Kenney-Pakete, Freesound mit
  Filter „Creative Commons 0“) suchen, Original in `audio-sources/cute/sounds/` ablegen.
  Was sich nicht findet, mit Python/numpy synthetisieren, etwa Glöckchen, Plopp und
  Feenstaub-Glitzern.
- [x] Klänge aufbereiten: mit `ffmpeg` in Mono, 44,1 kHz, 16 Bit wandeln, Stille an
  Anfang und Ende kürzen, Längen nahe an den Originalen halten (der Schuss höchstens so
  lang wie `pistol/shot.wav`, Hufe und Wiehern ähnlich `shuffle-*` und `moan-*`).
  Spitzen- und Mittelpegel an den ersetzten Klang angleichen, Feinabstimmung in
  `SoundMix`.
- [x] `docs/design.md`: Unterabschnitt „Klänge der Stimmung niedlich“ mit Zuordnung,
  Quelle, Lizenz und Bearbeitung je Datei.
- [ ] `docs/notes.txt`: „Niedlichkeitsmodus“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `MoodTest`, `SoundCueTest`, `SoundFilesTest` und die neuen Fälle in
  `PlayGameTest` laufen grün
- [x] `gradlew spotlessApply` und `gradlew check -x test` laufen durch
- [x] `gradlew test` läuft grün, auch `ArchitectureTest`
- [x] `gradlew build` läuft durch

**Manuelle Verifikation**:
- [ ] Mit Kopfhörern eine Arcade-Runde im niedlichen Modus spielen: Hufe und Wiehern
  sind so gut ortbar wie vorher Schlurfen und Stöhnen.
- [ ] Jeder Ersatzklang passt zur Vorgabe und ist im Spiel ähnlich laut wie der
  ersetzte. Körpertreffer und Wandeinschlag lassen sich klar unterscheiden.
- [ ] Ein Krit ist hörbar jubelnd, auch direkt nach dem Feenstaub-Schuss.
- [ ] Umschalten in den Optionen spielt Wiehern bzw. Stöhnen vor der Ansage.
- [ ] Menüklänge, Aufschlag, Schubsen, Herzschlag und Zielhilfe klingen in beiden
  Stimmungen gleich.

## Notizen zur Umsetzung

Hier während der Umsetzung Rückmeldungen, Probleme und Entscheidungen festhalten,
besonders die Ergebnisse der Abhörrunden.

**Phase 1**
- Die Zuordnung „angefordertes Stück → gespieltes Stück“ steckt als `Mood.musicFor` in
  der Domäne (mit `MoodTest`), nicht als Regel in `MoodMusic`. `MoodMusic` merkt sich
  nur das angeforderte Stück und orchestriert `stop`/`play`.
- `MoodMusic` überspringt ein erneut angefordertes gleiches Stück auch in der Stimmung
  „gruselig“. Das entspricht dem bisherigen Verhalten von `WebAudioMusicPlayer`.
- Der bisherige Test „iPhone ohne Vibration“ erwartete bei 180° keine Auswahl mehr; dort
  liegt jetzt „Stimmung“. Rechts davon (210°) ist auf dem iPhone nichts.
- Musikstück: „musicbox2_cute_tune“ (Spieluhr, CC0, OpenGameArt). Alternative, falls es
  nicht gefällt: „Flowerbed Fields“ von Zane Little Music (Chiptune-Schleife, CC0,
  https://opengameart.org/content/flowerbed-fields-loop), Original liegt in
  `audio-sources/cute/music/flowerbed/`. Freesound braucht für Downloads ein Konto,
  deshalb kommen die Quellen bisher von OpenGameArt.
- Erster Test auf dem iPhone: „Musik blockiert“, kein niedliches Stück. Gestreamt wird das
  `<audio>`-Element im niedlichen Modus schon beim Öffnen des Menüs und beim Umschalten
  benutzt, und dort lehnte der Browser `play()` ab. Seitdem spielt `CUTE` aus dem Puffer
  wie die Menüschleife (`MusicFiles.playsFromBuffer`), abweichend von Entscheidung 4.

**Phase 2**
- Freesound verlangt für Downloads ein Konto und Kenney liefert nur über ein Skript. Die
  Quellen sind BigSoundBank (CC0, FLAC oder bei alten Nummern OGG), OpenGameArt (CC0)
  und Kenneys „50 RPG Sound Effects“ auf OpenGameArt.
- Für Hufe, Kinderjubel und „Ooooh“ gab es keine genau passende CC0-Aufnahme. Die Hufe
  stammen aus einer weichen Trab-Imitation, der Jubel von Jugendlichen, das „Ooooh“ ist
  eine Einzelstimme, höher gestimmt und vierfach geschichtet.
- Feenstaub, Glöckchen, Plopp und Glitzer-Tusch sind mit numpy synthetisiert.
- Erzeugt werden alle Dateien mit `audio-sources/cute/build_cute_sounds.py`. Nach einer
  Abhörrunde lassen sich Ausschnitte und Pegel dort ändern und neu erzeugen.
- Der Eintrag in `docs/notes.txt` wird erst nach der Abhörrunde auf erledigt gesetzt.

**Abhörrunde 1 (2026-12-24)**
- Plopp etwas lauter: `SoundMix` 4,8 statt 3. Schüsse etwas leiser: Feenstaub 0,21 statt
  0,3. Der Kuss war nicht zu hören: jetzt „Kisses #2“, 12 dB lauter.
- Das Kinderlachen beim Verletztwerden klang gruselig: ersatzlos gestrichen
  (`PLAYER_GIGGLE` entfällt), `Mood.voiceOf` liefert dafür `Optional.empty()`, nur der
  Kuss bleibt hörbar. Die Vibration bleibt.
- Neue Vorgabe des Nutzers, abweichend von den Akzeptanzkriterien: Auch die Ansagen
  werden niedlich. „Einhorn“ statt „Zombie“, „Zauberstab“ und „Glitzerkanone“ statt
  „Pistole“ und „Schrotflinte“, „Herztreffer“ statt „Kopfschuss“, „Du bist verknuddelt.“
  statt „Du bist tot.“ Umgesetzt mit einem `Mood`-Parameter an `SpokenStatistics`,
  `SpokenStatus` und `SpokenHighscore`.

**Abhörrunde 2 (2026-12-24)**
- Die Knutscher waren noch zu leise. „Kisses #2“ besteht aus zwei Schmatzern von je rund
  20 ms mit wenig Energie. Jetzt ein doppelter Knutscher aus dem vollen „Kiss #3“, auf
  −1 dB Spitze, in `SoundMix` mit Faktor 2.

## Verweise

- `docs/design.md`, Abschnitte „Sounds und Lautstärke“, „Musik“ und „Optionen“
- Plan LF-008 `docs/agents/plans/2026-12-23-musik-und-optionen.md`
- Plan LF-019 `docs/agents/plans/2026-12-24-optionen-in-der-pause.md`
- Kenney, CC0-Klänge: https://kenney.nl/assets
- Freesound, Lizenzfilter CC0: https://freesound.org/help/faq/#licenses
