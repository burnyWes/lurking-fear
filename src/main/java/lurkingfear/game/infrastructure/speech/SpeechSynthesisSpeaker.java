package lurkingfear.game.infrastructure.speech;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.Volume;
import org.teavm.jso.JSBody;

public final class SpeechSynthesisSpeaker implements Speaker {

  private static final String GERMAN = "de-DE";
  private static final double FAST_RATE = 1.5;

  private Volume volume = Volume.FULL;

  @Override
  public void say(Announcement announcement) {
    if (!isSupported()) {
      throw new IllegalStateException("Sprachausgabe wird nicht unterstützt");
    }
    interruptAndSpeak(announcement.text(), GERMAN, FAST_RATE, volume.fraction());
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
  }

  @JSBody(script = "return typeof speechSynthesis !== 'undefined';")
  private static native boolean isSupported();

  @JSBody(
      params = {"text", "language", "rate", "volume"},
      script =
          """
          var utterance = new SpeechSynthesisUtterance(text);
          utterance.lang = language;
          utterance.rate = rate;
          utterance.volume = volume;
          var prefix = language.substring(0, 2);
          var voice = speechSynthesis.getVoices().find(function (candidate) {
            return candidate.lang && candidate.lang.substring(0, 2) === prefix;
          });
          if (voice) {
            utterance.voice = voice;
          }
          speechSynthesis.cancel();
          speechSynthesis.speak(utterance);
          """)
  private static native void interruptAndSpeak(
      String text, String language, double rate, double volume);
}
