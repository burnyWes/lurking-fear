package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.Volume;

final class RecordingSpeaker implements Speaker {

  private final List<String> spoken = new ArrayList<>();
  private List<String> phrasesOfLastSpoken = List.of();
  private Volume volume;
  private Volume volumeOfLastSpoken;
  private SpeechRate speechRate;
  private SpeechRate speechRateOfLastSpoken;
  private int silenceCount;
  private boolean speaking;

  @Override
  public void say(Announcement announcement) {
    spoken.add(announcement.text());
    phrasesOfLastSpoken = announcement.phrases();
    volumeOfLastSpoken = volume;
    speechRateOfLastSpoken = speechRate;
  }

  @Override
  public void silence() {
    silenceCount++;
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
  }

  @Override
  public void pace(SpeechRate rate) {
    this.speechRate = rate;
  }

  @Override
  public boolean isSpeaking() {
    return speaking;
  }

  void speaking(boolean now) {
    speaking = now;
  }

  int silenceCount() {
    return silenceCount;
  }

  List<String> spoken() {
    return List.copyOf(spoken);
  }

  String lastSpoken() {
    return spoken.getLast();
  }

  List<String> phrasesOfLastSpoken() {
    return phrasesOfLastSpoken;
  }

  Volume volume() {
    return volume;
  }

  Volume volumeOfLastSpoken() {
    return volumeOfLastSpoken;
  }

  SpeechRate speechRate() {
    return speechRate;
  }

  SpeechRate speechRateOfLastSpoken() {
    return speechRateOfLastSpoken;
  }
}
