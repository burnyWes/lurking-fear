package lurkingfear.game.application;

import static org.assertj.core.api.Assertions.assertThat;

import lurkingfear.game.domain.FieldNumber;
import lurkingfear.game.domain.Mood;
import lurkingfear.game.domain.StoryLevel;
import org.junit.jupiter.api.Test;

class SpokenFieldsTest {

  @Test
  void the_field_of_level_one_shows_the_way_to_the_lift_and_warns_of_what_blocks_it() {
    assertThat(SpokenFields.of(StoryLevel.ONE, FieldNumber.of(1), Mood.SCARY).text())
        .isEqualTo(
            "Ich muss hier raus. Geradeaus, bis der Gang endet, dann rechts den langen Flur"
                + " hinunter bis zum Fahrstuhl. Aber vorhin stand etwas vor meiner Tür und hat"
                + " geatmet. Wenn es mir in den Weg kommt, muss ich mich wehren. Ich schaffe"
                + " das.");
    assertThat(SpokenFields.of(StoryLevel.ONE, FieldNumber.of(1), Mood.CUTE).text())
        .isEqualTo(
            "Ich muss hier raus. Geradeaus, bis der Gang endet, dann rechts den langen Flur"
                + " hinunter bis zum Fahrstuhl. Aber vorhin stand etwas vor meiner Tür und hat"
                + " geschnaubt. Wenn es mich verknuddeln will, muss ich mich wehren. Ich"
                + " schaffe das.");
  }

  @Test
  void the_first_field_of_level_three_heads_for_the_main_entrance() {
    assertThat(SpokenFields.of(StoryLevel.THREE, FieldNumber.of(1), Mood.SCARY).text())
        .isEqualTo(
            "Geschafft, ich bin im Erdgeschoss. Jetzt schleunigst zum Haupteingang und raus"
                + " hier.");
    assertThat(SpokenFields.of(StoryLevel.THREE, FieldNumber.of(1), Mood.CUTE).text())
        .isEqualTo(
            "Geschafft, ich bin im Erdgeschoss. Jetzt schnell zum Haupteingang und raus hier,"
                + " bevor mich jemand verknuddelt.");
  }

  @Test
  void the_second_field_of_level_three_sends_you_for_the_cellar_key() {
    assertThat(SpokenFields.of(StoryLevel.THREE, FieldNumber.of(2), Mood.SCARY).text())
        .isEqualTo(
            "Mist, der Haupteingang ist verbarrikadiert. Hier komme ich nicht raus. Im Keller"
                + " gibt es noch eine Hintertür, aber dafür brauche ich den Kellerschlüssel."
                + " Der sollte im Pförtnerbüro zu finden sein.");
    assertThat(SpokenFields.of(StoryLevel.THREE, FieldNumber.of(2), Mood.CUTE).text())
        .isEqualTo(
            "Mist, der Haupteingang ist mit Kuscheltieren zugestapelt. Hier komme ich nicht"
                + " raus. Im Keller gibt es noch eine Hintertür, aber dafür brauche ich den"
                + " Kellerschlüssel. Der sollte im Pförtnerbüro zu finden sein.");
  }
}
