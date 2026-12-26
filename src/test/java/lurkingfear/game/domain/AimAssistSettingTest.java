package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AimAssistSettingTest {

  private static final AimAssistSetting OFF = AimAssistSetting.defaults();
  private static final AimAssistSetting CRITICAL =
      new AimAssistSetting(true, AimAssistLevel.CRITICAL);
  private static final AimAssistSetting HIT = new AimAssistSetting(true, AimAssistLevel.HIT);
  private static final AimAssistSetting HIT_AND_CRITICAL =
      new AimAssistSetting(true, AimAssistLevel.HIT_AND_CRITICAL);

  @Test
  void the_default_is_off_remembering_critical() {
    assertThat(OFF).isEqualTo(new AimAssistSetting(false, AimAssistLevel.CRITICAL));
  }

  @Test
  void more_from_off_always_switches_on_with_critical() {
    assertThat(OFF.more()).isEqualTo(CRITICAL);
    assertThat(new AimAssistSetting(false, AimAssistLevel.HIT_AND_CRITICAL).more())
        .isEqualTo(CRITICAL);
  }

  @Test
  void more_while_on_raises_the_level_up_to_hit_and_critical() {
    assertThat(CRITICAL.more()).isEqualTo(HIT);
    assertThat(HIT.more()).isEqualTo(HIT_AND_CRITICAL);
    assertThat(HIT_AND_CRITICAL.more()).isEqualTo(HIT_AND_CRITICAL);
  }

  @Test
  void less_while_on_lowers_the_level_and_switches_off_below_critical() {
    assertThat(HIT_AND_CRITICAL.less()).isEqualTo(HIT);
    assertThat(HIT.less()).isEqualTo(CRITICAL);
    assertThat(CRITICAL.less()).isEqualTo(OFF);
  }

  @Test
  void less_while_off_changes_nothing() {
    AimAssistSetting offRememberingHit = new AimAssistSetting(false, AimAssistLevel.HIT);

    assertThat(OFF.less()).isEqualTo(OFF);
    assertThat(offRememberingHit.less()).isEqualTo(offRememberingHit);
  }

  @Test
  void toggling_keeps_the_level() {
    assertThat(HIT.toggled()).isEqualTo(new AimAssistSetting(false, AimAssistLevel.HIT));
    assertThat(HIT.toggled().toggled()).isEqualTo(HIT);
  }

  @Test
  void off_allows_no_aim_assist_sound() {
    AimAssistSetting offRememberingAll =
        new AimAssistSetting(false, AimAssistLevel.HIT_AND_CRITICAL);

    assertThat(offRememberingAll.allows(Sound.AIM_HIT_ON)).isFalse();
    assertThat(offRememberingAll.allows(Sound.AIM_CRITICAL_ON)).isFalse();
  }

  @Test
  void on_allows_the_sounds_of_its_level() {
    assertThat(HIT.allows(Sound.AIM_HIT_OFF)).isTrue();
    assertThat(HIT.allows(Sound.AIM_CRITICAL_OFF)).isFalse();
  }

  @Test
  void other_sounds_are_always_allowed() {
    assertThat(OFF.allows(Sound.PISTOL_SHOT)).isTrue();
    assertThat(HIT.allows(Sound.HEARTBEAT)).isTrue();
  }
}
