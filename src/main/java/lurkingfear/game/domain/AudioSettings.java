package lurkingfear.game.domain;

public record AudioSettings(
    ChannelSetting music, ChannelSetting speech, ChannelSetting effects, SpeechRate speechRate) {

  private static final Volume SPEECH_FLOOR = new Volume(20);

  public AudioSettings {
    if (!speech.on()) {
      throw new IllegalArgumentException("speech cannot be switched off");
    }
    if (speech.level().percent() < SPEECH_FLOOR.percent()) {
      throw new IllegalArgumentException("speech must stay at 20 percent at least");
    }
  }

  public static AudioSettings defaults() {
    return new AudioSettings(
        new ChannelSetting(true, new Volume(50)),
        new ChannelSetting(true, Volume.FULL),
        new ChannelSetting(true, Volume.FULL),
        SpeechRate.NORMAL);
  }

  public ChannelSetting settingOf(AudioChannel channel) {
    return switch (channel) {
      case MUSIC -> music;
      case SPEECH -> speech;
      case EFFECTS -> effects;
    };
  }

  public boolean canSwitchOff(AudioChannel channel) {
    return channel != AudioChannel.SPEECH;
  }

  public AudioSettings toggled(AudioChannel channel) {
    if (!canSwitchOff(channel)) {
      throw new IllegalStateException("speech cannot be switched off");
    }
    return with(channel, settingOf(channel).toggled());
  }

  public AudioSettings louder(AudioChannel channel) {
    return with(channel, settingOf(channel).louder());
  }

  public AudioSettings quieter(AudioChannel channel) {
    return with(channel, settingOf(channel).quieter(floorOf(channel)));
  }

  public AudioSettings faster() {
    return new AudioSettings(music, speech, effects, speechRate.faster());
  }

  public AudioSettings slower() {
    return new AudioSettings(music, speech, effects, speechRate.slower());
  }

  public AudioSettings withNormalSpeechRate() {
    return new AudioSettings(music, speech, effects, SpeechRate.NORMAL);
  }

  private static Volume floorOf(AudioChannel channel) {
    return channel == AudioChannel.SPEECH ? SPEECH_FLOOR : Volume.SILENT;
  }

  private AudioSettings with(AudioChannel channel, ChannelSetting setting) {
    return switch (channel) {
      case MUSIC -> new AudioSettings(setting, speech, effects, speechRate);
      case SPEECH -> new AudioSettings(music, setting, effects, speechRate);
      case EFFECTS -> new AudioSettings(music, speech, setting, speechRate);
    };
  }
}
