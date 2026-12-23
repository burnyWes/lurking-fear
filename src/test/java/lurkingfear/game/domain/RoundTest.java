package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.List;
import org.junit.jupiter.api.Test;

class RoundTest {

  private static final Moment START = new Moment(0);
  private static final Position ZOMBIE_SPOT = new Position(1.5, 2.5);
  private static final Angle STRAIGHT_AHEAD = new Angle(0);
  private static final Angle BODY_ONLY = new Angle(5);
  private static final Angle FAR_OFF = new Angle(30);
  private static final Angle BACKWARDS = new Angle(180);
  private static final Position FRONT_WALL_CENTER = new Position(1.5, 3.0);
  private static final Position FRONT_WALL_RIGHT_OF_ZOMBIE = new Position(2.943, 3.0);
  private static final Position BACK_WALL_BEHIND_PLAYER = new Position(1.5, 0.0);
  private static final Milliseconds RESPAWN_DELAY = new Milliseconds(5000);
  private static final Milliseconds FLIGHT_TIME = new Milliseconds(100);
  private static final Position ARCADE_PLAYER = new Position(10, 10);
  private static final Position ARCADE_SPAWN = new Position(10, 19.5);
  private static final Moment ARCADE_FLIGHT_END = new Moment(475);
  private static final Position BITE_SPOT = new Position(10, 10.5);
  private static final Position RECOILED = new Position(10, 13.5);
  private static final Moment FIRST_BITE = new Moment(18_000);
  private static final Moment SECOND_BITE = new Moment(26_000);
  private static final Moment THIRD_BITE = new Moment(34_000);
  private static final Moment SHOTGUN_READY = new Moment(500);
  private static final Milliseconds SHOTGUN_PUMP = new Milliseconds(3300);
  private static final Moment POINT_BLANK_APPROACH = new Moment(17_200);

  private final Round round = Round.tutorial(START, new FixedRandomness(0));
  private Moment latest = new Moment(1500);

  @Test
  void player_stands_on_the_bottom_middle_tile() {
    assertThat(round.playerPosition()).isEqualTo(new Position(1.5, 0.5));
  }

  @Test
  void zombie_makes_itself_heard_from_the_top_middle_tile() {
    assertThat(round.advance(START))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void pulling_the_trigger_is_heard_only_as_the_shot() {
    assertThat(round.shoot(STRAIGHT_AHEAD, START))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
  }

  @Test
  void a_well_aimed_shot_is_a_lethal_headshot() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.advance(START.plus(FLIGHT_TIME)))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void the_impact_is_heard_once_the_bullet_has_flown_two_meters() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.advance(START.plus(new Milliseconds(99)))).isEmpty();
    assertThat(round.advance(START.plus(FLIGHT_TIME))).contains(impact(Sound.HEADSHOT));
  }

  @Test
  void the_third_body_impact_kills() {
    round.advance(START);
    round.shoot(BODY_ONLY, new Moment(0));
    round.shoot(BODY_ONLY, new Moment(50));
    assertThat(round.advance(new Moment(100))).containsExactly(impact(Sound.BODY_IMPACT));

    round.shoot(BODY_ONLY, new Moment(100));
    assertThat(round.advance(new Moment(150))).containsExactly(impact(Sound.BODY_IMPACT));
    assertThat(round.advance(new Moment(200)))
        .containsExactly(impact(Sound.BODY_IMPACT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void a_miss_flies_on_and_hits_the_wall_behind_the_zombie() {
    round.advance(START);

    assertThat(round.shoot(FAR_OFF, START)).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
    assertThat(round.advance(START.plus(FLIGHT_TIME))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(145)), FRONT_WALL_RIGHT_OF_ZOMBIE);
  }

  @Test
  void a_shot_backwards_hits_the_wall_right_behind_the_player() {
    round.advance(START);
    round.shoot(BACKWARDS, START);

    assertThat(round.advance(new Moment(24))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(25)), BACK_WALL_BEHIND_PLAYER);
  }

  @Test
  void a_miss_is_judged_only_once() {
    round.advance(START);
    round.shoot(FAR_OFF, START);

    assertThat(round.advance(new Moment(100))).isEmpty();
    assertThat(round.advance(new Moment(110))).isEmpty();
    assertThat(round.advance(new Moment(130))).isEmpty();
    assertThat(round.advance(new Moment(144))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(145)), FRONT_WALL_RIGHT_OF_ZOMBIE);
    assertThat(round.advance(new Moment(200))).isEmpty();
  }

  @Test
  void a_miss_reaching_zombie_and_wall_in_one_frame_hits_the_wall_once() {
    round.advance(START);
    round.shoot(FAR_OFF, START);

    assertWallImpactAt(round.advance(new Moment(200)), FRONT_WALL_RIGHT_OF_ZOMBIE);
  }

  @Test
  void a_hit_does_not_reach_the_wall() {
    round.advance(START);
    round.shoot(BODY_ONLY, START);

    assertThat(round.advance(START.plus(FLIGHT_TIME))).containsExactly(impact(Sound.BODY_IMPACT));
    assertThat(round.advance(new Moment(400))).isEmpty();
  }

  @Test
  void bullets_still_flying_when_the_round_ends_never_hit_the_wall() {
    killZombies(4);
    Moment lastShot = latest.plus(RESPAWN_DELAY);
    round.advance(lastShot);
    round.shoot(FAR_OFF, lastShot);
    round.shoot(STRAIGHT_AHEAD, lastShot);

    assertThat(round.advance(lastShot.plus(FLIGHT_TIME)))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
    assertThat(round.isOver()).isTrue();
    assertThat(round.advance(lastShot.plus(new Milliseconds(145)))).isEmpty();
  }

  @Test
  void a_wall_impact_does_not_count_as_a_hit() {
    round.advance(START);
    round.shoot(FAR_OFF, START);
    assertWallImpactAt(round.advance(new Moment(145)), FRONT_WALL_RIGHT_OF_ZOMBIE);
    latest = new Moment(145);
    killZombies(5);

    assertThat(round.statistics())
        .isEqualTo(new RoundStatistics(RoundEnding.CLEARED, 5, new Milliseconds(25_645), 6, 5, 5));
  }

  @Test
  void a_bullet_arriving_after_the_lethal_impact_hits_nothing() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, new Moment(0));
    round.shoot(STRAIGHT_AHEAD, new Moment(50));

    assertThat(round.advance(new Moment(100)))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
    assertThat(round.advance(new Moment(150))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(175)), FRONT_WALL_CENTER);
  }

  @Test
  void a_new_zombie_appears_five_seconds_after_the_lethal_impact() {
    round.advance(START);
    Moment shot = new Moment(1000);
    round.shoot(STRAIGHT_AHEAD, shot);
    Moment death = shot.plus(FLIGHT_TIME);
    round.advance(death);

    assertThat(round.advance(death.plus(new Milliseconds(4999)))).isEmpty();
    assertThat(round.advance(death.plus(RESPAWN_DELAY)))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ZOMBIE_SPOT));
  }

  @Test
  void a_bullet_without_a_target_hits_the_wall() {
    round.advance(START);
    round.shoot(STRAIGHT_AHEAD, START);
    Moment death = START.plus(FLIGHT_TIME);
    round.advance(death);

    assertThat(round.shoot(STRAIGHT_AHEAD, new Moment(200)))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
    assertThat(round.advance(new Moment(324))).isEmpty();
    assertWallImpactAt(round.advance(new Moment(325)), FRONT_WALL_CENTER);
    round.advance(death.plus(RESPAWN_DELAY));
    assertThat(round.advance(death.plus(RESPAWN_DELAY).plus(FLIGHT_TIME))).isEmpty();
  }

  @Test
  void an_empty_magazine_only_clicks() {
    for (int round = 0; round < 15; round++) {
      this.round.shoot(FAR_OFF, START);
    }

    assertThat(round.shoot(FAR_OFF, START))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_EMPTY));
  }

  @Test
  void reloading_is_heard_and_silences_the_trigger() {
    round.shoot(FAR_OFF, START);

    assertThat(round.reload(START)).containsExactly(SoundCue.atListener(Sound.PISTOL_RELOAD));
    assertThat(round.shoot(FAR_OFF, START)).isEmpty();
    assertThat(round.reload(START)).isEmpty();
  }

  @Test
  void reloading_a_full_magazine_only_clicks() {
    assertThat(round.reload(START)).containsExactly(SoundCue.atListener(Sound.PISTOL_EMPTY));
  }

  @Test
  void is_over_after_five_kills() {
    killZombies(4);
    assertThat(round.isOver()).isFalse();

    killZombies(1);
    assertThat(round.isOver()).isTrue();
  }

  @Test
  void is_over_only_with_the_fifth_lethal_impact() {
    killZombies(4);
    Moment lastShot = latest.plus(RESPAWN_DELAY);
    round.advance(lastShot);
    round.shoot(STRAIGHT_AHEAD, lastShot);

    assertThat(round.isOver()).isFalse();
    assertThatThrownBy(round::statistics).isInstanceOf(IllegalStateException.class);

    round.advance(lastShot.plus(new Milliseconds(99)));
    assertThat(round.isOver()).isFalse();

    round.advance(lastShot.plus(FLIGHT_TIME));
    assertThat(round.isOver()).isTrue();
  }

  @Test
  void falls_silent_when_over() {
    killZombies(5);

    assertThat(round.advance(new Moment(60_000))).isEmpty();
    assertThatThrownBy(() -> round.shoot(STRAIGHT_AHEAD, new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> round.reload(new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void counts_shots_when_fired_and_hits_when_they_land() {
    round.shoot(FAR_OFF, new Moment(500));
    round.shoot(BODY_ONLY, new Moment(1000));
    round.advance(new Moment(1100));
    round.shoot(STRAIGHT_AHEAD, new Moment(1500));
    round.shoot(STRAIGHT_AHEAD, new Moment(1550));
    latest = new Moment(1650);
    round.advance(latest);
    round.reload(new Moment(2000));
    killZombies(4);

    assertThat(round.statistics())
        .isEqualTo(new RoundStatistics(RoundEnding.CLEARED, 5, new Milliseconds(22_050), 8, 6, 5));
  }

  @Test
  void has_no_statistics_before_it_is_over() {
    assertThatThrownBy(round::statistics).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void arcade_player_stands_in_the_middle_of_the_field() {
    assertThat(arcade().playerPosition()).isEqualTo(ARCADE_PLAYER);
  }

  @Test
  void arcade_zombie_makes_itself_heard_from_the_front_edge() {
    assertThat(arcade().advance(START))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void arcade_headshot_lands_once_the_bullet_has_flown_nine_and_a_half_meters() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.shoot(STRAIGHT_AHEAD, START);

    assertThat(arcade.advance(ARCADE_FLIGHT_END))
        .containsExactly(
            SoundCue.at(Sound.HEADSHOT, ARCADE_SPAWN),
            SoundCue.at(Sound.ZOMBIE_DEATH, ARCADE_SPAWN));
  }

  @Test
  void arcade_zombie_returns_three_seconds_after_death_at_the_earliest() {
    Round arcade = arcade();
    killArcadeZombie(arcade);

    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(2999)))).isEmpty();
    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(3000))))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void arcade_zombie_returns_up_to_six_seconds_after_death() {
    Round arcade = Round.arcade(START, new FixedRandomness(0.99));
    killArcadeZombie(arcade);

    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(5969)))).isEmpty();
    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(5970))))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void arcade_round_goes_on_however_many_zombies_fall() {
    Round arcade = arcade();
    Moment shot = START;
    for (int kill = 0; kill < 20; kill++) {
      arcade.advance(shot);
      arcade.shoot(STRAIGHT_AHEAD, shot);
      arcade.reload(shot);
      arcade.advance(shot.plus(new Milliseconds(475)));
      shot = shot.plus(new Milliseconds(10_000));
    }

    assertThat(arcade.isOver()).isFalse();
  }

  @Test
  void arcade_zombie_shuffles_closer_step_by_step() {
    Round arcade = arcade();
    arcade.advance(START);

    assertThat(arcade.advance(new Moment(2000)))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, new Position(10, 18.5)));
  }

  @Test
  void a_bullet_reaches_the_approaching_zombie_sooner() {
    Round arcade = arcade();
    arcade.advance(START);
    Moment shot = new Moment(4000);
    arcade.advance(shot);
    arcade.shoot(STRAIGHT_AHEAD, shot);

    assertThat(arcade.advance(shot.plus(new Milliseconds(374))))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.HEADSHOT);
    assertThat(arcade.advance(shot.plus(new Milliseconds(375))))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.HEADSHOT, Sound.ZOMBIE_DEATH);
  }

  @Test
  void the_tutorial_zombie_stays_on_its_tile() {
    round.advance(START);

    assertThat(round.advance(new Moment(10_000)))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, ZOMBIE_SPOT));
  }

  @Test
  void a_bite_is_heard_at_the_zombie_and_the_pain_in_the_head() {
    Round arcade = arcade();
    arcade.advance(START);

    assertThat(arcade.advance(FIRST_BITE))
        .startsWith(
            SoundCue.at(Sound.ZOMBIE_BITE, BITE_SPOT), SoundCue.atListener(Sound.PLAYER_HURT));
    assertThat(arcade.isOver()).isFalse();
  }

  @Test
  void the_second_bite_still_hurts() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.advance(FIRST_BITE);

    assertThat(arcade.advance(SECOND_BITE))
        .startsWith(
            SoundCue.at(Sound.ZOMBIE_BITE, BITE_SPOT), SoundCue.atListener(Sound.PLAYER_HURT));
    assertThat(arcade.isOver()).isFalse();
  }

  @Test
  void the_third_bite_kills_with_nothing_but_the_death_scream() {
    Round arcade = bittenToDeath();

    assertThat(arcade.isOver()).isTrue();
  }

  @Test
  void the_dead_player_survived_until_the_third_bite() {
    Round arcade = bittenToDeath();

    assertThat(arcade.statistics())
        .isEqualTo(
            new RoundStatistics(RoundEnding.PLAYER_KILLED, 0, new Milliseconds(34_000), 0, 0, 0));
  }

  @Test
  void the_statistics_wait_three_seconds_after_death() {
    Round arcade = bittenToDeath();

    assertThat(arcade.statisticsDue(new Moment(36_999))).isFalse();
    assertThat(arcade.statisticsDue(new Moment(37_000))).isTrue();
  }

  @Test
  void falls_silent_once_the_player_is_dead() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.advance(FIRST_BITE);
    arcade.advance(SECOND_BITE);
    Moment lastShot = new Moment(33_990);
    arcade.advance(lastShot);
    arcade.shoot(FAR_OFF, lastShot);

    assertThat(arcade.advance(THIRD_BITE)).containsExactly(SoundCue.atListener(Sound.PLAYER_DEATH));
    assertThat(arcade.advance(new Moment(40_000))).isEmpty();
  }

  @Test
  void a_zombie_shot_while_resting_counts_and_returns_later() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.advance(FIRST_BITE);
    arcade.shoot(STRAIGHT_AHEAD, FIRST_BITE);
    Moment death = FIRST_BITE.plus(new Milliseconds(175));

    assertThat(arcade.advance(death))
        .containsExactly(
            SoundCue.at(Sound.HEADSHOT, RECOILED), SoundCue.at(Sound.ZOMBIE_DEATH, RECOILED));
    assertThat(arcade.advance(death.plus(new Milliseconds(2999)))).isEmpty();
    assertThat(arcade.advance(death.plus(new Milliseconds(3000))))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void the_tutorial_is_cleared_and_sums_up_at_once() {
    killZombies(5);

    assertThat(round.statistics().ending()).isEqualTo(RoundEnding.CLEARED);
    assertThat(round.statisticsDue(latest)).isTrue();
  }

  @Test
  void reports_the_health_after_a_bite() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.advance(FIRST_BITE);

    assertThat(arcade.status(FIRST_BITE))
        .isEqualTo(
            new PlayerStatus(new WeaponStatus(WeaponKind.PISTOL, 15, false), new PlayerHealth(2)));
  }

  @Test
  void has_no_ending_while_it_runs() {
    assertThat(round.ending()).isEmpty();
  }

  @Test
  void ends_cleared_or_with_the_player_killed() {
    killZombies(5);

    assertThat(round.ending()).contains(RoundEnding.CLEARED);
    assertThat(bittenToDeath().ending()).contains(RoundEnding.PLAYER_KILLED);
  }

  @Test
  void statistics_are_not_due_while_the_round_runs() {
    assertThat(round.statisticsDue(new Moment(60_000))).isFalse();
  }

  @Test
  void every_round_starts_with_the_pistol_drawn() {
    assertThat(round.drawnWeapon()).isEqualTo(WeaponKind.PISTOL);
    assertThat(arcade().drawnWeapon()).isEqualTo(WeaponKind.PISTOL);
  }

  @Test
  void switching_weapons_is_heard_at_the_listener_and_draws_the_shotgun() {
    assertThat(round.switchWeapon(START)).containsExactly(SoundCue.atListener(Sound.WEAPON_SWITCH));
    assertThat(round.drawnWeapon()).isEqualTo(WeaponKind.SHOTGUN);
  }

  @Test
  void the_arcade_switches_weapons_as_well() {
    Round arcade = arcade();

    assertThat(arcade.switchWeapon(START))
        .containsExactly(SoundCue.atListener(Sound.WEAPON_SWITCH));
    assertThat(arcade.drawnWeapon()).isEqualTo(WeaponKind.SHOTGUN);
  }

  @Test
  void a_shot_during_the_switch_stays_silent() {
    round.switchWeapon(START);

    assertThat(round.shoot(STRAIGHT_AHEAD, new Moment(499))).isEmpty();
    assertThat(round.reload(new Moment(499))).isEmpty();
  }

  @Test
  void the_shotgun_is_heard_at_the_listener_and_stays_silent_while_pumping() {
    round.switchWeapon(START);

    assertThat(round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_SHOT));
    assertThat(round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY.plus(new Milliseconds(3299)))).isEmpty();
    assertThat(round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY.plus(SHOTGUN_PUMP)))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_SHOT));
  }

  @Test
  void one_shotgun_hit_kills_the_tutorial_zombie() {
    round.advance(START);
    round.switchWeapon(START);
    round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);

    assertThat(round.advance(SHOTGUN_READY.plus(FLIGHT_TIME)))
        .containsExactly(impact(Sound.BODY_IMPACT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void the_toughest_arcade_zombie_takes_two_shotgun_hits_and_shots_out_of_time_do_not_count() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.switchWeapon(START);
    arcade.shoot(STRAIGHT_AHEAD, new Moment(100));
    arcade.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);
    assertThat(arcade.advance(new Moment(975)))
        .contains(SoundCue.at(Sound.BODY_IMPACT, ARCADE_SPAWN))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_DEATH);

    arcade.shoot(STRAIGHT_AHEAD, new Moment(3000));
    Moment secondShot = SHOTGUN_READY.plus(SHOTGUN_PUMP);
    arcade.advance(secondShot);
    arcade.shoot(STRAIGHT_AHEAD, secondShot);
    Moment death = secondShot.plus(new Milliseconds(400));
    assertThat(arcade.advance(death))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.BODY_IMPACT, Sound.ZOMBIE_DEATH);

    biteToDeath(arcade, death.plus(new Milliseconds(3000)));
    assertThat(arcade.statistics().shotsFired()).isEqualTo(2);
    assertThat(arcade.statistics().hits()).isEqualTo(2);
    assertThat(arcade.statistics().headshots()).isZero();
  }

  @Test
  void the_shotgun_clicks_after_six_shots_and_reloads_with_its_own_sound() {
    round.switchWeapon(START);
    Moment shot = SHOTGUN_READY;
    for (int fired = 0; fired < 6; fired++) {
      round.shoot(FAR_OFF, shot);
      shot = shot.plus(SHOTGUN_PUMP);
    }

    assertThat(round.shoot(FAR_OFF, shot))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_EMPTY));
    assertThat(round.reload(shot)).containsExactly(SoundCue.atListener(Sound.SHOTGUN_RELOAD));
  }

  @Test
  void reloading_a_full_shotgun_only_clicks() {
    round.switchWeapon(START);

    assertThat(round.reload(SHOTGUN_READY))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_EMPTY));
  }

  @Test
  void switching_weapons_aborts_the_reload() {
    for (int fired = 0; fired < 15; fired++) {
      round.shoot(FAR_OFF, START);
    }
    round.reload(START);
    round.switchWeapon(new Moment(1000));
    round.switchWeapon(new Moment(2000));

    assertThat(round.shoot(FAR_OFF, new Moment(10_000)))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_EMPTY));
  }

  @Test
  void switching_weapons_after_the_round_is_refused() {
    killZombies(5);

    assertThatThrownBy(() -> round.switchWeapon(new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void a_shotgun_hit_closer_than_one_meter_kills_at_once_as_a_headshot() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.switchWeapon(START);
    arcade.advance(POINT_BLANK_APPROACH);
    arcade.shoot(STRAIGHT_AHEAD, POINT_BLANK_APPROACH);
    Moment death = POINT_BLANK_APPROACH.plus(new Milliseconds(50));

    assertThat(arcade.advance(death))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.HEADSHOT, Sound.ZOMBIE_DEATH);
    assertThat(arcade.advance(death.plus(new Milliseconds(1000)))).isEmpty();

    biteToDeath(arcade, death.plus(new Milliseconds(3000)));
    assertThat(arcade.statistics().headshots()).isEqualTo(1);
  }

  @Test
  void a_shotgun_hit_that_does_not_kill_never_reaches_the_wall() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.switchWeapon(START);
    arcade.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);

    assertThat(arcade.advance(new Moment(975)))
        .contains(SoundCue.at(Sound.BODY_IMPACT, ARCADE_SPAWN));
    assertThat(arcade.advance(new Moment(1100)))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.WALL_IMPACT);
    assertThat(arcade.advance(new Moment(2000)))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.WALL_IMPACT);
  }

  @Test
  void a_shotgun_miss_hits_the_wall() {
    round.advance(START);
    round.switchWeapon(START);
    round.shoot(FAR_OFF, SHOTGUN_READY);

    assertThat(round.advance(SHOTGUN_READY.plus(FLIGHT_TIME))).isEmpty();
    assertWallImpactAt(
        round.advance(SHOTGUN_READY.plus(new Milliseconds(145))), FRONT_WALL_RIGHT_OF_ZOMBIE);
  }

  private static void biteToDeath(Round arcade, Moment appeared) {
    arcade.advance(appeared);
    arcade.advance(appeared.plus(new Milliseconds(18_000)));
    arcade.advance(appeared.plus(new Milliseconds(26_000)));
    assertThat(arcade.advance(appeared.plus(new Milliseconds(34_000))))
        .containsExactly(SoundCue.atListener(Sound.PLAYER_DEATH));
  }

  private static Round bittenToDeath() {
    Round arcade = arcade();
    arcade.advance(START);
    arcade.advance(FIRST_BITE);
    arcade.advance(SECOND_BITE);
    assertThat(arcade.advance(THIRD_BITE)).containsExactly(SoundCue.atListener(Sound.PLAYER_DEATH));
    return arcade;
  }

  private static Round arcade() {
    return Round.arcade(START, new FixedRandomness(0));
  }

  private static void killArcadeZombie(Round arcade) {
    arcade.advance(START);
    arcade.shoot(STRAIGHT_AHEAD, START);
    arcade.advance(ARCADE_FLIGHT_END);
  }

  private static void assertWallImpactAt(List<SoundCue> cues, Position wallHit) {
    assertThat(cues)
        .singleElement()
        .satisfies(cue -> {
          assertThat(cue.sound()).isEqualTo(Sound.WALL_IMPACT);
          Position source = cue.source().orElseThrow();
          assertThat(source.rightMeters()).isCloseTo(wallHit.rightMeters(), within(1e-3));
          assertThat(source.aheadMeters()).isCloseTo(wallHit.aheadMeters(), within(1e-3));
        });
  }

  private static SoundCue impact(Sound sound) {
    return SoundCue.at(sound, ZOMBIE_SPOT);
  }

  private void killZombies(int count) {
    for (int kill = 0; kill < count; kill++) {
      Moment shot = latest.plus(RESPAWN_DELAY);
      round.advance(shot);
      round.shoot(STRAIGHT_AHEAD, shot);
      latest = shot.plus(FLIGHT_TIME);
      round.advance(latest);
    }
  }
}
