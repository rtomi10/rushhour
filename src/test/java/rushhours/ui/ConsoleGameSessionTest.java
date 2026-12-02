package rushhours.ui;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.XmlGameStateStoreException;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.score.PlayerScore;
import rushhours.model.vehicle.Vehicle;
import rushhours.persistence.PlayerScoreRepositoryInterface;
import rushhours.persistence.XmlGameStateStoreInterface;
import rushhours.service.game.engine.GameEngine;

/**
 * A ConsoleGameSession játékmenetének tesztjei.
 */
public class ConsoleGameSessionTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(ConsoleGameSessionTest.class);

  private PrintStream originalOut;
  private ByteArrayOutputStream capturedOutput;

  /**
   * Minden teszt előtt átirányítja a konzol kimenetét,
   * hogy a kiírt szöveg ellenőrizhető legyen.
   */
  @BeforeEach
  public void setUp() {
    originalOut = System.out;
    capturedOutput = new ByteArrayOutputStream();

    System.setOut(new PrintStream(
            capturedOutput,
            true,
            StandardCharsets.UTF_8
    ));
  }

  @AfterEach
  public void restoreConsole() {
    System.setOut(originalOut);
  }

  private String getOutput() {
    return capturedOutput.toString(StandardCharsets.UTF_8);
  }

  private Board createPlayableBoard() {
    return new Board(
            2,
            4,
            List.of(
                    new Vehicle(
                            'A',
                            new Position(0, 1),
                            2,
                            Orientation.HORIZONTAL
                    ),
                    new Vehicle(
                            'B',
                            new Position(1, 1),
                            2,
                            Orientation.HORIZONTAL
                    )
            ),
            List.of(new Exit(0, ExitEnum.RIGHT))
    );
  }

  private ConsoleGameSession createSession(
          String input,
          PlayerScoreRepositoryInterface scoreRepository,
          XmlGameStateStoreInterface gameStateStore
  ) {
    return new ConsoleGameSession(
            new Scanner(input),
            new GameEngine(),
            new BoardRenderer(),
            gameStateStore,
            new ConsoleScoreboard(scoreRepository)
    );
  }

  @Test
  public void testReturnsToMenuAndPreservesPreviousSave() {
    Board board = createPlayableBoard();
    Board previousSavedBoard = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    ConsoleGameSession session =
            createSession("Anna\nq\n", scoreRepository, gameStateStore);

    Board returnedSavedBoard =
            session.start(board, board, previousSavedBoard);

    Assertions.assertSame(previousSavedBoard, returnedSavedBoard);

    LOGGER.info(
            "A játékmenet visszatért a menübe, és megőrizte a korábbi mentést."
    );
  }

  @Test
  public void testSaveCommandWritesXmlAndReturnsSavedBoard() {
    Board board = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    ConsoleGameSession session =
            createSession("Anna\ns\nq\n", scoreRepository, gameStateStore);

    Board returnedSavedBoard = session.start(board, board, null);

    verify(gameStateStore).save(board, Path.of("saved-game.xml"));
    Assertions.assertSame(board, returnedSavedBoard);
    Assertions.assertTrue(
            getOutput().contains(
                    "A játékállás XML-fájlba mentése sikerült."
            )
    );

    LOGGER.info("A játékmenet XML-fájlba mentette az aktuális állást.");
  }

  @Test
  public void testPreservesPreviousSaveWhenXmlSaveFails() {
    Board board = createPlayableBoard();
    Board previousSavedBoard = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    Mockito.doThrow(
            new XmlGameStateStoreException("Teszt mentési hiba")
    ).when(gameStateStore).save(
            board,
            Path.of("saved-game.xml")
    );

    ConsoleGameSession session =
            createSession("Anna\ns\nq\n", scoreRepository, gameStateStore);

    Board returnedSavedBoard =
            session.start(board, board, previousSavedBoard);

    Assertions.assertSame(previousSavedBoard, returnedSavedBoard);
    Assertions.assertTrue(
            getOutput().contains("A játékállás mentése nem sikerült.")
    );

    LOGGER.info("A játékmenet kezelte az XML-mentés hibáját.");
  }

  @Test
  public void testRejectsInvalidMoveFormat() {
    Board board = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    ConsoleGameSession session =
            createSession(
                    "Anna\nrossz lépés\nq\n",
                    scoreRepository,
                    gameStateStore
            );

    session.start(board, board, null);

    Assertions.assertTrue(
            getOutput().contains("A lépés formátuma például: a3 -> c3")
    );

    LOGGER.info("A játékmenet jelezte a hibás lépésformátumot.");
  }

  @Test
  public void testRejectsCoordinateOutsideBoard() {
    Board board = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    ConsoleGameSession session =
            createSession(
                    "Anna\nz99 -> a1\nq\n",
                    scoreRepository,
                    gameStateStore
            );

    session.start(board, board, null);

    Assertions.assertTrue(
            getOutput().contains("A pozíció nincs a táblán.")
    );

    LOGGER.info("A játékmenet elutasította a táblán kívüli koordinátát.");
  }

  /**
   * Hibás koordinátaként kezeli a túl nagy sorszámot, és nem áll le.
   */
  @Test
  public void testRejectsCoordinateWithTooLargeRow() {
    Board board = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    ConsoleGameSession session = createSession(
            "Anna\na99999999999999999999 -> b1\nq\n",
            scoreRepository,
            gameStateStore
    );

    session.start(board, board, null);

    Assertions.assertTrue(
            getOutput().contains("A sor száma túl nagy.")
    );

    LOGGER.info("A játékmenet elutasította a túl nagy sorszámot.");
  }

  @Test
  public void testPerformsAiMoveAfterPlayerMove() {
    Board board = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    ConsoleGameSession session =
            createSession(
                    "Anna\nb1 -> a1\nq\n",
                    scoreRepository,
                    gameStateStore
            );

    session.start(board, board, null);

    Assertions.assertTrue(getOutput().contains("A gép lépett:"));

    LOGGER.info("A játékos lépése után a gép is lépett.");
  }

  @Test
  public void testRecordsPlayerWin() {
    Board board = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    when(scoreRepository.getHighScores()).thenReturn(List.of());

    ConsoleGameSession session =
            createSession(
                    "Anna\nb1 -> c1\n",
                    scoreRepository,
                    gameStateStore
            );

    session.start(board, board, null);

    verify(scoreRepository).recordWin("Anna");
    Assertions.assertTrue(
            getOutput().contains("Anna nyert, az A autó kijutott.")
    );

    LOGGER.info("A játékmenet rögzítette a játékos győzelmét.");
  }

  @Test
  public void testRepromptsWhenPlayerNameIsTooLong() {
    Board board = createPlayableBoard();

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    when(scoreRepository.getHighScores()).thenReturn(List.of());

    String tooLongName =
            "a".repeat(PlayerScore.MAX_NAME_LENGTH + 1);

    ConsoleGameSession session = createSession(
            tooLongName + "\nAnna\nb1 -> c1\n",
            scoreRepository,
            gameStateStore
    );

    session.start(board, board, null);

    Assertions.assertTrue(
            getOutput().contains("A név legfeljebb 255 karakter lehet.")
    );
    verify(scoreRepository).recordWin("Anna");

    LOGGER.info(
            "A játékmenet új nevet kért a túl hosszú név után."
    );
  }
}