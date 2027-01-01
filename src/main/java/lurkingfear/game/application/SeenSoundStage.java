package lurkingfear.game.application;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.AmbientSound;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.Emitter;
import lurkingfear.game.domain.Flash;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.TubeFlicker;
import lurkingfear.game.domain.Volume;
import lurkingfear.game.domain.WallHum;
import lurkingfear.game.domain.WallShade;

final class SeenSoundStage implements SoundStage {

  private final SoundStage heard;
  private final Display display;
  private Position listener = new Position(0, 0);
  private Heading heading = new Heading(new Angle(0));

  SeenSoundStage(SoundStage heard, Display display) {
    this.heard = heard;
    this.display = display;
  }

  @Override
  public void placeListener(Position position) {
    listener = position;
    heard.placeListener(position);
  }

  @Override
  public void face(Heading heading) {
    this.heading = heading;
    heard.face(heading);
  }

  @Override
  public void play(SoundCue cue) {
    flashOf(cue.sound()).ifPresent(display::flash);
    TubeFlicker.of(cue, listener, heading).ifPresent(display::flicker);
    heard.play(cue);
  }

  @Override
  public void follow(Emitter emitter, Position position) {
    heard.follow(emitter, position);
  }

  @Override
  public void adjust(Volume volume) {
    heard.adjust(volume);
  }

  @Override
  public void hum(List<WallHum> hums) {
    display.shade(shadesOf(hums));
    heard.hum(hums);
  }

  @Override
  public void ambience(List<AmbientSound> sounds) {
    heard.ambience(sounds);
  }

  @Override
  public void preview(Sound sound, Volume volume) {
    heard.preview(sound, volume);
  }

  private List<WallShade> shadesOf(List<WallHum> hums) {
    return hums.stream()
        .map(hum -> WallShade.of(hum, listener, heading))
        .flatMap(Optional::stream)
        .toList();
  }

  private static Optional<Flash> flashOf(Sound sound) {
    return switch (sound) {
      case HEARTBEAT -> Optional.of(Flash.HEARTBEAT);
      case PLAYER_HURT -> Optional.of(Flash.HIT);
      case PLAYER_HEALED -> Optional.of(Flash.HEAL);
      case PLAYER_DEATH -> Optional.of(Flash.DEATH);
      case PISTOL_SHOT -> Optional.of(Flash.PISTOL_SHOT);
      case SHOTGUN_SHOT -> Optional.of(Flash.SHOTGUN_SHOT);
      default -> Optional.empty();
    };
  }
}
