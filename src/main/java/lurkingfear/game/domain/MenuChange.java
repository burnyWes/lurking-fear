package lurkingfear.game.domain;

public sealed interface MenuChange<I> {

  record Selected<I>(I item) implements MenuChange<I> {}

  record Unselected<I>() implements MenuChange<I> {}
}
