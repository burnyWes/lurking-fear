package lurkingfear.perception.application;

import java.util.ArrayList;
import java.util.List;

final class RecordingMeasurement implements Measurement {

  private final List<String> calls = new ArrayList<>();

  @Override
  public void begin() {
    calls.add("begin");
  }

  @Override
  public void onFrame() {
    calls.add("frame");
  }

  @Override
  public void shoot() {
    calls.add("shoot");
  }

  @Override
  public void stop() {
    calls.add("stop");
  }

  List<String> calls() {
    return List.copyOf(calls);
  }
}
