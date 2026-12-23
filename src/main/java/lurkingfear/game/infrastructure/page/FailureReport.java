package lurkingfear.game.infrastructure.page;

import java.util.Objects;
import java.util.function.BiConsumer;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;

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
