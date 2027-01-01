# Storymodus, Testlevel „Die Felder“

-------------------

## Layout

```
  0 0 0 0 0
          0
          0
          0
  0 0 0 0 0
```

-------------------

## Positionierung

```
  E 0 0 3 3
          0
          0
          0
  P 1 2 0 0
```

Blick beim Start: Osten

-------------------

## Erläuterungen

Erreichbar nur über „Spiel laden“ mit dem Passwort links, links, rechts, rechts. Es führt
zu keinem anderen Level. Es gibt keine Gegner.

- Zielkette: Feld 1, dann Feld 3, dann der Ausgang (`StoryLevel.goalChain()`).
- Feld 1 ist still: Es pingt nicht, man stößt beim Loslaufen darauf. Beim Start pingt
  deshalb nichts.
  - gruselig: „Der Boden unter mir knarzt. Irgendwo weiter vorn muss der Weg
    hinausführen. Ich folge dem Piepen.“
  - niedlich: „Unter meinen Füßen knistert Glitzer. Irgendwo weiter vorn muss der Weg
    hinausführen. Ich folge dem Piepen.“
- Feld 2 ist ein Hinweisfeld. Es wiederholt sich, solange man darauf steht.
  - gruselig: „Hier zieht es eiskalt durch eine Ritze. Ich sollte nicht stehen bleiben.“
  - niedlich: „Hier duftet es nach Zuckerwatte. Ich sollte nicht stehen bleiben.“
- Feld 3 pingt aus der Mitte seiner beiden Kacheln, sobald Feld 1 gesprochen ist.
  - gruselig: „Diese Tür ist verschlossen. Ich muss zum Fahrstuhl am Ende des Gangs.“
  - niedlich: „Diese Tür ist mit Regenbogenband zugeklebt. Ich muss zum Fahrstuhl am
    Ende des Gangs.“
- Danach pingt der Ausgang.
