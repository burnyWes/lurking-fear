package lurkingfear.perception.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import lurkingfear.perception.domain.Angle;
import lurkingfear.perception.domain.Heading;
import org.junit.jupiter.api.Test;

class DirectionTestTest {

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSpatialSound sound = new RecordingSpatialSound();
  private final FakeHeadingSource headingSource = new FakeHeadingSource();
  private final DirectionTest directionTest =
      new DirectionTest(
          speaker,
          sound,
          headingSource,
          directions -> List.of(new Angle(90), new Angle(30), new Angle(-90)));

  @Test
  void explains_itself_and_plays_first_direction_relative_to_start() {
    headingSource.turnTo(200);

    directionTest.begin();

    assertThat(speaker.lastSpoken()).startsWith("Richtungstest.");
    assertThat(sound.playingFrom()).contains(new Angle(90));
  }

  @Test
  void keeps_sound_in_place_by_following_the_heading() {
    headingSource.turnTo(200);
    directionTest.begin();

    headingSource.turnTo(230);
    directionTest.onFrame();

    assertThat(sound.lastHeading()).isEqualTo(new Heading(new Angle(30)));
  }

  @Test
  void announces_deviation_and_moves_to_next_direction() {
    directionTest.begin();

    headingSource.turnTo(78);
    directionTest.shoot();

    assertThat(speaker.lastSpoken()).isEqualTo("12 Grad links daneben. Nächstes Geräusch.");
    assertThat(sound.playingFrom()).contains(new Angle(30));
  }

  @Test
  void announces_front_back_confusion() {
    directionTest.begin();
    headingSource.turnTo(90);
    directionTest.shoot();

    headingSource.turnTo(150);
    directionTest.shoot();

    assertThat(speaker.lastSpoken())
        .isEqualTo("120 Grad rechts daneben. Vorne und hinten verwechselt. Nächstes Geräusch.");
  }

  @Test
  void summarizes_after_last_direction_and_falls_silent() {
    directionTest.begin();
    headingSource.turnTo(90);
    directionTest.shoot();
    headingSource.turnTo(150);
    directionTest.shoot();
    headingSource.turnTo(-80);
    directionTest.shoot();

    assertThat(speaker.lastSpoken())
        .isEqualTo(
            "10 Grad rechts daneben. Richtungstest beendet. Mittlere Abweichung 43 Grad, ohne"
                + " Verwechslungen 5 Grad. 1 Verwechslung von vorne und hinten.");
    assertThat(sound.playingFrom()).isEmpty();
  }

  @Test
  void repeats_summary_when_shooting_after_the_end() {
    directionTest.begin();
    headingSource.turnTo(90);
    directionTest.shoot();
    directionTest.shoot();
    directionTest.shoot();

    directionTest.shoot();

    assertThat(speaker.lastSpoken()).startsWith("Richtungstest beendet.");
  }

  @Test
  void starts_over_with_new_start_direction() {
    directionTest.begin();
    headingSource.turnTo(90);
    directionTest.shoot();

    headingSource.turnTo(45);
    directionTest.begin();
    directionTest.onFrame();

    assertThat(sound.playingFrom()).contains(new Angle(90));
    assertThat(sound.lastHeading()).isEqualTo(new Heading(new Angle(0)));
  }

  @Test
  void falls_silent_when_stopped() {
    directionTest.begin();

    directionTest.stop();

    assertThat(sound.playingFrom()).isEmpty();
  }
}
