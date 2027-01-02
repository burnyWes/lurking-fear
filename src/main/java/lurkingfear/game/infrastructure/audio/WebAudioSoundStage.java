package lurkingfear.game.infrastructure.audio;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import lurkingfear.game.domain.AmbientSound;
import lurkingfear.game.domain.Barrier;
import lurkingfear.game.domain.Emitter;
import lurkingfear.game.domain.Fixture;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.Position;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.Volume;
import lurkingfear.game.domain.WallHum;
import org.teavm.jso.JSBody;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioBufferSourceNode;
import org.teavm.jso.webaudio.AudioContext;
import org.teavm.jso.webaudio.AudioNode;
import org.teavm.jso.webaudio.BiquadFilterNode;
import org.teavm.jso.webaudio.GainNode;
import org.teavm.jso.webaudio.OscillatorNode;
import org.teavm.jso.webaudio.PannerNode;
import org.teavm.jso.webaudio.StereoPannerNode;

public final class WebAudioSoundStage implements SoundStage {

  private static final float REFERENCE_DISTANCE_METERS = 1;
  private static final float MUFFLED_ABOVE_HERTZ = 600;
  private static final float PING_HERTZ = 1300;
  private static final double PING_SWELL_SECONDS = 0.04;
  private static final double PING_FADE_SECONDS = 0.6;
  private static final float INAUDIBLE = 0.0001f;
  private static final float KNOCK_LEFT_HERTZ = 220;
  private static final float KNOCK_RIGHT_HERTZ = 330;
  private static final double KNOCK_SWELL_SECONDS = 0.015;
  private static final double KNOCK_FADE_SECONDS = 0.15;
  private static final double KNOCK_PITCH_FALL_SECONDS = 0.16;
  private static final float KNOCK_PITCH_FALLS_TO = 0.8f;
  private static final float GLASS_LEFT_HERTZ = 990;
  private static final float GLASS_RIGHT_HERTZ = 1320;
  private static final double GLASS_SWELL_SECONDS = 0.004;
  private static final double GLASS_FADE_SECONDS = 0.4;
  private static final float GLASS_OVERTONE_RATIO = 2.76f;
  private static final float GLASS_OVERTONE_SHARE = 1 / 3f;
  private static final double GLASS_OVERTONE_FADE_SECONDS = 0.15;
  private static final float HARD_LEFT = -1;
  private static final float HARD_RIGHT = 1;
  private static final HumPitch WALL_HUM_PITCH = new HumPitch(70, 1800);
  private static final HumPitch MEDIUM_OBSTACLE_HUM_PITCH = new HumPitch(105, 2700);
  private static final HumPitch SMALL_OBSTACLE_HUM_PITCH = new HumPitch(140, 3600);
  private static final float HUM_NOISE_BANDWIDTH_Q = 1.2f;
  private static final float HUM_TONE_SHARE = 0.25f;
  private static final float HUM_NOISE_SHARE = 1.2f;
  private static final float HUM_GLIDE_SECONDS = 0.05f;
  private static final double NOISE_SECONDS = 2;
  private static final float BRIGHT_ABOVE_HERTZ = 20000;
  private static final float TONE_GLIDE_SECONDS = 0.07f;
  private static final double LOOP_FADE_OUT_SECONDS = 0.5;
  private static final float EAR_HEIGHT_METERS = 0;
  private static final float CEILING_ABOVE_EARS_METERS = 1.2f;

  private final SharedAudioContext audio;
  private final Map<Sound, AudioBuffer> buffers = new EnumMap<>(Sound.class);
  private final Map<Emitter, List<MovingVoice>> movingVoices = new HashMap<>();
  private Position listener;
  private Volume effectsVolume = Volume.FULL;
  private GainNode effects;
  private AudioBufferSourceNode runningPreview;
  private final List<HumVoice> humVoices = new ArrayList<>();
  private AudioBuffer noise;
  private final Map<AmbientKey, AmbientVoice> ambientVoices = new HashMap<>();

  public WebAudioSoundStage(SharedAudioContext audio) {
    this.audio = audio;
  }

  public void wakeAndLoad(Consumer<String> onMissing) {
    AudioContext audio = context();
    playSilenceToUnlock(audio);
    for (Sound sound : Sound.values()) {
      if (sound.isSynthesized()) {
        continue;
      }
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
    if (cue.sound().isSynthesized()) {
      playSynthesized(cue);
      return;
    }
    AudioBuffer buffer = buffers.get(cue.sound());
    if (buffer == null) {
      return;
    }
    AudioContext audio = context();
    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(buffer);
    AudioNode output = effects();
    if (cue.source().isPresent()) {
      PannerNode panner = pannerAt(cue.source().get(), cue.sound());
      if (cue.isQuieterThanFull()) {
        panner.setRolloffFactor(0);
      }
      double endsAt = audio.getCurrentTime() + buffer.getDuration();
      cue.emitter()
          .ifPresent(emitter ->
              movingVoices
                  .computeIfAbsent(emitter, unused -> new ArrayList<>())
                  .add(new MovingVoice(panner, endsAt)));
      output = panner;
    }
    GainNode volume = audio.createGain();
    volume.getGain().setValue(SoundMix.volumeOf(cue.sound()) * (float) cue.loudness().fraction());
    source.connect(volume);
    volume.connect(muffledIfNeeded(cue, output));
    source.start();
  }

  private void playSynthesized(SoundCue cue) {
    switch (cue.sound()) {
      case MENU_EDGE_LEFT -> playKnock(cue, KNOCK_LEFT_HERTZ);
      case MENU_EDGE_RIGHT -> playKnock(cue, KNOCK_RIGHT_HERTZ);
      case MENU_EDGE_GLASS_LEFT -> playGlass(cue, GLASS_LEFT_HERTZ);
      case MENU_EDGE_GLASS_RIGHT -> playGlass(cue, GLASS_RIGHT_HERTZ);
      default -> playPing(cue);
    }
  }

  private void playKnock(SoundCue cue, float hertz) {
    double now = context().getCurrentTime();
    OscillatorNode tone =
        chime(
            now,
            hertz,
            SoundMix.volumeOf(cue.sound()),
            KNOCK_SWELL_SECONDS,
            KNOCK_FADE_SECONDS,
            sideOutputOf(cue));
    tone.getFrequency().setValueAtTime(hertz, now);
    tone.getFrequency()
        .exponentialRampToValueAtTime(hertz * KNOCK_PITCH_FALLS_TO, now + KNOCK_PITCH_FALL_SECONDS);
  }

  private void playGlass(SoundCue cue, float hertz) {
    double now = context().getCurrentTime();
    float volume = SoundMix.volumeOf(cue.sound());
    AudioNode output = sideOutputOf(cue);
    chime(now, hertz, volume, GLASS_SWELL_SECONDS, GLASS_FADE_SECONDS, output);
    chime(
        now,
        hertz * GLASS_OVERTONE_RATIO,
        volume * GLASS_OVERTONE_SHARE,
        GLASS_SWELL_SECONDS,
        GLASS_OVERTONE_FADE_SECONDS,
        output);
  }

  private OscillatorNode chime(
      double now,
      float hertz,
      float peak,
      double swellSeconds,
      double fadeSeconds,
      AudioNode output) {
    AudioContext audio = context();
    OscillatorNode tone = audio.createOscillator();
    tone.setType("sine");
    tone.getFrequency().setValue(hertz);
    GainNode envelope = audio.createGain();
    envelope.getGain().setValueAtTime(INAUDIBLE, now);
    envelope.getGain().exponentialRampToValueAtTime(peak, now + swellSeconds);
    envelope.getGain().exponentialRampToValueAtTime(INAUDIBLE, now + swellSeconds + fadeSeconds);
    tone.connect(envelope);
    envelope.connect(output);
    tone.start(now);
    tone.stop(now + swellSeconds + fadeSeconds);
    return tone;
  }

  private AudioNode sideOutputOf(SoundCue cue) {
    return cue.side().<AudioNode>map(this::hardTo).orElse(effects());
  }

  private StereoPannerNode hardTo(Turn side) {
    StereoPannerNode panner = context().createStereoPanner();
    panner.getPan().setValue(side == Turn.LEFT ? HARD_LEFT : HARD_RIGHT);
    panner.connect(effects());
    return panner;
  }

  private void playPing(SoundCue cue) {
    AudioContext audio = context();
    double now = audio.getCurrentTime();
    OscillatorNode tone = audio.createOscillator();
    tone.setType("sine");
    tone.getFrequency().setValue(PING_HERTZ);
    GainNode envelope = audio.createGain();
    envelope.getGain().setValueAtTime(INAUDIBLE, now);
    envelope
        .getGain()
        .linearRampToValueAtTime(SoundMix.volumeOf(cue.sound()), now + PING_SWELL_SECONDS);
    envelope
        .getGain()
        .exponentialRampToValueAtTime(INAUDIBLE, now + PING_SWELL_SECONDS + PING_FADE_SECONDS);
    AudioNode output =
        cue.source().<AudioNode>map(source -> pannerAt(source, cue.sound())).orElse(effects());
    tone.connect(envelope);
    envelope.connect(muffledIfNeeded(cue, output));
    tone.start(now);
    tone.stop(now + PING_SWELL_SECONDS + PING_FADE_SECONDS);
  }

  private AudioNode muffledIfNeeded(SoundCue cue, AudioNode output) {
    if (!cue.muffled()) {
      return output;
    }
    BiquadFilterNode lowPass = context().createBiquadFilter();
    lowPass.setType("lowpass");
    lowPass.getFrequency().setValue(MUFFLED_ABOVE_HERTZ);
    lowPass.connect(output);
    return lowPass;
  }

  @Override
  public void hum(List<WallHum> hums) {
    if (listener == null) {
      return;
    }
    double now = context().getCurrentTime();
    while (humVoices.size() < hums.size()) {
      humVoices.add(newHumVoice());
    }
    for (int index = 0; index < humVoices.size(); index++) {
      HumVoice voice = humVoices.get(index);
      float loudness = 0;
      if (index < hums.size()) {
        WallHum hum = hums.get(index);
        place(voice.panner(), hum.source());
        loudness = (float) hum.loudness().fraction() * SoundMix.wallHum();
        tuneTo(voice, humPitchOf(hum.barrier()), now);
      }
      voice.volume().getGain().setTargetAtTime(loudness, now, HUM_GLIDE_SECONDS);
    }
  }

  private static HumPitch humPitchOf(Barrier barrier) {
    return switch (barrier) {
      case WALL -> WALL_HUM_PITCH;
      case MEDIUM -> MEDIUM_OBSTACLE_HUM_PITCH;
      case SMALL -> SMALL_OBSTACLE_HUM_PITCH;
    };
  }

  private static void tuneTo(HumVoice voice, HumPitch pitch, double now) {
    voice.tone().getFrequency().setTargetAtTime(pitch.toneHertz(), now, HUM_GLIDE_SECONDS);
    voice
        .bandPass()
        .getFrequency()
        .setTargetAtTime(pitch.noiseAroundHertz(), now, HUM_GLIDE_SECONDS);
  }

  private HumVoice newHumVoice() {
    AudioContext audio = context();
    PannerNode panner = audio.createPanner();
    mixDownToMono(panner);
    panner.setPanningModel("HRTF");
    panner.setRolloffFactor(0);
    panner.connect(effects());
    GainNode volume = audio.createGain();
    volume.getGain().setValue(0);
    volume.connect(panner);
    OscillatorNode tone = audio.createOscillator();
    tone.setType("sine");
    tone.getFrequency().setValue(WALL_HUM_PITCH.toneHertz());
    GainNode toneShare = audio.createGain();
    toneShare.getGain().setValue(HUM_TONE_SHARE);
    tone.connect(toneShare);
    toneShare.connect(volume);
    AudioBufferSourceNode rustle = audio.createBufferSource();
    rustle.setBuffer(noise());
    rustle.setLoop(true);
    BiquadFilterNode bandPass = audio.createBiquadFilter();
    bandPass.setType("bandpass");
    bandPass.getFrequency().setValue(WALL_HUM_PITCH.noiseAroundHertz());
    bandPass.getQ().setValue(HUM_NOISE_BANDWIDTH_Q);
    GainNode noiseShare = audio.createGain();
    noiseShare.getGain().setValue(HUM_NOISE_SHARE);
    rustle.connect(bandPass);
    bandPass.connect(noiseShare);
    noiseShare.connect(volume);
    tone.start();
    rustle.start();
    return new HumVoice(panner, volume, tone, bandPass);
  }

  private AudioBuffer noise() {
    if (noise == null) {
      AudioContext audio = context();
      int length = (int) (audio.getSampleRate() * NOISE_SECONDS);
      noise = audio.createBuffer(1, length, audio.getSampleRate());
      fillWithNoise(noise);
    }
    return noise;
  }

  private record HumVoice(
      PannerNode panner, GainNode volume, OscillatorNode tone, BiquadFilterNode bandPass) {}

  private record HumPitch(float toneHertz, float noiseAroundHertz) {}

  @Override
  public void ambience(List<AmbientSound> sounds) {
    if (listener == null) {
      return;
    }
    double now = context().getCurrentTime();
    Set<AmbientKey> heard = new HashSet<>();
    for (AmbientSound sound : sounds) {
      Fixture fixture = sound.fixture();
      Sound loop = sound.loop();
      AmbientKey key = new AmbientKey(fixture, loop);
      AmbientVoice voice = ambientVoices.get(key);
      if (voice == null && buffers.containsKey(loop)) {
        voice = newAmbientVoice(buffers.get(loop), sound.muffled());
        ambientVoices.put(key, voice);
      }
      if (voice == null) {
        continue;
      }
      heard.add(key);
      place(voice.panner(), fixture.spot(), Float.POSITIVE_INFINITY, heightOf(fixture));
      float loudness = (float) sound.loudness().fraction() * SoundMix.volumeOf(loop);
      voice.volume().getGain().setTargetAtTime(loudness, now, HUM_GLIDE_SECONDS);
      voice
          .lowPass()
          .getFrequency()
          .setTargetAtTime(toneOf(sound.muffled()), now, TONE_GLIDE_SECONDS);
    }
    ambientVoices
        .entrySet()
        .removeIf(entry -> {
          if (heard.contains(entry.getKey())) {
            return false;
          }
          entry.getValue().fadeOut(now);
          return true;
        });
  }

  private AmbientVoice newAmbientVoice(AudioBuffer buffer, boolean muffled) {
    AudioContext audio = context();
    PannerNode panner = audio.createPanner();
    mixDownToMono(panner);
    panner.setPanningModel("HRTF");
    panner.setRolloffFactor(0);
    panner.connect(effects());
    BiquadFilterNode lowPass = audio.createBiquadFilter();
    lowPass.setType("lowpass");
    lowPass.getFrequency().setValue(toneOf(muffled));
    lowPass.connect(panner);
    GainNode volume = audio.createGain();
    volume.getGain().setValue(0);
    volume.connect(lowPass);
    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(buffer);
    source.setLoop(true);
    source.connect(volume);
    source.start(0, Math.random() * buffer.getDuration());
    return new AmbientVoice(source, volume, lowPass, panner);
  }

  private static float toneOf(boolean muffled) {
    return muffled ? MUFFLED_ABOVE_HERTZ : BRIGHT_ABOVE_HERTZ;
  }

  private static float heightOf(Fixture fixture) {
    return fixture.kind().hangsFromCeiling() ? CEILING_ABOVE_EARS_METERS : EAR_HEIGHT_METERS;
  }

  private record AmbientKey(Fixture fixture, Sound loop) {}

  private record AmbientVoice(
      AudioBufferSourceNode source, GainNode volume, BiquadFilterNode lowPass, PannerNode panner) {

    void fadeOut(double now) {
      volume.getGain().setTargetAtTime(0, now, HUM_GLIDE_SECONDS);
      source.stop(now + LOOP_FADE_OUT_SECONDS);
    }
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

  private PannerNode pannerAt(Position position, Sound sound) {
    if (listener == null) {
      throw new IllegalStateException("Hörposition fehlt");
    }
    AudioContext audio = context();
    PannerNode panner = audio.createPanner();
    mixDownToMono(panner);
    panner.setPanningModel("HRTF");
    panner.setDistanceModel("inverse");
    panner.setRefDistance(REFERENCE_DISTANCE_METERS);
    panner.setRolloffFactor(SoundMix.rolloffOf(sound));
    place(
        panner,
        position,
        SoundMix.farthestHeardOf(sound),
        sound.comesFromCeiling() ? CEILING_ABOVE_EARS_METERS : EAR_HEIGHT_METERS);
    panner.connect(effects());
    return panner;
  }

  private void place(PannerNode panner, Position position) {
    place(panner, position, Float.POSITIVE_INFINITY, EAR_HEIGHT_METERS);
  }

  private void place(
      PannerNode panner, Position position, float farthestMeters, float aboveEarsMeters) {
    double rightward = position.rightMeters() - listener.rightMeters();
    double ahead = position.aheadMeters() - listener.aheadMeters();
    double apart = Math.hypot(rightward, ahead);
    double nearer = apart > farthestMeters ? farthestMeters / apart : 1;
    panner.setPosition((float) (rightward * nearer), aboveEarsMeters, (float) -(ahead * nearer));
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

  @JSBody(
      params = {"buffer"},
      script =
          "var samples = buffer.getChannelData(0);"
              + " for (var i = 0; i < samples.length; i++) { samples[i] = Math.random() * 2 - 1; }")
  private static native void fillWithNoise(AudioBuffer buffer);
}
