package lurkingfear.game.application;

import java.util.Objects;
import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.ExploredMap;
import lurkingfear.game.domain.MapPicture;
import lurkingfear.game.domain.MapView;
import lurkingfear.game.domain.Position;

record PausedMap(ExploredMap map, Position player, Angle facing) {

  PausedMap {
    Objects.requireNonNull(map);
    Objects.requireNonNull(player);
    Objects.requireNonNull(facing);
  }

  MapPicture pictureThrough(MapView view) {
    return map.picture(player, facing, view);
  }
}
