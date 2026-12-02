package rushhours.model.board;

import java.util.Objects;
import rushhours.exception.ExitSideException;

/**
 * A kijárat táblán elfoglalt sorát és oldalát tárolja.
 */

public final class Exit {
  private final int row;
  private final ExitEnum side;

  /**
   * Létrehoz egy kijáratot a megadott sorban és oldalon.
   *
   * @param row  a kijárat nullától számozott sorindexe
   * @param side a tábla azon oldala, ahol a kijárat található
   * @throws ExitSideException ha a sor negatív vagy az oldal null
   */

  public Exit(int row, ExitEnum side) {
    if (row < 0) {
      throw new ExitSideException("A kijárat sora nem lehet negatív.");
    }
    if (side == null) {
      throw new ExitSideException("A kijárat oldala nem lehet null.");
    }

    this.row = row;
    this.side = side;
  }

  /**
   * Visszaadja a kijárat sorindexét.
   *
   * @return a kijárat nullától számozott sorindexe
   */
  public int getRow() {
    return row;
  }

  /**
   * Visszaadja, hogy a kijárat a tábla melyik oldalán van.
   *
   * @return a kijárat oldala
   */

  public ExitEnum getSide() {
    return side;
  }

  @Override
  public boolean equals(Object object) {
    if (this == object) {
      return true;
    }

    if (!(object instanceof Exit other)) {
      return false;
    }

    return row == other.row && side == other.side;
  }

  @Override
  public int hashCode() {
    return Objects.hash(row, side);
  }

  @Override
  public String toString() {
    return "Exit{"
            + "row=" + row
            + ", side=" + side
            + '}';
  }
}