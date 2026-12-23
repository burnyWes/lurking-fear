package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.Volume;

final class RecordingMusicPlayer implements MusicPlayer {

  private final List<String> calls = new ArrayList<>();
  private Volume volume;

  @Override
  public void play(Music music) {
    calls.add("play " + music);
  }

  @Override
  public void stop() {
    calls.add("stop");
  }

  @Override
  public void muffle() {
    calls.add("muffle");
  }

  @Override
  public void unmuffle() {
    calls.add("unmuffle");
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
  }

  Volume volume() {
    return volume;
  }

  List<String> calls() {
    return List.copyOf(calls);
  }

  String lastCall() {
    return calls.getLast();
  }
}
