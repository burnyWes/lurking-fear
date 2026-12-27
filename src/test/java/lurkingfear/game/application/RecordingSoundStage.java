package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lurkingfear.game.domain.AmbientSound;
import lurkingfear.game.domain.Emitter;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Volume;
import lurkingfear.game.domain.WallHum;

final class RecordingSoundStage implements SoundStage {

  record Preview(Sound sound, Volume volume) {}

  private final List<SoundCue> played = new ArrayList<>();
  private final List<Preview> previews = new ArrayList<>();
  private final Map<Emitter, Position> followed = new LinkedHashMap<>();
  private Volume volume;
  private Position listener;
  private Heading heading;
  private List<WallHum> hums = List.of();
  private List<AmbientSound> ambience = List.of();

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
  public void follow(Emitter emitter, Position position) {
    followed.put(emitter, position);
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
  }

  @Override
  public void preview(Sound sound, Volume volume) {
    previews.add(new Preview(sound, volume));
  }

  @Override
  public void hum(List<WallHum> hums) {
    this.hums = List.copyOf(hums);
  }

  List<WallHum> hums() {
    return hums;
  }

  @Override
  public void ambience(List<AmbientSound> sounds) {
    ambience = List.copyOf(sounds);
  }

  List<AmbientSound> ambience() {
    return ambience;
  }

  Map<Emitter, Position> followed() {
    return Map.copyOf(followed);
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
