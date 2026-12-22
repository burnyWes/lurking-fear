package lurkingfear.perception.application;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AimTestTest {

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSpatialSound sound = new RecordingSpatialSound();
  private final FakeHeadingSource headingSource = new FakeHeadingSource();
  private final AimTest aimTest = new AimTest(speaker, sound, headingSource);

  @Test
  void explains_itself_and_plays_fixed_source() {
    aimTest.begin();

    assertThat(speaker.lastSpoken()).startsWith("Zielgenauigkeit.");
    assertThat(sound.playingFrom()).contains(AimTest.TARGET);
  }

  @Test
  void announces_each_shot_and_remaining_shots() {
    aimTest.begin();

    headingSource.turnTo(AimTest.TARGET.degrees() + 3);
    aimTest.shoot();

    assertThat(speaker.lastSpoken()).isEqualTo("3 Grad rechts daneben. Noch 9.");
  }

  @Test
  void announces_exact_hit() {
    aimTest.begin();

    headingSource.turnTo(AimTest.TARGET.degrees() + 0.4);
    aimTest.shoot();

    assertThat(speaker.lastSpoken()).isEqualTo("Genau getroffen. Noch 9.");
  }

  @Test
  void summarizes_spread_after_ten_shots() {
    aimTest.begin();
    double[] offsets = {-4, -2, 2, 8, -4, -2, 2, 8, -4, -2};
    for (double offset : offsets) {
      headingSource.turnTo(AimTest.TARGET.degrees() + offset);
      aimTest.shoot();
    }

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "2 Grad links daneben. Zielgenauigkeit beendet. Mittlere Abweichung 4 Grad,"
                + " Streuung 4 Grad. Die Hälfte der Schüsse lag innerhalb von 3 Grad.");
    assertThat(sound.playingFrom()).isEmpty();
  }

  @Test
  void falls_silent_when_stopped() {
    aimTest.begin();

    aimTest.stop();

    assertThat(sound.playingFrom()).isEmpty();
  }
}
