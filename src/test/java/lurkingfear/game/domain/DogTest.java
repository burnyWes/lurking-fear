package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.Optional;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

class DogTest {

  private static final Moment START = new Moment(0);
  private static final Position PLAYER = new Position(10, 10);
  private static final Position EDGE = new Position(10, 19.5);
  private static final Moment ORBIT_REACHED = new Moment(3250);
  private static final Milliseconds LEAP_TIME = new Milliseconds(600);
  private static final Milliseconds FRAME = new Milliseconds(10);
  private static final Milliseconds DAZE = new Milliseconds(2000);
  private static final Damage ONE_LIFE_POINT = new Damage(1);
  private static final double CIRCLING_SECONDS = 3 * Math.toRadians(100) / 2;

  private final FixedRandomness randomness = new FixedRandomness(0);
  private final Dog dog = Dog.appear(EDGE, DogKind.arcade(), START, randomness);
  private Moment now = START;

  @Test
  void barks_where_it_appears() {
    assertThat(dog.soundsDue(START, randomness))
        .startsWith(SoundCue.at(Sound.DOG_BARK, EDGE), SoundCue.at(Sound.DOG_PAWS_1, EDGE));
  }

  @Test
  void first_runs_straight_at_the_player_at_two_meters_per_second_until_its_orbit() {
    assertThat(dog.hunt(PLAYER, ORBIT_REACHED)).isEmpty();

    assertThat(dog.phase()).isEqualTo(DogPhase.CIRCLING);
    assertThat(dog.position().rightMeters()).isCloseTo(10, within(1e-9));
    assertThat(dog.position().aheadMeters()).isCloseTo(13, within(1e-9));
  }

  @Test
  void attacks_only_after_circling_and_leaps_from_two_meters_with_a_bark() {
    dog.soundsDue(START, randomness);
    huntUntil(phaseIs(DogPhase.APPROACHING));

    huntUntil(phaseIs(DogPhase.LEAPING));

    assertThat(dog.position().distanceTo(PLAYER).meters()).isCloseTo(2, within(1e-9));
    assertThat(PLAYER.bearingTo(dog.position()).degrees()).isCloseTo(-100, within(1e-6));
    assertThat(dog.soundsDue(now, randomness))
        .contains(SoundCue.at(Sound.DOG_BARK, dog.position()));
  }

  @Test
  void bites_half_a_meter_ahead_of_the_player_six_tenths_of_a_second_into_the_leap() {
    huntUntil(phaseIs(DogPhase.LEAPING));
    Moment leapStart = now;

    assertThat(dog.hunt(PLAYER, leapStart.plus(new Milliseconds(LEAP_TIME.value() - 1)))).isEmpty();
    Optional<Bite> bite = dog.hunt(PLAYER, leapStart.plus(LEAP_TIME));

    assertThat(bite).isPresent();
    assertThat(bite.orElseThrow().spot().distanceTo(PLAYER).meters()).isCloseTo(0.5, within(1e-9));
  }

  @Test
  void leaps_past_and_lands_two_meters_behind_the_player_ten_degrees_off_its_line() {
    huntUntil(phaseIs(DogPhase.RUNNING_OFF));

    assertThat(dog.position().distanceTo(PLAYER).meters()).isCloseTo(2, within(1e-9));
    assertThat(PLAYER.bearingTo(dog.position()).degrees()).isCloseTo(70, within(1e-6));
  }

  @Test
  void swerves_to_the_other_side_by_twenty_five_degrees_when_chance_says_so() {
    huntUntil(phaseIs(DogPhase.LEAPING));
    randomness.settleOn(0.99999);

    huntUntil(phaseIs(DogPhase.RUNNING_OFF));

    assertThat(PLAYER.bearingTo(dog.position()).degrees()).isCloseTo(105, within(1e-3));
  }

  @Test
  void runs_off_to_its_orbit_and_circles_a_hundred_degrees_before_attacking_again() {
    huntUntil(phaseIs(DogPhase.RUNNING_OFF));
    huntUntil(phaseIs(DogPhase.CIRCLING));
    Moment circlingSince = now;
    double bearingAtStart = PLAYER.bearingTo(dog.position()).degrees();

    assertThat(dog.position().distanceTo(PLAYER).meters()).isCloseTo(3, within(1e-6));
    huntUntil(phaseIs(DogPhase.APPROACHING));

    double secondsCircled = now.since(circlingSince).value() / 1000.0;
    assertThat(secondsCircled).isCloseTo(CIRCLING_SECONDS, within(0.011));
    assertThat(dog.position().distanceTo(PLAYER).meters()).isCloseTo(3, within(1e-6));
    double bearingAtEnd = PLAYER.bearingTo(dog.position()).degrees();
    assertThat(new Angle(bearingAtStart - bearingAtEnd).degrees()).isCloseTo(100, within(1e-6));
  }

  @Test
  void a_leap_shot_throws_it_back_three_meters_by_pistol_and_five_by_shotgun() {
    huntUntil(phaseIs(DogPhase.LEAPING));

    assertThat(dog.knockbackFrom(WeaponKind.PISTOL)).isEqualTo(new Distance(3));
    assertThat(dog.knockbackFrom(WeaponKind.SHOTGUN)).isEqualTo(new Distance(5));
  }

  @Test
  void outside_the_leap_it_is_thrown_back_like_a_zombie() {
    assertThat(dog.knockbackFrom(WeaponKind.PISTOL)).isEqualTo(WeaponKind.PISTOL.knockback());
    assertThat(dog.knockbackFrom(WeaponKind.SHOTGUN)).isEqualTo(WeaponKind.SHOTGUN.knockback());
  }

  @Test
  void stays_dazed_and_silent_for_two_seconds_after_being_thrown_back() {
    dog.soundsDue(START, randomness);
    huntUntil(phaseIs(DogPhase.LEAPING));
    dog.soundsDue(now, randomness);
    Position thrownTo = dog.position().awayFrom(PLAYER, new Distance(3));

    dog.stagger(thrownTo, now);
    Moment dazeEnd = now.plus(DAZE);
    Moment stillDazed = now.plus(new Milliseconds(DAZE.value() - 1));

    assertThat(dog.hunt(PLAYER, stillDazed)).isEmpty();
    assertThat(dog.phase()).isEqualTo(DogPhase.DAZED);
    assertThat(dog.position()).isEqualTo(thrownTo);
    assertThat(dog.soundsDue(stillDazed, randomness)).isEmpty();

    dog.hunt(PLAYER, dazeEnd);
    assertThat(dog.phase()).isEqualTo(DogPhase.REACHING_ORBIT);
  }

  @Test
  void a_dog_dazed_on_its_way_to_the_first_orbit_heads_for_it_again() {
    dog.hunt(PLAYER, new Moment(1000));

    dog.stagger(dog.position(), new Moment(1000));
    dog.hunt(PLAYER, new Moment(1000).plus(DAZE));

    assertThat(dog.phase()).isEqualTo(DogPhase.REACHING_ORBIT);
  }

  @Test
  void a_dog_dazed_on_its_approach_approaches_again() {
    huntUntil(phaseIs(DogPhase.APPROACHING));

    dog.stagger(dog.position(), now);
    dog.hunt(PLAYER, now.plus(DAZE));

    assertThat(dog.phase()).isEqualTo(DogPhase.APPROACHING);
  }

  @Test
  void looks_narrow_with_its_head_in_the_middle_when_running_at_the_player() {
    dog.hunt(PLAYER, new Moment(1000));

    Silhouette seen = dog.silhouetteSeenFrom(PLAYER);

    assertThat(seen.body().leftMeters()).isCloseTo(-0.2, within(1e-9));
    assertThat(seen.body().rightMeters()).isCloseTo(0.2, within(1e-9));
    assertThat(seen.head()).isPresent();
    assertThat(seen.head().orElseThrow().leftMeters()).isCloseTo(-0.07, within(1e-9));
    assertThat(seen.head().orElseThrow().rightMeters()).isCloseTo(0.07, within(1e-9));
  }

  @Test
  void shows_its_whole_flank_with_the_head_ahead_when_circling() {
    huntUntil(phaseIs(DogPhase.CIRCLING));

    Silhouette seen = dog.silhouetteSeenFrom(PLAYER);

    assertThat(seen.body().leftMeters()).isCloseTo(-0.5, within(1e-6));
    assertThat(seen.body().rightMeters()).isCloseTo(0.5, within(1e-6));
    assertThat(seen.head().orElseThrow().leftMeters()).isCloseTo(-0.5, within(1e-6));
    assertThat(seen.head().orElseThrow().rightMeters()).isCloseTo(-0.36, within(1e-6));
  }

  @Test
  void hides_its_head_when_running_away() {
    huntUntil(phaseIs(DogPhase.RUNNING_OFF));

    Silhouette seen = dog.silhouetteSeenFrom(PLAYER);

    assertThat(seen.head()).isEmpty();
    assertThat(seen.body().rightMeters()).isLessThan(0.3);
  }

  @Test
  void growls_and_patters_only_while_running() {
    dog.soundsDue(START, randomness);
    huntUntil(phaseIs(DogPhase.LEAPING));

    assertThat(dog.soundsDue(now.plus(new Milliseconds(5000)), randomness))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.DOG_BARK);
  }

  @Test
  void patters_with_alternating_paws_and_growls_every_second_and_a_half_at_the_earliest() {
    dog.soundsDue(START, randomness);

    assertThat(dog.soundsDue(new Moment(250), randomness))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.DOG_PAWS_2);
    assertThat(dog.soundsDue(new Moment(1500), randomness))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.DOG_PAWS_1, Sound.DOG_GROWL_1);
  }

  @Test
  void the_arcade_dog_takes_three_to_five_pistol_hits() {
    Dog weakest = Dog.appear(EDGE, DogKind.arcade(), START, new FixedRandomness(0));
    Dog toughest = Dog.appear(EDGE, DogKind.arcade(), START, new FixedRandomness(0.99));

    hitTimes(weakest, 2);
    hitTimes(toughest, 4);
    assertThat(weakest.isDead()).isFalse();
    assertThat(toughest.isDead()).isFalse();

    hitTimes(weakest, 1);
    hitTimes(toughest, 1);
    assertThat(weakest.isDead()).isTrue();
    assertThat(toughest.isDead()).isTrue();
  }

  @Test
  void a_critical_hit_kills_at_once() {
    dog.take(ShotOutcome.CRITICAL, ONE_LIFE_POINT);

    assertThat(dog.isDead()).isTrue();
    assertThat(dog.soundsDue(START, randomness)).isEmpty();
    assertThatThrownBy(() -> dog.take(ShotOutcome.HIT, ONE_LIFE_POINT))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void yelps_when_hurt_and_falls_with_its_own_sounds() {
    assertThat(dog.kind()).isEqualTo(EnemyKind.DOG);
    assertThat(dog.painSound()).contains(Sound.DOG_YELP);
    assertThat(dog.deathSound()).isEqualTo(Sound.DOG_DEATH);
    assertThat(dog.fallSound()).isEqualTo(Sound.DOG_FALL);
    assertThat(dog.shoveSound()).isEmpty();
  }

  @Test
  void rejects_a_dog_that_stands_still_or_cannot_be_hit() {
    assertThatThrownBy(() -> new DogKind(new Speed(0), 3, 5))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new DogKind(new Speed(2), 0, 5))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new DogKind(new Speed(2), 3, 2))
        .isInstanceOf(IllegalArgumentException.class);
  }

  private void huntUntil(Predicate<Dog> reached) {
    for (int frame = 0; frame < 5000; frame++) {
      now = now.plus(FRAME);
      dog.hunt(PLAYER, now);
      if (reached.test(dog)) {
        return;
      }
    }
    throw new AssertionError("the dog never got there");
  }

  private static Predicate<Dog> phaseIs(DogPhase phase) {
    return dog -> dog.phase() == phase;
  }

  private static void hitTimes(Dog dog, int hits) {
    for (int hit = 0; hit < hits; hit++) {
      dog.take(ShotOutcome.HIT, ONE_LIFE_POINT);
    }
  }
}
