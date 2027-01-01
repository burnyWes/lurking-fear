package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import lurkingfear.game.domain.Angle;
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
import org.junit.jupiter.api.Test;

class SpokenSurroundingsTest {

  private static final Angle NORTH = new Angle(0);
  private static final Angle EAST = new Angle(90);
  private static final Angle SOUTH = new Angle(180);
  private static final Angle WEST = new Angle(-90);

  @Test
  void describes_a_room_with_the_compass() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH_EAST,
            List.of(wall(NORTH, 1.5), unknownWall(EAST), wall(SOUTH, 0.5), wall(WEST, 1)),
            new Place.Room(Optional.of(new RoomSize(3, 4)), List.of(NORTH, WEST)),
            Optional.of(new TargetReading(new Angle(45), new Distance(4))));

    assertThat(SpokenSurroundings.of(surroundings, new Angle(45), DirectionStyle.COMPASS).text())
        .isEqualTo(
            "Du schaust nach Nordosten. Wand Norden 1,5 Meter, Osten unbekannt, Süden 0,5,"
                + " Westen 1. Raum 3 mal 4 Meter. Gänge nach Norden und Westen. Ausgang"
                + " Nordosten, 4 Meter.");
  }

  @Test
  void describes_a_corridor_relative_to_the_facing() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.EAST,
            List.of(wall(EAST, 0.5), unknownWall(SOUTH), wall(WEST, 0.5), unknownWall(NORTH)),
            new Place.Passage(List.of(NORTH, SOUTH)),
            Optional.empty());

    assertThat(SpokenSurroundings.of(surroundings, EAST, DirectionStyle.RELATIVE).text())
        .isEqualTo(
            "Du schaust nach Osten. Wand vorne 0,5 Meter, rechts unbekannt, hinten 0,5, links"
                + " unbekannt. Gang nach rechts und links.");
  }

  @Test
  void the_unit_follows_the_first_known_distance() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(unknownWall(NORTH), wall(EAST, 3), wall(SOUTH, 0.5), wall(WEST, 2.5)),
            new Place.Passage(List.of(SOUTH)),
            Optional.empty());

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.COMPASS).text())
        .startsWith("Du schaust nach Norden. Wand Norden unbekannt, Osten 3 Meter, Süden 0,5,")
        .endsWith("Westen 2,5. Gang nach Süden.");
  }

  @Test
  void an_unknown_room_size_is_said_so() {
    Surroundings surroundings = inRoom(new Place.Room(Optional.empty(), List.of()));

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.COMPASS).text())
        .endsWith("Raumgröße noch unbekannt.");
  }

  @Test
  void a_single_passage_out_of_a_room_is_named_alone() {
    Surroundings surroundings = inRoom(new Place.Room(Optional.empty(), List.of(NORTH)));

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.COMPASS).text())
        .endsWith("Raumgröße noch unbekannt. Gang nach Norden.");
  }

  @Test
  void a_room_without_known_passages_names_none() {
    Surroundings surroundings = inRoom(new Place.Room(Optional.of(new RoomSize(2, 2)), List.of()));

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.COMPASS).text())
        .endsWith("Raum 2 mal 2 Meter.");
  }

  @Test
  void the_exit_is_named_relative_in_eight_directions() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(wall(NORTH, 1), wall(EAST, 1), wall(SOUTH, 1), wall(WEST, 1)),
            new Place.Room(Optional.empty(), List.of()),
            Optional.of(new TargetReading(new Angle(135), new Distance(7))));

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .endsWith("Ausgang hinten rechts, 7 Meter.");
  }

  private static Surroundings inRoom(Place.Room room) {
    return new Surroundings(
        CompassDirection.NORTH,
        List.of(wall(NORTH, 1), wall(EAST, 1), wall(SOUTH, 1), wall(WEST, 1)),
        room,
        Optional.empty());
  }

  private static WallReading wall(Angle direction, double meters) {
    return new WallReading(
        direction, Optional.of(new Obstruction(Barrier.WALL, new Distance(meters))));
  }

  private static WallReading unknownWall(Angle direction) {
    return new WallReading(direction, Optional.empty());
  }

  @Test
  void names_the_goal_before_the_exit() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(wall(NORTH, 1), wall(EAST, 1), wall(SOUTH, 1), wall(WEST, 1)),
            new Place.Passage(List.of()),
            Optional.of(new TargetReading(new Angle(180), new Distance(7))),
            Optional.of(new TargetReading(new Angle(45), new Distance(4))));

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .endsWith("Ziel vorne rechts, 4 Meter. Ausgang hinten, 7 Meter.");
  }

  @Test
  void tells_that_something_lies_right_here() {
    assertThat(
            SpokenSurroundings.of(withFindAreas(true, List.of()), NORTH, DirectionStyle.RELATIVE)
                .text())
        .endsWith("Ausgang hinten, 7 Meter. Hier liegt noch etwas.");
  }

  @Test
  void names_a_single_find_area_with_direction_and_distance() {
    Surroundings surroundings =
        withFindAreas(false, List.of(new TargetReading(new Angle(135), new Distance(12))));

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .endsWith("Ausgang hinten, 7 Meter. Fundbereich hinten rechts, 12 Meter.");
  }

  @Test
  void names_several_find_areas_in_one_sentence_with_the_unit_once() {
    Surroundings surroundings =
        withFindAreas(
            true,
            List.of(
                new TargetReading(new Angle(135), new Distance(12)),
                new TargetReading(WEST, new Distance(20))));

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .endsWith("Hier liegt noch etwas. Fundbereiche hinten rechts 12 Meter, links 20 Meter.");
    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.COMPASS).text())
        .endsWith("Fundbereiche Südosten 12 Meter, Westen 20 Meter.");
  }

  @Test
  void without_find_areas_nothing_is_added() {
    assertThat(
            SpokenSurroundings.of(withFindAreas(false, List.of()), NORTH, DirectionStyle.RELATIVE)
                .text())
        .endsWith("Ausgang hinten, 7 Meter.");
  }

  private static Surroundings withFindAreas(boolean standingIn, List<TargetReading> areas) {
    return new Surroundings(
        CompassDirection.NORTH,
        List.of(wall(NORTH, 1), wall(EAST, 1), wall(SOUTH, 1), wall(WEST, 1)),
        new Place.Passage(List.of()),
        Optional.of(new TargetReading(SOUTH, new Distance(7))),
        Optional.empty(),
        standingIn,
        areas);
  }

  @Test
  void names_a_small_obstacle_in_its_own_sentence_after_the_walls() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(
                obstacle(NORTH, Barrier.SMALL, 0.5),
                wall(EAST, 4.5),
                wall(SOUTH, 1.5),
                wall(WEST, 2.5)),
            new Place.Passage(List.of()),
            Optional.empty());

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .isEqualTo(
            "Du schaust nach Norden. Wand rechts 4,5 Meter, hinten 1,5, links 2,5. Niedriges"
                + " Hindernis vorne, 0,5 Meter.");
  }

  @Test
  void a_medium_obstacle_is_a_high_one() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(
                obstacle(NORTH, Barrier.MEDIUM, 1), wall(EAST, 1), wall(SOUTH, 1), wall(WEST, 1)),
            new Place.Passage(List.of()),
            Optional.empty());

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .endsWith("Hohes Hindernis vorne, 1 Meter.");
  }

  @Test
  void several_directions_with_the_same_kind_of_obstacle_share_one_sentence() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(
                obstacle(NORTH, Barrier.SMALL, 1),
                wall(EAST, 3),
                wall(SOUTH, 1.5),
                obstacle(WEST, Barrier.SMALL, 2)),
            new Place.Passage(List.of()),
            Optional.empty());

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .isEqualTo(
            "Du schaust nach Norden. Wand rechts 3 Meter, hinten 1,5. Niedriges Hindernis vorne"
                + " 1 Meter, links 2.");
  }

  @Test
  void obstacles_all_around_leave_out_the_wall_sentence() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(
                obstacle(NORTH, Barrier.SMALL, 0.5),
                obstacle(EAST, Barrier.MEDIUM, 0.5),
                obstacle(SOUTH, Barrier.SMALL, 1),
                obstacle(WEST, Barrier.MEDIUM, 1.5)),
            new Place.Passage(List.of()),
            Optional.empty());

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .isEqualTo(
            "Du schaust nach Norden. Niedriges Hindernis vorne 0,5 Meter, hinten 1. Hohes"
                + " Hindernis rechts 0,5 Meter, links 1,5.");
  }

  @Test
  void unknown_directions_stay_in_the_wall_sentence() {
    Surroundings surroundings =
        new Surroundings(
            CompassDirection.NORTH,
            List.of(
                obstacle(NORTH, Barrier.SMALL, 0.5),
                unknownWall(EAST),
                unknownWall(SOUTH),
                wall(WEST, 2)),
            new Place.Passage(List.of()),
            Optional.empty());

    assertThat(SpokenSurroundings.of(surroundings, NORTH, DirectionStyle.RELATIVE).text())
        .isEqualTo(
            "Du schaust nach Norden. Wand rechts unbekannt, hinten unbekannt, links 2 Meter."
                + " Niedriges Hindernis vorne, 0,5 Meter.");
  }

  private static WallReading obstacle(Angle direction, Barrier barrier, double meters) {
    return new WallReading(direction, Optional.of(new Obstruction(barrier, new Distance(meters))));
  }
}
