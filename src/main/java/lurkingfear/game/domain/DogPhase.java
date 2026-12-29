package lurkingfear.game.domain;

public enum DogPhase {
  ASLEEP,
  TRACKING,
  APPROACHING,
  LEAPING,
  LEAPING_PAST,
  RUNNING_OFF,
  REACHING_ORBIT,
  CIRCLING,
  DAZED;

  public boolean isRunning() {
    return this == TRACKING || runsBySight();
  }

  public boolean runsBySight() {
    return this == APPROACHING || this == RUNNING_OFF || this == REACHING_ORBIT || this == CIRCLING;
  }
}
