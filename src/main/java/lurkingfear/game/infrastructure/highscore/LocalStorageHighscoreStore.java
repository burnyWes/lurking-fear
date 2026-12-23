package lurkingfear.game.infrastructure.highscore;

import java.util.Optional;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.HighscoreStore;
import org.teavm.jso.JSBody;

public final class LocalStorageHighscoreStore implements HighscoreStore {

  private static final String KEY = "lurking-fear.highscore";

  @Override
  public Optional<Highscore> load() {
    return Optional.ofNullable(read(KEY)).flatMap(HighscoreFormat::read);
  }

  @Override
  public void save(Highscore highscore) {
    write(KEY, HighscoreFormat.write(highscore));
  }

  @JSBody(
      params = {"key"},
      script = "try { return localStorage.getItem(key); } catch (e) { return null; }")
  private static native String read(String key);

  @JSBody(
      params = {"key", "value"},
      script = "try { localStorage.setItem(key, value); } catch (e) {}")
  private static native void write(String key, String value);
}
