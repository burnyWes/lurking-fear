package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.PauseMenuItem;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;

final class PauseScreen {

  private static final Announcement TITLE = new Announcement(SpokenPause.TITLE);

  private final Speaker speaker;
  private final SoundStage stage;
  private final Display display;
  private final DialMenu<PauseMenuItem> menu = new DialMenu<>(PauseMenuItem.fromLeftToRight());

  PauseScreen(Speaker speaker, SoundStage stage, Display display) {
    this.speaker = speaker;
    this.stage = stage;
    this.display = display;
  }

  void open() {
    menu.open();
    showSelection();
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
    speaker.say(
        TITLE
            .then(SpokenMenu.HOW_TO_CHOOSE_AND_REPEAT)
            .then(SpokenPause.nameOf(PauseMenuItem.CONTINUE) + "."));
  }

  void resumeAt(Heading heading) {
    menu.resumeAt(heading);
    showSelection();
    speaker.say(
        TITLE.then(menu.selected().map(SpokenPause::nameOf).orElse(SpokenMenu.NOTHING_SELECTED)));
  }

  Optional<PauseMenuItem> selected() {
    return menu.selected();
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  void describe(Announcement roundStatus) {
    speaker.say(
        TITLE
            .then(
                menu.selected()
                    .map(item ->
                        new Announcement(SpokenPause.nameOf(item) + ".")
                            .then(SpokenMenu.HOW_TO_CHOOSE))
                    .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED)))
            .then(roundStatus));
  }

  private void announce(MenuChange<PauseMenuItem> change) {
    display.slide(selectionScreen(), change.turn());
    if (change instanceof MenuChange.Selected<PauseMenuItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      say(SpokenPause.nameOf(selected.item()));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void showSelection() {
    display.show(selectionScreen());
  }

  private MenuScreen selectionScreen() {
    return new MenuScreen(
        SpokenPause.HEADING, menu.selected().map(item -> Button.labeled(SpokenPause.nameOf(item))));
  }

  private void say(String text) {
    speaker.say(new Announcement(text));
  }
}
