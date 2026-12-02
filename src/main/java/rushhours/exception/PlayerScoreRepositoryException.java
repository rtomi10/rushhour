package rushhours.exception;

/**
 * A játékoseredmények adatbázisban történő kezelésének hibáját jelzi.
 */
public class PlayerScoreRepositoryException extends RuntimeException {

  /**
   * Létrehoz egy kivételt az adatbázishiba leírásával és eredeti okával.
   *
   * @param message az adatbázishiba leírása
   * @param cause   az eredeti kivétel
   */
  public PlayerScoreRepositoryException(String message, Throwable cause) {
    super(message, cause);
  }
}