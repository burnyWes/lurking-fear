package lurkingfear.game.domain;

import java.util.Optional;

public interface SettingsStore {

  Optional<GameSettings> load();

  void save(GameSettings settings);
}
