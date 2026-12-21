# Lurking Fear – Design

## Messungen auf dem iPhone

Machbarkeits-Durchstich LF-001 (`docs/agents/plans/2026-12-21-machbarkeits-durchstich.md`).
Gemessen als Web-App in Safari auf dem iPhone, mit Kopfhörern, Seite unter
`https://burnywes.github.io/lurking-fear/`.

| Messung | Frage | Ergebnis | Datum |
|---|---|---|---|
| M1 | Ist die Richtung hörbar, werden vorne und hinten verwechselt? | offen | |
| M2 | Ist Web Audio bei gestelltem Lautlos-Schalter hörbar? | ✔ hörbar | 2026-12-21 |
| M3 | Ist die eigene Sprachausgabe verständlich und bei Lautlos hörbar? | offen | |
| M4 | Wie genau kann man mit dem Gyroskop zielen? | offen | |
| M5 | Werden die fünf Gesten ohne VoiceOver erkannt? | offen | |

### M2 – Lautlos-Schalter

- ✔ Ein HRTF-Rauschstoß über Web Audio ist bei gestelltem Lautlos-Schalter hörbar.
- Voraussetzung ist `navigator.audioSession.type = 'playback'`, gesetzt vor dem Anlegen
  des `AudioContext` und aus dem Tipp auf „Spiel starten“ heraus.
- Folgerung: Der Spieler muss vor dem Spielen nichts am Gerät umstellen. In
  Straight-Line-Navigation ohne `audioSession` blieb Web Audio bei Lautlos stumm.
- Ein Rauschstoß von vorne wird als von vorne kommend wahrgenommen. Belastbar wird das
  erst mit dem Richtungstest (M1).
