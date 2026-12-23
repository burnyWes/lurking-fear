---
date: 2026-12-23T21:47:39+00:00
git_commit: 57dcf05bd63d1d7d821546364872955c421376de
branch: main
story: LF-017
topic: "Highscore der besten Arcade-Runde"
tags: [plan, highscore, main-menu, arcade, persistence]
status: ready
---

# PLAN: LF-017 — Highscore der besten Arcade-Runde

Ziel: Das Spiel merkt sich lokal die beste Arcade-Runde mit allen Werten und dem Datum. Ein neuer Punkt „Highscore“ im Hauptmenü liest sie vor. Später soll der Highscore global werden, das kommt als Notiz in `docs/notes.txt`.

## Akzeptanzkriterien

- Hauptmenü: Tutorial (0°), Arcade-Modus (+30°), Highscore (+60°), Optionen (+90°).
- Tippen auf „Highscore“ legt ein neues „vorne“ fest und öffnet ein Drehmenü mit „Zurück“ (0°, beim Öffnen ausgewählt) und dem Rekord (+30°).
- Beim Öffnen mit Rekord wird angesagt: „Highscore. 23 Zombies in 4 Minuten 12. 80 Schüsse, 60 Treffer, davon 9 Kopfschüsse. Erzielt am 23. Dezember 2026. Dreh dich nach links und tippe, um zurückzukehren.“
- Beim Öffnen ohne Rekord wird angesagt: „Highscore. Noch kein Highscore. Spiele den Arcade-Modus, um einen aufzustellen. Dreh dich nach links und tippe, um zurückzukehren.“
- Drehen auf den Rekord-Punkt und Tippen darauf lesen den Rekord vor. Wischen nach oben wiederholt die Ansage des gewählten Punkts. Die übrigen Wischgesten bewirken nichts.
- „Zurück“ funktioniert wie in den Optionen: Das alte „vorne“ gilt wieder, angesagt wird „Hauptmenü. Highscore“, und die Musik läuft ohne Neustart weiter.
- Nur Arcade-Runden zählen. Eine Runde ist ein neuer Rekord, wenn sie mehr Kills hat, oder gleich viele Kills in kürzerer Zeit. Die erste Arcade-Runde ist immer ein Rekord.
- Bei einem neuen Rekord beginnt die Statistik mit „Du bist tot. Neuer Highscore! 23 Zombies in …“
- Der Rekord liegt im `localStorage` unter `lurking-fear.highscore` und bleibt nach einem Neustart erhalten.

## Wesentliche Entscheidungen

1. **Rekord:** Der Typ `Highscore(RoundStatistics round, CalendarDate achievedOn)` in `domain` bekommt die Regel `isBeatenBy(RoundStatistics)`.
2. **Speicherung:** Der Port `HighscoreStore` (`load`/`save`) funktioniert wie `SettingsStore`. Der Adapter `infrastructure/highscore/LocalStorageHighscoreStore` und `HighscoreFormat` kommen hinzu. So kann später ein Firestore-Adapter dahinter gesteckt werden.
3. **Datum:** Der Port `Calendar.today()` liefert `CalendarDate(day, month, year)`. Der Adapter `infrastructure/time/BrowserCalendar` liest die lokale Zeit über `new Date()` und braucht kein `java.time`.
4. **Bildschirm:** `HighscoreScreen` mit `DialMenu<HighscoreItem>` (`BACK`, `RECORD`) und `SpokenHighscore`, nach dem Muster von `OptionsScreen`. `PlayGame` bekommt die neue Phase `IN_HIGHSCORE`.
5. **Kein Zurücksetzen:** Es kommt nur als Idee in die Notizen.

## Phase 1: Arcade merkt sich den Rekord und sagt ihn an

- [ ] TDD `CalendarDate` mit Prüfung der Werte (Monat 1 bis 12, Tag 1 bis 31).
- [ ] TDD `Highscore.isBeatenBy`: mehr Kills gewinnen, bei Gleichstand die kürzere Dauer, bei gleicher Dauer bleibt der alte Rekord.
- [ ] Ports `HighscoreStore` und `Calendar` in `domain`, Fakes `InMemoryHighscoreStore` und `FixedCalendar` in den Tests.
- [ ] `PlayGame`: Wenn die Statistik einer Arcade-Runde fällig ist, wird sie mit dem gespeicherten Rekord verglichen. Ein neuer Rekord wird mit `calendar.today()` gespeichert.
- [ ] `SpokenStatistics.of(statistics, newHighscore)` setzt „Neuer Highscore! “ hinter die Eröffnung.
- [ ] `HighscoreFormat` (Text mit Schlüsseln wie bei `SettingsFormat`, ungültiger Text liefert `Optional.empty()`) und `LocalStorageHighscoreStore`.
- [ ] `BrowserCalendar` über `@JSBody`, dazu die Verdrahtung in `LurkingFear`.
- [ ] Tests: der erste Arcade-Tod ist ein Rekord, ein schlechterer Tod nicht, das Tutorial speichert nichts, `HighscoreFormatTest` mit Hin- und Rückweg.
- [ ] Automatisiert: `gradlew test` und `gradlew check -x test` laufen grün, ebenso der Architekturtest.

## Phase 2: Menüpunkt „Highscore“

- [ ] `MainMenuItem.HIGHSCORE` zwischen `ARCADE` und `OPTIONS`, Name „Highscore“.
- [ ] `HighscoreItem`, `SpokenHighscore` (Monatsnamen, Dauer wie in `SpokenStatistics`, gemeinsamer Satzbau ohne Doppelung) und `HighscoreScreen`.
- [ ] `PlayGame`: `IN_HIGHSCORE` in `onFrame`, `respondTo` und `inform`. Für Öffnen und Zurück werden dieselben Hilfen wie bei den Optionen verwendet.
- [ ] Tests in `PlayGameTest`: Lage im Menü, Ansage beim Öffnen mit und ohne Rekord, Rekord beim Drehen und Tippen, Zurück, Wischen nach oben. Die Optionen-Tests werden auf +90° angepasst.
- [ ] `docs/design.md`: Bereiche im Hauptmenü aktualisieren, neuer Abschnitt „Highscore“.
- [ ] `docs/notes.txt` unter TODO: „Highscore global machen, etwa mit Firestore wie im Mahlzeitenplaner“ und „Highscore zurücksetzen“.
- [ ] Automatisiert: `gradlew test` und `gradlew check -x test` laufen grün.
- [ ] Manuell: Am Handy eine Arcade-Runde spielen, „Neuer Highscore!“ hören, im Menü „Highscore“ den Rekord mit Datum hören und nach einem Neuladen erneut hören.
