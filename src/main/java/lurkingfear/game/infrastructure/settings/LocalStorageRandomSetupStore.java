package lurkingfear.game.infrastructure.settings;

import java.util.Optional;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.RandomSetupStore;
import org.teavm.jso.JSBody;

public final class LocalStorageRandomSetupStore implements RandomSetupStore {

  private static final String KEY = "lurking-fear.random-setup";

  @Override
  public Optional<RandomSetup> load() {
    return Optional.ofNullable(read(KEY)).flatMap(RandomSetupFormat::read);
  }

  @Override
  public void save(RandomSetup setup) {
    write(KEY, RandomSetupFormat.write(setup));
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
