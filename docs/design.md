# Lurking Fear – Design

## Messungen auf dem iPhone

Machbarkeits-Durchstich LF-001 (`docs/agents/plans/2026-12-21-machbarkeits-durchstich.md`).
Gemessen als Web-App in Safari auf dem iPhone, mit Kopfhörern, Seite unter
`https://burnywes.github.io/lurking-fear/`.

| Messung | Frage | Ergebnis | Datum |
|---|---|---|---|
| M1 | Ist die Richtung hörbar, werden vorne und hinten verwechselt? | offen | |
| M2 | Ist Web Audio bei gestelltem Lautlos-Schalter hörbar? | ✔ hörbar | 2026-12-21 |
| M3 | Ist die eigene Sprachausgabe verständlich und bei Lautlos hörbar? | ✔ verständlich und hörbar | 2026-12-21 |
| M4 | Wie genau kann man mit dem Gyroskop zielen? | offen | |
| M5 | Werden die fünf Gesten ohne VoiceOver erkannt? | ✔ zuverlässig erkannt | 2026-12-21 |

### M2 – Lautlos-Schalter

- ✔ Ein HRTF-Rauschstoß über Web Audio ist bei gestelltem Lautlos-Schalter hörbar.
- Voraussetzung ist `navigator.audioSession.type = 'playback'`, gesetzt vor dem Anlegen
  des `AudioContext` und aus dem Tipp auf „Spiel starten“ heraus.
- Folgerung: Der Spieler muss vor dem Spielen nichts am Gerät umstellen. In
  Straight-Line-Navigation ohne `audioSession` blieb Web Audio bei Lautlos stumm.
- Ein Rauschstoß von vorne wird als von vorne kommend wahrgenommen. Belastbar wird das
  erst mit dem Richtungstest (M1).

### M3 – Sprachausgabe

- ✔ Die Ansagen über `speechSynthesis` mit deutscher Stimme (`de-DE`) sind verständlich
  und bei gestelltem Lautlos-Schalter hörbar.
- Die erste Ansage kommt aus dem Tipp auf „Spiel starten“ heraus. Jede neue Ansage
  bricht die laufende ab, damit Gesten sofort Rückmeldung bekommen.
- Folgerung: Das Spiel braucht VoiceOver im Spiel nicht und spricht selbst.

### M5 – Gesten ohne VoiceOver

- ✔ Wischen nach unten, rechts und links sowie Tippen oben und unten werden nach dem
  Ausschalten von VoiceOver zuverlässig erkannt und angesagt.
- Schwellen (`GestureThresholds.standard()`): Tippen höchstens 20 px und 400 ms, Wischen
  mindestens 60 px und höchstens 1000 ms, die Hauptachse mindestens doppelt so lang wie
  die Nebenachse.
- Folgerung: Die geplante Steuerung aus `docs/notes.txt` lässt sich ohne VoiceOver
  umsetzen. Der Wechsel geschieht per Dreifachklick nach dem Start.
