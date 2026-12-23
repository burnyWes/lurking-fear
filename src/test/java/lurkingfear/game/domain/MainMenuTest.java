package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;
import org.junit.jupiter.api.Test;

class MainMenuTest {

  private final MainMenu menu = new MainMenu();

  @Test
  void opens_with_the_tutorial_selected() {
    menu.open();

    assertThat(menu.selected()).contains(MenuItem.TUTORIAL);
  }

  @Test
  void keeps_the_tutorial_until_five_degrees_past_its_border() {
    menu.open();

    assertThat(menu.turnTo(heading(27))).isEmpty();
    assertThat(menu.turnTo(heading(28))).contains(new MenuChange.Selected(MenuItem.ARCADE));
    assertThat(menu.selected()).contains(MenuItem.ARCADE);
  }

  @Test
  void keeps_arcade_until_five_degrees_past_its_border() {
    menu.open();
    menu.turnTo(heading(45));

    assertThat(menu.turnTo(heading(18))).isEmpty();
    assertThat(menu.turnTo(heading(17))).contains(new MenuChange.Selected(MenuItem.TUTORIAL));
  }

  @Test
  void unselects_the_tutorial_five_degrees_left_of_its_border() {
    menu.open();

    assertThat(menu.turnTo(heading(-27))).isEmpty();
    assertThat(menu.turnTo(heading(-28))).contains(new MenuChange.Unselected());
    assertThat(menu.selected()).isEmpty();
  }

  @Test
  void unselects_arcade_five_degrees_right_of_its_border() {
    menu.open();
    menu.turnTo(heading(45));

    assertThat(menu.turnTo(heading(72))).isEmpty();
    assertThat(menu.turnTo(heading(73))).contains(new MenuChange.Unselected());
  }

  @Test
  void selects_the_tutorial_again_from_the_left_at_its_border() {
    menu.open();
    menu.turnTo(heading(-40));

    assertThat(menu.turnTo(heading(-23))).isEmpty();
    assertThat(menu.turnTo(heading(-22))).contains(new MenuChange.Selected(MenuItem.TUTORIAL));
  }

  @Test
  void selects_arcade_again_from_the_right_at_its_border() {
    menu.open();
    menu.turnTo(heading(45));
    menu.turnTo(heading(90));

    assertThat(menu.turnTo(heading(68))).isEmpty();
    assertThat(menu.turnTo(heading(67))).contains(new MenuChange.Selected(MenuItem.ARCADE));
  }

  @Test
  void trembling_at_a_border_changes_nothing() {
    menu.open();

    for (int tremble = 0; tremble < 5; tremble++) {
      assertThat(menu.turnTo(heading(25))).isEmpty();
      assertThat(menu.turnTo(heading(20))).isEmpty();
    }
    assertThat(menu.selected()).contains(MenuItem.TUTORIAL);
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

    assertThat(menu.turnTo(heading(180))).contains(new MenuChange.Unselected());
    assertThat(menu.selected()).isEmpty();
  }

  private static Heading heading(double degrees) {
    return new Heading(new Angle(degrees));
  }
}
