package lurkingfear.game.domain;

public enum LevelSize {
  SMALL(11, 2, 5, 2),
  MEDIUM(17, 4, 10, 3),
  LARGE(25, 7, 15, 5);

  private static final int SHARE_OF_FEWEST_ROLLED = 3;

  private final int sideLength;
  private final int rooms;
  private final int mostZombies;
  private final int mostDogs;

  LevelSize(int sideLength, int rooms, int mostZombies, int mostDogs) {
    this.sideLength = sideLength;
    this.rooms = rooms;
    this.mostZombies = mostZombies;
    this.mostDogs = mostDogs;
  }

  public int sideLength() {
    return sideLength;
  }

  public int rooms() {
    return rooms;
  }

  public int mostOf(EnemyKind kind) {
    return switch (kind) {
      case ZOMBIE -> mostZombies;
      case DOG -> mostDogs;
    };
  }

  public int fewestRolledOf(EnemyKind kind) {
    return (mostOf(kind) + SHARE_OF_FEWEST_ROLLED - 1) / SHARE_OF_FEWEST_ROLLED;
  }

  public LevelSize larger() {
    return this == LARGE ? LARGE : values()[ordinal() + 1];
  }

  public LevelSize smaller() {
    return this == SMALL ? SMALL : values()[ordinal() - 1];
  }
}
