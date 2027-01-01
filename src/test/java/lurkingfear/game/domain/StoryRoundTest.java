package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class StoryRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle NORTH = new Angle(0);
  private static final Angle EAST = new Angle(90);
  private static final Angle SOUTH = new Angle(180);
  private static final Angle WEST = new Angle(-90);
  private static final Angle SHALLOW_ALONG_THE_EAST_WALL = new Angle(160);
  private static final Angle STEEP_TOWARDS_THE_EAST_WALL = new Angle(120);
  private static final Milliseconds FRAME = new Milliseconds(100);
  private static final Position START_SPOT = new Position(7.5, 9.5);
  private static final Position TUTORIAL_START = new Position(1.5, 0.5);
  private static final Position ROOM_MIDDLE = new Position(7.5, 7.5);
  private static final Position ZOMBIE_SPOT = new Position(0.5, 0.5);
  private static final Position EXIT_CENTER = new Position(0.5, 1.5);
  private static final Position BOTTOM_RIGHT_CORNER = new Position(8.5, 0.5);
  private static final Position LOW_IN_THE_CORRIDOR = new Position(8.5, 1.5);
  private static final Position NEXT_TO_THE_ZOMBIE = new Position(1.5, 0.5);
  private static final Angle TOWARDS_THE_ZOMBIE = START_SPOT.bearingTo(ZOMBIE_SPOT);

  private final Round story = BareLevelOne.round(START, new FixedRandomness(0));
  private final Round inTheRoom = Round.under(placedAt(ROOM_MIDDLE), START, new FixedRandomness(0));

  @Test
  void walking_moves_the_player_at_one_meter_per_second_in_the_aimed_direction() {
    story.startWalking(START, WalkDirection.FORWARD);

    story.advance(new Moment(1000), SOUTH);

    assertThat(story.playerPosition().rightMeters()).isCloseTo(7.5, within(1e-9));
    assertThat(story.playerPosition().aheadMeters()).isCloseTo(8.5, within(1e-9));
  }

  @Test
  void the_start_tile_is_revealed_when_the_round_begins() {
    assertThat(story.exploredMap().revealedFloor())
        .containsExactlyInAnyOrder(
            new Tile(6, 9),
            new Tile(7, 9),
            new Tile(8, 9),
            new Tile(6, 8),
            new Tile(7, 8),
            new Tile(8, 8));
  }

  @Test
  void walking_reveals_the_tiles_along_the_way() {
    story.startWalking(START, WalkDirection.FORWARD);

    story.advance(new Moment(1500), SOUTH);

    assertThat(story.exploredMap().revealedFloor())
        .contains(new Tile(6, 7), new Tile(7, 7), new Tile(8, 7));
  }

  @Test
  void stopping_holds_the_player_where_they_are() {
    story.startWalking(START, WalkDirection.FORWARD);
    story.advance(new Moment(500), SOUTH);

    story.stopWalking();
    story.advance(new Moment(2000), SOUTH);

    assertThat(story.playerPosition().aheadMeters()).isCloseTo(9.0, within(1e-9));
  }

  @Test
  void rounds_without_a_walking_pace_do_not_walk() {
    Round tutorial = Round.tutorial(START, new FixedRandomness(0));

    tutorial.startWalking(START, WalkDirection.FORWARD);
    tutorial.advance(new Moment(1000), NORTH);

    assertThat(tutorial.allowsWalking()).isFalse();
    assertThat(tutorial.playerPosition()).isEqualTo(TUTORIAL_START);
  }

  @Test
  void the_first_step_sounds_at_once_and_then_every_half_second() {
    story.startWalking(START, WalkDirection.FORWARD);

    assertThat(sounds(story.advance(START, NORTH))).contains(Sound.PLAYER_STEP_1);
    assertThat(sounds(story.advance(new Moment(499), NORTH)))
        .doesNotContainAnyElementsOf(Sound.PLAYER_STEPS);
    assertThat(story.advance(new Moment(500), NORTH))
        .contains(SoundCue.atListener(Sound.PLAYER_STEP_1));
  }

  @Test
  void walking_backward_moves_the_player_away_from_the_aim_at_half_the_pace() {
    story.startWalking(START, WalkDirection.BACKWARD);

    story.advance(new Moment(1000), NORTH);

    assertThat(story.playerPosition().rightMeters()).isCloseTo(7.5, within(1e-9));
    assertThat(story.playerPosition().aheadMeters()).isCloseTo(9.0, within(1e-9));
  }

  @Test
  void backward_steps_sound_every_three_quarters_of_a_second() {
    story.startWalking(START, WalkDirection.BACKWARD);

    assertThat(sounds(story.advance(START, SOUTH))).contains(Sound.PLAYER_STEP_1);
    assertThat(sounds(story.advance(new Moment(749), SOUTH)))
        .doesNotContainAnyElementsOf(Sound.PLAYER_STEPS);
    assertThat(sounds(story.advance(new Moment(750), SOUTH))).contains(Sound.PLAYER_STEP_1);
  }

  @Test
  void backing_head_on_into_a_wall_bumps_at_once_and_with_every_further_step() {
    inTheRoom.startWalking(START, WalkDirection.BACKWARD);
    List<Sound> approach = sounds(advanceInSteps(inTheRoom, START, new Moment(4700), NORTH));

    List<Sound> pressing =
        sounds(advanceInSteps(inTheRoom, new Moment(4800), new Moment(7800), NORTH));

    assertThat(approach).doesNotContain(Sound.WALL_BUMP);
    assertThat(pressing).filteredOn(Sound.WALL_BUMP::equals).hasSize(4);
    assertThat(pressing).filteredOn(Sound.PLAYER_STEPS::contains).hasSize(4);
    assertThat(inTheRoom.playerPosition().aheadMeters()).isCloseTo(5.1, within(1e-9));
  }

  @Test
  void the_steps_vary_at_random() {
    Round walker = BareLevelOne.round(START, new FixedRandomness(0.9));
    walker.startWalking(START, WalkDirection.FORWARD);

    assertThat(sounds(walker.advance(START, NORTH))).contains(Sound.PLAYER_STEP_3);
  }

  @Test
  void standing_still_makes_no_steps() {
    story.startWalking(START, WalkDirection.FORWARD);
    story.advance(START, NORTH);
    story.stopWalking();

    assertThat(sounds(story.advance(new Moment(1000), NORTH)))
        .doesNotContainAnyElementsOf(Sound.PLAYER_STEPS);
  }

  @Test
  void pressing_head_on_against_a_wall_bumps_with_every_step() {
    inTheRoom.startWalking(START, WalkDirection.FORWARD);
    List<Sound> approach = sounds(advanceInSteps(inTheRoom, START, new Moment(2400), SOUTH));

    List<Sound> pressing =
        sounds(advanceInSteps(inTheRoom, new Moment(2500), new Moment(5000), SOUTH));

    assertThat(approach).doesNotContain(Sound.WALL_BUMP);
    assertThat(pressing).filteredOn(Sound.WALL_BUMP::equals).hasSize(6);
    assertThat(pressing).filteredOn(Sound.PLAYER_STEPS::contains).hasSize(6);
    assertThat(inTheRoom.playerPosition().aheadMeters()).isCloseTo(5.1, within(1e-9));
  }

  @Test
  void a_first_contact_on_a_step_bumps_only_once() {
    inTheRoom.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(inTheRoom, START, new Moment(2400), SOUTH);

    List<Sound> heard = sounds(inTheRoom.advance(new Moment(2500), SOUTH));

    assertThat(heard).containsOnlyOnce(Sound.WALL_BUMP);
    assertThat(heard).containsAnyElementsOf(Sound.PLAYER_STEPS);
  }

  @Test
  void a_first_contact_between_steps_bumps_at_once() {
    story.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(story, START, new Moment(1500), STEEP_TOWARDS_THE_EAST_WALL);

    List<Sound> heard = sounds(story.advance(new Moment(1700), STEEP_TOWARDS_THE_EAST_WALL));

    assertThat(heard).containsExactly(Sound.WALL_BUMP);
  }

  @Test
  void the_bump_sounds_again_after_a_frame_off_the_wall() {
    inTheRoom.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(inTheRoom, START, new Moment(3000), SOUTH);

    inTheRoom.advance(new Moment(3100), NORTH);

    inTheRoom.advance(new Moment(3200), SOUTH);

    assertThat(inTheRoom.advance(new Moment(3300), SOUTH))
        .contains(SoundCue.atListener(Sound.WALL_BUMP));
  }

  @Test
  void the_bump_sounds_again_after_walking_anew() {
    inTheRoom.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(inTheRoom, START, new Moment(3000), SOUTH);

    inTheRoom.stopWalking();
    inTheRoom.startWalking(new Moment(3100), WalkDirection.FORWARD);

    assertThat(inTheRoom.advance(new Moment(3200), SOUTH))
        .contains(SoundCue.atListener(Sound.WALL_BUMP));
  }

  @Test
  void sliding_along_a_wall_at_a_shallow_angle_makes_no_bump() {
    story.startWalking(START, WalkDirection.FORWARD);

    List<Sound> heard =
        sounds(advanceInSteps(story, START, new Moment(5000), SHALLOW_ALONG_THE_EAST_WALL));

    assertThat(story.playerPosition().rightMeters()).isCloseTo(8.9, within(1e-9));
    assertThat(heard).doesNotContain(Sound.WALL_BUMP);
  }

  @Test
  void turning_towards_the_wall_while_sliding_along_it_bumps_from_the_next_step_on() {
    story.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(story, START, new Moment(5000), SHALLOW_ALONG_THE_EAST_WALL);

    List<Sound> turning = sounds(advanceInSteps(story, new Moment(5100), new Moment(5400), EAST));
    List<Sound> pressing = sounds(story.advance(new Moment(5500), EAST));

    assertThat(turning).doesNotContain(Sound.WALL_BUMP);
    assertThat(pressing).containsOnlyOnce(Sound.WALL_BUMP);
  }

  @Test
  void running_into_a_wall_at_a_steep_slant_bumps_at_once_and_with_every_further_step() {
    story.startWalking(START, WalkDirection.FORWARD);

    List<Sound> heard =
        sounds(advanceInSteps(story, START, new Moment(3000), STEEP_TOWARDS_THE_EAST_WALL));

    assertThat(story.playerPosition().rightMeters()).isCloseTo(8.9, within(1e-9));
    assertThat(heard).filteredOn(Sound.WALL_BUMP::equals).hasSize(4);
  }

  @Test
  void the_walls_hum_around_the_player() {
    story.startWalking(START, WalkDirection.FORWARD);
    story.advance(new Moment(2000), EAST);

    assertThat(story.wallHums())
        .isNotEmpty()
        .isEqualTo(BareLevelOne.ARENA.wallHumsAround(story.playerPosition()));
  }

  @Test
  void rounds_without_walking_do_not_hum() {
    assertThat(Round.tutorial(START, new FixedRandomness(0)).wallHums()).isEmpty();
    assertThat(Round.arcade(START, new FixedRandomness(0)).wallHums()).isEmpty();
  }

  @Test
  void the_tutorial_and_the_arcade_have_no_ambience() {
    assertThat(Round.tutorial(START, new FixedRandomness(0)).ambience()).isEmpty();
    assertThat(Round.arcade(START, new FixedRandomness(0)).ambience()).isEmpty();
  }

  @Test
  void at_the_start_the_windows_and_neon_tubes_within_eight_meters_sound_around_the_player() {
    List<AmbientSound> ambience = story.ambience();

    assertThat(ambience)
        .extracting(AmbientSound::fixture)
        .containsExactlyInAnyOrder(
            Fixture.window(new Tile(6, 9), WallFace.Side.NORTH),
            Fixture.window(new Tile(8, 7), WallFace.Side.EAST),
            Fixture.window(new Tile(8, 2), WallFace.Side.EAST),
            Fixture.neonTube(new Tile(6, 8)),
            Fixture.neonTube(new Tile(7, 8)),
            Fixture.neonTube(new Tile(6, 6)),
            Fixture.neonTube(new Tile(7, 6)));
    assertThat(ambience)
        .allSatisfy(sound ->
            assertThat(sound.loudness()).isEqualTo(sound.fixture().loudnessFor(START_SPOT)));
  }

  @Test
  void a_fixture_behind_a_wall_sounds_muffled_and_one_in_sight_clear() {
    Round inTheCorridor = Round.under(placedAt(LOW_IN_THE_CORRIDOR), START, new FixedRandomness(0));
    Fixture tubeInTheHall = Fixture.neonTube(new Tile(4, 0));
    Fixture windowAside = Fixture.window(new Tile(8, 2), WallFace.Side.EAST);

    assertThat(inTheCorridor.ambience())
        .contains(
            new AmbientSound(tubeInTheHall, tubeInTheHall.loudnessFor(LOW_IN_THE_CORRIDOR), true),
            new AmbientSound(windowAside, windowAside.loudnessFor(LOW_IN_THE_CORRIDOR), false));
  }

  @Test
  void the_ambience_follows_the_player_into_the_corridor() {
    story.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(story, START, new Moment(1000), EAST);
    advanceInSteps(story, new Moment(1100), new Moment(6000), SOUTH);
    Position inTheCorridor = story.playerPosition();

    List<AmbientSound> ambience = story.ambience();

    assertThat(ambience).isEqualTo(BareLevelOne.ARENA.ambienceAround(inTheCorridor));
    assertThat(ambience)
        .extracting(AmbientSound::fixture)
        .contains(
            Fixture.window(new Tile(6, 0), WallFace.Side.SOUTH), Fixture.neonTube(new Tile(4, 0)))
        .doesNotContain(Fixture.neonTube(new Tile(0, 0)), Fixture.drip(new Tile(8, 0)));
    assertThat(ambience)
        .filteredOn(sound -> sound.fixture().equals(Fixture.neonTube(new Tile(8, 1))))
        .singleElement()
        .extracting(AmbientSound::muffled)
        .isEqualTo(false);
    assertThat(ambience)
        .filteredOn(
            sound -> sound.fixture().equals(Fixture.window(new Tile(2, 0), WallFace.Side.SOUTH)))
        .singleElement()
        .extracting(AmbientSound::muffled)
        .isEqualTo(true);
  }

  @Test
  void the_ambience_falls_silent_when_the_round_is_over() {
    Round nearTheExit =
        Round.under(withoutEnemies(placedAt(ZOMBIE_SPOT)), START, new FixedRandomness(0));
    nearTheExit.startWalking(START, WalkDirection.FORWARD);

    advanceInSteps(nearTheExit, START, new Moment(1600), NORTH);

    assertThat(nearTheExit.ambience()).isEmpty();
  }

  @Test
  void each_neon_tube_nearby_flickers_after_its_pause_and_again_after_a_new_one() {
    Fixture tube = Fixture.neonTube(new Tile(7, 8));
    SoundCue flicker =
        SoundCue.at(Sound.NEON_FLICKER_1, tube.spot()).quieter(tube.loudnessFor(START_SPOT));

    assertThat(advanceInSteps(story, START, new Moment(3900), NORTH)).doesNotContain(flicker);
    assertThat(story.advance(new Moment(4000), NORTH)).contains(flicker);
    assertThat(advanceInSteps(story, new Moment(4100), new Moment(7900), NORTH))
        .doesNotContain(flicker);
    assertThat(story.advance(new Moment(8000), NORTH)).contains(flicker);
  }

  @Test
  void the_flicker_pause_and_sound_are_drawn_at_random() {
    Round late = BareLevelOne.round(START, new FixedRandomness(0.999));
    Fixture tube = Fixture.neonTube(new Tile(6, 8));

    assertThat(sounds(advanceInSteps(late, START, new Moment(11_900), NORTH)))
        .doesNotContainAnyElementsOf(Sound.NEON_FLICKERS);
    assertThat(late.advance(new Moment(12_000), NORTH))
        .contains(
            SoundCue.at(Sound.NEON_FLICKER_2, tube.spot()).quieter(tube.loudnessFor(START_SPOT)));
  }

  @Test
  void a_flicker_behind_a_wall_sounds_muffled() {
    Round inTheCorridor = Round.under(placedAt(LOW_IN_THE_CORRIDOR), START, new FixedRandomness(0));
    Fixture tube = Fixture.neonTube(new Tile(4, 0));

    assertThat(advanceInSteps(inTheCorridor, START, new Moment(4000), NORTH))
        .contains(
            SoundCue.at(Sound.NEON_FLICKER_1, tube.spot())
                .quieter(tube.loudnessFor(LOW_IN_THE_CORRIDOR))
                .behindWall());
  }

  @Test
  void the_drip_drips_in_the_bottom_right_corner_after_its_pause() {
    Position halfwayDown = new Position(8.5, 4.5);
    Round inTheCorridor = Round.under(placedAt(halfwayDown), START, new FixedRandomness(0));

    assertThat(sounds(inTheCorridor.advance(new Moment(1400), NORTH)))
        .doesNotContainAnyElementsOf(Sound.DRIPS);
    assertThat(inTheCorridor.advance(new Moment(1500), NORTH))
        .contains(SoundCue.at(Sound.DRIP_1, BOTTOM_RIGHT_CORNER).quieter(new Loudness(0.5)));
  }

  @Test
  void a_drip_out_of_earshot_stays_silent_and_still_waits_for_its_next_turn() {
    story.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(story, START, new Moment(1000), EAST);

    List<SoundCue> whileFarAway = advanceInSteps(story, new Moment(1100), new Moment(2900), SOUTH);
    List<SoundCue> onItsNextTurn = story.advance(new Moment(3000), SOUTH);

    assertThat(sounds(whileFarAway)).doesNotContainAnyElementsOf(Sound.DRIPS);
    assertThat(onItsNextTurn)
        .contains(
            SoundCue.at(Sound.DRIP_1, BOTTOM_RIGHT_CORNER)
                .quieter(Fixture.drip(new Tile(8, 0)).loudnessFor(story.playerPosition())));
  }

  @Test
  void no_flicker_or_drip_sounds_after_the_round_is_over() {
    Round nearTheExit =
        Round.under(withoutEnemies(placedAt(ZOMBIE_SPOT)), START, new FixedRandomness(0));
    nearTheExit.startWalking(START, WalkDirection.FORWARD);
    advanceInSteps(nearTheExit, START, new Moment(1600), NORTH);

    assertThat(sounds(advanceInSteps(nearTheExit, new Moment(1700), new Moment(20_000), NORTH)))
        .doesNotContainAnyElementsOf(Sound.NEON_FLICKERS)
        .doesNotContainAnyElementsOf(Sound.DRIPS);
  }

  @Test
  void a_bullet_southwards_from_the_room_ends_at_the_inner_wall() {
    story.advance(START, SOUTH);
    story.shoot(SOUTH, new Moment(1000));

    List<SoundCue> heard = story.advance(new Moment(1225), SOUTH);

    assertCloseTo(sourceOf(Sound.WALL_IMPACT, heard), new Position(7.5, 5.0));
  }

  @Test
  void a_round_without_room_for_enemies_brings_none() {
    Round empty = Round.under(withoutEnemies(RoundRules.tutorial()), START, new FixedRandomness(0));

    advanceInSteps(empty, START, new Moment(60_000), NORTH);

    assertThat(empty.emitterPositions()).isEmpty();
  }

  @Test
  void the_exit_pings_at_the_start_and_then_every_three_seconds() {
    assertThat(story.advance(START, NORTH))
        .contains(SoundCue.muffledAt(Sound.EXIT_PING, EXIT_CENTER));
    assertThat(sounds(story.advance(new Moment(2999), NORTH))).doesNotContain(Sound.EXIT_PING);
    assertThat(story.advance(new Moment(3000), NORTH))
        .contains(SoundCue.muffledAt(Sound.EXIT_PING, EXIT_CENTER));
  }

  @Test
  void the_exit_pings_clearly_when_nothing_stands_between() {
    Round belowTheExit =
        Round.under(withoutEnemies(placedAt(ZOMBIE_SPOT)), START, new FixedRandomness(0));

    assertThat(belowTheExit.advance(START, NORTH))
        .contains(SoundCue.at(Sound.EXIT_PING, EXIT_CENTER));
  }

  @Test
  void entering_the_exit_ends_the_round_at_once() {
    Round nearTheExit =
        Round.under(withoutEnemies(placedAt(ZOMBIE_SPOT)), START, new FixedRandomness(0));
    nearTheExit.startWalking(START, WalkDirection.FORWARD);

    advanceInSteps(nearTheExit, START, new Moment(1600), NORTH);

    assertThat(nearTheExit.ending()).contains(RoundEnding.EXIT_REACHED);
    assertThat(nearTheExit.statisticsDue(new Moment(1600))).isTrue();
    assertThat(nearTheExit.wallHums()).isEmpty();
    assertThat(nearTheExit.allowsWalking()).isFalse();
  }

  @Test
  void reaching_the_exit_drops_bullets_in_flight() {
    Round nearTheExit =
        Round.under(
            withoutEnemies(placedAt(new Position(0.5, 0.85))), START, new FixedRandomness(0));
    nearTheExit.advance(START, EAST);
    nearTheExit.shoot(EAST, new Moment(1000));
    nearTheExit.startWalking(new Moment(1000), WalkDirection.FORWARD);

    nearTheExit.advance(new Moment(1200), NORTH);

    assertThat(nearTheExit.ending()).contains(RoundEnding.EXIT_REACHED);
    assertThat(sounds(advanceInSteps(nearTheExit, new Moment(1300), new Moment(3000), NORTH)))
        .isEmpty();
  }

  @Test
  void a_single_zombie_stands_on_its_tile_and_no_other_follows_its_death() {
    Round inTheCorner = Round.under(placedAt(BOTTOM_RIGHT_CORNER), START, new FixedRandomness(0));
    assertThat(inTheCorner.emitterPositions().values()).containsExactly(ZOMBIE_SPOT);
    inTheCorner.advance(START, WEST);

    inTheCorner.shoot(WEST, new Moment(1000));
    List<SoundCue> heard = advanceInSteps(inTheCorner, new Moment(1000), new Moment(60_000), WEST);

    assertThat(sounds(heard)).contains(Sound.ZOMBIE_DEATH);
    assertThat(inTheCorner.emitterPositions()).isEmpty();
  }

  @Test
  void the_sleeping_zombie_moans_muffled_behind_the_walls() {
    assertThat(story.advance(START, NORTH))
        .contains(SoundCue.muffledAt(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_SHUFFLE_1);
  }

  @Test
  void the_zombie_in_sight_moans_clearly() {
    Round inTheCorner = Round.under(placedAt(BOTTOM_RIGHT_CORNER), START, new FixedRandomness(0));

    assertThat(inTheCorner.advance(START, WEST))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT));
  }

  @Test
  void the_aim_assist_ignores_a_zombie_behind_the_wall() {
    story.advance(START, WEST);

    assertThat(sounds(story.advance(new Moment(100), TOWARDS_THE_ZOMBIE)))
        .noneMatch(Sound::isAimAssist);
  }

  @Test
  void the_aim_assist_finds_the_zombie_in_sight() {
    Round inTheCorner = Round.under(placedAt(BOTTOM_RIGHT_CORNER), START, new FixedRandomness(0));
    inTheCorner.advance(START, EAST);

    assertThat(sounds(inTheCorner.advance(new Moment(100), WEST))).anyMatch(Sound::isAimAssist);
  }

  @Test
  void a_bullet_aimed_at_the_zombie_through_the_wall_does_not_hit() {
    story.advance(START, WEST);
    story.shoot(TOWARDS_THE_ZOMBIE, new Moment(1000));

    assertThat(sounds(advanceInSteps(story, new Moment(1000), new Moment(3000), WEST)))
        .doesNotContain(Sound.BODY_IMPACT, Sound.HEADSHOT)
        .contains(Sound.WALL_IMPACT);
  }

  @Test
  void level_two_starts_with_three_zombies_on_their_tiles_and_brings_no_more() {
    Round level = Round.story(StoryLevel.TWO, START, new FixedRandomness(0));

    advanceInSteps(level, START, new Moment(60_000), NORTH);

    assertThat(level.emitterPositions().values())
        .containsExactlyInAnyOrderElementsOf(levelTwoZombieSpots());
  }

  @Test
  void level_two_brings_all_three_zombies_within_the_first_frames_at_the_start() {
    Round level = Round.story(StoryLevel.TWO, START, new FixedRandomness(0));

    level.advance(START, NORTH);
    level.advance(START, NORTH);

    assertThat(level.emitterPositions().values())
        .containsExactlyInAnyOrderElementsOf(levelTwoZombieSpots());
  }

  @Test
  void in_level_two_only_the_zombie_in_sight_wakes_and_none_follows_its_death() {
    List<Position> spots = levelTwoZombieSpots();
    Position westernZombie = spots.get(2);
    Position eastOfIt = new Position(westernZombie.rightMeters() + 6, westernZombie.aheadMeters());
    Round level = Round.under(placedAt(StoryLevel.TWO, eastOfIt), START, new FixedRandomness(0));

    advanceInSteps(level, START, new Moment(1000), WEST);

    assertThat(level.emitterPositions().values())
        .hasSize(3)
        .contains(spots.get(0), spots.get(1))
        .doesNotContain(westernZombie);

    List<SoundCue> heard = new ArrayList<>();
    for (long shot = 1000; shot < 10_000 && level.emitterPositions().size() == 3; shot += 1000) {
      heard.addAll(level.shoot(WEST, new Moment(shot)));
      heard.addAll(advanceInSteps(level, new Moment(shot), new Moment(shot + 900), WEST));
    }
    advanceInSteps(level, new Moment(10_000), new Moment(60_000), WEST);

    assertThat(sounds(heard)).contains(Sound.ZOMBIE_DEATH);
    assertThat(level.emitterPositions().values())
        .containsExactlyInAnyOrder(spots.get(0), spots.get(1));
  }

  private static final Loadout CARRIED = new Loadout(WeaponKind.SHOTGUN, 6, 2, new PlayerHealth(1));

  @Test
  void a_round_starts_with_the_loadout_carried_in() {
    Round level = Round.story(StoryLevel.TWO, START, new FixedRandomness(0), CARRIED);

    assertThat(level.status(START))
        .isEqualTo(
            new PlayerStatus(new WeaponStatus(WeaponKind.SHOTGUN, 2, false), new PlayerHealth(1)));

    level.switchWeapon(START);

    assertThat(level.status(new Moment(500)).weapon())
        .isEqualTo(new WeaponStatus(WeaponKind.PISTOL, 6, false));
  }

  @Test
  void with_one_bite_left_the_heart_beats_at_once_and_then_every_eight_hundred_milliseconds() {
    Round level = Round.story(StoryLevel.TWO, START, new FixedRandomness(0), CARRIED);

    assertThat(sounds(level.advance(START, NORTH))).contains(Sound.HEARTBEAT);
    assertThat(sounds(advanceInSteps(level, new Moment(100), new Moment(700), NORTH)))
        .doesNotContain(Sound.HEARTBEAT);
    assertThat(sounds(level.advance(new Moment(800), NORTH))).contains(Sound.HEARTBEAT);
  }

  @Test
  void with_full_health_the_heart_stays_quiet_at_the_start() {
    assertThat(sounds(advanceInSteps(story, START, new Moment(5000), NORTH)))
        .doesNotContain(Sound.HEARTBEAT);
  }

  @Test
  void the_loadout_at_the_exit_counts_a_running_reload_as_a_full_magazine() {
    Round nearTheExit =
        Round.under(
            withoutEnemies(placedAt(ZOMBIE_SPOT)),
            START,
            new FixedRandomness(0),
            new Loadout(WeaponKind.PISTOL, 4, 3, new PlayerHealth(2)));
    nearTheExit.advance(START, NORTH);
    nearTheExit.reload(START);
    nearTheExit.startWalking(START, WalkDirection.FORWARD);

    advanceInSteps(nearTheExit, START, new Moment(1600), NORTH);

    assertThat(nearTheExit.ending()).contains(RoundEnding.EXIT_REACHED);
    assertThat(nearTheExit.loadout(new Moment(1600)))
        .isEqualTo(new Loadout(WeaponKind.PISTOL, 15, 3, new PlayerHealth(2)));
  }

  private static List<Position> levelTwoZombieSpots() {
    Arena arena = Arena.storyLevelTwo();
    return arena.tilesMarked(TileMark.ZOMBIE).stream().map(arena::centerOf).toList();
  }

  private static RoundRules placedAt(Position player) {
    return placedAt(BareLevelOne.rules(), player);
  }

  private static RoundRules placedAt(StoryLevel level, Position player) {
    return placedAt(RoundRules.story(level), player);
  }

  private static RoundRules placedAt(RoundRules story, Position player) {
    return new RoundRules(
        story.arena(),
        player,
        story.enemySpawn(),
        story.zombies(),
        story.dogs(),
        story.schedule(),
        story.killsToClear(),
        story.mostEnemiesInAll(),
        story.walkingPace(),
        story.exit());
  }

  private static RoundRules withoutEnemies(RoundRules rules) {
    return new RoundRules(
        rules.arena(),
        rules.player(),
        rules.enemySpawn(),
        rules.zombies(),
        rules.dogs(),
        rules.schedule(),
        rules.killsToClear(),
        Optional.of(0),
        rules.walkingPace(),
        rules.exit());
  }

  private static List<SoundCue> advanceInSteps(Round round, Moment from, Moment until, Angle aim) {
    List<SoundCue> heard = new ArrayList<>();
    for (Moment now = from; until.hasReached(now); now = now.plus(FRAME)) {
      heard.addAll(round.advance(now, aim));
    }
    return heard;
  }

  private static Position sourceOf(Sound sound, List<SoundCue> heard) {
    return heard.stream()
        .filter(cue -> cue.sound() == sound)
        .findFirst()
        .flatMap(SoundCue::source)
        .orElseThrow(() -> new AssertionError(sound + " never sounded"));
  }

  private static void assertCloseTo(Position actual, Position expected) {
    assertThat(actual.rightMeters()).isCloseTo(expected.rightMeters(), within(1e-9));
    assertThat(actual.aheadMeters()).isCloseTo(expected.aheadMeters(), within(1e-9));
  }

  private static List<Sound> sounds(List<SoundCue> cues) {
    return cues.stream().map(SoundCue::sound).toList();
  }

  @Test
  void a_zombie_shoved_against_the_far_wall_bumps_into_it() {
    Round atTheEnd = Round.under(placedAt(NEXT_TO_THE_ZOMBIE), START, new FixedRandomness(0));

    List<SoundCue> heard = advanceInSteps(atTheEnd, START, new Moment(2000), EAST);

    assertThat(sounds(heard)).contains(Sound.ZOMBIE_BITE);
    assertCloseTo(sourceOf(Sound.WALL_BUMP, heard), new Position(0.3, 0.5));
    assertThat(sounds(heard).indexOf(Sound.WALL_BUMP))
        .isGreaterThan(sounds(heard).indexOf(Sound.ZOMBIE_BITE));
  }

  private static final Arena LONG_CORRIDOR = Arena.drawn(List.of("0000000000"));
  private static final Position CORRIDOR_START = new Position(0.5, 0.5);
  private static final Position NEAR_ZOMBIE = new Position(3.5, 0.5);
  private static final Position FAR_ZOMBIE = new Position(6.5, 0.5);
  private static final Angle HEAD_ON = EAST;
  private static final ZombieRevival ALWAYS_AFTER_TEN_SECONDS =
      new ZombieRevival(1.0, new Milliseconds(10_000), new Milliseconds(10_000), 2, 1, 4);

  @Test
  void a_story_zombie_shot_in_the_body_dies_and_falls_but_stays_lying_in_the_round() {
    Round round = corridorWithRisingZombies(new Speed(0), NEAR_ZOMBIE);
    round.advance(START, EAST);

    round.shoot(bodyShotAt(NEAR_ZOMBIE), new Moment(1000));
    List<SoundCue> heard = advanceInSteps(round, new Moment(1000), new Moment(3000), EAST);

    assertThat(sounds(heard))
        .contains(Sound.BODY_IMPACT, Sound.ZOMBIE_DEATH, Sound.ZOMBIE_FALL)
        .doesNotContain(Sound.HEADSHOT);
    assertThat(round.emitterPositions().values()).containsExactly(NEAR_ZOMBIE);
  }

  @Test
  void a_zombie_shot_in_the_body_rises_ten_seconds_later() {
    Round round = corridorWithRisingZombies(new Speed(0), NEAR_ZOMBIE);
    round.advance(START, EAST);
    round.shoot(bodyShotAt(NEAR_ZOMBIE), new Moment(1000));

    assertThat(sounds(advanceInSteps(round, new Moment(1000), new Moment(10_900), EAST)))
        .doesNotContain(Sound.ZOMBIE_RISE);
    assertThat(advanceInSteps(round, new Moment(11_000), new Moment(12_000), EAST))
        .contains(SoundCue.at(Sound.ZOMBIE_RISE, NEAR_ZOMBIE));
  }

  @Test
  void a_zombie_lying_when_the_exit_is_reached_is_no_kill() {
    Round round = corridorWithRisingZombies(new Speed(0), NEAR_ZOMBIE);
    round.advance(START, EAST);
    round.shoot(bodyShotAt(NEAR_ZOMBIE), new Moment(1000));
    advanceInSteps(round, new Moment(1000), new Moment(1500), EAST);

    round.startWalking(new Moment(1500), WalkDirection.FORWARD);
    List<SoundCue> heard = walkUntilOver(round, new Moment(1500), new Moment(11_000));

    assertThat(sounds(heard)).doesNotContain(Sound.ZOMBIE_RISE);
    assertThat(round.ending()).contains(RoundEnding.EXIT_REACHED);
    assertThat(round.statistics().kills().total()).isZero();
  }

  @Test
  void a_zombie_shot_in_the_head_counts_as_a_kill_at_once_and_never_rises() {
    Round round = corridorWithRisingZombies(new Speed(0), NEAR_ZOMBIE);
    round.advance(START, EAST);

    round.shoot(HEAD_ON, new Moment(1000));
    List<SoundCue> heard = advanceInSteps(round, new Moment(1000), new Moment(1500), EAST);
    round.startWalking(new Moment(1500), WalkDirection.FORWARD);
    heard.addAll(walkUntilOver(round, new Moment(1500), new Moment(20_000)));

    assertThat(sounds(heard)).contains(Sound.HEADSHOT).doesNotContain(Sound.ZOMBIE_RISE);
    assertThat(round.statistics().kills().total()).isEqualTo(1);
  }

  @Test
  void a_zombie_that_rose_twice_counts_as_a_kill_when_it_falls_the_third_time() {
    Round round = corridorWithRisingZombies(new Speed(0), NEAR_ZOMBIE);
    round.advance(START, EAST);
    List<SoundCue> heard = new ArrayList<>();

    for (long shot : List.of(1000L, 14_000L, 27_000L)) {
      heard.addAll(round.shoot(bodyShotAt(NEAR_ZOMBIE), new Moment(shot)));
      heard.addAll(advanceInSteps(round, new Moment(shot), new Moment(shot + 12_900), EAST));
    }

    assertThat(sounds(heard).stream().filter(sound -> sound == Sound.ZOMBIE_DEATH)).hasSize(3);
    assertThat(sounds(heard).stream().filter(sound -> sound == Sound.ZOMBIE_RISE)).hasSize(2);
    assertThat(round.emitterPositions()).isEmpty();

    round.startWalking(new Moment(40_000), WalkDirection.FORWARD);
    walkUntilOver(round, new Moment(40_000), new Moment(60_000));
    assertThat(round.statistics().kills().total()).isEqualTo(1);
  }

  @Test
  void a_bullet_flies_over_a_lying_zombie_and_strikes_the_one_behind() {
    Round round = corridorWithRisingZombies(new Speed(0), NEAR_ZOMBIE, FAR_ZOMBIE);
    round.advance(START, EAST);
    round.advance(START, EAST);
    Angle throughBoth = new Angle(92);
    round.shoot(throughBoth, new Moment(1000));
    advanceInSteps(round, new Moment(1000), new Moment(2000), EAST);

    round.shoot(throughBoth, new Moment(2000));
    List<SoundCue> heard = advanceInSteps(round, new Moment(2000), new Moment(3000), EAST);

    assertThat(heard)
        .contains(
            SoundCue.at(Sound.BODY_IMPACT, FAR_ZOMBIE),
            SoundCue.at(Sound.ZOMBIE_DEATH, FAR_ZOMBIE));
  }

  @Test
  void the_aim_assist_ignores_a_lying_zombie() {
    Round round = corridorWithRisingZombies(new Speed(0), NEAR_ZOMBIE);
    round.advance(START, WEST);
    round.shoot(bodyShotAt(NEAR_ZOMBIE), new Moment(1000));
    advanceInSteps(round, new Moment(1000), new Moment(2000), WEST);

    assertThat(sounds(round.advance(new Moment(2100), EAST))).noneMatch(Sound::isAimAssist);
  }

  @Test
  void a_bite_does_not_shove_a_lying_zombie() {
    Position closeBy = new Position(2.3, 0.5);
    Position farther = new Position(5.5, 0.5);
    Round round = corridorWithRisingZombies(new Speed(0.5), closeBy, farther);
    round.advance(START, EAST);
    round.advance(START, EAST);
    round.shoot(new Angle(98.7), new Moment(1000));
    List<SoundCue> heard = advanceInSteps(round, new Moment(1000), new Moment(2000), EAST);
    assertThat(sounds(heard)).contains(Sound.ZOMBIE_DEATH);
    Position lying = List.copyOf(round.emitterPositions().values()).get(0);

    heard = advanceInSteps(round, new Moment(2000), new Moment(10_500), EAST);

    assertThat(sounds(heard)).contains(Sound.ZOMBIE_BITE).doesNotContain(Sound.ZOMBIE_RISE);
    assertThat(List.copyOf(round.emitterPositions().values()).get(0)).isEqualTo(lying);
  }

  private static Round corridorWithRisingZombies(Speed pace, Position... zombieSpots) {
    int zombies = zombieSpots.length;
    RoundRules rules =
        new RoundRules(
            LONG_CORRIDOR,
            CORRIDOR_START,
            new SpawnPoint.InSequence(List.of(zombieSpots)),
            new ZombieKind(pace, 1, 1, Optional.of(ALWAYS_AFTER_TEN_SECONDS)),
            DogKind.arcade(),
            SpawnSchedule.only(EnemyKind.ZOMBIE, zombies, new Milliseconds(0), new Milliseconds(0)),
            Optional.empty(),
            Optional.of(zombies),
            Optional.of(new Speed(1)),
            Optional.of(new Tile(9, 0)));
    return Round.under(rules, START, new FixedRandomness(0));
  }

  private static Angle bodyShotAt(Position zombie) {
    double besideTheHead = 0.2;
    double distance = CORRIDOR_START.distanceTo(zombie).meters();
    return new Angle(EAST.degrees() + Math.toDegrees(Math.atan2(besideTheHead, distance)));
  }

  private static List<SoundCue> walkUntilOver(Round round, Moment from, Moment until) {
    List<SoundCue> heard = new ArrayList<>();
    for (Moment now = from; until.hasReached(now) && !round.isOver(); now = now.plus(FRAME)) {
      heard.addAll(round.advance(now, EAST));
    }
    return heard;
  }
}
