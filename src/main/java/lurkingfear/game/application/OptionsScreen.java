package lurkingfear.game.application;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MusicPlayer;
import lurkingfear.game.domain.OptionsItem;
import lurkingfear.game.domain.SettingsStore;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.SoundStage;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.Volume;

final class OptionsScreen {

  private final Speaker speaker;
  private final SoundStage stage;
  private final MusicPlayer music;
  private final SettingsStore store;
  private final DialMenu<OptionsItem> menu = new DialMenu<>(OptionsItem.fromLeftToRight());
  private final Set<OptionsItem> explained = EnumSet.noneOf(OptionsItem.class);
  private AudioSettings settings = AudioSettings.defaults();

  OptionsScreen(Speaker speaker, SoundStage stage, MusicPlayer music, SettingsStore store) {
    this.speaker = speaker;
    this.stage = stage;
    this.music = music;
    this.store = store;
  }

  void restoreSettings() {
    settings = store.load().orElse(AudioSettings.defaults());
    applySettings();
  }

  void open() {
    menu.open();
    explained.clear();
    say(
        SpokenOptions.TITLE
            + " "
            + SpokenMenu.HOW_TO_CHOOSE_AND_REPEAT
            + " "
            + SpokenOptions.stateOf(OptionsItem.BACK, settings));
  }

  boolean isBackSelected() {
    return menu.selected().equals(Optional.of(OptionsItem.BACK));
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  void describe() {
    say(
        SpokenOptions.TITLE
            + " "
            + menu.selected()
                .map(item ->
                    SpokenOptions.stateOf(item, settings) + " " + SpokenOptions.hintFor(item))
                .orElse(SpokenMenu.NOTHING_SELECTED));
  }

  void respondTo(Gesture gesture) {
    switch (gesture) {
      case TAP_TOP, TAP_BOTTOM -> switchSelected();
      case SWIPE_RIGHT ->
          selectedChannel()
              .ifPresent(channel ->
                  changeVolume(channel, settings.louder(channel), SpokenOptions::louderLimit));
      case SWIPE_LEFT ->
          selectedChannel()
              .ifPresent(channel ->
                  changeVolume(channel, settings.quieter(channel), SpokenOptions::quieterLimit));
      case SWIPE_DOWN, SWIPE_UP -> {}
    }
  }

  private void announce(MenuChange<OptionsItem> change) {
    if (change instanceof MenuChange.Selected<OptionsItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      OptionsItem item = selected.item();
      String state = SpokenOptions.stateOf(item, settings);
      say(explained.add(item) ? state + " " + SpokenOptions.hintFor(item) : state);
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  private void switchSelected() {
    menu.selected().ifPresentOrElse(this::switchOnOrOff, () -> say(SpokenMenu.NOTHING_SELECTED));
  }

  private void switchOnOrOff(OptionsItem item) {
    item.channel()
        .ifPresent(channel -> {
          if (settings.canSwitchOff(channel)) {
            change(settings.toggled(channel));
            say(SpokenOptions.stateOf(item, settings));
          } else {
            say(SpokenOptions.SPEECH_ALWAYS_ON);
          }
        });
  }

  private void changeVolume(
      AudioChannel channel, AudioSettings changed, Function<Volume, String> limitReached) {
    if (changed.equals(settings)) {
      say(limitReached.apply(settings.settingOf(channel).level()));
    } else {
      change(changed);
      menu.selected().ifPresent(item -> say(SpokenOptions.stateOf(item, settings)));
    }
    previewIfEffects(channel);
  }

  private void previewIfEffects(AudioChannel channel) {
    if (channel == AudioChannel.EFFECTS) {
      stage.preview(Sound.PISTOL_SHOT, settings.effects().level());
    }
  }

  private Optional<AudioChannel> selectedChannel() {
    return menu.selected().flatMap(OptionsItem::channel);
  }

  private void change(AudioSettings changed) {
    settings = changed;
    applySettings();
    store.save(settings);
  }

  private void applySettings() {
    speaker.adjust(settings.speech().effective());
    stage.adjust(settings.effects().effective());
    music.adjust(settings.music().effective());
  }

  private void say(String text) {
    speaker.say(new Announcement(text));
  }
}
