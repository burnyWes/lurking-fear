package lurkingfear.game.domain;

public final class KeyboardHeading implements HeadingSource {

  private Angle facing = new Angle(0);

  @Override
  public Angle currentFacing() {
    return facing;
  }

  public void turn(Turn turn, Angle by) {
    turnBy(new Angle(turn == Turn.RIGHT ? by.degrees() : -by.degrees()));
  }

  public void turnBy(Angle by) {
    facing = new Angle(facing.degrees() + by.degrees());
  }

  public void faceAgain(Angle earlier) {
    facing = earlier;
  }
}
