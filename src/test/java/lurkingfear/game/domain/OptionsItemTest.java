package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OptionsItemTest {

  @Test
  void android_offers_the_colors_after_the_vibration_and_the_mood_rightmost() {
    assertThat(OptionsItem.fromLeftToRightOn(DevicePlatform.ANDROID))
        .containsExactly(
            OptionsItem.BACK,
            OptionsItem.SPEECH_RATE,
            OptionsItem.SPEECH,
            OptionsItem.EFFECTS,
            OptionsItem.MUSIC,
            OptionsItem.AIM_ASSIST,
            OptionsItem.DIRECTIONS,
            OptionsItem.VIBRATION,
            OptionsItem.COLORS,
            OptionsItem.MOOD);
  }

  @Test
  void the_iphone_cannot_vibrate_and_offers_no_vibration() {
    assertThat(OptionsItem.fromLeftToRightOn(DevicePlatform.IPHONE))
        .doesNotContain(OptionsItem.VIBRATION)
        .endsWith(
            OptionsItem.AIM_ASSIST, OptionsItem.DIRECTIONS, OptionsItem.COLORS, OptionsItem.MOOD)
        .hasSize(9);
  }

  @Test
  void the_pc_offers_the_turn_speed_instead_of_the_vibration() {
    assertThat(OptionsItem.fromLeftToRightOn(DevicePlatform.PC))
        .containsExactly(
            OptionsItem.BACK,
            OptionsItem.SPEECH_RATE,
            OptionsItem.SPEECH,
            OptionsItem.EFFECTS,
            OptionsItem.MUSIC,
            OptionsItem.AIM_ASSIST,
            OptionsItem.DIRECTIONS,
            OptionsItem.TURN_SPEED,
            OptionsItem.COLORS,
            OptionsItem.MOOD);
  }

  @Test
  void phones_offer_no_turn_speed() {
    assertThat(OptionsItem.fromLeftToRightOn(DevicePlatform.ANDROID))
        .doesNotContain(OptionsItem.TURN_SPEED);
    assertThat(OptionsItem.fromLeftToRightOn(DevicePlatform.IPHONE))
        .doesNotContain(OptionsItem.TURN_SPEED, OptionsItem.VIBRATION);
  }

  @Test
  void the_turn_speed_is_no_audio_channel() {
    assertThat(OptionsItem.TURN_SPEED.channel()).isEmpty();
  }

  @Test
  void the_vibration_is_no_audio_channel() {
    assertThat(OptionsItem.VIBRATION.channel()).isEmpty();
  }

  @Test
  void the_aim_assist_is_no_audio_channel() {
    assertThat(OptionsItem.AIM_ASSIST.channel()).isEmpty();
  }

  @Test
  void the_directions_are_no_audio_channel() {
    assertThat(OptionsItem.DIRECTIONS.channel()).isEmpty();
  }

  @Test
  void the_mood_is_no_audio_channel() {
    assertThat(OptionsItem.MOOD.channel()).isEmpty();
  }

  @Test
  void the_colors_are_no_audio_channel() {
    assertThat(OptionsItem.COLORS.channel()).isEmpty();
  }
}
