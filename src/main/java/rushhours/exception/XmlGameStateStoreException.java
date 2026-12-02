package rushhours.exception;

/**
 * A játékállás XML-be mentésekor vagy betöltésekor fellépő hiba.
 */
public class XmlGameStateStoreException extends RuntimeException {

  /**
   * Létrehozza a kivételt hibaüzenettel.
   *
   * @param message a hiba leírása
   */
  public XmlGameStateStoreException(String message) {
    super(message);
  }

  /**
   * Létrehozza a kivételt hibaüzenettel és az eredeti hibával.
   *
   * @param message a hiba leírása
   * @param cause az eredeti kivétel
   */
  public XmlGameStateStoreException(String message, Throwable cause) {
    super(message, cause);
  }
}