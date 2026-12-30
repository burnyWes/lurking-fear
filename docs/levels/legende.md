# Legende der Level-Karten

-------------------

## Aufbau einer Level-Datei

Jede Level-Datei in `docs/levels/` hat dieselben Abschnitte, jeweils mit einer Linie aus
Bindestrichen davor:

1. Titel
2. `## Layout` — Boden, Wände und Raumelemente (Klangquellen)
3. `## Positionierung` — Spielgeschehen: Start, Gegner, Ausgang, Tresor, Ereignisfelder.
   Darunter die Zeile „Blick beim Start“.
4. `## Erläuterungen` — nur, wenn es etwas zu erklären gibt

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
- `F` — Fenster. Es steht auf der Wandstelle neben der Kachel, deren Wand es trägt: links
  oder rechts davon in derselben Zeile, über der obersten oder unter der untersten Zeile
  in einer eigenen Zeile. Das Fenster liegt in der Mitte dieser Wandkante.
- `N` — Neonröhre über der Kachelmitte
- `W` — Wasser: eine Tropfstelle in der Kachelmitte

-------------------

## Zeichen in der Positionierung

- `0` — Boden
- `P` — Spieler (Start in der Kachelmitte)
- `Z` — Zombie
- `E` — Ausgang (Fahrstuhl)
- `T` — Tresor
- `1` bis `9` — Ereignisfelder. Was dort passiert, steht unter „Erläuterungen“. Im Spiel
  werden sie noch nicht ausgewertet, dort sind sie normaler Boden.

-------------------

## Blick beim Start

Die Zeile „Blick beim Start: <Richtung>“ nennt die Weltrichtung, die beim Start „vorne“
ist. Wer nach dem Start geradeaus läuft, läuft in diese Richtung.

-------------------

## Allgemeine Regeln

- Zombies im Storymodus und im Zufallsmodus schlafen, bis sie den Spieler sehen.
- Der Ausgang pingt alle drei Sekunden, gedämpft hinter Wänden.
- Hat ein Level einen Tresor, pingt zuerst der Tresor. Erst nach dem Öffnen pingt der
  Ausgang, vorher beendet er das Level nicht.

-------------------

## Quellen im Code

| Level-Datei    | Quelle                                         |
|----------------|------------------------------------------------|
| `tutorial.md`  | `Arena.tutorial()`, `RoundRules.tutorial()`    |
| `arcade.md`    | `Arena.arcade()`, `RoundRules.arcade()`        |
| `level-1.md`   | `Arena.storyLevelOne()`                        |
| `level-2.md`   | `Arena.storyLevelTwo()`                        |
| `safe-test.md` | `Arena.storySafeTest()`                        |
| `zufall.md`    | `MazeGenerator.generate`                       |

Die Startrichtung eines Story-Levels steht in `StoryLevel.startFacing()`. Alle anderen
Modi starten mit Blick nach Norden.
