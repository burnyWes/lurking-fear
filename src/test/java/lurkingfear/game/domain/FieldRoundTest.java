package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FieldRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle NORTH = new Angle(0);
  private static final Angle EAST = new Angle(90);
  private static final Angle WEST = new Angle(-90);
  private static final Milliseconds FRAME = new Milliseconds(100);
  private static final FieldNumber SILENT_FIELD = FieldNumber.of(1);
  private static final FieldNumber HINT_FIELD = FieldNumber.of(2);
  private static final FieldNumber PINGING_FIELD = FieldNumber.of(3);
  private static final Position PINGING_FIELD_CENTER = new Position(4, 4.5);
  private static final Position EXIT_CENTER = new Position(0.5, 4.5);
  private static final Moment ONE_TILE_EAST = new Moment(600);
  private static final Moment TWO_TILES_EAST = new Moment(1600);

  private final Round round = Round.story(StoryLevel.FIELD_TEST, START, new FixedRandomness(0));

  @Test
  void a_chain_beginning_with_a_silent_field_stays_quiet_at_the_start() {
    List<SoundCue> heard = new ArrayList<>(round.advance(START, EAST));
    heard.addAll(advanceInSteps(round, START.plus(FRAME), new Moment(9000), EAST));

    assertThat(pings(heard)).isEmpty();
    assertThat(round.fieldToSpeak()).isEmpty();
    assertThat(round.awaitsFieldSpeech()).isFalse();
  }

  @Test
  void stepping_onto_the_silent_field_speaks_it_once_and_holds_the_ping() {
    walk(round, EAST, START, ONE_TILE_EAST);

    assertThat(round.fieldToSpeak()).contains(SILENT_FIELD);
    assertThat(round.fieldToSpeak()).isEmpty();
    assertThat(round.awaitsFieldSpeech()).isTrue();
    assertThat(pings(advanceInSteps(round, new Moment(700), new Moment(8000), EAST))).isEmpty();
  }

  @Test
  void once_the_field_is_spoken_the_next_goal_pings_at_once_and_every_three_seconds() {
    walk(round, EAST, START, ONE_TILE_EAST);
    round.fieldToSpeak();

    round.fieldSpoken(new Moment(5000));

    assertThat(round.awaitsFieldSpeech()).isFalse();
    assertThat(round.advance(new Moment(5000), EAST))
        .containsExactly(SoundCue.at(Sound.EXIT_PING, PINGING_FIELD_CENTER).behindWall());
    assertThat(pings(advanceInSteps(round, new Moment(5100), new Moment(7900), EAST))).isEmpty();
    assertThat(pings(round.advance(new Moment(8000), EAST))).hasSize(1);
  }

  @Test
  void a_later_chain_field_stays_mute_before_its_turn() {
    Round skipping =
        Round.under(
            RoundRules.story(
                Arena.drawn(List.of("P210E")),
                List.of(EventField.of(1, FieldKind.SILENT), EventField.of(2, FieldKind.SILENT)),
                List.of(ChainLink.field(1), ChainLink.field(2), ChainLink.EXIT)),
            START,
            new FixedRandomness(0));

    walk(skipping, EAST, START, ONE_TILE_EAST);

    assertThat(skipping.fieldToSpeak()).isEmpty();
    walk(skipping, EAST, ONE_TILE_EAST, TWO_TILES_EAST);
    assertThat(skipping.fieldToSpeak()).contains(SILENT_FIELD);
  }

  @Test
  void a_reached_field_never_speaks_again() {
    walk(round, EAST, START, ONE_TILE_EAST);
    round.fieldToSpeak();
    round.fieldSpoken(new Moment(700));

    walk(round, WEST, new Moment(700), new Moment(1100));
    walk(round, EAST, new Moment(1100), new Moment(1500));

    assertThat(round.playerPosition().rightMeters()).isBetween(1.0, 2.0);
    assertThat(round.fieldToSpeak()).isEmpty();
  }

  @Test
  void the_pinging_field_passes_the_chain_on_to_the_exit() {
    Moment onTheCorner = reachTheEastEnd();
    walk(round, NORTH, onTheCorner, onTheCorner.plus(new Milliseconds(3700)));

    assertThat(round.fieldToSpeak()).contains(PINGING_FIELD);
    Moment spoken = onTheCorner.plus(new Milliseconds(4000));
    round.fieldSpoken(spoken);
    assertThat(pings(round.advance(spoken, NORTH)))
        .singleElement()
        .satisfies(ping -> assertThat(ping.source()).contains(EXIT_CENTER));
  }

  @Test
  void the_exit_ends_the_level_only_as_the_current_goal() {
    Round exitFirstBlocked =
        Round.under(
            RoundRules.story(
                Arena.drawn(List.of("PE01")),
                List.of(EventField.of(1, FieldKind.SILENT)),
                List.of(ChainLink.field(1), ChainLink.EXIT)),
            START,
            new FixedRandomness(0));

    walk(exitFirstBlocked, EAST, START, new Moment(1000));
    assertThat(exitFirstBlocked.isOver()).isFalse();
    walk(exitFirstBlocked, EAST, new Moment(1000), new Moment(3000));
    assertThat(exitFirstBlocked.fieldToSpeak()).contains(SILENT_FIELD);
    walk(exitFirstBlocked, WEST, new Moment(3000), new Moment(5000));

    assertThat(exitFirstBlocked.ending()).contains(RoundEnding.EXIT_REACHED);
  }

  @Test
  void the_pinging_goal_tiles_are_those_of_the_current_pinging_field() {
    assertThat(round.pingingGoalTiles()).isEmpty();

    Moment onTheCorner = reachTheEastEnd();

    assertThat(round.pingingGoalTiles()).containsExactlyInAnyOrder(new Tile(3, 4), new Tile(4, 4));
    walk(round, NORTH, onTheCorner, onTheCorner.plus(new Milliseconds(3700)));
    assertThat(round.pingingGoalTiles()).isEmpty();
  }

  @Test
  void stepping_onto_the_hint_field_speaks_it_at_once() {
    walk(round, EAST, START, TWO_TILES_EAST);

    assertThat(round.fieldToSpeak()).contains(HINT_FIELD);
    assertThat(round.awaitsFieldSpeech()).isTrue();
  }

  @Test
  void standing_on_the_hint_field_repeats_it_ten_seconds_after_it_was_spoken() {
    walk(round, EAST, START, TWO_TILES_EAST);
    round.fieldToSpeak();

    round.fieldSpoken(new Moment(4000));

    advanceInSteps(round, new Moment(4000), new Moment(13_900), EAST);
    assertThat(round.fieldToSpeak()).isEmpty();
    round.advance(new Moment(14_000), EAST);
    assertThat(round.fieldToSpeak()).contains(HINT_FIELD);
  }

  @Test
  void leaving_the_hint_field_while_it_speaks_ends_the_repetition() {
    walk(round, EAST, START, TWO_TILES_EAST);
    round.fieldToSpeak();
    walk(round, EAST, TWO_TILES_EAST, new Moment(2600));

    round.fieldSpoken(new Moment(3000));

    advanceInSteps(round, new Moment(3000), new Moment(20_000), EAST);
    assertThat(round.fieldToSpeak()).isEmpty();
  }

  @Test
  void stepping_back_onto_the_hint_field_speaks_it_at_once_again() {
    walk(round, EAST, START, TWO_TILES_EAST);
    round.fieldToSpeak();
    walk(round, EAST, TWO_TILES_EAST, new Moment(2600));
    round.fieldSpoken(new Moment(3000));

    walk(round, WEST, new Moment(3000), new Moment(3500));

    assertThat(round.fieldToSpeak()).contains(HINT_FIELD);
  }

  @Test
  void stepping_back_onto_the_hint_field_while_it_still_speaks_does_not_restart_it() {
    walk(round, EAST, START, TWO_TILES_EAST);
    round.fieldToSpeak();
    walk(round, EAST, TWO_TILES_EAST, new Moment(2600));

    walk(round, WEST, new Moment(2600), new Moment(3100));

    assertThat(round.fieldToSpeak()).isEmpty();
  }

  @Test
  void the_hint_field_still_repeats_after_stepping_back_onto_it_while_it_spoke() {
    walk(round, EAST, START, TWO_TILES_EAST);
    round.fieldToSpeak();
    walk(round, EAST, TWO_TILES_EAST, new Moment(2600));
    walk(round, WEST, new Moment(2600), new Moment(3100));

    round.fieldSpoken(new Moment(4000));

    advanceInSteps(round, new Moment(4000), new Moment(13_900), WEST);
    assertThat(round.fieldToSpeak()).isEmpty();
    round.advance(new Moment(14_000), WEST);
    assertThat(round.fieldToSpeak()).contains(HINT_FIELD);
  }

  @Test
  void the_hint_field_leaves_the_chain_and_the_ping_alone() {
    Round hintFirst = hintBeforeTheChainField();

    walk(hintFirst, EAST, START, ONE_TILE_EAST);
    assertThat(hintFirst.fieldToSpeak()).contains(HINT_FIELD);
    hintFirst.fieldSpoken(new Moment(700));

    assertThat(pings(hintFirst.advance(new Moment(700), EAST))).isEmpty();
    assertThat(hintFirst.pingingGoalTiles()).isEmpty();
  }

  @Test
  void a_chain_field_entered_while_the_hint_speaks_lets_the_next_goal_ping_after_the_last_speech() {
    Round hintFirst = hintBeforeTheChainField();
    walk(hintFirst, EAST, START, ONE_TILE_EAST);
    hintFirst.fieldToSpeak();

    List<SoundCue> heard = walk(hintFirst, EAST, ONE_TILE_EAST, TWO_TILES_EAST);

    assertThat(hintFirst.fieldToSpeak()).contains(SILENT_FIELD);
    heard.addAll(advanceInSteps(hintFirst, new Moment(1700), new Moment(6000), EAST));
    assertThat(pings(heard)).isEmpty();
    hintFirst.fieldSpoken(new Moment(6000));
    assertThat(pings(hintFirst.advance(new Moment(6000), EAST))).hasSize(1);
  }

  @Test
  void a_hint_field_entered_while_a_chain_field_speaks_delays_the_ping_likewise() {
    walk(round, EAST, START, ONE_TILE_EAST);
    round.fieldToSpeak();

    List<SoundCue> heard = walk(round, EAST, ONE_TILE_EAST, TWO_TILES_EAST);

    assertThat(round.fieldToSpeak()).contains(HINT_FIELD);
    heard.addAll(advanceInSteps(round, new Moment(1700), new Moment(6000), EAST));
    assertThat(pings(heard)).isEmpty();
    round.fieldSpoken(new Moment(6000));
    assertThat(pings(round.advance(new Moment(6000), EAST))).hasSize(1);
  }

  @Test
  void rounds_without_fields_never_ask_for_speech() {
    Round levelOne = Round.story(StoryLevel.ONE, START, new FixedRandomness(0));

    levelOne.advance(START, EAST);

    assertThat(levelOne.fieldToSpeak()).isEmpty();
    assertThat(levelOne.awaitsFieldSpeech()).isFalse();
    assertThat(levelOne.pingingGoalTiles()).isEqualTo(Set.of());
  }

  private static Round hintBeforeTheChainField() {
    return Round.under(
        RoundRules.story(
            Arena.drawn(List.of("P210E")),
            List.of(EventField.of(2, FieldKind.HINT), EventField.of(1, FieldKind.SILENT)),
            List.of(ChainLink.field(1), ChainLink.EXIT)),
        START,
        new FixedRandomness(0));
  }

  private Moment reachTheEastEnd() {
    walk(round, EAST, START, ONE_TILE_EAST);
    round.fieldToSpeak();
    round.fieldSpoken(new Moment(700));
    walk(round, EAST, new Moment(700), new Moment(5000));
    round.fieldToSpeak();
    round.fieldSpoken(new Moment(5000));
    return new Moment(5000);
  }

  private static List<SoundCue> walk(Round round, Angle aim, Moment from, Moment until) {
    round.startWalking(from, WalkDirection.FORWARD);
    List<SoundCue> heard = advanceInSteps(round, from.plus(FRAME), until, aim);
    round.stopWalking();
    return heard;
  }

  private static List<SoundCue> advanceInSteps(Round round, Moment from, Moment until, Angle aim) {
    List<SoundCue> heard = new ArrayList<>();
    for (Moment now = from; until.hasReached(now); now = now.plus(FRAME)) {
      heard.addAll(round.advance(now, aim));
    }
    return heard;
  }

  private static List<SoundCue> pings(List<SoundCue> heard) {
    return heard.stream().filter(cue -> cue.sound() == Sound.EXIT_PING).toList();
  }
}
