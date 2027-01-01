# Storymodus, Testlevel „Der Hund“

-------------------

## Layout

```
  0 0 0 0 0
  0       0
  0 0 0 0 0
  0       0
  0 0 0 0 0
      F
```

-------------------

## Positionierung

```
  T 0 0 0 0
  0       0
  3 3 3 3 3
  0       0
  P 0 H 0 E
```

Blick beim Start: Norden

-------------------

## Erläuterungen

Erreichbar nur über „Spiel laden“ mit dem Passwort rechts, rechts, links, links. Es führt
zu keinem anderen Level. Es gibt keine Zombies.

- Zielkette: Tresor, dann Ausgang (`StoryLevel.goalChain()`).
- Feld 3 ist ein Trigger-Feld, scharf nach dem Tresor (`EventField.trigger(3,
  ChainLink.SAFE)`). Auf dem Weg nach Norden zum Tresor passiert auf der Reihe nichts.
- Nach dem Öffnen läuft man rechts herum zurück nach Süden. Betritt man dabei die
  3er-Reihe, klirrt das Fenster an der Südwand von `H`, gedämpft hinter den Wänden.
  0,8 s später landet der Hund bellend in der Mitte von `H`, zwischen Spieler und
  Ausgang, und jagt sofort los.
- Der Ausgang beendet das Level auch, wenn der Hund noch lebt.
