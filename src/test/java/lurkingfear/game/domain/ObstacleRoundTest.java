package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ObstacleRoundTest {

  private static final Moment START = new Moment(0);
  private static final Milliseconds FRAME = new Milliseconds(100);
  private static final Angle EAST = new Angle(90);
  private static final Position PLAYER_SPOT = new Position(0.5, 0.5);
  private static final Position ZOMBIE_SPOT = new Position(3.5, 0.5);

  @Test
  void a_shot_over_a_small_obstacle_hits_the_zombie_behind_it() {
    Round round = corridorWith('s');
    round.advance(START, EAST);

    round.shoot(EAST, new Moment(1000));

    assertThat(sounds(advanceInSteps(round, new Moment(1000), new Moment(3000))))
        .contains(Sound.ZOMBIE_DEATH)
        .doesNotContain(Sound.WALL_IMPACT);
  }

  @Test
  void a_shot_at_a_medium_obstacle_strikes_it_and_spares_the_zombie_behind_it() {
    Round round = corridorWith('m');
    round.advance(START, EAST);

    round.shoot(EAST, new Moment(1000));

    assertThat(sounds(advanceInSteps(round, new Moment(1000), new Moment(3000))))
        .contains(Sound.WALL_IMPACT)
        .doesNotContain(Sound.ZOMBIE_DEATH, Sound.BODY_IMPACT, Sound.HEADSHOT);
  }

  @Test
  void a_zombie_behind_a_medium_obstacle_moans_muffled_and_one_behind_a_small_one_clearly() {
    assertThat(corridorWith('m').advance(START, EAST))
        .contains(SoundCue.muffledAt(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT));
    assertThat(corridorWith('s').advance(START, EAST))
        .contains(SoundCue.at(Sound.ZOMBIE_MOAN_1, ZOMBIE_SPOT));
  }

  @Test
  void walking_into_a_small_obstacle_bumps_like_a_wall() {
    Round round = corridorWith('s');
    round.startWalking(START, WalkDirection.FORWARD);

    List<Sound> heard = sounds(advanceInSteps(round, START, new Moment(3000)));

    assertThat(heard).contains(Sound.WALL_BUMP);
    assertThat(round.playerPosition().rightMeters()).isLessThan(1);
  }

  @Test
  void a_window_behind_a_small_obstacle_stays_in_sight_but_one_behind_a_medium_one_does_not() {
    Fixture window = Fixture.window(new Tile(1, 2), WallFace.Side.NORTH);
    Position south = new Position(1.5, 0.5);

    assertThat(roomAround('s').withFixtures(List.of(window)).windowsInSightOf(south))
        .containsExactly(window);
    assertThat(roomAround('m').withFixtures(List.of(window)).windowsInSightOf(south)).isEmpty();
  }

  private static Arena roomAround(char obstacle) {
    return Arena.drawn(List.of("000", "0" + obstacle + "0", "000"));
  }

  private static Round corridorWith(char obstacle) {
    RoundRules rules =
        new RoundRules(
            Arena.drawn(List.of("0" + obstacle + "0000")),
            PLAYER_SPOT,
            new SpawnPoint.InSequence(List.of(ZOMBIE_SPOT)),
            new ZombieKind(new Speed(0), 1, 1, Optional.empty()),
            DogKind.arcade(),
            SpawnSchedule.only(EnemyKind.ZOMBIE, 1, new Milliseconds(0), new Milliseconds(0)),
            Optional.empty(),
            Optional.of(1),
            Optional.of(new Speed(1)),
            Optional.of(new Tile(5, 0)));
    return Round.under(rules, START, new FixedRandomness(0));
  }

  private static List<SoundCue> advanceInSteps(Round round, Moment from, Moment until) {
    List<SoundCue> heard = new ArrayList<>();
    for (Moment now = from; until.hasReached(now); now = now.plus(FRAME)) {
      heard.addAll(round.advance(now, EAST));
    }
    return heard;
  }

  private static List<Sound> sounds(List<SoundCue> cues) {
    return cues.stream().map(SoundCue::sound).toList();
  }
}
