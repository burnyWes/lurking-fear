package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.Test;

class FindSpotsTest {

  private static final Arena ROOM = Arena.drawn(List.of("ss0m", "0000", "P00E"));
  private static final FindSpotLetter DESK = FindSpotLetter.of('a');
  private static final FindSpotLetter WARDROBE = FindSpotLetter.of('b');
  private static final Find SHOTGUN = new Find(FindKind.SHOTGUN, 1);

  @Test
  void tiles_drawn_with_one_letter_form_one_spot() {
    FindSpots spots =
        FindSpots.drawn(
            List.of("aa0b", "0000", "0000"),
            ROOM,
            List.of(FindSpot.holding('a', SHOTGUN), FindSpot.empty('b')));

    assertThat(spots.letterAt(new Tile(0, 2))).contains(DESK);
    assertThat(spots.letterAt(new Tile(1, 2))).contains(DESK);
    assertThat(spots.letterAt(new Tile(3, 2))).contains(WARDROBE);
    assertThat(spots.letterAt(new Tile(2, 2))).isEmpty();
    assertThat(spots.tilesOf(DESK)).isEqualTo(Set.of(new Tile(0, 2), new Tile(1, 2)));
    assertThat(spots.findOf(DESK)).contains(SHOTGUN);
    assertThat(spots.findOf(WARDROBE)).isEmpty();
  }

  @Test
  void a_letter_belongs_on_an_obstacle() {
    assertThatThrownBy(() ->
            FindSpots.drawn(List.of("ss0m", "a000", "0000"), ROOM, List.of(FindSpot.empty('a'))))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void every_drawn_letter_needs_a_declaration_and_every_declaration_a_letter() {
    assertThatThrownBy(() -> FindSpots.drawn(List.of("as0m", "0000", "0000"), ROOM, List.of()))
        .isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() ->
            FindSpots.drawn(List.of("ss0m", "0000", "0000"), ROOM, List.of(FindSpot.empty('a'))))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void a_spot_letter_is_lower_case_and_never_s_or_m() {
    assertThatThrownBy(() -> FindSpotLetter.of('s')).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> FindSpotLetter.of('m')).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> FindSpotLetter.of('A')).isInstanceOf(IllegalArgumentException.class);
    assertThat(FindSpotLetter.drawnAs('s')).isEmpty();
    assertThat(FindSpotLetter.drawnAs('z')).isEqualTo(Optional.of(FindSpotLetter.of('z')));
  }

  @Test
  void no_spots_are_drawn_without_a_drawing() {
    assertThat(FindSpots.none().letterAt(new Tile(0, 2))).isEmpty();
    assertThat(FindSpots.drawn(List.of(), ROOM, List.of())).isEqualTo(FindSpots.none());
  }

  @Test
  void a_find_holds_at_least_one_piece() {
    assertThatThrownBy(() -> new Find(FindKind.PISTOL_ROUNDS, 0))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  void every_story_level_starts_with_its_find_spots_fitting_the_drawing() {
    for (StoryLevel level : StoryLevel.values()) {
      assertThat(RoundRules.story(level).finds()).as(level.name()).isNotNull();
    }
  }

  @Test
  void the_shotgun_lies_in_the_desk_next_to_the_safe_in_level_three() {
    FindSpots spots = RoundRules.story(StoryLevel.THREE).finds();

    FindSpotLetter desk = spots.letterAt(new Tile(4, 7)).orElseThrow();
    assertThat(spots.tilesOf(desk)).isEqualTo(Set.of(new Tile(4, 7), new Tile(4, 6)));
    assertThat(spots.findOf(desk)).contains(SHOTGUN);
  }

  @Test
  void level_two_holds_rounds_in_a_rolling_cabinet_and_a_filing_cabinet_and_a_medikit_on_a_table() {
    FindSpots spots = RoundRules.story(StoryLevel.TWO).finds();

    assertThat(findAt(spots, new Tile(0, 0))).contains(new Find(FindKind.PISTOL_ROUNDS, 30));
    assertThat(findAt(spots, new Tile(10, 6))).contains(new Find(FindKind.PISTOL_ROUNDS, 30));
    assertThat(findAt(spots, new Tile(1, 4))).contains(new Find(FindKind.MEDIKIT, 1));
    FindSpotLetter dustyCabinets = spots.letterAt(new Tile(9, 6)).orElseThrow();
    assertThat(spots.tilesOf(dustyCabinets))
        .isEqualTo(Set.of(new Tile(9, 6), new Tile(9, 5), new Tile(10, 5)));
    assertThat(spots.findOf(dustyCabinets)).isEmpty();
  }

  @Test
  void level_three_holds_shells_a_medikit_and_rounds_and_a_barricade_without_a_find() {
    FindSpots spots = RoundRules.story(StoryLevel.THREE).finds();

    assertThat(findAt(spots, new Tile(25, 8))).contains(new Find(FindKind.SHOTGUN_SHELLS, 6));
    assertThat(findAt(spots, new Tile(6, 7))).contains(new Find(FindKind.MEDIKIT, 1));
    assertThat(findAt(spots, new Tile(0, 8))).contains(new Find(FindKind.PISTOL_ROUNDS, 30));
    FindSpotLetter barricade = spots.letterAt(new Tile(11, 11)).orElseThrow();
    assertThat(spots.tilesOf(barricade))
        .isEqualTo(Set.of(new Tile(11, 11), new Tile(12, 11), new Tile(13, 11), new Tile(14, 11)));
    assertThat(spots.findOf(barricade)).isEmpty();
  }

  private static Optional<Find> findAt(FindSpots spots, Tile tile) {
    return spots.findOf(spots.letterAt(tile).orElseThrow());
  }
}
