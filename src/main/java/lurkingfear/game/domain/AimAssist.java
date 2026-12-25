package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class AimAssist {

  private static final double EXIT_ALLOWANCE_DEGREES = 0.3;
  private static final double NO_ALLOWANCE = 0;

  private boolean onTarget;

  public Optional<Sound> follow(
      Angle aim, Position player, WeaponKind weapon, List<Enemy> enemies) {
    boolean wasOnTarget = onTarget;
    double allowance = wasOnTarget ? EXIT_ALLOWANCE_DEGREES : NO_ALLOWANCE;
    onTarget = wouldStrikeCritically(aim, allowance, player, weapon, enemies);
    if (onTarget == wasOnTarget) {
      return Optional.empty();
    }
    return Optional.of(onTarget ? Sound.AIM_ASSIST_ON : Sound.AIM_ASSIST_OFF);
  }

  public void settle(Angle aim, Position player, WeaponKind weapon, List<Enemy> enemies) {
    onTarget = wouldStrikeCritically(aim, NO_ALLOWANCE, player, weapon, enemies);
  }

  private static boolean wouldStrikeCritically(
      Angle aim, double allowance, Position player, WeaponKind weapon, List<Enemy> enemies) {
    return aimsWithin(aim, allowance)
        .anyMatch(tolerated ->
            enemies.stream()
                .anyMatch(enemy -> strikesCritically(tolerated, player, weapon, enemy)));
  }

  private static Stream<Angle> aimsWithin(Angle aim, double allowance) {
    return Stream.of(
        aim, new Angle(aim.degrees() - allowance), new Angle(aim.degrees() + allowance));
  }

  private static boolean strikesCritically(
      Angle aim, Position player, WeaponKind weapon, Enemy enemy) {
    Position spot = enemy.position();
    Angle aimError = aim.minus(player.bearingTo(spot));
    return weapon.judge(aimError, player.distanceTo(spot), enemy.silhouetteSeenFrom(player))
        == ShotOutcome.CRITICAL;
  }
}
