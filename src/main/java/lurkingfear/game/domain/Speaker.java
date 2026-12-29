package lurkingfear.game.domain;

public interface Speaker {

  void say(Announcement announcement);

  void silence();

  void adjust(Volume volume);

  void pace(SpeechRate rate);

  boolean isSpeaking();
}
