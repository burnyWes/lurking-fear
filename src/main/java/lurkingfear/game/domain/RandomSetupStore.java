package lurkingfear.game.domain;

import java.util.Optional;

public interface RandomSetupStore {

  Optional<RandomSetup> load();

  void save(RandomSetup setup);
}
