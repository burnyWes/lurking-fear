package lurkingfear.game.application;

import java.util.List;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.GestureRecognizer;
import lurkingfear.game.domain.GestureThresholds;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.HeadingReference;
import lurkingfear.game.domain.HeadingSource;
import lurkingfear.game.domain.MainMenu;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuItem;
import lurkingfear.game.domain.Randomness;
import lurkingfear.game.domain.Round;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.TouchTrace;
import lurkingfear.game.domain.WeaponKind;

public final class PlayGame {

  private static final Announcement HOW_TO_OPEN_MENU =
      new Announcement(
          "VoiceOver jetzt mit Dreifachklick ausschalten. Halte das iPhone vor dich und tippe,"
              + " um das Hauptmenü zu öffnen.");
  private static final String MENU_INTRODUCTION =
      "Hauptmenü. Dreh dich, um zu wählen, tippe zum Bestätigen. ";
  private static final Announcement TUTORIAL = new Announcement("Tutorial");
  private static final Announcement ARCADE = new Announcement("Arcade-Modus");
  private static final Announcement NOTHING_SELECTED =
      new Announcement("Kein Menüpunkt ausgewählt. Dreh dich zurück nach vorne.");
  private static final Announcement ROUND_STARTED =
      new Announcement(
          "Vor dir steht ein Zombie. Nach unten wischen schießt, nach rechts wischen lädt nach,"
              + " nach links wischen wechselt die Waffe.");
  private static final Announcement PISTOL = new Announcement("Pistole");
  private static final Announcement SHOTGUN = new Announcement("Schrotflinte");

  private enum Phase {
    AWAITING_MENU,
    IN_MENU,
    IN_ROUND
  }

  private final Speaker speaker;
  private final SoundStage stage;
  private final HeadingSource headingSource;
  private final Clock clock;
  private final Randomness randomness;
  private final GestureRecognizer recognizer = new GestureRecognizer(GestureThresholds.standard());
  private final MainMenu menu = new MainMenu();
  private Phase phase = Phase.AWAITING_MENU;
  private Round round;
  private HeadingReference front;

  public PlayGame(
      Speaker speaker,
      SoundStage stage,
      HeadingSource headingSource,
      Clock clock,
      Randomness randomness) {
    this.speaker = speaker;
    this.stage = stage;
    this.headingSource = headingSource;
    this.clock = clock;
    this.randomness = randomness;
  }

  public void begin() {
    speaker.say(HOW_TO_OPEN_MENU);
  }

  public void onFrame() {
    switch (phase) {
      case AWAITING_MENU -> {}
      case IN_MENU -> menu.turnTo(currentHeading()).ifPresent(this::announce);
      case IN_ROUND -> advanceRound();
    }
  }

  public void onTouch(TouchTrace trace, ScreenSize screen) {
    recognizer.recognize(trace, screen).ifPresent(this::respondTo);
  }

  private void respondTo(Gesture gesture) {
    switch (phase) {
      case AWAITING_MENU -> {
        if (gesture.isTap()) {
          openMenu();
        }
      }
      case IN_MENU -> {
        if (gesture.isTap()) {
          confirmSelection();
        }
      }
      case IN_ROUND -> respondInRound(gesture);
    }
  }

  private void respondInRound(Gesture gesture) {
    if (round.isOver()) {
      return;
    }
    switch (gesture) {
      case SWIPE_DOWN -> play(round.shoot(currentHeading().direction(), clock.now()));
      case SWIPE_RIGHT -> play(round.reload(clock.now()));
      case SWIPE_LEFT -> switchWeapon();
      case TAP_TOP, TAP_BOTTOM -> {}
    }
  }

  private void switchWeapon() {
    play(round.switchWeapon(clock.now()));
    speaker.say(nameOf(round.drawnWeapon()));
  }

  private void announce(MenuChange change) {
    if (change instanceof MenuChange.Selected selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      speaker.say(nameOf(selected.item()));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void openMenu() {
    fixFront();
    menu.open();
    phase = Phase.IN_MENU;
    speaker.say(new Announcement(MENU_INTRODUCTION + nameOf(MenuItem.TUTORIAL).text()));
  }

  private void confirmSelection() {
    menu.selected().ifPresentOrElse(this::confirm, () -> speaker.say(NOTHING_SELECTED));
  }

  private void confirm(MenuItem item) {
    stage.play(SoundCue.atListener(Sound.MENU_CONFIRM));
    startRound(item);
  }

  private void startRound(MenuItem item) {
    fixFront();
    round =
        switch (item) {
          case TUTORIAL -> Round.tutorial(clock.now(), randomness);
          case ARCADE -> Round.arcade(clock.now(), randomness);
        };
    phase = Phase.IN_ROUND;
    stage.placeListener(round.playerPosition());
    stage.face(currentHeading());
    speaker.say(introductionTo(item));
    play(round.advance(clock.now()));
  }

  private void advanceRound() {
    stage.face(currentHeading());
    play(round.advance(clock.now()));
    if (round.statisticsDue(clock.now())) {
      speaker.say(new Announcement(SpokenStatistics.of(round.statistics())));
      phase = Phase.AWAITING_MENU;
    }
  }

  private static Announcement introductionTo(MenuItem item) {
    return switch (item) {
      case TUTORIAL -> ROUND_STARTED;
      case ARCADE -> ARCADE;
    };
  }

  private static Announcement nameOf(WeaponKind weapon) {
    return switch (weapon) {
      case PISTOL -> PISTOL;
      case SHOTGUN -> SHOTGUN;
    };
  }

  private static Announcement nameOf(MenuItem item) {
    return switch (item) {
      case TUTORIAL -> TUTORIAL;
      case ARCADE -> ARCADE;
    };
  }

  private void fixFront() {
    front = new HeadingReference(headingSource.currentFacing());
  }

  private Heading currentHeading() {
    return front.headingOf(headingSource.currentFacing());
  }

  private void play(List<SoundCue> cues) {
    cues.forEach(stage::play);
  }
}
