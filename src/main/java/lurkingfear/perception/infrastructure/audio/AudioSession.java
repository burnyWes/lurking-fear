package lurkingfear.perception.infrastructure.audio;

import org.teavm.jso.JSBody;

final class AudioSession {

  private AudioSession() {}

  static void use(AudioSessionType type) {
    if (isSupported()) {
      setType(type.webName());
    }
  }

  @JSBody(script = "return 'audioSession' in navigator;")
  private static native boolean isSupported();

  @JSBody(
      params = {"type"},
      script = "navigator.audioSession.type = type;")
  private static native void setType(String type);
}
