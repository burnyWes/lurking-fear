package lurkingfear.game.infrastructure.audio;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Volume;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioBufferSourceNode;
import org.teavm.jso.webaudio.AudioContext;
import org.teavm.jso.webaudio.AudioNode;
import org.teavm.jso.webaudio.GainNode;
import org.teavm.jso.webaudio.PannerNode;

public final class WebAudioSoundStage implements SoundStage {

  private static final float REFERENCE_DISTANCE_METERS = 1;

  private final SharedAudioContext audio;
  private final Map<Sound, AudioBuffer> buffers = new EnumMap<>(Sound.class);
  private Position listener;
  private Volume effectsVolume = Volume.FULL;
  private GainNode effects;
  private AudioBufferSourceNode runningPreview;

  public WebAudioSoundStage(SharedAudioContext audio) {
    this.audio = audio;
  }

  public void wakeAndLoad(Consumer<String> onMissing) {
    AudioContext audio = context();
    playSilenceToUnlock(audio);
    for (Sound sound : Sound.values()) {
      load(
          audio,
          SoundFiles.urlOf(sound),
          buffer -> buffers.put(sound, buffer),
          () -> onMissing.accept("Geräusch fehlt: " + SoundFiles.fileOf(sound)));
    }
  }

  @Override
  public void placeListener(Position position) {
    listener = position;
  }

  @Override
  public void face(Heading heading) {
    double direction = heading.direction().radians();
    context()
        .getListener()
        .setOrientation((float) Math.sin(direction), 0, (float) -Math.cos(direction), 0, 1, 0);
  }

  @Override
  public void play(SoundCue cue) {
    AudioBuffer buffer = buffers.get(cue.sound());
    if (buffer == null) {
      return;
    }
    AudioContext audio = context();
    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(buffer);
    AudioNode output = cue.source().<AudioNode>map(this::pannerAt).orElse(effects());
    GainNode volume = audio.createGain();
    volume.getGain().setValue(SoundMix.volumeOf(cue.sound()));
    source.connect(volume);
    volume.connect(output);
    source.start();
  }

  @Override
  public void adjust(Volume volume) {
    effectsVolume = volume;
    if (effects != null) {
      effects.getGain().setValue((float) volume.fraction());
    }
  }

  @Override
  public void preview(Sound sound, Volume volume) {
    if (runningPreview != null) {
      runningPreview.stop();
      runningPreview = null;
    }
    AudioBuffer buffer = buffers.get(sound);
    if (buffer == null) {
      return;
    }
    AudioContext audio = context();
    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(buffer);
    GainNode previewVolume = audio.createGain();
    previewVolume.getGain().setValue(SoundMix.volumeOf(sound) * (float) volume.fraction());
    source.connect(previewVolume);
    previewVolume.connect(audio.getDestination());
    source.start();
    runningPreview = source;
  }

  private GainNode effects() {
    if (effects == null) {
      AudioContext audio = context();
      effects = audio.createGain();
      effects.getGain().setValue((float) effectsVolume.fraction());
      effects.connect(audio.getDestination());
    }
    return effects;
  }

  private PannerNode pannerAt(Position position) {
    if (listener == null) {
      throw new IllegalStateException("Hörposition fehlt");
    }
    AudioContext audio = context();
    PannerNode panner = audio.createPanner();
    mixDownToMono(panner);
    panner.setPanningModel("HRTF");
    panner.setDistanceModel("inverse");
    panner.setRefDistance(REFERENCE_DISTANCE_METERS);
    panner.setPosition(
        (float) (position.rightMeters() - listener.rightMeters()),
        0,
        (float) -(position.aheadMeters() - listener.aheadMeters()));
    panner.connect(effects());
    return panner;
  }

  private AudioContext context() {
    return audio.context();
  }

  private static void playSilenceToUnlock(AudioContext audio) {
    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(audio.createBuffer(1, 1, audio.getSampleRate()));
    source.connect(audio.getDestination());
    source.start();
  }

  @JSFunctor
  private interface BufferCallback extends JSObject {
    void accept(AudioBuffer buffer);
  }

  @JSFunctor
  private interface FailureCallback extends JSObject {
    void run();
  }

  @JSBody(
      params = {"node"},
      script = "node.channelCount = 1; node.channelCountMode = 'explicit';")
  private static native void mixDownToMono(AudioNode node);

  @JSBody(
      params = {"context", "url", "onLoaded", "onFailed"},
      script =
          """
          fetch(url)
            .then(function (response) {
              if (!response.ok) { throw new Error(url); }
              return response.arrayBuffer();
            })
            .then(function (data) {
              context.decodeAudioData(data, onLoaded, function () { onFailed(); });
            })
            .catch(function () { onFailed(); });
          """)
  private static native void load(
      AudioContext context, String url, BufferCallback onLoaded, FailureCallback onFailed);
}
