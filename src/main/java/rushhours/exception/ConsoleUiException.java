package rushhours.exception;

/**
 * A konzolos felhasználói felület működése közben fellépő hibát jelzi.
 */

public class ConsoleUiException extends RuntimeException {
  public ConsoleUiException(String message) {
    super(message);
  }
}
