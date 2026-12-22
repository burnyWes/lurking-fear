package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;

final class RecordingSpeaker implements Speaker {

  private final List<String> spoken = new ArrayList<>();

  @Override
  public void say(Announcement announcement) {
    spoken.add(announcement.text());
  }

  List<String> spoken() {
    return List.copyOf(spoken);
  }

  String lastSpoken() {
    return spoken.getLast();
  }
}
