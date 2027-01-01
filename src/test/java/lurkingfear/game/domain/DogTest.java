package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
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

  private static final double TURNING_RADIUS_METERS = 4.6;
  private static final double TURNAROUND_DEGREES = 80;
  private static final double TURNING_SWEEP_DEGREES = 340;
  private static final double TURNING_CIRCLING_SECONDS =
      TURNING_RADIUS_METERS * Math.toRadians(TURNAROUND_DEGREES + TURNING_SWEEP_DEGREES) / 2;
  private static final long TURNING_GROWL_PAUSE = 2700;

  private static final List<String> CORNER_DRAWING =
      List.of("0", "0", "0", "0", "0", "0", "0", "0", "0", "0000000000");
  private static final Arena CORNER = Arena.drawn(CORNER_DRAWING);
  private static final Position CORRIDOR_END = new Position(9.5, 0.5);
  private static final Position IN_THE_CORRIDOR = new Position(5.5, 0.5);
  private static final Position AROUND_THE_CORNER = new Position(0.5, 9.5);
  private static final Position FAR_DOWN_THE_CORRIDOR = new Position(1.5, 0.5);
  private static final Arena HIDEOUT_ROOM = hideoutRoom();
  private static final Position HIDEOUT = new Position(22.5, 5.5);
  private static final List<String> MAZE =
      List.of(
          "0000  0000",
          "0  0  0  0",
          "0  0000  0",
          "00000  000",
          "   0    0 ",
          "  000000 0",
          "0000  0000",
          "0  0  0  0",
          "0  0000000",
          "0000     0");

  private final FixedRandomness randomness = new FixedRandomness(0);
  private final Dog dog = Dog.appear(EDGE, DogKind.arcade(), START, randomness);
  private final FixedRandomness turningRandomness = new FixedRandomness(0.8);
  private final Dog turningDog = Dog.appear(EDGE, DogKind.arcade(), START, turningRandomness);
  private Moment now = START;

  @Test
  void sleeps_silently_where_it_appears() {
    assertThat(dog.phase()).isEqualTo(DogPhase.ASLEEP);
    assertThat(dog.soundsDue(START, randomness)).isEmpty();
  }

  @Test
  void appearing_awake_it_tracks_the_player_around_the_corner_at_once() {
    Dog intruder = Dog.appearAwake(CORRIDOR_END, DogKind.arcade(), START, randomness);

    assertThat(intruder.phase()).isEqualTo(DogPhase.TRACKING);
    for (Moment at = START.plus(FRAME); !at.hasReached(new Moment(1001)); at = at.plus(FRAME)) {
      intruder.hunt(AROUND_THE_CORNER, CORNER, at);
    }

    assertThat(intruder.phase()).isEqualTo(DogPhase.TRACKING);
    assertThat(intruder.position().rightMeters()).isCloseTo(7.5, within(1e-6));
    assertThat(intruder.position().aheadMeters()).isCloseTo(0.5, within(1e-6));
  }

  @Test
  void stays_asleep_and_silent_while_it_cannot_see_the_player() {
    Dog sleeper = Dog.appear(CORRIDOR_END, DogKind.arcade(), START, randomness);

    sleeper.hunt(AROUND_THE_CORNER, CORNER, new Moment(5000));

    assertThat(sleeper.phase()).isEqualTo(DogPhase.ASLEEP);
    assertThat(sleeper.position()).isEqualTo(CORRIDOR_END);
    assertThat(sleeper.soundsDue(new Moment(5000), randomness)).isEmpty();
  }

  @Test
  void wakes_with_a_single_bark_once_it_sees_the_player() {
    dog.hunt(PLAYER, Arena.arcade(), START);

    assertThat(dog.phase()).isEqualTo(DogPhase.REACHING_ORBIT);
    assertThat(dog.soundsDue(START, randomness))
        .startsWith(SoundCue.at(Sound.DOG_BARK, EDGE), SoundCue.at(Sound.DOG_PAWS_1, EDGE));
    assertThat(dog.soundsDue(new Moment(10), randomness))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.DOG_BARK);
  }

  @Test
  void tracks_the_player_around_the_corner_at_two_meters_per_second_while_pattering() {
    Dog tracker = Dog.appear(CORRIDOR_END, DogKind.arcade(), START, randomness);
    tracker.hunt(IN_THE_CORRIDOR, CORNER, START);
    tracker.soundsDue(START, randomness);

    List<SoundCue> heard = new ArrayList<>();
    for (Moment at = START.plus(FRAME); !at.hasReached(new Moment(1001)); at = at.plus(FRAME)) {
      tracker.hunt(AROUND_THE_CORNER, CORNER, at);
      heard.addAll(tracker.soundsDue(at, randomness));
    }

    assertThat(tracker.phase()).isEqualTo(DogPhase.TRACKING);
    assertThat(tracker.position().rightMeters()).isCloseTo(7.5, within(1e-6));
    assertThat(tracker.position().aheadMeters()).isCloseTo(0.5, within(1e-6));
    assertThat(heard).extracting(SoundCue::sound).contains(Sound.DOG_PAWS_1, Sound.DOG_PAWS_2);
  }

  @Test
  void picks_a_new_orbit_once_it_sees_the_player_again() {
    Dog tracker = Dog.appear(CORRIDOR_END, DogKind.arcade(), START, randomness);
    tracker.hunt(IN_THE_CORRIDOR, CORNER, START);
    tracker.hunt(AROUND_THE_CORNER, CORNER, new Moment(500));

    tracker.hunt(FAR_DOWN_THE_CORRIDOR, CORNER, new Moment(510));

    assertThat(tracker.phase()).isEqualTo(DogPhase.REACHING_ORBIT);
  }

  @Test
  void attacks_instead_of_running_off_when_it_finds_the_player_within_its_orbit() {
    Dog tracker = Dog.appear(CORRIDOR_END, DogKind.arcade(), START, randomness);
    tracker.hunt(IN_THE_CORRIDOR, CORNER, START);
    tracker.hunt(AROUND_THE_CORNER, CORNER, new Moment(500));
    Position closeBy = new Position(6.5, 0.5);

    List<DogPhase> phases = new ArrayList<>();
    for (Moment at = new Moment(510); !at.hasReached(new Moment(1500)); at = at.plus(FRAME)) {
      tracker.hunt(closeBy, CORNER, at);
      phases.add(tracker.phase());
    }

    assertThat(phases).doesNotContain(DogPhase.REACHING_ORBIT, DogPhase.TRACKING);
    assertThat(phases).contains(DogPhase.LEAPING);
  }

  @Test
  void gets_more_than_two_meters_away_between_two_bites_at_a_wall_or_in_a_corner() {
    List<Position> cornered =
        List.of(
            new Position(0.1, 0.1),
            new Position(19.9, 0.1),
            new Position(0.1, 19.9),
            new Position(10, 0.1),
            new Position(0.1, 10));
    for (Position player : cornered) {
      for (double fraction : new double[] {0, 0.3, 0.6, 0.8}) {
        FixedRandomness chance = new FixedRandomness(fraction);
        Dog biter = Dog.appear(new Position(10, 10), DogKind.arcade(), START, chance);
        int bites = 0;
        boolean awaySinceLastBite = true;
        Moment at = START;
        for (int frame = 0; frame < 6000; frame++) {
          at = at.plus(FRAME);
          if (biter.hunt(player, Arena.arcade(), at).isPresent()) {
            assertThat(awaySinceLastBite)
                .as("bite %d at %s with chance %s", bites + 1, player, fraction)
                .isTrue();
            bites++;
            awaySinceLastBite = false;
          }
          biter.soundsDue(at, chance);
          if (biter.position().distanceTo(player).meters() > 2) {
            awaySinceLastBite = true;
          }
        }
        assertThat(bites).as("bites at %s with chance %s", player, fraction).isPositive();
      }
    }
  }

  @Test
  void bites_a_player_standing_right_at_the_wall() {
    Arena corridor = Arena.drawn(List.of("0000000000"));
    Position atTheWall = new Position(1.5, 0.1);
    Dog leaper = Dog.appear(new Position(9.5, 0.5), DogKind.arcade(), START, randomness);
    huntUntil(leaper, corridor, atTheWall, phaseIs(DogPhase.LEAPING));

    Optional<Bite> bite = Optional.empty();
    for (int frame = 0; frame < 500 && leaper.phase() == DogPhase.LEAPING; frame++) {
      now = now.plus(FRAME);
      bite = leaper.hunt(atTheWall, corridor, now);
      if (bite.isPresent()) {
        break;
      }
    }

    assertThat(bite).isPresent();
  }

  @Test
  void bites_a_player_at_the_wall_of_a_room_whatever_side_it_comes_from() {
    Position atTheWall = new Position(10, 0.1);
    for (double fraction : new double[] {0, 0.2, 0.4, 0.6, 0.7}) {
      FixedRandomness chance = new FixedRandomness(fraction);
      Dog leaper = Dog.appear(EDGE, DogKind.arcade(), START, chance);
      now = START;
      huntUntil(leaper, Arena.arcade(), atTheWall, phaseIs(DogPhase.LEAPING));

      Optional<Bite> bite = Optional.empty();
      for (int frame = 0; frame < 500 && leaper.phase() == DogPhase.LEAPING; frame++) {
        now = now.plus(FRAME);
        bite = leaper.hunt(atTheWall, Arena.arcade(), now);
        if (bite.isPresent()) {
          break;
        }
      }

      assertThat(bite).as("with chance " + fraction).isPresent();
    }
  }

  @Test
  void loses_track_in_every_running_phase_once_the_player_hides() {
    for (DogPhase running :
        List.of(
            DogPhase.REACHING_ORBIT,
            DogPhase.CIRCLING,
            DogPhase.APPROACHING,
            DogPhase.RUNNING_OFF)) {
      Dog hunter = Dog.appear(EDGE, DogKind.arcade(), START, new FixedRandomness(0));
      now = START;
      huntUntil(hunter, HIDEOUT_ROOM, phaseIs(running));

      now = now.plus(FRAME);
      hunter.hunt(HIDEOUT, HIDEOUT_ROOM, now);

      assertThat(hunter.phase()).as("from " + running).isEqualTo(DogPhase.TRACKING);
    }
  }

  @Test
  void never_enters_a_wall_and_keeps_a_fifth_of_a_meter_clear_of_it() {
    Arena maze = Arena.drawn(MAZE);
    List<Position> playerSpots =
        List.of(
            new Position(0.5, 0.5),
            new Position(9.5, 0.5),
            new Position(4.5, 4.5),
            new Position(0.5, 9.5),
            new Position(5.5, 7.5),
            new Position(9.5, 3.5));
    SeededRandomness seeded = new SeededRandomness(43);
    Dog roamer = Dog.appear(new Position(9.5, 9.5), DogKind.arcade(), START, seeded);
    Moment at = START;
    for (int frame = 0; frame < 60_000; frame++) {
      at = at.plus(FRAME);
      Position player = playerSpots.get(frame / 400 % playerSpots.size());
      roamer.hunt(player, maze, at);
      roamer.soundsDue(at, seeded);
      assertKeepsClearOfWalls(maze, roamer.position());
    }
  }

  @Test
  void glides_along_a_wall_cutting_its_orbit_and_counts_the_angle_it_swept() {
    FixedRandomness wideRight = new FixedRandomness(0.5);
    Dog glider = Dog.appear(EDGE, DogKind.arcade(), START, wideRight);
    Position nearTheWall = new Position(10, 3);
    huntUntil(glider, Arena.arcade(), nearTheWall, phaseIs(DogPhase.CIRCLING));
    double bearingAtStart = nearTheWall.bearingTo(glider.position()).degrees();
    double closest = Double.MAX_VALUE;
    for (int frame = 0; frame < 5000 && glider.phase() == DogPhase.CIRCLING; frame++) {
      now = now.plus(FRAME);
      glider.hunt(nearTheWall, Arena.arcade(), now);
      assertKeepsClearOfWalls(Arena.arcade(), glider.position());
      closest = Math.min(closest, glider.position().aheadMeters());
    }

    assertThat(glider.phase()).isEqualTo(DogPhase.APPROACHING);
    assertThat(closest).isCloseTo(0.2, within(1e-6));
    double bearingAtEnd = nearTheWall.bearingTo(glider.position()).degrees();
    assertThat(new Angle(bearingAtEnd - bearingAtStart).degrees())
        .isCloseTo(new Angle(250).degrees(), within(2.0));
  }

  @Test
  void leaps_with_a_bark_once_the_player_comes_within_two_meters_while_it_circles() {
    huntUntil(phaseIs(DogPhase.CIRCLING));
    dog.soundsDue(now, randomness);
    Position closingIn = dog.position().towards(PLAYER, new Distance(1.1));

    now = now.plus(FRAME);
    dog.hunt(closingIn, Arena.arcade(), now);

    assertThat(dog.phase()).isEqualTo(DogPhase.LEAPING);
    assertThat(dog.soundsDue(now, randomness)).extracting(SoundCue::sound).contains(Sound.DOG_BARK);
  }

  @Test
  void turns_around_with_a_growl_when_stuck_in_a_corner_while_circling() {
    Position besideTheCorner = new Position(3, 0.5);
    FixedRandomness longLeftward = new FixedRandomness(0.4);
    Dog circler = Dog.appear(EDGE, DogKind.arcade(), START, longLeftward);
    huntUntil(circler, Arena.arcade(), besideTheCorner, phaseIs(DogPhase.CIRCLING));
    circler.soundsDue(now, longLeftward);

    List<SoundCue> heard = new ArrayList<>();
    for (int frame = 0; frame < 5000 && circler.orbit().direction() == Turn.LEFT; frame++) {
      now = now.plus(FRAME);
      circler.hunt(besideTheCorner, Arena.arcade(), now);
      heard.addAll(circler.soundsDue(now, longLeftward));
    }

    assertThat(circler.phase()).isEqualTo(DogPhase.CIRCLING);
    assertThat(circler.orbit().direction()).isEqualTo(Turn.RIGHT);
    assertThat(circler.position().rightMeters()).isCloseTo(0.2, within(1e-6));
    assertThat(circler.position().aheadMeters()).isCloseTo(0.2, within(1e-6));
    assertThat(heard).extracting(SoundCue::sound).containsAnyElementsOf(Sound.DOG_GROWLS);
    Position inTheCorner = circler.position();
    huntFrames(circler, Arena.arcade(), besideTheCorner, 10);
    assertThat(circler.phase()).isEqualTo(DogPhase.CIRCLING);
    assertThat(circler.position().aheadMeters()).isGreaterThan(inTheCorner.aheadMeters());
  }

  @Test
  void approaches_when_stuck_both_ways_round_its_orbit() {
    Arena deadEnd = Arena.drawn(List.of("0000000000"));
    Position atTheEnd = new Position(1.5, 0.5);
    Dog cornered = Dog.appear(new Position(9.5, 0.5), DogKind.arcade(), START, randomness);

    huntUntil(cornered, deadEnd, atTheEnd, phaseIs(DogPhase.CIRCLING));
    huntUntil(cornered, deadEnd, atTheEnd, phaseIs(DogPhase.CIRCLING).negate());

    assertThat(cornered.phase()).isEqualTo(DogPhase.APPROACHING);
    assertThat(cornered.orbit().direction()).isEqualTo(Turn.RIGHT);
  }

  @Test
  void starts_circling_on_the_spot_when_stuck_on_its_way_to_the_orbit() {
    Arena deadEnd = Arena.drawn(List.of("00000000"));
    Position nearTheEnd = new Position(5.5, 0.5);
    Dog cornered = Dog.appear(new Position(6.5, 0.5), DogKind.arcade(), START, randomness);

    huntUntil(cornered, deadEnd, nearTheEnd, phaseIs(DogPhase.CIRCLING));

    assertThat(cornered.position().rightMeters()).isCloseTo(7.8, within(1e-6));
  }

  @Test
  void starts_circling_on_the_spot_when_stuck_running_off() {
    Arena deadEnd = Arena.drawn(List.of("0000000000"));
    Position atTheEnd = new Position(1.5, 0.5);
    Dog cornered = Dog.appear(new Position(9.5, 0.5), DogKind.arcade(), START, randomness);
    huntUntil(cornered, deadEnd, atTheEnd, phaseIs(DogPhase.RUNNING_OFF));

    huntUntil(cornered, deadEnd, atTheEnd, phaseIs(DogPhase.CIRCLING));

    assertThat(cornered.position().rightMeters()).isCloseTo(0.2, within(1e-6));
    assertKeepsClearOfWalls(deadEnd, cornered.position());
  }

  @Test
  void bites_a_player_who_stays_within_half_a_meter_of_its_line() {
    huntUntil(phaseIs(DogPhase.LEAPING));
    Position halfASidestep =
        PLAYER.ahead(new Angle(dog.heading().degrees() + 90), new Distance(0.4));

    Optional<Bite> bite = leapAt(halfASidestep);

    assertThat(bite).isPresent();
    assertThat(bite.orElseThrow().spot().distanceTo(halfASidestep).meters())
        .isCloseTo(0.5, within(0.03));
  }

  @Test
  void misses_a_player_who_steps_six_tenths_of_a_meter_aside_and_lands_audibly() {
    huntUntil(phaseIs(DogPhase.LEAPING));
    dog.soundsDue(now, randomness);
    Position sidestep = PLAYER.ahead(new Angle(dog.heading().degrees() + 90), new Distance(0.6));

    assertThat(leapAt(sidestep)).isEmpty();

    assertThat(dog.phase()).isEqualTo(DogPhase.RUNNING_OFF);
    assertThat(dog.position().distanceTo(PLAYER).meters()).isCloseTo(2, within(1e-6));
    assertThat(dog.soundsDue(now, randomness))
        .contains(SoundCue.at(Sound.ZOMBIE_FALL, dog.position()));
  }

  @Test
  void bites_a_player_backing_away_along_its_line() {
    huntUntil(phaseIs(DogPhase.LEAPING));
    Position backedAway = PLAYER.ahead(dog.heading(), new Distance(0.3));

    assertThat(leapAt(backedAway)).isPresent();
  }

  @Test
  void lands_after_a_bite_without_a_landing_sound() {
    huntUntil(phaseIs(DogPhase.LEAPING));
    dog.soundsDue(now, randomness);

    huntUntil(phaseIs(DogPhase.RUNNING_OFF));

    assertThat(dog.soundsDue(now, randomness))
        .extracting(SoundCue::sound)
        .doesNotContain(Sound.ZOMBIE_FALL);
  }

  @Test
  void leaps_past_on_the_side_with_the_longer_free_flight() {
    Position byTheWall = new Position(10, 0.6);
    huntUntil(dog, Arena.arcade(), byTheWall, phaseIs(DogPhase.LEAPING));
    randomness.settleOn(0.99999);

    huntUntil(dog, Arena.arcade(), byTheWall, phaseIs(DogPhase.RUNNING_OFF));

    assertThat(dog.position().aheadMeters()).isGreaterThan(byTheWall.aheadMeters());
  }

  @Test
  void follows_the_player_after_its_daze_when_out_of_sight() {
    huntUntil(dog, HIDEOUT_ROOM, phaseIs(DogPhase.CIRCLING));
    dog.stagger(dog.position(), now);

    dog.hunt(HIDEOUT, HIDEOUT_ROOM, now.plus(DAZE));

    assertThat(dog.phase()).isEqualTo(DogPhase.TRACKING);
  }

  @Test
  void barks_where_it_appears() {
    dog.hunt(PLAYER, Arena.arcade(), START);

    assertThat(dog.soundsDue(START, randomness))
        .startsWith(SoundCue.at(Sound.DOG_BARK, EDGE), SoundCue.at(Sound.DOG_PAWS_1, EDGE));
  }

  @Test
  void first_runs_straight_at_the_player_at_two_meters_per_second_until_its_orbit() {
    assertThat(dog.hunt(PLAYER, Arena.arcade(), ORBIT_REACHED)).isEmpty();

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

    assertThat(
            dog.hunt(
                PLAYER, Arena.arcade(), leapStart.plus(new Milliseconds(LEAP_TIME.value() - 1))))
        .isEmpty();
    Optional<Bite> bite = dog.hunt(PLAYER, Arena.arcade(), leapStart.plus(LEAP_TIME));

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
  void circles_to_its_turnaround_then_back_its_whole_sweep_before_attacking() {
    huntUntil(turningDog, phaseIs(DogPhase.CIRCLING));
    Moment circlingSince = now;
    double bearingAtStart = PLAYER.bearingTo(turningDog.position()).degrees();

    huntUntil(turningDog, circlesTo(Turn.LEFT));
    double bearingAtTurnaround = PLAYER.bearingTo(turningDog.position()).degrees();
    huntUntil(turningDog, phaseIs(DogPhase.APPROACHING));

    assertThat(new Angle(bearingAtTurnaround - bearingAtStart).degrees())
        .isCloseTo(TURNAROUND_DEGREES, within(1e-6));
    double bearingAtEnd = PLAYER.bearingTo(turningDog.position()).degrees();
    assertThat(new Angle(bearingAtTurnaround - bearingAtEnd).degrees())
        .isCloseTo(new Angle(TURNING_SWEEP_DEGREES).degrees(), within(1e-6));
    double secondsCircled = now.since(circlingSince).value() / 1000.0;
    assertThat(secondsCircled).isCloseTo(TURNING_CIRCLING_SECONDS, within(0.021));
  }

  @Test
  void growls_the_moment_it_turns_around_and_restarts_its_growl_rhythm() {
    turningDog.soundsDue(START, turningRandomness);
    huntUntil(turningDog, phaseIs(DogPhase.CIRCLING));
    List<SoundCue> heard = huntHearingUntil(circlesTo(Turn.LEFT));

    assertThat(heard).contains(SoundCue.at(Sound.DOG_GROWL_3, turningDog.position()));
    Moment turnedAt = now;
    List<SoundCue> heardAfter =
        huntHearingUntil(dog -> now.since(turnedAt).value() >= TURNING_GROWL_PAUSE - 10);
    assertThat(heardAfter)
        .extracting(SoundCue::sound)
        .doesNotContainAnyElementsOf(Sound.DOG_GROWLS);
  }

  @Test
  void a_dog_dazed_before_its_turnaround_still_turns_around() {
    huntUntil(turningDog, phaseIs(DogPhase.CIRCLING));
    huntFrames(turningDog, 50);

    turningDog.stagger(turningDog.position(), now);
    now = now.plus(DAZE);
    turningDog.hunt(PLAYER, Arena.arcade(), now);

    assertThat(turningDog.phase()).isEqualTo(DogPhase.REACHING_ORBIT);
    assertThat(turningDog.orbit().direction()).isEqualTo(Turn.RIGHT);
    huntUntil(turningDog, circlesTo(Turn.LEFT));
  }

  @Test
  void a_dog_dazed_after_its_turnaround_does_not_turn_again() {
    huntUntil(turningDog, circlesTo(Turn.LEFT));

    turningDog.stagger(turningDog.position(), now);
    now = now.plus(DAZE);
    turningDog.hunt(PLAYER, Arena.arcade(), now);

    huntUntil(turningDog, circlesTo(Turn.RIGHT).or(phaseIs(DogPhase.APPROACHING)));
    assertThat(turningDog.phase()).isEqualTo(DogPhase.APPROACHING);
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

    assertThat(dog.hunt(PLAYER, Arena.arcade(), stillDazed)).isEmpty();
    assertThat(dog.phase()).isEqualTo(DogPhase.DAZED);
    assertThat(dog.position()).isEqualTo(thrownTo);
    assertThat(dog.soundsDue(stillDazed, randomness)).isEmpty();

    dog.hunt(PLAYER, Arena.arcade(), dazeEnd);
    assertThat(dog.phase()).isEqualTo(DogPhase.REACHING_ORBIT);
  }

  @Test
  void a_dog_dazed_on_its_way_to_the_first_orbit_heads_for_it_again() {
    dog.hunt(PLAYER, Arena.arcade(), new Moment(1000));

    dog.stagger(dog.position(), new Moment(1000));
    dog.hunt(PLAYER, Arena.arcade(), new Moment(1000).plus(DAZE));

    assertThat(dog.phase()).isEqualTo(DogPhase.REACHING_ORBIT);
  }

  @Test
  void a_dog_dazed_on_its_approach_approaches_again() {
    huntUntil(phaseIs(DogPhase.APPROACHING));

    dog.stagger(dog.position(), now);
    dog.hunt(PLAYER, Arena.arcade(), now.plus(DAZE));

    assertThat(dog.phase()).isEqualTo(DogPhase.APPROACHING);
  }

  @Test
  void looks_narrow_with_its_head_in_the_middle_when_running_at_the_player() {
    dog.hunt(PLAYER, Arena.arcade(), new Moment(1000));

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
    dog.hunt(PLAYER, Arena.arcade(), START);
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
    dog.take(ShotOutcome.CRITICAL, ONE_LIFE_POINT, START, new FixedRandomness(0));

    assertThat(dog.isDead()).isTrue();
    assertThat(dog.isDown()).isTrue();
    assertThat(dog.soundsDue(START, randomness)).isEmpty();
    assertThatThrownBy(
            () -> dog.take(ShotOutcome.HIT, ONE_LIFE_POINT, START, new FixedRandomness(0)))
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
    assertThatThrownBy(() -> new DogKind(new Speed(0), 3, 5, true))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new DogKind(new Speed(2), 0, 5, true))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new DogKind(new Speed(2), 3, 2, true))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void the_boss_shows_no_head_from_any_side_while_an_arcade_dog_does_from_the_side() {
    Dog boss = Dog.appear(PLAYER, DogKind.boss(), START, randomness);
    Dog arcade = Dog.appear(PLAYER, DogKind.arcade(), START, randomness);

    for (int degrees = 0; degrees < 360; degrees += 15) {
      Position viewer = PLAYER.ahead(new Angle(degrees), new Distance(5));
      assertThat(boss.silhouetteSeenFrom(viewer).head()).as("%d°", degrees).isEmpty();
    }
    assertThat(arcade.silhouetteSeenFrom(PLAYER.ahead(new Angle(-90), new Distance(5))).head())
        .isPresent();
  }

  @Test
  void the_boss_runs_like_an_arcade_dog_and_takes_eight_to_ten_hits() {
    DogKind boss = DogKind.boss();

    assertThat(boss.pace()).isEqualTo(new Speed(2));
    assertThat(boss.lifePoints(new FixedRandomness(0))).isEqualTo(8);
    assertThat(boss.lifePoints(new FixedRandomness(0.999))).isEqualTo(10);
    assertThat(boss.headExposed()).isFalse();
    assertThat(DogKind.arcade().headExposed()).isTrue();
  }

  private void huntUntil(Predicate<Dog> reached) {
    huntUntil(dog, reached);
  }

  private void huntUntil(Dog hunter, Predicate<Dog> reached) {
    huntUntil(hunter, Arena.arcade(), reached);
  }

  private void huntUntil(Dog hunter, Arena arena, Predicate<Dog> reached) {
    huntUntil(hunter, arena, PLAYER, reached);
  }

  private void huntUntil(Dog hunter, Arena arena, Position player, Predicate<Dog> reached) {
    for (int frame = 0; frame < 5000; frame++) {
      now = now.plus(FRAME);
      hunter.hunt(player, arena, now);
      if (reached.test(hunter)) {
        return;
      }
    }
    throw new AssertionError("the dog never got there");
  }

  private void huntFrames(Dog hunter, int frames) {
    huntFrames(hunter, Arena.arcade(), PLAYER, frames);
  }

  private void huntFrames(Dog hunter, Arena arena, Position player, int frames) {
    for (int frame = 0; frame < frames; frame++) {
      now = now.plus(FRAME);
      hunter.hunt(player, arena, now);
    }
  }

  private Optional<Bite> leapAt(Position player) {
    for (int frame = 0; frame < 5000 && dog.phase() == DogPhase.LEAPING; frame++) {
      now = now.plus(FRAME);
      Optional<Bite> bite = dog.hunt(player, Arena.arcade(), now);
      if (bite.isPresent()) {
        return bite;
      }
    }
    huntUntil(dog, Arena.arcade(), player, phaseIs(DogPhase.RUNNING_OFF));
    return Optional.empty();
  }

  private static void assertKeepsClearOfWalls(Arena arena, Position spot) {
    assertThat(arena.canSee(spot, spot)).as("on the floor at " + spot).isTrue();
    for (double degrees = -90; degrees <= 180; degrees += 90) {
      Position wallHit = arena.wallHitFrom(spot, new Angle(degrees));
      assertThat(spot.distanceTo(wallHit).meters())
          .as("clear of the wall at " + spot)
          .isGreaterThanOrEqualTo(0.2 - 1e-6);
    }
  }

  private static Arena hideoutRoom() {
    Set<Tile> floor = new HashSet<>(Arena.arcade().floorTiles());
    floor.addAll(
        List.of(
            new Tile(20, 0),
            new Tile(21, 0),
            new Tile(22, 0),
            new Tile(22, 1),
            new Tile(22, 2),
            new Tile(22, 3),
            new Tile(22, 4),
            new Tile(22, 5)));
    return Arena.withFloor(floor);
  }

  private List<SoundCue> huntHearingUntil(Predicate<Dog> reached) {
    List<SoundCue> heard = new ArrayList<>();
    for (int frame = 0; frame < 5000; frame++) {
      now = now.plus(FRAME);
      turningDog.hunt(PLAYER, Arena.arcade(), now);
      heard.addAll(turningDog.soundsDue(now, turningRandomness));
      if (reached.test(turningDog)) {
        return heard;
      }
    }
    throw new AssertionError("the dog never got there");
  }

  private static Predicate<Dog> circlesTo(Turn direction) {
    return dog -> dog.phase() == DogPhase.CIRCLING && dog.orbit().direction() == direction;
  }

  private static Predicate<Dog> phaseIs(DogPhase phase) {
    return dog -> dog.phase() == phase;
  }

  private static void hitTimes(Dog dog, int hits) {
    for (int hit = 0; hit < hits; hit++) {
      dog.take(ShotOutcome.HIT, ONE_LIFE_POINT, START, new FixedRandomness(0));
    }
  }

  @Test
  void a_dog_seeing_the_player_over_a_small_obstacle_tracks_a_way_around_it() {
    Arena crate = Arena.drawn(List.of("00000", "00s00", "00000"));
    Position player = new Position(2.5, 0.5);
    Dog tracker = Dog.appear(new Position(2.5, 2.5), DogKind.arcade(), START, randomness);

    tracker.hunt(player, crate, START);

    assertThat(tracker.phase()).isEqualTo(DogPhase.TRACKING);
    Moment at = START;
    for (int frame = 0; frame < 300; frame++) {
      at = at.plus(FRAME);
      tracker.hunt(player, crate, at);
      assertKeepsClearOfObstacles(crate, tracker.position());
    }
  }

  @Test
  void never_enters_an_obstacle_even_when_leaping() {
    Arena storeroom =
        Arena.drawn(
            List.of(
                "0000000000",
                "00s0000m00",
                "0000000000",
                "0000ss0000",
                "0000000000",
                "00m000000s",
                "0000000000",
                "000s000000",
                "0000000m00",
                "0000000000"));
    List<Position> playerSpots =
        List.of(
            new Position(0.5, 0.5),
            new Position(9.5, 0.5),
            new Position(4.5, 5.5),
            new Position(0.5, 9.5),
            new Position(5.5, 7.5));
    SeededRandomness seeded = new SeededRandomness(43);
    Dog roamer = Dog.appear(new Position(9.5, 9.5), DogKind.arcade(), START, seeded);
    Moment at = START;
    Set<DogPhase> phasesSeen = new HashSet<>();
    for (int frame = 0; frame < 30_000; frame++) {
      at = at.plus(FRAME);
      Position player = playerSpots.get(frame / 400 % playerSpots.size());
      roamer.hunt(player, storeroom, at);
      roamer.soundsDue(at, seeded);
      phasesSeen.add(roamer.phase());
      assertKeepsClearOfObstacles(storeroom, roamer.position());
    }
    assertThat(phasesSeen).contains(DogPhase.LEAPING, DogPhase.LEAPING_PAST);
  }

  private static void assertKeepsClearOfObstacles(Arena arena, Position spot) {
    assertThat(arena.canWalkStraight(spot, spot)).as("on the floor at " + spot).isTrue();
    for (double degrees = -90; degrees <= 180; degrees += 90) {
      Obstruction obstruction = arena.obstructionFrom(spot, new Angle(degrees));
      assertThat(obstruction.distance().meters())
          .as("clear of the " + obstruction.barrier() + " at " + spot)
          .isGreaterThanOrEqualTo(0.2 - 1e-6);
    }
  }
}
