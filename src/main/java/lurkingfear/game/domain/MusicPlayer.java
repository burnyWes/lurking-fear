package lurkingfear.game.domain;

public interface MusicPlayer {

  void play(Music music);

  void stop();

  void muffle();

  void unmuffle();

  void adjust(Volume volume);
}
