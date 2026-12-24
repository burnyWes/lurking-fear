package lurkingfear.game.infrastructure.audio;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import lurkingfear.game.domain.Music;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class MusicFilesTest {

  private static final Path WEBAPP = Path.of("src/main/webapp");

  @ParameterizedTest
  @EnumSource(Music.class)
  void every_music_has_its_file(Music music) {
    assertThat(WEBAPP.resolve(MusicFiles.urlOf(music))).isRegularFile();
  }
}
