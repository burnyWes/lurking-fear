package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Optional;

public record ScreenSize(double width, double height, Optional<ScreenArea> mapFrame) {

  public ScreenSize {
    if (width <= 0 || height <= 0) {
      throw new IllegalArgumentException("screen must have a positive size");
    }
    Objects.requireNonNull(mapFrame);
  }

  public ScreenSize(double width, double height) {
    this(width, height, Optional.empty());
  }

  public boolean isInTopQuarter(TouchSample sample) {
    return sample.y() < height / 4;
  }

  public boolean isInBottomQuarter(TouchSample sample) {
    return sample.y() >= height - height / 4;
  }

  public boolean isInUpperHalf(TouchSample sample) {
    return sample.y() < height / 2;
  }

  public Optional<ScreenArea> mapFrameAt(TouchSample sample) {
    return mapFrame.filter(frame -> frame.contains(sample));
  }
}
