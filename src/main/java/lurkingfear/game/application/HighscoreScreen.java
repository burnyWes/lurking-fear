package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreItem;
import lurkingfear.game.domain.HighscoreStore;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;

final class HighscoreScreen {

  private final Speaker speaker;
  private final SoundStage stage;
  private final HighscoreStore store;
  private final DialMenu<HighscoreItem> menu = new DialMenu<>(HighscoreItem.fromLeftToRight());
  private Optional<Highscore> highscore = Optional.empty();
  private Mood mood = Mood.SCARY;

  HighscoreScreen(Speaker speaker, SoundStage stage, HighscoreStore store) {
    this.speaker = speaker;
    this.stage = stage;
    this.store = store;
  }

  void open(Mood current) {
    mood = current;
    highscore = store.load();
    menu.open();
    say(
        SpokenHighscore.TITLE
            + " "
            + SpokenHighscore.recordOf(highscore, mood)
            + " "
            + SpokenHighscore.HOW_TO_RETURN);
  }

  boolean isBackSelected() {
    return menu.selected().equals(Optional.of(HighscoreItem.BACK));
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  void describe() {
    say(
        SpokenHighscore.TITLE
            + " "
            + menu.selected()
                .map(item -> SpokenHighscore.describe(item, highscore, mood))
                .orElse(SpokenMenu.NOTHING_SELECTED));
  }

  void respondTo(Gesture gesture) {
    if (gesture.isTap()) {
      say(
          menu.selected()
              .map(item -> SpokenHighscore.nameOf(item, highscore, mood))
              .orElse(SpokenMenu.NOTHING_SELECTED));
    }
  }

  private void announce(MenuChange<HighscoreItem> change) {
    if (change instanceof MenuChange.Selected<HighscoreItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      say(SpokenHighscore.nameOf(selected.item(), highscore, mood));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void say(String text) {
    speaker.say(new Announcement(text));
  }
}
