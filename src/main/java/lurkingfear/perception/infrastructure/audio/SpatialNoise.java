package lurkingfear.perception.infrastructure.audio;

import java.util.Random;
import lurkingfear.perception.domain.Angle;
import lurkingfear.perception.domain.Heading;
import lurkingfear.perception.domain.SpatialSound;
import org.teavm.jso.browser.Window;
import org.teavm.jso.typedarrays.Float32Array;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioBufferSourceNode;
import org.teavm.jso.webaudio.AudioContext;
import org.teavm.jso.webaudio.GainNode;
import org.teavm.jso.webaudio.PannerNode;

public final class SpatialNoise implements SpatialSound {

  private static final double BURST_SECONDS = 0.3;
  private static final double FADE_SECONDS = 0.02;
  private static final int REPEAT_MILLIS = 700;
  private static final float PEAK_GAIN = 0.5f;
  private static final float DISTANCE_METERS = 1;
  private static final int NOT_REPEATING = -1;

  private final Random random = new Random();
  private AudioContext context;
  private AudioBuffer noise;
  private int repeatTimer = NOT_REPEATING;
  private AudioSessionType sessionType = AudioSessionType.MIXED_WITH_SPEECH;

  public void useSession(AudioSessionType type) {
    sessionType = type;
  }

  public void playBurstFromFront() {
    face(new Heading(new Angle(0)));
    playBurstInto(pannerAt(new Angle(0)));
  }

  @Override
  public void repeatFrom(Angle directionFromStart) {
    silence();
    PannerNode panner = pannerAt(directionFromStart);
    playBurstInto(panner);
    repeatTimer = Window.setInterval(() -> playBurstInto(panner), REPEAT_MILLIS);
  }

  @Override
  public void face(Heading heading) {
    double direction = heading.direction().radians();
    context()
        .getListener()
        .setOrientation((float) Math.sin(direction), 0, (float) -Math.cos(direction), 0, 1, 0);
  }

  @Override
  public void silence() {
    if (repeatTimer != NOT_REPEATING) {
      Window.clearInterval(repeatTimer);
      repeatTimer = NOT_REPEATING;
    }
  }

  public void wake() {
    AudioWakeUp.resumeUnlessRunning(context());
  }

  public String state() {
    return context == null ? "nicht gestartet" : context.getState();
  }

  private PannerNode pannerAt(Angle directionFromStart) {
    AudioContext audio = context();
    double direction = directionFromStart.radians();
    PannerNode panner = audio.createPanner();
    panner.setPanningModel("HRTF");
    panner.setDistanceModel("inverse");
    panner.setRefDistance(DISTANCE_METERS);
    panner.setPosition(
        (float) (Math.sin(direction) * DISTANCE_METERS),
        0,
        (float) (-Math.cos(direction) * DISTANCE_METERS));
    panner.connect(audio.getDestination());
    return panner;
  }

  private void playBurstInto(PannerNode panner) {
    wake();
    AudioContext audio = context();
    double startTime = audio.getCurrentTime();

    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(whiteNoise(audio));

    GainNode envelope = audio.createGain();
    envelope.getGain().setValueAtTime(0, startTime);
    envelope.getGain().linearRampToValueAtTime(PEAK_GAIN, startTime + FADE_SECONDS);
    envelope.getGain().setValueAtTime(PEAK_GAIN, startTime + BURST_SECONDS - FADE_SECONDS);
    envelope.getGain().linearRampToValueAtTime(0, startTime + BURST_SECONDS);

    source.connect(envelope);
    envelope.connect(panner);
    source.start(startTime);
    source.stop(startTime + BURST_SECONDS);
  }

  private AudioContext context() {
    if (context == null) {
      AudioSession.use(sessionType);
      context = new AudioContext();
    }
    return context;
  }

  private AudioBuffer whiteNoise(AudioContext audio) {
    if (noise == null) {
      int frames = (int) (audio.getSampleRate() * BURST_SECONDS);
      noise = audio.createBuffer(1, frames, audio.getSampleRate());
      Float32Array samples = noise.getChannelData(0);
      for (int frame = 0; frame < frames; frame++) {
        samples.set(frame, random.nextFloat() * 2 - 1);
      }
    }
    return noise;
  }
}
