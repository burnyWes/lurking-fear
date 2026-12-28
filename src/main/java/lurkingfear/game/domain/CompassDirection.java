package lurkingfear.game.domain;

public enum CompassDirection {
  NORTH,
  NORTH_EAST,
  EAST,
  SOUTH_EAST,
  SOUTH,
  SOUTH_WEST,
  WEST,
  NORTH_WEST;

  private static final double SECTOR_DEGREES = 45;

  public static CompassDirection of(Angle direction) {
    int sector = (int) Math.round(direction.degrees() / SECTOR_DEGREES);
    return values()[Math.floorMod(sector, values().length)];
  }

  public Angle center() {
    return new Angle(ordinal() * SECTOR_DEGREES);
  }

  public boolean isMain() {
    return ordinal() % 2 == 0;
  }
}
