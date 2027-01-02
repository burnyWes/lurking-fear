package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.PlayerHealth;
import lurkingfear.game.domain.PlayerStatus;
import lurkingfear.game.domain.WeaponKind;
import lurkingfear.game.domain.WeaponStatus;
import org.junit.jupiter.api.Test;

class SpokenStatusTest {

  @Test
  void names_weapon_rounds_and_lives() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 12, false), new PlayerHealth(2)),
                    Mood.SCARY)
                .text())
        .isEqualTo("Pistole, 12 von 15 Schuss. 2 von 3 Leben.");
  }

  @Test
  void lists_weapon_rounds_and_lives_as_separate_phrases() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 12, false), new PlayerHealth(2)),
                    Mood.SCARY)
                .phrases())
        .containsExactly("Pistole,", "12 von 15 Schuss.", "2 von 3 Leben.");
  }

  @Test
  void an_invulnerable_player_hears_invulnerable_instead_of_the_lives() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 12, false),
                        PlayerHealth.full(),
                        Optional.empty(),
                        true),
                    Mood.SCARY)
                .text())
        .isEqualTo("Pistole, 12 von 15 Schuss. Unverwundbar.");
  }

  @Test
  void says_reloading_instead_of_the_rounds() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.SHOTGUN, 0, true), new PlayerHealth(2)),
                    Mood.SCARY)
                .text())
        .isEqualTo("Schrotflinte, lädt nach. 2 von 3 Leben.");
  }

  @Test
  void the_cute_mood_names_the_wand_and_the_glitter_cannon() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 12, false), new PlayerHealth(2)),
                    Mood.CUTE)
                .text())
        .isEqualTo("Zauberstab, 12 von 15 Schuss. 2 von 3 Leben.");
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.SHOTGUN, 0, true), new PlayerHealth(2)),
                    Mood.CUTE)
                .text())
        .startsWith("Glitzerkanone, lädt nach.");
  }

  @Test
  void the_story_names_the_reserve_after_the_magazine() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 7, false, Optional.of(23)),
                        new PlayerHealth(3)),
                    Mood.SCARY)
                .phrases())
        .containsExactly("Pistole,", "7 von 15 Schuss,", "23 im Vorrat.", "3 von 3 Leben.");
  }

  @Test
  void counts_the_medikits_carried() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 15, false, Optional.of(30)),
                        new PlayerHealth(3),
                        1),
                    Mood.SCARY)
                .text())
        .isEqualTo("Pistole, 15 von 15 Schuss, 30 im Vorrat. 3 von 3 Leben. 1 Medikit.");
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 15, false), new PlayerHealth(3), 2),
                    Mood.SCARY)
                .text())
        .endsWith("2 Medikits.");
  }

  @Test
  void keeps_quiet_about_no_medikit() {
    assertThat(
            SpokenStatus.of(
                    new PlayerStatus(
                        new WeaponStatus(WeaponKind.PISTOL, 15, false, Optional.of(0)),
                        new PlayerHealth(3),
                        0),
                    Mood.SCARY)
                .text())
        .isEqualTo("Pistole, 15 von 15 Schuss, 0 im Vorrat. 3 von 3 Leben.");
  }

  @Test
  void says_that_only_the_pistol_is_carried() {
    assertThat(SpokenStatus.onlyOneWeapon(Mood.SCARY).text())
        .isEqualTo("Ich habe nur die Pistole.");
    assertThat(SpokenStatus.onlyOneWeapon(Mood.CUTE).text())
        .isEqualTo("Ich habe nur den Zauberstab.");
  }
}
