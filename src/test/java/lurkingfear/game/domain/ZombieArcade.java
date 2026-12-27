package lurkingfear.game.domain;

import java.util.Optional;

final class ZombieArcade {

  private ZombieArcade() {}

  static RoundRules rules() {
    Arena arena = Arena.arcade();
    Position middle = arena.middle();
    return new RoundRules(
        arena,
        middle,
        new SpawnPoint.RandomEdge(arena, middle),
        ZombieKind.arcade(),
        DogKind.arcade(),
        SpawnSchedule.only(EnemyKind.ZOMBIE, 8, new Milliseconds(3000), new Milliseconds(10_000)),
        Optional.empty(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
  }

  static Round round(Moment start, Randomness randomness) {
    return Round.under(rules(), start, randomness);
  }
}
