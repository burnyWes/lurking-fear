package lurkingfear.game.infrastructure.settings;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import lurkingfear.game.domain.LevelSize;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.ZombieCount;

final class RandomSetupFormat {

  private static final String SIZE = "size";
  private static final String ZOMBIES = "zombies";
  private static final String SMALL = "small";
  private static final String MEDIUM = "medium";
  private static final String LARGE = "large";
  private static final String ROLLED = "random";

  private RandomSetupFormat() {}

  static String write(RandomSetup setup) {
    return SIZE + "=" + nameOf(setup.size()) + ";" + ZOMBIES + "=" + nameOf(setup.zombies());
  }

  static Optional<RandomSetup> read(String text) {
    try {
      Map<String, String> fields = fieldsOf(text);
      LevelSize size = sizeOf(fieldOf(fields, SIZE));
      ZombieCount zombies = zombiesOf(fieldOf(fields, ZOMBIES));
      return Optional.of(new RandomSetup(size, zombies.cappedTo(size)));
    } catch (IllegalArgumentException invalid) {
      return Optional.empty();
    }
  }

  private static String nameOf(LevelSize size) {
    return switch (size) {
      case SMALL -> SMALL;
      case MEDIUM -> MEDIUM;
      case LARGE -> LARGE;
    };
  }

  private static LevelSize sizeOf(String name) {
    return switch (name) {
      case SMALL -> LevelSize.SMALL;
      case MEDIUM -> LevelSize.MEDIUM;
      case LARGE -> LevelSize.LARGE;
      default -> throw new IllegalArgumentException("no level size: " + name);
    };
  }

  private static String nameOf(ZombieCount zombies) {
    return switch (zombies) {
      case ZombieCount.Exact exact -> String.valueOf(exact.count());
      case ZombieCount.Rolled rolled -> ROLLED;
    };
  }

  private static ZombieCount zombiesOf(String value) {
    return value.equals(ROLLED)
        ? new ZombieCount.Rolled()
        : new ZombieCount.Exact(Integer.parseInt(value));
  }

  private static Map<String, String> fieldsOf(String text) {
    Map<String, String> fields = new HashMap<>();
    for (String field : text.split(";")) {
      String[] keyAndValue = field.split("=", -1);
      if (keyAndValue.length != 2) {
        throw new IllegalArgumentException("not a field: " + field);
      }
      fields.put(keyAndValue[0], keyAndValue[1]);
    }
    return fields;
  }

  private static String fieldOf(Map<String, String> fields, String key) {
    String value = fields.get(key);
    if (value == null) {
      throw new IllegalArgumentException("missing field: " + key);
    }
    return value;
  }
}
