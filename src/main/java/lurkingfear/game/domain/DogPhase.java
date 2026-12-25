package lurkingfear.game.domain;

public enum DogPhase {
  APPROACHING,
  LEAPING,
  LEAPING_PAST,
  RUNNING_OFF,
  REACHING_ORBIT,
  CIRCLING,
  DAZED;

  public boolean isRunning() {
    return this == APPROACHING || this == RUNNING_OFF || this == REACHING_ORBIT || this == CIRCLING;
  }
}
