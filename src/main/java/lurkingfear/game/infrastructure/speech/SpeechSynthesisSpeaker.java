package lurkingfear.game.infrastructure.speech;

import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.Volume;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

public final class SpeechSynthesisSpeaker implements Speaker {

  private static final String GERMAN = "de-DE";

  private Volume volume = Volume.FULL;
  private SpeechRate rate = SpeechRate.NORMAL;
  private JSObject germanVoice;

  public SpeechSynthesisSpeaker() {
    if (isSupported()) {
      rememberGermanVoice();
      onVoicesChanged(this::rememberGermanVoice);
    }
  }

  @Override
  public void say(Announcement announcement) {
    if (!isSupported()) {
      throw new IllegalStateException("Sprachausgabe wird nicht unterstützt");
    }
    interruptAndSpeak(announcement.text(), GERMAN, germanVoice, rate.factor(), volume.fraction());
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
  }

  @Override
  public void pace(SpeechRate rate) {
    this.rate = rate;
  }

  private void rememberGermanVoice() {
    germanVoice = voiceFor(GERMAN);
  }

  @JSFunctor
  private interface VoicesChanged extends JSObject {
    void run();
  }

  @JSBody(script = "return typeof speechSynthesis !== 'undefined';")
  private static native boolean isSupported();

  @JSBody(
      params = {"onChange"},
      script = "speechSynthesis.addEventListener('voiceschanged', function () { onChange(); });")
  private static native void onVoicesChanged(VoicesChanged onChange);

  @JSBody(
      params = {"language"},
      script =
          """
          var prefix = language.substring(0, 2);
          var voice = speechSynthesis.getVoices().find(function (candidate) {
            return candidate.lang && candidate.lang.substring(0, 2) === prefix;
          });
          return voice || null;
          """)
  private static native JSObject voiceFor(String language);

  @JSBody(
      params = {"text", "language", "voice", "rate", "volume"},
      script =
          """
          var utterance = new SpeechSynthesisUtterance(text);
          utterance.lang = language;
          utterance.rate = rate;
          utterance.volume = volume;
          if (voice) {
            utterance.voice = voice;
          }
          speechSynthesis.cancel();
          speechSynthesis.speak(utterance);
          """)
  private static native void interruptAndSpeak(
      String text, String language, JSObject voice, double rate, double volume);
}
