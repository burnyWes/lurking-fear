---
date: 2026-12-23T15:26:03+00:00
git_commit: e2e6f90258d01cd59cd1cb77480537fd3940452e
branch: main
story: LF-012
topic: "Klang-Feinschliff: Waffenwechsel, Nachladen, Schubsen, Aufschlag"
tags: [plan, game, domain, audio]
status: ready
---

# PLAN: LF-012 — Klang-Feinschliff

Vier neue Sounds einbinden. Die Dateien liegen schon unter `src/main/webapp/sounds/`, alle von Kenney.nl (CC0) außer dem Nachladen.

## Akzeptanzkriterien

- Wer zur Pistole wechselt, hört `weapons/pistol/switch.wav`. Wer zur Schrotflinte wechselt, hört `weapons/shotgun/switch.wav`. Eine Sprachansage gibt es nicht mehr.
- Beim Nachladen erklingt sofort `reload-01.wav` der gezogenen Waffe. `reload-02.wav` beginnt 1,2 s vor dem Ende des Nachladens.
- Wird mitten im Nachladen die Waffe gewechselt, erklingt `reload-02.wav` nicht.
- Greift nach einem Biss der Schutz, wird der Zombie weggeschubst. Dabei erklingt `enemies/zombie/shove.wav` an `bite.spot()`.
- 1 s nach dem tödlichen Treffer erklingt `enemies/zombie/fall.wav` an der Stelle, an der der Zombie starb. Das gilt auch für den letzten Zombie der Runde.
- Stirbt der Spieler, verfallen alle geplanten Sounds. Während einer Pause erklingt kein geplanter Sound.
- Die Dateien `weapons/switch.wav` und `weapons/*/reload.wav` sind gelöscht.

## Wesentliche Entscheidungen

1. **Die Domäne plant verzögerte Sounds:** `Round` führt eine Liste `List<ScheduledCue>`, und `advance` gibt die fälligen Sounds aus.
   - Warum: Pause und abgebrochenes Nachladen sind damit von selbst abgedeckt, und alles lässt sich als Unit-Test prüfen.
2. **„Magazin rein“ endet, wenn die Waffe bereit ist:** Der Sound beginnt bei `reloadDuration − 1200 ms`, also bei der Pistole nach 1,9 s und bei der Schrotflinte nach 5,0 s.
3. **Das Rundenende entscheidet über geplante Sounds:** Nach einer geräumten Runde werden sie weiter ausgegeben. Stirbt der Spieler, wird die Liste geleert.
4. **Jede Waffe hat ihren eigenen Wechselsound:** Zu hören ist der Sound der Waffe, die gezogen wird.

## Umsetzung

### Phase 1: Sofort hörbare Sounds

- [ ] In `Sound` entfällt `WEAPON_SWITCH`. Dazu kommen `PISTOL_SWITCH`, `SHOTGUN_SWITCH` und `ZOMBIE_SHOVE`. `SoundFiles` wird entsprechend ergänzt.
- [ ] `WeaponKind` bekommt `switchSound()`. `Round.switchWeapon` spielt den Sound der Waffe, die `Arsenal.switchWeapon` zurückgibt.
- [ ] In `PlayGame.switchWeapon` entfällt die Sprachansage.
- [ ] `Round.suffer`: Ist der Spieler geschützt, wird `SoundCue.at(ZOMBIE_SHOVE, bite.spot())` gespielt.
- [ ] `weapons/switch.wav` löschen.
- [ ] Tests zuerst schreiben, in `RoundTest`:
  - Der Wechsel zur Schrotflinte spielt `SHOTGUN_SWITCH`, der Wechsel zurück spielt `PISTOL_SWITCH`.
  - Ein Biss, den der Schutz abfängt, spielt `ZOMBIE_SHOVE` an der Bissstelle.

### Phase 2: Geplante Sounds und Aufschlag

- [ ] Neuer Record `ScheduledCue(SoundCue cue, Moment due)` in `domain`.
- [ ] `Round.advance` gibt fällige geplante Sounds aus, noch vor der Abfrage `isOver`.
- [ ] Stirbt der Spieler, leert `Round.suffer` die Liste.
- [ ] `Round.strike` plant beim Tod des Zombies `ZOMBIE_FALL` an seiner Position, 1000 ms nach dem Treffer.
- [ ] `ZOMBIE_FALL` wird in `Sound` und `SoundFiles` eingetragen.
- [ ] Tests zuerst schreiben, in `RoundTest`:
  - Kurz vor 1 s gibt es keinen Aufschlag, ab 1 s erklingt er genau einmal.
  - Der letzte Zombie der Runde fällt trotzdem hörbar.
  - Stirbt der Spieler, gibt es keinen Aufschlag.
  - Die Pause hält den Aufschlag an. Das prüft `RoundTime` in Verbindung mit `PlayGame`.

### Phase 3: Nachladen in zwei Teilen

- [ ] Aus `Sound` entfallen `*_RELOAD`. Dazu kommen `PISTOL_MAGAZINE_OUT/IN` und `SHOTGUN_MAGAZINE_OUT/IN`, eingetragen in `SoundFiles` als `reload-01.wav` und `reload-02.wav`.
- [ ] `WeaponKind`: `reloadSound` wird ersetzt durch `magazineOutSound`, `magazineInSound` und `magazineInStart()` mit 1200 ms Vorlauf.
- [ ] `Round.reload` spielt `MAGAZINE_OUT` sofort ab und plant `MAGAZINE_IN`.
- [ ] `Round.switchWeapon` streicht ein geplantes `MAGAZINE_IN`.
- [ ] Beide `reload.wav` löschen.
- [ ] Tests zuerst schreiben:
  - `MAGAZINE_IN` erklingt bei der Pistole nach 1900 ms und bei der Schrotflinte nach 5000 ms.
  - Nach einem Wechsel mitten im Nachladen erklingt `MAGAZINE_IN` nicht.

### Verifikation, je Phase

- [ ] `gradlew test` und `gradlew check -x test` laufen grün.
- [ ] Manuell im Browser prüfen: Wechsel, Schubsen, Aufschlag und Nachladen sind zu hören, und die Pause hält den Aufschlag an.
- [ ] In `docs/notes.txt` die Punkte Waffenwechsel, Toter Zombie und Schubs-Sound auf `x` setzen und nach DONE verschieben.
