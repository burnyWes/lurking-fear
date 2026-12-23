package lurkingfear.game.infrastructure.audio;

import java.util.function.Consumer;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioContext;

final class AudioFiles {

  private AudioFiles() {}

  static void decode(
      AudioContext context, String url, Consumer<AudioBuffer> onLoaded, Runnable onFailed) {
    load(context, url, onLoaded::accept, onFailed::run);
  }

  @JSFunctor
  private interface BufferCallback extends JSObject {
    void accept(AudioBuffer buffer);
  }

  @JSFunctor
  private interface FailureCallback extends JSObject {
    void run();
  }

  @JSBody(
      params = {"context", "url", "onLoaded", "onFailed"},
      script =
          """
          fetch(url)
            .then(function (response) {
              if (!response.ok) { throw new Error(url); }
              return response.arrayBuffer();
            })
            .then(function (data) {
              context.decodeAudioData(data, onLoaded, function () { onFailed(); });
            })
            .catch(function () { onFailed(); });
          """)
  private static native void load(
      AudioContext context, String url, BufferCallback onLoaded, FailureCallback onFailed);
}
