package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class AimAssistTest {

  private static final Position PLAYER = new Position(1.5, 0.5);
  private static final Position TWO_METERS_AHEAD = new Position(1.5, 2.5);
  private static final Position BELOW_ONE_METER_AHEAD = new Position(1.5, 1.3);
  private static final Position TWO_METERS_TO_THE_RIGHT = new Position(3.5, 0.5);
  private static final List<Enemy> ZOMBIE_AHEAD = List.of(zombieAt(TWO_METERS_AHEAD));
  private static final double HEAD_EDGE_AT_TWO_METERS = Math.toDegrees(Math.atan2(0.07, 2));
  private static final List<Enemy> ZOMBIE_FIVE_METERS_AHEAD =
      List.of(zombieAt(new Position(1.5, 5.5)));
  private static final double BODY_EDGE_AT_FIVE_METERS = Math.toDegrees(Math.atan2(0.3, 5));
  private static final double HEAD_EDGE_AT_FIVE_METERS = Math.toDegrees(Math.atan2(0.07, 5));
  private static final Angle STRAIGHT_AHEAD = new Angle(0);
  private static final Angle AWAY = new Angle(180);

  private final AimAssist assist = new AimAssist();

  @Test
  void aiming_at_the_head_of_a_zombie_two_meters_ahead_with_the_pistol_sounds_on() {
    assist.settle(AWAY, PLAYER, WeaponKind.PISTOL, ZOMBIE_AHEAD);

    assertThat(follow(STRAIGHT_AHEAD, WeaponKind.PISTOL, ZOMBIE_AHEAD))
        .containsExactly(Sound.AIM_HIT_ON, Sound.AIM_CRITICAL_ON);
  }

  @Test
  void turning_onto_the_body_sounds_hit_on_and_further_onto_the_head_critical_on() {
    assist.settle(AWAY, PLAYER, WeaponKind.PISTOL, ZOMBIE_FIVE_METERS_AHEAD);

    assertThat(
            follow(
                new Angle(BODY_EDGE_AT_FIVE_METERS - 0.1),
                WeaponKind.PISTOL,
                ZOMBIE_FIVE_METERS_AHEAD))
        .containsExactly(Sound.AIM_HIT_ON);
    assertThat(
            follow(
                new Angle(HEAD_EDGE_AT_FIVE_METERS - 0.1),
                WeaponKind.PISTOL,
                ZOMBIE_FIVE_METERS_AHEAD))
        .containsExactly(Sound.AIM_CRITICAL_ON);
  }

  @Test
  void turning_from_the_head_into_the_void_sounds_critical_off_before_hit_off() {
    assist.settle(STRAIGHT_AHEAD, PLAYER, WeaponKind.PISTOL, ZOMBIE_FIVE_METERS_AHEAD);

    assertThat(follow(AWAY, WeaponKind.PISTOL, ZOMBIE_FIVE_METERS_AHEAD))
        .containsExactly(Sound.AIM_CRITICAL_OFF, Sound.AIM_HIT_OFF);
  }

  @Test
  void turning_just_past_the_body_edge_keeps_the_hit_window() {
    assist.settle(
        new Angle(BODY_EDGE_AT_FIVE_METERS - 0.1),
        PLAYER,
        WeaponKind.PISTOL,
        ZOMBIE_FIVE_METERS_AHEAD);

    assertThat(
            follow(
                new Angle(BODY_EDGE_AT_FIVE_METERS + 0.29),
                WeaponKind.PISTOL,
                ZOMBIE_FIVE_METERS_AHEAD))
        .isEmpty();
    assertThat(
            follow(
                new Angle(BODY_EDGE_AT_FIVE_METERS + 0.31),
                WeaponKind.PISTOL,
                ZOMBIE_FIVE_METERS_AHEAD))
        .containsExactly(Sound.AIM_HIT_OFF);
  }

  @Test
  void staying_on_the_head_sounds_nothing_more() {
    assist.settle(AWAY, PLAYER, WeaponKind.PISTOL, ZOMBIE_AHEAD);
    follow(STRAIGHT_AHEAD, WeaponKind.PISTOL, ZOMBIE_AHEAD);

    assertThat(follow(new Angle(1), WeaponKind.PISTOL, ZOMBIE_AHEAD)).isEmpty();
  }

  @Test
  void turning_just_past_the_critical_edge_stays_quiet() {
    assist.settle(STRAIGHT_AHEAD, PLAYER, WeaponKind.PISTOL, ZOMBIE_AHEAD);

    assertThat(follow(new Angle(HEAD_EDGE_AT_TWO_METERS + 0.29), WeaponKind.PISTOL, ZOMBIE_AHEAD))
        .isEmpty();
  }

  @Test
  void turning_more_than_three_tenths_of_a_degree_past_the_head_sounds_critical_off() {
    assist.settle(STRAIGHT_AHEAD, PLAYER, WeaponKind.PISTOL, ZOMBIE_AHEAD);

    assertThat(follow(new Angle(HEAD_EDGE_AT_TWO_METERS + 0.31), WeaponKind.PISTOL, ZOMBIE_AHEAD))
        .containsExactly(Sound.AIM_CRITICAL_OFF);
  }

  @Test
  void coming_back_inside_the_allowance_does_not_sound_on_again() {
    assist.settle(STRAIGHT_AHEAD, PLAYER, WeaponKind.PISTOL, ZOMBIE_AHEAD);
    follow(new Angle(HEAD_EDGE_AT_TWO_METERS + 0.31), WeaponKind.PISTOL, ZOMBIE_AHEAD);

    assertThat(follow(new Angle(HEAD_EDGE_AT_TWO_METERS + 0.1), WeaponKind.PISTOL, ZOMBIE_AHEAD))
        .isEmpty();
    assertThat(follow(new Angle(HEAD_EDGE_AT_TWO_METERS - 0.1), WeaponKind.PISTOL, ZOMBIE_AHEAD))
        .containsExactly(Sound.AIM_CRITICAL_ON);
  }

  @Test
  void the_shotgun_finds_only_the_hit_window_at_two_meters() {
    assist.settle(AWAY, PLAYER, WeaponKind.SHOTGUN, ZOMBIE_AHEAD);

    assertThat(follow(STRAIGHT_AHEAD, WeaponKind.SHOTGUN, ZOMBIE_AHEAD))
        .containsExactly(Sound.AIM_HIT_ON);
  }

  @Test
  void the_shotgun_sounds_both_windows_on_below_one_meter() {
    List<Enemy> closeZombie = List.of(zombieAt(BELOW_ONE_METER_AHEAD));
    assist.settle(AWAY, PLAYER, WeaponKind.SHOTGUN, closeZombie);

    assertThat(follow(STRAIGHT_AHEAD, WeaponKind.SHOTGUN, closeZombie))
        .containsExactly(Sound.AIM_HIT_ON, Sound.AIM_CRITICAL_ON);
  }

  @Test
  void one_of_several_zombies_in_the_window_is_enough() {
    List<Enemy> twoZombies = List.of(zombieAt(TWO_METERS_TO_THE_RIGHT), zombieAt(TWO_METERS_AHEAD));
    assist.settle(AWAY, PLAYER, WeaponKind.PISTOL, twoZombies);

    assertThat(follow(STRAIGHT_AHEAD, WeaponKind.PISTOL, twoZombies))
        .containsExactly(Sound.AIM_HIT_ON, Sound.AIM_CRITICAL_ON);
  }

  @Test
  void without_zombies_nothing_sounds() {
    assist.settle(AWAY, PLAYER, WeaponKind.PISTOL, List.of());

    assertThat(follow(STRAIGHT_AHEAD, WeaponKind.PISTOL, List.of())).isEmpty();
  }

  @Test
  void settling_takes_over_both_windows_without_a_sound() {
    assist.settle(STRAIGHT_AHEAD, PLAYER, WeaponKind.PISTOL, ZOMBIE_AHEAD);

    assertThat(follow(STRAIGHT_AHEAD, WeaponKind.PISTOL, ZOMBIE_AHEAD)).isEmpty();
    assertThat(follow(AWAY, WeaponKind.PISTOL, ZOMBIE_AHEAD))
        .containsExactly(Sound.AIM_CRITICAL_OFF, Sound.AIM_HIT_OFF);
  }

  @Test
  void a_circling_dog_is_critical_ahead_of_its_middle_not_at_it() {
    Dog dog = circlingDog();
    List<Enemy> dogAround = List.of(dog);
    double towardsDog = PLAYER.bearingTo(dog.position()).degrees();
    double headDegrees = Math.toDegrees(Math.atan2(-0.43, 3));
    assist.settle(AWAY, PLAYER, WeaponKind.PISTOL, dogAround);

    assertThat(follow(new Angle(towardsDog), WeaponKind.PISTOL, dogAround))
        .containsExactly(Sound.AIM_HIT_ON);
    assertThat(follow(new Angle(towardsDog + headDegrees), WeaponKind.PISTOL, dogAround))
        .containsExactly(Sound.AIM_CRITICAL_ON);
  }

  private static Dog circlingDog() {
    Dog dog =
        Dog.appear(new Position(1.5, 10), DogKind.arcade(), new Moment(0), new FixedRandomness(0));
    for (long millis = 10; dog.phase() != DogPhase.CIRCLING; millis += 10) {
      dog.hunt(PLAYER, Arena.arcade(), new Moment(millis));
    }
    return dog;
  }

  private List<Sound> follow(Angle aim, WeaponKind weapon, List<Enemy> enemies) {
    return assist.follow(aim, PLAYER, weapon, enemies);
  }

  private static Enemy zombieAt(Position spot) {
    return Zombie.appear(spot, ZombieKind.tutorial(), new Moment(0), new FixedRandomness(0));
  }
}
