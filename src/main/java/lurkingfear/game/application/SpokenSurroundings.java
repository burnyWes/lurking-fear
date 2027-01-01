package lurkingfear.game.application;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.Announcement;
import lurkingfear.game.domain.Barrier;
import lurkingfear.game.domain.CompassDirection;
import lurkingfear.game.domain.DirectionStyle;
import lurkingfear.game.domain.Distance;
import lurkingfear.game.domain.Obstruction;
import lurkingfear.game.domain.Place;
import lurkingfear.game.domain.RoomSize;
import lurkingfear.game.domain.Surroundings;
import lurkingfear.game.domain.TargetReading;
import lurkingfear.game.domain.WallReading;

final class SpokenSurroundings {

  private static final double MAIN_SECTOR_DEGREES = 90;

  private SpokenSurroundings() {}

  static Announcement of(Surroundings surroundings, Angle facing, DirectionStyle style) {
    Namer namer = new Namer(facing, style);
    Announcement spoken =
        new Announcement("Du schaust nach " + compassNameOf(surroundings.facing()) + ".");
    for (String sentence : obstructionsOf(surroundings.walls(), namer)) {
      spoken = spoken.then(sentence);
    }
    spoken = placeOf(surroundings.place(), namer).map(spoken::then).orElse(spoken);
    spoken =
        surroundings
            .goal()
            .map(goal -> targetOf("Ziel", goal, namer))
            .map(spoken::then)
            .orElse(spoken);
    spoken =
        surroundings
            .exit()
            .map(exit -> targetOf("Ausgang", exit, namer))
            .map(spoken::then)
            .orElse(spoken);
    if (surroundings.standingInFindArea()) {
      spoken = spoken.then("Hier liegt noch etwas.");
    }
    return findAreasOf(surroundings.findAreas(), namer).map(spoken::then).orElse(spoken);
  }

  private static Optional<String> findAreasOf(List<TargetReading> areas, Namer namer) {
    if (areas.isEmpty()) {
      return Optional.empty();
    }
    if (areas.size() == 1) {
      return Optional.of(targetOf("Fundbereich", areas.getFirst(), namer).text());
    }
    List<String> readings =
        areas.stream()
            .map(area ->
                namer.sectorNameOf(area.bearing())
                    + " "
                    + Math.round(area.distance().meters())
                    + " Meter")
            .toList();
    return Optional.of("Fundbereiche " + String.join(", ", readings) + ".");
  }

  private static List<String> obstructionsOf(List<WallReading> walls, Namer namer) {
    List<String> sentences = new ArrayList<>();
    List<WallReading> wallsAndUnknown =
        walls.stream().filter(wall -> blockedBy(wall, Barrier.WALL)).toList();
    if (!wallsAndUnknown.isEmpty()) {
      sentences.add("Wand " + readingsOf(wallsAndUnknown, namer) + ".");
    }
    for (Barrier obstacle : List.of(Barrier.SMALL, Barrier.MEDIUM)) {
      List<WallReading> blocked =
          walls.stream()
              .filter(wall ->
                  wall.obstruction().map(Obstruction::barrier).equals(Optional.of(obstacle)))
              .toList();
      if (blocked.size() == 1) {
        WallReading only = blocked.getFirst();
        sentences.add(
            obstacleNameOf(obstacle)
                + " "
                + namer.sectorNameOf(only.direction())
                + ", "
                + meters(only.obstruction().orElseThrow().distance())
                + " Meter.");
      } else if (!blocked.isEmpty()) {
        sentences.add(obstacleNameOf(obstacle) + " " + readingsOf(blocked, namer) + ".");
      }
    }
    return sentences;
  }

  private static boolean blockedBy(WallReading wall, Barrier barrier) {
    return wall.obstruction().map(Obstruction::barrier).orElse(barrier) == barrier;
  }

  private static String obstacleNameOf(Barrier obstacle) {
    return switch (obstacle) {
      case SMALL -> "Niedriges Hindernis";
      case MEDIUM -> "Hohes Hindernis";
      case WALL -> "Wand";
    };
  }

  private static String readingsOf(List<WallReading> walls, Namer namer) {
    List<String> readings = new ArrayList<>();
    boolean unitSaid = false;
    for (WallReading wall : walls) {
      String name = namer.sectorNameOf(wall.direction());
      if (wall.distance().isEmpty()) {
        readings.add(name + " unbekannt");
      } else {
        String number = meters(wall.distance().get());
        readings.add(name + " " + number + (unitSaid ? "" : " Meter"));
        unitSaid = true;
      }
    }
    return String.join(", ", readings);
  }

  private static Optional<Announcement> placeOf(Place place, Namer namer) {
    return switch (place) {
      case Place.Room room -> Optional.of(roomOf(room, namer));
      case Place.Passage passage ->
          passage.continuations().isEmpty()
              ? Optional.empty()
              : Optional.of(
                  new Announcement(
                      "Gang nach " + listed(namer.mainNamesOf(passage.continuations())) + "."));
    };
  }

  private static Announcement roomOf(Place.Room room, Namer namer) {
    Announcement size =
        new Announcement(
            room.size().map(SpokenSurroundings::sizeOf).orElse("Raumgröße noch unbekannt."));
    if (room.passages().isEmpty()) {
      return size;
    }
    List<String> names = namer.mainNamesOf(room.passages());
    String passages = names.size() == 1 ? "Gang nach " : "Gänge nach ";
    return size.then(passages + listed(names) + ".");
  }

  private static String sizeOf(RoomSize size) {
    return "Raum " + size.widthMeters() + " mal " + size.depthMeters() + " Meter.";
  }

  private static Announcement targetOf(String name, TargetReading target, Namer namer) {
    return new Announcement(
        name
            + " "
            + namer.sectorNameOf(target.bearing())
            + ", "
            + Math.round(target.distance().meters())
            + " Meter.");
  }

  private static String meters(Distance distance) {
    double meters = distance.meters();
    long whole = Math.round(meters);
    if (Math.abs(meters - whole) < 1e-9) {
      return String.valueOf(whole);
    }
    return String.valueOf(meters).replace('.', ',');
  }

  private static String listed(List<String> names) {
    if (names.size() == 1) {
      return names.getFirst();
    }
    return String.join(", ", names.subList(0, names.size() - 1)) + " und " + names.getLast();
  }

  private static String compassNameOf(CompassDirection direction) {
    return switch (direction) {
      case NORTH -> "Norden";
      case NORTH_EAST -> "Nordosten";
      case EAST -> "Osten";
      case SOUTH_EAST -> "Südosten";
      case SOUTH -> "Süden";
      case SOUTH_WEST -> "Südwesten";
      case WEST -> "Westen";
      case NORTH_WEST -> "Nordwesten";
    };
  }

  private static String relativeNameOf(CompassDirection turn) {
    return switch (turn) {
      case NORTH -> "vorne";
      case NORTH_EAST -> "vorne rechts";
      case EAST -> "rechts";
      case SOUTH_EAST -> "hinten rechts";
      case SOUTH -> "hinten";
      case SOUTH_WEST -> "hinten links";
      case WEST -> "links";
      case NORTH_WEST -> "vorne links";
    };
  }

  private record Namer(Angle facing, DirectionStyle style) {

    String sectorNameOf(Angle direction) {
      return switch (style) {
        case COMPASS -> compassNameOf(CompassDirection.of(direction));
        case RELATIVE -> relativeNameOf(CompassDirection.of(direction.minus(facing)));
      };
    }

    List<String> mainNamesOf(List<Angle> directions) {
      return directions.stream()
          .map(this::mainSectorOf)
          .distinct()
          .sorted(Comparator.naturalOrder())
          .map(this::nameOfMain)
          .toList();
    }

    private CompassDirection mainSectorOf(Angle direction) {
      Angle seen =
          switch (style) {
            case COMPASS -> direction;
            case RELATIVE -> direction.minus(facing);
          };
      long quarter = Math.round(seen.degrees() / MAIN_SECTOR_DEGREES);
      return CompassDirection.of(new Angle(quarter * MAIN_SECTOR_DEGREES));
    }

    private String nameOfMain(CompassDirection sector) {
      return switch (style) {
        case COMPASS -> compassNameOf(sector);
        case RELATIVE -> relativeNameOf(sector);
      };
    }
  }
}
