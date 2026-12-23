---
date: 2026-12-23T17:42:15+00:00
git_commit: f738003e5224d11d53ff3cc7685c9ce273abfbea
branch: main
story: LF-013
topic: "Service Worker: versionierter Vorrat, Offline-Betrieb und zuverlässige Updates"
tags: [plan, infrastructure, page, build, service-worker]
status: ready
---

# PLAN: LF-013 — Service Worker mit zuverlässigen Updates

Ziel: Nach einem Deploy ist eindeutig erkennbar, welche Version läuft, und alle Dateien (vor allem Sounds) stammen garantiert aus dieser Version. Die App ist nach dem ersten Besuch offline spielbar. Vorbild ist Mental-Unloader (`src/shared/appUpdate`, `vite-plugin-pwa` mit `registerType: 'prompt'`).

## Akzeptanzkriterien

- Unten auf dem Startbildschirm steht „Version <hash> vom TT.MM.JJJJ, HH:MM Uhr“ (deutsche Zeit, Build auf GitHub), lokal „Version lokal“.
- Nach dem ersten Besuch liegen alle Dateien der Seite im Vorrat: `index.html`, JS, Sounds, Musik, Icons, Manifest. Ein zweiter Start klappt im Flugmodus, auch mit gestreamter Level-Musik.
- Sounds und Musik kommen immer aus dem Vorrat der laufenden Version, nie aus dem HTTP-Cache von GitHub Pages.
- Nach einem Deploy erscheint auf dem offenen Startbildschirm oben „Neue Version laden“. Die App sucht danach beim Öffnen, bei der Rückkehr in die App und alle 30 s. VoiceOver sagt an: „Neue Version verfügbar. Der Knopf dafür steht oben.“
- Ein Tipp auf den Knopf aktiviert die neue Version und lädt neu. Danach zeigt die Versionszeile den neuen Stand.
- Schließen und erneutes Öffnen der App liefert die neue Version auch ohne Knopf.
- Ein Update lädt nur Dateien mit geändertem Inhalt.
- Im Spiel gibt es keinen Hinweis und kein automatisches Neuladen.

## Wesentliche Entscheidungen und Abwägungen

1. **Hinweis nur auf dem Startbildschirm:** Knopf plus VoiceOver-Ansage über eine `aria-live`-Region.
   - Warum: Wahl des Nutzers (Variante A). Vor „Spiel starten“ darf die Seite auf dem iPhone nicht selbst sprechen.
   - Auswirkung: Domäne, Anwendungsschicht und Hauptmenü bleiben unberührt.
2. **Versionszeile mit Hash und Build-Zeit.**
   - Warum: Wahl des Nutzers (Variante A). So lässt sich die Version der Push-Uhrzeit zuordnen.
   - Auswirkung: Gradle ersetzt einen zweiten Platzhalter `@VERSION_LABEL@`. `data-version` bleibt der reine Hash.
3. **Eigener Service Worker statt Workbox:** handgeschriebene Vorlage `src/main/serviceworker/sw.js` mit Platzhalter `@PRECACHE@`.
   - Warum: `vite-plugin-pwa` gibt es nur für Vite. Workbox ohne Bundler wäre mehr Fremdcode als rund 100 eigene Zeilen.
   - Auswirkung: Die Vorlage liegt außerhalb von `src/main/webapp`, sonst würde sie der `Sync`-Task `assembleSite` mitkopieren bzw. löschen.
4. **Vorrat nach Inhalt:** ein gemeinsamer Cache `lurking-fear-precache`. Der Schlüssel ist `<pfad>?rev=<sha256>`, geladen wird mit `cache: 'reload'`. Nach dem Aktivieren werden Einträge entfernt, die nicht in der aktuellen Liste stehen.
   - Warum: Unveränderte Dateien werden nicht neu geladen, und der HTTP-Cache (bis 600 s) wird umgangen.
   - Auswirkung: Die Seite fordert Dateien weiter ohne `rev` an. Der Service Worker ordnet den Pfad ohne Query dem aktuellen Eintrag zu.
5. **Teilanfragen:** Anfragen mit `Range`-Header beantwortet der Service Worker mit 206, `Content-Range` und dem Ausschnitt aus dem Vorrat.
   - Warum: Safari streamt `<audio>` stückweise und scheitert an einer vollen 200-Antwort (siehe Workbox `range-requests`).
   - Auswirkung: `WebAudioMusicPlayer` bleibt unverändert.
6. **Update-Ablauf wie `prompt`:** Die neue `sw.js` installiert und wartet. Die Seite erkennt `registration.waiting` (nur wenn sie bereits kontrolliert wird) und zeigt den Knopf. Ein Klick schickt `{type: 'SKIP_WAITING'}`, dann folgen `controllerchange` und `location.reload()`.
   - Warum: gleiches Verhalten wie in Mental-Unloader, eine Runde wird nie unterbrochen.
   - Auswirkung: `UpdateNotice.java` wird durch `ServiceWorkerUpdate.java` ersetzt. `version.txt`, `writeSiteVersion` und das Neuladen über `?v=` entfallen.
7. **Lokal kein Service Worker:** Registriert wird nur, wenn `data-version` nicht `lokal` ist.
   - Warum: Ein Vorrat würde beim Entwickeln Änderungen verschlucken.
   - Auswirkung: Lokal gibt es keinen Update-Knopf und keinen Offline-Betrieb.
8. **Prüfung der Dateiliste im Bau:** Der Gradle-Task `verifyPrecache` hängt an `check`. Er prüft, dass jede Datei in `build/site` außer `sw.js` mit ihrem aktuellen SHA-256 in `sw.js` steht und kein `@PRECACHE@` übrig ist.
   - Warum: Das Projekt hat keinen JS-Testlauf. `infrastructure` wird laut CLAUDE.md pragmatisch getestet.
   - Auswirkung: Die Logik des Service Workers wird manuell auf dem Gerät geprüft.

## Ausgangslage

```
index.html (HTTP-Cache bis 10 min), data-version="<hash>"
  import js/lurking-fear.js?v=<hash>       <- versioniert
LurkingFear.main()
  UpdateNotice.watch(): fetch version.txt (no-store) alle 30 s und bei visibilitychange
    -> Knopf #update einblenden, Klick -> location.replace(?v=neu)
  nach "Spiel starten":
    AudioFiles.decode -> fetch sounds/…wav, music/…  <- NICHT versioniert
    WebAudioMusicPlayer -> <audio src=music/levels/…m4a>  (Streaming)
```

- `UpdateNotice.java:37-62`, `AudioFiles.java:30-43`, `WebAudioMusicPlayer.java:165-180`
- `build.gradle.kts`: `siteVersion`, `writeSiteVersion`, `assembleSite` (Sync nach `build/site`)
- `index.html:24-29`: Knopf `#update`, Startknopf, `#version`

## Zielbild

```
Gradle build:
  assembleSite -> build/site (index.html mit @VERSION@ / @VERSION_LABEL@ ersetzt)
  writeServiceWorker -> liest build/site, sha256 je Datei -> build/site/sw.js
  check -> verifyPrecache

Browser:
  index.html --register('sw.js', {updateViaCache: 'none'})--> Service Worker
  install:  fehlende "<pfad>?rev=<hash>" mit cache:'reload' in den Vorrat
  activate: veraltete Einträge löschen, clients.claim()
  fetch:    Navigation -> index.html aus dem Vorrat
            Pfad in Liste -> Vorrat (bei Range: 206-Ausschnitt)
            sonst -> Netz
  neue sw.js wartet -> Seite zeigt Knopf + aria-live-Ansage
  Klick -> SKIP_WAITING -> controllerchange -> reload
```

Startbildschirm vorher:

```
[ Neue Version laden ]   (nur bei abweichender version.txt)
Lurking Fear
Spiel mit Kopfhörern, …
[ Spiel starten ]
Version f738003
```

Startbildschirm nachher:

```
[ Neue Version laden ]   (nur bei wartendem Service Worker)
Lurking Fear
Spiel mit Kopfhörern, …
[ Spiel starten ]
Version f738003 vom 23.12.2026, 18:20 Uhr
(unsichtbar, aria-live: "Neue Version verfügbar. Der Knopf dafür steht oben.")
```

## Abstraktionen und Wiederverwendung

- `build.gradle.kts`
  - `siteVersion` - bleibt (Hash oder `lokal`)
  - `siteVersionLabel` - neu: `"<hash> vom dd.MM.yyyy, HH:mm Uhr"` (Zeitzone `Europe/Berlin`) oder `lokal`
  - `writeSiteVersion` - entfällt
  - `assembleSite` - ersetzt zusätzlich `@VERSION_LABEL@`
  - `writeServiceWorker` - neu, nach `assembleSite`, schreibt `build/site/sw.js`
  - `verifyPrecache` - neu, an `check` gehängt
- `src/main/serviceworker/sw.js` - neu: Vorlage mit install/activate/fetch/message
- `src/main/webapp/index.html` - Versionszeile `Version @VERSION_LABEL@`, Region `#update-announcement` (`role="status"`, `aria-live="polite"`, visuell versteckt)
- `src/main/java/lurkingfear/game/infrastructure/page/`
  - `UpdateNotice.java` - entfällt
  - `ServiceWorkerUpdate.java` - neu: `current()`, `watch()`; registriert, prüft auf Updates, zeigt Knopf und Ansage, aktiviert beim Klick
- `LurkingFear.java` - ruft `ServiceWorkerUpdate.current().watch()` statt `UpdateNotice`
- `docs/design.md` - neuer Abschnitt „Updates und Offline“

## Logging und Beobachtbarkeit

Keine Änderungen. Fehler bei der Registrierung werden still ignoriert, die App läuft dann wie heute ohne Vorrat.

## Umsetzung

### Phase 1: Erkennbare Version

Abhängigkeiten: keine

Die Versionszeile nennt Hash und Build-Zeit. Der Update-Mechanismus bleibt vorerst der alte.

**Aufgaben**:
- [x] `build.gradle.kts`: `siteVersionLabel` aus `GITHUB_SHA` und der Build-Zeit (`ZonedDateTime.now(ZoneId.of("Europe/Berlin"))`, Format `dd.MM.yyyy, HH:mm 'Uhr'`), sonst `lokal`. In `assembleSite` `@VERSION_LABEL@` ersetzen und als Input registrieren.
- [x] `index.html`: `<p id="version">Version @VERSION_LABEL@</p>`
- [x] `docs/design.md`: neuer Abschnitt „Updates und Offline“ mit der Versionszeile

**Automatisierte Verifikation**:
- [x] `gradlew build` läuft durch, `build/site/index.html` enthält „Version lokal“ und kein `@VERSION_LABEL@`
- [x] Mit gesetztem `GITHUB_SHA` enthält `build/site/index.html` „Version <7 Zeichen> vom “

**Manuelle Verifikation**:
- [ ] Nach dem Deploy zeigt der Startbildschirm Hash und Uhrzeit des Builds, VoiceOver liest die Zeile vor.

### Phase 2: Service Worker mit Vorrat und Update-Knopf

Abhängigkeiten: Phase 1

**Aufgaben**:
- [x] `src/main/serviceworker/sw.js` anlegen:
  - `PRECACHE = @PRECACHE@` als Liste `{path, revision}`, `CACHE = 'lurking-fear-precache'`
  - `install`: für jeden Eintrag ohne Treffer `cache.put(key, await fetch(new Request(path, {cache: 'reload'})))`, Abbruch bei nicht-ok
  - `activate`: Schlüssel außerhalb der Liste löschen, `clients.claim()`
  - `fetch`: nur GET im eigenen Scope. Navigation -> `index.html`, Pfad ohne Query in der Liste -> Vorrat, mit `Range` -> 206 (`Content-Range: bytes s-e/total`, `Content-Length`, `Content-Type` übernommen), sonst Netz
  - `message`: `SKIP_WAITING` -> `self.skipWaiting()`
- [x] `build.gradle.kts`: Task `writeServiceWorker` (Inputs: `build/site` ohne `sw.js`, Vorlage; Output: `build/site/sw.js`). Pfade relativ zu `build/site` mit `/`, Revision SHA-256 hex. `build` hängt davon ab.
- [x] `build.gradle.kts`: `writeSiteVersion` und `version.txt` entfernen. `assembleSite` so einrichten, dass `sw.js` beim Sync erhalten bleibt (`preserve { include("sw.js") }`) oder die Reihenfolge erzwingen.
- [x] `build.gradle.kts`: Task `verifyPrecache` an `check` hängen (siehe Entscheidung 8)
- [x] `index.html`: Region `#update-announcement` ergänzen, versteckt per CSS (`clip`), nicht per `hidden`
- [x] `ServiceWorkerUpdate.java` anlegen (JSBody wie bisher):
  - Abbruch, wenn `serviceWorker` fehlt oder `data-version` `lokal` ist
  - `register('sw.js', {updateViaCache: 'none'})`
  - Angebot, wenn `navigator.serviceWorker.controller` existiert und `registration.waiting` da ist, sofort oder nach `updatefound` mit `statechange` auf `installed`
  - Angebot: Knopf einblenden, Text in die Ansage-Region schreiben (nur einmal)
  - Klick: `waiting.postMessage({type: 'SKIP_WAITING'})`. Bei `controllerchange` einmal `location.reload()`
  - `registration.update()` alle 30 s und bei `visibilitychange` auf sichtbar
- [x] `UpdateNotice.java` löschen, `LurkingFear.java` umstellen
- [x] `docs/design.md`, Abschnitt „Updates und Offline“: Vorrat, Teilanfragen, Update-Ablauf, lokal ohne Service Worker, Verweis auf Workbox `range-requests`

**Automatisierte Verifikation**:
- [x] `gradlew build` läuft durch inkl. `verifyPrecache` und Architekturtest
- [x] `build/site/sw.js` enthält jeden Pfad aus `build/site` (Sounds, Musik, `js/lurking-fear.js`, `index.html`, Icons, Manifest) mit SHA-256
- [x] `build/site/version.txt` existiert nicht mehr

**Manuelle Verifikation**:
- [ ] iPhone, App vom Home-Bildschirm: einmal öffnen, schließen, Flugmodus an, wieder öffnen -> Startbildschirm erscheint, Spiel startet mit Sounds, Arcade-Musik läuft
- [ ] Bei geöffnetem Startbildschirm einen Commit pushen -> nach Deploy erscheint binnen 30 s „Neue Version laden“, VoiceOver sagt es an
- [ ] Knopf tippen -> Seite lädt neu, Versionszeile zeigt den neuen Hash und die neue Uhrzeit
- [ ] Nach einer Änderung an einem Sound klingt nach dem Update der neue Sound
- [ ] Mitten im Spiel deployen -> keine Unterbrechung, kein Hinweis

## Notizen zur Umsetzung

- `writeServiceWorker` hängt an `assembleSite`, das `sw.js` per `preserve` beim Sync behält. Die Hash-Logik steht im Objekt `Precache` in `build.gradle.kts` und wird von `verifyPrecache` mitbenutzt.
- Lokal im Browser geprüft (Chrome, Testserver mit gesetztem `GITHUB_SHA`): 39 Dateien im Vorrat, `Range` liefert 206 mit `Content-Range`, nach einem Wechsel des Builds erscheint der Knopf nach rund 15 s samt Ansagetext. Der Klick lädt die neue Version, danach wurden nur `sw.js` und `index.html` neu geholt, der alte Eintrag von `index.html` ist gelöscht.

## Verweise

- Mental-Unloader: `src/shared/appUpdate/serviceWorkerAppUpdateClient.ts`, `vite.config.ts`
- Teilanfragen: https://developer.chrome.com/docs/workbox/serving-cached-audio-and-video
- Lebenszyklus: https://web.dev/articles/service-worker-lifecycle
- `updateViaCache`: https://developer.mozilla.org/en-US/docs/Web/API/ServiceWorkerContainer/register
