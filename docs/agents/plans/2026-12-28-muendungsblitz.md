---
date: 2026-12-28T13:19:26+00:00
git_commit: d28dcc20d134958278800edbda812b1617f6de78
branch: main
story: LF-038
topic: "Mündungsblitz beim Schießen"
tags: [plan, display, effects, weapon, page]
status: ready
---

# PLAN: LF-038 — Mündungsblitz beim Schießen

Jeder Schuss lässt den Bildschirm kurz hell aufblitzen, mit dunklem Rand: der Blitz des Mündungsfeuers, wie man ihn als Blinder wahrnimmt.

## Akzeptanzkriterien

- Pistolenschuss: etwa 150 ms Blitz, kleine helle Mitte, breiter dunkler Rand.
- Schrotflintenschuss: etwa 300 ms Blitz, größere helle Mitte.
- Es blitzt in allen Modi, auch im niedlichen Modus.
- Kein Blitz bei leerem Magazin und beim Vorhören in den Optionen.
- Normal ist die Mitte `--ink` (weiß) und der Rand `--surface` (schwarz), invertiert genau umgekehrt.
- Herzschlag-Puls und Treffer-Vignette liegen über dem Blitz und bleiben sichtbar.
- Text und Anzeigen bleiben die oberste Ebene.
- Es gibt keinen Schalter und keine Drosselung.

## Wesentliche Entscheidungen

1. **`Flash.PISTOL_SHOT` und `Flash.SHOTGUN_SHOT`:** zwei neue Blitzarten.
   - Warum: Die Schrotflinte soll sich wuchtiger anfühlen.
   - Auswirkung: zwei neue Fälle in `SeenSoundStage.flashOf`.
2. **Ebene `#muzzle`:** liegt im DOM vor `#pulse` und `#vignette`.
   - Warum: Treffer und Herzschlag sollen über dem Blitz zu sehen sein.
   - Auswirkung: Die Ebenen von unten nach oben: Hintergrund, `#muzzle`, `#pulse`, `#vignette`, Inhalt.
3. **Farben aus den vorhandenen Variablen:** `--ink` und `--surface`.
   - Warum: Das Invertieren ergibt dann von selbst das exakte Komplement.

## Umsetzung

**Aufgaben**:
- [ ] `PlayGameTest` (zuerst rot): Ein Pistolenschuss liefert `Flash.PISTOL_SHOT`, ein Schrotflintenschuss liefert `Flash.SHOTGUN_SHOT`. Das gilt auch im niedlichen Modus, ein leerer Schuss liefert keinen Blitz.
- [ ] `domain/Flash.java`: `PISTOL_SHOT` und `SHOTGUN_SHOT` ergänzen.
- [ ] `application/SeenSoundStage.flashOf`: `PISTOL_SHOT` und `SHOTGUN_SHOT` auf die neuen Blitze abbilden.
- [ ] Bestehende Tests mit `containsExactly` auf `display.flashes()` nachziehen, falls dort geschossen wird.
- [ ] `index.html`: `<div id="muzzle" class="effect"></div>` vor `#pulse`.
  `#muzzle.pistol { background: radial-gradient(circle, var(--ink) 15%, var(--surface) 70%); }`
  `#muzzle.shotgun { background: radial-gradient(circle, var(--ink) 35%, var(--surface) 90%); }`
- [ ] `PageEffects`: `MUZZLE_ID` ergänzen. `flash` setzt die Waffenklasse und blendet aus (150 ms bzw. 300 ms, `ease-out`). `clear()` setzt auch `#muzzle` zurück.
- [ ] `PageLayoutTest.the_surface_holds_the_effects`: um `MUZZLE_ID` erweitern und prüfen, dass `#muzzle` vor `#pulse` steht.

**Automatisierte Verifikation**:
- [ ] `gradlew test` grün, insbesondere die neuen Fälle in `PlayGameTest` und `PageLayoutTest`
- [ ] `gradlew check -x test` und `gradlew build` grün

**Manuelle Verifikation**:
- [ ] Pistole und Schrotflinte blitzen sichtbar unterschiedlich.
- [ ] Im invertierten Modus ist die Mitte schwarz und der Rand weiß.
- [ ] Treffer-Vignette und Herzschlag-Puls sind während des Blitzes sichtbar.
- [ ] Ein leerer Schuss blitzt nicht.
