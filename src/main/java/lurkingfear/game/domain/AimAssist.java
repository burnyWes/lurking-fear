package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public final class AimAssist {

  private static final double EXIT_ALLOWANCE_DEGREES = 0.3;
  private static final double NO_ALLOWANCE = 0;

  private boolean onTarget;

  public Optional<Sound> follow(
      Angle aim, Position player, WeaponKind weapon, List<Position> zombies) {
    boolean wasOnTarget = onTarget;
    double allowance = wasOnTarget ? EXIT_ALLOWANCE_DEGREES : NO_ALLOWANCE;
    onTarget = wouldStrikeCritically(aim, allowance, player, weapon, zombies);
    if (onTarget == wasOnTarget) {
      return Optional.empty();
    }
    return Optional.of(onTarget ? Sound.AIM_ASSIST_ON : Sound.AIM_ASSIST_OFF);
  }

  public void settle(Angle aim, Position player, WeaponKind weapon, List<Position> zombies) {
    onTarget = wouldStrikeCritically(aim, NO_ALLOWANCE, player, weapon, zombies);
  }

  private static boolean wouldStrikeCritically(
      Angle aim, double allowance, Position player, WeaponKind weapon, List<Position> zombies) {
    return zombies.stream()
        .anyMatch(zombie -> {
          Angle aimError = aim.minus(player.bearingTo(zombie)).reducedBy(allowance);
          return weapon.judge(aimError, player.distanceTo(zombie)) == ShotOutcome.CRITICAL;
        });
  }
}
