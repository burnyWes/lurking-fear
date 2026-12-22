package lurkingfear.perception.domain;

public record HeadingReference(Angle startFacing) {

  public Heading headingOf(Angle facing) {
    return new Heading(facing.minus(startFacing));
  }
}
