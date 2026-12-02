package rushhours.persistence;

import java.util.List;
import rushhours.exception.PlayerScoreException;
import rushhours.exception.PlayerScoreRepositoryException;
import rushhours.model.score.PlayerScore;

/**
 * A játékosok győzelmi eredményeinek tárolását és lekérdezését írja le.
 */
public interface PlayerScoreRepositoryInterface {

  /**
   * Rögzíti a megadott játékos egy győzelmét.
   *
   * @param playerName a győztes játékos neve
   * @throws PlayerScoreException           ha a név null vagy üres
   * @throws PlayerScoreRepositoryException ha az eredmény nem menthető el
   */
  void recordWin(String playerName);

  /**
   * Lekéri a játékosok eredményeit győzelmek szerint csökkenő sorrendben.
   *
   * @return a játékosok rendezett listája
   * @throws PlayerScoreRepositoryException ha a lista nem olvasható be
   */
  List<PlayerScore> getHighScores();
}