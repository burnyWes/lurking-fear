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
  private static final double PAUSE_BETWEEN_PHRASES_MILLIS = 350;

  private Volume volume = Volume.FULL;
  private SpeechRate rate = SpeechRate.NORMAL;
  private JSObject germanVoice;
  private JSObject phrasesBeingSpoken;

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
    phrasesBeingSpoken =
        interruptAndSpeak(
            phrasesBeingSpoken,
            announcement.phrases().toArray(String[]::new),
            GERMAN,
            germanVoice,
            rate.factor(),
            volume.fraction(),
            PAUSE_BETWEEN_PHRASES_MILLIS / rate.factor());
  }

  @Override
  public void silence() {
    if (isSupported()) {
      interrupt(phrasesBeingSpoken);
      phrasesBeingSpoken = null;
    }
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
      params = {"interrupted"},
      script =
          """
          if (interrupted) {
            interrupted.cancelled = true;
            clearTimeout(interrupted.pendingPause);
          }
          speechSynthesis.cancel();
          """)
  private static native void interrupt(JSObject interrupted);

  @JSBody(
      params = {"interrupted", "phrases", "language", "voice", "rate", "volume", "pauseMillis"},
      script =
          """
          if (interrupted) {
            interrupted.cancelled = true;
            clearTimeout(interrupted.pendingPause);
          }
          speechSynthesis.cancel();
          var spoken = { cancelled: false, pendingPause: null, utterance: null };
          function speakFrom(index) {
            if (spoken.cancelled || index >= phrases.length) {
              return;
            }
            var utterance = new SpeechSynthesisUtterance(phrases[index]);
            utterance.lang = language;
            utterance.rate = rate;
            utterance.volume = volume;
            if (voice) {
              utterance.voice = voice;
            }
            utterance.onend = function () {
              if (!spoken.cancelled) {
                spoken.pendingPause = setTimeout(function () { speakFrom(index + 1); }, pauseMillis);
              }
            };
            spoken.utterance = utterance;
            speechSynthesis.speak(utterance);
          }
          speakFrom(0);
          return spoken;
          """)
  private static native JSObject interruptAndSpeak(
      JSObject interrupted,
      String[] phrases,
      String language,
      JSObject voice,
      double rate,
      double volume,
      double pauseMillis);
}
