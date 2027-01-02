package lurkingfear.game.domain;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class FindRoundTest {

  private static final Moment START = new Moment(0);
  private static final Angle NORTH = new Angle(0);
  private static final FindSpotLetter CUPBOARD = FindSpotLetter.of('a');

  @Test
  void the_first_inspection_picks_up_the_find_and_the_next_tells_the_spot_is_empty() {
    Round round = nookHolding(new Find(FindKind.PISTOL_ROUNDS, 30));

    Optional<Inspection> first = round.inspect(NORTH);
    Optional<Inspection> second = round.inspect(NORTH);

    assertThat(first)
        .contains(
            new Inspection.Spot(
                CUPBOARD, false, Optional.of(new Find(FindKind.PISTOL_ROUNDS, 30))));
    assertThat(first.orElseThrow().pickupCues())
        .containsExactly(SoundCue.atListener(Sound.PICKUP_PISTOL_ROUNDS));
    assertThat(second).contains(new Inspection.Spot(CUPBOARD, true, Optional.empty()));
    assertThat(second.orElseThrow().pickupCues()).isEmpty();
    assertThat(round.status(START).weapon().reserve()).contains(30);
  }

  @Test
  void a_medikit_found_is_counted() {
    Round round = nookHolding(new Find(FindKind.MEDIKIT, 1));

    round.inspect(NORTH);

    assertThat(round.status(START).medikits()).contains(1);
    assertThat(round.loadout(START).medikits()).isEqualTo(1);
  }

  @Test
  void a_story_round_shows_even_no_medikit() {
    assertThat(nookHolding(new Find(FindKind.MEDIKIT, 1)).status(START).medikits()).contains(0);
  }

  @Test
  void a_round_with_an_unlimited_reserve_shows_no_medikits() {
    assertThat(Round.arcade(START, new FixedRandomness(0)).status(START).medikits()).isEmpty();
  }

  @Test
  void a_found_shotgun_can_be_drawn_with_a_full_magazine() {
    Round round = nookHolding(new Find(FindKind.SHOTGUN, 1));
    assertThat(round.hasSecondWeapon()).isFalse();

    round.inspect(NORTH);

    assertThat(round.hasSecondWeapon()).isTrue();
    round.switchWeapon(START);
    assertThat(round.status(START).weapon())
        .isEqualTo(new WeaponStatus(WeaponKind.SHOTGUN, 6, false, Optional.of(0)));
  }

  @Test
  void shells_found_before_the_shotgun_are_kept_in_its_reserve() {
    Round round = nookHolding(new Find(FindKind.SHOTGUN_SHELLS, 6));

    round.inspect(NORTH);

    Loadout carried = round.loadout(START);
    assertThat(carried.carriesShotgun()).isFalse();
    assertThat(carried.reserve().shotgunShells()).isEqualTo(6);
  }

  @Test
  void a_spot_without_a_find_never_counts_as_emptied() {
    Round round = nook(FindSpot.empty('a'));

    round.inspect(NORTH);

    assertThat(round.inspect(NORTH))
        .contains(new Inspection.Spot(CUPBOARD, false, Optional.empty()));
  }

  @Test
  void the_area_around_a_spot_stays_marked_until_its_find_is_picked_up() {
    Round round = nookHolding(new Find(FindKind.PISTOL_ROUNDS, 30));
    assertThat(round.remainingFindAreas()).hasSize(1);

    round.inspect(NORTH);

    assertThat(round.remainingFindAreas()).isEmpty();
  }

  @Test
  void a_spot_without_a_find_marks_nothing() {
    assertThat(nook(FindSpot.empty('a')).remainingFindAreas()).isEmpty();
  }

  private static Round nookHolding(Find find) {
    return nook(FindSpot.holding('a', find));
  }

  private static Round nook(FindSpot spot) {
    Arena nook = Arena.drawn(List.of("0s", "0P", "E0"));
    FindSpots finds = FindSpots.drawn(List.of("0a", "00", "00"), nook, List.of(spot));
    return Round.under(
        RoundRules.story(nook, List.of(), List.of(ChainLink.EXIT)).withFinds(finds),
        START,
        new FixedRandomness(0),
        Loadout.storyStart());
  }
}
