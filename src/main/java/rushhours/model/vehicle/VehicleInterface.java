package rushhours.model.vehicle;

import rushhours.model.movement.Position;

/**
 * A jármű pozícióját lekérdező műveletet írja le.
 */
public interface VehicleInterface {

  /**
   * Visszaadja a jármű kezdőpozícióját.
   *
   * @return a jármű kezdőpozíciója
   */
  Position getPosition();
}