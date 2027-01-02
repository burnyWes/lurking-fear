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
- Mit LF-008 kommt Wischen nach oben als sechste Geste hinzu, mit denselben Schwellen
  wie Wischen nach unten (siehe „Informationen per Wisch nach oben“).
- Mit LF-053 kommt der Wisch mit zwei Fingern nach oben hinzu (siehe „Medikit“).

### M6 – Rotor

- Offen: Wie gut lässt sich das Tresorrad mit zwei Fingern drehen (siehe „Tresor“)?
- Zu messen: wie viel Grad eine bequeme Fingerdrehung schafft, ob 6° je Zahl zu fein oder
  zu grob sind und ob die Drehung beim Rückwärtsdrehen zuverlässig erkannt wird.
- Bis zur Messung gilt: 6° Fingerdrehung je Zahl, 40 Zahlen je Umdrehung.

## Hauptmenü

Plan LF-005 (`docs/agents/plans/2026-12-23-hauptmenue.md`).

### Ablauf

- Nach „Spiel starten“ wird erklärt, wie man VoiceOver ausschaltet. Das erste Tippen
  legt „vorne“ fest und öffnet das Hauptmenü. Beim Öffnen ist der Storymodus ausgewählt
  (seit LF-028, davor das Tutorial).
- Ausgewählt wird durch Drehen, bestätigt durch Tippen oben oder unten. Wischen bewirkt
  im Hauptmenü nichts, außer nach oben (siehe „Informationen per Wisch nach oben“). Tippen ohne Auswahl bittet, sich nach vorne zurückzudrehen.
- Der Start einer Runde legt „vorne“ neu fest, und zwar beim Tippen auf dem
  Startbildschirm. Nach der Statistik öffnet sich das Ergebnismenü (siehe „Ergebnismenü“),
  dessen Eintrag „Hauptmenü“ das Menü mit neuem „vorne“ öffnet.
- Tutorial, Storymodus und Arcade öffnen zuerst den Startbildschirm ihres Levels (siehe
  „Startbildschirme“). Storymodus führt zu Level 1 (siehe „Storymodus“), Arcade zur
  Arcade-Runde (siehe „Arcade“). Der Zufallsmodus öffnet zuerst sein eigenes Menü (siehe
  „Zufallsmodus“).

### Bereiche

- Jeder Menüpunkt hat einen festen Bereich von 30° (`DialMenu.ITEM_WIDTH`), ohne Lücke
  aneinandergereiht. Der vordere Punkt (`MainMenuItem.front()`) liegt bei 0°:
  - Tutorial: −45° bis −15° (seit LF-028, davor vorne)
  - Storymodus: −15° bis +15° (seit LF-028)
  - Zufallsmodus: +15° bis +45° (seit LF-033, siehe „Zufallsmodus“)
  - Arcade: +45° bis +75° (bis LF-033 bei +15° bis +45°)
  - Highscore: +75° bis +105° (seit LF-017, bis LF-033 bei +45° bis +75°, siehe „Highscore“)
  - Optionen: +105° bis +135° (seit LF-008, bis LF-033 bei +75° bis +105°, siehe „Optionen“)
- Außerhalb von −45° bis +135° ist nichts ausgewählt.
- Haupt- und Optionsmenü sind dasselbe Drehmenü (`DialMenu`), nur mit anderen Punkten.
- Zuerst waren es 45°. Beim Testen am 2026-12-23 wirkten sie zu breit.

### Haltezuschlag

- Der ausgewählte Punkt bleibt ausgewählt, bis man 5° über seine Grenze hinausdreht
  (`DialMenu.HOLD_MARGIN`). Von außerhalb wird an der Nenngrenze ausgewählt.
- Warum: Ohne den Zuschlag flackert die Auswahl im Takt des Handzitterns, so wie der
  Sichtkegel in `straight-line-navigation` (Eintritt bei 20°, Austritt bei 25°,
  `../straight-line-navigation/docs/design.md`, Abschnitt 4.1).
- Ein Wechsel wird mit dem Namen angesagt („Tutorial“, „Arcade-Modus“), der auch auf dem
  Bildschirm steht.

### Pfeile zu weiteren Menüpunkten

Plan LF-042 (`docs/agents/plans/2026-12-29-menue-pfeile-und-knopfgestaltung.md`).

- In jedem Drehmenü (Hauptmenü, Optionen, Zufallsmenü, Pause samt Karte, Ergebnismenü)
  trägt der Knopf des gewählten Punkts am linken Rand `<`, wenn links noch ein Punkt
  liegt, und am rechten Rand `>`, wenn rechts noch einer liegt. Im Hauptmenü zeigt der
  Storymodus beide, das Tutorial nur `>`, die Optionen nur `<`.
- Die Pfeile blinken im 500-ms-Takt (wie das Ziel auf der Karte) zwischen
  `--button-frame` (hellrot, invertiert türkis) und `--ink` (weiß, invertiert schwarz),
  so groß wie der Knopftext, Stärke 900. Bei `prefers-reduced-motion: reduce` stehen sie
  still in `--button-frame`.
- Ohne Auswahl gibt es keinen Knopf und damit keine Pfeile. Der Highscore („Zurück“
  neben dem Rekord ohne Knopf) zeigt keine Pfeile.
- Umsetzung: `DialMenu.edges()` liefert `MenuEdges` aus `canStep`, die Bildschirme geben
  sie mit `Button.withEdges` an den Knopf, `PageScreen` zeichnet `span.button-edge.left`
  bzw. `.right`. Der Knopf bekam dafür seitlich `0,7 em` mehr Innenabstand, die Knopfschrift
  teilt die Breite daher durch 11 statt 9,5, damit „Himmelsrichtungen“ ungetrennt bleibt.

### Hinweis auf weitere Menüpunkte

Plan LF-042 (`docs/agents/plans/2026-12-29-menue-pfeile-und-knopfgestaltung.md`).

- Ist ein Punkt mit Nachbarn gewählt und spricht die Sprachausgabe nicht, ertönt 300 ms
  nach Ende der Sprache ein leiser Hinweis, danach alle 4 s, bis wieder gesprochen wird,
  die Auswahl andere Nachbarn hat oder das Menü verlassen wird. Dann beginnt der Takt neu,
  ein noch ausstehender rechter Klang entfällt.
- Hart links heißt „links geht es weiter“, hart rechts „rechts geht es weiter“, unabhängig
  von der Blickrichtung (`StereoPannerNode` mit −1 bzw. +1, kein HRTF). Gibt es beide
  Seiten, folgt rechts 250 ms nach links. Links klingt tiefer als rechts, damit die Seite
  auch mit nur einem Ohrstöpsel erkennbar bleibt und die beiden Klänge nicht zu einer
  Quelle in der Mitte verschmelzen.
- Gruselig ein Pochen: Sinus links 220 Hz, rechts 330 Hz, 15 ms Anschwellen, 150 ms
  Ausklingen, die Tonhöhe fällt dabei auf 80 %. Niedlich Glas: Grundton links 990 Hz,
  rechts 1320 Hz, 4 ms Anschwellen, 400 ms Ausklingen, dazu Oberton ×2,76 mit einem
  Drittel der Stärke und 150 ms Ausklingen. Beide synthetisch wie der Ausgangs-Ping.
- Lautstärke: Effektlautstärke mit Anteil 0,35 (`SoundMix`). Sind die Effekte aus, ist der
  Hinweis still.
- Kein Hinweis ohne Auswahl, im Highscore, auf Startbildschirmen und in der Runde.
- Umsetzung: `EdgeHint` (application) wird in jedem Bild von `PlayGame.onFrame` mit den
  `MenuEdges` des aktiven Menüs aufgerufen und fragt `Speaker.isSpeaking()` und die
  `Clock`. `SpeechSynthesisSpeaker` gilt als sprechend, solange seine Phrasenkette läuft,
  die Pausen zwischen den Phrasen eingeschlossen; nach der letzten Phrase, bei einem
  Fehler oder Abbruch ist sie fertig.

## Startbildschirme

Plan LF-032 (`docs/agents/plans/2026-12-27-level-startbildschirme.md`).

- Jedes Level beginnt mit einem Startbildschirm: Tutorial, Level 1, Level 2 und Arcade.
  Er zeigt oben fest eine Überschrift, darunter Geschichte und Spielhinweise als Absätze
  und unten fest „Tippe auf den Bildschirm, um zu starten.“ Die kleine Ansagezeile ist
  ausgeblendet.
- Vorgelesen werden Überschrift, Geschichte, Hinweise und Tipp-Hinweis, jeder Satz als
  eigene Phrase. Die Überschrift wird mit Komma statt Gedankenstrich gesprochen („Level 1,
  Der 13. Stock.“).
- Die Texte stehen in `LevelBriefing`, je Stimmung eine eigene Fassung. Sie ersetzen die
  früheren Startansagen der Level.
- Auf dem Startbildschirm läuft das Level noch nicht: keine Rundenzeit, keine Gegner, keine
  Raumklänge, kein HUD.
- Ein Tippen irgendwo, auch unten, lässt die Stimme sofort verstummen
  (`Speaker.silence`) und startet das Level. „Vorne“ wird dabei festgelegt. Im Level folgt
  keine Ansage mehr.
- Ein Wisch nach oben zeigt den Bildschirm neu und liest den Text erneut ganz vor. Andere
  Gesten bewirken nichts.
- Auch nach „Level 1 geschafft“ führt das Tippen zuerst zum Startbildschirm von Level 2.
- Passt der Text nicht auf den Bildschirm, steht er 2 s still und scrollt dann linear nach
  oben, bis sein Ende sichtbar ist, und bleibt dort stehen. Das Tempo ist eine Zeilenhöhe
  pro 2,5 s, multipliziert mit dem Faktor des Sprechtempos (`BriefingScreen.readingPace`).
  Es scrollt auch bei `prefers-reduced-motion`, weil der Text sonst nicht lesbar wäre.
  Umsetzung: Web Animations API in `PageScreen.scrollSlowly`, gemessen nach dem Layout.

## Storymodus

Plan LF-028 (`docs/agents/plans/2026-12-27-storymodus-level-1.md`), Level 2 ab Plan LF-031
(`docs/agents/plans/2026-12-27-storymodus-level-2.md`). Jedes Level ist in `docs/levels/`
gezeichnet (`tutorial.md`, `arcade.md`, `level-1.md`, `level-2.md`, `safe-test.md`, `field-test.md`, `obstacle-test.md`, `dog-test.md`), mit
Layout, Positionierung und gegebenenfalls Erläuterungen. Die Lesart steht einmal in
`docs/levels/legende.md`.

### Levelfolge

- Der Menüpunkt Storymodus führt immer zu Level 1 (`StoryLevel.ONE`).
- Nach Level 1 lautet der Schluss der Ergebnisansage „Tippe, um Level 2 zu starten.“ Ein
  Tippen öffnet den Startbildschirm von Level 2, ein weiteres startet es und legt „vorne“
  neu fest. Ein Wisch nach oben wiederholt die Ansage (`PlayGame`, Phase
  `AWAITING_NEXT_LEVEL`).
- Nach Level 2 und nach einem Tod öffnet sich das Ergebnismenü (siehe „Ergebnismenü“).
  „Erneut versuchen“ wiederholt das Level mit der Ausrüstung vom Levelbeginn, „Hauptmenü“
  verlässt den Storymodus. Wer aus der Pause ins Hauptmenü geht, verlässt ihn ebenso.
- Ergebnisanzeige und Ansage nennen nur die Werte des gerade gespielten Levels. Der
  Storymodus schreibt keinen Highscore.
- Dazu nennen sie, wie viel des Levels erkundet ist, gemessen wie im Zufallsmodus
  (`ExploredMap.exploration`), aber ohne Rang: in der Tabelle „Erkundung“ mit „68 %“ unter
  der Dauer, in der Ansage „68 Prozent erkundet.“ nach der Dauer
  (`PlayedLevel.shownExplorationOf`).
- Ein weiteres Level braucht nur einen neuen Wert in `StoryLevel` samt Startblickrichtung
  (`StoryLevel.startFacing`) und eine Karte in `Arena`.

### Level 1

- Karte und Raumelemente stehen in `docs/levels/level-1.md` (`Arena.storyLevelOne`,
  gelesen mit `Arena.drawn`).
- Der Spieler startet in der Mitte von P und blickt in die Startrichtung des Levels
  (`StoryLevel.startFacing`, bei Level 1 Süden), „vorne“ wird beim Start festgelegt
  (`HeadingReference` mit Weltrichtung, seit LF-046). Das gilt auch für „Erneut
  versuchen“; die Rückkehr aus der Pause stellt dieses „vorne“ wieder her. Alle anderen
  Modi und Levels starten mit Blick nach Norden, außer Level 2. Musik wie im Arcade-Modus.
- Startbildschirm „Level 1 — Der 13. Stock“ (siehe „Startbildschirme“). Ein Wisch nach
  oben im Level nennt nur den Status, wie im Arcade (seit LF-032, davor zuerst „Oberen
  Rand gedrückt halten läuft,“ und die Gesten).

### Level 2

- Karte und Raumelemente stehen nur in `docs/levels/level-2.md` (`Arena.storyLevelTwo`).
  Der Nutzer erkundet das Level blind, deshalb beschreibt dieses Dokument den Aufbau nicht.
- Der Spieler startet mit Blick nach Süden (`StoryLevel.startFacing`).
- Drei Arcade-Zombies, je einer auf jedem Z-Feld. Jeder schläft, bis er den Spieler sieht.
  Weitere Gegner erscheinen nicht.
- Musik, Ausgang, Laufen, Wandsummen und Raumklänge wie in Level 1.
- Startbildschirm „Level 2 — Der 11. Stock“ (siehe „Startbildschirme“).

### Testlevel unverwundbar

Plan LF-055 (`docs/agents/plans/2027-01-02-zerbrochenes-fenster-und-unverwundbar.md`).

- In den vier Testleveln (Tresor, Felder, Hindernisse, Hund, `StoryLevel.isTest`) ist man
  unverwundbar (`RoundRules.invulnerable`, gesetzt in `RoundRules.story`).
- Ein Biss senkt die Gesundheit nicht. Bissklang, Schmerzlaut, Vibration und Wegschubsen
  bleiben, Herzpochen, schweres Atmen und Tod entfallen.
- Im HUD steht „∞“ statt der verbleibenden Bisse, die Statusansage sagt „Unverwundbar.“
  statt „3 von 3 Leben.“ (`PlayerStatus.invulnerable`).
- Level 1 bis 3, Tutorial, Arcade und Zufallsmodus verletzen wie bisher.

### Tresor

Plan LF-045 (`docs/agents/plans/2026-12-30-tresor-im-testlevel.md`), gezeichnet in
`docs/levels/safe-test.md`.

- Eine Tresorkachel (`T` in `Arena.drawn`) pingt mit dem Ausgangsklang alle drei
  Sekunden, solange der Tresor zu ist. Der Ausgang schweigt und beendet das Level erst,
  wenn der Tresor offen ist. Der Tresor ist ein Glied der Zielkette (siehe
  „Ereignisfelder“).
- Wer die Tresorkachel betritt, hält die Runde an und landet am Tresor
  (`PlayGame`, Phase `IN_SAFE`). Laufen, Wandsummen, Raumklänge und Rundenzeit ruhen, die
  Musik ist gedämpft.
- Das Rad hat 40 Zahlen. Die Kombination aus drei Zahlen wird je Runde gewürfelt, jede
  mindestens drei Zahlen von der vorigen entfernt (`Combination`).
- Drehen: zwei Finger drehen das Rad, 6° Fingerdrehung je Zahl, im Uhrzeigersinn nach
  oben (`TouchSession` meldet `Rotated`). Am PC drehen Pfeil links und rechts um je eine
  Zahl.
- Jede Zahl tickt. Die gesuchte Zahl klackt stattdessen und vibriert kurz.
- Festlegen: Der erste Schritt in die andere Richtung legt sofort die Zahl fest, an der
  die Drehung umkehrte, und rastet hörbar ein. Die erste Bewegung nach dem Öffnen des
  Screens setzt nur die Richtung. So wechselt die Richtung mit jeder Zahl.
- Öffnen: Wer nach zwei festgelegten Zahlen 1 s auf der Zahl stehen bleibt, die klackt,
  öffnet den Tresor, wenn die ersten beiden stimmten. Sonst rasselt er, und alles
  beginnt von vorn. Ein Richtungswechsel auf der dritten Zahl prüft ebenso.
- Ansage beim Öffnen: „Der Tresor ist offen. Darin liegt ein Schlüssel.“ In Level 3 ist es
  der Kellerschlüssel, der aus dem Gebäude führt (`SpokenSafe.openedIn`, Texte in
  `docs/levels/level-3.md`). Danach läuft die Runde von selbst weiter, und der Ausgang
  pingt.
- Wisch nach unten (PC: Pfeil runter) verlässt den Tresor. Festgelegte Zahlen gehen dabei
  verloren.
- Wisch nach oben (PC: I) nennt die nächste Zahl und die Bedienung.
- Tippen mit zwei Fingern (PC: Escape) öffnet die Pause. „Weiter“ kehrt an den Tresor
  zurück.
- Bild: ein Rad im Schatten ohne Zahlen, nur ein Strich, der sich mitdreht, und darunter
  drei Kerben, die sich mit jeder festgelegten Zahl füllen (`SafeView`, `SafeDial`).
- Klänge selbst erzeugt mit `audio-sources/safe/build_safe_sounds.py`, gleich in beiden
  Stimmungen.

### Ereignisfelder

Plan LF-048 (`docs/agents/plans/2027-01-01-ereignisfelder.md`), erprobt im Testlevel „Die
Felder“ (`docs/levels/field-test.md`, Passwort links, links, rechts, rechts).

- Die Ziffern `1` bis `9` in einer Story-Karte sind Feldkacheln, alle Kacheln einer
  Ziffer bilden ein Feld. Art und Zielkette legt `StoryLevel` fest (`fields()`,
  `goalChain()`). Passen Karte und Festlegung nicht zusammen, lehnt `RoundRules.story`
  das Level ab.
- Zielkette (`Goals`): geordnete Liste aus Feldern, Tresor und Ausgang. Level 1 und 2
  haben nur den Ausgang, das Tresor-Testlevel Tresor und Ausgang, Tutorial und Arcade
  eine leere Kette. Es pingt nur das aktuelle Glied, und nur Tresor, Ausgang und pingende
  Felder. Beginnt die Kette mit einem stillen Feld, ist es beim Start ruhig.
- Kettenfelder sprechen einmal, wenn man eine ihrer Kacheln betritt, während sie an der
  Reihe sind. Danach rückt die Kette weiter. Ein späteres Kettenfeld bleibt bis dahin
  stumm.
- Ein pingendes Feld pingt aus dem Mittel seiner Kachelmitten, gedämpft hinter Wänden.
- Hinweisfelder gehören nicht zur Kette und pingen nie. Sie sprechen beim Betreten und
  erneut 10 s nach dem Ende jeder Ansage, solange man darauf steht. Wer sie während der
  Ansage verlässt, hört den Satz zu Ende, danach folgt nichts mehr.
- Jede Feldansage unterbricht laufende Sprache. `Round` meldet nur die Feldnummer
  (`fieldToSpeak`), `PlayGame` holt den Text aus `SpokenFields` in der aktuellen
  Stimmung und meldet das Ende (`fieldSpoken`), sobald die Sprachausgabe verstummt ist.
  Erst dann pingt das nächste Ziel, sofort und danach alle 3 s. Während einer Feldansage
  ruht jeder Ping.
- Letzter Hinweis: In der Pause wiederholt ein Wisch nach unten (PC: H) den Text des
  zuletzt gesprochenen Feldes in der aktuellen Stimmung, sonst „Noch kein Hinweis.“ Jede
  neue Runde beginnt ohne Hinweis.
- Karte in der Pause: Das aktuelle pingende Ziel (pingendes Feld oder geschlossener
  Tresor) blinkt wie der Ausgang, aber nur auf seinen erkundeten Kacheln. Stille Felder
  und Hinweisfelder erscheinen nie. Der Tresor erscheint deshalb jetzt auf der Karte.
- Umgebungsbeschreibung: Vor dem Ausgang nennt sie das aktuelle pingende Ziel, gemessen
  bis zur nächsten erkundeten Kachel, etwa „Ziel vorne rechts, 4 Meter.“ Seit LF-053
  folgen nach dem Ausgang die roten Fundbereiche: „Hier liegt noch etwas.“ und
  „Fundbereich hinten rechts, 12 Meter.“ (siehe `docs/levels/legende.md`, „Rote Bereiche
  auf der Karte“).
- Trigger-Felder (Plan LF-050, `docs/agents/plans/2027-01-01-trigger-und-boss-hund.md`,
  erprobt im Testlevel „Der Hund“, `docs/levels/dog-test.md`, Passwort rechts, rechts,
  links, links): Feldart `TRIGGER`, höchstens eine je Level. Sie gehört nicht zur Kette,
  pingt nie, spricht nie und erscheint nie auf der Karte. `EventField.trigger(n, glied)`
  macht sie erst scharf, wenn das Kettenglied erreicht ist (`Goals.hasPassed`),
  `EventField.of(n, TRIGGER)` sofort. Sie löst genau einmal aus, sobald man scharf auf
  einer ihrer Kacheln steht, auch wenn man schon dort stand, als sie scharf wurde.
- Zum Trigger gehört das Kartenzeichen `H` mit einem Fenster an einer seiner Kanten
  (`Arena.windowAt`). Fehlt eines der drei, lehnt `RoundRules.story` das Level ab
  (`TriggerField`). Beim Auslösen klirrt sofort Glas an diesem Fenster
  (`Sound.WINDOW_SHATTER`), gedämpft, wenn das Fenster nicht in Sicht ist. 0,8 s später
  (`Round.bossDueAt`, Rundenzeit wie bei allen geplanten Klängen) erscheint der Hund in
  der Mitte von `H`, wach und sofort auf der Fährte (`Dog.appearAwake`, Phase
  `TRACKING`), mit Aufprall (`DOG_FALL`) und Bellen. Es kommt kein Text, Feldansagen und
  der letzte Hinweis bleiben unberührt. Der Ausgang zählt unabhängig davon, ob der Hund
  lebt.
- Seit LF-055 (`docs/agents/plans/2027-01-02-zerbrochenes-fenster-und-unverwundbar.md`)
  bleibt das Fenster zerbrochen (`Round.brokenWindow`). Nach dem Klirren blendet an ihm
  der Regen gegen die Scheibe aus und der offene Regen ein (siehe „Raumklänge“). Gezeichnet
  wird es weiterhin wie ein heiles Fenster, und es leuchtet auch so.
- Klänge: `sounds/ambience/window-shatter.wav`, 2,2 s, geschichtet mit
  `audio-sources/ambience/build_window_shatter.py`: ein synthetischer dumpfer Aufprall
  (70 Hz fallend auf 40 Hz, dazu tief gefiltertes Rauschen), sofort darauf der scharfe
  Bruch aus OpenGameArt „Glass Break“ von Till Behrend
  (https://opengameart.org/content/glass-break), dazu BigSoundBank „Broken Glass of
  Champagne“ (#1591) 3 Halbtöne tiefer, als Scherbenregen „Glass shattering“ (#0148) ab
  0,3 s und als Nachrieseln „Broken glass“ (#0771), alle CC0. Weich übersteuert, Spitze
  −0,5 dB, `SoundMix` Faktor 3 wie das Bellen. Die erste Fassung nur aus #0148 klang in
  der Abhörrunde nicht schön und erschreckte nicht. Im niedlichen Modus ein Windspiel,
  `sounds/cute/ambience/wind-chime.wav`: BigSoundBank „Cluster Chimes #1“ (#2687), 27,0 s
  bis 29,5 s, https://bigsoundbank.com/cluster-chimes-1-s2687.html, CC0, Faktor 1,5.
  Beide mono, 44,1 kHz, 16 Bit, erzeugt mit `audio-sources/ambience/build_window_sounds.sh`.

### Hindernisse

Plan LF-049 (`docs/agents/plans/2027-01-01-hindernisse.md`), erprobt im Testlevel „Die
Hindernisse“ (`docs/levels/obstacle-test.md`, Passwort hoch, hoch, runter, runter).

- `s` in einer Story-Karte ist ein kleines, `m` ein mittleres Hindernis
  (`Barrier.SMALL`, `Barrier.MEDIUM`). Jede Kachel, die weder Boden noch Hindernis ist,
  ist Wand (`Barrier.WALL`).
- Laufen, Schubsen, Rückstoß und Hundesprung sperren alles außer Boden. Die Wegfindung
  führt um Hindernisse herum und kürzt nur über den Laufstrahl ab
  (`Arena.canWalkStraight`), auch wenn der Gegner sein Opfer über eine Kiste hinweg sieht.
- Sicht, Schüsse, Dämpfung und Licht laufen über den Sichtstrahl: Er fliegt über `s`
  hinweg und endet an `m` und an Wänden. Ein Ziel in einer Hinderniskachel, etwa eine
  Röhre über einem Regal, ist sichtbar, wenn der Strahl erst an dieser Kachel endet.
- Die Dämpfung bleibt ein Ja oder Nein, eine halbe Dämpfung hinter `m` gibt es nicht.
- Summen: Jede Wandfläche trägt ihre Sperre (`WallFace.barrier`, `WallHum.barrier`), eine
  Fläche ist nie halb Wand und halb Hindernis. Hindernisse summen wie Wände, nur höher
  gestimmt (`WebAudioSoundStage`, `HumPitch`): Wand 70 Hz und Rauschen um 1,8 kHz, `m`
  105 Hz und 2,7 kHz, `s` 140 Hz und 3,6 kHz. Wechselt eine Stimme die Sperre, gleiten
  beide Frequenzen wie die Lautstärke.
- Schemen: Sie wachsen vom unteren Bildschirmrand nach oben, bei einer Wand über die volle
  Höhe, bei `m` bis zwei Drittel, bei `s` bis ein Drittel (`WallShade.heightShare`,
  `PageEffects` setzt `top`).
- Karte: Hindernisse werden wie Boden aufgedeckt, sobald man daneben steht, aber getrennt
  geführt (`ExploredMap.obstacles`, `MapPicture.obstacles`). Der Erkundungsanteil zählt
  nur Boden. Ein Hindernis erscheint als gefülltes Quadrat in `--map-obstacle` (`#040b2c`,
  invertiert das Komplement `#fbf4d3`) mit einem Bodenrand von 15 % der Kachel, `s` und
  `m` gleich. Zwischen Boden und Hindernis gibt es keine Wandlinie, zwischen Hindernis und
  Wand schon.
- Umgebungsbeschreibung: Je Richtung zählt das Nächste, was den Weg versperrt
  (`Arena.obstructionFrom`, `WallReading.obstruction`). Zuerst kommt der Wandsatz mit den
  Wänden und unbekannten Richtungen, dann je Hindernisart ein eigener Satz, etwa „Wand
  rechts 4,5 Meter, hinten 1,5, links 2,5. Niedriges Hindernis vorne, 0,5 Meter.“ `m`
  heißt „Hohes Hindernis“. Sind alle Richtungen Hindernisse, entfällt der Wandsatz.
- Räume: Hindernisse teilen einen Raum nicht, die Raumgröße zählt ihre Kacheln mit.
- Hindernisse im Zufallsmodus folgen in einem eigenen Plan.

### Mitgenommene Ausrüstung

- Level 2 beginnt mit dem Stand vom Ende von Level 1 (`Loadout`): gezogene Waffe, Schuss
  im Magazin von Pistole und Schrotflinte und verbleibende Bisse. `Round.loadout` liefert
  ihn beim Ausgang, `PlayGame` reicht ihn an die nächste Runde weiter.
- Ein Nachladen, das beim Betreten des Ausgangs noch läuft, zählt als fertig
  (`Firearm.roundsOnceReloaded`), die Waffe startet dann mit vollem Magazin.
- Bleibt nur noch 1 Biss, schlägt das Herz sofort beim Start und dann wie gewohnt alle
  800 ms.
- Status, Bildschirmanzeige und Wisch nach oben zeigen von Anfang an den mitgenommenen
  Stand.
- Der Menüpunkt Storymodus beginnt immer mit voller Ausrüstung (`Loadout.fresh`), auch
  nach einem Durchlauf mit Verlusten. Tutorial und Arcade ebenso.

### Laufen

- Ein Finger, der im obersten Viertel aufsetzt, läuft mit 1 m/s in Blickrichtung, bis er
  losgelassen wird. Diese Berührung ergibt keine Geste, weitere Berührungen zählen
  währenddessen nicht. Pause, Verstecken der Seite und Rundenende beenden das Laufen.
- Der Spieler hält 0,1 m Abstand zu jeder Wand. Ost-West- und Nord-Süd-Anteil werden
  nacheinander gekappt, so gleitet man an Wänden entlang und rutscht nicht durch Ecken
  (`Arena.walk`).
- Schritte: alle 500 ms einer von `sounds/player/step-01.wav` bis `step-03.wav`, der erste
  sofort. Quelle: vom Nutzer geliefert.
- Anstoß: Wird die Bewegung neu gekappt und weicht die Laufrichtung dabei höchstens 45° von
  der Wandsenkrechten ab (in Ecken immer), erklingt einmal `sounds/player/wall-bump.wav`, auf
  Android mit 30 ms Vibration. Der dumpfe Schlag (Ton um 95 Hz, der auf 50 Hz fällt, plus
  ein kurzer tiefer Rauschknacks, 0,22 s, mono) ist selbst synthetisiert und damit frei.
  Eine passende CC0-Aufnahme war ohne Konto nicht herunterzuladen.
- Solange man weiter steil gegen die Wand geht, kommt zu jedem Schritt (alle 500 ms)
  zusätzlich ein Anstoß. Fällt die erste Berührung auf einen Schritt, erklingt nur einer.
- Flacheres Auflaufen gleitet still an der Wand entlang (`Stride.headOn`). Wer beim Gehen
  von flach auf steil eindreht, hört keinen sofortigen Knall, aber ab dem nächsten Schritt
  den Anstoß im Takt. Im Stehen geschieht nichts; nach einem Frame ohne Kappung oder neuem
  Loslaufen gilt die nächste steile Berührung wieder als neu und knallt sofort.

### Wandsummen

- Jede gerade Wandfläche (`WallFace`) summt von ihrem nächstgelegenen Punkt, sofern der
  Spieler ihn sieht. Lautstärke voll bei 0,1 m, quadratisch fallend auf still bei 1 m:
  neben der Wand in Kachelmitte (0,5 m) etwa 30 %, eine Kachel weiter still. So bleibt
  der einen Meter breite Gang leise und nur die Wand, auf die man zuläuft, wird deutlich.
- Erzeugt über Web Audio, ohne Datei: Rauschen im Band um 1,8 kHz (Q 1,2) mit leisem
  Sinus 70 Hz darunter. Tiefe Frequenzen allein lassen sich kaum orten, das Band liegt
  dort, wo das Richtungshören am schärfsten ist. HRTF ohne Entfernungsdämpfung, an der
  Effektlautstärke (`SoundStage.hum`). In Pause und nach Rundenende verstummt es. Tutorial und Arcade summen nicht.
- Gesamtlautstärke 0,035 (`SoundMix.WALL_HUM`, seit LF-029, vorher 0,1).

#### Wandschemen

Plan LF-039 (`docs/agents/plans/2026-12-28-wandschemen.md`), in die Tiefe gestaffelt mit
Plan LF-056 (`docs/agents/plans/2027-01-02-wandschemen-in-der-tiefe.md`).

- Zu jedem Wandsummen erscheint ein weicher, senkrechter Streifen über die ganze
  Bildschirmhöhe in `--wall-shade` (`#050d30`, invertiert das Komplement `#faf2cf`). Er
  ist in der Mitte voll und läuft zu den Seiten hin aus.
- Die Lage folgt linear dem Winkel zur Blickrichtung: 0° liegt in der Mitte, −90° am linken
  und +90° am rechten Rand, ±45° auf halbem Weg. Zwischen 90° und 110° bleibt der Streifen
  am Rand und blendet linear aus, so flackert er beim Gehen entlang einer Wand nicht. Ab
  110° ist er nicht zu sehen.
- `WallHum` trägt die Nähe (`Nearness`): 1 bei 0,1 m, 0 bei 1 m, dazwischen linear. Das
  Summen klingt mit dem Quadrat der Nähe (`WallHum.loudness()`), das Bild folgt ihr linear.
- Die Deckkraft ist die Nähe mal die Sichtbarkeit am Bildrand. Die Breite wächst linear mit
  der Nähe von 20 % auf 100 % der Bildschirmbreite (`WallShade.of`).
- Der satte Kern des Streifens wächst linear mit der Nähe (`WallShade.coreShare`): nah reicht
  er von 20 % bis 80 % der Streifenbreite, mit dem Abstand schrumpft er auf einen Punkt in
  der Mitte. `PageEffects` setzt ihn über die CSS-Variablen `--core-start` und `--core-end`,
  außerhalb läuft der Streifen zu den Kanten hin durchsichtig aus. Es gibt bewusst keinen
  Weichzeichner (`filter: blur()`), weil er auf dem Handy spürbar Leistung kostet.
- Unterste Effektebene `#shades` unter Mündungsblitz, Herzschlag, Treffer-Vignette und
  Text. `SeenSoundStage.hum` gibt die Schemen an `Display.shade`, `PageEffects` hält dafür
  einen Pool von `div`s.
- In Pause und nach Rundenende verschwinden sie, ebenso beim Wechsel auf einen anderen
  Bildschirm. Tutorial und Arcade haben keine. Es gibt keinen Schalter.

### Raumklänge

Plan LF-029 (`docs/agents/plans/2026-12-27-raumklaenge-level-1.md`).

- Raumelemente (`Fixture`, `FixtureKind`) gehören zur Arena (`Arena.fixtures`). Die
  Story-Levels haben welche, Tutorial und Arcade keine. Ihre Lage steht im Layout der
  Level-Dateien in `docs/levels/`.
  - Fenster (F) liegen in der Mitte der Wandkante. Ein Fenster muss zwischen Boden und
    Wand liegen, sonst lehnt `Arena.withFixtures` es ab.
  - Neonröhren (N) hängen über der Kachelmitte, 1,2 m über Ohrhöhe.
  - Tropfstellen (W) liegen in der Kachelmitte, auf Ohrhöhe.
- Reichweite: voll an der Quelle, linear leiser mit dem Abstand am Boden, still ab 8 m
  (`Fixture.loudnessFor`), bei 4 m also halb so laut. Nur das zerbrochene Fenster reicht
  12 m weit. Die Deckenhöhe zählt nicht mit.
  Weiter entfernte Quellen erreichen die Bühne nicht. Die Bühne dämpft diese Klänge nicht
  zusätzlich (`rolloffFactor` 0).
- Liegt eine Wand zwischen Spieler und Quelle, klingt sie dumpf (Tiefpass 600 Hz). Laufende
  Schleifen gleiten in etwa 0,2 s zwischen hell (20 kHz) und dumpf
  (`setTargetAtTime`, Zeitkonstante 0,07 s). Flacker- und Tropfklänge behalten Lautstärke
  und Klangfarbe ihres Einsatzes (`SoundCue.loudness`, `SoundCue.muffled`).
- Schleifen (`SoundStage.ambience`, je Frame aus `Round.ambience`):
  - Fenster: Regen, `sounds/ambience/rain-window.wav`, Grundlautstärke 0,45. 30 s aus
    BigSoundBank #1295 „Rain on car windshield“ (ab 10 s), das Ende über 1 s auf den
    Anfang überblendet, https://bigsoundbank.com/rain-on-car-windshield-s1295.html, CC0.
  - Zerbrochenes Fenster (nach dem Trigger, LF-055): offener Regen,
    `sounds/ambience/rain-open.wav`, Grundlautstärke 0,9, hörbar bis 12 m
    (`Fixture.BROKEN_WINDOW_HEARD_UP_TO`, `Arena.ambienceAround(hörer, zerbrochen)`).
    30 s aus BigSoundBank #1019 „Summer rain on a terrace“ (ab 10 s), auf mono gemischt,
    44,1 kHz, das Ende über 1 s auf den Anfang überblendet,
    https://bigsoundbank.com/summer-rain-on-terrace-s1019.html, CC0. Erzeugt in
    `audio-sources/ambience/build_window_sounds.sh`. Die Stimme hängt an Quelle und Klang
    (`AmbientSound.loop`): Wechselt der Klang, blendet die alte Stimme aus und die neue
    weich ein.
  - Neonröhre: Brummen, `sounds/ambience/neon-hum.wav`, Grundlautstärke 0,0075 (die Aufnahme ist mit −9 dB im Mittel
    sehr laut). BigSoundBank
    #2118 „Neon or transformer 1“, Naht über 0,1 s überblendet,
    https://bigsoundbank.com/neon-or-transformer-1-s2118.html, CC0.
  - Jede Quelle hat eine eigene Stimme, die an zufälliger Stelle der Schleife beginnt. Sie
    entsteht, sobald die Quelle hörbar ist, und blendet aus, sobald sie es nicht mehr ist.
- Einzelklänge (`Recurrence`, geplant in `Round`):
  - Jede Röhre flackert für sich alle 4 bis 12 s, zufällig `neon-flicker-01.wav`
    (BigSoundBank #2143 „Flashing light bulb 1“) oder `neon-flicker-02.wav` (#2146
    „Flashing light bulb 4“), Grundlautstärke 0,25, aus Deckenhöhe
    (`Sound.comesFromCeiling`). https://bigsoundbank.com/flashing-light-bulb-1-s2143.html,
    https://bigsoundbank.com/flashing-light-bulb-4-s2146.html, CC0.
  - Die Tropfstelle tropft alle 1,5 bis 4 s mit einem von `drip-01.wav` bis `drip-04.wav`,
    Grundlautstärke 0,4. Quelle: „Ambient Water Drips“ von der Blender Foundation
    (Yo Frankie!), https://opengameart.org/content/ambient-water-drips, **CC-BY 3.0**,
    umgewandelt nach WAV mono. Die Nennung steht auch in `sounds/CREDITS.txt`.
  - Der erste Klang kommt nach der ersten Zufallspause. Ist die Quelle 8 m oder weiter
    weg, erklingt nichts, die nächste Pause wird trotzdem gezogen.
- Alle Dateien sind WAV, 16 bit, mono, erzeugt mit `ffmpeg`.
- In Pause, bei verdeckter Seite und nach Rundenende verstummen alle Raumklänge, beim
  Fortsetzen kommen die Schleifen zurück. Im niedlichen Modus klingt alles gleich.

#### Röhrenblitz

Plan LF-047 (`docs/agents/plans/2026-12-31-licht-und-schatten.md`).

- Zu jedem Knacks eines sichtbaren Flackerns blitzt ein weicher, verschwommener Lichtfleck
  in `--ink` auf: in etwa 20 ms hell, in etwa 150 ms wieder aus. Die Zeitpunkte stehen am
  Klang (`Sound.flickerPeaks`): `neon-flicker-01` knackt nach 50 ms, `neon-flicker-02`
  nach 50, 370 und 920 ms (gemessen mit `ffmpeg astats` in Fenstern von 46 ms).
  **Wird eine Flacker-Datei ausgetauscht, müssen ihre Zeitpunkte nachgezogen werden.**
- Lage wie bei den Wandschemen (`ScreenBearing`): 0° in der Mitte, ±90° am Rand, zwischen
  90° und 110° am Rand und linear ausblendend, ab 110° nicht zu sehen. Der helle Kern sitzt
  in der oberen Bildhälfte bei 25 % der Höhe.
- Deckkraft höchstens 0,5, mal Lautstärke des Flackerns, also 0 ab 8 m. Die Breite wächst
  mit der Lautstärke linear von 20 % auf 60 % der Bildschirmbreite (`TubeFlicker.of`).
- Ein dumpfes Flackern (`muffled`, Wand dazwischen) blitzt nicht. Lage und Stärke werden
  beim Einsatz festgelegt und wandern beim Drehen nicht mit. Mehrere Röhren können
  gleichzeitig blitzen.
- Ebene `#tubes` zwischen `#shades` und `#muzzle`. `SeenSoundStage.play` gibt den Blitz an
  `Display.flicker`, `PageEffects` legt je Blitz ein `div` mit einer Web-Animation an, das
  sich am Ende selbst entfernt. Wie der Mündungsblitz auch bei reduzierter Bewegung.

#### Fensterlicht

Plan LF-047 (`docs/agents/plans/2026-12-31-licht-und-schatten.md`).

- Draußen ist eine regnerische Nacht mit Stadtschein. Jedes frei sichtbare Fenster
  erscheint als ruhiges, verschwommenes Viereck in `--window-glow` (`#2e3a52`, invertiert
  das Komplement `#d1c5ad`) auf Augenhöhe, mittig in der Höhe. Es ist heller als die Wand,
  sonst wäre es auf dem fast schwarzen Grund unsichtbar.
- Deckkraft fest 0,3, unabhängig vom Abstand. Eine leuchtende Fläche wird mit dem Abstand
  nur kleiner, nicht dunkler. Es gibt keine Abstandsgrenze, nur die Sicht zählt.
- Geometrie: Das Fenster ist 0,8 m breit und sitzt mittig auf seiner Wandkante
  (`Fixture.windowEdges`). Linke und rechte Bildkante ergeben sich aus den Winkeln der
  beiden Fensterkanten mit derselben Winkelabbildung wie die Wandschemen
  (`ScreenBearing`). Bei schrägem Blick wird das Fenster von selbst schmaler. Die Höhe ist
  1,5 × die Breite. Kanten zwischen 90° und 110° werden am Rand festgehalten, liegen beide
  über 110° entfernt, ist das Fenster nicht zu sehen (`WindowGlow.of`).
- Bodenfleck: Bis 3 m Abstand liegt in der unteren Bildhälfte ein breiter Lichtfleck,
  doppelt so breit wie das Fenster und mittig darunter. Deckkraft 0,15, linear auf 0 bei
  3 m.
- Sicht: Ein Fenster leuchtet nur, wenn der Spieler einen Punkt knapp vor ihm auf der
  Bodenseite sieht (`Arena.windowsInSightOf`). Hinter einer Wand leuchtet nichts.
- Ebene `#windows` zwischen `#shades` und `#tubes`. `PlayGame` gibt in jedem Bild
  `Round.windowGlows` an `Display.glow`, `PageEffects` hält dafür einen Pool aus Viereck
  und Bodenfleck. Das Licht läuft über `Round` und nicht über den Klang, weil der
  Regenklang die Bühne nur bis 8 m erreicht.
- In Pause, nach Rundenende und beim Wechsel auf einen anderen Bildschirm verschwindet es.
  Tutorial und Arcade haben keine Fenster. Im niedlichen Modus leuchtet es genauso, es
  gibt keinen Schalter.

### Ausgang

- E pingt alle 3 s, zuerst beim Start: Sinus 1,3 kHz, 40 ms Anschwellen, 600 ms Ausklingen,
  erzeugt über Web Audio (`Sound.isSynthesized`). Er wird halb so steil leiser wie
  Gegnerklänge (`rolloffFactor` 0,5), aber nie leiser als in 4 m Entfernung.
- Liegt eine Wand zwischen Spieler und Mitte von E, klingt er dumpf (Tiefpass 600 Hz,
  `SoundCue.muffled`).
- Wer E betritt, beendet das Level sofort (`RoundEnding.EXIT_REACHED`): Musik aus,
  Ergebnis „Level geschafft“, Ansage „Level <n> geschafft. …“, Schluss „Tippe, um
  Level <n+1> zu starten.“ (`SpokenStatistics`). Nach dem letzten Level folgt das
  Ergebnismenü. Kein Highscore.

### Zombie

- Auf jedem Z steht ein Arcade-Zombie. `Arena.drawn` erlaubt Z mehrfach (P und E nur
  einmal), `Arena.tilesMarked` liefert sie in Lesereihenfolge, und `RoundRules.story`
  lässt sie über `SpawnPoint.InSequence` ohne Pause nacheinander erscheinen, alle zum
  Startzeitpunkt. Level 1 hat einen.
- Jeder Zombie schläft, bis er den Spieler sieht, und stöhnt
  bis dahin nur. Danach bleibt er wach und läuft über den kürzesten Kachelweg
  (Breitensuche) zum entferntesten sichtbaren Punkt dieses Wegs (`Arena.nextWaypoint`).
- Stöhnen und Schlurfen klingen dumpf, wenn beim Erklingen eine Wand dazwischen liegt.
- Kugeln enden an der ersten Wand. Gegner hinter Wänden werden weder getroffen noch von
  der Zielhilfe gemeldet.
- Schubsen und Rückstoß gleiten in allen Modi an Wänden entlang und halten 0,3 m Abstand
  (`Arena.shoved`). Prallt ein Gegner dabei an eine Wand, erklingt 300 ms später der
  Anstoß an seiner Landeposition. Im Arcade-Modus rutscht ein Gegner am Rand deshalb an
  der Wand entlang, statt 0,5 m davor stehen zu bleiben.

## Zufallsmodus

Plan LF-033 (`docs/agents/plans/2026-12-28-zufallsmodus.md`). Generatorregeln, Größen und
ein Beispiel-Level stehen in `docs/levels/zufall.md`.

- Der Menüpunkt öffnet das Zufallsmenü, ein Drehmenü mit Zurück, Levelgröße, Zombies,
  Start (von links nach rechts). Vorne ist „Start“, damit Folgerunden schnell gehen:
  im Ergebnismenü „Zufallsmodus“ wählen → Tippen → Tippen. Dasselbe Labyrinth noch einmal
  startet ein einziges Tippen auf „Erneut versuchen“ (siehe „Ergebnismenü“).
- Beim Öffnen: „Zufallsmodus. Dreh dich, um zu wählen, wische nach rechts oder links zum
  Ändern, tippe zum Bestätigen. Start: Mittel, 3 Zombies.“ Beim Drehen werden die Punkte
  mit Wert angesagt („Levelgröße: Mittel“, „Zombies: 3“, „Zombies: Zufällig“).
- Wischen nach rechts/links ändert die Levelgröße (Klein ↔ Mittel ↔ Groß) bzw. die Zahl
  (0 … Höchstwert, dann „Zufällig“). An den Enden bleibt der Wert und wird erneut
  angesagt. Wird die Größe kleiner, sinkt eine zu hohe Zahl mit Hinweis („Zombies auf 5
  gesenkt.“), „Zufällig“ bleibt.
- Tippen auf Levelgröße oder Zombies erklärt das Wischen, auf Zurück führt es ins
  Hauptmenü (aus dem Hauptmenü kommend an die alte Drehposition, aus dem Ergebnismenü
  kommend frisch geöffnet), auf Start zum Startbildschirm. Wisch nach oben wiederholt Titel, Auswahl und
  Bedienhinweis.
- Die Einstellung wird bei jeder Änderung gespeichert (`RandomSetupStore`, localStorage
  `lurking-fear.random-setup`, Format `size=medium;zombies=3` bzw. `zombies=random`).
  Standard: Mittel, 3 Zombies. Sie gehört nicht zu den Optionen.
- Der Startbildschirm heißt „Zufall — Ein unbekanntes Stockwerk“. Bei „Zufällig“ verrät er
  die Zahl nicht („Unbekannt viele Zombies“).
- Die Runde läuft wie ein Story-Level: frische Ausrüstung, Gehen, schlafende Zombies,
  pingender Fahrstuhl, Arcade-Musik, Statusansage wie im Storymodus.
- Ergebnis: „Fahrstuhl erreicht“ bzw. „Game over“, dazu „x von y Zombies“, Dauer, Schüsse,
  Treffer, Kopfschüsse. Bei „Zufällig“ wird y erst hier verraten. Kein Highscore, weil
  Zufallslevel ungleich schwer sind. Danach öffnet sich das Ergebnismenü mit „Erneut
  versuchen“, „Zufallsmodus“ und „Hauptmenü“, nach dem Tod genauso wie nach dem Ranking.
- Ranking (seit LF-040, Plan `docs/agents/plans/2026-12-28-ranking-im-zufallsmodus.md`,
  Formeln in `docs/levels/zufall.md`): Nur bei erreichtem Fahrstuhl bewertet das Spiel die
  Runde mit drei Einzelrängen und einem Gesamtrang auf der Skala S (ab 90 %), A (ab 75 %),
  B (ab 60 %), C (ab 40 %), D (darunter).
  - Zeit: Sollzeit 1 Sekunde je Bodenkachel; bis zur Sollzeit 100 %, danach gerade fallend
    bis 0 % beim Dreifachen. Pausen zählen nicht.
  - Erkundung: aufgedeckte Bodenkacheln der Karte (wie im Pausemenü) durch alle
    Bodenkacheln.
  - Zombies: endgültig getötete durch alle Zombies des Levels. Bei 0 Zombies entfällt der
    Wert in Rechnung, Ansage und Anzeige.
  - Gesamtrang: Durchschnitt der vorhandenen Prozentwerte, dieselben Schwellen.
  - Ansage: „Fahrstuhl erreicht. Rang A. Zeit S, Erkundung B, Zombies S. 2 von 3 Zombies
    in 3 Minuten 12. 68 Prozent erkundet. 10 Schüsse, …“; niedlich „Einhörner S“.
  - Tabelle: Rang, Zeit („S, 3:12“), Erkundung („B, 68 %“), Zombies („S, 2 von 3“, ohne
    Zombies „0 von 0“), Schüsse, Treffer, Kopfschüsse. „Dauer“ wird zu „Zeit“. Der
    Buchstabe des Gesamtrangs steht in der ersten Zeile doppelt so groß wie die übrigen
    Werte (`RecordScreen.highlight`, CSS-Klasse `record-highlight`).
  - Prozente werden abgerundet (89,6 % → „89 %“, Rang A), damit Anzeige und Rang sich nicht
    widersprechen.
  - Bei Tod gibt es keinen Rang, das Ergebnis bleibt wie oben. Briefing und Zufallsmenü
    verraten die Sollzeit nicht.

## Ergebnismenü

Plan LF-041 (`docs/agents/plans/2026-12-28-ergebnismenue.md`).

- Nach jeder Statistik öffnet sich ein Drehmenü (`ResultMenu`, Phase `IN_RESULT`).
  Ausnahme: Ein Story-Level ist geschafft und es folgt noch eines; dann startet ein Tippen
  wie bisher das nächste Level.
- „Vorne“ ist die Blickrichtung beim Erscheinen der Statistik. Vorne liegt „Erneut
  versuchen“, rechts davon in 30°-Schritten „Hauptmenü“ (`ResultMenuItem`). Im
  Zufallsmodus liegt dazwischen „Zufallsmodus“, nach dem Tod wie nach dem Ranking.
- Das Ergebnis bleibt als Tabelle stehen (`#record-frame`), darunter steht der Knopf des
  gewählten Eintrags (`ButtonSlot`). Beim Drehen gleitet nur der Knopf, auch aus dem Menü
  hinaus, wo der Platz leer bleibt. Die Ansagezeile ist ausgeblendet, weil die Tabelle
  die Werte schon zeigt.
- Ansage: die Statistik, dann „Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben
  wischen wiederholt. Erneut versuchen.“ Beim Drehen `MENU_SELECT` und der Name bzw.
  `MENU_UNSELECT`. Tippen ohne Auswahl: „Kein Menüpunkt ausgewählt. Dreh dich zurück nach
  vorne.“
- „Erneut versuchen“ startet dieselbe Runde sofort, ohne Briefing, mit der Ausrüstung vom
  Levelbeginn, der Levelmusik und neuem „vorne“ in der aktuellen Blickrichtung.
- „Hauptmenü“ spielt `MENU_CLOSE` und öffnet das Hauptmenü frisch ausgerichtet, mit
  Eingangsansage und Menümusik.
- „Zufallsmodus“ spielt `MENU_CLOSE` und öffnet das Zufallsmenü mit „Start“ vorne und der
  Menümusik. „Erneut versuchen“ startet im Zufallsmodus dasselbe Labyrinth mit denselben
  Zombies an denselben Stellen (`PlayedLevel.Random` wird wiederverwendet).
- Ein reflexartiges Tippen nach dem Tod startet die nächste Runde. Das ist gewollt.

## Arcade

Plan LF-006 (`docs/agents/plans/2026-12-23-arcade-level.md`), mehrere Zombies ab Plan
LF-010 (`docs/agents/plans/2026-12-23-zombie-horde.md`).

### Feld und Plätze

- Das Feld hat 20×20 Kacheln zu je 1 m (`Arena.arcade()`).
- Der Spieler steht genau im Mittelpunkt bei (10 | 10) (`Arena.middle()`), nicht in
  einer Kachelmitte.
- Jeder Zombie erscheint in einer zufälligen Richtung von 0° bis 360°, vom Spieler aus
  gemessen (`SpawnPoint.RandomEdge`). Er steht auf der Linie vom Spieler zur Wand,
  0,5 m vor dem Wandpunkt (`Arena.edgeSpotFacing`): 9,5 m an der Wandmitte bis etwa
  13,6 m in der Ecke. Geradeaus ist das (10 | 19,5).
- Das Tutorial nutzt dafür einen festen Ort (`SpawnPoint.FixedSpot`).

### Gegner im Arcade

Plan LF-025 (`docs/agents/plans/2026-12-26-arcade-gemischt.md`).

- Zombies und Hunde kommen gemischt nach einem Zeitplan (`SpawnSchedule.arcade()`).
  Maßgeblich ist die Spielzeit, also die Rundenzeit ohne Pausen.
- Anfangsphase: Beim Start erscheint sofort genau 1 Zombie. Sie endet mit dem ersten
  Abschuss, spätestens bei 2:00 (`Opening`).
- Danach gelten diese Stufen (`SpawnStage`), jeweils bis zur genannten Zeit. Bei genau
  dieser Zeit gilt schon die nächste Stufe:
  - bis 2:00: 2 Plätze, höchstens 0 Hunde
  - bis 3:00: 3 Plätze, höchstens 1 Hund
  - bis 4:00: 4 Plätze, höchstens 1 Hund
  - bis 6:00: 4 Plätze, höchstens 2 Hunde
  - bis 8:00: 6 Plätze, höchstens 2 Hunde
  - danach: 6 Plätze, höchstens 3 Hunde
- Zombies und Hunde belegen die Plätze gemeinsam (`Headcount`). Hunde zählen zusätzlich
  gegen ihre eigene Obergrenze.
- Sind 2 oder mehr Hunde im Spiel, erscheinen keine neuen Zombies, in jeder Stufe.
- Ist ein Platz frei, erscheint nach einer zufälligen Wartezeit von 3 bis 15 s ein Gegner
  (`SpawnSchedule.pauseFrom`). Sind alle Plätze voll, setzt der Takt aus. Wird ein Platz
  frei, durch einen Abschuss oder eine neue Stufe, beginnt eine neue Wartezeit. Läuft
  schon eine, läuft sie weiter (`Round.planNextSpawn`, geprüft in jedem Frame).
- Ist die Wartezeit um und dürfen beide Arten erscheinen, kommt mit 25 % ein Hund, sonst
  ein Zombie (`SpawnSchedule.nextKind`). Darf nur eine Art erscheinen, kommt diese ohne
  Wurf. Darf keine erscheinen, endet die Wartezeit ohne Gegner.

### Zombies

- Ein Zombie verträgt zufällig 4 bis 8 Treffer, gewürfelt beim Erscheinen
  (`ZombieKind.arcade()`). Ein Kopfschuss tötet sofort.
- Wann und wie viele Zombies erscheinen, regelt der Zeitplan unter „Gegner im Arcade“.
- Je Frame erscheint höchstens ein Gegner.
- Jeder Zombie läuft, stöhnt, schlurft, beißt und ruht unabhängig von den anderen.
  Zombies dürfen sich überlappen.
- Das Tutorial nutzt denselben Mechanismus mit nur Zombies, höchstens 1 gleichzeitig und
  5 s Wartezeit (`SpawnSchedule.only`).
- Die Runde hat kein Abschussziel. Sie endet nur durch den Tod des Spielers.

### Bewegung

- Der Zombie läuft sofort nach dem Erscheinen los, gleichmäßig mit 0,5 m/s geradewegs
  auf den Spieler zu (`ZombieKind.arcade()`, `Zombie.hunt`). Von vorne braucht er
  etwa 18 s.
- Die Bewegung ist flüssig und nicht an Kacheln gebunden. Jeder Frame rückt ihn um die
  seit dem letzten Frame vergangene Zeit vor, höchstens bis auf Beißweite (0,5 m).
- Treffer halten ihn nicht auf.
- Stöhnen und Schlurfen erklingen an seiner aktuellen Stelle. Schüsse werden gegen die
  Stelle gewertet, an der er im letzten Frame stand. Ein näherer Zombie wird also
  früher getroffen.
- Der Tutorial-Zombie hat 0 m/s und bleibt deshalb ohne Sonderfall stehen.

### Mehrere Ziele

- Seit LF-023 (`docs/agents/plans/2026-12-25-zombiehund.md`) sind Zombie und Hund
  gleichermaßen Gegner (`Enemy`). Runde, Kugel und Zielhilfe kennen nur noch diesen Typ.
  Tod, Fall, Schmerz und Schubsen klingen je Gegner (`Enemy.deathSound` usw.). Der
  Schubs-Klang erklingt nur, wenn der Beißer einen hat.
- Eine Kugel wird nacheinander gegen jeden Zombie gewertet, den sie erreicht, vom
  nächsten zum fernsten. Sie merkt sich die schon gewertete Strecke
  (`Bullet.judgedUpTo`) und wertet jeden Zombie davor nur einmal.
- Die Pistolenkugel bleibt im ersten getroffenen Zombie stecken. An einem verfehlten
  fliegt sie vorbei zum nächsten.
- Die Schrotladung trifft alle Zombies im Kegel, jeden mit 3 Schaden.
- Ein Wandeinschlag erklingt nur, wenn die Kugel nichts getroffen hat.

### Biss und Tod

- Bei 0,5 m Abstand beißt der Zombie (`Zombie.hunt` meldet einen `Bite`). Der Biss
  erklingt räumlich an seiner Stelle, der Schmerzlaut mittig. Bisse werden nie
  angesagt.
- Jeder Biss schubst: Der Beißer und jeder Zombie, der höchstens 1,5 m vom Spieler
  entfernt ist und höchstens 60° neben der Richtung des Beißers steht (`ShoveZone`),
  werden sofort 3 m vom Spieler weg zurückgestoßen (`Zombie.shoveAwayFrom`). Der Beißer
  landet so auf 3,5 m Abstand. Dort ruhen alle 2 s: Sie stöhnen, schlurfen aber nicht,
  und man kann auf sie schießen. Danach laufen sie wieder los, der Takt des Schlurfens
  beginnt neu. Bis zum nächsten Biss desselben Zombies vergehen 2 s Ruhe und 6 s Weg.
- `enemies/zombie/shove.wav` erklingt einmal je Biss, 0,5 s später an der Bissstelle,
  damit er nicht von Biss und Schmerzlaut überdeckt wird. Stirbt der Spieler vorher,
  entfällt er. Der tödliche Biss schubst nicht.
- Nach einem Biss beißt 2 s lang kein Zombie, aus keiner Richtung. Wer in dieser Zeit die
  Beißweite erreicht, bleibt dort stehen, stöhnt und schlurft weiter und beißt, sobald
  die 2 s vorbei sind. Erreichen zwei Zombies den Spieler im selben Frame, beißt der
  erste, und der zweite wird mitgeschubst oder wartet.
- Der Spieler verträgt drei Bisse (`PlayerHealth`). Beim dritten erklingt statt Biss
  und Schmerzlaut nur der Todesschrei (mittig). Die Runde ist vorbei, fliegende Kugeln
  verfallen.
- Die Statistik beginnt mit „Du bist tot.“ und kommt 3 s nach dem Tod
  (`RoundEnding.PLAYER_KILLED`). Der lange Schrei soll hörbar sein, die Ansage aber
  nicht auf sein Ende warten. Die Dauer ist die überlebte Zeit bis zum dritten Biss.
- Bis zur Ansage bewirken Gesten nichts, der Hörer dreht sich aber weiter mit. Danach
  öffnet sich das Ergebnismenü. Eine wiederholte Runde zählt wie jede andere für den
  Highscore.
- Das Tutorial endet mit `RoundEnding.CLEARED` und sagt „Tutorial geschafft. …“ sofort
  mit dem tödlichen Einschlag an.

## Zombiehund

Plan LF-023 (`docs/agents/plans/2026-12-25-zombiehund.md`).

### Verhalten

- Der Hund läuft mit 2 m/s (`DogKind.arcade()`), viermal so schnell wie ein Zombie, und
  verträgt 3 bis 5 Pistolentreffer, gewürfelt beim Erscheinen. Ein Krit
  tötet sofort.
- Phasen (`DogPhase`). Nach dem Erscheinen läuft er zuerst geradewegs bis auf seinen
  Radius heran (`REACHING_ORBIT`) und kreist, bevor er zum ersten Mal angreift:
  - `APPROACHING`: nach dem Kreisen geradewegs auf den Spieler zu. Bei 2 m Abstand bellt er und springt.
  - `LEAPING`: 2,5 m/s, nach 0,6 s beißt er 0,5 m vor dem Spieler. Ein Biss kostet ein
    Leben und schubst niemanden.
  - `LEAPING_PAST`: direkt nach dem Biss springt er am Spieler vorbei und landet 2 m
    hinter ihm, 10° bis 25° zufällig nach links oder rechts versetzt.
  - `RUNNING_OFF`: läuft in Sprungrichtung weiter, bis er den Radius seiner Umkreisung
    erreicht.
  - `CIRCLING`: umkreist den Spieler im zufälligen Radius von 3 bis 5 m, zufällig links-
    oder rechtsherum, 100° bis 400° weit (`Orbit`). Danach greift er erneut an.
    Mit 25 % kehrt er auf einer Kreisbahn einmal um (LF-027,
    `docs/agents/plans/2026-12-27-hund-kehrt-um.md`): erst 0° bis 100° in die
    gewürfelte Richtung, dann knurrt er sofort und kreist seine volle Weite in die
    Gegenrichtung. Ein ausstehendes Umkehren überdauert die Benommenheit.
  - `DAZED`: nach einem Rückstoß 2 s benommen, ohne Pfoten und Knurren. Danach läuft er
    radial zurück auf seinen Radius (`REACHING_ORBIT`) und kreist weiter. Kam der Treffer
    im Sprung, würfelt er die Umkreisung neu. Benommen auf dem Anlauf läuft er danach
    wieder an.
- Rückstoß im Sprung: Pistole 3 m, Schrotflinte 5 m. Sonst wie beim Zombie (Pistole 0 m,
  Schrotflinte 1,5 m).
- Je Frame kommt der Hund höchstens bis zum Ende seiner aktuellen Phase.
- Boss-Hund (Plan LF-050, `docs/agents/plans/2027-01-01-trigger-und-boss-hund.md`): Er
  bricht über ein Trigger-Feld herein (siehe „Ereignisfelder“) und erscheint wach, sofort
  auf der Fährte (`Dog.appearAwake`, Phase `TRACKING`), auch ohne Sichtlinie. Art
  `DogKind.boss()`, in Story-Leveln `RoundRules.boss`: gleiches Tempo wie der
  Arcade-Hund (2 m/s), 8 bis 10 Treffer. Seine Silhouette zeigt nie einen Kopf
  (`DogKind.headExposed` falsch), ein Krit ist also unmöglich: Jeder Treffer klingt als
  Körpertreffer und zählt nicht als Kopfschuss. In der Statistik zählt er als Hund, im
  niedlichen Modus ist er ein Welpe wie jeder andere.
- Wirft ein Treffer ihn zurück, erklingt 0,3 s später an der Landestelle der Fall-Klang
  des Zombies (`Enemy.landingSound`, `enemies/zombie/fall.wav`). Zombies haben keinen.

### Trefferzonen

- φ ist die Ausrichtung des Hundes minus die Richtung vom Spieler zum Hund.
- Halbe Breite des Körpers: 0,5 m · |sin φ| + 0,2 m · |cos φ|. Frontal ±0,2 m, seitlich
  ±0,5 m.
- Kopf 0,14 m breit, Mitte bei 0,43 m · sin φ. Frontal mittig, beim Kreisen am vorderen
  Ende. Bei |φ| unter 45° (von hinten) ist kein Kopf sichtbar.
- Die Zielhilfe meldet „kritisch“ auf dem Kopf, beim kreisenden Hund also vor seiner
  Mitte, und „Treffer“ auf dem ganzen Körper.

### Klänge

- Erscheinen und Absprung: Bellen. Laufende Phasen: Pfoten alle 250 bis 350 ms im
  Wechsel, Knurren alle 1,5 bis 3 s. Das Knurren wandert mit dem Hund mit: Jeder Gegner ist
  eine Klangquelle (`Emitter`), deren Position die Runde je Frame meldet
  (`Round.emitterPositions`, `SoundStage.follow`). Die Bühne verschiebt dann alle noch
  klingenden Knurrer dieser Quelle (`Sound.followsItsSource`). Kurze Klänge wie Pfoten
  bleiben, wo sie erklangen. Überlebter Treffer: Aufjaulen. Tod: Sterbejaulen,
  1 s später der Fall. Der Biss ist derselbe wie beim Zombie.
- Dateien unter `sounds/enemies/dog/`, mono, 44,1 kHz, 16 Bit, erzeugt mit
  `audio-sources/dog/build_dog_sounds.py` aus den Originalen in `audio-sources/dog/` und
  `audio-sources/cute/`. Der Pegel wird wie im niedlichen Modus an die Zombie-Klänge
  angeglichen. In `SoundMix` gelten die Faktoren der Zombie-Gegenstücke (Pfoten wie
  Schlurfen 3, Fall wie Aufschlag 3,5).
- Zuordnung und Quellen (alle CC0):
  - `paws-01/02.wav`: synthetisiert, je ein Galoppsprung aus vier weichen Ballentritten
    in 0,24 s: tief gefiltertes Rauschen unter 350 Hz, ein kurzer Ton um 100 Hz für das
    Gewicht und ein leises Erdgeräusch, alles unter 1,8 kHz gefiltert. Eine CC0-Aufnahme
    von Hundepfoten gab es nicht. Die erste Fassung aus höher gestimmten Kenney-Schritten
    mit Krallenklicken klang nach Stöckelschuhen.
  - `growl-01/02/03.wav`: OpenGameArt „Dog Snarl Grunt Grumble“ von qubodup
    (https://opengameart.org/content/dog-snarl-grunt-grumble). Je zwei der drei Knurrer
    (growl, snarl, grumble) werden 3 bis 6 Halbtöne tiefer gestimmt und mit 80 ms
    Überblendung zu 1,3 bis 1,5 s verbunden. Darunter liegt ein rau pulsierendes Grollen
    (Rauschen unter 260 Hz, 24 bis 30 Pulse je Sekunde), das der Hüllkurve folgt. Beides
    wird weich übersteuert. Die Originale allein waren zu kurz und zu verspielt.
  - `bark.wav`: BigSoundBank „Aboiement de chien en intérieur“ (0112), ein Bellen eines
    Deutschen Schäferhunds ab 4,62 s, 2 Halbtöne tiefer. Nach der ersten Abhörrunde
    spielt es in `SoundMix` mit Faktor 3 (rund 9,5 dB lauter).
  - `yelp.wav`: OpenGameArt „Dog sounds“ von pauliuw
    (https://opengameart.org/content/dog-sounds), „Sad Dog“ die ersten 0,4 s.
  - `death.wav`: ebenda „Sad Dog 1“, die ersten 2,8 s, lang ausgeblendet.
  - `fall.wav`: Kenney `dropLeather`, 3 Halbtöne höher.

## Waffen

Plan LF-007 (`docs/agents/plans/2026-12-23-schrotflinte.md`).

### Werte

| | Pistole | Schrotflinte |
|---|---|---|
| Magazin | 15 | 6 |
| Nachladen | 3,1 s | 4 s, ganzes Magazin auf einmal |
| Feuerpause | keine | 2 s |
| Geschwindigkeit | 20 m/s | 20 m/s |
| Schaden | 1 | 3 |
| Treffer | Körperspanne der Silhouette | Körperspanne + 3° |
| Kritisch | Kopfspanne der Silhouette | Abstand unter 1,0 m |
| nach dem Treffer | bleibt stecken | fliegt weiter |
| Rückstoß | – | 1,5 m, dann 1 s Taumeln |

Die Werte stehen in `WeaponKind`, der Zustand je Waffe (Magazin, Nachladen,
Feuerpause) in `Firearm`.

Gewertet wird gegen die Silhouette des Gegners aus Sicht des Spielers (`Silhouette`):
eine Körperspanne und, wenn sichtbar, eine Kopfspanne, jeweils in Metern quer zur
Blicklinie (`LateralSpan`). Ein Zielfehler trifft, wenn er zwischen den Winkeln der
beiden Spannenränder liegt. Der Zombie zeigt sich von überall gleich: Körper 0,6 m und
Kopf 0,14 m, beide mittig.

Die Zielhilfe (`AimAssist`, seit LF-024 in Stufen) verfolgt zwei Fenster für die
gezogene Waffe: das Treffer-Fenster (Schuss träfe, bei der Schrotflinte Körper im
Streukegel) und das Krit-Fenster (Schuss träfe kritisch). Beim Eintritt erklingt
`aim-hit-on.wav` (tiefer Gleitton 400 → 565 Hz) bzw. `aim-critical-on.wav`, beim
Verlassen `aim-hit-off.wav` (540 → 405 Hz) bzw. `aim-critical-off.wav`. Verlassen ist
ein Fenster erst, wenn auch der um 0,3° verschobene Zielwinkel zu beiden Seiten
draußen liegt. Fallen Wechsel in denselben Frame, gilt die Reihenfolge Treffer-an,
Krit-an, Krit-aus, Treffer-aus. Bei Rundenstart, nach der Pause und nach dem Tod des
anvisierten Gegners kommt kein Ton. Welche Töne man hört, bestimmt die Stufe in den
Optionen.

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

- Nach jedem Schuss bleibt ein Wischen nach unten 2 s lang stumm. `shot.wav` ist mit
  3,34 s länger, ein schneller Folgeschuss überlagert also das Repetieren.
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
- Ein Treffer, den der Zombie überlebt, stößt ihn 1,5 m vom Spieler weg, entlang der
  Linie vom Spieler zum Zombie (`WeaponKind.knockback`). Der Rückstoß endet spätestens
  0,5 m vor der Wand (`Arena.pushedAway`). Steht der Zombie schon dort, bleibt er stehen.
  Ein tödlicher Treffer und die Pistole stoßen nicht zurück.
- Danach taumelt der Zombie 1 s lang (`Zombie.stagger`): Er stöhnt, schlurft und läuft
  aber nicht. Eine längere Ruhe, etwa nach einem Biss, wird nicht verkürzt.
- Der Körpereinschlag erklingt an der Stelle vor dem Rückstoß. Einen eigenen Klang für
  den Rückstoß gibt es nicht.
- Die Ladung trifft jeden Zombie höchstens einmal. Sie merkt sich die getroffenen
  Zombies, damit ein zurückgestoßener nicht ein zweites Mal gewertet wird.

### Sounds und Lautstärke

- `weapons/shotgun/shot.wav` (3,34 s) und `weapons/shotgun/empty.wav` sind geliefert.
- Nachladen besteht seit LF-012 aus `reload-01.wav` (Magazin raus) und `reload-02.wav`
  (Magazin rein). Die Dateien der Schrotflinte sind vorerst Kopien der Pistole.
- Wechselsounds seit LF-012: `pistol/switch.wav` (Kenney `metalClick`) und
  `shotgun/switch.wav` (Kenney `metalLatch`). Schubsen und Aufschlag sind beide Kenney
  `dropLeather`. Alle Kenney-Sounds stehen unter CC0.
- Der Schrotschuss spielt in `SoundMix` wie der Pistolenschuss. Seit LF-015 spielen beide
  mit 0,3 (vorher 0,4), etwa 2,5 dB leiser, weil sie etwas zu laut waren. Die Probe in
  den Optionen wird damit ebenfalls leiser.
- Schlurfen spielt mit 1,5, Körper- und Wandeinschlag mit 3 (vorher 1 und 2), weil sie
  beim Spielen zu leise waren.
- Schlurfen: Die um 16,5 dB angehobenen und begrenzten Aufnahmen (Faktor 3,5) waren so
  laut wie ein Körpertreffer und klangen durch den Limiter wie Stampfen. Seitdem gelten
  wieder die unbearbeiteten `shuffle-01/02.wav` (Spitze −15 dB). Auch Faktor 4 war noch zu
  laut, 1,5 wieder zu leise. Danach spielten sie mit 2,5, etwa in der Mitte (rund 4,4 dB
  über 1,5 und 4 dB unter 4). Auch das war am 2026-12-23 noch etwas zu leise, jetzt gilt 3
  (rund 1,6 dB über 2,5 und 2,5 dB unter 4).
- Schubsen und Aufschlag spielen mit 3,5. `dropLeather` liegt im Mittel 1,4 dB unter
  `impacts/body.wav`, so klingen beide etwa so laut wie ein Körpertreffer.
- Herzschlag: `player/heartbeat.wav` ist selbst synthetisiert (gefiltertes
  Rauschen 35–180 Hz mit Grundton, Tiefpass bei 220 Hz, kein Tonhöhenfall, sonst klingt
  er wie eine Bassdrum), also frei von Fremdrechten. Er setzt ein, sobald der nächste Biss
  tötet: 800 ms nach dem zweiten Biss, dann alle 800 ms (75 Schläge pro Minute), am Ohr
  des Spielers. Mit dem Tod oder dem Ende der Runde verstummt er.

## Musik

Plan LF-008 (`docs/agents/plans/2026-12-23-musik-und-optionen.md`).

### Zuordnung

- Vor dem ersten Tippen läuft keine Musik.
- Hauptmenü, Optionen und Highscore: `music/menus/startmenu.wav` in Schleife. Beim
  Wechsel zwischen ihnen läuft das Stück ohne Neustart weiter.
- Startbildschirme (seit LF-032): `music/levels/briefing.wav` in Schleife, ein
  bedrohliches, monotones Brummen. Mit dem Tippen beginnt die Levelmusik.
- Tutorial: `music/levels/tutorial.m4a`, Arcade: `music/levels/arcade.m4a`, beide in
  Schleife.
- Tod des Spielers: `music/menus/gameover.m4a` startet mit dem Todesschrei und läuft
  einmal durch, auch während der Statistik.
- Tutorial oder Level geschafft: Die Musik verstummt beim Ausgang bzw. letzten Abschuss.
  Mit der Ergebnisanzeige beginnt das Brummen der Startbildschirme (`Music.RESULTS`, das
  gruselig als `BRIEFING` erklingt, seit LF-032) und läuft nach Level 1 ohne Neustart in
  den Startbildschirm von Level 2 weiter. Nach dem Tod bleibt es bei der
  Game-over-Musik.
- Alle Wechsel sind hart, ohne Überblendung.
- Pause: Die Level-Musik läuft mit einem Viertel der eingestellten Lautstärke weiter
  (`MusicPlayer.muffle()`, Gain mal 0,25 in `WebAudioMusicPlayer`), nach „Weiter“ wieder
  voll. Ist die Musik aus, bleibt sie aus. „Hauptmenü“ hebt die Absenkung vor der
  Menümusik auf.
- Optionen aus der Pause (seit LF-019): Die Level-Musik bleibt gedämpft, es gibt weder
  Menümusik noch volle Lautstärke. Eine geänderte Musiklautstärke gilt sofort, weiter
  mit einem Viertel davon.

### Format und Wiedergabe

- Die Level-Stücke und `gameover` sind AAC mit 128 kbit/s in `.m4a`, umgewandelt mit
  `ffmpeg -i <datei>.wav -c:a aac -b:a 128k <datei>.m4a`. Das sind rund 5 MB statt
  55 MB WAV. Die WAV-Originale liegen im ignorierten Ordner `audio-sources/music/`.
- Sie werden gestreamt, nicht als Puffer dekodiert: ein einziges `<audio>`-Element,
  dessen `src` wechselt (`WebAudioMusicPlayer`). Einmal im Tippen abgespielt, bleibt
  es freigegeben, auch wenn `gameover` später aus dem Frame-Takt startet.
- Das Element läuft über `createMediaElementSource` und einen `GainNode` im
  gemeinsamen `AudioContext` (`SharedAudioContext`). Warum: Auf iOS ist
  `HTMLMediaElement.volume` nur lesbar, Lautstärke geht nur über Web Audio
  (https://developer.apple.com/library/archive/documentation/AudioVideo/Conceptual/Using_HTML5_Audio_Video/Device-SpecificConsiderations/Device-SpecificConsiderations.html).
- Die Menüschleife (4 s) wird beim Start als WAV (0,7 MB) geladen, dekodiert und über
  `AudioBufferSourceNode.loop` lückenlos wiederholt. Warum: Gestreamt ruckelte sie am
  iPhone bei jedem Neustart hörbar (Test am 2026-12-23), und AAC fügt an Anfang und
  Ende Stille ein. Bei den langen Level-Stücken ist eine minimale Lücke möglich.
- Das Brummen ist erzeugt, nicht aufgenommen: Grundton 45 Hz, eine leicht verstimmte
  Oktave (90,4 Hz), tiefpassgefiltertes Rauschen (kreisförmig im Frequenzraum erzeugt)
  und ein Schweben der Lautstärke mit 0,1 Hz, 20 s, Mono, 44,1 kHz, 16 Bit, Spitze bei
  −6 dBFS. Alle Perioden gehen in 20 s ganzzahlig auf, die Schleife knackt deshalb nicht.
  Es wird wie die Menüschleife als Puffer gespielt. Ein späterer Austausch steht in
  `docs/notes.txt`.
- Fehlt eine Datei, wird „Musik fehlt: …“ angesagt, verweigert der Browser das
  Abspielen, „Musik blockiert: …“.

## Informationen per Wisch nach oben

Plan LF-008 (`docs/agents/plans/2026-12-23-musik-und-optionen.md`).

- Nach oben wischen sagt überall an, wo man gerade steht:
  - vor dem ersten Tippen: die Anleitung zu VoiceOver noch einmal
  - Startbildschirm: den ganzen Text noch einmal, der Bildschirm beginnt wieder oben
  - Hauptmenü: „Hauptmenü. Arcade-Modus. Dreh dich, um zu wählen, tippe zum
    Bestätigen.“, ohne Auswahl „Hauptmenü. Kein Menüpunkt ausgewählt. Dreh dich zurück
    nach vorne.“
  - Optionen: „Optionen.“, der ausgewählte Punkt mit Zustand und seine Bedienung
  - Arcade und Storymodus: „Pistole, 12 von 15 Schuss. 2 von 3 Leben.“, beim Nachladen „Pistole, lädt
    nach. 2 von 3 Leben.“
  - Testlevel (seit LF-055): „Unverwundbar.“ statt der Leben
  - Tutorial: zuerst die Erklärung der Gesten, dann der Status
  - zwischen Tod und Statistik: nichts; im Ergebnismenü: die Statistik ohne Schluss, dann
    der gewählte Eintrag und der Bedienhinweis („… davon 1 Kopfschuss. Hauptmenü. Dreh
    dich, um zu wählen, tippe zum Bestätigen.“); vor dem nächsten Story-Level: die Ansage
    noch einmal
- Die Eingangsansage des Hauptmenüs und der Startbildschirm des Tutorials nennen die
  Geste.
- Gesundheit: Die Notiz „Keine Ansage der verbleibenden Bisse“ in `docs/notes.txt` meint
  ungefragte Ansagen. Auf Wisch nach oben werden die Leben genannt, weil der Spieler
  ausdrücklich danach fragt.

## Optionen

Plan LF-008 (`docs/agents/plans/2026-12-23-musik-und-optionen.md`).

### Bereiche und Ablauf

- Das Öffnen der Optionen legt ein neues „vorne“ fest. „Zurück“ ist ausgewählt.
  - Zurück: −15° bis +15°
  - Sprechtempo: +15° bis +45° (seit LF-015)
  - Sprachlautstärke: +45° bis +75°
  - Effektlautstärke: +75° bis +105°
  - Musiklautstärke: +105° bis +135°
  - Zielhilfe: +135° bis +165°
  - Vibration (nur Android): +165° bis +195°
  - Stimmung (seit LF-020): auf Android +195° bis +225°, auf dem iPhone +165° bis +195°
- Seit LF-015 heißen die Punkte „…lautstärke“ statt „Musik“, „Sprache“, „Effekte“, weil
  „Sprache“ neben dem Tempo mehrdeutig wäre.
- Die Menümusik läuft beim Wechsel zwischen Hauptmenü und Optionen ohne Neustart weiter.
- „Zurück“ stellt das „vorne“ des Hauptmenüs wieder her und wählt den Punkt in
  Blickrichtung, meist „Optionen“. Angesagt wird nur „Hauptmenü.“ und der Punkt.
- Eine Auswahl nennt Punkt und Zustand („Musiklautstärke an, 50 Prozent.“). Der Bedienhinweis
  folgt bei der ersten Auswahl eines Punkts je Besuch und bei jedem Wisch nach oben.

### Aus der Pause

Plan LF-019 (`docs/agents/plans/2026-12-24-optionen-in-der-pause.md`).

- Die Optionen öffnen auch aus der Pause, mit derselben Eingangsansage und neuem „vorne“.
  Sie merken sich ihre Herkunft (`OptionsOrigin`).
- Der Hinweis zu „Zurück“ lautet dann „Tippe, um zur Pause zurückzukehren.“ statt „Tippe,
  um zum Hauptmenü zurückzukehren.“ Ein Wisch nach oben nennt keinen Rundenstatus.
- „Zurück“ spielt den Bestätigungsklang, stellt das „vorne“ der Pause wieder her und wählt
  den Punkt in Blickrichtung, meist „Optionen“. Angesagt wird nur „Pause.“ und der Punkt,
  ohne Auswahl „Pause. Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.“
- Rundenzeit und Zombie stehen weiter still, die Level-Musik bleibt gedämpft. Ein
  Wechsel in den Hintergrund bewirkt nichts.
- Geänderte Einstellungen gelten nach „Weiter“ sofort in der Runde, etwa die Zielhilfe.

### Bedienung

- Musik und Effekte: Tippen schaltet ein und aus. Nach rechts wischen 10 Prozent lauter,
  nach links 10 Prozent leiser, von 0 bis 100 Prozent.
- „Aus“ merkt sich die Lautstärke. Wischen bei „aus“ ändert den Wert und sagt ihn an,
  schaltet aber nicht ein.
- Sprache: Tippen sagt „Die Sprache lässt sich nicht ausschalten.“ Lautstärke 20 bis
  100 Prozent, damit man das Spiel nie stumm schaltet.
- Am Rand: „100 Prozent, lauter geht nicht.“ bzw. „… leiser geht nicht.“
- Sprechtempo: nach rechts wischen 10 Prozent schneller, nach links 10 Prozent
  langsamer, von 50 bis 200 Prozent. Am Rand „200 Prozent, schneller geht nicht.“ bzw.
  „50 Prozent, langsamer geht nicht.“ Tippen setzt auf 100 Prozent zurück, als schneller
  Ausweg bei unverständlichem Tempo. Das neue Tempo gilt schon für die Ansage des neuen
  Werts.
- Zielhilfe (seit LF-024): Stufen aus, kritisch, Treffer, Treffer und kritisch. Nach
  rechts wischen gibt mehr, nach links weniger Hilfe. Am Rand „Zielhilfe Treffer und
  kritisch, mehr geht nicht.“ bzw. „Zielhilfe aus, weniger geht nicht.“ Tippen wechselt
  zwischen „aus“ und der zuletzt gewählten Stufe, „mehr“ von „aus“ führt immer zu
  „kritisch“. Angesagt wird „Zielhilfe <Stufe>.“ Hörprobe ist der Eintrittston der neuen
  Stufe, bei „aus“ der Austrittston der vorigen. Bei zwei Tönen folgt der zweite 150 ms
  später. Wer die Optionen verlässt, verwirft ihn.
- Hörproben: Die Musik hört man an der laufenden Menümusik, die Sprache an der Ansage
  des neuen Werts. Die Effekte spielen den Pistolenschuss mittig in der neuen
  Lautstärke, auch wenn sie aus sind. Ein laufender Probeschuss bricht dabei ab.

### Startwerte und Speicherung

- Musik an mit 50 Prozent, Sprache 100 Prozent, Effekte an mit 100 Prozent,
  Sprechtempo 100 Prozent. Bis LF-015 sprach das Spiel fest mit Tempo 1,5.
- Gespeichert wird nach jeder Änderung in `localStorage` unter
  `lurking-fear.audio-settings`, als Text wie
  `music=on:50;speech=100;effects=on:100;rate=100`. Ungültiges wird verworfen, dann
  gelten die Startwerte.
- Fehlt `rate` (gespeichert vor LF-015), gilt 100 Prozent und die Lautstärken bleiben.
  Ein ungültiger `rate`-Wert verwirft dagegen alles.
- Die Zielhilfe steht als `aimassist=on|off:critical|hit|hitandcritical`. Ältere Werte
  `on` und `off` gelten als Stufe „kritisch“, ein fehlender Wert als „aus, kritisch“. Eine
  unbekannte Stufe verwirft alles.

### Umsetzung der Lautstärken

- Musik: ein `GainNode`, hinter dem `<audio>`-Element und der Menüschleife (siehe
  „Musik“).
- Effekte: ein gemeinsamer `GainNode`, über den alle Geräusche samt Pannern laufen. Die
  Probe läuft an ihm vorbei über einen eigenen Gain.
- Sprache: `SpeechSynthesisUtterance.volume`
  (https://developer.mozilla.org/en-US/docs/Web/API/SpeechSynthesisUtterance/volume).
- Sprechtempo: `SpeechSynthesisUtterance.rate`
  (https://developer.mozilla.org/en-US/docs/Web/API/SpeechSynthesisUtterance/rate);
  100 Prozent entsprechen dem Browser-Tempo 1,0.
- Auf iOS kann Safari andere Töne während der Sprachausgabe absenken
  (https://bugs.webkit.org/show_bug.cgi?id=278598). Das betrifft Musik und Effekte
  gleichermaßen und lässt sich aus der Seite nicht abstellen.

## Stimmung

Plan LF-020 (`docs/agents/plans/2026-12-24-stimmung-niedlich.md`).

### Menüpunkt und Bedienung

- „Stimmung“ liegt ganz rechts in den Optionen (Winkel siehe „Optionen > Bereiche und
  Ablauf“) und kennt die Zustände „gruselig“ und „niedlich“.
- Die Auswahl sagt „Stimmung gruselig.“ bzw. „Stimmung niedlich.“ an, beim ersten Mal je
  Besuch und auf Wisch nach oben mit dem Hinweis „Tippe zum Umschalten. Wische nach links
  für niedlich, nach rechts für gruselig.“
- Tippen schaltet um, nach links wischen stellt „niedlich“ ein, nach rechts „gruselig“.
  Wischen zum geltenden Zustand sagt „Stimmung niedlich, niedlicher geht nicht.“ bzw.
  „Stimmung gruselig, gruseliger geht nicht.“ und ändert nichts.
- Die Stimmung ändert Klänge, Musik und einige Wörter der Ansagen. Vibration und
  Spielregeln bleiben gleich.
- Wörter im niedlichen Modus (seit der ersten Abhörrunde, 2026-12-24): „Einhorn“ bzw.
  „Einhörner“ statt „Zombie(s)“ (Tutorial-Ansage, Statistik, Highscore), „Zauberstab“
  statt „Pistole“, „Glitzerkanone“ statt „Schrotflinte“ (Status), „Herztreffer“ statt
  „Kopfschuss/Kopfschüsse“ und „Du bist verknuddelt.“ statt „Du bist tot.“ „Schuss“,
  „Treffer“ und „schießt“ bleiben. Die Wörter richten sich nach der Stimmung beim
  Ansagen, auch für einen Rekord aus der anderen Stimmung.

### Knopfgestaltung

- Seit LF-042 sieht man die Stimmung auch an den Knöpfen: gruselig ein atmender
  Lichtkegel, niedlich ein pulsierendes Neonschild (siehe „Grafik > Palette und Schrift“).
- `Display.show(Mood)` setzt beim Start und nach jedem Umschalten `data-mood="cute"` an
  `<html>` bzw. entfernt das Attribut für gruselig (`PageMood`, nach dem Muster von
  `data-colors`). Die Gestaltung ist reines CSS und wechselt sofort. Einen eigenen
  Speicherschlüssel dafür gibt es nicht.

### Speicherung

- Gespeichert als Feld `mood=scary|cute` hinter `aimassist`. Fehlt es (gespeichert vor
  LF-020), gilt „gruselig“, ebenso beim ersten Start. Ein ungültiger Wert verwirft alles.

### Musik im niedlichen Modus

- Menü, Optionen, Highscore, Startbildschirme, Tutorial, Storymodus und Arcade spielen
  dasselbe Stück `music/cute/cute.m4a` in Schleife. Ein Brummen gibt es hier nicht.
- Seit LF-032 läuft es ohne Neustart zwischen Menü, Startbildschirm und Level weiter.
  Erst nach dem Verstummen (Tod, geschafftes Tutorial oder Level) beginnt es beim
  nächsten Menü von vorn. Davor begann es bei jedem Wechsel zwischen Menü und Level neu.
- Beim Tod verstummt die Musik, es gibt kein Game-over-Stück. Nach dem geschafften
  Tutorial oder Level verstummt sie wie bisher, auch auf der Ergebnisanzeige gibt es kein
  Brummen (`Mood.musicFor(RESULTS)` ist leer).
- Nach jedem Umschalten wechselt die laufende Musik sofort in die neue Stimmung und
  beginnt von vorn. Aus der Pause bleibt sie gedämpft.
- Umsetzung: `MoodMusic` umhüllt den `MusicPlayer`, merkt sich das angeforderte und das
  erklingende Stück und fragt `Mood.musicFor`, was erklingt. Erklingt das gewünschte Stück
  schon, ruft es den Player nicht erneut auf. `PlayGame` fordert weiter `MENU`, `TUTORIAL`
  usw. an.
- Quelle: „musicbox2_cute_tune“ aus „4 Music Box Tracks“ von Aureolus_Omicron,
  https://opengameart.org/content/4-music-box-tracks, Lizenz CC0. Das Original (OGG,
  137 s, als Schleife angelegt) liegt in `audio-sources/cute/music/musicbox/`.
  Bearbeitung: um 2,66 dB abgesenkt auf −17,7 LUFS wie `music/levels/tutorial.m4a`
  (gemessen mit `ffmpeg` `loudnorm`), dann `ffmpeg -c:a aac -b:a 128k`.
- Das Stück wird beim Start geladen, dekodiert und wie die Menüschleife über
  `AudioBufferSourceNode.loop` gespielt, nicht über das `<audio>`-Element. Warum: Gestreamt
  meldete das iPhone beim ersten Test „Musik blockiert“ (2026-12-24), der freigegebene
  `AudioContext` lässt sich dagegen nicht blockieren. Die Schleife läuft so lückenlos.
  Dekodiert belegt es rund 48 MB Speicher.

### Klänge der Stimmung niedlich

- `FeltSoundStage` übersetzt jeden Klang vor dem Abspielen mit `Mood.voiceOf`, auch die
  Probe der Effektlautstärke (dann Feenstaub). Die Vibration richtet sich weiter nach dem
  ursprünglichen Klang, ein Krit fühlt sich also gleich an.
- Unverändert bleiben Menüklänge, Aufschlag, Schubsen, Herzschlag und alle vier
  Zielhilfe-Töne.
- Bewusste Ausnahme seit LF-042: Der Hinweis auf weitere Menüpunkte pocht gruselig und
  klingt niedlich nach Glas (`MENU_EDGE_LEFT/RIGHT` → `MENU_EDGE_GLASS_LEFT/RIGHT`, siehe
  „Hauptmenü > Hinweis auf weitere Menüpunkte“).
- Nach jedem echten Umschalten der Stimmung erklingt mittig eine Probe (`Mood.sample`):
  Wiehern bei „niedlich“, Stöhnen bei „gruselig“, nach dem Musikwechsel und vor der
  Ansage.
- Alle Dateien liegen unter `sounds/cute/`, mono, 44,1 kHz, 16 Bit. Erzeugt werden sie mit
  `audio-sources/cute/build_cute_sounds.py` aus den Originalen in
  `audio-sources/cute/sounds/`: Ausschnitt, Stille unter −45 dB abgeschnitten, 5 ms
  Einblenden, 50 ms Ausblenden. Der Mittelpegel der lauten Stellen wird an den ersetzten
  Klang angeglichen, Spitzen über −1 dB werden weich begrenzt. In `SoundMix` gelten die
  Faktoren der ersetzten Klänge (Hufe 3, Glöckchen 3). Nach der ersten Abhörrunde
  spielt der Feenstaub mit 0,21 (rund 3 dB unter den Schüssen), der Plopp mit 4,8 (rund
  4 dB über dem Körpertreffer).
- Zuordnung und Quellen (BigSoundBank von Joseph Sardin, https://bigsoundbank.com, alle
  CC0; OpenGameArt, CC0; Kenney „50 RPG Sound Effects“,
  https://opengameart.org/content/50-rpg-sound-effects, CC0):
  - Schlurfen → `unicorn/hooves-01/02.wav`: „Horse Trotting“ (OpenGameArt,
    https://opengameart.org/content/horse-trotting), Ausschnitte ab 0,05 s und 1,0 s,
    je 0,55 s. Aufgenommen mit Jacke auf Wasserflasche, klingt nach weichem Boden.
  - Stöhnen 1–4 → `unicorn/neigh-01` bis `04.wav`: BigSoundBank „Little neighing call“
    #1, #3, #4, #6 (Nr. 1212, 1214, 1215, 1217).
  - Zombie-Tod → `unicorn/snort.wav`: BigSoundBank „Breath Horse #4“ (1543), ab 0,45 s
    ein synthetischer Glitzer-Tusch (C–E–G–C, 1047 bis 2093 Hz, 60 ms Abstand) mit 35 %.
  - Biss → `unicorn/kiss.wav`: doppelter Knutscher aus BigSoundBank „Kiss #3“ (2201),
    der zweite nach 0,2 s, 2 Halbtöne höher und mit 85 %. Auf −1 dB Spitze angehoben, in
    `SoundMix` mit Faktor 2. Die kurzen Schmatzer aus „Kisses #2“ (2197) waren auch 12 dB
    über `bite.wav` noch zu leise.
  - Körpertreffer → `impacts/pop.wav`: synthetisiert, Sinus von 700 auf 180 Hz in 90 ms.
  - Wandeinschlag → `impacts/bell.wav`: synthetisiert, Glöckchen auf 2093 Hz mit
    Teiltönen 2,76, 5,4 und 8,93, 0,6 s, 3 dB unter `concrete.wav`.
  - Krit → `player/cheer.wav`: BigSoundBank „Shouts and Applauses of Teens #1“ (0236),
    erste 1,4 s.
  - Spieler verletzt: kein Klang, nur der Kuss ist zu hören. Ein Kinderlachen
    (BigSoundBank 1419) klang in der ersten Abhörrunde gruselig statt süß. Die Vibration
    beim Biss bleibt.
  - Spielertod → `player/aww.wav`: „oooooooooo“ von AuraVoice (OpenGameArt,
    https://opengameart.org/content/oooooooooooooo), viermal um 4 bis 9 Halbtöne höher
    und bis 60 ms versetzt übereinandergelegt, damit es nach einer Kindergruppe klingt.
  - Pistolenschuss → `weapons/fairy-dust-small.wav`, Schrotflinte →
    `weapons/fairy-dust-burst.wav`: synthetisiert, viele kurze pentatonische Töne ab
    1568 bzw. 1047 Hz mit leisem Rauschschimmer; der große Stoß mit 40 statt 18 Tönen,
    länger und mit warmem Grundklang.
  - Leeres Magazin → `weapons/squeak.wav`: BigSoundBank „Couinement jouet #2“ (3332).
  - Magazin raus → `weapons/cork-out.wav`: BigSoundBank „Wine Stopper #3“ (1719).
  - Magazin rein → `weapons/cork-in.wav`: BigSoundBank „Wine plastic cap“ (0878).
  - Wechsel zur Pistole → `weapons/pouch-short.wav`: Kenney `cloth2`; zur Schrotflinte →
    `weapons/pouch-long.wav`: Kenney `clothBelt2`.
- Der Zombiehund wird zum Welpen (LF-023). Die Dateien liegen unter `sounds/cute/puppy/`
  und werden mit `audio-sources/dog/build_dog_sounds.py` erzeugt, Originale in
  `audio-sources/cute/puppy/` und `audio-sources/dog/`. In `SoundMix` gelten die
  Faktoren der Hundeklänge (Tapsen wie Schlurfen 3, Plumps wie Aufschlag 3,5). Der Biss
  bleibt der Kuss.
  - Pfoten → `puppy/paws-01/02.wav`: dieselben Kenney-Schritte wie beim Hund, 11
    Halbtöne höher, 40 ms kurz, ohne Krallen und weich gefiltert (2,5 kHz).
  - Knurren → `puppy/grumble-01/02/03.wav`: die Knurrer von qubodup, 7 Halbtöne höher.
  - Bellen → `puppy/yap.wav`: „Bark“ aus „Baby Animals – Sounds Pack“ von technopeasant
    (OpenGameArt, https://opengameart.org/content/baby-animals-sounds-pack, CC0).
  - Aufjaulen → `puppy/squeal.wav`: „Sad Dog“ von pauliuw ab 3,16 s, 0,35 s, 2 Halbtöne
    höher, ein kurzes Fiepen.
  - Tod → `puppy/sigh.wav`: zufriedenes Seufzen aus BigSoundBank „Respiration chiens“
    (1547) ab 2,45 s, 4 Halbtöne höher und auf das 1,7-Fache gedehnt, ab 0,55 s mit
    dem Glitzer-Tusch des Einhorns.
  - Fall → `puppy/plush-thump.wav`: Kenney `dropLeather`, 3 Halbtöne tiefer und unter
    700 Hz gefiltert.

## Highscore

Plan LF-017 (`docs/agents/plans/2026-12-23-highscore.md`).

### Rekord

- Nur Arcade-Runden zählen. Eine Runde ist ein neuer Rekord, wenn sie insgesamt mehr
  Gegner getötet hat, oder gleich viele in kürzerer Zeit (`Highscore.isBeatenBy`).
  Gezählt wird je Gegnerart (`Kills`), seit LF-023 Zombies und Hunde. Bei gleicher
  Dauer bleibt der alte Rekord. Die erste Arcade-Runde ist immer ein Rekord.
- Verglichen und gespeichert wird, wenn die Statistik fällig ist, 3 s nach dem Tod. Bei
  einem neuen Rekord beginnt sie mit „Du bist tot. Neuer Highscore! 23 Zombies in …“.
- Gemerkt werden alle Werte der Statistik und das Datum (`Calendar.today()`, im Browser
  die lokale Zeit über `new Date()` in `BrowserCalendar`).
- Gespeichert wird in `localStorage` unter `lurking-fear.highscore`, als Text wie
  `ending=PLAYER_KILLED;zombies=23;dogs=0;duration=252000;shots=80;hits=60;headshots=9;date=2026-12-23`.
  Ungültiges wird verworfen, dann gibt es keinen Rekord. Ein Eintrag ohne `dogs=` (vor
  LF-023) gilt als reine Zombie-Abschüsse.
- Die Statistik zählt jede Art mit mindestens einem Abschuss einzeln auf, nach Anzahl
  absteigend, bei Gleichstand Zombies vor Hunden: „5 Hunde und 2 Zombies in …“, niedlich
  „5 Welpen und 2 Einhörner in …“, ab drei Arten „A, B und C“. Ohne Abschuss heißt es in
  beiden Stimmungen „Keine Gegner in …“.
- Der Port `HighscoreStore` ist so geschnitten, dass später ein globaler Speicher
  dahinter stecken kann.

### Bereiche und Ablauf

- Tippen auf „Highscore“ legt ein neues „vorne“ fest. „Zurück“ ist ausgewählt.
  - Zurück: −15° bis +15°
  - Rekord: +15° bis +45°
- Angesagt wird „Highscore. 23 Zombies in 4 Minuten 12. 80 Schüsse, 60 Treffer, davon 9
  Kopfschüsse. Erzielt am 23. Dezember 2026. Dreh dich nach links und tippe, um
  zurückzukehren.“ Ohne Rekord statt der Werte „Noch kein Highscore. Spiele den
  Arcade-Modus, um einen aufzustellen.“
- Drehen auf den Rekord und Tippen darauf lesen ihn vor, Drehen auf „Zurück“ sagt
  „Zurück“. Wischen nach oben wiederholt „Highscore.“ und den gewählten Punkt. Die
  übrigen Wischgesten bewirken nichts.
- „Zurück“ funktioniert wie in den Optionen: altes „vorne“, „Hauptmenü. Highscore“, die
  Menümusik läuft ohne Neustart weiter.
- Zurücksetzen lässt sich der Rekord nicht.

## Medikit

Plan LF-053 (`docs/agents/plans/2027-01-02-medikit-und-fundbereiche.md`).

- Ein Wisch mit zwei Fingern nach oben (PC: M) benutzt in der laufenden Runde ein
  Medikit, ohne Pause. `TouchSession` merkt sich die Spur des zuerst abgehobenen Fingers
  und erkennt `TWO_FINGER_SWIPE_UP`, wenn der zweite abhebt und beide ein Wisch nach oben
  waren, egal in welcher Reihenfolge. Ein Zwei-Finger-Tipp bleibt ein Tipp.
- Bei weniger als 3 Leben stellt ein Medikit sofort die volle Gesundheit her und wird
  verbraucht. Es erklingt `items/medikit.wav` (`PLAYER_HEALED`, niedlich das kurze
  Beutelrascheln), eine grüne Vignette (`#heal-vignette` in `--heal`) blendet wie die rote
  beim Biss in 1 s aus, und der Herzschlag verstummt.
- Bei voller Gesundheit wird nichts verbraucht: „Ich bin unverletzt.“ (niedlich: „Mir geht
  es prima.“). Ohne Medikit: „Ich habe kein Medikit.“ In Tutorial, Arcade und Zufallsmodus
  gibt es keine Medikits, dort kommt eine der beiden Ansagen.
- Die Geste steht nicht in der Bedienungserklärung der Startbildschirme. Man lernt sie am
  Küchenschrank in Level 1: „Mit einem Wisch mit zwei Fingern nach oben benutze ich es.“
  (PC: „Mit der Taste M benutze ich es.“).

## Pause

Plan LF-009 (`docs/agents/plans/2026-12-23-pause-menue.md`), „Optionen“ seit LF-019
(`docs/agents/plans/2026-12-24-optionen-in-der-pause.md`).

### Öffnen und Bereiche

- Tippen mit zwei Fingern in einer laufenden Runde pausiert, ebenso am Tresor. Tippen
  oben und unten bleibt in der Runde ohne Wirkung, zwischen Tod und Statistik und nach
  Rundenende pausiert nichts.
- Die Pause legt ein eigenes „vorne“ in der aktuellen Blickrichtung fest. „Weiter“ ist
  ausgewählt.
  - Weiter: −15° bis +15°
  - Optionen: +15° bis +45°
  - Hauptmenü: +45° bis +75°
- Beim Pausieren: Bestätigungsklang mittig, Ansage „Pause. Dreh dich, um zu wählen,
  tippe zum Bestätigen, nach oben wischen wiederholt. Weiter.“
- Drehen: Auswahlklang und Name, Verlassen: Abwahlklang ohne Ansage.

### Bedienung

- Tippen oben und unten bestätigen. Ohne Auswahl: „Kein Menüpunkt ausgewählt. Dreh dich
  zurück nach vorne.“ Wischen nach links und rechts bewirkt nichts.
- Wisch nach unten wiederholt den letzten Feldtext, ohne Feld „Noch kein Hinweis.“ (seit
  LF-048, siehe „Ereignisfelder“).
- Wisch nach oben: „Pause. Weiter. Dreh dich, um zu wählen, tippe zum Bestätigen.“ und
  der Status der Runde wie im Arcade-Modus, auch im Tutorial ohne Gestenerklärung. In
  Story-Levels folgt nach der Bedienung „Wische nach unten für den letzten Hinweis.“
  (PC: „H wiederholt den letzten Hinweis.“).
- Weiter: Bestätigungsklang, „Weiter.“ Die Runde läuft mit ihrem alten „vorne“ weiter,
  der Zombie kommt aus derselben Richtung.
- Optionen: Bestätigungsklang, die Optionen öffnen mit neuem „vorne“ (siehe Abschnitt
  „Optionen“, „Aus der Pause“). „Zurück“ führt in die Pause mit ihrem alten „vorne“,
  „Weiter“ danach in die Runde mit deren altem „vorne“.
- Hauptmenü: Bestätigungsklang, die Runde wird ohne Statistik verworfen. Das Hauptmenü
  öffnet wie nach dem Start mit neuem „vorne“, Tutorial ausgewählt und Menümusik.

### Stillstand

- `RoundTime` rechnet die Pausen aus der Uhrzeit heraus. Die Runde bekommt nur diese
  Rundenzeit. Dadurch stehen Zombie, Kugeln, Nachladen, Feuerpause, Wiedererscheinen und
  die Rundendauer der Statistik in der Pause still.
- Laufende Geräusche klingen aus, neue entstehen nicht. Ein Nachladegeräusch kann in der
  Pause zu Ende klingen, das Nachladen selbst steht still.

### Automatische Pause im Hintergrund

- Geht die Seite während einer laufenden Runde in den Hintergrund (App-Wechsel,
  Sperren), steht die Rundenzeit sofort still und die Musik wird abgesenkt
  (`PageVisibility` auf `visibilitychange`,
  https://developer.mozilla.org/en-US/docs/Web/API/Document/visibilitychange_event).
- Erst bei der Rückkehr öffnet sich das Pause-Menü, mit neuem „vorne“ in der dann
  aktuellen Blickrichtung, Bestätigungsklang und Ansage. Bis dahin bewirken Gesten
  nichts.
- In Menüs, in der Pause, zwischen Tod und Statistik und nach Rundenende bewirkt ein
  Wechsel in den Hintergrund nichts.

## Android

Plan LF-011 (`docs/agents/plans/2026-12-23-android.md`).

### Zielplattform

- Chrome auf Android, die Seite unter `https://burnywes.github.io/lurking-fear/` als Web-App
  installiert. Kein nativer Wrapper, kein Store.
- Erkannt wird Android an „Android“ in `navigator.userAgent` (`PlatformDetection`). Bis
  LF-037 zählte alles andere, auch der Desktop, als iPhone, seither siehe „Steuerung am PC“.

### Unterschiede zum iPhone

- Bedienungshilfe: Die erste Ansage lautet „TalkBack jetzt ausschalten, dazu beide
  Lautstärketasten drei Sekunden gedrückt halten. Halte das Handy vor dich und tippe, um
  das Hauptmenü zu öffnen.“ Der Kurzbefehl mit den Lautstärketasten muss in den
  Bedienungshilfen eingerichtet sein.
- Lagesensor: Chrome liefert in `deviceorientation` ein relatives `alpha` aus dem
  Gyroskop, ohne Kompass (https://developer.chrome.com/blog/device-orientation-changes).
  Das reicht, weil `HeadingReference` ohnehin relativ zum festgelegten „vorne“ rechnet.
- Ton: Android hat keinen Lautlos-Schalter, der Web Audio blockiert.
  `navigator.audioSession` gibt es dort nicht, `AudioSession` tut dann nichts.
- Sprachlautstärke: Chrome auf Android ignoriert `SpeechSynthesisUtterance.volume`. Die
  Einstellung bleibt in den Optionen, wirkt dort aber nicht.
- Stimme: Chrome lädt die Stimmen erst nach und meldet sie mit `voiceschanged`.
  `SpeechSynthesisSpeaker` merkt sich die deutsche Stimme beim Erzeugen und bei jedem
  `voiceschanged`. Ohne Stimme gilt `lang = 'de-DE'`.
- Zurück-Geste: Wischen vom Rand ist in der Gestennavigation die Zurück-Geste.
  `BackNavigationGuard` legt beim Start einen Verlaufseintrag an, den die Geste verbraucht.
  Den nächsten legt erst die nächste Berührung an, weil Chrome beim Zurückgehen Einträge
  ohne Nutzeraktion überspringt (https://developer.chrome.com/blog/history-api-intervention).
  Zwei Zurück-Gesten ohne Berührung dazwischen verlassen das Spiel.
- Bildschirm: `ScreenWakeLock` hält den Bildschirm auf beiden Plattformen an
  (https://developer.mozilla.org/en-US/docs/Web/API/Screen_Wake_Lock_API). Das System gibt
  den Lock beim Verbergen der Seite frei, deshalb wird er beim Sichtbarwerden neu
  angefordert. Fehlt der Wake Lock oder wird er abgelehnt, läuft das Spiel ohne Ansage
  weiter.

### Emulator

Ein Android-Gerät gibt es nicht, geprüft wird im Emulator von Android Studio.

- Gerät: Pixel mit aktuellem Android und Play Store, damit Chrome dabei ist.
- Gestennavigation einschalten (Einstellungen → System → Navigationsmodus).
- In Chrome `https://burnywes.github.io/lurking-fear/` öffnen und über das Menü
  installieren.
- Drehen: „Extended Controls → Virtual sensors“, dort das Gerät um die Hochachse drehen.
- Gesten mit der Maus: Ziehen für Wischen, Klicken für Tippen.
- Richtungshören und Zielgenauigkeit lassen sich im Emulator nicht beurteilen.

## Steuerung am PC

Plan LF-037 (`docs/agents/plans/2026-12-28-tastatursteuerung-am-pc.md`).

### Erkennung

- `PlatformDetection` liest einmal beim Start `navigator.userAgent` und
  `navigator.maxTouchPoints`:
  - „Android“ ergibt Android.
  - „iPhone“ oder „iPad“ ergibt iPhone, ebenso „Macintosh“ mit mehr als einem Touchpunkt,
    denn so meldet sich iPadOS (https://developer.apple.com/forums/thread/119186).
  - Alles andere ergibt `PC`.
- Am PC wird keine Lagesensor-Freigabe angefragt, `TouchInput` und `BackNavigationGuard`
  werden nicht angebunden. Die Blickrichtung kommt aus `KeyboardHeading`.
- Die Startansage lautet „Screenreader jetzt ausschalten, bei NVDA mit NVDA plus Q. Drücke
  Enter, um das Hauptmenü zu öffnen.“ Ein `role="application"` gibt es nicht.
- Alle gesprochenen Hilfen nennen am PC Tasten statt Gesten (`ControlScheme`).

### Tastenbelegung

Gelesen wird `KeyboardEvent.code`, also die Position der Taste, damit WASD bei jeder
Belegung gleich liegt. Mit Strg, Alt oder Meta gedrückte Tasten gehören dem Browser.
Pfeile, Leertaste und die übrigen belegten Tasten scrollen die Seite nicht.

- Startbildschirm: Enter oder Leertaste öffnet das Hauptmenü, I wiederholt, Escape tut
  nichts.
- Drehmenüs (Hauptmenü, Optionen, Pause, Highscore, Zufallsmenü):
  - Pfeil links und rechts springen genau einen Punkt (30°) weiter, mit Ansage, Klang und
    Gleitbewegung wie beim Drehen. Am Rand bleibt die Auswahl stehen und der Punkt wird
    erneut angesagt. Tastenwiederholungen zählen nicht.
  - Enter und Leertaste bestätigen oder schalten um wie Tippen, I ersetzt „nach oben
    wischen“.
  - Escape springt in Optionen, Highscore und Zufallsmenü sofort zurück, als wäre „Zurück“
    gewählt, und zwar auf den Punkt, von dem aus man das Untermenü geöffnet hat. Im
    Hauptmenü sagt es „Hauptmenü.“ und den gewählten Punkt an.
- Optionen und Zufallsmenü: Pfeil hoch erhöht, Pfeil runter senkt den Wert, wie nach rechts
  bzw. links wischen. Gehalten wiederholt sich die Änderung.
- Briefing und „Tippe, um Level N zu starten.“: Enter, Leertaste und Escape machen weiter.
- Ergebnismenü: Pfeil links und rechts wählen, Enter oder Leertaste bestätigt, I
  wiederholt. Escape wirkt wie der Eintrag rechts von „Erneut versuchen“, führt also ins
  Menü des Modus.
- Runde:
  - Pfeil links und rechts drehen gleichmäßig mit dem Drehtempo, solange sie gedrückt sind,
    mit Umschalt dreimal so schnell. Sind beide gedrückt, gilt der zuletzt gedrückte.
  - Pfeil hoch läuft vorwärts, Pfeil runter rückwärts, solange gedrückt. Nach der Pause
    beginnt das Laufen erst mit einem neuen Druck.
  - Leertaste schießt einmal je Druck, R lädt nach, C wechselt die Waffe, M benutzt ein
    Medikit (seit LF-053), I sagt den Status an, Escape pausiert.
- Pause: Escape spielt weiter, mit derselben Blickrichtung wie vor der Pause.
  - Mit Karte verschieben W, A, S und D sie um eine Bildbreite je Sekunde, bis an ihren
    Rand.
  - Pfeil hoch zoomt hinein, Pfeil runter heraus, 3,5 Kacheln je Sekunde zwischen 3 und 10
    Kacheln. Der Zoomklang erklingt bei jeder ganzen Kachel.
  - U sagt die Umgebung an.
  - H wiederholt den letzten Feldtext (seit LF-048).
- Verliert das Fenster den Fokus, gelten alle Tasten als losgelassen: Laufen, Drehen und
  Kartenbewegung stoppen.

### Drehtempo

- Neuer Punkt „Drehtempo“ in den Optionen, nur am PC, an der Stelle von „Vibration“:
  Zurück · Sprechtempo · Sprachlautstärke · Effektlautstärke · Musiklautstärke · Zielhilfe ·
  Richtungen · Drehtempo · Farben · Stimmung.
- 45 bis 180 Grad pro Sekunde in Schritten von 15, voreingestellt 90. Schnelldrehen ist
  immer das Dreifache.
- Angesagt wird „Drehtempo 90 Grad pro Sekunde, schnell 270.“, gezeigt „Drehtempo 90°/s“.
  Pfeil hoch und runter ändern, Enter setzt auf 90 zurück. Am Rand „Schneller geht es
  nicht.“ bzw. „Langsamer geht es nicht.“
- Gespeichert als `turn=90`. Fehlt der Wert oder ist er ungültig, gilt 90, die übrigen
  Einstellungen bleiben.

## Updates und Offline

Plan LF-013 (`docs/agents/plans/2026-12-23-service-worker.md`).

### Versionszeile

- Unten auf dem Startbildschirm steht „Version f738003 vom 23.12.2026, 18:20 Uhr“: der
  kurze Commit-Hash und die Build-Zeit auf GitHub in deutscher Zeit (`Europe/Berlin`).
  So lässt sich die laufende Version der Push-Uhrzeit zuordnen.
- Lokal steht dort „Version lokal“.
- Gradle ersetzt dafür `@VERSION_LABEL@` in `index.html`. `data-version` und der Import
  von `js/lurking-fear.js` tragen weiter nur den Hash (`@VERSION@`).

### Vorrat

- Ein eigener Service Worker (`src/main/serviceworker/sw.js`) hält alle Dateien der Seite
  im Cache `lurking-fear-precache`: `index.html`, JS, Sounds, Musik, Icons, Manifest.
  Nach dem ersten Besuch ist das Spiel offline spielbar.
- Gradle schreibt die Liste in `build/site/sw.js` (`writeServiceWorker`), je Datei Pfad
  und SHA-256. Der Schlüssel im Cache ist `<pfad>?rev=<sha256>`, geladen wird mit
  `cache: 'reload'` am HTTP-Cache von GitHub Pages vorbei. Ein Update lädt nur Dateien mit
  geändertem Inhalt. `verifyPrecache` hängt an `check` und prüft, dass jede Datei mit
  aktuellem Hash in der Liste steht.
- Die Seite fordert Dateien ohne `rev` an, der Service Worker ordnet den Pfad ohne Query dem
  aktuellen Eintrag zu. Navigationen bekommen `index.html`, alles andere geht ans Netz.
- Teilanfragen: Safari streamt `<audio>` stückweise mit `Range`-Header. Der Service Worker
  antwortet darauf mit 206 und dem Ausschnitt aus dem Vorrat, wie Workbox `range-requests`
  (https://developer.chrome.com/docs/workbox/serving-cached-audio-and-video).

### Update-Ablauf

- Jeder Deploy ändert `index.html` und damit `sw.js`. Die neue `sw.js` installiert sich
  und wartet. Gesucht wird beim Öffnen, bei der Rückkehr in die App und alle 30 s
  (`ServiceWorkerUpdate`, `register` mit `updateViaCache: 'none'`).
- Wartet eine neue Version, erscheint auf dem Startbildschirm oben „Neue Version laden“.
  Die Region `#update-announcement` (`aria-live="polite"`, visuell versteckt) sagt
  VoiceOver „Neue Version verfügbar. Der Knopf dafür steht oben.“ an.
- Ein Tipp schickt `SKIP_WAITING`, die neue Version übernimmt, die Seite lädt neu. Wer die
  App schließt und wieder öffnet, bekommt sie auch ohne Knopf.
- Im Spiel ist der Startbildschirm verborgen: kein Hinweis, kein automatisches Neuladen.
- Lokal (`data-version="lokal"`) wird kein Service Worker registriert, damit Änderungen
  beim Entwickeln sofort sichtbar sind.

## Grafik

Plan LF-022 (`docs/agents/plans/2026-12-25-grafik.md`).

### Palette und Schrift

- Grundfarben in `index.html`: `--surface` `#000000` (Hintergrund), `--ink`
  `#ffffff` (Schrift, Titelversatz), `--accent` `#a0102a`, ein dunkles Karmesinrot (Knopffläche,
  Titel, Werte), und `--button-frame` `#ff2040`, ein helles Rot für den Knopfrahmen (invertiert `#00dfbf`).
- Invertiert gilt das exakte Komplement: Weiß, Schwarz, helles Türkis (`#5fefd5`). Im
  invertierten Modus gibt es also kein Rot. Bis zur Nachjustierung war der Akzent reines
  Rot `#ff0000`. `PagePaletteTest` wacht über Palette und Komplement.
- Knöpfe (seit LF-042, davor Fläche `--accent` mit dickem Rahmen in `--button-frame`):
  Schrift in `--ink`, die Gestaltung folgt der Stimmung.
  - Gruselig: ein weicher Lichtfleck ohne Rahmen. `::before` liegt hinter dem Text, ein
    `radial-gradient(ellipse closest-side, …)` aus `--accent`, der nach außen ins
    Durchsichtige (`transparent`) ausläuft, `inset: -25% -10%`. Er „atmet“ alle 5 s
    (`@keyframes breathe`: Deckkraft 0,7 und Größe 95 % in der Mitte, `ease-in-out`).
    `color-mix()` scheidet aus, weil `PagePaletteTest` Farbfunktionen außerhalb der
    Palette verbietet.
  - Niedlich: ein Neonschild, dünne glühende Röhre von 3 px in `--button-frame`, Rundung
    0,6 rem, äußerer und innerer `box-shadow`-Schein und `text-shadow` in
    `--button-frame`. Der Schein pulsiert sanft (`@keyframes neon-pulse`, 4 s).
  - Bei `prefers-reduced-motion: reduce` stehen Atmen und Pulsieren still.
  - Die Knöpfe der Startseite („Spiel starten“, „Neue Version laden“) zeigen immer den
    Lichtkegel, dort seitlich ohne Überstand, damit nichts quer scrollt. Die Startseite
    kennt die Stimmung nicht.
  - Invertiert gelten dieselben Farbvariablen, neue Farbwerte gibt es nicht.
- Alle Knopftexte, Beschriftung wie Wert, teilen eine Größe `--button-text-size`. Sie ist so
  groß, dass das breiteste Wort („Himmelsrichtungen“, etwa 8,6 em) mit Puffer für die
  iPhone-Schrift ungetrennt in die Knopfbreite passt, und durch die Bildschirmhöhe begrenzt,
  damit Beschriftung und zweizeiliger Wert in die mittlere Zeile passen.
- Titel und Überschriften: `system-ui`, Stärke 900, Versalien per
  `text-transform: uppercase`. Im Code stehen sie in natürlicher Schreibung („Pause“,
  „Game over“). Der Titel LURKING FEAR steht in `--accent` in einer Zeile, dahinter ein
  leicht weichgezeichneter `text-shadow` in `--ink`, 0,05 em nach rechts unten. Das Maß in
  `em` hält den Schatten auf Handy und PC im selben Verhältnis (seit der Nachjustierung,
  vorher feste 4 px).

### Spielfläche

- Die Fläche ist in drei gleich hohe Zeilen geteilt: oben die Überschrift, im mittleren
  Drittel höchstens ein Knopf, der dieses Drittel ausfüllt, unten klein der Text der
  letzten Ansage.
- Gezeigt wird nur der ausgewählte Menüpunkt. Dreht man weiter, ersetzt sein Knopf den
  bisherigen, außerhalb der Punkte bleibt nur die Überschrift.
- Beim Drehen gleitet der Inhalt des mittleren Drittels mit, wie die Seitenwechsel im
  Mental Unloader (MUL-013): Nach rechts gedreht gleitet der alte Knopf nach links hinaus
  und der neue kommt von rechts herein, nach links umgekehrt. Verlässt man das Menü,
  gleitet der Knopf zur Seite hinaus, beim Zurückdrehen kommt er von dort. 350 ms,
  `ease-out`, über die Web Animations API (`element.animate`). View Transitions wie im
  Mental Unloader legen ein Bild über die ganze Seite und brechen bei schnellem Drehen ab.
  Bei `prefers-reduced-motion: reduce` wechselt der Knopf ohne Bewegung.
- Die Richtung liefert `DialMenu` mit jeder `MenuChange` (`Turn`). Öffnen, Rückkehr und
  geänderte Optionswerte zeigen den Bildschirm ohne Gleiten (`Display.show` gegenüber
  `Display.slide`).
- Die Knöpfe sind nur Anzeige. Gewählt wird weiter durch Drehen, bestätigt durch Tippen
  irgendwo auf der Fläche.
- `PlayGame`, `PauseScreen`, `OptionsScreen` und `HighscoreScreen` geben über den Port
  `Display` einen fertigen `Screen` aus: `TitleScreen`, `MenuScreen`, `RecordScreen`,
  `NoticeScreen` oder `RoundScreen`. `PageScreen` zeichnet ihn in
  `#heading` und `#content`, den `RoundScreen` in das HUD.
- Seit LF-042 blinken am Rand des Knopfs Pfeile zu weiteren Menüpunkten (siehe
  „Hauptmenü > Pfeile zu weiteren Menüpunkten“). Unter Karte und Ergebnistabelle
  (`data-screen='map'` und `'record'`) bleibt der Lichtkegel auf die Knopfhöhe begrenzt,
  damit er Karte und Tabelle nicht überdeckt. Beim Gleiten wandert der Schein mit, erst
  der Rand der Fläche (`#surface`) schneidet ihn ab.

### Bildschirme

- Nach „Spiel starten“ und im Hauptmenü: der Titel, im Menü mit dem Knopf des gewählten
  Punkts.
- Startbildschirm: die Überschrift kleiner als sonst, darunter linksbündig die Absätze,
  unten fett der Tipp-Hinweis (`BriefingScreen`, seit LF-032).
- Pause: PAUSE mit „Weiter“, „Optionen“ oder „Hauptmenü“.
- Optionen: OPTIONEN, der Knopf trägt den Namen groß und den Wert kleiner darunter:
  Sprechtempo und Lautstärken „80 %“, ausgeschaltet „aus“, Zielhilfe „aus“, „kritisch“,
  „Treffer“ oder „Treffer und kritisch“, Vibration „an“/„aus“, Farben „normal“/„invertiert“, Stimmung „gruselig“/„niedlich“, „Zurück“ ohne
  Wert. Der Wert folgt jeder Änderung sofort.
- Highscore: HIGHSCORE mit „Zurück“, auf dem Rekord eine Tabelle aus „Gegner“ mit der
  Summe, darunter je Art mit Abschüssen eine Zeile wie „Hunde“ und „Zombies“ (niedlich
  „Welpen“ und „Einhörner“), dann Dauer „3:24“, Schüsse, Treffer, Kopfschüsse (niedlich Herztreffer) und Datum
  „24.12.2026“. Bezeichnungen in `--ink`, Werte in `--accent`. Ohne Rekord „Noch kein
  Highscore.“
- Runde: HUD oben und unten rechts, Ansagetext unten links, auch solange sie im
  Hintergrund ruht.
- Nach der Runde, zusammen mit der Statistik: GAME OVER nach dem Tod, TUTORIAL GESCHAFFT
  nach dem Tutorial, in beiden Stimmungen gleich. Darunter steht die Statistik der Runde
  als Tabelle wie beim Highscore, nur ohne Datum (`RecordScreen`, seit LF-026).
  Seit LF-041 steht die Tabelle in einem festen Bereich (`#record-frame`, Layout
  `data-screen='record'`), darunter der Knopf des Ergebnismenüs im gleitenden Slot.

### HUD

Plan LF-026 (`docs/agents/plans/2026-12-27-hud.md`).

- Oben rechts `#ammo`: Silhouette der gezogenen Waffe, Schuss im Magazin und „/ ∞“, fett,
  `3rem`. Unten rechts `#lives`: ein Kreuz und die verbleibenden Leben, gleich groß. Der
  Ansagetext steht in der Runde links daneben (`data-screen="round"` auf `#surface`) und
  bricht vor den Leben um. In den Menüs bleibt er mittig.
- Die Waffen sind einfarbige Silhouetten in `--ink`: `beretta.png` und `shotgun.png` dienen
  nur als CSS-Maske (`mask-image`, für Safari zusätzlich `-webkit-mask-image`). Beide
  Bilder sind PNG mit Alphakanal, `shotgun.png` wurde dafür einmal vom weißen Hintergrund
  freigestellt, `beretta.png` war zwar RGBA, aber voll deckend und wurde ebenso
  freigestellt. `PageLayoutTest` prüft Signatur, Farbtyp und durchsichtige Ecken.
- Das Kreuz zeichnet `.cross` mit zwei Verläufen in `--accent`, ohne Bild und ohne
  Schriftzeichen.
- Im Storymodus steht unten rechts neben den Leben `#medikits`: ein Verbandskasten
  (`.medikit`, Kasten mit Kreuz aus CSS-Rahmen und zwei Verläufen in `--ink`) und die Zahl
  der Medikits (seit LF-053). `PlayerStatus.medikits` ist nur gesetzt, wenn der Vorrat
  begrenzt ist. In Tutorial, Arcade und Zufallsmodus bleibt `#medikits` verborgen.
- Bei 0 Schuss, 0 Leben bzw. 0 Medikits steht die Zahl in `--accent`. Steht der begrenzte
  Vorrat der gezogenen Waffe auf 0, wird auch „/ 0“ rot (`#reserve` mit `.empty`), das
  unbegrenzte „/ ∞“ bleibt weiß. Während des Nachladens blinkt
  die Zahl langsam (`.reloading`), angezeigt bleibt der alte Stand, bis das Magazin voll
  ist.
- Sichtbar ist das HUD, solange der letzte Bildschirm ein `RoundScreen` ist: von
  Rundenstart bis GAME OVER bzw. TUTORIAL GESCHAFFT, auch nach dem tödlichen Biss mit
  roter 0. Pause und Optionen sind andere Bildschirme und verbergen es. `PlayGame` zeigt
  einen neuen `RoundScreen` nur, wenn sich der `PlayerStatus` ändert, und `PageScreen`
  aktualisiert dann nur die Werte im HUD.
- Bei 1 Leben pulsiert die ganze Fläche mit jedem Herzschlag in `--accent` (`#pulse`): in
  100 ms auf 35 % Deckkraft, in 400 ms zurück auf 0. Ein Biss blendet eine Vignette auf
  (`#vignette`, radialer Verlauf von durchsichtig in der Mitte zu `--accent` am Rand), die
  in 1 s ausblendet. Beim tödlichen Biss bleibt sie stehen, bis ein Bildschirm kommt, der
  kein `RoundScreen` ist. Dann entfernt `PageDisplay` alle Effekte.
- Die Effekte hängen an den Klängen: `SeenSoundStage` liegt vor `FeltSoundStage` und
  setzt `HEARTBEAT`, `PLAYER_HURT` und `PLAYER_DEATH` in `Display.flash` um, bevor die
  Stimmung den Klang umsetzt. Deshalb laufen Bild und Klang im selben Takt, das Pulsieren
  endet mit dem Herzschlag (Pause, Tod), und die Vignette erscheint auch in der niedlichen
  Stimmung, in der `PLAYER_HURT` stumm ist.
- Die Effektebenen liegen hinter HUD und Ansagetext und fangen keine Berührungen ab
  (`pointer-events: none`).
