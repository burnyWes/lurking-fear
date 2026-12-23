package lurkingfear.game.infrastructure.audio;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import lurkingfear.game.domain.Music;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.Volume;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioBufferSourceNode;
import org.teavm.jso.webaudio.AudioContext;
import org.teavm.jso.webaudio.GainNode;

public final class WebAudioMusicPlayer implements MusicPlayer {

  private static final double MUFFLED_FACTOR = 0.25;

  private final SharedAudioContext audio;
  private final Consumer<String> onFailure;
  private final Map<Music, AudioBuffer> buffers = new EnumMap<>(Music.class);
  private GainNode output;
  private JSObject element;
  private AudioBufferSourceNode bufferedLoop;
  private Optional<Music> current = Optional.empty();
  private Volume volume = Volume.FULL;
  private boolean muffled;

  public WebAudioMusicPlayer(SharedAudioContext audio, Consumer<String> onFailure) {
    this.audio = audio;
    this.onFailure = onFailure;
  }

  public void loadBufferedLoops() {
    for (Music music : Music.values()) {
      if (MusicFiles.playsFromBuffer(music)) {
        AudioFiles.decode(
            audio.context(),
            MusicFiles.urlOf(music),
            buffer -> bufferLoaded(music, buffer),
            () -> onFailure.accept("Musik fehlt: " + MusicFiles.fileOf(music)));
      }
    }
  }

  @Override
  public void play(Music music) {
    if (current.equals(Optional.of(music))) {
      return;
    }
    silence();
    current = Optional.of(music);
    if (MusicFiles.playsFromBuffer(music)) {
      Optional.ofNullable(buffers.get(music)).ifPresent(this::loop);
    } else {
      stream(music);
    }
  }

  @Override
  public void stop() {
    silence();
    current = Optional.empty();
  }

  @Override
  public void muffle() {
    muffled = true;
    applyGain();
  }

  @Override
  public void unmuffle() {
    muffled = false;
    applyGain();
  }

  @Override
  public void adjust(Volume volume) {
    this.volume = volume;
    applyGain();
  }

  private void applyGain() {
    if (output != null) {
      output.getGain().setValue(gain());
    }
  }

  private float gain() {
    return (float) (volume.fraction() * (muffled ? MUFFLED_FACTOR : 1));
  }

  private void bufferLoaded(Music music, AudioBuffer buffer) {
    buffers.put(music, buffer);
    if (current.equals(Optional.of(music)) && bufferedLoop == null) {
      loop(buffer);
    }
  }

  private void loop(AudioBuffer buffer) {
    AudioBufferSourceNode source = audio.context().createBufferSource();
    source.setBuffer(buffer);
    source.setLoop(true);
    source.connect(output());
    source.start();
    bufferedLoop = source;
  }

  private void stream(Music music) {
    String file = MusicFiles.fileOf(music);
    playFromStart(
        element(),
        MusicFiles.urlOf(music),
        music.loops(),
        () -> onFailure.accept("Musik fehlt: " + file),
        () -> onFailure.accept("Musik blockiert: " + file));
  }

  private void silence() {
    if (bufferedLoop != null) {
      bufferedLoop.stop();
      bufferedLoop = null;
    }
    if (element != null) {
      pause(element);
    }
  }

  private GainNode output() {
    if (output == null) {
      AudioContext context = audio.context();
      output = context.createGain();
      output.getGain().setValue(gain());
      output.connect(context.getDestination());
    }
    return output;
  }

  private JSObject element() {
    if (element == null) {
      element = createElement();
      routeThrough(audio.context(), element, output());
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
