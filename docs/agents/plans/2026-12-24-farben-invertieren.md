---
date: 2026-12-24T12:55:14+00:00
git_commit: e62d97108c076e55f44cecf4009217a5df9d5f93
branch: main
story: LF-021
topic: "Farben invertieren"
tags: [plan, options, settings, page, css, accessibility]
status: ready
---

# PLAN: LF-021 — Farben invertieren

Die Optionen bekommen als vorletzten Punkt, direkt vor „Stimmung“, den Punkt „Farben“
mit den Zuständen „normal“ und „invertiert“. Im invertierten Zustand erhält jede Farbe
der Seite ihr exaktes Komplement (`255 − Kanal`, also `#000000` ↔ `#FFFFFF`). Die
Einstellung wird gespeichert und gilt schon beim Öffnen der Seite, ohne aufzublitzen.
Damit ist der TODO-Punkt „Invertieren in den Optionen einbauen.“ aus `docs/notes.txt`
erledigt.

Vorbild ist MZP-008 im Mahlzeitenplaner
(`../Mahlzeitenplaner/docs/agents/plans/2026-09-18-farben-invertieren.md`).

## Akzeptanzkriterien

**Menüpunkt**
- In den Optionen steht „Farben“ als vorletzter Punkt, direkt vor „Stimmung“:
  - Android, hinter „Vibration“: Farben bei +210°, Stimmung rückt auf +240°.
  - iPhone, hinter „Zielhilfe“: Farben bei +180°, Stimmung rückt auf +210°.
- Bei der Auswahl kommt die Ansage „Farben normal.“ bzw. „Farben invertiert.“. Bei der
  ersten Auswahl je Besuch und bei jedem Wisch nach oben folgt der Hinweis „Tippe zum
  Umschalten. Wische nach links für invertiert, nach rechts für normal.“
- Tippen schaltet zwischen beiden Zuständen um. Wischen nach links stellt
  „invertiert“ ein, Wischen nach rechts „normal“. Danach wird der neue Zustand
  angesagt.
- Wischen zum schon geltenden Zustand sagt „Farben normal, normaler geht nicht.“ bzw.
  „Farben invertiert, invertierter geht nicht.“ und ändert nichts, es wird also auch
  nichts gespeichert.
- Beim Umschalten erklingt kein eigener Klang, nur die Ansage.

**Farben**
- Im invertierten Zustand bekommt jede Farbe der Seite ihr exaktes Komplement:
  - `#000000` → `#ffffff` (Hintergrund)
  - `#ffffff` → `#000000` (Text, Knopfrand)
  - `#222222` → `#dddddd` (Knopffläche)
  - `#ffff00` → `#0000ff` (Knopf „Neue Version laden“)
- Ein Test rechnet für jede Farbvariable nach, dass der invertierte Wert das
  Komplement des normalen ist.
- Ein Wächter-Test verbietet Farbwerte im `<style>`-Block von `index.html` außerhalb
  der beiden `:root`-Blöcke.
- Die Inversion gilt überall: Startseite (Titel, Text, Version, „Spiel starten“, „Neue
  Version laden“), Spielfläche und Ansagetext.
- Die Farbe der Browserleiste (`meta theme-color`) folgt dem Seitenhintergrund,
  normal also `#000000` und invertiert `#ffffff`.
- Die Überscroll-Fläche und die Safe-Area-Ränder haben im invertierten Zustand die
  invertierte Hintergrundfarbe, ohne schwarze Balken.

**Speichern und Start**
- Die Einstellung wird gespeichert. Gespeicherte Einstellungen ohne Farbangabe und der
  erste Start beginnen mit „normal“.
- Beim Öffnen erscheint die Seite sofort in der gespeicherten Farbe, ohne erst normal
  zu zeichnen und dann umzukippen.
- Ein Test belegt, dass Inline-Skript und Adapter denselben Speicherschlüssel und
  dasselbe Datenattribut benutzen.
- Ist der Speicher gesperrt, lässt sich trotzdem umschalten. Gemerkt wird dann nichts.

### Bewusste Grenzen

- App-Icon und Startbildschirm der installierten App kommen fest aus dem Manifest
  (`background_color`, `theme_color`) und bleiben schwarz.
- Ab iOS 26 färbt WebKit die Systemflächen nach dem Seitenhintergrund und ignoriert
  `theme-color`. Dort kippt die Statusleiste also über den Hintergrund mit,
  `apple-mobile-web-app-status-bar-style` bleibt unverändert.
- Der Fokusrahmen des Browsers behält die Systemfarbe. Er erscheint nur bei
  angeschlossener Tastatur, und VoiceOver zeichnet seinen eigenen Rahmen.
- Bilder, die später dazukommen, invertieren sich nicht von selbst. Farben in CSS fängt
  der Wächter-Test ab.
- Ist zusätzlich die iOS-Einstellung „Farben umkehren“ an, heben sich beide
  Umkehrungen auf. Das wird nicht abgefangen.

## Wesentliche Entscheidungen und Abwägungen

1. **Punkt „Farben“ mit den Zuständen „normal“ und „invertiert“, gebaut nach dem
   Muster von „Stimmung“.**
   - Warum: So entschieden. Rechts liegt wie bei „Stimmung“ der Standard, links die
     Abwandlung.
   - Auswirkung: neues Domain-Enum `ColorScheme { NORMAL, INVERTED }` mit
     `toggled()`, `OptionsItem.COLORS` zwischen `VIBRATION` und `MOOD`,
     `GameSettings.colors` mit `withColors(...)`, Texte in `SpokenOptions`.
2. **CSS-Variablen statt `filter: invert(1)`.**
   - Warum: `#surface` ist `position: fixed` und nimmt die Berührungen entgegen.
     Safari 26 hat das Zusammenspiel von `filter` und `position: fixed` geändert
     (WebKit-Release-Notes 26.0, „Fixed CSS filters to establish a containing block
     like transform does“). Der Mahlzeitenplaner hat sich aus demselben Grund gegen den
     Filter entschieden.
   - Auswirkung: Die Farben in `index.html` werden zu vier Variablen. Jede künftige
     Farbe muss als Variable angelegt werden, ein Test wacht darüber.
3. **Neuer Port `Display` in `domain` mit `show(ColorScheme)`.**
   - Warum: Die Anwendung soll die Seite nicht kennen. Das Muster ist dasselbe wie bei
     `Haptics` und `Speaker`.
   - Auswirkung: `PlayGame` und `OptionsScreen` bekommen einen weiteren
     Konstruktorparameter. `applySettings()` ruft `display.show(settings.colors())` auf.
     Für die Tests kommt der Fake `RecordingDisplay` dazu.
4. **Adapter `PageColors` in `infrastructure/page`.** Er setzt das Attribut
   `data-colors` am `<html>`-Element, gleicht `meta theme-color` an und schreibt
   zusätzlich den Schlüssel `lurking-fear.colors` (`normal` oder `inverted`), gegen
   einen werfenden Speicher abgesichert.
   - Warum: Das Inline-Skript im `<head>` läuft vor dem übersetzten Java und darf das
     Einstellungsformat nicht nachbauen müssen.
   - Auswirkung: Die Farbe steht doppelt, nämlich in `SettingsFormat` (`colors=…`) und
     unter dem eigenen Schlüssel. Beide schreibt dieselbe Änderung, und ein Test hält
     Schlüssel und Attribut zwischen Skript und Adapter zusammen.
5. **`theme-color` wird aus der Variable `--surface` gelesen, nicht aus festem Text.**
   - Warum: So steht jede Farbe genau einmal in den `:root`-Blöcken. Android-Chrome
     färbt die Statusleiste im Browser nach `theme-color`, ohne Angleichung bliebe sie
     schwarz.
   - Auswirkung: Inline-Skript und Adapter lesen
     `getComputedStyle(document.documentElement).getPropertyValue('--surface')`.
     Der Startwert `#000000` im `<meta>` bleibt stehen, der Wächter prüft nur den
     `<style>`-Block.

## Ausgangslage

```
src/main/webapp/index.html     <style> mit fünf festen Farbwerten:
                                 html, body  background #000, color #fff
                                 #update     border-color/color #ff0
                                 button      border #fff, background #222, color #fff
                               <meta name="theme-color" content="#000000">
                               kein Inline-Skript

domain/OptionsItem             BACK … AIM_ASSIST, VIBRATION, MOOD
domain/GameSettings            (audio, vibration, aimAssist, mood)
application/OptionsScreen      raise/lower/tapOn je Punkt, applySettings() verteilt an Ports
application/SpokenOptions      Namen, Zustände, Hinweise, moodLimit
infrastructure/settings/
  SettingsFormat               key=value;… im Schlüssel lurking-fear.audio-settings
```

`PlayGame.begin()` ruft `options.restoreSettings()` erst nach „Spiel starten“ auf. Bis
dahin steht die Startseite immer in den festen Farben.

Die Optionen heute:

```
Android:  Zurück  Tempo  Sprache  Effekte  Musik  Zielhilfe  Vibration  Stimmung
          0°      30°    60°      90°      120°   150°       180°       210°

iPhone:   Zurück  Tempo  Sprache  Effekte  Musik  Zielhilfe  Stimmung
          0°      30°    60°      90°      120°   150°       180°
```

## Zielbild

Die Optionen danach:

```
Android:  Zurück  Tempo  Sprache  Effekte  Musik  Zielhilfe  Vibration  Farben  Stimmung
          0°      30°    60°      90°      120°   150°       180°       210°    240°

iPhone:   Zurück  Tempo  Sprache  Effekte  Musik  Zielhilfe  Farben  Stimmung
          0°      30°    60°      90°      120°   150°       180°    210°
```

Ablauf:

```
Seite öffnen
  index.html <style>  ──► :root                        = normale Farben
                          :root[data-colors=inverted]  = Komplemente
  index.html <script> ──► liest lurking-fear.colors, setzt html[data-colors]
                          und meta theme-color          ── vor dem ersten Zeichnen

Spiel starten / Optionen
  OptionsScreen.applySettings()
      │  display.show(settings.colors())
      ▼
  Display (Port, domain)
      ▲
  PageColors (infrastructure/page)
      ├── html[data-colors] = normal | inverted
      ├── meta theme-color  = --surface
      └── localStorage lurking-fear.colors = normal | inverted
```

So sieht die Startseite aus, zuerst normal, darunter invertiert:

```
Normal
┌────────────────────────────────┐   Hintergrund #000000
│          Lurking Fear          │   Text        #ffffff
│  Spiel mit Kopfhörern, …       │
│  ┏━━━━━━━━━━━━━━━━━━━━━━━━┓    │   Knopf       #222222, Rand #ffffff
│  ┃      Spiel starten      ┃    │
│  ┗━━━━━━━━━━━━━━━━━━━━━━━━┛    │
│        Version …               │
└────────────────────────────────┘
```

```
Invertiert
┌────────────────────────────────┐   Hintergrund #ffffff
│          Lurking Fear          │   Text        #000000
│  Spiel mit Kopfhörern, …       │
│  ┏━━━━━━━━━━━━━━━━━━━━━━━━┓    │   Knopf       #dddddd, Rand #000000
│  ┃      Spiel starten      ┃    │
│  ┗━━━━━━━━━━━━━━━━━━━━━━━━┛    │
│        Version …               │
└────────────────────────────────┘
```

## Abstraktionen und Wiederverwendung

Wiederverwendet wird:

- das Muster von `Mood` und `OptionsItem.MOOD` in `OptionsScreen` (`raise`, `lower`,
  `tapOn`, `changeMood`) und `SpokenOptions` (`stateOf`, `hintFor`, `moodLimit`)
- `@JSBody` mit `try/catch` um `localStorage` aus `LocalStorageSettingsStore`
- die Fakes in `src/test/java/lurkingfear/game/application/` als Vorbild für
  `RecordingDisplay` (wie `RecordingHaptics`)

Neu entsteht oder ändert sich:

- `src/main/java/lurkingfear/game/domain`
  - `ColorScheme.java` - neu, `NORMAL`, `INVERTED`, `toggled()`
  - `Display.java` - neu, Port mit `void show(ColorScheme scheme)`
  - `OptionsItem.java` - `COLORS` zwischen `VIBRATION` und `MOOD`, `channel()` leer
  - `GameSettings.java` - Feld `colors`, `defaults()` mit `NORMAL`, `withColors(...)`,
    die übrigen `with…` reichen `colors` durch
- `src/main/java/lurkingfear/game/application`
  - `OptionsScreen.java` - Parameter `Display`, `changeColors(ColorScheme)`, Zweige in
    `raise`, `lower`, `tapOn`, `display.show(...)` in `applySettings()`
  - `SpokenOptions.java` - `nameOf` „Farben“, `stateOf`, `hintFor`, `colorsLimit`,
    `adjectiveOf(ColorScheme)`
  - `PlayGame.java` - Konstruktorparameter `Display display` hinter `Haptics`
- `src/main/java/lurkingfear/game/infrastructure`
  - `page/PageColors.java` - neu, Adapter für `Display`, Konstanten `STORAGE_KEY` und
    `ATTRIBUTE`
  - `settings/SettingsFormat.java` - Feld `colors=normal|inverted`, fehlend → `NORMAL`
  - `LurkingFear.java` - verdrahtet `new PageColors()`
- `src/main/webapp/index.html` - Farbvariablen, invertierter `:root`-Block,
  Inline-Skript
- `src/test/java/lurkingfear/game`
  - `domain/ColorSchemeTest.java` - neu
  - `domain/GameSettingsTest.java` - um `withColors` erweitern
  - `domain/OptionsItemTest.java` - Reihenfolge mit `COLORS`
  - `application/RecordingDisplay.java` - neu, Fake
  - `application/PlayGameTest.java` - Farben-Tests, Winkel der Stimmungstests
    nachziehen
  - `infrastructure/settings/SettingsFormatTest.java` - `colors` lesen und schreiben
  - `infrastructure/page/PagePaletteTest.java` - neu, liest
    `src/main/webapp/index.html`

## Logging und Beobachtbarkeit

Keine Änderung.

## Umsetzung

### Phase 1: Farbvariablen in der Seite

Abhängigkeiten: keine.

Alle Farben im `<style>`-Block wandern in Variablen, ohne dass sich das Bild ändert.
Danach gibt es genau eine Stelle, an der Farben definiert werden.

**Aufgaben**:

- [x] In `src/main/webapp/index.html` einen `:root`-Block an den Anfang des `<style>`
      setzen und alle Farbwerte darauf umstellen:

      ```css
      :root {
        --surface: #000000;
        --ink: #ffffff;
        --button: #222222;
        --notice: #ffff00;
      }
      html, body { margin: 0; height: 100%; background: var(--surface); color: var(--ink); … }
      #update { border-color: var(--notice); color: var(--notice); }
      button { … border: 2px solid var(--ink); background: var(--button); color: var(--ink); }
      ```

      `html, body` trägt den Hintergrund schon heute gemeinsam, eine eigene Regel für
      `html` ist deshalb nicht nötig.
- [x] Test-getrieben `src/test/java/lurkingfear/game/infrastructure/page/PagePaletteTest.java`
      anlegen. Er liest `src/main/webapp/index.html` (Arbeitsverzeichnis des
      Gradle-Tests ist das Projektverzeichnis), schneidet den `<style>`-Block heraus,
      entfernt alle `:root…{…}`-Blöcke und verlangt, dass im Rest kein Farbwert steht:

      ```java
      private static final Pattern COLOR =
          Pattern.compile(
              "#[0-9a-fA-F]{3,8}\\b"
                  + "|\\b(?:rgba?|hsla?|oklch|oklab|lab|lch|color-mix)\\("
                  + "|\\b(?:white|black|red|green|blue|yellow|gray|grey)\\b",
              Pattern.CASE_INSENSITIVE);

      @Test
      void defines_every_color_of_the_page_in_the_palette() { … }
      ```

**Automatisierte Verifikation**:

- [x] `gradlew test`: `defines_every_color_of_the_page_in_the_palette` ist grün, alle
      bestehenden Tests bleiben grün.
- [x] `gradlew check -x test` läuft durch.
- [x] `gradlew build` läuft durch.

### Phase 2: Farben in den Optionen

Abhängigkeiten: Phase 1.

Der Punkt „Farben“ erscheint, merkt sich seinen Zustand und invertiert die ganze Seite,
auch schon beim Öffnen.

**Aufgaben**:

Domäne, test-getrieben:

- [x] `ColorSchemeTest`: `NORMAL.toggled()` ist `INVERTED` und umgekehrt. Danach
      `domain/ColorScheme.java`.
- [x] `domain/Display.java` als Port anlegen:

      ```java
      public interface Display {
        void show(ColorScheme scheme);
      }
      ```

- [x] `GameSettings` um `ColorScheme colors` als letztes Feld erweitern: `defaults()`
      setzt `NORMAL`, neu ist `withColors(ColorScheme changed)`, und alle `with…`
      reichen `colors` durch. Ein Test zeigt, dass `withColors` nur die Farben ändert und
      `withMood` die Farben behält.
- [x] `OptionsItemTest` anpassen: Android endet auf `VIBRATION, COLORS, MOOD`, das
      iPhone auf `AIM_ASSIST, COLORS, MOOD`, und `COLORS.channel()` ist leer. Danach
      `COLORS` in `OptionsItem` zwischen `VIBRATION` und `MOOD` einfügen und in
      `channel()` zu den leeren Fällen nehmen.

Anwendung, test-getrieben in `PlayGameTest`:

- [x] `application/RecordingDisplay.java` als Fake anlegen, er merkt sich jedes
      gezeigte `ColorScheme` (`shown()`, `lastShown()`). `gameOn(...)` reicht ihn an
      `PlayGame` durch.
- [x] Die vorhandenen Stimmungstests auf die neuen Winkel umstellen: iPhone von 180°
      auf 210°, Android von 210° auf 240°, einschließlich der Zwischenschritte (etwa
      `the_mood_lies_rightmost_on_the_iphone_…` und `…right_of_the_vibration_on_android`).
      Sie umbenennen, damit der Name noch stimmt, etwa
      `the_mood_lies_right_of_the_colors_…`.
- [x] Neue Tests, jeweils mit `HOW_TO_CHANGE_COLORS =
      "Tippe zum Umschalten. Wische nach links für invertiert, nach rechts für normal."`:
  - [x] `the_colors_lie_left_of_the_mood_on_the_iphone_and_are_explained_the_first_time`:
        bei 180° kommt „Farben normal. “ + Hinweis, beim zweiten Mal nur „Farben normal.“
  - [x] `the_colors_lie_right_of_the_vibration_on_android`: 150° → 180° → 210° ergibt
        „Farben normal. “ + Hinweis.
  - [x] `a_tap_inverts_the_colors_and_back_and_saves_it`: Die Ansagen wechseln zwischen
        „Farben invertiert.“ und „Farben normal.“, `settings.stored()…colors()` folgt,
        und `display.lastShown()` folgt ebenso.
  - [x] `swiping_left_inverts_the_colors_and_right_makes_them_normal`
  - [x] `swiping_to_the_colors_in_place_changes_nothing`: Die Grenzansagen „Farben
        normal, normaler geht nicht.“ und „Farben invertiert, invertierter geht nicht.“
        kommen, `settings.stored()` bleibt leer, `display.shown()` wächst nicht und
        `stage.takePlayed()` ist leer.
  - [x] `switching_the_colors_plays_no_sound`: Nach dem Tippen enthält
        `stage.takePlayed()` keinen Klang.
  - [x] `the_stored_colors_are_shown_when_the_game_begins`: Mit gespeichertem
        `INVERTED` im `InMemorySettingsStore` zeigt `begin()` `INVERTED`.
  - [x] `swiping_up_on_the_colors_repeats_the_hint`
- [x] `PlayGame` bekommt den Konstruktorparameter `Display display` direkt hinter
      `Haptics haptics` und reicht ihn an `OptionsScreen` weiter.
- [x] In `OptionsScreen`:
  - `raise`: `COLORS` ruft `changeColors(ColorScheme.NORMAL)` auf
  - `lower`: `COLORS` ruft `changeColors(ColorScheme.INVERTED)` auf
  - `tapOn`: `case COLORS -> changeColors(settings.colors().toggled())`

      ```java
      private void changeColors(ColorScheme changed) {
        if (changed == settings.colors()) {
          say(SpokenOptions.colorsLimit(changed));
          return;
        }
        change(settings.withColors(changed));
        say(SpokenOptions.stateOf(OptionsItem.COLORS, settings));
      }
      ```

  - In `applySettings()` kommt `display.show(settings.colors())` hinzu.
- [x] In `SpokenOptions`:
  - `nameOf`: `COLORS` → „Farben“
  - `stateOf`: `nameOf(item) + " " + adjectiveOf(settings.colors()) + "."`
  - `hintFor`: „Tippe zum Umschalten. Wische nach links für invertiert, nach rechts für
    normal.“
  - `colorsLimit(ColorScheme)`: „normaler“ bzw. „invertierter“ + „ geht nicht.“
  - `adjectiveOf(ColorScheme)`: „normal“ bzw. „invertiert“

Speicherformat, test-getrieben in `SettingsFormatTest`:

- [x] `writes_the_defaults_as_readable_text` erwartet am Ende `;colors=normal`.
- [x] `reads_what_it_wrote` deckt `ColorScheme.INVERTED` ab.
- [x] Neu: `keeps_the_colors_normal_for_text_saved_before_them` (Text ohne `colors`)
      und `rejects_unknown_colors` (`colors=pink` ergibt `Optional.empty()`).
- [x] `SettingsFormat` um `COLORS = "colors"`, `NORMAL = "normal"`,
      `INVERTED = "inverted"`, `colorsOf(...)` und `nameOf(ColorScheme)` erweitern, nach
      dem Muster von `moodOf` und `nameOf(Mood)`.

Seite und Adapter:

- [x] In `index.html` den invertierten Block direkt hinter den normalen setzen:

      ```css
      :root[data-colors='inverted'] {
        --surface: #ffffff;
        --ink: #000000;
        --button: #dddddd;
        --notice: #0000ff;
      }
      ```

- [x] In `index.html` das Inline-Skript ans Ende des `<head>` setzen, hinter den
      `<style>`-Block, damit die Variable schon berechnet ist:

      ```html
      <script>
        try {
          if (localStorage.getItem('lurking-fear.colors') === 'inverted') {
            document.documentElement.setAttribute('data-colors', 'inverted');
          }
        } catch (storageBlocked) {}
        document.querySelector('meta[name="theme-color"]').setAttribute('content',
          getComputedStyle(document.documentElement).getPropertyValue('--surface').trim());
      </script>
      ```

- [x] `infrastructure/page/PageColors.java` anlegen, er implementiert `Display`:

      ```java
      public final class PageColors implements Display {

        static final String STORAGE_KEY = "lurking-fear.colors";
        static final String ATTRIBUTE = "data-colors";

        @Override
        public void show(ColorScheme scheme) {
          String name = nameOf(scheme);
          apply(ATTRIBUTE, name);
          store(STORAGE_KEY, name);
        }
        …
      }
      ```

      `apply` ist ein `@JSBody`. Er setzt das Attribut am `document.documentElement`
      und danach `meta[name="theme-color"]` auf den berechneten Wert von `--surface`.
      `store` ist ein `@JSBody` mit `try { localStorage.setItem(…) } catch (e) {}`, wie
      in `LocalStorageSettingsStore`.
- [x] `LurkingFear.main` reicht `new PageColors()` an `PlayGame` durch, direkt hinter
      `new NavigatorVibration()`.
- [x] `PagePaletteTest` erweitern:
  - [x] `inverts_every_color_of_the_palette_exactly`: Er liest die Variablen aus
        `:root{…}` und `:root[data-colors='inverted']{…}`, verlangt dieselben
        Variablennamen in beiden Blöcken und rechnet für jede nach, dass der
        invertierte Wert `#` + je Kanal `255 − Wert` ist (zweistellig hex, Groß- und
        Kleinschreibung egal).
  - [x] `the_inline_script_uses_the_key_and_attribute_of_the_adapter`: `index.html`
        enthält `PageColors.STORAGE_KEY` und `PageColors.ATTRIBUTE`, und der invertierte
        `:root`-Selektor benutzt `PageColors.ATTRIBUTE`.

Notizen:

- [ ] In `docs/notes.txt` den Punkt „Invertieren in den Optionen einbauen.“ auf `x`
      setzen und nach DONE verschieben, sobald die manuelle Verifikation bestanden ist.

**Automatisierte Verifikation**:

- [x] `gradlew test`: Grün sind die neuen Tests in `ColorSchemeTest`,
      `GameSettingsTest`, `OptionsItemTest`, `PlayGameTest`, `SettingsFormatTest` und
      `PagePaletteTest` sowie die angepassten Stimmungstests. Alle übrigen bleiben grün.
- [x] `gradlew check -x test` läuft durch, einschließlich `ArchitectureTest`: `Display`
      und `ColorScheme` liegen in `domain`, `PageColors` in `infrastructure`.
- [x] `gradlew build` läuft durch, die TeaVM-Übersetzung eingeschlossen.

**Manuelle Verifikation** (iPhone und Android, installierte App und Browser):

- [ ] In den Optionen ist „Farben“ zu hören, auf dem iPhone bei +180° hinter
      „Zielhilfe“, auf Android bei +210° hinter „Vibration“. „Stimmung“ liegt jeweils
      30° weiter rechts.
- [ ] Tippen auf „Farben“: Die Seite wird weiß mit schwarzer Schrift, die Ansage lautet
      „Farben invertiert.“ Erneutes Tippen stellt alles zurück.
- [ ] Im invertierten Zustand reagieren Gesten auf der Spielfläche wie bisher, in
      Tutorial und Arcade.
- [ ] Über den Rand hinaus wischen bzw. auf Geräte mit Notch achten: Keine schwarzen
      Balken im invertierten Zustand.
- [ ] Die Status- bzw. Browserleiste ist im invertierten Zustand hell und lesbar
      (Android-Chrome über `theme-color`, iPhone über den Hintergrund).
- [ ] App schließen und neu öffnen: Die Startseite erscheint sofort invertiert,
      einschließlich des Knopfs „Spiel starten“, ohne zwischendurch schwarz zu
      zeichnen. Ausgenommen ist der Startbildschirm des Systems.
- [ ] Auf „normal“ zurückstellen, neu öffnen: Die Startseite ist wieder schwarz.

## Notizen zur Umsetzung

Hier während der Umsetzung Rückmeldungen, Probleme und Entscheidungen festhalten.

- Phase 1: Das Muster `\b(?:white|…)\b` schlug bei `white-space: nowrap` an, weil der
  Bindestrich eine Wortgrenze ist. Die Farbnamen zählen deshalb nur, wenn weder davor
  noch dahinter ein Bindestrich oder Wortzeichen steht: `(?<![-\w])(?:white|…)(?![-\w])`.
- Phase 2: `SettingsFormatTest.writes_the_cute_mood` prüfte auf `endsWith(";mood=cute")`.
  Da `colors` jetzt dahinter steht, prüft er auf `contains(";mood=cute;")`.
- Phase 2: Der Stimmungstest auf dem iPhone heißt jetzt
  `the_mood_lies_right_of_the_colors_on_the_iphone_and_is_explained_the_first_time`,
  der auf Android `the_mood_lies_right_of_the_colors_on_android`.
- Phase 2: Eine Gegenprobe mit `--button: #dddddc` ließ
  `inverts_every_color_of_the_palette_exactly` wie erwartet rot werden.

## Verweise

- `../Mahlzeitenplaner/docs/agents/plans/2026-09-18-farben-invertieren.md`: Vorbild
  MZP-008, dort auch die Quellen zu WebKit und iOS 26
- `docs/agents/plans/2026-12-24-stimmung-niedlich.md`: Vorbild für den Menüpunkt
  „Stimmung“
- `src/main/java/lurkingfear/game/application/OptionsScreen.java`: `changeMood`,
  `applySettings`
- `src/main/java/lurkingfear/game/infrastructure/settings/LocalStorageSettingsStore.java`:
  abgesicherter Zugriff auf `localStorage`
- WebKit Features in Safari 26.0, „Fixed CSS filters to establish a containing block
  like transform does“: https://webkit.org/blog/17333/
