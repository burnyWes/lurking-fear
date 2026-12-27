package lurkingfear.game.domain;

import java.util.List;

public record BriefingScreen(
    String heading, List<String> paragraphs, String prompt, SpeechRate readingPace)
    implements Screen {

  public BriefingScreen {
    ShownText.require(heading, "a briefing heading");
    if (paragraphs.isEmpty()) {
      throw new IllegalArgumentException("a briefing needs paragraphs");
    }
    paragraphs.forEach(paragraph -> ShownText.require(paragraph, "a briefing paragraph"));
    ShownText.require(prompt, "a briefing prompt");
    if (readingPace == null) {
      throw new IllegalArgumentException("a briefing needs a reading pace");
    }
    paragraphs = List.copyOf(paragraphs);
  }
}
