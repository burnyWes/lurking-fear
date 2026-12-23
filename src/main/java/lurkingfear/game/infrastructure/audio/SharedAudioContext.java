package lurkingfear.game.infrastructure.audio;

import org.teavm.jso.webaudio.AudioContext;

public final class SharedAudioContext {

  private AudioContext context;

  AudioContext context() {
    if (context == null) {
      AudioSession.mixWithSpeech();
      context = new AudioContext();
    }
    if ("suspended".equals(context.getState())) {
      context.resume();
    }
    return context;
  }
}
