package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.List;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.LevelSize;
import lurkingfear.game.domain.MazeGenerator;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.RandomSetup;
import lurkingfear.game.domain.SeededRandomness;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class LevelBriefingTest {

  private static final String GESTURES =
      "Nach unten wischen schießt, nach rechts wischen lädt nach, nach links wischen wechselt"
          + " die Waffe, nach oben wischen sagt den Status an, mit zwei Fingern tippen pausiert.";
  private static final String WALKING =
      "Halte den oberen Rand gedrückt, um vorwärts zu laufen, den unteren Rand, um rückwärts zu"
          + " gehen.";
  private static final String HOW_TO_REACH_THE_LIFT =
      "Der Fahrstuhl pingt alle drei Sekunden. " + WALKING;
  private static final String CARRIED_OVER =
      "Waffen und Gesundheit hast du aus Level 1 mitgenommen. Auch der zweite Fahrstuhl pingt"
          + " alle drei Sekunden.";
  private static final String LEVEL_TWO_PASSWORD = "Passwort: ← ↑ → →";
  private static final String LEVEL_THREE_HINT =
      "Noch pingt nichts. Geh los, und du findest deinen Weg.";
  private static final String LEVEL_THREE_PASSWORD = "Passwort: ↑ → ↓ ←";

  @Test
  void the_scary_tutorial_shows_the_corridor_with_a_zombie() {
    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.SCARY, ControlScheme.TOUCH);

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
    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Tutorial(), Mood.CUTE, ControlScheme.TOUCH);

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
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
            Mood.SCARY,
            ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Level 1 — Der 13. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Du lebst seit Jahren in deinem Apartment im 13. Stock. Sehen kannst du nichts,"
                + " aber du kennst jedes Geräusch dieses Hauses. Seit drei Tagen berichtet das"
                + " Radio von einer merkwürdigen Seuche. Erst hieß es Fieber, dann Verwirrung,"
                + " dann sprach der Sprecher von Menschen, die ohne Grund aggressiv werden,"
                + " die andere anfallen und beißen. Heute Abend brach die Sendung mitten im"
                + " Satz ab, seitdem rauscht es nur noch. Der Kühlschrank brummt, der Strom"
                + " ist also noch da. Trotzdem funktioniert nichts mehr, wie es soll. Das"
                + " Telefon bleibt stumm, kein Freizeichen, und die Lampe im Flur, deren"
                + " Summen du sonst kaum bemerkst, knistert und setzt immer wieder aus. Dann"
                + " Sirenen in der Ferne, Schreie im Treppenhaus, und danach Stille. Draußen"
                + " im Flur schlurft etwas. Es bleibt vor deiner Tür stehen, atmet rasselnd"
                + " und zieht weiter. Du musst raus aus diesem Gebäude. Das Treppenhaus ist zu"
                + " gefährlich, dir bleibt nur der Fahrstuhl.",
            HOW_TO_REACH_THE_LIFT);
  }

  @Test
  void the_cute_level_one_tells_of_the_runaway_unicorns() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
            Mood.CUTE,
            ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Level 1 — Der 13. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Du lebst seit Jahren in deinem Apartment im 13. Stock. Sehen kannst du nichts,"
                + " aber du kennst jedes Geräusch dieses Hauses. Seit drei Tagen berichtet das"
                + " Radio von einem merkwürdigen Glitzerfieber. Erst hieß es Schnupfen, dann"
                + " Kicheranfälle, dann sprach der Sprecher von Menschen, die sich in"
                + " verschmuste Einhörner verwandeln und jeden gnadenlos verknuddeln, der"
                + " ihnen begegnet. Heute Abend brach die Sendung mitten im Satz ab, seitdem"
                + " dudelt nur noch eine Spieluhr. Der Kühlschrank brummt, der Strom ist also"
                + " noch da. Trotzdem funktioniert nichts mehr, wie es soll. Das Telefon"
                + " spielt nur noch ein Kinderlied, und die Lampe im Flur, deren Summen du"
                + " sonst kaum bemerkst, bimmelt wie ein Glöckchen und setzt immer wieder aus."
                + " Dann fernes Wiehern, Glitzerkichern im Treppenhaus, und danach Stille."
                + " Draußen im Flur klappern Hufe. Sie bleiben vor deiner Tür stehen, etwas"
                + " schnaubt zufrieden, dann ziehen sie weiter. Du musst raus aus diesem"
                + " Gebäude. Das Treppenhaus ist voller Glitzer, dir bleibt nur der Fahrstuhl.",
            HOW_TO_REACH_THE_LIFT);
  }

  @Test
  void the_scary_level_two_tells_of_the_stuck_lift() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
            Mood.SCARY,
            ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Level 2 — Der 11. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Die Fahrstuhltür schließt sich hinter dir. Du tastest nach dem untersten Knopf,"
                + " Erdgeschoss, und drückst. Der Fahrstuhl ruckt an, ein paar Sekunden lang"
                + " summt nur der Motor. Über deinem Kopf knistert die Kabinenlampe, mal an,"
                + " mal aus. Dann kreischt Metall auf Metall. Die Kabine schlägt hart an und"
                + " bleibt stehen. Du drückst den Notrufknopf, doch niemand meldet sich, nicht"
                + " einmal ein Rauschen. Die Türen gleiten auf. Du zählst mit: 11. Stock. Hier"
                + " oben liegen die Lagerräume, einer neben dem anderen, und irgendwo"
                + " dazwischen gibt es einen zweiten Fahrstuhl. Die Luft ist kalt und riecht"
                + " nach Staub und feuchtem Karton. Aus der Dunkelheit kommt ein Stöhnen. Du"
                + " bist nicht allein.",
            CARRIED_OVER,
            LEVEL_TWO_PASSWORD);
  }

  @Test
  void the_cute_level_two_tells_of_the_squeaking_lift() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
            Mood.CUTE,
            ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Level 2 — Der 11. Stock");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Die Fahrstuhltür schließt sich hinter dir. Du tastest nach dem untersten Knopf,"
                + " Erdgeschoss, und drückst. Der Fahrstuhl ruckt an, ein paar Sekunden lang"
                + " summt nur der Motor. Über deinem Kopf bimmelt die Kabinenlampe, mal an,"
                + " mal aus. Dann quietscht es, als hätte jemand ein Quietscheentchen in die"
                + " Seilwinde gestopft. Die Kabine hüpft und bleibt stehen. Du drückst den"
                + " Notrufknopf, doch statt einer Stimme spielt eine Spieluhr. Die Türen"
                + " gleiten auf. Du zählst mit: 11. Stock. Hier oben liegen die Lagerräume,"
                + " einer neben dem anderen, und irgendwo dazwischen gibt es einen zweiten"
                + " Fahrstuhl. Die Luft riecht nach Puderzucker und Plüsch. Aus der Dunkelheit"
                + " kommt ein zufriedenes Schnauben. Du bist nicht allein.",
            CARRIED_OVER,
            LEVEL_TWO_PASSWORD);
  }

  @Test
  void the_scary_level_three_tells_of_the_crowded_hall() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.THREE, StoryArrival.LOADED),
            Mood.SCARY,
            ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Level 3 — Das Erdgeschoss");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten. Mit einem Ruck"
                + " hält er, die Türen gleiten auf: Erdgeschoss. Nur noch durch die"
                + " Eingangshalle, dann bist du draußen. Doch die Halle klingt falsch. Unter"
                + " deinen Schuhen knirschen Scherben, es riecht nach kaltem Rauch und nach"
                + " etwas Süßlichem, über das du nicht nachdenken willst. Regen trommelt gegen"
                + " die großen Fenster. Und dazwischen stöhnt es, nicht an einer Stelle,"
                + " sondern von überall. Hier unten sind viele von ihnen.",
            LEVEL_THREE_HINT,
            LEVEL_THREE_PASSWORD);
  }

  @Test
  void the_cute_level_three_tells_of_the_crowded_hall() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.THREE, StoryArrival.LOADED),
            Mood.CUTE,
            ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Level 3 — Das Erdgeschoss");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten. Mit einem Ruck"
                + " hält er, die Türen gleiten auf: Erdgeschoss. Nur noch durch die"
                + " Eingangshalle, dann bist du draußen. Doch die Halle klingt seltsam. Unter"
                + " deinen Schuhen knistert Konfetti, es duftet nach Zuckerwatte und frisch"
                + " gemähter Wiese. Regen trommelt gegen die großen Fenster. Und dazwischen"
                + " schnaubt es zufrieden, nicht an einer Stelle, sondern von überall. Hier"
                + " unten sind viele von ihnen.",
            LEVEL_THREE_HINT,
            LEVEL_THREE_PASSWORD);
  }

  @Test
  void a_reached_level_three_carries_weapons_and_health_over_from_level_two() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.THREE, StoryArrival.REACHED),
            Mood.SCARY,
            ControlScheme.TOUCH);

    assertThat(briefing.paragraphs())
        .endsWith(
            "Waffen und Gesundheit hast du aus Level 2 mitgenommen. " + LEVEL_THREE_HINT,
            LEVEL_THREE_PASSWORD);
  }

  @Test
  void the_safe_test_points_to_the_pinging_safe_and_shows_its_password() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.SAFE_TEST, StoryArrival.LOADED),
            Mood.SCARY,
            ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Testlevel — Der Tresor");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Irgendwo in diesem Raum steht ein Tresor. Er pingt alle drei Sekunden. " + WALKING,
            "Passwort: ↓ ↓ ↑ ↑");
  }

  @Test
  void the_field_test_tells_that_places_speak_and_shows_its_password() {
    for (Mood mood : Mood.values()) {
      LevelBriefing briefing =
          LevelBriefing.of(
              new PlayedLevel.Story(StoryLevel.FIELD_TEST, StoryArrival.LOADED),
              mood,
              ControlScheme.TOUCH);

      assertThat(briefing.heading()).isEqualTo("Testlevel — Die Felder");
      assertThat(briefing.paragraphs())
          .containsExactly(
              "In diesem Gang sprechen manche Stellen zu dir. Am Anfang pingt nichts. Lauf los,"
                  + " du stößt von allein auf die erste. "
                  + WALKING,
              "Passwort: ← ← → →");
    }
  }

  @Test
  void the_obstacle_test_tells_of_the_crate_and_the_shelf_and_shows_its_password() {
    for (Mood mood : Mood.values()) {
      LevelBriefing briefing =
          LevelBriefing.of(
              new PlayedLevel.Story(StoryLevel.OBSTACLE_TEST, StoryArrival.LOADED),
              mood,
              ControlScheme.TOUCH);

      assertThat(briefing.heading()).isEqualTo("Testlevel — Die Hindernisse");
      assertThat(briefing.paragraphs())
          .containsExactly(
              "In diesem Raum stehen eine Kiste und ein Regal. Über die Kiste kannst du"
                  + " hinwegschießen, das Regal hält Kugeln auf wie eine Wand. Hinter beiden"
                  + " lauert ein Zombie. Der Fahrstuhl ist hinten links. "
                  + WALKING,
              "Passwort: ↑ ↑ ↓ ↓");
    }
  }

  @Test
  void the_dog_test_sends_you_to_the_safe_and_back_and_shows_its_password() {
    for (Mood mood : Mood.values()) {
      LevelBriefing briefing =
          LevelBriefing.of(
              new PlayedLevel.Story(StoryLevel.DOG_TEST, StoryArrival.LOADED),
              mood,
              ControlScheme.TOUCH);

      assertThat(briefing.heading()).isEqualTo("Testlevel — Der Hund");
      assertThat(briefing.paragraphs())
          .containsExactly(
              "Am Ende dieses Rundgangs steht ein Tresor. Er pingt alle drei Sekunden. Öffne ihn"
                  + " und geh zurück zum Ausgang. Halte die Ohren offen. "
                  + WALKING,
              "Passwort: → → ← ←");
    }
  }

  @Test
  void the_scary_arcade_tells_of_zombies_and_dogs() {
    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Arcade(), Mood.SCARY, ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Arcade");
    assertThat(briefing.paragraphs())
        .containsExactly(
            "Keine Geschichte, kein Ausgang. Du stehst mitten in einer Halle, und sie kommen von"
                + " allen Seiten: Zombies und Hunde, immer mehr, immer schneller. Halte so lange"
                + " durch, wie du kannst. Jeder Treffer zählt für den Highscore.");
  }

  @Test
  void the_cute_arcade_tells_of_unicorns_and_puppies() {
    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Arcade(), Mood.CUTE, ControlScheme.TOUCH);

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
        LevelBriefing.of(new PlayedLevel.Arcade(), Mood.SCARY, ControlScheme.TOUCH)
            .spoken()
            .phrases();

    assertThat(phrases)
        .containsExactly(
            "Arcade.",
            "Keine Geschichte, kein Ausgang.",
            "Du stehst mitten in einer Halle, und sie kommen von allen Seiten: Zombies und Hunde,"
                + " immer mehr, immer schneller.",
            "Halte so lange durch, wie du kannst.",
            "Jeder Treffer zählt für den Highscore.",
            LevelBriefing.promptFor(ControlScheme.TOUCH));
  }

  @Test
  void a_loaded_level_two_carries_nothing_over_from_level_one() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.LOADED),
            Mood.SCARY,
            ControlScheme.TOUCH);

    assertThat(briefing.paragraphs())
        .endsWith("Auch der zweite Fahrstuhl pingt alle drei Sekunden.", LEVEL_TWO_PASSWORD);
    assertThat(briefing.spoken().text()).doesNotContain("mitgenommen");
  }

  @Test
  void level_two_speaks_its_password_right_before_the_prompt() {
    List<String> phrases =
        LevelBriefing.of(
                new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
                Mood.SCARY,
                ControlScheme.TOUCH)
            .spoken()
            .phrases();

    assertThat(phrases)
        .endsWith(
            "Waffen und Gesundheit hast du aus Level 1 mitgenommen.",
            "Auch der zweite Fahrstuhl pingt alle drei Sekunden.",
            "Passwort: links, oben, rechts, rechts.",
            LevelBriefing.promptFor(ControlScheme.TOUCH));
  }

  @Test
  void level_one_names_no_password() {
    LevelBriefing briefing =
        LevelBriefing.of(
            new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
            Mood.SCARY,
            ControlScheme.KEYBOARD);

    assertThat(briefing.paragraphs()).noneMatch(paragraph -> paragraph.startsWith("Passwort"));
    assertThat(briefing.spoken().text()).doesNotContain("Passwort");
  }

  @Test
  void speaks_the_heading_with_a_comma_instead_of_the_dash() {
    List<String> phrases =
        LevelBriefing.of(
                new PlayedLevel.Story(StoryLevel.TWO, StoryArrival.REACHED),
                Mood.SCARY,
                ControlScheme.TOUCH)
            .spoken()
            .phrases();

    assertThat(phrases.getFirst()).isEqualTo("Level 2, Der 11. Stock.");
    assertThat(phrases).contains("Du zählst mit: 11. Stock.", "Du bist nicht allein.");
    assertThat(phrases.getLast()).isEqualTo(LevelBriefing.promptFor(ControlScheme.TOUCH));
  }

  @Test
  void speaks_exactly_what_it_shows() {
    for (Mood mood : Mood.values()) {
      LevelBriefing briefing =
          LevelBriefing.of(
              new PlayedLevel.Story(StoryLevel.ONE, StoryArrival.NEW_GAME),
              mood,
              ControlScheme.TOUCH);
      List<String> phrases = briefing.spoken().phrases();

      assertThat(String.join(" ", phrases.subList(1, phrases.size() - 1)))
          .isEqualTo(String.join(" ", briefing.paragraphs()));
    }
  }

  @Test
  void shows_its_paragraphs_with_the_prompt_at_the_given_pace() {
    LevelBriefing briefing =
        LevelBriefing.of(new PlayedLevel.Arcade(), Mood.CUTE, ControlScheme.TOUCH);

    assertThat(briefing.shownAt(new SpeechRate(150)))
        .isEqualTo(
            new BriefingScreen(
                "Arcade",
                briefing.paragraphs(),
                LevelBriefing.promptFor(ControlScheme.TOUCH),
                new SpeechRate(150)));
  }

  @Test
  void the_prompt_invites_to_tap() {
    assertThat(LevelBriefing.promptFor(ControlScheme.TOUCH))
        .isEqualTo("Tippe auf den Bildschirm, um zu starten.");
  }

  @Test
  void the_story_needs_a_story_level() {
    assertThatNullPointerException()
        .isThrownBy(() -> new PlayedLevel.Story(null, StoryArrival.NEW_GAME));
  }

  private static final String UNKNOWN_FLOOR_SCARY =
      "Der Fahrstuhl hält, wo er will. Die Türen öffnen sich auf ein Stockwerk, das du nicht"
          + " kennst. Kein Plan, keine Erinnerung, nur Gänge, Türen und Räume, die nach Staub"
          + " riechen. Irgendwo hier gibt es einen Fahrstuhl, der dich weiterbringt. Er piept alle"
          + " drei Sekunden, folge dem Ton. Klingt er dumpf, liegen Wände zwischen dir und ihm. ";
  private static final String UNKNOWN_FLOOR_CUTE =
      "Der Fahrstuhl hält, wo er will. Die Türen öffnen sich auf ein Stockwerk, das du nicht"
          + " kennst. Kein Plan, keine Erinnerung, nur Gänge, Türen und Räume, die nach"
          + " Zuckerwatte duften. Irgendwo hier gibt es einen Fahrstuhl, der dich weiterbringt. Er"
          + " piept alle drei Sekunden, folge dem Ton. Klingt er dumpf, liegen Wände zwischen dir"
          + " und ihm. ";

  @Test
  void a_random_level_is_an_unknown_floor_with_walking_and_gestures() {
    LevelBriefing briefing =
        LevelBriefing.of(randomLevel(3, new EnemyCount.Exact(3)), Mood.SCARY, ControlScheme.TOUCH);

    assertThat(briefing.heading()).isEqualTo("Zufall — Ein unbekanntes Stockwerk");
    assertThat(briefing.paragraphs())
        .containsExactly(
            UNKNOWN_FLOOR_SCARY
                + "Du bist nicht allein: 3 Zombies warten in der Dunkelheit. Sie schlafen, bis sie"
                + " dich sehen.",
            WALKING + " " + GESTURES);
  }

  @Test
  void a_random_level_counts_its_zombies_in_the_scary_mood() {
    assertThat(firstParagraph(0, new EnemyCount.Exact(0), Mood.SCARY))
        .isEqualTo(
            UNKNOWN_FLOOR_SCARY + "Es ist still. Zu still. Aber du scheinst allein zu sein.");
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), Mood.SCARY))
        .isEqualTo(
            UNKNOWN_FLOOR_SCARY
                + "Du bist nicht allein: 1 Zombie wartet in der Dunkelheit. Er schläft, bis er"
                + " dich sieht.");
    assertThat(firstParagraph(4, new EnemyCount.Rolled(), Mood.SCARY))
        .isEqualTo(
            UNKNOWN_FLOOR_SCARY
                + "Du bist nicht allein: Unbekannt viele Zombies warten in der Dunkelheit. Sie"
                + " schlafen, bis sie dich sehen.");
  }

  @Test
  void a_random_level_counts_its_unicorns_in_the_cute_mood() {
    assertThat(firstParagraph(0, new EnemyCount.Exact(0), Mood.CUTE))
        .isEqualTo(
            UNKNOWN_FLOOR_CUTE + "Kein Schnauben, kein Hufgetrappel. Du scheinst allein zu sein.");
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), Mood.CUTE))
        .isEqualTo(
            UNKNOWN_FLOOR_CUTE
                + "Du bist nicht allein: 1 Einhorn döst hier herum. Es wacht auf, sobald es dich"
                + " sieht.");
    assertThat(firstParagraph(3, new EnemyCount.Exact(3), Mood.CUTE))
        .isEqualTo(
            UNKNOWN_FLOOR_CUTE
                + "Du bist nicht allein: 3 Einhörner dösen hier herum. Sie wachen auf, sobald sie"
                + " dich sehen.");
    assertThat(firstParagraph(4, new EnemyCount.Rolled(), Mood.CUTE))
        .isEqualTo(
            UNKNOWN_FLOOR_CUTE
                + "Du bist nicht allein: Unbekannt viele Einhörner dösen hier herum. Sie wachen"
                + " auf, sobald sie dich sehen.");
  }

  @Test
  void a_random_level_names_its_dogs_after_its_zombies_in_the_scary_mood() {
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), 1, new EnemyCount.Exact(1), Mood.SCARY))
        .isEqualTo(
            UNKNOWN_FLOOR_SCARY
                + "Du bist nicht allein: 1 Zombie wartet in der Dunkelheit. Er schläft, bis er"
                + " dich sieht. Irgendwo liegt 1 Hund auf der Lauer. Er bleibt stumm, bis er"
                + " dich sieht, dann bellt er und jagt dich.");
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), 2, new EnemyCount.Exact(2), Mood.SCARY))
        .endsWith(
            "Irgendwo liegen 2 Hunde auf der Lauer. Sie bleiben stumm, bis sie dich sehen, dann"
                + " bellen sie und jagen dich.");
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), 2, new EnemyCount.Rolled(), Mood.SCARY))
        .endsWith(
            "Irgendwo liegen unbekannt viele Hunde auf der Lauer. Sie bleiben stumm, bis sie dich"
                + " sehen, dann bellen sie und jagen dich.");
  }

  @Test
  void a_random_level_names_its_puppies_in_the_cute_mood() {
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), 1, new EnemyCount.Exact(1), Mood.CUTE))
        .endsWith(
            "Irgendwo kuschelt 1 Welpe in einer Ecke. Er bleibt still, bis er dich sieht, dann"
                + " bellt er und tollt los.");
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), 2, new EnemyCount.Exact(2), Mood.CUTE))
        .endsWith(
            "Irgendwo kuscheln 2 Welpen in einer Ecke. Sie bleiben still, bis sie dich sehen,"
                + " dann bellen sie und tollen los.");
    assertThat(firstParagraph(1, new EnemyCount.Exact(1), 2, new EnemyCount.Rolled(), Mood.CUTE))
        .endsWith(
            "Irgendwo kuscheln unbekannt viele Welpen in einer Ecke. Sie bleiben still, bis sie"
                + " dich sehen, dann bellen sie und tollen los.");
  }

  @Test
  void a_random_level_with_only_dogs_is_not_silent() {
    assertThat(firstParagraph(0, new EnemyCount.Exact(0), 1, new EnemyCount.Exact(1), Mood.SCARY))
        .isEqualTo(
            UNKNOWN_FLOOR_SCARY
                + "Du bist nicht allein: Irgendwo liegt 1 Hund auf der Lauer. Er bleibt stumm,"
                + " bis er dich sieht, dann bellt er und jagt dich.");
    assertThat(firstParagraph(0, new EnemyCount.Exact(0), 2, new EnemyCount.Exact(2), Mood.CUTE))
        .isEqualTo(
            UNKNOWN_FLOOR_CUTE
                + "Du bist nicht allein: Irgendwo kuscheln 2 Welpen in einer Ecke. Sie bleiben"
                + " still, bis sie dich sehen, dann bellen sie und tollen los.");
  }

  private static String firstParagraph(
      int zombies, EnemyCount chosenZombies, int dogs, EnemyCount chosenDogs, Mood mood) {
    return LevelBriefing.of(
            randomLevel(zombies, chosenZombies, dogs, chosenDogs), mood, ControlScheme.TOUCH)
        .paragraphs()
        .getFirst();
  }

  private static String firstParagraph(int zombies, EnemyCount chosen, Mood mood) {
    return LevelBriefing.of(randomLevel(zombies, chosen), mood, ControlScheme.TOUCH)
        .paragraphs()
        .getFirst();
  }

  static PlayedLevel.Random randomLevel(int zombies, EnemyCount chosen) {
    return new PlayedLevel.Random(
        MazeGenerator.generate(LevelSize.SMALL, zombies, new SeededRandomness(1)),
        new RandomSetup(LevelSize.SMALL, chosen));
  }

  static PlayedLevel.Random randomLevel(
      int zombies, EnemyCount chosenZombies, int dogs, EnemyCount chosenDogs) {
    return new PlayedLevel.Random(
        MazeGenerator.generate(LevelSize.SMALL, zombies, dogs, new SeededRandomness(1)),
        new RandomSetup(LevelSize.SMALL, chosenZombies, chosenDogs));
  }
}
