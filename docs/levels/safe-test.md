# Storymodus, Testlevel „Der Tresor“

Norden oben, Zeile 0 unten, Spalte 0 links.

## Level

```
Zeile 2    T 0 0 0 E
Zeile 1    0       0
Zeile 0    P       0
           Spalte 0
```

- 0 = Kachel (1 m × 1 m), Leerzeichen = Wand
- P = Spieler (Start)
- T = Tresor
- E = Ende (Ausgang)

- Quelle: `Arena.storySafeTest()`.
- Erreichbar nur über „Spiel laden“ mit dem Passwort unten, unten, oben, oben.
- Keine Gegner, keine Raumelemente.
- Der Tresor pingt, bis er offen ist. Danach pingt der Ausgang. Vorher beendet der
  Ausgang das Level nicht.
