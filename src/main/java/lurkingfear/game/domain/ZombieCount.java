package lurkingfear.game.domain;

public sealed interface ZombieCount {

  ZombieCount next(LevelSize size);

  ZombieCount previous(LevelSize size);

  ZombieCount cappedTo(LevelSize size);

  int resolve(LevelSize size, Randomness randomness);

  record Exact(int count) implements ZombieCount {

    public Exact {
      if (count < 0) {
        throw new IllegalArgumentException("the number of zombies must not be negative");
      }
    }

    @Override
    public ZombieCount next(LevelSize size) {
      return count >= size.mostZombies() ? new Rolled() : new Exact(count + 1);
    }

    @Override
    public ZombieCount previous(LevelSize size) {
      return count == 0 ? this : new Exact(count - 1);
    }

    @Override
    public ZombieCount cappedTo(LevelSize size) {
      return count > size.mostZombies() ? new Exact(size.mostZombies()) : this;
    }

    @Override
    public int resolve(LevelSize size, Randomness randomness) {
      return count;
    }
  }

  record Rolled() implements ZombieCount {

    @Override
    public ZombieCount next(LevelSize size) {
      return this;
    }

    @Override
    public ZombieCount previous(LevelSize size) {
      return new Exact(size.mostZombies());
    }

    @Override
    public ZombieCount cappedTo(LevelSize size) {
      return this;
    }

    @Override
    public int resolve(LevelSize size, Randomness randomness) {
      return randomness.wholeNumberBetween(size.fewestRolledZombies(), size.mostZombies());
    }
  }
}
