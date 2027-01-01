# Storymodus, Level 1

-------------------

## Layout

```
              F
            s 0 0 s
            s N N s
            m 0 0 0 F
            0 N N 0
            s s m 0
                  0
                  0
                  0 F
  0               N
  N 0 0 0 N 0 0 0 W
      F       F
```

-------------------

## Positionierung

```
            s 0 P s
            s 0 0 s
            m 0 0 0
            0 0 0 0
            s s m 0
                  1
                  0
                  0
  E               0
  Z 0 0 0 0 0 0 0 0
```

Blick beim Start: Süden

-------------------

## Fundorte

```
            a 0 0 b
            a 0 0 b
            c 0 0 0
            0 0 0 0
            d d e 0
                  0
                  0
                  0
  0               0
  0 0 0 0 0 0 0 0 0
```

Das Apartment ist eingerichtet. Der Weg zur Tür führt am Küchenschrank vorbei: vom Start
drei Schritte nach Süden, einen nach Osten, dann durch die Tür.

- `a` = Schreibtisch, (5, 9) und (5, 8), ohne Fundstück.
  - gruselig: „Mein Schreibtisch. Die Tastatur mit den fühlbaren Punkten, daneben kalter
    Kaffee.“
  - niedlich: „Mein Schreibtisch. Die Tastatur mit den fühlbaren Punkten, daneben ein Becher
    Kakao mit Marshmallows.“
- `b` = Bett, (8, 9) und (8, 8), ohne Fundstück.
  - gruselig: „Mein Bett. Die Decke ist noch zerwühlt, so schnell bin ich aufgesprungen.“
  - niedlich: „Mein Bett. Die Glitzerdecke ist noch zerwühlt, so schnell bin ich
    aufgesprungen.“
- `c` = Schrank, (5, 7), 30 Pistolenkugeln (`Find(PISTOL_ROUNDS, 30)`).
  - gruselig: „Mein Schrank. Im obersten Fach liegt die Schachtel mit 30 Pistolenkugeln, die
    ich für Notfälle aufbewahrt habe.“, danach „Mein Schrank. Nur noch Kleidung.“
  - niedlich: „Mein Schrank. Im obersten Fach liegt die Dose mit 30 Zauberfunken, die ich
    für Notfälle aufbewahrt habe.“, danach „Mein Schrank. Nur noch Kuschelpullis.“
- `d` = Küchenzeile, (5, 5) und (6, 5), ohne Fundstück.
  - gruselig: „Die Küchenzeile. Der Wasserhahn tropft leise.“
  - niedlich: „Die Küchenzeile. Der Wasserhahn tropft leise im Takt eines Kinderlieds.“
- `e` = Küchenschrank, (7, 5), 1 Medikit (`Find(MEDIKIT, 1)`).
  - gruselig: „Der Küchenschrank. Ganz hinten steht mein Verbandskasten. Mit einem Wisch
    mit zwei Fingern nach oben benutze ich es.“, danach „Der Küchenschrank. Nur noch Teller
    und Tassen.“
  - niedlich: „Der Küchenschrank. Ganz hinten steht mein Pflasterkästchen mit
    Regenbogenpflastern. Mit einem Wisch mit zwei Fingern nach oben benutze ich es.“, danach
    „Der Küchenschrank. Nur noch bunte Teller und Tassen.“
  - Am PC endet der Fund mit „Mit der Taste M benutze ich es.“

-------------------

## Erläuterungen

Zielkette: Ausgang. Der Fahrstuhl pingt vom Start an.

Untersuchen (Standardtexte):

- `s`: gruselig „Ein Möbelstück.“, niedlich „Ein Möbelstück mit Glitzeraufklebern.“
- `m`: gruselig „Ein Schrank.“, niedlich „Ein Schrank voller Plüschtiere.“
- Fenster: gruselig „Ein Fenster. Der Regen prasselt gegen die Scheibe.“, niedlich „Ein
  Fenster. Der Regen trommelt ein fröhliches Lied gegen die Scheibe.“

- 1 = Hinweisfeld an der Wohnungstür, wo der Gang nach Süden beginnt.
  - gruselig: „Ich muss hier raus. Geradeaus, bis der Gang endet, dann rechts den langen
    Flur hinunter bis zum Fahrstuhl. Aber vorhin stand etwas vor meiner Tür und hat
    geatmet. Wenn es mir in den Weg kommt, muss ich mich wehren. Ich schaffe das.“
  - niedlich: „Ich muss hier raus. Geradeaus, bis der Gang endet, dann rechts den langen
    Flur hinunter bis zum Fahrstuhl. Aber vorhin stand etwas vor meiner Tür und hat
    geschnaubt. Wenn es mich verknuddeln will, muss ich mich wehren. Ich schaffe das.“
