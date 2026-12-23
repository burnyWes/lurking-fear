package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class OptionsItemTest {

  @Test
  void android_offers_the_vibration_rightmost() {
    assertThat(OptionsItem.fromLeftToRightOn(DevicePlatform.ANDROID))
        .containsExactly(
            OptionsItem.BACK,
            OptionsItem.SPEECH_RATE,
            OptionsItem.SPEECH,
            OptionsItem.EFFECTS,
            OptionsItem.MUSIC,
            OptionsItem.VIBRATION);
  }

  @Test
  void the_iphone_cannot_vibrate_and_offers_no_vibration() {
    assertThat(OptionsItem.fromLeftToRightOn(DevicePlatform.IPHONE))
        .doesNotContain(OptionsItem.VIBRATION)
        .hasSize(5);
  }

  @Test
  void the_vibration_is_no_audio_channel() {
    assertThat(OptionsItem.VIBRATION.channel()).isEmpty();
  }
}
