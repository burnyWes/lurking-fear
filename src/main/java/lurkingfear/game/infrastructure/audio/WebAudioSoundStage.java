package lurkingfear.game.infrastructure.audio;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import lurkingfear.game.domain.Emitter;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Volume;
import org.teavm.jso.JSBody;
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
  private final Map<Emitter, List<MovingVoice>> movingVoices = new HashMap<>();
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
      AudioFiles.decode(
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
    AudioNode output = effects();
    if (cue.source().isPresent()) {
      PannerNode panner = pannerAt(cue.source().get());
      double endsAt = audio.getCurrentTime() + buffer.getDuration();
      cue.emitter()
          .ifPresent(emitter ->
              movingVoices
                  .computeIfAbsent(emitter, unused -> new ArrayList<>())
                  .add(new MovingVoice(panner, endsAt)));
      output = panner;
    }
    GainNode volume = audio.createGain();
    volume.getGain().setValue(SoundMix.volumeOf(cue.sound()));
    source.connect(volume);
    volume.connect(output);
    source.start();
  }

  @Override
  public void follow(Emitter emitter, Position position) {
    List<MovingVoice> voices = movingVoices.get(emitter);
    if (voices == null) {
      return;
    }
    double now = context().getCurrentTime();
    voices.removeIf(voice -> voice.endsAt() < now);
    if (voices.isEmpty()) {
      movingVoices.remove(emitter);
      return;
    }
    voices.forEach(voice -> place(voice.panner(), position));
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
    place(panner, position);
    panner.connect(effects());
    return panner;
  }

  private void place(PannerNode panner, Position position) {
    panner.setPosition(
        (float) (position.rightMeters() - listener.rightMeters()),
        0,
        (float) -(position.aheadMeters() - listener.aheadMeters()));
  }

  private record MovingVoice(PannerNode panner, double endsAt) {}

  private AudioContext context() {
    return audio.context();
  }

  private static void playSilenceToUnlock(AudioContext audio) {
    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(audio.createBuffer(1, 1, audio.getSampleRate()));
    source.connect(audio.getDestination());
    source.start();
  }

  @JSBody(
      params = {"node"},
      script = "node.channelCount = 1; node.channelCountMode = 'explicit';")
  private static native void mixDownToMono(AudioNode node);
}
