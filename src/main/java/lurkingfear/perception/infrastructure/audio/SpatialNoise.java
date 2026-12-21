package lurkingfear.perception.infrastructure.audio;

import java.util.Random;
import org.teavm.jso.typedarrays.Float32Array;
import org.teavm.jso.webaudio.AudioBuffer;
import org.teavm.jso.webaudio.AudioBufferSourceNode;
import org.teavm.jso.webaudio.AudioContext;
import org.teavm.jso.webaudio.GainNode;
import org.teavm.jso.webaudio.PannerNode;

public final class SpatialNoise {

  private static final double BURST_SECONDS = 0.4;
  private static final double FADE_SECONDS = 0.02;
  private static final float PEAK_GAIN = 0.5f;
  private static final float DISTANCE_METERS = 1;

  private final Random random = new Random();
  private AudioContext context;

  public void playBurstFromFront() {
    playBurstAt(0, 0, -DISTANCE_METERS);
  }

  private void playBurstAt(float x, float y, float z) {
    AudioContext audio = unlockedContext();
    double startTime = audio.getCurrentTime();

    AudioBufferSourceNode source = audio.createBufferSource();
    source.setBuffer(whiteNoise(audio));

    GainNode envelope = audio.createGain();
    envelope.getGain().setValueAtTime(0, startTime);
    envelope.getGain().linearRampToValueAtTime(PEAK_GAIN, startTime + FADE_SECONDS);
    envelope.getGain().setValueAtTime(PEAK_GAIN, startTime + BURST_SECONDS - FADE_SECONDS);
    envelope.getGain().linearRampToValueAtTime(0, startTime + BURST_SECONDS);

    PannerNode panner = audio.createPanner();
    panner.setPanningModel("HRTF");
    panner.setDistanceModel("inverse");
    panner.setRefDistance(DISTANCE_METERS);
    panner.setPosition(x, y, z);

    source.connect(envelope);
    envelope.connect(panner);
    panner.connect(audio.getDestination());
    source.start(startTime);
    source.stop(startTime + BURST_SECONDS);
  }

  private AudioContext unlockedContext() {
    if (context == null) {
      AudioSession.ignoreSilentSwitch();
      context = new AudioContext();
    }
    if ("suspended".equals(context.getState())) {
      context.resume();
    }
    return context;
  }

  private AudioBuffer whiteNoise(AudioContext audio) {
    int frames = (int) (audio.getSampleRate() * BURST_SECONDS);
    AudioBuffer buffer = audio.createBuffer(1, frames, audio.getSampleRate());
    Float32Array samples = buffer.getChannelData(0);
    for (int frame = 0; frame < frames; frame++) {
      samples.set(frame, random.nextFloat() * 2 - 1);
    }
    return buffer;
  }
}
