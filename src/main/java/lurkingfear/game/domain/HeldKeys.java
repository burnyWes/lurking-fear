package lurkingfear.game.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class HeldKeys {

  private final List<Key> inOrderOfPressing = new ArrayList<>();

  public boolean press(Key key) {
    if (inOrderOfPressing.contains(key)) {
      return false;
    }
    inOrderOfPressing.add(key);
    return true;
  }

  public void release(Key key) {
    inOrderOfPressing.remove(key);
  }

  public void releaseAll() {
    inOrderOfPressing.clear();
  }

  public boolean isHeld(Key key) {
    return inOrderOfPressing.contains(key);
  }

  public Optional<Turn> turn() {
    return lastPressedOf(Key.ARROW_LEFT, Key.ARROW_RIGHT)
        .map(key -> key == Key.ARROW_LEFT ? Turn.LEFT : Turn.RIGHT);
  }

  public Optional<WalkDirection> walkDirection() {
    return lastPressedOf(Key.ARROW_UP, Key.ARROW_DOWN)
        .map(key -> key == Key.ARROW_UP ? WalkDirection.FORWARD : WalkDirection.BACKWARD);
  }

  public Optional<ZoomDirection> zoomDirection() {
    return lastPressedOf(Key.ARROW_UP, Key.ARROW_DOWN)
        .map(key -> key == Key.ARROW_UP ? ZoomDirection.IN : ZoomDirection.OUT);
  }

  public MapShift mapShift() {
    return new MapShift(heldShare(Key.D) - heldShare(Key.A), heldShare(Key.W) - heldShare(Key.S));
  }

  private int heldShare(Key key) {
    return isHeld(key) ? 1 : 0;
  }

  private Optional<Key> lastPressedOf(Key one, Key other) {
    for (int index = inOrderOfPressing.size() - 1; index >= 0; index--) {
      Key key = inOrderOfPressing.get(index);
      if (key == one || key == other) {
        return Optional.of(key);
      }
    }
    return Optional.empty();
  }
}
