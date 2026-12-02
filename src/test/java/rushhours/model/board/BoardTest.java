package rushhours.model.board;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.BoardException;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * A Board létrehozásának és invariánsainak tesztjei.
 */

class BoardTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(BoardTest.class);

  // A tesztekben használt egyszerű, kétmezős vízszintes jármű.
  private static Vehicle vehicle(char id, int row, int column) {
    return new Vehicle(
            id,
            new Position(row, column),
            2,
            Orientation.HORIZONTAL
    );
  }

  @Test
  void rejectsNonPositiveDimensions() {
    // A sornak és az oszlopnak is pozitívnak kell lennie.
    assertThrows(
            BoardException.class,
            () -> new Board(0, 6, List.of(), List.of())
    );
    assertThrows(
            BoardException.class,
            () -> new Board(6, 0, List.of(), List.of())
    );

    LOGGER.info("A Board elutasította a nem pozitív méreteket.");
  }

  @Test
  void rejectsNullVehicleAndExitLists() {
    // Egyik lista sem lehet null.
    assertThrows(
            BoardException.class,
            () -> new Board(6, 6, null, List.of())
    );
    assertThrows(
            BoardException.class,
            () -> new Board(6, 6, List.of(), null)
    );

    LOGGER.info("A Board elutasította a null listákat.");
  }

  @Test
  void rejectsNullElementsInVehicleAndExitLists() {
    // A singletonList null elemet is képes tartalmazni.
    assertThrows(
            BoardException.class,
            () -> new Board(
                    6,
                    6,
                    Collections.singletonList(null),
                    List.of()
            )
    );
    assertThrows(
            BoardException.class,
            () -> new Board(
                    6,
                    6,
                    List.of(),
                    Collections.singletonList(null)
            )
    );

    LOGGER.info("A Board elutasította a null listaelemeket.");
  }

  @Test
  void rejectsExitOutsideBoard() {
    // A 6 soros tábla érvényes sorai 0-tól 5-ig tartanak.
    assertThrows(
            BoardException.class,
            () -> new Board(
                    6,
                    6,
                    List.of(),
                    List.of(new Exit(6, ExitEnum.RIGHT))
            )
    );

    LOGGER.info("A Board elutasította a táblán kívüli kijáratot.");
  }

  @Test
  void rejectsUnsupportedExitedVehicleId() {
    // Csak az A vagy a B céljármű kijutását lehet rögzíteni.
    assertThrows(
            BoardException.class,
            () -> new Board(6, 6, List.of(), List.of(), 'C')
    );

    LOGGER.info("A Board elutasította az érvénytelen céljármű-azonosítót.");
  }

  @Test
  void rejectsDuplicateVehicleIds() {
    // A két jármű külön helyen áll, de az azonosítójuk megegyezik.
    Vehicle first = vehicle('C', 1, 0);
    Vehicle second = vehicle('C', 3, 0);

    assertThrows(
            BoardException.class,
            () -> new Board(6, 6, List.of(first, second), List.of())
    );

    LOGGER.info("A Board elutasította az ismétlődő járműazonosítót.");
  }

  @Test
  void rejectsVehicleOutsideBoard() {
    // Az 5. oszlopból induló kétmezős autó kilóg a tábláról.
    Vehicle outsideVehicle = vehicle('C', 2, 5);

    assertThrows(
            BoardException.class,
            () -> new Board(
                    6,
                    6,
                    List.of(outsideVehicle),
                    List.of()
            )
    );

    LOGGER.info("A Board elutasította a tábláról kilógó járművet.");
  }

  @Test
  void rejectsOverlappingVehicles() {
    // Az A és a C jármű közös mezőt foglalna el.
    Vehicle first = vehicle('A', 2, 1);
    Vehicle second = vehicle('C', 2, 2);

    assertThrows(
            BoardException.class,
            () -> new Board(6, 6, List.of(first, second), List.of())
    );

    LOGGER.info("A Board elutasította az egymást átfedő járműveket.");
  }

  @Test
  void recordsExitedVehicleAndRejectsOtherIds() {
    Board board = new Board(6, 6, List.of(), List.of(), 'A');

    assertTrue(board.hasExited('A'));
    assertFalse(board.hasExited('B'));
    assertFalse(board.hasExited('C'));

    LOGGER.info("A Board helyesen tartja nyilván a kijutott járművet.");
  }

  @Test
  void rejectsExitedVehicleStillOnBoard() {
    Vehicle target = vehicle('A', 2, 1);

    assertThrows(
            BoardException.class,
            () -> new Board(
                    6,
                    6,
                    List.of(target),
                    List.of(new Exit(2, ExitEnum.RIGHT)),
                    'A'
            )
    );

    LOGGER.info("A Board elutasította a táblán maradó kijutott járművet.");
  }

  @Test
  void returnsUnmodifiableVehicleAndExitLists() {
    Board board = new Board(
            6,
            6,
            List.of(vehicle('A', 2, 1)),
            List.of(new Exit(2, ExitEnum.RIGHT))
    );

    // A Board listáit kívülről nem lehet módosítani.
    assertThrows(
            UnsupportedOperationException.class,
            () -> board.getVehicles().add(vehicle('C', 4, 1))
    );
    assertThrows(
            UnsupportedOperationException.class,
            () -> board.getExits().add(new Exit(4, ExitEnum.LEFT))
    );

    LOGGER.info("A Board listái kívülről nem módosíthatók.");
  }
}