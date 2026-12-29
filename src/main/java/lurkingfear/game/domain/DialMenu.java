package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public final class DialMenu<I> {

  public static final double ITEM_WIDTH = 30;
  static final double HOLD_MARGIN = 5;

  private final List<I> items;
  private final I front;
  private Optional<I> selected = Optional.empty();

  public DialMenu(List<I> items) {
    this(items, items.isEmpty() ? null : items.getFirst());
  }

  public DialMenu(List<I> items, I front) {
    if (items.isEmpty()) {
      throw new IllegalArgumentException("a menu needs items");
    }
    if (!items.contains(front)) {
      throw new IllegalArgumentException("the front item must be one of the items");
    }
    this.items = List.copyOf(items);
    this.front = front;
  }

  public void open() {
    selected = Optional.of(front);
  }

  public void resumeAt(Heading heading) {
    selected = itemAt(heading);
  }

  public Optional<I> selected() {
    return selected;
  }

  public boolean canStep(Turn turn) {
    return selected
        .map(item -> items.indexOf(item) + (turn == Turn.RIGHT ? 1 : -1))
        .filter(neighbour -> neighbour >= 0 && neighbour < items.size())
        .isPresent();
  }

  public MenuEdges edges() {
    return new MenuEdges(canStep(Turn.LEFT), canStep(Turn.RIGHT));
  }

  public Optional<MenuChange<I>> turnTo(Heading heading) {
    Optional<I> next = selected.filter(item -> holds(item, heading)).or(() -> itemAt(heading));
    if (next.equals(selected)) {
      return Optional.empty();
    }
    Optional<I> previous = selected;
    selected = next;
    return Optional.of(
        next.<MenuChange<I>>map(
                item -> new MenuChange.Selected<>(item, turnOnto(item, previous, heading)))
            .orElseGet(
                () -> new MenuChange.Unselected<>(turnAwayFrom(previous.orElseThrow(), heading))));
  }

  private Turn turnOnto(I item, Optional<I> previous, Heading heading) {
    return previous
        .map(before -> items.indexOf(item) > items.indexOf(before) ? Turn.RIGHT : Turn.LEFT)
        .orElseGet(() -> Turn.towards(centerOf(item).minus(heading.direction())));
  }

  private Turn turnAwayFrom(I item, Heading heading) {
    return Turn.towards(heading.direction().minus(centerOf(item)));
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
    return new Angle((items.indexOf(item) - items.indexOf(front)) * ITEM_WIDTH);
  }
}
