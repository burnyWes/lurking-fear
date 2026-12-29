package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreItem;
import lurkingfear.game.domain.HighscoreStore;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.NoticeScreen;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.Screen;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.Turn;

final class HighscoreScreen {

  private static final Announcement TITLE = new Announcement(SpokenHighscore.TITLE);
  private static final Announcement NOTHING_SELECTED =
      new Announcement(SpokenMenu.NOTHING_SELECTED);

  private final Speaker speaker;
  private final SoundStage stage;
  private final HighscoreStore store;
  private final Display display;
  private final ControlScheme controls;
  private final DialMenu<HighscoreItem> menu = new DialMenu<>(HighscoreItem.fromLeftToRight());
  private Optional<Highscore> highscore = Optional.empty();
  private Mood mood = Mood.SCARY;

  HighscoreScreen(
      Speaker speaker,
      SoundStage stage,
      HighscoreStore store,
      Display display,
      ControlScheme controls) {
    this.controls = controls;
    this.speaker = speaker;
    this.stage = stage;
    this.store = store;
    this.display = display;
  }

  void open(Mood current) {
    mood = current;
    highscore = store.load();
    menu.open();
    showSelection();
    say(
        TITLE
            .then(SpokenHighscore.recordOf(highscore, mood))
            .then(SpokenHighscore.howToReturn(controls)));
  }

  boolean isBackSelected() {
    return menu.selected().equals(Optional.of(HighscoreItem.BACK));
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  void describe() {
    say(
        TITLE.then(
            menu.selected()
                .map(item -> SpokenHighscore.describe(item, highscore, mood, controls))
                .orElse(NOTHING_SELECTED)));
  }

  void respondTo(Gesture gesture) {
    if (gesture.isTap()) {
      repeatSelected();
    }
  }

  boolean canStep(Turn turn) {
    return menu.canStep(turn);
  }

  MenuEdges edges() {
    return MenuEdges.NONE;
  }

  void repeatSelected() {
    say(
        menu.selected()
            .map(item -> SpokenHighscore.nameOf(item, highscore, mood))
            .orElse(NOTHING_SELECTED));
  }

  private void announce(MenuChange<HighscoreItem> change) {
    display.slide(selectionScreen(), change.turn());
    if (change instanceof MenuChange.Selected<HighscoreItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      say(SpokenHighscore.nameOf(selected.item(), highscore, mood));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void showSelection() {
    display.show(selectionScreen());
  }

  private Screen selectionScreen() {
    return menu.selected().map(this::screenOf).orElse(onlyTheHeading());
  }

  private Screen screenOf(HighscoreItem item) {
    return switch (item) {
      case BACK ->
          new MenuScreen(ShownRecord.HEADING, Optional.of(Button.labeled(SpokenHighscore.BACK)));
      case RECORD -> recordScreen();
    };
  }

  private Screen recordScreen() {
    return highscore
        .<Screen>map(best -> new RecordScreen(ShownRecord.HEADING, ShownRecord.rowsOf(best, mood)))
        .orElse(new NoticeScreen(ShownRecord.HEADING, ShownRecord.NO_RECORD));
  }

  private static Screen onlyTheHeading() {
    return new MenuScreen(ShownRecord.HEADING, Optional.empty());
  }

  private void say(Announcement announcement) {
    speaker.say(announcement);
  }
}
