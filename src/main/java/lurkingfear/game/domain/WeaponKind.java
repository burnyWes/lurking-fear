package lurkingfear.game.domain;

public enum WeaponKind {
  PISTOL(
      15,
      new Milliseconds(3100),
      new Milliseconds(0),
      new Damage(1),
      new Distance(0),
      Sound.PISTOL_SHOT,
      Sound.PISTOL_EMPTY,
      Sound.PISTOL_MAGAZINE_OUT,
      Sound.PISTOL_MAGAZINE_IN,
      Sound.PISTOL_SWITCH),
  SHOTGUN(
      6,
      new Milliseconds(6200),
      new Milliseconds(3300),
      new Damage(3),
      new Distance(1.5),
      Sound.SHOTGUN_SHOT,
      Sound.SHOTGUN_EMPTY,
      Sound.SHOTGUN_MAGAZINE_OUT,
      Sound.SHOTGUN_MAGAZINE_IN,
      Sound.SHOTGUN_SWITCH);

  private static final Milliseconds MAGAZINE_IN_LEAD = new Milliseconds(1200);
  private static final Speed MUZZLE_VELOCITY = new Speed(20);
  private static final double HEAD_WIDTH_METERS = 0.14;
  private static final double BODY_WIDTH_METERS = 0.6;
  private static final double SHOTGUN_SPREAD_DEGREES = 3;
  private static final Distance SHOTGUN_POINT_BLANK = new Distance(1.0);

  private final int magazineCapacity;
  private final Milliseconds reloadDuration;
  private final Milliseconds cycleTime;
  private final Damage damage;
  private final Distance knockback;
  private final Sound shotSound;
  private final Sound emptySound;
  private final Sound magazineOutSound;
  private final Sound magazineInSound;
  private final Sound switchSound;

  WeaponKind(
      int magazineCapacity,
      Milliseconds reloadDuration,
      Milliseconds cycleTime,
      Damage damage,
      Distance knockback,
      Sound shotSound,
      Sound emptySound,
      Sound magazineOutSound,
      Sound magazineInSound,
      Sound switchSound) {
    this.magazineCapacity = magazineCapacity;
    this.reloadDuration = reloadDuration;
    this.cycleTime = cycleTime;
    this.damage = damage;
    this.knockback = knockback;
    this.shotSound = shotSound;
    this.emptySound = emptySound;
    this.magazineOutSound = magazineOutSound;
    this.magazineInSound = magazineInSound;
    this.switchSound = switchSound;
  }

  public int magazineCapacity() {
    return magazineCapacity;
  }

  public Milliseconds reloadDuration() {
    return reloadDuration;
  }

  public Milliseconds cycleTime() {
    return cycleTime;
  }

  public Speed muzzleVelocity() {
    return MUZZLE_VELOCITY;
  }

  public Damage damage() {
    return damage;
  }

  public Distance knockback() {
    return knockback;
  }

  public Sound shotSound() {
    return shotSound;
  }

  public Sound emptySound() {
    return emptySound;
  }

  public Sound magazineOutSound() {
    return magazineOutSound;
  }

  public Sound magazineInSound() {
    return magazineInSound;
  }

  public Milliseconds magazineInStart() {
    return reloadDuration.minus(MAGAZINE_IN_LEAD);
  }

  public Sound switchSound() {
    return switchSound;
  }

  public boolean piercesTargets() {
    return this == SHOTGUN;
  }

  public ShotOutcome judge(Angle aimError, Distance distance) {
    return switch (this) {
      case PISTOL -> judgeBullet(aimError, distance);
      case SHOTGUN -> judgeCharge(aimError, distance);
    };
  }

  private static ShotOutcome judgeBullet(Angle aimError, Distance distance) {
    if (aimError.magnitude() <= halfAngleCovered(HEAD_WIDTH_METERS, distance)) {
      return ShotOutcome.CRITICAL;
    }
    if (aimError.magnitude() <= halfAngleCovered(BODY_WIDTH_METERS, distance)) {
      return ShotOutcome.HIT;
    }
    return ShotOutcome.MISS;
  }

  private static ShotOutcome judgeCharge(Angle aimError, Distance distance) {
    double spreadCovered = halfAngleCovered(BODY_WIDTH_METERS, distance) + SHOTGUN_SPREAD_DEGREES;
    if (aimError.magnitude() > spreadCovered) {
      return ShotOutcome.MISS;
    }
    if (distance.isShorterThan(SHOTGUN_POINT_BLANK)) {
      return ShotOutcome.CRITICAL;
    }
    return ShotOutcome.HIT;
  }

  private static double halfAngleCovered(double widthMeters, Distance distance) {
    return Math.toDegrees(Math.atan2(widthMeters / 2, distance.meters()));
  }
}
