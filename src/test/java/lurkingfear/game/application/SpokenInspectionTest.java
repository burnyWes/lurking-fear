package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import lurkingfear.game.domain.Barrier;
import lurkingfear.game.domain.Find;
import lurkingfear.game.domain.FindKind;
import lurkingfear.game.domain.FindSpotLetter;
import lurkingfear.game.domain.Inspection;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class SpokenInspectionTest {

  @Test
  void level_one_names_furniture_a_wardrobe_and_the_rain_at_the_window() {
    assertThat(spoken(StoryLevel.ONE, new Inspection.Plain(Barrier.SMALL), Mood.SCARY))
        .isEqualTo("Ein Möbelstück.");
    assertThat(spoken(StoryLevel.ONE, new Inspection.Plain(Barrier.MEDIUM), Mood.SCARY))
        .isEqualTo("Ein Schrank.");
    assertThat(spoken(StoryLevel.ONE, new Inspection.Window(), Mood.SCARY))
        .isEqualTo("Ein Fenster. Der Regen prasselt gegen die Scheibe.");
  }

  @Test
  void level_two_names_a_box_and_a_shelf() {
    assertThat(spoken(StoryLevel.TWO, new Inspection.Plain(Barrier.SMALL), Mood.SCARY))
        .isEqualTo("Eine Kiste.");
    assertThat(spoken(StoryLevel.TWO, new Inspection.Plain(Barrier.MEDIUM), Mood.SCARY))
        .isEqualTo("Ein Regal voller Kartons.");
    assertThat(spoken(StoryLevel.TWO, new Inspection.Window(), Mood.SCARY))
        .isEqualTo("Ein Fenster. Es regnet stark.");
  }

  @Test
  void level_three_names_a_bar_table_and_a_counter() {
    assertThat(spoken(StoryLevel.THREE, new Inspection.Plain(Barrier.SMALL), Mood.SCARY))
        .isEqualTo("Ein Stehtisch voller leerer Gläser.");
    assertThat(spoken(StoryLevel.THREE, new Inspection.Plain(Barrier.MEDIUM), Mood.SCARY))
        .isEqualTo("Eine Theke.");
    assertThat(spoken(StoryLevel.THREE, new Inspection.Window(), Mood.SCARY))
        .isEqualTo("Ein großes Fenster. Draußen tobt der Regen.");
  }

  @Test
  void the_test_levels_speak_like_level_two() {
    assertThat(spoken(StoryLevel.OBSTACLE_TEST, new Inspection.Plain(Barrier.SMALL), Mood.CUTE))
        .isEqualTo(spoken(StoryLevel.TWO, new Inspection.Plain(Barrier.SMALL), Mood.CUTE));
  }

  @Test
  void the_cute_mood_has_its_own_words() {
    assertThat(spoken(StoryLevel.TWO, new Inspection.Plain(Barrier.MEDIUM), Mood.CUTE))
        .isEqualTo("Ein Regal voller Kuscheltierkartons.");
  }

  @Test
  void the_desk_in_level_three_tells_of_the_shotgun_and_later_of_the_empty_holder() {
    Inspection.Spot found =
        new Inspection.Spot(
            FindSpotLetter.of('a'), false, Optional.of(new Find(FindKind.SHOTGUN, 1)));
    Inspection.Spot emptied = new Inspection.Spot(FindSpotLetter.of('a'), true, Optional.empty());

    assertThat(spoken(StoryLevel.THREE, found, Mood.SCARY))
        .isEqualTo(
            "Der Schreibtisch des Hausmeisters. Darunter klemmt eine Schrotflinte."
                + " Mit einem Wisch nach links wechsle ich die Waffe.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.SCARY))
        .isEqualTo("Der Schreibtisch des Hausmeisters. Die Halterung darunter ist leer.");
    assertThat(spoken(StoryLevel.THREE, found, Mood.CUTE))
        .isEqualTo(
            "Der Schreibtisch des Hausmeisters. Darunter klemmt eine Glitzerkanone."
                + " Mit einem Wisch nach links wechsle ich die Waffe.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.CUTE))
        .isEqualTo("Der Schreibtisch des Hausmeisters. Nur noch Glitzerstaub.");
  }

  @Test
  void the_shotgun_at_the_desk_is_switched_to_with_c_on_the_keyboard() {
    Inspection.Spot found =
        new Inspection.Spot(
            FindSpotLetter.of('a'), false, Optional.of(new Find(FindKind.SHOTGUN, 1)));

    assertThat(
            SpokenInspection.of(StoryLevel.THREE, found, Mood.SCARY, ControlScheme.KEYBOARD).text())
        .isEqualTo(
            "Der Schreibtisch des Hausmeisters. Darunter klemmt eine Schrotflinte."
                + " Mit der Taste C wechsle ich die Waffe.");
  }

  @Test
  void the_kitchen_cupboard_in_level_one_tells_how_to_use_the_medikit() {
    Inspection.Spot found =
        new Inspection.Spot(
            FindSpotLetter.of('e'), false, Optional.of(new Find(FindKind.MEDIKIT, 1)));

    assertThat(spoken(StoryLevel.ONE, found, Mood.SCARY))
        .isEqualTo(
            "Der Küchenschrank. Ganz hinten steht mein Verbandskasten."
                + " Mit einem Wisch mit zwei Fingern nach oben benutze ich es.");
    assertThat(spoken(StoryLevel.ONE, found, Mood.CUTE))
        .isEqualTo(
            "Der Küchenschrank. Ganz hinten steht mein Pflasterkästchen mit"
                + " Regenbogenpflastern. Mit einem Wisch mit zwei Fingern nach oben benutze ich"
                + " es.");
    assertThat(
            SpokenInspection.of(StoryLevel.ONE, found, Mood.SCARY, ControlScheme.KEYBOARD).text())
        .endsWith(" Mit der Taste M benutze ich es.");
  }

  private static String spoken(StoryLevel level, Inspection inspection, Mood mood) {
    return SpokenInspection.of(level, inspection, mood, ControlScheme.TOUCH).text();
  }
}
