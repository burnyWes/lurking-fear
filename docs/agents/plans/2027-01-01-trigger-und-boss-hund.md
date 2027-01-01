---
date: 2027-01-01T19:53:30+00:00
git_commit: 91c7dfb1ee41348ab9d3e5e3f12b94928e1c0ca2
branch: main
story: LF-050
topic: "Trigger-Felder und Boss-Hund"
tags: [plan, story, round, fields, dog, arena, sound, docs]
status: done
---

# PLAN: LF-050 — Trigger-Felder und Boss-Hund

Story-Level bekommen Trigger-Felder. Ein Trigger löst genau einmal aus, sobald man auf
einer seiner Kacheln steht und er scharf ist, auf Wunsch erst nach einem bestimmten Glied
der Zielkette. Dann klirrt Glas an einem Fenster, und ein Boss-Hund bricht herein. Erprobt
wird das im neuen Testlevel „Der Hund“. Grundlage ist das Planungsgespräch vom 1.1.2027.
Level 3 selbst (Karte, Texte, Passwort, Übergang von Level 2) folgt in einem eigenen Plan.

## Akzeptanzkriterien

**Trigger-Felder**
- Neue Feldart `TRIGGER`. Sie gehört nicht zur Zielkette, pingt nie, spricht nie und
  erscheint nie auf der Karte.
- Ein Trigger ist sofort scharf oder erst, wenn ein genanntes Kettenglied erreicht ist,
  etwa der Tresor. Das genannte Glied muss in der Kette stehen.
- Er löst genau einmal aus, sobald der Spieler auf einer seiner Kacheln steht und er
  scharf ist. Das gilt auch, wenn der Spieler schon darauf stand, als er scharf wurde.
  Vorher passiert beim Betreten nichts.
- Höchstens ein Trigger-Feld je Level.

**Auftritt des Bosses**
- Neues Kartenzeichen `H` in der Positionierung: höchstens eines je Level, die Kachel ist
  Boden. An ihr muss ein Fenster hängen. `H` und ein Trigger-Feld gehören zusammen.
  Fehlt eines davon oder das Fenster, lehnt das Spiel das Level beim Aufbau ab.
- Beim Auslösen klirrt sofort Glas an diesem Fenster, räumlich und gedämpft hinter
  Wänden. 0,8 s später erscheint der Boss in der Mitte der `H`-Kachel, man hört Aufprall
  und Bellen. Es kommt kein Text.
- Der Boss erscheint wach und sucht sofort den Weg zum Spieler, auch ohne Sichtlinie.
- Der Ausgang zählt unabhängig davon, ob der Boss lebt.
- Im niedlichen Modus klingt statt Glas ein Windspiel, der Boss ist ein Welpe wie jeder
  andere Hund.

**Stärke des Bosses**
- Gleiches Tempo wie ein Arcade-Hund (2 m/s), 8 bis 10 Treffer.
- Ein kritischer Treffer ist nicht möglich: Seine Silhouette zeigt nie einen Kopf. Jeder
  Treffer klingt wie ein Körpertreffer und zählt nicht als Kopfschuss.
- Er zählt in der Statistik als Hund.

**Testlevel „Der Hund“**
- Das Passwort rechts, rechts, links, links in „Spiel laden“ öffnet es. Es führt zu
  keinem anderen Level.
- Start mit Blick nach Norden, Zielkette Tresor, dann Ausgang, Feld 3 ist scharf nach dem
  Tresor, keine Zombies. Ein Fenster an der Südwand von `H`.
- Startbildschirm in der Du-Form.

**Unverändert**
- Level 1, Level 2, die Testlevel „Der Tresor“, „Die Felder“, „Die Hindernisse“, der
  Zufallsmodus, das Tutorial und Arcade verhalten sich wie bisher.

## Wesentliche Entscheidungen und Abwägungen

1. **Zwei Pläne:** Dieser Plan bringt Trigger und Boss, Level 3 folgt separat.
   - Warum: So hat es der Nutzer gewünscht, die Pläne bleiben kleiner.
   - Auswirkung: Level-3-Karte, Feldtexte und der Übergang von Level 2 zu Level 3 sind
     hier kein Thema. `docs/levels/level-3.md` zeichnet `H` bereits passend.
2. **Eigenes Testlevel „Der Hund“:** ein Rundgang, in dem man die 3er-Reihe vor und nach
   dem Tresor überquert.
   - Warum: Die Bedingung „erst nach dem Tresor“ lässt sich auf kurzem Weg prüfen.
   - Auswirkung: `StoryLevel.DOG_TEST` mit Karte, Fenster, Passwort, Startbildschirm und
     `docs/levels/dog-test.md`.
3. **Auslösen ohne Text:** Glas sofort, der Hund 0,8 s später.
   - Warum: Überraschung, nichts übertönt den Hund.
   - Auswirkung: Der Glasklang läuft als gewöhnlicher `SoundCue`. Den Auftritt plant
     `Round` über einen Zeitpunkt (`bossDueAt`). `SpokenFields` und der letzte Hinweis
     in der Pause bleiben unberührt.
4. **Boss wach, 8 bis 10 Treffer, ohne Kopf:** `DogKind.boss()` mit der Angabe
   `headExposed = false`. `Dog.appearAwake` startet in `TRACKING`.
   - Warum: echte Bedrohung, kein Sieg mit einem einzigen Glückstreffer. Ohne Kopf in der
     Silhouette gibt `Bullet.outcomeAgainst` nie `CRITICAL` zurück, die
     Trefferauswertung in `Round` bleibt unverändert.
   - Auswirkung: `DogKind` bekommt ein viertes Feld, `Dog.silhouetteSeenFrom` beachtet es.
5. **`H` als `TileMark`, Glas am Fenster von `H`:**
   - Warum: Der Ort steht sichtbar in der Karte, wie in `level-3.md` schon gezeichnet.
   - Auswirkung: ein Boss-Auftritt je Level. `RoundRules` prüft `H`, Fenster und Trigger.
     Mehrere Trigger mit eigenen Orten wären eine spätere Erweiterung.
6. **Bedingung „scharf nach Kettenglied“:** `Optional<ChainLink>` am Feld, `Goals`
   beantwortet, ob ein Glied schon erreicht ist.
   - Warum: deckt jede Stelle der Kette ab, ohne Umbau.
   - Auswirkung: Andere Bedingungen, etwa „alle Zombies tot“, kämen später als eigene
     Art dazu.
7. **Flucht erlaubt:** Der Ausgang bleibt, wie er ist.
   - Warum: passt zur Geschichte und zum Verhalten aller Level.
   - Auswirkung: keine Änderung an `Goals.isOpenExitAt`.
8. **Glasklang unter freier Lizenz:** Bei der Umsetzung wird ein Glasbruch unter CC0 oder
   einer ähnlich freien Lizenz gesucht (etwa OpenGameArt oder BigSoundBank), als
   niedliches Gegenstück ein helles Windspiel.
   - Warum: So hat es der Nutzer entschieden, es klingt sofort richtig.
   - Auswirkung: Originale und Herkunft kommen nach `audio-sources/`, die fertigen
     Dateien nach `src/main/webapp/sounds/`.

## Ausgangslage

- `FieldKind` kennt `HINT`, `SILENT`, `PINGING` (`FieldKind.java`). `EventField` ist
  `(number, kind)`. `RoundRules.story` (`RoundRules.java:163`) prüft Ziffern gegen
  Festlegungen und Kettenzugehörigkeit (`requireKindsFittingTheChain`).
- `Goals` (`Goals.java`) führt die Kette über einen Zähler `reached`, weiß aber nicht,
  welches `ChainLink` ein `Goal` darstellt.
- `TileMark` kennt `P`, `Z`, `E`, `T` (`TileMark.java`).
- Gegner erscheinen nur beim Rundenstart über `rules.placements()` oder über den
  Spawn-Takt (`Round.spawn`, `Round.java:660`). `Round.appear(kind, spot, now)`
  (`Round.java:676`) setzt einen Gegner samt `Emitter` an einen Ort, ohne
  `mostEnemiesInAll` zu prüfen.
- Geplante Klänge laufen über `Round.schedule` und `releaseScheduledBy`.
- `Dog` startet in `ASLEEP` und wacht erst bei Sichtlinie auf (`Dog.java:121`). Ein
  kritischer Treffer setzt die Lebenspunkte auf 0 (`Dog.java:153`).
  `Dog.silhouetteSeenFrom` (`Dog.java:189`) blendet den Kopf nur bei frontaler Sicht aus.
- `RoundRules` hat ein Feld `dogs` (`DogKind`), Story-Level nutzen `DogKind.arcade()`.
- Fenster sind `Fixture.window(tile, side)` mit dem Ort in der Mitte der Wandkante
  (`Fixture.java:12`). Testlevel haben bisher keine Fixtures.
- Die Stimmung tauscht Klänge in `Mood` (`Mood.java:48`, etwa `DOG_BARK` → `PUPPY_YAP`).
  Die Dateien ordnet `SoundFiles` zu, die Lautstärken `SoundMix`.

```
Round.advance(now)
  ├─ Laufen, Ausgang, Tresor
  ├─ noticeHintFields, noticeChainFields
  ├─ goalPingDue, fixtureSoundsDue
  ├─ Spawn-Takt
  └─ Gegner jagen, Gegnerklänge, Herzschlag
```

## Zielbild

```
StoryLevel.DOG_TEST
  fields():    3 → TRIGGER, scharf nach SAFE
  goalChain(): SAFE → EXIT
        │
RoundRules.story ── TriggerField(3, Kacheln, armedAfter SAFE, Auftritt H, Fenster)
        │
Round.advance(now)
  ├─ …
  ├─ noticeTrigger(now)
  │     scharf (goals.hasPassed(SAFE)) und Spieler auf einer Kachel, noch nie ausgelöst?
  │       → Cue WINDOW_SHATTER am Fenster (gedämpft, wenn verdeckt)
  │       → bossDueAt = now + 0,8 s
  ├─ bossDueAt erreicht?
  │       → Dog.appearAwake(H, DogKind.boss()) + Cues DOG_FALL, DOG_BARK bei H
  └─ Gegner jagen (der Boss ist sofort in TRACKING)
```

Testlevel „Der Hund“ (Positionierung, Norden oben):

```
  T 0 0 0 0
  0       0
  3 3 3 3 3
  0       0
  P 0 H 0 E
      F
```

Weg: von `P` nach Norden über die 3 (noch nicht scharf), weiter zum Tresor `T`. Nach dem
Öffnen rechts herum nach Süden, wieder über die 3. Jetzt klirrt das Fenster unter `H`,
und der Hund landet zwischen Spieler und Ausgang `E`.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `FieldKind.java` - `TRIGGER`; `belongsToTheChain()` bleibt für `TRIGGER` falsch
  - `EventField.java` - drittes Feld `Optional<ChainLink> armedAfter`, Fabrik
    `EventField.trigger(int, ChainLink)`. `of(int, FieldKind)` setzt es leer. Nur ein
    `TRIGGER` darf `armedAfter` tragen.
  - `TriggerField.java` - neu: Record `(FieldNumber number, Set<Tile> tiles,
    Optional<ChainLink> armedAfter, Position entrance, Position window)`, `covers(Tile)`
  - `Goal.java` - `standsFor(ChainLink)` je Variante
  - `Goals.java` - `hasPassed(ChainLink)`: wahr, wenn das Glied vor dem aktuellen liegt
  - `TileMark.java` - `DOG_ENTRANCE('H')`
  - `Arena.java` - `windowAt(Tile)`: das Fenster an einer Kante dieser Kachel,
    `STORY_DOG_TEST` samt Fenster, `storyDogTest()`
  - `DogKind.java` - viertes Feld `boolean headExposed`, `boss()` mit
    `(Speed 2, 8, 10, false)`; `arcade()` mit `true`
  - `Dog.java` - `appearAwake(...)` startet in `TRACKING`; `silhouetteSeenFrom` ohne Kopf,
    wenn `!headExposed`
  - `RoundRules.java` - neues Feld `Optional<TriggerField> trigger` und
    `DogKind boss`; Prüfungen in `story`
  - `Round.java` - `noticeTrigger`, `bossDueAt`, `bossArrivesWhenDue`
  - `StoryLevel.java` - `DOG_TEST` in allen Switches
  - `Sound.java` - `WINDOW_SHATTER`, `WIND_CHIME`
  - `Mood.java` - `WINDOW_SHATTER` → `WIND_CHIME`
- `src/main/java/lurkingfear/game/application`
  - `LevelBriefing.java` - Untertitel „Der Hund“, Text `howToMeetTheDog`
  - `SpokenFields.java` - `DOG_TEST` hat keine sprechenden Felder
  - weitere Switches über `StoryLevel`, die der Compiler meldet
- `src/main/java/lurkingfear/game/infrastructure/audio`
  - `SoundFiles.java` - `ambience/window-shatter.wav`, `cute/ambience/wind-chime.wav`
  - `SoundMix.java` - Lautstärken für beide
- `src/main/webapp/sounds/ambience/window-shatter.wav`,
  `src/main/webapp/sounds/cute/ambience/wind-chime.wav` - neu
- `audio-sources/` - Originale mit Herkunft und Lizenz
- `docs/levels/dog-test.md` - neu
- `docs/levels/legende.md`, `docs/design.md`, `docs/notes.txt`

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Trigger-Feld mit Boss-Auftritt

Abhängigkeiten: keine

Das Trigger-Feld löst im Testlevel „Der Hund“ nach dem Tresor einmal aus: Glas klirrt,
0,8 s später bricht ein wacher Hund herein. Er hat in dieser Phase noch die Stärke eines
Arcade-Hundes.

**Aufgaben**:
- [x] Test zuerst: `GoalsTest` – `hasPassed(SAFE)` ist vor dem Öffnen falsch, danach
  wahr. `hasPassed(field(n))` wird erst nach Erreichen des Feldes wahr. Ein Glied, das
  nicht in der Kette steht, ist nie erreicht.
- [x] `Goal.standsFor(ChainLink)` und `Goals.hasPassed(ChainLink)`.
- [x] Test zuerst: `ArenaTest` – `H` wird Boden und `tileMarked(DOG_ENTRANCE)`, ein
  zweites `H` wird abgelehnt. `windowAt` findet ein Fenster an jeder der vier Kanten
  einer Kachel und liefert sonst leer.
- [x] `TileMark.DOG_ENTRANCE('H')`, `Arena.windowAt(Tile)`.
- [x] Test zuerst: `DogTest` – `appearAwake` jagt sofort los, auch ohne Sichtlinie
  (Wegfindung um eine Wand), `appear` schläft weiter wie bisher.
- [x] `Dog.appearAwake`, `DogKind.appearAwake` bzw. passende Fabrik.
- [x] Test zuerst: `RoundRulesTest` mit kleinen gezeichneten Karten – `story` baut
  `trigger` aus einem `TRIGGER`-Feld mit `H` und Fenster. Abgelehnt werden: `TRIGGER`
  ohne `H`, `H` ohne `TRIGGER`, `H` ohne Fenster, zwei `TRIGGER`-Felder, `armedAfter`
  mit einem Glied außerhalb der Kette, `armedAfter` an einem Feld, das kein `TRIGGER`
  ist, `TRIGGER` in der Kette. Alle bestehenden Story-Level haben keinen Trigger.
- [x] `FieldKind.TRIGGER`, `EventField.armedAfter` mit `EventField.trigger`,
  `TriggerField`, `RoundRules.trigger` samt Prüfungen.
- [x] Test zuerst: neuer `TriggerRoundTest` mit kleiner gezeichneter Arena:
  - Betreten vor dem Tresor → kein Klang, kein Gegner
  - nach `openSafe` Betreten → genau ein `WINDOW_SHATTER` am Fenster, gedämpft, wenn es
    nicht in Sicht ist
  - nach 0,8 s erscheint ein Hund in der Mitte von `H` mit `DOG_FALL` und `DOG_BARK`,
    vorher nicht
  - schon auf dem Feld stehen, während der Tresor öffnet → löst im nächsten `advance` aus
  - erneutes Betreten → kein zweiter Auftritt
  - ein sofort scharfer Trigger löst ohne Tresor aus
  - der Ausgang beendet das Level, auch wenn der Hund lebt
  - der Ping und die Kette laufen unverändert weiter
- [x] `Round.noticeTrigger(now)` und das Erscheinen bei `bossDueAt` in `advance`. Der Hund
  erscheint über `appear(EnemyKind.DOG …)` mit `Dog.appearAwake` und bekommt einen
  eigenen `Emitter`. Pausiert man in den 0,8 s, zählt die Rundenzeit wie bei allen
  geplanten Klängen.
- [x] Glasklang unter freier Lizenz suchen, Original und Lizenzhinweis nach
  `audio-sources/ambience/`, zugeschnitten als `sounds/ambience/window-shatter.wav`.
  Ebenso ein helles Windspiel nach `sounds/cute/ambience/wind-chime.wav`, die Herkunft
  wie bei den übrigen niedlichen Klängen in `audio-sources/cute/`.
- [x] `Sound.WINDOW_SHATTER`, `Sound.WIND_CHIME`, `Mood` (gruselig bleibt, niedlich wird
  `WIND_CHIME`), `SoundFiles`, `SoundMix`. `MoodTest` und `SoundTest` ergänzen.
- [x] `StoryLevel.DOG_TEST`: Titel „Testlevel“, Blick nach Norden, Passwort `RIGHT, RIGHT,
  LEFT, LEFT`, kein Folgelevel. `Arena.storyDogTest()` mit
  ```java
  List.of("T0000", "0   0", "33333", "0   0", "P0H0E")
  ```
  und `Fixture.window(new Tile(2, 0), WallFace.Side.SOUTH)`. Felder:
  `EventField.trigger(3, ChainLink.SAFE)`. Kette: `SAFE`, `EXIT`.
  `StoryLevelTest` und `StoryPasswordTest` ergänzen („Passwort entsperrt das Testlevel
  Der Hund“, „Passwörter sind eindeutig“).
- [x] `SpokenFields`: `DOG_TEST` zu den Leveln ohne sprechende Felder.
- [x] Test zuerst: `LevelBriefingTest` – „Testlevel — Der Hund“ in der Du-Form: „Am Ende
  dieses Rundgangs steht ein Tresor. Er pingt alle drei Sekunden. Öffne ihn und geh
  zurück zum Ausgang. Halte die Ohren offen.“ Danach folgen die Laufanleitung und das
  Passwort.
- [x] `LevelBriefing` ergänzen (Text für beide Stimmungen gleich, wie bei den anderen
  Testleveln).
- [x] `docs/levels/dog-test.md` nach der Legende anlegen: Layout mit Fenster,
  Positionierung, Blick Norden, Erläuterungen mit Kette, Trigger und Passwort.
- [x] `docs/levels/legende.md`: `H` unter „Zeichen in der Positionierung“, Feldart
  „Trigger“ unter „Feldarten“, `dog-test.md` in die Quellen.
- [x] `docs/design.md`: Abschnitt „Ereignisfelder“ um Trigger ergänzen, `dog-test.md` in
  die Liste der Level-Dateien.

**Automatisierte Verifikation**:
- [x] `GoalsTest`, `ArenaTest`, `DogTest`, `RoundRulesTest`, `TriggerRoundTest`,
  `MoodTest`, `SoundTest`, `StoryLevelTest`, `StoryPasswordTest`, `LevelBriefingTest`
  sind grün.
- [x] `SafeRoundTest`, `FieldRoundTest`, `ObstacleRoundTest`, `StoryRoundTest` und
  `RandomRoundTest` sind unverändert grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

**Manuelle Verifikation** (auf dem Handy im Testlevel „Der Hund“):
- [x] Auf dem Weg zum Tresor passiert auf der 3er-Reihe nichts.
- [x] Nach dem Tresor klirrt auf der Reihe das Glas hörbar aus Richtung Süden, kurz
  danach landet der Hund bellend und greift sofort an.
- [x] Im niedlichen Modus klingt ein Windspiel, und ein Welpe kommt.
- [x] Die Testlevel „Der Tresor“, „Die Felder“ und „Die Hindernisse“ spielen sich wie
  vorher.

### Phase 2: Stärke des Bosses

Abhängigkeiten: Phase 1

Der hereinbrechende Hund wird zum Boss: 8 bis 10 Treffer, kein Kopfschuss.

**Aufgaben**:
- [x] Test zuerst: `DogTest` – ein Hund der Art `boss()` zeigt aus jedem Blickwinkel
  keinen Kopf, ein Arcade-Hund weiterhin von der Seite. `boss()` hat 8 bis 10
  Lebenspunkte bei Tempo 2.
- [x] `DogKind.headExposed`, `DogKind.boss()`, `Dog.silhouetteSeenFrom` beachtet
  `headExposed`. Alle bisherigen Erzeuger von `DogKind` bekommen `true`.
- [x] Test zuerst: `TriggerRoundTest` – ein genauer Schuss auf den Boss ergibt einen
  Körpertreffer (`BODY_IMPACT`) und zählt nicht als Kopfschuss. Der Boss fällt erst nach
  so vielen Treffern, wie er Lebenspunkte hat.
- [x] `RoundRules.boss` (Standard `DogKind.boss()`), `Round` lässt beim Auftritt die
  Boss-Art erscheinen.
- [x] `docs/design.md`: beim Hund den Boss beschreiben (Stärke, kein Kopfschuss, wach
  beim Erscheinen).
- [x] `docs/notes.txt`: „Idee: Hund-Boss, ausgelöst durch Trigger nach dem Tresor.“ auf
  `x` setzen und nach DONE verschieben. Die Einträge zu Ereignisfeldern bzw.
  Action-/Triggerzonen bleiben offen, weil Rätselfelder und Level 3 fehlen.

**Automatisierte Verifikation**:
- [x] `DogTest` und `TriggerRoundTest` sind grün.
- [x] `gradlew test`
- [x] `gradlew check -x test`
- [x] `gradlew build`

**Manuelle Verifikation** (auf dem Handy im Testlevel „Der Hund“):
- [x] Der Boss hält spürbar mehr aus als ein Arcade-Hund, und auch gut gezielte Schüsse
  ergeben keinen Kopfschuss-Klang.
- [x] Der Ergebnisbildschirm zählt den Boss als Hund, ohne Kopfschüsse.

## Notizen zur Umsetzung

- Phase 1: `TriggerField` trägt das Fenster als `Fixture` statt als `Position`. So prüft
  `Round` die Sicht über `Arena.windowsInSightOf`, wie beim Fensterlicht, statt über einen
  Punkt genau auf der Wandkante.
- Phase 1: Die Tests „Passwort entsperrt das Testlevel Der Hund“ und der Testlevel-Aufbau
  stehen in `StoryLevelTest`. `StoryPasswordTest` prüft die Eindeutigkeit bereits über
  alle `StoryLevel.values()` und brauchte keine Änderung.
- Phase 1: Klänge von BigSoundBank (CC0): Glasbruch #0148 „Glass shattering“, Windspiel
  aus #2687 „Cluster Chimes #1“ (27,0 s bis 29,5 s). Originale, Herkunft und
  `build_window_sounds.sh` liegen in `audio-sources/ambience/` (nicht versioniert, wie
  alle Originale), die Herkunft steht zusätzlich in `docs/design.md`.

- Phase 2: `RoundRules` bekam `boss` als letzte Komponente, die bisherigen Erzeuger
  setzen `DogKind.boss()` über einen Zusatzkonstruktor ohne Trigger und Boss.
- Manuelle Verifikation beider Phasen vom Nutzer bestätigt. Der Glasbruch wurde nach der
  ersten Abhörrunde geschichtet neu gebaut, ein besserer Klang bleibt als Notiz offen.

## Verweise

- Notizen: `docs/notes.txt`, „Idee: Hund-Boss …“, „Action-/Triggerzonen …“
- Späterer Anwendungsfall: `docs/levels/level-3.md` (Feld 3, `H`)
- Ereignisfelder und Zielkette: Plan LF-048 `docs/agents/plans/2027-01-01-ereignisfelder.md`
- Tresor: Plan LF-045 `docs/agents/plans/2026-12-30-tresor-im-testlevel.md`
- Hund: Pläne `2026-12-25-zombiehund.md`, `2026-12-29-hund-und-waende.md`
- Legende: `docs/levels/legende.md`
