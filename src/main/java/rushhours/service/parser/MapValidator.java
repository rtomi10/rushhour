package rushhours.service.parser;

import java.util.List;
import rushhours.exception.MapParserException;

/**
 * Ellenőrzi a pályafájl keretét, sorait, mezőit és kijáratait.
 */

public class MapValidator {

  /**
   * Ellenőrzi, hogy a megadott sorok megfelelnek-e a pálya formátumának.
   *
   * @param mapLines a pálya szöveges sorai
   * @throws MapParserException ha a fájl hiányos vagy hibás formátumú
   */
  public void validateMap(List<String> mapLines) {
    if (mapLines == null || mapLines.size() < 4) {
      throw new MapParserException("A pályafájl hiányos.");
    }

    int rows = mapLines.size() - 3;
    int rowLabelWidth = String.valueOf(rows).length();

    String border = mapLines.get(1);
    String bottomBorder = mapLines.get(mapLines.size() - 1);

    if (border == null || !border.equals(bottomBorder)) {
      throw new MapParserException("A felső és alsó keret nem egyezik.");
    }

    int leftBorder = border.indexOf('+');
    int rightBorder = border.lastIndexOf('+');
    int insideWidth = rightBorder - leftBorder - 1;

    if (leftBorder != rowLabelWidth + 1
            || rightBorder != border.length() - 1
            || insideWidth <= 0
            || insideWidth % 2 != 0) {
      throw new MapParserException(
              "Hibás táblakeret vagy táblaszélesség."
      );
    }

    for (int i = 0; i < leftBorder; i++) {
      if (border.charAt(i) != ' ') {
        throw new MapParserException(
                "Hibás karakter a táblakeret előtt."
        );
      }
    }

    for (int i = leftBorder + 1; i < rightBorder; i++) {
      if (border.charAt(i) != '-') {
        throw new MapParserException(
                "Hibás karakter a táblakeretben."
        );
      }
    }

    int columns = insideWidth / 2;

    if (columns > 26) {
      throw new MapParserException(
              "A tábla legfeljebb 26 oszlop széles lehet."
      );
    }

    String header = mapLines.get(0);

    if (header == null || header.trim().isEmpty()) {
      throw new MapParserException("Hiányzik az oszlopok fejléce.");
    }

    String[] columnLabels = header.trim().split("\\s+");

    if (columnLabels.length != columns) {
      throw new MapParserException(
              "Az oszlopfeliratok száma nem egyezik a tábla szélességével."
      );
    }

    // Ellenőrizzük, hogy az oszlopok a-tól kezdve, sorrendben következnek-e.
    for (int column = 0; column < columns; column++) {
      String expectedLabel =
              String.valueOf((char) ('a' + column));

      if (!columnLabels[column].equalsIgnoreCase(expectedLabel)) {
        throw new MapParserException(
                "Az oszlopfeliratoknak a-tól kezdve, "
                        + "sorrendben kell következniük."
        );
      }
    }

    int leftExitCount = 0;
    int rightExitCount = 0;

    for (int row = 0; row < rows; row++) {
      String line = mapLines.get(row + 2);
      String rowLabel =
              String.format("%" + rowLabelWidth + "d", row + 1);

      if (line == null
              || line.length() != border.length()
              || (!line.startsWith(rowLabel + " |")
              && !line.startsWith(rowLabel + " E")
              && !line.startsWith(rowLabel + "E|"))) {
        throw new MapParserException(
                "Hibás formátum a(z) " + (row + 1) + ". sorban."
        );
      }

      for (int column = 0; column < columns; column++) {
        int cellIndex = leftBorder + 1 + column * 2;
        char cell = line.charAt(cellIndex);

        if (cell != '.' && !Character.isLetterOrDigit(cell)) {
          throw new MapParserException(
                  "Érvénytelen mezőkarakter a táblában."
          );
        }

        if (line.charAt(cellIndex + 1) != ' ') {
          throw new MapParserException(
                  "Hiányzó szóköz a mezők között."
          );
        }
      }

      if (line.charAt(leftBorder) == 'E'
              || line.charAt(rowLabelWidth) == 'E') {
        leftExitCount++;
      }

      char rightEdge = line.charAt(rightBorder);

      if (rightEdge != '|' && rightEdge != 'E') {
        throw new MapParserException(
                "A sor jobb szélén | vagy E karakternek kell lennie."
        );
      }

      if (rightEdge == 'E') {
        rightExitCount++;
      }
    }

    if (leftExitCount != 1 || rightExitCount != 1) {
      throw new MapParserException(
              "Pontosan egy bal és egy jobb kijárat szükséges."
      );
    }
  }
}