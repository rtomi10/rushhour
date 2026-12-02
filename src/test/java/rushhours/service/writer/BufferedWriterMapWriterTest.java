package rushhours.service.writer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.BufferedWriterMapWriterException;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * A játéktábla fájlba mentését és az íráshibák kezelését teszteli.
 */
public class BufferedWriterMapWriterTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(BufferedWriterMapWriterTest.class);

  private final BufferedWriterMapWriter writer =
          new BufferedWriterMapWriter();

  /**
   * A JUnit által biztosított ideiglenes tesztmappa.
   */
  @TempDir
  private Path tempDirectory;

  /**
   * Ellenőrzi, hogy a writer a tábla sorait UTF-8 kódolással írja a fájlba.
   *
   * @throws IOException ha a tesztfájl nem olvasható vissza
   */
  @Test
  public void testWritesBoardToTextFile() throws IOException {
    Board board = createBoard();
    Path outputFile = tempDirectory.resolve("saved-map.txt");

    writer.writeMap(board, outputFile.toString());

    Assertions.assertTrue(Files.exists(outputFile));

    List<String> savedLines =
            Files.readAllLines(outputFile, StandardCharsets.UTF_8);

    Assertions.assertTrue(savedLines.contains("1E|A A . . E"));
    Assertions.assertTrue(savedLines.contains("2 |. . . . |"));

    LOGGER.info("A writer sikeresen fájlba mentette a táblát.");
  }

  /**
   * Ellenőrzi, hogy a writer megőrzi az eredeti fájlírási hibát.
   */
  @Test
  public void testPreservesIoExceptionAsCause() {
    Board board = createBoard();
    Path outputFile = tempDirectory
            .resolve("missing-folder")
            .resolve("saved-map.txt");

    BufferedWriterMapWriterException exception =
            Assertions.assertThrows(
                    BufferedWriterMapWriterException.class,
                    () -> writer.writeMap(board, outputFile.toString())
            );

    Assertions.assertNotNull(exception.getCause());

    LOGGER.warn(
            "A writer megőrizte a fájlírás eredeti hibáját: {}",
            exception.getCause().getMessage()
    );
  }

  /**
   * Ellenőrzi, hogy az érvénytelen útvonal eredeti hibája megmarad.
   */
  @Test
  public void testWrapsInvalidPathException() {
    String invalidPath = String.valueOf((char) 0);

    BufferedWriterMapWriterException exception =
            Assertions.assertThrows(
                    BufferedWriterMapWriterException.class,
                    () -> writer.writeMap(createBoard(), invalidPath)
            );

    Assertions.assertTrue(
            exception.getCause() instanceof InvalidPathException
    );

    LOGGER.info(
            "A writer becsomagolta és megőrizte az érvénytelen útvonal hibáját."
    );
  }

  /**
   * Létrehozza a tesztekben használt egyszerű mintatáblát.
   *
   * @return a két soros, négy oszlopos tábla
   */
  private Board createBoard() {
    Vehicle target = new Vehicle(
            'A',
            new Position(0, 0),
            2,
            Orientation.HORIZONTAL
    );

    List<Exit> exits = List.of(
            new Exit(0, ExitEnum.LEFT),
            new Exit(0, ExitEnum.RIGHT)
    );

    return new Board(
            2,
            4,
            List.of(target),
            exits
    );
  }
}