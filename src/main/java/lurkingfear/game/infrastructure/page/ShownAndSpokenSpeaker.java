package lurkingfear.game.infrastructure.page;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.Volume;

public final class ShownAndSpokenSpeaker implements Speaker {

  private final GameSurface surface;
  private final Speaker speech;

  public ShownAndSpokenSpeaker(GameSurface surface, Speaker speech) {
    this.surface = surface;
    this.speech = speech;
  }

  @Override
  public void say(Announcement announcement) {
    surface.show(announcement);
    speech.say(announcement);
  }

  @Override
  public void silence() {
    surface.clearAnnouncement();
    speech.silence();
  }

  @Override
  public boolean isSpeaking() {
    return speech.isSpeaking();
  }

  @Override
  public void adjust(Volume volume) {
    speech.adjust(volume);
  }

  @Override
  public void pace(SpeechRate rate) {
    speech.pace(rate);
  }
}
