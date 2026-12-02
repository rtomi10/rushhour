package rushhours.model.modelvalue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.PlayerScoreException;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.score.PlayerScore;
import rushhours.model.vehicle.Vehicle;


/**
 * A modell értékobjektumainak egyenlőségét és szöveges alakját ellenőrzi.
 */

class ModelValueObjectTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(ModelValueObjectTest.class);

  /**
   * Ellenőrzi, hogy a pozíciók egyenlőségét a koordinátáik határozzák meg.
   */

  @Test
  void positionsUseTheirCoordinatesForEquality() {
    Position first = new Position(2, 3);
    Position equalPosition = new Position(2, 3);
    Position differentPosition = new Position(3, 2);

    assertEquals(first, equalPosition);
    assertEquals(first.hashCode(), equalPosition.hashCode());
    assertNotEquals(first, differentPosition);
    assertTrue(first.toString().contains("row=2"));

    LOGGER.info("A Position érték szerinti összehasonlítása működik.");
  }

  /**
   * Ellenőrzi, hogy a járművek egyenlőségét a tulajdonságaik határozzák meg.
   */

  @Test
  void vehiclesUseTheirPropertiesForEquality() {
    Vehicle first = new Vehicle(
            'A',
            new Position(2, 3),
            2,
            Orientation.HORIZONTAL
    );
    Vehicle equalVehicle = new Vehicle(
            'A',
            new Position(2, 3),
            2,
            Orientation.HORIZONTAL
    );
    Vehicle differentVehicle = new Vehicle(
            'A',
            new Position(2, 4),
            2,
            Orientation.HORIZONTAL
    );

    assertEquals(first, equalVehicle);
    assertEquals(first.hashCode(), equalVehicle.hashCode());
    assertNotEquals(first, differentVehicle);
    assertTrue(first.toString().contains("id=A"));

    LOGGER.info("A Vehicle érték szerinti összehasonlítása működik.");
  }

  /**
   * Ellenőrzi, hogy a kijáratokat a soruk és az oldaluk különbözteti meg.
   */

  @Test
  void exitsUseTheirRowAndSideForEquality() {
    Exit first = new Exit(2, ExitEnum.RIGHT);
    Exit equalExit = new Exit(2, ExitEnum.RIGHT);
    Exit differentExit = new Exit(2, ExitEnum.LEFT);

    assertEquals(first, equalExit);
    assertEquals(first.hashCode(), equalExit.hashCode());
    assertNotEquals(first, differentExit);
    assertTrue(first.toString().contains("RIGHT"));
    LOGGER.info("Az Exit érték szerinti összehasonlítása működik.");
  }

  @Test
  public void testRejectsPlayerNameLongerThan255Characters() {
    String tooLongName =
            "a".repeat(PlayerScore.MAX_NAME_LENGTH + 1);

    PlayerScoreException exception = Assertions.assertThrows(
            PlayerScoreException.class,
            () -> new PlayerScore(tooLongName, 0)
    );

    Assertions.assertEquals(
            "A játékos neve legfeljebb 255 karakter lehet.",
            exception.getMessage()
    );
  }

  /**
   * Ellenőrzi, hogy a megengedett maximális hosszúságú név elfogadható.
   */

  @Test
  void acceptsPlayerNameAtMaximumLength() {
    String name = "a".repeat(PlayerScore.MAX_NAME_LENGTH);

    PlayerScore score = new PlayerScore(name, 0);

    assertEquals(name, score.getPlayerName());

    LOGGER.info("A PlayerScore elfogadta a 255 karakteres nevet.");
  }
}