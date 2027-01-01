package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.BriefingScreen;
import lurkingfear.game.domain.EnemyCount;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.SpeechRate;
import lurkingfear.game.domain.StoryLevel;
import lurkingfear.game.domain.StoryPassword;

final class LevelBriefing {

  private static final String NOT_ALONE = "Du bist nicht allein: ";

  private static final String SHOWN_SEPARATOR = " — ";
  private static final String SPOKEN_SEPARATOR = ", ";

  private static final String SECOND_LIFT = "Auch der zweite Fahrstuhl pingt alle drei Sekunden.";
  private static final List<String> NOTHING_PINGS_YET =
      List.of("Noch pingt nichts.", "Geh los, und du findest deinen Weg.");

  private final List<String> title;
  private final List<List<String>> sentencesByParagraph;
  private final Optional<StoryPassword> password;
  private final String prompt;

  private LevelBriefing(
      List<String> title, List<List<String>> sentencesByParagraph, ControlScheme controls) {
    this(title, sentencesByParagraph, Optional.empty(), controls);
  }

  private LevelBriefing(
      List<String> title,
      List<List<String>> sentencesByParagraph,
      Optional<StoryPassword> password,
      ControlScheme controls) {
    this.title = title;
    this.sentencesByParagraph = sentencesByParagraph;
    this.password = password;
    this.prompt = promptFor(controls);
  }

  static LevelBriefing of(PlayedLevel level, Mood mood, ControlScheme controls) {
    return switch (level) {
      case PlayedLevel.Tutorial tutorial -> tutorial(mood, controls);
      case PlayedLevel.Story story -> story(story, mood, controls);
      case PlayedLevel.Arcade arcade -> arcade(mood, controls);
      case PlayedLevel.Random random -> random(random, mood, controls);
    };
  }

  static String promptFor(ControlScheme controls) {
    return controls.either(
        "Tippe auf den Bildschirm, um zu starten.", "Drücke Enter, um zu starten.");
  }

  String heading() {
    return String.join(SHOWN_SEPARATOR, title);
  }

  List<String> paragraphs() {
    return Stream.concat(
            sentencesByParagraph.stream().map(sentences -> String.join(" ", sentences)),
            password.map(SpokenStory::shownPasswordOf).stream())
        .toList();
  }

  Announcement spoken() {
    return new Announcement(
        Stream.of(
                Stream.of(String.join(SPOKEN_SEPARATOR, title) + "."),
                sentencesByParagraph.stream().flatMap(List::stream),
                password.map(SpokenStory::passwordOf).stream(),
                Stream.of(prompt))
            .flatMap(phrases -> phrases)
            .toList());
  }

  BriefingScreen shownAt(SpeechRate pace) {
    return new BriefingScreen(heading(), paragraphs(), prompt, pace);
  }

  private static LevelBriefing tutorial(Mood mood, ControlScheme controls) {
    String turnThere =
        controls.either(
            "dreh dich mit dem Handy dorthin", "dreh dich mit Pfeil links und rechts dorthin");
    List<String> corridor =
        switch (mood) {
          case SCARY ->
              List.of(
                  "Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang.",
                  "Vor dir steht ein Zombie.",
                  "Er rührt sich nicht.",
                  "Hör genau hin, woher sein Stöhnen kommt, " + turnThere + " und schieß.",
                  "Fällt er, steht der nächste auf, jedes Mal ein Stück weiter hinten.",
                  "Fünf sind es insgesamt.");
          case CUTE ->
              List.of(
                  "Bevor du dich hinauswagst, übst du hier, in einem langen, leeren Gang.",
                  "Vor dir steht ein Einhorn.",
                  "Es rührt sich nicht und wartet nur darauf, dich zu verknuddeln.",
                  "Hör genau hin, woher sein Schnauben kommt, " + turnThere + " und schieß.",
                  "Ist es versorgt, taucht das nächste auf, jedes Mal ein Stück weiter hinten.",
                  "Fünf sind es insgesamt.");
        };
    return new LevelBriefing(
        List.of("Tutorial", "Der Gang"),
        List.of(corridor, SpokenControls.fighting(controls)),
        controls);
  }

  private static LevelBriefing story(PlayedLevel.Story story, Mood mood, ControlScheme controls) {
    StoryLevel storyLevel = story.level();
    List<List<String>> paragraphs =
        switch (storyLevel) {
          case ONE -> List.of(levelOne(mood), howToReachTheLift(controls));
          case TWO -> List.of(levelTwo(mood), carriedOver(story, List.of(SECOND_LIFT)));
          case THREE -> List.of(levelThree(mood), carriedOver(story, NOTHING_PINGS_YET));
          case SAFE_TEST -> List.of(howToFindTheSafe(controls));
          case FIELD_TEST -> List.of(howToFindTheFields(controls));
          case OBSTACLE_TEST -> List.of(howToPassTheObstacles(controls));
          case DOG_TEST -> List.of(howToMeetTheDog(controls));
        };
    return new LevelBriefing(
        List.of(storyLevel.title(), subtitleOf(storyLevel)),
        paragraphs,
        storyLevel.password(),
        controls);
  }

  private static String subtitleOf(StoryLevel storyLevel) {
    return switch (storyLevel) {
      case ONE -> "Der 13. Stock";
      case TWO -> "Der 11. Stock";
      case THREE -> "Das Erdgeschoss";
      case SAFE_TEST -> "Der Tresor";
      case FIELD_TEST -> "Die Felder";
      case OBSTACLE_TEST -> "Die Hindernisse";
      case DOG_TEST -> "Der Hund";
    };
  }

  private static List<String> howToFindTheSafe(ControlScheme controls) {
    return Stream.concat(
            Stream.of("Irgendwo in diesem Raum steht ein Tresor.", "Er pingt alle drei Sekunden."),
            SpokenControls.walking(controls).stream())
        .toList();
  }

  private static List<String> howToFindTheFields(ControlScheme controls) {
    return Stream.concat(
            Stream.of(
                "In diesem Gang sprechen manche Stellen zu dir.",
                "Am Anfang pingt nichts.",
                "Lauf los, du stößt von allein auf die erste."),
            SpokenControls.walking(controls).stream())
        .toList();
  }

  private static List<String> howToPassTheObstacles(ControlScheme controls) {
    return Stream.concat(
            Stream.of(
                "In diesem Raum stehen eine Kiste und ein Regal.",
                "Über die Kiste kannst du hinwegschießen, das Regal hält Kugeln auf wie eine Wand.",
                "Hinter beiden lauert ein Zombie.",
                "Der Fahrstuhl ist hinten links."),
            SpokenControls.walking(controls).stream())
        .toList();
  }

  private static List<String> howToMeetTheDog(ControlScheme controls) {
    return Stream.concat(
            Stream.of(
                "Am Ende dieses Rundgangs steht ein Tresor.",
                "Er pingt alle drei Sekunden.",
                "Öffne ihn und geh zurück zum Ausgang.",
                "Halte die Ohren offen."),
            SpokenControls.walking(controls).stream())
        .toList();
  }

  private static List<String> carriedOver(PlayedLevel.Story story, List<String> followedBy) {
    if (story.arrival() != StoryArrival.REACHED) {
      return followedBy;
    }
    return Stream.concat(
            previousOf(story.level()).map(LevelBriefing::carriedOverFrom).stream(),
            followedBy.stream())
        .toList();
  }

  private static Optional<StoryLevel> previousOf(StoryLevel level) {
    return Arrays.stream(StoryLevel.values())
        .filter(earlier -> earlier.next().equals(Optional.of(level)))
        .findFirst();
  }

  private static String carriedOverFrom(StoryLevel previous) {
    return "Waffen und Gesundheit hast du aus " + previous.title() + " mitgenommen.";
  }

  private static List<String> howToReachTheLift(ControlScheme controls) {
    return Stream.concat(
            Stream.of("Der Fahrstuhl pingt alle drei Sekunden."),
            SpokenControls.walking(controls).stream())
        .toList();
  }

  private static List<String> howToWalkAndFight(ControlScheme controls) {
    return Stream.concat(
            SpokenControls.walking(controls).stream(), SpokenControls.fighting(controls).stream())
        .toList();
  }

  private static List<String> levelOne(Mood mood) {
    return switch (mood) {
      case SCARY ->
          List.of(
              "Du lebst seit Jahren in deinem Apartment im 13. Stock.",
              "Sehen kannst du nichts, aber du kennst jedes Geräusch dieses Hauses.",
              "Seit drei Tagen berichtet das Radio von einer merkwürdigen Seuche.",
              "Erst hieß es Fieber, dann Verwirrung, dann sprach der Sprecher von Menschen, die"
                  + " ohne Grund aggressiv werden, die andere anfallen und beißen.",
              "Heute Abend brach die Sendung mitten im Satz ab, seitdem rauscht es nur noch.",
              "Der Kühlschrank brummt, der Strom ist also noch da.",
              "Trotzdem funktioniert nichts mehr, wie es soll.",
              "Das Telefon bleibt stumm, kein Freizeichen, und die Lampe im Flur, deren Summen"
                  + " du sonst kaum bemerkst, knistert und setzt immer wieder aus.",
              "Dann Sirenen in der Ferne, Schreie im Treppenhaus, und danach Stille.",
              "Draußen im Flur schlurft etwas.",
              "Es bleibt vor deiner Tür stehen, atmet rasselnd und zieht weiter.",
              "Du musst raus aus diesem Gebäude.",
              "Das Treppenhaus ist zu gefährlich, dir bleibt nur der Fahrstuhl.");
      case CUTE ->
          List.of(
              "Du lebst seit Jahren in deinem Apartment im 13. Stock.",
              "Sehen kannst du nichts, aber du kennst jedes Geräusch dieses Hauses.",
              "Seit drei Tagen berichtet das Radio von einem merkwürdigen Glitzerfieber.",
              "Erst hieß es Schnupfen, dann Kicheranfälle, dann sprach der Sprecher von"
                  + " Menschen, die sich in verschmuste Einhörner verwandeln und jeden"
                  + " gnadenlos verknuddeln, der ihnen begegnet.",
              "Heute Abend brach die Sendung mitten im Satz ab, seitdem dudelt nur noch eine"
                  + " Spieluhr.",
              "Der Kühlschrank brummt, der Strom ist also noch da.",
              "Trotzdem funktioniert nichts mehr, wie es soll.",
              "Das Telefon spielt nur noch ein Kinderlied, und die Lampe im Flur, deren Summen"
                  + " du sonst kaum bemerkst, bimmelt wie ein Glöckchen und setzt immer wieder"
                  + " aus.",
              "Dann fernes Wiehern, Glitzerkichern im Treppenhaus, und danach Stille.",
              "Draußen im Flur klappern Hufe.",
              "Sie bleiben vor deiner Tür stehen, etwas schnaubt zufrieden, dann ziehen sie"
                  + " weiter.",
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
              "Über deinem Kopf knistert die Kabinenlampe, mal an, mal aus.",
              "Dann kreischt Metall auf Metall.",
              "Die Kabine schlägt hart an und bleibt stehen.",
              "Du drückst den Notrufknopf, doch niemand meldet sich, nicht einmal ein Rauschen.",
              "Die Türen gleiten auf.",
              "Du zählst mit: 11. Stock.",
              "Hier oben liegen die Lagerräume, einer neben dem anderen, und irgendwo"
                  + " dazwischen gibt es einen zweiten Fahrstuhl.",
              "Die Luft ist kalt und riecht nach Staub und feuchtem Karton.",
              "Aus der Dunkelheit kommt ein Stöhnen.",
              "Du bist nicht allein.");
      case CUTE ->
          List.of(
              "Die Fahrstuhltür schließt sich hinter dir.",
              "Du tastest nach dem untersten Knopf, Erdgeschoss, und drückst.",
              "Der Fahrstuhl ruckt an, ein paar Sekunden lang summt nur der Motor.",
              "Über deinem Kopf bimmelt die Kabinenlampe, mal an, mal aus.",
              "Dann quietscht es, als hätte jemand ein Quietscheentchen in die Seilwinde"
                  + " gestopft.",
              "Die Kabine hüpft und bleibt stehen.",
              "Du drückst den Notrufknopf, doch statt einer Stimme spielt eine Spieluhr.",
              "Die Türen gleiten auf.",
              "Du zählst mit: 11. Stock.",
              "Hier oben liegen die Lagerräume, einer neben dem anderen, und irgendwo"
                  + " dazwischen gibt es einen zweiten Fahrstuhl.",
              "Die Luft riecht nach Puderzucker und Plüsch.",
              "Aus der Dunkelheit kommt ein zufriedenes Schnauben.",
              "Du bist nicht allein.");
    };
  }

  private static List<String> levelThree(Mood mood) {
    return switch (mood) {
      case SCARY ->
          List.of(
              "Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten.",
              "Mit einem Ruck hält er, die Türen gleiten auf: Erdgeschoss.",
              "Nur noch durch die Eingangshalle, dann bist du draußen.",
              "Doch die Halle klingt falsch.",
              "Unter deinen Schuhen knirschen Scherben, es riecht nach kaltem Rauch und nach"
                  + " etwas Süßlichem, über das du nicht nachdenken willst.",
              "Regen trommelt gegen die großen Fenster.",
              "Und dazwischen stöhnt es, nicht an einer Stelle, sondern von überall.",
              "Hier unten sind viele von ihnen.");
      case CUTE ->
          List.of(
              "Der zweite Fahrstuhl trägt dich ohne Zwischenfall nach unten.",
              "Mit einem Ruck hält er, die Türen gleiten auf: Erdgeschoss.",
              "Nur noch durch die Eingangshalle, dann bist du draußen.",
              "Doch die Halle klingt seltsam.",
              "Unter deinen Schuhen knistert Konfetti, es duftet nach Zuckerwatte und frisch"
                  + " gemähter Wiese.",
              "Regen trommelt gegen die großen Fenster.",
              "Und dazwischen schnaubt es zufrieden, nicht an einer Stelle, sondern von"
                  + " überall.",
              "Hier unten sind viele von ihnen.");
    };
  }

  private static LevelBriefing arcade(Mood mood, ControlScheme controls) {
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
    return new LevelBriefing(List.of("Arcade"), List.of(hall), controls);
  }

  private static LevelBriefing random(PlayedLevel.Random level, Mood mood, ControlScheme controls) {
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
        List.of("Zufall", "Ein unbekanntes Stockwerk"),
        List.of(floor, howToWalkAndFight(controls)),
        controls);
  }

  private static List<String> company(PlayedLevel.Random level, Mood mood) {
    boolean zombiesRolled = level.setup().zombies() instanceof EnemyCount.Rolled;
    boolean dogsRolled = level.setup().dogs() instanceof EnemyCount.Rolled;
    int zombies = level.zombiesInAll();
    int dogs = level.dogsInAll();
    boolean noZombies = !zombiesRolled && zombies == 0;
    boolean noDogs = !dogsRolled && dogs == 0;
    if (noZombies && noDogs) {
      return switch (mood) {
        case SCARY -> List.of("Es ist still.", "Zu still.", "Aber du scheinst allein zu sein.");
        case CUTE -> List.of("Kein Schnauben, kein Hufgetrappel.", "Du scheinst allein zu sein.");
      };
    }
    List<String> company = new ArrayList<>();
    if (!noZombies) {
      company.addAll(zombieCompany(zombiesRolled, zombies, mood));
    }
    if (!noDogs) {
      List<String> dogCompany = dogCompany(dogsRolled, dogs, mood);
      if (noZombies) {
        company.add(NOT_ALONE + dogCompany.getFirst());
        company.addAll(dogCompany.subList(1, dogCompany.size()));
      } else {
        company.addAll(dogCompany);
      }
    }
    return company;
  }

  private static List<String> zombieCompany(boolean rolled, int zombies, Mood mood) {
    if (!rolled && zombies == 1) {
      return switch (mood) {
        case SCARY ->
            List.of(
                NOT_ALONE + "1 Zombie wartet in der Dunkelheit.", "Er schläft, bis er dich sieht.");
        case CUTE ->
            List.of(
                NOT_ALONE + "1 Einhorn döst hier herum.", "Es wacht auf, sobald es dich sieht.");
      };
    }
    String many = rolled ? "Unbekannt viele" : String.valueOf(zombies);
    return switch (mood) {
      case SCARY ->
          List.of(
              NOT_ALONE + many + " Zombies warten in der Dunkelheit.",
              "Sie schlafen, bis sie dich sehen.");
      case CUTE ->
          List.of(
              NOT_ALONE + many + " Einhörner dösen hier herum.",
              "Sie wachen auf, sobald sie dich sehen.");
    };
  }

  private static List<String> dogCompany(boolean rolled, int dogs, Mood mood) {
    if (!rolled && dogs == 1) {
      return switch (mood) {
        case SCARY ->
            List.of(
                "Irgendwo liegt 1 Hund auf der Lauer.",
                "Er bleibt stumm, bis er dich sieht, dann bellt er und jagt dich.");
        case CUTE ->
            List.of(
                "Irgendwo kuschelt 1 Welpe in einer Ecke.",
                "Er bleibt still, bis er dich sieht, dann bellt er und tollt los.");
      };
    }
    String many = rolled ? "unbekannt viele" : String.valueOf(dogs);
    return switch (mood) {
      case SCARY ->
          List.of(
              "Irgendwo liegen " + many + " Hunde auf der Lauer.",
              "Sie bleiben stumm, bis sie dich sehen, dann bellen sie und jagen dich.");
      case CUTE ->
          List.of(
              "Irgendwo kuscheln " + many + " Welpen in einer Ecke.",
              "Sie bleiben still, bis sie dich sehen, dann bellen sie und tollen los.");
    };
  }
}
