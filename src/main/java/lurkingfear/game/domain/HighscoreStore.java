package lurkingfear.game.domain;

import java.util.Optional;

public interface HighscoreStore {

  Optional<Highscore> load();

  void save(Highscore highscore);
}
