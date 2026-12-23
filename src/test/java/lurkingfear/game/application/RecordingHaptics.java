package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Haptics;
import lurkingfear.game.domain.Vibration;

final class RecordingHaptics implements Haptics {

  private final List<Vibration> felt = new ArrayList<>();

  @Override
  public void vibrate(Vibration vibration) {
    felt.add(vibration);
  }

  List<Vibration> takeFelt() {
    List<Vibration> taken = List.copyOf(felt);
    felt.clear();
    return taken;
  }
}
