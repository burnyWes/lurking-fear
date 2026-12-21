package lurkingfear.perception.domain;

import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import org.junit.jupiter.api.Test;

class AnnouncementTest {

  @Test
  void rejects_blank_text() {
    assertThatIllegalArgumentException().isThrownBy(() -> new Announcement(" "));
  }
}
