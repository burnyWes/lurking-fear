package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RandomMenuItem;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.RandomSetupStore;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.Turn;

final class RandomScreen {

  private static final Announcement TITLE = new Announcement(SpokenRandomSetup.TITLE + ".");

  private final Speaker speaker;
  private final SoundStage stage;
  private final Display display;
  private final RandomSetupStore store;
  private final ControlScheme controls;
  private final DialMenu<RandomMenuItem> menu =
      new DialMenu<>(RandomMenuItem.fromLeftToRight(), RandomMenuItem.front());
  private RandomSetup setup = RandomSetup.defaults();
  private Mood mood = Mood.SCARY;

  RandomScreen(
      Speaker speaker,
      SoundStage stage,
      Display display,
      RandomSetupStore store,
      ControlScheme controls) {
    this.controls = controls;
    this.speaker = speaker;
    this.stage = stage;
    this.display = display;
    this.store = store;
  }

  void restoreSetup() {
    setup = store.load().orElse(RandomSetup.defaults());
  }

  void open(Mood current) {
    mood = current;
    menu.open();
    showSelection();
    speaker.say(
        TITLE
            .then(SpokenRandomSetup.howToUse(controls))
            .then(SpokenRandomSetup.stateOf(RandomMenuItem.START, setup, mood) + "."));
  }

  RandomSetup setup() {
    return setup;
  }

  boolean isBackSelected() {
    return menu.selected().equals(Optional.of(RandomMenuItem.BACK));
  }

  boolean isStartSelected() {
    return menu.selected().equals(Optional.of(RandomMenuItem.START));
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  void describe() {
    speaker.say(
        TITLE.then(
            menu.selected()
                .map(item ->
                    new Announcement(SpokenRandomSetup.stateOf(item, setup, mood) + ".")
                        .then(SpokenRandomSetup.howToUse(controls)))
                .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED))));
  }

  boolean canStep(Turn turn) {
    return menu.canStep(turn);
  }

  MenuEdges edges() {
    return menu.edges();
  }

  void repeatSelected() {
    say(
        menu.selected()
            .map(item -> SpokenRandomSetup.stateOf(item, setup, mood))
            .orElse(SpokenMenu.NOTHING_SELECTED));
  }

  void raiseSelected() {
    menu.selected().ifPresent(this::raise);
  }

  void lowerSelected() {
    menu.selected().ifPresent(this::lower);
  }

  void respondTo(Gesture gesture) {
    switch (gesture) {
      case TAP_TOP, TAP_BOTTOM -> confirmSelected();
      case SWIPE_RIGHT -> raiseSelected();
      case SWIPE_LEFT -> lowerSelected();
      case SWIPE_DOWN, SWIPE_UP, TWO_FINGER_TAP, TWO_FINGER_SWIPE_UP -> {}
    }
  }

  void confirmSelected() {
    menu.selected()
        .ifPresentOrElse(
            item -> {
              if (item == RandomMenuItem.SIZE
                  || item == RandomMenuItem.ZOMBIES
                  || item == RandomMenuItem.DOGS) {
                say(SpokenRandomSetup.howToChange(controls));
              }
            },
            () -> say(SpokenMenu.NOTHING_SELECTED));
  }

  private void raise(RandomMenuItem item) {
    switch (item) {
      case SIZE -> change(item, setup.withLargerSize());
      case ZOMBIES -> change(item, setup.withMoreZombies());
      case DOGS -> change(item, setup.withMoreDogs());
      case BACK, START -> {}
    }
  }

  private void lower(RandomMenuItem item) {
    switch (item) {
      case SIZE -> change(item, setup.withSmallerSize());
      case ZOMBIES -> change(item, setup.withFewerZombies());
      case DOGS -> change(item, setup.withFewerDogs());
      case BACK, START -> {}
    }
  }

  private void change(RandomMenuItem item, RandomSetup changed) {
    RandomSetup before = setup;
    if (!changed.equals(setup)) {
      setup = changed;
      store.save(setup);
      showSelection();
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
    }
    String state = SpokenRandomSetup.stateOf(item, setup, mood);
    List<String> lowerings = item == RandomMenuItem.SIZE ? loweringsSince(before) : List.of();
    if (lowerings.isEmpty()) {
      say(state);
      return;
    }
    Announcement announcement = new Announcement(state + ".");
    for (String lowering : lowerings) {
      announcement = announcement.then(lowering);
    }
    speaker.say(announcement);
  }

  private List<String> loweringsSince(RandomSetup before) {
    List<String> lowerings = new ArrayList<>();
    for (EnemyKind kind : EnemyKind.values()) {
      EnemyCount after = setup.countOf(kind);
      if (!after.equals(before.countOf(kind)) && after instanceof EnemyCount.Exact lowered) {
        lowerings.add(SpokenRandomSetup.loweredTo(kind, lowered.count(), mood));
      }
    }
    return lowerings;
  }

  private void announce(MenuChange<RandomMenuItem> change) {
    display.slide(selectionScreen(), change.turn());
    if (change instanceof MenuChange.Selected<RandomMenuItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      say(SpokenRandomSetup.stateOf(selected.item(), setup, mood));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void showSelection() {
    display.show(selectionScreen());
  }

  private MenuScreen selectionScreen() {
    return new MenuScreen(
        SpokenRandomSetup.TITLE,
        menu.selected()
            .map(item -> SpokenRandomSetup.buttonOf(item, setup, mood).withEdges(menu.edges())));
  }

  private void say(String text) {
    speaker.say(new Announcement(text));
  }
}
