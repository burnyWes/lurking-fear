package lurkingfear.perception.infrastructure.audio;

public enum AudioSessionType {
  MIXED_WITH_SPEECH("ambient"),
  IGNORING_SILENT_SWITCH("playback");

  private final String webName;

  AudioSessionType(String webName) {
    this.webName = webName;
  }

  String webName() {
    return webName;
  }
}
