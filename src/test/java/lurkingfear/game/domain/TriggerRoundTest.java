package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;
import org.junit.jupiter.api.Test;

class TriggerRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle NORTH = new Angle(0);
  private static final Angle EAST = new Angle(90);
  private static final Angle SOUTH = new Angle(180);
  private static final Milliseconds FRAME = new Milliseconds(100);
  private static final Milliseconds BREAKING_IN = new Milliseconds(800);
  private static final Tile DOG_ENTRANCE = new Tile(2, 0);
  private static final Fixture ENTRANCE_WINDOW = Fixture.window(DOG_ENTRANCE, WallFace.Side.SOUTH);
  private static final Position ENTRANCE_CENTER = new Position(2.5, 0.5);
  private static final Moment AT_THE_SAFE = new Moment(3000);

  private final Round round =
      Round.under(
          RoundRules.story(
              Arena.drawn(List.of("T0E", "0  ", "3  ", "P0H"))
                  .withFixtures(List.of(ENTRANCE_WINDOW)),
              List.of(EventField.trigger(3, ChainLink.SAFE)),
              List.of(ChainLink.SAFE, ChainLink.EXIT)),
          START,
          new FixedRandomness(0));

  @Test
  void crossing_the_trigger_before_the_safe_is_open_does_nothing() {
    List<SoundCue> heard = walk(round, NORTH, START, new Moment(1200));
    heard.addAll(advanceInSteps(round, new Moment(1300), new Moment(5000), NORTH));

    assertThat(tileOf(round)).isEqualTo(new Tile(0, 1));
    assertThat(shatters(heard)).isEmpty();
    assertThat(round.emitterPositions()).isEmpty();
  }

  @Test
  void crossing_the_trigger_after_the_safe_shatters_the_hidden_window_once_and_muffled() {
    openTheSafe();

    Shattering shattering = walkSouthUntilTheGlassShatters();

    assertThat(tileOf(round)).isEqualTo(new Tile(0, 1));
    assertThat(shattering.heard())
        .containsExactly(SoundCue.at(Sound.WINDOW_SHATTER, ENTRANCE_WINDOW.spot()).behindWall());
  }

  @Test
  void the_rain_beats_against_the_window_until_it_shatters_and_then_pours_in_openly() {
    openTheSafe();
    assertThat(loopAtTheEntranceWindow(round)).contains(Sound.RAIN_ON_WINDOW);

    walkSouthUntilTheGlassShatters();

    assertThat(loopAtTheEntranceWindow(round)).contains(Sound.RAIN_OPEN);
  }

  @Test
  void the_window_the_dog_broke_through_is_inspected_as_broken() {
    Round armed =
        Round.under(
            RoundRules.story(
                Arena.drawn(List.of("00E", "P3H")).withFixtures(List.of(ENTRANCE_WINDOW)),
                List.of(EventField.of(3, FieldKind.TRIGGER)),
                List.of(ChainLink.EXIT)),
            START,
            new FixedRandomness(0));

    walk(armed, EAST, START, new Moment(2000));

    assertThat(armed.isOver()).isFalse();
    assertThat(armed.inspect(SOUTH)).contains(new Inspection.Window(true));
  }

  @Test
  void the_dog_breaks_in_at_the_middle_of_its_entrance_eight_tenths_of_a_second_later() {
    openTheSafe();
    Moment fired = walkSouthUntilTheGlassShatters().at();

    List<SoundCue> before =
        advanceInSteps(round, fired.plus(FRAME), fired.plus(new Milliseconds(700)), SOUTH);
    assertThat(round.emitterPositions()).isEmpty();
    assertThat(before).extracting(SoundCue::sound).doesNotContain(Sound.DOG_FALL, Sound.DOG_BARK);

    List<SoundCue> arrival = round.advance(fired.plus(BREAKING_IN), SOUTH);

    assertThat(round.emitterPositions().values()).containsExactly(ENTRANCE_CENTER);
    assertThat(arrival).extracting(SoundCue::sound).contains(Sound.DOG_FALL, Sound.DOG_BARK);
    assertThat(arrival)
        .filteredOn(cue -> cue.sound() == Sound.DOG_FALL || cue.sound() == Sound.DOG_BARK)
        .extracting(SoundCue::source)
        .containsOnly(Optional.of(ENTRANCE_CENTER));
  }

  @Test
  void standing_on_the_trigger_while_the_safe_opens_fires_it_with_the_next_frame() {
    Safe safe = walkOntoTheSafe();
    SafeTest.enter(safe, Combination.rolled(new FixedRandomness(0)), AT_THE_SAFE);
    List<SoundCue> heard = walk(round, SOUTH, AT_THE_SAFE, new Moment(5000));
    assertThat(tileOf(round)).isEqualTo(new Tile(0, 1));
    assertThat(shatters(heard)).isEmpty();

    round.openSafe(new Moment(5100));

    assertThat(shatters(round.advance(new Moment(5100), SOUTH))).hasSize(1);
  }

  @Test
  void stepping_onto_the_trigger_again_brings_no_second_dog() {
    openTheSafe();
    Moment fired = walkSouthUntilTheGlassShatters().at();
    advanceInSteps(round, fired.plus(FRAME), fired.plus(BREAKING_IN), SOUTH);

    List<SoundCue> heard = walk(round, NORTH, fired.plus(BREAKING_IN), new Moment(12_000));
    heard.addAll(walk(round, SOUTH, new Moment(12_000), new Moment(14_000)));

    assertThat(shatters(heard)).isEmpty();
    assertThat(round.emitterPositions()).hasSize(1);
  }

  @Test
  void a_trigger_armed_from_the_start_fires_without_a_safe_and_the_window_in_sight_rings_clear() {
    Round armed = armedFromTheStart();

    List<SoundCue> heard = walk(armed, EAST, START, new Moment(700));

    assertThat(shatters(heard))
        .containsExactly(SoundCue.at(Sound.WINDOW_SHATTER, ENTRANCE_WINDOW.spot()));
  }

  @Test
  void the_exit_ends_the_level_while_the_dog_still_lives() {
    Round armed = armedFromTheStart();

    walk(armed, EAST, START, new Moment(4000));

    assertThat(armed.ending()).contains(RoundEnding.EXIT_REACHED);
    assertThat(armed.emitterPositions()).hasSize(1);
  }

  @Test
  void the_exit_keeps_pinging_after_the_dog_broke_in() {
    openTheSafe();
    Moment fired = walkSouthUntilTheGlassShatters().at();

    List<SoundCue> heard =
        advanceInSteps(round, fired.plus(FRAME), fired.plus(new Milliseconds(6000)), SOUTH);

    assertThat(heard).extracting(SoundCue::sound).contains(Sound.EXIT_PING);
    assertThat(round.pingingGoalTiles()).isEmpty();
    assertThat(round.isOver()).isFalse();
  }

  @Test
  void every_well_aimed_shot_at_the_boss_is_a_body_hit_and_it_falls_after_its_eighth() {
    Round armed = armedFromTheStart();
    walk(armed, EAST, START, new Moment(700));
    Moment now = new Moment(700);
    List<SoundCue> heard = new ArrayList<>();
    while (armed.emitterPositions().isEmpty()) {
      now = now.plus(FRAME);
      armed.advance(now, EAST);
    }

    Milliseconds tick = new Milliseconds(10);
    Moment giveUp = now.plus(new Milliseconds(30_000));
    while (!armed.emitterPositions().isEmpty() && giveUp.hasReached(now) && !armed.isOver()) {
      Angle atTheBoss = aimAtTheOnlyEnemyOf(armed);
      List<SoundCue> shot = armed.shoot(atTheBoss, now);
      if (sounds(shot, armed.drawnWeapon().emptySound()) > 0) {
        armed.reload(now);
      }
      heard.addAll(shot);
      now = now.plus(tick);
      heard.addAll(armed.advance(now, aimAtOrStraight(armed, atTheBoss)));
    }

    assertThat(armed.emitterPositions()).isEmpty();
    assertThat(sounds(heard, Sound.HEADSHOT)).isZero();
    assertThat(sounds(heard, Sound.BODY_IMPACT)).isEqualTo(8);
    assertThat(sounds(heard, Sound.DOG_DEATH)).isEqualTo(1);
  }

  @Test
  void an_invulnerable_player_hears_every_bite_but_keeps_full_health_and_lives_on() {
    Round invulnerable = armedFromTheStart(rules -> rules.withInvulnerability());

    List<SoundCue> heard = walk(invulnerable, EAST, START, new Moment(700));
    heard.addAll(advanceInSteps(invulnerable, new Moment(800), new Moment(20_000), EAST));

    assertThat(sounds(heard, Sound.ZOMBIE_BITE)).isGreaterThan(3);
    assertThat(sounds(heard, Sound.PLAYER_HURT)).isEqualTo(sounds(heard, Sound.ZOMBIE_BITE));
    assertThat(sounds(heard, Sound.HEARTBEAT)).isZero();
    assertThat(invulnerable.isOver()).isFalse();
    assertThat(invulnerable.status(new Moment(20_000)).health()).isEqualTo(PlayerHealth.full());
    assertThat(invulnerable.status(new Moment(20_000)).invulnerable()).isTrue();
  }

  @Test
  void the_same_bites_kill_a_vulnerable_player() {
    Round vulnerable = armedFromTheStart();

    walk(vulnerable, EAST, START, new Moment(700));
    advanceInSteps(vulnerable, new Moment(800), new Moment(20_000), EAST);

    assertThat(vulnerable.ending()).contains(RoundEnding.PLAYER_KILLED);
    assertThat(vulnerable.status(new Moment(20_000)).invulnerable()).isFalse();
  }

  @Test
  void levels_without_a_trigger_never_shatter_a_window() {
    Round levelOne = Round.story(StoryLevel.ONE, START, new FixedRandomness(0));

    assertThat(shatters(walk(levelOne, NORTH, START, new Moment(5000)))).isEmpty();
  }

  private Round armedFromTheStart() {
    return armedFromTheStart(UnaryOperator.identity());
  }

  private Round armedFromTheStart(UnaryOperator<RoundRules> adjusted) {
    return Round.under(
        adjusted.apply(
            RoundRules.story(
                Arena.drawn(List.of("P3H0E")).withFixtures(List.of(ENTRANCE_WINDOW)),
                List.of(EventField.of(3, FieldKind.TRIGGER)),
                List.of(ChainLink.EXIT))),
        START,
        new FixedRandomness(0));
  }

  private Shattering walkSouthUntilTheGlassShatters() {
    round.startWalking(AT_THE_SAFE, WalkDirection.FORWARD);
    Moment giveUp = new Moment(10_000);
    for (Moment now = AT_THE_SAFE.plus(FRAME); giveUp.hasReached(now); now = now.plus(FRAME)) {
      List<SoundCue> shattered = shatters(round.advance(now, SOUTH));
      if (!shattered.isEmpty()) {
        round.stopWalking();
        return new Shattering(now, shattered);
      }
    }
    throw new AssertionError("the glass never shattered");
  }

  private record Shattering(Moment at, List<SoundCue> heard) {}

  private Safe walkOntoTheSafe() {
    walk(round, NORTH, START, AT_THE_SAFE);
    assertThat(tileOf(round)).isEqualTo(new Tile(0, 3));
    return round.safeReached().orElseThrow();
  }

  private void openTheSafe() {
    Safe safe = walkOntoTheSafe();
    SafeTest.enter(safe, Combination.rolled(new FixedRandomness(0)), AT_THE_SAFE);
    round.openSafe(AT_THE_SAFE);
  }

  private static Optional<Sound> loopAtTheEntranceWindow(Round round) {
    return round.ambience().stream()
        .filter(sound -> sound.fixture().equals(ENTRANCE_WINDOW))
        .map(AmbientSound::loop)
        .findFirst();
  }

  private static Tile tileOf(Round round) {
    Position at = round.playerPosition();
    return new Tile((int) Math.floor(at.rightMeters()), (int) Math.floor(at.aheadMeters()));
  }

  private static List<SoundCue> walk(Round round, Angle aim, Moment from, Moment until) {
    round.startWalking(from, WalkDirection.FORWARD);
    List<SoundCue> heard = advanceInSteps(round, from.plus(FRAME), until, aim);
    round.stopWalking();
    return heard;
  }

  private static List<SoundCue> advanceInSteps(Round round, Moment from, Moment until, Angle aim) {
    List<SoundCue> heard = new ArrayList<>();
    for (Moment now = from; until.hasReached(now) && !round.isOver(); now = now.plus(FRAME)) {
      heard.addAll(round.advance(now, aim));
    }
    return heard;
  }

  private static List<SoundCue> shatters(List<SoundCue> heard) {
    return heard.stream().filter(cue -> cue.sound() == Sound.WINDOW_SHATTER).toList();
  }

  private static Angle aimAtTheOnlyEnemyOf(Round round) {
    Position target = round.emitterPositions().values().iterator().next();
    return round.playerPosition().bearingTo(target);
  }

  private static Angle aimAtOrStraight(Round round, Angle fallback) {
    return round.emitterPositions().isEmpty() ? fallback : aimAtTheOnlyEnemyOf(round);
  }

  private static long sounds(List<SoundCue> heard, Sound sound) {
    return heard.stream().filter(cue -> cue.sound() == sound).count();
  }
}
