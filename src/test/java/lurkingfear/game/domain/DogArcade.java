package lurkingfear.game.domain;

import java.util.Optional;

final class DogArcade {

  private static final Milliseconds SPAWN_PAUSE = new Milliseconds(3000);

  private DogArcade() {}

  static RoundRules rules() {
    RoundRules arcade = RoundRules.arcade();
    return new RoundRules(
        arcade.arena(),
        arcade.player(),
        arcade.enemySpawn(),
        arcade.zombies(),
        arcade.dogs(),
        SpawnSchedule.only(EnemyKind.DOG, 1, SPAWN_PAUSE, SPAWN_PAUSE),
        arcade.killsToClear(),
        Optional.empty(),
        Optional.empty(),
        Optional.empty());
  }

  static Round round(Moment start, Randomness randomness) {
    return Round.under(rules(), start, randomness);
  }
}
