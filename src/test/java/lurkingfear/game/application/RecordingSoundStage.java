package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Volume;

final class RecordingSoundStage implements SoundStage {

  record Preview(Sound sound, Volume volume) {}

  private final List<SoundCue> played = new ArrayList<>();
  private final List<Preview> previews = new ArrayList<>();
  private Volume volume;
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

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
  }

  @Override
  public void preview(Sound sound, Volume volume) {
    previews.add(new Preview(sound, volume));
  }

  List<Preview> previews() {
    return List.copyOf(previews);
  }

  Volume volume() {
    return volume;
  }

  List<SoundCue> takePlayed() {
    List<SoundCue> taken = List.copyOf(played);
    played.clear();
    return taken;
  }

  boolean hasPlayed(Sound sound) {
    return played.stream().anyMatch(cue -> cue.sound() == sound);
  }

  Position listener() {
    return listener;
  }

  Heading heading() {
    return heading;
  }
}
