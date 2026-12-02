package rushhours.exception;

/**
 * A konzolos ranglista kezelése közben fellépő hibát jelzi.
 */
public class ConsoleScoreboardException extends RuntimeException {
  public ConsoleScoreboardException(String message) {
    super(message);
  }
}
