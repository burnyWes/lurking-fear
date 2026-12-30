---
date: 2026-12-30T14:34:10+00:00
git_commit: b683a442d823785cc7f178642a983a45ec8268e5
branch: main
story: LF-044
topic: "Neues Spiel und Spiel laden im Storymodus"
tags: [plan, story, menu, password, briefing, keyboard]
status: done
---

# PLAN: LF-044 — Neues Spiel und Spiel laden im Storymodus

Der Storymodus bekommt ein eigenes Drehmenü mit „Neues Spiel“ und „Spiel laden“. Jedes Level
ab Level 2 hat ein festes Passwort aus vier Wischgesten, das im Briefing genannt wird. Mit
diesem Passwort startet man das Level später direkt. Grundlage ist der Notizeintrag „Neues
Spiel und Spiel laden im Storymodus“ in `docs/notes.txt`.

## Akzeptanzkriterien

- Story im Hauptmenü öffnet ein Drehmenü mit „Zurück“, „Neues Spiel“ und „Spiel laden“, von
  links nach rechts. „Neues Spiel“ steht vorne.
- „Neues Spiel“ startet Level 1 wie bisher. „Zurück“ und Escape führen ins Hauptmenü.
- Das Briefing jedes Levels ab Level 2 nennt das Passwort:
  - gesprochen als „Passwort: links, oben, rechts, rechts.“ direkt vor der Startaufforderung,
  - angezeigt als eigener letzter Absatz `Passwort: ← ↑ → →`.
- Level 2 hat das Passwort `← ↑ → →`.
- „Spiel laden“ öffnet die Passworteingabe. Jede Wischgeste bzw. Pfeiltaste wird mit
  `Sound.MENU_SELECT` und der gesprochenen Richtung bestätigt und als Pfeil angezeigt, noch
  fehlende Stellen erscheinen als `_`.
- Nach der vierten Geste wird automatisch geprüft:
  - Richtig: Das Briefing des Levels öffnet sich, das Level startet mit `Loadout.fresh()`, und
    der Satz „Waffen und Gesundheit hast du aus Level 1 mitgenommen.“ entfällt.
  - Falsch: `Sound.MENU_UNSELECT` und „Falsches Passwort.“, die Eingabe ist wieder leer.
- Tippen (oben oder unten) bzw. Escape in der Passworteingabe führt zurück ins Storymenü.
- Wer Level 2 regulär erreicht, behält wie bisher sein mitgenommenes Loadout und hört den Satz
  dazu.
- „Nochmal“ im Ergebnismenü eines geladenen Levels startet es wieder mit frischem Loadout.
- Jedes Level ab Level 2 hat ein Passwort aus genau vier Richtungen, Level 1 hat keines, und
  keine zwei Passwörter sind gleich (Test).

## Wesentliche Entscheidungen und Abwägungen

1. **Das Passwort enthält nur das Level:** Geladen wird immer mit `Loadout.fresh()`.
   - Warum: Kurz, fest pro Level, blind gut zu merken.
   - Auswirkung: Das Briefing muss wissen, wie man ins Level gekommen ist (neues Spiel,
     regulär erreicht, geladen).
2. **Vier Wischrichtungen, vier Gesten lang:**
   - Warum: Die Richtungen sind eindeutig, und Tippen bleibt frei für Abbrechen.
   - Auswirkung: `PasswordStroke` und `StoryPassword` werden Value Objects in `domain`.
     `StoryLevel` liefert sein Passwort und findet das Level zu einem Passwort.
3. **Storymenü als Drehmenü:** nach dem Muster von `RandomMenuItem` und `RandomScreen`, ohne
   einstellbare Werte.
   - Auswirkung: eine neue `Phase.IN_STORY_MENU`, Tastatur über `KeyContext.PLAIN_MENU`.
4. **Die Eingabe prüft automatisch und hat kein Löschen:** Tippen bricht ab.
   - Auswirkung: eine neue `Phase.ENTERING_PASSWORD` mit eigenem
     `KeyContext.PASSWORD_ENTRY`. Pfeiltasten geben Richtungen ein, Escape bricht ab, `I`
     wiederholt die Ansage. Auf dem Handy ist Wischen nach oben hier ein Passwortzeichen und
     keine Info-Geste.
5. **Das Passwort steht nur im Briefing:** Pause und Statistik bleiben unverändert.
6. **Keine neuen Audiodateien:** Bestätigung mit `MENU_SELECT`, Fehler mit `MENU_UNSELECT`,
   Erfolg mit `MENU_OPEN`.
7. **Keine neue Screen-Art:** Die Passworteingabe nutzt `NoticeScreen` (Überschrift
   „Passwort eingeben“, Text etwa `← ↑ _ _`). Der Hinweis zur Bedienung wird gesprochen.

## Ausgangslage

```
Hauptmenü ── STORY ──► Briefing Level 1 ──► Runde ──► Ausgang erreicht
                       (Loadout.fresh)                     │
                                                           ▼
                                         Statistik (AWAITING_NEXT_LEVEL)
                                                           │ Tippen
                                                           ▼
                                         Briefing Level 2 ──► Runde ──► Ergebnismenü
                                         (mitgenommenes Loadout)
```

- `domain/StoryLevel.java`: Enum `ONE`, `TWO` mit `arena()` und `next()`.
- `application/PlayGame.java:834`: STORY startet direkt `new PlayedLevel.Story(StoryLevel.ONE)`.
- `application/PlayGame.java:543–544`: Nach dem Levelende öffnet Tippen das nächste Briefing
  mit `carriedLoadout`.
- `application/LevelBriefing.java:19–22`: `CARRIED_OVER` enthält den Satz über das
  mitgenommene Loadout und „Auch der zweite Fahrstuhl pingt alle drei Sekunden.“
- `application/PlayedLevel.java`: `record Story(StoryLevel level)`.
- `application/KeyboardControls.java`: Belegung je `KeyContext`, Pfeiltasten gibt es nur in
  Menüs (Schritt links/rechts, Wert hoch/runter).

## Zielbild

```
Hauptmenü ── Story ──► Storymenü
                         Zurück ──────────► Hauptmenü
                         Neues Spiel ─────► Briefing Level 1 (NEW_GAME, fresh)
                         Spiel laden ─────► Passworteingabe
                                              ├─ 4 Gesten, richtig ─► Briefing Level N
                                              │                        (LOADED, fresh)
                                              ├─ 4 Gesten, falsch ──► „Falsches Passwort.“, leer
                                              └─ Tippen / Escape ───► Storymenü

Levelende ── Tippen ──► Briefing Level N+1 (REACHED, mitgenommenes Loadout)
```

Storymenü:

```
   Zurück      Neues Spiel      Spiel laden
               ^ vorne
```

Passworteingabe nach zwei Gesten:

```
Passwort eingeben

← ↑ _ _
```

Briefing von Level 2, geladen (der Satz über das Loadout fehlt):

```
Level 2 — Der 11. Stock

Die Fahrstuhltür schließt sich hinter dir. …

Auch der zweite Fahrstuhl pingt alle drei Sekunden.

Passwort: ← ↑ → →

Tippe auf den Bildschirm, um zu starten.
```

## Abstraktionen und Wiederverwendung

- `src/main/java/lurkingfear/game/domain`
  - `StoryMenuItem.java` - neu: `BACK`, `NEW_GAME`, `LOAD`, `fromLeftToRight()`, `front()`
  - `PasswordStroke.java` - neu: `UP`, `DOWN`, `LEFT`, `RIGHT`, `arrow()`,
    `ofGesture(Gesture)` als `Optional`
  - `StoryPassword.java` - neu: Record mit genau vier `PasswordStroke`, `shown()` als Pfeile
  - `PasswordEntry.java` - neu: sammelt Striche, `add(PasswordStroke)` liefert nach dem vierten
    Strich das fertige `StoryPassword` und leert sich, `shown()` mit `_` für fehlende Stellen
  - `StoryLevel.java` - `password()` als `Optional<StoryPassword>`,
    `unlockedBy(StoryPassword)` als `Optional<StoryLevel>`
- `src/main/java/lurkingfear/game/application`
  - `StoryArrival.java` - neu: `NEW_GAME`, `REACHED`, `LOADED`
  - `PlayedLevel.java` - `record Story(StoryLevel level, StoryArrival arrival)`
  - `StoryScreen.java` - neu: Storymenü nach dem Muster von `RandomScreen` (DialMenu, Ansagen,
    Kanten)
  - `PasswordScreen.java` - neu: Passworteingabe mit `PasswordEntry`, Ansagen und `NoticeScreen`
  - `SpokenStory.java` - neu: Menünamen, Bedienhinweise, Richtungswörter, „Falsches Passwort.“
  - `LevelBriefing.java` - Passwortsatz und -absatz, Loadout-Satz nur bei `REACHED`
  - `KeyCommand.java` - `STROKE_UP`, `STROKE_DOWN`, `STROKE_LEFT`, `STROKE_RIGHT`
  - `KeyContext.java` - `PASSWORD_ENTRY`
  - `KeyboardControls.java` - Belegung für `PASSWORD_ENTRY`
  - `PlayGame.java` - Phasen `IN_STORY_MENU`, `ENTERING_PASSWORD`, Verdrahtung

## Logging und Beobachtbarkeit

Keine Änderungen.

## Umsetzung

### Phase 1: Storymenü

Abhängigkeiten: keine

Story im Hauptmenü öffnet ein Drehmenü mit „Zurück“ und „Neues Spiel“. „Spiel laden“ kommt
in Phase 3 dazu.

**Aufgaben**:
- [x] `StoryMenuItem` mit `BACK` und `NEW_GAME` test-getrieben anlegen, `front()` ist
  `NEW_GAME`.
- [x] `StoryArrival` anlegen und `PlayedLevel.Story` um `arrival` erweitern. Alle Aufrufer
  anpassen: Hauptmenü bzw. „Neues Spiel“ `NEW_GAME`, `PlayGame.java:544` `REACHED`, Tests
  entsprechend.
- [x] `SpokenStory` mit Titel „Storymodus“, Namen „Zurück“ und „Neues Spiel“ sowie
  Bedienhinweis für Touch und Tastatur nach dem Muster von `SpokenRandomSetup`.
- [x] `StoryScreen` nach dem Muster von `RandomScreen`: `open`, `turnTo`, `describe`,
  `isBackSelected`, `isNewGameSelected`, `edges`, Kantenhinweise wie beim Zufallsmenü.
- [x] `PlayGame`: `Phase.IN_STORY_MENU`, `confirm(STORY)` öffnet das Storymenü,
  `confirmInStoryMenu()` startet bei „Neues Spiel“ Level 1 mit `Loadout.fresh()` und kehrt bei
  „Zurück“ bzw. Escape ins Hauptmenü zurück. Drehen, Info-Geste, `keyContext()` als
  `PLAIN_MENU`.

**Automatisierte Verifikation**:
- [x] `PlayGameTest`: Story öffnet das Storymenü mit „Neues Spiel“ vorne und Ansage.
- [x] `PlayGameTest`: „Neues Spiel“ öffnet das Briefing von Level 1, bestehende Storytests
  laufen über das Storymenü weiter grün.
- [x] `PlayGameTest`: „Zurück“ führt ins Hauptmenü.
- [x] `PcPlayGameTest`: Pfeiltasten wählen, Enter bestätigt, Escape führt ins Hauptmenü.
- [x] `gradlew test` und `gradlew check -x test` laufen durch.

**Manuelle Verifikation**:
- [x] Auf dem Handy Story öffnen, drehen, „Neues Spiel“ starten, ein zweites Mal öffnen und
  „Zurück“ wählen.

### Phase 2: Passwort im Briefing

Abhängigkeiten: Phase 1

Jedes Level ab Level 2 bekommt ein festes Passwort, das im Briefing genannt wird. Der Satz
über das mitgenommene Loadout erscheint nur noch beim regulären Erreichen.

**Aufgaben**:
- [x] `PasswordStroke` test-getrieben mit `arrow()` (`↑ ↓ ← →`) und `ofGesture` (nur die vier
  Wischgesten, sonst leer).
- [x] `StoryPassword` test-getrieben: genau vier Striche, sonst `IllegalArgumentException`,
  `shown()` liefert `← ↑ → →`.
- [x] `StoryLevel.password()`: `ONE` leer, `TWO` `LEFT, UP, RIGHT, RIGHT`.
- [x] `StoryLevel.unlockedBy(StoryPassword)` liefert das passende Level oder leer.
- [x] `SpokenStory`: Richtungswörter „oben“, „unten“, „links“, „rechts“ und
  `passwordOf(StoryPassword)` → „Passwort: links, oben, rechts, rechts.“
- [x] `LevelBriefing`: Bei vorhandenem Passwort einen letzten Absatz `Passwort: ← ↑ → →` und
  den gesprochenen Satz vor der Startaufforderung. Den Loadout-Satz nur bei
  `StoryArrival.REACHED`, „Auch der zweite Fahrstuhl …“ bleibt immer.

**Automatisierte Verifikation**:
- [x] `StoryLevelTest`: Level 1 hat kein Passwort, jedes andere Level eines aus vier Strichen,
  alle Passwörter sind verschieden, `unlockedBy` findet jedes Level über sein Passwort und
  ein unbekanntes nicht.
- [x] `LevelBriefingTest`: Level 2 nennt das Passwort gesprochen und angezeigt, mit Loadout-Satz
  bei `REACHED` und ohne bei `LOADED`, Level 1 nennt kein Passwort.
- [x] `KeyboardWordingTest` bleibt grün.
- [x] `gradlew test` und `gradlew check -x test` laufen durch.

**Manuelle Verifikation**:
- [x] Level 1 durchspielen und im Briefing von Level 2 das Passwort hören und sehen.

### Phase 3: Spiel laden

Abhängigkeiten: Phase 2

„Spiel laden“ öffnet die Passworteingabe, ein richtiges Passwort startet das Level mit
frischem Loadout.

**Aufgaben**:
- [x] `StoryMenuItem.LOAD` zwischen `BACK` und `NEW_GAME` ergänzen, Name „Spiel laden“.
- [x] `PasswordEntry` test-getrieben: sammelt Striche, `shown()` mit `_` für fehlende
  Stellen, nach dem vierten Strich fertiges `StoryPassword` und leer.
- [x] `KeyCommand` `STROKE_UP`, `STROKE_DOWN`, `STROKE_LEFT`, `STROKE_RIGHT` sowie
  `KeyContext.PASSWORD_ENTRY` mit Pfeiltasten → Striche, Escape → `BACK`, `I` → `INFORM`,
  ohne Wiederholung beim Halten.
- [x] `SpokenStory`: Titel „Passwort eingeben“, Hinweis „Wische vier Richtungen. Tippe, um
  abzubrechen.“ bzw. „Drücke vier Pfeiltasten. Escape bricht ab.“, „Falsches Passwort.“
- [x] `PasswordScreen`: `open` zeigt `NoticeScreen` und sagt Titel und Hinweis,
  `enter(PasswordStroke)` spielt `MENU_SELECT`, sagt die Richtung und aktualisiert die
  Anzeige, nach dem vierten Strich wird das fertige Passwort zurückgegeben.
- [x] `PlayGame`: `Phase.ENTERING_PASSWORD`, „Spiel laden“ öffnet die Eingabe, Wischgesten
  und Pfeiltasten werden zu Strichen. Richtiges Passwort: `MENU_OPEN` und
  `openBriefing(new PlayedLevel.Story(level, LOADED), Loadout.fresh())`. Falsches Passwort:
  `MENU_UNSELECT`, „Falsches Passwort.“ und leere Anzeige. Tippen bzw. Escape: `MENU_CLOSE`,
  zurück ins Storymenü. Info-Geste bzw. `I` wiederholt Titel, Eingabestand und Hinweis.

**Automatisierte Verifikation**:
- [x] `PasswordEntryTest`: Anzeige nach null bis drei Strichen, Rückgabe und Leeren nach dem
  vierten.
- [x] `KeyboardControlsTest`: Belegung von `PASSWORD_ENTRY`, Halten wiederholt keine Striche.
- [x] `PlayGameTest`: `← ↑ → →` startet das Briefing von Level 2 ohne Loadout-Satz, die Runde
  beginnt mit voller Gesundheit und vollen Magazinen.
- [x] `PlayGameTest`: falsches Passwort sagt „Falsches Passwort.“ und leert die Anzeige,
  danach lädt das richtige.
- [x] `PlayGameTest`: Tippen führt ins Storymenü zurück, „Nochmal“ nach dem Tod in einem
  geladenen Level startet mit frischem Loadout.
- [x] `PcPlayGameTest`: Pfeiltasten geben das Passwort ein, Escape bricht ab.
- [x] `gradlew build` läuft durch.

**Manuelle Verifikation**:
- [x] Auf dem Handy „Spiel laden“ öffnen, einmal falsch und dann `← ↑ → →` wischen, Level 2
  startet und das Briefing nennt kein mitgenommenes Loadout.
- [x] Am PC dasselbe mit den Pfeiltasten, Escape führt ins Storymenü zurück.

## Notizen zur Umsetzung

- Die vierte Geste wird nicht gesprochen: Die folgende Ansage (Briefing bzw. „Falsches
  Passwort.“) würde sie sofort unterbrechen. Ton (`MENU_SELECT`, dann `MENU_OPEN` bzw.
  `MENU_UNSELECT`) bestätigt sie trotzdem.
- `I` in der Passworteingabe sagt den Eingabestand in Worten („Eingegeben: links.“ bzw. „Noch
  nichts eingegeben.“), nicht als Pfeile. Dafür hat `PasswordEntry` zusätzlich `entered()`.
- Auf dem Handy gibt es in der Passworteingabe keine Info-Geste: Wischen nach oben ist ein
  Strich, zwei Finger tun nichts.
- `StoryScreen` liefert `selected()` statt `isBackSelected`/`isNewGameSelected`, `PlayGame`
  verzweigt per `switch` über `StoryMenuItem`.
- Nach der manuellen Prüfung getauscht: „Neues Spiel“ steht links von „Spiel laden“, bleibt aber
  vorne. „Spiel laden“ erreicht man durch Drehen nach rechts.
- Alle drei Phasen wurden in einem Zug umgesetzt, „Spiel laden“ war daher von Anfang an im Menü.

## Verweise

- `docs/notes.txt`, TODO „Neues Spiel und Spiel laden im Storymodus“
- `docs/agents/plans/2026-12-28-zufallsmodus.md` (Muster für das Zufallsmenü)
- `src/main/java/lurkingfear/game/application/RandomScreen.java`
- `src/main/java/lurkingfear/game/application/LevelBriefing.java`
- `src/main/java/lurkingfear/game/application/PlayGame.java`
