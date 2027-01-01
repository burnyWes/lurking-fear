---
date: 2027-01-01T22:14:09+00:00
git_commit: 3a2ca85067c6a6f635b97889812091a6b24a30cb
branch: main
story: LF-052
topic: "Fundstücke, Munitionsvorrat und Untersuchen von Hindernissen und Fenstern"
tags: [plan, story, arena, items, arsenal, loadout, map, hud, sounds, docs]
status: done
---

# PLAN: LF-052 — Fundstücke, Munitionsvorrat und Untersuchen

Im Storymodus kann man Hindernisse und Fenster, vor denen man steht, per Wisch nach oben
untersuchen. Manche Hindernisse geben dabei ein Fundstück her: Pistolenkugeln,
Schrotpatronen, ein Medikit oder die Schrotflinte. Die Munition ist im Storymodus
begrenzt, Nachladen nimmt aus dem Vorrat. Auf der Karte sind Bereiche mit Fundstücken rot.

## Akzeptanzkriterien

- Der Wisch nach oben (PC: Taste `I`) spricht im Spiel den Text eines Hindernisses oder
  Fensters, das höchstens 0,5 m vor mir in einem Winkel von ±30° um die Blickrichtung
  liegt. Sonst sagt er wie bisher den Rundenstatus an.
- Bei mehreren Treffern antwortet das, das am nächsten an der Blickrichtung liegt.
- Wände werden nie untersucht.
- Jedes Level hat einen Standardtext für `s`, einen für `m` und einen für Fenster.
  Hindernisse mit einem Buchstaben in der Fundorte-Karte haben eigene Texte.
- Alle Texte gibt es gruselig und niedlich, in der Ich-Form.
- Ein Fundort mit Fundstück sagt beim ersten Untersuchen seinen Text, dann erklingt der
  Aufsammelklang der Fundstückart, und das Fundstück ist im Vorrat. Danach sagt er seinen
  Text „danach“.
- Im Storymodus ist Munition begrenzt. Nachladen füllt das Magazin aus dem Vorrat, so weit
  er reicht, ohne die Patronen im alten Magazin zu verlieren. Bei leerem Vorrat klickt es
  nur (Leer-Klang).
- Tutorial, Arcade und Zufallsmodus bleiben unbegrenzt und haben beide Waffen.
- Neues Spiel: nur die Pistole mit vollem Magazin, kein Vorrat, keine Schrotflinte, kein
  Medikit. Vorrat, Waffen und Medikits werden ins nächste Level mitgenommen.
- Ohne Schrotflinte gibt es keinen Waffenwechsel. Der Wisch nach links sagt „Ich habe nur
  die Pistole.“ (niedlich: „Ich habe nur den Zauberstab.“).
- Die Schrotflinte liegt in Level 3 im Schreibtisch neben dem Tresor, mit vollem Magazin.
- Der Rundenstatus nennt im Storymodus den Vorrat, z. B. „Pistole, 7 von 12 Schuss,
  23 im Vorrat. 3 von 3 Leben.“ Medikits werden mitgezählt, wenn man welche hat:
  „1 Medikit.“
- Das HUD zeigt im Storymodus den Vorrat neben dem Magazin („7 / 23“). Das Waffensymbol
  wird rot, wenn Magazin und Vorrat leer sind.
- Auf der Karte ist rot, wo noch ein Fundstück liegt: der ganze Raum nach
  `Arena.roomAround` oder, im Gang, die Bodenkacheln in höchstens 2 Schritten Entfernung.
  Rot wird nur Erkundetes, und es verschwindet nach dem Aufsammeln.
- Der Wisch nach oben in der Kartenansicht ergänzt „In 2 Bereichen liegt noch etwas.“,
  „In einem Bereich liegt noch etwas.“ oder „Hier liegt nichts mehr.“ Es zählen nur
  rote, also erkundete Bereiche.
- Level 1 ist möbliert, mit 30 Pistolenkugeln im Schrank und einem Medikit im
  Küchenschrank.
- Aufsammelklänge: `sounds/items/pistol-rounds.wav` und `sounds/items/shotgun-shells.wav`
  sind Kopien von `weapons/pistol/reload-02.wav` und `weapons/shotgun/reload-02.wav`.
  `sounds/items/medikit.wav` ist die neue Datei. Die Schrotflinte nimmt
  `weapons/shotgun/switch.wav`.

## Wesentliche Entscheidungen und Abwägungen

1. **Begrenzte Munition nur im Storymodus:** Die anderen Modi bleiben unbegrenzt.
   - Warum: Nur der Storymodus hat Fundstücke.
   - Auswirkung: `Loadout` unterscheidet einen unbegrenzten und einen begrenzten Vorrat.
2. **Start per Passwort:** Level 2 und 3 starten mit voller Pistole, 30 Pistolenkugeln
   im Vorrat und 1 Medikit, aber ohne Schrotflinte.
   - Warum: Das hätte ein aufmerksamer Spieler nach Level 1 sicher bei sich, und man
     beginnt nicht völlig blank.
   - Auswirkung: `StoryLevel.startLoadout()` liefert den Startstand je Level.
3. **Dritte Karte „Fundorte“ je Level-Datei:** Sie zeigt Boden und Hindernisse. Hindernisse
   mit eigenem Text tragen einen Kleinbuchstaben (a bis z, ohne s und m). Kacheln mit
   demselben Buchstaben sind ein Fundort (etwa ein Schreibtisch aus zwei Kacheln).
   - Warum: Die Positionierung ist schon voll mit Hindernissen, Gegnern und Ziffern.
   - Auswirkung: Im Code gibt es eine eigene Zeichnung je Level (`FindSpots.drawn`). Sie
     wird gegen die Hindernisse der Arena geprüft: Ein Buchstabe nur auf Hindernissen,
     jeder Buchstabe braucht eine Festlegung in `StoryLevel.findSpots()` und umgekehrt.
     Sonst startet das Level nicht.
4. **Untersuchen nach Blickrichtung:** höchstens 0,5 m bis zur Kante, ±30° um die
   Blickrichtung, gemessen mit Strahlen aus `Arena`.
   - Warum: Man muss sich dem Ding zuwenden, die Nachbarecke antwortet nicht.
   - Auswirkung: `Arena.inspectableAhead(Position, Angle)` tastet den Fächer in
     Schritten von 5° ab und liefert das nächstliegende Ziel zur Blickmitte.
5. **Rote Bereiche über die vorhandene Raumerkennung:** Es werden keine Räume pro Level
   gepflegt.
   - Warum: Das wolltest du ausdrücklich nicht, und `Arena.roomAround` gibt es schon.
   - Auswirkung: `FindArea` berechnet den Bereich aus den Bodennachbarn des Fundorts.
6. **Medikits werden nur gezählt:** Benutzen und Heilanzeige kommen in einem späteren Plan.
   - Auswirkung: Notizeintrag unter TODO.

## Ausgangslage

- `PlayGame.respondTo` (`application/PlayGame.java:629`) leitet `SWIPE_UP` in allen Phasen
  an `inform()` weiter. Im Spiel (`IN_ROUND`) spricht `inform()` `describeRound()`
  (`PlayGame.java:1037`, `1057`), also den Rundenstatus aus `SpokenStatus`.
- `Loadout` (`domain/Loadout.java`) trägt gezogene Waffe, Magazine und Gesundheit.
  `Loadout.fresh()` gilt für alle Modi und jeden Storystart (`PlayGame.java:760`, `785`,
  `815`). Nach dem Level wird `round.loadout(...)` mitgenommen (`PlayGame.java:1225`).
- `Firearm.reload` (`domain/Firearm.java:58`) füllt immer auf volle Kapazität.
  `Arsenal` hält immer Pistole und Schrotflinte.
- `Arena.drawn` (`domain/Arena.java:232`) liest eine Zeichnung: `s`/`m` werden zu
  `Barrier`, Ziffern zu Feldern, Großbuchstaben zu `TileMark`.
- `Arena.roomAround` (`domain/Arena.java:463`) findet zusammenhängende Raumflächen.
- `ExploredMap.picture` baut `MapPicture` (Boden, Hindernisse, Wände, Ausgang, Ziel),
  `MapCanvas` zeichnet es.
- Das HUD (`infrastructure/page/PageScreen.java:188`) färbt die Schusszahl bei leerem
  Magazin rot (`EMPTY_CLASS`).
- `Mood.java:60` bildet Klänge auf niedliche Klänge ab, `SoundFiles` auf Dateien.

```
Wisch nach oben heute:
  respondTo(SWIPE_UP) -> inform() -> IN_ROUND -> describeRound() -> Rundenstatus
```

## Zielbild

```
Wisch nach oben im Spiel:
  respondTo(SWIPE_UP) -> inform() -> IN_ROUND
      -> round.inspect(now)
           | Inspection.Window          -> Fenstertext des Levels
           | Inspection.Spot(text, Find) -> Text, danach Aufsammelklang, Vorrat wächst
           | Inspection.Plain(Barrier)  -> Standardtext s/m des Levels
           | nichts                     -> Rundenstatus wie bisher
```

Level 1, Apartment nach der Einrichtung (Fundorte-Karte, Start `P` oben):

```
            a 0 P b
            a 0 0 b
            c 0 0 0
            0 0 0 0
            d d e 0
```

HUD im Storymodus, vorher:

```
  [Pistole]  7        ♥ 3
```

nachher:

```
  [Pistole]  7 / 23   ♥ 3
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `FindKind.java` – neu: `PISTOL_ROUNDS`, `SHOTGUN_SHELLS`, `MEDIKIT`, `SHOTGUN`
  - `Find.java` – neu: Record `(FindKind kind, int amount)`
  - `FindSpotLetter.java` – neu: Kleinbuchstabe a bis z ohne s und m, `drawnAs(char)`
  - `FindSpot.java` – neu: Record `(FindSpotLetter letter, Optional<Find> find)` als
    Festlegung je Level
  - `FindSpots.java` – neu: `drawn(List<String>, Arena, List<FindSpot>)` prüft und hält
    Kacheln je Buchstabe. Das Aufsammeln wird hier vermerkt: `take(letter)`,
    `isTaken(letter)`, `spotAt(Tile)`, `remaining()`.
  - `Inspection.java` – neu: sealed Interface mit `Window`, `Spot(FindSpotLetter, boolean
    taken)` und `Plain(Barrier)`
  - `Arena.java` – `inspectableAhead(Position, Angle)` liefert `Optional<Inspected>`:
    Hinderniskachel oder Fenster. Neue Zeichnungen `STORY_LEVEL_ONE`, Fundorte-Zeichnungen
    je Level.
  - `Reserve.java` – neu: `unlimited()`, `limited(pistolRounds, shotgunShells)`,
    `take(WeaponKind, wanted)`, `add(FindKind, amount)`
  - `Loadout.java` – erweitert um `Reserve reserve`, `boolean carriesShotgun`,
    `int medikits`. `fresh()` bleibt für Tutorial, Arcade und Zufall. Neu:
    `storyStart()` (nur Pistole) und `afterFind(Find)`.
  - `Firearm.java` – `reload(now, Reserve)` mit Teilnachladen, neues Ergebnis
    `ReloadAttempt.NO_RESERVE`
  - `Arsenal.java` – kennt den `Reserve` und ob die Schrotflinte da ist.
    `switchWeapon` liefert `Optional`, `arm(WeaponKind.SHOTGUN)` beim Fund.
  - `WeaponStatus.java` – um `Optional<Integer> reserve` und `isExhausted()` erweitert
  - `PlayerStatus.java` – um `medikits` erweitert
  - `Round.java` – `inspect(Moment)` liefert das Untersuchte samt Aufsammelklängen
  - `FindArea.java` – neu: `around(Arena, Set<Tile> spotTiles)` liefert Raum oder
    2-Schritt-Umgebung
  - `ExploredMap.java`, `MapPicture.java` – `findAreas` (nur erkundete Kacheln)
  - `StoryLevel.java` – `findSpots()`, `findDrawing()`, `startLoadout()`
  - `Sound.java`, `Mood.java` – `PICKUP_PISTOL_ROUNDS`, `PICKUP_SHOTGUN_SHELLS`,
    `PICKUP_MEDIKIT`, `PICKUP_SHOTGUN`. Niedlich alle auf `POUCH_RUSTLE_SHORT`.
- `src/main/java/lurkingfear/game/application`
  - `SpokenInspection.java` – neu: Standardtexte je Level, Texte je Fundort, gruselig
    und niedlich
  - `SpokenStatus.java` – Vorrat und Medikits
  - `PlayGame.java` – `inform()` im Spiel zuerst `round.inspect`, Storystart mit
    `StoryLevel.startLoadout()`, Waffenwechsel ohne Schrotflinte
  - `PausedMap.java` – Ansage der roten Bereiche
- `src/main/java/lurkingfear/game/infrastructure`
  - `audio/SoundFiles.java` – Dateien der Aufsammelklänge
  - `page/PageScreen.java` – Vorrat im HUD, rotes Waffensymbol
  - `page/MapCanvas.java` – rote Bereiche
- `src/main/webapp/sounds/items/` – `pistol-rounds.wav`, `shotgun-shells.wav`,
  `medikit.wav` (verschoben aus `sounds/medikit.wav`)

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Untersuchen per Wisch nach oben

Abhängigkeiten: keine

Vor Hindernissen und Fenstern spricht der Wisch nach oben Standardtexte. Fundorte und
Fundstücke gibt es noch nicht.

**Aufgaben**:
- [x] `ArenaTest`: `inspectableAhead` findet ein Hindernis bei 0,4 m geradeaus und bei
  25° seitlich, aber nicht bei 0,6 m, nicht bei 35° und nie eine Wand. Ein Fenster in der
  Wand davor wird gefunden. Bei zwei Treffern gewinnt der nähere zur Blickmitte.
- [x] `Arena.inspectableAhead(Position, Angle)` mit `Inspected` (Hinderniskachel mit
  `Barrier` oder `Fixture` Fenster): Strahlen von −30° bis +30° in Schritten von 5°
  über `obstructionFrom`. Ein Fenster zählt, wenn der Strahl die Wandkante innerhalb von
  `Fixture.windowEdges()` trifft.
- [x] `Inspection` und `Round.inspect(Moment)` (vorerst nur `Window` und `Plain`)
- [x] `SpokenInspection`: Standardtexte je Level, gruselig und niedlich:
  - Level 1: `s` „Ein Möbelstück.“, `m` „Ein Schrank.“, Fenster „Ein Fenster. Der Regen
    prasselt gegen die Scheibe.“
  - Level 2: `s` „Eine Kiste.“, `m` „Ein Regal voller Kartons.“, Fenster „Ein Fenster.
    Es regnet stark.“
  - Level 3: `s` „Ein Stehtisch voller leerer Gläser.“, `m` „Eine Theke.“, Fenster „Ein
    großes Fenster. Draußen tobt der Regen.“
  - Testlevel: die Texte von Level 2
  - niedliche Fassungen im gleichen Ton, etwa „Ein Regal voller Kuscheltierkartons.“
- [x] `PlayGame.inform()` im Spiel: zuerst `round.inspect`, sonst `describeRound()`. Nur
  im Storymodus, andere Modi ohne Hindernisse und Fenster bleiben beim Rundenstatus.
- [x] `PlayGameTest`: Wisch nach oben vor einem Hindernis im `OBSTACLE_TEST` spricht den
  Standardtext, mitten im Raum den Rundenstatus.
- [x] `docs/levels/legende.md`: Abschnitt „Untersuchen“. `level-1.md` bis `level-3.md`:
  Standardtexte unter „Erläuterungen“.
- [x] `notes.txt`: „Auch am Fenster etwas sagen, wenn nach oben geswipt wird“ auf `x`
  setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin `ArenaTest`, `PlayGameTest` und
  `SpokenInspectionTest`.
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Testlevel Hindernisse (Passwort hoch, hoch, runter, runter): vor einer Kiste und
  vor einem Fenster nach oben wischen. Es kommt der Text, einen Schritt zurück der
  Rundenstatus.

### Phase 2: Munitionsvorrat im Storymodus

Abhängigkeiten: keine

Nachladen nimmt im Storymodus aus dem Vorrat. Ein neues Spiel startet nur mit der Pistole.

**Aufgaben**:
- [x] `ReserveTest`: unbegrenzt gibt immer, begrenzt höchstens den Bestand.
- [x] `Reserve` anlegen
- [x] `FirearmTest`: 5 im Magazin und 30 im Vorrat ergeben 12 und 23. Bei leerem Vorrat
  gibt es `NO_RESERVE`, mit unbegrenztem Vorrat verhält sich alles wie heute.
- [x] `Firearm.reload(Moment, Reserve)`: Die Patronen werden beim Abschluss des
  Nachladens aus dem Vorrat genommen, ein abgebrochenes Nachladen nimmt nichts.
  `roundsOnceReloaded` berücksichtigt den Vorrat.
- [x] `ArsenalTest`: Ohne Schrotflinte liefert `switchWeapon` nichts.
- [x] `Loadout` um `reserve`, `carriesShotgun` und `medikits` erweitern. `storyStart()`
  anlegen. `LoadoutTest` anpassen.
- [x] `StoryLevel.startLoadout()`: für `ONE` `storyStart()`, für `TWO` und `THREE`
  Pistole, 30 im Vorrat, 1 Medikit, für Testlevel `fresh()`.
- [x] `PlayGame`: Neues Spiel und Spiel laden nutzen `startLoadout()`. Der Wisch nach
  links ohne Schrotflinte sagt „Ich habe nur die Pistole.“ (niedlich: „Ich habe nur den
  Zauberstab.“).
- [x] `Round.reload`: Bei `NO_RESERVE` kommt der Leer-Klang der Waffe.
- [x] `WeaponStatus` um `reserve` und `isExhausted()` erweitern, `SpokenStatus` nennt
  „23 im Vorrat“ und „1 Medikit“, `SpokenStatusTest` erweitern.
- [x] `PageScreen`: Vorrat als „7 / 23“ im Storymodus. Das Waffensymbol bekommt
  `EMPTY_CLASS`, wenn `isExhausted()`. CSS in `index.html` für das rote Waffensymbol.
- [x] `notes.txt`: „Wenn die Waffe leer ist und keine Ersatzmunition mehr da ist, auch das
  Waffen-Icon rot zeichnen“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin `ReserveTest`, `FirearmTest`, `ArsenalTest`,
  `LoadoutTest`, `SpokenStatusTest` und `PlayGameTest` (neues Spiel ohne
  Waffenwechsel, Arcade mit Waffenwechsel).
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Neues Spiel: 12 Schuss abgeben und nachladen, es klickt nur. Das HUD zeigt
  „0 / 0“, das Waffensymbol ist rot. Der Wisch nach links sagt „Ich habe nur die Pistole.“
- [ ] Arcade: Nachladen und Waffenwechsel wie bisher.

### Phase 3: Fundorte und Aufsammeln

Abhängigkeiten: Phase 1, Phase 2

Fundorte aus der dritten Karte, Aufsammeln mit Klang, die Schrotflinte in Level 3.

**Aufgaben**:
- [x] `FindSpotsTest`: Buchstabe auf Boden, Buchstabe ohne Festlegung, Festlegung ohne
  Buchstabe, `s`/`m` als Buchstabe werden abgelehnt. Zwei Kacheln mit einem Buchstaben
  sind ein Fundort. `take` leert ihn.
- [x] `FindKind`, `Find`, `FindSpotLetter`, `FindSpot`, `FindSpots` anlegen
- [x] `StoryLevel.findDrawing()` und `findSpots()`. Level 3: Schreibtisch `a` auf (4, 7)
  und (4, 6) mit `Find(SHOTGUN, 1)`. Level 1 und 2 vorerst ohne Fundorte.
- [x] `Round`: `FindSpots` beim Start aus dem Level. `inspect` liefert `Spot`. Beim ersten
  Untersuchen eines Fundorts mit Fundstück wandert es in den Vorrat (`Loadout.afterFind`,
  `Arsenal.arm` für die Schrotflinte mit vollem Magazin), und es kommt der Aufsammelklang
  am Hörer.
- [x] `Sound` und `Mood` um die vier Aufsammelklänge erweitern. `SoundFiles` auf
  `items/pistol-rounds.wav`, `items/shotgun-shells.wav`, `items/medikit.wav` und
  `weapons/shotgun/switch.wav`.
- [x] `sounds/items/` anlegen: die beiden `reload-02.wav` kopieren und umbenennen,
  `sounds/medikit.wav` dorthin verschieben. `CREDITS.txt` ergänzen.
- [x] `SpokenInspection`: Texte je Fundort. Level 3, `a`:
  - gruselig: „Der Schreibtisch des Hausmeisters. Darunter klemmt eine Schrotflinte.“,
    danach „Der Schreibtisch des Hausmeisters. Die Halterung darunter ist leer.“
  - niedlich: „Der Schreibtisch des Hausmeisters. Darunter klemmt eine Glitzerkanone.“,
    danach „Der Schreibtisch des Hausmeisters. Nur noch Glitzerstaub.“
- [x] `PlayGameTest`: Im Level 3 vor dem Schreibtisch nach oben wischen, dann erst Text
  und Klang, danach ist der Waffenwechsel möglich. Ein zweiter Wisch sagt den Text
  „danach“ ohne Klang.
- [x] `docs/levels/legende.md`: Aufbau um `## Fundorte` ergänzen, Zeichen und Fundstückarten.
  `level-3.md`: Fundorte-Karte mit Schreibtisch `a`.
- [x] `notes.txt`: „Items durch Swipe nach oben an Hindernissen einsammeln“ auf `x`
  setzen und nach DONE verschieben. Unter TODO ergänzen: „Besseren Aufsammelklang für
  Pistolenkugeln suchen (items/pistol-rounds.wav ist vorerst eine Kopie von
  reload-02.wav).“, dasselbe für Schrotpatronen, und „Klären, wie man ein Medikit benutzt
  und wie man den Vorrat an Heilung sieht und hört (HUD).“

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin `FindSpotsTest`, `LevelThreeRoundTest` und
  `PlayGameTest`.
- [x] Ein Test startet jedes Story-Level und prüft so die Fundorte-Zeichnung gegen die
  Festlegung.
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Level 3 per Passwort: Der Wisch nach links sagt „Ich habe nur die Pistole.“ Am
  Schreibtisch neben dem Tresor nach oben wischen, danach ist die Schrotflinte da.

### Phase 4: Rote Bereiche auf der Karte

Abhängigkeiten: Phase 3

**Aufgaben**:
- [x] `FindAreaTest`: Ein Fundort am Raum ergibt den ganzen Raum samt seinen Hindernissen.
  Im Gang ergibt er die Bodenkacheln in höchstens 2 Schritten Entfernung, nie durch eine
  Wand hindurch. Der Fundort selbst gehört dazu.
- [x] `FindArea.around(Arena, Set<Tile>)` anlegen
- [x] `ExploredMap.picture` und `MapPicture` um `findAreas` erweitern, beschnitten auf
  Erkundetes. Nur Fundorte mit noch nicht aufgesammeltem Fundstück zählen.
- [x] `MapCanvas`: rote Fläche unter Boden und Hindernissen, auch in invertierten Farben
  als exaktes RGB-Komplement.
- [x] `PausedMap`: Der Wisch nach oben ergänzt die Zahl der roten Bereiche.
- [x] `ExploredMapTest` und `PlayGameTest` (Kartenansage) erweitern
- [x] `docs/levels/legende.md`: Abschnitt zur roten Markierung
- [x] `notes.txt`: „Räume auf der Karte rot markieren …“ und „Wie die rote Markierung der
  Räume auf der Karte akustisch anzeigen?“ auf `x` setzen und nach DONE verschieben.

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin `FindAreaTest` und `ExploredMapTest`.
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Level 3: Die Karte zeigt den Raum am Tresor rot, sobald er erkundet ist. Nach dem
  Aufsammeln ist er nicht mehr rot. Die Kartenansage nennt die Zahl.

### Phase 5: Level 1 einrichten

Abhängigkeiten: Phase 3

Vor Beginn dieser Phase legst du deine überarbeitete Fassung der Einrichtung und der
Texte vor. Der folgende Stand ist der Vorschlag aus dem Gespräch.

**Aufgaben**:
- [x] `Arena.STORY_LEVEL_ONE`: Apartment (Spalten 5 bis 8, Zeilen 5 bis 9) mit
  Schreibtisch `s` auf (5, 9) und (5, 8), Bett `s` auf (8, 9) und (8, 8), Schrank `m` auf
  (5, 7), Küchenzeile `s` auf (5, 5) und (6, 5), Küchenschrank `m` auf (7, 5)
- [x] `StoryLevel`: Fundorte-Zeichnung und Festlegung für Level 1
  - `a` Schreibtisch: „Mein Schreibtisch. Die Tastatur mit den fühlbaren Punkten,
    daneben kalter Kaffee.“
  - `b` Bett: „Mein Bett. Die Decke ist noch zerwühlt, so schnell bin ich aufgesprungen.“
  - `c` Schrank, 30 Pistolenkugeln: „Mein Schrank. Im obersten Fach liegt die Schachtel
    mit 30 Pistolenkugeln, die ich für Notfälle aufbewahrt habe.“, danach „Mein Schrank.
    Nur noch Kleidung.“
  - `d` Küchenzeile: „Die Küchenzeile. Der Wasserhahn tropft leise.“
  - `e` Küchenschrank, 1 Medikit: „Der Küchenschrank. Ganz hinten steht mein
    Verbandskasten.“, danach „Der Küchenschrank. Nur noch Teller und Tassen.“
  - niedliche Fassungen im gleichen Ton
- [x] `docs/levels/level-1.md`: Layout, Positionierung und Fundorte-Karte mit Einrichtung
- [x] Tests zu Level 1 anpassen, die über das Apartment laufen (`PlayGameTest`,
  `StoryLevel`-Tests): Der Weg zur Tür führt am Küchenschrank vorbei.
- [x] Plan auf `status: done` setzen, erledigte Notizen prüfen

**Automatisierte Verifikation**:
- [x] `gradlew test` läuft grün, darin ein Test, der in Level 1 Schrank und Küchenschrank
  leert und danach 30 im Vorrat und 1 Medikit meldet.
- [x] `gradlew check -x test` läuft durch.

**Manuelle Verifikation**:
- [ ] Neues Spiel: Im Apartment alle fünf Möbel untersuchen, Munition und Medikit
  aufsammeln. Die Karte zeigt das Apartment rot, bis beides aufgesammelt ist. Im Fahrstuhl
  stehen 30 Kugeln und 1 Medikit im Rundenstatus von Level 2.

## Notizen zur Umsetzung

- `Round.inspect` nimmt die Blickrichtung (`Angle`) statt eines `Moment`, denn die Runde
  kennt die Blickrichtung nur aus `advance`.
- Das Pistolenmagazin fasst 15 Schuss. Die Beispielzahlen der Tests sind darauf umgerechnet
  (5 im Magazin und 30 im Vorrat ergeben 15 und 20).
- Das Arsenal nimmt die Patronen beim Start des Nachladens aus dem Vorrat und gibt sie beim
  Abbruch zurück. Angezeigt und angesagt wird die laufende Ladung noch als Vorrat, nach
  außen verschwinden die Patronen also erst beim Abschluss.
- `Loadout.afterFind` entfällt: `Round` gibt Munition an `Arsenal.stock`, die Schrotflinte an
  `Arsenal.armShotgun` und zählt Medikits selbst. `FindSpots` ist unveränderlich und hängt an
  `RoundRules`, die Runde merkt sich die geleerten Fundorte.
- Das Testlevel Hindernisse hat ein Fenster an der Ostwand neben (6, 0) bekommen, damit die
  manuelle Prüfung am Fenster dort möglich ist.
- Den Ablauf mit Text, Aufsammelklang nach der Ansage und zweitem Text prüft `PlayGameTest`
  am Schrank in Level 1. Der Weg zum Schreibtisch in Level 3 führt durch die ganze Halle
  voller Zombies. Den Fund der Schrotflinte samt Waffenwechsel prüft `FindRoundTest`, ihre
  Lage in Level 3 `FindSpotsTest`.
- Domänentests, die Level 1 nur als Laufgeometrie nutzten, laufen auf einer unmöblierten
  Kopie (`BareLevelOne` im Testverzeichnis).
- `CREDITS.txt` bleibt unverändert: `medikit.wav` ist ein gelieferter Klang, die beiden
  anderen sind Kopien vorhandener Dateien.
- Phase 5 ist ohne vorher vorgelegte Überarbeitung nach dem Vorschlag aus dem Plan
  umgesetzt, die niedlichen Fassungen der Texte sind neu formuliert.

## Verweise

- `docs/agents/plans/2027-01-01-hindernisse.md` – Hindernisse `s` und `m`
- `docs/agents/plans/2027-01-01-ereignisfelder.md` – Muster für Zeichnung und Festlegung
- `docs/agents/plans/2027-01-01-level-3-erdgeschoss.md` – Level 3 mit Tresor
- `docs/levels/legende.md`
