package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.StoryMenuItem;
import lurkingfear.game.domain.Turn;

final class StoryScreen {

  private static final Announcement TITLE = new Announcement(SpokenStory.TITLE + ".");

  private final Speaker speaker;
  private final SoundStage stage;
  private final Display display;
  private final ControlScheme controls;
  private final DialMenu<StoryMenuItem> menu =
      new DialMenu<>(StoryMenuItem.fromLeftToRight(), StoryMenuItem.front());

  StoryScreen(Speaker speaker, SoundStage stage, Display display, ControlScheme controls) {
    this.speaker = speaker;
    this.stage = stage;
    this.display = display;
    this.controls = controls;
  }

  void open() {
    menu.open();
    showSelection();
    speaker.say(
        TITLE
            .then(SpokenStory.howToChoose(controls))
            .then(SpokenStory.nameOf(StoryMenuItem.front())));
  }

  void resumeAt(Heading heading) {
    menu.resumeAt(heading);
    showSelection();
    speaker.say(TITLE.then(nameOfSelected()));
  }

  Optional<StoryMenuItem> selected() {
    return menu.selected();
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  void describe() {
    speaker.say(
        TITLE.then(
            menu.selected()
                .map(item ->
                    new Announcement(SpokenStory.nameOf(item) + ".")
                        .then(SpokenStory.howToChoose(controls)))
                .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED))));
  }

  boolean canStep(Turn turn) {
    return menu.canStep(turn);
  }

  MenuEdges edges() {
    return menu.edges();
  }

  void repeatSelected() {
    speaker.say(new Announcement(nameOfSelected()));
  }

  private String nameOfSelected() {
    return menu.selected().map(SpokenStory::nameOf).orElse(SpokenMenu.NOTHING_SELECTED);
  }

  private void announce(MenuChange<StoryMenuItem> change) {
    display.slide(selectionScreen(), change.turn());
    if (change instanceof MenuChange.Selected<StoryMenuItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      speaker.say(new Announcement(SpokenStory.nameOf(selected.item())));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void showSelection() {
    display.show(selectionScreen());
  }

  private MenuScreen selectionScreen() {
    return new MenuScreen(
        SpokenStory.TITLE,
        menu.selected()
            .map(item -> Button.labeled(SpokenStory.nameOf(item)).withEdges(menu.edges())));
  }
}
