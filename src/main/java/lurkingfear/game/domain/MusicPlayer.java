package lurkingfear.game.domain;

public interface MusicPlayer {

  void play(Music music);

  void stop();

  void adjust(Volume volume);
}
