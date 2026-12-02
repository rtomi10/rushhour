package rushhours.service.game.launcher;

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
import rushhours.exception.BufferedReaderMapReaderException;
import rushhours.exception.XmlGameStateStoreException;
import rushhours.model.board.Board;
import rushhours.persistence.PlayerScoreRepositoryInterface;
import rushhours.persistence.XmlGameStateStoreInterface;
import rushhours.service.parser.MapParserInterface;
import rushhours.service.reader.BufferedReaderMapReaderInterface;

/**
 * A GameLauncher pálya- és XML-játékállás-betöltését teszteli.
 */
public class GameLauncherTest {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(GameLauncherTest.class);

  private InputStream originalIn;
  private PrintStream originalOut;
  private ByteArrayOutputStream capturedOutput;

  /**
   * A tesztekhez beállítja a kilépési parancsot,
   * és eltárolja a konzol kimenetét.
   */
  @BeforeEach
  public void setUp() {
    originalIn = System.in;
    originalOut = System.out;
    capturedOutput = new ByteArrayOutputStream();

    System.setIn(new ByteArrayInputStream(
            "q\n".getBytes(StandardCharsets.UTF_8)
    ));
    System.setOut(new PrintStream(
            capturedOutput,
            true,
            StandardCharsets.UTF_8
    ));
  }

  /**
   * Visszaállítja a teszt előtti konzol be- és kimenetét.
   */
  @AfterEach
  public void restoreConsole() {
    System.setIn(originalIn);
    System.setOut(originalOut);
  }

  /**
   * Argumentum nélkül az alapértelmezett pályát,
   * folytatáshoz pedig az XML-mentést tölti be.
   */
  @Test
  public void testLoadsDefaultAndSavedGameWhenNoPathIsProvided() {
    BufferedReaderMapReaderInterface mapReader =
            Mockito.mock(BufferedReaderMapReaderInterface.class);
    MapParserInterface mapParser =
            Mockito.mock(MapParserInterface.class);
    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    Board newGameBoard = Mockito.mock(Board.class);
    Board savedGameBoard = Mockito.mock(Board.class);
    List<String> defaultMapLines = List.of("default map");

    Mockito.when(mapReader.readMap())
            .thenReturn(defaultMapLines);
    Mockito.when(mapParser.parseMap(defaultMapLines))
            .thenReturn(newGameBoard);
    Mockito.when(gameStateStore.load(Path.of("saved-game.xml")))
            .thenReturn(savedGameBoard);

    GameLauncher launcher = new GameLauncher(
            mapReader,
            mapParser,
            scoreRepository,
            gameStateStore
    );

    launcher.start(new String[0]);

    Mockito.verify(mapReader).readMap();
    Mockito.verify(mapParser).parseMap(defaultMapLines);
    Mockito.verify(gameStateStore).load(Path.of("saved-game.xml"));

    Assertions.assertTrue(
            capturedOutput.toString(StandardCharsets.UTF_8)
                    .contains("RUSH HOUR")
    );

    LOGGER.info(
            "A launcher betöltötte az alapértelmezett pályát "
                    + "és az XML-mentést."
    );
  }

  /**
   * Hiányzó külső pályánál az alapértelmezett pályát használja,
   * hiányzó XML-mentésnél pedig mentett játék nélkül indítja a menüt.
   */
  @Test
  public void testFallsBackWhenExternalMapAndSavedXmlAreMissing() {
    BufferedReaderMapReaderInterface mapReader =
            Mockito.mock(BufferedReaderMapReaderInterface.class);
    MapParserInterface mapParser =
            Mockito.mock(MapParserInterface.class);
    PlayerScoreRepositoryInterface scoreRepository =
            Mockito.mock(PlayerScoreRepositoryInterface.class);
    XmlGameStateStoreInterface gameStateStore =
            Mockito.mock(XmlGameStateStoreInterface.class);

    Board newGameBoard = Mockito.mock(Board.class);
    List<String> defaultMapLines = List.of("default map");

    Mockito.when(mapReader.readMap("missing-map.txt"))
            .thenThrow(new BufferedReaderMapReaderException(
                    "A pályafájl nem található."
            ));
    Mockito.when(mapReader.readMap())
            .thenReturn(defaultMapLines);
    Mockito.when(mapParser.parseMap(defaultMapLines))
            .thenReturn(newGameBoard);
    Mockito.when(gameStateStore.load(Path.of("saved-game.xml")))
            .thenThrow(new XmlGameStateStoreException(
                    "A mentett XML-fájl nem található."
            ));

    GameLauncher launcher = new GameLauncher(
            mapReader,
            mapParser,
            scoreRepository,
            gameStateStore
    );

    launcher.start(new String[]{"missing-map.txt"});

    Mockito.verify(mapReader).readMap("missing-map.txt");
    Mockito.verify(mapReader).readMap();
    Mockito.verify(mapParser).parseMap(defaultMapLines);
    Mockito.verify(gameStateStore).load(Path.of("saved-game.xml"));

    Assertions.assertTrue(
            capturedOutput.toString(StandardCharsets.UTF_8)
                    .contains("RUSH HOUR")
    );

    LOGGER.info(
            "A launcher alapértelmezett pályával és mentés nélkül indította "
                    + "el a menüt."
    );
  }
}