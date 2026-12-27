package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.Level;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class LevelBriefingTest {

  private static final String GESTURES =
      "Nach unten wischen schießt, nach rechts wischen lädt nach, nach links wischen wechselt"
          + " die Waffe, nach oben wischen sagt den Status an, unten tippen pausiert.";
  private static final String HOW_TO_REACH_THE_LIFT =
      "Der Fahrstuhl pingt alle drei Sekunden. Halte den oberen Rand gedrückt, um in"
          + " Blickrichtung zu laufen.";
  private static final String CARRIED_OVER =
      "Waffen und Gesundheit hast du aus Level 1 mitgenommen. Auch der zweite Fahrstuhl pingt"
          + " alle drei Sekunden.";

  @Test
  void the_scary_tutorial_shows_the_corridor_with_a_zombie() {
    LevelBriefing briefing = LevelBriefing.of(Level.TUTORIAL, Optional.empty(), Mood.SCARY);

    assertThat(briefing.heading()).isEqualTo("Tutorial — Der Gang");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang. Vor dir steht"
                + " ein Zombie. Er rührt sich nicht. Hör genau hin, woher sein Stöhnen kommt, dreh"
                + " dich mit dem Handy dorthin und schieß. Fällt er, steht der nächste auf, jedes"
                + " Mal ein Stück weiter hinten. Fünf sind es insgesamt.",
            GESTURES);
  }

  @Test
  void the_cute_tutorial_shows_the_corridor_with_a_unicorn() {
    LevelBriefing briefing = LevelBriefing.of(Level.TUTORIAL, Optional.empty(), Mood.CUTE);

    assertThat(briefing.heading()).isEqualTo("Tutorial — Der Gang");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang. Vor dir steht"
                + " ein Einhorn. Es rührt sich nicht und wartet nur darauf, dich zu verknuddeln."
                + " Hör genau hin, woher sein Schnauben kommt, dreh dich mit dem Handy dorthin und"
                + " schieß. Ist es versorgt, taucht das nächste auf, jedes Mal ein Stück weiter"
                + " hinten. Fünf sind es insgesamt.",
            GESTURES);
  }

  @Test
  void the_scary_level_one_tells_of_the_outbreak() {
    LevelBriefing briefing = LevelBriefing.of(Level.STORY, Optional.of(StoryLevel.ONE), Mood.SCARY);

    assertThat(briefing.heading()).isEqualTo("Level 1 — Der 13. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Du lebst seit Jahren in deinem Apartment im 13. Stock. Sehen kannst du nichts, aber"
                + " du kennst jedes Geräusch dieses Hauses. Heute Nacht klingt es anders. Erst"
                + " Sirenen in der Ferne, dann Schreie im Treppenhaus, dann Stille. Im Radio war"
                + " von einem Ausbruch die Rede: Menschen, die über andere herfallen. Draußen im"
                + " Flur schlurft etwas. Du musst raus aus diesem Gebäude. Das Treppenhaus ist zu"
                + " gefährlich, dir bleibt nur der Fahrstuhl.",
            HOW_TO_REACH_THE_LIFT);
  }

  @Test
  void the_cute_level_one_tells_of_the_runaway_unicorns() {
    LevelBriefing briefing = LevelBriefing.of(Level.STORY, Optional.of(StoryLevel.ONE), Mood.CUTE);

    assertThat(briefing.heading()).isEqualTo("Level 1 — Der 13. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Du lebst seit Jahren in deinem Apartment im 13. Stock. Sehen kannst du nichts, aber"
                + " du kennst jedes Geräusch dieses Hauses. Heute Nacht klingt es anders. Erst"
                + " fernes Wiehern, dann Glitzerkichern im Treppenhaus, dann Stille. Im Radio"
                + " hieß es, eine Herde verschmuster Einhörner sei ausgebrochen, und wer ihnen"
                + " begegnet, wird gnadenlos verknuddelt. Draußen im Flur klappern Hufe. Du musst"
                + " raus aus diesem Gebäude. Das Treppenhaus ist voller Glitzer, dir bleibt nur"
                + " der Fahrstuhl.",
            HOW_TO_REACH_THE_LIFT);
  }

  @Test
  void the_scary_level_two_tells_of_the_stuck_lift() {
    LevelBriefing briefing = LevelBriefing.of(Level.STORY, Optional.of(StoryLevel.TWO), Mood.SCARY);

    assertThat(briefing.heading()).isEqualTo("Level 2 — Der 11. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Die Fahrstuhltür schließt sich hinter dir. Du tastest nach dem untersten Knopf,"
                + " Erdgeschoss, und drückst. Der Fahrstuhl ruckt an, ein paar Sekunden lang"
                + " summt nur der Motor. Dann kreischt Metall auf Metall. Die Kabine schlägt hart"
                + " an und bleibt stehen. Die Türen gleiten auf. Du zählst mit: 11. Stock. Hier"
                + " oben liegen die Lagerräume, einer neben dem anderen, und irgendwo dazwischen"
                + " gibt es einen zweiten Fahrstuhl. Aus der Dunkelheit kommt ein Stöhnen. Du"
                + " bist nicht allein.",
            CARRIED_OVER);
  }

  @Test
  void the_cute_level_two_tells_of_the_squeaking_lift() {
    LevelBriefing briefing = LevelBriefing.of(Level.STORY, Optional.of(StoryLevel.TWO), Mood.CUTE);

    assertThat(briefing.heading()).isEqualTo("Level 2 — Der 11. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Die Fahrstuhltür schließt sich hinter dir. Du tastest nach dem untersten Knopf,"
                + " Erdgeschoss, und drückst. Der Fahrstuhl ruckt an, ein paar Sekunden lang"
                + " summt nur der Motor. Dann quietscht es, als hätte jemand ein"
                + " Quietscheentchen in die Seilwinde gestopft. Die Kabine hüpft und bleibt"
                + " stehen. Die Türen gleiten auf. Du zählst mit: 11. Stock. Hier oben liegen"
                + " die Lagerräume, einer neben dem anderen, und irgendwo dazwischen gibt es"
                + " einen zweiten Fahrstuhl. Aus der Dunkelheit kommt ein zufriedenes Schnauben."
                + " Du bist nicht allein.",
            CARRIED_OVER);
  }

  @Test
  void the_scary_arcade_tells_of_zombies_and_dogs() {
    LevelBriefing briefing = LevelBriefing.of(Level.ARCADE, Optional.empty(), Mood.SCARY);

    assertThat(briefing.heading()).isEqualTo("Arcade");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Keine Geschichte, kein Ausgang. Du stehst mitten in einer Halle, und sie kommen von"
                + " allen Seiten: Zombies und Hunde, immer mehr, immer schneller. Halte so lange"
                + " durch, wie du kannst. Jeder Treffer zählt für den Highscore.");
  }

  @Test
  void the_cute_arcade_tells_of_unicorns_and_puppies() {
    LevelBriefing briefing = LevelBriefing.of(Level.ARCADE, Optional.empty(), Mood.CUTE);

    assertThat(briefing.heading()).isEqualTo("Arcade");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Keine Geschichte, kein Ausgang. Du stehst mitten auf einer Blumenwiese, und sie"
                + " kommen von allen Seiten: Einhörner und Welpen, immer mehr, immer schneller,"
                + " alle wollen kuscheln. Halte so lange durch, wie du kannst. Jeder Treffer"
                + " zählt für den Highscore.");
  }

  @Test
  void speaks_heading_sentences_and_prompt_as_separate_phrases() {
    List<String> phrases =
        LevelBriefing.of(Level.ARCADE, Optional.empty(), Mood.SCARY).spoken().phrases();

    assertThat(phrases)
        .containsExactly(
            "Arcade.",
            "Keine Geschichte, kein Ausgang.",
            "Du stehst mitten in einer Halle, und sie kommen von allen Seiten: Zombies und Hunde,"
                + " immer mehr, immer schneller.",
            "Halte so lange durch, wie du kannst.",
            "Jeder Treffer zählt für den Highscore.",
            LevelBriefing.PROMPT);
  }

  @Test
  void speaks_the_heading_with_a_comma_instead_of_the_dash() {
    List<String> phrases =
        LevelBriefing.of(Level.STORY, Optional.of(StoryLevel.TWO), Mood.SCARY).spoken().phrases();

    assertThat(phrases.getFirst()).isEqualTo("Level 2, Der 11. Stock.");
    assertThat(phrases).contains("Du zählst mit: 11. Stock.", "Du bist nicht allein.");
    assertThat(phrases.getLast()).isEqualTo(LevelBriefing.PROMPT);
  }

  @Test
  void speaks_exactly_what_it_shows() {
    for (Mood mood : Mood.values()) {
      LevelBriefing briefing = LevelBriefing.of(Level.STORY, Optional.of(StoryLevel.ONE), mood);
      List<String> phrases = briefing.spoken().phrases();

      assertThat(String.join(" ", phrases.subList(1, phrases.size() - 1)))
          .isEqualTo(String.join(" ", briefing.paragraphs()));
    }
  }

  @Test
  void shows_its_paragraphs_with_the_prompt_at_the_given_pace() {
    LevelBriefing briefing = LevelBriefing.of(Level.ARCADE, Optional.empty(), Mood.CUTE);

    assertThat(briefing.shownAt(new SpeechRate(150)))
        .isEqualTo(
            new BriefingScreen(
                "Arcade", briefing.paragraphs(), LevelBriefing.PROMPT, new SpeechRate(150)));
  }

  @Test
  void the_prompt_invites_to_tap() {
    assertThat(LevelBriefing.PROMPT).isEqualTo("Tippe auf den Bildschirm, um zu starten.");
  }

  @Test
  void the_story_needs_a_story_level() {
    assertThatIllegalArgumentException()
        .isThrownBy(() -> LevelBriefing.of(Level.STORY, Optional.empty(), Mood.SCARY));
  }
}
