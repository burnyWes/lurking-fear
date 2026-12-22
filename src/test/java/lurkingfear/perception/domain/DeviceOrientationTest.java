package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import org.junit.jupiter.api.Test;

class DeviceOrientationTest {

  @Test
  void flat_device_faces_against_alpha() {
    assertThat(new DeviceOrientation(30, 0, 0).facing().degrees()).isCloseTo(-30, within(1e-9));
  }

  @Test
  void upright_device_faces_against_alpha() {
    assertThat(new DeviceOrientation(30, 90, 0).facing().degrees()).isCloseTo(-30, within(1e-9));
  }

  @Test
  void tilted_device_faces_against_alpha() {
    assertThat(new DeviceOrientation(-45, 45, 0).facing().degrees()).isCloseTo(45, within(1e-9));
  }

  @Test
  void gamma_turns_an_upright_device_like_alpha() {
    assertThat(new DeviceOrientation(0, 90, 20).facing().degrees()).isCloseTo(-20, within(1e-9));
  }
}
