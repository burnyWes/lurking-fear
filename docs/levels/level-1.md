# Storymodus, Level 1

Norden oben, Zeile 0 unten, Spalte 0 links.

## Level

```
Zeile 9    0 0 0 0 0 0 0 0 Z E
Zeile 8    0
Zeile 7    0
Zeile 6    0
Zeile 5    0
Zeile 4    0
Zeile 3    0
Zeile 2    0 0 0
Zeile 1    0 0 0
Zeile 0    0 P 0
           Spalte 0
```

- 0 = Kachel (1 m × 1 m), Leerzeichen = Wand
- P = Spieler (Start)
- Z = Zombie
- E = Ende (Ausgang)

- Quelle: `Arena.storyLevelOne()`.
- Ein Zombie, der schläft, bis er den Spieler sieht.
- Die Neonröhre über (9, 9) hängt über dem Ausgang.

## Umgebung

```
               F       F
Zeile 9    T 0 0 0 N 0 0 0 0 N
Zeile 8    0
Zeile 7    0
Zeile 6  F 0
Zeile 5    0
Zeile 4    N
Zeile 3    0
Zeile 2  F 0 0 0
Zeile 1    N 0 N
Zeile 0    0 0 0
             F
```

- F = Fenster (liegt in der Wand)
- N = Neonröhre (über der Kachelmitte)
- T = Tropfen (Kachelmitte)

Fenster:

- Nordwand bei (2, 9)
- Nordwand bei (6, 9)
- Westwand bei (0, 6)
- Westwand bei (0, 2)
- Südwand bei (1, 0)

Neonröhren über (4, 9), (9, 9), (0, 4), (0, 1), (2, 1).

Tropfen in der Mitte von (0, 9).
