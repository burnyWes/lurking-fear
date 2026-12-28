package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class MapViewTest {

  @Test
  void the_standard_view_shows_five_tiles_across() {
    assertThat(MapView.standard().tilesAcross()).isEqualTo(5);
  }

  @Test
  void centering_changes_only_the_center() {
    MapView view = new MapView(7.5, new Position(1, 1));

    MapView centered = view.centeredOn(new Position(4.5, 2.5));

    assertThat(centered).isEqualTo(new MapView(7.5, new Position(4.5, 2.5)));
  }

  private static final ScreenArea FRAME = new ScreenArea(0, 0, 400, 600);
  private static final TileBounds WIDE = new TileBounds(0, 0, 99, 99);
  private static final MapView AT_FIVE = new MapView(5, new Position(50, 50));

  @Test
  void dragging_one_shorter_side_to_the_right_moves_the_center_that_many_tiles_left() {
    MapView panned = AT_FIVE.panned(400, 0, FRAME, WIDE);

    assertThat(panned.center().rightMeters()).isCloseTo(45, within(1e-9));
    assertThat(panned.center().aheadMeters()).isCloseTo(50, within(1e-9));
  }

  @Test
  void dragging_down_moves_the_center_ahead() {
    MapView panned = AT_FIVE.panned(0, 80, FRAME, WIDE);

    assertThat(panned.center().aheadMeters()).isCloseTo(51, within(1e-9));
  }

  @Test
  void panning_keeps_the_center_within_the_bounds() {
    TileBounds revealed = new TileBounds(48, 48, 51, 51);

    MapView panned = AT_FIVE.panned(-4000, -4000, FRAME, revealed);

    assertThat(panned.center()).isEqualTo(new Position(52, 48));
  }

  @Test
  void spreading_by_two_halves_the_tiles_across_and_pinching_doubles_them() {
    ScreenPoint middle = FRAME.center();

    assertThat(
            new MapView(8, AT_FIVE.center()).pinched(middle, middle, 2, FRAME, WIDE).tilesAcross())
        .isCloseTo(4, within(1e-9));
    assertThat(
            new MapView(4, AT_FIVE.center())
                .pinched(middle, middle, 0.5, FRAME, WIDE)
                .tilesAcross())
        .isCloseTo(8, within(1e-9));
  }

  @Test
  void the_zoom_is_held_between_three_and_ten_tiles() {
    ScreenPoint middle = FRAME.center();

    assertThat(AT_FIVE.pinched(middle, middle, 4, FRAME, WIDE).tilesAcross()).isEqualTo(3);
    assertThat(AT_FIVE.pinched(middle, middle, 0.25, FRAME, WIDE).tilesAcross()).isEqualTo(10);
  }

  @Test
  void the_point_between_the_fingers_stays_under_them_while_zooming() {
    ScreenPoint between = new ScreenPoint(100, 150);
    Position held = AT_FIVE.pointUnder(between, FRAME);

    MapView zoomed = AT_FIVE.pinched(between, between, 1.5, FRAME, WIDE);

    assertThat(zoomed.pointUnder(between, FRAME).rightMeters())
        .isCloseTo(held.rightMeters(), within(1e-9));
    assertThat(zoomed.pointUnder(between, FRAME).aheadMeters())
        .isCloseTo(held.aheadMeters(), within(1e-9));
  }

  @Test
  void the_point_between_the_fingers_follows_them_when_they_move_together() {
    ScreenPoint before = new ScreenPoint(100, 150);
    ScreenPoint after = new ScreenPoint(180, 260);
    Position held = AT_FIVE.pointUnder(before, FRAME);

    MapView zoomed = AT_FIVE.pinched(before, after, 1.25, FRAME, WIDE);

    assertThat(zoomed.pointUnder(after, FRAME).rightMeters())
        .isCloseTo(held.rightMeters(), within(1e-9));
    assertThat(zoomed.pointUnder(after, FRAME).aheadMeters())
        .isCloseTo(held.aheadMeters(), within(1e-9));
  }

  @Test
  void zooming_keeps_the_center_within_the_bounds() {
    TileBounds revealed = new TileBounds(49, 49, 50, 50);

    MapView zoomed =
        AT_FIVE.pinched(new ScreenPoint(0, 0), new ScreenPoint(400, 600), 1, FRAME, revealed);

    assertThat(zoomed.center()).isEqualTo(new Position(49, 51));
  }

  @Test
  void a_change_of_the_whole_tiles_across_sounds_once() {
    assertThat(
            new MapView(5, AT_FIVE.center()).zoomSoundTowards(new MapView(4.9, AT_FIVE.center())))
        .contains(Sound.MAP_ZOOM_IN);
    assertThat(
            new MapView(5.9, AT_FIVE.center()).zoomSoundTowards(new MapView(6, AT_FIVE.center())))
        .contains(Sound.MAP_ZOOM_OUT);
    assertThat(
            new MapView(5.2, AT_FIVE.center()).zoomSoundTowards(new MapView(5.8, AT_FIVE.center())))
        .isEmpty();
    assertThat(
            new MapView(10, AT_FIVE.center()).zoomSoundTowards(new MapView(10, AT_FIVE.center())))
        .isEmpty();
  }

  @Test
  void the_zoom_stays_between_three_and_ten_tiles() {
    assertThatIllegalArgumentException().isThrownBy(() -> new MapView(2.9, new Position(0, 0)));
    assertThatIllegalArgumentException().isThrownBy(() -> new MapView(10.1, new Position(0, 0)));
  }

  @Test
  void shifting_moves_the_center_by_meters() {
    MapView shifted = AT_FIVE.shifted(5, -2, WIDE);

    assertThat(shifted).isEqualTo(new MapView(5, new Position(55, 48)));
  }

  @Test
  void shifting_stops_at_the_bounds() {
    MapView shifted = AT_FIVE.shifted(500, -500, WIDE);

    assertThat(shifted.center()).isEqualTo(new Position(100, 0));
  }

  @Test
  void zooming_keeps_the_center_and_stays_between_three_and_ten_tiles() {
    assertThat(AT_FIVE.zoomed(-1.5, WIDE)).isEqualTo(new MapView(3.5, new Position(50, 50)));
    assertThat(AT_FIVE.zoomed(-10, WIDE).tilesAcross()).isEqualTo(3);
    assertThat(AT_FIVE.zoomed(10, WIDE).tilesAcross()).isEqualTo(10);
  }
}
