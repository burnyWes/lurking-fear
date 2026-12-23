package lurkingfear.game.infrastructure.highscore;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.CalendarDate;
import lurkingfear.game.domain.Highscore;
import lurkingfear.game.domain.Milliseconds;
import lurkingfear.game.domain.RoundEnding;
import lurkingfear.game.domain.RoundStatistics;
import org.junit.jupiter.api.Test;

class HighscoreFormatTest {

  private static final Highscore HIGHSCORE =
      new Highscore(
          new RoundStatistics(RoundEnding.PLAYER_KILLED, 23, new Milliseconds(252_000), 80, 60, 9),
          new CalendarDate(23, 12, 2026));

  @Test
  void writes_the_highscore_as_readable_text() {
    assertThat(HighscoreFormat.write(HIGHSCORE))
        .isEqualTo(
            "ending=PLAYER_KILLED;zombies=23;duration=252000;shots=80;hits=60;headshots=9;"
                + "date=2026-12-23");
  }

  @Test
  void reads_what_it_wrote() {
    assertThat(HighscoreFormat.read(HighscoreFormat.write(HIGHSCORE))).contains(HIGHSCORE);
  }

  @Test
  void rejects_invalid_text() {
    assertThat(HighscoreFormat.read("")).isEmpty();
    assertThat(HighscoreFormat.read("ending=PLAYER_KILLED;zombies=23")).isEmpty();
    assertThat(
            HighscoreFormat.read(
                "ending=EATEN;zombies=23;duration=252000;shots=80;hits=60;headshots=9;"
                    + "date=2026-12-23"))
        .isEmpty();
    assertThat(
            HighscoreFormat.read(
                "ending=PLAYER_KILLED;zombies=viele;duration=252000;shots=80;hits=60;"
                    + "headshots=9;date=2026-12-23"))
        .isEmpty();
    assertThat(
            HighscoreFormat.read(
                "ending=PLAYER_KILLED;zombies=-1;duration=252000;shots=80;hits=60;headshots=9;"
                    + "date=2026-12-23"))
        .isEmpty();
    assertThat(
            HighscoreFormat.read(
                "ending=PLAYER_KILLED;zombies=23;duration=-5;shots=80;hits=60;headshots=9;"
                    + "date=2026-12-23"))
        .isEmpty();
    assertThat(
            HighscoreFormat.read(
                "ending=PLAYER_KILLED;zombies=23;duration=252000;shots=80;hits=60;headshots=9;"
                    + "date=2026-13-23"))
        .isEmpty();
    assertThat(
            HighscoreFormat.read(
                "ending=PLAYER_KILLED;zombies=23;duration=252000;shots=80;hits=60;headshots=9;"
                    + "date=gestern"))
        .isEmpty();
  }
}
