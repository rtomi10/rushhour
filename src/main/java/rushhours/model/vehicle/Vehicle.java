package rushhours.model.vehicle;

import java.util.Objects;
import rushhours.exception.VehicleException;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;

/**
 * Egy jármű azonosítóját, kezdőpozícióját, hosszát és tájolását tárolja.
 */

public final class Vehicle implements VehicleInterface {

  private final char id;
  private final Position position;
  private final int length;
  private final Orientation orientation;

  /**
   * Létrehoz egy járművet a megadott tulajdonságokkal.
   *
   * @param id          a jármű azonosító karaktere
   * @param position    a jármű kezdőpozíciója
   * @param length      a jármű hossza, mezőben mérve
   * @param orientation a jármű tájolása
   * @throws VehicleException ha a pozíció vagy a tájolás null, vagy a hossz nem 2 vagy 3
   */

  public Vehicle(char id, Position position, int length, Orientation orientation) {
    if (position == null || orientation == null) {
      throw new VehicleException("Pozició és Orientation nem lehet null.");
    }
    if (length != 2 && length != 3) {
      throw new VehicleException("A hossznak kettőnek vagy háromnak kell lennie.");
    }

    this.id = id;
    this.position = position;
    this.length = length;
    this.orientation = orientation;
  }

  /**
   * Visszaadja a jármű azonosítóját.
   *
   * @return a jármű azonosító karaktere
   */

  public char getId() {
    return id;
  }

  public Position getPosition() {
    return position;
  }

  public int getLength() {
    return length;
  }

  public Orientation getOrientation() {
    return orientation;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }

    if (!(object instanceof Vehicle other)) {
      return false;
    }

    return id == other.id
            && length == other.length
            && position.equals(other.position)
            && orientation == other.orientation;
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, position, length, orientation);
  }

  @Override
  public String toString() {
    return "Vehicle{"
            + "id=" + id
            + ", position=" + position
            + ", length=" + length
            + ", orientation=" + orientation
            + '}';
  }
}
