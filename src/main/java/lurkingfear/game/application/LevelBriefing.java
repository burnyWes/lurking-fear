package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.StoryLevel;
import lurkingfear.game.domain.ZombieCount;

final class LevelBriefing {

  static final String PROMPT = "Tippe auf den Bildschirm, um zu starten.";

  private static final String SHOWN_SEPARATOR = " — ";
  private static final String SPOKEN_SEPARATOR = ", ";

  private static final List<String> GESTURES =
      List.of(
          "Nach unten wischen schießt,",
          "nach rechts wischen lädt nach,",
          "nach links wischen wechselt die Waffe,",
          "nach oben wischen sagt den Status an,",
          "unten tippen pausiert.");
  private static final List<String> HOW_TO_REACH_THE_LIFT =
      List.of(
          "Der Fahrstuhl pingt alle drei Sekunden.",
          "Halte den oberen Rand gedrückt, um in Blickrichtung zu laufen.");
  private static final List<String> HOW_TO_WALK_AND_FIGHT =
      Stream.concat(
              Stream.of("Halte den oberen Rand gedrückt, um in Blickrichtung zu laufen."),
              GESTURES.stream())
          .toList();
  private static final List<String> CARRIED_OVER =
      List.of(
          "Waffen und Gesundheit hast du aus Level 1 mitgenommen.",
          "Auch der zweite Fahrstuhl pingt alle drei Sekunden.");

  private final List<String> title;
  private final List<List<String>> sentencesByParagraph;

  private LevelBriefing(List<String> title, List<List<String>> sentencesByParagraph) {
    this.title = title;
    this.sentencesByParagraph = sentencesByParagraph;
  }

  static LevelBriefing of(PlayedLevel level, Mood mood) {
    return switch (level) {
      case PlayedLevel.Tutorial tutorial -> tutorial(mood);
      case PlayedLevel.Story story -> story(story.level(), mood);
      case PlayedLevel.Arcade arcade -> arcade(mood);
      case PlayedLevel.Random random -> random(random, mood);
    };
  }

  String heading() {
    return String.join(SHOWN_SEPARATOR, title);
  }

  List<String> paragraphs() {
    return sentencesByParagraph.stream().map(sentences -> String.join(" ", sentences)).toList();
  }

  Announcement spoken() {
    return new Announcement(
        Stream.of(
                Stream.of(String.join(SPOKEN_SEPARATOR, title) + "."),
                sentencesByParagraph.stream().flatMap(List::stream),
                Stream.of(PROMPT))
            .flatMap(phrases -> phrases)
            .toList());
  }

  BriefingScreen shownAt(SpeechRate pace) {
    return new BriefingScreen(heading(), paragraphs(), PROMPT, pace);
  }

  private static LevelBriefing tutorial(Mood mood) {
    List<String> corridor =
        switch (mood) {
          case SCARY ->
              List.of(
                  "Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang.",
                  "Vor dir steht ein Zombie.",
                  "Er rührt sich nicht.",
                  "Hör genau hin, woher sein Stöhnen kommt, dreh dich mit dem Handy dorthin und"
                      + " schieß.",
                  "Fällt er, steht der nächste auf, jedes Mal ein Stück weiter hinten.",
                  "Fünf sind es insgesamt.");
          case CUTE ->
              List.of(
                  "Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang.",
                  "Vor dir steht ein Einhorn.",
                  "Es rührt sich nicht und wartet nur darauf, dich zu verknuddeln.",
                  "Hör genau hin, woher sein Schnauben kommt, dreh dich mit dem Handy dorthin und"
                      + " schieß.",
                  "Ist es versorgt, taucht das nächste auf, jedes Mal ein Stück weiter hinten.",
                  "Fünf sind es insgesamt.");
        };
    return new LevelBriefing(List.of("Tutorial", "Der Gang"), List.of(corridor, GESTURES));
  }

  private static LevelBriefing story(StoryLevel storyLevel, Mood mood) {
    return switch (storyLevel) {
      case ONE ->
          new LevelBriefing(
              List.of("Level 1", "Der 13. Stock"), List.of(levelOne(mood), HOW_TO_REACH_THE_LIFT));
      case TWO ->
          new LevelBriefing(
              List.of("Level 2", "Der 11. Stock"), List.of(levelTwo(mood), CARRIED_OVER));
    };
  }

  private static List<String> levelOne(Mood mood) {
    return switch (mood) {
      case SCARY ->
          List.of(
              "Du lebst seit Jahren in deinem Apartment im 13. Stock.",
              "Sehen kannst du nichts, aber du kennst jedes Geräusch dieses Hauses.",
              "Heute Nacht klingt es anders.",
              "Erst Sirenen in der Ferne, dann Schreie im Treppenhaus, dann Stille.",
              "Im Radio war von einem Ausbruch die Rede: Menschen, die über andere herfallen.",
              "Draußen im Flur schlurft etwas.",
              "Du musst raus aus diesem Gebäude.",
              "Das Treppenhaus ist zu gefährlich, dir bleibt nur der Fahrstuhl.");
      case CUTE ->
          List.of(
              "Du lebst seit Jahren in deinem Apartment im 13. Stock.",
              "Sehen kannst du nichts, aber du kennst jedes Geräusch dieses Hauses.",
              "Heute Nacht klingt es anders.",
              "Erst fernes Wiehern, dann Glitzerkichern im Treppenhaus, dann Stille.",
              "Im Radio hieß es, eine Herde verschmuster Einhörner sei ausgebrochen, und wer"
                  + " ihnen begegnet, wird gnadenlos verknuddelt.",
              "Draußen im Flur klappern Hufe.",
              "Du musst raus aus diesem Gebäude.",
              "Das Treppenhaus ist voller Glitzer, dir bleibt nur der Fahrstuhl.");
    };
  }

  private static List<String> levelTwo(Mood mood) {
    return switch (mood) {
      case SCARY ->
          List.of(
              "Die Fahrstuhltür schließt sich hinter dir.",
              "Du tastest nach dem untersten Knopf, Erdgeschoss, und drückst.",
              "Der Fahrstuhl ruckt an, ein paar Sekunden lang summt nur der Motor.",
              "Dann kreischt Metall auf Metall.",
              "Die Kabine schlägt hart an und bleibt stehen.",
              "Die Türen gleiten auf.",
              "Du zählst mit: 11. Stock.",
              "Hier oben liegen die Lagerräume, einer neben dem anderen, und irgendwo dazwischen"
                  + " gibt es einen zweiten Fahrstuhl.",
              "Aus der Dunkelheit kommt ein Stöhnen.",
              "Du bist nicht allein.");
      case CUTE ->
          List.of(
              "Die Fahrstuhltür schließt sich hinter dir.",
              "Du tastest nach dem untersten Knopf, Erdgeschoss, und drückst.",
              "Der Fahrstuhl ruckt an, ein paar Sekunden lang summt nur der Motor.",
              "Dann quietscht es, als hätte jemand ein Quietscheentchen in die Seilwinde"
                  + " gestopft.",
              "Die Kabine hüpft und bleibt stehen.",
              "Die Türen gleiten auf.",
              "Du zählst mit: 11. Stock.",
              "Hier oben liegen die Lagerräume, einer neben dem anderen, und irgendwo dazwischen"
                  + " gibt es einen zweiten Fahrstuhl.",
              "Aus der Dunkelheit kommt ein zufriedenes Schnauben.",
              "Du bist nicht allein.");
    };
  }

  private static LevelBriefing arcade(Mood mood) {
    List<String> hall =
        switch (mood) {
          case SCARY ->
              List.of(
                  "Keine Geschichte, kein Ausgang.",
                  "Du stehst mitten in einer Halle, und sie kommen von allen Seiten: Zombies und"
                      + " Hunde, immer mehr, immer schneller.",
                  "Halte so lange durch, wie du kannst.",
                  "Jeder Treffer zählt für den Highscore.");
          case CUTE ->
              List.of(
                  "Keine Geschichte, kein Ausgang.",
                  "Du stehst mitten auf einer Blumenwiese, und sie kommen von allen Seiten:"
                      + " Einhörner und Welpen, immer mehr, immer schneller, alle wollen kuscheln.",
                  "Halte so lange durch, wie du kannst.",
                  "Jeder Treffer zählt für den Highscore.");
        };
    return new LevelBriefing(List.of("Arcade"), List.of(hall));
  }

  private static LevelBriefing random(PlayedLevel.Random level, Mood mood) {
    List<String> floor = new ArrayList<>();
    floor.add("Der Fahrstuhl hält, wo er will.");
    floor.add("Die Türen öffnen sich auf ein Stockwerk, das du nicht kennst.");
    floor.add(
        switch (mood) {
          case SCARY ->
              "Kein Plan, keine Erinnerung, nur Gänge, Türen und Räume, die nach Staub riechen.";
          case CUTE ->
              "Kein Plan, keine Erinnerung, nur Gänge, Türen und Räume, die nach Zuckerwatte"
                  + " duften.";
        });
    floor.add("Irgendwo hier gibt es einen Fahrstuhl, der dich weiterbringt.");
    floor.add("Er piept alle drei Sekunden, folge dem Ton.");
    floor.add("Klingt er dumpf, liegen Wände zwischen dir und ihm.");
    floor.addAll(company(level, mood));
    return new LevelBriefing(
        List.of("Zufall", "Ein unbekanntes Stockwerk"), List.of(floor, HOW_TO_WALK_AND_FIGHT));
  }

  private static List<String> company(PlayedLevel.Random level, Mood mood) {
    boolean rolled = level.setup().zombies() instanceof ZombieCount.Rolled;
    int zombies = level.zombiesInAll();
    if (!rolled && zombies == 0) {
      return switch (mood) {
        case SCARY -> List.of("Es ist still.", "Zu still.", "Aber du scheinst allein zu sein.");
        case CUTE -> List.of("Kein Schnauben, kein Hufgetrappel.", "Du scheinst allein zu sein.");
      };
    }
    if (!rolled && zombies == 1) {
      return switch (mood) {
        case SCARY ->
            List.of(
                "Du bist nicht allein: 1 Zombie wartet in der Dunkelheit.",
                "Er schläft, bis er dich sieht.");
        case CUTE ->
            List.of(
                "Du bist nicht allein: 1 Einhorn döst hier herum.",
                "Es wacht auf, sobald es dich sieht.");
      };
    }
    String many = rolled ? "Unbekannt viele" : String.valueOf(zombies);
    return switch (mood) {
      case SCARY ->
          List.of(
              "Du bist nicht allein: " + many + " Zombies warten in der Dunkelheit.",
              "Sie schlafen, bis sie dich sehen.");
      case CUTE ->
          List.of(
              "Du bist nicht allein: " + many + " Einhörner dösen hier herum.",
              "Sie wachen auf, sobald sie dich sehen.");
    };
  }
}
