package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.NoticeScreen;
import lurkingfear.game.domain.PasswordEntry;
import lurkingfear.game.domain.PasswordStroke;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.StoryPassword;

final class PasswordScreen {

  private static final Announcement TITLE = new Announcement(SpokenStory.PASSWORD_TITLE + ".");

  private final Speaker speaker;
  private final SoundStage stage;
  private final Display display;
  private final ControlScheme controls;
  private final PasswordEntry entry = new PasswordEntry();

  PasswordScreen(Speaker speaker, SoundStage stage, Display display, ControlScheme controls) {
    this.speaker = speaker;
    this.stage = stage;
    this.display = display;
    this.controls = controls;
  }

  void open() {
    entry.clear();
    showEntry();
    speaker.say(TITLE.then(SpokenStory.howToEnterThePassword(controls)));
  }

  Optional<StoryPassword> enter(PasswordStroke stroke) {
    stage.play(SoundCue.atListener(Sound.MENU_SELECT));
    Optional<StoryPassword> completed = entry.add(stroke);
    if (completed.isEmpty()) {
      showEntry();
      speaker.say(new Announcement(SpokenStory.nameOf(stroke)));
    }
    return completed;
  }

  void reject() {
    stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    showEntry();
    speaker.say(new Announcement(SpokenStory.WRONG_PASSWORD));
  }

  void describe() {
    speaker.say(
        TITLE
            .then(SpokenStory.enteredOf(entry.entered()))
            .then(SpokenStory.howToEnterThePassword(controls)));
  }

  private void showEntry() {
    display.show(new NoticeScreen(SpokenStory.PASSWORD_TITLE, entry.shown()));
  }
}
