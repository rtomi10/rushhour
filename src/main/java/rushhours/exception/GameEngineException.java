package rushhours.exception;

/**
 * A játékmenet szabályainak végrehajtása közben fellépő hibát jelzi.
 */

public class GameEngineException extends RuntimeException {
  public GameEngineException(String message) {
    super(message);
  }
}
