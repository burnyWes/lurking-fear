package lurkingfear.game.domain;

public sealed interface MenuChange<I> {

  Turn turn();

  record Selected<I>(I item, Turn turn) implements MenuChange<I> {}

  record Unselected<I>(Turn turn) implements MenuChange<I> {}
}
