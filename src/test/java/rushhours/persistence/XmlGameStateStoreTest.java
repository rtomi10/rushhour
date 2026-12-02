package rushhours.persistence;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.SAXException;
import rushhours.exception.XmlGameStateStoreException;
import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * Az XML-alapú játékállás-mentést és -betöltést teszteli.
 */
public class XmlGameStateStoreTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(XmlGameStateStoreTest.class);

  @TempDir
  private Path temporaryDirectory;

  private final XmlGameStateStore storeUnderTest =
          new XmlGameStateStore();

  @Test
  public void testSavesAndLoadsBoardWithoutExitedVehicle()
          throws IOException {
    Board originalBoard = createBoard();
    Path filePath = temporaryDirectory.resolve("saved-game.xml");

    storeUnderTest.save(originalBoard, filePath);

    Assertions.assertTrue(Files.exists(filePath));
    Assertions.assertTrue(
            Files.readString(filePath).contains("<gameState")
    );

    Board loadedBoard = storeUnderTest.load(filePath);

    Assertions.assertEquals(originalBoard.getRows(), loadedBoard.getRows());
    Assertions.assertEquals(
            originalBoard.getColumns(),
            loadedBoard.getColumns()
    );
    Assertions.assertEquals(
            originalBoard.getVehicles(),
            loadedBoard.getVehicles()
    );
    Assertions.assertEquals(
            originalBoard.getExits(),
            loadedBoard.getExits()
    );
    Assertions.assertFalse(loadedBoard.hasExited('A'));
    Assertions.assertFalse(loadedBoard.hasExited('B'));

    LOGGER.info("Az XML-tároló visszatöltötte a normál játékállást.");
  }

  @Test
  public void testSavesAndLoadsExitedVehicleState() {
    Path filePath = temporaryDirectory.resolve("exited-game.xml");

    for (char exitedId : List.of('A', 'B')) {
      Board originalBoard = createBoardWithExitedVehicle(exitedId);

      storeUnderTest.save(originalBoard, filePath);
      Board loadedBoard = storeUnderTest.load(filePath);

      Assertions.assertTrue(loadedBoard.hasExited(exitedId));
      Assertions.assertEquals(
              originalBoard.getVehicles(),
              loadedBoard.getVehicles()
      );
      Assertions.assertEquals(
              originalBoard.getExits(),
              loadedBoard.getExits()
      );
    }

    LOGGER.info("Az XML-tároló megőrizte a kijutott céljármű állapotát.");
  }

  @Test
  public void testRejectsNullArguments() {
    Path filePath = temporaryDirectory.resolve("saved-game.xml");

    Assertions.assertThrows(
            XmlGameStateStoreException.class,
            () -> storeUnderTest.save(null, filePath)
    );
    Assertions.assertThrows(
            XmlGameStateStoreException.class,
            () -> storeUnderTest.save(createBoard(), null)
    );
    Assertions.assertThrows(
            XmlGameStateStoreException.class,
            () -> storeUnderTest.load(null)
    );

    LOGGER.info("Az XML-tároló elutasította a null paramétereket.");
  }

  @Test
  public void testWrapsMissingFileAsStoreException() {
    Path missingFile = temporaryDirectory.resolve("missing-game.xml");

    XmlGameStateStoreException exception = Assertions.assertThrows(
            XmlGameStateStoreException.class,
            () -> storeUnderTest.load(missingFile)
    );

    Assertions.assertTrue(exception.getCause() instanceof IOException);

    LOGGER.info("Az XML-tároló kezelte a hiányzó fájlt.");
  }

  @Test
  public void testRejectsMalformedXml() throws IOException {
    Path filePath = temporaryDirectory.resolve("malformed-game.xml");
    Files.writeString(filePath, "<gameState>");

    XmlGameStateStoreException exception = Assertions.assertThrows(
            XmlGameStateStoreException.class,
            () -> storeUnderTest.load(filePath)
    );

    Assertions.assertTrue(exception.getCause() instanceof SAXException);

    LOGGER.info("Az XML-tároló elutasította a hibás XML-t.");
  }

  @Test
  public void testRejectsInvalidXmlState() throws IOException {
    Path filePath = temporaryDirectory.resolve("invalid-game.xml");

    String validExit = "<exit row=\"1\" side=\"RIGHT\"/>";
    String validVehicle =
            "<vehicle id=\"B\" row=\"2\" column=\"0\" "
                    + "length=\"2\" orientation=\"HORIZONTAL\"/>";

    List<String> invalidDocuments = List.of(
            "<wrongRoot/>",
            "<gameState version=\"9\" rows=\"3\" columns=\"4\"/>",
            "<gameState version=\"1\" rows=\"bad\" columns=\"4\"/>",
            "<gameState version=\"1\" rows=\"3\" columns=\"4\">"
                    + "<vehicles>" + validVehicle + "</vehicles>"
                    + "</gameState>",
            createXml(
                    "<exit row=\"1\" side=\"MIDDLE\"/>",
                    validVehicle
            ),
            createXml(
                    validExit,
                    "<vehicle id=\"B\" row=\"2\" column=\"0\" "
                            + "length=\"2\" orientation=\"DIAGONAL\"/>"
            ),
            createXml(
                    validExit,
                    "<vehicle id=\"AB\" row=\"2\" column=\"0\" "
                            + "length=\"2\" orientation=\"HORIZONTAL\"/>"
            ),
            createXml(
                    validExit,
                    "<car id=\"B\" row=\"2\" column=\"0\" "
                            + "length=\"2\" orientation=\"HORIZONTAL\"/>"
            )
    );

    for (String invalidDocument : invalidDocuments) {
      Files.writeString(filePath, invalidDocument);

      Assertions.assertThrows(
              XmlGameStateStoreException.class,
              () -> storeUnderTest.load(filePath),
              "A hibás XML-t el kell utasítani."
      );
    }

    LOGGER.info("Az XML-tároló elutasította az érvénytelen adatokat.");
  }

  private Board createBoard() {
    return new Board(
            3,
            4,
            List.of(
                    new Vehicle(
                            'A',
                            new Position(1, 0),
                            2,
                            Orientation.HORIZONTAL
                    ),
                    new Vehicle(
                            'B',
                            new Position(2, 0),
                            2,
                            Orientation.HORIZONTAL
                    ),
                    new Vehicle(
                            'C',
                            new Position(0, 3),
                            2,
                            Orientation.VERTICAL
                    )
            ),
            List.of(
                    new Exit(1, ExitEnum.RIGHT),
                    new Exit(2, ExitEnum.LEFT)
            )
    );
  }

  private Board createBoardWithExitedVehicle(char exitedId) {
    char remainingId = exitedId == 'A' ? 'B' : 'A';

    return new Board(
            3,
            4,
            List.of(new Vehicle(
                    remainingId,
                    new Position(2, 0),
                    2,
                    Orientation.HORIZONTAL
            )),
            List.of(
                    new Exit(1, ExitEnum.RIGHT),
                    new Exit(2, ExitEnum.LEFT)
            ),
            exitedId
    );
  }

  private String createXml(String exit, String vehicle) {
    return "<gameState version=\"1\" rows=\"3\" columns=\"4\">"
            + "<exits>" + exit + "</exits>"
            + "<vehicles>" + vehicle + "</vehicles>"
            + "</gameState>";
  }
}