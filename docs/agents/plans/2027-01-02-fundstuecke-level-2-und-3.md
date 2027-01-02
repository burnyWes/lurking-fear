---
date: 2027-01-02T13:45:00+01:00
git_commit: 1e7490cf53ab399be8f55bc3384820d55b4201ba
branch: main
story: LF-054
topic: "Hindernisse und Fundstücke für Level 2 und 3"
tags: [plan, story, obstacles, finds, inspection, docs]
status: in-progress
---

# PLAN: LF-054 — Hindernisse und Fundstücke für Level 2 und 3

Level 2 und 3 bekommen die Hindernisse und Fundorte, die in `docs/levels/level-2.md` und
`docs/levels/level-3.md` stehen. Alle Fundorte lassen sich per Wisch nach oben untersuchen
und sprechen ihre Texte in beiden Stimmungen.

## Akzeptanzkriterien

- Level 2 hat neue Hindernisse:
  - `s` auf (1, 4) am Ende der Sackgasse und auf (0, 0)
  - `m` auf (9, 6), (10, 6), (9, 5) und (10, 5), wo vorher Wand war
- Level 2 hat diese Fundorte:
  - `a` Rollcontainer mit 30 Pistolenkugeln
  - `b` verstaubter Aktenschrank mit 30 Pistolenkugeln
  - `c` Tisch mit einem Medikit
  - `d` Aktenschränke, leer
- Level 3 hat ein neues `m` auf (6, 7) neben dem Tresor.
- Level 3 hat diese Fundorte:
  - `a` Schreibtisch mit der Schrotflinte, wie bisher
  - `b` Kaffeetisch mit 6 Schrotpatronen
  - `c` Barrikade, leer
  - `d` Aktenschrank mit einem Medikit
  - `e` Theke mit 30 Pistolenkugeln
- Alle Texte stehen wortgleich wie in den md-Files im Spiel, jeweils gruselig und
  niedlich, vor und nach dem Fund.
- Karte und Umgebungsansage in der Pause zeigen die roten Bereiche beider Level und nennen
  sie.

## Wesentliche Entscheidungen

- Der Bedienhinweis für das Medikit bleibt nur in Level 1. In Level 2 und 3 sprechen die
  Medikit-Funde ihn nicht.
- Die Texte aus den md-Files sind vom Nutzer freigegeben und werden nicht mehr umformuliert.
- Schrotpatronen, die man vor der Schrotflinte findet, landen im Vorrat der Schrotflinte
  (`Arsenal.stock`). Ein neuer Mechanismus ist nicht nötig.

## Umsetzung

### Phase 1: Level 2 (Domäne)

- [x] `StoryLevelTest`: Level 2 hat die neuen Hindernisse.
- [x] `StoryLevelTest`: Level 2 deklariert die Fundorte a bis d mit ihren Funden.
- [x] `Arena.STORY_LEVEL_TWO`: Hindernisse einzeichnen.
- [x] `StoryLevel`: `LEVEL_TWO_FIND_SPOTS` anlegen. `findDrawing` und `findSpots` liefern
  für `TWO` die Zeichnung und die vier Fundorte.
- [x] Bestehende Tests für Level 2 (Wege, Gegner, Fixtures) bleiben grün.

#### Automatische Prüfung

- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft durch.

### Phase 2: Level 3 (Domäne)

- [x] `StoryLevelTest`: Level 3 hat das neue `m` auf (6, 7).
- [x] `StoryLevelTest`: Level 3 deklariert die Fundorte a bis e.
- [x] `Arena.STORY_LEVEL_THREE`: `m` auf (6, 7).
- [x] `StoryLevel.LEVEL_THREE_FIND_SPOTS` und `findSpots` an die neue Karte anpassen.
- [x] `FindRoundTest` oder `LevelThreeRoundTest`: Schrotpatronen vor der Schrotflinte
  landen im Vorrat, ohne Fehler.
- [x] Tresor, Trigger-Feld 3 und Boss-Hund bleiben unverändert (bestehende Tests grün).

#### Automatische Prüfung

- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft durch.

### Phase 3: Texte (application)

- [x] `SpokenInspectionTest`: Je Fundort in Level 2 und 3 ein Test für den Fund- und den
  Danach-Text, gruselig und niedlich.
- [x] `SpokenInspection`: `levelTwoSpot` (a bis d) anlegen und in `spotIn` einhängen.
  `levelThreeSpot` um b bis e erweitern.
- [x] `notes.txt`: „Level 2 braucht noch Hindernisse und Fundstücke“ auf `x` setzen und
  nach DONE verschieben.
- [ ] Plan auf `status: done` setzen.

#### Automatische Prüfung

- [x] `gradlew test` läuft grün.
- [x] `gradlew check -x test` läuft durch.

#### Manuelle Prüfung

- [ ] Level 2 per Passwort laden. Alle Fundorte untersuchen, in beiden Stimmungen.
- [ ] Level 2: Durch den Schacht mit den neuen Aktenschränken kommt man gut durch.
- [ ] Level 3 per Passwort laden. Fundorte untersuchen. Schrotpatronen vor der Schrotflinte
  einsammeln, danach die Schrotflinte aufnehmen: Der Vorrat stimmt.
- [ ] In beiden Levels pausieren: Die Karte zeigt rote Bereiche, die Umgebungsansage nennt
  sie.
- [ ] Am PC dasselbe mit Tastatur.

## Nicht Teil dieses Plans

- Zerbrochenes Fenster in Level 3, textlich und akustisch (eigene Notiz)
- Bessere Aufsammelklänge (eigene Notizen)

## Verweise

- `docs/levels/level-2.md`, `docs/levels/level-3.md`
- `docs/agents/plans/2027-01-01-fundstuecke-und-untersuchen.md` (LF-052)
- `docs/agents/plans/2027-01-02-medikit-und-fundbereiche.md` (LF-053)
