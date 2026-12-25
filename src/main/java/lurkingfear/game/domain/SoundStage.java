package lurkingfear.game.domain;

public interface SoundStage {

  void placeListener(Position position);

  void face(Heading heading);

  void play(SoundCue cue);

  void follow(Emitter emitter, Position position);

  void adjust(Volume volume);

  void preview(Sound sound, Volume volume);
}
