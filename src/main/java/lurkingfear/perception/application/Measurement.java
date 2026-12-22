package lurkingfear.perception.application;

public interface Measurement {

  void begin();

  void onFrame();

  void shoot();

  void stop();
}
