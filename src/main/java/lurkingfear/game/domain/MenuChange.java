package lurkingfear.game.domain;

public sealed interface MenuChange {

  record Selected(MenuItem item) implements MenuChange {}

  record Unselected() implements MenuChange {}
}
