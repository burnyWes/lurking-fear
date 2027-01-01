package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ZombieTest {

  private static final Position SPOT = new Position(1.5, 2.5);
  private static final Moment APPEARED = new Moment(10_000);
  private static final Position ARCADE_SPAWN = new Position(10, 19.5);
  private static final Position PLAYER = new Position(10, 10);
  private static final Damage PISTOL_DAMAGE = new Damage(1);
  private static final Damage SHOTGUN_DAMAGE = new Damage(3);
  private static final Position KNOCKED_TO = new Position(10, 19);
  private static final ZombieRevival ALWAYS_AFTER_TEN_SECONDS =
      new ZombieRevival(1.0, new Milliseconds(10_000), new Milliseconds(10_000), 2, 1, 4);

  private static final Position LEVEL_ONE_START = new Position(7.5, 9.5);
  private static final Position LEVEL_ONE_ZOMBIE = new Position(0.5, 0.5);
  private static final Position LEVEL_ONE_CORNER = new Position(8.5, 0.5);

  private final FixedRandomness randomness = new FixedRandomness(0);
  private final Zombie zombie =
      wokenUp(Zombie.appear(SPOT, ZombieKind.tutorial(), APPEARED, randomness));
  private final Arena levelOne = Arena.storyLevelOne();

  @Test
  void survives_two_body_hits_and_dies_on_the_third() {
    zombie.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness);
    zombie.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness);
    assertThat(zombie.isDead()).isFalse();

    zombie.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness);
    assertThat(zombie.isDead()).isTrue();
  }

  @Test
  void survives_one_hit_less_than_its_rolled_life_points() {
    Zombie tough = Zombie.appear(SPOT, ZombieKind.arcade(), APPEARED, new FixedRandomness(0.25));
    for (int hit = 0; hit < 4; hit++) {
      tough.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness);
    }
    assertThat(tough.isDead()).isFalse();

    tough.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness);
    assertThat(tough.isDead()).isTrue();
  }

  @Test
  void dies_at_once_from_a_critical_hit_however_tough() {
    Zombie tough = Zombie.appear(SPOT, ZombieKind.arcade(), APPEARED, new FixedRandomness(0.9999));

    tough.take(ShotOutcome.CRITICAL, PISTOL_DAMAGE, APPEARED, randomness);

    assertThat(tough.isDead()).isTrue();
  }

  @Test
  void a_zombie_with_four_life_points_survives_one_shotgun_hit_and_dies_on_the_second() {
    Zombie tough = Zombie.appear(SPOT, ZombieKind.arcade(), APPEARED, new FixedRandomness(0));

    tough.take(ShotOutcome.HIT, SHOTGUN_DAMAGE, APPEARED, randomness);
    assertThat(tough.isDead()).isFalse();

    tough.take(ShotOutcome.HIT, SHOTGUN_DAMAGE, APPEARED, randomness);
    assertThat(tough.isDead()).isTrue();
  }

  @Test
  void the_tutorial_zombie_dies_from_one_shotgun_hit() {
    zombie.take(ShotOutcome.HIT, SHOTGUN_DAMAGE, APPEARED, randomness);

    assertThat(zombie.isDead()).isTrue();
  }

  @Test
  void a_critical_hit_kills_whatever_the_damage() {
    Zombie tough = Zombie.appear(SPOT, ZombieKind.arcade(), APPEARED, new FixedRandomness(0.9999));

    tough.take(ShotOutcome.CRITICAL, SHOTGUN_DAMAGE, APPEARED, randomness);

    assertThat(tough.isDead()).isTrue();
  }

  @Test
  void dies_at_once_from_a_critical_hit() {
    zombie.take(ShotOutcome.CRITICAL, PISTOL_DAMAGE, APPEARED, randomness);

    assertThat(zombie.isDead()).isTrue();
  }

  @Test
  void ignores_a_miss() {
    zombie.take(ShotOutcome.MISS, PISTOL_DAMAGE, APPEARED, randomness);
    zombie.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness);
    zombie.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness);

    assertThat(zombie.isDead()).isFalse();
  }

  @Test
  void cannot_be_shot_once_dead() {
    zombie.take(ShotOutcome.CRITICAL, PISTOL_DAMAGE, APPEARED, randomness);

    assertThatThrownBy(() -> zombie.take(ShotOutcome.HIT, PISTOL_DAMAGE, APPEARED, randomness))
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
    zombie.take(ShotOutcome.CRITICAL, PISTOL_DAMAGE, APPEARED, randomness);

    assertThat(zombie.soundsDue(APPEARED, randomness)).isEmpty();
  }

  @Test
  void walks_half_a_meter_per_second_towards_its_prey() {
    Zombie walker = arcadeZombie();

    walker.hunt(PLAYER, Arena.arcade(), after(2000));

    assertThat(walker.position()).isEqualTo(new Position(10, 18.5));
  }

  @Test
  void walks_evenly_however_often_it_is_moved() {
    Zombie walker = arcadeZombie();

    walker.hunt(PLAYER, Arena.arcade(), after(1000));
    walker.hunt(PLAYER, Arena.arcade(), after(2000));

    assertThat(walker.position()).isEqualTo(new Position(10, 18.5));
  }

  @Test
  void walks_straight_at_its_prey_from_an_angle() {
    Position corner = new Position(0.5, 0.5);
    Zombie walker = wokenUp(Zombie.appear(corner, ZombieKind.arcade(), APPEARED, randomness));
    double startDistance = corner.distanceTo(PLAYER).meters();

    walker.hunt(PLAYER, Arena.arcade(), after(4000));

    assertThat(walker.position().distanceTo(PLAYER).meters())
        .isCloseTo(startDistance - 2, within(1e-9));
    assertThat(walker.position().bearingTo(PLAYER).degrees())
        .isCloseTo(corner.bearingTo(PLAYER).degrees(), within(1e-9));
  }

  @Test
  void a_zombie_without_pace_stays_put_and_keeps_shuffling() {
    zombie.soundsDue(APPEARED, randomness);

    zombie.hunt(PLAYER, Arena.arcade(), after(800));

    assertThat(zombie.position()).isEqualTo(SPOT);
    assertThat(zombie.soundsDue(after(800), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, SPOT));
  }

  @Test
  void is_heard_where_it_has_walked_to() {
    Zombie walker = arcadeZombie();
    walker.soundsDue(APPEARED, randomness);

    walker.hunt(PLAYER, Arena.arcade(), after(2000));

    assertThat(walker.soundsDue(after(2000), randomness))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, new Position(10, 18.5)),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, new Position(10, 18.5)));
  }

  @Test
  void a_dead_zombie_stays_where_it_fell() {
    Zombie walker = arcadeZombie();
    walker.take(ShotOutcome.CRITICAL, PISTOL_DAMAGE, APPEARED, randomness);

    walker.hunt(PLAYER, Arena.arcade(), after(2000));

    assertThat(walker.position()).isEqualTo(ARCADE_SPAWN);
  }

  @Test
  void bites_once_it_reaches_its_prey() {
    Zombie walker = arcadeZombie();

    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(17_999))).isEmpty();
    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(18_000)))
        .contains(new Bite(new Position(10, 10.5)));
  }

  @Test
  void waits_at_biting_reach_and_keeps_claiming_the_bite_until_it_recoils() {
    Zombie walker = arcadeZombie();
    walker.hunt(PLAYER, Arena.arcade(), after(18_000));

    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(19_000)))
        .contains(new Bite(new Position(10, 10.5)));
    assertThat(walker.position()).isEqualTo(new Position(10, 10.5));
  }

  @Test
  void recoils_three_meters_from_wherever_it_is_shoved() {
    Zombie walker = arcadeZombie();
    walker.hunt(PLAYER, Arena.arcade(), after(17_000));

    walker.shoveAwayFrom(PLAYER, Arena.arcade(), after(17_000));

    assertThat(walker.position()).isEqualTo(new Position(10, 14));
    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(18_999))).isEmpty();
    assertThat(walker.position()).isEqualTo(new Position(10, 14));
  }

  @Test
  void recoils_three_meters_after_the_bite() {
    Zombie walker = bitingZombie();

    assertThat(walker.position()).isEqualTo(new Position(10, 13.5));
  }

  @Test
  void rests_for_two_seconds_after_the_bite_moaning_but_not_shuffling() {
    Zombie walker = bitingZombie();

    assertThat(walker.soundsDue(after(18_000), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_MOAN_1, new Position(10, 13.5)));
    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(19_999))).isEmpty();
    assertThat(walker.position()).isEqualTo(new Position(10, 13.5));
    assertThat(walker.soundsDue(after(19_999), randomness)).isEmpty();
  }

  @Test
  void walks_on_and_shuffles_again_after_resting() {
    Zombie walker = bitingZombie();
    walker.soundsDue(after(18_000), randomness);

    walker.hunt(PLAYER, Arena.arcade(), after(20_000));
    assertThat(walker.soundsDue(after(20_000), randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, new Position(10, 13.5)));

    walker.hunt(PLAYER, Arena.arcade(), after(21_000));
    assertThat(walker.position()).isEqualTo(new Position(10, 13));
  }

  @Test
  void bites_again_after_resting_two_seconds_and_walking_six() {
    Zombie walker = bitingZombie();

    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(25_999))).isEmpty();
    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(26_000)))
        .contains(new Bite(new Position(10, 10.5)));
  }

  @Test
  void a_zombie_without_pace_never_bites() {
    Zombie nextToThePlayer =
        Zombie.appear(new Position(10, 10.5), ZombieKind.tutorial(), APPEARED, randomness);

    assertThat(nextToThePlayer.hunt(PLAYER, Arena.arcade(), after(60_000))).isEmpty();
  }

  @Test
  void a_dead_zombie_does_not_bite() {
    Zombie walker = arcadeZombie();
    walker.take(ShotOutcome.CRITICAL, PISTOL_DAMAGE, APPEARED, randomness);

    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(60_000))).isEmpty();
  }

  @Test
  void staggers_to_where_it_was_knocked() {
    Zombie walker = arcadeZombie();

    walker.stagger(KNOCKED_TO, after(1000));

    assertThat(walker.position()).isEqualTo(KNOCKED_TO);
  }

  @Test
  void staggers_for_one_second_moaning_but_neither_walking_nor_shuffling() {
    Zombie walker = arcadeZombie();
    walker.hunt(PLAYER, Arena.arcade(), after(1000));

    walker.stagger(KNOCKED_TO, after(1000));

    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(1999))).isEmpty();
    assertThat(walker.position()).isEqualTo(KNOCKED_TO);
    assertThat(walker.soundsDue(after(1999), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_MOAN_1, KNOCKED_TO));
  }

  @Test
  void walks_on_and_shuffles_again_after_staggering() {
    Zombie walker = arcadeZombie();
    walker.soundsDue(APPEARED, randomness);
    walker.stagger(KNOCKED_TO, after(1000));

    walker.hunt(PLAYER, Arena.arcade(), after(3000));

    assertThat(walker.position()).isEqualTo(new Position(10, 18.5));
    assertThat(walker.soundsDue(after(3000), randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, new Position(10, 18.5)));
  }

  @Test
  void staggering_does_not_cut_short_the_rest_after_a_bite() {
    Zombie walker = bitingZombie();

    walker.stagger(new Position(10, 15), after(18_500));

    assertThat(walker.hunt(PLAYER, Arena.arcade(), after(19_999))).isEmpty();
    assertThat(walker.position()).isEqualTo(new Position(10, 15));
    walker.hunt(PLAYER, Arena.arcade(), after(21_000));
    assertThat(walker.position()).isEqualTo(new Position(10, 14.5));
  }

  @Test
  void a_zombie_without_pace_is_not_knocked_back() {
    zombie.stagger(new Position(1.5, 4), after(1000));

    assertThat(zombie.position()).isEqualTo(SPOT);
  }

  @Test
  void a_zombie_without_pace_does_not_recoil() {
    zombie.shoveAwayFrom(new Position(1.5, 0.5), Arena.arcade(), after(1000));

    assertThat(zombie.position()).isEqualTo(SPOT);
  }

  @Test
  void a_zombie_without_pace_still_stops_shuffling_while_staggering() {
    zombie.soundsDue(APPEARED, randomness);

    zombie.stagger(new Position(1.5, 4), after(0));

    assertThat(zombie.soundsDue(after(999), randomness)).isEmpty();
    assertThat(zombie.soundsDue(after(1000), randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, SPOT));
  }

  private Zombie bitingZombie() {
    Zombie walker = arcadeZombie();
    Optional<Bite> bite = walker.hunt(PLAYER, Arena.arcade(), after(18_000));
    assertThat(bite).isPresent();
    walker.shoveAwayFrom(PLAYER, Arena.arcade(), after(18_000));
    return walker;
  }

  private Zombie arcadeZombie() {
    return wokenUp(Zombie.appear(ARCADE_SPAWN, ZombieKind.arcade(), APPEARED, randomness));
  }

  private static Zombie wokenUp(Zombie sleeper) {
    sleeper.hunt(PLAYER, Arena.arcade(), APPEARED);
    return sleeper;
  }

  private Zombie levelOneZombie() {
    return Zombie.appear(LEVEL_ONE_ZOMBIE, ZombieKind.arcade(), APPEARED, randomness);
  }

  @Test
  void a_sleeping_zombie_stands_still_and_moans_without_shuffling() {
    Zombie sleeper = levelOneZombie();

    sleeper.hunt(LEVEL_ONE_START, levelOne, APPEARED);
    sleeper.hunt(LEVEL_ONE_START, levelOne, after(5000));

    assertThat(sleeper.position()).isEqualTo(LEVEL_ONE_ZOMBIE);
    assertThat(sleeper.soundsDue(after(5000), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_MOAN_1, LEVEL_ONE_ZOMBIE));
  }

  @Test
  void wakes_up_once_it_sees_its_prey_and_stays_awake() {
    Zombie sleeper = levelOneZombie();
    sleeper.hunt(LEVEL_ONE_START, levelOne, APPEARED);

    sleeper.hunt(LEVEL_ONE_CORNER, levelOne, after(1000));
    sleeper.hunt(LEVEL_ONE_START, levelOne, after(3000));

    assertThat(sleeper.position()).isEqualTo(new Position(1.5, 0.5));
    assertThat(sleeper.soundsDue(after(3000), randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, new Position(1.5, 0.5)));
  }

  @Test
  void an_awake_zombie_walks_around_the_corner_and_bites() {
    Zombie walker = levelOneZombie();
    Position prey = new Position(8.5, 2.5);
    walker.hunt(LEVEL_ONE_CORNER, levelOne, APPEARED);

    Optional<Bite> bite = Optional.empty();
    long millis = 0;
    while (bite.isEmpty() && millis < 30_000) {
      millis += 100;
      bite = walker.hunt(prey, levelOne, after(millis));
      Position spot = walker.position();
      assertThat(
              levelOne.contains(
                  new Tile(
                      (int) Math.floor(spot.rightMeters()), (int) Math.floor(spot.aheadMeters()))))
          .isTrue();
    }

    assertThat(bite).isPresent();
    assertThat(bite.get().spot().distanceTo(prey).meters()).isCloseTo(0.5, within(1e-9));
    assertThat(millis).isBetween(15_000L, 20_000L);
  }

  @Test
  void a_shove_in_the_corridor_slides_along_the_wall() {
    Zombie walker =
        wokenUp(Zombie.appear(new Position(8.5, 3.5), ZombieKind.arcade(), APPEARED, randomness));

    Stride recoil = walker.shoveAwayFrom(new Position(8.3, 5.5), levelOne, after(1000));

    assertThat(walker.position()).isEqualTo(recoil.reached());
    assertThat(walker.position().rightMeters()).isCloseTo(8.7, within(1e-9));
    assertThat(walker.position().aheadMeters()).isLessThan(0.6);
    assertThat(recoil.blocked()).isTrue();
  }

  private static Moment after(long millis) {
    return APPEARED.plus(new Milliseconds(millis));
  }

  @Test
  void without_revival_a_zombie_out_of_life_points_is_down_and_dead() {
    Zombie walker = arcadeZombie();

    downedAt(walker, after(1000));

    assertThat(walker.isDown()).isTrue();
    assertThat(walker.isDead()).isTrue();
  }

  @Test
  void a_zombie_able_to_rise_lies_down_without_being_dead_after_a_body_shot() {
    Zombie riser = risingZombie();

    downedAt(riser, after(1000));

    assertThat(riser.isDown()).isTrue();
    assertThat(riser.isDead()).isFalse();
  }

  @Test
  void a_critical_shot_kills_a_zombie_for_good_even_if_it_could_rise() {
    Zombie riser = risingZombie();

    riser.take(ShotOutcome.CRITICAL, PISTOL_DAMAGE, after(1000), randomness);

    assertThat(riser.isDead()).isTrue();
  }

  @Test
  void a_lying_zombie_neither_moves_nor_bites_nor_makes_a_sound() {
    Zombie riser = risingZombie();
    downedAt(riser, after(1000));

    assertThat(riser.hunt(PLAYER, Arena.arcade(), after(10_999))).isEmpty();
    assertThat(riser.position()).isEqualTo(ARCADE_SPAWN);
    assertThat(riser.soundsDue(after(10_999), randomness)).isEmpty();
  }

  @Test
  void rises_with_its_rising_sound_and_moans_three_quarters_of_a_second_later() {
    Zombie riser = risingZombie();
    downedAt(riser, after(1000));

    assertThat(riser.soundsDue(after(11_000), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_RISE, ARCADE_SPAWN));
    assertThat(riser.isDown()).isFalse();
    assertThat(riser.soundsDue(after(11_749), randomness)).isEmpty();
    assertThat(riser.soundsDue(after(11_750), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN));
  }

  @Test
  void stands_still_for_two_seconds_after_rising_and_then_hunts_shuffling() {
    Zombie riser = risingZombie();
    downedAt(riser, after(1000));
    riser.hunt(PLAYER, Arena.arcade(), after(11_000));
    riser.soundsDue(after(11_000), randomness);
    riser.soundsDue(after(12_000), randomness);

    assertThat(riser.hunt(PLAYER, Arena.arcade(), after(12_999))).isEmpty();
    assertThat(riser.position()).isEqualTo(ARCADE_SPAWN);
    assertThat(riser.soundsDue(after(12_999), randomness)).isEmpty();

    assertThat(riser.soundsDue(after(13_000), randomness))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.ZOMBIE_SHUFFLE_1);
    riser.hunt(PLAYER, Arena.arcade(), after(14_000));
    assertThat(riser.position()).isEqualTo(new Position(10, 19));
  }

  @Test
  void a_risen_zombie_hunts_its_prey_even_out_of_sight() {
    Zombie sleeper =
        Zombie.appear(
            LEVEL_ONE_ZOMBIE,
            ZombieKind.arcade().withRevival(ALWAYS_AFTER_TEN_SECONDS),
            APPEARED,
            randomness);
    downedAt(sleeper, after(0));

    sleeper.hunt(LEVEL_ONE_START, levelOne, after(10_000));
    sleeper.hunt(LEVEL_ONE_START, levelOne, after(14_000));

    assertThat(sleeper.position()).isNotEqualTo(LEVEL_ONE_ZOMBIE);
  }

  @Test
  void rises_with_the_life_points_rolled_when_it_fell() {
    Zombie riser = risingZombie();
    randomness.settleOn(0.9999);
    downedAt(riser, after(1000));
    riser.hunt(PLAYER, Arena.arcade(), after(11_000));

    for (int hit = 0; hit < 3; hit++) {
      riser.take(ShotOutcome.HIT, PISTOL_DAMAGE, after(11_000), randomness);
    }
    assertThat(riser.isDown()).isFalse();

    riser.take(ShotOutcome.HIT, PISTOL_DAMAGE, after(11_000), randomness);
    assertThat(riser.isDown()).isTrue();
  }

  @Test
  void a_risen_zombie_may_fall_after_a_single_pistol_hit() {
    Zombie riser = risingZombie();
    downedAt(riser, after(1000));
    riser.hunt(PLAYER, Arena.arcade(), after(11_000));

    riser.take(ShotOutcome.HIT, PISTOL_DAMAGE, after(11_000), randomness);

    assertThat(riser.isDown()).isTrue();
  }

  @Test
  void stays_down_for_good_after_rising_twice() {
    Zombie riser = risingZombie();
    downedAt(riser, after(1000));
    riser.hunt(PLAYER, Arena.arcade(), after(11_000));
    riser.take(ShotOutcome.HIT, PISTOL_DAMAGE, after(11_000), randomness);
    assertThat(riser.isDead()).isFalse();
    riser.hunt(PLAYER, Arena.arcade(), after(21_000));

    riser.take(ShotOutcome.HIT, PISTOL_DAMAGE, after(21_000), randomness);

    assertThat(riser.isDead()).isTrue();
    assertThat(riser.hunt(PLAYER, Arena.arcade(), after(60_000))).isEmpty();
    assertThat(riser.soundsDue(after(60_000), randomness)).isEmpty();
  }

  @Test
  void cannot_be_shot_while_lying() {
    Zombie riser = risingZombie();
    downedAt(riser, after(1000));

    assertThatThrownBy(() -> riser.take(ShotOutcome.HIT, PISTOL_DAMAGE, after(2000), randomness))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void a_lying_zombie_is_neither_shoved_nor_staggered() {
    Zombie riser = risingZombie();
    downedAt(riser, after(1000));

    riser.shoveAwayFrom(new Position(10, 18), Arena.arcade(), after(2000));
    riser.stagger(KNOCKED_TO, after(2000));

    assertThat(riser.position()).isEqualTo(ARCADE_SPAWN);
    assertThat(riser.soundsDue(after(11_000), randomness))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_RISE, ARCADE_SPAWN));
  }

  private Zombie risingZombie() {
    return wokenUp(
        Zombie.appear(
            ARCADE_SPAWN,
            ZombieKind.arcade().withRevival(ALWAYS_AFTER_TEN_SECONDS),
            APPEARED,
            randomness));
  }

  private void downedAt(Zombie target, Moment when) {
    while (!target.isDown()) {
      target.take(ShotOutcome.HIT, SHOTGUN_DAMAGE, when, randomness);
    }
  }

  @Test
  void a_zombie_behind_a_small_obstacle_wakes_up_walks_around_it_and_bites() {
    Arena crate = Arena.drawn(List.of("000", "0s0", "000"));
    Position prey = new Position(1.5, 0.5);
    Zombie walker =
        Zombie.appear(new Position(1.5, 2.5), ZombieKind.arcade(), APPEARED, randomness);

    Optional<Bite> bite = Optional.empty();
    long millis = 0;
    while (bite.isEmpty() && millis < 20_000) {
      millis += 100;
      bite = walker.hunt(prey, crate, after(millis));
      Position spot = walker.position();
      assertThat(
              crate.contains(
                  new Tile(
                      (int) Math.floor(spot.rightMeters()), (int) Math.floor(spot.aheadMeters()))))
          .as("on the floor at " + spot)
          .isTrue();
    }

    assertThat(bite).isPresent();
  }

  @Test
  void a_zombie_behind_a_medium_obstacle_sleeps_on() {
    Arena shelf = Arena.drawn(List.of("000", "0m0", "000"));
    Position behindTheShelf = new Position(1.5, 2.5);
    Zombie sleeper = Zombie.appear(behindTheShelf, ZombieKind.arcade(), APPEARED, randomness);

    sleeper.hunt(new Position(1.5, 0.5), shelf, APPEARED);
    sleeper.hunt(new Position(1.5, 0.5), shelf, after(5000));

    assertThat(sleeper.position()).isEqualTo(behindTheShelf);
  }
}
