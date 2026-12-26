package lurkingfear.game.domain;

import java.util.List;

public record Headcount(int zombies, int dogs) {

  public Headcount {
    if (zombies < 0 || dogs < 0) {
      throw new IllegalArgumentException("a headcount must not be negative");
    }
  }

  public static Headcount of(List<Enemy> inPlay) {
    int dogs = (int) inPlay.stream().filter(enemy -> enemy.kind() == EnemyKind.DOG).count();
    return new Headcount(inPlay.size() - dogs, dogs);
  }

  public int total() {
    return zombies + dogs;
  }
}
