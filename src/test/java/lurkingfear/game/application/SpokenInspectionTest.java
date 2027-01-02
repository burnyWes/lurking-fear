package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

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
    assertThat(spoken(StoryLevel.ONE, new Inspection.Window(false), Mood.SCARY))
        .isEqualTo("Ein Fenster. Der Regen prasselt gegen die Scheibe.");
  }

  @Test
  void level_two_names_a_box_and_a_shelf() {
    assertThat(spoken(StoryLevel.TWO, new Inspection.Plain(Barrier.SMALL), Mood.SCARY))
        .isEqualTo("Eine Kiste.");
    assertThat(spoken(StoryLevel.TWO, new Inspection.Plain(Barrier.MEDIUM), Mood.SCARY))
        .isEqualTo("Ein Regal voller Kartons.");
    assertThat(spoken(StoryLevel.TWO, new Inspection.Window(false), Mood.SCARY))
        .isEqualTo("Ein Fenster. Es regnet stark.");
  }

  @Test
  void level_three_names_a_bar_table_and_a_counter() {
    assertThat(spoken(StoryLevel.THREE, new Inspection.Plain(Barrier.SMALL), Mood.SCARY))
        .isEqualTo("Ein Stehtisch voller leerer Gläser.");
    assertThat(spoken(StoryLevel.THREE, new Inspection.Plain(Barrier.MEDIUM), Mood.SCARY))
        .isEqualTo("Eine Theke.");
    assertThat(spoken(StoryLevel.THREE, new Inspection.Window(false), Mood.SCARY))
        .isEqualTo("Ein großes Fenster. Draußen tobt der Regen.");
  }

  @Test
  void the_broken_window_in_level_three_tells_where_the_dog_came_through() {
    assertThat(spoken(StoryLevel.THREE, new Inspection.Window(true), Mood.SCARY))
        .isEqualTo(
            "Ein zerborstenes Fenster. Regen und Wind peitschen herein, am Boden knirschen"
                + " Scherben. Hier ist der Hund durchgekommen.");
    assertThat(spoken(StoryLevel.THREE, new Inspection.Window(true), Mood.CUTE))
        .isEqualTo(
            "Ein offenes Fenster. Der Regen hüpft herein und lässt die Glitzerscherben"
                + " funkeln. Hier ist das Hündchen hereingehüpft.");
  }

  @Test
  void the_broken_window_in_the_dog_test_lets_the_rain_in() {
    assertThat(spoken(StoryLevel.DOG_TEST, new Inspection.Window(true), Mood.SCARY))
        .isEqualTo("Ein zerbrochenes Fenster. Der Regen prasselt herein.");
    assertThat(spoken(StoryLevel.DOG_TEST, new Inspection.Window(true), Mood.CUTE))
        .isEqualTo("Ein offenes Fenster. Der Regen tanzt herein.");
    assertThat(spoken(StoryLevel.DOG_TEST, new Inspection.Window(false), Mood.SCARY))
        .isEqualTo("Ein Fenster. Es regnet stark.");
  }

  @Test
  void a_level_without_a_trigger_has_no_broken_window() {
    assertThatThrownBy(() -> spoken(StoryLevel.ONE, new Inspection.Window(true), Mood.SCARY))
        .isInstanceOf(IllegalArgumentException.class);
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

  @Test
  void the_rolling_cabinet_in_level_two_holds_rounds() {
    Inspection.Spot found = spotHolding('a', new Find(FindKind.PISTOL_ROUNDS, 30));
    Inspection.Spot emptied = emptiedSpot('a');

    assertThat(spoken(StoryLevel.TWO, found, Mood.SCARY))
        .isEqualTo(
            "Ein Rollcontainer. In der obersten Schublade liegt eine Schachtel mit 30 Pistolenkugeln.");
    assertThat(spoken(StoryLevel.TWO, emptied, Mood.SCARY))
        .isEqualTo("Ein Rollcontainer. Die Schubladen sind leer.");
    assertThat(spoken(StoryLevel.TWO, found, Mood.CUTE))
        .isEqualTo(
            "Ein Rollcontainer. In der obersten Schublade liegt eine Dose mit 30 Zauberfunken.");
    assertThat(spoken(StoryLevel.TWO, emptied, Mood.CUTE))
        .isEqualTo("Ein Rollcontainer. Nur noch Radiergummis mit Erdbeerduft.");
  }

  @Test
  void the_dusty_filing_cabinet_in_level_two_holds_rounds() {
    Inspection.Spot found = spotHolding('b', new Find(FindKind.PISTOL_ROUNDS, 30));
    Inspection.Spot emptied = emptiedSpot('b');

    assertThat(spoken(StoryLevel.TWO, found, Mood.SCARY))
        .isEqualTo(
            "Ein verstaubter Aktenschrank. Zwischen den Ordnern steckt eine Schachtel mit 30 Pistolenkugeln.");
    assertThat(spoken(StoryLevel.TWO, emptied, Mood.SCARY))
        .isEqualTo("Ein verstaubter Aktenschrank. Nur noch vergilbte Ordner.");
    assertThat(spoken(StoryLevel.TWO, found, Mood.CUTE))
        .isEqualTo(
            "Ein verstaubter Aktenschrank. Zwischen den Ordnern steckt eine Dose mit 30 Zauberfunken.");
    assertThat(spoken(StoryLevel.TWO, emptied, Mood.CUTE))
        .isEqualTo("Ein verstaubter Aktenschrank. Nur noch Ordner mit Einhornaufklebern.");
  }

  @Test
  void the_table_in_level_two_holds_a_medikit_without_telling_how_to_use_it() {
    Inspection.Spot found = spotHolding('c', new Find(FindKind.MEDIKIT, 1));
    Inspection.Spot emptied = emptiedSpot('c');

    assertThat(spoken(StoryLevel.TWO, found, Mood.SCARY))
        .isEqualTo("Ein Tisch. Darauf steht ein Verbandskasten.");
    assertThat(spoken(StoryLevel.TWO, emptied, Mood.SCARY)).isEqualTo("Ein Tisch. Nur noch Staub.");
    assertThat(spoken(StoryLevel.TWO, found, Mood.CUTE))
        .isEqualTo("Ein Tisch. Darauf steht ein Pflasterkästchen mit Regenbogenpflastern.");
    assertThat(spoken(StoryLevel.TWO, emptied, Mood.CUTE))
        .isEqualTo("Ein Tisch. Nur noch ein paar Glitzerkrümel.");
  }

  @Test
  void the_dusty_filing_cabinets_in_level_two_hold_only_papers() {
    Inspection.Spot spot = spotWithoutFind('d');

    assertThat(spoken(StoryLevel.TWO, spot, Mood.SCARY))
        .isEqualTo(
            "Verstaubte Aktenschränke. Die Schubladen stehen offen, überall liegen Papiere herum.");
    assertThat(spoken(StoryLevel.TWO, spot, Mood.CUTE))
        .isEqualTo(
            "Verstaubte Aktenschränke. Die Schubladen stehen offen, überall liegen bunte Malblätter herum.");
  }

  @Test
  void the_coffee_table_in_level_three_holds_shells() {
    Inspection.Spot found = spotHolding('b', new Find(FindKind.SHOTGUN_SHELLS, 6));
    Inspection.Spot emptied = emptiedSpot('b');

    assertThat(spoken(StoryLevel.THREE, found, Mood.SCARY))
        .isEqualTo("Ein Kaffeetisch. Zwischen leeren Gläsern liegen 6 Schrotpatronen.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.SCARY))
        .isEqualTo("Ein Kaffeetisch. Nur noch leere Gläser.");
    assertThat(spoken(StoryLevel.THREE, found, Mood.CUTE))
        .isEqualTo("Ein Kaffeetisch. Zwischen leeren Kakaotassen liegen 6 Glitzerpatronen.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.CUTE))
        .isEqualTo("Ein Kaffeetisch. Nur noch leere Kakaotassen.");
  }

  @Test
  void the_barricade_in_level_three_blocks_the_main_entrance() {
    Inspection.Spot spot = spotWithoutFind('c');

    assertThat(spoken(StoryLevel.THREE, spot, Mood.SCARY))
        .isEqualTo(
            "Der Haupteingang. Davor türmt sich Gerümpel: Stühle, Tische, ein umgekippter Getränkeautomat. Hier komme ich nicht durch.");
    assertThat(spoken(StoryLevel.THREE, spot, Mood.CUTE))
        .isEqualTo(
            "Der Haupteingang. Davor türmen sich Kuscheltiere, Sitzsäcke und ein umgekippter Bonbonautomat. Hier komme ich nicht durch.");
  }

  @Test
  void the_filing_cabinet_in_level_three_holds_a_medikit_without_telling_how_to_use_it() {
    Inspection.Spot found = spotHolding('d', new Find(FindKind.MEDIKIT, 1));
    Inspection.Spot emptied = emptiedSpot('d');

    assertThat(spoken(StoryLevel.THREE, found, Mood.SCARY))
        .isEqualTo(
            "Ein gut sortierter Aktenschrank. Im Fach Erste Hilfe steht ein Verbandskasten.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.SCARY))
        .isEqualTo("Ein gut sortierter Aktenschrank. Nur noch ordentlich beschriftete Ordner.");
    assertThat(spoken(StoryLevel.THREE, found, Mood.CUTE))
        .isEqualTo(
            "Ein gut sortierter Aktenschrank. Im Fach Erste Hilfe steht ein Pflasterkästchen mit Regenbogenpflastern.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.CUTE))
        .isEqualTo("Ein gut sortierter Aktenschrank. Nur noch Ordner mit Glitzerrücken.");
  }

  @Test
  void the_counter_in_level_three_holds_rounds() {
    Inspection.Spot found = spotHolding('e', new Find(FindKind.PISTOL_ROUNDS, 30));
    Inspection.Spot emptied = emptiedSpot('e');

    assertThat(spoken(StoryLevel.THREE, found, Mood.SCARY))
        .isEqualTo(
            "Die Theke. Dahinter liegt eine Schachtel mit 30 Pistolenkugeln, die der Wachdienst vergessen hat.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.SCARY))
        .isEqualTo("Die Theke. Dahinter nur noch Scherben.");
    assertThat(spoken(StoryLevel.THREE, found, Mood.CUTE))
        .isEqualTo("Die Theke. Dahinter liegt eine Dose mit 30 Zauberfunken.");
    assertThat(spoken(StoryLevel.THREE, emptied, Mood.CUTE))
        .isEqualTo("Die Theke. Dahinter nur noch Zuckerstreusel.");
  }

  private static String spoken(StoryLevel level, Inspection inspection, Mood mood) {
    return SpokenInspection.of(level, inspection, mood, ControlScheme.TOUCH).text();
  }

  private static Inspection.Spot spotHolding(char letter, Find find) {
    return new Inspection.Spot(FindSpotLetter.of(letter), false, Optional.of(find));
  }

  private static Inspection.Spot emptiedSpot(char letter) {
    return new Inspection.Spot(FindSpotLetter.of(letter), true, Optional.empty());
  }

  private static Inspection.Spot spotWithoutFind(char letter) {
    return new Inspection.Spot(FindSpotLetter.of(letter), false, Optional.empty());
  }
}
