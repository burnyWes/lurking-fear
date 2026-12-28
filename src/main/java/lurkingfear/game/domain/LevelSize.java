package lurkingfear.game.domain;

public enum LevelSize {
  SMALL(11, 2, 5),
  MEDIUM(17, 4, 10),
  LARGE(25, 7, 15);

  private static final int SHARE_OF_FEWEST_ROLLED = 3;

  private final int sideLength;
  private final int rooms;
  private final int mostZombies;

  LevelSize(int sideLength, int rooms, int mostZombies) {
    this.sideLength = sideLength;
    this.rooms = rooms;
    this.mostZombies = mostZombies;
  }

  public int sideLength() {
    return sideLength;
  }

  public int rooms() {
    return rooms;
  }

  public int mostZombies() {
    return mostZombies;
  }

  public int fewestRolledZombies() {
    return (mostZombies + SHARE_OF_FEWEST_ROLLED - 1) / SHARE_OF_FEWEST_ROLLED;
  }

  public LevelSize larger() {
    return this == LARGE ? LARGE : values()[ordinal() + 1];
  }

  public LevelSize smaller() {
    return this == SMALL ? SMALL : values()[ordinal() - 1];
  }
}
