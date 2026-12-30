# Zufallsmodus

Plan LF-033 (`docs/agents/plans/2026-12-28-zufallsmodus.md`). Lesart der Karten:
`legende.md`.

Jeder Start erzeugt ein neues Level (`MazeGenerator.generate`). Die Regeln stehen hier,
das Beispiel unten ist ein echtes Generatorergebnis (Klein, 3 Zombies).

## Größen

| Größe  | Seitenlänge | Räume | Zombies wählbar | „Zufällig“ würfelt |
|--------|-------------|-------|-----------------|--------------------|
| Klein  | 11 × 11     | 2     | 0 bis 5         | 2 bis 5            |
| Mittel | 17 × 17     | 4     | 0 bis 10        | 4 bis 10           |
| Groß   | 25 × 25     | 7     | 0 bis 15        | 5 bis 15           |

„Zufällig“ würfelt vom Drittel des Höchstwerts (aufgerundet) bis zum Höchstwert
(`LevelSize.fewestRolledZombies`).

## Generatorschritte

1. **Labyrinth:** Tiefensuche („recursive backtracker“) auf den Zellen mit geraden
   Koordinaten. Zwischen zwei verbundenen Zellen wird die ungerade Zwischenkachel Boden.
   Gänge sind 1 m breit, jede Kachel ist erreichbar, es gibt noch keine Schleifen.
2. **Räume:** Rechtecke von 2 × 2 bis 5 × 5 Kacheln, ganz in der Arena, untereinander
   mindestens eine Kachel Abstand. Jede Raumkachel wird Boden. Jeder Raum enthält
   mindestens eine Zelle und damit ein 2 × 2-Bodenquadrat, also eine Schleife. Passt ein
   Raum nach 30 Versuchen nicht, wird das Level neu erzeugt.
3. **Start:** zufällige Gangkachel (nicht in einem Raum).
4. **Ausgang:** Laufwege vom Start per Breitensuche (`Arena.walkingDistancesFrom`). Der
   Ausgang liegt zufällig unter dem Drittel der Kacheln mit dem weitesten Laufweg
   (aufgerundet). Er pingt alle drei Sekunden, gedämpft hinter Wänden.
5. **Zombies:** auf verschiedenen Kacheln, nicht auf dem Ausgang, mindestens 5 Kacheln
   Laufweg vom Start und ohne Sichtlinie zum Start. Sie schlafen, bis sie den Spieler sehen.
   Gibt es zu wenig solche Kacheln, wird das Level neu erzeugt.
6. **Raumklänge** (`FixtureLayout`), in dieser Reihenfolge, jeweils nur mit mindestens 4 m
   Abstand zu allen bereits gesetzten:
   1. Fenster in der Außenwand, Anzahl = max(1, Außenwandlänge / 15 m gerundet). Das
      erste passt immer.
   2. Neonröhre über der Mittelkachel jedes Raums (bei gerader Seitenlänge links unten
      der Mitte). Passt sie nicht, entfällt sie.
   3. 1 oder 2 Tropfen, zuerst in Sackgassen (Gangkachel mit genau einem Bodennachbarn),
      sonst auf beliebigen Gangkacheln. Passt kein einziger, wird das Level neu erzeugt.
   4. Neonröhren an Gangkreuzungen (Gangkachel mit mindestens drei Bodennachbarn).
   Insgesamt höchstens eine Neonröhre je 20 Bodenkacheln.

Nach 50 erfolglosen Versuchen gibt der Generator mit `IllegalStateException` auf. Mit den
wählbaren Zahlen kommt das nicht vor (200 Startwerte je Größe im Test).

Ein großes Level hat im Test höchstens 264 Wandflächen, die Obergrenze im Test ist 300,
damit spätere Änderungen die Last der Wandsummen nicht unbemerkt erhöhen.

## Ranking

Plan LF-040 (`docs/agents/plans/2026-12-28-ranking-im-zufallsmodus.md`). Nur wer den
Fahrstuhl erreicht, bekommt einen Rang (`RandomRanking`). Jeder Wert ist ein Anteil
zwischen 0 und 1 (`Share`), der Rang folgt aus den Schwellen (`Rank`):

- S ab 0,90, A ab 0,75, B ab 0,60, C ab 0,40, darunter D. Gerechnet wird mit dem genauen
  Anteil, angezeigt und angesagt wird abgerundet auf ganze Prozent.
- **Zeit:** Sollzeit T = Bodenkacheln × 1 s, gespielte Zeit t ohne Pausen.
  - t ≤ T → 1
  - T < t < 3 T → 1 − (t − T) / (2 T)
  - t ≥ 3 T → 0
- **Erkundung:** aufgedeckte Bodenkacheln / alle Bodenkacheln (`ExploredMap.exploration`).
- **Zombies:** endgültig getötete Zombies / Zombies im Level. Bei 0 Zombies entfällt der
  Wert.
- **Gesamtrang:** Durchschnitt der vorhandenen Anteile, dieselben Schwellen.

Beispiel mit Sollzeit 3:00 (180 Bodenkacheln):

- 3:36 → 90 % (S)
- 4:30 → 75 % (A)
- 5:24 → 60 % (B)
- 6:36 → 40 % (C)
- ab 9:00 → 0 % (D)

Das Beispiel-Level unten hat 82 Bodenkacheln, also eine Sollzeit von 1:22.

-------------------

## Beispiel-Level (Klein, 3 Zombies)

### Layout

```
                    F
  0 0 0 0 0 0 0 0 0 0 0
                      0
F 0 R R 0 0   0 0 0   0
  0 R R       0   0   0
  0 0 0 0 R R R R 0 0 0
          R R R R     0
  0   0 0 R N R R 0   0 F
  0   0   R R R R 0   0
  N 0 0   R R R R 0   0
  0               0   0
  0 0 0 0 0 0 0 0 0   W
```

### Positionierung

```
  E 0 0 0 0 0 0 0 0 0 0
                      0
  0 0 0 0 Z   0 0 0   0
  0 0 0       Z   0   0
  Z 0 0 0 0 0 0 0 0 0 0
          0 0 0 0     0
  0   0 0 0 0 0 0 0   0
  0   0   0 0 0 0 0   0
  0 0 0   0 0 0 0 0   0
  0               0   0
  0 0 0 0 0 0 P 0 0   0
```

Blick beim Start: Norden

### Erläuterungen

- R = Raumkachel. Das Zeichen gibt es nur in diesem Beispiel, es zeigt die gewürfelten
  Räume: (4, 2) mit 4 × 5 Kacheln und (1, 7) mit 2 × 2 Kacheln.
- Die Neonröhre über (5, 4) hängt in der Mitte des großen Raums, die über (0, 2) an einer
  Gangkreuzung. Der kleine Raum bekommt keine, weil das Fenster bei (0, 8) näher als 4 m
  liegt.
- Der Tropfen auf (10, 0) liegt in einer Sackgasse.
