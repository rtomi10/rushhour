package rushhours.exception;

/**
 * A konzolos játékmenet kezelése közben fellépő hibát jelzi.
 */


public class ConsoleGameSessionException extends RuntimeException {
  public ConsoleGameSessionException(String message) {
    super(message);
  }
}
