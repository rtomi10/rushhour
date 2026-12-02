package rushhours.ui;

import java.nio.file.Path;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.BoardException;
import rushhours.exception.ConsoleGameSessionException;
import rushhours.exception.ConsoleUiException;
import rushhours.exception.XmlGameStateStoreException;
import rushhours.model.board.Board;
import rushhours.model.movement.Move;
import rushhours.model.movement.Position;
import rushhours.model.score.PlayerScore;
import rushhours.persistence.XmlGameStateStoreInterface;
import rushhours.service.game.engine.GameEngine;

/**
 * Kezeli a konzolos játék egy teljes menetét.
 */
public final class ConsoleGameSession {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(ConsoleGameSession.class);

  private static final Path SAVE_FILE = Path.of("saved-game.xml");

  private final Scanner scanner;
  private final GameEngine gameEngine;
  private final BoardRenderer boardRenderer;
  private final XmlGameStateStoreInterface gameStateStore;
  private final ConsoleScoreboard scoreboard;

  /**
   * Létrehozza a játékmenetet kezelő osztályt.
   *
   * @param scanner a ConsoleUi-tól kapott közös konzolos bemenet
   * @param gameEngine a játékszabályokat és lépéseket kezelő motor
   * @param boardRenderer a táblát megjelenítő objektum
   * @param gameStateStore az XML-mentést és -betöltést kezelő objektum
   * @param scoreboard a ranglistát kezelő objektum
   */
  public ConsoleGameSession(
          Scanner scanner,
          GameEngine gameEngine,
          BoardRenderer boardRenderer,
          XmlGameStateStoreInterface gameStateStore,
          ConsoleScoreboard scoreboard
  ) {
    if (scanner == null
            || gameEngine == null
            || boardRenderer == null
            || gameStateStore == null
            || scoreboard == null) {
      throw new ConsoleGameSessionException(
              "A ConsoleGameSession függőségei nem lehetnek null értékűek."
      );
    }

    this.scanner = scanner;
    this.gameEngine = gameEngine;
    this.boardRenderer = boardRenderer;
    this.gameStateStore = gameStateStore;
    this.scoreboard = scoreboard;
  }

  /**
   * Elindít egy játékot, és visszaadja a legutóbbi mentett táblát.
   *
   * @param startingBoard az aktuális játék kezdőtáblája
   * @param newGameBoard az újrakezdéshez használt kezdőtábla
   * @param savedGameBoard a korábbi mentett tábla, ha van ilyen
   * @return a legutóbb elmentett tábla
   */
  public Board start(
          Board startingBoard,
          Board newGameBoard,
          Board savedGameBoard
  ) {
    if (startingBoard == null || newGameBoard == null) {
      throw new ConsoleGameSessionException(
              "A kezdőtáblák nem lehetnek null értékűek."
      );
    }

    String playerName = readPlayerName();
    Board board = startingBoard;
    Board latestSavedBoard = savedGameBoard;

    while (true) {
      board = registerExit(board);

      if (announceWinner(board, playerName)) {
        break;
      }

      if (announceDrawIfStalemate(board)) {
        break;
      }

      System.out.println(boardRenderer.render(board));
      System.out.print(
              "Lépés (például a3 -> c3), új játék: n, "
                      + "mentés: s, ranglista: h, menü: q: "
      );

      String input = scanner.nextLine().trim();

      if (input.equalsIgnoreCase("q")) {
        LOGGER.info("A játékos visszatért a menübe: {}", playerName);
        break;
      }

      if (input.equalsIgnoreCase("n")) {
        LOGGER.info("Új játék indul: {}", playerName);
        System.out.println("Új játék indul.");
        board = newGameBoard;
        playerName = readPlayerName();
        continue;
      }

      if (input.equalsIgnoreCase("s")) {
        latestSavedBoard = saveCurrentGame(board, latestSavedBoard);
        continue;
      }

      if (input.equalsIgnoreCase("h")) {
        scoreboard.showHighScores();
        continue;
      }

      String[] coordinates = input.split("\\s*->\\s*");

      if (coordinates.length != 2) {
        LOGGER.warn("Hibás lépésformátum: {}", input);
        System.out.println("A lépés formátuma például: a3 -> c3");
        continue;
      }

      try {
        Position from = parseCoordinate(coordinates[0], board);
        Position to = parseCoordinate(coordinates[1], board);

        board = gameEngine.moveVehicle(board, from, to);

        LOGGER.info(
                "Sikeres lépés: {} -> {}",
                coordinates[0].trim(),
                coordinates[1].trim()
        );
        System.out.println(
                "Sikeres lépés: "
                        + coordinates[0].trim()
                        + " -> "
                        + coordinates[1].trim()
        );

        board = registerExit(board);

        if (announceWinner(board, playerName)) {
          break;
        }

        if (announceDrawIfStalemate(board)) {
          break;
        }

        board = performAiMove(board);
        board = registerExit(board);

        if (announceWinner(board, playerName)) {
          break;
        }

      } catch (ConsoleUiException | ConsoleGameSessionException e) {
        LOGGER.warn(
                "Hibás koordináta a(z) '{} -> {}' lépésben: {}",
                coordinates[0].trim(),
                coordinates[1].trim(),
                e.getMessage()
        );
        System.out.println("Hibás koordináta: " + e.getMessage());
      } catch (BoardException e) {
        LOGGER.warn(
                "A(z) '{} -> {}' lépést a program elutasította: {}",
                coordinates[0].trim(),
                coordinates[1].trim(),
                e.getMessage()
        );
        System.out.println("Érvénytelen lépés: " + e.getMessage());
      }
    }

    return latestSavedBoard;
  }

  /**
   * Elmenti a táblát, és siker esetén visszaadja az új mentést.
   *
   * @param board az elmentendő játéktábla
   * @param previousSavedBoard a korábbi mentés
   * @return az új mentés vagy a korábbi, ha az írás nem sikerült
   */
  private Board saveCurrentGame(Board board, Board previousSavedBoard) {
    try {
      gameStateStore.save(board, SAVE_FILE);

      LOGGER.info("A játékállás elmentve: {}", SAVE_FILE);
      System.out.println("A játékállás XML-fájlba mentése sikerült.");
      return board;
    } catch (XmlGameStateStoreException e) {
      LOGGER.error("Nem sikerült elmenteni a játékállást.", e);
      System.out.println("A játékállás mentése nem sikerült.");
      return previousSavedBoard;
    }
  }

  /**
   * Ellenőrzi, hogy maradt-e legalább egy szabályos lépés.
   *
   * @param board a vizsgált tábla
   * @return true, ha a játék döntetlennel zárul
   */
  private boolean announceDrawIfStalemate(Board board) {
    if (gameEngine.hasLegalMoves(board)) {
      return false;
    }

    LOGGER.info("Nem maradt szabályos lépés; a játék döntetlennel zárult.");
    System.out.println(
            "Nincs több szabályos lépés. A játék döntetlennel zárult."
    );
    return true;
  }

  /**
   * Végrehajtja és megjeleníti a gépi játékos lépését.
   *
   * @param board a jelenlegi tábla
   * @return az AI lépése utáni tábla
   */
  private Board performAiMove(Board board) {
    try {
      GameEngine.AiTurn aiTurn = gameEngine.performAiTurn(board);

      if (aiTurn.move().isEmpty()) {
        System.out.println("A gép nem tud lépni.");
        return board;
      }

      Move move = aiTurn.move().orElseThrow();

      System.out.println(
              "A gép lépett: "
                      + formatCoordinate(move.from())
                      + " -> "
                      + formatCoordinate(move.to())
      );

      return aiTurn.board();
    } catch (BoardException e) {
      LOGGER.error(
              "A gép által választott lépést nem sikerült végrehajtani.",
              e
      );
      System.out.println("A gép lépését nem sikerült végrehajtani.");
      return board;
    }
  }

  /**
   * Rögzíti a kijutást, és naplózza, ha valamelyik céljármű kijutott.
   *
   * @param board a vizsgált tábla
   * @return a kijutást rögzítő új tábla, vagy az eredeti tábla
   */
  private Board registerExit(Board board) {
    Board updatedBoard = gameEngine.resolveExit(board);

    if (!board.hasExited('A') && updatedBoard.hasExited('A')) {
      LOGGER.info("Az A céljármű kijutott a tábláról.");
    } else if (!board.hasExited('B') && updatedBoard.hasExited('B')) {
      LOGGER.info("A B céljármű kijutott a tábláról.");
    }

    return updatedBoard;
  }

  /**
   * Megállapítja, hogy valamelyik játékos nyert-e.
   *
   * @param board a vizsgált tábla
   * @param playerName az emberi játékos neve
   * @return true, ha a játék befejeződött
   */
  private boolean announceWinner(Board board, String playerName) {
    if (gameEngine.hasExited(board, 'A')) {
      System.out.println(playerName + " nyert, az A autó kijutott.");
      scoreboard.recordWin(playerName);
      return true;
    }

    if (gameEngine.hasExited(board, 'B')) {
      System.out.println("A gépi játékos nyert, a B autó kijutott.");
      return true;
    }

    return false;
  }

  /**
   * Koordinátából például „a3” alakú szöveget készít.
   *
   * @param position a formázandó pozíció
   * @return a pozíció betű-szám alakú szövege
   */
  private String formatCoordinate(Position position) {
    char column = (char) ('a' + position.getColumn());
    int row = position.getRow() + 1;

    return String.valueOf(column) + row;
  }

  /**
   * Bekéri a nem üres, megengedett hosszúságú játékosnevet.
   *
   * @return az érvényes játékosnév
   */
  private String readPlayerName() {
    while (true) {
      System.out.print("Add meg a játékos nevét: ");
      String playerName = scanner.nextLine().trim();

      if (playerName.isBlank()) {
        System.out.println("A név nem lehet üres.");
        continue;
      }

      if (playerName.length() > PlayerScore.MAX_NAME_LENGTH) {
        System.out.println(
                "A név legfeljebb " + PlayerScore.MAX_NAME_LENGTH
                        + " karakter lehet."
        );
        continue;
      }

      return playerName;
    }
  }

  /**
   * Az „a3” alakú koordinátát sor- és oszlopszámokká alakítja.
   *
   * @param value a feldolgozandó koordinátaszöveg
   * @param board a tábla, amelynek határait ellenőrizni kell
   * @return a koordinátaszövegnek megfelelő pozíció
   */
  private Position parseCoordinate(String value, Board board) {
    String coordinate = value.trim();

    if (!coordinate.matches("[a-zA-Z][0-9]+")) {
      throw new ConsoleUiException(
              "Például a3 formában add meg a koordinátát."
      );
    }

    int column = Character.toLowerCase(coordinate.charAt(0)) - 'a';
    int rowNumber;

    try {
      rowNumber = Integer.parseInt(coordinate.substring(1));
    } catch (NumberFormatException e) {
      throw new ConsoleUiException("A sor száma túl nagy.");
    }

    int row = rowNumber - 1;

    if (row < 0 || row >= board.getRows()
            || column < 0 || column >= board.getColumns()) {
      throw new ConsoleUiException(
              "A pozíció nincs a táblán."
      );
    }

    return new Position(row, column);
  }
}