package lurkingfear.game.domain;

public record HeadingReference(Angle startFacing, CompassDirection worldFront) {

  public HeadingReference(Angle startFacing) {
    this(startFacing, CompassDirection.NORTH);
  }

  public Heading headingOf(Angle facing) {
    return new Heading(facing.minus(startFacing).plus(worldFront.center()));
  }
}
