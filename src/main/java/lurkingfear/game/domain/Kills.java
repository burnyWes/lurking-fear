package lurkingfear.game.domain;

import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public record Kills(Map<EnemyKind, Integer> counts) {

  public Kills {
    EnumMap<EnemyKind, Integer> counted = new EnumMap<>(EnemyKind.class);
    counts.forEach((kind, count) -> {
      if (count < 0) {
        throw new IllegalArgumentException("kills must not be negative");
      }
      if (count > 0) {
        counted.put(kind, count);
      }
    });
    counts = Map.copyOf(counted);
  }

  public static Kills none() {
    return new Kills(Map.of());
  }

  public Kills plus(EnemyKind kind) {
    return plus(kind, 1);
  }

  public Kills plus(EnemyKind kind, int count) {
    EnumMap<EnemyKind, Integer> more = new EnumMap<>(EnemyKind.class);
    more.putAll(counts);
    more.merge(kind, count, Integer::sum);
    return new Kills(more);
  }

  public int countOf(EnemyKind kind) {
    return counts.getOrDefault(kind, 0);
  }

  public int total() {
    return counts.values().stream().mapToInt(Integer::intValue).sum();
  }

  public List<EnemyKind> countedKinds() {
    return Arrays.stream(EnemyKind.values())
        .filter(counts::containsKey)
        .sorted(Comparator.comparingInt(this::countOf).reversed())
        .toList();
  }
}
