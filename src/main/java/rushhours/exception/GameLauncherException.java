package rushhours.exception;

/**
 * A játék indításakor fellépő hibát jelzi.
 */
public class GameLauncherException extends RuntimeException {
  public GameLauncherException(String message) {
    super(message);
  }
}
