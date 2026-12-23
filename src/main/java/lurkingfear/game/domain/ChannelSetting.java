package lurkingfear.game.domain;

public record ChannelSetting(boolean on, Volume level) {

  public ChannelSetting toggled() {
    return new ChannelSetting(!on, level);
  }

  public ChannelSetting louder() {
    return new ChannelSetting(on, level.louder());
  }

  public ChannelSetting quieter(Volume floor) {
    return new ChannelSetting(on, level.quieter(floor));
  }

  public Volume effective() {
    return on ? level : Volume.SILENT;
  }
}
