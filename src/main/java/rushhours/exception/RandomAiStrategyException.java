package rushhours.exception;

/**
 * A véletlenszerű AI-lépés kiválasztásakor fellépő hibát jelzi.
 */
public class RandomAiStrategyException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a stratégiai hiba leírása
   */
  public RandomAiStrategyException(String message) {
    super(message);
  }
}