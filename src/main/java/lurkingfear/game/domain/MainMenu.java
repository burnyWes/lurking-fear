package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.Optional;

public final class MainMenu {

  static final double ITEM_WIDTH = 30;
  static final double HOLD_MARGIN = 5;

  private Optional<MenuItem> selected = Optional.empty();

  public void open() {
    selected = Optional.of(MenuItem.TUTORIAL);
  }

  public Optional<MenuItem> selected() {
    return selected;
  }

  public Optional<MenuChange> turnTo(Heading heading) {
    Optional<MenuItem> next =
        selected.filter(item -> holds(item, heading)).or(() -> itemAt(heading));
    if (next.equals(selected)) {
      return Optional.empty();
    }
    selected = next;
    return Optional.of(
        next.<MenuChange>map(MenuChange.Selected::new).orElse(new MenuChange.Unselected()));
  }

  private static boolean holds(MenuItem item, Heading heading) {
    return offsetFrom(item, heading) <= ITEM_WIDTH / 2 + HOLD_MARGIN;
  }

  private static Optional<MenuItem> itemAt(Heading heading) {
    return Arrays.stream(MenuItem.values())
        .filter(item -> offsetFrom(item, heading) <= ITEM_WIDTH / 2)
        .findFirst();
  }

  private static double offsetFrom(MenuItem item, Heading heading) {
    return heading.direction().minus(centerOf(item)).magnitude();
  }

  private static Angle centerOf(MenuItem item) {
    return new Angle(item.ordinal() * ITEM_WIDTH);
  }
}
