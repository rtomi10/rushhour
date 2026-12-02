package rushhours.service.parser;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.MapParserException;


/**
 * A MapValidator hibás pályabemenetek kezelését teszteli.
 */

public class MapValidatorTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(MapValidatorTest.class);

  private final MapValidator validator = new MapValidator();

  /**
   * A null bemenetet hiányos pályaként kell elutasítani.
   */

  @Test
  public void testRejectsNullMapLines() {
    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> validator.validateMap(null)
    );

    Assertions.assertEquals(
            "A pályafájl hiányos.",
            exception.getMessage()
    );

    LOGGER.info("A MapValidator elutasította a null bemenetet.");
  }

  /**
   * Négy sornál rövidebb pályafájlt hiányosként kell elutasítani.
   */

  @Test
  public void testRejectsMapWithTooFewLines() {
    List<String> mapLines = List.of(
            "a b c d",
            "  +--------+",
            "1 |A A . . E"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> validator.validateMap(mapLines)
    );

    Assertions.assertEquals(
            "A pályafájl hiányos.",
            exception.getMessage()
    );

    LOGGER.info("A MapValidator elutasította a túl rövid pályafájlt.");
  }

  /**
   * Eltérő felső és alsó keret esetén a pályát el kell utasítani.
   */
  
  @Test
  public void testRejectsDifferentTopAndBottomBorders() {
    List<String> mapLines = List.of(
            "a b c d",
            "  +--------+",
            "1 |A A . . E",
            "2E|B B . . |",
            "  +-------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> validator.validateMap(mapLines)
    );

    Assertions.assertEquals(
            "A felső és alsó keret nem egyezik.",
            exception.getMessage()
    );

    LOGGER.warn("A MapValidator elutasította az eltérő kereteket.");
  }

  /**
   * Elutasítja a nem sorrendben megadott oszlopfeliratokat.
   */

  @Test
  public void testRejectsColumnLabelsOutOfOrder() {
    List<String> mapLines = List.of(
            "a b d c",
            "  +--------+",
            "1E|. . . . |",
            "2 |. . . . E",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> validator.validateMap(mapLines)
    );

    Assertions.assertEquals(
            "Az oszlopfeliratoknak a-tól kezdve, "
                    + "sorrendben kell következniük.",
            exception.getMessage()
    );

    LOGGER.info("A MapValidator elutasította a rendezetlen oszlopfeliratokat.");
  }

  /**
   * Elutasítja a 26 oszlopnál szélesebb pályát.
   */

  @Test
  public void testRejectsMapWithMoreThan26Columns() {
    String border = "  +" + "-".repeat(54) + "+";
    String row = "1 |" + ". ".repeat(27) + "|";

    List<String> mapLines = List.of(
            "a",
            border,
            row,
            border
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> validator.validateMap(mapLines)
    );

    Assertions.assertEquals(
            "A tábla legfeljebb 26 oszlop széles lehet.",
            exception.getMessage()
    );

    LOGGER.info("A MapValidator elutasította a 27 oszlopos pályát.");
  }

  /**
   * Elfogadja a nagybetűs oszlopfejléceket is.
   */

  @Test
  public void testAcceptsUppercaseColumnLabels() {
    List<String> mapLines = List.of(
            "A B C D",
            "  +--------+",
            "1E|. . . . |",
            "2 |. . . . E",
            "  +--------+"
    );

    Assertions.assertDoesNotThrow(
            () -> validator.validateMap(mapLines)
    );

    LOGGER.info("A MapValidator elfogadta a nagybetűs oszlopfejlécet.");
  }
}