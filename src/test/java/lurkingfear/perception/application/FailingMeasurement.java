package lurkingfear.perception.application;

final class FailingMeasurement implements Measurement {

  @Override
  public void begin() {
    throw new IllegalStateException("Lagesensor liefert keine Daten");
  }

  @Override
  public void onFrame() {
    throw new AssertionError("a measurement that failed to begin must not receive frames");
  }

  @Override
  public void shoot() {
    throw new AssertionError("a measurement that failed to begin must not be shot");
  }

  @Override
  public void stop() {}
}
