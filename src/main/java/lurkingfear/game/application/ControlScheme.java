package lurkingfear.game.application;

import lurkingfear.game.domain.DevicePlatform;

enum ControlScheme {
  TOUCH,
  KEYBOARD;

  static ControlScheme of(DevicePlatform platform) {
    return platform.usesKeyboard() ? KEYBOARD : TOUCH;
  }

  <T> T either(T byTouch, T byKeyboard) {
    return this == KEYBOARD ? byKeyboard : byTouch;
  }
}
