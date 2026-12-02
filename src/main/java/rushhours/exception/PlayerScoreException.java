package rushhours.exception;

/**
 * Érvénytelen játékosnévvel vagy pontszámmal kapcsolatos hibát jelez.
 */
public class PlayerScoreException extends IllegalArgumentException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a pontszámadat hibájának leírása
   */
  public PlayerScoreException(String message) {
    super(message);
  }
}