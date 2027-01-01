package lurkingfear.game.application;

import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import lurkingfear.game.domain.AimAssistSetting;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.AudioChannel;
import lurkingfear.game.domain.AudioSettings;
import lurkingfear.game.domain.Clock;
import lurkingfear.game.domain.ColorScheme;
import lurkingfear.game.domain.DevicePlatform;
import lurkingfear.game.domain.DialMenu;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.Display;
import lurkingfear.game.domain.GameSettings;
import lurkingfear.game.domain.Gesture;
import lurkingfear.game.domain.Heading;
import lurkingfear.game.domain.MenuChange;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.MenuScreen;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.OptionsItem;
import lurkingfear.game.domain.ScheduledCue;
import lurkingfear.game.domain.SettingsStore;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.Speaker;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.Turn;
import lurkingfear.game.domain.TurnSpeed;
import lurkingfear.game.domain.Volume;

final class OptionsScreen {

  private static final Announcement TITLE = new Announcement(SpokenOptions.TITLE);

  private static final Milliseconds GAP_BETWEEN_SAMPLES = new Milliseconds(150);

  private final Speaker speaker;
  private final FeltSoundStage stage;
  private final MoodMusic music;
  private final Display display;
  private final SettingsStore store;
  private final Clock clock;
  private final ControlScheme controls;
  private final DialMenu<OptionsItem> menu;
  private final Set<OptionsItem> explained = EnumSet.noneOf(OptionsItem.class);
  private GameSettings settings = GameSettings.defaults();
  private OptionsOrigin origin = OptionsOrigin.MAIN_MENU;
  private Optional<ScheduledCue> pendingSample = Optional.empty();

  OptionsScreen(
      Speaker speaker,
      FeltSoundStage stage,
      MoodMusic music,
      Display display,
      SettingsStore store,
      Clock clock,
      DevicePlatform platform) {
    this.controls = ControlScheme.of(platform);
    this.speaker = speaker;
    this.stage = stage;
    this.music = music;
    this.display = display;
    this.store = store;
    this.clock = clock;
    this.menu = new DialMenu<>(OptionsItem.fromLeftToRightOn(platform));
  }

  void restoreSettings() {
    settings = store.load().orElse(GameSettings.defaults());
    applySettings();
  }

  void open(OptionsOrigin from) {
    origin = from;
    pendingSample = Optional.empty();
    menu.open();
    explained.clear();
    showSelection();
    speaker.say(
        TITLE
            .then(SpokenMenu.howToChooseAndRepeat(controls))
            .then(SpokenOptions.stateOf(OptionsItem.BACK, settings)));
  }

  void close() {
    pendingSample = Optional.empty();
  }

  void playDueSample() {
    pendingSample
        .filter(sample -> sample.isDueBy(clock.now()))
        .ifPresent(sample -> {
          pendingSample = Optional.empty();
          stage.play(sample.cue());
        });
  }

  Mood mood() {
    return settings.mood();
  }

  SpeechRate speechRate() {
    return audio().speechRate();
  }

  AimAssistSetting aimAssist() {
    return settings.aimAssist();
  }

  DirectionStyle directions() {
    return settings.directions();
  }

  TurnSpeed turnSpeed() {
    return settings.turnSpeed();
  }

  OptionsOrigin origin() {
    return origin;
  }

  boolean isBackSelected() {
    return menu.selected().equals(Optional.of(OptionsItem.BACK));
  }

  void turnTo(Heading heading) {
    menu.turnTo(heading).ifPresent(this::announce);
  }

  boolean canStep(Turn turn) {
    return menu.canStep(turn);
  }

  MenuEdges edges() {
    return menu.edges();
  }

  void repeatSelected() {
    say(
        menu.selected()
            .map(item -> SpokenOptions.stateOf(item, settings))
            .orElse(SpokenMenu.NOTHING_SELECTED));
  }

  void describe() {
    speaker.say(
        TITLE.then(
            menu.selected()
                .map(this::stateAndHintOf)
                .orElse(new Announcement(SpokenMenu.NOTHING_SELECTED))));
  }

  void respondTo(Gesture gesture) {
    switch (gesture) {
      case TAP_TOP, TAP_BOTTOM -> switchSelected();
      case SWIPE_RIGHT -> raiseSelected();
      case SWIPE_LEFT -> lowerSelected();
      case SWIPE_DOWN, SWIPE_UP, TWO_FINGER_TAP, TWO_FINGER_SWIPE_UP -> {}
    }
  }

  void raiseSelected() {
    menu.selected().ifPresent(this::raise);
  }

  void lowerSelected() {
    menu.selected().ifPresent(this::lower);
  }

  private void raise(OptionsItem item) {
    if (item == OptionsItem.MOOD) {
      changeMood(Mood.SCARY);
    } else if (item == OptionsItem.COLORS) {
      changeColors(ColorScheme.NORMAL);
    } else if (item == OptionsItem.DIRECTIONS) {
      changeDirections(DirectionStyle.COMPASS);
    } else if (item == OptionsItem.AIM_ASSIST) {
      changeAimAssist(settings.aimAssist().more());
    } else if (item == OptionsItem.SPEECH_RATE) {
      changeSpeechRate(audio().faster(), SpokenOptions::fasterLimit);
    } else if (item == OptionsItem.TURN_SPEED) {
      changeTurnSpeed(turnSpeed().faster(), SpokenOptions.TURN_SPEED_LIMIT_FASTER);
    } else {
      item.channel()
          .ifPresent(channel ->
              changeVolume(channel, audio().louder(channel), SpokenOptions::louderLimit));
    }
  }

  private void lower(OptionsItem item) {
    if (item == OptionsItem.MOOD) {
      changeMood(Mood.CUTE);
    } else if (item == OptionsItem.COLORS) {
      changeColors(ColorScheme.INVERTED);
    } else if (item == OptionsItem.DIRECTIONS) {
      changeDirections(DirectionStyle.RELATIVE);
    } else if (item == OptionsItem.AIM_ASSIST) {
      changeAimAssist(settings.aimAssist().less());
    } else if (item == OptionsItem.SPEECH_RATE) {
      changeSpeechRate(audio().slower(), SpokenOptions::slowerLimit);
    } else if (item == OptionsItem.TURN_SPEED) {
      changeTurnSpeed(turnSpeed().slower(), SpokenOptions.TURN_SPEED_LIMIT_SLOWER);
    } else {
      item.channel()
          .ifPresent(channel ->
              changeVolume(channel, audio().quieter(channel), SpokenOptions::quieterLimit));
    }
  }

  private void announce(MenuChange<OptionsItem> change) {
    display.slide(selectionScreen(), change.turn());
    if (change instanceof MenuChange.Selected<OptionsItem> selected) {
      stage.play(SoundCue.atListener(Sound.MENU_SELECT));
      OptionsItem item = selected.item();
      speaker.say(
          explained.add(item)
              ? stateAndHintOf(item)
              : new Announcement(SpokenOptions.stateOf(item, settings)));
    } else {
      stage.play(SoundCue.atListener(Sound.MENU_UNSELECT));
    }
  }

  void switchSelected() {
    menu.selected().ifPresentOrElse(this::tapOn, () -> say(SpokenMenu.NOTHING_SELECTED));
  }

  private void tapOn(OptionsItem item) {
    switch (item) {
      case SPEECH_RATE -> {
        changeAudioAudibly(audio().withNormalSpeechRate());
        say(SpokenOptions.stateOf(item, settings));
      }
      case VIBRATION -> switchVibrationOnOrOff();
      case TURN_SPEED -> changeTurnSpeedAudibly(TurnSpeed.standard());
      case AIM_ASSIST -> changeAimAssist(settings.aimAssist().toggled());
      case COLORS -> changeColors(settings.colors().toggled());
      case DIRECTIONS -> changeDirections(settings.directions().toggled());
      case MOOD -> changeMood(settings.mood().toggled());
      case BACK, SPEECH, EFFECTS, MUSIC -> switchOnOrOff(item);
    }
  }

  private void switchVibrationOnOrOff() {
    change(settings.withVibrationToggled());
    playValueChanged();
    if (settings.vibration()) {
      stage.sampleVibration();
    }
    say(SpokenOptions.stateOf(OptionsItem.VIBRATION, settings));
  }

  private void changeTurnSpeed(TurnSpeed changed, String limitReached) {
    if (changed.equals(turnSpeed())) {
      say(limitReached);
    } else {
      changeTurnSpeedAudibly(changed);
    }
  }

  private void changeTurnSpeedAudibly(TurnSpeed changed) {
    if (!changed.equals(turnSpeed())) {
      change(settings.withTurnSpeed(changed));
      playValueChanged();
    }
    say(SpokenOptions.stateOf(OptionsItem.TURN_SPEED, settings));
  }

  private void changeAimAssist(AimAssistSetting changed) {
    AimAssistSetting previous = settings.aimAssist();
    if (changed.equals(previous)) {
      say(SpokenOptions.aimAssistLimit(previous));
      return;
    }
    change(settings.withAimAssist(changed));
    playOneAfterAnother(
        changed.on() ? changed.level().entrySounds() : previous.level().exitSounds());
    say(SpokenOptions.stateOf(OptionsItem.AIM_ASSIST, settings));
  }

  private void playOneAfterAnother(List<Sound> samples) {
    stage.play(SoundCue.atListener(samples.get(0)));
    pendingSample =
        samples.stream()
            .skip(1)
            .findFirst()
            .map(next ->
                new ScheduledCue(SoundCue.atListener(next), clock.now().plus(GAP_BETWEEN_SAMPLES)));
  }

  private void changeMood(Mood changed) {
    if (changed == settings.mood()) {
      say(SpokenOptions.moodLimit(changed));
      return;
    }
    change(settings.withMood(changed));
    stage.play(SoundCue.atListener(changed.sample()));
    say(SpokenOptions.stateOf(OptionsItem.MOOD, settings));
  }

  private void changeColors(ColorScheme changed) {
    if (changed == settings.colors()) {
      say(SpokenOptions.colorsLimit(changed));
      return;
    }
    change(settings.withColors(changed));
    playValueChanged();
    say(SpokenOptions.stateOf(OptionsItem.COLORS, settings));
  }

  private void changeDirections(DirectionStyle changed) {
    if (changed == settings.directions()) {
      say(SpokenOptions.directionsLimit(changed));
      return;
    }
    change(settings.withDirections(changed));
    playValueChanged();
    say(SpokenOptions.stateOf(OptionsItem.DIRECTIONS, settings));
  }

  private void switchOnOrOff(OptionsItem item) {
    item.channel()
        .ifPresent(channel -> {
          if (audio().canSwitchOff(channel)) {
            changeAudioAudibly(audio().toggled(channel));
            say(SpokenOptions.stateOf(item, settings));
          } else {
            say(SpokenOptions.SPEECH_ALWAYS_ON);
          }
        });
  }

  private void changeVolume(
      AudioChannel channel, AudioSettings changed, Function<Volume, String> limitReached) {
    if (changed.equals(audio())) {
      say(limitReached.apply(audio().settingOf(channel).level()));
    } else {
      changeAudio(changed);
      menu.selected().ifPresent(item -> say(SpokenOptions.stateOf(item, settings)));
    }
    previewIfEffects(channel);
  }

  private void changeSpeechRate(AudioSettings changed, Function<SpeechRate, String> limitReached) {
    if (changed.equals(audio())) {
      say(limitReached.apply(audio().speechRate()));
    } else {
      changeAudioAudibly(changed);
      say(SpokenOptions.stateOf(OptionsItem.SPEECH_RATE, settings));
    }
  }

  private void previewIfEffects(AudioChannel channel) {
    if (channel == AudioChannel.EFFECTS) {
      stage.preview(Sound.PISTOL_SHOT, audio().effects().level());
    }
  }

  private void changeAudio(AudioSettings changed) {
    change(settings.withAudio(changed));
  }

  private void changeAudioAudibly(AudioSettings changed) {
    if (!changed.equals(audio())) {
      changeAudio(changed);
      playValueChanged();
    }
  }

  private void playValueChanged() {
    stage.play(SoundCue.atListener(Sound.MENU_SELECT));
  }

  private void change(GameSettings changed) {
    settings = changed;
    applySettings();
    store.save(settings);
    showSelection();
  }

  private void showSelection() {
    display.show(selectionScreen());
  }

  private MenuScreen selectionScreen() {
    return new MenuScreen(
        ShownOptions.HEADING,
        menu.selected().map(item -> ShownOptions.buttonOf(item, settings).withEdges(menu.edges())));
  }

  private AudioSettings audio() {
    return settings.audio();
  }

  private void applySettings() {
    speaker.adjust(audio().speech().effective());
    speaker.pace(audio().speechRate());
    stage.adjust(audio().effects().effective());
    music.adjust(audio().music().effective());
    stage.feelVibrations(settings.vibration());
    music.tune(settings.mood());
    stage.tune(settings.mood());
    display.show(settings.colors());
    display.show(settings.mood());
  }

  private Announcement stateAndHintOf(OptionsItem item) {
    return new Announcement(SpokenOptions.stateOf(item, settings))
        .then(SpokenOptions.hintFor(item, origin, controls));
  }

  private void say(String text) {
    speaker.say(new Announcement(text));
  }
}
