package rushhours.exception;

/**
 * Pozícióadatokkal kapcsolatos érvénytelenséget jelez.
 */
public class PositionException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a pozícióhibának a leírása
   */
  public PositionException(String message) {
    super(message);
  }
}