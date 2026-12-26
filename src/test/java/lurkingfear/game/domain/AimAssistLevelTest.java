package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AimAssistLevelTest {

  @Test
  void the_levels_rise_from_critical_over_hit_to_hit_and_critical() {
    assertThat(AimAssistLevel.values())
        .containsExactly(
            AimAssistLevel.CRITICAL, AimAssistLevel.HIT, AimAssistLevel.HIT_AND_CRITICAL);
  }

  @Test
  void more_leads_to_the_next_level_up_to_hit_and_critical() {
    assertThat(AimAssistLevel.CRITICAL.more()).contains(AimAssistLevel.HIT);
    assertThat(AimAssistLevel.HIT.more()).contains(AimAssistLevel.HIT_AND_CRITICAL);
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.more()).isEmpty();
  }

  @Test
  void less_leads_to_the_previous_level_down_to_critical() {
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.less()).contains(AimAssistLevel.HIT);
    assertThat(AimAssistLevel.HIT.less()).contains(AimAssistLevel.CRITICAL);
    assertThat(AimAssistLevel.CRITICAL.less()).isEmpty();
  }

  @Test
  void critical_allows_only_the_critical_sounds() {
    assertThat(AimAssistLevel.CRITICAL.allows(Sound.AIM_CRITICAL_ON)).isTrue();
    assertThat(AimAssistLevel.CRITICAL.allows(Sound.AIM_CRITICAL_OFF)).isTrue();
    assertThat(AimAssistLevel.CRITICAL.allows(Sound.AIM_HIT_ON)).isFalse();
    assertThat(AimAssistLevel.CRITICAL.allows(Sound.AIM_HIT_OFF)).isFalse();
  }

  @Test
  void hit_allows_only_the_hit_sounds() {
    assertThat(AimAssistLevel.HIT.allows(Sound.AIM_HIT_ON)).isTrue();
    assertThat(AimAssistLevel.HIT.allows(Sound.AIM_HIT_OFF)).isTrue();
    assertThat(AimAssistLevel.HIT.allows(Sound.AIM_CRITICAL_ON)).isFalse();
    assertThat(AimAssistLevel.HIT.allows(Sound.AIM_CRITICAL_OFF)).isFalse();
  }

  @Test
  void hit_and_critical_allows_all_four_sounds() {
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.allows(Sound.AIM_HIT_ON)).isTrue();
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.allows(Sound.AIM_HIT_OFF)).isTrue();
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.allows(Sound.AIM_CRITICAL_ON)).isTrue();
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.allows(Sound.AIM_CRITICAL_OFF)).isTrue();
  }

  @Test
  void entry_sounds_come_hit_before_critical() {
    assertThat(AimAssistLevel.CRITICAL.entrySounds()).containsExactly(Sound.AIM_CRITICAL_ON);
    assertThat(AimAssistLevel.HIT.entrySounds()).containsExactly(Sound.AIM_HIT_ON);
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.entrySounds())
        .containsExactly(Sound.AIM_HIT_ON, Sound.AIM_CRITICAL_ON);
  }

  @Test
  void exit_sounds_come_critical_before_hit() {
    assertThat(AimAssistLevel.CRITICAL.exitSounds()).containsExactly(Sound.AIM_CRITICAL_OFF);
    assertThat(AimAssistLevel.HIT.exitSounds()).containsExactly(Sound.AIM_HIT_OFF);
    assertThat(AimAssistLevel.HIT_AND_CRITICAL.exitSounds())
        .containsExactly(Sound.AIM_CRITICAL_OFF, Sound.AIM_HIT_OFF);
  }
}
