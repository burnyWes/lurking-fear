# Storymodus, Level 3

-------------------

## Layout

```
                    F F   F F   F F     F     F     F
                  0 0 0 m m m m 0 0 0 0 0 0 0 0 0 0 0 0
  0               0 0 0 0 N N 0 0 0 0 N 0 N N 0 N N 0 0 F
  0 N             0 0 0 0 0 0 0 0 0 0               N 0
  m N             0 0   0 0 0 0   0 0               s 0 
F m 0     s 0 0   0 0 0 0 N N 0 0 0 0     0         m 0 F
  m N     s N 0   0 0 0 N 0 0 N 0 0 0     0         N 0
  0 N     0 0 0 N 0 0 N 0 0 0 0 N 0 0     0         N m
F 0 0             0 0 0 N 0 0 N 0 0 0     N 0       0 0 F
  m N     0 N     0 0 0 0 N N 0 0 0 0       0       N 0 
  0 N       0     0 0   0 0 0 0   0 0       0       N 0
F 0 0 N N 0 0 m m 0 0 0 0 0 0 0 0 0 0       N 0 N N 0 0 F
  0 s s s 0 N 0 0 0 0 0 0 0 0 0 0 0 0       0 0 0 0 0 0
    F     F     F     F   F F   F             F     F 
```

-------------------

## Positionierung

```
                  0 Z 0 m m m m 0 0 0 0 0 0 Z 0 0 0 0 0
  E               0 0 0 0 2 2 0 0 0 0 0 0 0 0 Z 0 0 0 0
  0 0             0 0 0 0 0 0 Z 0 0 0               0 0
  m 0             0 0   0 0 0 0   0 0               s 0 
  m 0     s T 0   0 0 0 0 0 0 0 Z 0 0     P         m Z
  m 0     s Z 0   0 0 0 0 0 0 0 0 0 0     1         0 0
  0 0     0 0 0 0 0 Z 0 0 0 0 0 0 0 0     0         0 m
  Z 0             3 3 3 3 3 3 3 3 3 3     0 0       Z 0 
  m 0     Z 0     0 0 0 Z 0 0 0 0 0 0       0       0 0 
  0 0       0     0 0   0 0 0 Z   0 0       0       0 Z
  0 0 0 0 Z 0 m m 0 0 0 0 0 0 0 0 0 0       0 0 0 0 0 0
  0 s s s 0 0 0 0 0 0 0 0 0 H 0 0 0 0       0 0 0 0 Z 0
```

Blick beim Start: Süden

-------------------

## Erläuterungen

Zielkette: Feld 1 → Feld 2 → Tresor → Ausgang. Beim Start pingt nichts.

- 1 = stilles Kettenfeld, Sackgasse direkt südlich des Starts.
  - gruselig: „Geschafft, ich bin im Erdgeschoss. Jetzt schleunigst zum Haupteingang und
    raus hier.“
  - niedlich: „Geschafft, ich bin im Erdgeschoss. Jetzt schnell zum Haupteingang und raus
    hier, bevor mich jemand verknuddelt.“
  - Nach dem Ende der Ansage pingt Feld 2.
- 2 = pingendes Kettenfeld am Haupteingang unter der Barrikade, pingt aus der Mitte
  seiner beiden Kacheln.
  - gruselig: „Mist, der Haupteingang ist verbarrikadiert. Hier komme ich nicht raus. Im
    Keller gibt es noch eine Hintertür, aber dafür brauche ich den Kellerschlüssel. Der
    sollte im Pförtnerbüro zu finden sein.“
  - niedlich: „Mist, der Haupteingang ist mit Kuscheltieren zugestapelt. Hier komme ich
    nicht raus. Im Keller gibt es noch eine Hintertür, aber dafür brauche ich den
    Kellerschlüssel. Der sollte im Pförtnerbüro zu finden sein.“
  - Danach pingt der Tresor `T` im Pförtnerbüro. Geöffnet sagt er
    - gruselig: „Der Tresor ist offen. Darin liegt ein Schlüssel an einem Anhänger mit
      einem eingeprägten K. Das ist der Kellerschlüssel! Damit komme ich durch die
      Hintertür im Keller endlich raus aus diesem Gebäude. Jetzt schnell zur Kellertür.“
    - niedlich: „Der Tresor ist offen. Darin liegt ein Schlüssel an einem Plüschherz mit
      einem aufgestickten K. Das ist der Kellerschlüssel! Damit komme ich durch die
      Hintertür im Keller endlich raus aus diesem Gebäude. Jetzt schnell zur Kellertür,
      bevor mich noch jemand verknuddelt.“
    - Dann pingt der Ausgang.
- 3 = Trigger-Feld quer durch die Halle (`EventField.trigger(3, ChainLink.SAFE)`). Es wird
  erst scharf, wenn der Tresor offen ist. Dann klirrt das Südfenster an `H`, und 0,8 s
  später bricht der Boss-Hund herein.
- `E` ist hier die Tür zum Keller. Level 3 ist vorerst das letzte Level, der
  Ergebnisbildschirm führt zurück ins Hauptmenü.

Passwort: oben, rechts, unten, links.

Startbildschirm „Level 3 — Das Erdgeschoss“:

- gruselig: „Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten. Mit einem Ruck
  hält er, die Türen gleiten auf: Erdgeschoss. Nur noch durch die Eingangshalle, dann bist
  du draußen. Doch die Halle klingt falsch. Unter deinen Schuhen knirschen Scherben, es
  riecht nach kaltem Rauch und nach etwas Süßlichem, über das du nicht nachdenken willst.
  Regen trommelt gegen die großen Fenster. Und dazwischen stöhnt es, nicht an einer
  Stelle, sondern von überall. Hier unten sind viele von ihnen.“
- niedlich: „Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten. Mit einem Ruck
  hält er, die Türen gleiten auf: Erdgeschoss. Nur noch durch die Eingangshalle, dann bist
  du draußen. Doch die Halle klingt seltsam. Unter deinen Schuhen knistert Konfetti, es
  duftet nach Zuckerwatte und frisch gemähter Wiese. Regen trommelt gegen die großen
  Fenster. Und dazwischen schnaubt es zufrieden, nicht an einer Stelle, sondern von
  überall. Hier unten sind viele von ihnen.“
- danach in beiden Stimmungen: „Noch pingt nichts. Geh los, und du findest deinen Weg.“
