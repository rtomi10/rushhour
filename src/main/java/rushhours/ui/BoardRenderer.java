package rushhours.ui;

import rushhours.model.board.Board;
import rushhours.model.board.Exit;
import rushhours.model.board.ExitEnum;
import rushhours.model.movement.Orientation;
import rushhours.model.movement.Position;
import rushhours.model.vehicle.Vehicle;

/**
 * A játéktáblát konzolon megjeleníthető szöveggé alakítja.
 */
public class BoardRenderer {

  /**
   * Kirajzolja a táblát, a járműveket és a kijáratokat.
   *
   * @param board a megjelenítendő tábla
   * @return a tábla szöveges ábrázolása
   */
  public String render(Board board) {
    int rows = board.getRows();
    int columns = board.getColumns();
    int rowLabelWidth = String.valueOf(rows).length();

    char[][] cells = new char[rows][columns];

    for (int row = 0; row < rows; row++) {
      for (int column = 0; column < columns; column++) {
        cells[row][column] = '.';
      }
    }

    for (Vehicle vehicle : board.getVehicles()) {
      Position position = vehicle.getPosition();

      for (int offset = 0; offset < vehicle.getLength(); offset++) {
        int row = position.getRow();
        int column = position.getColumn();

        if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
          column += offset;
        } else {
          row += offset;
        }

        cells[row][column] = vehicle.getId();
      }
    }

    StringBuilder result = new StringBuilder();

    result.append(" ".repeat(rowLabelWidth + 2));
    for (int column = 0; column < columns; column++) {
      result.append((char) ('a' + column)).append(' ');
    }
    result.append('\n');

    String border = " ".repeat(rowLabelWidth + 1)
            + "+"
            + "-".repeat(columns * 2)
            + "+";

    result.append(border).append('\n');

    for (int row = 0; row < rows; row++) {
      String rowLabel =
              String.format("%" + rowLabelWidth + "d", row + 1);

      result.append(rowLabel);
      result.append(hasExit(board, row, ExitEnum.LEFT) ? 'E' : ' ');
      result.append('|');

      for (int column = 0; column < columns; column++) {
        result.append(cells[row][column]).append(' ');
      }

      result.append(
              hasExit(board, row, ExitEnum.RIGHT) ? 'E' : '|'
      );
      result.append('\n');
    }

    result.append(border);
    return result.toString();
  }

  /**
   * Ellenőrzi, hogy a megadott sorban van-e kijárat a megadott oldalon.
   *
   * @param board a vizsgált tábla
   * @param row   a vizsgált sor indexe
   * @param side  a keresett kijárat oldala
   * @return true, ha a sorban található ilyen kijárat
   */
  private boolean hasExit(Board board, int row, ExitEnum side) {
    for (Exit exit : board.getExits()) {
      if (exit.getRow() == row && exit.getSide() == side) {
        return true;
      }
    }

    return false;
  }
}