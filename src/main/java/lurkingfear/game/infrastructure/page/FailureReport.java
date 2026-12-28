package lurkingfear.game.infrastructure.page;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.infrastructure.touch.FingerListener;

public final class FailureReport {

  private final Speaker speaker;
  private String lastFrameFailure;

  public FailureReport(Speaker speaker) {
    this.speaker = speaker;
  }

  public void report(String reason) {
    speaker.say(new Announcement("Fehler: " + reason));
  }

  public <T, U> BiConsumer<T, U> guarding(BiConsumer<T, U> action) {
    return (first, second) -> {
      try {
        action.accept(first, second);
      } catch (RuntimeException failure) {
        report(failure.getMessage());
      }
    };
  }

  public <T> Consumer<T> guardingConsumer(Consumer<T> action) {
    return value -> {
      try {
        action.accept(value);
      } catch (RuntimeException failure) {
        report(failure.getMessage());
      }
    };
  }

  public FingerListener guarding(FingerListener listener) {
    return (finger, sample, screen) -> {
      try {
        listener.on(finger, sample, screen);
      } catch (RuntimeException failure) {
        report(failure.getMessage());
      }
    };
  }

  public IntConsumer guarding(IntConsumer action) {
    return finger -> {
      try {
        action.accept(finger);
      } catch (RuntimeException failure) {
        report(failure.getMessage());
      }
    };
  }

  public Runnable guarding(Runnable action) {
    return () -> {
      try {
        action.run();
      } catch (RuntimeException failure) {
        report(failure.getMessage());
      }
    };
  }

  public Runnable guardingEachFrame(Runnable frame) {
    return () -> {
      try {
        frame.run();
        lastFrameFailure = null;
      } catch (RuntimeException failure) {
        if (!Objects.equals(failure.getMessage(), lastFrameFailure)) {
          lastFrameFailure = failure.getMessage();
          report(failure.getMessage());
        }
      }
    };
  }
}
