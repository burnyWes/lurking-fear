package lurkingfear.game.infrastructure.audio;

import java.util.Optional;
import java.util.function.Consumer;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.Volume;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.webaudio.AudioContext;
import org.teavm.jso.webaudio.GainNode;

public final class MediaElementMusicPlayer implements MusicPlayer {

  private final SharedAudioContext audio;
  private final Consumer<String> onFailure;
  private JSObject element;
  private GainNode gain;
  private Volume volume = Volume.FULL;
  private Optional<Music> current = Optional.empty();

  public MediaElementMusicPlayer(SharedAudioContext audio, Consumer<String> onFailure) {
    this.audio = audio;
    this.onFailure = onFailure;
  }

  @Override
  public void play(Music music) {
    if (current.equals(Optional.of(music))) {
      return;
    }
    current = Optional.of(music);
    String file = MusicFiles.fileOf(music);
    playFromStart(
        element(),
        MusicFiles.urlOf(music),
        music.loops(),
        () -> onFailure.accept("Musik fehlt: " + file),
        () -> onFailure.accept("Musik blockiert: " + file));
  }

  @Override
  public void stop() {
    current = Optional.empty();
    if (element != null) {
      pause(element);
    }
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
    if (gain != null) {
      gain.getGain().setValue((float) volume.fraction());
    }
  }

  private JSObject element() {
    if (element == null) {
      AudioContext context = audio.context();
      gain = context.createGain();
      gain.getGain().setValue((float) volume.fraction());
      gain.connect(context.getDestination());
      element = createElement();
      routeThrough(context, element, gain);
    }
    return element;
  }

  @JSFunctor
  private interface FailureCallback extends JSObject {
    void run();
  }

  @JSBody(script = "var element = new Audio(); element.preload = 'auto'; return element;")
  private static native JSObject createElement();

  @JSBody(
      params = {"context", "element", "volume"},
      script = "context.createMediaElementSource(element).connect(volume);")
  private static native void routeThrough(AudioContext context, JSObject element, GainNode volume);

  @JSBody(
      params = {"element", "url", "loop", "onMissing", "onBlocked"},
      script =
          """
          element.onerror = function () { onMissing(); };
          element.loop = loop;
          element.src = url;
          var playing = element.play();
          if (playing) {
            playing.catch(function (error) {
              if (error && error.name === 'NotAllowedError') { onBlocked(); }
            });
          }
          """)
  private static native void playFromStart(
      JSObject element,
      String url,
      boolean loop,
      FailureCallback onMissing,
      FailureCallback onBlocked);

  @JSBody(
      params = {"element"},
      script = "element.pause();")
  private static native void pause(JSObject element);
}
