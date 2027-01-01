package lurkingfear.game.application;

import java.util.List;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.Combination;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Moment;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Safe;
import lurkingfear.game.domain.SafeView;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;

final class SafeScreen {

  private final Speaker speaker;
  private final SoundStage stage;
  private final Display display;
  private final ControlScheme controls;
  private Safe safe;

  SafeScreen(Speaker speaker, SoundStage stage, Display display, ControlScheme controls) {
    this.speaker = speaker;
    this.stage = stage;
    this.display = display;
    this.controls = controls;
  }

  void open(Safe opened) {
    safe = opened;
    showDial();
    speaker.say(SpokenSafe.introduction(controls));
  }

  void resume() {
    showDial();
    speaker.say(SpokenSafe.RESUMED);
  }

  boolean turn(Angle by, Moment now) {
    return heard(safe.turn(by, now));
  }

  boolean rest(Moment now) {
    return heard(safe.rest(now));
  }

  private boolean heard(List<SoundCue> cues) {
    if (!cues.isEmpty()) {
      cues.forEach(stage::play);
      showDial();
    }
    return safe.isOpen();
  }

  void describe() {
    int nextNumber = Math.min(safe.locked() + 1, Combination.LENGTH);
    speaker.say(SpokenSafe.description(nextNumber, controls));
  }

  void announceOpenedIn(PlayedLevel level, Mood mood) {
    speaker.say(SpokenSafe.openedIn(level, mood));
  }

  private void showDial() {
    display.show(new SafeView(SpokenSafe.HEADING, safe.mark(), safe.locked()));
  }
}
