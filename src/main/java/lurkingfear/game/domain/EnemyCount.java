package lurkingfear.game.domain;

public sealed interface EnemyCount {

  EnemyCount next(EnemyKind kind, LevelSize size);

  EnemyCount previous(EnemyKind kind, LevelSize size);

  EnemyCount cappedTo(EnemyKind kind, LevelSize size);

  int resolve(EnemyKind kind, LevelSize size, Randomness randomness);

  record Exact(int count) implements EnemyCount {

    public Exact {
      if (count < 0) {
        throw new IllegalArgumentException("the number of enemies must not be negative");
      }
    }

    @Override
    public EnemyCount next(EnemyKind kind, LevelSize size) {
      return count >= size.mostOf(kind) ? new Rolled() : new Exact(count + 1);
    }

    @Override
    public EnemyCount previous(EnemyKind kind, LevelSize size) {
      return count == 0 ? this : new Exact(count - 1);
    }

    @Override
    public EnemyCount cappedTo(EnemyKind kind, LevelSize size) {
      return count > size.mostOf(kind) ? new Exact(size.mostOf(kind)) : this;
    }

    @Override
    public int resolve(EnemyKind kind, LevelSize size, Randomness randomness) {
      return count;
    }
  }

  record Rolled() implements EnemyCount {

    @Override
    public EnemyCount next(EnemyKind kind, LevelSize size) {
      return this;
    }

    @Override
    public EnemyCount previous(EnemyKind kind, LevelSize size) {
      return new Exact(size.mostOf(kind));
    }

    @Override
    public EnemyCount cappedTo(EnemyKind kind, LevelSize size) {
      return this;
    }

    @Override
    public int resolve(EnemyKind kind, LevelSize size, Randomness randomness) {
      return randomness.wholeNumberBetween(size.fewestRolledOf(kind), size.mostOf(kind));
    }
  }
}
