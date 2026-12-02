package rushhours.ui;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import rushhours.exception.PlayerScoreRepositoryException;
import rushhours.model.score.PlayerScore;
import rushhours.persistence.PlayerScoreRepositoryInterface;

/**
 * Megjeleníti a ranglistát és elmenti a játékos győzelmét.
 */
public final class ConsoleScoreboard {

  private static final Logger LOGGER =
          LoggerFactory.getLogger(ConsoleScoreboard.class);

  private final PlayerScoreRepositoryInterface scoreRepository;

  /**
   * Létrehozza a ranglistakezelőt.
   *
   * @param scoreRepository a játékoseredményeket tároló objektum
   */
  public ConsoleScoreboard(
          PlayerScoreRepositoryInterface scoreRepository
  ) {
    if (scoreRepository == null) {
      throw new IllegalArgumentException(
              "A pontszámtároló nem lehet null értékű."
      );
    }

    this.scoreRepository = scoreRepository;
  }

  /**
   * Elmenti a játékos győzelmét, majd megjeleníti a ranglistát.
   *
   * @param playerName a győztes játékos neve
   */
  public void recordWin(String playerName) {
    try {
      scoreRepository.recordWin(playerName);
      LOGGER.info("A győzelem elmentve ehhez a játékoshoz: {}", playerName);
    } catch (PlayerScoreRepositoryException e) {
      LOGGER.error("Nem sikerült elmenteni a győzelmet.", e);
      System.out.println(
              "A győzelmet nem sikerült adatbázisba menteni."
      );
    }

    showHighScores();
  }

  /**
   * Lekéri és kiírja a játékosok ranglistáját.
   */
  public void showHighScores() {
    try {
      List<PlayerScore> scores = scoreRepository.getHighScores();

      System.out.println("--- Ranglista ---");

      if (scores.isEmpty()) {
        System.out.println("Még nincs mentett eredmény.");
        return;
      }

      int place = 1;
      for (PlayerScore score : scores) {
        System.out.printf(
                "%d. %s - %d győzelem%n",
                place++,
                score.getPlayerName(),
                score.getWins()
        );
      }
    } catch (PlayerScoreRepositoryException e) {
      LOGGER.error("Nem sikerült beolvasni a ranglistát.", e);
      System.out.println("A ranglista most nem érhető el.");
    }
  }
}