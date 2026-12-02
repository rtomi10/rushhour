package rushhours.ui;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.score.PlayerScore;
import rushhours.model.vehicle.Vehicle;
import rushhours.persistence.PlayerScoreRepositoryInterface;
import rushhours.persistence.XmlGameStateStoreInterface;

/**
 * A ConsoleUi menüjének és játékmenetének tesztjei.
 */
public class ConsoleUiTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(ConsoleUiTest.class);

  private InputStream originalIn;
  private PrintStream originalOut;
  private ByteArrayOutputStream capturedOutput;

  /**
   * Minden teszt előtt elmenti a konzolfolyamokat és rögzíti a kimenetet.
   */
  @BeforeEach
  public void setUp() {
    originalIn = System.in;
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
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  /**
   * Beállítja az adott teszt szimulált konzolos bemenetét.
   *
   * @param input a teszt bemenete
   */
  private void setInput(String input) {
    System.setIn(new ByteArrayInputStream(
            input.getBytes(StandardCharsets.UTF_8)
    ));
  }

  /**
   * Készít egy egyszerű táblát, amelyen mindkét jármű tud mozogni.
   *
   * @return a két járművet és egy kijáratot tartalmazó tábla
   */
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

  @Test
  public void testNewGameStartsAndReturnsToMainMenu() {
    setInput("2\nAnna\nq\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(createPlayableBoard(), null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);
    int menuCount = output.split("RUSH HOUR", -1).length - 1;

    Assertions.assertTrue(output.contains("Add meg a játékos nevét:"));
    Assertions.assertTrue(output.contains("Lépés (például a3 -> c3)"));
    Assertions.assertTrue(
            menuCount >= 2,
            "A játékmenetből vissza kell térnie a kezdőmenübe."
    );

    LOGGER.info("Az új játék elindult, és visszatért a kezdőmenübe.");
  }

  @Test
  public void testContinueWithoutSavedGameShowsMessage() {
    setInput("1\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    Board newGameBoard = Mockito.mock(Board.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(newGameBoard, null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(output.contains("RUSH HOUR"));
    Assertions.assertTrue(output.contains("Nincs mentett játék"));

    LOGGER.info(
            "A ConsoleUi jelezte, hogy nincs folytatható mentett játék."
    );
  }

  @Test
  public void testRulesScreenReturnsToMenu() {
    setInput("4\nb\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    Board newGameBoard = Mockito.mock(Board.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(newGameBoard, null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(output.contains("Játékszabályok"));
    Assertions.assertTrue(output.contains("vissza a kezdőmenübe"));

    LOGGER.info("A szabályok képernyő visszatért a kezdőmenübe.");
  }

  @Test
  public void testInvalidMenuChoiceShowsError() {
    setInput("x\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    Board newGameBoard = Mockito.mock(Board.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(newGameBoard, null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(output.contains("Érvénytelen választás"));

    LOGGER.info("A ConsoleUi jelezte a hibás menüválasztást.");
  }

  @Test
  public void testMenuCanOpenScoreboard() {
    setInput("3\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    Mockito.when(scoreRepository.getHighScores())
            .thenReturn(List.of());

    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);
    consoleUi.showStartScreen(Mockito.mock(Board.class), null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(output.contains("--- Ranglista ---"));
    Assertions.assertTrue(output.contains("Még nincs mentett eredmény."));

    LOGGER.info("A ConsoleUi a menüből megnyitotta a ranglistát.");
  }

  @Test
  public void testInvalidMoveFormatShowsExample() {
    setInput("2\nAnna\nrossz lépés\nq\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(createPlayableBoard(), null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(
            output.contains("A lépés formátuma például: a3 -> c3")
    );

    LOGGER.info("A ConsoleUi jelezte a hibás lépésformátumot.");
  }

  @Test
  public void testCoordinateOutsideBoardShowsError() {
    setInput("2\nAnna\nz99 -> a1\nq\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(createPlayableBoard(), null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(output.contains("A pozíció nincs a táblán."));

    LOGGER.info("A ConsoleUi elutasította a táblán kívüli koordinátát.");
  }

  @Test
  public void testIllegalMoveShowsGameRuleError() {
    setInput("2\nAnna\nb1 -> b2\nq\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(createPlayableBoard(), null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(output.contains("Érvénytelen lépés"));
    Assertions.assertTrue(
            output.contains("csak vízszintesen mozgatható")
    );

    LOGGER.info("A ConsoleUi elutasította a szabálytalan járműmozgást.");
  }

  @Test
  public void testValidPlayerMoveTriggersAiMove() {
    setInput("2\nAnna\nb1 -> a1\nq\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);

    consoleUi.showStartScreen(createPlayableBoard(), null);

    String output = capturedOutput.toString(StandardCharsets.UTF_8);

    Assertions.assertTrue(output.contains("Sikeres lépés: b1 -> a1"));
    Assertions.assertTrue(output.contains("A gép lépett:"));

    LOGGER.info("Az emberi lépés után az AI is végrehajtott egy lépést.");
  }

  @Test
  public void testSaveCommandWritesXmlState() {
    setInput("2\nAnna\ns\nq\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);
    Board board = createPlayableBoard();

    ConsoleUi consoleUi = new ConsoleUi(scoreRepository, gameStateStore);
    consoleUi.showStartScreen(board, null);

    Mockito.verify(gameStateStore).save(
            board,
            Path.of("saved-game.xml")
    );

    String output = capturedOutput.toString(StandardCharsets.UTF_8);
    Assertions.assertTrue(
            output.contains("A játékállás XML-fájlba mentése sikerült.")
    );

    LOGGER.info("A ConsoleUi továbbította a mentési kérést az XML-tárolónak.");
  }

  @Test
  public void testPlayerWinIsRecorded() {
    setInput("2\nAnna\nb1 -> c1\nq\n");

    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    Mockito.when(scoreRepository.getHighScores())
            .thenReturn(List.of(new PlayerScore("Anna", 1)));

    ConsoleUi consoleUi = new ConsoleUi(scoreRepository);
    consoleUi.showStartScreen(createPlayableBoard(), null);

    Mockito.verify(scoreRepository).recordWin("Anna");

    String output = capturedOutput.toString(StandardCharsets.UTF_8);
    Assertions.assertTrue(
            output.contains("Anna nyert, az A autó kijutott.")
    );

    LOGGER.info("A ConsoleUi elmentette a játékos győzelmét.");
  }
}