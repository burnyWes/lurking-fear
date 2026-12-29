package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.ButtonSlot;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.ResultMenuItem;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.Turn;

final class ResultMenu {

  private final Speaker speaker;
  private final SoundStage stage;
  private final Display display;
  private final ControlScheme controls;
  private List<ResultMenuItem> items = ResultMenuItem.fromLeftToRight(false);
  private DialMenu<ResultMenuItem> menu = new DialMenu<>(items);
  private RecordScreen record;
  private Announcement statistics;

  ResultMenu(Speaker speaker, SoundStage stage, Display display, ControlScheme controls) {
    this.speaker = speaker;
    this.stage = stage;
    this.display = display;
    this.controls = controls;
  }

  void open(RecordScreen shownRecord, Announcement spokenStatistics, boolean withRandomMenu) {
    record = shownRecord;
    statistics = spokenStatistics;
    items = ResultMenuItem.fromLeftToRight(withRandomMenu);
    menu = new DialMenu<>(items);
    menu.open();
    display.show(selectionScreen());
    speaker.say(SpokenResult.onOpening(statistics, controls));
  }

  Optional<ResultMenuItem> selected() {
    return menu.selected();
  }

  ResultMenuItem escapeTarget() {
    return items.get(items.indexOf(ResultMenuItem.RETRY) + 1);
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  boolean canStep(Turn turn) {
    return menu.canStep(turn);
  }

  MenuEdges edges() {
    return menu.edges();
  }

  void repeatSelected() {
    speaker.say(
        new Announcement(
            menu.selected().map(SpokenResult::nameOf).orElse(SpokenMenu.NOTHING_SELECTED)));
  }

  void describe() {
    speaker.say(SpokenResult.onRepeating(statistics, menu.selected(), controls));
  }

  private void announce(MenuChange<ResultMenuItem> change) {
    display.slide(selectionScreen(), change.turn());
    if (change instanceof MenuChange.Selected<ResultMenuItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      speaker.say(new Announcement(SpokenResult.nameOf(selected.item())));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private RecordScreen selectionScreen() {
    Optional<Button> button =
        menu.selected()
            .map(item -> Button.labeled(SpokenResult.nameOf(item)).withEdges(menu.edges()));
    return new RecordScreen(
        record.heading(), record.highlight(), record.rows(), Optional.of(new ButtonSlot(button)));
  }
}
