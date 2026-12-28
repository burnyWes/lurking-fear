package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class RandomRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle EAST = new Angle(90);
  private static final Arena CORRIDOR = Arena.drawn(List.of("00000000"));
  private static final Tile START_TILE = new Tile(0, 0);
  private static final Tile EXIT_TILE = new Tile(7, 0);
  private static final Tile ZOMBIE_TILE = new Tile(6, 0);

  @Test
  void the_random_rules_take_start_zombies_and_exit_from_the_generated_level() {
    GeneratedLevel level =
        new GeneratedLevel(CORRIDOR, START_TILE, EXIT_TILE, List.of(ZOMBIE_TILE), List.of());

    RoundRules rules = RoundRules.random(level);

    assertThat(rules.arena()).isEqualTo(CORRIDOR);
    assertThat(rules.player()).isEqualTo(new Position(0.5, 0.5));
    assertThat(rules.exit()).contains(EXIT_TILE);
    assertThat(rules.walkingPace()).contains(new Speed(1));
    assertThat(rules.zombies()).isEqualTo(ZombieKind.arcade());
    assertThat(rules.enemySpawn())
        .isEqualTo(new SpawnPoint.InSequence(List.of(new Position(6.5, 0.5))));
    assertThat(rules.mostEnemiesInAll()).contains(1);
  }

  @Test
  void walking_reveals_the_generated_corridor_from_the_start_tile_on() {
    GeneratedLevel empty =
        new GeneratedLevel(CORRIDOR, START_TILE, EXIT_TILE, List.of(), List.of());
    Round round = Round.random(empty, START, new FixedRandomness(0));
    assertThat(round.exploredMap().revealedFloor())
        .containsExactlyInAnyOrder(new Tile(0, 0), new Tile(1, 0));

    round.startWalking(START, WalkDirection.FORWARD);
    for (long millis = 0; millis <= 3000; millis += 100) {
      round.advance(new Moment(millis), EAST);
    }

    assertThat(round.exploredMap().revealedFloor()).contains(new Tile(3, 0), new Tile(4, 0));
  }

  @Test
  void a_level_without_zombies_never_brings_one() {
    GeneratedLevel empty =
        new GeneratedLevel(CORRIDOR, START_TILE, EXIT_TILE, List.of(), List.of());
    Round round = Round.random(empty, START, new FixedRandomness(0));

    for (long millis = 0; millis <= 60_000; millis += 100) {
      round.advance(new Moment(millis), EAST);
    }

    assertThat(RoundRules.random(empty).mostEnemiesInAll()).contains(0);
    assertThat(round.emitterPositions()).isEmpty();
    assertThat(round.isOver()).isFalse();
  }

  @Test
  void reaching_the_exit_ends_the_round() {
    GeneratedLevel empty =
        new GeneratedLevel(CORRIDOR, START_TILE, EXIT_TILE, List.of(), List.of());
    Round round = Round.random(empty, START, new FixedRandomness(0));

    round.startWalking(START, WalkDirection.FORWARD);
    for (long millis = 0; millis <= 8000 && !round.isOver(); millis += 100) {
      round.advance(new Moment(millis), EAST);
    }

    assertThat(round.ending()).contains(RoundEnding.EXIT_REACHED);
  }

  @Test
  void a_generated_level_starts_with_its_zombies_asleep_where_the_generator_put_them() {
    GeneratedLevel level = MazeGenerator.generate(LevelSize.SMALL, 3, new SeededRandomness(3));
    Round round = Round.random(level, START, new FixedRandomness(0));
    for (long millis = 0; millis <= 1000; millis += 100) {
      round.advance(new Moment(millis), EAST);
    }

    Set<Position> zombieSpots =
        Set.copyOf(level.zombies().stream().map(level.arena()::centerOf).toList());

    assertThat(Set.copyOf(round.emitterPositions().values())).isEqualTo(zombieSpots);
  }
}
