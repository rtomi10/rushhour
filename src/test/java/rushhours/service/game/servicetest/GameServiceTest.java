package rushhours.service.game.servicetest;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.BoardException;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Move;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;
import rushhours.service.game.service.GameService;
import rushhours.service.game.service.GameServiceInterface;



/**
 * A GameService lépéskezelését és játékszabályait ellenőrző teszteket tartalmazza.
 */

public class GameServiceTest {

  // A tesztek lépéseit és eredményeit ezzel naplózzuk.
  private static final Logger LOGGER =
          LoggerFactory.getLogger(GameServiceTest.class);

  private GameServiceInterface serviceUnderTest;
  private Board originalBoard;

  /**
   * Minden teszt előtt létrehozza az alap táblát és inicializálja a vizsgált GameService-t.
   */

  @BeforeEach
  public void setUp() {
    Vehicle vehicleB = new Vehicle(
            'B',
            new Position(5, 0), // 6. sor, A oszlop
            2,
            Orientation.HORIZONTAL
    );

    originalBoard = new Board(
            6,
            12,
            List.of(vehicleB),
            List.of()
    );

    serviceUnderTest = new GameService();
  }

  @Test
  public void testMoveVehicleMovesHorizontally() {
    Position from = new Position(5, 1); // b6
    Position to = new Position(5, 3);   // d6

    LOGGER.info("Vízszintes járműmozgás tesztelése: b6 -> d6.");

    Board movedBoard =
            serviceUnderTest.moveVehicle(originalBoard, from, to);

    Vehicle movedVehicle = movedBoard.getVehicles().get(0);

    Assertions.assertEquals('B', movedVehicle.getId());
    Assertions.assertEquals(5, movedVehicle.getPosition().getRow());
    Assertions.assertEquals(2, movedVehicle.getPosition().getColumn());

    // A régi tábla járműve továbbra is az A oszlopnál kezdődik.
    Assertions.assertEquals(
            0,
            originalBoard.getVehicles().get(0).getPosition().getColumn()
    );

    LOGGER.info("A vízszintes mozgás sikeres, az eredeti tábla változatlan.");
  }

  /**
   * Ellenőrzi, hogy a függőleges jármű elmozdul,
   * miközben a másik jármű pozíciója változatlan marad.
   */

  @Test
  public void testMovesVerticalVehicleAndLeavesOtherVehicleUnchanged() {
    Vehicle verticalVehicle = new Vehicle(
            'B',
            new Position(0, 0),
            2,
            Orientation.VERTICAL
    );
    Vehicle otherVehicle = new Vehicle(
            'C',
            new Position(4, 4),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(verticalVehicle, otherVehicle),
            List.of()
    );

    Board movedBoard = serviceUnderTest.moveVehicle(
            board,
            new Position(0, 0),
            new Position(1, 0)
    );

    Vehicle movedVehicle = movedBoard.getVehicles().stream()
            .filter(vehicle -> vehicle.getId() == 'B')
            .findFirst()
            .orElseThrow();
    Vehicle unchangedVehicle = movedBoard.getVehicles().stream()
            .filter(vehicle -> vehicle.getId() == 'C')
            .findFirst()
            .orElseThrow();

    Assertions.assertEquals(new Position(1, 0), movedVehicle.getPosition());
    Assertions.assertEquals(new Position(4, 4), unchangedVehicle.getPosition());

    LOGGER.info("A függőleges jármű elmozdult, a másik jármű helyben maradt.");
  }

  @Test
  public void testRejectsVerticalMoveForHorizontalVehicle() {
    Position from = new Position(5, 1); // b6
    Position to = new Position(4, 1);   // b5

    LOGGER.info("Függőleges mozgás elutasításának tesztelése.");

    BoardException exception = Assertions.assertThrows(
            BoardException.class,
            () -> serviceUnderTest.moveVehicle(originalBoard, from, to)
    );

    Assertions.assertEquals(
            "Ez a jármű csak vízszintesen mozgatható.",
            exception.getMessage()
    );

    LOGGER.warn("A program helyesen elutasította a függőleges mozgást: {}",
            exception.getMessage());
  }

  @Test
  public void testRejectsMoveBlockedByAnotherVehicle() {
    Vehicle vehicleB = new Vehicle(
            'B',
            new Position(5, 0),
            2,
            Orientation.HORIZONTAL
    );

    Vehicle vehicleC = new Vehicle(
            'C',
            new Position(5, 3),
            2,
            Orientation.HORIZONTAL
    );

    Board boardWithBlocker = new Board(
            6,
            12,
            List.of(vehicleB, vehicleC),
            List.of()
    );

    Position from = new Position(5, 1); // b6
    Position to = new Position(5, 3);   // d6

    LOGGER.info("Másik jármű által blokkolt mozgás tesztelése.");

    BoardException exception = Assertions.assertThrows(
            BoardException.class,
            () -> serviceUnderTest.moveVehicle(
                    boardWithBlocker,
                    from,
                    to
            )
    );

    Assertions.assertEquals(
            "Egy másik jármű útban van.",
            exception.getMessage()
    );

    LOGGER.warn("A program helyesen elutasította a blokkolt mozgást: {}",
            exception.getMessage());
  }

  @Test
  public void testTargetVehicleExitsThroughRightSide() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(2, 10),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carA),
            List.of(new Exit(2, ExitEnum.RIGHT))
    );

    LOGGER.info("Az A jármű jobb oldali kijáratának tesztelése.");

    Assertions.assertTrue(serviceUnderTest.canExit(board, 'A'));

    LOGGER.info("Az A jármű elérte a saját jobb oldali kijáratát.");
  }

  @Test
  public void testTargetVehicleExitsThroughLeftSide() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(2, 0),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carA),
            List.of(new Exit(2, ExitEnum.LEFT))
    );

    LOGGER.info("Az A jármű bal oldali kijáratának tesztelése.");

    Assertions.assertTrue(serviceUnderTest.canExit(board, 'A'));

    LOGGER.info("Az A jármű elérte a saját bal oldali kijáratát.");
  }

  @Test
  public void testTargetVehicleCannotExitBeforeReachingEdge() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(2, 9),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carA),
            List.of(new Exit(2, ExitEnum.RIGHT))
    );

    LOGGER.info("Annak tesztelése, hogy az A még nem érte el a kijáratot.");

    Assertions.assertFalse(serviceUnderTest.canExit(board, 'A'));

    LOGGER.info("Az A még nem érte el a jobb oldali kijáratot.");
  }

  @Test
  public void testOpponentVehicleExitsThroughLeftSide() {
    Vehicle carB = new Vehicle(
            'B',
            new Position(2, 0),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carB),
            List.of(new Exit(2, ExitEnum.LEFT))
    );

    LOGGER.info("A B jármű bal oldali kijáratának tesztelése.");

    Assertions.assertTrue(serviceUnderTest.canExit(board, 'B'));

    LOGGER.info("A B jármű elérte a saját bal oldali kijáratát.");
  }

  @Test
  public void testOpponentVehicleCannotExitBeforeReachingLeftEdge() {
    Vehicle carB = new Vehicle(
            'B',
            new Position(2, 1),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carB),
            List.of(new Exit(2, ExitEnum.LEFT))
    );

    LOGGER.info("Annak tesztelése, hogy a B még nem érte el a kijáratot.");

    Assertions.assertFalse(serviceUnderTest.canExit(board, 'B'));

    LOGGER.info("A B még nem érte el a bal oldali kijáratot.");
  }

  @Test
  public void testReachingExitDoesNotMeanVehicleHasExitedYet() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(2, 10),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carA),
            List.of(new Exit(2, ExitEnum.RIGHT))
    );

    LOGGER.info("A kijárat elérése és a tényleges kijutás szétválasztásának tesztelése.");

    Assertions.assertTrue(serviceUnderTest.canExit(board, 'A'));
    Assertions.assertFalse(serviceUnderTest.hasExited(board, 'A'));

    LOGGER.info("A céljármű elérte a kijáratot, de a kijutása még nincs rögzítve.");
  }

  @Test
  public void testExitVehicleRemovesAndRecordsTargetVehicle() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(2, 10),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carA),
            List.of(new Exit(2, ExitEnum.RIGHT))
    );

    LOGGER.info("A céljármű kijuttatásának és eltávolításának tesztelése.");

    Board exitedBoard = serviceUnderTest.exitVehicle(board, 'A');

    Assertions.assertTrue(serviceUnderTest.hasExited(exitedBoard, 'A'));
    Assertions.assertTrue(exitedBoard.getVehicles().isEmpty());

    // Az eredeti tábla változatlan marad.
    Assertions.assertFalse(serviceUnderTest.hasExited(board, 'A'));
    Assertions.assertEquals(1, board.getVehicles().size());

    LOGGER.info("A kijutás rögzült, a céljármű eltűnt az új tábláról.");
  }

  /**
   * Ellenőrzi, hogy a hasExited null tábla esetén kivételt dob.
   */
  @Test
  public void testHasExitedRejectsNullBoard() {
    BoardException exception = Assertions.assertThrows(
            BoardException.class,
            () -> serviceUnderTest.hasExited(null, 'A')
    );

    Assertions.assertEquals(
            "A tábla nem lehet null.",
            exception.getMessage()
    );

    LOGGER.info("A hasExited elutasította a null táblát.");
  }

  @Test
  public void testRejectsExitBeforeTargetReachesExit() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(2, 9),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            6,
            12,
            List.of(carA),
            List.of(new Exit(2, ExitEnum.RIGHT))
    );

    LOGGER.info("Túl korai kijutási kísérlet elutasításának tesztelése.");

    BoardException exception = Assertions.assertThrows(
            BoardException.class,
            () -> serviceUnderTest.exitVehicle(board, 'A')
    );

    LOGGER.warn("A program helyesen elutasította a kijutási kísérletet: {}",
            exception.getMessage());
  }

  @Test
  public void testTargetVehicleDoesNotExitThroughWrongSide() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(2, 0),
            2,
            Orientation.HORIZONTAL
    );

    // A jármű a bal szélen áll, de a kijárata a jobb oldalon van.
    Board board = new Board(
            6,
            12,
            List.of(carA),
            List.of(new Exit(2, ExitEnum.RIGHT))
    );

    LOGGER.info("Az A rossz oldali kijáratának tesztelése.");

    Assertions.assertFalse(serviceUnderTest.canExit(board, 'A'));

    LOGGER.info("Az A nem jutott ki a rossz oldali kijáraton.");
  }

  @Test
  public void testOpponentVehicleDoesNotExitThroughWrongSide() {
    Vehicle carB = new Vehicle(
            'B',
            new Position(2, 10),
            2,
            Orientation.HORIZONTAL
    );

    // A jármű a jobb szélen áll, de a kijárata a bal oldalon van.
    Board board = new Board(
            6,
            12,
            List.of(carB),
            List.of(new Exit(2, ExitEnum.LEFT))
    );

    LOGGER.info("A B rossz oldali kijáratának tesztelése.");

    Assertions.assertFalse(serviceUnderTest.canExit(board, 'B'));

    LOGGER.info("A B nem jutott ki a rossz oldali kijáraton.");
  }

  @Test
  public void testListsLegalMovesForHorizontalVehicle() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(0, 1),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            1,
            5,
            List.of(carA),
            List.of()
    );

    LOGGER.info("Vízszintes jármű szabályos lépéseinek tesztelése.");

    List<Move> moves = serviceUnderTest.getLegalMoves(board).get('A');

    Assertions.assertNotNull(moves);
    Assertions.assertEquals(
            List.of(0, 2, 3),
            moves.stream()
                    .map(move -> move.to().getColumn())
                    .toList()
    );

    LOGGER.info("A vízszintes jármű szabályos lépései megfelelőek.");
  }

  @Test
  public void testDoesNotListMovesBlockedByAnotherVehicle() {
    Vehicle carA = new Vehicle(
            'A',
            new Position(0, 1),
            2,
            Orientation.HORIZONTAL
    );

    Vehicle carC = new Vehicle(
            'C',
            new Position(0, 3),
            2,
            Orientation.HORIZONTAL
    );

    Board board = new Board(
            1,
            5,
            List.of(carA, carC),
            List.of()
    );

    LOGGER.info("Akadályozott jármű szabályos lépéseinek tesztelése.");

    List<Move> targetMoves = serviceUnderTest.getLegalMoves(board).get('A');

    Assertions.assertNotNull(targetMoves);
    Assertions.assertEquals(
            List.of(0),
            targetMoves.stream()
                    .map(move -> move.to().getColumn())
                    .toList()
    );
    Assertions.assertFalse(
            serviceUnderTest.getLegalMoves(board).containsKey('C')
    );

    LOGGER.info("A járművek lépéslistája figyelembe veszi az akadályt.");
  }

  @Test
  public void testListsLegalMovesForVerticalVehicle() {
    Vehicle carB = new Vehicle(
            'B',
            new Position(1, 0),
            2,
            Orientation.VERTICAL
    );

    Board board = new Board(
            5,
            1,
            List.of(carB),
            List.of()
    );

    LOGGER.info("Függőleges jármű szabályos lépéseinek tesztelése.");

    List<Move> moves = serviceUnderTest.getLegalMoves(board).get('B');

    Assertions.assertNotNull(moves);
    Assertions.assertEquals(
            List.of(0, 2, 3),
            moves.stream()
                    .map(move -> move.to().getRow())
                    .toList()
    );

    LOGGER.info("A függőleges jármű szabályos lépései megfelelőek.");
  }

  /**
   * Ellenőrzi, hogy a szolgáltatás elutasítja a táblán kívüli célpozíciót.
   */
  @Test
  public void testRejectsDestinationOutsideBoard() {
    Position from = new Position(5, 1);
    Position to = new Position(5, 12);

    BoardException exception = Assertions.assertThrows(
            BoardException.class,
            () -> serviceUnderTest.moveVehicle(originalBoard, from, to)
    );

    Assertions.assertEquals(
            "A megadott pozíció nincs a táblán.",
            exception.getMessage()
    );

    LOGGER.info("A GameService elutasította a táblán kívüli célpozíciót.");
  }
}