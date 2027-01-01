package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MapScreen;
import lurkingfear.game.domain.MapShift;
import lurkingfear.game.domain.MapView;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.PauseMenuItem;
import lurkingfear.game.domain.Screen;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.TouchOutcome;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.ZoomDirection;

final class PauseScreen {

  private static final Announcement TITLE = new Announcement(SpokenPause.TITLE);
  private static final double TILES_ZOOMED_PER_SECOND = 3.5;

  private final Speaker speaker;
  private final SoundStage stage;
  private final Display display;
  private final ControlScheme controls;
  private final DialMenu<PauseMenuItem> menu = new DialMenu<>(PauseMenuItem.fromLeftToRight());
  private MapView view = MapView.standard();
  private Optional<PausedMap> map = Optional.empty();
  private boolean hintsRepeatable;

  PauseScreen(Speaker speaker, SoundStage stage, Display display, ControlScheme controls) {
    this.controls = controls;
    this.speaker = speaker;
    this.stage = stage;
    this.display = display;
  }

  void open(Optional<PausedMap> paused, boolean repeatableHints) {
    map = paused;
    hintsRepeatable = repeatableHints;
    map.ifPresent(shown -> view = view.centeredOn(shown.player()));
    menu.open();
    showSelection();
    stage.play(SoundCue.atListener(Sound.MENU_OPEN));
    speaker.say(
        TITLE
            .then(SpokenPause.howToChooseAndRepeat(controls, map.isPresent()))
            .then(SpokenPause.nameOf(PauseMenuItem.CONTINUE) + "."));
  }

  void resumeAt(Heading heading) {
    menu.resumeAt(heading);
    showSelection();
    speaker.say(
        TITLE.then(menu.selected().map(SpokenPause::nameOf).orElse(SpokenMenu.NOTHING_SELECTED)));
  }

  void pan(TouchOutcome.Panned panned) {
    map.ifPresent(shown ->
        moveViewTo(
            view.panned(
                panned.rightward(), panned.downward(), panned.frame(), shown.map().bounds()),
            shown));
  }

  void pinch(TouchOutcome.Pinched pinched) {
    map.ifPresent(shown -> {
      MapView zoomed =
          view.pinched(
              pinched.midpointBefore(),
              pinched.midpointAfter(),
              pinched.spread(),
              pinched.frame(),
              shown.map().bounds());
      view.zoomSoundTowards(zoomed).ifPresent(sound -> stage.play(SoundCue.atListener(sound)));
      moveViewTo(zoomed, shown);
    });
  }

  void shift(MapShift direction, double seconds) {
    map.ifPresent(shown -> {
      double meters = view.tilesAcross() * seconds;
      moveViewTo(
          view.shifted(
              direction.rightward() * meters, direction.ahead() * meters, shown.map().bounds()),
          shown);
    });
  }

  void zoom(ZoomDirection direction, double seconds) {
    map.ifPresent(shown -> {
      double tiles = TILES_ZOOMED_PER_SECOND * seconds;
      MapView zoomed =
          view.zoomed(direction == ZoomDirection.IN ? -tiles : tiles, shown.map().bounds());
      view.zoomSoundTowards(zoomed).ifPresent(sound -> stage.play(SoundCue.atListener(sound)));
      moveViewTo(zoomed, shown);
    });
  }

  void describeSurroundings(DirectionStyle style) {
    map.ifPresent(shown ->
        speaker.say(SpokenSurroundings.of(shown.surroundingsFor(style), shown.facing(), style)));
  }

  private void moveViewTo(MapView moved, PausedMap shown) {
    view = moved;
    display.redraw(shown.pictureThrough(view));
  }

  Optional<PauseMenuItem> selected() {
    return menu.selected();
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
    say(menu.selected().map(SpokenPause::nameOf).orElse(SpokenMenu.NOTHING_SELECTED));
  }

  void describe(Announcement roundStatus) {
    speaker.say(
        TITLE
            .then(
                menu.selected()
                    .map(item ->
                        new Announcement(SpokenPause.nameOf(item) + ".").then(howToChoose()))
                    .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED)))
            .then(withFindAreas(roundStatus)));
  }

  private Announcement withFindAreas(Announcement roundStatus) {
    return map.flatMap(PausedMap::revealedFindAreas)
        .map(count -> roundStatus.then(SpokenPause.findAreas(count)))
        .orElse(roundStatus);
  }

  private Announcement howToChoose() {
    Announcement choosing = SpokenPause.howToChoose(controls, map.isPresent());
    return hintsRepeatable ? choosing.then(SpokenPause.howToRepeatTheHint(controls)) : choosing;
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

  private Screen selectionScreen() {
    Optional<Button> button =
        menu.selected()
            .map(item -> Button.labeled(SpokenPause.nameOf(item)).withEdges(menu.edges()));
    return map.<Screen>map(
            shown -> new MapScreen(SpokenPause.HEADING, button, shown.pictureThrough(view)))
        .orElseGet(() -> new MenuScreen(SpokenPause.HEADING, button));
  }

  private void say(String text) {
    speaker.say(new Announcement(text));
  }
}
