---
date: 2026-12-27T20:58:09+00:00
git_commit: 938e75556e11e5da1ca1a34f1779b28ce4d9e019
branch: main
story: LF-032
topic: "Startbildschirme für alle Level mit Geschichte, Tippen zum Start und Brummen"
tags: [plan, briefing, screen, page, speaker, music, mood, play-game, docs]
status: done
---

# PLAN: LF-032 — Startbildschirme der Level

Jedes Level beginnt mit einem Startbildschirm: Tutorial, Story Level 1, Story Level 2 und
Arcade. Er zeigt eine Überschrift, eine kurze Geschichte samt Spielhinweisen und fest
unten „Tippe auf den Bildschirm, um zu starten.“ Alles wird vorgelesen. Erst ein Tippen
startet das Level, und die bisherige Einführungsansage im Level entfällt. Ist der Text zu
lang für den Bildschirm, scrollt er langsam. Ein Wisch nach oben wiederholt ihn.
Grundlage sind die beiden Textideen in `docs/notes.txt` und das Gespräch vom 27.12.2026.

## Akzeptanzkriterien

**Ablauf**
- Die Menüpunkte Tutorial, Storymodus und Arcade öffnen zuerst den Startbildschirm des
  Levels. Das gilt auch für das Tippen nach „Level 1 geschafft“.
- Auf dem Startbildschirm läuft das Level noch nicht: keine Rundenzeit, keine Gegner,
  keine Raumklänge, kein HUD.
- Ein Tippen irgendwo, auch im unteren Bereich, startet das Level sofort, auch mitten im
  Vorlesen. Die Stimme verstummt. „Vorne“ wird beim Tippen festgelegt.
- Ein Wisch nach oben liest den Text erneut ganz vor und lässt ihn wieder von oben
  scrollen. Andere Gesten bewirken auf dem Startbildschirm nichts.
- Im Level gibt es keine Einführungsansage mehr. Der Wisch nach oben im Level bleibt wie
  bisher (Tutorial: Gesten und Status, Story: Laufhinweis, Gesten und Status, Arcade:
  Status).
- Level 2 startet weiterhin mit der aus Level 1 mitgenommenen Ausrüstung.

**Texte**
- Vorgelesen werden Überschrift, Geschichte, Spielhinweise und Tipp-Hinweis, in dieser
  Reihenfolge, genau wie unter *Texte der Startbildschirme* festgelegt.
- Die gruselige und die niedliche Stimmung haben je eigene Texte.

**Anzeige**
- Die Überschrift steht fest oben, der Tipp-Hinweis fest unten. Dazwischen stehen
  Geschichte und Spielhinweise als Absätze. Die kleine Ansagezeile ist auf diesem
  Bildschirm ausgeblendet.
- Passt der Text, scrollt nichts. Passt er nicht, steht er 2 s still und scrollt dann
  linear, bis sein Ende sichtbar ist, und bleibt dort stehen.
- Das Tempo ist eine Zeilenhöhe pro 2,5 s, multipliziert mit dem Faktor des eingestellten
  Sprechtempos. Es scrollt auch bei `prefers-reduced-motion`.

**Musik**
- Gruselig: Auf dem Startbildschirm läuft ein bedrohliches, monotones Brummen in Schleife.
  Mit dem Tippen beginnt die Levelmusik.
- Niedlich: Das niedliche Stück läuft ohne Neustart vom Menü über den Startbildschirm ins
  Level. Es verstummt wie bisher beim Tod und nach dem Tutorial.

## Texte der Startbildschirme

Jeder Text besteht aus Überschrift, Absätzen und dem Tipp-Hinweis
„Tippe auf den Bildschirm, um zu starten.“ Die Absätze stehen hier, wie sie angezeigt
werden. Für die Sprachausgabe wird jeder Satz eine eigene Phrase der `Announcement`.

### Tutorial — gruselig

Überschrift: „Tutorial — Der Gang“

1. Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang. Vor dir steht
   ein Zombie. Er rührt sich nicht. Hör genau hin, woher sein Stöhnen kommt, dreh dich
   mit dem Handy dorthin und schieß. Fällt er, steht der nächste auf, jedes Mal ein Stück
   weiter hinten. Fünf sind es insgesamt.
2. Nach unten wischen schießt, nach rechts wischen lädt nach, nach links wischen wechselt
   die Waffe, nach oben wischen sagt den Status an, unten tippen pausiert.

### Tutorial — niedlich

Überschrift: „Tutorial — Der Gang“

1. Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang. Vor dir steht
   ein Einhorn. Es rührt sich nicht und wartet nur darauf, dich zu verknuddeln. Hör genau
   hin, woher sein Schnauben kommt, dreh dich mit dem Handy dorthin und schieß. Ist es
   versorgt, taucht das nächste auf, jedes Mal ein Stück weiter hinten. Fünf sind es
   insgesamt.
2. Nach unten wischen schießt, nach rechts wischen lädt nach, nach links wischen wechselt
   die Waffe, nach oben wischen sagt den Status an, unten tippen pausiert.

### Level 1 — gruselig

Überschrift: „Level 1 — Der 13. Stock“

1. Du lebst seit Jahren in deinem Apartment im 13. Stock. Sehen kannst du nichts, aber du
   kennst jedes Geräusch dieses Hauses. Heute Nacht klingt es anders. Erst Sirenen in der
   Ferne, dann Schreie im Treppenhaus, dann Stille. Im Radio war von einem Ausbruch die
   Rede: Menschen, die über andere herfallen. Draußen im Flur schlurft etwas. Du musst
   raus aus diesem Gebäude. Das Treppenhaus ist zu gefährlich, dir bleibt nur der
   Fahrstuhl.
2. Der Fahrstuhl pingt alle drei Sekunden. Halte den oberen Rand gedrückt, um in
   Blickrichtung zu laufen.

### Level 1 — niedlich

Überschrift: „Level 1 — Der 13. Stock“

1. Du lebst seit Jahren in deinem Apartment im 13. Stock. Sehen kannst du nichts, aber du
   kennst jedes Geräusch dieses Hauses. Heute Nacht klingt es anders. Erst fernes
   Wiehern, dann Glitzerkichern im Treppenhaus, dann Stille. Im Radio hieß es, eine Herde
   verschmuster Einhörner sei ausgebrochen, und wer ihnen begegnet, wird gnadenlos
   verknuddelt. Draußen im Flur klappern Hufe. Du musst raus aus diesem Gebäude. Das
   Treppenhaus ist voller Glitzer, dir bleibt nur der Fahrstuhl.
2. Der Fahrstuhl pingt alle drei Sekunden. Halte den oberen Rand gedrückt, um in
   Blickrichtung zu laufen.

### Level 2 — gruselig

Überschrift: „Level 2 — Der 11. Stock“

1. Die Fahrstuhltür schließt sich hinter dir. Du tastest nach dem untersten Knopf,
   Erdgeschoss, und drückst. Der Fahrstuhl ruckt an, ein paar Sekunden lang summt nur der
   Motor. Dann kreischt Metall auf Metall. Die Kabine schlägt hart an und bleibt stehen.
   Die Türen gleiten auf. Du zählst mit: 11. Stock. Hier oben liegen die Lagerräume,
   einer neben dem anderen, und irgendwo dazwischen gibt es einen zweiten Fahrstuhl. Aus
   der Dunkelheit kommt ein Stöhnen. Du bist nicht allein.
2. Waffen und Gesundheit hast du aus Level 1 mitgenommen. Auch der zweite Fahrstuhl pingt
   alle drei Sekunden.

### Level 2 — niedlich

Überschrift: „Level 2 — Der 11. Stock“

1. Die Fahrstuhltür schließt sich hinter dir. Du tastest nach dem untersten Knopf,
   Erdgeschoss, und drückst. Der Fahrstuhl ruckt an, ein paar Sekunden lang summt nur der
   Motor. Dann quietscht es, als hätte jemand ein Quietscheentchen in die Seilwinde
   gestopft. Die Kabine hüpft und bleibt stehen. Die Türen gleiten auf. Du zählst mit:
   11. Stock. Hier oben liegen die Lagerräume, einer neben dem anderen, und irgendwo
   dazwischen gibt es einen zweiten Fahrstuhl. Aus der Dunkelheit kommt ein zufriedenes
   Schnauben. Du bist nicht allein.
2. Waffen und Gesundheit hast du aus Level 1 mitgenommen. Auch der zweite Fahrstuhl pingt
   alle drei Sekunden.

### Arcade — gruselig

Überschrift: „Arcade“

1. Keine Geschichte, kein Ausgang. Du stehst mitten in einer Halle, und sie kommen von
   allen Seiten: Zombies und Hunde, immer mehr, immer schneller. Halte so lange durch, wie
   du kannst. Jeder Treffer zählt für den Highscore.

### Arcade — niedlich

Überschrift: „Arcade“

1. Keine Geschichte, kein Ausgang. Du stehst mitten auf einer Blumenwiese, und sie kommen
   von allen Seiten: Einhörner und Welpen, immer mehr, immer schneller, alle wollen
   kuscheln. Halte so lange durch, wie du kannst. Jeder Treffer zählt für den Highscore.

## Wesentliche Entscheidungen und Abwägungen

1. **Alle vier Level bekommen einen Startbildschirm.**
   - Warum: `docs/notes.txt` verlangt „Jedes Level soll einen Startscreen mit Infos/Story
     bekommen“.
   - Auswirkung: Tutorial und Arcade bekommen neue Texte, die die bisherigen
     Einführungsansagen ersetzen.
2. **Niedliche Fassungen für alle Texte.** Gegnernamen wie in `EnemyNames`: Einhörner und
   Welpen.
3. **Aufbau: Text über die volle Höhe, Tipp-Hinweis fest unten.** Die kleine
   Ansagezeile `#announcement` wird auf dem Startbildschirm ausgeblendet, damit der Text
   nicht doppelt erscheint.
4. **Neuer Bildschirm `BriefingScreen` in der Domäne:**
   `record BriefingScreen(String heading, List<String> paragraphs, String prompt, SpeechRate readingPace) implements Screen`.
   - Prüfungen über `ShownText.require` für Überschrift, jeden Absatz und den Hinweis.
     Mindestens ein Absatz, `readingPace` nicht `null`.
   - Warum: `NoticeScreen` kennt weder Absätze noch festen Hinweis noch Tempo.
   - Auswirkung: `Screen` lässt ihn zu. `PageScreen` baut ihn auf und scrollt ihn.
5. **Texte in `application/LevelBriefing`:** nach dem Muster von `SpokenStatistics` und
   `ShownRecord`.
   - `record LevelBriefing(String heading, List<String> paragraphs)` mit
     `static LevelBriefing of(Level level, Optional<StoryLevel> storyLevel, Mood mood)`.
     Für `Level.STORY` ohne Story-Level wirft `of`.
   - `Announcement spoken()` liefert Überschrift, die Sätze aller Absätze und den Hinweis
     als Phrasen. Die Überschrift wird für die Sprache mit Punkt gesprochen, etwa
     „Level 1, Der 13. Stock.“
   - `BriefingScreen shownAt(SpeechRate pace)` liefert den Bildschirm.
   - `static final String PROMPT = "Tippe auf den Bildschirm, um zu starten."`
   - Warum: Texte sind Darstellung, keine Fachregel, und `PlayGame` bleibt schlank.
   - Auswirkung: `STORY_STARTED`, `LEVEL_TWO_STARTED`, `ARCADE_STARTED`,
     `introductionTo(...)` und `firstEnemyFor` entfallen in `PlayGame`. `GESTURES` und
     `HOW_TO_WALK` bleiben für den Wisch nach oben im Level.
6. **Neue Phase `BRIEFING` in `PlayGame`.**
   - `openBriefing(Level, Optional<StoryLevel>, Loadout)` merkt sich das ausstehende Level
     und die Ausrüstung, zeigt den Bildschirm, spielt `Music.BRIEFING` und spricht den
     Text. Der Text wird auch als `awaitingInformation` gespeichert.
   - Menüpunkte und `AWAITING_NEXT_LEVEL` rufen `openBriefing` statt `startRound`.
   - In `BRIEFING` ruft ein Tippen (`gesture.isTap()`) `speaker.silence()` und dann
     `startRound(...)`. Ein Wisch nach oben zeigt den Bildschirm neu und spricht den Text
     erneut.
   - `startRound` spricht keine Ansage mehr.
   - `onFrame`, `onHidden` und `onPress` tun in `BRIEFING` nichts.
7. **`Speaker.silence()` als neue Port-Methode.**
   - `SpeechSynthesisSpeaker`: markiert die laufenden Phrasen als abgebrochen, löscht die
     ausstehende Pause und ruft `speechSynthesis.cancel()` auf.
   - `ShownAndSpokenSpeaker`: leert die Ansagezeile und gibt weiter.
   - `RecordingSpeaker`: zählt die Aufrufe.
   - Warum: Ohne Einführungsansage bricht im Level niemand mehr die Geschichte ab.
8. **Scrollen in `PageScreen` per Web Animations API.**
   - Nach dem Einhängen wird der Überstand gemessen (`scrollHeight - clientHeight` des
     Textbereichs). Ist er größer als 0, folgt eine Animation `translateY(0)` →
     `translateY(-Überstand px)`. Verzögerung 2000 ms, `easing: 'linear'`,
     `fill: 'forwards'`, Dauer = Überstand ÷ (Zeilenhöhe ÷ 2,5 s × Faktor).
   - Reduzierte Bewegung wird hier bewusst nicht abgefragt.
   - Ein erneutes `show` baut den Bereich neu auf und beginnt damit wieder oben.
9. **Musik.**
   - `Music.BRIEFING` → `music/levels/briefing.wav`, gespielt aus dem Puffer.
   - Die Datei wird per Python-Skript erzeugt:
     - Grundton 45 Hz und eine leicht verstimmte Oktave (90,4 Hz),
     - tiefpassgefiltertes Rauschen,
     - langsames Schweben der Lautstärke mit 0,1 Hz,
     - 20 s Länge, Mono, 44,1 kHz, 16 Bit.
   - Alle Periodenlängen gehen in 20 s ganzzahlig auf, damit die Schleife ohne Knacken
     läuft. Das Skript liegt nur im Scratchpad. Die Parameter stehen hier im Plan.
   - `MoodMusic.play` ruft `heard.stop()` nur noch, wenn `mood.musicFor(music)` leer ist.
     So läuft das niedliche Stück durch, denn `WebAudioMusicPlayer.play` überspringt ein
     bereits laufendes Stück.
   - Späterer Austausch der Datei: Notiz `m Musik für Startscreens ändern.` in
     `docs/notes.txt`.

## Ausgangslage

```
Hauptmenü ──Tippen──▶ confirm(item)
                        ├─ TUTORIAL ─▶ startRound(TUTORIAL)
                        ├─ STORY ────▶ startStory(ONE, fresh)
                        └─ ARCADE ───▶ startRound(ARCADE)
Ergebnis Level 1 ──Tippen (AWAITING_NEXT_LEVEL)──▶ startStory(TWO, mitgenommen)

startRound(...)
  ├─ fixFront(), RoundTime startet, Round anlegen
  ├─ Phase IN_ROUND, showRound() (HUD)
  ├─ music.play(TUTORIAL | ARCADE)
  └─ speaker.say(introductionTo(level))   ◀── entfällt
```

- Einführungsansagen: `PlayGame.java:68-78` und `PlayGame.java:577-597`.
- Wartephasen mit Tippen und Wisch nach oben: `PlayGame.java:211-238`, `355-369`.
- `MoodMusic.play` stoppt im niedlichen Modus immer (`MoodMusic.java:35-37`). Deshalb
  beginnt das niedliche Stück bei jedem Wechsel zwischen Menü und Level von vorn.
- `Speaker` kennt nur `say`, `adjust` und `pace` (`Speaker.java`).
- `PageScreen.show` legt Inhalte in `#content`, das im mittleren Drittel des Rasters sitzt
  (`index.html`, `#surface` mit `grid-template-rows: repeat(3, …)`).

Bildschirm beim Levelstart heute (HUD, Einführung klein unten):

```
┌──────────────────────────┐
│                   ▬▬ 15  │
│                          │
│                          │
│                          │
│ Storymodus, Level 1.     │
│ Finde den Ausgang, …  ✚3 │
└──────────────────────────┘
```

## Zielbild

```
Hauptmenü ──Tippen──▶ openBriefing(level, storyLevel, loadout)
Ergebnis Level 1 ──Tippen──▶ openBriefing(STORY, TWO, mitgenommen)

openBriefing                       Phase BRIEFING
  ├─ display.show(BriefingScreen)    ├─ Tippen ─▶ speaker.silence()
  ├─ music.play(BRIEFING)            │            startRound(...)  (ohne Ansage)
  └─ speaker.say(briefing.spoken())  └─ Wisch nach oben ─▶ show + say erneut
```

Startbildschirm:

```
┌──────────────────────────┐
│  LEVEL 1 —               │  Überschrift, fest
│  DER 13. STOCK           │
├──────────────────────────┤
│ Du lebst seit Jahren in  │  ▲
│ deinem Apartment im 13.  │  │ Absätze, nach 2 s
│ Stock. Sehen kannst du   │  │ linear nach oben,
│ nichts, aber du kennst   │  │ bis das Ende
│ jedes Geräusch dieses    │  │ sichtbar ist
│ Hauses. Heute Nacht …    │  ▼
├──────────────────────────┤
│ Tippe auf den Bildschirm,│  fest
│ um zu starten.           │
└──────────────────────────┘
```

Nach dem Tippen derselbe Rundenbildschirm wie heute, aber ohne Einführung in der
Ansagezeile.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `BriefingScreen.java` - neu, Bildschirm mit Überschrift, Absätzen, Hinweis und Tempo
  - `Screen.java` - `permits` um `BriefingScreen` erweitert
  - `Speaker.java` - `void silence()`
  - `Music.java` - neuer Wert `BRIEFING`, `loops()` bleibt `true`
- `src/main/java/lurkingfear/game/application`
  - `LevelBriefing.java` - neu, alle acht Texte, `spoken()`, `shownAt(SpeechRate)`
  - `PlayGame.java` - Phase `BRIEFING`, `openBriefing`, Einführungsansagen entfernt
  - `OptionsScreen.java` - `SpeechRate speechRate()` (paketweit), liefert
    `audio().speechRate()`
  - `MoodMusic.java` - `play` stoppt nur bei fehlender Musik der Stimmung
- `src/main/java/lurkingfear/game/infrastructure`
  - `page/PageScreen.java` - Aufbau von `BriefingScreen`, Scrollanimation, Kennzeichnung
    `data-screen="briefing"`
  - `page/ShownAndSpokenSpeaker.java` - `silence()`
  - `speech/SpeechSynthesisSpeaker.java` - `silence()`
  - `audio/MusicFiles.java` - `BRIEFING` → `levels/briefing.wav`, `playsFromBuffer`
- `src/main/webapp`
  - `index.html` - Stile für `.briefing`, `.briefing-text`, `.briefing-prompt`,
    Ausblenden von `#announcement` bei `data-screen='briefing'`
  - `music/levels/briefing.wav` - neu, erzeugtes Brummen
- `src/test/java/...`
  - `application/RecordingSpeaker.java` - zählt `silence()`
  - `application/LevelBriefingTest.java` - neu
  - `application/PlayGameTest.java` - Hilfsmethoden `startTutorial`, `startStory`,
    `startArcade`, `startLevelTwo` usw. tippen zusätzlich auf dem Startbildschirm, dazu
    neue Tests
  - `application/MoodMusicTest.java`, `domain/ScreenTest.java`, `domain/MusicTest.java`,
    `infrastructure/audio/MusicFilesTest.java`, `infrastructure/page/PageLayoutTest.java`
- `docs/design.md` - Startansagen ersetzt durch Abschnitt „Startbildschirme“, Musik ergänzt

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Startbildschirm mit Text, Tippen und Wiederholen

Abhängigkeiten: keine

Jedes Level öffnet zuerst seinen Startbildschirm. Er zeigt und spricht den Text, ein
Tippen startet das Level ohne Einführungsansage, und ein Wisch nach oben wiederholt den
Text. Überlanger Text wird in dieser Phase noch abgeschnitten, er scrollt erst in Phase 2.
Die Musik bleibt in dieser Phase noch wie bisher.

**Aufgaben**:
- [x] `ScreenTest`: `BriefingScreen` lehnt leere Überschrift, leere Absatzliste, leeren
  Absatz, leeren Hinweis und fehlendes Tempo ab. Danach `BriefingScreen` anlegen und in
  `Screen` zulassen.
- [x] `Speaker.silence()` ergänzen. `RecordingSpeaker` zählt Aufrufe (`silenceCount()`).
  `ShownAndSpokenSpeaker` leert die Ansagezeile (`GameSurface.clearAnnouncement()`) und
  gibt weiter. `SpeechSynthesisSpeaker` bricht `phrasesBeingSpoken` ab und ruft
  `speechSynthesis.cancel()` auf.
- [x] `LevelBriefingTest` (test-getrieben):
  - Für jede Kombination aus Level, Story-Level und Stimmung stimmen Überschrift und
    Absätze genau mit *Texte der Startbildschirme* überein.
  - `spoken()` beginnt mit der Überschrift, endet mit `PROMPT` und enthält jeden Satz als
    eigene Phrase.
  - `shownAt(pace)` liefert `BriefingScreen` mit denselben Absätzen, `PROMPT` und `pace`.
  - `of(STORY, empty, …)` wirft.
- [x] `LevelBriefing` umsetzen.
- [x] `OptionsScreen.speechRate()` ergänzen.
- [x] `PlayGameTest` (test-getrieben), neue Tests:
  - Der Menüpunkt Tutorial, Storymodus bzw. Arcade zeigt den passenden `BriefingScreen`
    und spricht `LevelBriefing.spoken()`. Es gibt noch keinen `RoundScreen` und keine
    Gegnerklänge, und `onFrame` lässt keine Zeit verstreichen.
  - Ein Tippen auf dem Startbildschirm ruft `silence()` auf, zeigt den `RoundScreen` und
    spricht nichts weiter.
  - Ein Tippen unten (`TAP_BOTTOM`) startet ebenfalls und pausiert nicht.
  - Ein Wisch nach oben zeigt den `BriefingScreen` erneut und spricht den Text erneut.
    Wischen nach unten, links oder rechts bewirkt nichts.
  - Nach „Level 1 geschafft“ öffnet ein Tippen den Startbildschirm von Level 2, ein
    weiteres Tippen startet Level 2 mit der mitgenommenen Ausrüstung.
  - Im niedlichen Modus kommen die niedlichen Texte.
  - „Vorne“ ist die Blickrichtung beim Tippen auf dem Startbildschirm, nicht die im Menü.
  - Das `BriefingScreen`-Tempo folgt dem eingestellten Sprechtempo.
- [x] Bestehende `PlayGameTest`-Hilfsmethoden (`startArcade`, `startRound`, `startStory`,
  `startLevelTwo` und weitere Einstiege über das Menü) tippen nach dem Menü zusätzlich auf
  dem Startbildschirm. Tests, die bisher die Einführungsansage erwarten, prüfen jetzt
  den Text des Startbildschirms.
- [x] `PlayGame`:
  - Phase `BRIEFING`, Felder für ausstehendes Level, Story-Level, Ausrüstung und
    `LevelBriefing`.
  - `openBriefing(...)`, `confirm` und `AWAITING_NEXT_LEVEL` rufen es auf.
  - `respondTo`, `inform`, `onFrame` um `BRIEFING` ergänzen.
  - `startRound` ohne `speaker.say(...)`.
  - `STORY_STARTED`, `LEVEL_TWO_STARTED`, `ARCADE_STARTED`, `introductionTo` und
    `firstEnemyFor` entfernen.
- [x] `PageScreen`:
  - Aufbau von `BriefingScreen`: `#heading` mit Überschrift, in `#content` ein `.briefing`
    mit `.briefing-text` (ein `<p>` je Absatz) und `.briefing-prompt`.
  - `surface` bekommt `data-screen="briefing"`. `hideHud` und `showRound` setzen das
    Attribut wie bisher zurück bzw. auf `round`.
  - Konstanten `BRIEFING_CLASS`, `BRIEFING_TEXT_CLASS`, `BRIEFING_PROMPT_CLASS`,
    `BRIEFING_SCREEN`.
- [x] `index.html`:
  - `#surface[data-screen='briefing'] #content` reicht über die Zeilen 2 und 3.
  - `#surface[data-screen='briefing'] #announcement` ist ausgeblendet.
  - `.briefing` ist eine Spalte mit `.briefing-text` (`flex: 1; overflow: hidden`) und
    `.briefing-prompt` (fest unten, fett).
  - Absatzschrift etwa `clamp(1.25rem, 5.5vw, 2rem)`, linksbündig.
  - Die Überschrift des Startbildschirms nutzt die Klasse `heading` mit kleinerer Größe
    (`.heading.briefing-heading`), damit „Level 1 — Der 13. Stock“ in zwei Zeilen passt.
- [x] `PageLayoutTest`: Alle Klassen des Startbildschirms sind im Stil definiert. Das
  deckt der bestehende Test `the_style_defines_every_class_the_screen_uses` ab, wenn die
  neuen Konstanten dort aufgenommen werden.
- [x] `docs/design.md`:
  - Die Startansagen von Level 1 und Level 2 werden durch einen Abschnitt
    „Startbildschirme“ ersetzt: Ablauf, Tippen, Wisch nach oben, Verstummen, Verweis auf
    die Texte in `LevelBriefing`.
  - Tutorial und Arcade werden entsprechend angepasst.

**Automatisierte Verifikation**:
- [x] `gradlew test --tests "*LevelBriefingTest" --tests "*PlayGameTest" --tests "*ScreenTest" --tests "*PageLayoutTest"` läuft grün.
- [x] `gradlew check` läuft grün, einschließlich `ArchitectureTest`.
- [x] `grep -rn "Storymodus, Level 1\|Arcade-Modus\"\|firstEnemyFor" src/main` findet nur
  noch den Menünamen „Arcade-Modus“ in `nameOf`.

**Manuelle Verifikation**:
- [x] Tutorial, Storymodus und Arcade zeigen nach dem Menü den Startbildschirm, der Text
  wird ganz vorgelesen, und nichts vom Level ist zu hören.
- [x] Tippen mitten im Vorlesen: Die Stimme verstummt sofort, das Level läuft, und es
  kommt keine Einführungsansage.
- [x] Wisch nach oben auf dem Startbildschirm liest den Text erneut vor.
- [x] Nach Level 1 führt Tippen zum Startbildschirm von Level 2, ein weiteres Tippen
  startet Level 2 mit der mitgenommenen Ausrüstung.
- [x] Im niedlichen Modus kommen die niedlichen Texte.

### Phase 2: Langsames Scrollen

Abhängigkeiten: Phase 1

Überlanger Text steht 2 s still und scrollt dann linear in ungefährer Sprechgeschwindigkeit,
bis sein Ende sichtbar ist. Ein Wisch nach oben beginnt wieder von oben.

**Aufgaben**:
- [x] `PageScreen`: Nach dem Einhängen von `.briefing-text` den inneren Block messen und
  bei Überstand animieren. Die Konstanten stehen in Java und werden übergeben:
  `SCROLL_DELAY_MILLIS = 2000`, `MILLIS_PER_LINE = 2500`, Faktor aus
  `readingPace().factor()`.
  ```java
  @JSBody(params = {"viewport", "text", "delayMillis", "millisPerLine", "paceFactor"}, script = """
      var overflow = text.scrollHeight - viewport.clientHeight;
      if (overflow <= 0 || !text.animate) { return; }
      var lineHeight = parseFloat(getComputedStyle(text).lineHeight);
      var pixelsPerMilli = lineHeight / millisPerLine * paceFactor;
      text.animate(
        [{ transform: 'translateY(0)' }, { transform: 'translateY(' + (-overflow) + 'px)' }],
        { delay: delayMillis, duration: overflow / pixelsPerMilli,
          easing: 'linear', fill: 'forwards' });
      """)
  private static native void scrollSlowly(HTMLElement viewport, HTMLElement text, ...);
  ```
  Die Messung erfolgt nach dem Layout, also in `requestAnimationFrame`, damit
  `scrollHeight` stimmt.
- [x] `index.html`: `.briefing-text` als Sichtfenster (`overflow: hidden`), darin ein
  `.briefing-scroll`, der die Absätze trägt. `line-height` wird ausdrücklich gesetzt
  (z. B. `1.35`), damit `parseFloat` eine Zahl liefert.
- [x] `PageLayoutTest`: `.briefing-scroll` ist im Stil definiert und `.briefing-text`
  setzt `line-height` in Zahlen.

**Automatisierte Verifikation**:
- [x] `gradlew test --tests "*PageLayoutTest"` läuft grün.
- [x] `gradlew build` läuft grün, die TeaVM-Übersetzung gelingt.

**Manuelle Verifikation**:
- [x] Auf dem iPhone im Hochformat: Der Text von Level 1 steht 2 s still, scrollt dann
  gleichmäßig und bleibt am Ende stehen. Der Tipp-Hinweis bleibt die ganze Zeit sichtbar.
- [x] Das Scrollen läuft ungefähr mit der Stimme mit. Bei schnellerem Sprechtempo scrollt
  es schneller.
- [x] Ein Wisch nach oben lässt den Text wieder von oben beginnen.
- [x] Der kurze Arcade-Text scrollt nicht, wenn er passt.

### Phase 3: Musik der Startbildschirme

Abhängigkeiten: Phase 1

Gruselig brummt es auf dem Startbildschirm. Niedlich läuft das eine Stück ohne Neustart
durch.

**Aufgaben**:
- [x] Brummen erzeugen: Python-Skript im Scratchpad schreibt
  `src/main/webapp/music/levels/briefing.wav` mit den Parametern aus Entscheidung 9.
  Lautstärke so, dass der Spitzenpegel bei etwa −6 dBFS liegt.
- [x] `MusicTest`: `BRIEFING.loops()` ist `true`. `Music.BRIEFING` anlegen.
- [x] `MusicFilesTest`: `BRIEFING` zeigt auf eine vorhandene Datei und spielt aus dem
  Puffer. `MusicFiles` ergänzen.
- [x] `MoodMusicTest` (test-getrieben):
  - Niedlich, `play(MENU)`, dann `play(BRIEFING)`, dann `play(ARCADE)`: Der Player hört
    nur ein einziges `play CUTE`, kein `stop`.
  - Niedlich, `play(GAME_OVER)` stoppt weiterhin.
  - Gruselig unverändert.
- [x] `MoodMusic.play` anpassen.
- [x] Prüfen, ob `WebAudioMusicPlayer.play` für ein schon laufendes Stück wirklich nichts
  tut (`WebAudioMusicPlayer.java:51`). Das ist die Voraussetzung für das Durchlaufen.
- [x] `PlayGameTest`: `openBriefing` spielt `Music.BRIEFING`. Nach dem Tippen kommt die
  Levelmusik (`TUTORIAL` bzw. `ARCADE`).
- [x] `PlayGame.openBriefing`: `music.play(Music.BRIEFING)`.
- [x] `docs/design.md`: Abschnitte Musik und Stimmung ergänzen. Das Brummen läuft auf den
  Startbildschirmen. Niedlich läuft das Stück ohne Neustart zwischen Menü, Startbildschirm
  und Level und verstummt nur beim Tod und nach dem Tutorial.

**Automatisierte Verifikation**:
- [x] `gradlew test --tests "*MoodMusicTest" --tests "*MusicTest" --tests "*MusicFilesTest" --tests "*PlayGameTest"` läuft grün.
- [x] `gradlew check` läuft grün.
- [x] `python -c` prüft `briefing.wav`: 44,1 kHz, Mono, 16 Bit, etwa 20 s, und der
  Unterschied zwischen erstem und letztem Sample liegt unter 1 % des Vollausschlags.

**Manuelle Verifikation**:
- [x] Gruselig: Auf dem Startbildschirm läuft ein tiefes, bedrohliches Brummen ohne
  hörbaren Schleifenbruch. Mit dem Tippen beginnt die Levelmusik.
- [x] Niedlich: Das Stück läuft vom Menü über den Startbildschirm ins Level weiter, ohne
  neu zu beginnen.
- [x] Nach dem Tod und neuem Start aus dem Menü beginnt das niedliche Stück wieder.

### Abschluss

- [x] In `docs/notes.txt` nach manueller Verifikation `- Jedes Level soll einen
  Startscreen mit Infos/Story bekommen.` sowie die beiden Einträge „Startbildschirm level
  1“ und „startbildschirm level 2“ auf `x` setzen und nach DONE verschieben. Die Notiz
  `m Musik für Startscreens ändern.` bleibt stehen.

## Notizen zur Umsetzung

- `LevelBriefing` ist eine Klasse statt eines Records: Sie hält die Sätze je Absatz, damit
  „13. Stock“ und „11. Stock“ nicht als Satzende gelten. Die Gestenzeile wird wie bisher
  an den Kommas in Phrasen geteilt, angezeigt wird sie unverändert als ein Satz.
- Phase 2 wurde zusammen mit Phase 1 umgesetzt: `.briefing-text` ist von Anfang an das
  Sichtfenster mit `.briefing-scroll` darin.
- `PageScreen.showRound` prüft jetzt ausdrücklich auf `data-screen="round"`, weil der
  Startbildschirm das Attribut ebenfalls setzt.
- `MoodMusic` merkt sich zusätzlich das erklingende Stück. Dadurch ruft es den Player
  niedlich nur einmal auf (`play CUTE`), statt sich auf `WebAudioMusicPlayer.play` zu
  verlassen, das ein laufendes Stück ohnehin überspringt (geprüft, Zeile 51).
- Nach der manuellen Prüfung (2026-12-27) zwei Wünsche des Nutzers umgesetzt:
  - Auf der Ergebnisanzeige nach einem geschafften Tutorial oder Level brummt es wie auf
    den Startbildschirmen. `PlayGame` fordert dafür `Music.RESULTS` an, das gruselig als
    `BRIEFING` erklingt und niedlich still bleibt. So läuft das Brummen nach Level 1 ohne
    Neustart in den Startbildschirm von Level 2. Nach dem Tod bleibt die Game-over-Musik
    (48 s), die bewusst über die Statistik läuft.
  - Der Wisch nach oben im Storymodus nennt nur noch den Status, wie im Arcade.
    `HOW_TO_WALK` entfällt. Das ändert das Akzeptanzkriterium zum Wisch nach oben im Level.

## Verweise

- `docs/notes.txt`: Textideen für die Startbildschirme von Level 1 und 2
- `docs/agents/plans/2026-12-27-storymodus-level-2.md` (LF-031): Weiterspielen und
  `AWAITING_NEXT_LEVEL`
- `docs/agents/plans/2026-12-24-stimmung-niedlich.md`: bisheriges Verhalten der
  niedlichen Musik
- Web Animations API: https://developer.mozilla.org/en-US/docs/Web/API/Element/animate
