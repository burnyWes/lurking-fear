package lurkingfear.game.infrastructure.touch;

import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.TouchSample;

@FunctionalInterface
public interface FingerListener {

  void on(int finger, TouchSample sample, ScreenSize screen);
}
