package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import lurkingfear.game.domain.MenuEdges;
import lurkingfear.game.domain.Sound;
import lurkingfear.game.domain.SoundCue;
import lurkingfear.game.domain.Turn;
import org.junit.jupiter.api.Test;

class EdgeHintTest {

  private static final MenuEdges BOTH_SIDES = new MenuEdges(true, true);
  private static final MenuEdges ONLY_LEFT = new MenuEdges(true, false);
  private static final MenuEdges ONLY_RIGHT = new MenuEdges(false, true);
  private static final SoundCue LEFT = SoundCue.hardTo(Sound.MENU_EDGE_LEFT, Turn.LEFT);
  private static final SoundCue RIGHT = SoundCue.hardTo(Sound.MENU_EDGE_RIGHT, Turn.RIGHT);

  private final SteppingClock clock = new SteppingClock();
  private final RecordingSpeaker speaker = new RecordingSpeaker();
  private final RecordingSoundStage stage = new RecordingSoundStage();
  private final EdgeHint hint = new EdgeHint(speaker, stage, clock);

  @Test
  void sounds_left_then_right_after_the_silence_began() {
    hint.pace(BOTH_SIDES);

    assertThat(paceAt(299, BOTH_SIDES)).isEmpty();
    assertThat(paceAt(300, BOTH_SIDES)).containsExactly(LEFT);
    assertThat(paceAt(549, BOTH_SIDES)).isEmpty();
    assertThat(paceAt(550, BOTH_SIDES)).containsExactly(RIGHT);
  }

  @Test
  void repeats_every_four_seconds() {
    hint.pace(BOTH_SIDES);
    paceAt(300, BOTH_SIDES);
    paceAt(550, BOTH_SIDES);

    assertThat(paceAt(4299, BOTH_SIDES)).isEmpty();
    assertThat(paceAt(4300, BOTH_SIDES)).containsExactly(LEFT);
    assertThat(paceAt(4550, BOTH_SIDES)).containsExactly(RIGHT);
  }

  @Test
  void only_to_the_right_sounds_the_right_hint_at_once() {
    hint.pace(ONLY_RIGHT);

    assertThat(paceAt(300, ONLY_RIGHT)).containsExactly(RIGHT);
    assertThat(paceAt(600, ONLY_RIGHT)).isEmpty();
  }

  @Test
  void only_to_the_left_sounds_only_the_left_hint() {
    hint.pace(ONLY_LEFT);

    assertThat(paceAt(300, ONLY_LEFT)).containsExactly(LEFT);
    assertThat(paceAt(4000, ONLY_LEFT)).isEmpty();
  }

  @Test
  void stays_silent_while_speech_runs_and_starts_over_when_it_ends() {
    speaker.speaking(true);
    hint.pace(BOTH_SIDES);

    assertThat(paceAt(5000, BOTH_SIDES)).isEmpty();

    speaker.speaking(false);

    assertThat(paceAt(5100, BOTH_SIDES)).isEmpty();
    assertThat(paceAt(5399, BOTH_SIDES)).isEmpty();
    assertThat(paceAt(5400, BOTH_SIDES)).containsExactly(LEFT);
  }

  @Test
  void speech_drops_a_pending_right_hint() {
    hint.pace(BOTH_SIDES);
    paceAt(300, BOTH_SIDES);
    speaker.speaking(true);

    assertThat(paceAt(550, BOTH_SIDES)).isEmpty();
  }

  @Test
  void new_neighbours_start_over_and_drop_the_pending_right_hint() {
    hint.pace(BOTH_SIDES);
    paceAt(300, BOTH_SIDES);

    assertThat(paceAt(550, ONLY_LEFT)).isEmpty();
    assertThat(paceAt(849, ONLY_LEFT)).isEmpty();
    assertThat(paceAt(850, ONLY_LEFT)).containsExactly(LEFT);
  }

  @Test
  void no_neighbours_stay_silent() {
    hint.pace(BOTH_SIDES);

    assertThat(paceAt(300, MenuEdges.NONE)).isEmpty();
    assertThat(paceAt(5000, MenuEdges.NONE)).isEmpty();
  }

  private List<SoundCue> paceAt(long millis, MenuEdges edges) {
    clock.advance(millis - clock.now().millis());
    hint.pace(edges);
    return stage.takePlayed();
  }
}
