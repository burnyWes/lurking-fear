---
date: 2026-12-21T11:23:58.032408+00:00
git_commit: 16f0f4e0562055b386463b95cda695eac896ba8c
branch: main
story: LF-001
topic: "Machbarkeits-Durchstich: Raumklang, Gesten und Zielen im iPhone-Browser"
tags: [plan, setup, teavm, web-audio, perception, spike]
status: ready
---

# PLAN: LF-001 — Machbarkeits-Durchstich: Raumklang, Gesten und Zielen im iPhone-Browser

Bevor das Tutorial-Level geplant wird, messen wir auf dem iPhone, ob Lurking Fear als
Web-App in Java mit TeaVM tragfähig ist. Gemessen werden: Raumklang vorne/hinten (M1),
Lautlos-Schalter (M2), Sprachausgabe (M3), Zielgenauigkeit mit dem Gyroskop (M4) und
Gesten ohne VoiceOver (M5). Grundlage ist `docs/notes.txt` (TODO „Spiel auf iOS“).

## Akzeptanzkriterien

- `./gradlew build` übersetzt den Java-Code mit TeaVM zu JavaScript. Tests, ArchUnit
  und Spotless sind grün.
- Ein Push auf `main` veröffentlicht die Seite per GitHub Action auf GitHub Pages unter
  `…github.io/lurking-fear/`.
- **Startseite:** Sie ist mit VoiceOver bedienbar. Ein Knopf gibt Ton, Lagesensor und
  Sprachausgabe frei. Danach sagt die Seite, dass VoiceOver jetzt ausgeschaltet werden
  soll.
- Der Ton läuft über `navigator.audioSession.type = 'playback'`, auch bei gestelltem
  Lautlos-Schalter (M2).
- Das Spiel spricht Ansagen selbst über `speechSynthesis` mit deutscher Stimme (M3).
- Wischen nach unten, rechts und links sowie Tippen in die obere und untere Hälfte
  werden ohne VoiceOver erkannt und angesagt (M5).
- Die Blickrichtung kommt aus dem Gyroskop und bezieht sich auf die Startrichtung. Eine
  Tonquelle bleibt beim Drehen an ihrem Ort (HRTF).
- **M1 Richtungstest:** Ein Ton erklingt aus einer von 8 Richtungen, der Spieler dreht
  sich hin und wischt nach unten. Das Spiel sagt die Abweichung in Grad an und am Ende,
  wie oft vorne und hinten verwechselt wurden.
- **M4 Zielgenauigkeit:** Der Spieler zielt mehrfach auf eine feste Quelle und wischt
  jeweils. Das Spiel sagt die Streuung in Grad an.
- Die Messergebnisse und ihre Folgerungen stehen in `docs/design.md`.

## Wesentliche Entscheidungen und Abwägungen

1. **Plattform:** Web-App auf GitHub Pages, gespielt in Safari oder vom Home-Bildschirm.
   - Warum: Kein Mac und kein Apple-Account vorhanden. Testspieler brauchen nur einen Link.
   - Auswirkung: Keine Haptik, gemessen in Straight-Line-Navigation (`design.md` §11,
     M1). Den App Store gibt es erst später über eine native Hülle mit kostenpflichtigem
     Account.
2. **Sprache:** Java mit TeaVM und Gradle, mit der JavaScript-Ausgabe von TeaVM, nicht
   mit WebAssembly.
   - Warum: Java kennt der Nutzer am besten, und es passt zur Onion-Architektur mit
     JUnit und ArchUnit. Die Geschwindigkeit spielt keine Rolle, weil der Browser den
     Raumklang selbst berechnet. GraalVM Web Image ist laut Doku experimentell und
     erzeugt große Dateien.
   - Auswirkung: Die Anbindung an Web Audio, Sensoren, Touch und Sprachausgabe schreiben
     wir selbst als JSO-Interfaces in `infrastructure`.
3. **VoiceOver:** Nur die Startseite ist VoiceOver-tauglich. Im Spiel ist VoiceOver aus,
   und das Spiel spricht selbst.
   - Warum: Webseiten können unter iOS keine „direkte Berührung“ anfordern, VoiceOver
     fängt also alle Gesten ab (WebKit Bug 260511).
   - Auswirkung: Ansagen kommen über `speechSynthesis`. Der Spieler schaltet VoiceOver
     selbst per Dreifachklick aus.
4. **Zielen:** Der Spieler dreht sich mit dem Körper. Gemessen wird mit dem Gyroskop
   (`deviceorientation` und `alpha`), bezogen auf die Startrichtung.
   - Warum: Das ist feiner und reagiert schneller als `webkitCompassHeading`. Die
     langsame Drift spielt keine Rolle, weil sich die Welt an der Startrichtung
     ausrichtet.
   - Auswirkung: Wie genau ein kritischer Treffer sein kann, legt erst M4 fest.
5. **Erst messen, dann spielen:** Dieser Plan liefert nur den Durchstich. Das
   Tutorial-Level bekommt einen eigenen Plan, der auf den Messwerten aufbaut.
6. **Repo:** Öffentlich als `lurking-fear` unter dem GitHub-Konto des Nutzers. Die
   Pages-Action folgt dem Vorbild von `..\straight-line-navigation\.github\workflows\deploy.yml`.
   - Warum: Für öffentliche Repos ist GitHub Pages kostenlos.
   - Auswirkung: Bevor `gh repo create` läuft, fragen wir den Nutzer noch einmal.
7. **Ein Kontext `perception`** (Wahrnehmung: Richtung, Blickrichtung, Gesten).
   - Warum: Die Architekturvorgabe verlangt, mit genau einem Kontext zu beginnen.
   - Auswirkung: Ein Kontext für Gegner und Kampf entsteht erst mit dem Tutorial-Level.
8. **Spielsprache Deutsch, Testtöne als Rauschstöße.**
   - Warum: Breitbandige Töne lassen sich besser orten als Sinustöne.

## Ausgangslage

Das Repo enthält nur das Projekt-Template: `CLAUDE.md`, Skills und `docs/notes.txt`.
Es gibt noch keinen Code, `Stack` und alle Befehle in `.claude/projekt.md` stehen auf
`-`, und es gibt noch kein entferntes Repo.

Gemessenes Vorwissen aus `..\straight-line-navigation\docs\design.md` §11:

```
✔ Kompass/Lagesensor funktioniert in Safari und im Standalone-Modus
✔ Stereo-Panorama wird auch unter VoiceOver durchgereicht (M4 dort)
✔ Ton und VoiceOver-Sprache laufen nebeneinander (M5 dort)
✘ Haptik über den switch-Trick funktioniert nicht (M1 dort)
✘ Lautlos-Schalter schaltet Web Audio stumm (M2 dort) – audioSession dort nicht versucht
! Bei gesperrtem Bildschirm friert die Seite ein
```

Straight-Line-Navigation nutzt nur `StereoPannerNode`
(`src/adapters/guidanceTone.ts:285`). Räumlicher Klang mit HRTF ist auf dem iPhone noch
nicht erprobt.

## Zielbild

```
Startseite (VoiceOver an)
  [ Spiel starten ]  ── Tipp ──▶ AudioContext.resume, audioSession=playback,
                                 DeviceOrientation-Freigabe, erste Ansage
        │
        ▼  „VoiceOver jetzt mit Dreifachklick ausschalten“
Messmodus (VoiceOver aus, Gesten gehören dem Spiel)
  Tippen oben   → nächste Messung       Tippen unten → Messung wiederholen
  Wischen unten → „Schuss“ / Antwort    Wischen rechts/links → Gestentest
  Ablauf: Gestentest (M5) → Richtungstest (M1) → Zielgenauigkeit (M4)
```

```
src/main/java/<basispaket>/perception/
  domain/          Angle, Heading, Gesture, GestureRecognizer, AimSpread …  (reines Java)
  application/     Abläufe der Messungen, Ports: Speaker, SpatialSound, HeadingSource
  infrastructure/  TeaVM-JSO: WebAudio, AudioSession, SpeechSynthesis,
                   DeviceOrientation, Touch, Startseite
```

## Abstraktionen und Wiederverwendung

Es gibt keinen Code, auf dem wir aufbauen. Neu entstehen:

- `perception/domain`
  - `Angle` – Value Object in Grad, normalisiert auf (-180, 180], mit Differenz
  - `Heading` – Blickrichtung relativ zur Startrichtung
  - `TouchTrace` / `Gesture` / `GestureRecognizer` – Berührungsverlauf → eine der fünf
    Gesten, Schwellen als Value Objects
  - `DirectionGuess` / `DirectionTestResult` – Abweichung, Verwechslung vorne/hinten
  - `AimSpread` – Streuung über mehrere Schüsse
- `perception/application`
  - Ports `Speaker`, `SpatialSound`, `HeadingSource`
  - Abläufe `GestureCheck`, `DirectionTest`, `AimTest`
- `perception/infrastructure`
  - JSO-Interfaces und Adapter für die Browser-Schnittstellen, die Startseite und die
    Verdrahtung

Die genauen Klassennamen werden bei der Umsetzung per TDD festgelegt.

## Logging und Beobachtbarkeit

Ohne Mac gibt es keinen Web Inspector für Safari auf dem iPhone. Fehler aus
`infrastructure` werden deshalb abgefangen, über den `Speaker` angesagt und auf der Seite
als Text angezeigt. Beispiel: „Fehler: Lagesensor nicht freigegeben“.

## Umsetzung

### Phase 1: Gerüst und erster räumlicher Ton

Abhängigkeiten: keine

Ziel: Java-Code wird mit TeaVM zu JavaScript, landet auf GitHub Pages und spielt auf dem
iPhone einen räumlichen Ton.

**Aufgaben**:
- [x] Gradle-Projekt mit TeaVM-Plugin (JavaScript-Ausgabe), JUnit 5, AssertJ, ArchUnit
  und Spotless anlegen. Die aktuellen Versionen nachschlagen.
- [x] `ArchitectureTest` nach `.claude/skills/architecture/references/java.md` anlegen,
  ohne die Regel für Kontexte.
- [x] `.claude/projekt.md` ausfüllen: Stack, Befehle (Test, Lint, Format, Build),
  Kontext `perception`.
- [x] JSO-Interfaces für `AudioContext`, `PannerNode` (`panningModel = 'HRTF'`),
  `AudioBuffer`/`AudioBufferSourceNode` und `navigator.audioSession` schreiben.
- [x] Startseite mit VoiceOver-tauglichem Knopf „Spiel starten“: gibt den AudioContext
  und den Lagesensor (`DeviceOrientationEvent.requestPermission`) frei, setzt `playback`
  und spielt einen Rauschstoß von vorne.
- [x] Nach Rückfrage öffentliches Repo `lurking-fear` mit `gh repo create` anlegen.
- [x] `.github/workflows/deploy.yml` nach dem Vorbild von Straight-Line-Navigation
  schreiben, mit `setup-java` und `./gradlew build` statt Node.

**Automatisierte Verifikation**:
- [x] `./gradlew build` läuft grün, einschließlich ArchUnit und `spotlessCheck`.
- [x] Die TeaVM-Ausgabe und `index.html` liegen im Build-Verzeichnis.
- [x] Die GitHub Action läuft nach dem Push grün durch.

**Manuelle Verifikation**:
- [x] Auf dem iPhone mit Kopfhörern ist nach „Spiel starten“ der Rauschstoß von vorne
  hörbar.
- [x] Der Ton ist auch bei gestelltem Lautlos-Schalter hörbar (M2). Ergebnis in
  `docs/design.md` eintragen.

### Phase 2: Sprachausgabe und Gesten

Abhängigkeiten: Phase 1

Ziel: Das Spiel spricht selbst und erkennt ohne VoiceOver alle fünf Gesten.

**Aufgaben**:
- [x] Per TDD in `domain`: `GestureRecognizer` ordnet einen Berührungsverlauf einer Geste
  zu (Wischen nach unten, rechts, links; Tippen oben, unten) oder verwirft ihn. Schwellen
  für Weg und Dauer sind Value Objects.
- [x] Port `Speaker` und Adapter für `speechSynthesis` mit deutscher Stimme (`de-DE`).
- [x] Touch-Adapter (`touchstart`/`touchmove`/`touchend`, `preventDefault`), der
  Berührungsverläufe liefert.
- [x] Ablauf `GestureCheck`: Jede erkannte Geste wird angesagt. Nach der Freigabe sagt
  die Startseite „VoiceOver jetzt mit Dreifachklick ausschalten“.

**Automatisierte Verifikation**:
- [x] Tests für den `GestureRecognizer` laufen grün, auch für Grenzfälle wie schräges
  Wischen, zu kurzes Wischen und langes Halten.
- [x] Tests für `GestureCheck` mit In-Memory-Fakes für `Speaker` laufen grün.
- [x] `./gradlew build` läuft grün.

**Manuelle Verifikation**:
- [x] Ohne VoiceOver werden alle fünf Gesten zuverlässig erkannt und angesagt (M5).
- [x] Die Stimme ist verständlich und auch bei gestelltem Lautlos-Schalter hörbar (M3).
  Ergebnisse in `docs/design.md` eintragen.

### Phase 3: Blickrichtung, Richtungstest und Zielgenauigkeit

Abhängigkeiten: Phase 2

Ziel: Messen, ob die Richtung hörbar ist (vorne/hinten) und wie genau man zielen kann.

**Aufgaben**:
- [x] Per TDD in `domain`: `Angle`, `Heading` relativ zur Startrichtung, Abweichung
  zwischen Ziel und Blickrichtung, Erkennung einer Verwechslung von vorne und hinten,
  `AimSpread`.
- [x] Port `HeadingSource` und Adapter für `deviceorientation` (`alpha`). Die
  Startrichtung wird beim Start des Tests festgelegt.
- [x] Der `SpatialSound`-Adapter stellt Listener bzw. Quelle in jedem Bild nach der
  Blickrichtung nach, damit die Quelle im Raum stehen bleibt.
- [x] Ablauf `DirectionTest` (M1): 8 Richtungen in zufälliger Reihenfolge abspielen, nach
  dem Wischen nach unten die Abweichung ansagen, am Ende die mittlere Abweichung und die
  Zahl der Verwechslungen.
- [x] Ablauf `AimTest` (M4): feste Quelle, 10 Schüsse, die Streuung in Grad ansagen.

**Automatisierte Verifikation**:
- [x] Tests für `Angle`, `Heading`, die Abweichung, die Verwechslung und `AimSpread`
  laufen grün, auch beim Übergang über ±180°.
- [x] Tests für `DirectionTest` und `AimTest` mit Fakes für `Speaker`, `SpatialSound`
  und `HeadingSource` laufen grün.
- [x] `./gradlew build` läuft grün.

**Manuelle Verifikation**:
- [x] M1 auf dem iPhone mit Kopfhörern durchführen. Mittlere Abweichung und
  Verwechslungen vorne/hinten in `docs/design.md` eintragen.
- [x] M4 durchführen. Die Streuung und die daraus folgende Grenze für einen kritischen
  Treffer in `docs/design.md` eintragen.

## Notizen zur Umsetzung

- Phase 1: TeaVM bringt mit `teavm-jso-apis` bereits Wrapper für Web Audio
  (`org.teavm.jso.webaudio`), DOM und Touch mit. Eigene JSO-Bindungen gibt es nur für
  `navigator.audioSession` und `DeviceOrientationEvent.requestPermission`.
- Phase 1: Versionen Gradle 9.9.4, TeaVM 0.17.1, JUnit 6.1.3, AssertJ 3.27.7,
  ArchUnit 1.5.1, Spotless 8.12.0 (google-java-format, ktlint), Java-Toolchain 21.
- Phase 1: Die Regeln im `ArchitectureTest` tragen vorübergehend `allowEmptyShould(true)`,
  weil `domain` und `application` noch leer sind. **In Phase 2 entfernen**, sobald dort
  Klassen liegen.
- Phase 1: Die Regel „Domäne frameworkfrei“ verbietet `org.teavm..` in `domain` und
  `application`, damit beide auf der JVM testbar bleiben.
- Phase 1: Das TeaVM-Plugin löst selbst Gradle-Deprecation-Warnungen aus
  (Multi-String-Notation); unser Build-Skript ist frei davon.
- Phase 1: `gh` ist nicht installiert. Der Nutzer hat das Repo `burnyWes/lurking-fear`
  selbst angelegt, es ist als `origin` eingetragen.
- Phase 2: `allowEmptyShould(true)` ist wieder aus dem `ArchitectureTest` entfernt.
- Phase 2: Der Port `Speaker` liegt nach dem Skill `architecture` in `domain`, nicht in
  `application`, wie der Plan es skizziert hat. Gleiches gilt in Phase 3 für
  `SpatialSound` und `HeadingSource`.
- Phase 2: Für die JSO-Adapter gibt es keinen Integrationstest. Sie laufen nur im
  Browser, und TeaVM-Browsertests lohnen sich für den Durchstich nicht. Geprüft wurde
  lokal in Chrome mit simulierten Touch-Ereignissen; alle fünf Gesten und „Nicht
  erkannt“ kamen richtig an.
- Phase 2: Nach „Spiel starten“ ersetzt eine bildschirmfüllende Messfläche die
  Startseite. Sie zeigt die letzte Ansage als Text, Fehler werden angesagt und angezeigt.
- Phase 3: Die Blickrichtung kommt nicht aus `alpha` allein, sondern aus `alpha`, `beta`
  und `gamma` (`DeviceOrientation.facing()`): der waagrechte Anteil von Geräte-Oberkante
  plus Geräte-Rückseite. Bei flachem Gerät entspricht das `-alpha`; bei aufrecht
  gehaltenem Gerät bleibt es stabil, wo `alpha` allein durch die kardanische Sperre kippt.
- Phase 3: Jede Messung legt beim Start ihre eigene Startrichtung fest. Wohin der
  Spieler beim Antippen schaut, ist dort „vorne“.
- Phase 3: Eine `MeasurementSession` führt durch Gestentest → Richtungstest →
  Zielgenauigkeit. Oben tippen: nächste Messung, unten tippen: Messung wiederholen, nach
  unten wischen: Schuss. Eine Messung, deren Start scheitert (z. B. ohne Lagesensor),
  gilt nicht als laufend.
- Phase 3: Die Zielquelle der Zielgenauigkeit steht fest 90° rechts der Startrichtung.
  Angesagt werden mittlere Abweichung, Standardabweichung und der Median der Abweichung
  („die Hälfte der Schüsse lag innerhalb von …“) als Anhalt für den kritischen Treffer.
- Phase 3: Der Raumklang wiederholt alle 700 ms einen Rauschstoß von 0,3 s; die
  Blickrichtung wird in jedem Bild über `AudioListener.setOrientation` nachgeführt.
- Phase 3: Lokal in Chrome mit simulierten Lagesensor- und Touch-Ereignissen den ganzen
  Ablauf durchgespielt, ohne Konsolenfehler.
- Phase 3, iPhone-Test: Mit `navigator.audioSession.type = 'playback'` verdrängt die
  Sprachausgabe das Rauschen; der Audio-Kontext bleibt `interrupted`, auch Anhalten und
  Fortsetzen holt ihn nicht zurück. `playback` ist laut Audio-Session-Spezifikation nicht
  mischbar. Die Startseite bietet deshalb zwei Knöpfe: `ambient` (mischbar, beachtet
  vermutlich den Lautlosschalter) und `playback` (umgeht den Lautlosschalter). Unter der
  Ansage steht der Zustand des Audio-Kontexts zur Diagnose.
- Phase 3, Abschluss: `ambient` funktioniert, `playback` nicht. Der zweite Startknopf,
  die Zustandsanzeige und das Wecken des Audio-Kontexts sind wieder entfernt; das Spiel
  nutzt nur `ambient`. Geblieben ist der Knopf „Neue Version laden“, der bei jedem
  Deployment anhand der Commit-Kurzform eine neue Version erkennt.

## Verweise

- `docs/notes.txt` – Spielidee, Steuerung, Tutorial-Level
- `..\straight-line-navigation\docs\design.md` §11 – Messungen auf dem iPhone
- `..\straight-line-navigation\src\adapters\guidanceTone.ts`, `audioContext.ts` – Muster für Web Audio
- `..\straight-line-navigation\.github\workflows\deploy.yml` – Vorbild für die Pages-Action
- [TeaVM: Gradle](https://teavm.org/docs/tooling/gradle.html), [TeaVM: JSO](https://www.teavm.org/docs/runtime/jso.html)
- [WebKit Bug 251532 – audioSession playback](https://bugs.webkit.org/show_bug.cgi?id=251532)
- [WebKit Bug 260511 – keine direkte Berührung im Web](https://bugs.webkit.org/show_bug.cgi?id=260511)
- [ios-haptics – Trick nur bis iOS 26.4](https://unpkg.com/ios-haptics@3.1.1/README.md)
