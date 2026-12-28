package lurkingfear.game.infrastructure.browser;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.DevicePlatform;
import org.junit.jupiter.api.Test;

class PlatformDetectionTest {

  private static final String WINDOWS_CHROME =
      "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko)"
          + " Chrome/131.0.0.0 Safari/537.36";
  private static final String MAC_SAFARI =
      "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko)"
          + " Version/18.2 Safari/605.1.15";
  private static final String IPHONE_SAFARI =
      "Mozilla/5.0 (iPhone; CPU iPhone OS 18_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like"
          + " Gecko) Version/18.2 Mobile/15E148 Safari/604.1";
  private static final String ANDROID_CHROME =
      "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko)"
          + " Chrome/131.0.0.0 Mobile Safari/537.36";

  @Test
  void windows_chrome_is_a_pc() {
    assertThat(PlatformDetection.of(WINDOWS_CHROME, 0)).isEqualTo(DevicePlatform.PC);
  }

  @Test
  void a_touch_screen_laptop_with_windows_stays_a_pc() {
    assertThat(PlatformDetection.of(WINDOWS_CHROME, 10)).isEqualTo(DevicePlatform.PC);
  }

  @Test
  void mac_safari_without_touch_points_is_a_pc() {
    assertThat(PlatformDetection.of(MAC_SAFARI, 0)).isEqualTo(DevicePlatform.PC);
  }

  @Test
  void ipados_safari_poses_as_a_mac_with_touch_points() {
    assertThat(PlatformDetection.of(MAC_SAFARI, 5)).isEqualTo(DevicePlatform.IPHONE);
  }

  @Test
  void the_iphone_is_an_iphone() {
    assertThat(PlatformDetection.of(IPHONE_SAFARI, 5)).isEqualTo(DevicePlatform.IPHONE);
  }

  @Test
  void android_chrome_is_android() {
    assertThat(PlatformDetection.of(ANDROID_CHROME, 5)).isEqualTo(DevicePlatform.ANDROID);
  }
}
