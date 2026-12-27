# Tutorial

Norden oben, Zeile 0 unten, Spalte 0 links. Quelle: `Arena.tutorial()` und `RoundRules.tutorial()`.

## Level

```
Zeile 19   0 Z 0
Zeile 18   0 0 0
Zeile 17   0 0 0
Zeile 16   0 0 0
Zeile 15   0 Z 0
Zeile 14   0 0 0
Zeile 13   0 0 0
Zeile 12   0 0 0
Zeile 11   0 0 0
Zeile 10   0 Z 0
Zeile 9    0 0 0
Zeile 8    0 0 0
Zeile 7    0 0 0
Zeile 6    0 0 0
Zeile 5    0 Z 0
Zeile 4    0 0 0
Zeile 3    0 0 0
Zeile 2    0 Z 0
Zeile 1    0 0 0
Zeile 0    0 P 0
           Spalte 0
```

- 0 = Kachel (1 m × 1 m), Leerzeichen = Wand
- P = Spieler (Start)
- Z = Zombie
- E = Ende (Ausgang)

- Rechteck mit 3 × 20 Kacheln, Wände nur am Rand.
- Es steht immer nur ein Zombie im Raum, und er bewegt sich nicht. Die Z-Felder sind die Plätze der Reihe nach: Der erste Zombie erscheint auf (1, 2), nach seinem Tod erscheint 5 s später der nächste auf (1, 5), dann (1, 10), (1, 15) und (1, 19).
- Nach 5 erledigten Zombies ist das Tutorial geschafft. Es gibt keinen Ausgang.

## Umgebung

Keine Raumelemente.
