package rushhours.service.game.launcher;

import java.nio.file.Path;
import java.util.function.Supplier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.BufferedReaderMapReaderException;
import rushhours.exception.MapParserException;
import rushhours.exception.XmlGameStateStoreException;
import rushhours.model.board.Board;
import rushhours.persistence.JdbcPlayerScoreRepository;
import rushhours.persistence.PlayerScoreRepositoryInterface;
import rushhours.persistence.XmlGameStateStore;
import rushhours.persistence.XmlGameStateStoreInterface;
import rushhours.service.parser.MapParser;
import rushhours.service.parser.MapParserInterface;
import rushhours.service.reader.BufferedReaderMapReader;
import rushhours.service.reader.BufferedReaderMapReaderInterface;
import rushhours.ui.ConsoleUi;

/**
 * Betölti az új és a mentett játékállást, létrehozza a függőségeket,
 * majd elindítja a konzolos felületet.
 */
public final class GameLauncher {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(GameLauncher.class);

  private static final Path SAVED_GAME_FILE =
          Path.of("saved-game.xml");

  private final BufferedReaderMapReaderInterface mapReader;
  private final MapParserInterface mapParser;
  private final XmlGameStateStoreInterface gameStateStore;
  private final Supplier<PlayerScoreRepositoryInterface>
          scoreRepositoryFactory;

  /**
   * Létrehozza a játék indítóját a valódi függőségekkel.
   */
  public GameLauncher() {
    this(
            new BufferedReaderMapReader(),
            new MapParser(),
            JdbcPlayerScoreRepository::new,
            new XmlGameStateStore()
    );
  }

  /**
   * Tesztelhető indítót hoz létre a megadott függőségekkel.
   *
   * @param mapReader pályafájl-olvasó
   * @param mapParser pályafeldolgozó
   * @param scoreRepository pontszámtároló
   */
  public GameLauncher(
          BufferedReaderMapReaderInterface mapReader,
          MapParserInterface mapParser,
          PlayerScoreRepositoryInterface scoreRepository
  ) {
    this(
            mapReader,
            mapParser,
            fixedRepositoryFactory(scoreRepository),
            new XmlGameStateStore()
    );
  }

  /**
   * Tesztelhető indítót hoz létre a megadott függőségekkel.
   *
   * @param mapReader pályafájl-olvasó
   * @param mapParser pályafeldolgozó
   * @param scoreRepository pontszámtároló
   * @param gameStateStore az XML-mentést és -betöltést kezelő objektum
   */
  public GameLauncher(
          BufferedReaderMapReaderInterface mapReader,
          MapParserInterface mapParser,
          PlayerScoreRepositoryInterface scoreRepository,
          XmlGameStateStoreInterface gameStateStore
  ) {
    this(
            mapReader,
            mapParser,
            fixedRepositoryFactory(scoreRepository),
            gameStateStore
    );
  }

  /**
   * Létrehozza az indítót a megadott függőségekkel és pontszámgyárral.
   *
   * @param mapReader pályafájl-olvasó
   * @param mapParser pályafeldolgozó
   * @param scoreRepositoryFactory pontszámtárolót létrehozó gyár
   * @param gameStateStore az XML-mentést és -betöltést kezelő objektum
   */
  private GameLauncher(
          BufferedReaderMapReaderInterface mapReader,
          MapParserInterface mapParser,
          Supplier<PlayerScoreRepositoryInterface> scoreRepositoryFactory,
          XmlGameStateStoreInterface gameStateStore
  ) {
    if (mapReader == null
            || mapParser == null
            || scoreRepositoryFactory == null
            || gameStateStore == null) {
      throw new IllegalArgumentException(
              "A GameLauncher függőségei nem lehetnek null értékűek."
      );
    }

    this.mapReader = mapReader;
    this.mapParser = mapParser;
    this.scoreRepositoryFactory = scoreRepositoryFactory;
    this.gameStateStore = gameStateStore;
  }

  /**
   * Betölti az új és a mentett játékállást, majd megjeleníti a menüt.
   *
   * @param args az első elem opcionális külső pályaútvonala
   */
  public void start(String[] args) {
    Board newGameBoard = loadNewGameBoard(args);
    Board savedGameBoard = loadSavedGameBoard();

    ConsoleUi consoleUi = createConsoleUi();
    consoleUi.showStartScreen(newGameBoard, savedGameBoard);
  }

  /**
   * Betölti az új játék pályáját.
   *
   * @param args parancssori argumentumok
   * @return a külső vagy az alapértelmezett pálya
   */
  private Board loadNewGameBoard(String[] args) {
    if (args == null || args.length == 0
            || args[0] == null || args[0].isBlank()) {
      return mapParser.parseMap(mapReader.readMap());
    }

    try {
      return mapParser.parseMap(mapReader.readMap(args[0]));
    } catch (BufferedReaderMapReaderException
             | MapParserException exception) {
      LOGGER.warn(
              "A külső pálya nem tölthető be; "
                      + "az alapértelmezett pálya következik: {}",
              exception.getMessage()
      );

      return mapParser.parseMap(mapReader.readMap());
    }
  }

  /**
   * Betölti az XML-ben mentett játékállást, ha van érvényes fájl.
   *
   * @return a mentett tábla, vagy null, ha mentés nem tölthető be
   */
  private Board loadSavedGameBoard() {
    try {
      return gameStateStore.load(SAVED_GAME_FILE);
    } catch (XmlGameStateStoreException exception) {
      LOGGER.info(
              "Nem található betölthető XML-játékállás: {}",
              exception.getMessage()
      );
      return null;
    }
  }

  /**
   * Létrehozza a konzolos felületet a közös függőségekkel.
   *
   * @return az elindítandó konzolos felület
   */
  private ConsoleUi createConsoleUi() {
    PlayerScoreRepositoryInterface repository =
            scoreRepositoryFactory.get();

    if (repository == null) {
      throw new IllegalStateException(
              "A pontszámtároló gyára null értéket adott vissza."
      );
    }

    return new ConsoleUi(repository, gameStateStore);
  }

  /**
   * Rögzített pontszámtárolót visszaadó gyárat készít.
   *
   * @param scoreRepository a visszaadandó pontszámtároló
   * @return a pontszámtárolót visszaadó gyár
   */
  private static Supplier<PlayerScoreRepositoryInterface>
  fixedRepositoryFactory(
          PlayerScoreRepositoryInterface scoreRepository
  ) {
    if (scoreRepository == null) {
      throw new IllegalArgumentException(
              "A pontszámtároló nem lehet null."
      );
    }

    return () -> scoreRepository;
  }
}