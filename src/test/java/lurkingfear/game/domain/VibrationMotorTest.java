package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class VibrationMotorTest {

  private final VibrationMotor motor = new VibrationMotor();

  @Test
  void a_felt_sound_starts_its_vibration() {
    assertThat(motor.accompany(Sound.BODY_IMPACT, new Moment(0))).contains(Vibration.HIT);
  }

  @Test
  void an_unfelt_sound_starts_nothing() {
    assertThat(motor.accompany(Sound.PISTOL_SHOT, new Moment(0))).isEmpty();
  }

  @Test
  void several_hits_at_once_are_felt_once() {
    assertThat(motor.accompany(Sound.BODY_IMPACT, new Moment(0))).contains(Vibration.HIT);
    assertThat(motor.accompany(Sound.BODY_IMPACT, new Moment(0))).isEmpty();
    assertThat(motor.accompany(Sound.BODY_IMPACT, new Moment(39))).isEmpty();
  }

  @Test
  void a_hit_after_the_previous_one_ended_is_felt_again() {
    motor.accompany(Sound.BODY_IMPACT, new Moment(0));

    assertThat(motor.accompany(Sound.BODY_IMPACT, new Moment(40))).contains(Vibration.HIT);
  }

  @Test
  void a_stronger_vibration_interrupts_a_running_weaker_one() {
    motor.accompany(Sound.BODY_IMPACT, new Moment(0));

    assertThat(motor.accompany(Sound.HEADSHOT, new Moment(0))).contains(Vibration.HEADSHOT);
    assertThat(motor.accompany(Sound.BODY_IMPACT, new Moment(100))).isEmpty();
  }

  @Test
  void a_switched_off_motor_stays_still_until_switched_on() {
    motor.switchTo(false);
    assertThat(motor.accompany(Sound.PLAYER_DEATH, new Moment(0))).isEmpty();

    motor.switchTo(true);
    assertThat(motor.accompany(Sound.PLAYER_DEATH, new Moment(0))).contains(Vibration.DEATH);
  }
}
