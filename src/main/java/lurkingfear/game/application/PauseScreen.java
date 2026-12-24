package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.PauseMenuItem;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;

final class PauseScreen {

  private final Speaker speaker;
  private final SoundStage stage;
  private final DialMenu<PauseMenuItem> menu = new DialMenu<>(PauseMenuItem.fromLeftToRight());

  PauseScreen(Speaker speaker, SoundStage stage) {
    this.speaker = speaker;
    this.stage = stage;
  }

  void open() {
    menu.open();
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
    say(
        SpokenPause.TITLE
            + " "
            + SpokenMenu.HOW_TO_CHOOSE_AND_REPEAT
            + " "
            + SpokenPause.nameOf(PauseMenuItem.CONTINUE)
            + ".");
  }

  void resumeAt(Heading heading) {
    menu.resumeAt(heading);
    say(
        SpokenPause.TITLE
            + " "
            + menu.selected().map(SpokenPause::nameOf).orElse(SpokenMenu.NOTHING_SELECTED));
  }

  Optional<PauseMenuItem> selected() {
    return menu.selected();
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  void describe(String roundStatus) {
    say(
        SpokenPause.TITLE
            + " "
            + menu.selected()
                .map(item -> SpokenPause.nameOf(item) + ". " + SpokenMenu.HOW_TO_CHOOSE + ".")
                .orElse(SpokenMenu.NOTHING_SELECTED)
            + " "
            + roundStatus);
  }

  private void announce(MenuChange<PauseMenuItem> change) {
    if (change instanceof MenuChange.Selected<PauseMenuItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      say(SpokenPause.nameOf(selected.item()));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void say(String text) {
    speaker.say(new Announcement(text));
  }
}
