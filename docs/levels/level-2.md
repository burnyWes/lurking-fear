# Storymodus, Level 2

Norden oben, Zeile 0 unten, Spalte 0 links.

## Level

```
Zeile 13         E 0 0 0 0 0 0
Zeile 12               Z     0
Zeile 11                     0
Zeile 10                   0 0 0 Z
Zeile 9                    0 0 0 0
Zeile 8                    0 0 0 0
Zeile 7                    0     0
Zeile 6                    0     0
Zeile 5        Z 0 0 0 0 0 0 0 0 0
Zeile 4                    0
Zeile 3                    0
Zeile 2    0 0 0           0
Zeile 1    0 0 0 0 0 0 0 0 0
Zeile 0    0 P 0
           Spalte 0
```

- 0 = Kachel (1 m × 1 m), Leerzeichen = Wand
- P = Spieler (Start)
- Z = Zombie
- E = Ende (Ausgang)

- Quelle: `Arena.storyLevelTwo()`.
- Drei Zombies auf (6, 12), (11, 10) und (2, 5). Jeder schläft, bis er den Spieler sieht.
- Der Gang nach Westen ab (8, 5) ist eine Sackgasse. Den Raum von (8, 8) bis (11, 10) erreicht man über zwei Wege, durch Spalte 8 oder durch Spalte 11.

## Umgebung

```
                       F
Zeile 13         0 0 0 0 N 0 0
Zeile 12               0     N
Zeile 11                     0
Zeile 10                   0 0 0 0
Zeile 9                    0 0 N 0 F
Zeile 8                    0 0 0 0
Zeile 7                    0     T
Zeile 6                    0     0
Zeile 5      F 0 0 0 N 0 0 0 0 0 0
Zeile 4                    0
Zeile 3                    N
Zeile 2    0 0 T           0
Zeile 1  F 0 0 0 0 N 0 0 0 0
Zeile 0    0 0 0     F
```

- F = Fenster (liegt in der Wand)
- N = Neonröhre (über der Kachelmitte)
- T = Tropfen (Kachelmitte)

Fenster:

- Westwand bei (0, 1)
- Südwand bei (5, 1)
- Westwand bei (2, 5)
- Ostwand bei (11, 9)
- Nordwand bei (6, 13)

Neonröhren über (4, 1), (8, 3), (5, 5), (10, 9), (9, 12), (7, 13).

Tropfen in der Mitte von (2, 2), (11, 7).
