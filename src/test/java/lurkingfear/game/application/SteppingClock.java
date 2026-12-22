package lurkingfear.game.application;

import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Moment;

final class SteppingClock implements Clock {

  private Moment now = new Moment(0);

  void advance(long millis) {
    now = now.plus(new Milliseconds(millis));
  }

  @Override
  public Moment now() {
    return now;
  }
}
