package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class ZombieTest {

  private static final Position SPOT = new Position(1.5, 2.5);
  private static final Moment APPEARED = new Moment(10_000);
  private static final Position ARCADE_SPAWN = new Position(10, 19.5);
  private static final Position PLAYER = new Position(10, 10);

  private final FixedRandomness randomness = new FixedRandomness(0);
  private final Zombie zombie = Zombie.appear(SPOT, ZombieKind.tutorial(), APPEARED, randomness);

  @Test
  void survives_two_body_hits_and_dies_on_the_third() {
    zombie.take(ShotOutcome.HIT);
    zombie.take(ShotOutcome.HIT);
    assertThat(zombie.isDead()).isFalse();

    zombie.take(ShotOutcome.HIT);
    assertThat(zombie.isDead()).isTrue();
  }

  @Test
  void survives_one_hit_less_than_its_rolled_life_points() {
    Zombie tough = Zombie.appear(SPOT, ZombieKind.arcade(), APPEARED, new FixedRandomness(0.25));
    for (int hit = 0; hit < 4; hit++) {
      tough.take(ShotOutcome.HIT);
    }
    assertThat(tough.isDead()).isFalse();

    tough.take(ShotOutcome.HIT);
    assertThat(tough.isDead()).isTrue();
  }

  @Test
  void dies_at_once_from_a_critical_hit_however_tough() {
    Zombie tough = Zombie.appear(SPOT, ZombieKind.arcade(), APPEARED, new FixedRandomness(0.9999));

    tough.take(ShotOutcome.CRITICAL);

    assertThat(tough.isDead()).isTrue();
  }

  @Test
  void dies_at_once_from_a_critical_hit() {
    zombie.take(ShotOutcome.CRITICAL);

    assertThat(zombie.isDead()).isTrue();
  }

  @Test
  void ignores_a_miss() {
    zombie.take(ShotOutcome.MISS);
    zombie.take(ShotOutcome.HIT);
    zombie.take(ShotOutcome.HIT);

    assertThat(zombie.isDead()).isFalse();
  }

  @Test
  void cannot_be_shot_once_dead() {
    zombie.take(ShotOutcome.CRITICAL);

    assertThatThrownBy(() -> zombie.take(ShotOutcome.HIT))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void moans_and_shuffles_from_its_spot_as_soon_as_it_appears() {
    assertThat(zombie.soundsDue(APPEARED, randomness))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, SPOT), SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, SPOT));
  }

  @Test
  void stays_quiet_until_the_next_sound_is_due() {
    zombie.soundsDue(APPEARED, randomness);

    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(799)), randomness)).isEmpty();
  }

  @Test
  void alternates_its_shuffling_steps_at_short_intervals() {
    zombie.soundsDue(APPEARED, randomness);

    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(800)), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, SPOT));
    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(1600)), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, SPOT));
  }

  @Test
  void varies_its_shuffling_rhythm_slightly() {
    randomness.settleOn(0.9999);
    zombie.soundsDue(APPEARED, randomness);

    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(1100)), randomness)).isEmpty();
    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(1200)), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, SPOT));
  }

  @Test
  void moans_again_after_two_to_five_seconds() {
    zombie.soundsDue(APPEARED, randomness);

    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(1999)), randomness))
        .doesNotContain(SoundCue.at(Sound.ZOMBIE_MOAN_1, SPOT));
    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(2000)), randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_1, SPOT));
  }

  @Test
  void waits_up_to_five_seconds_between_moans() {
    randomness.settleOn(0.9999);
    zombie.soundsDue(APPEARED, randomness);

    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(4990)), randomness))
        .doesNotContain(SoundCue.at(Sound.ZOMBIE_MOAN_4, SPOT));
    assertThat(zombie.soundsDue(APPEARED.plus(new Milliseconds(5000)), randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_4, SPOT));
  }

  @Test
  void picks_one_of_four_moans_at_random() {
    randomness.settleOn(0.6);

    assertThat(zombie.soundsDue(APPEARED, randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_3, SPOT));
  }

  @Test
  void falls_silent_when_dead() {
    zombie.take(ShotOutcome.CRITICAL);

    assertThat(zombie.soundsDue(APPEARED, randomness)).isEmpty();
  }

  @Test
  void walks_half_a_meter_per_second_towards_its_prey() {
    Zombie walker = arcadeZombie();

    walker.closeInOn(PLAYER, after(2000));

    assertThat(walker.position()).isEqualTo(new Position(10, 18.5));
  }

  @Test
  void walks_evenly_however_often_it_is_moved() {
    Zombie walker = arcadeZombie();

    walker.closeInOn(PLAYER, after(1000));
    walker.closeInOn(PLAYER, after(2000));

    assertThat(walker.position()).isEqualTo(new Position(10, 18.5));
  }

  @Test
  void comes_no_closer_than_biting_reach() {
    Zombie walker = arcadeZombie();

    walker.closeInOn(PLAYER, after(1_000_000));

    assertThat(walker.position()).isEqualTo(new Position(10, 10.5));
  }

  @Test
  void walks_straight_at_its_prey_from_an_angle() {
    Position corner = new Position(0.5, 0.5);
    Zombie walker = Zombie.appear(corner, ZombieKind.arcade(), APPEARED, randomness);
    double startDistance = corner.distanceTo(PLAYER).meters();

    walker.closeInOn(PLAYER, after(4000));

    assertThat(walker.position().distanceTo(PLAYER).meters())
        .isCloseTo(startDistance - 2, within(1e-9));
    assertThat(walker.position().bearingTo(PLAYER).degrees())
        .isCloseTo(corner.bearingTo(PLAYER).degrees(), within(1e-9));
  }

  @Test
  void a_zombie_without_pace_stays_put_and_keeps_shuffling() {
    zombie.soundsDue(APPEARED, randomness);

    zombie.closeInOn(PLAYER, after(800));

    assertThat(zombie.position()).isEqualTo(SPOT);
    assertThat(zombie.soundsDue(after(800), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, SPOT));
  }

  @Test
  void is_heard_where_it_has_walked_to() {
    Zombie walker = arcadeZombie();
    walker.soundsDue(APPEARED, randomness);

    walker.closeInOn(PLAYER, after(2000));

    assertThat(walker.soundsDue(after(2000), randomness))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, new Position(10, 18.5)),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, new Position(10, 18.5)));
  }

  @Test
  void a_dead_zombie_stays_where_it_fell() {
    Zombie walker = arcadeZombie();
    walker.take(ShotOutcome.CRITICAL);

    walker.closeInOn(PLAYER, after(2000));

    assertThat(walker.position()).isEqualTo(ARCADE_SPAWN);
  }

  private Zombie arcadeZombie() {
    return Zombie.appear(ARCADE_SPAWN, ZombieKind.arcade(), APPEARED, randomness);
  }

  private static Moment after(long millis) {
    return APPEARED.plus(new Milliseconds(millis));
  }
}
