package rushhours.exception;

/**
 * A pályafájl beolvasásakor fellépő hibát jelzi.
 */
public class BufferedReaderMapReaderException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a beolvasási hiba leírása
   */
  public BufferedReaderMapReaderException(String message) {
    super(message);
  }

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel és az eredeti okkal.
   *
   * @param message a beolvasási hiba leírása
   * @param cause   az eredeti kivétel
   */
  public BufferedReaderMapReaderException(
          String message,
          Throwable cause
  ) {
    super(message, cause);
  }
}