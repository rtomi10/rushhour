package rushhours.exception;

/**
 * A pályafájl ellenőrzése vagy feldolgozása közben fellépő hibát jelzi.
 */
public class MapParserException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a pályafeldolgozási hiba leírása
   */
  public MapParserException(String message) {
    super(message);
  }
}