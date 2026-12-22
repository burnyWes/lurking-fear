package lurkingfear.perception.infrastructure.audio;

import org.teavm.jso.JSBody;
import org.teavm.jso.webaudio.AudioContext;

final class AudioWakeUp {

  private AudioWakeUp() {}

  // iOS Safari can leave the context in the non-standard state "interrupted", which only
  // suspend followed by resume recovers: https://bugs.webkit.org/show_bug.cgi?id=276016
  @JSBody(
      params = {"context"},
      script =
          """
          if (context.state === 'interrupted') {
            context.suspend().then(function () { return context.resume(); });
          } else if (context.state !== 'running' && context.state !== 'closed') {
            context.resume();
          }
          """)
  static native void resumeUnlessRunning(AudioContext context);
}
