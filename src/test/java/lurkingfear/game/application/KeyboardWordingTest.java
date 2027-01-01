package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.EnemyKind;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.HighscoreItem;
import lurkingfear.game.domain.Kills;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.OptionsItem;
import lurkingfear.game.domain.ResultMenuItem;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class KeyboardWordingTest {

  private static final String GESTURE_WORDS = "(?isU).*\\b(wisch|tipp|finger|handy).*";
  private static final ControlScheme KEYS = ControlScheme.KEYBOARD;

  @Test
  void the_menu_hints_name_keys_and_no_gestures() {
    List<String> texts = new ArrayList<>();
    texts.add(SpokenMenu.howToChoose(KEYS).text());
    texts.add(SpokenMenu.howToChooseAndRepeat(KEYS).text());
    texts.add(SpokenRandomSetup.howToUse(KEYS).text());
    texts.add(SpokenRandomSetup.howToChange(KEYS));
    texts.add(SpokenHighscore.howToReturn(KEYS));
    texts.add(
        SpokenHighscore.describe(HighscoreItem.BACK, Optional.empty(), Mood.SCARY, KEYS).text());
    for (OptionsItem item : OptionsItem.values()) {
      for (OptionsOrigin origin : OptionsOrigin.values()) {
        texts.add(SpokenOptions.hintFor(item, origin, KEYS).text());
      }
    }

    assertThat(texts).noneMatch(text -> text.matches(GESTURE_WORDS));
  }

  @Test
  void the_pause_hints_name_keys_and_no_gestures() {
    assertThat(
            List.of(
                SpokenPause.howToChoose(KEYS, true),
                SpokenPause.howToChoose(KEYS, false),
                SpokenPause.howToChooseAndRepeat(KEYS, true),
                SpokenPause.howToChooseAndRepeat(KEYS, false)))
        .extracting(Announcement::text)
        .noneMatch(text -> text.matches(GESTURE_WORDS))
        .allMatch(text -> text.contains("Escape spielt weiter."));
  }

  @Test
  void the_briefings_and_round_hints_name_keys_and_no_gestures() {
    List<PlayedLevel> levels =
        List.of(
            new PlayedLevel.Tutorial(),
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
            new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
            new PlayedLevel.Arcade(),
            LevelBriefingTest.randomLevel(3, new EnemyCount.Exact(3)));
    List<String> texts = new ArrayList<>();
    texts.addAll(SpokenControls.fighting(KEYS));
    texts.addAll(SpokenControls.walking(KEYS));
    for (PlayedLevel level : levels) {
      for (Mood mood : Mood.values()) {
        texts.add(LevelBriefing.of(level, mood, KEYS).spoken().text());
      }
    }

    assertThat(texts).noneMatch(text -> text.matches(GESTURE_WORDS));
  }

  @Test
  void the_results_name_keys_and_no_gestures() {
    RoundStatistics exitReached =
        new RoundStatistics(
            RoundEnding.EXIT_REACHED,
            Kills.none().plus(EnemyKind.ZOMBIE, 1),
            new Milliseconds(80_000),
            9,
            5,
            1);
    RoundStatistics killed =
        new RoundStatistics(
            RoundEnding.PLAYER_KILLED,
            Kills.none().plus(EnemyKind.ZOMBIE, 1),
            new Milliseconds(80_000),
            9,
            5,
            1);

    assertThat(
            List.of(
                SpokenStatistics.of(
                    exitReached,
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
                    KEYS),
                SpokenStatistics.of(
                    exitReached,
                    false,
                    Mood.SCARY,
                    new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
                    KEYS),
                SpokenStatistics.of(killed, true, Mood.CUTE, new PlayedLevel.Arcade(), KEYS),
                SpokenStatistics.of(
                    exitReached,
                    false,
                    Mood.SCARY,
                    LevelBriefingTest.randomLevel(1, new EnemyCount.Exact(1)),
                    KEYS)))
        .extracting(Announcement::text)
        .noneMatch(text -> text.matches(GESTURE_WORDS));
  }

  @Test
  void the_result_menu_names_keys_and_no_gestures() {
    Announcement statistics = new Announcement("Du bist tot.");

    assertThat(
            List.of(
                SpokenResult.onOpening(statistics, KEYS),
                SpokenResult.onRepeating(statistics, Optional.of(ResultMenuItem.RETRY), KEYS)))
        .extracting(Announcement::text)
        .containsExactly(
            "Du bist tot. Wähle mit Pfeil links und rechts, bestätige mit Enter, I wiederholt."
                + " Erneut versuchen.",
            "Du bist tot. Erneut versuchen. Wähle mit Pfeil links und rechts, bestätige mit"
                + " Enter.");
  }

  @Test
  void the_turn_speed_names_both_speeds() {
    assertThat(SpokenOptions.stateOf(OptionsItem.TURN_SPEED, GameSettings.defaults()))
        .isEqualTo("Drehtempo 90 Grad pro Sekunde, schnell 270.");
  }

  @Test
  void the_hint_repetition_names_its_key_or_its_gesture() {
    assertThat(SpokenPause.howToRepeatTheHint(KEYS).text())
        .isEqualTo("H wiederholt den letzten Hinweis.");
    assertThat(SpokenPause.howToRepeatTheHint(ControlScheme.TOUCH).text())
        .isEqualTo("Wische nach unten für den letzten Hinweis.");
  }
}
