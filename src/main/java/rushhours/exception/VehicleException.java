package rushhours.exception;

/**
 * A jármű létrehozásakor vagy adatainak használatakor fellépő hibát jelzi.
 */
public class VehicleException extends RuntimeException {

  /**
   * Létrehoz egy kivételt a megadott hibaüzenettel.
   *
   * @param message a járműhibának a leírása
   */
  public VehicleException(String message) {
    super(message);
  }
}