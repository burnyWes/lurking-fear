package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class ChannelSettingTest {

  private final ChannelSetting halfOn = new ChannelSetting(true, new Volume(50));

  @Test
  void switching_off_and_on_again_restores_the_level() {
    ChannelSetting off = halfOn.toggled();

    assertThat(off.effective()).isEqualTo(Volume.SILENT);
    assertThat(off.toggled().effective()).isEqualTo(new Volume(50));
  }

  @Test
  void changing_the_level_while_off_keeps_it_off() {
    ChannelSetting off = halfOn.toggled();

    ChannelSetting louder = off.louder();

    assertThat(louder.on()).isFalse();
    assertThat(louder.level()).isEqualTo(new Volume(60));
    assertThat(louder.effective()).isEqualTo(Volume.SILENT);
  }

  @Test
  void quieter_respects_the_floor() {
    assertThat(new ChannelSetting(true, new Volume(20)).quieter(new Volume(20)).level())
        .isEqualTo(new Volume(20));
  }
}
