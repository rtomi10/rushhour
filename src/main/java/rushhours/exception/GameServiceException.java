package rushhours.exception;

/**
 * A játék szolgáltatásának működése közben fellépő hibát jelzi.
 */
public class GameServiceException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a hiba leírása
   */
  public GameServiceException(String message) {
    super(message);
  }
}