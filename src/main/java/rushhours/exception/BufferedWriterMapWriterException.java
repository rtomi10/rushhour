package rushhours.exception;

/**
 * A pálya fájlba írásakor fellépő hibát jelzi.
 */
public class BufferedWriterMapWriterException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message az írási hiba leírása
   */
  public BufferedWriterMapWriterException(String message) {
    super(message);
  }

  /**
   * Létrehoz egy kivételt a hibaüzenettel és az eredeti okkal.
   *
   * @param message az írási hiba leírása
   * @param cause   az eredeti kivétel
   */
  public BufferedWriterMapWriterException(String message, Throwable cause) {
    super(message, cause);
  }
}