package rushhours.model.movement;

import java.util.Objects;


/**
 * A tábla egy mezőjének sor- és oszlopkoordinátáját tárolja.
 */

public class Position {
  private final int row;
  private final int column;

  /**
   * Létrehoz egy pozíciót a megadott, nullától induló koordinátákkal.
   *
   * @param row    a sor indexe
   * @param column az oszlop indexe
   */


  public Position(int row, int column) {
    this.row = row;
    this.column = column;
  }

  /**
   * Visszaadja a pozíció sorindexét.
   *
   * @return a sor indexe
   */

  public int getRow() {
    return row;
  }

  /**
   * Visszaadja a pozíció oszlopindexét.
   *
   * @return az oszlop indexe
   */

  public int getColumn() {
    return column;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }

    if (!(object instanceof Position other)) {
      return false;
    }

    return row == other.row && column == other.column;
  }

  @Override
  public int hashCode() {
    return Objects.hash(row, column);
  }

  @Override
  public String toString() {
    return "Position{"
            + "row=" + row
            + ", column=" + column
            + '}';
  }

}