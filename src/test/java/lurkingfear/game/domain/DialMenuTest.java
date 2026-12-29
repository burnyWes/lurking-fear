package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DialMenuTest {

  private static final String LEFT = "left";
  private static final String RIGHT = "right";

  private final DialMenu<String> menu = new DialMenu<>(List.of(LEFT, RIGHT));

  @Test
  void opens_with_the_first_item_selected() {
    menu.open();

    assertThat(menu.selected()).contains(LEFT);
  }

  @Test
  void keeps_the_first_item_until_five_degrees_past_its_border() {
    menu.open();

    assertThat(menu.turnTo(heading(20))).isEmpty();
    assertThat(menu.turnTo(heading(21))).contains(new MenuChange.Selected<>(RIGHT, Turn.RIGHT));
    assertThat(menu.selected()).contains(RIGHT);
  }

  @Test
  void keeps_the_second_item_until_five_degrees_past_its_border() {
    menu.open();
    menu.turnTo(heading(30));

    assertThat(menu.turnTo(heading(10))).isEmpty();
    assertThat(menu.turnTo(heading(9))).contains(new MenuChange.Selected<>(LEFT, Turn.LEFT));
  }

  @Test
  void unselects_the_first_item_five_degrees_left_of_its_border() {
    menu.open();

    assertThat(menu.turnTo(heading(-20))).isEmpty();
    assertThat(menu.turnTo(heading(-21))).contains(new MenuChange.Unselected<String>(Turn.LEFT));
    assertThat(menu.selected()).isEmpty();
  }

  @Test
  void unselects_the_last_item_five_degrees_right_of_its_border() {
    menu.open();
    menu.turnTo(heading(30));

    assertThat(menu.turnTo(heading(50))).isEmpty();
    assertThat(menu.turnTo(heading(51))).contains(new MenuChange.Unselected<String>(Turn.RIGHT));
  }

  @Test
  void selects_the_first_item_again_from_the_left_at_its_border() {
    menu.open();
    menu.turnTo(heading(-40));

    assertThat(menu.turnTo(heading(-16))).isEmpty();
    assertThat(menu.turnTo(heading(-15))).contains(new MenuChange.Selected<>(LEFT, Turn.RIGHT));
  }

  @Test
  void selects_the_last_item_again_from_the_right_at_its_border() {
    menu.open();
    menu.turnTo(heading(30));
    menu.turnTo(heading(90));

    assertThat(menu.turnTo(heading(46))).isEmpty();
    assertThat(menu.turnTo(heading(45))).contains(new MenuChange.Selected<>(RIGHT, Turn.LEFT));
  }

  @Test
  void trembling_at_a_border_changes_nothing() {
    menu.open();

    for (int tremble = 0; tremble < 5; tremble++) {
      assertThat(menu.turnTo(heading(18))).isEmpty();
      assertThat(menu.turnTo(heading(12))).isEmpty();
    }
    assertThat(menu.selected()).contains(LEFT);
  }

  @Test
  void an_unchanged_selection_reports_nothing() {
    menu.open();

    assertThat(menu.turnTo(heading(0))).isEqualTo(Optional.empty());
    assertThat(menu.turnTo(heading(10))).isEmpty();
  }

  @Test
  void behind_the_player_nothing_is_selected() {
    menu.open();

    assertThat(menu.turnTo(heading(180))).contains(new MenuChange.Unselected<String>(Turn.RIGHT));
    assertThat(menu.selected()).isEmpty();
  }

  @Test
  void places_each_further_item_thirty_degrees_to_the_right() {
    DialMenu<Integer> options = new DialMenu<>(List.of(0, 1, 2, 3));
    options.open();

    assertThat(options.turnTo(heading(76))).contains(new MenuChange.Selected<>(3, Turn.RIGHT));
    assertThat(options.turnTo(heading(111)))
        .contains(new MenuChange.Unselected<Integer>(Turn.RIGHT));
  }

  @Test
  void resumes_with_the_item_straight_ahead_without_announcing_it() {
    menu.resumeAt(heading(30));

    assertThat(menu.selected()).contains(RIGHT);
    assertThat(menu.turnTo(heading(30))).isEmpty();
  }

  @Test
  void resumes_without_selection_when_facing_no_item() {
    menu.open();

    menu.resumeAt(heading(90));

    assertThat(menu.selected()).isEmpty();
  }

  @Test
  void resuming_ignores_the_hold_margin_of_the_previous_selection() {
    menu.open();

    menu.resumeAt(heading(18));

    assertThat(menu.selected()).contains(RIGHT);
  }

  @Test
  void a_jump_over_several_items_turns_towards_the_new_one() {
    DialMenu<Integer> options = new DialMenu<>(List.of(0, 1, 2, 3));
    options.resumeAt(heading(90));

    assertThat(options.turnTo(heading(0))).contains(new MenuChange.Selected<>(0, Turn.LEFT));
  }

  @Test
  void needs_at_least_one_item() {
    assertThatThrownBy(() -> new DialMenu<String>(List.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void cannot_step_beyond_the_first_or_last_item() {
    DialMenu<String> three = new DialMenu<>(List.of(LEFT, "middle", RIGHT), "middle");
    three.open();

    assertThat(three.canStep(Turn.LEFT)).isTrue();
    assertThat(three.canStep(Turn.RIGHT)).isTrue();

    three.turnTo(heading(-30));

    assertThat(three.canStep(Turn.LEFT)).isFalse();
    assertThat(three.canStep(Turn.RIGHT)).isTrue();

    three.turnTo(heading(30));

    assertThat(three.canStep(Turn.RIGHT)).isFalse();
  }

  @Test
  void cannot_step_without_a_selection() {
    assertThat(menu.canStep(Turn.LEFT)).isFalse();
    assertThat(menu.canStep(Turn.RIGHT)).isFalse();
  }

  @Test
  void has_no_edges_without_a_selection() {
    assertThat(menu.edges()).isEqualTo(MenuEdges.NONE);
  }

  @Test
  void shows_the_sides_with_further_items() {
    DialMenu<String> three = new DialMenu<>(List.of(LEFT, "middle", RIGHT), "middle");
    three.open();

    assertThat(three.edges()).isEqualTo(new MenuEdges(true, true));

    three.turnTo(heading(-30));

    assertThat(three.edges()).isEqualTo(new MenuEdges(false, true));

    three.turnTo(heading(30));

    assertThat(three.edges()).isEqualTo(new MenuEdges(true, false));
  }

  @Test
  void a_single_item_has_no_edges() {
    DialMenu<String> single = new DialMenu<>(List.of(LEFT));
    single.open();

    assertThat(single.edges()).isEqualTo(MenuEdges.NONE);
    assertThat(MenuEdges.NONE.any()).isFalse();
    assertThat(new MenuEdges(false, true).any()).isTrue();
  }

  private static Heading heading(double degrees) {
    return new Heading(new Angle(degrees));
  }

  @Test
  void a_menu_with_a_front_item_places_it_straight_ahead_and_opens_on_it() {
    DialMenu<String> withFront = new DialMenu<>(List.of("first", "front", "last"), "front");

    withFront.open();

    assertThat(withFront.selected()).contains("front");
    assertThat(withFront.turnTo(heading(10))).isEmpty();
    assertThat(withFront.turnTo(heading(-30)))
        .contains(new MenuChange.Selected<>("first", Turn.LEFT));
    assertThat(withFront.turnTo(heading(30)))
        .contains(new MenuChange.Selected<>("last", Turn.RIGHT));
  }

  @Test
  void the_front_item_must_belong_to_the_menu() {
    assertThatThrownBy(() -> new DialMenu<>(List.of("first"), "missing"))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void the_main_menu_has_the_story_mode_ahead_with_the_tutorial_to_its_left() {
    assertThat(MainMenuItem.fromLeftToRight())
        .containsExactly(
            MainMenuItem.TUTORIAL,
            MainMenuItem.STORY,
            MainMenuItem.RANDOM,
            MainMenuItem.ARCADE,
            MainMenuItem.HIGHSCORE,
            MainMenuItem.OPTIONS);
    assertThat(MainMenuItem.front()).isEqualTo(MainMenuItem.STORY);
  }
}
