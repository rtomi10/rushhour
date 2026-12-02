package rushhours.ui;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.PlayerScoreRepositoryException;
import rushhours.model.score.PlayerScore;
import rushhours.persistence.PlayerScoreRepositoryInterface;

/**
 * A ConsoleScoreboard ranglistáját és győzelemmentését teszteli.
 */

public class ConsoleScoreboardTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(ConsoleScoreboardTest.class);

  private PrintStream originalOut;
  private ByteArrayOutputStream capturedOutput;

  /**
   * Minden teszt előtt rögzíthetővé teszi a konzolra kiírt szöveget.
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

  @Test
  public void testShowsPlayerScores() {
    PlayerScoreRepositoryInterface repository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);

    when(repository.getHighScores()).thenReturn(
            List.of(new PlayerScore("Anna", 3))
    );

    ConsoleScoreboard scoreboard = new ConsoleScoreboard(repository);
    scoreboard.showHighScores();

    String output = getOutput();

    Assertions.assertTrue(output.contains("--- Ranglista ---"));
    Assertions.assertTrue(output.contains("1. Anna - 3 győzelem"));

    LOGGER.info("A ConsoleScoreboard megjelenítette a ranglistát.");
  }

  @Test
  public void testShowsMessageWhenScoreListIsEmpty() {
    PlayerScoreRepositoryInterface repository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);

    when(repository.getHighScores()).thenReturn(List.of());

    ConsoleScoreboard scoreboard = new ConsoleScoreboard(repository);
    scoreboard.showHighScores();

    Assertions.assertTrue(
            getOutput().contains("Még nincs mentett eredmény.")
    );

    LOGGER.info("A ConsoleScoreboard jelezte az üres ranglistát.");
  }

  @Test
  public void testShowsMessageWhenLoadingScoresFails() {
    PlayerScoreRepositoryInterface repository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);

    when(repository.getHighScores()).thenThrow(
            new PlayerScoreRepositoryException(
                    "Teszt adatbázishiba",
                    new RuntimeException("Teszt hiba oka")
            )
    );

    ConsoleScoreboard scoreboard = new ConsoleScoreboard(repository);
    scoreboard.showHighScores();

    Assertions.assertTrue(
            getOutput().contains("A ranglista most nem érhető el.")
    );

    LOGGER.info("A ConsoleScoreboard kezelte a ranglista lekérési hibáját.");
  }

  @Test
  public void testRecordsWinAndShowsUpdatedScores() {
    PlayerScoreRepositoryInterface repository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);

    when(repository.getHighScores()).thenReturn(
            List.of(new PlayerScore("Anna", 1))
    );

    ConsoleScoreboard scoreboard = new ConsoleScoreboard(repository);
    scoreboard.recordWin("Anna");

    verify(repository).recordWin("Anna");
    Assertions.assertTrue(
            getOutput().contains("1. Anna - 1 győzelem")
    );

    LOGGER.info("A ConsoleScoreboard elmentette és megjelenítette a győzelmet.");
  }

  @Test
  public void testHandlesWinSavingError() {
    PlayerScoreRepositoryInterface repository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);

    Mockito.doThrow(
            new PlayerScoreRepositoryException(
                    "Teszt adatbázishiba",
                    new RuntimeException("Teszt hiba oka")
            )
    ).when(repository).recordWin("Anna");
    when(repository.getHighScores()).thenReturn(List.of());

    ConsoleScoreboard scoreboard = new ConsoleScoreboard(repository);
    scoreboard.recordWin("Anna");

    String output = getOutput();

    Assertions.assertTrue(
            output.contains("A győzelmet nem sikerült adatbázisba menteni.")
    );
    Assertions.assertTrue(
            output.contains("Még nincs mentett eredmény.")
    );

    LOGGER.info("A ConsoleScoreboard kezelte a győzelemmentési hibát.");
  }

  @Test
  public void testRejectsNullRepository() {
    Assertions.assertThrows(
            IllegalArgumentException.class,
            () -> new ConsoleScoreboard(null)
    );

    LOGGER.info("A ConsoleScoreboard elutasította a null tárolót.");
  }
}