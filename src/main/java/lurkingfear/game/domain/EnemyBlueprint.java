package lurkingfear.game.domain;

public sealed interface EnemyBlueprint permits ZombieKind, DogKind {

  Enemy appear(Position spot, Moment now, Randomness randomness);
}
