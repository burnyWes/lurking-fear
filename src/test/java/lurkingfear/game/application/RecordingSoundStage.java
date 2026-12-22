package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;

final class RecordingSoundStage implements SoundStage {

  private final List<SoundCue> played = new ArrayList<>();
  private Position listener;
  private Heading heading;

  @Override
  public void placeListener(Position position) {
    listener = position;
  }

  @Override
  public void face(Heading heading) {
    this.heading = heading;
  }

  @Override
  public void play(SoundCue cue) {
    played.add(cue);
  }

  List<SoundCue> takePlayed() {
    List<SoundCue> taken = List.copyOf(played);
    played.clear();
    return taken;
  }

  Position listener() {
    return listener;
  }

  Heading heading() {
    return heading;
  }
}
