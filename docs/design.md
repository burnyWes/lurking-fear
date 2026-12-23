# Lurking Fear – Design

## Messungen auf dem iPhone

Machbarkeits-Durchstich LF-001 (`docs/agents/plans/2026-12-21-machbarkeits-durchstich.md`).
Gemessen als Web-App in Safari auf dem iPhone, mit Kopfhörern, Seite unter
`https://burnywes.github.io/lurking-fear/`.

| Messung | Frage | Ergebnis | Datum |
|---|---|---|---|
| M1 | Ist die Richtung hörbar, werden vorne und hinten verwechselt? | ✔ etwa 5° mittlere Abweichung, keine Verwechslung | 2026-12-22 |
| M2 | Ist Web Audio bei gestelltem Lautlos-Schalter hörbar? | ✘ nicht zusammen mit Sprache | 2026-12-22 |
| M3 | Ist die eigene Sprachausgabe verständlich und bei Lautlos hörbar? | ✔ verständlich und hörbar | 2026-12-21 |
| M4 | Wie genau kann man mit dem Gyroskop zielen? | ✔ 2–3°, kritischer Treffer ±2° | 2026-12-22 |
| M5 | Werden die fünf Gesten ohne VoiceOver erkannt? | ✔ zuverlässig erkannt | 2026-12-21 |

### M1 – Richtungstest

- ✔ Acht Richtungen in zufälliger Reihenfolge, der Spieler dreht sich zum Geräusch und
  wischt nach unten. Die mittlere Abweichung lag bei etwa 5°.
- Vorne und hinten wurden nie verwechselt, sie waren immer gut zu unterscheiden.
- Voraussetzung: `navigator.audioSession.type = 'ambient'` (siehe M2).
- Folgerung: Die Richtung einer Tonquelle ist über HRTF mit Kopfhörern gut hörbar und
  bleibt beim Drehen im Raum stehen.

### M2 – Lautlos-Schalter

- Am 2026-12-21 war ein einzelner HRTF-Rauschstoß mit
  `navigator.audioSession.type = 'playback'` bei gestelltem Lautlos-Schalter hörbar.
- ✘ Im Richtungstest zeigte sich: `playback` ist nicht mischbar. Sobald `speechSynthesis`
  spricht, bleibt der `AudioContext` im Zustand `interrupted` und das Rauschen verstummt.
  Auch Anhalten und Fortsetzen des Kontexts holt es nicht zurück.
- Mit `ambient` laufen Rauschen und Sprache gemeinsam, dafür gilt der Lautlos-Schalter.
- Entscheidung: Das Spiel nutzt `ambient`. Das iPhone darf beim Spielen nicht auf
  lautlos stehen; das ist in Ordnung.

### M3 – Sprachausgabe

- ✔ Die Ansagen über `speechSynthesis` mit deutscher Stimme (`de-DE`) sind verständlich
  und bei gestelltem Lautlos-Schalter hörbar.
- Die erste Ansage kommt aus dem Tipp auf „Spiel starten“ heraus. Jede neue Ansage
  bricht die laufende ab, damit Gesten sofort Rückmeldung bekommen.
- Folgerung: Das Spiel braucht VoiceOver im Spiel nicht und spricht selbst.

### M4 – Zielgenauigkeit

- ✔ Die Quelle steht fest 90° rechts, zehn Schüsse, nach jedem Schuss dreht sich der
  Spieler etwas weg. Angesagt wurden Werte von etwa 2° und 3° (mittlere Abweichung und
  Streuung beziehungsweise Median, die Zuordnung ist nicht mehr sicher).
- Entscheidung: Ein kritischer Treffer lag zuerst innerhalb von ±3° um die Tonquelle.
- Am 2026-12-23 waren Kopfschüsse beim Spielen zu leicht. Die Kopfbreite in
  `ShotOutcome` sinkt deshalb von 0,2 m auf 0,14 m. Das sind ±2° in 2 m Abstand, am
  unteren Rand der gemessenen Genauigkeit.

### M5 – Gesten ohne VoiceOver

- ✔ Wischen nach unten, rechts und links sowie Tippen oben und unten werden nach dem
  Ausschalten von VoiceOver zuverlässig erkannt und angesagt.
- Schwellen (`GestureThresholds.standard()`): Tippen höchstens 20 px und 400 ms, Wischen
  mindestens 60 px und höchstens 1000 ms, die Hauptachse mindestens doppelt so lang wie
  die Nebenachse.
- Folgerung: Die geplante Steuerung aus `docs/notes.txt` lässt sich ohne VoiceOver
  umsetzen. Der Wechsel geschieht per Dreifachklick nach dem Start.

## Hauptmenü

Plan LF-005 (`docs/agents/plans/2026-12-23-hauptmenue.md`).

### Ablauf

- Nach „Spiel starten“ wird erklärt, wie man VoiceOver ausschaltet. Das erste Tippen
  legt „vorne“ fest und öffnet das Hauptmenü. Beim Öffnen ist Tutorial ausgewählt.
- Ausgewählt wird durch Drehen, bestätigt durch Tippen oben oder unten. Wischen bewirkt
  im Menü nichts. Tippen ohne Auswahl bittet, sich nach vorne zurückzudrehen.
- Der Start einer Runde legt „vorne“ neu fest. Nach der Statistik öffnet das Tippen
  wieder das Menü, ebenfalls mit neuem „vorne“.
- Tutorial startet die Tutorial-Runde mit kurzer Erklärung der Gesten. Arcade startet
  die Arcade-Runde (siehe „Arcade“), angesagt wird nur „Arcade-Modus“.

### Bereiche

- Jeder Menüpunkt hat einen festen Bereich von 30° (`MainMenu.ITEM_WIDTH`), von vorne
  nach rechts aneinandergereiht und ohne Lücke:
  - Tutorial: −15° bis +15°
  - Arcade: +15° bis +45°
- Außerhalb von −15° bis +45° ist nichts ausgewählt. Weitere Punkte (Story,
  Options) werden rechts angehängt.
- Zuerst waren es 45°. Beim Testen am 2026-12-23 wirkten sie zu breit.

### Haltezuschlag

- Der ausgewählte Punkt bleibt ausgewählt, bis man 5° über seine Grenze hinausdreht
  (`MainMenu.HOLD_MARGIN`). Von außerhalb wird an der Nenngrenze ausgewählt.
- Warum: Ohne den Zuschlag flackert die Auswahl im Takt des Handzitterns, so wie der
  Sichtkegel in `straight-line-navigation` (Eintritt bei 20°, Austritt bei 25°,
  `../straight-line-navigation/docs/design.md`, Abschnitt 4.1).
- Ein Wechsel wird mit dem Namen angesagt („Tutorial“, „Arcade-Modus“), der auch auf dem
  Bildschirm steht.

## Arcade

Plan LF-006 (`docs/agents/plans/2026-12-23-arcade-level.md`).

### Feld und Plätze

- Das Feld hat 20×20 Kacheln zu je 1 m (`Arena.arcade()`).
- Der Spieler steht genau im Mittelpunkt bei (10 | 10) (`Arena.middle()`), nicht in
  einer Kachelmitte.
- Der Zombie erscheint vorne bei (10 | 19,5), in der Mitte der Randkachel geradeaus
  (`Arena.frontEdgeStraightAheadOf`). `topMiddle()` läge bei 20 Spalten auf
  (10,5 | 19,5) und damit schräg vor dem Spieler.

### Zombies

- Ein Zombie verträgt zufällig 4 bis 8 Treffer, gewürfelt beim Erscheinen
  (`ZombieKind.arcade()`). Ein Kopfschuss tötet sofort.
- Der nächste Zombie erscheint zufällig 3 bis 6 s nach dem Tod des vorigen, wieder an
  derselben Stelle.
- Die Runde hat kein Abschussziel. Sie endet nur durch den Tod des Spielers.

### Bewegung

- Der Zombie läuft sofort nach dem Erscheinen los, gleichmäßig mit 0,5 m/s geradewegs
  auf den Spieler zu (`ZombieKind.arcade()`, `Zombie.closeInOn`). Von vorne braucht er
  etwa 18 s.
- Die Bewegung ist flüssig und nicht an Kacheln gebunden. Jeder Frame rückt ihn um die
  seit dem letzten Frame vergangene Zeit vor, höchstens bis auf Beißweite (0,5 m).
- Treffer halten ihn nicht auf.
- Stöhnen und Schlurfen erklingen an seiner aktuellen Stelle. Schüsse werden gegen die
  Stelle gewertet, an der er im letzten Frame stand. Ein näherer Zombie wird also
  früher getroffen.
- Der Tutorial-Zombie hat 0 m/s und bleibt deshalb ohne Sonderfall stehen.

### Biss und Tod

- Bei 0,5 m Abstand beißt der Zombie (`Zombie.closeInOn` meldet einen `Bite`). Der Biss
  erklingt räumlich an seiner Stelle, der Schmerzlaut mittig. Bisse werden nie
  angesagt.
- Danach wird er sofort 3 m entlang derselben Linie zurückgestoßen, auf 3,5 m Abstand.
  Dort ruht er 2 s: Er stöhnt, schlurft aber nicht, und man kann auf ihn schießen.
  Danach läuft er wieder los, der Takt des Schlurfens beginnt neu. Bis zum nächsten
  Biss vergehen 2 s Ruhe und 6 s Weg.
- Der Spieler verträgt drei Bisse (`PlayerHealth`). Beim dritten erklingt statt Biss
  und Schmerzlaut nur der Todesschrei (mittig). Die Runde ist vorbei, fliegende Kugeln
  verfallen.
- Die Statistik beginnt mit „Du bist tot.“ und kommt 3 s nach dem Tod
  (`RoundEnding.PLAYER_KILLED`). Der lange Schrei soll hörbar sein, die Ansage aber
  nicht auf sein Ende warten. Die Dauer ist die überlebte Zeit bis zum dritten Biss.
- Bis zur Ansage bewirken Gesten nichts, der Hörer dreht sich aber weiter mit. Erst
  danach öffnet Tippen das Hauptmenü.
- Das Tutorial endet mit `RoundEnding.CLEARED` und sagt „Tutorial geschafft. …“ sofort
  mit dem tödlichen Einschlag an.

## Waffen

Plan LF-007 (`docs/agents/plans/2026-12-23-schrotflinte.md`).

### Werte

| | Pistole | Schrotflinte |
|---|---|---|
| Magazin | 15 | 6 |
| Nachladen | 3,1 s | 6,2 s, ganzes Magazin auf einmal |
| Feuerpause | keine | 3,3 s |
| Geschwindigkeit | 20 m/s | 20 m/s |
| Schaden | 1 | 3 |
| Treffer | halber Körperwinkel (0,6 m) | halber Körperwinkel + 3° |
| Kritisch | halber Kopfwinkel (0,14 m) | Abstand unter 1,0 m |
| nach dem Treffer | bleibt stecken | fliegt weiter |

Die Werte stehen in `WeaponKind`, der Zustand je Waffe (Magazin, Nachladen,
Feuerpause) in `Firearm`.

### Wechsel

- Tutorial und Arcade geben Pistole und Schrotflinte, jede mit eigenem Magazin und
  unbegrenzter Munition (`Arsenal`). Jede Runde beginnt mit der Pistole.
- Nach links wischen wechselt die Waffe. Es erklingt `weapons/switch.wav` mittig, für
  beide Waffen derselbe Sound. Danach sagt die Sprachausgabe „Pistole“ oder
  „Schrotflinte“ an.
- Der Wechsel dauert 0,5 s. Bis dahin bewirken Schießen und Nachladen nichts. Ein
  erneuter Wechsel in dieser Zeit wechselt zurück und startet die 0,5 s neu.
- Ein Wechsel bricht ein laufendes Nachladen ab, das Magazin bleibt so voll wie vorher.
  Die Feuerpause der Schrotflinte läuft über einen Wechsel hinweg weiter.

### Schrotflinte

- Nach jedem Schuss bleibt ein Wischen nach unten 3,3 s lang stumm. Das entspricht der
  Länge von `shot.wav` einschließlich Repetieren.
- Nachladen ist auch in der Feuerpause erlaubt. Geschossen wird erst, wenn Nachladen
  und Feuerpause beide abgelaufen sind.
- Die Ladung streut ohne Zufall in einem Kegel: Sie trifft, wenn die Zielabweichung
  höchstens den halben Körperwinkel plus 3° beträgt (±4,8° auf 9,5 m, ±7,9° auf
  3,5 m).
- Ein Treffer zieht 3 Lebenspunkte ab, höchstens bis 0. Der Tutorial-Zombie stirbt am
  ersten, ein Arcade-Zombie mit 4 bis 8 Punkten braucht 2 bis 3 Treffer.
- Unter 1,0 m Abstand beim Einschlag ist ein Treffer kritisch: Er tötet sofort, klingt
  wie der Kopfschuss und zählt in der Statistik als Kopfschuss. Ab 1,0 m gibt es mit der
  Schrotflinte nie einen kritischen Treffer.
- Die Ladung fliegt nach einem Treffer weiter (`WeaponKind.piercesTargets`). Ein
  Wandeinschlag erklingt nur, wenn sie nichts getroffen hat (`Bullet.bringsWallImpact`).

### Sounds und Lautstärke

- `weapons/shotgun/shot.wav` (3,34 s) und `weapons/shotgun/empty.wav` sind geliefert.
- `weapons/shotgun/reload.wav` ist vorerst eine Kopie von `pistol/reload.wav`.
- `weapons/switch.wav` ist vorerst bitgleich mit `pistol/empty.wav`.
- Der Schrotschuss spielt in `SoundMix` mit 0,4, wie der Pistolenschuss. Am iPhone
  geprüft und für passend befunden.
