package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public sealed interface Enemy permits Zombie, Dog {

  EnemyKind kind();

  Position position();

  boolean isDead();

  boolean isDown();

  Optional<Bite> hunt(Position prey, Arena arena, Moment now);

  void take(ShotOutcome outcome, Damage damage, Moment now, Randomness randomness);

  Distance knockbackFrom(WeaponKind weapon);

  void stagger(Position landing, Moment now);

  Stride shoveAwayFrom(Position prey, Arena arena, Moment now);

  Silhouette silhouetteSeenFrom(Position viewer);

  List<SoundCue> soundsDue(Moment now, Randomness randomness);

  Optional<Sound> painSound();

  Sound deathSound();

  Sound fallSound();

  Optional<Sound> shoveSound();

  Optional<Sound> landingSound();
}
