package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

public final class AimAssist {

  private static final double EXIT_ALLOWANCE_DEGREES = 0.3;
  private static final double NO_ALLOWANCE = 0;

  private final Window hitWindow =
      new Window(ShotOutcome::isHit, Sound.AIM_HIT_ON, Sound.AIM_HIT_OFF);
  private final Window criticalWindow =
      new Window(
          outcome -> outcome == ShotOutcome.CRITICAL,
          Sound.AIM_CRITICAL_ON,
          Sound.AIM_CRITICAL_OFF);

  public List<Sound> follow(Angle aim, Position player, WeaponKind weapon, List<Enemy> enemies) {
    Optional<Sound> hitChange = hitWindow.follow(aim, player, weapon, enemies);
    Optional<Sound> criticalChange = criticalWindow.follow(aim, player, weapon, enemies);
    return Stream.of(
            hitChange.filter(Sound.AIM_HIT_ON::equals),
            criticalChange,
            hitChange.filter(Sound.AIM_HIT_OFF::equals))
        .flatMap(Optional::stream)
        .toList();
  }

  public void settle(Angle aim, Position player, WeaponKind weapon, List<Enemy> enemies) {
    hitWindow.settle(aim, player, weapon, enemies);
    criticalWindow.settle(aim, player, weapon, enemies);
  }

  private static final class Window {

    private final Predicate<ShotOutcome> opensOn;
    private final Sound entrySound;
    private final Sound exitSound;
    private boolean onTarget;

    Window(Predicate<ShotOutcome> opensOn, Sound entrySound, Sound exitSound) {
      this.opensOn = opensOn;
      this.entrySound = entrySound;
      this.exitSound = exitSound;
    }

    Optional<Sound> follow(Angle aim, Position player, WeaponKind weapon, List<Enemy> enemies) {
      boolean wasOnTarget = onTarget;
      double allowance = wasOnTarget ? EXIT_ALLOWANCE_DEGREES : NO_ALLOWANCE;
      onTarget = isOnTarget(aim, allowance, player, weapon, enemies);
      if (onTarget == wasOnTarget) {
        return Optional.empty();
      }
      return Optional.of(onTarget ? entrySound : exitSound);
    }

    void settle(Angle aim, Position player, WeaponKind weapon, List<Enemy> enemies) {
      onTarget = isOnTarget(aim, NO_ALLOWANCE, player, weapon, enemies);
    }

    private boolean isOnTarget(
        Angle aim, double allowance, Position player, WeaponKind weapon, List<Enemy> enemies) {
      return aimsWithin(aim, allowance)
          .anyMatch(tolerated ->
              enemies.stream()
                  .anyMatch(enemy -> opensOn.test(outcomeOf(tolerated, player, weapon, enemy))));
    }
  }

  private static Stream<Angle> aimsWithin(Angle aim, double allowance) {
    return Stream.of(
        aim, new Angle(aim.degrees() - allowance), new Angle(aim.degrees() + allowance));
  }

  private static ShotOutcome outcomeOf(Angle aim, Position player, WeaponKind weapon, Enemy enemy) {
    Position spot = enemy.position();
    Angle aimError = aim.minus(player.bearingTo(spot));
    return weapon.judge(aimError, player.distanceTo(spot), enemy.silhouetteSeenFrom(player));
  }
}
