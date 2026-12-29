package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import lurkingfear.game.domain.Arena;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.Button;
import lurkingfear.game.domain.ButtonSlot;
import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.DevicePlatform;
import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.GeneratedLevel;
import lurkingfear.game.domain.LevelSize;
import lurkingfear.game.domain.MazeGenerator;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.RecordRow;
import lurkingfear.game.domain.RecordScreen;
import lurkingfear.game.domain.RoundScreen;
import lurkingfear.game.domain.ScreenSize;
import lurkingfear.game.domain.SeededRandomness;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.Tile;
import lurkingfear.game.domain.TouchSample;
import lurkingfear.game.domain.TouchTrace;
import org.junit.jupiter.api.Test;

class RandomModeTest {

  private static final MenuEdges BOTH_SIDES = new MenuEdges(true, true);
  private static final MenuEdges ONLY_LEFT = new MenuEdges(true, false);
  private static final MenuEdges ONLY_RIGHT = new MenuEdges(false, true);

  private static final ScreenSize SCREEN = new ScreenSize(400, 800);
  private static final double FRONT = 40;
  private static final double RANDOM_MENU_FRONT = FRONT + 30;
  private static final long SEED = 11;
  private static final TouchSample TOP_EDGE = new TouchSample(200, 100, 0);
  private static final TouchSample TOP_EDGE_RELEASED = new TouchSample(200, 100, 60_000);
  private static final String HOW_TO_USE =
      "Dreh dich, um zu wählen, wische nach rechts oder links zum Ändern, tippe zum Bestätigen.";

  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSoundStage stage = new RecordingSoundStage();
  private final RecordingDisplay display = new RecordingDisplay();
  private final RecordingMusicPlayer music = new RecordingMusicPlayer();
  private final InMemorySettingsStore settings = new InMemorySettingsStore();
  private final InMemoryHighscoreStore highscores = new InMemoryHighscoreStore();
  private final InMemoryRandomSetupStore randomSetups = new InMemoryRandomSetupStore();
  private final FakeHeadingSource heading = new FakeHeadingSource();
  private final SteppingClock clock = new SteppingClock();
  private final PlayGame game =
      new PlayGame(
          speaker,
          stage,
          new RecordingHaptics(),
          display,
          music,
          settings,
          highscores,
          randomSetups,
          heading,
          clock,
          new FixedCalendar(new CalendarDate(28, 12, 2026)),
          new SeededRandomness(SEED),
          DevicePlatform.IPHONE);

  @Test
  void the_random_mode_lies_right_of_the_story_mode() {
    openMainMenu();

    heading.turnTo(FRONT + 30);
    game.onFrame();

    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");
  }

  @Test
  void opening_the_random_menu_explains_it_and_offers_to_start() {
    openRandomMenu();

    assertThat(speaker.lastSpoken())
        .isEqualTo("Zufallsmodus. " + HOW_TO_USE + " Start: Mittel, 3 Zombies.");
    assertThat(display.lastScreen())
        .isEqualTo(
            new MenuScreen(
                "Zufallsmodus",
                Optional.of(
                    new Button("Start", Optional.of("Mittel, 3 Zombies")).withEdges(ONLY_LEFT))));
  }

  @Test
  void turning_left_names_dogs_zombies_level_size_and_back() {
    openRandomMenu();

    turnInRandomMenu(-30);
    assertThat(speaker.lastSpoken()).isEqualTo("Hunde: 0");
    turnInRandomMenu(-60);
    assertThat(speaker.lastSpoken()).isEqualTo("Zombies: 3");
    turnInRandomMenu(-90);
    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Mittel");
    turnInRandomMenu(-120);
    assertThat(speaker.lastSpoken()).isEqualTo("Zurück");
    turnInRandomMenu(0);
    assertThat(speaker.lastSpoken()).isEqualTo("Start: Mittel, 3 Zombies");
  }

  @Test
  void swiping_changes_the_level_size_and_stops_at_the_ends() {
    openRandomMenu();
    turnInRandomMenu(-90);

    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Groß");
    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Groß");
    touch(game, swipeLeft());
    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Klein");
    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Klein");
    assertThat(randomSetups.stored())
        .contains(new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(3)));
  }

  @Test
  void swiping_counts_the_zombies_from_zero_up_to_random() {
    openRandomMenu();
    turnInRandomMenu(-60);

    for (int swipe = 0; swipe < 4; swipe++) {
      touch(game, swipeLeft());
    }
    assertThat(speaker.lastSpoken()).isEqualTo("Zombies: 0");

    for (int swipe = 0; swipe < 10; swipe++) {
      touch(game, swipeRight());
    }
    assertThat(speaker.lastSpoken()).isEqualTo("Zombies: 10");
    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Zombies: Zufällig");
    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Zombies: Zufällig");
    assertThat(display.lastScreen())
        .isEqualTo(
            new MenuScreen(
                "Zufallsmodus",
                Optional.of(new Button("Zombies", Optional.of("Zufällig")).withEdges(BOTH_SIDES))));

    turnInRandomMenu(0);
    assertThat(speaker.lastSpoken()).isEqualTo("Start: Mittel, zufällig viele Zombies");
  }

  @Test
  void a_smaller_size_lowers_too_many_zombies_and_says_so() {
    randomSetups.save(new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(8)));
    openRandomMenu();
    turnInRandomMenu(-90);

    touch(game, swipeLeft());

    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Klein. Zombies auf 5 gesenkt.");
    assertThat(randomSetups.stored())
        .contains(new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(5)));
  }

  @Test
  void swiping_counts_the_dogs_from_zero_up_to_random() {
    openRandomMenu();
    turnInRandomMenu(-30);

    touch(game, swipeLeft());
    assertThat(speaker.lastSpoken()).isEqualTo("Hunde: 0");
    for (int swipe = 0; swipe < 3; swipe++) {
      touch(game, swipeRight());
    }
    assertThat(speaker.lastSpoken()).isEqualTo("Hunde: 3");
    touch(game, swipeRight());
    assertThat(speaker.lastSpoken()).isEqualTo("Hunde: Zufällig");
    assertThat(randomSetups.stored())
        .contains(
            new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(3), new EnemyCount.Rolled()));

    turnInRandomMenu(0);
    assertThat(speaker.lastSpoken()).isEqualTo("Start: Mittel, 3 Zombies, zufällig viele Hunde");
  }

  @Test
  void the_start_button_counts_a_single_dog() {
    randomSetups.save(
        new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(3), new EnemyCount.Exact(1)));

    openRandomMenu();

    assertThat(speaker.lastSpoken()).endsWith("Start: Mittel, 3 Zombies, 1 Hund.");
    assertThat(display.lastScreen())
        .isEqualTo(
            new MenuScreen(
                "Zufallsmodus",
                Optional.of(
                    new Button("Start", Optional.of("Mittel, 3 Zombies, 1 Hund"))
                        .withEdges(ONLY_LEFT))));
  }

  @Test
  void a_smaller_size_lowers_too_many_zombies_and_dogs_and_says_both() {
    randomSetups.save(
        new RandomSetup(LevelSize.MEDIUM, new EnemyCount.Exact(8), new EnemyCount.Exact(3)));
    openRandomMenu();
    turnInRandomMenu(-90);

    touch(game, swipeLeft());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Levelgröße: Klein. Zombies auf 5 gesenkt. Hunde auf 2 gesenkt.");
  }

  @Test
  void a_smaller_size_lowering_only_the_dogs_names_only_the_dogs() {
    randomSetups.save(
        new RandomSetup(LevelSize.LARGE, new EnemyCount.Exact(2), new EnemyCount.Exact(5)));
    openRandomMenu();
    turnInRandomMenu(-90);

    touch(game, swipeLeft());

    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Mittel. Hunde auf 3 gesenkt.");
  }

  @Test
  void the_cute_mood_counts_puppies() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));
    randomSetups.save(
        new RandomSetup(LevelSize.LARGE, new EnemyCount.Exact(2), new EnemyCount.Exact(5)));
    openRandomMenu();
    turnInRandomMenu(-30);
    assertThat(speaker.lastSpoken()).isEqualTo("Welpen: 5");

    turnInRandomMenu(-90);
    touch(game, swipeLeft());

    assertThat(speaker.lastSpoken()).isEqualTo("Levelgröße: Mittel. Welpen auf 3 gesenkt.");
  }

  @Test
  void the_saved_setup_is_announced_on_opening() {
    randomSetups.save(new RandomSetup(LevelSize.LARGE, new EnemyCount.Exact(1)));

    openRandomMenu();

    assertThat(speaker.lastSpoken()).endsWith("Start: Groß, 1 Zombie.");
  }

  @Test
  void the_cute_mood_counts_unicorns() {
    settings.save(GameSettings.defaults().withMood(Mood.CUTE));

    openRandomMenu();
    turnInRandomMenu(-60);

    assertThat(speaker.lastSpoken()).isEqualTo("Einhörner: 3");
  }

  @Test
  void a_tap_on_a_setting_explains_how_to_change_it() {
    openRandomMenu();
    turnInRandomMenu(-90);

    touch(game, tap());

    assertThat(speaker.lastSpoken()).isEqualTo("Wische nach rechts oder links, um zu ändern.");
  }

  @Test
  void swipe_up_repeats_title_selection_and_how_to_use() {
    openRandomMenu();

    touch(game, swipeUp());

    assertThat(speaker.lastSpoken())
        .isEqualTo("Zufallsmodus. Start: Mittel, 3 Zombies. " + HOW_TO_USE);
  }

  @Test
  void back_returns_to_the_main_menu_at_the_random_mode() {
    openRandomMenu();
    turnInRandomMenu(-120);
    touch(game, tap());

    heading.turnTo(FRONT + 30);
    game.onFrame();
    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");
  }

  @Test
  void back_from_the_random_menu_opens_the_main_menu() {
    openRandomMenu();
    turnInRandomMenu(-120);

    touch(game, tap());

    assertThat(speaker.lastSpoken()).startsWith("Hauptmenü.");
    assertThat(display.lastScreen()).isNotInstanceOf(MenuScreen.class);
  }

  @Test
  void start_opens_the_briefing_and_a_tap_starts_the_round_with_the_arcade_music() {
    openRandomMenu();

    touch(game, tap());
    assertThat(display.lastScreen()).isInstanceOf(BriefingScreen.class);
    assertThat(((BriefingScreen) display.lastScreen()).heading())
        .isEqualTo("Zufall — Ein unbekanntes Stockwerk");
    assertThat(speaker.lastSpoken()).contains("3 Zombies warten in der Dunkelheit.");

    touch(game, tap());
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(music.lastCall()).isEqualTo("play ARCADE");
  }

  @Test
  void a_rolled_number_stays_secret_in_the_briefing() {
    randomSetups.save(new RandomSetup(LevelSize.SMALL, new EnemyCount.Rolled()));
    openRandomMenu();

    touch(game, tap());

    assertThat(speaker.lastSpoken()).contains("Unbekannt viele Zombies");
  }

  @Test
  void reaching_the_lift_offers_retry_the_random_menu_and_the_main_menu() {
    GeneratedLevel level = startSmallLevelWith(0);
    assertThat(stage.listener()).isEqualTo(level.arena().centerOf(level.start()));

    reachTheLift(level);

    RecordScreen result = (RecordScreen) display.lastScreen();
    assertThat(result.heading()).isEqualTo("Fahrstuhl erreicht");
    assertThat(result.rows())
        .extracting(RecordRow::label)
        .containsExactly("Zeit", "Erkundung", "Zombies", "Schüsse", "Treffer", "Kopfschüsse");
    assertThat(result.highlight())
        .hasValueSatisfying(rank -> assertThat(rank.label()).isEqualTo("Rang"));
    assertThat(result.rows()).contains(new RecordRow("Zombies", "0 von 0"));
    assertThat(result.buttonSlot())
        .contains(ButtonSlot.holding(Button.labeled("Erneut versuchen").withEdges(ONLY_RIGHT)));
    assertThat(speaker.lastSpoken())
        .startsWith("Fahrstuhl erreicht. Rang ")
        .contains("Prozent erkundet.")
        .doesNotContain("Zombies S")
        .endsWith(RESULT_MENU_OPENED);
    assertThat(highscores.load()).isEmpty();

    turnInResult(30);
    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");
    assertThat(((RecordScreen) display.lastScreen()).buttonSlot())
        .contains(ButtonSlot.holding(Button.labeled("Zufallsmodus").withEdges(BOTH_SIDES)));
    turnInResult(60);
    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü");
    assertThat(((RecordScreen) display.lastScreen()).buttonSlot())
        .contains(ButtonSlot.holding(Button.labeled("Hauptmenü").withEdges(ONLY_LEFT)));
  }

  @Test
  void retry_replays_the_same_maze_with_the_same_zombies() {
    GeneratedLevel level = startSmallLevelWith(3);
    List<Position> firstZombies = zombieSoundsOf(stage.takePlayed());
    dieOrReachTheLift(level);
    int screensBefore = display.screens().size();
    int spokenBefore = speaker.spoken().size();
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.listener()).isEqualTo(level.arena().centerOf(level.start()));
    assertThat(zombieSoundsOf(stage.takePlayed())).isEqualTo(firstZombies).isNotEmpty();
    assertThat(display.screens().subList(screensBefore, display.screens().size()))
        .noneMatch(BriefingScreen.class::isInstance);
    assertThat(display.lastScreen()).isInstanceOf(RoundScreen.class);
    assertThat(speaker.spoken()).hasSize(spokenBefore);
    assertThat(music.lastCall()).isEqualTo("play ARCADE");
  }

  @Test
  void the_random_mode_entry_returns_to_the_random_menu() {
    reachTheLift(startSmallLevelWith(0));
    turnInResult(30);
    stage.takePlayed();

    touch(game, tap());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(speaker.lastSpoken()).endsWith("Start: Klein, 0 Zombies.");
    assertThat(music.lastCall()).isEqualTo("play MENU");

    heading.turnTo(resultFront + 30 - 120);
    game.onFrame();
    touch(game, tap());
    assertThat(speaker.lastSpoken()).startsWith("Hauptmenü. Dreh dich, um zu wählen,");
  }

  @Test
  void the_main_menu_entry_skips_the_random_menu() {
    reachTheLift(startSmallLevelWith(0));
    turnInResult(60);
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
    assertThat(speaker.lastSpoken()).startsWith("Hauptmenü. Dreh dich, um zu wählen,");
    assertThat(music.lastCall()).isEqualTo("play MENU");
  }

  @Test
  void dying_in_the_random_mode_offers_the_same_three_entries() {
    GeneratedLevel level = startSmallLevelWith(4);

    dieThreeTilesShortOfTheLift(level);

    assertThat(((RecordScreen) display.lastScreen()).heading()).isEqualTo("Game over");
    assertThat(speaker.lastSpoken()).startsWith("Du bist tot. ").endsWith(RESULT_MENU_OPENED);
    turnInResult(30);
    assertThat(speaker.lastSpoken()).isEqualTo("Zufallsmodus");
    turnInResult(60);
    assertThat(speaker.lastSpoken()).isEqualTo("Hauptmenü");
  }

  private static final String RESULT_MENU_OPENED =
      "Dreh dich, um zu wählen, tippe zum Bestätigen, nach oben wischen wiederholt. Erneut"
          + " versuchen.";
  private double resultFront;

  private GeneratedLevel startSmallLevelWith(int zombies) {
    randomSetups.save(new RandomSetup(LevelSize.SMALL, new EnemyCount.Exact(zombies)));
    GeneratedLevel level =
        MazeGenerator.generate(LevelSize.SMALL, zombies, new SeededRandomness(SEED));
    openRandomMenu();
    touch(game, tap());
    heading.turnTo(FRONT);
    touch(game, tap());
    return level;
  }

  private void reachTheLift(GeneratedLevel level) {
    walkAlong(pathToTheExit(level));
    awaitTheResult(50);
  }

  private void dieThreeTilesShortOfTheLift(GeneratedLevel level) {
    List<Position> path = pathToTheExit(level);
    walkAlong(path.subList(0, path.size() - 3));
    awaitTheResult(1200);
  }

  private void dieOrReachTheLift(GeneratedLevel level) {
    walkAlong(pathToTheExit(level));
    awaitTheResult(1200);
  }

  private void awaitTheResult(int mostFrames) {
    for (int frame = 0;
        frame < mostFrames && !(display.lastScreen() instanceof RecordScreen);
        frame++) {
      clock.advance(100);
      game.onFrame();
    }
    assertThat(display.lastScreen()).isInstanceOf(RecordScreen.class);
    resultFront = heading.currentFacing().degrees();
  }

  private void turnInResult(double degreesFromFront) {
    heading.turnTo(resultFront + degreesFromFront);
    game.onFrame();
  }

  private static List<Position> zombieSoundsOf(List<SoundCue> cues) {
    return cues.stream().flatMap(cue -> cue.source().stream()).toList();
  }

  @Test
  void start_plays_the_opening_sound() {
    openRandomMenu();
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_OPEN));
  }

  @Test
  void a_changed_size_plays_the_select_sound_and_the_limit_nothing() {
    openRandomMenu();
    turnInRandomMenu(-90);
    stage.takePlayed();

    touch(game, swipeRight());
    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_SELECT));

    touch(game, swipeRight());
    assertThat(stage.takePlayed()).isEmpty();
  }

  @Test
  void back_after_a_round_plays_the_closing_sound() {
    reachTheLift(startSmallLevelWith(0));
    turnInResult(30);
    touch(game, tap());
    heading.turnTo(resultFront + 30 - 120);
    game.onFrame();
    stage.takePlayed();

    touch(game, tap());

    assertThat(stage.takePlayed()).containsExactly(SoundCue.atListener(Sound.MENU_CLOSE));
  }

  private static List<Position> pathToTheExit(GeneratedLevel level) {
    Arena arena = level.arena();
    Map<Tile, Integer> towardsTheExit = arena.walkingDistancesFrom(level.exit());
    List<Position> route = new ArrayList<>();
    Tile here = level.start();
    while (!here.equals(level.exit())) {
      Tile current = here;
      here =
          towardsTheExit.keySet().stream()
              .filter(tile ->
                  Math.abs(tile.column() - current.column()) + Math.abs(tile.row() - current.row())
                      == 1)
              .filter(tile -> towardsTheExit.get(tile) == towardsTheExit.get(current) - 1)
              .findFirst()
              .orElseThrow();
      route.add(arena.centerOf(here));
    }
    return route;
  }

  private void walkAlong(List<Position> route) {
    game.onFingerDown(0, TOP_EDGE, SCREEN);
    for (Position target : route) {
      for (int frame = 0; frame < 30; frame++) {
        Position here = stage.listener();
        if (here.distanceTo(target).meters() < 0.1
            || display.lastScreen() instanceof RecordScreen) {
          break;
        }
        heading.turnTo(FRONT + here.bearingTo(target).degrees());
        clock.advance(50);
        game.onFrame();
      }
    }
    releaseTopEdge(game);
  }

  private void openMainMenu() {
    game.begin();
    heading.turnTo(FRONT);
    touch(game, tap());
  }

  private void openRandomMenu() {
    openMainMenu();
    heading.turnTo(RANDOM_MENU_FRONT);
    game.onFrame();
    touch(game, tap());
  }

  private void turnInRandomMenu(double degreesFromStart) {
    heading.turnTo(RANDOM_MENU_FRONT + degreesFromStart);
    game.onFrame();
  }

  private static void touch(PlayGame game, TouchTrace trace) {
    game.onFingerDown(0, trace.start(), SCREEN);
    game.onFingerUp(0, trace.end(), SCREEN);
  }

  private static void releaseTopEdge(PlayGame game) {
    game.onFingerUp(0, TOP_EDGE_RELEASED, SCREEN);
  }

  private static TouchTrace tap() {
    return move(0, 0);
  }

  private static TouchTrace swipeUp() {
    return move(0, -150);
  }

  private static TouchTrace swipeRight() {
    return move(150, 0);
  }

  private static TouchTrace swipeLeft() {
    return move(-150, 0);
  }

  private static TouchTrace move(double rightward, double downward) {
    return new TouchTrace(
        new TouchSample(200, 400, 0), new TouchSample(200 + rightward, 400 + downward, 200));
  }
}
