package lurkingfear.game.application;

import java.util.Optional;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.Volume;

final class MoodMusic implements MusicPlayer {

  private final MusicPlayer heard;
  private Mood mood = Mood.SCARY;
  private Optional<Music> requested = Optional.empty();

  MoodMusic(MusicPlayer heard) {
    this.heard = heard;
  }

  void tune(Mood changed) {
    if (changed == mood) {
      return;
    }
    mood = changed;
    requested.ifPresent(music -> {
      heard.stop();
      sound(music);
    });
  }

  @Override
  public void play(Music music) {
    if (requested.equals(Optional.of(music))) {
      return;
    }
    requested = Optional.of(music);
    if (mood == Mood.CUTE) {
      heard.stop();
    }
    sound(music);
  }

  @Override
  public void stop() {
    requested = Optional.empty();
    heard.stop();
  }

  @Override
  public void muffle() {
    heard.muffle();
  }

  @Override
  public void unmuffle() {
    heard.unmuffle();
  }

  @Override
  public void adjust(Volume volume) {
    heard.adjust(volume);
  }

  private void sound(Music music) {
    mood.musicFor(music).ifPresent(heard::play);
  }
}
