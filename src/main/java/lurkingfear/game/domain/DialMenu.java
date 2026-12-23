package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public final class DialMenu<I> {

  static final double ITEM_WIDTH = 30;
  static final double HOLD_MARGIN = 5;

  private final List<I> items;
  private Optional<I> selected = Optional.empty();

  public DialMenu(List<I> items) {
    if (items.isEmpty()) {
      throw new IllegalArgumentException("a menu needs items");
    }
    this.items = List.copyOf(items);
  }

  public void open() {
    selected = Optional.of(items.getFirst());
  }

  public void resumeAt(Heading heading) {
    selected = itemAt(heading);
  }

  public Optional<I> selected() {
    return selected;
  }

  public Optional<MenuChange<I>> turnTo(Heading heading) {
    Optional<I> next = selected.filter(item -> holds(item, heading)).or(() -> itemAt(heading));
    if (next.equals(selected)) {
      return Optional.empty();
    }
    selected = next;
    return Optional.of(
        next.<MenuChange<I>>map(MenuChange.Selected::new).orElse(new MenuChange.Unselected<>()));
  }

  private boolean holds(I item, Heading heading) {
    return offsetFrom(item, heading) <= ITEM_WIDTH / 2 + HOLD_MARGIN;
  }

  private Optional<I> itemAt(Heading heading) {
    return items.stream().filter(item -> offsetFrom(item, heading) <= ITEM_WIDTH / 2).findFirst();
  }

  private double offsetFrom(I item, Heading heading) {
    return heading.direction().minus(centerOf(item)).magnitude();
  }

  private Angle centerOf(I item) {
    return new Angle(items.indexOf(item) * ITEM_WIDTH);
  }
}
