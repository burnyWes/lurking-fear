# Arcade

Norden oben, Zeile 0 unten, Spalte 0 links. Quelle: `Arena.arcade()` und `RoundRules.arcade()`.

## Level

```
Zeile 19   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 18   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 17   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 16   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 15   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 14   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 13   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 12   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 11   0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 10   0 0 0 0 0 0 0 0 0 0 P 0 0 0 0 0 0 0 0 0
Zeile 9    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 8    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 7    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 6    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 5    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 4    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 3    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 2    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 1    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
Zeile 0    0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0 0
           Spalte 0
```

- 0 = Kachel (1 m × 1 m), Leerzeichen = Wand
- P = Spieler (Start)

- Rechteck mit 20 × 20 Kacheln, Wände nur am Rand.
- Der Spieler steht genau in der Mitte des Feldes auf dem Punkt (10 m, 10 m), also auf der Ecke, an der sich die Kacheln (9, 9), (10, 9), (9, 10) und (10, 10) treffen. P ist auf (10, 10) eingezeichnet.
- Zombies und Hunde erscheinen in zufälliger Richtung 0,5 m vor dem Rand und kommen gemischt nach dem Arcade-Zeitplan. Es gibt keinen Ausgang.

## Umgebung

Keine Raumelemente.
