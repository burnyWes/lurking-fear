# Legende der Level-Karten

-------------------

## Aufbau einer Level-Datei

Jede Level-Datei in `docs/levels/` hat dieselben Abschnitte, jeweils mit einer Linie aus
Bindestrichen davor:

1. Titel
2. `## Layout` — Boden, Wände und Raumelemente (Klangquellen)
3. `## Positionierung` — Spielgeschehen: Start, Gegner, Ausgang, Tresor, Ereignisfelder.
   Darunter die Zeile „Blick beim Start“.
4. `## Fundorte` — Boden, Hindernisse und Fundorte, nur wenn das Level Fundorte hat.
   Darunter je Fundort seine Fundstücke und Texte.
5. `## Erläuterungen` — nur, wenn es etwas zu erklären gibt

Es sind zwei Karten, weil eine Kachel Spielgeschehen und Klangquelle zugleich tragen kann,
zum Beispiel eine Neonröhre über einem Zombie.

-------------------

## Lesart

- Norden ist oben.
- Die unterste Kartenzeile ist Zeile 0, die linke Kachelspalte ist Spalte 0. Koordinaten
  werden als (Spalte, Zeile) geschrieben.
- Eine Kachel ist 1 m × 1 m.
- Kacheln sind durch ein Leerzeichen getrennt. Ein Leerzeichen an einer Kachelstelle ist
  Wand.
- Links stehen zwei Zeichen Rand, damit ein Fenster an der Westwand von Spalte 0 Platz
  hat.

-------------------

## Zeichen im Layout

- `0` — Boden
- `s` — kleines Hindernis, etwa eine Kiste
- `m` — mittleres Hindernis, etwa ein Regal
- `F` — Fenster. Es steht auf der Wandstelle neben der Kachel, deren Wand es trägt: links
  oder rechts davon in derselben Zeile, über der obersten oder unter der untersten Zeile
  in einer eigenen Zeile. Das Fenster liegt in der Mitte dieser Wandkante.
- `N` — Neonröhre über der Kachelmitte, auch über einem Hindernis
- `W` — Wasser: eine Tropfstelle in der Kachelmitte, nur auf Boden

-------------------

## Zeichen in der Positionierung

- `0` — Boden
- `s`, `m` — Hindernisse wie im Layout. Sie stehen in beiden Karten, damit man beim
  Platzieren der Gegner sieht, wo sie stehen.
- `P` — Spieler (Start in der Kachelmitte)
- `Z` — Zombie
- `E` — Ausgang (Fahrstuhl oder Tür)
- `T` — Tresor
- `H` — Einstieg des Boss-Hundes, Boden. Höchstens einmal je Level, nur zusammen mit einem
  Trigger-Feld. An einer Kante dieser Kachel muss im Layout ein Fenster hängen: Dort
  klirrt das Glas, und der Hund landet in der Mitte der Kachel.
- `1` bis `9` — Ereignisfelder. Alle Kacheln mit derselben Ziffer bilden ein Feld. Was
  dort passiert, steht unter „Erläuterungen“. Im Spiel legt `StoryLevel.fields()` die Art
  jedes Feldes fest und `StoryLevel.goalChain()` die Zielkette. Jede gezeichnete Ziffer
  braucht eine Festlegung und umgekehrt, sonst startet das Level nicht.

-------------------

## Zeichen in den Fundorten

- `0` — Boden
- `s`, `m` — Hindernisse ohne eigenen Text, wie im Layout
- `a` bis `z` außer `s` und `m` — Fundort auf einem Hindernis. Alle Kacheln mit demselben
  Buchstaben bilden einen Fundort, etwa einen Schreibtisch aus zwei Kacheln. Im Spiel legt
  `StoryLevel.findSpots()` fest, was dort liegt, und `StoryLevel.findDrawing()` enthält die
  Karte. Ein Buchstabe nur auf einem Hindernis, und jeder Buchstabe braucht eine
  Festlegung und umgekehrt, sonst startet das Level nicht.

Fundstückarten (`FindKind`):

- `PISTOL_ROUNDS` — Pistolenkugeln für den Vorrat, Klang `items/pistol-rounds.wav`
- `SHOTGUN_SHELLS` — Schrotpatronen für den Vorrat, Klang `items/shotgun-shells.wav`
- `MEDIKIT` — Medikit, wird vorerst nur gezählt, Klang `items/medikit.wav`
- `SHOTGUN` — die Schrotflinte mit vollem Magazin, Klang `weapons/shotgun/switch.wav`

Ein Fundort mit Fundstück sagt beim ersten Untersuchen seinen Text, dann erklingt der
Aufsammelklang, und das Fundstück ist im Vorrat. Danach sagt er seinen Text „danach“. Ein
Fundort ohne Fundstück hat nur einen Text. Im niedlichen Modus klingt jedes Aufsammeln wie
`cute/weapons/pouch-short.wav`.

-------------------

## Rote Bereiche auf der Karte

Auf der Karte in der Pause ist rot, wo noch ein Fundstück liegt: der ganze Raum um den
Fundort (nach `Arena.roomAround`, samt seinen Hindernissen) oder, im Gang, der Fundort
und die Bodenkacheln in höchstens zwei Schritten Entfernung, nie durch eine Wand hindurch.
Rot wird nur, was schon erkundet ist, und es verschwindet nach dem Aufsammeln. Fundorte
ohne Fundstück färben nichts.

Der Wisch nach oben in der Kartenansicht (PC: Taste `I`) ergänzt im Storymodus „In 2
Bereichen liegt noch etwas.“, „In einem Bereich liegt noch etwas.“ oder „Hier liegt
nichts mehr.“ Es zählen nur rote, also erkundete Bereiche.

Die Umgebungsansage in der Pause (Zwei-Finger-Tipp, PC: Taste `U`) nennt die roten
Bereiche am Ende, nach Ziel und Ausgang (seit LF-053): „Hier liegt noch etwas.“, wenn man
auf einer roten Kachel steht, danach die übrigen roten Bereiche nach Entfernung sortiert,
gemessen bis zur nächsten roten Kachel: „Fundbereich hinten rechts, 12 Meter.“ bzw.
„Fundbereiche hinten rechts 12 Meter, links 20 Meter.“ Die Richtungen folgen der
Einstellung Kompass oder relativ. Ohne rote Bereiche bleibt die Ansage unverändert.

-------------------

## Munition und Vorrat

- Im Storymodus ist Munition begrenzt. Nachladen füllt das Magazin aus dem Vorrat, so weit
  er reicht; die Patronen im alten Magazin bleiben erhalten. Bei leerem Vorrat klickt es
  nur. Tutorial, Arcade und Zufallsmodus bleiben unbegrenzt und haben beide Waffen.
- Neues Spiel: nur die Pistole mit vollem Magazin, kein Vorrat, keine Schrotflinte, kein
  Medikit. Per Passwort beginnen Level 2 und 3 mit voller Pistole, 30 Pistolenkugeln im
  Vorrat und 1 Medikit, ohne Schrotflinte.
- Vorrat, Waffen und Medikits werden ins nächste Level mitgenommen.

-------------------

## Feldarten

- Stilles Kettenfeld: spricht einmal, wenn es an der Reihe ist und man es betritt, und
  setzt die Zielkette weiter. Es pingt nicht.
- Pingendes Kettenfeld: wie ein stilles, pingt aber aus der Mitte seiner Kacheln, solange
  es an der Reihe ist. Diese Mitte muss auf Boden liegen.
- Hinweisfeld: gehört nicht zur Kette, pingt nie und spricht, sobald man es betritt, und
  wieder 10 s nach dem Ende jeder Ansage, solange man darauf steht.
- Trigger-Feld: gehört nicht zur Kette, pingt nie, spricht nie und erscheint nie auf der
  Karte. Es ist sofort scharf oder erst, wenn ein genanntes Kettenglied erreicht ist, etwa
  der Tresor. Steht man scharf darauf, löst es genau einmal aus: Das Fenster an `H`
  klirrt, 0,8 s später bricht der Boss-Hund herein. Höchstens ein Trigger-Feld je Level.

Feldtexte stehen in der Ich-Form (innerer Monolog), Startbildschirme in der Du-Form
(Erzähler). Jeder Feldtext hat eine gruselige und eine niedliche Fassung.

-------------------

## Hindernisse

Ein Hindernis belegt eine ganze Kachel und ist kein Boden.

- Laufen: Spieler, Zombies und Hunde laufen weder auf noch durch ein Hindernis, auch nicht
  beim Schubsen, beim Rückstoß oder beim Sprung des Hundes. Die Wegfindung führt außen
  herum. Wer dagegen läuft, hört den Anstoß wie an einer Wand.
- Kleines Hindernis `s`: Man sieht und schießt darüber hinweg, es dämpft keine Klänge,
  und Fenster sowie Licht dahinter bleiben sichtbar. Gegner dahinter wachen auf.
- Mittleres Hindernis `m`: Bei Sicht, Schüssen, Dämpfung und Licht wirkt es wie eine Wand.
- Eine Neonröhre darf über einem Hindernis hängen. Eine Tropfstelle auf einem Hindernis
  und ein Fenster zwischen Boden und Hindernis lehnt das Spiel ab.
- Ein Fenster an einer Außenwand darf auch hinter einem Hindernis hängen. Hinter `m` ist
  es gedämpft und unsichtbar, über `s` hinweg frei.

-------------------

## Untersuchen

Im Storymodus untersucht der Wisch nach oben (PC: Taste `I`) das Hindernis oder Fenster,
vor dem man steht: höchstens 0,5 m bis zu seiner Kante und höchstens 30° links oder rechts
der Blickrichtung. Liegen mehrere davor, antwortet das, das der Blickrichtung am nächsten
liegt. Wände werden nie untersucht. Liegt nichts davor, sagt der Wisch wie bisher den
Rundenstatus an.

Jedes Level hat einen Standardtext für `s`, einen für `m` und einen für Fenster, jeweils
gruselig und niedlich in der Ich-Form. Sie stehen unter „Erläuterungen“. Die Testlevel
sprechen die Texte von Level 2.

-------------------

## Blick beim Start

Die Zeile „Blick beim Start: <Richtung>“ nennt die Weltrichtung, die beim Start „vorne“
ist. Wer nach dem Start geradeaus läuft, läuft in diese Richtung.

-------------------

## Allgemeine Regeln

- Zombies im Storymodus und im Zufallsmodus schlafen, bis sie den Spieler sehen.
- Jedes Story-Level hat eine Zielkette aus Feldern, Tresor und Ausgang, der Ausgang ist
  das letzte Glied. Nur das aktuelle Glied pingt, alle drei Sekunden und gedämpft hinter
  Wänden, und zwar nur Tresor, Ausgang und pingende Felder. Der Ausgang beendet das Level
  erst, wenn er an der Reihe ist.

-------------------

## Quellen im Code

| Level-Datei    | Quelle                                         |
|----------------|------------------------------------------------|
| `tutorial.md`  | `Arena.tutorial()`, `RoundRules.tutorial()`    |
| `arcade.md`    | `Arena.arcade()`, `RoundRules.arcade()`        |
| `level-1.md`   | `Arena.storyLevelOne()`                        |
| `level-2.md`   | `Arena.storyLevelTwo()`                        |
| `level-3.md`   | `Arena.storyLevelThree()`                      |
| `safe-test.md` | `Arena.storySafeTest()`                        |
| `field-test.md`| `Arena.storyFieldTest()`                       |
| `obstacle-test.md` | `Arena.storyObstacleTest()`                |
| `dog-test.md`  | `Arena.storyDogTest()`                         |
| `zufall.md`    | `MazeGenerator.generate`                       |

Die Startrichtung eines Story-Levels steht in `StoryLevel.startFacing()`. Alle anderen
Modi starten mit Blick nach Norden.
