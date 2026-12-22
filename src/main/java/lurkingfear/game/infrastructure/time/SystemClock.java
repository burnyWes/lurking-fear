package lurkingfear.game.infrastructure.time;

import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.Moment;

public final class SystemClock implements Clock {

  @Override
  public Moment now() {
    return new Moment(System.currentTimeMillis());
  }
}
