package lurkingfear.game.application;

import java.util.List;
import lurkingfear.game.domain.AmbientSound;
import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.Emitter;
import lurkingfear.game.domain.Haptics;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Vibration;
import lurkingfear.game.domain.VibrationMotor;
import lurkingfear.game.domain.Volume;
import lurkingfear.game.domain.WallHum;

final class FeltSoundStage implements SoundStage {

  private final SoundStage heard;
  private final Haptics haptics;
  private final Clock clock;
  private final VibrationMotor motor = new VibrationMotor();
  private Mood mood = Mood.SCARY;

  FeltSoundStage(SoundStage heard, Haptics haptics, Clock clock) {
    this.heard = heard;
    this.haptics = haptics;
    this.clock = clock;
  }

  void feelVibrations(boolean on) {
    motor.switchTo(on);
  }

  void tune(Mood changed) {
    mood = changed;
  }

  void sampleVibration() {
    haptics.vibrate(Vibration.HIT);
  }

  @Override
  public void placeListener(Position position) {
    heard.placeListener(position);
  }

  @Override
  public void face(Heading heading) {
    heard.face(heading);
  }

  @Override
  public void play(SoundCue cue) {
    mood.voiceOf(cue.sound()).map(cue::withSound).ifPresent(heard::play);
    motor.accompany(cue.sound(), clock.now()).ifPresent(haptics::vibrate);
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
    heard.hum(hums);
  }

  @Override
  public void ambience(List<AmbientSound> sounds) {
    heard.ambience(sounds);
  }

  @Override
  public void preview(Sound sound, Volume volume) {
    mood.voiceOf(sound).ifPresent(voiced -> heard.preview(voiced, volume));
  }
}
