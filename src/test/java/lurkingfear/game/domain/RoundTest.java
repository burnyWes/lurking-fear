package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RoundTest {

  private static final Moment START = new Moment(0);
  private static final Position ZOMBIE_SPOT = new Position(1.5, 2.5);
  private static final Angle STRAIGHT_AHEAD = new Angle(0);
  private static final Angle BODY_ONLY = new Angle(5);
  private static final Angle FAR_OFF = new Angle(30);
  private static final Angle BACKWARDS = new Angle(180);
  private static final Angle LOOKING_AWAY = new Angle(-90);
  private static final Position FRONT_WALL_CENTER = new Position(1.5, 20.0);
  private static final Position RIGHT_WALL_BESIDE_ZOMBIE = new Position(3.0, 3.098);
  private static final Moment RIGHT_WALL_REACHED = new Moment(151);
  private static final List<Position> TUTORIAL_SPOTS =
      List.of(
          ZOMBIE_SPOT,
          new Position(1.5, 5.5),
          new Position(1.5, 10.5),
          new Position(1.5, 15.5),
          new Position(1.5, 19.5));
  private static final List<Milliseconds> TUTORIAL_FLIGHT_TIMES =
      List.of(
          new Milliseconds(100),
          new Milliseconds(250),
          new Milliseconds(500),
          new Milliseconds(750),
          new Milliseconds(950));
  private static final Angle JUST_WIDE = new Angle(3);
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
  private static final Milliseconds SHOTGUN_PUMP = new Milliseconds(2000);
  private static final Moment POINT_BLANK_APPROACH = new Moment(17_200);
  private static final Milliseconds FRAME = new Milliseconds(25);
  private static final Moment SECOND_SPAWN = new Moment(3000);
  private static final Moment TWO_MINUTES = new Moment(120_000);
  private static final Moment MIDWAY = new Moment(4000);
  private static final Position MIDWAY_SPOT = new Position(10, 17.5);
  private static final SoundCue HEARTBEAT = SoundCue.atListener(Sound.HEARTBEAT);
  private static final double AHEAD = 0;
  private static final double TO_THE_RIGHT = 0.25;
  private static final double BEHIND = 0.5;
  private static final Milliseconds SHOVE_DELAY = new Milliseconds(500);
  private static final Milliseconds BITE_PROTECTION = new Milliseconds(2000);

  private final Round round = Round.tutorial(START, new FixedRandomness(0));
  private Moment latest = new Moment(1500);
  private int killsSoFar;

  @Test
  void player_stands_on_the_bottom_middle_tile() {
    assertThat(round.playerPosition()).isEqualTo(new Position(1.5, 0.5));
  }

  @Test
  void zombie_makes_itself_heard_from_the_top_middle_tile() {
    assertThat(round.advance(START, LOOKING_AWAY))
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
    round.advance(START, LOOKING_AWAY);
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.advance(START.plus(FLIGHT_TIME), LOOKING_AWAY))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void the_dead_zombie_falls_to_the_ground_one_second_after_the_fatal_hit() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(STRAIGHT_AHEAD, START);
    round.advance(START.plus(FLIGHT_TIME), LOOKING_AWAY);

    assertThat(round.advance(new Moment(1099), LOOKING_AWAY)).isEmpty();
    assertThat(round.advance(new Moment(1100), LOOKING_AWAY))
        .containsExactly(impact(Sound.ZOMBIE_FALL));
    assertThat(round.advance(new Moment(1200), LOOKING_AWAY)).isEmpty();
  }

  @Test
  void the_last_zombie_falls_audibly_after_the_round_is_cleared() {
    killZombies(5);

    assertThat(round.isOver()).isTrue();
    assertThat(round.advance(latest.plus(new Milliseconds(1000)), LOOKING_AWAY))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_FALL, TUTORIAL_SPOTS.get(4)));
  }

  @Test
  void a_zombie_killed_as_the_player_dies_never_falls_audibly() {
    Round arcade = zombiesArrivingApart(2, new Milliseconds(1000), TO_THE_RIGHT);
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(new Moment(1000), LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);
    arcade.advance(new Moment(19_000), LOOKING_AWAY);
    arcade.advance(new Moment(20_000), LOOKING_AWAY);
    Moment aimedRight = new Moment(25_900);
    arcade.advance(aimedRight, LOOKING_AWAY);
    arcade.shoot(new Angle(90), aimedRight);
    Moment killedAndDead = SECOND_BITE;

    assertThat(arcade.advance(killedAndDead, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .contains(Sound.ZOMBIE_DEATH, Sound.PLAYER_DEATH);
    assertThat(arcade.advance(killedAndDead.plus(new Milliseconds(2000)), LOOKING_AWAY)).isEmpty();
  }

  @Test
  void the_impact_is_heard_once_the_bullet_has_flown_two_meters() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.advance(START.plus(new Milliseconds(99)), LOOKING_AWAY)).isEmpty();
    assertThat(round.advance(START.plus(FLIGHT_TIME), LOOKING_AWAY))
        .contains(impact(Sound.HEADSHOT));
  }

  @Test
  void the_third_body_impact_kills() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(BODY_ONLY, new Moment(0));
    round.shoot(BODY_ONLY, new Moment(50));
    assertThat(round.advance(new Moment(100), LOOKING_AWAY))
        .containsExactly(impact(Sound.BODY_IMPACT));

    round.shoot(BODY_ONLY, new Moment(100));
    assertThat(round.advance(new Moment(150), LOOKING_AWAY))
        .containsExactly(impact(Sound.BODY_IMPACT));
    assertThat(round.advance(new Moment(200), LOOKING_AWAY))
        .containsExactly(impact(Sound.BODY_IMPACT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void a_miss_flies_on_and_hits_the_wall_behind_the_zombie() {
    round.advance(START, LOOKING_AWAY);

    assertThat(round.shoot(FAR_OFF, START)).containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
    assertThat(round.advance(START.plus(FLIGHT_TIME), LOOKING_AWAY)).isEmpty();
    assertWallImpactAt(round.advance(RIGHT_WALL_REACHED, LOOKING_AWAY), RIGHT_WALL_BESIDE_ZOMBIE);
  }

  @Test
  void a_shot_backwards_hits_the_wall_right_behind_the_player() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(BACKWARDS, START);

    assertThat(round.advance(new Moment(24), LOOKING_AWAY)).isEmpty();
    assertWallImpactAt(round.advance(new Moment(25), LOOKING_AWAY), BACK_WALL_BEHIND_PLAYER);
  }

  @Test
  void a_miss_is_judged_only_once() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(FAR_OFF, START);

    assertThat(round.advance(new Moment(100), LOOKING_AWAY)).isEmpty();
    assertThat(round.advance(new Moment(110), LOOKING_AWAY)).isEmpty();
    assertThat(round.advance(new Moment(130), LOOKING_AWAY)).isEmpty();
    assertThat(round.advance(new Moment(150), LOOKING_AWAY)).isEmpty();
    assertWallImpactAt(round.advance(RIGHT_WALL_REACHED, LOOKING_AWAY), RIGHT_WALL_BESIDE_ZOMBIE);
    assertThat(round.advance(new Moment(200), LOOKING_AWAY)).isEmpty();
  }

  @Test
  void a_miss_reaching_zombie_and_wall_in_one_frame_hits_the_wall_once() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(FAR_OFF, START);

    assertWallImpactAt(round.advance(new Moment(200), LOOKING_AWAY), RIGHT_WALL_BESIDE_ZOMBIE);
  }

  @Test
  void a_hit_does_not_reach_the_wall() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(BODY_ONLY, START);

    assertThat(round.advance(START.plus(FLIGHT_TIME), LOOKING_AWAY))
        .containsExactly(impact(Sound.BODY_IMPACT));
    assertThat(round.advance(new Moment(400), LOOKING_AWAY)).isEmpty();
  }

  @Test
  void bullets_still_flying_when_the_round_ends_never_hit_the_wall() {
    killZombies(4);
    Moment lastShot = latest.plus(RESPAWN_DELAY);
    Position farthest = TUTORIAL_SPOTS.get(4);
    round.advance(lastShot, LOOKING_AWAY);
    round.shoot(JUST_WIDE, lastShot);
    round.shoot(STRAIGHT_AHEAD, lastShot);

    assertThat(round.advance(lastShot.plus(TUTORIAL_FLIGHT_TIMES.get(4)), LOOKING_AWAY))
        .containsExactly(
            SoundCue.at(Sound.HEADSHOT, farthest), SoundCue.at(Sound.ZOMBIE_DEATH, farthest));
    assertThat(round.isOver()).isTrue();
    assertThat(round.advance(lastShot.plus(new Milliseconds(1000)), LOOKING_AWAY)).isEmpty();
  }

  @Test
  void a_wall_impact_does_not_count_as_a_hit() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(FAR_OFF, START);
    assertWallImpactAt(round.advance(RIGHT_WALL_REACHED, LOOKING_AWAY), RIGHT_WALL_BESIDE_ZOMBIE);
    latest = RIGHT_WALL_REACHED;
    killZombies(5);

    assertThat(round.statistics())
        .isEqualTo(
            new RoundStatistics(
                RoundEnding.CLEARED,
                Kills.none().plus(EnemyKind.ZOMBIE, 5),
                new Milliseconds(27_701),
                6,
                5,
                5));
  }

  @Test
  void a_bullet_arriving_after_the_lethal_impact_hits_nothing() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(STRAIGHT_AHEAD, new Moment(0));
    round.shoot(STRAIGHT_AHEAD, new Moment(50));

    assertThat(round.advance(new Moment(100), LOOKING_AWAY))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
    assertThat(round.advance(new Moment(1024), LOOKING_AWAY)).isEmpty();
    assertWallImpactAt(round.advance(new Moment(1025), LOOKING_AWAY), FRONT_WALL_CENTER);
  }

  @Test
  void a_new_zombie_appears_five_seconds_after_the_lethal_impact() {
    round.advance(START, LOOKING_AWAY);
    Moment shot = new Moment(1000);
    round.shoot(STRAIGHT_AHEAD, shot);
    Moment death = shot.plus(FLIGHT_TIME);
    round.advance(death, LOOKING_AWAY);
    round.advance(death.plus(new Milliseconds(1000)), LOOKING_AWAY);

    assertThat(round.advance(death.plus(new Milliseconds(4999)), LOOKING_AWAY)).isEmpty();
    assertThat(round.advance(death.plus(RESPAWN_DELAY), LOOKING_AWAY))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, TUTORIAL_SPOTS.get(1)),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, TUTORIAL_SPOTS.get(1)));
  }

  @Test
  void a_bullet_without_a_target_hits_the_wall() {
    round.advance(START, LOOKING_AWAY);
    round.shoot(STRAIGHT_AHEAD, START);
    Moment death = START.plus(FLIGHT_TIME);
    round.advance(death, LOOKING_AWAY);

    assertThat(round.shoot(STRAIGHT_AHEAD, new Moment(200)))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SHOT));
    assertThat(round.advance(new Moment(1174), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.WALL_IMPACT);
    assertWallImpactAt(round.advance(new Moment(1175), LOOKING_AWAY), FRONT_WALL_CENTER);
    round.advance(death.plus(RESPAWN_DELAY), LOOKING_AWAY);
    assertThat(round.advance(death.plus(RESPAWN_DELAY).plus(FLIGHT_TIME), LOOKING_AWAY)).isEmpty();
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

    assertThat(round.reload(START)).containsExactly(SoundCue.atListener(Sound.PISTOL_MAGAZINE_OUT));
    assertThat(round.shoot(FAR_OFF, START)).isEmpty();
    assertThat(round.reload(START)).isEmpty();
  }

  @Test
  void the_pistol_magazine_goes_in_one_point_nine_seconds_into_the_reload() {
    round.shoot(FAR_OFF, START);
    round.reload(START);

    assertThat(round.advance(new Moment(1899), LOOKING_AWAY))
        .doesNotContain(SoundCue.atListener(Sound.PISTOL_MAGAZINE_IN));
    assertThat(round.advance(new Moment(1900), LOOKING_AWAY))
        .contains(SoundCue.atListener(Sound.PISTOL_MAGAZINE_IN));
  }

  @Test
  void switching_weapons_during_the_reload_keeps_the_magazine_out() {
    round.shoot(FAR_OFF, START);
    round.reload(START);
    round.switchWeapon(new Moment(1000));

    assertThat(round.advance(new Moment(4000), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.PISTOL_MAGAZINE_IN, Sound.SHOTGUN_MAGAZINE_IN);
  }

  @Test
  void reloading_a_full_magazine_only_seats_it_and_keeps_the_pistol_ready() {
    assertThat(round.reload(START)).containsExactly(SoundCue.atListener(Sound.PISTOL_MAGAZINE_IN));
    assertThat(round.shoot(FAR_OFF, START)).extracting(SoundCue::sound).contains(Sound.PISTOL_SHOT);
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
    round.advance(lastShot, LOOKING_AWAY);
    round.shoot(STRAIGHT_AHEAD, lastShot);

    assertThat(round.isOver()).isFalse();
    assertThatThrownBy(round::statistics).isInstanceOf(IllegalStateException.class);

    round.advance(lastShot.plus(new Milliseconds(949)), LOOKING_AWAY);
    assertThat(round.isOver()).isFalse();

    round.advance(lastShot.plus(TUTORIAL_FLIGHT_TIMES.get(4)), LOOKING_AWAY);
    assertThat(round.isOver()).isTrue();
  }

  @Test
  void falls_silent_when_over() {
    killZombies(5);
    round.advance(latest.plus(new Milliseconds(1000)), LOOKING_AWAY);

    assertThat(round.advance(new Moment(60_000), LOOKING_AWAY)).isEmpty();
    assertThatThrownBy(() -> round.shoot(STRAIGHT_AHEAD, new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
    assertThatThrownBy(() -> round.reload(new Moment(60_000)))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void counts_shots_when_fired_and_hits_when_they_land() {
    round.shoot(FAR_OFF, new Moment(500));
    round.shoot(BODY_ONLY, new Moment(1000));
    round.advance(new Moment(1100), LOOKING_AWAY);
    round.shoot(STRAIGHT_AHEAD, new Moment(1500));
    round.shoot(STRAIGHT_AHEAD, new Moment(1550));
    latest = new Moment(1650);
    round.advance(latest, LOOKING_AWAY);
    killsSoFar = 1;
    round.reload(new Moment(2000));
    killZombies(4);

    assertThat(round.statistics())
        .isEqualTo(
            new RoundStatistics(
                RoundEnding.CLEARED,
                Kills.none().plus(EnemyKind.ZOMBIE, 5),
                new Milliseconds(24_100),
                8,
                6,
                5));
  }

  @Test
  void has_no_statistics_before_it_is_over() {
    assertThatThrownBy(round::statistics).isInstanceOf(IllegalStateException.class);
  }

  @Test
  void arcade_player_stands_in_the_middle_of_the_field() {
    assertThat(soloArcade().playerPosition()).isEqualTo(ARCADE_PLAYER);
  }

  @Test
  void arcade_zombie_makes_itself_heard_from_the_front_edge() {
    assertThat(soloArcade().advance(START, LOOKING_AWAY))
        .containsExactly(
            SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN),
            SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void arcade_headshot_lands_once_the_bullet_has_flown_nine_and_a_half_meters() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, START);

    assertThat(arcade.advance(ARCADE_FLIGHT_END, LOOKING_AWAY))
        .containsExactly(
            SoundCue.at(Sound.HEADSHOT, ARCADE_SPAWN),
            SoundCue.at(Sound.ZOMBIE_DEATH, ARCADE_SPAWN));
  }

  @Test
  void arcade_zombie_returns_three_seconds_after_death_at_the_earliest() {
    Round arcade = soloArcade();
    killArcadeZombie(arcade);
    arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(1000)), LOOKING_AWAY);

    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(2999)), LOOKING_AWAY))
        .isEmpty();
    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(3000)), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, ARCADE_SPAWN));
  }

  @Test
  void arcade_zombie_returns_up_to_ten_seconds_after_death() {
    FixedRandomness randomness = new FixedRandomness(0);
    Round arcade = soloArcade(randomness);
    arcade.advance(START, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, START);
    randomness.settleOn(0.99);
    arcade.advance(ARCADE_FLIGHT_END, LOOKING_AWAY);
    arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(1000)), LOOKING_AWAY);

    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(9929)), LOOKING_AWAY))
        .isEmpty();
    assertThat(arcade.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(9930)), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .contains(Sound.ZOMBIE_SHUFFLE_1);
  }

  @Test
  void arcade_round_goes_on_however_many_zombies_fall() {
    Round arcade = soloArcade();
    Moment shot = START;
    for (int kill = 0; kill < 20; kill++) {
      arcade.advance(shot, LOOKING_AWAY);
      arcade.shoot(STRAIGHT_AHEAD, shot);
      arcade.reload(shot);
      arcade.advance(shot.plus(new Milliseconds(475)), LOOKING_AWAY);
      shot = shot.plus(new Milliseconds(10_000));
    }

    assertThat(arcade.isOver()).isFalse();
  }

  @Test
  void arcade_zombie_shuffles_closer_step_by_step() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);

    assertThat(arcade.advance(new Moment(2000), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, new Position(10, 18.5)));
  }

  @Test
  void a_bullet_reaches_the_approaching_zombie_sooner() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    Moment shot = new Moment(4000);
    arcade.advance(shot, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, shot);

    assertThat(arcade.advance(shot.plus(new Milliseconds(374)), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.HEADSHOT);
    assertThat(arcade.advance(shot.plus(new Milliseconds(375)), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.HEADSHOT, Sound.ZOMBIE_DEATH);
  }

  @Test
  void each_tutorial_zombie_appears_farther_ahead_until_the_fifth_kill_clears_the_round() {
    List<Position> heardFrom = new ArrayList<>();
    for (int kill = 0; kill < 5; kill++) {
      Moment shot = latest.plus(RESPAWN_DELAY);
      round.advance(shot, LOOKING_AWAY).stream()
          .filter(cue -> cue.sound() == Sound.ZOMBIE_SHUFFLE_1)
          .forEach(cue -> heardFrom.add(cue.source().orElseThrow()));
      assertThat(round.isOver()).isFalse();
      round.shoot(STRAIGHT_AHEAD, shot);
      latest = shot.plus(TUTORIAL_FLIGHT_TIMES.get(kill));
      round.advance(latest, LOOKING_AWAY);
    }

    assertThat(heardFrom).containsExactlyElementsOf(TUTORIAL_SPOTS);
    assertThat(round.isOver()).isTrue();
  }

  @Test
  void a_standing_zombie_surviving_the_shotgun_is_not_knocked_back() {
    RoundRules arcade = ZombieArcade.rules();
    Round round =
        Round.under(
            new RoundRules(
                arcade.arena(),
                arcade.player(),
                arcade.enemySpawn(),
                new ZombieKind(new Speed(0), 8, 8, Optional.empty()),
                arcade.dogs(),
                SpawnSchedule.only(
                    EnemyKind.ZOMBIE, 1, new Milliseconds(3000), new Milliseconds(10_000)),
                arcade.killsToClear(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()),
            START,
            new FixedRandomness(0));
    round.advance(START, LOOKING_AWAY);
    round.switchWeapon(START);
    round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);

    assertThat(round.advance(new Moment(975), LOOKING_AWAY))
        .containsExactly(SoundCue.at(Sound.BODY_IMPACT, ARCADE_SPAWN));
    assertThat(round.advance(new Moment(5000), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN));
  }

  @Test
  void the_first_frame_takes_over_an_aim_already_on_the_zombie_without_a_sound() {
    assertThat(round.advance(START, STRAIGHT_AHEAD))
        .extracting(SoundCue::sound)
        .isNotEmpty()
        .noneMatch(Sound::isAimAssist);
    assertThat(round.advance(new Moment(100), STRAIGHT_AHEAD)).isEmpty();
  }

  @Test
  void turning_onto_the_head_sounds_both_windows_on_and_turning_away_both_off() {
    round.advance(START, LOOKING_AWAY);

    assertThat(round.advance(new Moment(100), STRAIGHT_AHEAD))
        .containsExactly(
            SoundCue.atListener(Sound.AIM_HIT_ON), SoundCue.atListener(Sound.AIM_CRITICAL_ON));
    assertThat(round.advance(new Moment(200), LOOKING_AWAY))
        .containsExactly(
            SoundCue.atListener(Sound.AIM_CRITICAL_OFF), SoundCue.atListener(Sound.AIM_HIT_OFF));
  }

  @Test
  void a_critical_kill_is_followed_by_no_off_sound() {
    round.advance(START, STRAIGHT_AHEAD);
    round.shoot(STRAIGHT_AHEAD, START);

    assertThat(round.advance(START.plus(FLIGHT_TIME), STRAIGHT_AHEAD))
        .containsExactly(impact(Sound.HEADSHOT), impact(Sound.ZOMBIE_DEATH));
    assertThat(round.advance(new Moment(200), STRAIGHT_AHEAD)).isEmpty();
  }

  @Test
  void the_next_zombie_appearing_in_the_window_sounds_on() {
    round.advance(START, STRAIGHT_AHEAD);
    round.shoot(STRAIGHT_AHEAD, START);
    Moment death = START.plus(FLIGHT_TIME);
    round.advance(death, STRAIGHT_AHEAD);
    round.advance(death.plus(new Milliseconds(1000)), STRAIGHT_AHEAD);

    assertThat(round.advance(death.plus(RESPAWN_DELAY), STRAIGHT_AHEAD))
        .contains(
            SoundCue.atListener(Sound.AIM_HIT_ON), SoundCue.atListener(Sound.AIM_CRITICAL_ON));
  }

  @Test
  void settling_the_aim_takes_over_the_window_without_a_sound() {
    round.advance(START, LOOKING_AWAY);
    round.settleAim();

    assertThat(round.advance(new Moment(100), STRAIGHT_AHEAD)).isEmpty();
    assertThat(round.advance(new Moment(200), LOOKING_AWAY))
        .containsExactly(
            SoundCue.atListener(Sound.AIM_CRITICAL_OFF), SoundCue.atListener(Sound.AIM_HIT_OFF));
    assertThat(round.advance(new Moment(300), STRAIGHT_AHEAD))
        .containsExactly(
            SoundCue.atListener(Sound.AIM_HIT_ON), SoundCue.atListener(Sound.AIM_CRITICAL_ON));
  }

  @Test
  void drawing_the_shotgun_closes_only_the_critical_window_at_two_meters() {
    round.advance(START, STRAIGHT_AHEAD);
    round.switchWeapon(START);

    assertThat(round.advance(new Moment(100), STRAIGHT_AHEAD))
        .containsExactly(SoundCue.atListener(Sound.AIM_CRITICAL_OFF));
  }

  @Test
  void the_tutorial_zombie_stays_on_its_tile() {
    round.advance(START, LOOKING_AWAY);

    assertThat(round.advance(new Moment(10_000), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_2, ZOMBIE_SPOT));
  }

  @Test
  void a_bite_is_heard_at_the_zombie_and_the_pain_in_the_head() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);

    assertThat(arcade.advance(FIRST_BITE, LOOKING_AWAY))
        .startsWith(
            SoundCue.at(Sound.ZOMBIE_BITE, BITE_SPOT), SoundCue.atListener(Sound.PLAYER_HURT));
    assertThat(arcade.isOver()).isFalse();
  }

  @Test
  void the_second_bite_still_hurts() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);
    arcade.advance(FIRST_BITE.plus(SHOVE_DELAY), LOOKING_AWAY);

    assertThat(arcade.advance(SECOND_BITE, LOOKING_AWAY))
        .startsWith(
            SoundCue.at(Sound.ZOMBIE_BITE, BITE_SPOT), SoundCue.atListener(Sound.PLAYER_HURT));
    assertThat(arcade.isOver()).isFalse();
  }

  @Test
  void the_heart_starts_beating_shortly_after_the_second_bite() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);
    arcade.advance(SECOND_BITE, LOOKING_AWAY);

    assertThat(arcade.advance(SECOND_BITE.plus(new Milliseconds(799)), LOOKING_AWAY))
        .doesNotContain(HEARTBEAT);
    assertThat(arcade.advance(SECOND_BITE.plus(new Milliseconds(800)), LOOKING_AWAY))
        .contains(HEARTBEAT);
  }

  @Test
  void the_heart_beats_every_eight_hundred_milliseconds() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);
    arcade.advance(SECOND_BITE, LOOKING_AWAY);
    Moment firstBeat = SECOND_BITE.plus(new Milliseconds(800));
    arcade.advance(firstBeat, LOOKING_AWAY);

    assertThat(arcade.advance(firstBeat.plus(new Milliseconds(799)), LOOKING_AWAY))
        .doesNotContain(HEARTBEAT);
    assertThat(arcade.advance(firstBeat.plus(new Milliseconds(800)), LOOKING_AWAY))
        .contains(HEARTBEAT);
  }

  @Test
  void the_heart_stays_unheard_after_the_first_bite() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);

    for (Moment now = FIRST_BITE; !now.hasReached(SECOND_BITE); now = now.plus(FRAME)) {
      assertThat(arcade.advance(now, LOOKING_AWAY)).doesNotContain(HEARTBEAT);
    }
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
            new RoundStatistics(
                RoundEnding.PLAYER_KILLED,
                Kills.none().plus(EnemyKind.ZOMBIE, 0),
                new Milliseconds(34_000),
                0,
                0,
                0));
  }

  @Test
  void the_statistics_wait_three_seconds_after_death() {
    Round arcade = bittenToDeath();

    assertThat(arcade.statisticsDue(new Moment(36_999))).isFalse();
    assertThat(arcade.statisticsDue(new Moment(37_000))).isTrue();
  }

  @Test
  void falls_silent_once_the_player_is_dead() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);
    arcade.advance(SECOND_BITE, LOOKING_AWAY);
    Moment lastShot = new Moment(33_990);
    arcade.advance(lastShot, LOOKING_AWAY);
    arcade.shoot(FAR_OFF, lastShot);

    assertThat(arcade.advance(THIRD_BITE, LOOKING_AWAY))
        .containsExactly(SoundCue.atListener(Sound.PLAYER_DEATH));
    assertThat(arcade.advance(new Moment(40_000), LOOKING_AWAY)).isEmpty();
  }

  @Test
  void a_zombie_shot_while_resting_counts_and_returns_later() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, FIRST_BITE);
    Moment death = FIRST_BITE.plus(new Milliseconds(175));

    assertThat(arcade.advance(death, LOOKING_AWAY))
        .containsExactly(
            SoundCue.at(Sound.HEADSHOT, RECOILED), SoundCue.at(Sound.ZOMBIE_DEATH, RECOILED));
    arcade.advance(FIRST_BITE.plus(SHOVE_DELAY), LOOKING_AWAY);
    assertThat(arcade.advance(death.plus(new Milliseconds(2999)), LOOKING_AWAY))
        .containsExactly(SoundCue.at(Sound.ZOMBIE_FALL, RECOILED));
    assertThat(arcade.advance(death.plus(new Milliseconds(3000)), LOOKING_AWAY))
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
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);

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
    assertThat(soloArcade().drawnWeapon()).isEqualTo(WeaponKind.PISTOL);
  }

  @Test
  void switching_weapons_is_heard_at_the_listener_and_draws_the_shotgun() {
    assertThat(round.switchWeapon(START))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_SWITCH));
    assertThat(round.drawnWeapon()).isEqualTo(WeaponKind.SHOTGUN);
  }

  @Test
  void switching_back_sounds_like_the_pistol() {
    round.switchWeapon(START);

    assertThat(round.switchWeapon(SHOTGUN_READY))
        .containsExactly(SoundCue.atListener(Sound.PISTOL_SWITCH));
  }

  @Test
  void the_arcade_switches_weapons_as_well() {
    Round arcade = soloArcade();

    assertThat(arcade.switchWeapon(START))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_SWITCH));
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
    assertThat(round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY.plus(new Milliseconds(1999)))).isEmpty();
    assertThat(round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY.plus(SHOTGUN_PUMP)))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_SHOT));
  }

  @Test
  void one_shotgun_hit_kills_the_tutorial_zombie() {
    round.advance(START, LOOKING_AWAY);
    round.switchWeapon(START);
    round.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);

    assertThat(round.advance(SHOTGUN_READY.plus(FLIGHT_TIME), LOOKING_AWAY))
        .containsExactly(impact(Sound.BODY_IMPACT), impact(Sound.ZOMBIE_DEATH));
  }

  @Test
  void the_toughest_arcade_zombie_takes_two_shotgun_hits_and_shots_out_of_time_do_not_count() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.shoot(STRAIGHT_AHEAD, new Moment(100));
    arcade.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);
    assertThat(arcade.advance(new Moment(975), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.BODY_IMPACT, ARCADE_SPAWN))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_DEATH);

    arcade.shoot(STRAIGHT_AHEAD, new Moment(2000));
    Moment secondShot = SHOTGUN_READY.plus(SHOTGUN_PUMP);
    arcade.advance(secondShot, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, secondShot);
    Moment death = secondShot.plus(ARCADE_FLIGHT_END.since(START));
    assertThat(advanceInSteps(arcade, secondShot, death))
        .extracting(SoundCue::sound)
        .containsSubsequence(Sound.BODY_IMPACT, Sound.ZOMBIE_DEATH);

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
    assertThat(round.reload(shot)).containsExactly(SoundCue.atListener(Sound.SHOTGUN_MAGAZINE_OUT));
    assertThat(round.advance(shot.plus(new Milliseconds(2799)), LOOKING_AWAY))
        .doesNotContain(SoundCue.atListener(Sound.SHOTGUN_MAGAZINE_IN));
    assertThat(round.advance(shot.plus(new Milliseconds(2800)), LOOKING_AWAY))
        .contains(SoundCue.atListener(Sound.SHOTGUN_MAGAZINE_IN));
  }

  @Test
  void reloading_a_full_shotgun_only_seats_the_magazine_and_keeps_it_ready() {
    round.switchWeapon(START);

    assertThat(round.reload(SHOTGUN_READY))
        .containsExactly(SoundCue.atListener(Sound.SHOTGUN_MAGAZINE_IN));
    assertThat(round.shoot(FAR_OFF, SHOTGUN_READY))
        .extracting(SoundCue::sound)
        .contains(Sound.SHOTGUN_SHOT);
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
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.advance(POINT_BLANK_APPROACH, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, POINT_BLANK_APPROACH);
    Moment death = POINT_BLANK_APPROACH.plus(new Milliseconds(50));

    assertThat(arcade.advance(death, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.HEADSHOT, Sound.ZOMBIE_DEATH);
    assertThat(arcade.advance(death.plus(new Milliseconds(1000)), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .containsExactly(Sound.ZOMBIE_FALL);

    biteToDeath(arcade, death.plus(new Milliseconds(3000)));
    assertThat(arcade.statistics().headshots()).isEqualTo(1);
  }

  @Test
  void a_shotgun_hit_that_does_not_kill_never_reaches_the_wall() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);

    assertThat(arcade.advance(new Moment(975), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.BODY_IMPACT, ARCADE_SPAWN));
    assertThat(arcade.advance(new Moment(1100), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.WALL_IMPACT);
    assertThat(arcade.advance(new Moment(2000), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.WALL_IMPACT);
  }

  @Test
  void a_surviving_zombie_is_knocked_back_by_the_shotgun_and_heard_from_farther_away() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.advance(MIDWAY, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, MIDWAY);
    Moment struck = MIDWAY.plus(new Milliseconds(375));

    assertThat(arcade.advance(struck, LOOKING_AWAY))
        .containsExactly(SoundCue.at(Sound.BODY_IMPACT, MIDWAY_SPOT));
    assertThat(arcade.advance(struck.plus(new Milliseconds(999)), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_SHUFFLE_1, Sound.ZOMBIE_SHUFFLE_2);
    assertThat(arcade.advance(new Moment(6000), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_1, new Position(10, 18.6875)));
  }

  @Test
  void a_shotgun_charge_strikes_a_knocked_back_zombie_only_once() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.advance(MIDWAY, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, MIDWAY);
    Moment struck = MIDWAY.plus(new Milliseconds(375));

    assertThat(advanceInSteps(arcade, struck, new Moment(5000)))
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.BODY_IMPACT)
        .doesNotContain(Sound.ZOMBIE_DEATH, Sound.WALL_IMPACT);
  }

  @Test
  void a_pistol_hit_does_not_knock_the_zombie_back() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(MIDWAY, LOOKING_AWAY);
    arcade.shoot(new Angle(1), MIDWAY);

    assertThat(arcade.advance(MIDWAY.plus(new Milliseconds(375)), LOOKING_AWAY))
        .containsExactly(SoundCue.at(Sound.BODY_IMPACT, MIDWAY_SPOT));
    assertThat(arcade.advance(new Moment(5000), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_SHUFFLE_1, new Position(10, 17)));
  }

  @Test
  void a_shotgun_miss_hits_the_wall() {
    round.advance(START, LOOKING_AWAY);
    round.switchWeapon(START);
    round.shoot(FAR_OFF, SHOTGUN_READY);

    assertThat(round.advance(SHOTGUN_READY.plus(FLIGHT_TIME), LOOKING_AWAY)).isEmpty();
    assertWallImpactAt(
        round.advance(SHOTGUN_READY.plus(new Milliseconds(151)), LOOKING_AWAY),
        RIGHT_WALL_BESIDE_ZOMBIE);
  }

  @Test
  void the_arcade_dog_barks_from_the_front_edge() {
    Round arcade = DogArcade.round(START, new FixedRandomness(0));

    assertThat(arcade.advance(START, LOOKING_AWAY))
        .contains(SoundCue.at(Sound.DOG_BARK, ARCADE_SPAWN));
  }

  @Test
  void the_next_arcade_dog_appears_three_seconds_after_the_first_dies() {
    Round arcade = DogArcade.round(START, new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, START);

    Moment killed = advanceInFramesUntil(arcade, Sound.DOG_DEATH);

    assertThat(sourcesOf(Sound.DOG_BARK, advanceInFramesTo(arcade, killed, 2999))).isEmpty();
    assertThat(advanceInFramesTo(arcade, killed.plus(new Milliseconds(2999)), 1))
        .contains(SoundCue.at(Sound.DOG_BARK, ARCADE_SPAWN));
  }

  @Test
  void a_killed_arcade_dog_counts_as_a_dog() {
    Round arcade = DogArcade.round(START, new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, START);

    Moment killed = advanceInFramesUntil(arcade, Sound.DOG_DEATH);
    for (Moment now = killed; !arcade.isOver(); now = now.plus(FRAME)) {
      arcade.advance(now, LOOKING_AWAY);
    }

    assertThat(arcade.statistics().kills()).isEqualTo(Kills.none().plus(EnemyKind.DOG));
  }

  @Test
  void a_dog_growl_follows_the_running_dog() {
    Round arcade = DogArcade.round(START, new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);
    Moment growled = advanceInFramesUntil(arcade, Sound.DOG_GROWL_1);
    Emitter dog = arcade.emitterPositions().keySet().iterator().next();
    Position heardAt = arcade.emitterPositions().get(dog);

    arcade.advance(growled.plus(new Milliseconds(500)), LOOKING_AWAY);

    assertThat(arcade.emitterPositions().get(dog).distanceTo(heardAt).meters())
        .isCloseTo(1, within(1e-9));
  }

  @Test
  void only_the_long_growl_moves_along_while_paws_stay_where_they_fell() {
    Round arcade = DogArcade.round(START, new FixedRandomness(0));
    List<SoundCue> first = arcade.advance(START, LOOKING_AWAY);
    List<SoundCue> growls = advanceInFramesTo(arcade, START, 1500);

    assertThat(first).allSatisfy(cue -> assertThat(cue.emitter()).isEmpty());
    assertThat(growls)
        .filteredOn(cue -> cue.sound() == Sound.DOG_GROWL_1)
        .singleElement()
        .satisfies(cue -> assertThat(cue.emitter()).isPresent());
  }

  @Test
  void a_dog_thrown_back_from_its_leap_lands_audibly_where_it_falls() {
    Round arcade = DogArcade.round(START, new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);
    Moment leaping = START;
    Position leapSpot = ARCADE_SPAWN;
    for (long millis = FRAME.value(); millis < 20_000; millis += FRAME.value()) {
      leaping = new Moment(millis);
      List<SoundCue> heard = arcade.advance(leaping, LOOKING_AWAY);
      Optional<Position> bark =
          heard.stream()
              .filter(cue -> cue.sound() == Sound.DOG_BARK)
              .findFirst()
              .flatMap(SoundCue::source);
      if (bark.isPresent()) {
        leapSpot = bark.get();
        break;
      }
    }
    Angle besideTheHead = new Angle(ARCADE_PLAYER.bearingTo(leapSpot).degrees() + 4);
    arcade.shoot(besideTheHead, leaping);

    List<SoundCue> heard = advanceInFramesTo(arcade, leaping, 600);

    assertThat(heard)
        .filteredOn(cue -> cue.sound() == Sound.ZOMBIE_FALL)
        .singleElement()
        .satisfies(cue ->
            assertThat(ARCADE_PLAYER.distanceTo(cue.source().orElseThrow()).meters())
                .isGreaterThan(4.5));
  }

  @Test
  void the_arcade_opens_with_a_single_zombie() {
    Round arcade = Round.arcade(START, new FixedRandomness(0));

    assertThat(arcade.advance(START, LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN));
    assertThat(arcade.emitterPositions()).hasSize(1);
  }

  @Test
  void the_arcade_waits_for_the_first_kill_before_a_second_enemy() {
    Round arcade = standingArcade(new FixedRandomness(0));
    Moment shot = new Moment(60_000);
    advanceInSteps(arcade, START, shot);
    assertThat(arcade.emitterPositions()).hasSize(1);

    arcade.shoot(STRAIGHT_AHEAD, shot);
    Moment death = shot.plus(new Milliseconds(475));
    advanceInSteps(arcade, shot.plus(FRAME), death);
    Moment secondAfterTheKill = death.plus(new Milliseconds(6000));

    assertThat(arcade.emitterPositions()).isEmpty();
    advanceInSteps(arcade, death.plus(FRAME), new Moment(66_450));
    assertThat(arcade.emitterPositions()).hasSize(1);
    arcade.advance(secondAfterTheKill, LOOKING_AWAY);
    assertThat(arcade.emitterPositions()).hasSize(2);
  }

  @Test
  void the_arcade_brings_a_second_zombie_after_two_minutes_without_a_kill() {
    FixedRandomness randomness = new FixedRandomness(0);
    Round arcade = standingArcade(randomness);
    randomness.settleOn(0.5);
    Moment secondEnemy = TWO_MINUTES.plus(new Milliseconds(9000));
    advanceInSteps(arcade, START, new Moment(128_975));
    assertThat(arcade.emitterPositions()).hasSize(1);

    assertThat(arcade.advance(secondEnemy, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .noneMatch(sound -> sound.name().startsWith("DOG_"));
    assertThat(arcade.emitterPositions()).hasSize(2);
  }

  @Test
  void a_new_stage_starts_a_spawn_pause_without_a_kill() {
    Round arcade = standingArcade(new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, START);
    advanceInSteps(arcade, START.plus(FRAME), ARCADE_FLIGHT_END);
    advanceInSteps(arcade, ARCADE_FLIGHT_END.plus(FRAME), new Moment(119_975));
    assertThat(arcade.emitterPositions()).hasSize(2);

    arcade.advance(TWO_MINUTES, LOOKING_AWAY);
    arcade.advance(new Moment(122_999), LOOKING_AWAY);
    assertThat(arcade.emitterPositions()).hasSize(2);
    arcade.advance(new Moment(123_000), LOOKING_AWAY);
    assertThat(arcade.emitterPositions()).hasSize(3);
  }

  @Test
  void a_dog_joins_the_arcade_after_two_minutes_when_chance_favours_it() {
    Round arcade = standingArcade(new FixedRandomness(0));
    advanceInSteps(arcade, START, TWO_MINUTES);

    assertThat(arcade.advance(new Moment(123_000), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.DOG_BARK, ARCADE_SPAWN));
  }

  @Test
  void two_dogs_hold_back_new_zombies() {
    RoundRules arcade = RoundRules.arcade();
    Round round =
        Round.under(
            new RoundRules(
                arcade.arena(),
                arcade.player(),
                arcade.enemySpawn(),
                arcade.zombies(),
                arcade.dogs(),
                new SpawnSchedule(
                    Optional.empty(),
                    List.of(new SpawnStage(Optional.empty(), 4, 2)),
                    new Milliseconds(5000),
                    new Milliseconds(5000),
                    0.5),
                arcade.killsToClear(),
                Optional.empty(),
                Optional.empty(),
                Optional.empty()),
            START,
            new FixedRandomness(0));
    advanceInSteps(round, START, new Moment(5000));
    assertThat(round.emitterPositions()).hasSize(2);

    Moment beforeTheDogsKill = new Moment(17_000);
    for (Moment now = new Moment(5025); !now.hasReached(beforeTheDogsKill); now = now.plus(FRAME)) {
      round.advance(now, LOOKING_AWAY);
      assertThat(round.emitterPositions()).hasSize(2);
    }
    assertThat(round.isOver()).isFalse();
  }

  private static Round standingArcade(Randomness randomness) {
    RoundRules arcade = RoundRules.arcade();
    return Round.under(
        new RoundRules(
            arcade.arena(),
            arcade.player(),
            arcade.enemySpawn(),
            ZombieKind.tutorial(),
            arcade.dogs(),
            arcade.schedule(),
            arcade.killsToClear(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty()),
        START,
        randomness);
  }

  private static Moment advanceInFramesUntil(Round round, Sound awaited) {
    for (long millis = FRAME.value(); millis < 10_000; millis += FRAME.value()) {
      Moment now = new Moment(millis);
      if (!sourcesOf(awaited, round.advance(now, LOOKING_AWAY)).isEmpty()) {
        return now;
      }
    }
    throw new AssertionError(awaited + " never sounded");
  }

  private static List<SoundCue> advanceInFramesTo(Round round, Moment from, long millis) {
    List<SoundCue> heard = new ArrayList<>();
    Moment end = from.plus(new Milliseconds(millis));
    for (Moment now = from.plus(FRAME); !now.hasReached(end); now = now.plus(FRAME)) {
      heard.addAll(round.advance(now, LOOKING_AWAY));
    }
    heard.addAll(round.advance(end, LOOKING_AWAY));
    return heard;
  }

  private static List<Optional<Position>> sourcesOf(Sound sound, List<SoundCue> cues) {
    return cues.stream().filter(cue -> cue.sound() == sound).map(SoundCue::source).toList();
  }

  @Test
  void the_next_arcade_zombie_appears_three_seconds_later_while_the_first_lives_on() {
    Round arcade = ZombieArcade.round(START, new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);

    assertThat(arcade.advance(new Moment(2999), LOOKING_AWAY))
        .doesNotContain(SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN));
    assertThat(arcade.advance(SECOND_SPAWN, LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_1, ARCADE_SPAWN));
  }

  @Test
  void the_next_arcade_zombie_may_take_almost_ten_seconds() {
    Round arcade = ZombieArcade.round(START, new FixedRandomness(0.99));
    Position edgeSpot = ZombieArcade.rules().enemySpawn().spotFor(1, new FixedRandomness(0.99));
    arcade.advance(START, LOOKING_AWAY);

    assertThat(arcade.advance(new Moment(9929), LOOKING_AWAY))
        .extracting(SoundCue::source)
        .doesNotContain(Optional.of(edgeSpot));
    assertThat(arcade.advance(new Moment(9930), LOOKING_AWAY))
        .extracting(SoundCue::source)
        .contains(Optional.of(edgeSpot));
  }

  @Test
  void an_arcade_zombie_appears_in_whichever_direction_chance_points() {
    FixedRandomness randomness = new FixedRandomness(0);
    Round arcade = ZombieArcade.round(START, randomness);
    arcade.advance(START, LOOKING_AWAY);
    randomness.settleOn(0.25);

    assertThat(arcade.advance(SECOND_SPAWN, LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_2, new Position(19.5, 10)));
  }

  @Test
  void no_ninth_zombie_joins_eight_in_play() {
    Round horde = standingHorde();

    for (long second = 0; second <= 21; second += 3) {
      assertThat(moansIn(horde.advance(new Moment(second * 1000), LOOKING_AWAY)))
          .isEqualTo(second / 3 + 1);
    }
    for (long second = 24; second <= 120; second += 3) {
      assertThat(moansIn(horde.advance(new Moment(second * 1000), LOOKING_AWAY))).isEqualTo(8);
    }
  }

  @Test
  void a_zombie_falling_from_a_full_horde_starts_a_new_spawn_pause() {
    Round horde = standingHorde();
    for (long second = 0; second <= 21; second += 3) {
      horde.advance(new Moment(second * 1000), LOOKING_AWAY);
    }
    Moment shot = new Moment(22_000);
    horde.shoot(STRAIGHT_AHEAD, shot);
    Moment death = shot.plus(new Milliseconds(475));
    assertThat(horde.advance(death, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.ZOMBIE_DEATH);

    assertThat(moansIn(horde.advance(death.plus(new Milliseconds(2999)), LOOKING_AWAY)))
        .isEqualTo(7);
    assertThat(moansIn(horde.advance(death.plus(new Milliseconds(3000)), LOOKING_AWAY)))
        .isEqualTo(1);
  }

  @Test
  void a_zombie_falling_from_a_horde_with_room_keeps_the_running_spawn_pause() {
    Round horde = standingHorde();
    horde.advance(START, LOOKING_AWAY);
    horde.shoot(STRAIGHT_AHEAD, START);
    horde.advance(ARCADE_FLIGHT_END, LOOKING_AWAY);
    horde.advance(ARCADE_FLIGHT_END.plus(new Milliseconds(1000)), LOOKING_AWAY);

    assertThat(horde.advance(new Moment(2999), LOOKING_AWAY)).isEmpty();
    assertThat(moansIn(horde.advance(SECOND_SPAWN, LOOKING_AWAY))).isEqualTo(1);
  }

  @Test
  void a_pistol_bullet_gets_stuck_in_the_front_one_of_two_zombies_in_a_row() {
    Round arcade = ZombieArcade.round(START, new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(SECOND_SPAWN, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, SECOND_SPAWN);

    List<SoundCue> cues = advanceInSteps(arcade, SECOND_SPAWN, new Moment(4000));

    assertThat(cues)
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.HEADSHOT, Sound.ZOMBIE_DEATH)
        .doesNotContain(Sound.BODY_IMPACT, Sound.WALL_IMPACT);
    assertThat(cues)
        .filteredOn(cue -> cue.sound() == Sound.HEADSHOT)
        .singleElement()
        .satisfies(cue -> assertThat(cue.source().orElseThrow().aheadMeters()).isLessThan(18));
  }

  @Test
  void a_pistol_bullet_flies_past_a_nearer_zombie_off_its_line_into_a_farther_one() {
    FixedRandomness randomness = new FixedRandomness(20.0 / 360);
    Round arcade = ZombieArcade.round(START, randomness);
    arcade.advance(START, LOOKING_AWAY);
    randomness.settleOn(0);
    Moment secondSpawn = new Moment(3388);
    arcade.advance(secondSpawn, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, secondSpawn);

    List<SoundCue> cues = advanceInSteps(arcade, secondSpawn, new Moment(4500));

    assertThat(cues)
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.HEADSHOT, Sound.ZOMBIE_DEATH)
        .doesNotContain(Sound.BODY_IMPACT, Sound.WALL_IMPACT);
    assertThat(cues)
        .filteredOn(cue -> cue.sound() == Sound.HEADSHOT)
        .singleElement()
        .satisfies(cue ->
            assertThat(cue.source().orElseThrow().rightMeters()).isCloseTo(10, within(1e-9)));
  }

  @Test
  void a_shotgun_charge_strikes_every_zombie_in_its_cone_and_not_the_wall() {
    Round arcade = ZombieArcade.round(START, new FixedRandomness(0));
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.advance(SECOND_SPAWN, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, SECOND_SPAWN);

    List<SoundCue> cues = advanceInSteps(arcade, SECOND_SPAWN, new Moment(4500));

    assertThat(cues)
        .filteredOn(cue -> cue.sound() == Sound.BODY_IMPACT)
        .extracting(cue -> cue.source().orElseThrow().aheadMeters())
        .hasSize(2)
        .doesNotHaveDuplicates();
    assertThat(cues).extracting(SoundCue::sound).doesNotContain(Sound.WALL_IMPACT);
  }

  @Test
  void a_second_zombie_reaching_the_player_in_the_same_frame_bites_two_seconds_later() {
    FixedRandomness randomness = new FixedRandomness(0);
    Round arcade = ZombieArcade.round(START, randomness);
    arcade.advance(START, LOOKING_AWAY);
    randomness.settleOn(BEHIND);
    arcade.advance(SECOND_SPAWN, LOOKING_AWAY);
    Moment firstBite = new Moment(21_000);
    Moment secondBite = firstBite.plus(BITE_PROTECTION);

    assertThat(arcade.advance(firstBite, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.ZOMBIE_BITE, Sound.PLAYER_HURT);
    assertThat(arcade.status(firstBite).health()).isEqualTo(new PlayerHealth(2));
    assertThat(advanceInSteps(arcade, firstBite.plus(FRAME), new Moment(22_975)))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_BITE);
    assertThat(arcade.advance(secondBite, LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_BITE, new Position(10, 9.5)));
    assertThat(arcade.status(secondBite).health()).isEqualTo(new PlayerHealth(1));
  }

  @Test
  void a_bite_shoves_the_biter_away_and_the_shove_is_heard_half_a_second_later() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    Moment shoveHeard = FIRST_BITE.plus(SHOVE_DELAY);

    assertThat(arcade.advance(FIRST_BITE, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_SHOVE);
    assertThat(arcade.advance(new Moment(18_499), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_SHOVE);
    assertThat(arcade.advance(shoveHeard, LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_SHOVE, BITE_SPOT));
    assertThat(advanceInSteps(arcade, shoveHeard.plus(FRAME), new Moment(19_975)))
        .allSatisfy(cue -> assertThat(cue.source()).contains(RECOILED))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_SHUFFLE_1, Sound.ZOMBIE_SHUFFLE_2);
  }

  @Test
  void a_zombie_close_behind_the_biter_is_shoved_away_along_with_it() {
    Round arcade = zombiesArrivingApart(2, new Milliseconds(500), AHEAD);
    advanceInSteps(arcade, START, FIRST_BITE);
    Moment beforeTheNextBite = new Moment(25_975);

    assertThat(advanceInSteps(arcade, FIRST_BITE.plus(FRAME), beforeTheNextBite))
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.ZOMBIE_SHOVE)
        .doesNotContain(Sound.ZOMBIE_BITE, Sound.PLAYER_HURT);
    assertThat(arcade.status(beforeTheNextBite).health()).isEqualTo(new PlayerHealth(2));
  }

  @Test
  void a_zombie_more_than_one_and_a_half_meters_behind_the_biter_stays_and_bites_later() {
    Round arcade = zombiesArrivingApart(2, new Milliseconds(3000), AHEAD);
    advanceInSteps(arcade, START, FIRST_BITE);
    Moment secondBite = new Moment(21_000);

    assertThat(advanceInSteps(arcade, FIRST_BITE.plus(FRAME), new Moment(20_975)))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_BITE);
    assertThat(arcade.advance(secondBite, LOOKING_AWAY))
        .contains(SoundCue.at(Sound.ZOMBIE_BITE, BITE_SPOT));
    assertThat(arcade.status(secondBite).health()).isEqualTo(new PlayerHealth(1));
  }

  @Test
  void a_zombie_from_the_side_waits_at_biting_reach_until_two_seconds_after_the_bite() {
    Round arcade = zombiesArrivingApart(2, new Milliseconds(500), TO_THE_RIGHT);
    advanceInSteps(arcade, START, FIRST_BITE);
    Moment sideBite = FIRST_BITE.plus(BITE_PROTECTION);

    assertThat(advanceInSteps(arcade, FIRST_BITE.plus(FRAME), new Moment(19_975)))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_BITE, Sound.PLAYER_HURT);
    assertThat(arcade.status(new Moment(19_975)).health()).isEqualTo(new PlayerHealth(2));
    assertThat(arcade.advance(sideBite, LOOKING_AWAY))
        .containsSubsequence(
            SoundCue.at(Sound.ZOMBIE_BITE, new Position(10.5, 10)),
            SoundCue.atListener(Sound.PLAYER_HURT));
    assertThat(arcade.status(sideBite).health()).isEqualTo(new PlayerHealth(1));
  }

  @Test
  void a_close_zombie_fifty_degrees_beside_the_biter_is_shoved_along() {
    FixedRandomness randomness = new FixedRandomness(50.0 / 360);
    Round arcade = zombiesArrivingApart(2, new Milliseconds(5000), randomness);
    randomness.settleOn(AHEAD);
    Moment bite = new Moment(23_000);

    assertThat(advanceInSteps(arcade, START, bite))
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.ZOMBIE_BITE);
    assertThat(advanceInSteps(arcade, bite.plus(FRAME), new Moment(30_000)))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_BITE);
  }

  @Test
  void a_close_zombie_seventy_degrees_beside_the_biter_is_not_shoved_and_bites_later() {
    FixedRandomness randomness = new FixedRandomness(70.0 / 360);
    Round arcade = zombiesArrivingApart(2, new Milliseconds(1000), randomness);
    randomness.settleOn(AHEAD);
    Moment bite = new Moment(19_000);
    Moment sideBite = bite.plus(BITE_PROTECTION);

    assertThat(advanceInSteps(arcade, START, bite))
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.ZOMBIE_BITE);
    assertThat(advanceInSteps(arcade, bite.plus(FRAME), new Moment(20_975)))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_BITE);
    assertThat(arcade.advance(sideBite, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .contains(Sound.ZOMBIE_BITE);
    assertThat(arcade.status(sideBite).health()).isEqualTo(new PlayerHealth(1));
  }

  @Test
  void the_fatal_bite_is_followed_by_no_shove() {
    Round arcade = bittenToDeath();

    assertThat(arcade.advance(THIRD_BITE.plus(SHOVE_DELAY), LOOKING_AWAY)).isEmpty();
  }

  @Test
  void of_two_zombies_from_the_same_direction_in_one_frame_only_the_first_bites() {
    Round arcade = zombiesArrivingApart(2, new Milliseconds(0), AHEAD);
    arcade.advance(START, LOOKING_AWAY);

    assertThat(arcade.advance(FIRST_BITE, LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .containsOnlyOnce(Sound.ZOMBIE_BITE, Sound.PLAYER_HURT);
    assertThat(arcade.status(FIRST_BITE).health()).isEqualTo(new PlayerHealth(2));
  }

  private static void biteToDeath(Round arcade, Moment appeared) {
    arcade.advance(appeared, LOOKING_AWAY);
    arcade.advance(appeared.plus(new Milliseconds(18_000)), LOOKING_AWAY);
    arcade.advance(appeared.plus(new Milliseconds(18_500)), LOOKING_AWAY);
    arcade.advance(appeared.plus(new Milliseconds(26_000)), LOOKING_AWAY);
    arcade.advance(appeared.plus(new Milliseconds(26_500)), LOOKING_AWAY);
    assertThat(arcade.advance(appeared.plus(new Milliseconds(34_000)), LOOKING_AWAY))
        .containsExactly(SoundCue.atListener(Sound.PLAYER_DEATH));
  }

  private static Round bittenToDeath() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.advance(FIRST_BITE, LOOKING_AWAY);
    arcade.advance(FIRST_BITE.plus(SHOVE_DELAY), LOOKING_AWAY);
    arcade.advance(SECOND_BITE, LOOKING_AWAY);
    arcade.advance(SECOND_BITE.plus(SHOVE_DELAY), LOOKING_AWAY);
    assertThat(arcade.advance(THIRD_BITE, LOOKING_AWAY))
        .containsExactly(SoundCue.atListener(Sound.PLAYER_DEATH));
    return arcade;
  }

  private static Round soloArcade() {
    return soloArcade(new FixedRandomness(0));
  }

  private static Round soloArcade(Randomness randomness) {
    RoundRules arcade = ZombieArcade.rules();
    RoundRules oneAtATime =
        new RoundRules(
            arcade.arena(),
            arcade.player(),
            arcade.enemySpawn(),
            arcade.zombies(),
            arcade.dogs(),
            SpawnSchedule.only(
                EnemyKind.ZOMBIE, 1, new Milliseconds(3000), new Milliseconds(10_000)),
            arcade.killsToClear(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty());
    return Round.under(oneAtATime, START, randomness);
  }

  private static Round zombiesArrivingApart(
      int zombies, Milliseconds apart, double laterDirectionFraction) {
    FixedRandomness randomness = new FixedRandomness(AHEAD);
    Round round = zombiesArrivingApart(zombies, apart, randomness);
    randomness.settleOn(laterDirectionFraction);
    return round;
  }

  private static Round zombiesArrivingApart(
      int zombies, Milliseconds apart, FixedRandomness randomness) {
    RoundRules arcade = ZombieArcade.rules();
    RoundRules evenlyPaced =
        new RoundRules(
            arcade.arena(),
            arcade.player(),
            arcade.enemySpawn(),
            arcade.zombies(),
            arcade.dogs(),
            SpawnSchedule.only(EnemyKind.ZOMBIE, zombies, apart, apart),
            arcade.killsToClear(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty());
    return Round.under(evenlyPaced, START, randomness);
  }

  private static Round standingHorde() {
    RoundRules arcade = ZombieArcade.rules();
    RoundRules standing =
        new RoundRules(
            arcade.arena(),
            arcade.player(),
            arcade.enemySpawn(),
            ZombieKind.tutorial(),
            arcade.dogs(),
            arcade.schedule(),
            arcade.killsToClear(),
            Optional.empty(),
            Optional.empty(),
            Optional.empty());
    return Round.under(standing, START, new FixedRandomness(0));
  }

  private static long moansIn(List<SoundCue> cues) {
    return cues.stream().filter(cue -> cue.sound() == Sound.ZOMBIE_MOAN_1).count();
  }

  private static List<SoundCue> advanceInSteps(Round round, Moment from, Moment until) {
    List<SoundCue> cues = new ArrayList<>();
    for (Moment frame = from; !frame.hasReached(until); frame = frame.plus(FRAME)) {
      cues.addAll(round.advance(frame, LOOKING_AWAY));
    }
    cues.addAll(round.advance(until, LOOKING_AWAY));
    return cues;
  }

  private static void killArcadeZombie(Round arcade) {
    arcade.advance(START, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, START);
    arcade.advance(ARCADE_FLIGHT_END, LOOKING_AWAY);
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
      round.advance(shot, LOOKING_AWAY);
      round.shoot(STRAIGHT_AHEAD, shot);
      latest = shot.plus(TUTORIAL_FLIGHT_TIMES.get(killsSoFar));
      killsSoFar++;
      round.advance(latest, LOOKING_AWAY);
    }
  }

  @Test
  void a_zombie_knocked_against_the_wall_bumps_into_it_after_its_flight() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.shoot(STRAIGHT_AHEAD, SHOTGUN_READY);

    assertThat(arcade.advance(new Moment(975), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .contains(Sound.BODY_IMPACT)
        .doesNotContain(Sound.WALL_BUMP);
    assertThat(arcade.advance(new Moment(1274), LOOKING_AWAY))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.WALL_BUMP);
    assertThat(arcade.advance(new Moment(1275), LOOKING_AWAY))
        .contains(SoundCue.at(Sound.WALL_BUMP, new Position(10, 19.7)));
  }

  @Test
  void a_zombie_knocked_back_in_the_open_does_not_bump() {
    Round arcade = soloArcade();
    arcade.advance(START, LOOKING_AWAY);
    arcade.switchWeapon(START);
    arcade.advance(MIDWAY, LOOKING_AWAY);
    arcade.shoot(STRAIGHT_AHEAD, MIDWAY);

    assertThat(advanceInSteps(arcade, MIDWAY, new Moment(6000)))
        .extracting(SoundCue::sound)
        .contains(Sound.BODY_IMPACT)
        .doesNotContain(Sound.WALL_BUMP);
  }
}
