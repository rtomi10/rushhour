package rushhours.exception;

/**
 * A játéktáblával vagy egy járműlépéssel kapcsolatos hibát jelzi.
 */
public class BoardException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a hiba leírása
   */
  public BoardException(String message) {
    super(message);
  }
}