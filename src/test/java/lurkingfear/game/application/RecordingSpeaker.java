package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.Volume;

final class RecordingSpeaker implements Speaker {

  private final List<String> spoken = new ArrayList<>();
  private Volume volume;
  private Volume volumeOfLastSpoken;

  @Override
  public void say(Announcement announcement) {
    spoken.add(announcement.text());
    volumeOfLastSpoken = volume;
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
  }

  List<String> spoken() {
    return List.copyOf(spoken);
  }

  String lastSpoken() {
    return spoken.getLast();
  }

  Volume volume() {
    return volume;
  }

  Volume volumeOfLastSpoken() {
    return volumeOfLastSpoken;
  }
}
