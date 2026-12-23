package lurkingfear.game.infrastructure.settings;

import java.util.Optional;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.SettingsStore;
import org.teavm.jso.JSBody;

public final class LocalStorageSettingsStore implements SettingsStore {

  private static final String KEY = "lurking-fear.audio-settings";

  @Override
  public Optional<AudioSettings> load() {
    return Optional.ofNullable(read(KEY)).flatMap(AudioSettingsFormat::read);
  }

  @Override
  public void save(AudioSettings settings) {
    write(KEY, AudioSettingsFormat.write(settings));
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
