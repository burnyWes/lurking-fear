package lurkingfear.game.application;

import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.HeadingSource;

final class FakeHeadingSource implements HeadingSource {

  private Angle facing = new Angle(0);

  void turnTo(double degrees) {
    facing = new Angle(degrees);
  }

  @Override
  public Angle currentFacing() {
    return facing;
  }
}
