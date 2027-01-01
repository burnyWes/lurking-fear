package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public final class Goals {

  private final List<Goal> chain;
  private int reached;

  public Goals(List<Goal> chain) {
    this.chain = List.copyOf(chain);
  }

  public Optional<Goal> current() {
    return reached < chain.size() ? Optional.of(chain.get(reached)) : Optional.empty();
  }

  public Optional<Goal> pinging() {
    return current().filter(Goal::pings);
  }

  public boolean isSafeAt(Tile tile) {
    return current().filter(goal -> goal instanceof Goal.Safe && goal.covers(tile)).isPresent();
  }

  public boolean isOpenExitAt(Tile tile) {
    return current().filter(goal -> goal instanceof Goal.Exit && goal.covers(tile)).isPresent();
  }

  public boolean hasPassed(ChainLink link) {
    return chain.subList(0, reached).stream().anyMatch(goal -> goal.standsFor(link));
  }

  public void safeOpened() {
    if (current().filter(Goal.Safe.class::isInstance).isPresent()) {
      reached++;
    }
  }

  public Optional<FieldNumber> reachFieldAt(Tile tile) {
    if (current().orElse(null) instanceof Goal.Field field && field.covers(tile)) {
      reached++;
      return Optional.of(field.number());
    }
    return Optional.empty();
  }
}
