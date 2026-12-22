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
| M4 | Wie genau kann man mit dem Gyroskop zielen? | ✔ 2–3°, kritischer Treffer ±3° | 2026-12-22 |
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
- Entscheidung: Ein kritischer Treffer liegt innerhalb von ±3° um die Tonquelle.

### M5 – Gesten ohne VoiceOver

- ✔ Wischen nach unten, rechts und links sowie Tippen oben und unten werden nach dem
  Ausschalten von VoiceOver zuverlässig erkannt und angesagt.
- Schwellen (`GestureThresholds.standard()`): Tippen höchstens 20 px und 400 ms, Wischen
  mindestens 60 px und höchstens 1000 ms, die Hauptachse mindestens doppelt so lang wie
  die Nebenachse.
- Folgerung: Die geplante Steuerung aus `docs/notes.txt` lässt sich ohne VoiceOver
  umsetzen. Der Wechsel geschieht per Dreifachklick nach dem Start.
