package lurkingfear.game.domain;

public sealed interface EnemyBlueprint permits ZombieKind {

  Enemy appear(Position spot, Moment now, Randomness randomness);
}
