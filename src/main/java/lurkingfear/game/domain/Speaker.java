package lurkingfear.game.domain;

public interface Speaker {

  void say(Announcement announcement);

  void adjust(Volume volume);
}
