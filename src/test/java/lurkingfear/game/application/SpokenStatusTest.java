package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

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
}
