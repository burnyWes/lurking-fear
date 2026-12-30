package lurkingfear.game.infrastructure.page;

import lurkingfear.game.domain.Angle;
import lurkingfear.game.domain.Combination;

final class SafeDial {

  private static final int NOTCH_SPACING = 40;
  private static final int FIRST_NOTCH_X = 100 - NOTCH_SPACING;
  private static final String SHADOWED_WHEEL =
      "<svg viewBox=\"0 0 200 240\" aria-hidden=\"true\">"
          + "<defs><radialGradient id=\"safe-shadow\" cx=\"40%\" cy=\"35%\" r=\"70%\">"
          + "<stop offset=\"0%\" style=\"stop-color: var(--wall-shade)\"/>"
          + "<stop offset=\"100%\" style=\"stop-color: var(--surface)\"/>"
          + "</radialGradient></defs>"
          + "<circle cx=\"100\" cy=\"100\" r=\"90\" style=\"fill: url(#safe-shadow);"
          + " stroke: var(--ink); stroke-opacity: 0.35; stroke-width: 3\"/>";
  private static final String MARK =
      "<line x1=\"100\" y1=\"72\" x2=\"100\" y2=\"18\""
          + " style=\"stroke: var(--ink); stroke-width: 6; stroke-linecap: round\"/>";
  private static final String KNOB =
      "<circle cx=\"100\" cy=\"100\" r=\"22\" style=\"fill: var(--surface);"
          + " stroke: var(--ink); stroke-opacity: 0.35; stroke-width: 3\"/>";

  private SafeDial() {}

  static String drawn(Angle mark, int locked) {
    StringBuilder drawing = new StringBuilder(SHADOWED_WHEEL);
    drawing
        .append("<g transform=\"rotate(")
        .append(Math.round(mark.degrees()))
        .append(" 100 100)\">")
        .append(MARK)
        .append("</g>")
        .append(KNOB);
    for (int place = 0; place < Combination.LENGTH; place++) {
      drawing.append(notch(place, place < locked));
    }
    return drawing.append("</svg>").toString();
  }

  private static String notch(int place, boolean filled) {
    return "<circle cx=\""
        + (FIRST_NOTCH_X + place * NOTCH_SPACING)
        + "\" cy=\"222\" r=\"9\" style=\"fill: "
        + (filled ? "var(--accent)" : "none")
        + "; stroke: var(--ink); stroke-width: 3\"/>";
  }
}
