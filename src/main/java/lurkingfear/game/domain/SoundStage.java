package lurkingfear.game.domain;

public interface SoundStage {

  void placeListener(Position position);

  void face(Heading heading);

  void play(SoundCue cue);
}
