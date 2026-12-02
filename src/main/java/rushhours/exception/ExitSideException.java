package rushhours.exception;

/**
 * A kijárat sorának vagy oldalának érvénytelenségét jelzi.
 */
public class ExitSideException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a kijárattal kapcsolatos hiba leírása
   */
  public ExitSideException(String message) {
    super(message);
  }
}