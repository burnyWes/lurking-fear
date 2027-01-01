package lurkingfear.game.domain;

import java.util.Objects;
import java.util.Set;

public sealed interface Goal {

  boolean pings();

  boolean covers(Tile tile);

  Position pingSpotIn(Arena arena);

  Set<Tile> shownTiles();

  boolean standsFor(ChainLink link);

  record Field(FieldNumber number, Set<Tile> tiles, boolean pings) implements Goal {

    public Field {
      Objects.requireNonNull(number);
      tiles = Set.copyOf(tiles);
      if (tiles.isEmpty()) {
        throw new IllegalArgumentException("a field needs at least one tile");
      }
    }

    @Override
    public boolean covers(Tile tile) {
      return tiles.contains(tile);
    }

    @Override
    public Position pingSpotIn(Arena arena) {
      return arena.centerOf(tiles);
    }

    @Override
    public Set<Tile> shownTiles() {
      return pings ? tiles : Set.of();
    }

    @Override
    public boolean standsFor(ChainLink link) {
      return link.equals(new ChainLink.Field(number));
    }
  }

  record Safe(Tile tile) implements Goal {

    public Safe {
      Objects.requireNonNull(tile);
    }

    @Override
    public boolean pings() {
      return true;
    }

    @Override
    public boolean covers(Tile tile) {
      return this.tile.equals(tile);
    }

    @Override
    public Position pingSpotIn(Arena arena) {
      return arena.centerOf(tile);
    }

    @Override
    public Set<Tile> shownTiles() {
      return Set.of(tile);
    }

    @Override
    public boolean standsFor(ChainLink link) {
      return link.equals(ChainLink.SAFE);
    }
  }

  record Exit(Tile tile) implements Goal {

    public Exit {
      Objects.requireNonNull(tile);
    }

    @Override
    public boolean pings() {
      return true;
    }

    @Override
    public boolean covers(Tile tile) {
      return this.tile.equals(tile);
    }

    @Override
    public Position pingSpotIn(Arena arena) {
      return arena.centerOf(tile);
    }

    @Override
    public Set<Tile> shownTiles() {
      return Set.of();
    }

    @Override
    public boolean standsFor(ChainLink link) {
      return link.equals(ChainLink.EXIT);
    }
  }
}
