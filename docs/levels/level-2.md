# Storymodus, Level 2

-------------------

## Layout

```
              F
        0 0 0 0 N 0 0 F
        0     0     N
                    0
                  0 0 0 0
                  0 N 0 0 F
                  0 0 0 0
                  0 m m W
                  0 m m 0
    s W 0 0 N 0 0 N 0 0 0 F
                    0
    0               N
  0 0 W             0
  s 0 0 N 0 0 0 N 0 0 F
    F       F
```

-------------------

## Positionierung

```
        0 0 0 0 0 0 0
        E     Z     0
                    0
                  0 0 0 Z
                  0 0 0 0
                  0 0 0 0
                  0 m m 0
                  0 m m 0
    s Z 0 0 0 0 0 0 0 0 0
                    0
    P               0
  0 0 0             0
  s 0 0 0 0 0 0 0 0 0
```

Blick beim Start: Süden

-------------------

## Fundorte

```
        0 0 0 0 0 0 0
        0     0     0
                    0
                  0 0 0 0
                  0 0 0 0
                  0 0 0 0
                  0 d b 0
                  0 d d 0
    c 0 0 0 0 0 0 0 0 0 0
                    0
    0               0
  0 0 0             0
  a 0 0 0 0 0 0 0 0 0
```

Der elfte Stock ist voller Lagerräume und Büros, die seit Langem niemand mehr aufräumt.

- `a` = Rollcontainer (`s`), (0, 0), 30 Pistolenkugeln (`Find(PISTOL_ROUNDS, 30)`).
  - gruselig: „Ein Rollcontainer. In der obersten Schublade liegt eine Schachtel mit 30
    Pistolenkugeln.“, danach „Ein Rollcontainer. Die Schubladen sind leer.“
  - niedlich: „Ein Rollcontainer. In der obersten Schublade liegt eine Dose mit 30
    Zauberfunken.“, danach „Ein Rollcontainer. Nur noch Radiergummis mit Erdbeerduft.“
- `b` = verstaubter Aktenschrank (`m`), (10, 6), 30 Pistolenkugeln
  (`Find(PISTOL_ROUNDS, 30)`).
  - gruselig: „Ein verstaubter Aktenschrank. Zwischen den Ordnern steckt eine Schachtel mit 30
    Pistolenkugeln.“, danach „Ein verstaubter Aktenschrank. Nur noch vergilbte Ordner.“
  - niedlich: „Ein verstaubter Aktenschrank. Zwischen den Ordnern steckt eine Dose mit 30
    Zauberfunken.“, danach „Ein verstaubter Aktenschrank. Nur noch Ordner mit
    Einhornaufklebern.“
- `c` = Tisch (`s`) am Ende der Sackgasse, (1, 4), 1 Medikit (`Find(MEDIKIT, 1)`).
  - gruselig: „Ein Tisch. Darauf steht ein Verbandskasten.“, danach „Ein Tisch. Nur noch
    Staub.“
  - niedlich: „Ein Tisch. Darauf steht ein Pflasterkästchen mit Regenbogenpflastern.“, danach
    „Ein Tisch. Nur noch ein paar Glitzerkrümel.“
- `d` = verstaubte Aktenschränke (`m`), (9, 6), (9, 5) und (10, 5), ohne Fundstück.
  - gruselig: „Verstaubte Aktenschränke. Die Schubladen stehen offen, überall liegen Papiere
    herum.“
  - niedlich: „Verstaubte Aktenschränke. Die Schubladen stehen offen, überall liegen bunte
    Malblätter herum.“

-------------------

## Erläuterungen

Untersuchen (Standardtexte, auch für alle Testlevel):

- `s`: gruselig „Eine Kiste.“, niedlich „Eine Kiste voller Luftballons.“
- `m`: gruselig „Ein Regal voller Kartons.“, niedlich „Ein Regal voller Kuscheltierkartons.“
- Fenster: gruselig „Ein Fenster. Es regnet stark.“, niedlich „Ein Fenster. Es regnet
  stark, aber irgendwo leuchtet ein Regenbogen.“
