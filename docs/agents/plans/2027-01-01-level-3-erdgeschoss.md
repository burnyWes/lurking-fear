---
date: 2027-01-01T20:31:30+00:00
git_commit: f822310b795f3e75a5559e59ad2714522db99a09
branch: main
story: LF-051
topic: "Storymodus Level 3, das Erdgeschoss"
tags: [plan, story, arena, fields, safe, dog, briefing, docs]
status: ready
---

# PLAN: LF-051 — Level 3, das Erdgeschoss

Level 3 wird spielbar. Die Karte aus `docs/levels/level-3.md` kommt ins Spiel, samt
Zielkette Feld 1 → Feld 2 → Tresor → Ausgang, Trigger-Feld 3 mit Boss-Hund, Texten,
Startbildschirm und Passwort. Level 2 führt danach zu Level 3. Damit die Karte
unverändert passt, dürfen Fenster künftig auch an einer Außenwand hinter einem Hindernis
hängen. Grundlage ist das Planungsgespräch vom 1.1.2027 und die Vormerkung aus der
Ereignisfeld-Planung (LF-049, LF-050).

## Akzeptanzkriterien

**Fenster hinter Hindernissen**
- Ein Fenster darf an einer Wandkante hängen, die auf der einen Seite an Boden oder ein
  Hindernis (`s`, `m`) und auf der anderen Seite an Wand grenzt.
- Hinter `m` ist das Fenster gedämpft zu hören und nicht zu sehen, wie hinter einer Wand.
  Über `s` hinweg ist es frei zu hören und zu sehen.
- Ein Fenster zwischen Boden und Hindernis, also ohne Wand auf einer Seite, lehnt das
  Spiel weiterhin ab.

**Level 3**
- „Spiel laden“ mit oben, rechts, unten, links startet Level 3, „Das Erdgeschoss“, mit
  Blick nach Süden.
- Beim Start pingt nichts. Der Spieler steht in einer Sackgasse, sein erster Schritt nach
  Süden führt auf Feld 1.
- Feld 1 spricht einmal. Erst nach dem Ende dieser Ansage pingt Feld 2 aus der Mitte
  seiner beiden Kacheln am Haupteingang.
- Feld 2 spricht den Kellerschlüssel-Text, danach pingt der Tresor im Pförtnerbüro.
- Nach dem Öffnen des Tresors pingt der Ausgang `E` im Westgang.
- Feld 3, die Reihe quer durch die Halle, ist erst nach dem Tresor scharf. Betritt man
  es dann, klirrt das Südfenster an `H`, und 0,8 s später bricht der Boss-Hund herein.
  Vorher passiert dort nichts.
- Am Ausgang endet das Level mit „Level 3 geschafft“. Es gibt kein Folgelevel, der
  Ergebnisbildschirm führt zurück ins Hauptmenü.
- 16 Zombies, die schlafen, bis sie den Spieler sehen. 25 Fenster, 38 Neonröhren, keine
  Tropfstellen.
- Alle Texte gibt es in einer gruseligen und einer niedlichen Fassung, Feldtexte in der
  Ich-Form, Startbildschirm in der Du-Form.

**Übergang von Level 2**
- Nach „Level 2 geschafft“ bietet der Ergebnisbildschirm an, Level 3 zu starten.
- Kommt man so in Level 3, nennt der Startbildschirm „Waffen und Gesundheit hast du aus
  Level 2 mitgenommen.“ Lädt man Level 3 per Passwort, fehlt dieser Satz.

**Unverändert**
- Level 1, Level 2 (bis auf das Folgelevel), alle Testlevel, Zufall, Tutorial und
  Arcade verhalten sich wie bisher.

## Wesentliche Entscheidungen und Abwägungen

1. **Fenster hinter Hindernissen:** Die Regel in `Arena` wird erweitert, die Karte bleibt,
   wie sie gezeichnet ist.
   - Warum: Die verbarrikadierte Glasfront über der Barrikade am Haupteingang gehört zur
     Geschichte. Das Fenster an (0,7) hinter `m` und das an (1,0) hinter `s` bleiben
     ebenfalls.
   - Auswirkung: `liesOnWallEdge` akzeptiert auf der Raumseite auch Hindernisse, und
     `justBeforeTheWindow` rückt in die Raumseite statt Richtung Boden. Dämpfung und
     Sicht ergeben sich aus der vorhandenen Logik für `s` und `m`.
2. **Keine neue Mechanik:** Level 3 setzt sich nur aus vorhandenen Bausteinen zusammen:
   stilles Kettenfeld, pingendes Kettenfeld, Tresor, Trigger-Feld und Boss-Hund (LF-049,
   LF-050).
3. **Texte:**
   - Feldtexte: die gruseligen aus der Level-Datei mit Tippfehlerkorrektur, dazu
     niedliche Fassungen. Feld 2 sagt „dafür brauche ich“ statt „um in den Keller zu
     gelangen, benötige ich“.
   - Startbildschirm: neu, Untertitel „Das Erdgeschoss“, mit der Party vom Vorabend.
   - Nach dem Tresor sagt das Spiel wie bisher „Darin liegt ein Schlüssel.“ Das passt
     zum Kellerschlüssel und braucht keinen eigenen Text.
4. **Passwort:** oben, rechts, unten, links.
5. **Verkettung:** `TWO.next()` wird `THREE`, `THREE.next()` bleibt leer, bis Level 4
   (Keller) kommt. Es gibt keinen eigenen Abschlusstext.
6. **Ausgang:** `E` ist in Level 3 die Tür zum Keller. Die Ergebnistexte nennen keinen
   Fahrstuhl, daher bleibt der Code unverändert. Die Legende nennt `E` künftig „Ausgang
   (Fahrstuhl oder Tür)“.

## Ausgangslage

- `StoryLevel` (`src/main/java/lurkingfear/game/domain/StoryLevel.java`) kennt ONE, TWO
  und vier Testlevel. Jede Eigenschaft ist ein `switch` über alle Werte: `arena()`,
  `startFacing()`, `next()`, `password()`, `fields()`, `goalChain()`. `TWO.next()` ist
  leer.
- `Arena` (`src/main/java/lurkingfear/game/domain/Arena.java`) zeichnet Story-Level aus
  Zeichenzeilen (`drawn`) und hängt Fixtures an (`withFixtures`). `requireFitting` prüft
  jedes Fenster mit `liesOnWallEdge`: Verlangt ist Boden auf der einen und `Barrier.WALL`
  auf der anderen Seite, sonst gibt es eine `IllegalArgumentException`.
  `justBeforeTheWindow` rückt den Sichtpunkt eines Fensters 1 mm Richtung Boden.
- `SpokenFields` liefert Feldtexte je Level, heute nur für `FIELD_TEST`.
  `LevelBriefing.story` baut den Startbildschirm, `carriedOver` nennt dabei fest
  „aus Level 1“.
- `SpokenSafe.OPENED` sagt „Der Tresor ist offen. Darin liegt ein Schlüssel.“
- Der Ergebnisbildschirm bietet das Folgelevel nur an, wenn `next()` eines liefert
  (`SpokenStatistics.java:126`).

Die Karte aus `docs/levels/level-3.md` und der erzwungene Weg:

```
11 . . . . . . . . 0 Z 0 m m m m 0 0 0 0 0 0 Z 0 0 0 0 0
10 E . . . . . . . 0 0 0 0 2 2 0 0 0 0 0 0 0 0 Z 0 0 0 0
 9 0 0 . . . . . . 0 0 0 0 0 0 Z 0 0 0 . . . . . . . 0 0
 8 m 0 . . . . . . 0 0 . 0 0 0 0 . 0 0 . . . . . . . s 0
 7 m 0 . . s T 0 . 0 0 0 0 0 0 0 Z 0 0 . . P . . . . m Z
 6 m 0 . . s Z 0 . 0 0 0 0 0 0 0 0 0 0 . . 1 . . . . 0 0
 5 0 0 . . 0 0 0 0 0 Z 0 0 0 0 0 0 0 0 . . 0 . . . . 0 m
 4 Z 0 . . . . . . 3 3 3 3 3 3 3 3 3 3 . . 0 0 . . . Z 0
 3 m 0 . . Z 0 . . 0 0 0 Z 0 0 0 0 0 0 . . . 0 . . . 0 0
 2 0 0 . . . 0 . . 0 0 . 0 0 0 Z . 0 0 . . . 0 . . . 0 Z
 1 0 0 0 0 Z 0 m m 0 0 0 0 0 0 0 0 0 0 . . . 0 0 0 0 0 0
 0 0 s s s 0 0 0 0 0 0 0 0 0 H 0 0 0 0 . . . 0 0 0 0 Z 0
   0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6 7 8 9 0 1 2 3 4 5 6
```

```
P (20,7) ──► Feld 1 (20,6)                 Sackgasse, man muss drauf
   │
   ▼  Ostflügel, rechts herum nach Norden
Nordgang ──► Feld 2 (12–13,10)             unter der Barrikade m m m m
   │
   ▼  Halle, Zeile 5 nach Westen
Tresor T (5,7)                             Pförtnerbüro, einziger Zugang über Zeile 5
   │
   ▼  Halle nach Süden
Feld 3 (Zeile 4, Spalten 8–17) ──► Hund bei H (13,0) durch das Südfenster
   │
   ▼  Zeile 0/1 nach Westen, Westgang nach Norden
Ausgang E (0,10)
```

Eine Auswertung der Karte per Skript hat ergeben:
- Layout und Positionierung stimmen Kachel für Kachel überein.
- Alle 197 begehbaren Kacheln hängen zusammen.
- Vom Tresor zum Ausgang führt kein Weg an Feld 3 vorbei.
- Von Feld 2 zum Tresor führt ein Weg, der Feld 3 nicht berührt.

## Zielbild

Level 3 ist ein weiterer Wert `THREE` in `StoryLevel`. Die Reihenfolge ist
`ONE → TWO → THREE`, die Testlevel stehen weiter außerhalb. Alles Level-spezifische
liegt an den bekannten Stellen: Karte in `Arena`, Felder und Kette in `StoryLevel`,
Texte in `SpokenFields` und `LevelBriefing`.

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `Arena.java`: Fensterregel erweitern, Karte von Level 3 ergänzen
    - `liesOnWallEdge`: Raumseite darf Boden oder Hindernis sein (`isRoomArea`)
    - `justBeforeTheWindow`: rückt in die Raumseite statt Richtung Boden
    - `STORY_LEVEL_THREE`, `STORY_LEVEL_THREE_FIXTURES`, `storyLevelThree()`: neu
  - `StoryLevel.java`: neuer Wert `THREE("Level 3")` in allen `switch`-Ausdrücken
- `src/main/java/lurkingfear/game/application`
  - `SpokenFields.java`: Texte für Feld 1 und 2 von `THREE`
  - `LevelBriefing.java`: Untertitel, Startbildschirm, `carriedOver` nennt das
    Vorgängerlevel
- `docs/levels`
  - `level-3.md`: Erläuterungen vervollständigen
  - `legende.md`: Fensterregel, `E`, Quellentabelle
- `docs/notes.txt`: Level-3-Eintrag nach DONE

Gebraucht werden `EventField.of`, `EventField.trigger`, `ChainLink.field`,
`ChainLink.SAFE`, `ChainLink.EXIT`, `Fixture.window` und `Fixture.neonTube`. Es entsteht
keine neue Abstraktion.

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Fenster hinter Hindernissen

Abhängigkeiten: keine

An einer Außenwand darf ein Fenster auch hinter einem Hindernis hängen. Die Tests
kommen zuerst.

**Aufgaben**:
- [x] `ArenaTest`: neue fehlschlagende Tests
  - `a_window_on_the_outer_wall_behind_an_obstacle_fits`: gezeichnete Arena mit `m` und
    `s` am Rand, Fenster an deren Außenkante, `withFixtures` wirft nicht.
  - `a_window_behind_a_shelf_is_muffled_and_out_of_sight`: Hörer auf Boden vor dem
    `m`. `ambienceAround` meldet das Fenster
    gedämpft, `windowsInSightOf` enthält es nicht.
  - `a_window_behind_a_crate_is_clear_and_in_sight`: gleiche Probe mit `s`, nicht
    gedämpft und in Sicht.
  - Der bestehende Test `drips_on_obstacles_and_windows_between_floor_and_obstacle_are_rejected`
    bleibt unverändert grün.
- [x] `Arena.liesOnWallEdge`: Auf der Raumseite zählt statt `isFloor` Boden oder
  Hindernis (`isRoomArea`). Auf der anderen Seite muss weiterhin `Barrier.WALL` liegen.
- [x] `Arena.justBeforeTheWindow`: Die Richtung wird über `isRoomArea` statt `isFloor`
  bestimmt, damit der Sichtpunkt in der Hinderniskachel liegt und nicht in der Wand.
- [x] `docs/levels/legende.md`, Abschnitt „Hindernisse“: Satz ergänzen: „Ein Fenster an
  einer Außenwand darf auch hinter einem Hindernis hängen. Hinter `m` ist es gedämpft
  und unsichtbar, über `s` hinweg frei.“

**Automatisierte Verifikation**:
- [x] Die drei neuen Tests in `ArenaTest` laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.

### Phase 2: Level 3 spielbar über „Spiel laden“

Abhängigkeiten: Phase 1

Level 3 ist vollständig spielbar und per Passwort erreichbar, aber noch nicht an Level 2
angehängt. Die Tests kommen zuerst.

**Aufgaben**:
- [x] `StoryLevelTest`: neue fehlschlagende Tests
  - `level_three_starts_facing_south_and_leads_nowhere`
  - `the_password_up_right_down_left_unlocks_level_three`
  - `level_three_declares_its_fields_and_chain`: Felder 1 `SILENT`, 2 `PINGING`,
    3 `trigger(3, ChainLink.SAFE)`, Kette `field(1)`, `field(2)`, `SAFE`, `EXIT`.
  - `level_three_has_twenty_five_windows_thirty_eight_neon_tubes_and_no_drip`
  - `level_three_holds_sixteen_zombies` (`tilesMarked(TileMark.ZOMBIE)` o. ä.)
  - `level_three_breaks_the_dog_in_through_the_south_window_of_its_entrance`: nach dem
    Muster des Hunde-Testlevels (`StoryLevelTest.java:193`).
  - `every_level_can_be_set_up` deckt `THREE` mit ab.
  - `every_level_after_the_first_has_its_own_password` deckt `THREE` mit ab.
- [x] `StoryRoundTest` oder `TriggerRoundTest`: ein Durchlauf von Level 3 nach dem
  Muster der vorhandenen Ketten- und Triggertests.
  - Beim Start pingt nichts.
  - Nach Feld 1 pingt Feld 2.
  - Nach dem Tresor löst Feld 3 aus.
  - Auf dem Hinweg vor dem Tresor löst Feld 3 nicht aus.
- [x] `Arena`: `STORY_LEVEL_THREE` anlegen (aus der Positionierung erzeugt und gegen die
  Karte geprüft):
  ```java
  "        0Z0mmmm000000Z00000",
  "E       00002200000000Z0000",
  "00      000000Z000       00",
  "m0      00 0000 00       s0",
  "m0  sT0 0000000Z00  P    mZ",
  "m0  sZ0 0000000000  1    00",
  "00  00000Z00000000  0    0m",
  "Z0      3333333333  00   Z0",
  "m0  Z0  000Z000000   0   00",
  "00   0  00 000Z 00   0   0Z",
  "0000Z0mm0000000000   000000",
  "0sss000000000H0000   0000Z0"
  ```
- [x] `Arena`: `STORY_LEVEL_THREE_FIXTURES` mit 25 Fenstern und 38 Neonröhren anlegen
  - Nord an Zeile 11: Spalten 9, 10, 12, 13, 15, 16, 19, 22, 25
  - Süd an Zeile 0: Spalten 1, 4, 7, 10, 12, 13, 15, 22, 25
  - West an Spalte 0: Zeilen 1, 4, 7 (die Karte zeigt an Zeile 10 kein Fenster)
  - Ost an Spalte 26: Zeilen 1, 4, 7, 10
  - Neonröhren: (1,2), (1,3), (1,5), (1,6), (1,8), (1,9), (2,1), (3,1), (5,0), (5,3),
    (5,6), (7,5), (10,5), (11,4), (11,6), (12,3), (12,7), (12,10), (13,3), (13,7),
    (13,10), (14,4), (14,6), (15,5), (18,10), (20,4), (20,10), (21,1), (21,10), (23,1),
    (23,10), (24,1), (24,10), (25,2), (25,3), (25,5), (25,6), (25,9)
- [x] `Arena.storyLevelThree()`: `drawn(STORY_LEVEL_THREE).withFixtures(STORY_LEVEL_THREE_FIXTURES)`
- [x] `StoryLevel`: Wert `THREE("Level 3")` nach `TWO` einfügen, dazu in jedem `switch`:
  - `arena()`: `Arena.storyLevelThree()`
  - `startFacing()`: `SOUTH`
  - `next()`: leer
  - `password()`: `UP, RIGHT, DOWN, LEFT`
  - `fields()`: `EventField.of(1, SILENT)`, `EventField.of(2, PINGING)`,
    `EventField.trigger(3, ChainLink.SAFE)`
  - `goalChain()`: `field(1), field(2), SAFE, EXIT`
- [x] `SpokenFields`: Fall `THREE` mit Texten (Test in der Art vorhandener Feldtext-Tests)
  - Feld 1, gruselig: „Geschafft, ich bin im Erdgeschoss. Jetzt schleunigst zum
    Haupteingang und raus hier.“
  - Feld 1, niedlich: „Geschafft, ich bin im Erdgeschoss. Jetzt schnell zum
    Haupteingang und raus hier, bevor mich jemand verknuddelt.“
  - Feld 2, gruselig: „Mist, der Haupteingang ist verbarrikadiert. Hier komme ich nicht
    raus. Im Keller gibt es noch eine Hintertür, aber dafür brauche ich den
    Kellerschlüssel. Der sollte im Pförtnerbüro zu finden sein.“
  - Feld 2, niedlich: „Mist, der Haupteingang ist mit Kuscheltieren zugestapelt. Hier
    komme ich nicht raus. Im Keller gibt es noch eine Hintertür, aber dafür brauche ich
    den Kellerschlüssel. Der sollte im Pförtnerbüro zu finden sein.“
- [x] `LevelBriefingTest`: neue fehlschlagende Tests für die Überschrift
  „Level 3 — Das Erdgeschoss“, beide Stimmungen, den Hinweis und das Passwort
  „Passwort: ↑ → ↓ ←“, jeweils geladen (`StoryArrival.LOADED`).
- [x] `LevelBriefing`: Untertitel „Das Erdgeschoss“ und der Startbildschirm für `THREE`
  - Absatz 1, gruselig: „Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten.
    Mit einem Ruck hält er, die Türen gleiten auf: Erdgeschoss. Es riecht nach
    verschüttetem Bier und kaltem Rauch. Gestern Abend war unten in der Eingangshalle
    eine Party, du hast die Musik bis in den 13. Stock gehört. Jetzt ist es still, bis
    auf ein Stöhnen, das von überall zu kommen scheint. Die Gäste sind noch da.“
  - Absatz 1, niedlich: „Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten.
    Mit einem Ruck hält er, die Türen gleiten auf: Erdgeschoss. Es duftet nach
    Zuckerwatte und Luftballons. Gestern Abend war unten in der Eingangshalle eine
    Party, du hast die Musik bis in den 13. Stock gehört. Jetzt ist es still, bis auf
    ein zufriedenes Schnauben, das von überall zu kommen scheint. Die Gäste sind noch
    da.“
  - Absatz 2 für beide Stimmungen: „Noch pingt nichts. Geh los, und du findest deinen
    Weg.“ Den Satz zum Mitnehmen aus Level 2 ergänzt Phase 3.
- [x] Alle übrigen `switch`-Ausdrücke über `StoryLevel` im Code um `THREE` ergänzen, die
  der Compiler meldet, etwa in `SpokenFields` und `LevelBriefing`.
- [x] `docs/levels/level-3.md`, Erläuterungen: endgültige Texte in beiden Stimmungen,
  Zielkette, Trigger (`EventField.trigger(3, ChainLink.SAFE)`), Passwort, Startbildschirm,
  `E` als Kellertür und der Hinweis, dass Level 3 vorerst das letzte Level ist.
- [x] `docs/levels/legende.md`: Zeile `level-3.md` → `Arena.storyLevelThree()` in der
  Quellentabelle ergänzen. `E` wird zu „Ausgang (Fahrstuhl oder Tür)“.

**Automatisierte Verifikation**:
- [x] Die neuen Tests in `StoryLevelTest`, `LevelBriefingTest`, im Rundentest und der
  Feldtext-Test laufen grün.
- [x] `every_level_can_be_set_up` läuft mit `THREE` grün. Damit baut die Karte samt
  aller Fenster hinter Hindernissen.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft durch (TeaVM-Ausgabe).

**Manuelle Verifikation**:
- [ ] Im Browser „Spiel laden“ mit oben, rechts, unten, links öffnen. Der
  Startbildschirm heißt „Level 3 — Das Erdgeschoss“ und nennt keine mitgenommenen Waffen.
- [ ] Nach dem Start pingt nichts. Ein paar Schritte nach Süden lösen die Ansage von
  Feld 1 aus, danach pingt der Haupteingang.
- [ ] Am Haupteingang sind die Fenster über der Barrikade gedämpft zu hören.
- [ ] Feld 2 spricht den Kellerschlüssel-Text, danach pingt der Tresor.
- [ ] Auf dem Weg durch die Halle zum Tresor passiert auf der Reihe 3 nichts.
- [ ] Nach dem Öffnen klirrt auf dem Rückweg durch die Halle das Südfenster, und der
  Hund bricht herein.
- [ ] Die Kellertür im Westgang pingt und beendet das Level mit „Level 3 geschafft“.
  Der Ergebnisbildschirm führt ins Hauptmenü.
- [ ] Dasselbe einmal im niedlichen Modus mit den niedlichen Texten.

### Phase 3: Level 2 führt zu Level 3

Abhängigkeiten: Phase 2

Level 3 schließt an Level 2 an. Die Tests kommen zuerst.

**Aufgaben**:
- [x] `StoryLevelTest.level_one_leads_to_level_two_and_level_two_to_no_further_level`
  umbenennen in `level_one_leads_to_level_two_level_two_to_level_three_and_level_three_nowhere`
  und anpassen. Er schlägt zunächst fehl.
- [x] `SpokenStatisticsTest`: Nach „Level 2 geschafft“ lautet der Schluss „Tippe, um
  Level 3 zu starten.“ bzw. „Drücke Enter, um Level 3 zu starten.“
- [x] `PlayGameTest`: Vorhandene Annahmen, dass nach Level 2 Schluss ist, auf Level 3
  umstellen. Ein Test prüft, dass Tippen nach „Level 2 geschafft“ den Startbildschirm
  von Level 3 mit `StoryArrival.REACHED` zeigt.
- [x] `LevelBriefingTest`: Level 3 mit `StoryArrival.REACHED` nennt „Waffen und
  Gesundheit hast du aus Level 2 mitgenommen.“ vor „Noch pingt nichts. …“. Bei
  `LOADED` fehlt der Satz.
- [x] `StoryLevel.next()`: `TWO -> Optional.of(THREE)`, `THREE -> Optional.empty()`.
- [x] `LevelBriefing.carriedOver`: Der Satz nennt das Vorgängerlevel, statt „Level 1“
  fest einzusetzen. Level 2 sagt weiter „aus Level 1“, Level 3 „aus Level 2“.
- [x] `docs/notes.txt`: Den Eintrag „Level 3: Erdgeschoss mit großer Eingangshalle …“
  auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] Die angepassten und neuen Tests laufen grün.
- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft grün.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [ ] Level 2 per Passwort laden und bis zum Fahrstuhl spielen. Der Ergebnisbildschirm
  bietet Level 3 an.
- [ ] Nach dem Tippen nennt der Startbildschirm von Level 3 die mitgenommenen Waffen
  und die Gesundheit.
- [ ] Munition und Gesundheit aus Level 2 sind in Level 3 tatsächlich vorhanden.

## Notizen zur Umsetzung

- Fenster: Das Layout in `level-3.md` zeigt an der Westwand nur die Zeilen 1, 4 und 7.
  Auf Rückfrage gilt die Karte, Level 3 hat also 25 Fenster statt 26.
- Sicht auf Fenster: `justBeforeTheWindow` landet bei einem Fenster hinter `m` in der
  Regalkachel, und `canSee` meldet einen Punkt in einem Hindernis als sichtbar, sobald
  der Blick an dessen Kachel endet. `windowsInSightOf` schließt deshalb ausdrücklich
  Fenster aus, deren Raumseite die Sicht versperrt.
- Rundentest: `LevelThreeRoundTest` prüft den Start ohne Ping, Feld 1 beim ersten
  Schritt nach Süden, den Ping von Feld 2 und die Verdrahtung des Triggers (scharf nach
  dem Tresor, Südfenster an `H`). Einen vollständigen Lauf durch die Halle mit 16
  Zombies gibt es nicht; das Verhalten vor und nach dem Tresor deckt `TriggerRoundTest`
  allgemein ab.
- `PlayGameTest.retry_after_the_last_story_level_replays_it` setzte voraus, dass Level 2
  das letzte Level ist. Er prüft jetzt als
  `retry_after_a_story_level_without_a_successor_replays_it` dasselbe am Tresor-Testlevel.

## Verweise

- `docs/levels/level-3.md`, `docs/levels/legende.md`
- `docs/agents/plans/2027-01-01-ereignisfelder.md` (LF-049)
- `docs/agents/plans/2027-01-01-trigger-und-boss-hund.md` (LF-050)
- `src/main/java/lurkingfear/game/domain/StoryLevel.java`
- `src/main/java/lurkingfear/game/domain/Arena.java:558` (`requireFitting`),
  `Arena.java:573` (`liesOnWallEdge`), `Arena.java:541` (`justBeforeTheWindow`)
- `src/main/java/lurkingfear/game/application/SpokenFields.java`
- `src/main/java/lurkingfear/game/application/LevelBriefing.java`
- `src/main/java/lurkingfear/game/application/SpokenSafe.java:10`
- `src/main/java/lurkingfear/game/application/SpokenStatistics.java:126`
