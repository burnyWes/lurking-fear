package lurkingfear.game.domain;

import java.util.List;
import java.util.Optional;

public sealed interface Enemy permits Zombie, Dog {

  EnemyKind kind();

  Position position();

  boolean isDead();

  Optional<Bite> hunt(Position prey, Moment now);

  void take(ShotOutcome outcome, Damage damage);

  Distance knockbackFrom(WeaponKind weapon);

  void stagger(Position landing, Moment now);

  void shoveAwayFrom(Position prey, Moment now);

  Silhouette silhouetteSeenFrom(Position viewer);

  List<SoundCue> soundsDue(Moment now, Randomness randomness);

  Optional<Sound> painSound();

  Sound deathSound();

  Sound fallSound();

  Optional<Sound> shoveSound();

  Optional<Sound> landingSound();
}
