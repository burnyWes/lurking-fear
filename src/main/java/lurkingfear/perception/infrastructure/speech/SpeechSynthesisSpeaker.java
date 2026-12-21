package lurkingfear.perception.infrastructure.speech;

import lurkingfear.perception.domain.Announcement;
import lurkingfear.perception.domain.Speaker;
import org.teavm.jso.JSBody;

public final class SpeechSynthesisSpeaker implements Speaker {

  private static final String GERMAN = "de-DE";

  @Override
  public void say(Announcement announcement) {
    if (!isSupported()) {
      throw new IllegalStateException("Sprachausgabe wird nicht unterstützt");
    }
    interruptAndSpeak(announcement.text(), GERMAN);
  }

  @JSBody(script = "return typeof speechSynthesis !== 'undefined';")
  private static native boolean isSupported();

  @JSBody(
      params = {"text", "language"},
      script =
          """
          var utterance = new SpeechSynthesisUtterance(text);
          utterance.lang = language;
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
  private static native void interruptAndSpeak(String text, String language);
}
