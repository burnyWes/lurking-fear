package lurkingfear.perception.infrastructure;

import lurkingfear.perception.infrastructure.audio.SpatialNoise;
import lurkingfear.perception.infrastructure.page.StartPage;

public final class LurkingFear {

  private LurkingFear() {}

  public static void main(String[] args) {
    StartPage.current().onStart(new SpatialNoise()::playBurstFromFront);
  }
}
