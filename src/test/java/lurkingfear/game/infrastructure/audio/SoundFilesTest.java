package lurkingfear.game.infrastructure.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import lurkingfear.game.domain.Sound;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class SoundFilesTest {

  private static final Path WEBAPP = Path.of("src/main/webapp");
  private static final int CHANNEL_COUNT_OFFSET = 22;

  @ParameterizedTest
  @EnumSource(Sound.class)
  void every_sound_has_its_file(Sound sound) {
    if (sound.isSynthesized()) {
      return;
    }
    assertThat(WEBAPP.resolve(SoundFiles.urlOf(sound))).isRegularFile();
  }

  @ParameterizedTest
  @EnumSource(Sound.class)
  void every_cute_and_dog_sound_is_mono(Sound sound) throws IOException {
    if (sound.isSynthesized()) {
      return;
    }
    String url = SoundFiles.urlOf(sound);
    if (url.startsWith("sounds/cute/") || url.startsWith("sounds/enemies/dog/")) {
      assertThat(channelsOf(WEBAPP.resolve(url))).as(url).isEqualTo(1);
    }
  }

  private static int channelsOf(Path wave) throws IOException {
    try (InputStream in = Files.newInputStream(wave)) {
      byte[] header = in.readNBytes(CHANNEL_COUNT_OFFSET + 2);
      return ByteBuffer.wrap(header, CHANNEL_COUNT_OFFSET, 2)
          .order(ByteOrder.LITTLE_ENDIAN)
          .getShort();
    }
  }
}
