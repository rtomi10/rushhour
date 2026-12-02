package rushhours.service.parser;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.MapParserException;
import rushhours.model.board.Board;
import rushhours.model.movement.Orientation;
import rushhours.model.vehicle.Vehicle;


/**
 * A pályák elfogadását és hibás tartalmuk elutasítását teszteli.
 */

public class MapParserTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(MapParserTest.class);

  private final MapParser parser = new MapParser();

  /**
   * Ellenőrzi, hogy a parser helyesen feldolgoz egy érvényes pályát.
   */

  @Test
  public void testParsesValidMapWithHorizontalA() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1 |A A . . E",
            "2E|B B . . |",
            "  +--------+"
    );

    Board board = parser.parseMap(mapLines);

    Vehicle target = board.getVehicles().get(0);

    Vehicle targetB = board.getVehicles().stream()
            .filter(vehicle -> vehicle.getId() == 'B')
            .findFirst()
            .orElseThrow();

    Assertions.assertEquals(
            Orientation.HORIZONTAL,
            targetB.getOrientation()
    );

    Assertions.assertEquals(2, board.getRows());
    Assertions.assertEquals(4, board.getColumns());
    Assertions.assertEquals('A', target.getId());
    Assertions.assertEquals(
            Orientation.HORIZONTAL,
            target.getOrientation()
    );
    Assertions.assertEquals(2, board.getExits().size());

    LOGGER.info("A parser elfogadta az érvényes pályát.");
  }

  /**
   * Ellenőrzi, hogy a parser elutasítja az A jármű nélküli pályát.
   */

  @Test
  public void testRejectsMapWithoutA() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1E|. . . . E",
            "2 |. . . . |",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> parser.parseMap(mapLines)
    );

    Assertions.assertEquals(
            "A pályán nincs A jármű.",
            exception.getMessage()
    );

    LOGGER.warn("A parser elutasította a pályát, mert hiányzik az A.");
  }

  /**
   * Ellenőrzi, hogy a parser elutasítja a függőleges A járművet.
   */

  @Test
  public void testRejectsVerticalA() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1E|A . . . E",
            "2 |A . . . |",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> parser.parseMap(mapLines)
    );

    Assertions.assertEquals(
            "Az A járműnek vízszintesnek kell lennie.",
            exception.getMessage()
    );

    LOGGER.warn("A parser elutasította a függőleges A járművet.");
  }

  /**
   * Ellenőrzi, hogy az A jármű sorában kijáratnak kell lennie.
   */

  @Test
  public void testRejectsTargetVehicleWithoutExitInItsRow() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1 |A A . . |",
            "2E|. . . . E",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> parser.parseMap(mapLines)
    );

    Assertions.assertEquals(
            "Az A jármű sorában nincs kijárat.",
            exception.getMessage()
    );

    LOGGER.warn(
            "A parser elutasította az A sorában kijárat nélküli pályát."
    );
  }

  /**
   * Ellenőrzi, hogy a parser elutasítja a B jármű nélküli pályát.
   */

  @Test
  public void testRejectsMapWithoutB() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1 |A A . . E",
            "2E|. . . . |",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> parser.parseMap(mapLines)
    );

    Assertions.assertEquals(
            "A pályán nincs B jármű.",
            exception.getMessage()
    );
  }

  /**
   * Ellenőrzi, hogy a parser elutasítja a függőleges B járművet.
   */

  @Test
  public void testRejectsVerticalB() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1 |A A B . E",
            "2E|. . B . |",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> parser.parseMap(mapLines)
    );

    Assertions.assertEquals(
            "A B járműnek vízszintesnek kell lennie.",
            exception.getMessage()
    );
  }

  /**
   * Ellenőrzi, hogy a B jármű sorában kijáratnak kell lennie.
   */

  @Test
  public void testRejectsOtherVehicleWithoutExitInItsRow() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1E|A A . . E",
            "2 |B B . . |",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> parser.parseMap(mapLines)
    );

    Assertions.assertEquals(
            "A B jármű sorában nincs kijárat.",
            exception.getMessage()
    );
  }

  /**
   * Elutasítja a pályát, ha A és B ugyanabban a kijárati sorban van.
   */

  @Test
  public void testRejectsTargetsOnSameExitRow() {
    List<String> mapLines = List.of(
            "  a b c d",
            "  +--------+",
            "1E|A A B B E",
            "2 |. . . . |",
            "  +--------+"
    );

    MapParserException exception = Assertions.assertThrows(
            MapParserException.class,
            () -> parser.parseMap(mapLines)
    );

    Assertions.assertEquals(
            "Az A és B céljárműnek külön sorban kell lennie.",
            exception.getMessage()
    );

    LOGGER.warn("A parser elutasította az azonos kijárati sorban lévő céljárműveket.");
  }
}