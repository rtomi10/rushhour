package rushhours.ui;

import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.model.board.Board;
import rushhours.persistence.PlayerScoreRepositoryInterface;
import rushhours.persistence.XmlGameStateStore;
import rushhours.persistence.XmlGameStateStoreInterface;
import rushhours.service.game.engine.GameEngine;

/**
 * Megjeleníti a kezdőmenüt, és elindítja a konzolos játékot.
 */
public class ConsoleUi {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(ConsoleUi.class);

  private final Scanner scanner = new Scanner(System.in);
  private final ConsoleScoreboard scoreboard;
  private final ConsoleGameSession gameSession;

  private Board newGameBoard;
  private Board savedGameBoard;

  /**
   * Létrehozza a konzolos felületet az alapértelmezett XML-tárolóval.
   *
   * @param scoreRepository a játékoseredményeket tároló objektum
   */
  public ConsoleUi(PlayerScoreRepositoryInterface scoreRepository) {
    this(scoreRepository, new XmlGameStateStore());
  }

  /**
   * Létrehozza a konzolos felületet a megadott függőségekkel.
   *
   * @param scoreRepository a játékoseredményeket tároló objektum
   * @param gameStateStore az XML-mentést és -betöltést kezelő objektum
   */
  public ConsoleUi(
          PlayerScoreRepositoryInterface scoreRepository,
          XmlGameStateStoreInterface gameStateStore
  ) {
    if (scoreRepository == null || gameStateStore == null) {
      throw new IllegalArgumentException(
              "A ConsoleUi függőségei nem lehetnek null értékűek."
      );
    }

    this.scoreboard = new ConsoleScoreboard(scoreRepository);
    this.gameSession = new ConsoleGameSession(
            scanner,
            new GameEngine(),
            new BoardRenderer(),
            gameStateStore,
            scoreboard
    );
  }

  /**
   * Megjeleníti a kezdőmenüt, és kezeli a menüpontokat.
   *
   * @param newGameBoard az új játék kezdőtáblája
   * @param savedGameBoard a mentett játék táblája, vagy null, ha nincs mentés
   */
  public void showStartScreen(
          Board newGameBoard,
          Board savedGameBoard
  ) {
    if (newGameBoard == null) {
      throw new IllegalArgumentException(
              "Az új játék táblája nem lehet null."
      );
    }

    this.newGameBoard = newGameBoard;
    this.savedGameBoard = savedGameBoard;

    while (true) {
      System.out.println();
      System.out.println("====================");
      System.out.println("     RUSH HOUR");
      System.out.println("====================");
      System.out.println("1 - Játék folytatása");
      System.out.println("2 - Új játék");
      System.out.println("3 - Ranglista");
      System.out.println("4 - Játékszabályok");
      System.out.println("q - Kilépés");
      System.out.print("Választás: ");

      String choice = scanner.nextLine().trim();

      switch (choice.toLowerCase()) {
        case "1" -> continueSavedGame();
        case "2" -> start(newGameBoard, newGameBoard);
        case "3" -> scoreboard.showHighScores();
        case "4" -> printRules();
        case "q" -> {
          LOGGER.info("A játékos kilépett a kezdőmenüből.");
          return;
        }
        default -> System.out.println(
                "Érvénytelen választás. "
                        + "Válaszd az 1, 2, 3, 4 vagy q lehetőséget."
        );
      }
    }
  }

  /**
   * Folytatja a mentett játékot, ha van elérhető mentés.
   */
  private void continueSavedGame() {
    if (savedGameBoard == null) {
      System.out.println("Nincs mentett játék, amit folytatni lehetne.");
      return;
    }

    start(savedGameBoard, newGameBoard);
  }

  /**
   * Megjeleníti a szabályokat, és a b billentyűre vár a visszalépéshez.
   */
  private void printRules() {
    System.out.println();
    System.out.println("--- Játékszabályok ---");
    System.out.println("A játékos célja az A autó kijuttatása.");
    System.out.println("A gép célja a B autó kijuttatása.");
    System.out.println("A járműveket csak a saját irányukban mozgathatod.");
    System.out.println("Másik járművön nem lehet áthaladni.");
    System.out.println("Lépés formátuma: a3 -> c3");
    System.out.println("Játék közben az n új játékot indít.");
    System.out.println("Játék közben az s elmenti a pályát.");
    System.out.println("Játék közben a q visszatér a kezdőmenübe.");
    System.out.println("b - vissza a kezdőmenübe");

    while (true) {
      System.out.print("Választás: ");
      String choice = scanner.nextLine().trim();

      if (choice.equalsIgnoreCase("b")) {
        return;
      }

      System.out.println("A visszatéréshez nyomd meg a b billentyűt.");
    }
  }

  /**
   * Elindít egy játékmenetet, majd frissíti a mentett tábla állapotát.
   *
   * @param startingBoard az aktuális játék kezdőtáblája
   * @param newGameBoard az újrakezdéshez használt kezdőtábla
   */
  private void start(Board startingBoard, Board newGameBoard) {
    savedGameBoard = gameSession.start(
            startingBoard,
            newGameBoard,
            savedGameBoard
    );
  }
}